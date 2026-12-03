"""Bleak client for the KlikR KL-001 UART bridge (service FFE0 / char FFE1)."""

from __future__ import annotations

import asyncio
import logging

from bleak import BleakClient
from bleak.backends.device import BLEDevice

try:  # bleak-retry-connector ships with Home Assistant
    from bleak_retry_connector import BleakClientWithServiceCache, establish_connection
except ImportError:  # pragma: no cover - development fallback
    establish_connection = None  # type: ignore[assignment]
    BleakClientWithServiceCache = BleakClient  # type: ignore[misc,assignment]

from .const import BLE_CHAR_UUID
from .protocol import (
    KlikrLineParser,
    chunks,
    extract_learned_frame,
    is_learn_error,
    is_pin_failure,
    normalize_frame,
    parse_battery,
    validate_frame,
)

_LOGGER = logging.getLogger(__name__)

CHUNK_GAP = 0.02
CONNECT_TIMEOUT = 15.0
REPLY_TIMEOUT = 1.5
IR_REPLY_TIMEOUT = 2.0
MAX_CONNECT_ATTEMPTS = 3


class KlikrError(Exception):
    """Base error while talking to the device."""


class KlikrConnectionError(KlikrError):
    """Could not connect to the device."""


class KlikrPinRejected(KlikrError):
    """The device required a PIN, or the configured PIN was refused."""


class KlikrClient:
    """One BLE session. Create per command, disconnect after."""

    def __init__(self, ble_device: BLEDevice) -> None:
        self._device = ble_device
        self._client: BleakClient | None = None
        self._parser = KlikrLineParser()
        self._lines: list[str] = []
        self._event = asyncio.Event()

    @property
    def address(self) -> str:
        return self._device.address

    def _on_notify(self, _char, data: bytearray) -> None:
        lines = self._parser.feed(bytes(data))
        if lines:
            for line in lines:
                _LOGGER.debug("%s << %s", self.address, line)
            self._lines.extend(lines)
            self._event.set()

    def _clear(self) -> None:
        self._parser.clear()
        self._lines.clear()
        self._event.clear()

    async def connect(self) -> None:
        """Establish the GATT session and subscribe to notifications."""
        _LOGGER.debug("connecting to %s", self.address)
        # establish_connection() takes (client_class, device, name) — all three
        # are required, and the parameter has never been called client_cls.
        name = self._device.name or self.address
        try:
            if establish_connection is not None:
                self._client = await establish_connection(
                    client_class=BleakClientWithServiceCache,
                    device=self._device,
                    name=name,
                    max_attempts=MAX_CONNECT_ATTEMPTS,
                    timeout=CONNECT_TIMEOUT,
                )
            else:  # pragma: no cover - only hit outside Home Assistant
                last_exc: Exception | None = None
                for _ in range(MAX_CONNECT_ATTEMPTS):
                    client = BleakClient(self._device, timeout=CONNECT_TIMEOUT)
                    try:
                        await client.connect()
                    except Exception as exc:  # noqa: BLE001
                        last_exc = exc
                        continue
                    self._client = client
                    break
                if self._client is None:
                    raise last_exc or KlikrConnectionError(self.address)
        except KlikrError:
            raise
        except Exception as exc:  # noqa: BLE001
            raise KlikrConnectionError(
                f"could not connect to {self.address}: {exc}"
            ) from exc
        assert self._client is not None
        # Subscribe before sending: the device answers via notifications only.
        await self._client.start_notify(BLE_CHAR_UUID, self._on_notify)

    async def disconnect(self) -> None:
        if self._client is not None:
            try:
                await self._client.disconnect()
            except Exception:  # noqa: BLE001
                _LOGGER.debug("disconnect failed for %s", self.address, exc_info=True)
            self._client = None

    async def _wait_for_line(self, timeout: float) -> bool:
        try:
            await asyncio.wait_for(self._event.wait(), timeout)
        except asyncio.TimeoutError:
            return False
        return True

    async def _exchange(self, text: str, timeout: float = REPLY_TIMEOUT) -> list[str]:
        """Send one CRLF-terminated line in 20-byte Write Requests, collect replies."""
        client = self._client
        if client is None:
            raise KlikrError("not connected")
        self._clear()
        parts = chunks(text + "\r\n")
        for i, part in enumerate(parts):
            await client.write_gatt_char(BLE_CHAR_UUID, part.encode(), response=True)
            if i + 1 < len(parts):
                await asyncio.sleep(CHUNK_GAP)
        if not await self._wait_for_line(timeout):
            _LOGGER.debug("%s: no reply to %r within %.1fs", self.address, text, timeout)
        else:
            # let stragglers land (e.g. the pin flow answers with two lines)
            await asyncio.sleep(0.15)
        return list(self._lines)

    async def handshake(
        self, pin: str | None
    ) -> tuple[int | None, str | None]:
        """Vendor session: >bat (retry the bogus first read) -> optional >pin -> >ver."""
        battery: int | None = None
        for _ in range(3):
            lines = await self._exchange(">bat")
            if is_pin_failure(lines):
                if not pin:
                    raise KlikrPinRejected(
                        "this KlikR has a PIN set; configure it in the "
                        "integration options (the vendor app derived it from "
                        "the owner e-mail hash)"
                    )
                reply = await self._exchange(f">pin {pin}")
                if is_pin_failure(reply):
                    raise KlikrPinRejected("the configured PIN was rejected")
                continue
            battery = parse_battery(lines)
            if battery is not None:
                break
        version = next(
            (line for line in await self._exchange(">ver") if "v." in line.lower()),
            None,
        )
        return battery, version

    async def send_ir(self, frame: str) -> None:
        """Transmit one IR frame. The ack is receipt-only, nothing to verify."""
        frame = normalize_frame(frame)
        if not frame:
            raise KlikrError("empty IR frame")
        if not validate_frame(frame):
            # Live-learned frames can carry tokens outside the APK-derived
            # grammar (measured: C<n>, 2026-12-02) — warn, never block.
            _LOGGER.warning(
                "%s: frame outside the documented grammar, sending verbatim: %s...",
                self.address,
                frame[:60],
            )
        await self._exchange(f">irda {frame}", timeout=IR_REPLY_TIMEOUT)

    async def learn(self, timeout: float) -> str:
        """Put the device into learning mode and wait for a capture."""
        client = self._client
        if client is None:
            raise KlikrError("not connected")
        self._clear()
        parts = chunks(">sr\r\n")
        for i, part in enumerate(parts):
            await client.write_gatt_char(BLE_CHAR_UUID, part.encode(), response=True)
            if i + 1 < len(parts):
                await asyncio.sleep(CHUNK_GAP)
        loop = asyncio.get_running_loop()
        deadline = loop.time() + timeout
        while loop.time() < deadline:
            if self._lines:
                frame = extract_learned_frame(self._lines)
                if frame is not None:
                    return frame
                if is_learn_error(self._lines):
                    raise KlikrError(
                        "the device gave up learning (err): no IR burst was "
                        "seen. Point the original remote at the KL-001 and try again."
                    )
            await asyncio.sleep(0.1)
        raise KlikrError(f"no IR code captured within {timeout:.0f}s")
