# KlikR KL-001 — wireless protocol, deduced from KlikRNext

Everything below was recovered from the two APKs in `apks/`
(`KlikRnext_0.9.9.1_APKPure.apk`, `KlikRnext_0.985_APKPure.apk`) by decompiling
with jadx (`work/jadx_0991/sources`) and reading the shipped firmware image
(`work/KlickRnext_0.9.9.1_APKPure/assets/KlickR.bin`).

**Verified on hardware**: a KL-001 advertising as `KlickR` (CoreBluetooth UUID
`6B247441-7AEB-88B1-6877-4AE77124247A`) answered `>bat` / `>ver`, acknowledged
IR frames, and `tv_pane1.power` toggled a Samsung UE65RU8000. Points where the
device disagreed with the static reading are flagged **[measured]** and override
the code reading.

Confidence markers: **[obs]** = read directly from code/data, **[inf]** = reasoned
from observed data, **[measured]** = confirmed on the physical device, **[?]** = unknown.

---

## 1. Transport: plain GATT serial bridge

| Item | Value |
|---|---|
| Service | `0000ffe0-0000-1000-8000-00805f9b34fb` **[obs]** |
| Characteristic | `0000ffe1-0000-1000-8000-00805f9b34fb` (write + notify) **[obs]** |
| CCCD | `00002902-…` (notifications enabled once on connect) **[obs]** |
| Secondary service | `0000ffa0` / char `0000ffa3` — "smart button" / RSSI path, not used for IR **[obs]** |
| Pairing / bonding | none; the app never calls `createBond` **[obs]** |
| MTU | 23 (never negotiated); writes are fixed 20-byte chunks **[measured]** |
| Write type | **Write Request (`response=True`) is required.** The characteristic only advertises `write`; `response=False` writes are silently dropped by the host stack and the device never sees them **[measured]**. The app sets `setWriteType(1)`, but the device's UART only answers to acknowledged writes. ~20 ms between chunks **[obs]** |
| Framing | ASCII lines terminated `\r\n`; notifications are reassembled until `\r\n` **[obs]** |

Evidence:
- `work/jadx_0991/sources/com/etek/bluetoothlib/uuid/ServiceUUID.java:7`
- `work/jadx_0991/sources/com/etek/bluetoothlib/uuid/CharacteristicUUID.java:10-13`
- `work/jadx_0991/sources/com/etek/bluetoothlib/bluetooth/XBluetoothGatt.java:314-346`
  (20-byte slice, `setWriteType(1)`)
- `work/jadx_0991/sources/com/etek/bluetoothlib/observer/MainService.java:675-688`
  (CCCD notify enable)
- `work/jadx_0991/sources/com/etek/bluetoothlib/bluetooth/BodyTonerCmdFormater.java`
  (`fetchShell`: splits on CR/LF, tolerates chunk boundaries)

`FFE0/FFE1` is the classic HM-10 / CC254x UART-over-BLE profile, which is
consistent with a 2016-era BLE 4.0 IR bridge and is why the protocol is plain
text rather than a custom binary GATT schema.

There is also a binary framing helper in the vendor library
(`BLTDeviceCommandConstants.java:52,155,164`): `0x55`, 2-byte length, payload,
negated-sum CRC — used for firmware/ISP paths and other Etek devices, **not**
for IR on this product (see §5).

---

## 2. Session protocol (ASCII)

All commands are `>name args\r\n`. Commands observed in code:

| Command | Meaning | Device answer |
|---|---|---|
| `>bat` | battery query | `battery=<n> mv` **[obs in firmware]** |
| `>ver` | firmware version | `v.1.0.17` (version string found in `KlickR.bin`) **[obs]** |
| `>pin <code>` | authenticate (and set, on a fresh device) | `ok pin` / `fail pin` **[obs]** |
| `>irda <waveform>` | transmit one IR frame | `0: ok [irda]` — **receipt ack only** **[measured]** |
| `>ss` | re-send the last IR frame | `0: ok [ss]` **[inf]** — app sends it when the same key is pressed twice (`RoomDetailPresenter.java:685,699`) |
| `>sr` | start IR learning ("start receive") | `>irda <waveform>` on capture, `err` on timeout (`LearningPresenter.java:604,288`) |
| `>dt` | device clock query | `1970/1/1 00:01:05` — RTC is never set **[measured]** |
| `>rst ` | reset (sent after OTA) | — (`UpdateManager.java:246`) |
| `>ota -s=<len> -c=<crc>` | begin firmware update | — (`UpdateUtils.java:84`) |
| `>isp …` | ISP/bootloader sequence | — (`IspUpdate.java:78`) |

