"""Prepare the drum family for integration.
Usage: python -I prep_batterie.py GEN_DIR DL_DIR REPO
GEN_DIR: synth.py, styles.py, loops.py from eq/son-neuf-batterie-elec scripts/son/neuf/batterie-elec/
         plus manifest.json = docs/sons/neuf/batterie-elec.json of that branch.
DL_DIR:  the CC0 MP3s of eq/kicks-libres docs/sons/libres/{kicks,boucles}/ (flat).
"""
import json, os, sys, subprocess
import numpy as np, soundfile as sf
from scipy.signal import resample_poly
GEN, DL, REPO = sys.argv[1], sys.argv[2], sys.argv[3]
sys.path.insert(0, GEN)
import types
sys.modules['make'] = types.ModuleType('make')  # loops.py imports make; build() does not use it
import synth, styles, loops
SR = 48000
PEAK = 10 ** (-1 / 20)
man = json.load(open(os.path.join(GEN, 'manifest.json')))
FAM_FR = {'kick': 'kick', 'snare': 'snare', 'clap': 'clap', 'hat_closed': 'charleston-ferme',
          'hat_open': 'charleston-ouvert', 'perc': 'percussion', 'loop': 'boucle'}
FR_FAM = {v: k for k, v in FAM_FR.items()}
KEEP = {  # id -> Benjamin's choice
 'boom-bap-clap-01': 'garder', 'boom-bap-kick-01': 'garder', 'boom-bap-snare-01': 'garder', 'boom-bap-snare-02': 'garder',
 'drill-charleston-ferme-01': 'garder', 'drill-charleston-ferme-02': 'garder', 'drill-snare-01': 'garder', 'drill-snare-02': 'garder',
 'drum-and-bass-charleston-ferme-01': 'garder', 'drum-and-bass-charleston-ferme-02': 'garder', 'drum-and-bass-clap-02': 'garder',
 'drum-and-bass-snare-01': 'garder', 'drum-and-bass-snare-02': 'garder',
 'edm-clap-01': 'garder', 'edm-clap-02': 'garder', 'edm-snare-01': 'garder', 'edm-snare-03': 'garder', 'techno-clap-01': 'garder',
 'drill-boucle-01': 'bof (case sans garder)',
 'drum-and-bass-boucle-01': 'bof (case sans garder)', 'drum-and-bass-charleston-ouvert-01': 'bof (case sans garder)',
 'drum-and-bass-charleston-ouvert-02': 'bof (case sans garder)', 'drum-and-bass-percussion-01': 'bof (case sans garder)',
 'drum-and-bass-percussion-02': 'bof (case sans garder)', 'techno-snare-01': 'bof (case sans garder)', 'techno-snare-03': 'bof (case sans garder)',
}
def by_file(f):
    return next(r for r in man if r['file'] == f)
def one(fam, r):
    y = synth.MODELS[fam](r['params'], np.random.default_rng(r['seed'])).astype(np.float64)
    return y / np.abs(y).max()
def finish(y, sr_in):
    if y.ndim > 1: y = y.mean(axis=1)
    y = y.astype(np.float64)
    if sr_in == 44100: y = resample_poly(y, 160, 147)
    elif sr_in != SR: raise SystemExit('sr %d' % sr_in)
    thr = np.abs(y).max() * 10 ** (-50 / 20)
    i = int(np.argmax(np.abs(y) > thr)); i = max(0, i - int(0.001 * SR))  # keep 1 ms before attack
    y = y[i:]
    nz = np.nonzero(np.abs(y) > np.abs(y).max() * 10 ** (-70 / 20))[0]
    y = y[:nz[-1] + 1] if len(nz) else y
    n = int(0.005 * SR); y[-n:] *= np.linspace(1, 0, n)
    y = y / np.abs(y).max() * PEAK * 0.999
    return y.astype(np.float32)
def fname(id_, fam_fr):
    # one-shots: '<style>-<fam>-NN'; search style prefix
    for s in styles.STYLES:
        if id_.startswith(s + '-' + fam_fr):
            return s
out = []
for id_, choix in KEEP.items():
    fam_fr = next(f for f in sorted(FR_FAM, key=len, reverse=True) if ('-' + f + '-') in id_)
    style = id_.split('-' + fam_fr + '-')[0]
    fam = FR_FAM[fam_fr]
    r = by_file(id_ + '.mp3')
    if fam == 'loop':
        hits = {}
        for f in synth.TABLES:
            h = by_file('%s-%s-01.mp3' % (style, FAM_FR[f]))
            hits[f] = one(f, h) * PEAK
        y = loops.build(style, hits).astype(np.float64)
        tempo = styles.STYLES[style]['bpm']
    else:
        y = one(fam, r); tempo = None
    out.append(dict(id='batterie-elec-' + id_, famille='batterie', type=fam_fr, style=style, tempo=tempo,
                    tonalite=None, y=finish(y, 44100),
                    origine='eq/son-neuf-batterie-elec : docs/sons/neuf/batterie-elec.json (%s, params + seed) rendu par scripts/son/neuf/batterie-elec/%s' % (id_, 'loops.py build()' if fam == 'loop' else 'synth.py'),
                    licence='création du projet (synthèse maison, ni échantillon ni enregistrement)',
                    choix_benjamin=choix + ' (CHOIX-PAGES-2026-11-28, batterie-elec/%s)' % id_,
                    qualite='régénéré depuis le script (pas de MP3)'))
