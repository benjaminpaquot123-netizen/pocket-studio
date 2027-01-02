# REP-ROUGES-APPROOT : les rouges écrits d'avance

Base : `313705d3` (`ccr-80af1a1b-mn0wec`). Une branche par fiche, chacune ne porte que ses tests ; ce rapport et la relecture vivent sur `eq/rep-rouges-approot`.
Chaque test pose sa mise en place avec `check` (« mise en place : … », une `IllegalStateException`) : seule une `AssertionError` qui commence par l'identifiant du défaut est le défaut lui-même. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`.

## 1. REP-APPROOT : `eq/rep-rouges-approot`, `T/RepApprootRougesTest.kt`

16 tests, 12 rouges, 4 verts. 14 défauts : 12 ont leur rouge, REV-L1157 et T12-37 sont « déjà fait ».

| Défaut | Test | Où (faute) | Ce que dit l'échec |
|---|---|---|---|
| T12-01 | `t12_01_homeDuringAnExportSaysWhatBecomesOfIt` | A/ui/AppRoot.kt:634-657 | « de retour à l'accueil pendant un export, aucun message ne dit qu'il continue ou qu'il s'arrête » |
| T12-40 | `t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem` | A/ui/AppRoot.kt:4716-4729 | « tranches du mixage qui n'existent pas dans mon morceau, sans une phrase… expected:<[]> but was:<[Acid 303, Remix]> » |
| T17-49 | `t17_49_theGreyTimelineSaysAddAPartFirst` | A/ui/AppSpaces.kt:207-240 ; AppRoot.kt:3913, 3925 | « « Ligne du temps » grisée touchée, « Ajoute d'abord une partie au morceau » n'est dit nulle part » |
| T17-74 | `t17_74_goToTheSongShowsTheVoiceJustLaid` | AppRoot.kt:3900-3902, 3925 | « « Aller au morceau » ne montre pas la voix posée (ligne du temps ouverte : false) » |
| T17-50 | `t17_50_theSeparationCardAtHomeShowsTheRemix` | A/remix/RemixFromHome.kt:304 ; AppRoot.kt:1599-1612 | « la carte « Séparation… » touchée, l'accueil reste devant » |
| T17-66 | `t17_66_theVoicePageOpenedAndLeftAddsNothing` | AppRoot.kt:1659-1663 | « page voix ouverte puis quittée sans enregistrer, pistes audio en plus expected:<0> but was:<1> » |
| T17-75 | `t17_75_myLibraryShowsTheSynthSoundsIKept` | AppRoot.kt:706, 802, 4335-4337 ; A/library/SoundShelfBrowser.kt:94, 120 | « « Ma bibliothèque » ne montre pas « Mon son à moi », gardé au synthé » |
| T17-70 | `t17_70_myProjectsInTwoTouchesOfTheThumb` | AppSpaces.kt:306-331 | « « Mes projets » est en haut de la page (y = 211.0), hors du pouce (moitié basse : y > 390.0) » |
| T12-68 (doute levé : vrai) | `t12_68_theTakeSaysTheLoopGotLonger` | AppRoot.kt:4500-4525 ; `takeLoopSong` de RhythmViewModel.kt:9470 lu par aucun écran | « la boucle est passée de 1 à 4 mesures ; ce qui est dit : « Tu as 4 mesures pour jouer ta mélodie, puis elle recommence. » » |
| T12-37 (doute) | `t12_37_goingHomeStopsTheTake`, `t12_37_leavingTheAppStopsTheTakeOrSaysSo` | sans objet | **déjà fait** : vers l'accueil la prise s'arrête ; par le bouton Accueil du téléphone elle continue, mais la notification « ● Enregistrement » le dit |
| REV-L1157 (doute) | `revL1157_theProBarStaysPutFromTabToTab` (411 × 891 dp) | sans objet | **déjà fait** |
| T17-25 (doute levé : vrai) | `t17_25_stopAndCancelStayPutWhenTheTakeStarts` | A/audiotracks/AudioTracksScreen.kt:319-327 : cause trouvée, « Décompte : 4… la prise commence sur le premier temps » passe sur plusieurs lignes, « Enregistrement : 0,4 s » sur une | « « Arrêter et garder » et « Annuler » bougent au début de la prise » : 48 px de moins (316 → 268 et 372 → 324), presque la place d'un bouton |
| T17-21 | `t17_21_openedOnTheFavouritesOneBackCloses` (rouge) et `t17_21_aFolderIWentIntoGoesUpOnBack` (vert : la seconde moitié de la phrase, à garder) | SoundShelfBrowser.kt:379-380 | « ouverte sur Favoris, un seul retour ne ferme pas la fiche expected:<1> but was:<0> » |
| T12-35 (doute levé : vrai) | `t12_35_aStarOnEverySynthSound` | SoundShelfBrowser.kt:411, 528-535 | « sons de synthé montrés 6, étoiles ☆ sur leurs tuiles expected:<6> but was:<0> » |

