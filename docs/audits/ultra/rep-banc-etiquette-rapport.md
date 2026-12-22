# REP-BANC-ETIQUETTE : rapport

Branche `eq/rep-banc-etiquette`, code `55af7290`. Le lot ne touche que le banc et une ligne par classe de test ; ni l'appli, ni le corps d'un test, ni Gradle.

La garde transverse trouve ses classes par une étiquette : la ligne `@com.pocketstudio.app.GardeTransverse`, seule, en début de ligne, au-dessus de la classe. `scripts/bench/garde-transverse.sh --list` les nomme.

| Phrase d'acceptation | Preuve (`scripts/bench/test_garde_transverse.sh`, rouge 83f1fc59 → vert 55af7290) |
|---|---|
| 1. La garde joue les classes étiquetées, `--list` les nomme | « --list names the labelled classes… » |
| 2. Une ligne dans le fichier suffit | « one line in its file puts a class in the guard » ; une étiquette mal posée est refusée (code 2), jamais ignorée |
| 3. Aucune classe jouée deux fois, aucune perdue | « no class is played twice », « the 56 classes played before the label are all still played » |
| 4. Une classe tenue garde sa ligne | « a line added by hand… is played » ; noms plus bas |
| 5. `:project-model:test` reste joué | « the language tests are still asked » |
| 6. `garde-classes.txt` vide ne lance pas toute l'appli | « with the anchor alone… » ; voir plus bas |

Rouge avant : 6 contrôles sur 15 avec l'ancien script ; 0 après.

## Ce qui change
- Avant : 14 classes écrites dans le script et 42 dans `garde-classes.txt`, 56 en tout. Après : 48 étiquetées, 8 écrites, les mêmes 56.
- **Durée de `garde-transverse.sh`, joué en entier, VERT les deux fois.** Avant : 14 classes, 551 tests, 11 min 16 s (9 min dites par le script), première compilation de la machine comprise. Après : 48 classes, 754 tests, 15 min 41 s (15 min dites), sans cette compilation. L'écart réel est donc plus grand que 4 min 25 s ; il n'a pas été mesuré à froid.
- Chaque lot qui joue la garde paie ce temps en plus. Le pré-vol de paquet, lui, joue les mêmes classes qu'avant : seulement réparties autrement.

## La ligne d'ancrage (phrase 6)
Avec un `garde-classes.txt` sans aucune classe, `entree-paquet.sh` appellerait Gradle sans filtre : toute l'appli serait jouée. `entree-paquet.sh` étant interdit à ce lot, une classe libre, `RestesAAppRootSongWordTest`, garde sa ligne pour toujours et ne reçoit jamais l'étiquette. L'en-tête du fichier le dit et le test le garde.

## Classes non étiquetées
| Classe | Raison |
|---|---|
| `Tour5BloquantsTest`, `HumanLucasBugsTest` | fichier tenu : paquet 46, REP-BARRES, REP-TESTS |
| `Tour8PlusRowsFitTest` | fichier tenu : REP-ASSISTANT, REP-BARRES |
| `Coquille2SeatTest` | fichier tenu : REP-CI-42 |
| `TutoJourneyPart1Test`, `Part2`, `Part3` | fichiers libres, mais `theWholeCourse` est rouge (hérité) : étiquetées, elles rendraient la garde rouge pour tous les lots. À étiqueter quand REP-CI-42 est entré |
| `RestesAAppRootSongWordTest` | l'ancre, voir plus haut |

Les classes des trois lignes ajoutées par le paquet 44 (`PadLiveTouchCountTest`, `HelpCoverageTest`, `PadLive1PartyTakeTest`) restent écrites : une ligne à la main marche toujours.

