# REP-PADLIVE : rapport

Branche `eq/rep-padlive`, code `c707447b` (réparation du paquet 44, en bas). État : fiche faite, tout est « tenté ».

## Tentés, rouge puis vert
| Id | Test |
|---|---|
| T12-82 | RepPadlivePadsRoomTest#thePadsStayTouchableWithTheChallengeMoreAndThePackOffer |
| L-R3 (kit) | RepPadliveStateTest#aKitThatFailsEndsTheWait |
| LP-55 | RepPadlivePerfButtonsTest (2 tests) |
| LP-23 | RepPadliveChallengeWhyTest (4 tests) |
| LP-25 | RepPadlivePackNameTest#everyPackNameIsWholeInEveryLanguage |
| LP-34 | RepPadliveRenameTest, RepPadliveStateTest#aPadIsRenamedInOneUndoStep |
| LP-06 | RepPadliveMessageTest#theWordAfterATakeIsNeverWrittenOverThePads |
| LP-40 | RepPadliveStateTest#undoingTheTakeEndsItsWord |
| LP-45 | RepPadliveStateTest#oneBarIsOneBarEverywhere, RepPadliveLoopLengthTest (3 tests) |

## Déjà faits (verts d'emblée)
- LP-30 : RepPadliveChallengeCloseTest#theRightPanelComesBackAsItWas.
- L-R3, moitié pack : RepPadliveStateTest#aPackThatFailsEndsTheWaitAndAClosedChallengeStaysClosed.
- LP-06, lettre rognée à gauche : non retrouvée, la marge est de 12 dp ; le défaut constaté est un autre, corrigé (message par-dessus les pads).

## Trouvé en route
- La première version de LP-23 (une ligne à elle seule) poussait « À moi ! » hors de portée : la garde transverse l'a vu (BenchAmeneesTest, 2 rouges). Réparé, avec son test : RepPadliveChallengeWhyTest#theLineDoesNotPushTheChallengeButtonsDown.

## Prix à payer et restes (relecture neuve)
- À 130 % de texte sur 360 dp, le bouton du défi montre l'étoile seule en en, nl, de, pl, tr, id, ja : la place va au nom du pack (LP-25). À 100 %, rien ne change.
- T12-82 est prouvé en français à 100 % ; à 130 % avec une note affichée, les 48 dp ne sont pas prouvés.
- LP-23 : « À moi ! » ne bouge pas, prouvé à 100 % seulement ; ni 130 % ni couché.
- LP-45 : égal pour des mesures entières. Une prise arrêtée par la limite (16 mesures et 1 s) peut afficher 17 avant de finir à 16.
- LP-34 : le nom se garde à chaque lettre ; effacer tout garde le dernier nom non vide.

## Non pris (hors de la fiche)
- `session/LivePadsCard.kt:283` : même longueur de boucle calculée autrement (LP-45) ; fichier interdit.
- Le message « rangé dans une brique » (`placeInBrick`) ne s'efface pas à l'annulation (LP-40 ne parle que du pad).
- LP-25 dans toutes les langues à 100 % (T17-84) : REP-T17-PADLIVE.
- « Aufnehmen » coupé sur le bouton rouge en allemand à 130 % : vu sur capture, hors de la fiche.

Clés orphelines : aucune.

