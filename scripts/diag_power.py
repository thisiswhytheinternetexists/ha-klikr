#!/usr/bin/env python3
"""Diagnostic: battery under idle, then re-send the Samsung power frame twice."""
import asyncio
import json
import os
import time

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"
HERE = os.path.dirname(os.path.abspath(__file__))


async def main():
    frames = json.load(open(os.path.join(HERE, "extracted", "replay.json")))["tv_pane1.power"]
    replies = []

    def on_notify(_c, d):
        replies.append(bytes(d))
        print(f"    notify {bytes(d)!r}")

    c = BleakClient(ADDR, timeout=20.0)
    await c.connect()
    await c.start_notify(FFE1, on_notify)

    async def w(text, wait=1.0):
        payload = (text + "\r\n").encode()
        for i in range(0, len(payload), 20):
            await c.write_gatt_char(FFE1, payload[i:i + 20], response=True)
            await asyncio.sleep(0.02)
        await asyncio.sleep(wait)

    print("battery, idle:")
    for _ in range(3):
        await w(">bat", 1.0)
        await asyncio.sleep(1.0)

    print("\npower frame, transmission 1:")
    await w(frames[0].strip(), 0.6)
    print("power frame, transmission 2 (0.6 s later):")
    await w(frames[0].strip(), 0.6)

    print("\nbattery, right after IR:")
    await w(">bat", 1.0)

    await c.disconnect()


if __name__ == "__main__":
    asyncio.run(main())
