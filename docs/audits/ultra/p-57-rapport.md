# P-57 : rapport (Pad Live, ranger et reprendre une perf)

Branche `eq/p-57`, base `354100433e6834c7a7086910c37f0f9fca5e9bd0` (tête de P-14) et têtes finies fusionnées dans l'ordre : P-41 `4b9459dcd72836fc8da9a5b977d904f430ade752`, P-08 `125cc367261f4375f27fe7f2d0507d4e94e6f756`. Dernier code : `0b560a4126f98c3863f182c8db8d700c4f9bbdff`.
État : 16 points tentés (la seconde moitié de S-t1801-2 était déjà faite), 1 déjà fait (S-n10-1), 0 laissé en entier. Quatre restes dans des fichiers absents de la fiche : plus bas, avec la ligne voulue.

tests: P57AnnulerDitTest, P57ArmeeEcouterTest, P57ChronoTest, P57DeuxPosesTest, P57FermePendantPadsTest, P57FermeSansMemoireTest, P57LongueurBoucleTest, P57NomsPistesTest, P57OccupeeTest, P57PadBenchTest, P57PadCoupeTest, P57PadsRemplacesTest, P57PisteMuetteTest, P57PistePleineTest, P57PisteRepriseTest, P57ReecouterPerfTest, P57TropCourteTest, P57VersionFeuilleTest, P57VersionRevientTest
fichiers: project-model/src/main/resources/i18n/ar/plurals.json, project-model/src/main/resources/i18n/pl/plurals.json, app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt, app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/record/SongVersionsSheet.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformance.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformancePads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteLiveNote.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveRetourTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57AnnulerDitTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57ArmeeEcouterTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57DeuxPosesTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57FermePendantPadsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57FermeSansMemoireTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57LongueurBoucleTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57NomsPistesTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57OccupeeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57PadBenchTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57PadCoupeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57PadsRemplacesTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57PisteMuetteTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57PisteRepriseTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P57ReecouterPerfTest.kt, app/src/test/java/com/pocketstudio/app/record/P57VersionFeuilleTest.kt, app/src/test/java/com/pocketstudio/app/record/P57VersionRevientTest.kt, app/src/test/java/com/pocketstudio/app/record/RepRestesFilVersionsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P57ChronoTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P57PistePleineTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P57TropCourteTest.kt, docs/audits/ultra/p-57-rapport.md, docs/audits/ultra/p-57-relecture.md, docs/decisions/p-57.md, project-model/src/main/kotlin/com/pocketstudio/model/LivePadTake.kt, project-model/src/main/resources/i18n/ar/p_57.json, project-model/src/main/resources/i18n/de/p_57.json, project-model/src/main/resources/i18n/en/p_57.json, project-model/src/main/resources/i18n/es/p_57.json, project-model/src/main/resources/i18n/hi/p_57.json, project-model/src/main/resources/i18n/id/p_57.json, project-model/src/main/resources/i18n/it/p_57.json, project-model/src/main/resources/i18n/ja/p_57.json, project-model/src/main/resources/i18n/ko/p_57.json, project-model/src/main/resources/i18n/nl/p_57.json, project-model/src/main/resources/i18n/pl/p_57.json, project-model/src/main/resources/i18n/pt-BR/p_57.json, project-model/src/main/resources/i18n/tr/p_57.json, project-model/src/main/resources/i18n/zh-CN/p_57.json

