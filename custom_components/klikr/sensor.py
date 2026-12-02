"""Battery voltage sensor, refreshed opportunistically on each command."""

from __future__ import annotations

from typing import Any

from homeassistant.components.sensor import (
    SensorDeviceClass,
    SensorEntity,
    SensorStateClass,
)
from homeassistant.const import EntityCategory, UnitOfElectricPotential
from homeassistant.core import HomeAssistant, callback
from homeassistant.helpers.device_registry import DeviceInfo
from homeassistant.helpers.entity_platform import AddEntitiesCallback

from . import KlikrConfigEntry
from .runtime import KlikrRuntime


class KlikrBatterySensor(SensorEntity):
    """mV reported by the device during the per-command handshake."""

    _attr_should_poll = False
    _attr_device_class = SensorDeviceClass.VOLTAGE
    _attr_native_unit_of_measurement = UnitOfElectricPotential.MILLIVOLT
    _attr_state_class = SensorStateClass.MEASUREMENT
    _attr_entity_category = EntityCategory.DIAGNOSTIC
    _attr_name = "Battery"

    def __init__(self, runtime: KlikrRuntime) -> None:
        self._runtime = runtime
        self._attr_unique_id = f"{runtime.address}_battery"
        self._attr_native_value = runtime.battery_mv
        self._attr_device_info = DeviceInfo(**runtime.device_info())

    async def async_added_to_hass(self) -> None:
        self.async_on_remove(self._runtime.on_battery(self._battery_changed))

    @callback
    def _battery_changed(self, mv: int) -> None:
        self._attr_native_value = mv
        self.async_write_ha_state()


async def async_setup_entry(
    hass: HomeAssistant,
    entry: KlikrConfigEntry,
    async_add_entities: AddEntitiesCallback,
) -> None:
    """Set up the battery sensor."""
    runtime = entry.runtime_data
    async_add_entities([KlikrBatterySensor(runtime)])