À savoir pour le correcteur :
- la classe tourne avec les vraies largeurs de texte (`GraphicsMode.NATIVE`) : sans elles T17-25 passe vert à tort.
- T17-66 : le test ouvre la page par « Plus › Ma voix », sans prise. T/nav/RecordVoiceWaysTest.kt:75 (`theFirstLaunchHasTheMicrophone`) exige encore la piste à la seule ouverture : c'est l'assertion ancienne à remplacer ; :55 lance une prise, sa piste est légitime.
- T12-35 : le test passe par la vraie feuille des sons d'une piste, touche une étoile et cherche le son sous « Favoris » (cette seconde moitié a été vérifiée verte avec un favori posé par le modèle). **`A/sounds/SoundBrowser.kt` manque aux fichiers permis de REP-APPROOT** : ses actions ne passent pas `toggleFavorite` ; il est dans la liste de REP-T17-ANNULER, donc pas les deux lots en même temps dessus. T12-35 : Biblio2StarHintTest cite l'ancien comportement.

## 2. REP-T17-RETOUR : `eq/rep-rouges-t17-retour`, `T/RepT17RetourRougesTest.kt`

16 tests, 15 rouges, 1 vert. 14 défauts, tous avec leur rouge. « à l'écran » = les textes vus après le retour. Lignes sans fichier = A/ui/AppRoot.kt.

