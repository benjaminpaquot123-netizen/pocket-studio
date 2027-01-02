# Rapport du lot C18T-54 (correcteur) : Pistes et messages

Branche `eq/c18t-54`, partie de e7846a9319 (lot 49), avec l'intégration `ccr-80af1a1b-mn0wec` fusionnée. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Les 15 défauts de la fiche sont traités. Choix : `docs/decisions/c18t-54.md`.

| Défaut | Phrase d'acceptation | État | Preuve (rouge avant, vert après) |
|---|---|---|---|
| V1-051 (gêne) | « Je touche « Copier → 2 » sur une mesure déjà remplie : un message prévient et permet d'annuler. » | tenté | C18t54CopyBarTest#copyingOverAFilledBarWarnsAndIsUndone : da3e7efe35, puis 909126f5ac |
| V1-121 (gêne) | « Après une prise au micro, un bouton la remet en rythme, ou un mot explique comment la recaler. » | tenté (le mot, avec le chemin vers le réglage) | C18t54TakeTest#theTakeJustKeptSaysHowToSetItBackOnTheBeat : 90a96e8ede, puis 714253f1fa |
| V1-101 (gêne) | « Après une prise, « Depuis ma prise » est visible sans défiler ; je le touche : j'entends ma prise. » | tenté | C18t54TakeTest#theTakeJustKeptIsListenedToWithoutScrolling : f7346027c8, puis 6074a9cee8 |
| V1-084 (gêne) | « Je pose la première note : la note d'origine du son ne change pas, ou un message l'annonce. » | tenté (le message) | C18t54RootMovedTest#theNotesThatMoveTheRootSayIt : 1277273709, puis cf6b2f9952 |
| V1-028 (gêne) | « Je touche « + A » : le morceau s'allonge et ma voix enregistrée s'entend toujours en entier. » | tenté | C18t54VoiceKeptWholeTest#addingThePartKeepsTheVoiceWhole : f0018b46d7, puis f6c68328eb |
| V1-079 (gêne) | « Je touche Micro : je choisis d'abord l'endroit du morceau, puis je lance l'enregistrement. » | tenté | C18t54MicPlaceTest#theMicrophoneAsksWhereInTheSongBeforeItRecords : 1497e64f2e, puis 31b2739ab8 |
| V1-069 (gêne) | « Je touche ▶ « le morceau » : il joue en boucle tant que le haut affiche « en boucle ». » | tenté | C18t54PlaysOnceTest#theTopNeverSaysLoopWhenThePartPlaysOnce : 4c78220c22, puis 5030133430 |
| C18-morceau-20 (gêne) | « Je ne peux choisir qu'une mesure où ma prise s'entend ; les autres sont grisées. » | tenté | C18t54StartBarTest#noStartBarSilencesTheTake : 27bdaa3edc, puis f58a1811d3 |
| C18-morceau-10 (gêne) | « Pendant que j'enregistre, la feuille me dit que c'est refusé, jamais “Fait”. » | tenté | C18t54SheetWhileRecordingTest#theTimelinesSheetNeverSaysDoneWhileRecording : 61979131c7, puis 963e456f52 |
| C18-notes-14 (gêne) | « sur une piste gelée, « Vider » garde les notes et dit de la dégeler d'abord. » | tenté | C18t54FrozenTrackTest#theTracksMenuKeepsAFrozenTracksNotes : f0df95ef17, puis 8acbd86347 |
| V1-154 (détail) | « Je touche « Copier → 2 » : un message dit que la mesure est copiée, et la mesure 2 s'affiche. » | tenté | C18t54CopyBarTest#copyingShowsTheBarCopiedTo : 6b933a11c1, puis 119eb07842 |
| V1-192 (détail) | « Je redemande une mélodie : la nouvelle a un dessin différent, ou un message dit qu'elle est identique. » | tenté | C18t54OtherMelodyTest#aSecondMelodyIsNotTheFirstAgain : 57bb9c506e, puis f253760294 |
| V1-133 (détail) | « J'applique des accords : un message dit qu'ils sont écrits, et la page les montre. » | tenté | C18t54ChordsShownTest#theChordsAppliedAreBroughtInView : a2f92d8991, puis fb8a61110a |
| V1-241 (détail) | « J'ouvre la liste des sons : le son en place est coché, et le retoucher n'annonce aucun nouveau son. » | tenté | C18t54SameSoundTest#theRealInstrumentInPlaceTouchedAgainAnnouncesNothing : 3f88815284, d8d2cf8f68, puis c8e73b3c22, 728deef890 |
| V1-197 (détail) | « Je touche le micro d'un pad : un décompte s'affiche, puis un message confirme la prise à la fin. » | tenté | C18t54PadMicTest#aPadsTakeCountsInThenIsSaid : afd295b80c, puis d26fdf8db9 |

