# P-55 : rapport (jouer le morceau : parties, mesure, tempo)

Branche `eq/p-55`, base `34713fdd33bd2e9a6feb1244a830b9c13a08bf7b` et têtes fusionnées dans l'ordre : intégration `b83ea458`, P-10 `d5923decd4adfc41341074df5a66ae52b5dc9643`, P-42 `b33834fcb6e2e84def02a9682945b6b513b89d2e` ; base fusionnée : `3b929ab9255255c6c15961b0a834ba728e796481`. Dernier code : `d3d80e7e456dc0b129d298318d4f8e504b4bdf7d`.
État : 19 points ; 15 tentés, dont 5 partiels (S-55-3, S-25-3, S-mix-2, S-74-5, N-padlive-1) ; 4 déjà faits (S-padlive-10, S-78-2, S-78-1, N-21-1) ; 0 laissé en entier. Chaque reste est dans un fichier absent de la fiche : plus bas, avec la ligne voulue.

tests: P55BasculeTest, P55CouleursTest, P55CoupureDiteTest, P55DejaLaTest, P55DoigtPoseTest, P55FeuillesTest, P55GestesTest, P55LimiteTest, P55MixTest, P55OngletPadsTest, P55PackTest, P55PadPrisTest, P55PadsTest, P55RecalerTest, P55SceneTest
controle: tuto-sweep | code testé: c62f115a165a01b8a775d591f06d9e274c4f2cd6 | bloqués: 0 | graves neufs: 0
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopDock.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioEdit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayedPart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/rhythm/TempoFits.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/test/java/com/pocketstudio/app/LivePadsFullScreenTest.kt, app/src/test/java/com/pocketstudio/app/live/P55OngletPadsTest.kt, app/src/test/java/com/pocketstudio/app/live/T11RLiveModeBarTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P55MixTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P55LimiteTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P55PackTest.kt, app/src/test/java/com/pocketstudio/app/remix/BusyPadAsksTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49AllerVoirTest.kt, app/src/test/java/com/pocketstudio/app/remix/P55PadPrisTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55BasculeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55CoupureDiteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55DejaLaTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55DoigtPoseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55GestesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P55RecalerTest.kt, app/src/test/java/com/pocketstudio/app/session/P55CouleursTest.kt, app/src/test/java/com/pocketstudio/app/session/P55FeuillesTest.kt, app/src/test/java/com/pocketstudio/app/session/P55PadsTest.kt, app/src/test/java/com/pocketstudio/app/session/P55SceneTest.kt, app/src/test/java/com/pocketstudio/app/ui/TabletSideBySideTest.kt, docs/decisions/p-55.md, project-model/src/main/kotlin/com/pocketstudio/model/Arrangement.kt, project-model/src/main/resources/i18n/ar/atelier.json, project-model/src/main/resources/i18n/ar/c18t_55.json, project-model/src/main/resources/i18n/ar/p_55.json, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/de/atelier.json, project-model/src/main/resources/i18n/de/c18t_55.json, project-model/src/main/resources/i18n/de/p_55.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/en/atelier.json, project-model/src/main/resources/i18n/en/c18t_55.json, project-model/src/main/resources/i18n/en/p_55.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/es/atelier.json, project-model/src/main/resources/i18n/es/c18t_55.json, project-model/src/main/resources/i18n/es/p_55.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/hi/atelier.json, project-model/src/main/resources/i18n/hi/c18t_55.json, project-model/src/main/resources/i18n/hi/p_55.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/id/atelier.json, project-model/src/main/resources/i18n/id/c18t_55.json, project-model/src/main/resources/i18n/id/p_55.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/it/atelier.json, project-model/src/main/resources/i18n/it/c18t_55.json, project-model/src/main/resources/i18n/it/p_55.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/ja/atelier.json, project-model/src/main/resources/i18n/ja/c18t_55.json, project-model/src/main/resources/i18n/ja/p_55.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/atelier.json, project-model/src/main/resources/i18n/ko/c18t_55.json, project-model/src/main/resources/i18n/ko/p_55.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/nl/atelier.json, project-model/src/main/resources/i18n/nl/c18t_55.json, project-model/src/main/resources/i18n/nl/p_55.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pl/atelier.json, project-model/src/main/resources/i18n/pl/c18t_55.json, project-model/src/main/resources/i18n/pl/p_55.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pt-BR/atelier.json, project-model/src/main/resources/i18n/pt-BR/c18t_55.json, project-model/src/main/resources/i18n/pt-BR/p_55.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/tr/atelier.json, project-model/src/main/resources/i18n/tr/c18t_55.json, project-model/src/main/resources/i18n/tr/p_55.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/zh-CN/atelier.json, project-model/src/main/resources/i18n/zh-CN/c18t_55.json, project-model/src/main/resources/i18n/zh-CN/p_55.json, project-model/src/main/resources/i18n/zh-CN/song.json, project-model/src/test/kotlin/com/pocketstudio/model/P55VoixEnAvanceTest.kt

