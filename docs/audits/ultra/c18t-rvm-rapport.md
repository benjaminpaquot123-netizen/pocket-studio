# Rapport du lot C18T-RVM (correcteur, 2026-12-24)

Découpage de `RhythmViewModel.kt`, purement technique : aucun défaut réparé, aucun texte neuf, aucun changement voulu à l'écran ni au son.
Branche `eq/c18t-rvm`, partie d'`eq/c18t-79` (`c99da6a762`). Base de comparaison : `5b1bf5b190`. Découpage : `a2810aa33c`, complété par `0de589df89`.
Choix : `docs/decisions/c18t-rvm.md`.

## Ce qui a changé
- `RhythmViewModel.kt` passe de 14 850 à 3 531 lignes. Il garde les champs, l'`init`, les classes imbriquées, les constantes, douze fonctions et une façade d'une ligne par fonction appelée d'ailleurs.
- 151 fichiers neufs `rhythm/Rvm*.kt` (14 271 lignes, le plus gros 599) portent les corps.
- Aucun appelant touché : ni `AppRoot.kt`, ni `RhythmScreen.kt`, ni aucun autre fichier de l'appli.
- Gardes : `Tour11NoTechWordTest` et `verifie-fiches.py` lisent aussi tous les `rhythm/Rvm*.kt` ; `I18nCatalogTest` nomme les fichiers où ses textes sont partis. `ArchitectureRulesTest` et `test_verifie_fiches.py` ne changent pas : ce qu'ils lisent est resté dans la classe.

## Première étape : les fusions
Fusionnées dans l'ordre de la fiche : n7, 71, n6, 77, n9, n8, 29, 76a, 91a. Trois têtes avaient avancé depuis la fiche et ont été prises telles quelles : n9 (`6ea050c9`), n8 (`b9226922`) et 79 (`ab803810`). Ensuite, `d4a53cff73` reprend la dernière tête de 79 (`ccb8e315f0`), deux fichiers de textes seulement : les mesures faites avant restent valables. Dernière fusion : la tête `c77df5b2cb` de 76a, dont tout le contenu était déjà là (arbre identique).

## Tableau : lot → fichiers neufs
« RhythmViewModel » : le lot touche une fonction restée dans la classe. Établi d'après les fonctions que chaque fiche ou défaut nomme ; un lot peut en découvrir d'autres.

