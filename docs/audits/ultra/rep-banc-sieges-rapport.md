# REP-BANC-SIEGES : rapport

Branche `eq/rep-banc-sieges`, code `dd127c2c`, intégration `9453c95b` fusionnée en `44676277`. Le lot ne touche que le banc et ses tests, pas l'appli. États : « tenté », à constater par un testeur neuf.

| Défaut | État | Rouge → vert | Test qui le garde |
|---|---|---|---|
| T16-01 (grave) | tenté | e6610159 → eb66d951 | `BenchShareMenuPicksTest#anAppPickedInTheMenuIsToldToTheApp` |
| T16-02 (grave) | tenté, la cause est le banc | a7523090 → 3acfcdb1 | `RepBancSiegesExportTest#theBenchsEngineSaysFullOnlyOnceTheFileIsWritten` |
| T12-49 | tenté, la cause est le banc | a7523090 → 3acfcdb1 | `RepBancSiegesWaitTest#theSecondsWaitedAreGivenToTheExport` |
| T12-50 | tenté, cause des sièges non prouvée | ae1deefa → 1b344f46 | `RepBancSiegesScreenTest#aGestureThatOpensASongIsWaitedForWhileTheBenchIsBusy` |
| T12-48 | tenté, doublon non retrouvé | 4d981db6 → 5cb750a5 | `RepBancSiegesDottedTest` |
| T15-Ia, exemple du glossaire | tenté, la cause est le banc | 93671b95 → 261834f4 | `RepBancSiegesSoundTest#theExampleOfAHelpIsHeard` |
| T15-Ia, feuille « Ta prise » | déjà fait : vert d'emblée | aucun | `RepBancSiegesSoundTest#theTakesSheetComesAtTheRightMoveWithItsButtonsBars`, `#aTakeDoesNotGrowWhileTheBenchWorks` |

Constats de la relecture neuve, corrigés aussi (1cc1045e → bf4fec85) : un rendu du banc qui se fige est arrêté et dit (`RepBancSiegesExportTest#aStuckRenderOfTheBenchIsStoppedAndSaid`) ; l'attente d'ouverture après un geste est écrite dans le journal ; une note en pointillé hors de la grille n'est plus comptée (`RepBancSiegesDottedTest#aDottedNoteUnderTheGridsRowsIsNotDrawnNorCounted`).

## Ce que les mesures disent
- **Export (T16-02, T12-49).** Sur un morceau de 8 pistes, le moteur du banc affichait « 100 % » pendant 5 087 ms sur 6 766 ms : tout le temps du rendu. Après : 0 ms sur 6 718 ms. Ce rendu est simulé (un programme qui dort 5 s puis copie un son) ; les « 150 s à 100 % » des sièges n'ont pas été rejouées. L'appli seule, avec un moteur qui dit vrai, restait déjà 0 ms à « 100 % » (`#theAppsCounterDoesNotStayAtFullWhenTheEngineSaysTheTruth`).
- **Écran après un geste (T12-50).** Les écrans que les sièges disaient vides sont complets dans le dépôt (`tour-9/controle/t9-07/a/screen-18.txt` : 74 lignes ; `t9-27/a/screen-47.txt` : 74). L'écriture du texte n'est donc pas en cause, et ce qui manquait à l'affichage du siège reste inconnu. Prouvé et réparé : un morceau ouvert par un geste, banc chargé, laissait « Ouverture du projet… » à l'écran.
- **Vue texte (T12-48).** Dans les sièges de contrôle du tour 9, aucune ligne n'est écrite deux fois au même endroit. Seul faux doublon trouvé : un bouton dont le nom tient sur deux lignes, réparé. Les notes en pointillé n'étaient dites que par le bouton « Encore N notes ».
- **Glossaire (T15-Ia).** Le bouton disait « ■ Arrêter l'écoute » pendant que le banc écrivait « rien ne joue ». Quitter l'aide en écoutant ne se reproduit pas (`Restes4HelpListenTest`, sans banc).
- **« Ta prise » (T15-Ia).** La feuille arrive après la mesure de fin, avec les mesures dites par le bouton, même avec un banc chargé. L'écart « 4 mesures » contre « 1 » du siège n'a pas été reproduit.

## Contrôles de fin, sur fa5c919c (le 2026-12-22)

