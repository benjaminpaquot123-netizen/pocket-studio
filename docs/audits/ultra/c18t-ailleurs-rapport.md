# C18T-AILLEURS : les défauts notés en passant, vérifiés et rangés

Code testé : `eq/base-c18t` ddcdae6119ab8c917058e1a718a624fdfd34ed0f. Cette base ne contient aucune correction des lots C18T : un défaut né d'une correction n'y existe pas.
Préfixes : RVM = `A/rhythm/RhythmViewModel.kt` ; A/ = `app/src/main/java/com/pocketstudio/app/` ; PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/` ; C/ = `engine/src/main/cpp/core/`.

## Compte

| Verdict | Points |
|---|---|
| Confirmés | 52 (4 graves, 25 gênes, 23 détails), dont deux que les lots finis réparent : 15d (joué) et 02c (lu) |
| Écartés | 5 |
| Doublons d'un défaut déjà placé | 68 |
| Non jouables ici | 53, dont un défaut probable (Y3) |
| **Total** | **178** |

## 1. Confirmés

Chaque test est rouge sur la base, son témoin vert. « Lot » : une fiche à venir qui tient déjà les fichiers, ou « À savoir » dit lequel manque ; N1 et N2 : lots neufs proposés au § 5. Aucun lot n'a été modifié.

### Graves

| N° | Point | Phrase d'acceptation | À réparer | Test rouge ; témoin vert | Lot | À savoir |
|---|---|---|---|---|---|---|
| AIL-01 | R21 | J'importe un fichier MIDI sur ma deuxième piste : la première garde ses notes. | RVM:12893-12920 ; PM/MidiFile.kt:318-358 | C18tAilleursGravesTest#notesImportedOnTheSecondTrackLeaveTheFirstAlone ; controlNotesImportedOnTheFirstTrackLandThere | C18T-91 | Attendu ([60,62],[72]), eu ([72],[48]). Un seul ↶ rend les notes. À garder verts : `ReplaceClipTest#aMidiImportReplacesTheSynthClip`, `MidiFileTest`. |
| AIL-02 | 02a | Je supprime une piste pendant qu'elle enregistre : ma prise n'est pas perdue sans qu'on me le demande. | A/ui/AppRoot.kt:1980-1991 ; A/ui/AppSpaces.kt:909 ; RVM:2063 | C18tAilleursGravesTest#aTrackDeletedWhileItRecordsDoesNotLoseItsTake ; controlATrackAtRestIsDeletedAtOnce | C18T-43 | Même cause que morceau-18 (C18T-02, fini). « Grave » vaut pour la base : `eq/c18t-02` garde déjà la prise avant de supprimer (lu, pas joué), il n'y manque que la question. Le test exige un enregistrement encore en cours : il peut y rester rouge à tort, à adapter. Le test recopie le câblage d'AppRoot : à adapter si la question est posée dans la feuille. Règle : DECISIONS.md:1178-1179. RVM n'est pas à la fiche 43 : poser la question dans AppRoot et AppSpaces. |
| AIL-03 | Y1 | Je copie une cellule dans la partie suivante : je l'entends dans cette partie. | RVM:4448, 5898, 5964-5967 | C18tAilleursNextPartTest#aCellCopiedIntoTheNextPartIsHeardThere ; controlTheNextPartHasTheNoteOfTheFirstTrack | C18T-13 | Attendu 1 note, eu 0. Voisin de live-124 (C18T-13), **mais pas réparé avec lui** : sur `eq/c18t-13`, `restageCell` ne regarde que la grille, pas la partie suivante du morceau (lu, pas joué). À ajouter à ce lot comme défaut à part. |
| AIL-52 | 02c | Une prise attendait depuis la fermeture et sa piste a changé : à l'ouverture, elle est gardée ou on m'en parle. | PM/Takes.kt (`withTake`) ; A/rhythm/ProjectOpening.kt:73-85 | C18tAilleursViewModelTest#aTakeWaitingForATrackThatMovedOnIsNotForgottenInSilence ; controlATakeWaitingForItsTrackIsKept | aucun : C18T-02 | Ajouté après relecture, d'où son numéro. **Réparé par C18T-02 à la lecture** (`withWaitingTake` la met dans « Prises ») : rejouer ce test sur sa tête. L'autre moitié du point (l'avis ne dit pas qu'elle attend dans « Prises ») naît de ce lot : non jouable ici. |

### Gênes