| Lot | Fichiers à lui seul | Fichiers partagés (avec) |
|---|---|---|
| 23 | `RvmExpression`, `RvmWriteLiveNote` | `RvmMovePlay` (90), `RvmMoveScene` (89), `RvmNoteTakes` (35), `RvmRecordPad` (35), `RvmTrackChoice` (89, 90), `RvmWriteNoteOff` (35) |
| 28 | `RvmLiveRemix`, `RvmRestage` | `RhythmViewModel` (47, 57, 83, 84, 89, 91), `RvmRemixLoad` (84), `RvmRemixPush` (84, 90), `RvmStemBoard` (52), `RvmTempo` (85, 91), `RvmUseSong` (52, 91) |
| 35 | `RvmEditNotes`, `RvmKeepNoteTake`, `RvmLiveNotes`, `RvmPlayed`, `RvmRecordAt`, `RvmRecordNotes`, `RvmTranscribe` | `RvmAudioScene` (83), `RvmAutomationRecord` (86), `RvmMidiControl` (57), `RvmNoteTakes` (23), `RvmRecordPad` (23), `RvmToggleRecord` (83), `RvmTransport` (41, 83), `RvmWriteNoteOff` (23) |
| 41 | `RvmLiveGrid`, `RvmLiveLaunch`, `RvmLiveMute`, `RvmSceneFollow`, `RvmSongLoop` | `RvmHistoryPlayback` (57, 85), `RvmLiveReset` (47), `RvmPerformance` (47), `RvmSongParts` (54), `RvmTransport` (35, 83) |
| 47 | `RvmHistory`, `RvmInserts`, `RvmLiveDrop`, `RvmLivePads`, `RvmLiveStarter` | `RhythmViewModel` (28, 57, 83, 84, 89, 91), `RvmAutomation` (86), `RvmFilterSweep` (86), `RvmLiveReset` (41), `RvmPerformance` (41) |
| 52 | `RvmHarmony`, `RvmRemixStart`, `RvmStemToPad` | `RvmLiveSize` (91), `RvmPlaceOnTrack` (91), `RvmSampleJob` (87), `RvmStemBoard` (28), `RvmStemToLive` (91), `RvmStemToNotes` (91), `RvmUseSong` (28, 91) |
| 54 | `RvmApplyChords`, `RvmAudioEdit`, `RvmClearTrackNotes`, `RvmPartIntent`, `RvmStartRecording`, `RvmUseInstrument` | `RvmAcidPages` (88), `RvmSongParts` (41), `RvmTrackMaker` (57), `RvmWholeSong` (83) |
| 57 | `RvmPerformanceCard`, `RvmPlaceOnLivePad`, `RvmPlaceOnPad`, `RvmStartLiveRecording` | `RhythmViewModel` (28, 47, 83, 84, 89, 91), `RvmHistoryPlayback` (41, 85), `RvmMidiControl` (35), `RvmRemixPastEnd` (84), `RvmSynthPreset` (89), `RvmTrackMaker` (54) |
| 83 | `RvmDrumBars`, `RvmListenChoice`, `RvmPerformanceListen`, `RvmPlaySong`, `RvmTakePick` | `RhythmViewModel` (28, 47, 57, 84, 89, 91), `RvmAlone` (84), `RvmAudioScene` (35), `RvmTogglePlay` (84), `RvmToggleRecord` (35), `RvmTransport` (35, 41), `RvmWholeSong` (54) |
| 84 | `RvmAuditionFx`, `RvmMixer`, `RvmMixerStrip`, `RvmStemSolo` | `RhythmViewModel` (28, 47, 57, 83, 89, 91), `RvmAlone` (83), `RvmRemixLoad` (28), `RvmRemixPastEnd` (57), `RvmRemixPush` (28, 90), `RvmTogglePlay` (83), `RvmTracks` (90) |
| 85 | `RvmAudioJob`, `RvmAudioTracks`, `RvmBounce`, `RvmFreeze`, `RvmKeepInLibrary`, `RvmLiveDrive`, `RvmPlaceTake`, `RvmPushInsertScenes`, `RvmResample`, `RvmSceneOfSlot`, `RvmStage` | `RvmHistoryPlayback` (41, 57), `RvmMixerPush` (86, 90), `RvmTempo` (28, 91), `RvmTrackPush` (90) |
| 86 | `RvmExportMidi`, `RvmMacros`, `RvmPlaits`, `RvmReturnStems`, `RvmSynthSound`, `RvmTempoSet` | `RvmAutomation` (47), `RvmAutomationRecord` (35), `RvmFilterSweep` (47), `RvmMixerPush` (85, 90) |
| 87 | `RvmChooseKit`, `RvmLoadKit`, `RvmLoadPackKit`, `RvmPackImport`, `RvmPadSampleEdit`, `RvmPads`, `RvmPutKit`, `RvmUndoDone` | `RvmSampleJob` (52) |
| 88 | `RvmPadLayers`, `RvmSlicer` | `RvmAcidPages` (54), `RvmImportAudio` (91) |
| 89 | `RvmAcidSetting`, `RvmGuide`, `RvmKeptNames`, `RvmKeptSounds`, `RvmMelodyTrack`, `RvmPadsPush`, `RvmSampled` | `RhythmViewModel` (28, 47, 57, 83, 84, 91), `RvmMoveScene` (23), `RvmSync` (90), `RvmSynthPreset` (57), `RvmTrackChoice` (23, 90) |
| 90 | `RvmAutomationPush` | `RvmMixerPush` (85, 86), `RvmMovePlay` (23), `RvmRemixPush` (28, 84), `RvmSync` (89), `RvmTrackChoice` (23, 89), `RvmTrackPush` (85), `RvmTracks` (84) |
| 91 | `RvmAddChord`, `RvmDrumsToKit`, `RvmImportMidi`, `RvmLiveCells`, `RvmNotes`, `RvmPadSamples`, `RvmPerformancePads`, `RvmPlaceOnLive` | `RhythmViewModel` (28, 47, 57, 83, 84, 89), `RvmImportAudio` (88), `RvmLiveSize` (52), `RvmPlaceOnTrack` (52), `RvmStemToLive` (52), `RvmStemToNotes` (52), `RvmTempo` (28, 85), `RvmUseSong` (28, 52) |

