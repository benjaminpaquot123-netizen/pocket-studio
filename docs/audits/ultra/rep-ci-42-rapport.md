# REP-CI-42 : rapport

Branche `eq/rep-ci-42`, base `c2ba7ff3`, code `13c99d7f` (intégration `72c1a4504` fusionnée en `08c33f04b` : deux fichiers de `docs/` seulement). État : fiche faite.

Phrases d'acceptation : « dans ces 17 parcours, l'élément que le tuto demande de toucher est entier à l'écran, sous l'en-tête ; les réparations du lot Guide restent tenues, leurs tests restent verts » ; « pendant la fabrication du son, « Annuler » est entier à l'écran, et le test le voit vraiment ».

## Rouge A (17 parcours du tuto) : cause et correction
- Cause : depuis T12-20 (lot Guide), l'entrée `song.parts` de `GuideNav.kt` nommait toutes les parties (`part_play_0…N`). Cette liste sert aussi au tuto (`tutoPlaceFor`, `AppRoot.kt`). Dès que la première partie a défilé hors de vue, la suivante, à moitié sous l'en-tête de la page, devenait la cible : « coupé en haut, sous l'en-tête ».
- Preuve : `TutoJourneyPart*Test.*afro_house*` rouge à la tête d'origine, vert avec la correction.
- Correction (`5128163e`) : une seule partie visée, la première qui a sa propre ligne (section d'une seule partie), sinon la 0.
- Limite : une section pliée ouverte à la main, autre que la première partie seule, n'est plus entourée par le Guide ; on retombe sur « structure_switch », comme avant T12-20.

## Rouge B (`Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`) : cause et correction
- C'est le test, pas l'appli : l'export se fait (fichier créé, « Sauvegardé dans Musique »), `running` est déjà retombé quand le test regarde.
- Cause : depuis `3acfcdb1` (T12-49), « attends » suit le temps réel pendant un export ; le rendu du banc (1,2 s) finit pendant la seconde attendue. Mesure de PAQUET-42 : vert à `d8e88a8cb`, rouge à `98096606b`.
- Correction (`13c99d7f`, le test seul) : le rendu du banc tenu long (`benchEngine.renderMs`, comme `BenchTour1Test` ; le banc l'annule et le remet en fin de test). Rien d'assoupli : le test voit « Annuler » entier pendant que l'export tourne. `HumanTester.kt` et `BenchEngine.kt`, ouverts par le chef, n'ont pas été touchés : T12-49 et T16-02 restent tels quels.

## Rouge puis vert
- A : `TutoJourneyPart1Test`/`Part2Test` (afro_house) rouges sur `c2ba7ff3`, verts en `5128163e`.
- B : `Coquille2SeatTest#n2_…` rouge sur `5128163e`, vert en `13c99d7f`.

## À savoir
- Le commit `5128163e` porte par erreur une ligne Co-Authored-By avec un nom de modèle ; pas d'amend permis, laissé tel quel.
- Aucun des deux fichiers n'est changé sur les branches `eq/rep-*` et `eq/paquet-4*` vues (une quarantaine).

## Tests
tests: *TutoJourneyPart1Test, *TutoJourneyPart2Test, *TutoJourneyPart3Test, *Coquille2SeatTest, *RepGuide*, *SongGuideTest, *SongGuideRestoreTest, *RtlPunctuationTest, *GuideJourneyTest, *Tour9DoneBarGoesTest
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt, app/src/test/java/com/pocketstudio/app/ui/Coquille2SeatTest.kt
chemin: Morceau, parties du morceau (Guide et tuto) | test: TutoJourneyTest#theWholeCourse
chemin: Envoyer, autre export, « Annuler » pendant la fabrication | test: Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade

- `TutoJourneyPart1Test` 25, `Part2Test` 25, `Part3Test` 24 : verts, 0 échec (en `13c99d7f`).
- `Coquille2SeatTest` : 12, 0 échec, 1 saut connu (`drive`) (en `13c99d7f`).
- Tests du lot Guide : `RepGuideScreenTest` 9, `RepGuideMacrosSheetTest` 2, `RepGuideSongLanguageTest` 3, `SongGuideTest` 6, `SongGuideRestoreTest` 1, `RtlPunctuationTest` 3, `GuideJourneyTest` 2, `Tour9DoneBarGoesTest` 5 dont 1 saut : verts (en `08c33f04b`).
- `garde-transverse.sh` : VERT, 14 classes, 551 tests (en `08c33f04b`).
- `selftest.sh` : vert, 391 verts, 0 rouge, 0 en quarantaine (en `08c33f04b`).
- `:project-model:test` : non joué, project-model non touché.
- `pre-vol.sh rep ci-42` : lancé après la relecture, résultat dans le message au chef.
