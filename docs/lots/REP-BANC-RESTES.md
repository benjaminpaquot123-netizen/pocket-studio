# REP-BANC-RESTES : les restes des lots du banc (2026-12-22)

Rôle : banc. Branche : `eq/rep-banc-restes`, partie de `eq/rep-banc-fusion` (`27da37e2d2272172534d1b684346419391665b6e`).
Fusionner d'abord : l'intégration, puis les têtes finies de `eq/rep-banc-instables`, `eq/rep-banc-etiquette`, `eq/rep-banc-relais` et `eq/rep-rvm`.

Première étape de chaque point : son test rouge. Vert d'emblée = « déjà fait », avec le test en preuve.

| Repère | Phrase d'acceptation |
|---|---|
| CHEMIN-BANC | Un lot de banc prouvé par un test Python ou shell présent dans sa branche passe le contrôle du rapport : `chemin: <endroit> \| test: scripts/…/test_x.py` (ou `.sh`) est accepté ; un fichier absent, ou qui n'est pas un test, reste refusé ; `Classe#méthode` se juge comme avant (`rapport-zone.py`, vers la ligne 147). |
| TESTS-JOUES | Les tests neufs du banc sont joués à chaque fois : `test_fusion_bases.py`, `test_ci_rouge_relances.py` et `test_verifie_fiches.py` par `selftest.sh` (mêmes lignes que `test_porte_paquet.py`) ; `scripts/ci/test_shards.py` et `test_garde_transverse.sh` par `controles-rapides.sh`. |
| TUYAU-CASSE | Un contrôle ne rend plus un verdict au hasard sous `pipefail` : plus de `printf … \| grep -q` dans `pre-vol.sh` (vers 407) ni `fusion-equipes.sh` (vers 214) ; chercher les autres dans `scripts/bench` et le dire. |
| RVM-ATTENTE | `RepRvmExportTest#aNameTypedWhenSharingLeavesUndoUnlit`, `#anOlderEditUndoneKeepsTheSharedName` et `#aRenameMadeWellBeforeASharingStaysAnUndoStep` attendent la fin de l'export (`!vm.export.value.running`) avant de finir : dix passages verts de suite. `#cancelDuringAShareStopsItAndClosesItsWindow` (rouge une fois) : cause cherchée, notée si non trouvée. |
| PLIS-NEUFS | Un test qui laisse une carte pliée ne change plus le résultat du suivant : le rangement des plis et le cache des hauteurs (`Components.kt` 157-162) repartent à neuf entre deux classes (`BenchPristine.kt`, `L35WizardFoldsTest.kt`). Si cela demande une porte dans `ui-components`, « bloqué » pour ce point. |
| T17-81 | Le robot du banc remet à zéro une demande de permission en attente d'un essai à l'autre (`HumanTester.kt`, vers 2330-2350). |
| CI-SONS | `ci-rouge.sh` lit aussi le job « Sound benches » et les rouges de `project-model` de la première tentative ; ce qu'il ne peut pas lire, il le dit. |

Fichiers :
- `scripts/bench/` : `rapport-zone.py`, `selftest.sh`, `pre-vol.sh`, `fusion-equipes.sh`, `ci-rouge.sh`, et leurs tests `test_*`
- `scripts/ci/controles-rapides.sh`
- `app/src/test/java/com/pocketstudio/app/` : `human/BenchPristine.kt`, `human/HumanTester.kt`, `rhythm/RepRvmExportTest.kt`, et `L35WizardFoldsTest.kt` (là où il est)
- `docs/audits/ultra/rep-banc-restes-rapport.md`, `docs/audits/ultra/rep-banc-restes-relecture.md`

Interdits : l'appli (`app/src/main`, `ui-components`, `engine`), `ci.yml`, `entree-paquet.sh`, `porte-paquet.sh`, `tampon.sh` (tenus par REP-BANC-PORTE-LARGE), `lots-ouverts.sh`, `HumanLucasBugsTest.kt`. Aucun test sauté, aucun contrôle rendu plus mou.

Tests de fin : les `test_*` touchés, les classes touchées, `controles-rapides.sh`, `selftest.sh` vert, relecture neuve, pré-vol `pre-vol.sh rep banc-restes`.
Le « fini » propose le texte de la règle d'usage, s'il y en a une ; le chef l'écrit à l'entrée.