Verts d'emblée, donc témoins et pas preuves : les `control…`, `C18t54PlaysOnceTest#aSongSetToStartAgainPlaysInALoopAndSaysSo`, `C18t54VoiceKeptWholeTest#theVoiceAlreadyWholeAddsOnePassOnly`.

Les verts de V1-121, V1-101 et V1-079 sont des tranches d'un même travail, découpées après coup dans le fichier fini : chacun ne porte que sa part, mais les étapes n'ont pas été compilées une par une.

## Suites des relectures

- Première relecture (sur 13cefb8202), 1 bloquant : une prise posée sur « tout le morceau » ne pouvait plus commencer après la mesure 8. Aussi : une partie insérée au milieu coupait encore la voix, et un son gardé de la bibliothèque retouché s'annonçait encore. Rouge e19dccac2a, vert 0a9e950979 : `C18t54VoiceKeptWholeTest#aTakeOnTheWholeSongStillGoesPastBarEight`, `#thePartInsertedInTheMiddleKeepsTheVoiceWhole`, `C18t54SameSoundTest#theLibrarysKeptSoundInPlaceAnnouncesNothing`.
- V1-197, pads du Live : ils n'avaient ni décompte ni message. Rouges 4cd1059a83 et 3eef8b06ae, verts e17d9acfbf et 66f88db34f : `C18t54LivePadCountTest#theCountShowsOverThePadsSheetThenTheTakeIsSaid`, `#annulerOnTheCountNeverOpensTheMicrophone`, `C18t54PadMicTest#aLivePadsTakeCountsInThenIsSaid`.
- Deuxième relecture (sur 5e6ebd51b8), 0 bloquant, 0 grave, deux points réparés :
  - V1-133 : les accords appliqués depuis la page des notes n'étaient pas montrés en revenant sur Morceau. Rouge c038a11a66, vert 8c080245eb : `C18t54ChordsShownTest#theChordsAppliedFromAnotherPageAreShownOnceBackOnTheSong`.
  - V1-197 : le décompte ne se voyait pas quand le découpeur était ouvert. Rouge 69d36c0e1c, vert e517007fee : `C18t54CountWithSlicerTest#theCountShowsWithTheSlicerOpen`.
- Relectures suivantes (0 bloquant, 0 grave à chaque fois), points réparés, tête du code 414cf544ec :
  - V1-133 : des accords appliqués il y a longtemps ne font plus défiler Morceau (rouge 7433d6c005, vert 9a2a60f42d ; cinq minutes au plus) ; les mêmes accords appliqués encore se disent « déjà en place » (b2ce261295, 1e09267e04) ; ce mot part au « Fait » suivant (08cfd9d850, 629d513d38), sans emporter un autre message (08ce180375, 173b63d0ba).
  - V1-197 : découpeur ouvert, une prise ratée dit pourquoi (7aa7abefcd, 400120b294), et un échec déjà lu part quand il s'ouvre (c2af14c4ac, 68348fad87).
  - V1-051 : « déjà pareilles » part à la copie suivante (da618e4e1f, 64292145eb), sans emporter un autre message (0f08ae56b3, 414cf544ec).

## Choses à savoir