## Ce qui n'est pas vert
Les 8 lignes écrites de `garde-classes.txt`, jouées sur c14bd365 : 125 tests, 19 rouges, 13 min 35 s. Aucune de ces classes n'est touchée par ce lot.
- 17 rouges `TutoJourneyPart1/2/3Test#theWholeCourse` et `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : hérités, annoncés par le chef, REP-CI-42 les répare.
- `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` (ligne 272) : non annoncé, mais connu (`INSTABLES.md` 53-54, tenu par REP-TESTS). **Rouge aussi rejoué seul ici** (9 tests, 1 rouge), alors que les notes le disaient vert seul. Non rejoué sur l'intégration sans ce lot.

`scripts/ci/controles-rapides.sh` : tout est vert (7 min 46 s, c14bd365).

## Hors de la fiche, au chef
- La CI ne joue pas `test_garde_transverse.sh`. Ligne à ajouter à `scripts/ci/controles-rapides.sh` : `bash scripts/bench/test_garde_transverse.sh` (environ 1 s).
- Texte proposé pour la règle d'usage : « Garde transverse par étiquette : un rouge de CI sur un test transverse sans étiquette la lui met dans le même réveil : la ligne `@com.pocketstudio.app.GardeTransverse` au-dessus de sa classe, et sa ligne quitte `scripts/bench/garde-classes.txt` dans le même commit. Si un lot ouvert tient le fichier, la classe garde ou reçoit une ligne dans `garde-classes.txt` jusqu'à la fin de ce lot. La ligne de `RestesAAppRootSongWordTest` ne part jamais. »

## Pour le portail
tests: *RestesAAppRootSongWordTest
fichiers: scripts/bench/garde-transverse.sh, scripts/bench/garde-classes.txt, scripts/bench/test_garde_transverse.sh, app/src/test/java/com/pocketstudio/app/GardeTransverse.kt, app/src/test/java/com/pocketstudio/app/AideRestes1RecetteHindiTest.kt, app/src/test/java/com/pocketstudio/app/AppContractsTest.kt, app/src/test/java/com/pocketstudio/app/audit/CaptureMatrixTest.kt, app/src/test/java/com/pocketstudio/app/audit/LanguagesScanTest.kt, app/src/test/java/com/pocketstudio/app/audit/ScreenScanTest.kt, app/src/test/java/com/pocketstudio/app/coquille/Coquille7GuideOnMixTest.kt, app/src/test/java/com/pocketstudio/app/guide/Tour7Guide2LookTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchAmeneesTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchRecetteTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchSelfTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchTour1Test.kt, app/src/test/java/com/pocketstudio/app/human/BenchTour4Test.kt, app/src/test/java/com/pocketstudio/app/human/HumanPadLivePersonasTest.kt, app/src/test/java/com/pocketstudio/app/nav/HomeAndPadsTest.kt, app/src/test/java/com/pocketstudio/app/nav/KeyActionsGestureTest.kt, app/src/test/java/com/pocketstudio/app/nav/OpenOnPadsTest.kt, app/src/test/java/com/pocketstudio/app/nav/PlayingRecomposeTest.kt, app/src/test/java/com/pocketstudio/app/nav/SpacesTest.kt, app/src/test/java/com/pocketstudio/app/nav/ThumbBarBigTextTest.kt, app/src/test/java/com/pocketstudio/app/nav/Tour6GuideCoversTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutF20bThumbTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutLeftThumbD2Test.kt, app/src/test/java/com/pocketstudio/app/remix/Ec17ThumbRowAfterSeparationTest.kt, app/src/test/java/com/pocketstudio/app/remix/RemixRecipesV36Test.kt, app/src/test/java/com/pocketstudio/app/rhythm/F02TutoKitWholeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/Lot6VmTutoKitNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RhythmHeadTutoTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/T11RTutoCrossSaidTest.kt, app/src/test/java/com/pocketstudio/app/session/T13DoneBarSparesMenuTest.kt, app/src/test/java/com/pocketstudio/app/synth/S17TutoRollBringsDottedTest.kt, app/src/test/java/com/pocketstudio/app/synth/Tour8KeyboardBigFontTest.kt, app/src/test/java/com/pocketstudio/app/tuto/T14Tuto4GridTextsWholeTest.kt, app/src/test/java/com/pocketstudio/app/tuto/T4BarPagesInSightTest.kt, app/src/test/java/com/pocketstudio/app/tuto/T4GhostLongPressMenuTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour6TutoFlechesRollTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour6TutoPadNamesTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour8TutoGesturesDoItTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour9TutoDoItLeavesTheGestureTest.kt, app/src/test/java/com/pocketstudio/app/tuto/TutoReadabilityBudgetTest.kt, app/src/test/java/com/pocketstudio/app/ui/Coquille3SeatTest.kt, app/src/test/java/com/pocketstudio/app/ui/L17ShellScanTest.kt, app/src/test/java/com/pocketstudio/app/ui/StillPadsEverywhereTest.kt, app/src/test/java/com/pocketstudio/app/ui/Tour11NoTechWordTest.kt, app/src/test/java/com/pocketstudio/bentest/BoutonsV37Test.kt, app/src/test/java/com/pocketstudio/bentest/RecetteRepriseTest.kt, app/src/test/java/com/pocketstudio/bentest/RemixBancV374Test.kt, app/src/test/java/com/pocketstudio/bentest/ScenariosVraisEcransTest.kt, docs/audits/ultra/rep-banc-etiquette-rapport.md, docs/audits/ultra/rep-banc-etiquette-relecture.md
chemin: banc, garde-classes.txt, la ligne d'ancrage (le lot ne touche aucun écran ; l'étiquette est gardée par test_garde_transverse.sh) | test: RestesAAppRootSongWordTest#appRootShowsNoProjetWord