`P57PadBenchTest` porte aussi le banc commun des autres classes (`P57PadBench`).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-20-1 | Je recharge un pad pendant une prise : dans « Pistes séparées », ses fichiers portent des noms clairs. | tenté ; un enregistrement ancien peut garder un nom de pad approximatif |
| S-feuilles-1 | « Annuler » dans Pad Live dit ce qu'il a défait. | tenté |
| S-50-8 | Une prise est armée et je touche « Écouter » : l'appli me dit que la prise est annulée. | tenté ; la prise armée par « Enregistrer ce que je joue » était déjà bonne, preuve : `C18tN10PriseArmeeTest#aChallengeHeardSaysTheArmedTakeIsOff` |
| S-t1801-2 | Je pose deux fois de suite puis je quitte : les deux restent ; une perf finie dans la page Live m'est proposée au retour. | tenté pour la première moitié ; la seconde était déjà faite (`KeptPerf`), preuve : `P57DeuxPosesTest#aPerfEndedOnTheLivePageIsOffered`, vert d'emblée |
| S-20-5 | Je pose une prise en brique pendant que ses pads s'écrivent : l'appli reste « occupée » jusqu'au bout. | tenté |
| S-20-3 | Une nouvelle version remplace ma prise : l'appli ne me dit pas que ses pads « sont sur la piste audio ». | tenté |
| S-20-6 | Je vide ou je remplace un pad à longue « Fin » pendant qu'il s'éteint : la prise garde ce que j'ai entendu. | tenté ; un deuxième changement du même pad pendant que la même queue s'éteint n'est pas suivi |
| S-20-7 | Je ferme le morceau pendant « Écriture des pads live… » : mes pads sont gardés, ou l'appli me prévient. | tenté ; appli balayée pendant l'écriture : elle prévient à la réouverture ; pour garder les pads, une ligne dans `PlaybackService.kt`, plus bas |
| S-20-8 | Je refais une version avec des pads : elle ne prend pas chaque fois une nouvelle piste audio sur les huit. | tenté |
| S-91-11 | Je pose ma prise de pads sur une piste vide muette : je l'entends, et aucune ancienne prise ne sort de la liste sans qu'on me le dise. | tenté |
| S-50-3 | Le message « Perf gardée » est parti : je peux encore l'écouter depuis Pad Live. | tenté : « ▶ Écouter » dans « Partager ma perf » (menu de Pad Live) |
| S-80-8 | « Prise trop courte : rien n'a été écrit » ne s'affiche que si rien n'a été écrit. | tenté |
| C18-live-130 | Le chrono de la prise ne recule jamais. | tenté |
| S-t1804-4 | Je supprime une version puis « Annuler » : elle revient, même après une prise ou un redémarrage. | tenté ; au-delà de sept jours elle peut revenir sans ses sons, plus bas |
| C18-remix-93 | Ma piste est pleine : l'appli me le dit et n'enlève aucune de mes notes. | tenté |
| N-20-2 | Je change la longueur d'une boucle live pendant ma prise : la prise gardée joue la nouvelle longueur à partir de là. | tenté |
| S-n10-1 | « Perf gardée » me donne la durée de ma perf, pas celle du morceau. | déjà fait, preuves : `C18tN10DureePerfTest#aPerfAfterAnotherIsRightToTheSecond`, `#whateverCameBefore`, `C18t50PerfLengthTest` |

corrige: S-20-1 | gravité: mineur
corrige: S-feuilles-1 | gravité: mineur
corrige: S-50-8 | gravité: mineur
corrige: S-t1801-2 | gravité: mineur
corrige: S-20-5 | gravité: mineur
corrige: S-20-3 | gravité: mineur
corrige: S-20-6 | gravité: mineur
corrige: S-20-7 | gravité: mineur
corrige: S-20-8 | gravité: mineur
corrige: S-91-11 | gravité: mineur
corrige: S-50-3 | gravité: mineur
corrige: S-80-8 | gravité: mineur
corrige: C18-live-130 | gravité: mineur
corrige: S-t1804-4 | gravité: mineur
corrige: C18-remix-93 | gravité: mineur
corrige: N-20-2 | gravité: mineur

