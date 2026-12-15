#!/usr/bin/env python3
"""Drum clarity of a render (« salade de percu », RETOURS 2026-12): how many attacks land off the
16th-note grid, how crowded each 16th is, and how much the kick stands out of the low end.

Usage: salade.py --bpm BPM [--max-offgrid PCT] render.wav [render.wav ...]
  render.wav: a float WAV from ps_live --wav (any channel count, 48 kHz).

Measures (per file, one markdown row each):
  - attaques/16e : mean number of bands (low < 150 Hz, mid 150 Hz-2 kHz, high > 2 kHz) with an attack in
    the same 16th, over the 16ths that have one; a clean beat stays near 1-1.5.
  - hors grille  : share of attacks more than 15 % of a 16th away from the grid (grid phase = the most
    common attack phase). A loop laid over the programmed kit at its own timing raises it.
  - kick crête   : peak-to-RMS of the low band, in dB; a kick buried under the sub/bass reads low.
Exit 1 when a file's off-grid share is above --max-offgrid (default: never).
numpy only; the WAV reader handles IEEE float data, which the stdlib wave module refuses.
"""
import argparse
import sys

import numpy as np

SR = 48000
HOP = 240  # 5 ms


def read_wav(path):
    b = open(path, 'rb').read()
    i, ch = 12, 2
    while i < len(b):
        cid, sz = b[i:i + 4], int.from_bytes(b[i + 4:i + 8], 'little')
        if cid == b'fmt ':
            ch = int.from_bytes(b[i + 10:i + 12], 'little')
        if cid == b'data':
            return np.frombuffer(b[i + 8:i + 8 + sz], dtype=np.float32).reshape(-1, ch).mean(1)
        i += 8 + sz + (sz & 1)
    raise SystemExit(f'{path}: no data chunk')


def band(x, lo, hi):
    spec = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    spec[(f < lo) | (f >= hi)] = 0
    return np.fft.irfft(spec, len(x))


def onsets(x):
    n = len(x) // HOP
    e = np.sqrt(np.mean(x[:n * HOP].reshape(n, HOP) ** 2, axis=1))
    le = 20 * np.log10(e + 1e-9)
    out, last = [], -99
    for i in range(2, n):
        if le[i] - le[i - 2] > 6 and le[i] > -45 and i - last > 8:
            out.append(i * HOP / SR)
            last = i
    return np.array(out)


def measure(path, bpm):
    x = read_wav(path).astype(np.float64)
    s16 = 60.0 / bpm / 4
    bands = [band(x, 0, 150), band(x, 150, 2000), band(x, 2000, SR / 2)]
    ons = [onsets(b) for b in bands]
    every = np.concatenate([o for o in ons if len(o)]) if any(len(o) for o in ons) else np.array([])
    if len(every) == 0:
        return None
    ph = (every / s16) % 1.0
    hist, edges = np.histogram(ph, bins=20, range=(0, 1))
    grid = edges[np.argmax(hist)] + 0.025
    dist = np.abs(((ph - grid) + 0.5) % 1.0 - 0.5)
    offgrid = 100.0 * np.mean(dist > 0.15)
    slots = {}
    for k, o in enumerate(ons):
        for t in o:
            slots.setdefault(int(np.floor((t / s16) - grid + 0.5)), set()).add(k)
    crowd = np.mean([len(v) for v in slots.values()])
    low = bands[0]
    crest = 20 * np.log10((np.max(np.abs(low)) + 1e-12) / (np.sqrt(np.mean(low ** 2)) + 1e-12))
    return len(every), offgrid, crowd, crest


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--bpm', type=float, required=True)
    ap.add_argument('--max-offgrid', type=float, default=None)
    ap.add_argument('wavs', nargs='+')
    a = ap.parse_args()
    print('| rendu | attaques | attaques/16e | hors grille | kick crête |')
    print('|---|---|---|---|---|')
    bad = False
    for w in a.wavs:
        m = measure(w, a.bpm)
        if m is None:
            print(f'| {w} | 0 | - | - | - |')
            continue
        n, off, crowd, crest = m
        over = a.max_offgrid is not None and off > a.max_offgrid
        bad |= over
        print(f'| {w.split("/")[-1]} | {n} | {crowd:.2f} | {off:.1f} %{" ✗" if over else ""} | {crest:.1f} dB |')
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
