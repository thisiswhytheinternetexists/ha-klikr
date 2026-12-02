"""One button per known IR key."""

from __future__ import annotations

from collections import Counter

from homeassistant.components.button import ButtonEntity
from homeassistant.core import HomeAssistant, callback
from homeassistant.exceptions import HomeAssistantError
from homeassistant.helpers.device_registry import DeviceInfo
from homeassistant.helpers.dispatcher import async_dispatcher_connect
from homeassistant.helpers.entity_platform import AddEntitiesCallback

from . import KlikrConfigEntry
from .runtime import KlikrRuntime


def _bare_name(key: str) -> str:
    return key.split(".", 1)[-1].replace("_", " ").title()


class KlikrButton(ButtonEntity):
    """Pressing sends the stored frame through a fresh BLE session."""

    _attr_should_poll = False

    def __init__(self, runtime: KlikrRuntime, key: str, duplicates: Counter) -> None:
        self._runtime = runtime
        self._key = key
        group, _, bare = key.partition(".")
        bare_name = _bare_name(key)
        # Prefix the group only when the bare name would collide.
        self._attr_name = (
            f"{group.replace('_', ' ').title()} {bare_name}"
            if duplicates[bare_name] > 1
            else bare_name
        )
        self._attr_unique_id = f"{runtime.address}_{key}"
        self._attr_device_info = DeviceInfo(**runtime.device_info())

    async def async_press(self) -> None:
        codes = self._runtime.codes
        if (frame := codes.get(self._key)) is None:
            raise HomeAssistantError(f"code {self._key!r} vanished")
        await self._runtime.send_frame(frame)


def _make_buttons(runtime: KlikrRuntime, keys: list[str]) -> list[KlikrButton]:
    duplicates = Counter(_bare_name(key) for key in keys)
    return [KlikrButton(runtime, key, duplicates) for key in sorted(keys)]


async def async_setup_entry(
    hass: HomeAssistant,
    entry: KlikrConfigEntry,
    async_add_entities: AddEntitiesCallback,
) -> None:
    """Set up buttons for every code enabled in the options."""
    runtime = entry.runtime_data
    async_add_entities(_make_buttons(runtime, sorted(runtime.codes)))

    @callback
    def _on_learned(key: str) -> None:
        async_add_entities(_make_buttons(runtime, [key]))

    entry.async_on_unload(
        async_dispatcher_connect(hass, runtime.signal_learned, _on_learned)
    )
