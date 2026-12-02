#!/usr/bin/env python3
"""Extract every IR command embedded in the KlikRNext APKs.

Sources:
  * assets/klikr.mp4  -> actually a SQLite DB; table t_temp_tv holds a learned TV keymap
  * assets/appletv.json / assets/roku.json -> bundled key maps ("learnList")
  * com/vandenheste/klikr/aircon/AirConTools.java -> generators for 3 Daikin protocols
    (not extracted here; ported to Python in the protocol doc / integration)

Output: extracted/ir_codes.json
"""
import json
import os
import sqlite3
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.join(ROOT, "work")
VERSIONS = ["KlikRnext_0.985_APKPure", "KlikRnext_0.9.9.1_APKPure"]  # oldest -> newest


def norm(cmd: str) -> str:
    cmd = cmd.replace("\r", "").replace("\n", " ").strip()
    return " ".join(cmd.split())


def split_cmds(study_cmd: str):
    """One study_cmd may hold several full frames separated by ';'."""
    out = []
    for part in (study_cmd or "").split(";"):
        part = norm(part)
        if part.startswith(">irda"):
            out.append(part + "\r\n")
    return out


def db_commands(version: str):
    db_path = os.path.join(WORK, version, "assets", "klikr.mp4")
    if not os.path.exists(db_path):
        return []
    tmp = os.path.join(WORK, version, "klikr.sqlite")
    if not os.path.exists(tmp):
        import shutil

        shutil.copyfile(db_path, tmp)
    con = sqlite3.connect(tmp)
    rows = con.execute(
        "select key_code, key_name, study_cmd from t_temp_tv where study_cmd is not null and study_cmd != '' order by key_code"
    ).fetchall()
    con.close()
    return [
        {"key_code": kc, "key_name": name, "commands": split_cmds(cmd)}
        for kc, name, cmd in rows
        if split_cmds(cmd)
    ]


def json_commands(version: str, asset: str):
    path = os.path.join(WORK, version, "assets", asset)
    if not os.path.exists(path):
        return []
    with open(path, encoding="utf-8-sig") as fh:
        data = json.load(fh)
    out = []
    for item in data.get("learnList", []):
        cmds = split_cmds(item.get("study_cmd", ""))
        if cmds:
            out.append(
                {
                    "key_code": item.get("key_code"),
                    "key_name": item.get("key_name"),
                    "commands": cmds,
                }
            )
    return out


def main():
    devices = []
    for version in VERSIONS:
        for dev_id, source, items in [
            ("tv_pane1", "klikr.mp4:t_temp_tv", db_commands(version)),
            ("appletv", "assets/appletv.json", json_commands(version, "appletv.json")),
            ("roku", "assets/roku.json", json_commands(version, "roku.json")),
        ]:
            if not items:
                continue
            devices.append(
                {
                    "device": dev_id,
                    "apk": version,
                    "source": source,
                    "key_count": len(items),
                    "commands": items,
                }
            )

    out_dir = os.path.join(ROOT, "extracted")
    os.makedirs(out_dir, exist_ok=True)
    payload = {
        "format": ">irda ASCII frames as written to GATT 0000ffe1",
        "devices": devices,
    }
    with open(os.path.join(out_dir, "ir_codes.json"), "w") as fh:
        json.dump(payload, fh, indent=1)
        fh.write("\n")

    # human readable summary + flat replay file keyed by "<device>.<key>"
    # built from the newest APK only, so renamed keys don't duplicate
    newest = VERSIONS[-1]
    flat = {}
    for dev in devices:
        if dev["apk"] != newest:
            continue
        for item in dev["commands"]:
            name = item["key_name"] or str(item["key_code"])
            key = f'{dev["device"]}.{name}'
            flat[key] = item["commands"]
    with open(os.path.join(out_dir, "replay.json"), "w") as fh:
        json.dump(flat, fh, indent=1)
        fh.write("\n")

    for dev in devices:
        print(
            f'{dev["apk"][:20]:22s} {dev["device"]:9s} {dev["key_count"]:3d} keys  {dev["source"]}'
        )
        for item in dev["commands"][:3]:
            print(f'    {item["key_name"]:24s} {item["commands"][0][:70]}...')

    # sanity check: every frame must be tokenizable as >irda M… / B… / P… / L…
    bad = []
    frames = 0
    carriers = set()
    for dev in devices:
        for item in dev["commands"]:
            for cmd in item["commands"]:
                frames += 1
                toks = cmd.strip().split()
                if not toks or toks[0] != ">irda" or not toks[1].startswith("M"):
                    bad.append(cmd)
                    continue
                carriers.add(toks[1])
                for tok in toks[2:]:
                    if tok[0] == "L":
                        ok = bool(tok[1:]) and all(c in "0123456789ABCDEFabcdef" for c in tok[1:])
                    elif tok[0] in "BPR":
                        ok = tok[1:].replace(",", "").isdigit()
                    else:
                        ok = False
                    if not ok:
                        bad.append(cmd)
                        break
    print(f"\nframes={frames} carriers={sorted(carriers)} malformed={len(bad)}")
    for cmd in bad[:5]:
        print("  BAD:", cmd)
    print(f"\nwrote {len(flat)} unique key bindings -> extracted/replay.json")


if __name__ == "__main__":
    sys.exit(main())
