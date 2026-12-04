#!/usr/bin/env python3
"""seat-metrics.py, mission « exports » (ULTRA-P0-A, LOT-ULTRA-P0-A-3): the files a seat shared are measured
(ffprobe reads the stream, ffmpeg's ebur128 the loudness and true peak) against the two targets the mission asks:
Spotify (-14 LUFS) and club (-9 LUFS), each within 1 LU, true peak at or under -1 dBTP. Synthetic tones only.
    python3 -I scripts/bench/test_seat_exports.py"""
import json
import math
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import wave

HERE = os.path.dirname(os.path.abspath(__file__))
SEAT_METRICS = os.path.join(HERE, "seat-metrics.py")


def tone(path, lufs, seconds=6.0, rate=48000):
    """A 997 Hz sine on both channels at about `lufs` (-3.01 dB a channel, +3.01 for the two: 20 log10(amp))."""
    amp = 10 ** (lufs / 20)
    n = int(seconds * rate)
    frames = bytearray()
    for i in range(n):
        v = int(max(-32767, min(32767, round(amp * 32767 * math.sin(2 * math.pi * 997 * i / rate)))))
        frames += struct.pack("<hh", v, v)
    with wave.open(path, "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(bytes(frames))


def seat(root, name, files):
    s = os.path.join(root, name)
    os.makedirs(os.path.join(s, "etat", "partage"))
    with open(os.path.join(s, "start.txt"), "w", encoding="utf-8") as f:
        f.write("mission=exports\n")
    with open(os.path.join(s, "journal.txt"), "w", encoding="utf-8") as f:
        f.write("")
    shared = []
    for fname, lufs in files:
        tone(os.path.join(s, "etat", "partage", fname), lufs)
        shared.append(fname)
    with open(os.path.join(s, "etat", "resume.json"), "w", encoding="utf-8") as f:
        json.dump({"shared": shared}, f)
    out = subprocess.run([sys.executable, "-I", SEAT_METRICS, s], capture_output=True, text=True)
    with open(os.path.join(s, "mesures.json"), encoding="utf-8") as f:
        return json.load(f), out.stdout + out.stderr


def main():
    if not shutil.which("ffprobe") or not shutil.which("ffmpeg"):
        print("test_seat_exports: FAILED\n  ffmpeg/ffprobe absent: the exports oracle cannot be checked (install ffmpeg)")
        return 1
    fails = []
    with tempfile.TemporaryDirectory() as root:
        good, log = seat(root, "good", [("spotify.wav", -14.0), ("club.wav", -9.0)])
        if good["resultat"] != "reussie" or "−14" not in good["pourquoi"] and "-14" not in good["pourquoi"]:
            fails.append(f"two files at -14 and -9 LUFS: reussie, levels said: {good['resultat']} {good['pourquoi']}\n{log}")
        loud, log = seat(root, "loud", [("a.wav", -9.0), ("b.wav", -9.2)])
        if loud["resultat"] == "reussie" or "Spotify" not in loud["pourquoi"]:
            fails.append(f"two club files, none for Spotify: not reussie, Spotify named: {loud['resultat']} {loud['pourquoi']}")
        broken = os.path.join(root, "broken")
        os.makedirs(os.path.join(broken, "etat", "partage"))
        with open(os.path.join(broken, "etat", "partage", "x.wav"), "wb") as f:
            f.write(b"RIFF0000WAVEjunk")
        with open(os.path.join(broken, "etat", "partage", "y.wav"), "wb") as f:
            f.write(b"not audio")
        with open(os.path.join(broken, "etat", "resume.json"), "w", encoding="utf-8") as f:
            json.dump({"shared": ["x.wav", "y.wav"]}, f)
        subprocess.run([sys.executable, "-I", SEAT_METRICS, broken, "--mission", "exports"], capture_output=True, text=True)
        with open(os.path.join(broken, "mesures.json"), encoding="utf-8") as f:
            b = json.load(f)
        if b["resultat"] == "reussie":
            fails.append(f"two unreadable files are no export: {b['resultat']} {b['pourquoi']}")
    if fails:
        print("test_seat_exports FAILED:\n  " + "\n  ".join(fails))
        return 1
    print("test_seat_exports: OK (Spotify and club files measured, unreadable files refused)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
