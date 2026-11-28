"""Check every WAV listed in a manifest: 48 kHz float, no NaN, not silent, peak <= -1 dBFS, duration matches."""
import json, struct, sys
import numpy as np

def read_wav(path):
    d = open(path, "rb").read()
    assert d[:4] == b"RIFF" and d[8:12] == b"WAVE", "not RIFF/WAVE"
    i, fmt, data = 12, None, None
    while i < len(d):
        cid, n = d[i:i + 4], struct.unpack("<I", d[i + 4:i + 8])[0]
        if cid == b"fmt ": fmt = struct.unpack("<HHIIHH", d[i + 8:i + 24])
        if cid == b"data": data = d[i + 8:i + 8 + n]
        i += 8 + n + (n & 1)
    return fmt, data

bad = 0
m = json.load(open(sys.argv[1]))
root = sys.argv[2] if len(sys.argv) > 2 else "."
for e in m:
    errs = []
    fmt, data = read_wav(f"{root}/{e['fichier']}")
    tag, ch, sr, _, _, bits = fmt
    if tag != 3 or bits != 32: errs.append(f"not float32 ({tag},{bits})")
    if sr != 48000: errs.append(f"sr {sr}")
    x = np.frombuffer(data, dtype="<f4").reshape(-1, ch)
    if not np.all(np.isfinite(x)): errs.append("NaN/Inf")
    pk = float(np.max(np.abs(x)))
    if pk <= 10 ** (-60 / 20): errs.append("silent")
    elif 20 * np.log10(pk) > -1.0: errs.append(f"peak {20*np.log10(pk):.2f} dBFS")
    rms = float(np.sqrt(np.mean(x ** 2)))
    if rms < 10 ** (-50 / 20): errs.append(f"rms {20*np.log10(max(rms,1e-12)):.1f} dB")
    dur = len(x) / sr
    if abs(dur - e["duree_s"]) > 0.002 or not (0.2 <= dur <= 30): errs.append(f"dur {dur:.3f} vs {e['duree_s']}")
    if abs(np.max(np.abs(x[-5:]))) > 0.05: errs.append("no end fade")
    if errs:
        bad += 1
        print("FAIL", e["id"], "; ".join(errs))
print(f"{len(m) - bad}/{len(m)} ok")
sys.exit(1 if bad else 0)
