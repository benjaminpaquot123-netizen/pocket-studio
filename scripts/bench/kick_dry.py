#!/usr/bin/env python3
"""Lot KICK-2: measures kicks rendered dry by engine/host-tests/kick_dry_meter.cpp.

Input: a spec file (TSV, one kick per line: id, label, bpm, mode, args...), where mode is
  synth  <kind> [param=value ...]         a DrumKit voice (kit v3)
  sample <file.flac|wav>                  a pad sound, decoded by ffmpeg at its own rate
The spec and the labels stay outside git (they may name packs): scripts/bench/kick-dry.sh
writes it in the output folder.

For each kick: 4 hits at 120 BPM, a gap, 4 hits at the style's tempo (the meter's layout), then
  true peak (dBTP, 8x oversampled), attack (ms to 90 % of the hit's peak), f0 at 60-100 ms and
  its drift across hits (cents), body jump (largest |second difference| after 10 ms / hit peak),
  energy above 8 kHz (whole hit and body after 15 ms, dB re the hit), click at the first hit and
  at each re-hit (onset second difference / hit peak, compared with the first hit's), DC (mean /
  peak), tail cut (a 5 ms window more than 30 dB under the previous one while still audible),
  non-finite samples. Each row gets a verdict: « propre » or « suspect » with plain reasons.

Output: <out>/results.json and <out>/results.tsv, and <out>/wav/<id>.wav (16-bit stereo, for MP3s).
"""
import json
import math
import os
import subprocess
import sys
import wave

import numpy as np

RATE = 48000

# Verdict limits (measured on the inventory of 2026-12-10, docs/DECISIONS.md, lot KICK-2).
LIMITS = {
    "true_peak_dbtp": 1.0,      # above: can clip once the pad is pushed up
    "body_jump": 0.08,          # above: a jagged spot in the body (crackle, aliasing)
    "rehit_click_ratio": 2.0,   # a re-hit's onset jump this many times the first hit's...
    "rehit_click_abs": 0.08,    # ...and this big: a click when the kick is hit again
    "start_click": 0.30,        # the very first sample jumps this much: a click at the start
    "hf_body_db": -30.0,        # above: hiss or buzz in the body (after 15 ms)
    "f0_drift_cents": 30.0,     # above: the pitch moves from hit to hit
    "dc": 0.03,                 # above: offset (thump in speakers, clicks on cuts)
    "tail_drop_db": 30.0,       # a 5 ms window this much quieter than the one before: cut tail
}


def decode(path, out_f32):
    probe = subprocess.run(
        ["ffprobe", "-v", "error", "-select_streams", "a:0", "-show_entries", "stream=sample_rate,channels",
         "-of", "csv=p=0", path], capture_output=True, text=True, check=True).stdout.strip().split(",")
    rate, ch = int(probe[0]), min(2, int(probe[1]))
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", path, "-ac", str(ch), "-f", "f32le", out_f32], check=True)
    return ch, rate


def render(meter, spec, work):
    out = os.path.join(work, spec["id"] + ".f32")
    if spec["mode"] == "synth":
        args = [meter, "synth", out, str(spec["bpm"])] + spec["args"]
    else:
        raw = os.path.join(work, spec["id"] + ".in.f32")
        ch, rate = decode(spec["args"][0], raw)
        args = [meter, "sample", out, str(spec["bpm"]), raw, str(ch), str(rate)]
    res = subprocess.run(args, capture_output=True, text=True)
    if res.returncode != 0:
        raise RuntimeError(f"{spec['id']}: {res.stderr.strip()}")
    hits = [int(v) for v in res.stdout.split()[1:]]
    x = np.fromfile(out, dtype=np.float32).reshape(-1, 2).astype(np.float64)
    return x, hits


def true_peak(x):
    """Largest |sample| after 8x band-limited (FFT) oversampling, per channel."""
    best = 0.0
    for c in range(x.shape[1]):
        s = x[:, c]
        n = len(s)
        spec = np.fft.rfft(s)
        up = np.fft.irfft(spec, n * 8) * 8
        best = max(best, float(np.max(np.abs(up))))
    return best


def high_pass(s, hz):
    spec = np.fft.rfft(s)
    freqs = np.fft.rfftfreq(len(s), 1.0 / RATE)
    spec[freqs < hz] = 0
    return np.fft.irfft(spec, len(s))


