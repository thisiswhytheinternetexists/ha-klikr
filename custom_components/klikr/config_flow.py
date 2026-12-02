"""Config flow: discovered by the "KlickR" advertisement, or added by address."""

from __future__ import annotations

import re

import voluptuous as vol

from homeassistant import config_entries
from homeassistant.components.bluetooth import BluetoothServiceInfoBleak
from homeassistant.core import callback
from homeassistant.data_entry_flow import FlowResult
from homeassistant.helpers import selector

from .const import CONF_ADDRESS, CONF_DEVICES, CONF_NAME, CONF_PIN, DOMAIN

MAC_RE = re.compile(r"^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
UUID_RE = re.compile(
    r"^[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}$"
)


class KlikrConfigFlow(config_entries.ConfigFlow, domain=DOMAIN):
    """Handle a KlikR config flow."""

    VERSION = 1

    def __init__(self) -> None:
        self._address: str | None = None
        self._name: str | None = None

    async def async_step_bluetooth(
        self, discovery_info: BluetoothServiceInfoBleak
    ) -> FlowResult:
        """A "KlickR" advertisement was seen (local_name matcher)."""
        self._address = discovery_info.address
        self._name = discovery_info.name or "KlikR"
        await self.async_set_unique_id(self._address)
        self._abort_if_unique_id_configured()
        self.context["title_placeholders"] = {"name": self._name}
        return await self.async_step_pin()

    async def async_step_user(
        self, user_input: dict[str, str] | None = None
    ) -> FlowResult:
        """Manual setup by address (MAC on Linux, UUID on macOS)."""
        errors: dict[str, str] = {}
        if user_input is not None:
            address = str(user_input[CONF_ADDRESS]).strip()
            if not (MAC_RE.match(address) or UUID_RE.match(address)):
                errors[CONF_ADDRESS] = "invalid_address"
            else:
                self._address = address
                self._name = str(user_input.get(CONF_NAME) or "KlikR")
                await self.async_set_unique_id(self._address)
                self._abort_if_unique_id_configured()
                return self._async_create_entry(user_input)

        data_schema = vol.Schema(
            {
                vol.Required(CONF_ADDRESS): str,
                vol.Optional(CONF_NAME, default="KlikR"): str,
                vol.Optional(CONF_PIN): str,
            }
        )
        return self.async_show_form(
            step_id="user", data_schema=data_schema, errors=errors
        )

    async def async_step_pin(
        self, user_input: dict[str, str] | None = None
    ) -> FlowResult:
        """Optional PIN step for a discovered device."""
        if user_input is not None:
            return self._async_create_entry(user_input)
        return self.async_show_form(
            step_id="pin",
            data_schema=vol.Schema({vol.Optional(CONF_PIN): str}),
        )

    def _async_create_entry(self, user_input: dict[str, str]) -> FlowResult:
        assert self._address is not None
        options: dict[str, str] = {}
        if user_input.get(CONF_PIN):
            options[CONF_PIN] = str(user_input[CONF_PIN])
        return self.async_create_entry(
            title=self._name or "KlikR",
            data={CONF_ADDRESS: self._address, CONF_NAME: self._name or "KlikR"},
            options=options,
        )

    @staticmethod
    @callback
    def async_get_options_flow(
        config_entry: config_entries.ConfigEntry,
    ) -> KlikrOptionsFlow:
        return KlikrOptionsFlow()


class KlikrOptionsFlow(config_entries.OptionsFlow):
    """Options: PIN, and which bundled code sets become buttons."""

    async def async_step_init(
        self, user_input: dict[str, str] | None = None
    ) -> FlowResult:
        if user_input is not None:
            options: dict[str, object] = {
                CONF_DEVICES: user_input.get(CONF_DEVICES, [])
            }
            if user_input.get(CONF_PIN):
                options[CONF_PIN] = str(user_input[CONF_PIN])
            return self.async_create_entry(title="", data=options)

        groups = self._bundled_groups()
        selected = self.config_entry.options.get(CONF_DEVICES, groups)
        data_schema = vol.Schema(
            {
                vol.Required(CONF_DEVICES, default=selected): selector.SelectSelector(
                    selector.SelectSelectorConfig(
                        options=groups,
                        multiple=True,
                        mode=selector.SelectSelectorMode.LIST,
                    )
                ),
                vol.Optional(
                    CONF_PIN,
                    description={
                        "suggested_value": self.config_entry.options.get(CONF_PIN, "")
                    },
                ): str,
            }
        )
        return self.async_show_form(step_id="init", data_schema=data_schema)

    def _bundled_groups(self) -> list[str]:
        import json
        from pathlib import Path

        path = Path(__file__).with_name("ir_codes.json")
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            return []
        return sorted({str(key).split(".", 1)[0] for key in data})