`P55VoixEnAvanceTest` (S-25-3) est dans `:project-model`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-45-1 | Je déplace ou je renomme une partie en plusieurs bouts : un seul ↶ défait tout. | tenté |
| S-annuler-3 | J'écoute une partie répétée : le message dit laquelle joue. | tenté : « Place 2 sur 4 du morceau » |
| S-78-3 | Je change la mesure, ou je pose un point de courbe, au moment exact d'un changement de partie : l'écran et le son restent sur la même partie. | tenté |
| S-57-6 | J'enregistre un pad hors du plein écran : je vois que l'enregistrement tourne. | tenté |
| S-55-3 | Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. | partiel : fait dans les fichiers de la fiche ; le reste est au point laissé 1 |
| S-padlive-10 | Le compteur de mesures d'une prise arrêtée à la limite finit à 16 sans passer par 17, et la même longueur s'affiche partout. | déjà fait (`6a6b286324`, dans la base), preuve : `P55LimiteTest#aTakeStoppedAtItsLimitCountsToSixteenNeverSeventeen`, vert d'emblée |
| S-n9-3 | Un pad live garde sa couleur et son icône quel que soit la langue. | tenté |
| S-live-1 | Dans le Live, l'onglet « Pads » dit ce qu'il ouvre (« Pads du morceau »). | tenté |
| S-25-3 | Le Refrain devient la première partie : une voix partie un peu en avance reste calée. | partiel : jusqu'à 300 ms d'avance ; au-delà, point laissé 2 |
| S-78-2 | Une scène jouée une seule fois, que j'allonge en route, va jusqu'à sa nouvelle fin. | déjà fait, preuve : `P55DejaLaTest#aScenePlayedOnceMadeLongerGoesToItsNewEnd`, vert d'emblée |
| S-16-3 | Dans un remix, je touche « Volume général » dans « Ce qui joue » : j'arrive sur le volume, pas sur les effets. | tenté |
| S-mix-2 | « Tu recevras… » nomme aussi les fichiers de réverbe et d'écho, et « Qui joue où » ne cite pas une piste qu'on n'entend pas. | partiel : l'envoi propre à une couche n'est pas compté, point laissé 5 |
| S-36-1 | Mon doigt est posé sur un pad quand le morceau change de partie : le coup va dans la partie où je l'ai commencé. | tenté |
| S-74-5 | Je change le tempo après « Recaler » : la boucle est étirée depuis le son d'origine, pas depuis le son déjà étiré. | partiel : tant que l'appli reste ouverte, point laissé 3 |
| S-n7-1 | Une partie sans nom posée deux fois : je distingue ses deux feuilles. | tenté |
| N-padlive-1 | Je renomme un pad live : sa couleur et son icône ne changent pas. | partiel : tant que l'appli reste ouverte, point laissé 4 |
| N-20-3 | Je change un réglage d'un son de la page pendant qu'un pack se prépare : ce réglage n'est pas perdu sans un mot. | tenté |
| S-78-1 | Je coupe une partie avant la tête de lecture : la musique continue sans repartir en arrière. | déjà fait, preuve : `P55DejaLaTest#aPartCutBehindThePlayheadGoesOn`, vert d'emblée |
| N-21-1 | Je pose un son de pack sur un pad déjà occupé : le pad joue le nouveau son avec ses réglages à lui. | déjà fait, preuve : `P55PackTest#aPackSoundOnABusyPadPlaysWithItsOwnSettings`, vert d'emblée |

