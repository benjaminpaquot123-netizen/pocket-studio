# Rapport du lot C18T-49 (correcteur) : Remix, Morceau, planche et réglages

Branche `eq/c18t-49`, partie de cc4fc393d7, avec les têtes finies des lots 83 (ef619d13b2), 24 et 76b (77cb1adb0b), puis l'intégration du moment (0c65c86e66, textes seulement). État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Choix : `docs/decisions/c18t-49.md`.

| Défaut | Phrase d'acceptation | État | Preuve (rouge avant, vert après) |
|---|---|---|---|
| C18-remix-89 | « Quand j'ai retiré la chanson du morceau comme l'appli me le demande, je peux la supprimer. » | tenté, en partie (ci-dessous) | C18t49PoubelleTest#aSongTakenOutOfAProjectOpenedAgainIsNotAskedOutOfItAgain, #aCopyFromBeforeOfAProjectInTheBinIsStillTheCopy, #aSongPlayedByAProjectAndHeldByACopySaysBoth |
| C18-remix-202 | « Dans une partie qui joue un passage, la frise montre ce passage, pas les quatre pistes de la chanson. » | tenté | C18t49FriseDuPassageTest |
| C18-remix-186 | « Quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures, quels que soient son tempo et son premier temps. » | tenté | C18t49HuitMesuresTest#eightBarsMakeASongOfEightBarsWhateverTheTempo |
| C18-remix-15 | « Après Annuler, je choisis une autre chanson et elle se sépare ; s'il faut attendre, l'écran dit pourquoi, avec la vraie raison. » | tenté | C18t49ApresAnnulerTest#aSongChosenRightAfterCancelIsSeparatedOnceThePassEnds, #aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload |
| V1-120 | « Je pose la voix sur un pad puis je touche « Voir » : ce pad apparaît, choisi. » | tenté, en partie (ci-dessous) | C18t49AllerVoirTest#seeAfterTheVoiceOnALivePadShowsThatPad, #seeAfterTheVoiceShowsThatPadOnASmallPhone, #seeAfterTheVoiceOnADrumPadShowsThatPad |
| V1-052 | « J'ouvre la découpe depuis un pad de batterie : le bout choisi arrive sur ce pad. » | tenté | C18t49AllerVoirTest#theCutOpenedFromADrumPadSendsThePieceThere |
| V1-078 | « Je touche « Mettre dans mon projet » : la page s'ouvre en haut de la chanson posée, titre visible. » | tenté | C18t49HautDePageTest#theSongPutInTheProjectIsShownFromItsTitle |
| V1-029 | « Je touche « Aller aux pads » : les pads s'affichent, avec mon bout dessus. » | tenté | C18t49AllerVoirTest#goToThePadsShowsThePadOfThePiece |
| V1-090 | « J'ouvre la fiche d'un pad de batterie : un bouton l'envoie vers un pad du Live. » | tenté | C18t49AllerVoirTest#theDrumPadsSheetSendsItToALivePad, #aPadWithTheKitsSoundGoesToALivePadOnce |
| V1-111 | « Je quitte la ligne du temps puis j'y reviens : le zoom et la position sont les mêmes. » | tenté | C18t49AllerVoirTest#theTimelineIsFoundAgainAsItWasLeft |
| C18-morceau-09 | « La feuille d'une partie se comporte pareil depuis la liste et depuis la ligne du temps, et ne dit “Fait” que si c'est fait. » | tenté | C18t49PartSheetTest |
| C18-parcours-14 | « quitter vite l'appli, même deux fois, ne ferme pas mon morceau et n'annonce pas un plantage. » | tenté | C18t49QuitteViteTest#leavingTheAppQuicklyTwiceIsNotTakenForACrash, #leavingTwiceWhileTheSongIsStillReadIsNotTakenForACrash |

Verts d'emblée, donc témoins et pas preuves : les `control…`, `C18t49AllerVoirTest#theCutLeftForgetsTheDrumPad`, `C18t49HautDePageTest#theSongPutInTheProjectIsShownOnALyingTablet`.

Deux paires de commits sont mal découpées. Le correctif de 186 (`remixStepsUntil`) est dans 1f2f00b9ee, avec le vert de 202 : le vert de 186 (4bf73a4241) est vide. Le texte d'attente de 15 est dans dfc923d83a, avec le vert de 89.

## Déjà fait

