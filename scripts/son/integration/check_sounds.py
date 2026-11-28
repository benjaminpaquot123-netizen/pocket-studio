"""Check prepared sound files listed in a manifest (docs/sons/integration/<family>.json).

Each WAV must be float32 48 kHz, free of NaN/Inf, not silent, peak <= -1 dBFS, plausible duration,
and match the manifest (duration, peak). Usage: python3 -I scripts/son/integration/check_sounds.py <manifest>
"""
import json
import os
import struct
import sys

import numpy as np


def read_wav(path):
    with open(path, "rb") as f:
        b = f.read()
    assert b[:4] == b"RIFF" and b[8:12] == b"WAVE", "not a RIFF/WAVE file"
    i, fmt, data = 12, None, None
    while i + 8 <= len(b):
        cid, size = b[i:i + 4], struct.unpack("<I", b[i + 4:i + 8])[0]
        body = b[i + 8:i + 8 + size]
        if cid == b"fmt ":
            fmt = struct.unpack("<HHIIHH", body[:16])
        elif cid == b"data":
            data = body
        i += 8 + size + (size & 1)
    tag, ch, sr, _, _, bits = fmt
    assert tag == 3 and bits == 32, f"not float32 (tag {tag}, {bits} bits)"
    return sr, np.frombuffer(data, dtype="<f4").reshape(-1, ch)


def main():
    man_path = sys.argv[1]
    repo = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(man_path)))))
    man = json.load(open(man_path, encoding="utf-8"))
    bad = 0
    for s in man["sons"]:
        p = os.path.join(repo, s["fichier"])
        errs = []
        try:
            sr, x = read_wav(p)
            dur = len(x) / sr
            if sr != 48000:
                errs.append(f"sr {sr}")
            if not np.all(np.isfinite(x)):
                errs.append("NaN/Inf")
            pk = float(np.max(np.abs(x)))
            pk_db = 20 * np.log10(pk) if pk > 0 else -999
            rms_db = 20 * np.log10(float(np.sqrt(np.mean(x.astype(np.float64) ** 2))) + 1e-12)
            if pk_db > -1.0:
                errs.append(f"peak {pk_db:.2f} dBFS")
            if pk_db < -3.0 or rms_db < -50:
                errs.append(f"silent? peak {pk_db:.1f} rms {rms_db:.1f}")
            if not 0.1 <= dur <= 30:
                errs.append(f"duration {dur:.2f}s")
            if abs(dur - s["duree_s"]) > 0.002 or abs(pk_db - s["crete_dbfs"]) > 0.05:
                errs.append("manifest mismatch")
            # 5 ms linear fade: last sample silent, last 0.5 ms at most 10 % of the peak
            if np.max(np.abs(x[-1])) > 1e-6 or np.max(np.abs(x[-int(0.0005 * sr):])) > 0.1 * pk:
                errs.append("no end fade")
            # leading silence trimmed without cutting the attack: the file must not start mid-waveform
            if np.max(np.abs(x[0])) > 0.1 * pk:
                errs.append(f"starts abruptly ({np.max(np.abs(x[0])) / pk:.2f} of peak)")
        except Exception as e:  # noqa: BLE001
            errs.append(f"unreadable: {e}")
        if errs:
            bad += 1
            print("FAIL", s["id"], "; ".join(errs))
    print(f"{len(man['sons']) - bad}/{len(man['sons'])} ok")
    sys.exit(1 if bad else 0)


if __name__ == "__main__":
    main()
