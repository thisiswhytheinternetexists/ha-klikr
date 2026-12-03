"""Per-config-entry runtime: code store, BLE session lifecycle, learning."""

from __future__ import annotations

import asyncio
import contextlib
import json
import logging
import re
from pathlib import Path
from typing import Any

from homeassistant.components import bluetooth
from homeassistant.config_entries import ConfigEntry
from homeassistant.core import HomeAssistant, callback
from homeassistant.exceptions import HomeAssistantError
from homeassistant.helpers.device_registry import (
    CONNECTION_BLUETOOTH,
    DeviceRegistry,
    async_get as async_get_device_registry,
)
from homeassistant.helpers.dispatcher import async_dispatcher_send
from homeassistant.helpers.storage import Store

from .ble import KlikrClient, KlikrError
from .const import (
    CONF_DEVICES,
    CONF_PIN,
    DOMAIN,
    SIGNAL_LEARNED_FORMAT,
)
from .protocol import normalize_frame, resolve_command, validate_frame

_LOGGER = logging.getLogger(__name__)

STORAGE_VERSION = 1
STORAGE_KEY_FORMAT = "{domain}_{entry_id}"
KEY_NAME_RE = re.compile(r"^[a-z0-9][a-z0-9_]*(?:\.[a-z0-9][a-z0-9_]*)?$")