corrige: S-45-1 | gravité: mineur
corrige: S-annuler-3 | gravité: mineur
corrige: S-78-3 | gravité: mineur
corrige: S-57-6 | gravité: mineur
corrige: S-55-3 | gravité: mineur
corrige: S-n9-3 | gravité: mineur
corrige: S-live-1 | gravité: mineur
corrige: S-25-3 | gravité: mineur
corrige: S-16-3 | gravité: mineur
corrige: S-mix-2 | gravité: mineur
corrige: S-36-1 | gravité: moyen
corrige: S-74-5 | gravité: mineur
corrige: S-n7-1 | gravité: mineur
corrige: N-padlive-1 | gravité: mineur
corrige: N-20-3 | gravité: mineur

## Chemins
chemin: Morceau, partie en plusieurs bouts déplacée puis ↶ | test: P55GestesTest#aPartInSeveralPiecesMovedIsOneStep
chemin: Morceau, partie en plusieurs bouts renommée puis ↶ | test: P55GestesTest#aPartInSeveralPiecesRenamedIsOneStep
chemin: Feuille d'une partie répétée, piste coupée | test: P55CoupureDiteTest#cuttingATrackInARepeatedPartSaysWhichOne
chemin: Feuilles d'une partie sans nom posée deux fois | test: P55FeuillesTest#aPartWithoutANamePlacedTwiceHasTwoSheetsToldApart
chemin: Mesure changée au changement de partie | test: P55BasculeTest#theMetreChangedAtAChangeOfPartKeepsTheScreenOnThePartHeard
chemin: Point de courbe posé au changement de partie | test: P55BasculeTest#aCurvePointPutAtAChangeOfPartStaysInItsPart
chemin: Batterie, doigt posé au changement de partie | test: P55DoigtPoseTest#aTouchBegunBeforeTheChangeGoesToItsPart
chemin: Batterie, doigt levé sans coup, l'écran suit | test: P55DoigtPoseTest#aFingerLetGoWithoutAHitTheScreensFollowAgain
chemin: Audio, « Recaler » puis tempo changé | test: P55RecalerTest#aSecondRecalerStretchesTheSoundAsRecorded
chemin: Audio, « Recaler », Inverser, Découper, puis tempo changé | test: P55RecalerTest#aRecalerAfterOtherToolsStillStartsFromTheSoundAsRecorded
chemin: Batterie, coup posé au changement de partie, l'écran reste | test: P55DoigtPoseTest#theScreensStayOnThePartThatWillLoop
chemin: Batterie, doigt levé sans coup dans un morceau qui recommence | test: P55DoigtPoseTest#aFingerLetGoInALoopedSongTheScreensFollowAgain
chemin: Live, carte des pads, enregistrement et arrêt | test: P55PadsTest#aPadRecordedOutsideTheFullScreenShowsTheRecordingAndItsStop
chemin: Live, carte des pads, choix du son | test: P55PadsTest#thePadBeingChosenIsNamedByItsPageAndNumber
chemin: Live, carte des pads, pad ouvert | test: P55PadsTest#theOpenPadIsNamedByItsPageAndNumber
chemin: Live, scène des pads, pad vide lu à voix haute | test: P55SceneTest#anEmptyPadOfTheStageIsReadByItsPageAndNumber
chemin: Remix, pad live déjà pris | test: P55PadPrisTest#aBusyLivePadIsNamedByItsPageAndNumber
chemin: Live, scène des pads, autre langue | test: P55CouleursTest#aPadKeepsItsColourInEveryLanguage
chemin: Pad Live, réglage changé pendant un pack | test: P55PackTest#aSettingChangedWhileAPackIsMadeIsKept
chemin: Pad Live, pad renommé | test: P55PackTest#aRenamedPadKeepsItsColour
chemin: Pad Live, son de pack sur un pad occupé | test: P55PackTest#aPackSoundOnABusyPadPlaysWithItsOwnSettings
chemin: Pad Live, prise arrêtée à sa limite | test: P55LimiteTest#aTakeStoppedAtItsLimitCountsToSixteenNeverSeventeen
chemin: Live, onglet « Pads du morceau » | test: P55OngletPadsTest#theTabSaysItOpensTheSongsPads
chemin: Live, onglet sur petit téléphone | test: P55OngletPadsTest#theTabsWordsAreDrawnWholeOnASmallPhone
chemin: Live, onglet en gros texte | test: P55OngletPadsTest#theTabsWordsAreDrawnWholeInBigText
chemin: Live, titre de la scène des pads | test: P55OngletPadsTest#theStageBearsTheSameWords
chemin: Mix, « Ce qui joue », « Volume général » d'un remix | test: P55MixTest#generalVolumeInWhatPlaysShowsTheVolumeOfARemix
chemin: Export piste par piste, « Tu recevras… » | test: P55MixTest#trackByTrackNamesTheReverbAndEchoFiles
chemin: Mix, « Qui joue où » | test: P55MixTest#whoPlaysWhereLeavesOutATrackNotHeard
chemin: Morceau, partie coupée avant la tête de lecture | test: P55DejaLaTest#aPartCutBehindThePlayheadGoesOn
chemin: Scène jouée une fois puis allongée | test: P55DejaLaTest#aScenePlayedOnceMadeLongerGoesToItsNewEnd