### Lots sans fichier commun
- 23 sans fichier commun avec : 28, 41, 47, 52, 54, 57, 83, 84, 85, 86, 87, 88, 91
- 28 sans fichier commun avec : 23, 35, 41, 54, 86, 87, 88
- 35 sans fichier commun avec : 28, 47, 52, 54, 84, 85, 87, 88, 89, 90, 91
- 41 sans fichier commun avec : 23, 28, 52, 84, 86, 87, 88, 89, 90, 91
- 47 sans fichier commun avec : 23, 35, 52, 54, 85, 87, 88, 90
- 52 sans fichier commun avec : 23, 35, 41, 47, 54, 57, 83, 84, 85, 86, 88, 89, 90
- 54 sans fichier commun avec : 23, 28, 35, 47, 52, 84, 85, 86, 87, 89, 90, 91
- 57 sans fichier commun avec : 23, 52, 86, 87, 88, 90
- 83 sans fichier commun avec : 23, 52, 85, 86, 87, 88, 90
- 84 sans fichier commun avec : 23, 35, 41, 52, 54, 85, 86, 87, 88
- 85 sans fichier commun avec : 23, 35, 47, 52, 54, 83, 84, 87, 88, 89
- 86 sans fichier commun avec : 23, 28, 41, 52, 54, 57, 83, 84, 87, 88, 89, 91
- 87 sans fichier commun avec : 23, 28, 35, 41, 47, 54, 57, 83, 84, 85, 86, 88, 89, 90, 91
- 88 sans fichier commun avec : 23, 28, 35, 41, 47, 52, 57, 83, 84, 85, 86, 87, 89, 90
- 89 sans fichier commun avec : 35, 41, 52, 54, 85, 86, 87, 88
- 90 sans fichier commun avec : 35, 41, 47, 52, 54, 57, 83, 87, 88, 91
- 91 sans fichier commun avec : 23, 35, 41, 54, 86, 87, 90

À savoir pour les fiches :
- Un champ neuf s'écrit dans `RhythmViewModel.kt` : deux lots qui en ajoutent chacun un se croisent là, sur une ligne ou deux.
- Une fonction neuve s'écrit dans le fichier de zone, sans façade ; changer les paramètres d'une fonction à façade touche aussi `RhythmViewModel.kt`.
- Restées dans la classe et voulues par des lots : `playWhenStemsReady` (28), `onCleared` et `undo` (47), `performanceTaking` (57), `audioPlays` (83, 84), `withKeptFx` (89), `loopPart` et `transcription` (91).

