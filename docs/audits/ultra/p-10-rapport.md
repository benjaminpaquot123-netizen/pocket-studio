# P-10 : petites pièces communes (rapport final)

Base : c943e4e56713bdbf69a083fbfeef4f74ef4463d9, puis fusion de l'intégration 62a333367d18f3fe90681ff3a1665cf8578b4b8f (76ee92958cb1c6f826325857e40f105a3df76a7c). Branche : `eq/p-10`. Code testé : da2083b6be1588a033bdf13657d1a7df89cd392c (le code de l'appli est celui de 83b89701823c8d847231624119fe1dd610a43d3b ; seuls des papiers ont changé depuis). La base contient le paquet 52 (78733ee77a). Tout est « tenté » (pas encore constaté par un testeur neuf).

tests: *P10SongPlaceTest *P10SongKeyTest *P10CutTouchTest *P10SlantTest *P10FileNamesTest *P10SilentTakeTest *P10FrozenOffTest *P10GlossaryTest *P10PartHeaderTest *P10SliderRtlTest *P10AcidTitleTest *P10ModeChipTest *CutF50Test *CutZoomGestureTest *RemixLeftThumbSeatTest *C18t46FingerTest *C18t72StemFilesTest *C18t25RemixPlaceTest *C18t49HuitMesuresTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/GlossaryPage.kt app/src/main/java/com/pocketstudio/app/remix/CutWave.kt app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmHarmony.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixStart.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmUseSong.kt app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt app/src/test/java/com/pocketstudio/app/P10GlossaryTest.kt app/src/test/java/com/pocketstudio/app/P10ModeChipTest.kt app/src/test/java/com/pocketstudio/app/P10SliderRtlTest.kt app/src/test/java/com/pocketstudio/app/P10SongKeyTest.kt app/src/test/java/com/pocketstudio/app/P10SongPlaceTest.kt app/src/test/java/com/pocketstudio/app/acid/P10AcidTitleTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t49HuitMesuresTest.kt app/src/test/java/com/pocketstudio/app/remix/CutF50Test.kt app/src/test/java/com/pocketstudio/app/remix/CutZoomGestureTest.kt app/src/test/java/com/pocketstudio/app/remix/P10CutTouchTest.kt app/src/test/java/com/pocketstudio/app/remix/P10SlantTest.kt app/src/test/java/com/pocketstudio/app/remix/RemixLeftThumbSeatTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P10FileNamesTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P10FrozenOffTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P10SilentTakeTest.kt app/src/test/java/com/pocketstudio/app/ui/P10PartHeaderTest.kt project-model/src/main/kotlin/com/pocketstudio/model/Arrangement.kt project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt project-model/src/main/kotlin/com/pocketstudio/model/TrackRoles.kt project-model/src/main/resources/i18n/ar/aide1.json project-model/src/main/resources/i18n/ar/p_10.json project-model/src/main/resources/i18n/ar/restes.json project-model/src/main/resources/i18n/ar/tuto.json project-model/src/main/resources/i18n/de/aide1.json project-model/src/main/resources/i18n/de/p_10.json project-model/src/main/resources/i18n/de/restes.json project-model/src/main/resources/i18n/de/tuto.json project-model/src/main/resources/i18n/en/aide1.json project-model/src/main/resources/i18n/en/p_10.json project-model/src/main/resources/i18n/en/restes.json project-model/src/main/resources/i18n/en/tuto.json project-model/src/main/resources/i18n/es/aide1.json project-model/src/main/resources/i18n/es/p_10.json project-model/src/main/resources/i18n/es/restes.json project-model/src/main/resources/i18n/es/tuto.json project-model/src/main/resources/i18n/hi/aide1.json project-model/src/main/resources/i18n/hi/p_10.json project-model/src/main/resources/i18n/hi/restes.json project-model/src/main/resources/i18n/hi/tuto.json project-model/src/main/resources/i18n/id/aide1.json project-model/src/main/resources/i18n/id/p_10.json project-model/src/main/resources/i18n/id/restes.json project-model/src/main/resources/i18n/id/tuto.json project-model/src/main/resources/i18n/it/aide1.json project-model/src/main/resources/i18n/it/p_10.json project-model/src/main/resources/i18n/it/restes.json project-model/src/main/resources/i18n/it/tuto.json project-model/src/main/resources/i18n/ja/aide1.json project-model/src/main/resources/i18n/ja/p_10.json project-model/src/main/resources/i18n/ja/restes.json project-model/src/main/resources/i18n/ja/tuto.json project-model/src/main/resources/i18n/ko/aide1.json project-model/src/main/resources/i18n/ko/p_10.json project-model/src/main/resources/i18n/ko/restes.json project-model/src/main/resources/i18n/ko/tuto.json project-model/src/main/resources/i18n/nl/aide1.json project-model/src/main/resources/i18n/nl/p_10.json project-model/src/main/resources/i18n/nl/restes.json project-model/src/main/resources/i18n/nl/tuto.json project-model/src/main/resources/i18n/pl/aide1.json project-model/src/main/resources/i18n/pl/p_10.json project-model/src/main/resources/i18n/pl/restes.json project-model/src/main/resources/i18n/pl/tuto.json project-model/src/main/resources/i18n/pt-BR/aide1.json project-model/src/main/resources/i18n/pt-BR/p_10.json project-model/src/main/resources/i18n/pt-BR/restes.json project-model/src/main/resources/i18n/pt-BR/tuto.json project-model/src/main/resources/i18n/tr/aide1.json project-model/src/main/resources/i18n/tr/p_10.json project-model/src/main/resources/i18n/tr/restes.json project-model/src/main/resources/i18n/tr/tuto.json project-model/src/main/resources/i18n/zh-CN/aide1.json project-model/src/main/resources/i18n/zh-CN/p_10.json project-model/src/main/resources/i18n/zh-CN/restes.json project-model/src/main/resources/i18n/zh-CN/tuto.json project-model/src/test/kotlin/com/pocketstudio/model/P10AnchoredSongTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10BassoonTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10CellBeatsTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10GuessTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10PassageBarsTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10PolishUndoTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10SongBarsTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P10StretchTest.kt project-model/src/test/kotlin/com/pocketstudio/model/ProjectModelTest.kt ui-components/src/main/java/com/pocketstudio/ui/Components.kt