## Rouge puis vert
- `7baef57f47` rouge: P55GestesTest#aPartInSeveralPiecesMovedIsOneStep: one undo takes back a part moved or renamed in several pieces (S-45-1)
- `ae598dc55f` vert: P55GestesTest#aPartInSeveralPiecesMovedIsOneStep: one undo takes back a part moved or renamed in several pieces (S-45-1)
- `c8f63078a8` rouge: P55CoupureDiteTest#cuttingATrackInARepeatedPartSaysWhichOne: a track cut in a part laid several times says which place (S-annuler-3)
- `7faad3efab` vert: P55CoupureDiteTest#cuttingATrackInARepeatedPartSaysWhichOne: a track cut in a part laid several times says which place (S-annuler-3)
- `33a72f8240` rouge: P55FeuillesTest#aPartWithoutANamePlacedTwiceHasTwoSheetsToldApart: the two sheets of a part without a name are told apart (S-n7-1)
- `219ba535fa` vert: P55FeuillesTest#aPartWithoutANamePlacedTwiceHasTwoSheetsToldApart: the two sheets of a part without a name are told apart (S-n7-1)
- `60545e0328` rouge: P55BasculeTest#theMetreChangedAtAChangeOfPartKeepsTheScreenOnThePartHeard: an edit at a change of part goes to the part heard (S-78-3)
- `21d68f3309` vert: P55BasculeTest#theMetreChangedAtAChangeOfPartKeepsTheScreenOnThePartHeard: an edit at a change of part goes to the part heard (S-78-3)
- `3db09cb33e` rouge: P55DoigtPoseTest#aTouchBegunBeforeTheChangeGoesToItsPart: a touch begun before the change of part goes to its part (S-36-1)
- `5bd905be40` vert: P55DoigtPoseTest#aTouchBegunBeforeTheChangeGoesToItsPart: a touch begun before the change of part goes to its part (S-36-1)
- `4dd2c1965a` rouge: P55VoixEnAvanceTest#aVoiceAheadOfThePartNowFirstKeepsItsLead: a voice ahead of the part now first stays in time (S-25-3)
- `51464fee62` vert: P55VoixEnAvanceTest#aVoiceAheadOfThePartNowFirstKeepsItsLead: a voice ahead of the part now first stays in time (S-25-3)
- `c538815a89` rouge: P55RecalerTest#aSecondRecalerStretchesTheSoundAsRecorded: a second fit stretches the sound as recorded (S-74-5)
- `b6fc80a6cf` vert: P55RecalerTest#aSecondRecalerStretchesTheSoundAsRecorded: a second fit stretches the sound as recorded (S-74-5)
- `a9bd9dc27c` rouge: P55PadsTest#aPadRecordedOutsideTheFullScreenShowsTheRecordingAndItsStop: a pad recorded outside the full screen shows it (S-57-6)
- `044ca0f5ab` vert: P55PadsTest#aPadRecordedOutsideTheFullScreenShowsTheRecordingAndItsStop: a pad recorded outside the full screen shows it (S-57-6)
- `ce153ed4bd` rouge: P55PadsTest#thePadBeingChosenIsNamedByItsPageAndNumber: a Live pad is named by its page and number (S-55-3)
- `6d243301aa` vert: P55PadsTest#thePadBeingChosenIsNamedByItsPageAndNumber: a Live pad is named by its page and number (S-55-3)
- `575e4e6185` rouge: P55CouleursTest#aPadKeepsItsColourInEveryLanguage: a pad keeps its colour in every language (S-n9-3)
- `e5703b4d89` vert: P55CouleursTest#aPadKeepsItsColourInEveryLanguage: a pad keeps its colour in every language (S-n9-3)
- `7cb013a5d4` rouge: P55PackTest#aSettingChangedWhileAPackIsMadeIsKept: a setting changed while a pack is made is kept (N-20-3)
- `e8f6b535aa` vert: P55PackTest#aSettingChangedWhileAPackIsMadeIsKept: a setting changed while a pack is made is kept (N-20-3)
- `93efdaffc7` rouge: P55PackTest#aRenamedPadKeepsItsColour: a renamed pad keeps its colour and icon (N-padlive-1)
- `91d4c1452d` vert: P55PackTest#aRenamedPadKeepsItsColour: a renamed pad keeps its colour and icon (N-padlive-1)
- `1cb8130831` rouge: P55OngletPadsTest#theTabSaysItOpensTheSongsPads: the Live tab says it opens the song pads (S-live-1)
- `c9e92257a6` vert: P55OngletPadsTest#theTabSaysItOpensTheSongsPads: the Live tab says it opens the song pads (S-live-1)
- `76ea927330` rouge: P55MixTest#generalVolumeInWhatPlaysShowsTheVolumeOfARemix: the general volume line shows the volume of a remix (S-16-3)
- `3414c55a8e` vert: P55MixTest#generalVolumeInWhatPlaysShowsTheVolumeOfARemix: the general volume line shows the volume of a remix (S-16-3)
- `8053e4fd26` rouge: P55MixTest#trackByTrackNamesTheReverbAndEchoFiles: the files of the reverb and echo are named, a track not heard is not (S-mix-2)
- `b7e9b0da3c` vert: P55MixTest#trackByTrackNamesTheReverbAndEchoFiles: the files of the reverb and echo are named, a track not heard is not (S-mix-2)
- `6e5c828699` tests: proofs of what the base already did (S-padlive-10, S-78-1, S-78-2, N-21-1)
- `69a5f1cdfe` docs: P-55 decisions
- `cd41b4f9b9` rouge: P55OngletPadsTest#theTabsWordsAreDrawnWholeOnASmallPhone: the words of the Live tab « Pads du morceau » are drawn whole (S-live-1)
- `9e8eb0b1bb` vert: P55OngletPadsTest#theTabsWordsAreDrawnWholeOnASmallPhone: the words of the Live tab « Pads du morceau » are drawn whole (S-live-1)
- `e000a945de` fix: the place of a part is said without tripping the counted-word rule (S-annuler-3, S-n7-1)
- `e31fb1c039` rouge: P55SceneTest#anEmptyPadOfTheStageIsReadByItsPageAndNumber: an empty pad of the stage is read by its page and number (S-55-3)
- `f57859a919` rouge: P55SceneTest#anEmptyPadOfTheStageIsReadByItsPageAndNumber: an empty pad of the stage is read by its page and number (S-55-3)
- `5dd8879cc6` vert: P55SceneTest#anEmptyPadOfTheStageIsReadByItsPageAndNumber: an empty pad of the stage is read by its page and number (S-55-3)
- `a645aa1dd4` rouge: P55DoigtPoseTest#theScreensStayOnThePartThatWillLoop: after a held touch the screens stay on the part that loops (S-36-1)
- `2e4c45a1cc` vert: P55DoigtPoseTest#theScreensStayOnThePartThatWillLoop: after a held touch the screens stay on the part that loops (S-36-1)
- `893bd30ed8` fix: the origins of the loops being stretched are swapped whole, never emptied under the worker (S-74-5)
- `4239dc7faa` rouge: P55RecalerTest#aRecalerAfterOtherToolsStillStartsFromTheSoundAsRecorded: a fit after another tool starts from the sound as recorded (S-74-5)
- `4c6d485314` rouge: P55RecalerTest#aRecalerAfterOtherToolsStillStartsFromTheSoundAsRecorded: a fit after another tool starts from the sound as recorded (S-74-5)
- `bf3dc6acf2` vert: P55RecalerTest#aRecalerAfterOtherToolsStillStartsFromTheSoundAsRecorded: a fit after another tool starts from the sound as recorded (S-74-5)
- `c1c5eab613` rouge: P55DoigtPoseTest#aFingerLetGoInALoopedSongTheScreensFollowAgain: a finger let go without a hit, the screens follow again in a looped song (S-36-1)
- `d3d80e7e45` vert: P55DoigtPoseTest#aFingerLetGoInALoopedSongTheScreensFollowAgain: a finger let go without a hit, the screens follow again in a looped song (S-36-1)