## Tests
tests: *RepPadlive*, *BenchAmeneesTest, *F15bChallengeRoomTest, *PadLive1ReachTest, *F15ChallengePackTest, *PadLiveTakeAfterTest, *Lot6PadShareTest, *PadLive1ChallengeTempoTest, *PadLiveChallengeListTest, *F43PackButtonNamedTest, *F15TakeUndoConfirmTest, *HumanPadLivePersonasTest, *PadLiveTouchCountTest, *PadLive1PartyTakeTest, *HelpCoverageTest
fichiers: app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PadModes.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveChallengeCloseTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveChallengeWhyTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveLoopLengthTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveMessageTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadlivePackNameTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadlivePadsRoomTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadlivePerfButtonsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveRenameTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveStateTest.kt, project-model/src/main/resources/i18n/*/rep_padlive.json
chemin: Pad Live, défi et « Plus » ouverts | test: RepPadlivePadsRoomTest#thePadsStayTouchableWithTheChallengeMoreAndThePackOffer
chemin: Pad Live, défi, pads en préparation | test: RepPadliveStateTest#aKitThatFailsEndsTheWait
chemin: Pad Live, défi d'un projet à 150 | test: RepPadliveChallengeWhyTest#aFastProjectTellsWhyTheChallengeIsSlowerInEveryLanguage
chemin: Pad Live, « Perf gardée » | test: RepPadlivePerfButtonsTest#listenAndShareAreDrawnAsButtons
chemin: Pad Live, bouton des packs | test: RepPadlivePackNameTest#everyPackNameIsWholeInEveryLanguage
chemin: Pad Live, réglages d'un pad | test: RepPadliveRenameTest#thePadsSettingsHaveItsName
chemin: Pad Live, message après une prise | test: RepPadliveMessageTest#theWordAfterATakeIsNeverWrittenOverThePads

- I18nCatalogTest, les filtres ci-dessus, PadLiveTakeTest, CountWordsTest, TutoReadabilityBudgetTest, TutoLot4Test, Coquille2SeatTest : 113 tests, 0 rouge en `52bf9340`.
- `garde-transverse.sh` : VERT, 14 classes, 551 tests, en `52bf9340`. `selftest.sh` : vert (389 verts, 0 rouge, 167 sautés) en `4808170a`.

## Réparation du paquet 44 (tenté)

- Rouge signalé : `HumanPadLivePersonasTest#karimDjLaunchesRowsHoldsTheFilterAndLooksForTheShare`. Cause prouvée : T12-82, pas LP-23. « Partager » laisse « Plus » ouvert ; au défi, la place gardée aux pads coupait « À moi ! » (30 dp visibles), à 100 BPM sans la ligne LP-23 comme à 125 avec elle. Test : `RepPadlivePadsRoomTest#aChallengeOpenedWithMoreLeftOpenShowsItsButtons`.
- Trois autres rouges de ce lot, trouvés en rejouant tout Pad Live et non signalés :
  - `PadLiveTouchCountTest` : le champ du nom (LP-34) poussait « Changer le son » hors de la feuille (4 gestes, budget 3). Champ mis en bas.
  - `HelpCoverageTest#padLiveSettingsSheet` : ce champ n'avait pas de « ? ». Il en a un (texte neuf, 14 langues).
  - `PadLive1PartyTakeTest#theKeptTakesBandStaysWhileListening` : LP-06 cachait la bande « Perf gardée » (LP-54). Le message se lit dans la bande.
- Leçon : le premier « fini » n'avait pas rejoué toutes les classes Pad Live ni `HelpCoverageTest`. Aucun test ancien n'a été changé pour passer au vert. Classes à proposer pour `garde-classes.txt` : les quatre ci-dessus.
- Trouvé par la relecture neuve : une phrase longue était coupée dans la bande à 130 %. Elle a maintenant toute la bande sauf ✕ ; « Écouter » et « Partager » reviennent après 3,5 s. Test : `RepPadliveMessageTest#everyWordIsWholeInTheKeptBand` (5 phrases, 14 langues, 360×640 debout). Capture de la bande regardée ; la feuille du pad, non.
- Mesuré en `c707447b` : tout Pad Live, les défis, HelpCoverageTest, A11yTargetsFixTest, BenchAmeneesTest, NavigationMapProTest et le siège Pad Live : 618 tests, 0 rouge. `garde-transverse.sh` : VERT, 14 classes, 551 tests. `:project-model:test --tests '*I18n*'` : vert en `3fba6b80` (textes inchangés depuis).
- Rejoué en `ae134cdd` (intégration du moment fusionnée) : Pad Live, défis, siège Pad Live, HelpCoverageTest, BenchAmeneesTest : 581 tests, 0 rouge ; `*I18n*` vert ; garde transverse VERT, 14 classes, 551 tests ; `selftest.sh` vert, 391 verts, 0 rouge, 168 sautés.
- Restes, mineurs : « Plus » reste replié à la fermeture du défi ; pack en chargement avec « Perf gardée » affichée, la ligne et la bande peuvent mordre sur les pads d'environ 20 dp (calcul ; déjà ainsi avant le lot) ; bande non prouvée en couché ; clavier par-dessus le champ du nom non vérifié.