## Liste des chemins

chemin: S-n3-1 | test: P10SongPlaceTest#theSongStaysOnTheDropWhenAPartComesBackBeforeIt
chemin: C18-remix-188 | test: P10SongKeyTest#theEmptyBassLineStartsFromTheSongsKey
chemin: C18-remix-188 | test: P10SongKeyTest#aProjectBuiltFromTheSongHasItsBassLineInKey
chemin: V1-158 | test: P10CutTouchTest#aTouchOnTheCurveOnlyMovesTheLine
chemin: V1-158 | test: RemixLeftThumbSeatTest#a7_theLeftThumbChoosesAVoicePieceByItsBoxNotByTheCurve
chemin: S-46-3 | test: P10SlantTest#aLinePulledAslantUpIsTaken
chemin: R-72-222 | test: P10FileNamesTest#aTouchEmojiLeavesNoSign
chemin: R-72-222 | test: P10FileNamesTest#anIndianNameKeepsItsJoiner
chemin: S-72-3 | test: P10SilentTakeTest#aTakeAtVolumeZeroMakesNoSilentFile
chemin: S-72-3 | test: P10SilentTakeTest#aTakeAfterTheEndOfTheSongMakesNoSilentFile
chemin: S-72-3 | test: P10SilentTakeTest#aTakeAfterTheEndOfItsSceneMakesNoSilentFile
chemin: S-72-4 | test: P10FrozenOffTest#aFrozenTrackTurnedOffIsNotSaidEmpty
chemin: V2-169 | test: P10GlossaryTest#theTakesDoNotLookLikeButtons
chemin: V2-303 | test: P10PartHeaderTest#theTitleHasAButtonsColourOnlyWhenItOpensTheList
chemin: V2-309 | test: P10SliderRtlTest#inArabicTheColourRunsFromTheRightEdge
chemin: S-11-1 | test: C18t49HuitMesuresTest#eightBarsFromBar33At110MakeASongOfEightBars
chemin: S-acid-1 | test: P10AcidTitleTest#theTitleIsOneLineOnASmallScreenAt200