Preuves des rouges : `docs/audits/ultra/rouges-constates/<vert>/`, une par vert (20) : `rouge.txt` et le XML JUnit en échec, joués sur le code du parent du vert par `scripts/bench/gradle-file.sh`.
`e31fb1c039` était un rouge mal posé : il demandait un pad 19 à une scène qui n'en montre que 16. Refait en `f57859a919`, qui est le rouge de `5dd8879cc6`. De même `4239dc7faa`, refait en `4c6d485314` (rouge de `bf3dc6acf2`) : son faux moteur heurtait celui de `C18t74RealignTest` dans un même lot de tests ; les deux classes partagent maintenant le même.

## Conflits des fusions
- Intégration (`5958990f6a`) : `scripts/bench/garde-classes.txt`, union.
- P-10 (`5208c53318`) : `garde-classes.txt`, union sans doublon ; `docs/audits/ultra/sieges/petites/controle/tuto-sweep/` (`comptes.txt`, `rapport.md`, `screen.tsv`), ceux de la base gardés.
- P-42 (`3b929ab925`) : `p_41.json`, `p_49.json`, `p_57.json` (base gardée) et `p_42.json` (P-42 gardé), 14 langues.
- Relais du paquet 57, intégration `ce41f8d425` (`c62f115a16`) : `garde-classes.txt` (celui de l'intégration, qui contient toutes les lignes du lot) ; `tuto-sweep/` (`comptes.txt`, `rapport.md`, `screen.tsv`), ceux de l'intégration, remplacés depuis par un nouveau balayage.
Aucun conflit de code.

## Ancien test changé
- `LivePadsFullScreenTest`, `BusyPadAsksTest`, `C18t49AllerVoirTest`, pour S-55-3 : « pad A1 » au lieu de « pad 1 ».
- `T11RLiveModeBarTest`, `TabletSideBySideTest`, pour S-live-1 : « Pads du morceau » au lieu de « Pads ».
Chacun cite dans son commentaire la phrase qui le remplace.

## Points laissés, avec la ligne voulue
1. S-55-3, messages écrits hors de la fiche : `remix/StemBoardRouter.kt:324`, `:446`, `:564` (`padSaid`), `:659`, `:667`, `remix/WorkshopScreen.kt:330` et `rhythm/RvmStartRecording.kt:29` disent encore « pad live 3 ». Ligne voulue : `padName(pad)` avec `%s` à la place de `pad + 1` avec `%d`, et les textes des 14 langues. Ces endroits ne parlent que de la page A : « pad 19 » seul n'y sort pas, mais le même pad s'appelle « 3 » là et « A3 » ailleurs.
2. S-25-3, voix en avance de plus de 300 ms : il faut entamer le son au début. Ligne voulue : un champ `skipMs` dans `AudioClip`, suivi par `AudioTracks.kt` et par le moteur.
3. S-74-5, après une fermeture de l'appli, ou si le fichier d'origine a quitté l'historique d'annulation : l'étirement repart du son déjà étiré. Ligne voulue : un champ `madeFrom` dans `AudioClip`. Et après « Normaliser » entre deux « Recaler » : ce bouton passe par `normalizeTakeBody` (`rhythm/RvmAudioTracks.kt:147`, absent de la fiche), qui ne note pas le son d'origine. Ligne voulue : lui passer le même `made` que `editClipAudio` (`rhythm/RvmAudioEdit.kt:37`), avec `AudioEdits.normalize(it, ceiling)`. « Inverser » et « Découper » sont corrigés.
4. N-padlive-1, après une fermeture de l'appli : la couleur suit le nouveau nom. Ligne voulue : un champ `look` dans `LiveClip` (`project-model`, `LivePads.kt`).
5. S-mix-2 : si seule une couche a un envoi à elle, le fichier de réverbe ou d'écho existe sans être nommé. Ligne voulue : ajouter les retours à `StemPlan.made` dans `rhythm/StemExports.kt:180`.
6. S-live-1, messages écrits hors de la fiche : « vides-en un dans Live › Pads » (`ui/AppRootPadLive.kt:59`, `rhythm/RvmPlaceOnLive.kt:21`, `rhythm/RvmStemToLive.kt:27`, `remix/StemBoardRouter.kt:900`) et l'aide de `remix/RemixScreen.kt:1124`. Ligne voulue : « Live › Pads du morceau », dans les 14 langues.
7. S-78-3, au-delà de la phrase : un trait de courbe glissé à cheval sur un changement de partie met son début dans l'ancienne partie et sa suite dans la nouvelle. Ligne voulue : retenir dans l'écran des courbes la partie du début du geste, comme `HeldCells` pour la grille.

## Captures regardées en entier (jamais commitées)
Live à 360 dp avec sa barre du bas (texte à 100 %, 130 % et 200 %), scène « Pads du morceau », carte des pads pendant un enregistrement et pendant le choix d'un son, feuille d'une partie, volume du Mix, « Tu recevras… ». Un défaut vu : « morceau » rogné par le coin de l'onglet, corrigé dans `9e8eb0b1bb` et capture refaite : mot entier aux trois tailles.

## À savoir
- S-36-1 : « gêne » sur la fiche, écrit « moyen » plus haut, car le pré-vol ne connaît que quatre gravités.
- S-36-1 : l'écran de la grille attend que le doigt se lève pour passer à la partie suivante ; la musique, elle, n'attend pas.
- S-live-1 : s'il n'y a pas la place pour tous les mots, la barre du bas montre les icônes seules, comme avant.
- N-20-3 : un pad dont un réglage a changé pendant la préparation du pack garde son son et son réglage ; le pack ne le recouvre pas.
- S-55-3 : la carte et la scène du Live ne montrent que la page A ; deux tests de `P55PadsTest` leur donnent un pad de la page B pour juger le mot, pas un chemin d'aujourd'hui.
- Le balayage du tuto n'était pas demandé au lot : il ne l'a pas joué ; la discussion du paquet 57 l'a joué ensuite sur `c62f115a16` (ligne « controle: » en tête). Aucun siège de testeur IA.

## Vérifications de fin
Toutes sur `eef3a01e448c8cf6093018a8a79959240572d94c`, le dernier code compris.
- `--tests '*P55*'` et les anciens tests des fichiers touchés (P57, P14, P10, P42, P34 et les autres) : 1757 tests, 3 rouges, tous hérités :
  - `CountWordsTest#aCountedWordGoesThroughThePluralRule` : une seule ligne citée, `rhythm/RvmPackImport.kt:113`, connue, payée par le paquet 56 ;
  - `RepPadliveCoucheTest#aLargeTextCutsNothingNewOnAnotherScreen` et `P49CutAskTest#turnedInTheWorkshopTheCutComesBackWithItsTicks` : rejoués sur la base fusionnée `3b929ab925`, rouges là aussi (et là `P49CutAskTest#theTicksOfASongGoneAreNotPutOnAnother` en plus).
- `:project-model:test` en entier : 2700 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- `scripts/ci/shards.py` `policy` et `selftest` : OK.

