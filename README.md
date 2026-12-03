# KlikR KL-001 → Home Assistant

Repurposing an abandoned KlikR KL-001 BLE→IR bridge.

**Status: verified end-to-end on hardware, Home Assistant integration
scaffolded.** The unit toggles a Samsung UE65RU8000 over plain GATT; the
integration in `custom_components/klikr/` drives the same client code that
was smoke-tested against the device. Remaining: install it on a live HA
instance and capture codes with learning mode.

## Answers

1. **Protocol — deduced and confirmed.**
   ASCII lines over a serial-over-BLE bridge: service `0000ffe0`, characteristic
   `0000ffe1` (notify/read/write), no bonding, MTU 23, 20-byte Write Requests.
   Commands: `>bat`, `>ver`, `>pin <code>`, `>irda <waveform>`, `>ss`, `>sr`,
   `>dt`, `>rst `, `>ota`.
   IR frames are a symbolic waveform (`M` carrier, `B` bit timings, `P` pulse
   pairs in carrier cycles, `L` hex payload).
   Detail and evidence: `docs/protocol.md`.

2. **IR codes — partially extractable.**
   No universal database in the APK (that lived on a Parse backend now returning
   HTTP 402). It contains 30 learned TV keys, 8 Apple TV, 13 Roku, plus Java
   generators for three Daikin AC protocols. Extracted to `extracted/`.
   New codes can be captured from the device itself with `>sr`.

3. **Home Assistant — yes, through a proxy.**
   ESP32/RP2040 proxies support active GATT connections (3 slots by default).
   Match on `local_name: "KlickR"` — the unit does not advertise FFE0.
   Implemented: `custom_components/klikr/` (discovery, buttons, remote,
   battery sensor, learning). Design: `docs/home-assistant.md`.

4. **Web page — works straight from file://.**
   Chromium treats `file://` as a secure context, so Web Bluetooth is fully
   available with zero install (verified: API exposed, adapter reachable,
   device chooser opens on a real click). `klikr.html` is a single-file
   learn/replay remote; `bt-check.html` is a one-minute environment check.
   Needs a Chromium browser (Chrome/Edge/Opera) — Firefox/Safari do not
   implement Web Bluetooth.

## Files

```
apks/                      original APKs
work/                      extracted APKs, jadx output, sqlite copies, firmware
extract_ir.py              dumps every embedded IR frame
extracted/ir_codes.json    all frames, per APK + source
extracted/replay.json      newest APK, keyed "<device>.<key>"
klikr_ble.py               BLE client: scan / handshake / replay
send_ir.py                 send one key from replay.json
scan_dump.py               advertisement dump, flags FFE0 devices
klikr.html                 single-file web remote (Web Bluetooth, works from file://)
bt-check.html              Web Bluetooth / file:// environment check
scripts/                   bench probes + ha_client_smoke.py (integration client,
                           run against real hardware without HA installed)
custom_components/klikr/   the Home Assistant integration (self-contained)
custom_components/klikr/brand/  integration icon (from klikr.png)
hacs.json                  Marketplace/HACS manifest
tests/test_protocol.py     22 unit tests for the pure protocol helpers
docs/protocol.md           transport, commands, IR grammar, PIN model, firmware
docs/home-assistant.md     proxy feasibility, ESPHome config, integration docs
docs/publishing.md         Marketplace install and catalog checklist
.venv/                     bleak, for the scripts
```

## Usage

```bash
python3 extract_ir.py                                  # regenerate extracted/
.venv/bin/python klikr_ble.py --scan                   # find the device
.venv/bin/python klikr_ble.py --addr <addr|MAC>        # handshake, battery+version
.venv/bin/python klikr_ble.py --addr <addr> --key tv_pane1.volume up
.venv/bin/python send_ir.py --key tv_pane1.power       # one-key send with timings
python3 klikr_ble.py --dry-run --key tv_pane1.power    # chunking, no radio

open -a "Google Chrome" klikr.html                     # learn & send IR in the browser
```

macOS exposes CoreBluetooth UUIDs; Linux/HA uses the MAC address.

## Home Assistant install

[![Open your Home Assistant instance and open a repository in the Marketplace.](https://my.home-assistant.io/badges/marketplace_repository.svg)](https://my.home-assistant.io/redirect/marketplace_repository/?owner=thisiswhytheinternetexists&repository=ha-klikr&category=integration)

Home Assistant 2026.11 and newer ships the [Marketplace](https://www.home-assistant.io/integrations/marketplace/)
(HACS, built in): Settings → Marketplace → search for "KlikR", or use the badge
above to add this repository as a custom repository. The Marketplace asks you
to connect GitHub the first time.

On Home Assistant 2026.10 or older, add
`https://github.com/thisiswhytheinternetexists/ha-klikr` in HACS as a custom
repository of category *Integration*.

Either way the integration is discovered automatically once the unit
advertises; otherwise add it by MAC address. Optional PIN and the bundled code
sets (tv_pane1 / appletv / roku) are in the integration's Options.

Manual install, no store:

```bash
cp -r custom_components/klikr /path/to/ha/config/custom_components/
```

Restart HA, then Settings → Devices & Services → Add Integration →
"KlikR KL-001".

What you get:

- `remote.<name>` — `remote.send_command` with `tv_pane1.power`, a bare
  `power`, or any learned key; every known key is listed in its attributes.
- one button per known key; learned keys appear as soon as they are captured.
- `sensor.<name>_battery` (mV, diagnostic).
- `klikr.learn` — point the original remote at the KL-001, call the service
  with a key name, press the key; the frame is stored and a button appears.
- `klikr.send_raw` — transmit any waveform directly.

Tests: `.venv/bin/python -m unittest discover -s tests`
Hardware smoke test of the integration's client:
`.venv/bin/python scripts/ha_client_smoke.py tv_pane1.power`

## Bench notes

- Write Request (`response=True`) is mandatory; write-without-response is
  silently ignored.
- The first `>bat` after connecting usually answers `battery=0 mv`; query twice.
- `0: ok [irda]` is a receipt ack, returned even for `>irda ZZZ` — not a
  validation of the waveform.
- `>dt` returns the device clock, which is stuck at `1970/1/1`.
- No PIN is set on this unit, so `>bat` works immediately.

## Open questions

- Whether `>rst ` clears a stored PIN.
- Whether a second connection is refused while one is active.
- Real end-to-end latency through an ESPHome proxy.