| N° | Point | Phrase d'acceptation | À réparer | Test rouge ; témoin vert | Lot | À savoir |
|---|---|---|---|---|---|---|
| AIL-04 | Y2 | Gamme verrouillée, je joue la même touche hors gamme sur deux canaux MIDI puis je lâche les deux : plus rien ne sonne. | A/midi/MidiViewModel.kt:486, 511-512 | C18tAilleursTwoChannelsTest#aKeyOnTwoChannelsIsLetGoUnderTheScaleLock ; controlAKeyOnTwoChannelsIsLetGo | C18T-40 | La touche 61, ramenée à 60, reste tenue. Noté « grave » à la source, ramené à « gêne » après relecture : cas étroit, et débrancher le clavier ou tout couper rend la note. |
| AIL-05 | 12a | « Lancer » dure un temps, même si je retouche ▶ pendant la lecture. | C/Mixer.cpp:1124, 1163-1173, 1209-1213 ; C/Engine.cpp:1684 | moteur : testThrowOverPlayGivenAgain ; controlThrowLastsABeat | neuf N1 | 2,25 temps au lieu de 0,75 (témoin). |
| AIL-06 | 12c | « Lancer » dure un temps, même si j'arrête et relance d'un coup. | C/Mixer.cpp:1124, 1163-1173, 1209-1213 ; C/Engine.cpp:1684 | moteur : testThrowOverStopAndPlay ; controlThrowLastsABeat | neuf N1 | 2,25 temps au lieu de 0,75 (témoin). |
| AIL-07 | 58b | Un beat au swing marqué, exporté puis réimporté, revient sur ses pas. | PM/MidiFile.kt | C18tAilleursMidiModelTest#aSwungBeatComesBackOnItsOwnSteps ; controlALightlySwungBeatComesBackOnItsOwnSteps | C18T-91 | Swing 0,6 : [0,3,8] devient [0,4,8]. Réparer à l'import : `MidiFileTest#theSwingIsWrittenIntoTheTiming` garde l'export. |
| AIL-08 | 58c | Une ligne acide qui finit par un glissé revient à sa longueur. | PM/MidiFile.kt:147, 397-399 | C18tAilleursMidiModelTest#aSlideOnTheLastStepDoesNotDoubleTheLoop ; controlALineWithoutASlideKeepsItsLength | C18T-91 | 16 pas deviennent 32. |
| AIL-09 | 58d | Une piste qui ne joue qu'à la première mesure du fichier n'est pas répétée à chaque mesure. | PM/MidiFile.kt | C18tAilleursMidiModelTest#aChannelThatPlaysOnlyTheFirstBarDoesNotComeBackEveryBar ; controlTwoChannelsAsLongAsEachOtherHaveTheSameLoop | C18T-91 | Boucle de 16 pas au lieu de 64. |
| AIL-10 | L19 | Les accords changent : l'acide d'une partie que je ne regarde pas les suit depuis sa vraie note de départ. | PM/ChordTrack.kt:166 | C18tAilleursModelTest#theAcidOfAPartNotShownFollowsTheChordsFromItsRealRoot ; controlWithTheRootOfTheStartBothAreTheSame | C18T-70 |  |
| AIL-11 | Y14 | Afficher ou répéter une autre partie n'efface pas les mesures du guide ; changer le beat les refait. | PM/guide/GuideAnalyzer.kt:651 et suivantes | C18tAilleursModelTest#showingALongerPartKeepsTheMeasures, #loopingThePartKeepsTheMeasures, #anotherBeatInASongOfOnePartIsListenedToAgain ; controlShowingAPartOfTheSameLengthKeepsTheMeasures, controlAnotherBeatInASongOfTwoPartsIsListenedToAgain | C18T-55 |  |
| AIL-12 | 11a | Mon beat est dans la brique B et j'importe « Toute la chanson » : ▶ joue mon beat. | PM/Remix.kt:230-238 ; A/remix/SongImportSheet.kt:94 | C18tAilleursModelTest#aSongImportedOverABeatInBrickBPlaysThatBeat ; controlASongImportedOverABeatInBrickAPlaysThatBeat | C18T-28 | **À TRANCHER** : décision contraire DECISIONS.md:979 ; test ancien contraire `RemixInProjectTest#aSongInAnEmptySongGetsAPartAsLongAsItOnBriqueA`. `SongImportSheet.kt` n'est à aucun lot à venir. |
| AIL-13 | 11b | Je duplique une brique où j'ai enregistré ma voix : la copie a la voix. | PM/Scenes.kt:395-414 ; RVM:3830-3846 | C18tAilleursModelTest#aBrickDuplicatedKeepsTheVoiceRecordedInIt ; controlABrickDuplicatedKeepsItsBeat | C18T-41 |  |
| AIL-14 | 15d | Dans le défi, j'oublie le premier coup : lui seul est à revoir. | PM/PadChallenge.kt:96-125 | C18tAilleursModelTest#theFirstHitForgottenIsTheOnlyOneToReview ; controlTheThirdHitForgottenIsTheOnlyOneToReview | aucun : réparé (C18T-15) | Rouge sur la base, **vert avec le `PadChallenge.kt` de la tête de `eq/c18t-15`** : réparé par C18T-15, rien à redistribuer. |
| AIL-15 | R22 | Une longue voix changée en notes les garde toutes, ou l'appli me dit ce qu'elle coupe. | PM/Transcription.kt:28-29 ; RVM:8248 | C18tAilleursModelTest#aLongVoiceTurnedIntoNotesKeepsThemAll ; controlAShortVoiceTurnedIntoNotesKeepsThemAll | C18T-88 | 40 notes deviennent 16. La limite est voulue (DECISIONS.md:516), pas le silence : le test juge la coupe ; si le lot choisit l'avis, il écrit le test de l'avis. |
| AIL-16 | Y18 | Je renomme mon morceau : une nouvelle mélodie garde son style. | A/ui/AppRoot.kt:901, 6018 ; RVM:1157, 1233, 7293 | C18tAilleursViewModelTest#aRenamedSongKeepsItsStyleForANewMelody ; controlTheSameSongGetsTheSameMelody | C18T-54 |  |
| AIL-17 | L6 | Je garde dans ma bibliothèque un pad live joué à l'envers : le son gardé est celui que j'entends. | RVM:3161-3187 | C18tAilleursViewModelTest#aLivePadPlayedBackwardsIsKeptAsHeard ; controlALivePadPlayedStraightIsKeptAsHeard | C18T-85 |  |
| AIL-18 | R12 | J'importe un son pour une piste et je passe à une autre pendant la lecture du fichier : il va sur la première. | RVM:3034-3037, 3190-3202 | C18tAilleursViewModelTest#anImportedSoundGoesOnTheTrackItWasAskedFor ; controlAnImportedSoundGoesOnItsTrack | C18T-82 | À joindre à rythme-65 (C18T-82). |
| AIL-19 | L17 | Je coupe puis remets « Suivre l'horloge » : le morceau reprend le tempo de l'horloge. | A/midi/MidiViewModel.kt:149, 332-335, 547-556 | C18tAilleursClockTest#theClockFollowedAgainGivesTheSongItsTempoAgain ; controlTheClockGivesTheSongItsTempo | C18T-40 |  |
| AIL-20 | L12 | Un bout posé sur la page B des pads se met à jour, et l'écran l'appelle « Pad B2 ». | A/remix/StemBoardRouter.kt:364 ; A/remix/WorkshopScreen.kt:283 ; A/remix/CutScreen.kt:798-839 | C18tAilleursRouterTest#aPieceIsUpdatedOnAPadOfPageB ; C18tAilleursPieceUseTest#aPadOfPageBIsCalledByTheNameItsScreenGives ; controlAPieceIsUpdatedOnAPadOfPageA ; controlAPadOfPageAIsNamed | C18T-42 | Deux moitiés : mise à jour (42 tient le routeur et l'atelier) ; le nom dans CutScreen.kt va à C18T-33. |
| AIL-21 | L16 | La barre d'espace lance les boucles comme le bouton ▶. | A/ui/AppRoot.kt:1905-1909 ; A/padlive/PadLiveController.kt:132-142 | C18tAilleursSpaceTest#theSpaceBarStartsTheLoopsLikeThePlayButton ; controlThePlayButtonStartsTheLoops | C18T-56 | Le témoin appelle `padLive.play()`, l'action du bouton, sans toucher l'écran. |
| AIL-22 | 09g | Je déplace un trait puis je le remets : aucune case ne se coche toute seule. | A/remix/CutModel.kt:320-326, 542-566 | C18tAilleursCutTest#aLineMovedAndBroughtBackTicksNothingNew ; controlALineMovedALittleAndBroughtBackTicksNothingNew | C18T-39 |  |
| AIL-23 | 06a | Voix et Effets ne montrent pas le même dossier « Fête ». | A/library/SoundShelfBrowser.kt:140, 173-176 ; A/ui/AppRoot.kt:6015-6031 | C18tAilleursLibraryTest#voicesAndEffectsDoNotShowTheSamePartyFolder ; controlThePartyFolderIsThere | C18T-54 | **À TRANCHER** : tests anciens contraires `ShelfBrowserTest#fortyChipsBecomeAFewFoldersByMeaning` et `SonsLotOneTest:46`. L'autre moitié (« Ma bibliothèque » cache les autres familles) n'a pas été jouée. |
| AIL-24 | Y5 | Je supprime un instrument à moi : l'appli ne promet pas que mes morceaux le gardent. | A/library/LibraryScreen.kt:554 | C18tAilleursLibraryTest#deletingAnInstrumentDoesNotPromiseThatProjectsKeepIt ; controlDeletingADrumPackSaysProjectsKeepTheirSounds | C18T-24 |  |
| AIL-25 | R2 | Une piste déjà en 32 bouts : « Couper » est gris, ou me dit pourquoi il ne coupe plus. | A/session/TimelineScreen.kt:1953-1959 ; PM/StemEdits.kt:44 | C18tAilleursTimelineTest#aStemInAsManyPiecesAsItCanHoldSaysItCanNoLongerBeCut ; controlAStemWithRoomIsCut | C18T-49 | La limite de 32 est voulue (DECISIONS.md:981), pas le silence. |
| AIL-26 | 17c | Je fais défiler la page d'une piste en partant d'un bouton de coupure : il ne reste pas allumé. | A/live/LiveFx.kt:115, 140, 383-385, 555-580, 720-733 | C18tAilleursLiveFxTest#scrollingATracksPageFromAKillDoesNotLeaveItOn ; controlATouchOnAKillLeavesItOn | C18T-47 |  |
| AIL-27 | 10a | En texte à 130 % ou 200 %, les touches ne bougent pas quand la prise démarre. | A/record/RecordBar.kt:107-119, 298-310 ; A/synth/SynthScreen.kt:476-512 | C18tAilleursRecordKeysTest#theKeysStayWhenTheTakeStartsInBigText, #theKeysStayWhenTheTakeStartsInHugeText ; controlTheKeysStayWhenTheTakeStarts | C18T-35 | +110 dp à 130 %, +520 dp à 200 %. `SynthScreen.kt` est à C18T-48, 75, 76, 77 : à ajouter à la fiche 35 ou à empiler. |
| AIL-28 | 10b | En texte à 130 %, sur un petit téléphone, je vois les touches au-dessus des onglets sans défiler. | A/record/RecordBar.kt:107-119, 298-310 ; A/synth/SynthScreen.kt:476-512 | C18tAilleursRecordKeysTest#theKeysAreSeenAboveTheTabsInBigText ; controlTheKeysAreSeenAboveTheTabs, controlMyFirstNoteMovesNoKey | C18T-35 | **Reformulé** : le point disait « la première note bouge les touches », c'est faux (`#myFirstNoteMovesNoKeyInBigText` vert). 41,5 dp vus sur 195. C'est la raison du rouge hérité `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`. |

### Détails