controle: tuto-sweep | code testé: 2604cc3eb697fc80eae267825176ffdfafb020a5 | bloqués: 0 | graves neufs: 0

Prouvés par un test du modèle (`project-model/src/test`), que les lignes « chemin: » n'admettent pas :
- S-n3-1 : `P10AnchoredSongTest#theSongStaysOnTheDropWhenItsIntroGoesAndAnotherComes`, `P10AnchoredSongTest#theSongStaysOnTheDropAfterTheProjectWasClosed`
- V2-204 : `P10GuessTest#theChordsStayTheSameWhenATracksSoundChanges`
- S-28a-4 : `P10StretchTest#aTempoNearlyTheSongsDoesNotDrift`
- S-11-1 : `P10PassageBarsTest#eightBarsAreEightBarsAtEveryTempoWhereverTheyAreTaken`
- S-n5-2 : `P10BassoonTest#aBassoonIsNoBassInAnyLanguage`
- V1-137 : `P10PolishUndoTest#theHelpNamesTheUndoAsTheButtonDoes`

## Défauts

corrige: S-n3-1 | gravité: moyen
corrige: C18-remix-188 | gravité: mineur
corrige: V2-204 | gravité: mineur
corrige: V1-158 | gravité: mineur
corrige: S-46-3 | gravité: mineur
corrige: R-72-222 | gravité: mineur
corrige: S-72-3 | gravité: mineur
corrige: S-72-4 | gravité: mineur
corrige: V2-169 | gravité: mineur
corrige: V2-303 | gravité: mineur
corrige: V2-309 | gravité: mineur
corrige: S-28a-4 | gravité: mineur
corrige: S-11-1 | gravité: mineur
corrige: S-n5-2 | gravité: mineur
en partie: V1-137 | gravité: mineur
corrige: S-acid-1 | gravité: mineur
en partie: S-91-7 | gravité: mineur

| Point | Phrase | Test | Commit vert | Note |
|---|---|---|---|---|
| S-n3-1 | Ma chanson est posée sur le Drop, je retire ce qui précède puis j'ajoute une partie devant : elle reste sur le Drop. | P10AnchoredSongTest, P10SongPlaceTest | 031753125b | champ `Remix.anchored` ; un ancien projet s'ouvre sans rien perdre (`control_anOlderProjectOpensWithoutLosingAnything`) |
| C18-remix-188 | Le projet prend la tonalité de la chanson et la 303 vide part de cette note. | P10SongKeyTest | 32311d4253 | une 303 déjà écrite garde ses notes |
| V2-204 | Je change le son d'une piste : les accords du morceau restent les mêmes. | P10GuessTest | 28b59ca56b | rôle lu dans les notes ; mesuré : 7 133 accords justes sur 8 646 avant comme après |
| V1-158 | Je touche la courbe : seule la ligne orange bouge, aucun bout n'est coché. | P10CutTouchTest | 06b4e61c65 | le pouce gauche choisit un bout par sa case, dans la liste sous la courbe (`RemixLeftThumbSeatTest#a7_theLeftThumb…`) |
| S-46-3 | Je tire un trait en biais vers le haut là où la page ne défile pas : il est pris. | P10SlantTest | 8304dd15d7 |  |
| R-72-222 | Une piste nommée avec un emoji « touche » (1️⃣) ou un nom indien donne un fichier au nom propre, sans signe perdu ni tiret en trop. | P10FileNamesTest | 58447eac17 |  |
| S-72-3 | J'exporte mes pistes : une prise à volume zéro ou placée après la fin ne donne pas un fichier muet. | P10SilentTakeTest | b8afa38536 |  |
| S-72-4 | Une piste gelée n'est pas dite « (vide) ». | P10FrozenOffTest | a5aeb932db | dite « (coupée) » |
| V2-169 | Je touche « À la maison » : la variante joue, ou elle ne ressemble pas à un bouton. | P10GlossaryTest | a3e59e89f6 | elle ne ressemble plus à un bouton |
| V2-303 | Je touche « Partie : A » : la liste des parties s'ouvre, ou le texte n'a pas la couleur d'un bouton. | P10PartHeaderTest | 9aa8a8bde5 |  |
| V2-309 | En arabe, la partie colorée d'un curseur va du bord droit jusqu'à la poignée. | P10SliderRtlTest | de3fc7f3f0 |  |
| S-28a-4 | Mon tempo est presque celui de la chanson : elle ne dérive pas sur la longueur. | P10StretchTest | fcf1570f33 | le même 0,05 reste hors fiche : `AutoTempo.kt:84`, `RemixScreen.kt:986`, `TempoSheet.kt:287` |
| S-n5-2 | Une piste de basson nommée en polonais, turc, chinois ou japonais n'est pas prise pour une basse. | P10BassoonTest | 21eff6c937 |  |
| V1-137 | En polonais, le même geste d'annulation porte le même mot partout, au bandeau comme ailleurs. | P10PolishUndoTest | 46a394cde4 | **en partie** : l'aide seulement, voir « Restes » |
| S-acid-1 | Petit écran, texte à 200 % : le titre « Ligne de basse » tient sur une ligne en français, espagnol, portugais et italien. | P10AcidTitleTest | 82498a18e6 |  |
| V2-172 | Je lis « Simple » en entier en haut de l'écran. | P10ModeChipTest | déjà fait | vert d'emblée |
| S-51-3 | Je change la mesure de 4 à 3 temps : un passage déjà coupé joue comme avant. | P10CellBeatsTest | déjà fait | vert d'emblée |
| S-11-1 | Je prends 8 mesures d'une chanson : mon morceau en fait 8 à tous les tempos, jamais 9. | P10PassageBarsTest, C18t49HuitMesuresTest | 83b8970182 | dit « déjà fait » à tort d'abord : l'ancien test ne partait que de la mesure 9 ; vu par la relecture |
| S-91-7 | En 3/4, le bout de chanson choisi commence bien à la mesure demandée. | P10SongBarsTest | en partie | l'import est déjà juste ; le reste est hors fiche |
| V2-265 | Le message ne cache pas ce que je lis. | aucun | **non pris** | sa place se décide dans `AppRootNotices.kt:455-467`, interdit au lot |

