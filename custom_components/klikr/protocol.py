"""Pure helpers for the KlikR serial-over-BLE protocol.

No Home Assistant imports here so the module stays unit-testable. Everything
mirrors behaviour measured on real hardware (docs/protocol.md):

- frames are ASCII lines terminated with CRLF
- writes are 20-byte Write Requests (write-without-response is dropped)
- the first query after connecting often answers ``battery=0 mv`` — retry
- ``0: ok [irda]`` is a receipt ack, returned even for garbage — never a
  validation of the waveform
- a PIN-gated unit answers ``fail pin`` until the correct ``>pin <code>``
- live ``>sr`` captures can carry tokens outside the shipped grammar
  (``C<n>`` measured 2026-12-02) — consume ``>irda`` capture lines verbatim
"""

from __future__ import annotations

import re

CHUNK_SIZE = 20

BATTERY_RE = re.compile(r"battery=(\d+)\s*mv")

# M<carrier> [R<n>] B<timings> P<mark,space> L<hex> [P... L...] [P...]
FRAME_RE = re.compile(
    r"^M\d+(?:\s+R\d+)?"
    r"(?:\s+B\d+(?:,\d+)*)"
    r"(?:\s+P\d+(?:,\d+)*)"
    r"(?:\s+L[0-9A-Fa-f]+)"
    r"(?:\s+P\d+(?:,\d+)*\s+L[0-9A-Fa-f]+)*"
    r"(?:\s+P\d+(?:,\d+)*)?$",
    re.IGNORECASE,
)


class KlikrLineParser:
    """Reassemble GATT notification fragments into CRLF-terminated lines."""

    def __init__(self) -> None:
        self._buffer = bytearray()

    def feed(self, data: bytes) -> list[str]:
        """Consume notification bytes, return any complete lines."""
        self._buffer += data
        lines: list[str] = []
        while (idx := self._buffer.find(b"\r\n")) != -1:
            line = bytes(self._buffer[:idx]).decode("utf-8", "replace")
            del self._buffer[: idx + 2]
            line = line.strip()
            if line:
                lines.append(line)
        return lines

    def clear(self) -> None:
        self._buffer.clear()


def chunks(text: str, size: int = CHUNK_SIZE) -> list[str]:
    """Split a frame into <=MTU-3 byte writes."""
    return [text[i : i + size] for i in range(0, len(text), size)]


def normalize_frame(raw: str) -> str:
    """Strip a stored ``>irda `` prefix and surrounding whitespace."""
    frame = raw.strip()
    if frame.lower().startswith(">irda"):
        frame = frame[len(">irda") :].strip()
    return frame


def validate_frame(frame: str) -> bool:
    """True when *frame* is a syntactically plausible KlikR waveform."""
    return bool(FRAME_RE.match(normalize_frame(frame)))


def parse_battery(lines: list[str]) -> int | None:
    """Return the battery level in mV, ignoring the bogus first ``0`` read."""
    for line in lines:
        if (match := BATTERY_RE.search(line)) and int(match.group(1)) > 0:
            return int(match.group(1))
    return None


def is_pin_failure(lines: list[str]) -> bool:
    return any("fail" in line.lower() and "pin" in line.lower() for line in lines)


def extract_learned_frame(lines: list[str]) -> str | None:
    """Return the waveform from a ``>irda ...`` capture reply, if any.

    Captures are accepted verbatim: live ``>sr`` replies can carry tokens
    outside the APK-derived grammar (measured: ``C<n>``, 2026-12-02), and the
    strict gate silently dropped real captures. ``validate_frame`` remains
    available to callers that want a sanity warning.
    """
    for line in lines:
        if line.lower().startswith(">irda"):
            frame = normalize_frame(line)
            if frame:
                return frame
    return None


def is_learn_error(lines: list[str]) -> bool:
    return any(line.lower().startswith("err") for line in lines)


def resolve_command(codes: dict[str, str], command: str) -> str | None:
    """Return the frame for a command key.

    Accepts ``<device>.<key>`` (exact) or a bare ``<key>`` when it is
    unambiguous across all known codes.
    """
    command = command.strip().lower()
    if command in codes:
        return codes[command]
    matches = [key for key in codes if key.split(".", 1)[-1].strip() == command]
    if len(matches) == 1:
        return codes[matches[0]]
    return None
