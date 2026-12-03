"""Unit tests for the pure protocol module (no Home Assistant needed).

Run:  .venv/bin/python -m unittest discover -s tests -v
"""

from __future__ import annotations

import importlib.util
import json
import unittest
from pathlib import Path

# Load protocol.py by path: importing the klikr *package* would pull in
# homeassistant, which is not installed in the development venv.
REPO = Path(__file__).resolve().parent.parent
_spec = importlib.util.spec_from_file_location(
    "klikr_protocol", REPO / "custom_components" / "klikr" / "protocol.py"
)
assert _spec is not None and _spec.loader is not None
protocol = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(protocol)

KlikrLineParser = protocol.KlikrLineParser
chunks = protocol.chunks
extract_learned_frame = protocol.extract_learned_frame
is_learn_error = protocol.is_learn_error
is_pin_failure = protocol.is_pin_failure
normalize_frame = protocol.normalize_frame
parse_battery = protocol.parse_battery
resolve_command = protocol.resolve_command
validate_frame = protocol.validate_frame

CODES = json.loads((REPO / "custom_components" / "klikr" / "ir_codes.json").read_text())


class LineParserTests(unittest.TestCase):
    def test_split_notification(self) -> None:
        parser = KlikrLineParser()
        self.assertEqual(parser.feed(b"\nbattery=3100 m"), [])
        self.assertEqual(parser.feed(b"v\r\n"), ["battery=3100 mv"])

    def test_multiple_lines_in_one_notification(self) -> None:
        parser = KlikrLineParser()
        lines = parser.feed(b">ok pin\r\nbattery=3024 mv\r\n")
        self.assertEqual(lines, [">ok pin", "battery=3024 mv"])

    def test_empty_lines_ignored(self) -> None:
        parser = KlikrLineParser()
        self.assertEqual(parser.feed(b"\r\n\r\n0: ok [irda]\r\n"), ["0: ok [irda]"])

    def test_clear(self) -> None:
        parser = KlikrLineParser()
        parser.feed(b"partial with no termina")
        parser.clear()
        # buffer is empty: the next fragment completes a line on its own
        self.assertEqual(parser.feed(b"new line\r\n"), ["new line"])


class ChunkTests(unittest.TestCase):
    def test_sizes(self) -> None:
        text = ">irda M38186 B21,22,1,21,64,1 P170,171 L0070702FD P21\r\n"
        parts = chunks(text)
        self.assertEqual("".join(parts), text)
        self.assertTrue(all(len(p) == 20 for p in parts[:-1]))
        self.assertLessEqual(len(parts[-1]), 20)
        self.assertEqual(len(parts), -(-len(text) // 20))

    def test_short(self) -> None:
        self.assertEqual(chunks(">bat\r\n"), [">bat\r\n"])


class FrameTests(unittest.TestCase):
    def test_normalize_strips_prefix(self) -> None:
        self.assertEqual(normalize_frame(">irda M1 B2 L3"), "M1 B2 L3")

    def test_validate_rejects_garbage(self) -> None:
        self.assertFalse(validate_frame("ZZZ"))
        self.assertFalse(validate_frame(""))
        self.assertFalse(validate_frame(">irda M38186 B21 Lxyz"))

    def test_validate_accepts_minimal(self) -> None:
        self.assertTrue(validate_frame("M38000 B1,2,1,1,2,1 P1,2 L0AB P1"))

    def test_all_shipped_frames_valid(self) -> None:
        for key, frames in CODES.items():
            for frame in frames:
                self.assertTrue(validate_frame(frame), f"{key}: {frame[:60]}...")


class ReplyTests(unittest.TestCase):
    def test_battery_skips_bogus_zero(self) -> None:
        self.assertEqual(parse_battery(["battery=0 mv"]), None)
        self.assertEqual(parse_battery(["battery=0 mv", "battery=3085 mv"]), 3085)
        self.assertEqual(parse_battery(["unrelated"]), None)

    def test_pin_failure(self) -> None:
        self.assertTrue(is_pin_failure(["fail pin"]))
        self.assertFalse(is_pin_failure(["battery=3085 mv"]))

    def test_learned_frame(self) -> None:
        lines = ["0: ok [irda]", ">irda M38186 B21,22,1,21,64,1 P170,171 L0070702FD P21"]
        self.assertEqual(
            extract_learned_frame(lines),
            "M38186 B21,22,1,21,64,1 P170,171 L0070702FD P21",
        )

    def test_learned_frame_nonstandard_token(self) -> None:
        # Measured on hardware 2026-12-02: live captures carry C<n> tokens
        # that are absent from the APK-derived grammar — accept verbatim.
        capture = (
            ">irda M38095 B20,21,1,20,64,1 P170,170 L0070758A7 "
            "P20,1790,169,170 C30 P21,1790,169,170"
        )
        self.assertEqual(
            extract_learned_frame(["0: ok [irda]", capture]),
            "M38095 B20,21,1,20,64,1 P170,170 L0070758A7 "
            "P20,1790,169,170 C30 P21,1790,169,170",
        )

    def test_learned_frame_ignores_ack_and_empty_payload(self) -> None:
        self.assertIsNone(extract_learned_frame(["0: ok [irda]"]))
        self.assertIsNone(extract_learned_frame([">irda"]))
        self.assertIsNone(
            extract_learned_frame(["M38186 B21,22,1,21,64,1 P170,171 L0070702FD P21"])
        )
        # an empty-payload line must not shadow a later real capture
        self.assertEqual(
            extract_learned_frame([">irda", ">irda M1 B2 L3"]), "M1 B2 L3"
        )

    def test_learn_error(self) -> None:
        self.assertTrue(is_learn_error(["err"]))
        self.assertFalse(is_learn_error(["0: ok [irda]"]))


class ResolveTests(unittest.TestCase):
    def setUp(self) -> None:
        self.codes = {
            "tv_pane1.power": "M1 B1 L11",
            "appletv.menu": "M1 B1 L22",
            "learned.power": "M1 B1 L33",
        }

    def test_exact(self) -> None:
        self.assertEqual(resolve_command(self.codes, "tv_pane1.power"), "M1 B1 L11")

    def test_case_and_whitespace(self) -> None:
        self.assertEqual(resolve_command(self.codes, " TV_Pane1.Power "), "M1 B1 L11")

    def test_ambiguous_bare_name(self) -> None:
        self.assertIsNone(resolve_command(self.codes, "power"))

    def test_unambiguous_bare_name(self) -> None:
        self.assertEqual(resolve_command(self.codes, "menu"), "M1 B1 L22")

    def test_unknown(self) -> None:
        self.assertIsNone(resolve_command(self.codes, "nope"))

    def test_real_codeset_resolve(self) -> None:
        flat = {k: v[0] for k, v in CODES.items()}
        self.assertIsNotNone(resolve_command(flat, "tv_pane1.volume up"))


if __name__ == "__main__":
    unittest.main()
