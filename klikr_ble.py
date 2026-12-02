#!/usr/bin/env python3
"""KlikR KL-001 BLE client / protocol probe.

Speaking to the device is plain ASCII over a serial-over-BLE bridge:

    service 0000ffe0-0000-1000-8000-00805f9b34fb
    char    0000ffe1-0000-1000-8000-00805f9b34fb   (write + notify)

Frames are "\\r\\n"-terminated; writes must be split into 20-byte chunks because
the stock app never negotiates an MTU. They must be Write Requests
(response=True): the characteristic does not advertise write-without-response
and the device silently ignores those writes.

Examples
--------
  # list nearby devices that expose the FFE0 service
  python klikr_ble.py --scan

  # handshake only (battery + firmware version), Linux/macOS
  python klikr_ble.py --addr <MAC-or-CoreBluetooth-UUID> --pin 123456

  # replay an extracted key
  python klikr_ble.py --addr ... --key roku.key_ok

  # replay an arbitrary frame, without a radio (prints the chunks)
  python klikr_ble.py --dry-run --cmd ">irda M38554 B19,22,1,19,65,1 P341,172 L0BEEF00FF P19,1308,340,87,18"

Notes
-----
* macOS exposes CoreBluetooth UUIDs, not MAC addresses; Home Assistant on Linux
  uses the real MAC.
* If the device already holds a PIN (set by the Android app from the owner's
  email hash) every command answers "fail pin" until you send >pin <code>.
"""
from __future__ import annotations

import argparse
import asyncio
import json
import os
import sys
import time

SERVICE_UUID = "0000ffe0-0000-1000-8000-00805f9b34fb"
CHAR_UUID = "0000ffe1-0000-1000-8000-00805f9b34fb"
CHUNK = 20
CHUNK_GAP = 0.02  # seconds; matches the app's ~20 ms write pacing
HERE = os.path.dirname(os.path.abspath(__file__))


class KlikrProtocol:
    """Chunking + line assembly, radio-free and unit-testable."""

    def __init__(self, chunk: int = CHUNK):
        self.chunk = chunk
        self.buf = bytearray()

    @staticmethod
    def frame(text: str) -> bytes:
        text = text.strip()
        if not text.startswith(">"):
            raise ValueError(f"not a KlikR command: {text!r}")
        return text.encode("ascii") + b"\r\n"

    def chunks(self, text: str):
        data = self.frame(text)
        return [data[i : i + self.chunk] for i in range(0, len(data), self.chunk)]

    def feed(self, data: bytes):
        """Return complete '\\r\\n' terminated lines (notifications may split)."""
        self.buf.extend(data)
        lines = []
        while b"\r\n" in self.buf:
            line, _, rest = bytes(self.buf).partition(b"\r\n")
            self.buf = bytearray(rest)
            lines.append(line.decode("ascii", "replace"))
        return lines


