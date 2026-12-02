"""Constants for the KlikR integration."""

DOMAIN = "klikr"

CONF_ADDRESS = "address"
CONF_NAME = "name"
CONF_PIN = "pin"
CONF_DEVICES = "devices"

DEFAULT_LEARN_TIMEOUT = 20

BLE_SERVICE_UUID = "0000ffe0-0000-1000-8000-00805f9b34fb"
BLE_CHAR_UUID = "0000ffe1-0000-1000-8000-00805f9b34fb"

SERVICE_LEARN = "learn"
SERVICE_SEND_RAW = "send_raw"

SIGNAL_LEARNED_FORMAT = "{domain}_{entry_id}_learned"

EVENT_LEARNED = f"{DOMAIN}_learned"
ATTR_ENTRY_ID = "entry_id"
ATTR_KEY = "key"
ATTR_FRAME = "frame"