- Tests ciblés de la fiche : tous verts, 0 échec. `garde-transverse.sh` : VERT (14 classes, 551 tests). `shards.py selftest` et `policy` : OK.
- **Self-test du banc : ROUGE**, 391 verts, 1 rouge : `BenchShareMenuPicksTest#drive : saut hors de la liste des sauts connus`. Aucun test n'échoue : c'est le point d'entrée du siège, sauté hors d'un tour. La classe est déclarée dans `KNOWN_SKIPS` (`shards.py`), mais le self-test lit une seconde liste, `scripts/bench/selftest-sauts-connus.txt`, qui n'est pas dans les fichiers de la fiche : pas touchée. Ligne à y ajouter :

  `BenchShareMenuPicksTest#drive | seat entry point, only with -Phuman.dir | 2026-12-22 | lot REP-BANC-SIEGES (new bench class)`

  Vérifié sur une copie de la liste, hors du dépôt : la borne l'accepte, et le verdict rejoué sur les mêmes résultats donne 391 verts, 0 rouge.

## Ce qui n'est pas vert ou pas mesuré

- Self-test du banc rouge tant que la ligne ci-dessus n'est pas ajoutée (hors fiche, au chef).
- La durée d'un export sur un vrai téléphone n'est pas mesurée : au banc, l'encodeur AAC est une copie.
- Le banc sait que l'exemple du glossaire joue, il n'en écoute pas le son.
- Pendant un rendu long, le compteur du banc avance de moins en moins vite et reste affiché à 98 % (vers 80 s) : ps_render ne dit pas où il en est.
- Le self-test du banc ne joue pas les classes `RepBancSieges*` (ses filtres prennent `Bench*` et `Tour*AppProof*`) ; la CI les joue.
- `RepBancSiegesScreenTest#anOpeningWithTheBenchAtRestIsShownAsItIsAfterAGesture` peut rougir à tort si, sur une machine très chargée, le geste et la lecture de l'écran prennent plus de 10 s : l'appli cesse alors d'attendre (`ProjectOpening.WAIT_MS`).
- Aucun siège n'a été rejoué : un correcteur n'en joue pas.
- Deux commits déjà poussés (eb1e3745, annulé ensuite, et e6610159) portent une ligne « Co-Authored-By » qui nomme un modèle, contre la consigne d'ouverture du lot (« aucun nom de modèle dans les commits »). Ni amend ni force-push : ils restent.

## Pour le portail
tests: *RepBancSieges*, *BenchShareMenuPicksTest, *BenchSelfTest, *Tour5AppProofTest, *Tour9LongShareTest, *ExportServiceTest, *L20LongExportShareTest, *BenchExportRunAtRestTest, *HumanTesterSeesDrawnNotesTest, *BenchScreenTextOverlayTest
fichiers: app/src/test/java/com/pocketstudio/app/human/HumanTester.kt, app/src/test/java/com/pocketstudio/app/human/BenchEngine.kt, app/src/test/java/com/pocketstudio/app/human/ScreenText.kt, app/src/test/java/com/pocketstudio/app/human/BenchShareMenuPicksTest.kt, app/src/test/java/com/pocketstudio/app/human/RepBancSieges*Test.kt, app/src/test/java/com/pocketstudio/app/export/RepBancSiegesExportTest.kt, scripts/ci/shards.py, docs/decisions/rep-banc-sieges.md, docs/audits/ultra/rep-banc-sieges-rapport.md, docs/audits/ultra/rep-banc-sieges-relecture.md
chemin: Partager, menu d'Android | test: BenchShareMenuPicksTest#anAppPickedInTheMenuIsToldToTheApp
chemin: Partager, export en cours | test: RepBancSiegesWaitTest#theSecondsWaitedAreGivenToTheExport
chemin: ouverture d'un morceau par un geste | test: RepBancSiegesScreenTest#aGestureThatOpensASongIsWaitedForWhileTheBenchIsBusy
chemin: Rythme, aide « Swing » | test: RepBancSiegesSoundTest#theExampleOfAHelpIsHeard
chemin: Pad Live, « Ta prise » | test: RepBancSiegesSoundTest#theTakesSheetComesAtTheRightMoveWithItsButtonsBars
corrige: T16-01 | gravité: grave | rejeu impossible : le défaut est dans le menu du banc, pas dans l'appli ; gardé par BenchShareMenuPicksTest#anAppPickedInTheMenuIsToldToTheApp
corrige: T16-02 | gravité: grave | rejeu impossible : le défaut est dans le moteur d'export du banc, en temps réel ; gardé par RepBancSiegesExportTest#theBenchsEngineSaysFullOnlyOnceTheFileIsWritten