- V1-079 : morceau vide, le micro part tout de suite, il n'y a rien à choisir. En mode complet, le ● de la page « Ma voix » part tout de suite aussi : cette page a déjà son choix d'endroit (C18T-43).
- V1-084 : une note jouée en direct (`writeLiveNote`, `RvmWriteLiveNote.kt`, hors liste) peut encore déplacer la note d'origine sans le dire. La phrase parle de notes posées : la page des notes, elle, l'annonce.
- C18-morceau-10 : « Montée avant », refusée pendant une prise, laisse la feuille passer à la partie suivante (`TimelineScreen.kt:1471`, hors liste, et `SessionScreen.kt:1142`). Le refus est dit, rien n'est écrit.
- V1-197 : une prise de pad du Live qui s'arrête seule au bout de 30 s laisse la feuille du pad ouverte, qui peut cacher le message. La feuille montre alors « Maintenant : … » avec la prise. « Arrêter » ferme la feuille, le message se voit.
- Sans objet : « la mémoire des mélodies passe d'un projet à l'autre » et « projet changé pendant le décompte » : chaque projet ouvert a son propre `RhythmViewModel` (`ProjectGate.kt:105`).
- Bancs hors liste qui touchent `record_choice_mic` : `human/HumanTester.kt:1786` et `RecetteRobot.kt:131`. Quand le morceau a des parties, il leur faut un toucher de plus, sur `record_place_go`.

## Tests changés

- V1-079, « je choisis d'abord l'endroit du morceau, puis je lance l'enregistrement » : `RecordVoiceWaysTest`, `C18t43ShellTest`, `Cma89RecordStaysPutTest` et `NavigationMapTest` touchent maintenant `record_place_go` après « Micro ». Rien d'autre n'y change.
- V1-197, « un décompte s'affiche » : `BenchTour1Test#theMicrophoneHearsAVoice` attend 4 s de plus, le temps du décompte.
- C18-morceau-20, « je ne peux choisir qu'une mesure où ma prise s'entend » : `C18t02AutrePartieTest` a maintenant une partie A de 4 mesures, pour que la mesure qu'il choisit en soit une où la prise s'entend.

## Ce qui n'est pas vert

Rouges hérités, rejoués sur e7846a9319 : `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts` et `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`. `I18nCatalogTest#noTranslationIsLeftUnused`, annoncé rouge par la fiche, est vert sur la tête finale.

## Mesuré

- Sur 1209936ddb (code de 414cf544ec, intégration à jour) : `scripts/bench/garde-transverse.sh` verte, 48 classes, 757 tests ; `scripts/bench/selftest.sh` vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; `:project-model:test` vert, 2460 tests, 1 sauté, rejoué sans cache sur 54f78bf547.
- `*C18t54*`, `*Chords*`, `*ChordCard*`, `*Acid*` sur 414cf544ec : verts.
- Classes du Live et `CaptureMatrix*` sur 66f88db34f : 722 tests, un seul rouge, hérité (`C18t20LiveRetourTest`). Classes voisines sur ec356739e2 : 372 tests, le même seul rouge.

## Pas vérifié

- `C18t54TakeTest` joue à 411 × 860 et texte à 100 % : « ▶ Depuis ma prise » sans défiler n'est pas prouvé sur un plus petit écran, ni avec un gros texte.
- `C18t54ChordsShownTest` joue la vraie feuille et la vraie bande des accords, mais dans une page d'essai, pas dans la page Morceau entière.
- Les traductions neuves (14 langues) n'ont pas été relues par un natif.
- Rien n'a été vu ni entendu sur un téléphone.