class KlikrClient:
    def __init__(self, addr: str, pin: str | None = None, verbose: bool = True):
        self.addr = addr
        self.pin = pin
        self.verbose = verbose
        self.proto = KlikrProtocol()
        self.lines: asyncio.Queue[str] = asyncio.Queue()
        self._client = None

    def log(self, *a):
        if self.verbose:
            print(*a, file=sys.stderr)

    async def __aenter__(self):
        from bleak import BleakClient

        self._client = BleakClient(self.addr, timeout=20.0)
        await self._client.connect()
        await self._client.start_notify(CHAR_UUID, self._on_notify)
        self.log(f"connected to {self.addr}")
        return self

    async def __aexit__(self, *exc):
        if self._client:
            try:
                await self._client.stop_notify(CHAR_UUID)
            except Exception:
                pass
            await self._client.disconnect()

    def _on_notify(self, _char, data: bytearray):
        for line in self.proto.feed(bytes(data)):
            self.log("<<", line)
            self.lines.put_nowait(line)

    async def send(self, text: str, wait: float = 1.0) -> list[str]:
        """Write one frame in 20-byte chunks, then collect replies for `wait` s."""
        chunks = self.proto.chunks(text)
        for i, chunk in enumerate(chunks):
            await self._client.write_gatt_char(CHAR_UUID, chunk, response=True)
            if i + 1 < len(chunks):
                await asyncio.sleep(CHUNK_GAP)
        replies = []
        deadline = time.monotonic() + wait
        while True:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                break
            try:
                replies.append(await asyncio.wait_for(self.lines.get(), remaining))
            except asyncio.TimeoutError:
                break
        return replies

    async def handshake(self) -> tuple[str | None, str | None]:
        """battery -> optional pin -> version, mirroring AddKlikrPresenter.

        The first >bat after connecting often answers "battery=0 mv"; retry.
        """
        battery = None
        version = None
        for _ in range(3):
            replies = await self.send(">bat", wait=1.2)
            if any("fail" in l and "pin" in l for l in replies):
                if not self.pin:
                    raise RuntimeError(
                        "device asks for a PIN; pass --pin (the code the Android app set, "
                        "derived from the owner's email hash)"
                    )
                ok = await self.send(f">pin {self.pin}", wait=1.2)
                if not any("ok" in l for l in ok):
                    raise RuntimeError(f"PIN rejected: {ok}")
                continue
            for line in replies:
                if "battery=" in line:
                    battery = line.split("battery=")[1].split()[0]
            if battery and battery != "0":
                break
        ver = await self.send(">ver", wait=1.2)
        for line in ver:
            if "v." in line:
                version = line.strip()
        return battery, version


def load_key(key: str) -> list[str]:
    with open(os.path.join(HERE, "extracted", "replay.json")) as fh:
        table = json.load(fh)
    if key not in table:
        raise SystemExit(f"unknown key {key!r}; {len(table)} available, e.g. {list(table)[:5]}")
    return table[key]


async def scan(seconds: float = 8.0):
    from bleak import BleakScanner

    print(f"scanning {seconds:.0f}s for service {SERVICE_UUID} ...")
    found = await BleakScanner.discover(timeout=seconds, return_adv=True)
    for addr, (dev, adv) in found.items():
        if SERVICE_UUID in [u.lower() for u in adv.service_uuids]:
            print(f"{addr}  {dev.name or '?'}  rssi={adv.rssi}")


async def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--addr", help="BLE address (Linux MAC / macOS CoreBluetooth UUID)")
    ap.add_argument("--pin", help="device PIN, if one was set")
    ap.add_argument("--key", help="key from extracted/replay.json, e.g. roku.key_ok")
    ap.add_argument("--cmd", help="raw frame starting with '>irda ...'")
    ap.add_argument("--scan", action="store_true", help="scan for FFE0 devices and exit")
    ap.add_argument("--dry-run", action="store_true", help="print 20-byte chunks, no radio")
    ap.add_argument("--repeat", type=int, default=1, help="send the frame N times")
    args = ap.parse_args()

    frames: list[str] = []
    if args.key:
        frames += load_key(args.key)
    if args.cmd:
        frames.append(args.cmd)

    if args.dry_run:
        proto = KlikrProtocol()
        for frame in frames or [">bat", ">ver"]:
            print(f"frame {frame.strip()!r} -> {len(proto.frame(frame))} bytes")
            for i, chunk in enumerate(proto.chunks(frame)):
                print(f"  [{i:02d}] {len(chunk):2d} {chunk!r}")
        return 0

    if args.scan:
        await scan()
        return 0

    if not args.addr:
        ap.error("--addr is required unless --scan/--dry-run")
    if not frames:
        frames = []  # handshake only

    async with KlikrClient(args.addr, args.pin) as client:
        battery, version = await client.handshake()
        print(f"battery={battery} version={version}")
        for frame in frames:
            for _ in range(args.repeat):
                replies = await client.send(frame, wait=1.0)
                if replies:
                    print("reply:", " | ".join(replies))
    return 0


if __name__ == "__main__":
    try:
        sys.exit(asyncio.run(main()))
    except KeyboardInterrupt:
        sys.exit(130)
