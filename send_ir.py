#!/usr/bin/env python3
"""Send an IR frame from extracted/replay.json to the KL-001."""
import argparse
import asyncio
import json
import os
import sys
import time

from bleak import BleakClient

DEFAULT_ADDR = "6B247441-7AEB-88B1-6877-4AE77124247A"
FFE1 = "0000ffe1-0000-1000-8000-00805f9b34fb"
HERE = os.path.dirname(os.path.abspath(__file__))


async def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--addr", default=DEFAULT_ADDR)
    ap.add_argument("--key", required=True, help="e.g. tv_pane1.power")
    ap.add_argument("--pin", default=None)
    ap.add_argument("--chunk", type=int, default=20)
    ap.add_argument("--gap", type=float, default=0.02)
    args = ap.parse_args()

    table = json.load(open(os.path.join(HERE, "extracted", "replay.json")))
    if args.key not in table:
        sys.exit(f"unknown key; e.g. {sorted(table)[:8]}")
    frames = table[args.key]

    def on_notify(_c, data):
        print(f"    notify {bytes(data)!r}")

    client = BleakClient(args.addr, timeout=20.0)
    await client.connect()
    await client.start_notify(FFE1, on_notify)

    async def send_line(text, wait=0.8):
        payload = (text + "\r\n").encode()
        chunks = [payload[i:i + args.chunk] for i in range(0, len(payload), args.chunk)]
        t0 = time.monotonic()
        for c in chunks:
            await client.write_gatt_char(FFE1, c, response=True)
            await asyncio.sleep(args.gap)
        await asyncio.sleep(wait)
        print(f"  {text[:40]!r}… {len(payload)}B in {len(chunks)} chunks "
              f"({time.monotonic() - t0:.2f}s)")

    print(f"handshake: {args.key}")
    await send_line(">bat", 1.0)
    await send_line(">ver", 1.0)

    for frame in frames:
        print(f"sending frame ({len(frame)}B): {frame[:60]}…")
        await send_line(frame.strip(), 0.5)

    await client.disconnect()


if __name__ == "__main__":
    asyncio.run(main())
