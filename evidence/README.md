# Evidence — what this folder holds and where it came from

Everything here was recovered from `KlikRnext_0.9.9.1_APKPure.apk`
(vendor app, fetched from APKPure) by static analysis in December 2026.
The analysis itself, with per-claim evidence references, lives in
`../docs/protocol.md`.

## decompiled/ — first-party source only

```
com/etek/bluetoothlib/    the BLE stack the app talks to: service/characteristic
                          UUIDs, 20-byte chunked writes, CCCD setup, the scan
                          and connect state machine, PIN handling
com/vandenheste/klikr/    the app: command vocabulary (">bat", ">irda", ...),
                          handshake sequencing, learning mode flow, Daikin AC
                          frame generators, IR code database helpers
```

These are the only two packages in the APK written by the vendor. The rest
of the jadx output (~20 MB: `facebook/`, `google/`, `parse/`, `alibaba/`,
`squareup/`, `nineoldandroids/`, `zhy/`, support libraries) was third-party
SDK code and was deliberately not kept. Generated files (`R.java`,
`BuildConfig.java`) were dropped too. Decompiled with jadx; formatting is
jadx's, not the vendor's.

## assets/ — extracted from the APK verbatim

| file     | what it is                                                     |
|----------|----------------------------------------------------------------|
| `KlickR.bin` | firmware image v1.0.17, the unit's own firmware — a protocol oracle (`strings` exposes the command set) and the OTA/bricking reference |
| `klikr.mp4` | not a video: a SQLite database, `t_temp_tv` holds 30 learned TV IR codes; parsed into `../extracted/ir_codes.json` |
| `appletv.json` | 8 Apple TV IR commands (raw `>irda` frames)               |
| `roku.json`   | 13 Roku IR commands                                        |
| `test.bin`    | second .bin image, purpose unknown, differs from KlickR.bin; kept for completeness |

## AndroidManifest.xml

Decoded with apktool — permissions, exported components, service
declarations for the app.

## Legal note

Deccompiled vendor code, the firmware image, and the embedded database are
proprietary material kept here for interoperability research on hardware
its owner abandoned. Fine for a private repository; think twice before
publishing.