Anciens tests changés, avec la phrase qui les remplace :
- « Je touche la courbe : seule la ligne orange bouge, aucun bout n'est coché. » : `CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads`, `CutZoomGestureTest#aTouchNearALinePlacesThePlayHeadAndLeavesTheCutsAlone`, `#placingThePlayHeadChoosesThePieceAndNeverUnticksIt` (devenu `placingThePlayHeadTicksNothingAndUnticksNothing`), le geste commun des tests de retrait après des touchers, et `RemixLeftThumbSeatTest#a7_touchingAVoicePieceChoosesIt` (devenu `a7_theLeftThumbChoosesAVoicePieceByItsBoxNotByTheCurve`).
- « Mon tempo est presque celui de la chanson : elle ne dérive pas sur la longueur. » : `RemixTempoTest#stretchOnlyWhenFollowingAnotherTempo`.

## Vert

- Avant les commits, sur les mêmes fichiers : tous les tests P10, `CutF50Test`, `CutZoomGestureTest`, `C18t46FingerTest`, `C18t72StemFilesTest`, `C18t25RemixPlaceTest`.
- `:project-model:test` en entier : 2 610 tests, un seul rouge, `F58HindiSimpleTest`, venu du lot (une phrase déplacée) et réparé ; rejoués ensuite et verts : `F58HindiSimpleTest`, `I18nCatalogTest`, les P10 du modèle. Le module entier a été rejoué à l'étape 5 (plus bas).
- Sur le code commité : tous les P10 de l'appli et `C18tN11AcidTest`.

- Le chemin du pouce gauche, mesuré (téléphone, espagnol, Simple, texte à 100 %) : la case du bout 1 est sous le pli à l'arrivée ; sept ou huit petits glissés vers le haut, tous à portée du pouce, l'amènent sous lui ; la toucher allume l'envoi. Ce chemin est plus long que l'ancien (un seul toucher sur la courbe) : décision du chef.

