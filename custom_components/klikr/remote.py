"""Remote entity: every known key becomes a remote.send_command command."""

from __future__ import annotations

from typing import Any

from homeassistant.components.remote import RemoteEntity
from homeassistant.core import HomeAssistant
from homeassistant.helpers.device_registry import DeviceInfo
from homeassistant.helpers.entity_platform import AddEntitiesCallback

from . import KlikrConfigEntry
from .runtime import KlikrRuntime


class KlikrRemote(RemoteEntity):
    """Send commands as '<device>.<key>' (or an unambiguous bare '<key>').

    No turn_on/turn_off: the bridge has no device state and 'power' is a
    toggle, so pretending on/off semantics would lie.
    """

    _attr_should_poll = False

    def __init__(self, runtime: KlikrRuntime) -> None:
        self._runtime = runtime
        self._attr_unique_id = f"{runtime.address}_remote"
        self._attr_device_info = DeviceInfo(**runtime.device_info())

    @property
    def extra_state_attributes(self) -> dict[str, list[str]]:
        return {"commands": sorted(self._runtime.codes)}

    async def async_send_command(self, command: list[str], **kwargs: Any) -> None:
        for cmd in command:
            await self._runtime.send_key(cmd)


async def async_setup_entry(
    hass: HomeAssistant,
    entry: KlikrConfigEntry,
    async_add_entities: AddEntitiesCallback,
) -> None:
    """Set up the remote entity."""
    runtime = entry.runtime_data
    async_add_entities([KlikrRemote(runtime)])
