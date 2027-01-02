#!/usr/bin/env python3
"""mesurer.py <dossier> [--out mesures.json]: measures every style of every column of a render folder.

On the passage (_audio.passages): loudness (LUFS) and true peak, side/mid balance read from the stereo
WAV, timbre distance to « avant » (mean log spectrum, dB RMS over 1/3-octave bands), and the live-bench
alerts of the whole run (FLAG lines of log/<style>.txt; the CSV's non-finite count and loudest jump).
The melody alone (ps_live --solo) is not measured: the .pslive names no lead channel (« manque »).
"""
import argparse
import csv
import json
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import _audio  # noqa: E402

MANQUE = ["niveau de la mélodie seule : le .pslive ne donne pas le numéro de piste de la mélodie "
          "(seulement META style et META bass) ; il faudrait l'écrire dans LiveSongRecorder.kt"]


def bands(x, rate):
    """Mean power in 1/3-octave bands 40 Hz–16 kHz (dB), over 8192-sample frames."""
    mono = x.mean(axis=1)
    n = 8192
    frames = len(mono) // n
    if frames == 0:
        return np.zeros(0)
    spec = np.abs(np.fft.rfft(mono[: frames * n].reshape(frames, n) * np.hanning(n), axis=1)) ** 2
    mean = spec.mean(axis=0)
    freqs = np.fft.rfftfreq(n, 1.0 / rate)
    centres = 40.0 * 2 ** (np.arange(0, 29) / 3.0)
    out = []
    for c in centres:
        sel = (freqs >= c / 2 ** (1 / 6)) & (freqs < c * 2 ** (1 / 6))
        out.append(10 * np.log10(mean[sel].mean() + 1e-20) if sel.any() else -200.0)
    return np.array(out)


def alerts(col_path, style):
    txt = col_path / "log" / f"{style}.txt"
    flags = [ln[5:].strip() for ln in txt.read_text(errors="replace").splitlines() if ln.startswith("FLAG ")] \
        if txt.exists() else None
    non_finite, jump = 0, 0.0
    csv_path = col_path / "log" / f"{style}.csv"
    if csv_path.exists():
        with open(csv_path, newline="") as f:
            for row in csv.DictReader(f):
                non_finite += int(float(row.get("non_finite") or 0))
                jump = max(jump, float(row.get("jump") or 0))
    return {"flags": flags, "non_finite": non_finite, "max_jump": round(jump, 4)}


def measure(root):
    root = Path(root)
    cols = _audio.columns(root)
    found = _audio.passages(root)
    result = {"dossier": root.name, "passage_s": _audio.SECONDS, "styles": {}, "manque": MANQUE}
    for style, p in found.items():
        start, secs = p["start"], p["seconds"]
        per_col, ref = {}, None
        for col, path in cols.items():
            wav = path / "wav" / f"{style}.wav"
            if not wav.exists():
                continue
            rate, x = _audio.read_wav(wav)
            seg = x[start * rate:(start + secs) * rate]
            if seg.shape[1] >= 2:
                mid, side = (seg[:, 0] + seg[:, 1]) / 2, (seg[:, 0] - seg[:, 1]) / 2
                ratio = float(np.sqrt((side ** 2).mean() / ((mid ** 2).mean() + 1e-20)))
            else:
                ratio = 0.0
            loud, peak = _audio.lufs(wav, start, secs)
            b = bands(seg, rate)
            if col == "avant":
                ref = b
            per_col[col] = {
                "lufs": round(loud, 2),
                "crete_dbtp": round(peak, 2),
                "cotes_sur_centre": round(ratio, 3),
                "ecart_timbre_db": None if ref is None or col == "avant"
                else round(float(np.sqrt((((b - b.mean()) - (ref - ref.mean())) ** 2).mean())), 2),
                "alertes": alerts(path, style),
            }
        result["styles"][style] = {"passage": p, "colonnes": per_col}
    return result


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("dossier")
    ap.add_argument("--out", help="JSON file (default: <dossier>/mesures.json)")
    a = ap.parse_args()
    out = Path(a.out or Path(a.dossier) / "mesures.json")
    data = measure(a.dossier)
    out.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n")
    print(out)


if __name__ == "__main__":
    main()