### Connect handshake (exactly what the app does)

```
connect → discover services → enable notify on FFE1
  >bat
  ├─ "fail pin"  → >pin <code> → "ok pin" → >bat
  └─ "battery=NNNN mv" → >ver → "v.x.y.z"
```

Evidence: `AddKlikrPresenter.java:414-470` (`startRealConnecet`,
`searchCompleteParse`). The PIN is re-sent on **every** connection, so auth is
per-session, not a one-time pairing.

Replies are `<n>: ok [<command>]`, but the code is not a validation result:
`>irda ZZZ` returns exactly `0: ok [irda]`. It means "line received", nothing
more — do not use it to confirm that a waveform was emitted or understood
**[measured]**.

### The PIN is derived from the owner's e-mail

`HomeActivity.java:133-145` computes the PIN as the first 6 characters of
`String.valueOf(email.hashCode())` and writes it to the device. Consequences:

- A device that was provisioned by someone else will answer `fail pin` and
  refuse IR commands until you know that code.
- A factory-fresh device accepts and stores whatever `>pin` you send; if you
  never send one, it stays open.
- The advertisement carries a "PIN set" flag (see §3), so a scanner can tell
  before connecting.

Recovery options if the PIN is lost: (a) ask the previous owner / check the
app's `deviceInfo` SharedPreferences, (b) find the reset path in firmware,
(c) reflash `KlickR.bin` over `>ota`/ISP. All untested.

---

## 3. Advertisement payload

Measured on the device:

```
name: "KlickR"
manufacturer data, company 0x19B5:  91 be 7c 08  4b 6c 69 63 6b 52  00
                                    └ header ┘   "KlickR"           └ pad
service UUIDs: none advertised
```

Two consequences:

- The app's parser (`NewDeviceDataSource.java:22-131`) assumes
  `[6-byte MAC][name][pin_flag]`, which does **not** match this payload — it was
  written for a different product family. Do not use it. The trailing `00` is
  the only candidate pin flag, and it reads as "no PIN", consistent with the
  unit answering `>bat` immediately.
- **Home Assistant cannot discover this device by service UUID**, because FFE0
  is not in the advertisement. The integration must match on
  `local_name: "KlickR"` and/or a manual address entry.

---

## 4. IR waveform grammar

```
>irda M<carrier> [R<n>] B<a,b,c,a,d,c> P<mark>,<space> L<HEX>
      [P<mark>,<space> L<HEX> ...] [P<mark>,<space>]
```

| Token | Meaning | Status |
|---|---|---|
| `M<int>` | carrier frequency in Hz — observed 38095, 38186, 38554, 38647, 38929 (measured ~38 kHz) | **[obs]** |
| `R<int>` | repeat count (only `R1` seen, on one learned code) | **[inf]** |
| `B` | six integers: bit-timing triplets `mark, space0, ? , mark, space1, ?` (third/sixth are always 1) | **[inf]** |
| `P` | one or more `mark,space` pairs — header, inter-block gaps, trailing gap | **[inf]** |
| `L` | bit payload as hex, MSB-first, 4 bits per nibble | **[obs]** length varies by protocol |

**Units are carrier periods.** Check against a Roku frame at `M38554`:
`P341,172` → 341/38554 = 8.85 ms mark, 172/38554 = 4.46 ms space; `B19,22,1,19,65,1`
→ 0.49 ms / 0.57 ms / 1.69 ms — i.e. NEC's 9 ms/4.5 ms header, 560 µs mark,
560/1690 µs spaces. The Apple TV frames decode the same way (347/38554 = 9.00 ms,
174/38554 = 4.51 ms).

The firmware itself formats these fields, which confirms the token set
(`strings KlickR.bin`):