- Preuves des rouges, étape 3 : les seize commits verts (le seizième, S-11-1, rejoué dans l'arbre de travail et non dans un worktree), chacun sur son parent exact (worktree jetable), chaque test cité **vu rouge**, déposé dans `docs/audits/ultra/rouges-constates/<sha du vert>/`. Aucun test absent du parent, aucun vert à la place d'un rouge. `CutZoomGestureTest` changé est bien rouge sur le parent de 06b4e61c65 : `#aTouchNearALinePlacesThePlayHeadAndLeavesTheCutsAlone` et `#placingThePlayHeadTicksNothingAndUnticksNothing`.
- Anciens tests des fichiers touchés, étape 4, par paquets de 25, trois classes à la fois. Classes passées :
  - paquet 1 (25 classes 412 tests 0 rouges 137 sautés) : A11yTargetsFixTest, ArchitectureRulesTest, C18t06WordsTest, C18t25RemixPlaceTest, C18t30VideTest, C18t77ControllerStopTest, C18t77RemixHomeTest, C18t92SongTabNameTest, FoldTest, HelpCoverageTest, LearnScreenshotTest, P10GlossaryTest, P10SliderRtlTest, P10SongKeyTest, P10SongPlaceTest, RepEtage1cAudioBigTextTest, RepPageAudioReachTest, RepPageAudioRemixHeadTest, RepPageAudioWaitingTest, RepRestesASongStemsTest, Round3Zone2Test, RythmeHeaderBigTextTest, ScreenshotTest, V36AcidRootTest, WriteScreenshotTest
  - paquet 2 (25 classes 178 tests 0 rouges 0 sautés) : BenchShareTest, BoutStaysUntilPlacedTest, C18t03EcouteCoupeTest, C18t03LiveRemixTest, C18t03PassageDansMorceauTest, C18t03PassageLongTest, C18t03TravauxCroisesTest, C18t07StockagePleinTest, C18t09CutModelTest, C18t09CutToolsTest, C18t11BeatTest, C18t11SheetTest, C18t11SongEndTest, C18t14DemandesTest, C18t51WholeSongTest, C18tN12LiveRemixTest, C18tN6LiveRemixTest, LiveRemixCellTest, NavScreenshotTest, RemixBothWaysTest, RemixSongScreenshotTest, RepMixExportTest, RepT17MixExportTest, RepT17SonsScreenTest, RepV1WholeSongCellTest
  - paquet 3 (25 classes 128 tests 0 rouges 0 sautés) : C18t21DrumKitTest, C18t21ShareWaitTest, C18t28aRetirerPendantCalageTest, C18t28aTropLoinTest, C18t28bAttenteTest, C18t28bCalageRateTest, C18t28bCalageTest, C18t28bCaseSuivanteTest, C18t28bEntreeTest, C18t28bEnvoiCalageTest, C18t33PageTest, C18t33RetourTest, C18t39CutNameTest, C18t39HurriedCutsTest, C18t39LineHeardTest, C18t39LookTest, C18t39MessagesTest, C18t39PhraseGridTest, C18t39PieceHeardTest, C18t39UpdateKeptTest, C18t39UpdateRefusedTest, C18t39UpdateStemTest, C18t46ChipTest, C18t46FingerTest, C18t46LoopHeardTest
  - paquet 4 (25 classes 79 tests 0 rouges 0 sautés) : C18t46MoveAndUndoTest, C18t46NumberTest, C18t46PlaceTest, C18t46RefusedSendTest, C18t46RetouchBarsTest, C18t46SendTakenBackTest, C18t46SongPlaceTest, C18t46TotalTest, C18t49AllerVoirTest, C18t49HautDePageTest, C18t49HuitMesuresTest, C18t52BassThreeBeatsTest, C18t52CutCardTest, C18t52CutWhileReadingTest, C18t52LoopToLiveTest, C18t52NotesAfterEndTest, C18t52NotesBrickTest, C18t52NotesOnTheBarTest, C18t52OtherSongTest, C18t52PadUpdateTest, C18t57aCutAfterHomeTest, C18t57aCutAskedTest, C18t57bFittingMessageTest, C18t57bRemixStartTest, C18t57bSecondSongTest
  - paquet 5 (25 classes 214 tests 0 rouges 139 sautés) : C18t57bStemToLiveSaidTest, C18tN12CopiesTest, Cma10UnchooseTest, CutBigTextTest, CutBoutBigTextTest, CutBoutShortScreenshotTest, CutCurrentMessageScrollTest, CutF20bSendKeepsTest, CutF20bSpanEndTest, CutF20bThumbTest, CutF50Test, CutFromLibraryLeavesSongTest, CutJourneyTest, CutLeftThumbD2Test, CutLocalNoteScrollTest, CutModelTest, CutPlayHeadTest, CutSaysShelvedTest, CutScreenReadableTest, CutScreenTightTest, CutScreenshotTest, CutScrollSignTest, CutShelfWiredTest, CutShelvedPerSongTest, CutSpanJourneyTest
  - paquet 6 (25 classes 101 tests 0 rouges 2 sautés) : CutSpanModelTest, CutStaleMessageTest, CutZoomGestureTest, CutsOutliveTheProjectTest, F51CutTest, OldSongCutsMigrateOnceTest, P10CutTouchTest, P10SlantTest, RemixKeepsTheSongTest, RemixLeftThumbSeatTest, RemixStemEditsJourneyTest, RemixVoiceVmTest, RepCoupeCutTest, RepCoupeSongKeepsPlayingTest, RepMotsCutTitleTest, RepPlancheStemsTest, RepRestesPlancheCoucheTest, RepRestesPlancheGardeAncienTest, RepRestesPlancheVoirTest, RepT17PrisesRythmeTest, RepT17RemixCutTest, RetouchAsksTest, RetouchOpensCutTest, SameSendWordsEverywhereTest, SecondSongKeepsFirstCutsTest
  - paquet 7 (24 classes 140 tests 0 rouges 0 sautés) : C04ChordCardShowsNewSuiteTest, C18t57bPastEndTest, C18t66NamesTest, C18t72StemFilesTest, C18t79AllerRetourTest, C18t83DrapeauxTest, C18t83QuitteTest, C18t84AmbienceLoadTest, C18t84RemixCellTest, C18t90ExampleTest, C18t91bLimitsTest, C18t91bSongTempoTest, EightAudioTracksTest, Lot6VmChordsSaidTest, ShelfReadsBehindTest, ShelfUndoTest, StemBoardVmTest, T1803AtelierDemandesTest, T1803BoutsVisiblesTest, T1803EnvoiVisibleTest, T1803GardeAncienTest, T1803MenuCoupesTest, T1804PageNamedTest, Tour10PlaceCutTest
  - paquet 8 (23 classes 172 tests 0 rouges 1 sautés) : C18t04SynthScreenTest, C18t48NotesTest, Coquille2SeatTest, F17ScaleKeyTest, F38BPartMarkTest, GestureBudgetTest, L17DeletedFirstTrackStemTest, Lot6VmSongOverrunTest, P01RollTest, P05TrackNameTest, P10FileNamesTest, P10FrozenOffTest, P10PartHeaderTest, P10SilentTakeTest, PlayStripLogicTest, RemixPlayWhileLoadingTest, RepMotsWholeWordsTest, RvmOverviewRetryTest, StemExportsTest, T1810RollTest, Tour11NoTechWordTest, Tour11SPartHeaderWordsTest, Tour9StructureGesturesTest
  - paquet 9 (2 classes 6 tests 0 rouges 0 sautés, 20 min) : RemixParcoursTelephoneReferenceTest, RemixParcoursVraieAppliTest
  - Les sautés de WriteScreenshotTest et CutScreenshotTest sont voulus : ces classes héritent de ScreenshotTest et ne jouent que leurs propres captures ; les autres demandent un dossier de siège (`-Phuman.dir`).
- Étape 5, sur l'état d'après V1-158 : `:project-model:test` en entier, rejoué, **0 rouge** (compte non gardé : la garde a remplacé les résultats) ; `garde-transverse.sh` **VERT**, 48 classes, 757 tests, 14 min.
- S-11-1, réparé après la relecture (`Remix.kt`), et tout rejoué sur ce code : `:project-model:test` en entier **vert** ; 73 classes de l'appli qui touchent à la longueur ou à la mise en place de la chanson, en trois paquets, 343 tests, 0 rouge, 1 sauté (`Coquille2SeatTest`, un siège) ; `garde-transverse.sh` **VERT**, 48 classes, 757 tests.
- `selftest.sh`, sur da2083b6be1588a033bdf13657d1a7df89cd392c : **vert**, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (tous dans la liste connue).
- Les captures datent d'avant S-11-1, qui ne change aucun dessin : non refaites.
- Captures : 227 écrans enregistrés deux fois avec les mêmes tests, sur la base 76ee92958 et sur le lot, puis comparés point par point. 13 changent, tous là où le lot agit :
  - le titre « Partie : A · Intro » n'a plus la couleur d'un bouton quand il n'ouvre rien (Sons, Batterie, Voix, Synthé, Acide, feuille d'un pad, étiquettes d'aide, bande de lecture, tablette) ;
  - « Sans ▸ Avec » du glossaire ne ressemble plus à deux boutons ;
  - en arabe, le curseur se remplit depuis le bord droit (volume final du Mix, métronome des Réglages).
  - Regardés en entier : les 13, et les captures des tests P10 (carte acide en quatre langues à 320 dp et 200 %, glossaire, puce de mode, curseurs). Aucune capture commitée.
- Balayage complet du tuto (`scripts/bench/tuto-sweep.sh`), sur 2604cc3eb697fc80eae267825176ffdfafb020a5 : **0 bloqué, 0 grave**, 31 finitions, les mêmes que celles du lot C18t ; détail dans `sieges/petites/controle/tuto-sweep/rapport.md`.

## Pré-vol

RECALÉ pour deux raisons, toutes deux venues des bases. La première : 42 fichiers absents de « fichiers: », tous venus de la base c943e4e56713bdbf69a083fbfeef4f74ef4463d9 (lots `rep-page-audio` et `rep-restes-mix`, pas encore dans l'intégration). Aucun n'a été changé par ce lot : chacun est identique, octet pour octet, à ce qu'il était au départ du lot (76ee92958cb1c6f826325857e40f105a3df76a7c). Un par un :

- `app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt`
- `app/src/main/java/com/pocketstudio/app/live/LiveFx.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmFilterSweep.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmInserts.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt`
- `app/src/test/java/com/pocketstudio/app/live/RepRestesMixKnobsTest.kt`
- `app/src/test/java/com/pocketstudio/app/mixer/LevelWordsTest.kt`
- `app/src/test/java/com/pocketstudio/app/mixer/RepRestesMixAmbienceTest.kt`
- `app/src/test/java/com/pocketstudio/app/mixer/RepRestesMixVolumeTest.kt`
- `app/src/test/java/com/pocketstudio/app/rhythm/RepRestesMixCurveElsewhereTest.kt`
- `app/src/test/java/com/pocketstudio/app/rhythm/RepRestesMixSweepTest.kt`
- `app/src/test/java/com/pocketstudio/app/ui/RepPageAudioReachTest.kt`
- `app/src/test/java/com/pocketstudio/app/ui/RepPageAudioRemixHeadTest.kt`
- `app/src/test/java/com/pocketstudio/app/ui/RepPageAudioWaitingTest.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/Effects.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt`
- `project-model/src/main/resources/i18n/ar/p_02.json`
- `project-model/src/main/resources/i18n/de/p_02.json`
- `project-model/src/main/resources/i18n/en/p_02.json`
- `project-model/src/main/resources/i18n/es/p_02.json`
- `project-model/src/main/resources/i18n/hi/p_02.json`
- `project-model/src/main/resources/i18n/id/p_02.json`
- `project-model/src/main/resources/i18n/it/p_02.json`
- `project-model/src/main/resources/i18n/ja/p_02.json`
- `project-model/src/main/resources/i18n/ko/p_02.json`
- `project-model/src/main/resources/i18n/nl/p_02.json`
- `project-model/src/main/resources/i18n/pl/p_02.json`
- `project-model/src/main/resources/i18n/pt-BR/p_02.json`
- `project-model/src/main/resources/i18n/tr/p_02.json`
- `project-model/src/main/resources/i18n/zh-CN/p_02.json`
- `project-model/src/test/kotlin/com/pocketstudio/model/RepRestesMixJsonTest.kt`
- `scripts/bench/garde-classes.txt`

Trois d'entre eux (`MixerScreen.kt`, `StarterWizard.kt`, `garde-classes.txt`) diffèrent de c943e4e567 parce que la fusion de l'intégration 62a333367d, au départ du lot, y a mêlé les deux côtés ; les autres en sont la copie exacte.

La seconde : quatre preuves de rouge du lot `rep-page-audio`, sans ligne dans la relecture de P-10. Elles sont constatées dans `rep-page-audio-relecture.md` ; ce lot ne les a pas rejouées et ne l'écrit donc pas :

- 10e2372b08889d4bf2119f0d5526055b661d59be
- 52fa2cbc953bd948455e4470edb7c4db939c86b7
- da1fa0e7134581cfae140deec97567202e30bd4f
- f67513a8efed67cc53d63eee44d195e10ba216a9

Sans les branches `eq/rep-page-audio` et `eq/rep-restes-mix` dans le clone, le pré-vol refuse aussi `docs/decisions/rep-page-audio.md` et `docs/decisions/rep-restes-mix.md` : les récupérer avant de le lancer.

## Pas vert

- `C18tN11AcidTest#leBoutonEntoureEcritLaLigneDemandee` : **instable, ne vient pas du lot.** Rouge une fois dans la longue série (ligne 167, « the step is ticked »). Mesures, base 76ee92958 contre lot : même série de 120 classes (toutes celles de la 303 et de C18T-N1x, trois à la fois), deux passages de chaque côté, 0 rouge ; la classe seule avec douze boucles qui occupent les quatre cœurs, trois passages de chaque côté, 0 rouge. Cause : le test attend 500 ms de temps virtuel, alors que le tuto vérifie l'étape sur `Dispatchers.Default`, en temps réel (`TutoController.kt:272`). Prouvé en occupant ce fil 3 s juste avant le toucher (essai non commité) : la même assertion tombe, à l'identique sur la base et sur le lot. Remède, hors du lot : attendre l'étape cochée (`await`, déjà dans la classe) au lieu d'un temps fixe.

## Restes

- V2-265 : hors du lot (décision du chef).
- Vu sur les captures, `AcidScreen.kt` n'est pas touché par le lot : à 320 dp et 200 %, les boutons « Verrou » et « Slide » de la carte du pas s'écrivent presque lettre par lettre, et des noms de notes se chevauchent sur le petit clavier.
- Six points mineurs de la relecture neuve, non pris (détail dans `p-10-relecture.md`) : titre de section entre 131 et 138 % de texte ; flèche du glossaire en arabe ; seuil d'affichage 0,05 de `RemixScreen.kt:986` ; commentaire de `choosePieceAt` ; puce de mode non testée à 320 dp et 200 % à la fois ; curseur de voie à zéro à l'export.
- V1-137, boutons encore en `tr("Annuler")` hors fiche, ligne voulue `tr("Annuler (défaire)")` : `padlive/PadLivePages.kt:433`, `ui/TempoBanner.kt:69`, `live/LiveScreen.kt:1097` et `:1114`, `synth/SynthScreen.kt:998`, `remix/WorkshopScreen.kt:590`, `remix/WorkshopDock.kt:293` ; et `pl/song.json:18`, `pl/write.json:23`.
- S-91-7, mesures comptées à quatre temps hors fiche : `RemixScreen.kt:926`, `:1008-1016`, `:1044`, `RvmRemixPastEnd.kt:48,58`, `RvmStemToLive.kt:28,39`, `RvmStemToPad.kt:73,85`, `RemixOverrun.kt:77`, `StemEdits.kt:122,127`, `AppRootRemix.kt:80-81`, `StemBoardRouter.kt:1272`, `RvmStemSplit.kt:39`, `RvmDrumsToKit.kt:31`.

## Faute à signaler

Le commit de fusion 76ee92958 porte une ligne `Co-Authored-By` avec un nom de modèle, interdit par la consigne. Il était déjà poussé ; ni amend ni force-push n'étant permis, il reste ainsi.