tests: --tests '*.BenchAmeneesTest' --tests '*.BenchTour1Test' --tests '*.C04LoopExportQuickTest' --tests '*.C08CoquilleTest' --tests '*.C18t02AutrePartieTest' --tests '*.C18t13RemixMorceauBougeTest' --tests '*.C18t20LiveCoupeeTest' --tests '*.C18t20LiveRetourTest' --tests '*.C18t22TakePadsVersionTest' --tests '*.C18t22VersionBrickTest' --tests '*.C18t22VersionsTest' --tests '*.C18t23BordsDePriseTest' --tests '*.C18t25OtherTakesTest' --tests '*.C18t25RemixPlaceTest' --tests '*.C18t41SongLoopTest' --tests '*.C18t43ShellTest' --tests '*.C18t49QuitteViteTest' --tests '*.C18t50PadLiveScreenTest' --tests '*.C18t52FarBarTest' --tests '*.C18t54ChordsShownTest' --tests '*.C18t54CopyBarTest' --tests '*.C18t54CountWithSlicerTest' --tests '*.C18t54FrozenTrackTest' --tests '*.C18t54LivePadCountTest' --tests '*.C18t54MicPlaceTest' --tests '*.C18t54OtherMelodyTest' --tests '*.C18t54PadMicTest' --tests '*.C18t54PlaysOnceTest' --tests '*.C18t54RootMovedTest' --tests '*.C18t54SameSoundTest' --tests '*.C18t54SheetWhileRecordingTest' --tests '*.C18t54StartBarTest' --tests '*.C18t54TakeTest' --tests '*.C18t54VoiceKeptWholeTest' --tests '*.C18t55AudioTracksTest' --tests '*.C18t57aAppRootTest' --tests '*.C18t64FicheDuPadTest' --tests '*.C18t78PartieAllongeeTest' --tests '*.C18t79CouperEnLectureTest' --tests '*.C18t79PlacePerdueTest' --tests '*.C18t79PrisesTest' --tests '*.C18t79ReplacerTest' --tests '*.C18t80PlaceTest' --tests '*.C18t81RaisonTest' --tests '*.C18t83DepartMorceauTest' --tests '*.C18t91bCopyCellTest' --tests '*.C18t91bExportStaysTest' --tests '*.C18t91bPadsTakeTest' --tests '*.C18tN10PadManquantTest' --tests '*.C18tN12ChordsAskTest' --tests '*.CaptureMatrixTest' --tests '*.Cma89RecordStaysPutTest' --tests '*.Cma92TakeKeepsSongTest' --tests '*.ExportFreshTargetKeptTest' --tests '*.ExportLengthTest' --tests '*.F14NewPartKeepsTheSongTest' --tests '*.F14StopAfterSceneMoveTest' --tests '*.F14TypedLengthTest' --tests '*.F41BTimelineTest' --tests '*.FirstListenPlayTest' --tests '*.GestureBudgetTest' --tests '*.HumanLucasBugsTest' --tests '*.L26ChosenPartFollowsTest' --tests '*.L28SongUndoChosenTest' --tests '*.LiveScreenTest' --tests '*.LiveVmTest' --tests '*.Lot6VmExportStaleTest' --tests '*.Lot6VmTakeListenTest' --tests '*.Lot6VmTutoPartTest' --tests '*.NavigationMapTest' --tests '*.OldScreensLikeLiveTest' --tests '*.PadLiveReadyEveryWayTest' --tests '*.PadsLiveTakeShownTest' --tests '*.PadsTakeOneUndoTest' --tests '*.PairwiseInteractionsTest' --tests '*.PartPlayDuringTakeTest' --tests '*.RecordVoiceWaysTest' --tests '*.RecordWithoutFearTest' --tests '*.RepApprootKeptPlaitsTest' --tests '*.RepApprootRougesTest' --tests '*.RestesTest' --tests '*.RvmEffectDuringTakeUndoTest' --tests '*.RvmSceneMoveDuringTakeTest' --tests '*.SeaRListenBeforeDropTest' --tests '*.SongArrangementTest' --tests '*.SongButtonFromStartTest' --tests '*.SongEditWhilePlayingTest' --tests '*.SongRecordTest' --tests '*.SongTakesTest' --tests '*.T11AppPartBeforeEndingTest' --tests '*.TakeLoopTest' --tests '*.Tour10CoquilleSavedTest' --tests '*.Tour10CoquilleTopBarTest' --tests '*.Tour10L5NoticeScreenTest' --tests '*.ViewModelFuzzTest'

fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidPages.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmApplyChords.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioEdit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmClearTrackNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPartIntent.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStartRecording.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackMaker.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseInstrument.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/session/SongChords.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt, app/src/test/java/com/pocketstudio/app/acid/C18t54CopyBarTest.kt, app/src/test/java/com/pocketstudio/app/audiotracks/C18t54StartBarTest.kt, app/src/test/java/com/pocketstudio/app/audiotracks/C18t54TakeTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchTour1Test.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t54OtherMelodyTest.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t54RootMovedTest.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t54SameSoundTest.kt, app/src/test/java/com/pocketstudio/app/lotb/Cma89RecordStaysPutTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t54MicPlaceTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t54SheetWhileRecordingTest.kt, app/src/test/java/com/pocketstudio/app/nav/NavigationMapTest.kt, app/src/test/java/com/pocketstudio/app/nav/RecordVoiceWaysTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t02AutrePartieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t54CountWithSlicerTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t54PadMicTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t54PlaysOnceTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t54VoiceKeptWholeTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t54ChordsShownTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18t54FrozenTrackTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t43ShellTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t54LivePadCountTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/NewTracks.kt, project-model/src/main/resources/i18n/ar/c18t_54.json, project-model/src/main/resources/i18n/de/c18t_54.json, project-model/src/main/resources/i18n/en/c18t_54.json, project-model/src/main/resources/i18n/es/c18t_54.json, project-model/src/main/resources/i18n/hi/c18t_54.json, project-model/src/main/resources/i18n/id/c18t_54.json, project-model/src/main/resources/i18n/it/c18t_54.json, project-model/src/main/resources/i18n/ja/c18t_54.json, project-model/src/main/resources/i18n/ko/c18t_54.json, project-model/src/main/resources/i18n/nl/c18t_54.json, project-model/src/main/resources/i18n/pl/c18t_54.json, project-model/src/main/resources/i18n/pt-BR/c18t_54.json, project-model/src/main/resources/i18n/tr/c18t_54.json, project-model/src/main/resources/i18n/zh-CN/c18t_54.json, docs/decisions/c18t-54.md, docs/audits/ultra/c18t-54-rapport.md, docs/audits/ultra/c18t-54-relecture.md

