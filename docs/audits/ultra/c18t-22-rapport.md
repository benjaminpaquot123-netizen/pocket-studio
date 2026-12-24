# Rapport du lot C18T-22 (correcteur)

Branche `eq/c18t-22`, partie de `eq/c18t-78` (143d92790), avec les têtes finies de 26, 27, 34, 37, 53, 69 et 72. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 19a0a135d, puis 539e556cb (relecture). Vert : f2f9cd8e7, puis 6dc139c4a (relecture). Choix : `docs/decisions/c18t-22.md`.

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| C18-live-20 | tenté | C18t22TakeModelTest#aBrickCopiedKeepsItsSongPassage |
| C18-live-101 | tenté | C18t22FreeBrickModelTest#emptyingABrickWithChordsEmptiesIt |
| C18-live-19 | tenté | C18t22LiveGridTest#duplicatingDoesNotTakeABrickWithASongPassage, C18t22TakeModelTest#aBrickWithASongPassageIsNotEmpty |
| C18-live-102 | tenté | C18t22FreeBrickModelTest#aBrickOneTrackOfTheSongPlaysIsNotFree |
| C18-remix-116 | tenté | C18t22VersionsTest#aVersionKeptIn44PutBackIn34HasBarsOfThreeBeats, #theListOfVersionsKeepsItsCountOfBars |
| C18-remix-95 | tenté | C18t22VersionBrickTest#aVersionPutBackLeavesThePassageOnItsBrick ; C18t22VersionsTest#aVersionPutBackLeavesTheVoiceOnItsBrick ; C18t22VersionModelTest#aVoiceRecordedSinceStaysOnItsBrick, #theSoundOfAPassageOnlyAVersionNamesIsKept |
| C18-remix-117 | tenté | C18t22VersionsTest#aVersionPutBackDoesNotDriveAnotherEffect (pour une piste neuve : déjà fait, #aVersionPutBackDoesNotDriveANewTrack vert d’emblée) |
| C18-live-08 | tenté | C18t22AcidCellModelTest#aBrickNotShownPlaysTheNoteRecorded, #aNewBrickPlaysTheNoteRecorded |
| C18-live-24 | tenté | C18t22DrumCellModelTest#aCopiedDrumCellSoundsLikeTheOneCopied, #aDrumCellCopiedOntoAnEmptiedOneSoundsLikeTheOneCopied, #whatIsPlayedInAnEmptiedDrumCellIsHeard |
| C18-live-16 | tenté en partie | C18t22LiveGridTest#emptyingOneAudioCellKeepsTheOthers (deux briques seulement : voir « Non pris ») |
| C18-live-13 | tenté | C18t22TakeModelTest#undoingATakeKeepsTheGridSize, #undoingATakeKeepsPadLivesPackPageAndStars |
| C18-live-11 | tenté | C18t22TakeModelTest#anEffectTappedOnTheLastBeatEndsWithTheTake |
| C18-live-89 | tenté | C18t22TakeModelTest#aOneShotTappedTwiceBeforeItsBeatIsNotWrittenTwice |
| C18-remix-47 | tenté | C18t22KeepThreeFourTest#whatIsKeptInThreeFourLoopsOnWholeBars |
| C18-morceau-13 | tenté | C18t22CurveModelTest#aCurveOverTheWholePartIsLeftAtItsLastPoint |
| reste C18T-20 (C18-live-09) | tenté | C18t22TakePadsVersionTest#theVersionBeforeATakeComesBackWithoutItsPads ; C18t22VersionModelTest#thePadsOfATakeComeBackWithTheirSong |

## Déjà fait

- Une version remise ne pilote pas une piste neuve : `C18t22VersionsTest#aVersionPutBackDoesNotDriveANewTrack`, vert d'emblée.

## Non pris

- **C18-live-16, avec trois briques ou plus** : vider la case d'un son qui joue partout le retire encore de toutes les briques. Un son appartient à une brique ou à toutes. Il faut, dans `AudioTracks.kt` (hors liste), un champ `notIn: Set<Int> = emptySet()` sur `AudioClip`, et dans `belongsTo` : `song || (if (this.scene == null) scene !in notIn else this.scene == scene)`. Le chemin qui dit au moteur quelle piste joue est à revoir avec (non vérifié), et `RhythmViewModel.moveScene` / `removeEmptyScene` doivent recaler ces numéros. Même limite pour un son posé dans le morceau.
- **`LivePads.kt`, `withoutSounds`** (trouvé en relecture, hors liste) : si un son manque dans un .zip importé, il est retiré du remix du moment mais pas des versions ; une version remise montrerait alors un passage muet. À y ajouter : `songVersions = songVersions.map { v -> v.copy(passages = v.passages?.filter { it.file !in files }) }`. Le même trou existait déjà pour les pads des versions.
- Rien n'est demandé dans `RhythmViewModel.kt` en dehors du premier point.

