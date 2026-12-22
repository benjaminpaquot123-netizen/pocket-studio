# REP-TUTO-1 : rapport

Branche `eq/rep-tuto-1`, code testé `570c535d`.

| Défaut | État | Preuve |
|---|---|---|
| RET-326 | tenté | `RepTuto1PartsInOrderTest` : rouge 55277bf5, vert ad70730b |
| RET-327 | tenté | même classe, mêmes commits |
| T12-11 | tenté | `RepTuto1WordsTest#bothHeardTheListenNowLineIsGone`, 14 langues, deux ordres : rouge c0c3b4ec, vert 301a491b |
| T12-12 | tenté | `RepTuto1WordsTest#aStepMadeByHandIsSaidDoneByMe` : mêmes commits |
| T15-Ha | déjà fait | `RepTuto1ScreensTest#german*` (jump up, Pro, chapitres 3 et 4), vert d'emblée |
| T12-14 | déjà fait | `RepTuto1ScreensTest#theExampleLeavesTheSongAndUndoAlone` et `RepTuto1WordsTest#hearingTheExampleChangesNothing`, verts d'emblée |
| TUTOB-43 | déjà fait | `RepTuto1ScreensTest#rhythmFromSendInFrench` et `#rhythmFromSendInGerman`, verts d'emblée |

## Cause de RET-326 et RET-327
- Deux causes reproduites dans le code : le double toucher de « Suivant », et le saut des étapes déjà faites. Rien ne prouve que ce soit le geste exact de Benjamin.
- À trancher par le chef : ses captures disent « étape 1/5 » et « étape 3/5 » (`docs/RETOURS.md:325-327`). Le chapitre techno a 7 étapes, déjà dans la version 0.22.364. Un chapitre à 5 étapes existe dans acid_techno, acidcore, hard_techno, retro_techno, minimal, detroit et industrial_techno : il n'a ni Intro 2 ni Montée. S'il était dans un de ces cours, ce lot ne lui montrera pas ces deux parties : il faut un lot qui les ajoute dans leurs json (hors de cette fiche).

## Tests
tests: *RepTuto1*, TutoTest, T11DoItOpensTheMixTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1PartsInOrderTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1WordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1ScreensTest.kt, docs/decisions/rep-tuto-1.md
chemin: Tuto, « Comprendre les parties » | test: RepTuto1PartsInOrderTest#everyListenStepIsShownInOrder
chemin: Tuto, « Suivant » touché deux fois | test: RepTuto1PartsInOrderTest#aDoubleTouchGoesOneStepOn
chemin: Tuto, bandeau Bravo | test: RepTuto1WordsTest#bothHeardTheListenNowLineIsGone
chemin: Tuto, étape déjà faite | test: RepTuto1WordsTest#aStepMadeByHandIsSaidDoneByMe

- `:project-model:test` entier : vert (exécuté avant 570c535d, le modèle n'est pas touché par ce lot).
- `garde-transverse.sh` entier : VERT, 14 classes, 551 tests, joué juste avant 570c535d, qui ne change que deux lignes de `TutoController.kt`.
- Sur 570c535d : 300 tests de l'appli, 0 rouge (RepTuto1*, TutoTest, T11DoItOpensTheMixTest, CountWordsTest, TutoReadabilityBudgetTest, TutoLot4Test, Coquille2SeatTest et une centaine de classes du tuto).
- Un test ancien avait rougi (`Tour6TutoPanelListenSkipTest`) : la garde du double toucher visait aussi une étape choisie à la main ; corrigé en 570c535d, test inchangé.
- Robot du tuto : 0 chapitre bloqué, 0 grave ; seulement des finitions (8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe).
- Aucun texte neuf, aucune clé orpheline, aucun json touché.

controle: tuto-sweep | code testé: 570c535d | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Rien de vu sur un téléphone ; le siège de contrôle du tuto n'est pas joué (mode boost).
- La cause exacte du retour de Benjamin reste à confirmer (voir « Cause »).