def f0_zc(s, a, b):
    seg = s[a:b]
    if len(seg) < 4:
        return 0.0
    idx = np.where((seg[:-1] < 0) & (seg[1:] >= 0))[0]
    if len(idx) < 2:
        return 0.0
    fr = idx + (-seg[idx]) / (seg[idx + 1] - seg[idx])
    return (len(fr) - 1) * RATE / (fr[-1] - fr[0])


def d2(s, a, b):
    a, b = max(a, 1), min(b, len(s) - 1)
    if b <= a:
        return 0.0
    seg = s[a - 1:b + 1]
    return float(np.max(np.abs(seg[2:] - 2 * seg[1:-1] + seg[:-2])))


def tail_cut(s, start, end, peak):
    """Largest drop (dB) between two neighbouring 5 ms windows, and the level (dB re the hit's peak)
    the sound had just before it. Only drops from an audible level (above -45 dB) count."""
    w = RATE // 200
    worst, level = 0.0, -120.0
    prev = None
    for at in range(start + RATE // 50, end - w, w):
        rms = math.sqrt(float(np.mean(s[at:at + w] ** 2))) + 1e-12
        if prev is not None and prev > peak * 10 ** (-45 / 20):
            drop = 20 * math.log10(prev / rms)
            if drop > worst:
                worst, level = drop, 20 * math.log10(prev / peak)
        prev = rms
    return worst, level


def measure(x, hits):
    # 100 ms of silence before the first hit, so that hit's onset is measured like the others.
    pad = RATE // 10
    x = np.vstack([np.zeros((pad, x.shape[1])), x])
    hits = [h + pad for h in hits]
    mono = x.mean(axis=1)
    hp = high_pass(mono, 8000.0)
    ends = hits[1:] + [len(mono)]
    rows = []
    for i, (h, e) in enumerate(zip(hits, ends)):
        seg = mono[h:e]
        pk = float(np.max(np.abs(seg))) + 1e-12
        t90 = int(np.argmax(np.abs(seg) >= 0.9 * pk))
        tot = float(np.sum(seg ** 2)) + 1e-30
        hf = float(np.sum(hp[h:e] ** 2))
        b15 = h + RATE * 15 // 1000
        cut, cut_level = tail_cut(mono, h, e, pk) if e - h > RATE else (0.0, -120.0)
        hf_body = float(np.sum(hp[b15:e] ** 2))
        rows.append({
            "peak": pk,
            "t90_ms": t90 * 1000.0 / RATE,
            "f0": f0_zc(mono, h + RATE * 60 // 1000, min(e, h + RATE * 100 // 1000)),
            # The body: from 20 ms (after the attack's click layer) to 400 ms or the next hit.
            "body_jump": d2(mono, h + RATE // 50, min(e - 2, h + RATE * 4 // 10)) / pk,
            "hf_db": 10 * math.log10(hf / tot + 1e-30),
            "hf_body_db": 10 * math.log10(hf_body / tot + 1e-30),
            "onset": d2(mono, h - 2, h + RATE * 3 // 1000) / pk,
            "step": abs(float(mono[h]) - float(mono[h - 1] if h > 0 else 0.0)) / pk,
            "dc": abs(float(np.mean(seg))) / pk,
            "tail_drop_db": cut,
            "tail_cut_level_db": cut_level,
        })
    return rows


def summarize(x, hits, moving_pitch=False):
    rows = measure(x, hits)
    tp = true_peak(x)
    f0s = [r["f0"] for r in rows if r["f0"] > 20]
    drift = 1200 * math.log2(max(f0s) / min(f0s)) if len(f0s) > 1 else 0.0
    first = rows[0]
    rehit = max(r["onset"] for r in rows[1:])
    out = {
        "true_peak_dbtp": 20 * math.log10(tp + 1e-12),
        "t90_ms": first["t90_ms"],
        "f0_hz": float(np.median(f0s)) if f0s else 0.0,
        "f0_drift_cents": drift,
        "body_jump": max(r["body_jump"] for r in rows),
        "hf_db": first["hf_db"],
        "hf_body_db": max(r["hf_body_db"] for r in rows),
        "start_click": first["step"],
        "first_onset": first["onset"],
        "rehit_onset": rehit,
        "dc": max(r["dc"] for r in rows),
        "tail_drop_db": max(r["tail_drop_db"] for r in rows),
        "tail_cut_level_db": max(r["tail_cut_level_db"] for r in rows),
        "non_finite": int(np.count_nonzero(~np.isfinite(x))),
    }
    reasons = []
    L = LIMITS
    if out["non_finite"]:
        reasons.append("échantillons invalides (NaN)")
    if out["true_peak_dbtp"] > L["true_peak_dbtp"]:
        reasons.append(f"très fort à sec ({out['true_peak_dbtp']:+.1f} dBTP) : peut saturer si on le monte")
    if out["body_jump"] > L["body_jump"]:
        reasons.append("une cassure dans le corps du son (grésillement possible)")
    if out["rehit_onset"] > L["rehit_click_abs"] and out["rehit_onset"] > L["rehit_click_ratio"] * max(out["first_onset"], 1e-6):
        reasons.append("un clic quand on le refrappe vite")
    if out["start_click"] > L["start_click"]:
        reasons.append("attaque en clic sec dès le premier échantillon (peut sonner comme un « tic »)")
    if out["hf_body_db"] > L["hf_body_db"]:
        reasons.append("souffle ou grésillement aigu dans le corps")
    if out["f0_drift_cents"] > L["f0_drift_cents"] and not moving_pitch:
        reasons.append("la hauteur change d'une frappe à l'autre")
    if out["dc"] > L["dc"]:
        reasons.append("décalé (DC) : peut cliquer")
    if out["tail_drop_db"] > L["tail_drop_db"]:
        reasons.append(f"la fin est coupée net alors qu'on l'entend encore ({out['tail_cut_level_db']:.0f} dB)")
    out["verdict"] = "suspect" if reasons else "propre"
    out["reasons"] = reasons
    return out


def write_wav(path, x):
    pcm = np.clip(x, -1.0, 1.0)
    pcm = (pcm * 32767).astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(pcm.tobytes())


def main():
    if len(sys.argv) != 4:
        print("usage: kick_dry.py <kick_dry_meter> <spec.tsv> <outdir>", file=sys.stderr)
        return 1
    meter, spec_path, outdir = sys.argv[1:]
    work = os.path.join(outdir, "f32")
    wavs = os.path.join(outdir, "wav")
    os.makedirs(work, exist_ok=True)
    os.makedirs(wavs, exist_ok=True)
    results = []
    with open(spec_path, encoding="utf-8") as f:
        for line in f:
            if not line.strip() or line.startswith("#"):
                continue
            cols = line.rstrip("\n").split("\t")
            spec = {"id": cols[0], "label": cols[1], "bpm": float(cols[2]), "mode": cols[3], "args": cols[4:]}
            x, hits = render(meter, spec, work)
            # The MP3 is heard at the level the pad plays it, never louder than full scale.
            write_wav(os.path.join(wavs, spec["id"] + ".wav"), x / max(1.0, float(np.max(np.abs(x)))))
            # The rumble is a reverb-drowned noise kick on purpose: its pitch is not steady.
            m = summarize(x, hits, moving_pitch=spec["id"].startswith("rumble"))
            results.append({**spec, **m})
            print(f"{spec['id']}\t{m['verdict']}\t" + "; ".join(m["reasons"]), flush=True)
    with open(os.path.join(outdir, "results.json"), "w", encoding="utf-8") as f:
        json.dump({"limits": LIMITS, "kicks": results}, f, ensure_ascii=False, indent=1)
    keys = ["true_peak_dbtp", "t90_ms", "f0_hz", "f0_drift_cents", "body_jump", "hf_db", "hf_body_db",
            "start_click", "first_onset", "rehit_onset", "dc", "tail_drop_db", "tail_cut_level_db", "non_finite"]
    with open(os.path.join(outdir, "results.tsv"), "w", encoding="utf-8") as f:
        f.write("id\tverdict\t" + "\t".join(keys) + "\treasons\n")
        for r in results:
            f.write(f"{r['id']}\t{r['verdict']}\t" + "\t".join(f"{r[k]:.4g}" for k in keys) + "\t" + "; ".join(r["reasons"]) + "\n")
    clean = sum(r["verdict"] == "propre" for r in results)
    print(f"{clean} propres, {len(results) - clean} suspects sur {len(results)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