```
">%s "     command name
"M%d "     carrier
"R%d "     repeat
"%d,%d,%d,"  numeric triplets (B payload)
"%02X"     hex (L payload)
```

Worked example (`extracted/replay.json`, `roku.key_menu`):

```
>irda M38554 B19,22,1,19,65,1 P341,172 L0BEEF00FF P19,1308,340,87,18
        │        │                    │         │        └ trailing gap
        │        │                    │         └ payload 0xBEEF00FF
        │        │                    └ header 341/172 ticks
        │        └ bit timings
        └ 38.554 kHz
```

32-bit protocols show up as 9 hex nibbles with a leading `0`
(`0BEEF00FF`, `0EE870274`); whether that nibble is padding or a 4-bit prefix is
unresolved **[?]**. It does not matter for replay.

**Measured:** `tv_pane1.power` (`0070702FD`) toggled a Samsung UE65RU8000, so the
leading nibble is handled by the firmware and the Roku/Apple/Samsung sets in
`extracted/` are directly replayable. The `0707…` payload is the on-air bit
order of the standard Samsung `E0E0 40 BF` power code (`0x07` reversed = `0xE0`,
`0x02`→`0x40`, `0xFD`→`0xBF`).

### Amendment (2026-12-02, measured live): captures can exceed this grammar

A fresh `>sr` capture observed via the web remote began:

    >irda M38095 B20,21,1,20,64,1 P170,170 L0070758A7 P20,1790,169,170 C30 P…

`C<n>` is not among the tokens above, absent from the firmware's format
strings, and absent from every app-stored frame; the line was longer than this
fragment (the capturing UI truncated it at the time — full-line capture
pending the next learn). Semantics unknown **[?]**.

Rule for every client: this grammar describes what the *app* stored, not what
the *device* emits. Never gate on it when consuming `>sr` output — accept
`>irda` capture lines verbatim, store them verbatim, replay them verbatim.
It remains useful as a sanity check for frames extracted from the app's
databases. The Python gates (`extract_learned_frame`, `ble.py:send_ir`,
`runtime.py:send_frame`, the `send_raw` service handler) shipped with this
exact bug and were relaxed the same day, after the fix was confirmed
end-to-end on the web remote: accept or warn, never block.

---

## 5. Firmware image in the APK

`assets/KlickR.bin` — 28,028 bytes, identical in both APK versions
(md5 `c9c04ae42e0762b60bab61ed8429c07c`, sha256
`6314e71134d85563a7bdce356df141397659754051477313c5b016be1a3923dc`).
`assets/test.bin` is the same image plus a few hundred bytes of trailing data.

- Version string `v.1.0.17`, ARM/Thumb vector table, command-parser strings:
  `battery=%u mv`, `irda`, `pin`, `ver`, `sr`, `ss`, `bat`, `dt`, `ok`,
  `ota`, `generial failure` (sic).
- This is the application image the app uses for OTA (`>ota -s=… -c=…`, then
  `>rst `). It is therefore both a liability (bad flash = brick) and an asset:
  it is the exact parser we are talking to, and a candidate for patching out
  the PIN check later.

---

## 6. What the app does *not* contain

| Thing | Status |
|---|---|
| Universal brand/model IR database | **Not in APK.** `t_irda` and `t_ir_machine` are empty in both versions; rows were fetched from a Parse/Back4App backend at runtime. That backend now returns `402 This application has exceeded the plan's limits and payment is required.` |
| Built-in command sets | 30 learned TV keys (`t_temp_tv`), 8 Apple TV, 13 Roku (`assets/appletv.json`, `assets/roku.json`) |
| Air-conditioner codes | Generated in Java for three Daikin protocols (`AirConTools.java`, `airType` 100/101/102); no other brands |
| Learning | Works offline on-device: `>sr`, press a button on the original remote, device returns a `>irda` frame |

Total embedded frames: 144 across both APK versions, 0 malformed
(`python3 extract_ir.py`). The newest APK yields 51 command entries
(50 unique key names — Roku has two `key_left` entries) in
`extracted/replay.json`.

The dead backend is why the app is useless today even for devices it used to
support: it cannot download a remote profile, and there is no bundled fallback
beyond the handful above.
