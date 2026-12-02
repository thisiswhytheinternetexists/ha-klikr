#!/usr/bin/env python3
"""Probe command/response semantics: >dt, malformed irda, >ver."""
import asyncio

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"


async def main():
    c = BleakClient(ADDR, timeout=20.0)
    await c.connect()
    await c.start_notify(FFE1, lambda _c, d: print("    notify", bytes(d)))

    async def w(text, wait=1.2):
        print("-->", repr(text))
        payload = (text + "\r\n").encode()
        for i in range(0, len(payload), 20):
            await c.write_gatt_char(FFE1, payload[i:i + 20], response=True)
            await asyncio.sleep(0.02)
        await asyncio.sleep(wait)

    for cmd in (">dt", ">irda ZZZ", ">irda M38000 B21,22,1,21,64,1 P170,170 L0E0E040BF P21", ">ver"):
        await w(cmd)
    await c.disconnect()


if __name__ == "__main__":
    asyncio.run(main())
