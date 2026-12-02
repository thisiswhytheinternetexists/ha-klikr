#!/usr/bin/env python3
"""Keep firing the Samsung power frame for a while, so a human can watch the LED."""
import asyncio
import json
import os
import time

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"
HERE = os.path.dirname(os.path.abspath(__file__))
SECONDS = 120


async def main():
    frames = json.load(open(os.path.join(HERE, "extracted", "replay.json")))["tv_pane1.power"]
    c = BleakClient(ADDR, timeout=20.0)
    await c.connect()
    await c.start_notify(FFE1, lambda _c, d: None)
    payload = (frames[0].strip() + "\r\n").encode()

    t0 = time.monotonic()
    n = 0
    while time.monotonic() - t0 < SECONDS:
        n += 1
        for i in range(0, len(payload), 20):
            await c.write_gatt_char(FFE1, payload[i:i + 20], response=True)
            await asyncio.sleep(0.02)
        print(f"{time.monotonic() - t0:5.1f}s burst {n}", flush=True)
        await asyncio.sleep(2.0)
    await c.disconnect()
    print("done", flush=True)


if __name__ == "__main__":
    asyncio.run(main())
