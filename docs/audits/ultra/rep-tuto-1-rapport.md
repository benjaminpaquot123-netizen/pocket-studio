# REP-TUTO-1 : rapport

Branche `eq/rep-tuto-1`, code testé `a3f83fb5`.

| Défaut | État | Preuve |
|---|---|---|
| RET-326 | tenté, cours techno seulement | `RepTuto1PartsInOrderTest` : rouge 55277bf5, vert ad70730b |
| RET-327 | tenté, cours techno seulement | même classe, mêmes commits |
| T12-11 | tenté | `RepTuto1WordsTest#bothHeardTheListenNowLineIsGone`, 14 langues, deux ordres : rouge c0c3b4ec, vert 301a491b |
| T12-11, exemple passé par « Suivant » (vu en relecture) | tenté | `RepTuto1WordsTest#theExampleLetGoIsAskedForNoMore` : rouge puis vert a3f83fb5 |
| T12-12 | tenté | `RepTuto1WordsTest#aStepMadeByHandIsSaidDoneByMe` : mêmes commits |
| T15-Ha | déjà fait | `RepTuto1ScreensTest#german*` (jump up, Pro, chapitres 3 et 4), vert d'emblée |
| T12-14 | déjà fait | `RepTuto1ScreensTest#theExampleLeavesTheSongAndUndoAlone` et `RepTuto1WordsTest#hearingTheExampleChangesNothing`, verts d'emblée |
| TUTOB-43 | déjà fait | `RepTuto1ScreensTest#rhythmFromSendInFrench` et `#rhythmFromSendInGerman`, verts d'emblée |

## Cause de RET-326 et RET-327
- Deux causes reproduites dans le code : le double toucher de « Suivant », et le saut des étapes déjà faites. Rien ne prouve que ce soit le geste exact de Benjamin.
- **Benjamin suivait très probablement un autre cours que `techno.json`**. Ses retours (`docs/RETOURS.md:323-328`) disent « 3/11 La ligne acide (la 303) », « 5/11 Comprendre les parties », le Drop en « 3/5 », « 11/11 Exporte ton morceau » : seuls `acid_techno` et `acidcore` ont cette forme. Le chapitre de `techno.json` a 7 étapes et n'est pas le cinquième.
- Dans `acid_techno` et `acidcore`, l'Intro 2 et la Montée n'ont aucune étape : l'Intro mène au Drop sur un seul « Suivant ». **Ce lot ne change rien à cela** : leurs json sont hors de la fiche. Même manque dans hard_techno, retro_techno, minimal, detroit et industrial_techno ; `house` n'a pas d'Intro 2.
- Donc RET-326 et RET-327 sont tentés pour le cours techno seulement. Ne pas les annoncer réglés à Benjamin avant un lot qui ajoute ces étapes dans ces json.

## Tests
tests: *RepTuto1*, TutoTest, T11DoItOpensTheMixTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1PartsInOrderTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1WordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto1ScreensTest.kt, docs/decisions/rep-tuto-1.md
chemin: Tuto, « Comprendre les parties » | test: RepTuto1PartsInOrderTest#everyListenStepIsShownInOrder
chemin: Tuto, « Suivant » touché deux fois | test: RepTuto1PartsInOrderTest#aDoubleTouchGoesOneStepOn
chemin: Tuto, bandeau Bravo | test: RepTuto1WordsTest#bothHeardTheListenNowLineIsGone
chemin: Tuto, étape déjà faite | test: RepTuto1WordsTest#aStepMadeByHandIsSaidDoneByMe

- `:project-model:test` entier : vert sur da3a5879 (intégration fusionnée), avec RepTuto1* : 1643 tests, 0 rouge.
- `garde-transverse.sh` entier : VERT sur a3f83fb5, 14 classes, 551 tests.
- Sur a3f83fb5 : 301 tests de l'appli, 0 rouge (RepTuto1*, TutoTest, T11DoItOpensTheMixTest, CountWordsTest, TutoReadabilityBudgetTest, TutoLot4Test, Coquille2SeatTest et une centaine de classes du tuto).
- Un test ancien avait rougi (`Tour6TutoPanelListenSkipTest`) : la garde du double toucher visait aussi une étape choisie à la main ; corrigé en 570c535d, test inchangé.
- Robot du tuto : 0 chapitre bloqué, 0 grave ; seulement des finitions (8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe).
- Aucun texte neuf, aucune clé orpheline, aucun json touché.

controle: tuto-sweep | code testé: a3f83fb5 | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Rien de vu sur un téléphone ; le siège de contrôle du tuto n'est pas joué (mode boost).
- RET-326 et RET-327 dans le cours que Benjamin suivait sans doute (voir « Cause ») : lot à ouvrir.
- Vu en relecture, d'avant ce lot, non pris : la garde du double toucher ne couvre pas « C'est fait » / « J'ai compris » (« Le mix : les volumes », niveau Pro, étapes `meters` puis `buses`).