| N° | Point | Phrase d'acceptation | À réparer | Test rouge ; témoin vert | Lot | À savoir |
|---|---|---|---|---|---|---|
| AIL-29 | 12b | Je retouche le frein pendant que la bande repart : pas de claquement. | C/LiveEffects.cpp:313-321, 487-505, 615-626 | moteur : testBrakeTouchedAgainDoesNotClick ; controlRestartAloneIsSmooth | neuf N1 | Saut 0,96 contre 0,016 (×60,9 ; témoin ×1,2). |
| AIL-30 | 58a | Un roulement réimporté ne pose pas un coup de trop au pas suivant. | PM/MidiFile.kt | C18tAilleursMidiModelTest#aRollInOneStepDoesNotAddAHitOnTheNextStep ; controlAPlainHitComesBackAlone | C18T-91 |  |
| AIL-31 | 58e | Des notes de batterie sans pad ne rallongent pas la boucle et n'effacent pas mon beat. | PM/MidiFile.kt | C18tAilleursMidiModelTest#aDrumNoteWithoutAPadDoesNotLengthenTheLoop, #aFileWhoseDrumNotesHaveNoPadLeavesTheBeatThere ; controlADrumNoteWithAPadLengthensTheLoop, controlAFileWithAKickReplacesTheBeat | C18T-91 | La seconde moitié efface un beat : gravité à revoir par le chef. |
| AIL-32 | 58f | Une première note jouée un rien avant la mesure ne laisse pas une mesure vide devant. | PM/MidiFile.kt | C18tAilleursMidiModelTest#aFirstNoteJustBeforeABarDoesNotLeaveAnEmptyBarFirst ; controlAFirstNoteOnTheBarStartsTheLoop | C18T-91 |  |
| AIL-33 | D3 | Deux copies « avant la séance » ont deux noms. | PM/ProjectCatalog.kt:80, 464 ; A/projects/ProjectsViewModel.kt:402-404 | C18tAilleursModelTest#twoCopiesFromBeforeTheSessionHaveTwoNames ; controlOneCopyFromBeforeTheSessionHasItsOwnName | C18T-24 |  |
| AIL-34 | Y13 | Une montée coupée par une boucle plus courte est décrite comme je l'entends. | PM/WhatActs.kt:115-128 | C18tAilleursModelTest#aRiseCutByAShorterLoopEndsWhereItIsHeard, #aCurveWhosePointsAreAllPastTheLoopIsNotMoving ; controlTheWholeRiseIsHeardOverTwoBars | neuf N2 |  |
| AIL-35 | Y15 | Le nom d'un bout s'affiche sans celui de sa chanson, même pour le deuxième ou un titre long. | PM/MySounds.kt:39 | C18tAilleursModelTest#theSecondPieceIsShownWithoutItsSongToo, #aPieceOfASongWithALongNameIsShownWithoutIt ; controlTheFirstPieceIsShownWithoutItsSong | C18T-24 |  |
| AIL-36 | 60a | Un basson n'est pas traité comme une basse. | PM/FxPresets.kt:176-187 | C18tAilleursModelTest#aBassoonIsNotTreatedAsABass ; controlABassIsABass | neuf N2 |  |
| AIL-37 | 02g | À l'ouverture, la prise la plus ancienne poussée dehors est nommée. | A/rhythm/ProjectOpening.kt:75-95 | C18tAilleursViewModelTest#theOldestTakePushedOutOnOpeningIsNamed ; controlATakeThatFitsIsSaidOnOpening | C18T-34 | `eq/c18t-20`, déjà ouverte, tient aussi ce fichier. |
| AIL-38 | L10 | ↷ ferme le message de l'atelier, comme ↶. | RVM:11355-11370 (↶ le fait, 11349-11350) | C18tAilleursViewModelTest#redoClosesTheWorkshopsMessageLikeUndo ; controlUndoClosesTheWorkshopsMessage | C18T-57 | Voisin de V1-237 (C18T-57). ↷ ne remet pas non plus `_remixCut` à zéro : lu, pas joué. |
| AIL-39 | L13 | En 3/4, une boucle de trois temps se dit « 1 mesure ». | A/session/LivePadsFullScreen.kt:710, 717-720 | C18tAilleursLoopLengthTest#threeBeatsAreABarInAWaltz ; controlFourBeatsAreABarInFourFour | C18T-57 |  |
| AIL-40 | D6 | Chaque couleur de piste a un nom lu à voix haute. | A/synth/TrackBar.kt:319-331 | C18tAilleursTrackColourTest#everyColourHasAName ; controlTheColoursAreShown | C18T-54 | 8 couleurs sans nom. |
| AIL-41 | 09c | Après ↶, le menu de coupe dit le mode des bouts montrés. | A/remix/CutModel.kt:585-603 ; A/remix/CutScreen.kt:310, 684 | C18tAilleursCutTest#undoGivesTheMenuTheModeOfThePiecesShown ; controlTheMenuSaysTheModeJustAsked | C18T-39 |  |
| AIL-42 | 11c | Sans place pour les parties, la feuille d'import le dit avant. | PM/SongSections.kt:103-110 ; RVM:6885 ; A/remix/SongImportSheet.kt:107-131, 165-187 | C18tAilleursBricksFullTest#withoutRoomForThePartsTheSheetSaysSo ; controlWithRoomThePartsAreAnnouncedAndMade | neuf N2 | Le test ne voit que la liste des parties : le lot ajoute la vérification du texte dit à l'écran. |
| AIL-43 | 14e | J'efface le nom que je tapais : le nom du bout revient. | A/remix/WorkshopPieceSheet.kt:259 | C18tAilleursPieceNameTest#aNameTypedThenDeletedComesBackWithThePiece ; controlANameTypedThenDuplicatedIsKept | neuf N2 |  |
| AIL-44 | 03c | Deux bouts que j'ai nommés se distinguent dans la grille. | A/live/LiveRemixCells.kt:218-222 | C18tAilleursGridLabelTest#twoPiecesWithTheirOwnNamesAreToldApart ; controlNumberedPiecesAreToldApart | C18T-28 | À garder vert : `LiveRemixCellTest#eachPieceSentToTheRemixColumnGetsItsOwnNameAndGridLabel`. |
| AIL-45 | 10d | L'accordeur dit la bonne octave d'une note grave à l'harmonique fort. | A/analysis/Spectrum.kt:99-106 | C18tAilleursTunerTest#aLowNoteWithALoudOctaveIsStillThatNote ; controlALowNoteWithASoftOctaveIsThatNote | neuf N2 | Attendu 45, eu 57. Signal synthétique, octave cinq fois plus forte que la note. |
| AIL-46 | 06b | En néerlandais, garder les réglages d'un son ne se dit pas « enregistrer au micro ». | `project-model/src/main/resources/i18n/nl/mixer.json:58` ; A/library/LibraryScreen.kt:404 | C18tAilleursLibraryTest#inDutchASoundsChangesAreNotRecorded ; controlInFrenchTheButtonSaysKeep | neuf N2 | Le catalogue `nl/mixer.json` n'est à aucun lot à venir. |
| AIL-47 | Y16 | De deux sons du même nom, c'est celui que j'ai posé qui est coché. | A/library/LibraryScreen.kt:174-186 ; A/ui/AppRoot.kt:6034-6040 | C18tAilleursLibraryTest#ofTwoSoundsWithOneNameTheOnePlacedIsMarked ; controlTheSoundPlacedIsMarked | C18T-56 |  |
| AIL-48 | 16b | Une note d'arpège à 59 % ne s'affiche pas « 58 % ». | A/synth/PlayPanel.kt:103, 105 | C18tAilleursArpLengthTest#fiftyNinePercentIsNotCalledFiftyEight ; controlHalfIsCalledFifty | C18T-75 | Seuls 53 et 59 % sont mal arrondis. |
| AIL-49 | Y10 | Dans la frise, « Ouvrir dans… » nomme la batterie comme son onglet. | A/session/TimelineScreen.kt:552-558 ; A/ui/AppSpaces.kt:156 ; A/ui/AppRoot.kt:4780 | C18tAilleursTimelineTest#theDrumsAreOpenedByTheNameOfTheirChip ; controlTheAcidIsOpenedByTheNameOfItsChip | C18T-49 | Règle : docs/decisions/rep-planche.md. AppSpaces.kt n'est pas à la fiche 49 : le nom se corrige dans TimelineScreen.kt ou AppRoot.kt. |
| AIL-50 | 17b | En allemand, le titre des effets se lit en entier. | A/live/LiveScreen.kt:1935 ; A/live/LiveFx.kt:106 | C18tAilleursLiveFxTest#theEffectsTitleIsWholeInGerman ; controlTheEffectsTitleIsWholeInFrench | C18T-51 | 127,5 px voulus, 114 donnés (360×890). |
| AIL-51 | 16d | Un pad coupé est dit coupé dans le mélange simple. | A/mixer/SimpleMix.kt:436-472 | C18tAilleursMutedPadTest#aPadCutIsSaidToBeCut ; controlAPadTurnedDownIsSaidToBe | neuf N2 |  |

Test ancien contraire : aucun trouvé, sauf AIL-12 et AIL-23. La recherche a porté sur les fichiers et les textes en cause, pas sur toute la suite de tests.

## 2. Écartés, test vert en preuve

| Point | Ce qui était dit | Preuve |
|---|---|---|
| 15a | Le défi cache les pads en gros texte | `C18tAilleursChallengeRoomTest`, 4 verts (138,7 dp vus à 200 %) |
| D4 | « Annuler » ne rouvre pas le morceau supprimé | `RepBarresProjectsTest#theOpenSongDeletedSaysWhichOneOpensAndCancelOpensItAgain`, rejoué vert. Le cas « mon seul morceau » n'a pas été rejoué ; le nom du bouton est V1-155 (C18T-34) |
| Y4 | La feuille vidéo se ferme pendant la fabrication | `C18tAilleursVideoSheetTest#theVideoSheetStaysWhileTheVideoIsMade` vert ; témoin `controlTheVideoSheetClosesWhenNothingRuns` vert |
| Y11 | La bibliothèque promet des packs absents | `RepT17SonsScreenTest`, 13 tests rejoués verts |
| 03b | En 3/4, un passage d'une mesure tourne sur quatre temps | `C18tAilleursModelTest#aPassageOfOneBarLoopsOverThreeBeatsInAWaltz` vert ; témoin à quatre temps vert. **Faux sur la base, mais semble vrai avec le lot 03** (`loopSteps` compte quatre temps si `beats` = 0) : lu, à vérifier par C18T-03 |

