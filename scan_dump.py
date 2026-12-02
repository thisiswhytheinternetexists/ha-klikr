#!/usr/bin/env python3
"""Scan and dump every BLE advertisement, flagging KlikR candidates."""
import asyncio
import sys

from bleak import BleakScanner

FFE0 = "0000ffe0-0000-1000-8000-00805f9b34fb"


async def main(seconds=12.0):
    found = await BleakScanner.discover(timeout=seconds, return_adv=True)
    print(f"{len(found)} devices in {seconds:.0f}s\n")
    for addr, (dev, adv) in found.items():
        suuids = [u.lower() for u in adv.service_uuids]
        name = dev.name or adv.local_name or "?"
        mfr = {k: bytes(v).hex() for k, v in adv.manufacturer_data.items()}
        mark = "  <== FFE0" if FFE0 in suuids else ""
        print(f"{addr}  rssi={adv.rssi:4d}  name={name!r}{mark}")
        if suuids:
            print(f"    services: {suuids}")
        if mfr:
            print(f"    mfr: {mfr}")


if __name__ == "__main__":
    asyncio.run(main(float(sys.argv[1]) if len(sys.argv) > 1 else 12.0))