- C18-remix-59, « Quand je demande à découper une chanson, c'est elle qui s'ouvre, même si une autre était ouverte. » : C18t49DecoupeOuverteTest#theLibrarysCutOpensThatSongEvenWithAnotherCutOpen.
- C18-remix-60, « Retour » quitte la découpe du premier coup, même après ↶ : C18t49DecoupeOuverteTest#backLeavesTheCutAfterTheBarsUndo.
- C18-rythme-144 : C18t91bBoardRouterTest#aPieceAskedForWhileASoundIsPreparedAsksToWait, #control_aPieceAskedForAtRestIsGiven.
- C18-rythme-178 : C18t91bLimitsTest#aPieceOnALivePadInThreeFourLoopsOnWholeBars, #twoBarsToLiveInThreeFourLastSixBeats ; C18t88PadsTest#aBarOfThreeFourLoopsOnThreeBeats.

## Non pris

- C18-remix-189, C18-remix-177 : détail, consigne du 24/12.

## En partie

- **C18-remix-89.** Tant que la copie d'avant la dernière séance tient la chanson (protection voulue, C18-parcours-04), la suppression reste refusée : la phrase d'origine n'est donc pas tenue à la lettre dans ce cas. La fenêtre n'exige plus ce qui est déjà fait : elle dit qui garde la chanson et quand elle se libère.
- **V1-120, dans la planche.** Après une pose sur un pad de batterie, la réponse de la planche n'a pas « Voir » : ce bouton est dans `StemBoardScreen.kt`, hors liste. La découpe, elle, l'a. Lignes voulues, jamais compilées ni testées. Dans `StemBoardScreen.kt`, `BoardAnswer` (nouveau paramètre `onDrums: (() -> Unit)?`, à passer depuis `AppRoot.kt` comme pour la découpe) :
  ```kotlin
  val drums by remember(work) { derivedStateOf { actions.router()?.tellsOfDrums(work.value.message) == true } }
  val go = if (placed) onSee else if (live) onLive else onDrums.takeIf { drums }
  ```

## Suites de la première relecture

Relecture sur 943d317bac : 0 bloquant, 1 grave, 5 gênes. Tests rouges en e4c404ffa6, correctifs en fa54bd8791.

- Grave (C18-parcours-14) : l'appli quittée pendant « Ouverture du projet… », avant tout écran, comptait encore comme un plantage. Cet essai seul est maintenant décompté ; un vrai plantage d'avant reste compté. `C18t49QuitteViteTest#leavingTwiceWhileTheSongIsStillReadIsNotTakenForACrash`, `#leavingOnceDoesNotForgetTheCrashesBefore`.
- V1-090 : un son du kit illisible est dit dans la fiche (`C18t49AllerVoirTest#aKitSoundThatCannotBeReadIsSaid`) ; un autre son du même nom n'est plus pris pour celui du kit (`#anotherSoundOfTheSameNameIsNotTheKits`). Un ancien échec n'est plus annoncé pour un pad bien posé : corrigé sans test à lui.
- V1-052 : un premier bout muet ne fait plus oublier le pad choisi (`C18t49AllerVoirTest#aSilentPieceDoesNotLoseTheDrumPadChosen`).
- C18-remix-202 : le bloc d'un passage ne montre plus la courbe de la chanson, mais un trait neutre (`C18t49FriseDuPassageTest#aPassagesBlockDoesNotDrawTheSongsCurve`).
- C18-remix-15 : l'attente n'est plus mise sur le compte d'une séparation annulée quand c'est le téléchargement du modèle de génération qui finit. Corrigé sans test à lui.

## Suites de la seconde relecture