La moitié « la première note bouge les touches » de 10b est écartée aussi ; le point reste confirmé sous une autre phrase (AIL-28).

## 3. Doublons d'un défaut déjà placé

Rapprochés à la lecture (même cause, même geste), pas rejoués ; les 68 numéros existent tous dans les fiches. « Ouvert » : le lot est fini mais a laissé ce défaut (bloqué, partiel ou non pris) ; « reste » : une part plus petite n'est pas réparée.

| Point | Doublon de | Encore à faire | Où et pourquoi |
|---|---|---|---|
| R1 | C18-rythme-22 (C18T-74) |  | l'avis (AudioTracksScreen ~597) et « Refaire » (PunchRow, recordPunch) passent tous par tempoDiffers, PM/AudioTracks.kt:218, qui ignore fit. |
| R4 | C18-morceau-19 (C18T-55) |  | anciennes bornes gardées par rememberSaveable(clip.file) dans PunchRow. La perte du chant vient de AudioEdits.kt:101-102 (coerceAtLeast(0)) = C18-moteur-32 (C18T-02, grave). Les deux causes sont placées ; le geste entier (déplacer puis refaire) est à rejouer après les deux lots. |
| R5 | C18-rythme-186 (C18T-88) et C18-rythme-18 (C18T-58) |  | longueurs arrondies en 4/4 dans Transcription.kt:28 et MidiFile.kt:329. |
| R6 | C18-rythme-38 (C18T-88) |  | suite d'accords en 3/4, PM/Notes.kt. |
| R7 | C18-rythme-175 (C18T-88) |  | « 1 mesure » de la 303, RVM:10453-10465. |
| R8 | C18-rythme-119 (C18T-59) |  | PM/ChordTrack.kt:225. |
| R9 | C18-rythme-18 (C18T-58) |  | PM/MidiFile.kt:324-344. |
| R10 | C18-rythme-179 (C18T-75) |  | PM/Acid.kt:153-163. |
| R11 | C18-rythme-379 (C18T-74) |  | « Garder la sélection » d'une boucle qui suit le tempo. |
| R13 | C18-notes-16 (C18T-35) |  | midiControl RVM:2978-2983 rend true pour CC 1 et CC 64 avant de lire midiMap (la pédale est dans la même branche de code). |
| R14 | C18-rythme-66 (C18T-88) |  | RVM:3118. |
| R15 | C18-rythme-1 (C18T-88) |  | RVM:8718-8722, 8759-8765. |
| R16 | V1-074 (C18T-43) |  | même carte d'avis posée sur « Découper » (AppRoot.kt:4635, NoticePlace) ; seul le texte de l'avis change (RVM:6894) : l'ajouter au test du lot. |
| R17 | C18-rythme-164 (C18T-70) |  | splitSongPart, PM/SongTimeline.kt:185-199, n'écrit pas `from`. |
| R18 | C18-rythme-165 (C18T-74) |  | PM/AudioTracks.kt:343-367. |
| R19 | C18-rythme-22 (C18T-74) |  | PM/AudioTracks.kt:197, 204. |
| R20 | C18-live-73 (C18T-21) |  | pushTempo ne lit que live.clips, pas live.all. |
| R23 | C18-rythme-44 (C18T-91) |  | importAudio appelle putClip sans `keep` (RVM:2311, 2241-2246). |
| R24 | C18-rythme-284 (C18T-81) |  | RVM:6027 et 6147 s'écrasent dans _notice. |
| R25 | C18-moteur-22 (C18T-19) |  | StemPlayer.cpp:394-402, 459-465, smooth_ pas recalé au départ. |
| R26 | C18-parcours-08 (C18T-24) |  | noms des morceaux ajoutés par l'appli. |
| L1 | C18-rythme-277 (C18T-91) |  | même défaut ; voir aussi C18-remix-96 (C18T-52) |
| L2 | C18-rythme-140 (C18T-78) |  | même cause, même geste |
| L3 | C18-moteur-35 (C18T-32) et C18-remix-181 (C18T-33) |  | les deux moitiés du point sont prises |
| L4 | C18-rythme-143 (C18T-71) |  | même cause, même geste |
| L5 | C18-rythme-175 (C18T-88) |  | même cause, même geste |
| L8 | C18-rythme-17 (C18T-58) |  | même cause, même geste |
| L9 | C18-rythme-222 (C18T-72) |  | même cause, même geste |
| L11 | C18-remix-11 (C18T-03) |  | même cause, même geste |
| L14 | C18-morceau-28 (C18T-57) |  | même cause, même geste |
| L15 | C18-notes-01 et C18-live-26 (C18T-04) |  | même cause, même geste |
| L18 | C18-notes-18 (C18T-40) |  | même cause, même geste |
| Y6 | C18-live-76 (C18T-05) |  | même cause, même geste |
| Y7 | C18-morceau-36 (C18T-16) |  | même cause, même geste |
| Y8 | C18-fichiers-15 (C18T-06) |  | même cause, même geste |
| Y9 | C18-notes-02 et 03 (C18T-18) |  | même cause, même geste |
| Y12 | C18-remix-125 (C18T-28) |  | sa phrase couvre « l'écran ne dit pas qu'elle est calée » (RemixScreen.kt:1313). À ajouter à ce lot : test cherche-rythme T/rhythm/Cherche18RythmeEchecTest.kt#aSongTooFarFromTheTempoIsNotSaidToFollowIt ; restent hors du lot 28 SongImportSheet.kt:76, 170 (C18T-11) et AppRoot:~1762 |
| Y17 | C18-rythme-300 et 299 (C18T-66) |  | même cause, même geste |
| 01a | C18-langues-24 (C18T-01, point 1) | **ouvert** | ar/tools.json:90, ja/ko/pt-BR padlive.json:71, ja/zh-CN remixbout.json:14, hi/masterpro.json:43, hi/restes.json:66. Reste laissé par le lot : ENCORE OUVERT. L'exemple coréen « Stop » n'a pas été retrouvé. |
| 01b | V1-175 (C18T-01, point 7) | **ouvert** | StyleRecipes.kt:777 et scripts/packs/recipes/techno_hard.json:374 « le plus rapide de tous ». Bloqué par le lot : ENCORE OUVERT. |
| 01c | V1-137 (C18T-01, point 3) | **ouvert** | pl « Annuler » = « Anuluj » (mixer.json:18, rhythm.json:27, home.json:21, tools.json:15) alors que audit1z56.json:17 dit « Cofnij » ; sert aussi de ↶ (WorkshopDock.kt:277, WorkshopScreen.kt:503, ProjectsScreen.kt:243, LiveScreen.kt:961 et 978…). ENCORE OUVERT. |
| 01d | V1-265 (C18T-01, point 6, fait en partie) | **ouvert** | GuideTracks.kt:130 « Crash » (DefaultNames.kt:63) contre « Cymbale » (:73) ; jungle.json:147. Reste ENCORE OUVERT. La part « Cymbale enregistrée » (Scenes.kt:54) n'a pas de symptôme sur la base. |
| 03a | C18-remix-35 (C18T-03, point 13) | **ouvert** | StemBoardRouter.kt:403 colorOf. Bloqué par le lot : ENCORE OUVERT. |
| 03d | C18-remix-208 (C18T-03, point 4) | reste | RVM vers :6929 remixPastEnd, Remix.kt:128-133, StemEdits.kt:84 heardEnd : même cause. La branche « sans chanson montée » reste ouverte après le lot. |
| 03f | C18-remix-204 (C18T-03, point 2, grave) |  | engine/src/main/cpp/android/JniBridge.cpp:292-303 coupe à 60 s sur la base ; le plafond de 10 min vient du lot. |
| 03g | C18-remix-11 (C18T-03, point 5) | reste | StemBoardRouter.kt:363-374 ; `holds()` est du code du lot. Reste ouvert pour les fichiers inconnus. |
| 04b | V1-176 (C18T-04, point 7) | reste | SynthScreen.kt:403-412 ; reste du couché. |
| 05a | C18-live-95 (C18T-20, point 6, grave) |  | LiveCells.kt:69-75 ; RVM:5938 et 5941. |
| 05b | C18-live-75 (C18T-05, point 1) | reste | PlayedTake.kt placeOnPad oublie la prise avant une écriture non protégée ; « une autre prise armée entre-temps » est le cas rare laissé par le lot. |
| 07a | C18-parcours-12 (C18T-07, point 10) | **ouvert** | AppRoot.kt:2063-2067, missions : launch.choose() sans comeBack. Test contraire : LaunchFlowTest#myFirstSongAsksTheModeFirst. ENCORE OUVERT. |
| 07c | C18-parcours-07 (C18T-07, point 5) |  | pour les deux « Live » ; le choix par le nom est né du lot (la base lit `it.padLive`, AppRoot.kt:1892). |
| 08c | C18-tuto-07 (C18T-08, point 6) |  | GuideViewModel.kt:267 envoie PLAY à chaque toucher ; laissé exprès par le lot pour pouvoir réécouter. |
| 09a | V1-158 (C18T-09, point 13, non pris) | **ouvert** | CutWave.kt:264-269. Tests contraires : CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads, CutZoomGestureTest#placingThePlayHeadChoosesThePieceAndNeverUnticksIt ; DECISIONS.md:1300 pour, :1276 contre. ENCORE OUVERT. |
| 09d | C18-remix-01 (C18T-09, point 2 ; voisin C18-remix-02) | reste | SongCuts.kt:306 s'arrête à MAX_PIECES (64) et replaceIn (:271) enlève tous les anciens bouts. Reste après le lot : les bouts au-delà de l'arrêt sont remplacés (↶ les rend). |
| 09h | C18-remix-07 (C18T-09, point 6) | reste | un seul historique pour toutes les pistes (CutModel.kt:222, 585) ; chemin rare laissé par le lot. |
| 14a | C18-remix-179 (C18T-39) |  | aussi V1-035 (C18T-14) ; CutModel.kt:69-85, 378-385 : `touched` vaut pour toute la chanson |
| 16a | V1-246 (C18T-16) | reste | reste non réparé à AudioTracksScreen.kt:310, RVM:11778, 12528, TimelineScreen.kt:697 |
| 16c | V1-215 (C18T-16) | reste | même double toucher caché, autre écran : reste possible à RhythmScreen.kt:1899-1908 (`PanRow`) |
| 16f | C18-morceau-24 (C18T-47) |  | même geste, même cause |
| 17a | C18-live-111 (C18T-17) | reste | « sur tous les pavés » ; reste non pris : `XyPad` de QuickFx.kt ~306-330 (fichier du lot 60) |
| 18a | C18-rythme-157 (C18T-61) |  | même mécanisme, NoteEdits.kt:88-99, 111-129 ; cas de la note plus longue ou plus forte à ajouter |
| 18d | C18-notes-08 (C18T-48) |  | changer de piste, état sans clé : PianoRoll.kt:457-466, 693 ; clé par id de piste, pas par nom |
| 60b | C18-rythme-376 (C18T-60) |  | rôle du pad par son seul numéro, GuideTracks.kt:128-129 |
| 61c | C18-rythme-158 (C18T-61) |  | PM/History.kt:38-62, étapes de clés alternées |
| 61d | C18-rythme-208 (C18T-61) | reste | NoteEdits.kt:78-85 ; reste : sélection d'une partie d'accord |
| 62a | C18-rythme-344 (C18T-62) | reste | KnobPages.kt:110-113, cité par le défaut, reste non réparé |
| 62b | C18-rythme-126 (C18T-84) |  | RVM:10810-10816 |
| 62c | C18-rythme-446 (C18T-62) | reste | ProjectJson.kt:31-36, reste non réparé |

