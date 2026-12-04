# RESTES : note du correcteur (2026-12-03, branche eq/restes depuis eq/paquet-st2 f98df4ddc)

## R7 ps_live et ps_render ne se compilent pas
Avant (rouge), conteneur neuf, sous-modules non récupérés :
`cmake -S engine/bench -B build` → « file failed to open for reading … Open303/Source/DSPCode/rosic_MipMappedWaveTable.cpp »
puis « Open303 generateMipMap patch no longer applies ». Cause : le sous-module Open303 (et les autres de
engine/third_party) n'est pas récupéré ; avec Open303 récupéré, les deux patchs s'appliquent tels quels.
Après (vert) : open303.cmake récupère les sous-modules de engine/third_party quand Open303 manque
(`git submodule update --init --depth=1 -- engine/third_party`), sinon message clair. Même conteneur, sous-modules
désinitialisés : configure 0, `cmake --build --target ps_render ps_live` 0, ps_live et ps_render produits.

## R5 / R6 (CI) : contrôle lisible
```python
import re, sys
ci = open('.github/workflows/ci.yml').read()
ni = open('.github/workflows/nightly.yml').read()
m = re.search(r"name: tests-shard-.*?\n(\s+path: \|\n(?:\s{12}.*\n)+)", ci)
r5 = bool(m) and 'project-model/build/test-results/test/' in m.group(1)
keys = re.findall(r"key: (robolectric-[^\n]*)", ni)
r6 = bool(keys) and all('scripts/ci/robolectric-jar.sh' in k for k in keys)
ck = re.findall(r"key: (robolectric-[^\n]*)", ci)
r6ci = bool(ck) and all('scripts/ci/robolectric-jar.sh' in k for k in ck)
print(f"R5 project-model results in tests-shard artifact: {r5}")
print(f"R6 nightly robolectric cache keys {len(keys)}, all hash robolectric-jar.sh: {r6}")
print(f"R6 ci.yml robolectric cache keys {len(ck)}, all hash robolectric-jar.sh: {r6ci}")
```
Avant (rouge) :
```
R5 project-model results in tests-shard artifact: False
R6 nightly robolectric cache keys 0, all hash robolectric-jar.sh: False
R6 ci.yml robolectric cache keys 3, all hash robolectric-jar.sh: False
```
Après (vert) :
```
R5 project-model results in tests-shard artifact: True
R6 nightly robolectric cache keys 1, all hash robolectric-jar.sh: True
R6 ci.yml robolectric cache keys 3, all hash robolectric-jar.sh: True
```
R5 : l artefact tests-shard-N prend aussi project-model/build/{reports,test-results}/test/ (le shard 1 joue :project-model:test).
R6 : nightly (job Linux, RealProjectsTest est un test Robolectric) a le cache du jar + scripts/ci/robolectric-jar.sh ; la clé hache ce script, dans nightly et dans les 3 jobs de ci.yml.

## R1 (C11) « ▶ le morceau » joue depuis le début
RestesTest r1* : pendant la boucle de la partie B, « ▶ le morceau » part de la mes. 1 (« song 0 ») ; après un
« Jouer depuis… › B », il part de B (« song 1 »). Rouge puis vert (8d5c38fab).

## R2 (S-g21) en tuto, la cible est celle du style du tuto
LoudnessTargets.of(p, courseStyle) / styleOf : un projet sans style prend le style du tuto actif (AppRoot →
RhythmViewModel.setCourseStyle). Moteur, export et pastille du master (TargetPick) visent la cible du style
(drill −8,5 et non −9). Guide, accords et acid des tutos inchangés. RestesTest r2 + RestesModelTest (a13659ecf).
Bloqué partiel : ShareSheet.kt (interdit) appelle encore TargetPick.of(project) et LoudnessTargets.of(p) pour
l'affichage de la feuille de partage : le chiffre affiché y reste −9 en tuto, le fichier exporté, lui, vise la
bonne cible. À faire dans le lot qui tient ShareSheet.kt : passer le style du tuto à ces deux appels.

## R3 (B4) tirage acid du banc semé
RhythmViewModel.acidRandomForTest (null dans l'appli : hasard intact) ; HumanTester le sème par siège
(seat.hashCode()). RestesTest r3 : même graine, même son acid (5d6e8c0a8).

## R4 (B7) le m4a du banc s'ouvre et s'écoute
Cause : l'encodeur AAC de Robolectric recopie le PCM et le muxer l'écrit brut (pas de conteneur) ; ffprobe le lit
« adp/adpcm_dtk ». HumanTester garde le format demandé (taux, canaux) et, dans keepShared, refait un vrai M4A
AAC 256 kbit/s avec ffmpeg. Sans ffmpeg : un WAV lisible à côté (et une ligne dans journal.txt).
m4a_check.py --readable : flux audio, conteneur conforme à l'extension, décodage sans erreur, pas silencieux.
Avant : « UNREADABLE: not a real .m4a file (read as adp/adpcm_dtk) », code 1. Après : OK, code 0.
RestesTest r4 (5d6e8c0a8).

## Relecture neuve (sous-agent)
- r4 dépendait de ffmpeg, absent des shards de la CI : corrigé (avec ffmpeg, m4a_check --readable ; sans, le WAV
  de secours est relu par javax.sound : format, durée, pas silencieux). Aucun test sauté.
- Commentaire de toggleTransport mis à jour (▶ simple reprend où il s'est arrêté ; « ▶ le morceau » part de la
  mes. 1 ou du « Jouer depuis… »). Journal du banc : « M4A non refait (ffmpeg absent ou en échec) ».
- Restent (non graves, notés) : playFromChosen est un index brut, non recalé quand on supprime ou déplace une
  partie ou qu'on ouvre un autre projet (seul le hors-limites est gardé) ; open303.cmake peut lancer deux
  `git submodule update` en parallèle (plusieurs ABI) sur un clone sans sous-modules.