tests: Tour11NoTechWordTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcid.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidPages.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidSetting.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAddChord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAlone.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmApplyChords.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioEdit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioJob.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioScene.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioTracks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAuditionFx.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmBounce.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmChooseKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmChordTrial.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmClearTrackNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumBars.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumPattern.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumsToKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmEditNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExportMidi.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExportSettings.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExpression.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFilterSweep.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFreeze.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmGuide.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmGuideKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHarmony.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHistory.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHistoryPlayback.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmImportAudio.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmImportMidi.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmInserts.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepInLibrary.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepNoteTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptNames.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptSounds.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeyboard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveCells.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveDrive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveDrop.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveEnd.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveFx.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveGrid.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveLaunch.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveMute.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLivePads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveRemix.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveReset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveSize.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveStarter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLoadKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLoadPackKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMacros.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMelodyTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMeters.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMidiControl.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixer.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixerPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixerStrip.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMovePlay.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMoveScene.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMultiInstruments.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPackImport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadLayers.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSampleEdit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSamples.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadsPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPartIntent.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformance.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformanceCard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformanceListen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformancePads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLivePad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaits.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaySong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayed.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayedPart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmProjectName.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPushInsertScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPutKit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordAt.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordAudio.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixLoad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPastEnd.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixStart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmResample.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRestage.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmReturnStems.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSampleJob.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSampled.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSamplesLoad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSceneFollow.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSceneOfSlot.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmShare.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSidechain.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSlicer.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongFollow.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongLoop.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSoundBanks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStage.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStartLiveRecording.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStartRecording.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemApart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemBoard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemPieces.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemSolo.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemSplit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSync.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthPreset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthSound.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTakeGesture.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTakeJournal.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTakePick.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTempo.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTempoSet.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTogglePlay.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmToggleRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackMaker.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTracks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTranscribe.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTransport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUndoDone.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseInstrument.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseSong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteLiveNote.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteNoteOff.kt, app/src/test/java/com/pocketstudio/app/ui/Tour11NoTechWordTest.kt, docs/audits/ultra/prep-reparations/verifie-fiches.py, docs/decisions/c18t-rvm.md, project-model/src/test/kotlin/com/pocketstudio/model/i18n/I18nCatalogTest.kt, docs/audits/ultra/c18t-rvm-rapport.md

mesure avant: base `5b1bf5b190`, 515 classes de l'appli (toutes celles dont le fichier nomme RhythmViewModel y sont) : 2 846 tests, 7 rouges, 565 sautés ; `:project-model:test` entier : 2 395 tests, 1 rouge, 1 sauté.

mesure après: `a2810aa33c`, les mêmes 515 classes : 2 846 tests, 9 rouges, 565 sautés ; les 2 de plus sont corrigés par `0de589df89` et rejoués verts. `:project-model:test` entier sur `0de589df89` : 1 rouge, le même, message identique au caractère près.