- Grave (V1-029, V1-120) : le bon pad était choisi, mais le Live descendait au bout de ses réglages, le pad hors de vue, sur grand écran aussi. Rouge 6b5be5df61, vert 2add575251 : le Live s'ouvre sur ses pads, les réglages se referment, et le pad reste encadré, entier à l'écran, jusqu'à un toucher. « Régler les pads » les ouvre toujours. `C18t49AllerVoirTest#goToThePadsShowsThePadOfThePiece`, `#seeAfterTheVoiceOnALivePadShowsThatPad`, `#seeAfterTheVoiceShowsThatPadOnASmallPhone`.
- Gêne de la troisième relecture (V1-120) : après « Voir », « Régler les pads » ouvrait le pad 1 au lieu du pad montré. Rouge ef406cbccd, vert f660089fbc ; `#thePadsSettingsAfterSeeAreThatPads`. Ouvrir les réglages d'un pad, plein écran compris, efface aussi l'encadré (ce dernier chemin n'a pas de test).
- Les tests d'avant cherchaient le pad sans vérifier qu'il se voyait. Celui du petit écran n'a pas été vu rouge pour ce défaut : au tour rouge, sa mise en place était mauvaise (corrigée depuis) ; l'image d'avant, elle, montrait le défaut.

## Laissés par la seconde relecture (détails)

- `SeparationService` : quand on attend la fin du téléchargement de génération, l'écran ne donne pas de raison ; après l'annulation du seul téléchargement du modèle de séparation, il parle d'une séparation annulée.
- « Dans le Live » d'un son du kit : si la bibliothèque se ferme pendant la lecture, la fiche reste sur « … vers le pad live » ; deux touches très rapides peuvent faire une copie.
- Ouverture quittée pendant la lecture, reprise, puis plantage au montage des écrans : cet essai n'est pas compté, le secours vient un essai plus tard.

## Tests changés

- `CutStaleMessageTest#theMessageLeavesAloneAndOkStillClosesIt` et `CutLeftThumbD2Test#d3b_sendButtonsStayAfterMessage` attendaient 5 s que le message d'une pose sur un pad parte seul. Ce message porte maintenant « Voir » (V1-120), donc il reste 10 s, comme tout message à bouton de l'appli (`MESSAGE_WITH_ACTION_MS`), puis part seul. La phrase de V1-120 remplace cette durée, citée dans les deux tests ; rien d'autre n'y change.

## Ce qui n'est pas vert

- `I18nCatalogTest#noTranslationIsLeftUnused` : 3 clés sans emploi, toutes de `tuto_house.json`, hors de ce lot. À cause de lui seul, la garde transverse sort en code 1.
- `C18t07CreationsTest#myVoiceWithTheListUnreadSinceBeforeHomeNeverGoesOverLive` : instable (annoncé tel). Rouge dans le grand tour, vert rejoué.

## Mesuré

- Sur 9cea013376 et avant : les anciens tests des fonctions touchées, 358 classes, 1395 tests, 3 rouges : l'instable ci-dessus et les deux tests changés plus haut, verts depuis (rejeu de 44 tests).
- `:project-model:test` en entier : 2460 tests, 1 sauté, 2 rouges : celui ci-dessus et `dutchAndEnglishWording` (guillemets de `es` et `it`, corrigé en 0f4641dd41, vert depuis). Le modèle n'a pas changé depuis.
- Sur fa54bd8791 : `C18t49*` et les tests de l'ouverture, de la séparation, du remix et de la planche : 491 tests, verts, sauf la clé ci-dessus.
- Sur fa54bd8791, `scripts/bench/garde-transverse.sh` en entier : 48 classes, 757 tests, verts ; langues rouges (ci-dessus).
- Sur daa2eee511 (même code que f660089fbc), `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 168 sautés connus.
- Sur f660089fbc (dernier code) : garde transverse en entier, 48 classes, 757 tests, verts, langues rouges de la même clé ; puis 120 classes liées aux pads du Live et à la planche, 1301 tests dont 411 sautés (surtout des sièges), 0 rouge.
- Regardés en entier, à 130 % sur 360 dp, en français : la découpe après une pose dans le Live et sur la batterie, le Live ouvert par « Voir » (avant et après la correction), les pads de la batterie, la fiche d'un pad avant et après « Dans le Live », la page Remix, la ligne du temps. Le reste se lit en entier.

## Pas vérifié

- `C18t49AllerVoirTest#theCutLeftForgetsTheDrumPad` a rougi une fois sur 2add575251, dans un tour de 120 classes : un message était affiché, mais le bout n'était sur aucun pad live. Cause inconnue. Rejoué 36 fois de suite, machine chargée : 36 verts. Le test écrit maintenant le message affiché, pour trancher si cela revient.
- L'ouverture d'un projet : les tests ne jouent ni un départ avant la marque, ni le vrai `ProjectGate`.
- « Voir » vers le Live : ni téléphone couché ni tablette côte à côte.
- V1-090 : le son du kit envoyé au Live est toujours rendu avec la version 3 du kit (`kitVoice`) ; il peut différer un peu dans un projet d'une autre version. Sans moteur audio, la fiche dit « Ce son n'a pas pu être lu. ».
- Les traductions neuves (14 langues) n'ont pas été relues par un natif.
- Rien n'a été vu ni entendu sur un téléphone.

tests: --tests '*.C18t07CreationsTest' --tests '*.C18t14BoutPorteTest' --tests '*.C18t32RetourAssistantTest' --tests '*.C18t33PoubelleTest' --tests '*.C18t34OuvertureTest' --tests '*.C18t43GuideTest' --tests '*.C18t76bLibraryNamesTest' --tests '*.C18t88PadsTest' --tests '*.C18t91bBoardRouterTest' --tests '*.C18t91bLimitsTest' --tests '*.CutLeftThumbD2Test' --tests '*.CutStaleMessageTest' --tests '*.FinalAuditDataAppTest' --tests '*.HelpCoverageTest' --tests '*.SessionSynthTimelineFitTest' --tests '*.RemixStemEditsJourneyTest' --tests '*.SeparationAfterLostCancelTest' --tests '*.SeparationServiceTest' --tests '*.StemBoardRouterTest' --tests '*.TrackSendSaysWhereTest' --tests '*.WhatPlaysTest' --tests '*.Tour3RenameIdleTest' --tests '*.C18t34CopieTest' --tests '*.RepRvmUnreadableTest' --tests '*.RestoredPhoneTest' --tests '*.UpgradeFromReleasesTest' --tests '*.LivePadsFullScreenTest' --tests '*.C18t57aLivePadsMicTest' --tests '*.C18t36LivePadsTest' --tests '*.Restes1Cma97PadsHelpTest' --tests '*.LiveScreenTest' --tests '*.C18t41LiveScrollTest' --tests '*.LiveGesturesTest' --tests '*.StillPadsEverywhereTest'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/journey/C18t49QuitteViteTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t49PartSheetTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49AllerVoirTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49ApresAnnulerTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49DecoupeOuverteTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49FriseDuPassageTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49HautDePageTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49HuitMesuresTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t49PoubelleTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutLeftThumbD2Test.kt, app/src/test/java/com/pocketstudio/app/remix/CutStaleMessageTest.kt, docs/decisions/c18t-49.md, project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt, project-model/src/main/kotlin/com/pocketstudio/model/StemEdits.kt, project-model/src/main/resources/i18n/ar/c18t_49.json, project-model/src/main/resources/i18n/de/c18t_49.json, project-model/src/main/resources/i18n/en/c18t_49.json, project-model/src/main/resources/i18n/es/c18t_49.json, project-model/src/main/resources/i18n/hi/c18t_49.json, project-model/src/main/resources/i18n/id/c18t_49.json, project-model/src/main/resources/i18n/it/c18t_49.json, project-model/src/main/resources/i18n/ja/c18t_49.json, project-model/src/main/resources/i18n/ko/c18t_49.json, project-model/src/main/resources/i18n/nl/c18t_49.json, project-model/src/main/resources/i18n/pl/c18t_49.json, project-model/src/main/resources/i18n/pt-BR/c18t_49.json, project-model/src/main/resources/i18n/tr/c18t_49.json, project-model/src/main/resources/i18n/zh-CN/c18t_49.json

chemin: Remix, supprimer une chanson séparée | test: C18t49PoubelleTest#aSongTakenOutOfAProjectOpenedAgainIsNotAskedOutOfItAgain
chemin: Remix, choisir une chanson après Annuler | test: C18t49ApresAnnulerTest#aSongChosenRightAfterCancelIsSeparatedOnceThePassEnds
chemin: Remix, Mettre dans mon projet | test: C18t49HautDePageTest#theSongPutInTheProjectIsShownFromItsTitle
chemin: Découpe, Sur les pads puis Voir | test: C18t49AllerVoirTest#seeAfterTheVoiceOnALivePadShowsThatPad
chemin: Bibliothèque ouverte depuis un pad de batterie, Découper | test: C18t49AllerVoirTest#theCutOpenedFromADrumPadSendsThePieceThere
chemin: Mes bouts, Aller aux pads | test: C18t49AllerVoirTest#goToThePadsShowsThePadOfThePiece
chemin: Fiche d'un pad de batterie, Dans le Live | test: C18t49AllerVoirTest#theDrumPadsSheetSendsItToALivePad
chemin: Morceau, frise d'une partie qui joue un passage | test: C18t49FriseDuPassageTest#theStructureShowsThePassageNotTheFourTracksOfTheSong
chemin: Morceau, feuille d'une partie depuis la liste | test: C18t49PartSheetTest#theListsSheetNeverSaysDoneWhenNothingChanged
chemin: Morceau, ligne du temps quittée puis rouverte | test: C18t49AllerVoirTest#theTimelineIsFoundAgainAsItWasLeft
chemin: Ouverture de l'appli après une sortie rapide | test: C18t49QuitteViteTest#leavingTheAppQuicklyTwiceIsNotTakenForACrash

ne corrige pas: C18-remix-89 : réglé en partie seulement, voir « En partie »
corrige: C18-remix-202 | gravité: moyen
corrige: C18-remix-186 | gravité: moyen
corrige: C18-remix-15 | gravité: moyen
ne corrige pas: V1-120 : la planche n'offre pas « Voir » après un pad de batterie (StemBoardScreen.kt, hors liste)
corrige: V1-052 | gravité: moyen
corrige: V1-078 | gravité: moyen
corrige: V1-029 | gravité: moyen
corrige: V1-090 | gravité: moyen
corrige: V1-111 | gravité: moyen
corrige: C18-morceau-09 | gravité: moyen
corrige: C18-parcours-14 | gravité: moyen
