"""Check every sound of an integration manifest.
Usage: python -I check_wavs.py docs/sons/integration/batterie.json
Checks: file exists, 48 kHz float, no NaN/inf, not silent, peak <= -1 dBFS,
duration matches the manifest and is coherent (one-shot 0.05-3 s, loop 1-30 s,
loop length within 2 % of whole bars when a tempo is given)."""
import json, os, sys
import numpy as np, soundfile as sf
m = json.load(open(sys.argv[1])); root = os.path.abspath(os.path.join(os.path.dirname(sys.argv[1]), '../../..'))
bad = 0
for s in m['sons']:
    p = os.path.join(root, s['chemin']); err = []
    if not os.path.isfile(p) or os.path.islink(p): err.append('missing or symlink')
    else:
        info = sf.info(p); y, sr = sf.read(p, dtype='float64')
        if sr != 48000: err.append('sr %d' % sr)
        if info.subtype != 'FLOAT': err.append('subtype ' + info.subtype)
        if not np.all(np.isfinite(y)): err.append('nan/inf')
        pk = np.abs(y).max()
        if pk < 1e-3 or np.sqrt(np.mean(y ** 2)) < 1e-4: err.append('silent')
        elif 20 * np.log10(pk) > -1.0 + 1e-6: err.append('peak %.2f dBFS' % (20 * np.log10(pk)))
        d = len(y) / sr
        if abs(d - s['duree_s']) > 0.002: err.append('duration %.3f != manifest %.3f' % (d, s['duree_s']))
        if s['type'] == 'boucle':
            if not 1 <= d <= 30: err.append('loop duration %.2f' % d)
            if s.get('tempo') and s['origine'].startswith('eq/son-neuf'):
                bars = d / (240.0 / s['tempo'])
                if abs(bars - round(bars)) > 0.02 * max(1, round(bars)): err.append('bars %.3f' % bars)
        elif not 0.05 <= d <= 3: err.append('one-shot duration %.2f' % d)
    if err: bad += 1; print('FAIL', s['id'], '; '.join(err))
print('%d sons, %d en échec' % (len(m['sons']), bad)); sys.exit(1 if bad else 0)