Écrans dont le code a été déplacé, avec un test déjà là qui les traverse, vert avant et après (liste d'exemples ; la preuve large est le passage des 515 classes) :

chemin: Morceau, partie qui joue coupée en deux | test: C18t79CouperEnLectureTest#cuttingThePartBehindThePlayheadDoesNotSendTheSongBack
chemin: Accords, essais pendant que le morceau joue | test: C18t79AccordsEssayesTest#theSongMovesOnAfterASecondTry
chemin: Pad Live, son d'un pad remplacé puis ↶ | test: F43PadSoundChangeTest#aPadsNewSoundIsWornAndOneUndoStep
chemin: Remix, retour de l'accueil au tableau | test: C18t77RemixHomeTest#backFromHomeTheBoardIsTheProjectsSong
chemin: Remix joué en direct, passage posé sur une variation | test: C18tN6LiveRemixTest#theCellPutOnAVariationIsTheOnePlayed
chemin: Remix, batterie de la chanson posée sur un kit qui a déjà une 808 | test: C18t21DrumKitTest#theBassOf808IsNotSilencedWithoutAWord

À part : `C18t77LeftoversTest#aRefusedSoundIsSaidOnThePageOnceTheSheetIsClosed`, vert à la base, rouge sur `a2810aa33c`, vert depuis `0de589df89`. Il appelle par réflexion `failedPlacing`, resté dans `RhythmViewModel.kt` : il prouve que le nom compilé est gardé, pas le chemin déplacé qui mène au refus (`RvmSampleJob.kt`).

Aucune ligne « corrige » : ce lot ne répare aucun défaut.

## Code déplacé identique : la preuve
Un script découpe l'ancien `RhythmViewModel.kt` et les nouveaux fichiers en fonctions, retire ce que le déplacement impose (`private` devenu `internal`, récepteur `RhythmViewModel.`, suffixe `Body`, retrait, `::x` devenu `this::x`, `this@RhythmViewModel` devenu `this@makeStemBoardHost`) et compare chaque corps.
- Sur `a2810aa33c` : 874 fonctions déplacées, plus `makeStemBoardHost` (neuve, tirée de l'objet `stemBoardHost`) : 0 corps différent, 0 perdue, 0 en trop. Une seule différence, sans effet : une ligne vide dans la doc de `liveDriveWanted`.
- Contrôle du script : deux fautes plantées exprès, deux vues.
- La relectrice neuve a refait la comparaison avec son propre script : aucun corps différent non plus (472 façades, 402 fonctions privées, 12 gardées).
- Ce que cette comparaison ne voit pas : la visibilité et le nom des fonctions dans le code compilé. C'est là qu'était la seule casse (voir « Trouvé en route »).

## Anciens tests changés
- `Tour11NoTechWordTest` : lit `RhythmViewModel.kt` et tous les `Rvm*.kt`, et exige d'en trouver plus de 100. Même règle, plus de fichiers.
- `I18nCatalogTest` : deux entrées qui nommaient `RhythmViewModel.kt` en deviennent quatre, vers les fichiers où les textes sont partis.
- `verifie-fiches.py` : les `Rvm*.kt` comptent comme `RhythmViewModel.kt`.

## Déjà faits
Aucun.

## Non pris
Aucun.

## Trouvé en route
- Deux tests de `C18t77LeftoversTest` (`aRefusedSoundIsSaidOnThePageOnceTheSheetIsClosed`, `aRefusedSoundIsSaidOverTheOpenSheet`), verts à la base, cassés par le découpage : ils appellent `failedPlacing` par son nom Java, et `internal` change ce nom. Corrigé par `@JvmName` (`0de589df89`), sans toucher au test. La première relecture ne l'avait pas vu ; ce sont les tests qui l'ont trouvé. C'est le seul appel par réflexion à une méthode de cette classe.
- Pour les lots suivants : une fonction privée passée en `internal` et appelée par réflexion dans un test a besoin du même `@JvmName`.

## Restes mineurs
- Quelques titres de section sont restés dans `RhythmViewModel.kt` au-dessus de façades.
- Quatre `private set` sont devenus `internal set`, pour que les fichiers neufs puissent écrire ces champs.
- Une pile d'appels montre maintenant `Rvm…Kt.nomBody` au lieu de `RhythmViewModel.nom`.

## Clés orphelines
Aucune neuve : `noTranslationIsLeftUnused` nomme les mêmes 17 textes avant et après.

## Tests joués
- `:app:compileDebugKotlin` : vert.
- 515 classes de l'appli, avant et après, comparées test par test. La liste demandait 520 noms : quatre sont des outils sans test, et `ShuffledOrderTest` ne joue rien sans son option `-Pshuffle`.
- Sur `0de589df89` : `C18t77LeftoversTest` (9 tests), les quatre autres classes C18t77, `ArchitectureRulesTest`, `F43PadSoundChangeTest`, `Tour11NoTechWordTest` : verts ; les six `CaptureMatrix*` (470 tests) : vertes.
- `:project-model:test` entier, avant et après.
- `test_verifie_fiches.py` : 10 tests verts.
- Garde transverse sur `0de589df89` : 48 classes, 757 tests, verts ; elle sort quand même en erreur pour sa partie « langues », à cause du seul rouge hérité `noTranslationIsLeftUnused`.
- Self-test : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, joué sur `d4a53cff73`.

## Ce qui n'est pas vert
Tout est hérité, rouge à l'identique sur la base `5b1bf5b190` :
- nommés par la fiche : `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters`, `CountWordsTest` (2), `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons`, `I18nCatalogTest#noTranslationIsLeftUnused` ;
- hors de la fiche : `C18tN6LiveRemixTest#theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed`, `GestureBudgetTest#changingASoundFromTheReadyCardIsTwoTouches`, `GestureBudgetTest#changingATracksSoundFromItsNameIsTwoGestures`.

Pas vérifié : l'APK release (R8), le téléphone, le coût d'un appel de plus par façade.
Les 565 tests sautés le sont avant comme après : ils ne prouvent rien sur ce découpage.
Les 515 classes n'ont pas été rejouées en entier après `0de589df89` : ce commit ne change que le nom compilé d'une fonction.
