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