## Tests changés

- Aucun ancien test n'a changé.

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : 14 clés orphelines, toutes héritées. Ce lot n'ajoute ni ne retire aucun texte. À cause de lui seul, la garde transverse sort en code 1.

## Mesuré

Sur 6dc139c4a :
- `:project-model:test` en entier : 2141 tests, 1 rouge (ci-dessus).
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; langues rouges (ci-dessus).
- Appli, `*C18t22*` et les anciens tests des fonctions touchées (ligne « tests: ») : 486 tests, 0 rouge.
- `scripts/bench/selftest.sh` : son résultat est dans la relecture.
- Des cinq tests ajoutés après la relecture, deux étaient rouges avant la correction (`theSoundOfAPassageOnlyAVersionNamesIsKept`, `anOldVersionOfTheSameMusicIsNotKeptTwice`) ; les trois autres étaient verts d'emblée : couverture en plus, pas une preuve.
- Aucun écran touché : pas de capture. Pad Live n'est pas touché : les classes CaptureMatrix n'ont pas été jouées.

## Pas vérifié

- Rien n'a été entendu ni vu sur un téléphone.
- Une version gardée avant cette mise à jour ne sait ni la brique de ses voix, ni ses « Pads live », ni le type de ses effets : les passages et les voix suivent alors leur brique par ressemblance, les pads restent, et une courbe peut encore piloter un autre effet.
- Une version mise de côté pendant que « Pads live » s'écrit encore en fond ne connaît pas cette piste : elle resterait dans « Prises » au retour (supposé en relecture, non rejoué).

tests: --tests '*.C18t22*' --tests '*.C08CoquilleTest' --tests '*.C18t03LiveRemixTest' --tests '*.C18t05CoupsTest' --tests '*.C18t08GuideNavTest' --tests '*.C18t13LiveGrilleTest' --tests '*.C18t13LiveNoteTenueTest' --tests '*.C18t13LiveSuiteTest' --tests '*.C18t20LiveCoupeeTest' --tests '*.C18t20LiveCoupsTest' --tests '*.C18t20LivePriseTest' --tests '*.C18t20LiveRetourTest' --tests '*.C18t21NextPartTest' --tests '*.C18t21TakeSoundTest' --tests '*.C18t25OtherTakesTest' --tests '*.C18t26PackTest' --tests '*.C18t60AmbianceTest' --tests '*.C18t69PartSheetTest' --tests '*.C18t78PartieAllongeeTest' --tests '*.C18t78PartieSuivanteTest' --tests '*.C18t80CarteDePriseTest' --tests '*.C18t80PlaceTest' --tests '*.Cma92TakeKeepsSongTest' --tests '*.ControllerTest' --tests '*.Coquille5NewEmptyPartTest' --tests '*.DeleteEverywhereTest' --tests '*.EcransRestesTimelineToolsTest' --tests '*.ExportLengthTest' --tests '*.F14StopAfterSceneMoveTest' --tests '*.FirstListenPlayTest' --tests '*.GestureBudgetTest' --tests '*.Guide1PartCountTest' --tests '*.InsertScenesVmTest' --tests '*.L17StructureSwitchTest' --tests '*.L26ChosenPartFollowsTest' --tests '*.L27SessionSheetTest' --tests '*.L28BuildUpAddsBarsTest' --tests '*.L28SheetFollowsItsPartTest' --tests '*.LiveAuditFixesTest' --tests '*.LiveCellJourneyTest' --tests '*.LiveMidiJourneyTest' --tests '*.LiveTakeUndoTest' --tests '*.LiveVmTest' --tests '*.Lot6VmExportStaleTest' --tests '*.Lot6VmTakeListenTest' --tests '*.Lot6VmTutoPartTest' --tests '*.LotDPartSheetSaysDoneTest' --tests '*.Morceau7PartCountTest' --tests '*.MyPiecesHalfSheetTest' --tests '*.PadLiveExportTest' --tests '*.PadsLiveTakeShownTest' --tests '*.PadsTakeOneUndoTest' --tests '*.PairwiseInteractionsTest' --tests '*.PartPlayDuringTakeTest' --tests '*.PartSheetBarsPlusTest' --tests '*.RecordWithoutFearTest' --tests '*.RepMorceauBarsTest' --tests '*.RepMorceauContrastTest' --tests '*.RepMorceauTimelineTest' --tests '*.RepT17FeuillesPartiesTest' --tests '*.RepT17FeuillesRougesTest' --tests '*.RepT17FeuillesVoisinsTest' --tests '*.RepT17LiveTest' --tests '*.RepT17RemixMyPiecesTest' --tests '*.RepV1WholeSongCellTest' --tests '*.RestesTest' --tests '*.Review3539AppTest' --tests '*.RvmEffectDuringTakeUndoTest' --tests '*.RvmRemixCellFollowsMoveTest' --tests '*.RvmSceneMoveDuringTakeTest' --tests '*.SceneDuplicateTest' --tests '*.SceneInfoTest' --tests '*.Sea12ChordsStripPartCountTest' --tests '*.Sea12VersionsPartCountTest' --tests '*.SeaRListenBeforeDropTest' --tests '*.SessionSynthBuildUpTest' --tests '*.SessionSynthTimelineFitTest' --tests '*.SongArrangementTest' --tests '*.SongButtonFromStartTest' --tests '*.SongRecordTest' --tests '*.SongTakesTest' --tests '*.TakeAudioTest' --tests '*.TimelineFlagsTest' --tests '*.TimelineLaneNamesTest' --tests '*.Tour10CoquilleSavedTest' --tests '*.Tour10CoquilleTopBarTest' --tests '*.Tour10PoliceTest' --tests '*.Tour5AppProof2Test'

