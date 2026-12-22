# REP-BANC-RESTES-2 : les derniers restes du banc et des portes (2026-12-22)

Rôle : banc. Branche : `eq/rep-banc-restes-2`, partie de `eq/rep-banc-restes` (`e383b74355a1fadd98faa9c2da4363ea8b32e067`).
Fusionner d'abord : l'intégration, puis `eq/rep-banc-porte-large` (`de7b9342b8f2cb04363f576be39bace13f4a590a`). Entre avec le deuxième train.

Première étape de chaque point : son test rouge. Vert d'emblée = « déjà fait », avec le test en preuve.

| Repère | Phrase d'acceptation |
|---|---|
| TUYAU-SUITE | Plus de verdict au hasard sous `pipefail` : les `… \| grep -q` listés dans `rep-banc-restes-rapport.md` (section TUYAU-CASSE) lisent le tuyau jusqu'au bout, et un test refuse tout nouveau `\| grep -q` dans un script sous `pipefail` de `scripts/bench` et `scripts/ci`. |
| APRES-DOCS | Un lot relu n'est plus refusé par `pre-vol.sh` (boucle « après ») parce que l'intégration n'a avancé que sous `docs/`. Un vrai changement de code après la relecture reste refusé. |
| FAUX-FIGE | `gradle-file.sh` ne prend plus un long test silencieux mais vivant pour un test figé (le processus de test consomme du processeur : il attend) ; un test vraiment figé s'arrête toujours. |
| TESTS-MODELE | Une classe de `project-model` écrite sur la ligne « tests: » est refusée tout de suite par `pre-vol.sh`, avec une phrase claire, et non après l'ouverture de la porte. |
| FETCH-TETE | `controles-rapides.sh` sur une tête pas encore poussée dit « tête non poussée » et joue tout le reste, au lieu de s'arrêter en rouge à `garde-integration.sh --fetch`. Une tête poussée garde les mêmes contrôles qu'avant. |
| PORTE-COUPEE | Une porte large arrêtée juste avant le commit des traces reprend seule au lancement suivant, sans remise en état à la main (moyen de la relecture de PORTE-LARGE), plus ses mineurs simples. |
| FICHES-TROU | Les restes de REP-BANC-FUSION : `verifie-fiches` ne laisse plus passer une suppression de fichier, et un fichier renommé est vu comme tel (voir `rep-banc-fusion-rapport.md`). |
| VOIX-REMIX | `HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly` (« no progress: [download, separate, analyse, decode] ») : cause cherchée ; réparé si elle est dans le test, sinon dite. |

Fichiers :
- `scripts/bench/` : `pret.sh`, `porte-paquet.sh`, `entree-paquet.sh`, `tampon.sh`, `garde-integration.sh` (les tuyaux seulement, jamais la liste `pardons`), `audit-emulator.sh`, `pre-vol.sh`, `rapport-zone.py`, `gradle-file.sh`, `verifie-fiches` et son script, `selftest.sh`, et leurs tests `test_*`
- `scripts/ci/controles-rapides.sh`, `scripts/check-jni.sh`, `scripts/host-tests.sh`, `scripts/local-release.sh` (les tuyaux seulement)
- `app/src/test/java/com/pocketstudio/app/human/HumanRemixJourneyTest.kt`
- `docs/audits/ultra/rep-banc-restes-2-rapport.md`, `docs/audits/ultra/rep-banc-restes-2-relecture.md`

Interdits : l'appli (`app/src/main`, `ui-components`, `engine`), `ci.yml`, `lots-ouverts.sh`, `HumanLucasBugsTest.kt`, `eq/paquet-47`. Aucun contrôle affaibli, aucun test sauté.

Tests de fin : les `test_*` touchés, `controles-rapides.sh`, `selftest.sh` vert, relecture neuve, pré-vol `pre-vol.sh rep banc-restes-2`.
Le « fini » propose le texte de la règle d'usage, s'il y en a une ; le chef l'écrit à l'entrée.