class KlikrRuntime:
    """Owns the codes and the connect-per-command session pattern."""

    def __init__(self, hass: HomeAssistant, entry: ConfigEntry) -> None:
        self.hass = hass
        self.entry = entry
        self._lock = asyncio.Lock()
        self._bundled: dict[str, str] = {}
        self._learned: dict[str, str] = {}
        self._store: Store = Store(
            hass, STORAGE_VERSION, STORAGE_KEY_FORMAT.format(domain=DOMAIN, entry_id=entry.entry_id)
        )
        self._battery: int | None = None
        self._fw_version: str | None = None
        self._battery_callbacks: list[Any] = []

    # -- state ------------------------------------------------------------

    @property
    def address(self) -> str:
        return str(self.entry.data["address"])

    @property
    def codes(self) -> dict[str, str]:
        """Every known code: bundled (filtered) + learned."""
        return {**self._codes_for_options(), **self._learned}

    @property
    def battery_mv(self) -> int | None:
        return self._battery

    @property
    def fw_version(self) -> str | None:
        return self._fw_version

    @property
    def signal_learned(self) -> str:
        return SIGNAL_LEARNED_FORMAT.format(domain=DOMAIN, entry_id=self.entry.entry_id)

    def bundled_device_groups(self) -> list[str]:
        return sorted({key.split(".", 1)[0] for key in self._bundled})

    def _codes_for_options(self) -> dict[str, str]:
        selected = self.entry.options.get(CONF_DEVICES)
        groups = set(selected) if selected is not None else set(self.bundled_device_groups())
        return {
            key: frame
            for key, frame in self._bundled.items()
            if key.split(".", 1)[0] in groups
        }

    def device_info(self) -> dict[str, Any]:
        return {
            "identifiers": {(DOMAIN, self.address)},
            "connections": {(CONNECTION_BLUETOOTH, self.address)},
            "name": self.entry.data.get("name") or "KlikR",
            "manufacturer": "KlikR",
            "model": "KL-001",
            "sw_version": self._fw_version,
        }

    # -- lifecycle ----------------------------------------------------------

    async def async_setup(self) -> None:
        def _load_bundled() -> dict[str, Any]:
            path = Path(__file__).with_name("ir_codes.json")
            return json.loads(path.read_text(encoding="utf-8"))

        data = await self.hass.async_add_executor_job(_load_bundled)
        for key, frames in data.items():
            frame = frames[0] if isinstance(frames, list) else frames
            self._bundled[key] = normalize_frame(frame)

        learned = await self._store.async_load() or {}
        self._learned = {k: normalize_frame(v) for k, v in learned.items()}
        _LOGGER.info(
            "KlikR %s: %d bundled codes, %d learned",
            self.address,
            len(self._bundled),
            len(self._learned),
        )

    async def async_warm_battery(self) -> None:
        """Best-effort first contact so the battery sensor has a value."""
        with contextlib.suppress(Exception):
            async with self._lock, self._session():
                pass

    # -- battery callbacks --------------------------------------------------

    @callback
    def on_battery(self, cb: Any) -> Any:
        """Register a callback fired with mV whenever the battery is read."""
        self._battery_callbacks.append(cb)

        @callback
        def _remove() -> None:
            if cb in self._battery_callbacks:
                self._battery_callbacks.remove(cb)

        return _remove

    def _set_battery(self, mv: int | None) -> None:
        if not mv:
            return
        self._battery = mv
        for cb in self._battery_callbacks:
            cb(mv)

    def _set_fw_version(self, version: str | None) -> None:
        if not version:
            return
        changed = version != self._fw_version
        self._fw_version = version
        if changed:
            registry: DeviceRegistry = async_get_device_registry(self.hass)
            device = registry.async_get_device(identifiers={(DOMAIN, self.address)})
            if device is not None:
                registry.async_update_device(device.id, sw_version=version)

    # -- BLE sessions -------------------------------------------------------

    async def _resolve_device(self):
        ble_device = bluetooth.async_ble_device_from_address(
            self.hass, self.address, connectable=True
        )
        if ble_device is None:
            raise HomeAssistantError(
                "KlikR is not in Bluetooth range: no adapter or proxy has "
                "seen it advertise. Move it closer (or press its button once "
                "to wake it) and try again."
            )
        return ble_device

    @contextlib.asynccontextmanager
    async def _session(self):
        ble_device = await self._resolve_device()
        client = KlikrClient(ble_device)
        await client.connect()
        try:
            pin = self.entry.options.get(CONF_PIN) or self.entry.data.get(CONF_PIN)
            battery, version = await client.handshake(pin)
            self._set_battery(battery)
            self._set_fw_version(version)
            yield client
        finally:
            await client.disconnect()

    # -- public actions -----------------------------------------------------

    async def send_frame(self, frame: str) -> None:
        """Connect, handshake, transmit one frame, disconnect."""
        frame = normalize_frame(frame)
        if not frame:
            raise HomeAssistantError("not a valid KlikR frame: empty")
        if not validate_frame(frame):
            # Live-learned frames can carry tokens outside the APK-derived
            # grammar (measured: C<n>, 2026-12-02) — warn, never block.
            _LOGGER.warning(
                "frame outside the documented grammar, sending verbatim: %s...",
                frame[:80],
            )
        async with self._lock, self._session() as client:
            try:
                await client.send_ir(frame)
            except KlikrError as err:
                raise HomeAssistantError(str(err)) from err

    async def send_key(self, command: str) -> str:
        codes = self.codes
        frame = resolve_command(codes, command)
        if frame is None:
            known = ", ".join(sorted(codes))
            raise HomeAssistantError(
                f"unknown command {command!r}. Known commands: {known}"
            )
        await self.send_frame(frame)
        return frame

    async def learn(self, key_name: str, timeout: float) -> str:
        """Capture one key from the original remote via learning mode."""
        key = key_name.strip().lower()
        if not KEY_NAME_RE.match(key):
            raise HomeAssistantError(
                f"invalid key name {key_name!r}: use lower-case words and "
                "dots, e.g. 'samsung.power'"
            )
        async with self._lock, self._session() as client:
            try:
                frame = await client.learn(timeout)
            except KlikrError as err:
                raise HomeAssistantError(str(err)) from err
        self._learned[key] = frame
        await self._store.async_save(self._learned)
        async_dispatcher_send(self.hass, self.signal_learned, key)
        return frame