## Chemins
chemin: Partager ma perf, pistes séparées, pad rechargé | test: P57NomsPistesTest#bothSoundsOfAPadSayTheirPad
chemin: Partager ma perf, pistes séparées, deux sons du même nom | test: P57NomsPistesTest#twoSoundsOfOneNameAreNumbered
chemin: Partager ma perf, « pads joués » | test: P57ReecouterPerfTest#aPadReloadedCountsOnce
chemin: Partager ma perf, « ▶ Écouter » | test: P57ReecouterPerfTest#itIsHeardFromThePerfsSheet
chemin: Partager ma perf, « ▶ Écouter », départ de la perf | test: P57ReecouterPerfTest#itIsHeardFromWhereItStarts
chemin: Pad Live, « Annuler » | test: P57AnnulerDitTest#undoSaysWhatItTookBack
chemin: Pad Live, prise armée puis « Écouter » du modèle | test: P57ArmeeEcouterTest#theTakeArmedWithRecIsSaidToBeOff
chemin: Pad Live, prise armée puis perf réécoutée | test: P57ArmeeEcouterTest#aPerfHeardAgainSaysTheTakeArmedIsOff
chemin: Pad Live, deux prises posées de suite | test: P57DeuxPosesTest#twoTakesPlacedInARowTakeTwoPadsAndTwoNames
chemin: Pad Live, deux prises posées puis on quitte | test: P57DeuxPosesTest#twoTakesPlacedThenLeftAreBothKept
chemin: Pad Live, pad rempli pendant la pose | test: P57DeuxPosesTest#aPadFilledMeanwhileIsNotCovered
chemin: Live, perf finie puis retour aux pads | test: P57DeuxPosesTest#aPerfEndedOnTheLivePageIsOffered
chemin: Pad Live, prise posée en brique pendant l'écriture | test: P57OccupeeTest#theAppStaysBusyUntilTheBrickIsThere
chemin: Pad Live, prise remplacée | test: P57PadsRemplacesTest#aTakeReplacedDoesNotSayItsPadsAreOnTheirTrack
chemin: Pad Live, pad vidé pendant sa « Fin » | test: P57PadCoupeTest#aPadEmptiedIsCutShortInTheTake
chemin: Pad Live, pad remplacé pendant sa « Fin » | test: P57PadCoupeTest#aPadReplacedIsCutShortInTheTake
chemin: Pad Live, longueur d'une boucle changée pendant la prise | test: P57LongueurBoucleTest#aLoopMadeLongerPlaysItsNewLengthFromThere
chemin: Morceau fermé pendant l'écriture des pads | test: P57FermePendantPadsTest#theProjectClosedWhileThePadsAreWrittenKeepsThem
chemin: Morceau rouvert avant la fin de l'écriture | test: P57FermePendantPadsTest#readAgainBeforeTheyWereWrittenItIsSaid
chemin: Morceau fermé, mémoire pleine | test: P57FermeSansMemoireTest#outOfMemoryAtCloseIsSaidAndTheAppStays
chemin: Morceau fermé, deux prises encore en écriture | test: P57FermeSansMemoireTest#twoTakesStillWrittenAtCloseAreBothKept
chemin: Autre morceau ouvert ensuite | test: P57FermeSansMemoireTest#onAnotherProjectTheWordNamesTheOneLeft
chemin: Appli balayée pendant l'écriture | test: P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt
chemin: Appli balayée, marque coupée (téléphone plein) | test: P57FermeSansMemoireTest#aMarkCutShortStillSaysIt
chemin: Versions avec pads, une seule piste audio | test: P57PisteRepriseTest#threeVersionsWithPadsUseOneTrack
chemin: Pads sur une piste muette | test: P57PisteMuetteTest#onAMutedTrackThePadsAreHeard
chemin: Pads sur une piste au volume à zéro | test: P57PisteMuetteTest#onATrackAtZeroThePadsAreHeard
chemin: Prise la plus ancienne poussée dehors | test: P57PisteMuetteTest#anOldTakePushedOutIsSaid
chemin: Prise la plus ancienne poussée dehors à la fermeture | test: P57PisteMuetteTest#anOldTakePushedOutAtCloseIsSaid
chemin: La même, dite sur un autre morceau | test: P57PisteMuetteTest#onAnotherProjectTheOldTakeIsSaidWithItsSong
chemin: Live, prise trop courte | test: P57TropCourteTest#notesWrittenAreNotSaidToBeNothing
chemin: Live, chrono de la prise | test: P57ChronoTest#aFasterTempoDoesNotTurnTheClockBack
chemin: Live, boucle pleine | test: P57PistePleineTest#aFullLoopKeepsEveryNoteAndSaysIt
chemin: Versions du morceau, « Annuler » après une prise | test: P57VersionRevientTest#itComesBackAfterATake
chemin: Versions du morceau, « Annuler » après un redémarrage | test: P57VersionRevientTest#itComesBackAfterTheAppStartedAgain
chemin: Versions du morceau, liste pleine | test: P57VersionRevientTest#theOldestWaitsForRoom
chemin: Versions du morceau, version remise comme morceau | test: P57VersionRevientTest#madeTheSongItIsNotOfferedAgain
chemin: Versions du morceau, feuille rouverte | test: P57VersionFeuilleTest#theSheetOpenedAgainAfterATakeStillBringsItBack

