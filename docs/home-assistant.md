# Home Assistant via Bluetooth Proxy — feasibility and design

Short answer: **yes.** The KL-001 is a conventional BLE 4.0 GATT peripheral
(FFE0/FFE1 UART bridge, no bonding), and ESPHome Bluetooth proxies do proxy
active GATT connections on ESP32 / RP2040-class boards. Nothing about this
device needs a phone-side adapter or advertisement parsing.

**Verified end-to-end on hardware:** connected through a host BLE stack with
MTU 23, handed off `>bat`/`>ver`, and toggled a Samsung UE65RU8000 with
`tv_pane1.power`. The remaining unknowns are proxy-specific (slot count,
latency, caching), not device-specific.

Everything in this document about the device comes from `docs/protocol.md`;
everything about ESPHome comes from the current `bluetooth_proxy` docs.

---

## 1. How the path works

```
HA custom integration
  └─ homeassistant.components.bluetooth.async_ble_device_from_address(..., connectable=True)
       └─ habluetooth picks a proxy (or the local adapter)
            └─ ESPHome bluetooth_proxy, active connection slot
                 └─ GATT connect → write 0000ffe1 / notify 0000ffe1
```

The integration talks bleak to an object that may be a local adapter *or* a
proxy; the same code path serves both. `connectable=True` is the default and
is what selects a proxy that supports connections.

## 2. ESPHome configuration

```yaml
esp32:
  variant: esp32
  framework:
    type: esp-idf          # less RAM than arduino

esp32_ble_tracker:

bluetooth_proxy:
  active: true             # default true on ESP32; explicit is clearer
  cache_services: true     # default; keep it, the device's GATT is static
  connection_slots: 3      # default; 4 is fine on Ethernet boards
```

Current platform support (per ESPHome docs):

| Platform | Active GATT connections |
|---|---|
| ESP32 | yes, `connection_slots` default 3, max 9 (keep ≤5) |
| ESP32-S3/C3/C6/H2 | same ESP32 path (ESP32 BLE tracker) |
| RP2040/RP2350 (Pico W) | yes, 3 slots |
| BK72xx, LN882x | **advertisement only** — cannot route connections |

So an old ESP32 or a Pico W both work. A cheap BK72xx "proxy" stick does not.

## 3. Constraints that actually matter here

1. **Connection slots.** Each proxy has a handful. The integration must
   connect on demand, send, and disconnect — not hold a session open. An IR
   command is a few dozen bytes; a 2–5 s connection is plenty.
2. **Chunking.** The device expects 20-byte writes, and they must be Write
   Requests (`response=True`) — it does not advertise write-without-response and
   silently ignores those writes. A 139-byte Samsung power frame is 7 writes;
   over a proxy expect roughly 0.3–1 s end-to-end per key press. Fine for IR.
3. **Latency vs. IR timing** is not an issue: the device generates the 38 kHz
   waveform itself. HA only ships the ASCII description of the frame.
4. **No state feedback.** `>irda` is answered with `0: ok [irda]`, but the same
   comes back for garbage, so it only means "line received". Expose buttons and
   a last-command sensor; do not model a TV's power state from the bridge.
5. **PIN gate.** If the unit was provisioned by the Android app, it will
   answer `fail pin` until the integration sends the right `>pin`. Put the PIN
   in the config entry, and surface a clear error on `fail pin`.
6. **Proximity.** The proxy has to be within BLE range of the IR blaster, which
   usually means the same room as the TV — not in the network closet.
7. **Service caching.** While iterating on a firmware/behaviour change, set
   `cache_services: false` once; stale cached GATT is a classic red herring.

## 4. Integration — implemented

`custom_components/klikr/` exists now and carries everything above:

```
manifest.json      dependencies ["bluetooth"], matcher local_name "KlickR",
                   requirements bleak-retry-connector, integration_type "device"
const.py           domain, UUIDs, service/signal names
protocol.py        pure helpers: line parser, chunker, frame validation,
                   battery/pin/learn reply classification, command resolution
ble.py             KlikrClient: connect (establish_connection, fallback retry),
                   handshake (>bat retry → >pin gate → >ver), send_ir, learn
runtime.py         per-entry runtime: bundled+learned code store (storage),
                   connect-per-command session, battery/fw callbacks
config_flow.py     bluetooth discovery + manual address + optional PIN step;
                   options flow: PIN, which bundled sets become buttons
__init__.py        setup/unload, service registration (klikr.learn, klikr.send_raw)
button.py          one button per known key (learned keys added live)
remote.py          remote.send_command("<device>.<key>" or bare "<key>")
sensor.py          battery mV, updated during each command's handshake
ir_codes.json      the 50 extracted frames (copied from extracted/replay.json)
translations/      en.json flow strings
```

Verified against hardware with `scripts/ha_client_smoke.py`, which drives the
real `ble.KlikrClient` without Home Assistant: scan → connect → handshake
(battery 3112 mV, v.1.0.17) → `tv_pane1.power` in 7 chunks → disconnect.
The unit test suite (`tests/test_protocol.py`, 20 cases) covers the pure
helpers, including validity of every shipped frame.

Install: copy `custom_components/klikr` into `<config>/custom_components/`,
restart HA, then Settings → Devices → Add Integration → "KlikR KL-001"
(discovered automatically when the unit advertises, or add by MAC).

Entity notes:

- The remote deliberately has **no** `turn_on/turn_off`: the bridge has no
  state and "power" is a toggle — pretending on/off would lie.
- `remote.send_command` accepts `tv_pane1.power` or a bare `power` when
  unambiguous; unknown commands raise an error listing every known key.
- `klikr.learn` stores captures per config entry (HA storage) and a button
  appears immediately. The vendor catalogue is gone, so this is the way to
  grow the library.
- Buttons show as available even when the bridge is out of range: there is no
  state feedback, failures surface on press.

Key implementation notes:

- Use `bleak_retry_connector.establish_connection(..., max_attempts=3)`; BLE
  connects on old modules fail intermittently and HA's docs recommend this.
- Wrap every send in a lock, and disconnect in a `finally` after ~10 s idle.
- `write_gatt_char(CHAR, chunk, response=True)` with 20-byte chunks and a
  20 ms gap reproduces the vendor app (`klikr_ble.py` does this).
- `>ss` re-sends the last frame on the device — useful for "press again"
  semantics and cheaper than retransmitting a long AC frame.
- Learning: `klikr.learn` sends `>sr`, waits for a `>irda` notification,
  repeats until 2–3 identical captures, then stores the frame. This is the only
  way to grow the code library, since the vendor backend is dead.

Entities per device:

- `button.klikr_<room>_power`, `…_volume_up`, … (from `extracted/replay.json`)
- `remote.klikr_<room>` for `remote.send_command`
- `sensor.klikr_<room>_battery`, `sensor.klikr_<room>_firmware`

## 5. Fallback: no custom integration

If you want to avoid writing an integration, an ESP32 running ESPHome
`ble_client` next to the device can do the same job:

```yaml
ble_client:
  - mac_address: AA:BB:CC:DD:EE:FF
    id: klikr

button:
  - platform: template
    name: "TV power"
    on_press:
      - ble_client.ble_write:
          id: klikr
          service_uuid: 0000ffe0-0000-1000-8000-00805f9b34fb
          characteristic_uuid: 0000ffe1-0000-1000-8000-00805f9b34fb
          value: [0x3E, 0x69, ...]   # 20-byte chunks, awkward for long frames
```

This works but is clumsy for frames longer than 20 bytes, gives no `>pin`
handling, and needs YAML edits per key. It is a good bring-up/debug tool,
not the end state.

## 6. Unknowns left on hardware

Resolved by the bench test: the unit advertises continuously as `KlickR`, has no
PIN set, answers at MTU 23, and one 139-byte Samsung frame is enough to toggle a
UE65RU8000 (7 writes, ~1.2 s including the 20 ms pacing).

Still open, all proxy-side:

- Whether `>rst ` clears a stored PIN.
- Whether a second connection is refused while one is active (affects retry
  logic and slot budgeting).
- Real end-to-end latency through a proxy for a 7-chunk frame.
- Whether ESPHome's service cache behaves with this unit's static GATT.

None of these block the design; they tune it.