Y12 : ajouter à la fiche C18T-28 le test `Cherche18RythmeEchecTest#aSongTooFarFromTheTempoIsNotSaidToFollowIt` ; il touche aussi A/remix/SongImportSheet.kt:76, 170 et A/ui/AppRoot.kt vers 1762, hors de cette fiche.

## 4. Non jouables ici

« Né du lot NN » : le code en cause n'existe que sur `eq/c18t-NN`. À rejouer une fois ces lots entrés : rien ne dit que ces points sont faux.

| Point | Raison |
|---|---|
| R3 | choix écrit : StemEdits.kt:59 « Moved on top: the piece moved is the one heard where it lands » ; non destructif (DECISIONS.md:981), le bout caché est gardé et revient en redéplaçant ou par ↶. |
| D1 | banc : app/src/test/…/audit/LayoutScan.kt:380 (et ~398, ~431) met le texte de l'écran dans la chaîne avant `.format` : un « % » le fait planter. Pas un défaut de l'appli ; à réparer dans un lot banc. |
| D2 | banc : LanguagesScanTest.kt:68, écrans Pro à gros texte joués sur tablette par choix commenté ; trou de couverture, pas un symptôme. |
| D5 | code mort sans symptôme : START_REMIX_NEW n'est que lu (AppRoot.kt:2146) et défini (5930), jamais posé dans modeAsk. |
| L7 | code confirmé (RVM:1000-1010 `toggleLive(pad, velocity)` ne lit ni maintien ni groupe), mais choix écrit : docs/lots/B.md:47 « seul Pad Live a des pages et des modes […] les autres écrans gardent le leur » |
| 01e | clés orphelines, rien à l'écran (make_guides.py:1221-1223, 1257-1258). |
| 02b | né du lot 02 (`startedEarlier`, longueur arrondie au-dessus) ; le défaut de base est C18-moteur-32 (C18T-02). |
| 02d | né du lot 02. |
| 02e | fenêtre de quelques dizaines de ms (RVM:2526-2533 contre 2554 et 4354), non prouvée par son auteur. |
| 02f | né du lot 02 (withKeptTake) ; sur la base withTake rend le projet inchangé si le fichier remplacé ne correspond plus, donc pas de double. |
| 03e | manque de mémoire lu, jamais reproduit par son auteur, rendu plus atteignable par le nouveau plafond du lot 03. L'étirement (RVM vers 6557-6700) n'a pas été relu en détail. |
| 04a | ChordPads.kt:91 : fragilité sans symptôme. |
| 05c | né du lot 05. |
| 05d | clé orpheline, rien à l'écran. |
| 06c | clé orpheline, rien à l'écran. |
| 06d | né de la réparation de C18-fichiers-19 ; sur la base MySoundLibrary ne dit rien du tout. |
| 07b | l'attente (`padLiveSong`, `refused()`) est née du lot 07 ; la base ouvre directement (AppRoot.kt:2057). |
| 07d | né du lot 07 (retour à l'accueil). |
| 07e | né du lot 07 ; la base met showPadLive = true aussitôt. |
| 07f | né du lot 07 ; la base appelle firstLaunchSeen() avant de créer. |
| 07g | `savedWithTake` est né du lot 07 ; défaut de base : C18-remix-199 (C18T-07, point 7). |
| 08a | né du lot 08 (WaysOut, CARD_MIN), absent du GuidePanel de base. |
| 08b | né du lot 08 (filtre `chords`) ; défaut de base : V1-068. |
| 08d | né du lot 08 (V1-067 : batterie audio reconnue à son nom) ; `beat()` de base ne compte que les pads. |
| 09b | né du lot 09 (menu remis après un refus) ; autoCut de base (CutScreen.kt:242-262) ne touche pas au mode. |
| 09e | né du lot 09. |
| 09f | message né du lot 09 ; la base ne dit rien (C18-remix-03 et 04). |
| 10c | né de la correction du lot 10, absent de la base |
| 11d | `PassageBars.stepped` est né du lot 11 |
| 12d | crête née de la correction du lot 12 |
| 14b | né du lot 14 |
| 14c | phrase née de la correction de C18-remix-80 (C18T-14) ; sur la base StemStore.kt:163-181 (`prune`) garde les récents, ceux en usage et `songsWithPieces()` |
| 14d | l'avertissement « pas gardés » naît du lot (C18-remix-25) |
| 14f | « Aucun pad n'est libre » absent de WorkshopDock.kt sur la base, né du lot |
| 15b | code mort seulement après le lot ; sur la base `livePageColors` sert à Challenge.kt:106 |
| 15c | goût de couleur : jaunes voisins FFD54F (SoundLooks.kt:51) et FDD835 (CutWave.kt:80), réels, mais aucun seuil écrit à tester |
| 15e | captures périmées, banc |
| 16e | verdict selon le fichier, né du lot 16 (V1-146) |
| 16g | ligne orange « master plein » née du lot ; base : MasterPro.kt:425-436, résumé des réglages seulement |
| 18b | né du lot 18 |
| 18c | né du lot 18 |
| 58g | 808 du lot 58, absente de la base |
| 58h | 808 du lot 58, absente de la base |
| 59a | né du lot 59 ; base : `withChordsOf` (PM/ChordTrack.kt:159-186) ne touche jamais la batterie |
| 59b | rattachement 329/412 du lot 59 |
| 59c | 303 cochée en retard, née du lot (329) |
| 59d | choix du lot, docs/decisions/c18t-59.md (348) |
| 60c | reconnaissance par nom née du lot 60 ; la base classe par numéro |
| 60d | née du lot 60 (390) |
| 61a | né du lot 61 |
| 61b | né du lot ; base : PM/SimpleMelody.kt:51-65 (`spread`) ne retire pas le renvoi ; le reste de `removeTake` (RVM:10051-10100) est déjà cité dans C18-rythme-82 (C18T-61) |
| 62d | né du lot 62 |
| Y3 | vu à la lecture, **défaut probable (gêne)** : en 3/4 la découpe compte quatre temps par mesure. A/remix/CutScreen.kt:654, 848 ; A/remix/CutModel.kt:252, 388, 646 ; SongCuts.kt:139 (`beatsPerBar: Int = 4`, jamais passé). Le test demanderait de changer la signature. À donner à C18T-39 (CutModel, CutScreen), en lui ajoutant SongCuts.kt, sinon tenu par C18T-67. |

## 5. Où ranger les confirmés

| Lot | Confirmés |
|---|---|
| C18T-13 | AIL-03 |
| C18T-24 | AIL-24, AIL-33, AIL-35 |
| C18T-28 | AIL-12, AIL-44 |
| C18T-34 | AIL-37 |
| C18T-35 | AIL-27, AIL-28 |
| C18T-39 | AIL-22, AIL-41 |
| C18T-40 | AIL-04, AIL-19 |
| C18T-41 | AIL-13 |
| C18T-42 | AIL-20 |
| C18T-43 | AIL-02 |
| C18T-47 | AIL-26 |
| C18T-49 | AIL-25, AIL-49 |
| C18T-51 | AIL-50 |
| C18T-54 | AIL-16, AIL-23, AIL-40 |
| C18T-55 | AIL-11 |
| C18T-56 | AIL-21, AIL-47 |
| C18T-57 | AIL-38, AIL-39 |
| C18T-70 | AIL-10 |
| C18T-75 | AIL-48 |
| C18T-82 | AIL-18 |
| C18T-85 | AIL-17 |
| C18T-88 | AIL-15 |
| C18T-91 | AIL-01, AIL-07, AIL-08, AIL-09, AIL-30, AIL-31, AIL-32 |

Lots neufs, pour les fichiers qu'aucune fiche à venir ne tient :
- **N1, moteur, effets du Live** : AIL-05, AIL-06, AIL-29. Fichiers : C/Mixer.cpp, C/LiveEffects.cpp, un test neuf. Trois défauts seulement, sous les 6 voulus : rien d'autre ne tient ces fichiers. C/Engine.cpp est à C18T-19 (ouvert), 28, 37 et 86 : réparer dans Mixer.cpp, sinon empiler.
- Partir des têtes finies : les lots 10, 11, 12, 14, 16, 19 et 92 ont changé certains fichiers de N1 et N2.
- **N2, petits fichiers libres** : AIL-34, AIL-36, AIL-42, AIL-43, AIL-45, AIL-46, AIL-51. Fichiers : PM/WhatActs.kt, PM/FxPresets.kt, A/remix/SongImportSheet.kt, A/remix/WorkshopPieceSheet.kt, A/analysis/Spectrum.kt, A/mixer/SimpleMix.kt, `i18n/nl/mixer.json`. AIL-42 se répare dans la feuille, sans toucher à RVM ni à SongSections.kt (C18T-49).

Déjà ouverts et hors de la série lue : `eq/c18t-93` change LibraryScreen, SoundShelfBrowser et MySounds (AIL-23, AIL-46, AIL-24, AIL-47, AIL-35) ; `eq/c18t-92` change PlayPanel, SynthScreen et TrackBar (AIL-48, AIL-27, AIL-28, AIL-40). Je n'ai pas rejoué ces points sur leurs têtes : à faire avant de réparer.

À trancher avant de réparer : AIL-12 (décision écrite contraire) et AIL-23 (deux tests anciens contraires).

## 6. Commandes

- Appli : `scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests '*C18tAilleurs*'`. Modèle : `scripts/bench/gradle-file.sh :project-model:test --tests '*C18tAilleurs*'`. Les deux finissent en échec : c'est voulu, les tests des confirmés sont rouges.
- Moteur : trois tests hors dépôt, car rien ne devait changer dans `engine/`. Le code est en annexe. Il s'inclut après `cherche18_moteur_tests.inc` (branche `eq/cherche-moteur`, pour `kRate`, `renderOut`, `jumpIn`), avec un `main` qui parcourt `AIL_TESTS`, lié à la bibliothèque `ps_core` des tests du moteur.

## 7. Ce qui n'est pas vert, et ce qui n'a pas été fait

- Les tests des confirmés sont rouges : cette branche ne peut pas entrer telle quelle, chaque lot reprend les siens avec leurs témoins.
- Rouges hérités de la base, non jugés ici : `I18nCatalogTest#noTranslationIsLeftUnused`, `Tour8KeyboardBigFontTest#phone360At200`, `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`, `AccessibilityScanTest` (mixer_export), parfois `F58HindiSimpleTest`.
- La suite entière de `:app` n'a pas été jouée ; `python3 scripts/ci/shards.py selftest` : OK.
- Rien n'a été essayé sur un téléphone. 02a se joue sur un câblage recopié d'AppRoot, pas sur l'écran entier.
- Écart à la fiche (« sans fusion ») : j'ai lancé par erreur, dans mon conteneur et hors de toute branche, une fusion d'essai des lots finis ; deux sont passées (01 et 58), les autres ont été abandonnées. Rien n'a été poussé, `eq/c18t-ailleurs` n'a pas bougé, et aucun verdict n'en vient. Pour 15d, `PadChallenge.kt` du lot 15 a été posé le temps d'un test puis remis ; il n'a jamais été commité.
- Ces essais ont montré des conflits entre lots finis sur les catalogues `i18n/*/c18t_NN.json` : à prévoir au portail.

## Annexe : tests du moteur

```cpp
namespace ail {
using namespace cherche18;
// How long (in beats, 120 BPM) an echo « throw » lasts. [again]: 0 no restart, 1 play given again while playing, 2 stop and play in one block.
float throwBeats(int again) {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, kRate * 3 / 4);
    engine.post({ps::CommandType::SetMacro, 1.0f, 2, ps::Mixer::kThrowMacro});
    renderOut(engine, 256);
    engine.post({ps::CommandType::SetMacro, 0.0f, 2, ps::Mixer::kThrowMacro});
    int wait = 0;
    while (!engine.mixer().throwing(2, 0) && wait < kRate * 2) { renderOut(engine, 256); wait += 256; }
    CHECK(engine.mixer().throwing(2, 0));
    if (again == 2) engine.post({ps::CommandType::SetTransport, 0.0f});
    if (again) engine.post({ps::CommandType::SetTransport, 1.0f});
    int on = 0;
    while (engine.mixer().throwing(2, 0) && on < kRate * 10) { renderOut(engine, 256); on += 256; }
    const float beats = static_cast<float>(on) / 24000.0f;
    std::printf("  restart %d: the throw lasts %.2f beat(s)\n", again, beats);
    return beats;
}
void controlThrowLastsABeat() { CHECK(throwBeats(0) < 1.2f); }
void testThrowOverPlayGivenAgain() { CHECK(throwBeats(1) < 1.6f); }
void testThrowOverStopAndPlay() { CHECK(throwBeats(2) < 1.6f); }

// 12b: the brake let go, then touched again while the tape is starting up. [again]: with the second touch.
float brakeJump(bool again) {
    using P = ps::PerformanceFx;
    constexpr int step = 6000;
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 8; ++k) {
        ps::PerformanceFx fx;
        fx.prepare(kRate);
        fx.setStepFrames(step);
        fx.setParam(P::BrakeLength, 5.5f / 6.0f);
        fx.setParam(P::BrakeRestart, 3.5f / 4.0f);
        fx.setParam(P::Grid, 0.0f);  // at once, as the default
        fx.setClock(true);
        std::vector<float> l(step * 32), r;
        const float hz = 220.0f + 3.0f * static_cast<float>(k);
        for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
        r = l;
        tone = std::max(tone, jumpIn(l, 0, 6000));
        for (int pos = 0; pos < step * 32; pos += 250) {
            if (pos == step + 250) fx.setParam(P::TapeStop, 1.0f);
            if (pos == step * 19) fx.setParam(P::TapeStop, 0.0f);       // fully stopped, then let go: starts at 20
            if (again && pos == step * 19 + 9000) fx.setParam(P::TapeStop, 1.0f);  // starting up: touched again
            if (pos % step == 0) fx.onStep(0, pos / step, 32);
            fx.process(l.data() + pos, r.data() + pos, 250);
        }
        worst = std::max(worst, jumpIn(l, step * 19 + 6000, step * 19 + 12000));
    }
    std::printf("  second touch %d: tone's own step %.4f, worst while starting up %.4f (x%.1f)\n", again, tone, worst, worst / tone);
    return worst / tone;
}
void controlRestartAloneIsSmooth() { CHECK(brakeJump(false) < 4.0f); }
void testBrakeTouchedAgainDoesNotClick() { CHECK(brakeJump(true) < 4.0f); }
}  // namespace ail
#define AIL_TESTS {"controlThrowLastsABeat", ail::controlThrowLastsABeat}, {"testThrowOverPlayGivenAgain", ail::testThrowOverPlayGivenAgain}, \
 {"testThrowOverStopAndPlay", ail::testThrowOverStopAndPlay}, {"controlRestartAloneIsSmooth", ail::controlRestartAloneIsSmooth}, {"testBrakeTouchedAgainDoesNotClick", ail::testBrakeTouchedAgainDoesNotClick}
```

## Inventaire (matière brute, avant tri)

### Source 1 : TRI.md § 9, P2.10, « Vu ailleurs »
Remix
- R1 boucle qui suit le tempo dite « Enregistrée à 140… », « Refaire un passage » refusé (PM/AudioTracks.kt:218, AudioTracksScreen.kt:569)
- R2 piste séparée à 32 bouts : « Couper » actif sans effet (TimelineScreen.kt:1953-1957, StemEdits.kt:44)
- R3 bout déplacé qui cache celui de dessous (StemEdits.kt:54-61)
- R4 refaire un passage après avoir déplacé la prise : chant perdu (AudioTracksScreen.kt:718-719, AudioEdits.kt:99)
- R5 3/4 : longueurs à quatre temps (Transcription.kt:28, MidiFile.kt:329)
- R6 hors 4/4 : accords, basse et arpège (Notes.kt:230-262, RVM:8091-8112)
- R7 hors 4/4 : acide « 1 mesure » = 16 pas (RVM:10376, AcidScreen.kt:245-252)
- R8 hors 4/4 : accords du morceau (ChordTrack.kt:225)
- R9 import MIDI arrondi à 16 pas hors 4/4
- R10 acide à 32 pas hors 4/4 (Acid.kt:153, WizardAcid.kt:112)
- R11 « Garder la sélection » décale une boucle qui suit le tempo (RVM:2899-2905, AudioTracks.kt:183)
- R12 synthé : son importé posé sur la piste 2 (RVM:3184-3197, 3030)
- R13 CC 1 et CC 64 appris sans effet
- R14 « Garder dans ma bibliothèque » d'un son calé : mauvais tempo (RVM:3113-3115)
- R15 Découpe : « Grille » avant la fin de l'analyse, « Sur les pads » gris (RVM:8674-8678, 8708-8724)
- R16 « Ta boucle devient un morceau… » posé sur « Découper la chanson »
- R17 voix « une fois par partie » rejouée après la coupe d'une partie répétée (SongTimeline.kt:187-190, RVM:4406)
- R18 onde dessinée là où rien ne joue (AudioTracks.kt:343-368)
- R19 durée fausse au partage d'une boucle qui suit le tempo (AudioTracks.kt:197, 286)
- R20 Pad Live : pages B-D non recalées (RVM:11131)
- R21 import MIDI depuis la piste 2 qui remplace la piste 1 (AppRoot.kt:3720, RVM:12801-12820, MidiFile.kt:318)
- R22 transcription : plus de 16 mesures jetées sans un mot (Transcription.kt:28-29, RVM:8208-8210)
- R23 « Voix » : fichier posé sur une piste « Tout le morceau », réglages perdus (RVM:2246, 2307)
- R24 avis « les pads live de cette prise n'ont pas été gardés » remplacé (RVM:6011, 6131)
- R25 « Piste par piste » : reste des autres pistes au départ (`cherche18_remix_muet_au_depart.cpp`)
- R26 même démo ouverte deux fois = même nom

Live
- L1 envoi au-delà de la taille de la grille : deux ↶ (RVM:2349, 7344)
- L2 `setBeatsPerBar` sans `stageSongPart` (RVM:3845)
- L3 casque débranché pendant une préécoute (PcmPlayer.kt)
- L4 5, 6 ou 7 temps puis 4 raccourcit les boucles (Scenes.kt:529-575)
- L5 puce de longueur de la 303 (RVM:10377, AcidScreen.kt:247)
- L6 `keepLivePadInLibrary` garde le fichier brut (RVM:3156-3160)
- L7 « Tenir » et « Un seul à la fois » ignorés sur Live › Pads (AppRoot.kt:3159, 3194, 3389, AutoKnobsVm.kt ~358)
- L8 import MIDI et boucles propres aux pads (MidiFile.kt:345)
- L9 noms de pistes en hindi à l'export (StemExports.kt:71)
- L10 ↷ laisse les vieux messages de découpage (RVM:11276-11290)
- L11 « Mettre à jour aussi » écrase un pad qui ne contient plus le bout (CutScreen.kt:805, 825, StemBoardRouter.kt:354-355)
- L12 pages B-D jamais mises à jour et « Pad 18 » (StemBoardRouter.kt:346-347, CutScreen.kt:826, WorkshopScreen.kt:282)
- L13 mesures comptées par 4 (LivePadsCard.kt:115-119, LivePadsFullScreen.kt:717-726, AppRoot.kt:3376, 5100)
- L14 micro vers un pad live qui continue feuille fermée (LivePadsFullScreen.kt ~236)
- L15 SynthScreen.kt:1069 (comme live-26)
- L16 barre d'espace sur Pad Live (AppRoot.kt:1770-1771)
- L17 « Suivre l'horloge » éteint puis rallumé (MidiViewModel.kt:149, 552)
- L18 touche tenue à « Apprendre mes pads » (MidiViewModel.kt:313-316, 502)
- L19 accords et 303 des briques non montrés (ChordTrack.kt:166, 278-280)

Rythme (test nommé = rouge chez le chercheur)
- Y1 « Copier une autre case » (`Cherche18RythmeSuiteOublieeTest#aCellCopiedIntoTheNextPartIsHeardThere`)
- Y2 deux canaux sous gamme verrouillée (MidiViewModel.kt:440-560, `Cherche18RythmeDeuxCanauxTest`)
- Y3 CutModel en 3/4 (CutModel.kt:520, CutScreen.kt:652, 841, SongCuts.kt:139)
- Y4 VideoSheet.kt:109-114 (`Cherche18RythmeEcransTest#theVideoSheetStaysWhileTheVideoIsMade`)
- Y5 « Supprimer le pack ? » (LibraryScreen.kt:547, `Cherche18RythmeVraisInstrumentsTest`)
- Y6 prise en 5/4 coupée à 64 temps (PlayedTake.kt:226, `Cherche18RythmeLongueursTest#aLongTakeInFiveFourKeepsItsLastBarsOnItsPad`)
- Y7 « ¼ de mesure » (AutomationCard.kt:609, 618)
- Y8 MySounds.cleanUp (MySounds.kt:179-185, `Cherche18RythmeModelMesSonsTest#aDamagedListLeavesTheSoundsOnDisk`)
- Y9 glisser une note (PianoRoll.kt:1428-1432, `Cherche18RythmeNoteGl…`)
- Y10 mots du Mode Pro (TimelineScreen.kt:551, AppRoot.kt:4687)
- Y11 SoundBrowser.kt:137 (T17-117)
- Y12 Remix `tempoLine` (RemixScreen.kt:1262, SongImportSheet.kt:76, 170, `Cherche18RythmeEchecTest#aSongTooFarFromTheTempoIsNotSaidToFollowIt`)
- Y13 WhatActs.shapeIn (WhatActs.kt:115-128, `Cherche18RythmeModelCeQuiJoueTest`)
- Y14 GuideAnalyzer.sound, deux défauts (GuideAnalyzer.kt:619-629, `Cherche18RythmeModelGuideMesureTest`, `Cherche18RythmeModelGuideUnePartieTest`)
- Y15 MySounds.shortName (`Cherche18RythmeNomDansLaBibliothequeTest`)
- Y16 coche sur le mauvais son (LibraryScreen.kt:174-181)
- Y17 DefaultNames.STEMS (comme rythme-300)
- Y18 AppRoot.kt:901 et 6018 (comme rythme-293)

Autres zones
- D1 LayoutScan.kt:380, 398, 431 plante sur « % »
- D2 LanguagesScanTest.kt:68 (banc)
- D3 T17-86 (`Catalogue#twoCopiesFromBeforeTheSessionHaveTwoNames`)
- D4 T17-93 (`Creations#undoingTheThrowAwayOfMyOpenSongOpensItAgain`)
- D5 code mort `START_REMIX_NEW` (AppRoot.kt:2010)
- D6 ronds de TrackBar.kt:323 sans nom TalkBack

### Source 2 : restes des lots finis (préfixe = lot ; « (lot) » = né de la correction)
- 01a textes : ko/model « Stop »을, ar/tools «Velocity», padlive ja ヒット / ko ‘한 번’ / pt-BR “toque”, remixbout ja, zh-CN ; hi/masterpro, hi/restes
- 01b V1-175 `scripts/packs/recipes/techno_hard.json` + StyleRecipes.kt
- 01c V1-137 polonais « Anuluj » pour défaire (huit endroits)
- 01d V1-265 : « CRASH » (GuideTracks.kt:130), « la ride » (tutos, StyleRecipes), « Cymbale » enregistrée « Crash » (TopBar.kt:346, SessionScreen.kt:1503)
- 01e clés orphelines (make_guides.py:1221-1223, 1257-1258)
- 02a « Mes pistes » supprime une piste qui enregistre sans question (AppRoot.kt:1990)
- 02b boucle `once=false` commencée en milieu de mesure et refaite s'allonge
- 02c avis d'ouverture « elle est sur sa piste audio » même si elle attend dans « Prises »
- 02d début mis à la mesure 1 pendant « Refaire » : voix trop tard (lot)
- 02e `recordPunch` lit `p` avant togglePlay
- 02f prise en double après une sauvegarde ratée (ProjectOpening.kt:75, Takes.kt:273)
- 02g à l'ouverture, la plus ancienne de huit prises sort sans le dire (ProjectOpening.kt:80)
- 03a deux bouts jumeaux indistincts (StemSelection…)
- 03b case Remix en 3/4 : anneau et durée comptent quatre temps (`slotLoopSteps`, Live.kt:255)
- 03c grille du Live : « Voix · 1 » au lieu du nom du bout
- 03d remix-208 sans morceau : pistes muettes comptées (RVM:6929)
- 03e mémoire insuffisante : chanson non étirée relue (RVM)
- 03f passage de plus de 10 min coupé sans un mot
- 03g bout posé par la bibliothèque : remplacé sans demander (StemBoardRouter `holds()`)
- 04a ChordPads.kt:91 `pointerInput(pad)` ; 04b V1-176, pas de bouton téléphone couché
- 05a live-78 dans une brique : boucles seulement 1, 2, 4, 8, 16 mesures (LiveCells.kt:69-75)
- 05b autre prise armée au moment d'un échec d'écriture : première perdue
- 05c PerfShare.kt:166, 193, 208 et PlayedTake.kt:171-178 (lot) ; 05d clé orpheline
- 06a son pour un pad Live : « Fête » entière, « Ma bibliothèque » filtrée (AppRoot.kt:6005-6025)
- 06b néerlandais « Enregistrer » = « Opnemen » ; 06c orphelin ultra1z1.json:6 ; 06d échec d'écriture tardif dit hors contexte
- 07a parcours-12, « ← » de « Simple ou Pro ? » depuis « Mes missions » (AppRoot.kt)
- 07b « Défis » puis « Continuer » pendant l'attente (`padLiveChallenge`)
- 07c « Live » renommé ou deux « Live » : mauvais ouvert
- 07d appli tuée pendant l'assistant de « Mes missions » ; 07e attente invisible à la bienvenue
- 07f morceau créé mais ouverture refusée : cartes muettes
- 07g pièce Remix de plus de 30 s absente de la copie sans un mot (SaveProjectZip.kt `savedWithTake`)
- 08a GuidePanel.kt:351-354 couché 200 % ; 08b mélodie en octaves prise pour des accords (GuideNav.kt:183) ; 08c double touche « Écouter » relance (GuideViewModel.kt:267) ; 08d noms des clips batterie hors français
- 09a V1-158, toucher la courbe coche le bout ; 09b « Attaques » puis « Un bout » avant la fin (`autoCut`) ; 09c « Phrases » → « Attaques » → ↶, menu faux ; 09d « Mesures » sur plus de 64 mesures remplace les bouts d'après l'arrêt ; 09e « Coupé jusqu'à … » à tort (lot) ; 09f bout < 100 ms, message trompeur ; 09g glisser une ligne coche le voisin (CutModel.kt:636, 322) ; 09h ↶ sans effet visible (CutModel.kt:661)
- 10a saut de la barre d'enregistrement en grand texte (RecordBar.kt:191) ; 10b `RepT17MixKeepTest` rouge hérité ; 10c « Annuler » de Générer sans retour visuel, question perdue à la rotation ; 10d accordeur 50 Hz, octave trop haute (Spectrum.kt:83)
- 11a beat dans une autre brique que A : ▶ ne le joue pas (`withRemixPlaced`) ; 11b prises au micro non copiées ; 11c coupe non annoncée faute de briques ; 11d `PassageBars.stepped` (lot)
- 12a « Lancer » en cours quand ▶ est redonné sans ■ (Mixer.cpp:1209-1213, 1254) ; 12b frein redemandé pendant la remise en route claque (LiveEffects.cpp:313-321) ; 12c ■ puis ▶ même bloc : « Lancer » ~10 s ; 12d crête 1,23 à l'arrêt de bande (lot)
- 14a V1-035, bouts non demandés dans l'étagère (CutModel.kt:77-85, 378-385) ; 14b chanson suivante ouverte hors de vue (WorkshopScreen.kt:151, lot) ; 14c pistes d'une chanson retirée effacées sans un mot (WorkshopScreen.kt:563, StemStore.kt:171) ; 14d avertissement couvert (StemBoardRouter.kt:220, 577) ; 14e nom tapé, Supprimer, Annuler → ancien nom (WorkshopPieceSheet.kt:268) ; 14f « Aucun pad n'est libre » sous les pads à 200 % (WorkshopDock.kt:239)
- 15a panneau du défi absent à 200 % sans pad « coup » (PadLiveScreen.kt:410) ; 15b `livePageColors` mort (lot) ; 15c bout jaune et caisse claire se ressemblent ; 15d premier coup oublié ; 15e 11 captures périmées
- 16a V1-246 en Simple (AudioTracksScreen.kt:310) ; 16b PlayPanel.kt:103, 105 tronque ; 16c « Place du pad » sans « Centre » (RhythmScreen.kt:1899) ; 16d son coupé en Pro garde son niveau en Simple (SimpleMix.kt:478) ; 16e bits choisis, pastille change (MasterLoudness.kt:353) ; 16f chaîne pro = plusieurs « Annuler » (MasterPro.kt:143-171) ; 16g ligne orange master plein (MasterPro.kt:433)
- 17a pavé « Couleur » sans « Remettre » TalkBack (QuickFx.kt) ; 17b « L'effet » coupé en allemand à 360 dp ; 17c défiler sur un bouton d'effet l'allume (LiveFx.kt)
- 18a « Plus de place… » à tort (NoteEdits.kt:109, 129) ; 18b, 18c (lot) ; 18d deux pistes de même nom partagent la mesure touchée (PianoRoll.kt:460-463)
- 58a coup de trop après un roulement ; 58b swing ≥ 0,5 ; 58c 303 finissant par un glissé revient deux fois trop longue (MidiFile.kt:147, 397-399) ; 58d longueur propre à chaque piste importée (396-399, 424) ; 58e notes canal 10 sans pad comptées ; 58f premier événement un cheveu avant la barre ; 58g, 58h 808 (lot)
- 59a copie de crash ou roulement partagée par deux scènes ; 59b Basse 2 ; 59c 303 « retro techno » Epic puis House ; 59d 808 d'un morceau fait main (ChordTrack.kt, Harmony.kt)
- 60a « Basson » pris pour une basse (FxPresets.kt:179) ; 60b son sans « kick » sur « Kick 2 » pris pour la basse (GuideTracks.kt:134) ; 60c « Kick 808 » (GuideTracks.kt:133, RVM:8066) ; 60d question réverbe avec « Aucun »
- 61a « Coller » enlève la note qui déborde (PianoRoll.kt:188, 239, lot) ; 61b « Refaire »/« Enlever » dans une seconde partie la vide (`removeTake`) ; 61c geste très bref = 3 étapes d'Annuler ; 61d « Humaniser » décale un accord
- 62a KnobPages.kt:110-113, boutons sans effet sur neuf modèles ; 62b écoute seule = rythme-126 ; 62c « Bulle » 0,7 → 0,48 (ProjectJson.kt:34) ; 62d second doigt pendant un défilement (Waveform.kt:43-72, lot)
