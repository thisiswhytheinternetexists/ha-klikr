#!/usr/bin/env python3
"""Handshake probe v2: try write-with-response, inspect descriptors."""
import asyncio
import time

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"


async def main():
    t0 = time.monotonic()

    def ts():
        return f"{time.monotonic() - t0:6.2f}s"

    got = []

    def on_notify(_c, data: bytearray):
        got.append(bytes(data))
        print(f"{ts()} notify {len(data):2d}B {bytes(data)!r}")

    client = BleakClient(ADDR, timeout=20.0)
    await client.connect()
    print(f"{ts()} connected mtu={client.mtu_size}")

    for svc in client.services:
        for ch in svc.characteristics:
            print(f"char {ch.uuid} props={ch.properties}")
            for d in ch.descriptors:
                print(f"   desc {d.uuid}")

    await client.start_notify(FFE1, on_notify)
    print(f"{ts()} notify enabled")

    for resp in (True, False):
        for cmd in (">bat", ">ver"):
            payload = (cmd + "\r\n").encode()
            try:
                print(f"{ts()} --> {cmd!r} response={resp}")
                await client.write_gatt_char(FFE1, payload, response=resp)
            except Exception as e:
                print(f"{ts()} write failed: {e!r}")
            await asyncio.sleep(1.5)

    # read characteristic value (some firmwares answer synchronously here)
    try:
        val = await client.read_gatt_char(FFE1)
        print(f"{ts()} read FFE1 -> {bytes(val)!r}")
    except Exception as e:
        print(f"{ts()} read failed: {e!r}")

    print(f"{ts()} total notifications: {len(got)}")
    await client.disconnect()


if __name__ == "__main__":
    asyncio.run(main())
