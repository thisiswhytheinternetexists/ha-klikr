#!/usr/bin/env python3
"""Connect to the KL-001, dump GATT, run the vendor handshake."""
import asyncio
import sys
import time

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"


async def main():
    t0 = time.monotonic()

    def ts():
        return f"{time.monotonic() - t0:6.2f}s"

    def on_notify(_c, data: bytearray):
        print(f"{ts()} notify {len(data):2d}B {bytes(data)!r}")

    client = BleakClient(ADDR, timeout=20.0)
    await client.connect()
    print(f"{ts()} connected, mtu={getattr(client, 'mtu_size', '?')}")

    for svc in client.services:
        print(f"service {svc.uuid}  {svc.description}")
        for ch in svc.characteristics:
            print(f"   char {ch.uuid}  props={','.join(ch.properties)}")

    await client.start_notify(FFE1, on_notify)
    print(f"{ts()} notify enabled")

    for cmd in (">bat", ">ver"):
        print(f"{ts()} --> {cmd!r}")
        await client.write_gatt_char(FFE1, (cmd + "\r\n").encode(), response=False)
        await asyncio.sleep(2.5)

    await client.stop_notify(FFE1)
    await client.disconnect()
    print(f"{ts()} disconnected")


if __name__ == "__main__":
    asyncio.run(main())