LIB = [  # file, id, type, style, tempo, author, url
 ('kicks/house_fs611641.mp3', 'libre-house-kick-fs611641', 'kick', 'house', None, 'harrisonlace', 'freesound.org/s/611641'),
 ('kicks/dnb_fs691738.mp3', 'libre-drum-and-bass-kick-fs691738', 'kick', 'drum-and-bass', None, 'Johnnie_Holiday', 'freesound.org/s/691738'),
 ('kicks/dnb_fs512175.mp3', 'libre-drum-and-bass-kick-fs512175', 'kick', 'drum-and-bass', None, 'kopreusz', 'freesound.org/s/512175'),
 ('kicks/dnb_stargate_fuguestate_sdbkit.mp3', 'libre-drum-and-bass-kick-sdbkit', 'kick', 'drum-and-bass', None, 'Fugue State Audio', 'stargate-sample-pack (CC0)'),
 ('kicks/dubstep_fs745491.mp3', 'libre-dubstep-kick-fs745491', 'kick', 'dubstep', None, 'harrisonlace', 'freesound.org/s/745491'),
 ('kicks/rave_fs272461.mp3', 'libre-rave-kick-fs272461', 'kick', 'rave', None, 'Hard3eat', 'freesound.org/s/272461'),
 ('kicks/hardstyle_fs536545.mp3', 'libre-hardstyle-kick-fs536545', 'kick', 'hardstyle', None, 'angelkunev', 'freesound.org/s/536545'),
 ('kicks/trap_fs369043.mp3', 'libre-trap-kick-fs369043', 'kick', 'trap', None, 'Br4dzdestroyer', 'freesound.org/s/369043'),
 ('boucles/boombap_fs459419.mp3', 'libre-boom-bap-boucle-fs459419', 'boucle', 'boom-bap', None, 'ethanchase7744', 'freesound.org/s/459419'),
 ('boucles/dubstep_fs152355.mp3', 'libre-dubstep-boucle-fs152355', 'boucle', 'dubstep', None, 'supermatt1896', 'freesound.org/s/152355'),
 ('boucles/breakbeat_fs441049.mp3', 'libre-breakbeat-boucle-fs441049', 'boucle', 'breakbeat', None, 'jnvrbs', 'freesound.org/s/441049'),
 ('boucles/acoustique_fs385676.mp3', 'libre-acoustique-boucle-fs385676', 'boucle', 'acoustique', None, 'Scydan', 'freesound.org/s/385676'),
 ('boucles/afro-latin-perc_fs109981.mp3', 'libre-afro-latin-percussion-boucle-fs109981', 'boucle', 'afro-latin', None, 'jacksonjust', 'freesound.org/s/109981'),
 ('boucles/generique_stargate_fuguestate_120.mp3', 'libre-generique-boucle-120', 'boucle', 'generique', 120, 'Fugue State Audio', 'stargate-sample-pack (CC0)'),
]
for f, id_, typ, style, tempo, auth, url in LIB:
    tmp = os.path.join(DL, os.path.basename(f) + '.wav')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', os.path.join(DL, os.path.basename(f)), '-ar', '48000', '-ac', '1', '-c:a', 'pcm_f32le', tmp], check=True)
    y, sr = sf.read(tmp)
    out.append(dict(id=id_, famille='batterie', type=typ, style=style, tempo=tempo, tonalite=None, y=finish(y, sr),
                    origine='eq/kicks-libres : docs/sons/libres/' + f, licence='CC0 (auteur : %s, %s)' % (auth, url),
                    choix_benjamin='aucun choix direct : libre CC0 ' + ('classé devant le son de l\'appli' if typ == 'kick' or style == 'boom-bap' else 'qui comble un type absent de l\'appli') + ' (docs/sons/libres-batterie.md)',
                    qualite='MP3 seulement (décodé)'))
res = []
for o in out:
    y = o.pop('y'); d = os.path.join(REPO, 'app/src/main/assets/sons/batterie', o['style']); os.makedirs(d, exist_ok=True)
    p = os.path.join(d, o['id'] + '.wav'); sf.write(p, y, SR, subtype='FLOAT')
    o['chemin'] = os.path.relpath(p, REPO); o['duree_s'] = round(len(y) / SR, 3)
    o['crete_dbfs'] = round(float(20 * np.log10(np.abs(y).max())), 2); res.append(o)
os.makedirs(os.path.join(REPO, 'docs/sons/integration'), exist_ok=True)
json.dump({'famille': 'batterie', 'format': 'WAV float 32, 48 kHz, mono, crête -1 dBFS, silence de tête coupé, fondu 5 ms en fin',
           'sons': res}, open(os.path.join(REPO, 'docs/sons/integration/batterie.json'), 'w'), ensure_ascii=False, indent=1)
print(len(res))
