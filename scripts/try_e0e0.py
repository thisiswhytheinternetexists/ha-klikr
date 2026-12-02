#!/usr/bin/env python3
"""Try the Samsung power code with the on-air bit order (E0E0 40 BF)."""
import asyncio

from bleak import BleakClient

ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"

# Samsung: 38 kHz, 4.5/4.5 ms header, 560 us mark, 560/1690 us spaces.
# Payload written as the on-air code 0xE0E0 40 BF (power), 3 repeats.
FRAME = (
    ">irda M38000 B21,22,1,21,64,1 "
    "P170,170 L0E0E040BF P21,1786,170,170 L0E0E040BF P21,1787,170,170 L0E0E040BF P21"
)


async def main():
    c = BleakClient(ADDR, timeout=20.0)
    await c.connect()
    await c.start_notify(FFE1, lambda _c, d: print("    notify", bytes(d)))

    async def w(text, wait=0.7):
        payload = (text + "\r\n").encode()
        for i in range(0, len(payload), 20):
            await c.write_gatt_char(FFE1, payload[i:i + 20], response=True)
            await asyncio.sleep(0.02)
        await asyncio.sleep(wait)

    await w(">bat", 0.8)
    for n in range(6):
        print(f"burst {n + 1}/6")
        await w(FRAME, 0.9)
    await c.disconnect()


if __name__ == "__main__":
    asyncio.run(main())
