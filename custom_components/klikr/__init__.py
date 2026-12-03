"""The KlikR KL-001 BLE-to-IR bridge integration.

Device: KlikR KL-001, an abandoned BLE 4.0-to-IR bridge repurposed through
static reverse engineering of the vendor Android app (see docs/protocol.md).

Transport: serial-over-BLE (service FFE0, char FFE1), ASCII lines, CRLF,
20-byte Write Requests. Home Assistant talks to it directly over the built-in
Bluetooth stack or an ESPHome Bluetooth proxy.
"""

from __future__ import annotations

import logging

import voluptuous as vol

from homeassistant.config_entries import ConfigEntry
from homeassistant.const import Platform
from homeassistant.core import HomeAssistant, ServiceCall
from homeassistant.exceptions import HomeAssistantError, ServiceValidationError
from homeassistant.helpers import selector

from .const import (
    ATTR_ENTRY_ID,
    ATTR_FRAME,
    ATTR_KEY,
    DEFAULT_LEARN_TIMEOUT,
    DOMAIN,
    EVENT_LEARNED,
    SERVICE_LEARN,
    SERVICE_SEND_RAW,
)
from .protocol import normalize_frame
from .runtime import KlikrRuntime

_LOGGER = logging.getLogger(__name__)

PLATFORMS = [Platform.BUTTON, Platform.REMOTE, Platform.SENSOR]

type KlikrConfigEntry = ConfigEntry[KlikrRuntime]

_LEARN_SCHEMA = vol.Schema(
    {
        vol.Required("cfg_entry_id"): selector.ConfigEntrySelector(
            selector.ConfigEntrySelectorConfig(integration=DOMAIN)
        ),
        vol.Required("key_name"): selector.TextSelector(),
        vol.Optional("timeout", default=DEFAULT_LEARN_TIMEOUT): vol.All(
            vol.Coerce(float), vol.Range(min=5, max=120)
        ),
    }
)

_SEND_RAW_SCHEMA = vol.Schema(
    {
        vol.Required("cfg_entry_id"): selector.ConfigEntrySelector(
            selector.ConfigEntrySelectorConfig(integration=DOMAIN)
        ),
        vol.Required("raw"): selector.TextSelector(),
    }
)


def _runtime_from_call(hass: HomeAssistant, call: ServiceCall) -> KlikrRuntime:
    entry_id = str(call.data["cfg_entry_id"])
    runtime = hass.data.get(DOMAIN, {}).get(entry_id)
    if runtime is None:
        raise ServiceValidationError(f"unknown {DOMAIN} config entry: {entry_id}")
    return runtime  # type: ignore[return-value]


async def async_setup_entry(hass: HomeAssistant, entry: KlikrConfigEntry) -> bool:
    """Set up one KL-001 from a config entry."""
    runtime = KlikrRuntime(hass, entry)
    await runtime.async_setup()

    hass.data.setdefault(DOMAIN, {})[entry.entry_id] = runtime
    entry.runtime_data = runtime

    await hass.config_entries.async_forward_entry_setups(entry, PLATFORMS)
    entry.async_on_unload(entry.add_update_listener(_async_update_listener))

    _async_register_services(hass)

    # First contact in the background so the battery sensor populates
    # without blocking setup.
    hass.async_create_task(runtime.async_warm_battery())

    return True


async def async_unload_entry(hass: HomeAssistant, entry: KlikrConfigEntry) -> bool:
    """Unload a config entry (sessions are per-command, nothing to close)."""
    unloaded = await hass.config_entries.async_unload_platforms(entry, PLATFORMS)
    if not unloaded:
        return False
    hass.data[DOMAIN].pop(entry.entry_id, None)
    if not hass.data[DOMAIN]:
        hass.data.pop(DOMAIN, None)
        hass.services.async_remove(DOMAIN, SERVICE_LEARN)
        hass.services.async_remove(DOMAIN, SERVICE_SEND_RAW)
    return True


async def _async_update_listener(
    hass: HomeAssistant, entry: KlikrConfigEntry
) -> None:
    """Reload the entry when its options (pin, device filter) change."""
    await hass.config_entries.async_reload(entry.entry_id)


def _async_register_services(hass: HomeAssistant) -> None:
    if hass.services.has_service(DOMAIN, SERVICE_LEARN):
        return

    async def _handle_learn(call: ServiceCall) -> None:
        runtime = _runtime_from_call(hass, call)
        key = str(call.data["key_name"])
        timeout = float(call.data.get("timeout", DEFAULT_LEARN_TIMEOUT))
        frame = await runtime.learn(key, timeout)
        hass.bus.async_fire(
            EVENT_LEARNED,
            {
                ATTR_ENTRY_ID: runtime.entry.entry_id,
                ATTR_KEY: key.strip().lower(),
                ATTR_FRAME: frame,
            },
        )

    async def _handle_send_raw(call: ServiceCall) -> None:
        runtime = _runtime_from_call(hass, call)
        frame = normalize_frame(str(call.data["raw"]))
        if not frame:
            # Out-of-grammar frames are NOT rejected: live captures can carry
            # tokens outside the APK-derived grammar (C<n>, measured 2026-12-02)
            # — runtime.send_frame warns and sends verbatim.
            raise ServiceValidationError(
                "raw must be a KlikR waveform like "
                "'M38186 B21,22,1,21,64,1 P170,171 L0070702FD ...'"
            )
        try:
            await runtime.send_frame(frame)
        except HomeAssistantError:
            raise
        except Exception as err:  # noqa: BLE001
            raise ServiceValidationError(str(err)) from err

    hass.services.async_register(DOMAIN, SERVICE_LEARN, _handle_learn, _LEARN_SCHEMA)
    hass.services.async_register(
        DOMAIN, SERVICE_SEND_RAW, _handle_send_raw, _SEND_RAW_SCHEMA
    )