fichiers: app/src/test/java/com/pocketstudio/app/live/C18t22LiveGridTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t22TakePadsVersionTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t22KeepThreeFourTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t22VersionBrickTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t22VersionsTest.kt, docs/decisions/c18t-22.md, project-model/src/test/kotlin/com/pocketstudio/model/C18t22AcidCellModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t22CurveModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t22DrumCellModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t22FreeBrickModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t22TakeModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t22VersionModelTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Automation.kt, project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt, project-model/src/main/kotlin/com/pocketstudio/model/LivePadTake.kt, project-model/src/main/kotlin/com/pocketstudio/model/Performance.kt, project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongVersions.kt, docs/audits/ultra/c18t-22-rapport.md, docs/audits/ultra/c18t-22-relecture.md

chemin: Live, copier une brique et chercher une brique libre | test: C18t22LiveGridTest#duplicatingDoesNotTakeABrickWithASongPassage
chemin: Live, vider une case audio | test: C18t22LiveGridTest#emptyingOneAudioCellKeepsTheOthers
chemin: Morceau, Versions, ramener en 3/4 | test: C18t22VersionsTest#aVersionKeptIn44PutBackIn34HasBarsOfThreeBeats
chemin: Morceau, Versions, courbe d’un effet remplacé | test: C18t22VersionsTest#aVersionPutBackDoesNotDriveAnotherEffect
chemin: Morceau, Versions, passage et voix sur leur brique | test: C18t22VersionBrickTest#aVersionPutBackLeavesThePassageOnItsBrick
chemin: Morceau, Versions, avant une prise Pad Live | test: C18t22TakePadsVersionTest#theVersionBeforeATakeComesBackWithoutItsPads
chemin: Garder ce que je viens de jouer, en 3/4 | test: C18t22KeepThreeFourTest#whatIsKeptInThreeFourLoopsOnWholeBars

corrige: C18-live-20 | gravité: moyen
corrige: C18-live-101 | gravité: moyen
corrige: C18-live-19 | gravité: moyen
corrige: C18-live-102 | gravité: moyen
corrige: C18-remix-116 | gravité: moyen
corrige: C18-remix-95 | gravité: moyen
corrige: C18-remix-117 | gravité: moyen
corrige: C18-live-08 | gravité: moyen
corrige: C18-live-24 | gravité: moyen
corrige: C18-live-13 | gravité: moyen
corrige: C18-live-11 | gravité: moyen
corrige: C18-live-89 | gravité: moyen
corrige: C18-remix-47 | gravité: moyen
corrige: C18-morceau-13 | gravité: mineur
