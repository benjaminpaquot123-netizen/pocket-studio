#!/usr/bin/env bash
# Lot SON-REEL: what each style plays with no pack and with every pack, and the weight of the
# default sounds. Usage: scripts/son/son_reel.sh PACKS_DIR
#   PACKS_DIR: the catalogue's packs unzipped, "<id>/pack.json" and its files each (never in git).
# Writes project-model/build/son-reel/{table.tsv,summary.txt,weights.tsv}.
set -euo pipefail
cd "$(dirname "$0")/../.."
packs="${1:?usage: son_reel.sh PACKS_DIR}"
packs="$(cd "$packs" && pwd)"
SON_REEL_PACKS="$packs" ./gradlew :project-model:test --tests '*SonReelTest*' --rerun -q
python3 -I - "$packs" project-model/build/son-reel <<'PY'
import csv, os, sys
packs, out = sys.argv[1], sys.argv[2]
def size(ref):
    p = os.path.join(packs, ref)
    if os.path.isfile(p):
        return {p: os.path.getsize(p)}
    # A whole instrument: every file of its folder.
    d = os.path.join(packs, ref)
    return {os.path.join(d, x): os.path.getsize(os.path.join(d, x)) for x in os.listdir(d)} if os.path.isdir(d) else {}
rows = list(csv.DictReader(open(os.path.join(out, 'table.tsv')), delimiter='\t'))
per, every, inst = {}, {}, {}
for r in rows:
    if r['moteur_avec'] not in ('pack', 'instrument'):
        continue
    files = size(r['son_avec'])
    tgt = inst if r['moteur_avec'] == 'instrument' else per.setdefault(r['style'], {})
    if r['moteur_avec'] == 'instrument':
        inst.update(files)
        per.setdefault(r['style'], {})
    else:
        tgt.update(files)
    every.update(files)
mb = lambda d: sum(d.values()) / 1e6
with open(os.path.join(out, 'weights.tsv'), 'w') as w:
    w.write('style\tfichiers\tMo\n')
    for s in sorted(per):
        w.write(f"{s}\t{len(per[s])}\t{mb(per[s]):.2f}\n")
    w.write(f"TOTAL_sans_instruments\t{len(every) - len(inst)}\t{mb(every) - mb(inst):.2f}\n")
    w.write(f"instruments_des_styles\t{len(inst)}\t{mb(inst):.2f}\n")
    w.write(f"TOTAL\t{len(every)}\t{mb(every):.2f}\n")
    for d in sorted(os.listdir(packs)):
        if d.startswith('instrument_'):
            full = os.path.join(packs, d)
            w.write(f"{d}\t{len(os.listdir(full))}\t{sum(os.path.getsize(os.path.join(full, x)) for x in os.listdir(full)) / 1e6:.2f}\n")
print(open(os.path.join(out, 'weights.tsv')).read())
PY
