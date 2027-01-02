"""Shared helpers for mesurer.py and extrait.py: reading a render folder, loudness, the passage.

A render folder (rendre.sh) holds one sub-folder per column: <col>/wav/<style>.wav,
<col>/log/<style>.{txt,csv}. The passage is the same 20 s window for every column of a style:
where the columns differ most from « avant » (that is where the melody plays), or, with
« avant » alone, the loudest 20 s. It is chosen once and kept in passage.json.
"""
import json
import re
import subprocess
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "bench"))
from ecoute_report import read_wav  # noqa: E402  (scripts/bench, reused as is)

SECONDS = 20


def columns(root):
    """{column: Path} for every sub-folder of root holding wav/*.wav, « avant » first."""
    cols = {p.name: p for p in sorted(Path(root).iterdir()) if p.is_dir() and any((p / "wav").glob("*.wav"))}
    return dict(sorted(cols.items(), key=lambda kv: (kv[0] != "avant", kv[0])))


def styles(cols):
    found = set()
    for path in cols.values():
        found |= {w.stem for w in (path / "wav").glob("*.wav")}
    return sorted(found)


def per_second_rms(x, rate):
    n = len(x) // rate
    if n == 0:
        return np.zeros(0)
    mono = x[: n * rate].mean(axis=1).reshape(n, rate)
    return np.sqrt((mono ** 2).mean(axis=1) + 1e-20)


def choose_start(wavs, rate, seconds=SECONDS):
    """Start second of the window: most difference from « avant », else the loudest."""
    base = wavs.get("avant")
    others = [w for c, w in wavs.items() if c != "avant"]
    length = min(len(w) for w in wavs.values()) // rate
    if length <= seconds:
        return 0, "court"
    if base is not None and others:
        score = sum(per_second_rms(w[: length * rate] - base[: length * rate], rate) for w in others)
        how = "écart avec avant"
    else:
        score = sum(per_second_rms(w[: length * rate], rate) for w in wavs.values())
        how = "le plus fort"
    window = np.convolve(score, np.ones(seconds), mode="valid")
    if not np.any(window > 1e-9):
        score = sum(per_second_rms(w[: length * rate], rate) for w in wavs.values())
        window = np.convolve(score, np.ones(seconds), mode="valid")
        how = "le plus fort"
    return int(np.argmax(window)), how


def passages(root, seconds=SECONDS):
    """{style: {"start": s, "seconds": n, "how": ...}}, computed once, then read from passage.json."""
    root = Path(root)
    keep = root / "passage.json"
    known = json.loads(keep.read_text()) if keep.exists() else {}
    cols = columns(root)
    changed = False
    names = sorted(cols)
    for style in styles(cols):
        have = [c for c in names if (cols[c] / "wav" / f"{style}.wav").exists()]
        old = known.get(style)
        if old and old.get("colonnes") == have and old.get("seconds") == seconds:
            continue
        wavs, rate = {}, None
        for col, path in cols.items():
            wav = path / "wav" / f"{style}.wav"
            if wav.exists():
                rate, wavs[col] = read_wav(wav)
        start, how = choose_start(wavs, rate, seconds)
        known[style] = {"start": start, "seconds": seconds, "how": how, "colonnes": have}
        changed = True
    if changed:
        keep.write_text(json.dumps(known, indent=1, ensure_ascii=False) + "\n")
    return known


def lufs(path, start=None, seconds=None, gain_db=0.0):
    """(integrated LUFS, true peak dBFS) of a file or of a window of it, by ffmpeg's ebur128."""
    cmd = ["ffmpeg", "-hide_banner", "-nostats", "-v", "info"]
    if start is not None:
        cmd += ["-ss", str(start), "-t", str(seconds)]
    cmd += ["-i", str(path), "-af", f"volume={gain_db}dB,ebur128=peak=true", "-f", "null", "-"]
    err = subprocess.run(cmd, capture_output=True, text=True).stderr
    summary = err[err.rfind("Summary:"):]
    i = re.search(r"I:\s+(-?[\d.]+|-inf) LUFS", summary)
    p = re.search(r"Peak:\s+(-?[\d.]+|-inf) dBFS", summary)
    if not i:
        raise RuntimeError(f"ffmpeg ebur128 gave no loudness for {path}")
    to = lambda m: float("-inf") if m is None or m.group(1) == "-inf" else float(m.group(1))  # noqa: E731
    return to(i), to(p)
