#!/usr/bin/env python3
"""extrait.py <dossier> [--mp3 DIR]: the same 20 s passage of every WAV, as MP3 192 kb/s, <style>-<col>.mp3.

All columns of a style end at -16 LUFS (within 0.5) with a true peak under -1 dBFS: a gain brings the
passage to -16 LUFS; if its peak would then pass -1 dBFS, a true-peak limiter (ffmpeg alimiter) holds it,
and the result is measured again. The MP3s go to <dossier>/mp3 (outside git) unless --mp3 says otherwise.
"""
import argparse
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import _audio  # noqa: E402

TARGET, TOL, CEIL = -16.0, 0.5, -1.0


def encode(wav, start, secs, gain, mp3, limit):
    chain = f"volume={gain:.2f}dB"
    if limit:
        chain += ",alimiter=limit=0.79:level=false:attack=1:release=50"  # 0.79 ≈ -2 dBFS, room for MP3
    subprocess.run(["ffmpeg", "-hide_banner", "-v", "error", "-y", "-ss", str(start), "-t", str(secs),
                    "-i", str(wav), "-af", chain, "-ar", "48000", "-c:a", "libmp3lame", "-b:a", "192k",
                    str(mp3)], check=True)


def cut(root, out):
    root, out = Path(root), Path(out)
    out.mkdir(parents=True, exist_ok=True)
    report = []
    for style, p in _audio.passages(root).items():
        for col, path in _audio.columns(root).items():
            wav = path / "wav" / f"{style}.wav"
            if not wav.exists():
                continue
            loud, _ = _audio.lufs(wav, p["start"], p["seconds"])
            gain = TARGET - loud
            mp3 = out / f"{style}-{col}.mp3"
            limit = False
            for _ in range(4):
                encode(wav, p["start"], p["seconds"], gain, mp3, limit)
                got, peak = _audio.lufs(mp3)
                if peak >= CEIL:
                    limit = True
                elif abs(got - TARGET) > TOL:
                    gain += TARGET - got
                else:
                    break
            ok = abs(got - TARGET) <= TOL and peak < CEIL
            report.append((mp3.name, got, peak, ok))
            print(f"{'ok ' if ok else 'NON'} {mp3.name}: {got:.1f} LUFS, crête {peak:.1f} dBFS")
    return report


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("dossier")
    ap.add_argument("--mp3", help="output folder (default: <dossier>/mp3)")
    a = ap.parse_args()
    report = cut(a.dossier, a.mp3 or Path(a.dossier) / "mp3")
    sys.exit(0 if report and all(r[3] for r in report) else 1)


if __name__ == "__main__":
    main()
