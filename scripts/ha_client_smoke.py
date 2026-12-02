#!/usr/bin/env python3
"""Smoke-test the integration's KlikrClient against real hardware.

Drives custom_components/klikr/ble.py (the module Home Assistant will use)
without importing homeassistant: the "klikr" package is registered manually
so klikr/__init__.py (which needs HA) is never executed.

Usage: .venv/bin/python scripts/ha_client_smoke.py [command_key]
       e.g. scripts/ha_client_smoke.py tv_pane1.power
"""

from __future__ import annotations

import asyncio
import importlib
import json
import sys
import types
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
PKG_DIR = REPO / "custom_components" / "klikr"
ADDRESS = "6B247441-7AEB-88B1-6877-4AE77124247A"


def load_client_module():
    pkg = types.ModuleType("klikr")
    pkg.__path__ = [str(PKG_DIR)]
    sys.modules["klikr"] = pkg
    importlib.import_module("klikr.const")
    return importlib.import_module("klikr.ble"), importlib.import_module("klikr.protocol")


async def main() -> None:
    command = sys.argv[1] if len(sys.argv) > 1 else "tv_pane1.power"
    ble, protocol = load_client_module()
    codes = json.loads((PKG_DIR / "ir_codes.json").read_text())
    frames = codes[command]
    frame = protocol.normalize_frame(frames[0])
    print(f"command {command!r}: {len(frames)} stored frame(s), "
          f"{len(protocol.chunks('>irda ' + frame))} chunks to send")

    from bleak import BleakScanner

    print("scanning…")
    device = await BleakScanner.find_device_by_address(ADDRESS, timeout=15.0)
    if device is None:
        sys.exit("KlikR not found — is it awake?")
    print(f"found {device.name!r} at {device.address}")

    client = ble.KlikrClient(device)
    await client.connect()
    try:
        battery, version = await client.handshake(pin=None)
        print(f"handshake: battery={battery} mV  version={version}")
        await client.send_ir(frame)
        print(f"sent {command!r}; device receipt-acked "
              f"(ack is receipt-only by design)")
    finally:
        await client.disconnect()
    print("OK")


if __name__ == "__main__":
    asyncio.run(main())