chemin: 303, Copier → 2 sur une mesure remplie | test: C18t54CopyBarTest#copyingOverAFilledBarWarnsAndIsUndone
chemin: Ma voix, juste après une prise | test: C18t54TakeTest#theTakeJustKeptSaysHowToSetItBackOnTheBeat
chemin: Ma voix, ▶ Depuis ma prise | test: C18t54TakeTest#theTakeJustKeptIsListenedToWithoutScrolling
chemin: Notes d'une piste, première note posée | test: C18t54RootMovedTest#theNotesThatMoveTheRootSayIt
chemin: Morceau, + A avec une voix enregistrée | test: C18t54VoiceKeptWholeTest#addingThePartKeepsTheVoiceWhole
chemin: ● puis Micro, Où va ta prise | test: C18t54MicPlaceTest#theMicrophoneAsksWhereInTheSongBeforeItRecords
chemin: Barre de lecture, ▶ | test: C18t54PlaysOnceTest#theTopNeverSaysLoopWhenThePartPlaysOnce
chemin: Ma voix, mesure de départ d'une prise | test: C18t54StartBarTest#noStartBarSilencesTheTake
chemin: Morceau, feuille d'une partie pendant une prise | test: C18t54SheetWhileRecordingTest#theTimelinesSheetNeverSaysDoneWhileRecording
chemin: Sons, menu d'une piste gelée, Vider | test: C18t54FrozenTrackTest#theTracksMenuKeepsAFrozenTracksNotes
chemin: 303, Copier → 2 vers une mesure vide | test: C18t54CopyBarTest#copyingShowsTheBarCopiedTo
chemin: Sons, une autre mélodie | test: C18t54OtherMelodyTest#aSecondMelodyIsNotTheFirstAgain
chemin: Accords du morceau, Appliquer à tout le morceau | test: C18t54ChordsShownTest#theChordsAppliedAreBroughtInView
chemin: Liste des sons, son en place retouché | test: C18t54SameSoundTest#theRealInstrumentInPlaceTouchedAgainAnnouncesNothing
chemin: Pad de batterie et pad du Live, micro | test: C18t54PadMicTest#aPadsTakeCountsInThenIsSaid
chemin: Accords du morceau ouverts depuis les notes, puis Morceau | test: C18t54ChordsShownTest#theChordsAppliedFromAnotherPageAreShownOnceBackOnTheSong
chemin: Pad du Live, Enregistrer, décompte puis prise | test: C18t54LivePadCountTest#theCountShowsOverThePadsSheetThenTheTakeIsSaid

corrige: V1-051 | gravité: moyen
corrige: V1-121 | gravité: moyen
corrige: V1-101 | gravité: moyen
corrige: V1-084 | gravité: moyen
corrige: V1-028 | gravité: moyen
corrige: V1-079 | gravité: moyen
corrige: V1-069 | gravité: moyen
corrige: C18-morceau-20 | gravité: moyen
corrige: C18-morceau-10 | gravité: moyen
corrige: C18-notes-14 | gravité: moyen
corrige: V1-154 | gravité: mineur
corrige: V1-192 | gravité: mineur
corrige: V1-133 | gravité: mineur
corrige: V1-241 | gravité: mineur
corrige: V1-197 | gravité: mineur