| Défaut | Test | Où (faute) | Ce que dit l'échec |
|---|---|---|---|
| T17-08 | `t17_08_backFromPadLiveGivesMyProjectsBack`, `t17_08_theArrowOfPadLiveGivesMyProjectsBack` ; vert à garder : `t17_08_padLiveOpenedFromHomeGivesHomeBack` | 4585-4594 (fermer mène à l'accueil), 670, 1137, 1730 ; A/padlive/PadLiveRoute.kt:50 | « Pad Live ouvert de « Mes projets », le retour ne rend pas « Mes projets » » (puis la même avec « ← ») |
| T17-09 | `t17_09_backFromAPartOpenedOnTheTimelineGivesTheTimelineBack` | 2126-2144, 662 | « le retour ne rend pas la Timeline ; à l'écran : [Batterie, … Partie : B · Refrain] » |
| T17-10 | `t17_10_backFromTheSettingOfACurveGivesTheMixBack` | 1586-1592, 3867-3874 ; A/mixer/AutomationCard.kt:564 | « réglage ouvert d'une courbe du Mix, le retour ne rend pas le Mix » |
| T17-11 | `t17_11_backFromTheTimelineDuringATakeGivesTheScreenOfTheTakeBack` | 3936-3940, 633-657, 662 | « Timeline ouverte pendant la prise, le retour ne rend pas l'écran où j'enregistrais » |
| T17-12 | `t17_12_backFromTheOtherFilesGivesTheScreenISharedFromBack` | 2108-2117 | « le retour ne rend pas l'écran d'où j'ai partagé » |
| T17-13 | `t17_13_backClosesTheGuideThenGivesTheHelpPageBack` | 2721, 662 | « Guide ouvert de la page Aide, le retour ne rend pas la page Aide » |
| T17-14 | `t17_14_backFromMyVoiceOpenedInPlusGivesPlusBack` (mode Simple) | 1659-1663 | « ne rend pas Plus ; à l'écran : [MES PISTES, …] » |
| T17-15 | `t17_15_backFromMyVoiceOpenedAtHomeGivesHomeBack` | 1932-1944 | « voix ouverte de l'accueil, le retour ne rend pas l'accueil » |
| T17-16 | `t17_16_closingTheShareSheetGivesMyProjectsBack` | 1217-1218 | « la feuille fermée ne rend pas « Mes projets » » |
| T17-20 | `t17_20_backFromTheLibraryGivesChangeTheSoundBack` | 723, 747 | « de la bibliothèque, le retour ne rend pas « Changer le son » » |
| T17-59 | `t17_59_continueAfterPadLiveGivesTheLastSongBack` | 1877-1892, 1901-1908 | « « Continuer » n'a pas le nom du dernier morceau écrit dessus ; il dit « Live » » (parcours entier : un morceau ouvert de « Mes projets », Pad Live, retour, « Continuer ») |
| T17-79 | `t17_79_backHidesTheLabelsAndKeepsThePage` | 2724 ; A/ui/AppSpaces.kt:430 | « après le retour, la page n'est plus là ; à l'écran : [Accueil, Continuer…] » |
| T17-22 | `t17_22_backFromAPageOfPlusKeepsTheHeightOfTheList` | AppSpaces.kt:361-363, 386-387 | « expected:<-42.0> but was:<186.0> » (hauteur d'une ligne de la liste) |
| T17-72 | `t17_72_theSettingsHoldTheDeviceSettingsToo` | AppSpaces.kt:289-303 ; A/settings/SettingsScreen.kt | « absents de Réglages expected:<[]> but was:<[Latence, Lecture en arrière-plan, Son de test, Clavier MIDI]> » |

À savoir : T17-72 revient sur une décision écrite (`docs/DECISIONS.md:526`), à citer dans la ligne du correcteur.

## 3. REP-T17-ANNULER : `eq/rep-rouges-t17-annuler`, `T/RepT17AnnulerRougesTest.kt`

15 tests, 14 rouges, 1 vert. 14 défauts : 13 ont leur rouge, T17-81 est « déjà fait » (la faute est au banc). RVM = A/rhythm/RhythmViewModel.kt. « (muet) » = l'échec finit par « aucune phrase ne le dit », suivi des textes nouveaux.

| Défaut | Test | Où (faute) | Ce que dit l'échec |
|---|---|---|---|
| T17-38 | `t17_38_aBlockTouchedSaysTheTrackIsOffInThatPart` | A/session/TimelineScreen.kt:1458-1462 ; RVM:3831 | « bloc « Lead » de « Refrain » touché, la piste est éteinte dans cette partie » (muet) |
| T17-39 | `t17_39_clearSaysHowManyNotesWent` | A/synth/PianoRoll.kt:560 ; RVM:8247 | « « Effacer » dans les Notes, trois notes parties » (muet) |
| T17-40 | `t17_40_theTrashOfACurveSaysSo` | A/mixer/AutomationCard.kt:550-551 ; RVM:6414, 6420 | « poubelle d'une courbe » (muet) |
| T17-42 | `t17_42_aNewPatternSaysItTookTheLinesPlace` | A/acid/AcidScreen.kt:147-166 ; RVM:10320 | « « Génère-moi un pattern » sur une ligne écrite » (muet) |
| T17-43 | `t17_43_aKeptSoundRemovedShowsUndoOverTheSheet` | RVM:10249-10253 ; A/ui/AppRoot.kt:237-262, 4541-4556, 5379 | « son gardé supprimé, « Annuler » ne se voit pas sans fermer la fiche (2 « Annuler », derrière elle) » |
| T17-44 | `t17_44_poserSaysWhichPadAndWhatItReplaced` | AppRoot.kt:758-776 ; RVM:2318 | « « Poser » de la bibliothèque sur le pad 1 (« Mon cri » y était) » (muet) |
| T17-51 | `t17_51_stopAllStopsTheLivePadsWithoutTheTransport` | RVM:4711 ; LiveScreen.kt vers 1240 | « lecture arrêtée, un pad live joue : « ■ Tout » ne l'arrête pas » |
| T17-31 | `t17_31_listeningAloneSaysThePartItWentTo` | RVM:10652-10685 ; AloneListen.kt:51-61 | « « Lead » écouté seul, l'appli passe d'« Intro » à « Drop » sans le dire » |
| T17-57 | `t17_57_aMessageLeavesTheTabsOfTheLiveFree`, `t17_57_aMessageLeavesListenAndShareOfPadLiveFree` | AppRoot.kt:4546-4547 ; RVM:4530 | « (Live) : le message Rect(12,588,348,692) couvre [live_tab_Briques, Pads, Effets, Notes, Acide] » ; « (Pad Live) : le message Rect(12,492,348,596) couvre [padlive_perf_listen, padlive_perf_share] » |
| T17-131 | `t17_131_undoingASoundSaysTheSound` | RVM:13003-13020, 11169 | « son d'une piste changé puis annulé, le message dit « Annulé : les notes » » |
| T17-96 | `t17_96_aKitChosenWearsItsNameOrSaysMySoundsStayed` | RVM:7795-7818 ; A/rhythm/KitAndPadSheets.kt:74-109 | « kit « Classique » choisi, la puce dit « Kit : Perso » et le message [Fait : kit Classique sur les 16 pads] ne dit pas que mes sons sont restés » |
| T17-41 | `t17_41_allToZeroSaysTheVolumesAreBack` | A/mixer/SimpleMix.kt:120, 234 ; RVM:8960 | « « ↺ Tout à zéro » du Mix » (muet) |
| T17-56 | `t17_56_recordTheKnobsSaysItIsTheirMoves` | AppRoot.kt:3565-3566 ; RecordChoice.kt:67, 139 | « « Enregistrer les boutons » ne dit pas que ce sont les mouvements de réglage, pas les notes » |
| T17-81 (doute) | `t17_81_theMicGrantedAfterARefusalStartsTheTake` | `T/human/HumanTester.kt` vers 2330-2350 | **déjà fait** : micro accordé après un refus, la prise part |

T17-81, pour un lot de banc (fichier hors de ma liste, pas touché) : le banc répond par `onRequestPermissionsResult` sans remettre à faux `Activity.mHasCurrentPermissionsRequest`, ce que le vrai Android fait. La demande suivante est alors refusée aussitôt et l'appli ouvre sa fenêtre d'aide. Avec le champ remis, l'aide ne s'ouvre pas et l'enregistrement est lancé.

T17-56 : la phrase « Enregistre tes mouvements de bouton pendant la lecture. » existe, mais près d'un autre bouton (`acid_record`, AcidScreen.kt:457-470) ; le test ne regarde qu'autour du bouton en cause.

## 4. REP-T17-FEUILLES : `eq/rep-rouges-t17-feuilles`, `T/RepT17FeuillesRougesTest.kt`

10 tests, 9 rouges, 1 vert. 10 défauts : 9 ont leur rouge, T17-154 ne se reproduit pas.

| Défaut | Test | Où (faute) | Ce que dit l'échec |
|---|---|---|---|
| T17-118 | `t17_118_theSheetOfTheFirstTrackWearsItsName` | A/ui/AppRoot.kt:5336 (la première piste n'est pas dans `tracks`) | « expected:<[Son de : Grosse corde]> but was:<[Son de : Synthé]> » |
| T17-132 | `t17_132_onlyTheCopySaysItIsACopy` | AppRoot.kt:4676-4690, `Project.copyOf` (Scenes.kt:422-426, marche dans les deux sens) | « la partie d'origine se dit copie de sa copie : « Partie A : copie de la partie D… » » |
| T17-88 | `t17_88_anEmptyPadAsksToChooseASound` | AppRoot.kt:5771 (titre fixe) | « pad vide, la feuille ne s'appelle pas « Choisir un son » : [Changer le son, le pad live 16, Fermer] » |
| T17-91 | `t17_91_aTakeStoppedFromAnotherTabSaysWhereItIs` | RVM:2735-2768 (`placeTake` n'écrit que dans le journal) ; AppRoot.kt:2878 | « prise arrêtée depuis le Mix, rien ne dit qu'elle est gardée ni où » |
| T17-95 | `t17_95_onlyTheSoundThatPlaysIsTicked` | AppRoot.kt:5277 (`current` ignore l'instrument réel) ; RVM:3335 | « expected:<[real_instrument_piano_salamander]> but was:<[synth_sounds_31, real_instrument_piano_salamander]> » |
| T17-151 | `t17_151_thePathWearsTheNameOfThePage` | AppRoot.kt:418-436 (`ToolPage.label`) ; AppSpaces.kt:299-300, 438 | « « 백그라운드 재생 » se lit « 배경 », « 테스트 톤 » se lit « 사운드 » » |
| T17-124 | `t17_124_crashAndFillAreExplainedWhereThePartIsRead` | DrumArrangement.kt:22, PartIntents.kt:12, montrés par Scenes.kt:89 et A/ui/PartHeader.kt:51 | « le nom est nu, sans mot clair : [[Partie : A · Crash], [Partie : A · Fill]] » |
| T17-154 (doute) | `t17_154_thePartTakenOutOfTheSongIsStillNamedWhileItPlays` | non trouvée | **non reproduit** : Refrain retiré du morceau pendant qu'il joue, puis morceau vidé : la position dit encore « Refrain » |
| T17-03-SUITE | `t17_03_suite_restartTouchedTwiceMakesOneSong` | AppRoot.kt:1047-1073 (`switching` posé, jamais lu avant la création) | « chansons créées par deux touches rapides expected:<1> but was:<2> » |
| T12-38-SUITE | `t12_38_suite_undoSaysWhatItUndidOutsideTheModeSimple` | AppRoot.kt:3130 (`if (simple)`), 2857 | « hors du mode Simple, « Annuler » ne dit pas ce qu'il défait » |

À savoir :
- T17-154 : la source ne dit que « cause non trouvée » ; j'ai joué deux chemins, un troisième reste possible. ▶ du pouce dit seulement « Arrêter », sans nommer.
- T17-124 : « Crash » et « Fill » sont comparés par le code (PartIntents 245, Scenes 229, TutoChecks 2167) : changer l'affichage, pas les constantes. Le test attend « cymbale », et « roulement », « transition » ou « relance ».
- T17-91 : le test attend une phrase avec « gard… » et le nom de la piste ou « Audio ». T17-118 vaut pour toute première piste renommée.

## Après relecture : à savoir avant de réparer

- T17-59 : le test veut le dernier morceau **ouvert**. Le choix fait pour la voix (AppRoot.kt:1936-1937) prend le premier de la liste, triée par date de modification (ProjectCatalog.kt:42) : le recopier tel quel resterait rouge.
- T17-38 : la première moitié (« éteinte ») échoue aujourd'hui, la seconde (« rallumée ») ne tourne donc pas encore. Un essai jetable l'a jouée seule : rouge aussi, « touché encore, la piste joue de nouveau : aucune phrase ne le dit ».
- T17-57 : le message se mesure là où il est écrit ; le passer en message système (Toast) reste rouge.
- Les messages sont reconnus par des mots : une bonne phrase qui resterait refusée est un mot à ajouter au test, avec une ligne au rapport du lot (listes connues dans la relecture, « Petits restants »).

## Bilan

52 défauts dans les quatre fiches, 57 tests : 50 rouges, 7 verts. « Déjà fait » : T12-37, REV-L1157, T17-81. Non reproduit : T17-154. Aucun défaut sans test.
Ce qui n'est pas vert : les 50 rouges, voulus. Aucune CI ni suite entière lancée : seulement les quatre classes, chacune sur sa branche.

tests: `:app:testDebugUnitTest --tests '*RepApprootRougesTest'` (16 : 12 rouges), `'*RepT17RetourRougesTest'` (16 : 15 rouges), `'*RepT17AnnulerRougesTest'` (15 : 14 rouges), `'*RepT17FeuillesRougesTest'` (10 : 9 rouges)
fichiers: 4 classes de test neuves, 2 rapports ; aucun fichier existant modifié

- `app/src/test/java/com/pocketstudio/app/RepApprootRougesTest.kt` (`eq/rep-rouges-approot`)
- `app/src/test/java/com/pocketstudio/app/RepT17RetourRougesTest.kt` (`eq/rep-rouges-t17-retour`)
- `app/src/test/java/com/pocketstudio/app/RepT17AnnulerRougesTest.kt` (`eq/rep-rouges-t17-annuler`)
- `app/src/test/java/com/pocketstudio/app/RepT17FeuillesRougesTest.kt` (`eq/rep-rouges-t17-feuilles`)
- `docs/audits/ultra/rep-rouges-approot-rapport.md`, `docs/audits/ultra/rep-rouges-approot-relecture.md` (`eq/rep-rouges-approot`)