## Rouge puis vert
- `f4132b67ca` rouge: P-57 the separate tracks of a pad refilled during the take say that pad, S-20-1 (P57NomsPistesTest#bothSoundsOfAPadSayTheirPad)
- `57f8874eea` rouge: P-57 a pad emptied or replaced while its long end rings is kept as heard, S-20-6 (P57PadCoupeTest#aPadEmptiedIsCutShortInTheTake, #aPadReplacedIsCutShortInTheTake)
- `a3aaa000ec` rouge: P-57 a live loop's new length is played by the take from there on, N-20-2 (P57LongueurBoucleTest#aLoopMadeLongerPlaysItsNewLengthFromThere)
- `23c5f4c4de` rouge: P-57 a take replaced meanwhile does not say its pads are on their track, S-20-3 (P57PadsRemplacesTest#aTakeReplacedDoesNotSayItsPadsAreOnTheirTrack)
- `989f3e7c79` rouge: P-57 the app stays busy until the brick is there while pads are written, S-20-5 (P57OccupeeTest#theAppStaysBusyUntilTheBrickIsThere)
- `d71689d494` rouge: P-57 the project closed while the live pads are written keeps them, S-20-7 (P57FermePendantPadsTest#theProjectClosedWhileThePadsAreWrittenKeepsThem)
- `cf055b4239` rouge: P-57 new versions with pads share one audio track, S-20-8 (P57PisteRepriseTest#threeVersionsWithPadsUseOneTrack)
- `cbb64bc8a9` rouge: P-57 pads written on a muted empty track are heard and an old take pushed out is said, S-91-11 (P57PisteMuetteTest#onAMutedTrackThePadsAreHeard, #onATrackAtZeroThePadsAreHeard, #anOldTakePushedOutIsSaid)
- `f00b0986c0` vert: P-57 the separate tracks of a pad refilled during the take say that pad, S-20-1 (P57NomsPistesTest#bothSoundsOfAPadSayTheirPad)
- `963e4920c8` vert: P-57 a pad emptied or replaced while its long end rings is kept as heard, S-20-6 (P57PadCoupeTest#aPadEmptiedIsCutShortInTheTake, #aPadReplacedIsCutShortInTheTake)
- `58d2d83434` vert: P-57 a live loop's new length is played by the take from there on, N-20-2 (P57LongueurBoucleTest#aLoopMadeLongerPlaysItsNewLengthFromThere)
- `a60c8a3c18` vert: P-57 a take replaced meanwhile does not say its pads are on their track, S-20-3 (P57PadsRemplacesTest#aTakeReplacedDoesNotSayItsPadsAreOnTheirTrack)
- `145efb6338` vert: P-57 the app stays busy until the brick is there while pads are written, S-20-5 (P57OccupeeTest#theAppStaysBusyUntilTheBrickIsThere)
- `8618e25860` vert: P-57 the project closed while the live pads are written keeps them, S-20-7 (P57FermePendantPadsTest#theProjectClosedWhileThePadsAreWrittenKeepsThem)
- `a2b31dc93a` vert: P-57 new versions with pads share one audio track, S-20-8 (P57PisteRepriseTest#threeVersionsWithPadsUseOneTrack)
- `223a3317d1` vert: P-57 pads written on a muted empty track are heard and an old take pushed out is said, S-91-11 (P57PisteMuetteTest#onAMutedTrackThePadsAreHeard, #onATrackAtZeroThePadsAreHeard, #anOldTakePushedOutIsSaid)
- `090dae54c8` docs: keep the red runs of the pad fixes of P-57
- `1de5edfe28` rouge: P-57 two takes placed in a row take two pads and both stay, S-t1801-2 (P57DeuxPosesTest#twoTakesPlacedInARowTakeTwoPadsAndTwoNames)
- `50a425838b` rouge: P-57 undo in Pad Live says what it took back, S-feuilles-1 (P57AnnulerDitTest#undoSaysWhatItTookBack)
- `2bca3f1e6b` rouge: P-57 a take armed with REC is said to be off when the model is heard, S-50-8 (P57ArmeeEcouterTest#theTakeArmedWithRecIsSaidToBeOff)
- `600eb168e5` rouge: P-57 a perf is heard again from its sheet once its message is gone, S-50-3 (P57ReecouterPerfTest#itIsHeardFromThePerfsSheet)
- `a54a061da2` rouge: P-57 a short take that kept notes does not say nothing was written, S-80-8 (P57TropCourteTest#notesWrittenAreNotSaidToBeNothing)
- `4a1be42e57` rouge: P-57 the clock of a take never goes back, C18-live-130 (P57ChronoTest#aFasterTempoDoesNotTurnTheClockBack)
- `963e67855a` rouge: P-57 a full loop keeps every note and says it is full, C18-remix-93 (P57PistePleineTest#aFullLoopKeepsEveryNoteAndSaysIt)
- `840d8af5e1` rouge: P-57 a forgotten version comes back after a take or a restart, S-t1804-4 (P57VersionRevientTest#itComesBackAfterATake, #itComesBackAfterTheAppStartedAgain, P57VersionFeuilleTest#theSheetOpenedAgainAfterATakeStillBringsItBack)
- `36ecf4a915` vert: P-57 two takes placed in a row take two pads and both stay, S-t1801-2 (P57DeuxPosesTest#twoTakesPlacedInARowTakeTwoPadsAndTwoNames)
- `dd265f5f3e` vert: P-57 undo in Pad Live says what it took back, S-feuilles-1 (P57AnnulerDitTest#undoSaysWhatItTookBack)
- `47304ac3a5` vert: P-57 a take armed with REC is said to be off when the model is heard, S-50-8 (P57ArmeeEcouterTest#theTakeArmedWithRecIsSaidToBeOff)
- `6c83b5e79f` vert: P-57 a perf is heard again from its sheet once its message is gone, S-50-3 (P57ReecouterPerfTest#itIsHeardFromThePerfsSheet)
- `14e65842e0` vert: P-57 a short take that kept notes does not say nothing was written, S-80-8 (P57TropCourteTest#notesWrittenAreNotSaidToBeNothing)
- `977bad3e10` vert: P-57 the clock of a take never goes back, C18-live-130 (P57ChronoTest#aFasterTempoDoesNotTurnTheClockBack)
- `8c5b9b24ba` vert: P-57 a full loop keeps every note and says it is full, C18-remix-93 (P57PistePleineTest#aFullLoopKeepsEveryNoteAndSaysIt)
- `fdfad8ec23` vert: P-57 a forgotten version comes back after a take or a restart, S-t1804-4 (P57VersionRevientTest#itComesBackAfterATake, #itComesBackAfterTheAppStartedAgain, P57VersionFeuilleTest#theSheetOpenedAgainAfterATakeStillBringsItBack)
- `4a4731c3fd` docs: keep the red runs of the other fixes of P-57 and the choices made
- `7b06773b95` rouge: S-20-7 pads lost as the project closes are said, two takes are both kept (P57FermeSansMemoireTest#outOfMemoryAtCloseIsSaidAndTheAppStays, P57FermeSansMemoireTest#twoTakesStillWrittenAtCloseAreBothKept, P57FermeSansMemoireTest#onAnotherProjectTheWordNamesTheOneLeft, P57FermePendantPadsTest#readAgainBeforeTheyWereWrittenItIsSaid)
- `d54c6a89de` rouge: S-91-11 an old take pushed out as the project closes is said (P57PisteMuetteTest#anOldTakePushedOutAtCloseIsSaid)
- `51905df981` rouge: S-50-8 a perf heard again says the armed take is off (P57ArmeeEcouterTest#aPerfHeardAgainSaysTheTakeArmedIsOff)
- `1745865245` rouge: S-50-3 a perf heard again starts where it was kept (P57ReecouterPerfTest#itIsHeardFromWhereItStarts)
- `4586c00def` rouge: S-t1801-2 a pad filled while a take is written is not covered (P57DeuxPosesTest#aPadFilledMeanwhileIsNotCovered)
- `9375588102` rouge: S-t1804-4 a version deleted waits for room, and is not offered once made the song (P57VersionRevientTest#theOldestWaitsForRoom, P57VersionRevientTest#madeTheSongItIsNotOfferedAgain)
- `de1ba5d36e` vert: S-20-7 pads lost as the project closes are said, two takes are both kept (P57FermeSansMemoireTest#outOfMemoryAtCloseIsSaidAndTheAppStays, P57FermeSansMemoireTest#twoTakesStillWrittenAtCloseAreBothKept, P57FermeSansMemoireTest#onAnotherProjectTheWordNamesTheOneLeft, P57FermePendantPadsTest#readAgainBeforeTheyWereWrittenItIsSaid)
- `7f5e6257b0` vert: S-t1801-2 a pad filled while a take is written is not covered (P57DeuxPosesTest#aPadFilledMeanwhileIsNotCovered)
- `874c4f3f10` vert: S-t1804-4 a version deleted waits for room, and is not offered once made the song (P57VersionRevientTest#theOldestWaitsForRoom, P57VersionRevientTest#madeTheSongItIsNotOfferedAgain)
- `b5021d6e53` vert: S-50-8 a perf heard again says the armed take is off (P57ArmeeEcouterTest#aPerfHeardAgainSaysTheTakeArmedIsOff)
- `b4e67a9e90` vert: S-50-3 a perf heard again starts where it was kept (P57ReecouterPerfTest#itIsHeardFromWhereItStarts)
- `fe1558db47` rouge: S-91-11 an old take pushed out as the project closes is said (P57PisteMuetteTest#anOldTakePushedOutAtCloseIsSaid)
- `6085691dd8` vert: S-91-11 an old take pushed out as the project closes is said (P57PisteMuetteTest#anOldTakePushedOutAtCloseIsSaid)
- `f40150a800` P-57: decisions of the second pass
- `67adb68fe2` rouge: P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt: the app swept away while the pads are written says it (S-20-7)
- `c7290731e0` vert: P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt: the app swept away while the pads are written says it (S-20-7)
- `1a7e8fffb4` rouge: P57PisteMuetteTest#onAnotherProjectTheOldTakeIsSaidWithItsSong: on another project the old take pushed out is said with its song (S-91-11)
- `7e948168bb` vert: P57PisteMuetteTest#onAnotherProjectTheOldTakeIsSaidWithItsSong: on another project the old take pushed out is said with its song (S-91-11)
- `d5517bd074` rouge: P57ReecouterPerfTest#aPadReloadedCountsOnce: a pad whose sound changed during the take counts once (S-20-1)
- `7010f0d664` vert: P57ReecouterPerfTest#aPadReloadedCountsOnce: a pad whose sound changed during the take counts once (S-20-1)
- `e90810a74a` rouge: P57FermeSansMemoireTest#aMarkCutShortStillSaysIt: a mark cut short still says the pads were not written (S-20-7)
- `7003435358` vert: P57FermeSansMemoireTest#aMarkCutShortStillSaysIt: a mark cut short still says the pads were not written (S-20-7)
- `0b560a4126` P-57 texts: curly quotes in Spanish and Italian, no space before a Japanese particle (I18nCatalogTest, KoreanRegisterTest)
- `90d02d903c` docs: P-57 decisions, each red replayed on its green's parent
- `4cf73a432d` docs: P-57 report
- `4a82bda99a` docs: P-57 report, what its review added
- `a6bd131781` docs: P-57 review

Preuves des rouges : `docs/audits/ultra/rouges-constates/<vert>/`, une par vert (26). Chacune vient d'un vrai rejeu, dans une copie de travail jetable posée sur le parent exact du vert, par `scripts/bench/gradle-file.sh`.
`d54c6a89de` (S-91-11) était un rouge mal posé : la mise en place du test jetait elle-même la vieille prise. Refait en `fe1558db47`, qui est le rouge de `6085691dd8`.

## Conflits des fusions
- P-41 (`0b1743d1a4`) : `p_41.json` et `p_49.json` des 14 langues. `p_41` pris chez P-41, `p_49` dans la base.
- P-08 (`8cdac25ea8`) : `rhythm/RvmNoteTakes.kt` et `rhythm/RvmNotes.kt`. Blocs de P-08 pris, comportement de la base gardé dans `fullWords`.
- `ec7842f734` : formes de « Plus de pad libre pour les %d dernières. » ôtées de `plurals.json` (pl et ar), comme demandé.

## Ancien test changé
- `C18t20LiveRetourTest`, pour S-20-8 : les pads de deux versions vont sur la même piste.
- `RepRestesFilVersionsTest`, pour S-t1804-4 : la version supprimée revient même après un autre changement.
Chacun cite dans son commentaire la phrase qui le remplace.

## Points laissés, avec la ligne voulue
1. S-20-7, appli balayée pendant l'écriture : les pads sont perdus, et dits. Pour les garder, `playback/PlaybackService.kt:191` et `:315`, à côté de `TakeVault.app.awaitIdle(TAKE_WAIT_MS)` : ajouter `ClosingSaves.awaitIdle(TAKE_WAIT_MS)`. Cette attente est de 15 s (`:304`) : une prise dont les pads demandent plus longtemps resterait perdue, et dite.
2. S-20-7, longue prise : l'écriture à la fermeture a 60 s, mais `rhythm/ProjectOpening.kt:257` (`WAIT_MS`) et `projects/ProjectsViewModel.kt:598` (`CLOSING_WAIT_MS`) n'attendent que 10 s. Rouvert entre les deux, le morceau dit ses pads perdus. Dans `ProjectsViewModel.kt`, la même attente sert à supprimer un morceau (`:332`) : pendant cette écriture, l'appli peut répondre plus longtemps qu'avant « une sauvegarde est encore en cours, réessaie dans un instant ». Ligne voulue : attendre plus longtemps, avec un mot à l'écran.
3. S-50-3 : pas de « Écouter » direct dans le menu « Plus » de Pad Live, `padlive/PadLiveScreen.kt` est absent de la fiche. L'écoute est un toucher plus loin.
4. Rouge hérité de P-41 : `CountWordsTest#aCountedWordGoesThroughThePluralRule`, pour `rhythm/RvmPackImport.kt:113`. Ligne voulue dans `never1` de `CountWordsTest` : `"Plus de %1\$d minutes : seul le début est gardé (%2\$s)." to "a file's limit",`.

## Captures regardées en entier (jamais commitées)
360 dp, texte à 100 % et 200 % : Pad Live (pages et menu « Plus »), « Partager ma perf » avec « ▶ Écouter ». À 100 % : « Versions du morceau » avec « Version supprimée. / Annuler ». Rien à corriger. Le message dit par « Annuler » est dessiné par `AppRoot`, il n'est pas sur l'image ; `P57AnnulerDitTest` le tient.

## À savoir
- S-t1804-4 : la version supprimée attend sur le téléphone, une seule à la fois. Après sept jours (`RETIRED_MS`), ses sons peuvent avoir été nettoyés : elle peut revenir sans eux.
- S-t1804-4 : « Annuler », puis une autre version supprimée aussitôt : l'effacement de la première peut passer après l'écriture de la seconde, qui ne reviendrait plus après un redémarrage (déduit du code, non reproduit).
- Le rouge de S-20-8 (`a2b31dc93a`) échoue par `.single()` sur une liste de plusieurs pistes, pas par un `assert` : c'est bien le défaut qui se voit.
- S-50-3 : après un redémarrage, ou si le morceau a changé, la perf s'écoute depuis le début du morceau.
- S-91-11 : si une autre tranche est en solo, ou si une automation baisse la piste, les pads restent couverts : l'appli n'y touche pas.
- Preuves plus légères : `P57OccupeeTest` regarde l'état « occupé », pas l'écran ; `P57VersionRevientTest` imite la prise par un changement du morceau ; `P57ReecouterPerfTest` et `aPerfEndedOnTheLivePageIsOffered` posent la prise à la main ; « appli balayée » est imité en remettant les fichiers d'avant et en vidant la mémoire. Aucun test ne remet une version dont les pads partagent la piste.
- La fermeture peut attendre sur le fil principal dans `RhythmViewModel.kt:612-613`, délai plafonné, antérieur à P-57.
- S-20-1 : « pads joués » compte des pads ; un pad rechargé pendant la prise rend un fichier par son. La phrase « Un fichier WAV par pad joué » et la progression comptent donc un de plus dans ce seul cas.
- S-20-7 : la marque « pads en cours d'écriture » se pose à la fermeture du morceau. L'appli tuée sans que le morceau se ferme (plantage) n'en laisse pas. Quittée sur un autre morceau puis balayée, elle prévient à la réouverture du morceau concerné, pas avant. Si l'appli est tuée avant la toute première sauvegarde de la prise, le journal des prises peut remettre les pads et l'appli dire quand même qu'ils manquent (déduit du code, non reproduit).
- S-20-7, téléphone plein pile au moment où la marque se réécrit, puis appli tuée avant la réouverture : la marque est vide, l'appli peut dire que les pads manquent alors qu'ils sont là ; une marque coupée au milieu de sa phrase se lit coupée (déduit du code, non reproduit ; remède : fichier temporaire puis renommage).
- Le balayage du tuto n'était pas demandé : non joué. Aucun siège de testeur IA.


## Vérifications de fin
- Sur le dernier code, `0b560a4126` : `:project-model:test` en entier, 2663 tests, 0 rouge, 1 sauté. `P57*`, `P14*`, `P41*`, `P08*`, `P34*`, `CountWordsTest` et les deux anciens tests changés : 268 tests, 1 rouge, celui de P-41 (point laissé 4).
- Tour large des anciens tests des fichiers touchés, avec les six classes `CaptureMatrix`, sur `7003435358` (le même code ; seules trois traductions, es, it et ja, ont changé depuis) : 244 classes, 1969 tests, 1 rouge, le même. 275 sautés : 274 images de `PadLiveScreenshotTest` et `PadLiveSmallPhoneScreenshotTest`, qui ne se dessinent que sur demande, et 1 de `T1809GuideTimelineTest`.
- `scripts/bench/garde-transverse.sh`, sur `0b560a4126` : verte, 48 classes, 757 tests. Un premier passage avait trouvé deux rouges de P-57 (guillemets es et it, espace en ja) : corrigés dans `0b560a4126`.
- `scripts/bench/selftest.sh`, sur `90d02d903c` : vert, 401 verts, 0 rouge, 168 sautés.
- `python3 scripts/ci/shards.py policy` et `selftest` : OK.
- `C18t20LivePriseTest` (instable connu) a été rouge une fois pendant le lot, vert au rejeu et au dernier tour.
- Pré-vol : lancé après la relecture, son résultat est dans le message de fin.

## Relais du paquet 56
La branche a repris les 14 lots déjà entrés au paquet 56 (fusion `cb9a5e82e3d067234e17db8c320affae3e48a18a`, sans conflit ; les deux fichiers de pluriels déclarés dans « fichiers: »). Ce qui est écrit plus haut date d'avant ; joué sur cette fusion :
- appli, classes P57, P41, P08, P14, C18t20 et `CountWordsTest` : 234 tests 1 rouge 0 saute ; le rouge est celui du point laissé 4, que le paquet corrige après l'entrée du lot ;
- `:project-model`, `I18nCatalogTest`, `KoreanRegisterTest` et P08 : 19 tests 0 rouge 0 saute.
