# Rapport du lot T18-03, la découpe (correcteur, 2026-12-28)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/t18-03`, partie de `eq/c18t-49` `e7846a9319`, avec l'intégration `78733ee77a` (paquet 52) fusionnée par `144e984f0d`.
Rouges : `a1d6835bed`, `a7fdb4adf4`, `63bbc1cc73`, `dcd92224d9`. Verts : `75ef5513a7`, `91fada4c1c`, `c2535673e1`, `b80cf803da`.
Une première relecture a trouvé 3 graves dans la réparation, et la garde transverse 1 rouge du lot : rouge `93fbd8f4f3`, vert `837ef40b40`. Une deuxième a trouvé un ↶ qui défaisait deux gestes : rouge `28a614b502`, vert `7a6bb43a8c`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V2-019 | gêne | tenté | T1803BoutsVisiblesTest#at130OnANarrowShortPhone |
| V2-059 | gêne | tenté | T1803BoutsVisiblesTest#inVeryLargeTextOnAShortPhone |
| V2-090 | gêne | tenté | T1803EnvoiVisibleTest#sendsAt130OnANarrowShortPhone |
| V2-046 | gêne | tenté | T1803EnvoiVisibleTest#updateAt130OnANarrowShortPhone |
| V2-045 | gêne | tenté ; deux cas restent (plus bas) | T1803GardeAncienTest#thePartStillKeepsTheOldPieceOnceThePadsAreUpToDate |
| V1-035 | gêne | tenté ; l'ordre était déjà fait (C18t14DemandesTest#theWorkshopOpenedForASongShowsItsPiecesOnlyInOrder) | T1803AtelierDemandesTest#onlyThePiecesIMadeAreInTheWorkshop |

tests: --tests '*T1803*' --tests '*Ec17ThumbRow*' --tests '*RepMotsWholeWordsTest' --tests '*CutBigTextTest' --tests '*CutBout*' --tests '*CutScreenTightTest' --tests '*C18t39*' --tests '*C18t14*' --tests '*C18t49*' --tests '*CutShelf*' --tests '*Workshop*' --tests '*Retouch*' --tests '*Undo*' --tests '*CutModel*'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39LookTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39UpdateKeptTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39UpdateRefusedTest.kt, app/src/test/java/com/pocketstudio/app/remix/RetouchAsksTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1803AtelierDemandesTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1803BoutsVisiblesTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1803EnvoiVisibleTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1803GardeAncienTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1803Kit.kt, app/src/test/java/com/pocketstudio/app/remix/T1803MenuCoupesTest.kt, docs/decisions/t18-03.md, docs/audits/ultra/t18-03-rapport.md, docs/audits/ultra/t18-03-relecture.md

chemin: Remix, découpe à 130 %, téléphone court, courbe et bouts à cocher | test: T1803BoutsVisiblesTest#at130OnANarrowShortPhone
chemin: Remix, découpe en très grands caractères, téléphone court | test: T1803BoutsVisiblesTest#inVeryLargeTextOnAShortPhone
chemin: Remix, découpe, bout choisi, les trois envois | test: T1803EnvoiVisibleTest#sendsAt130OnANarrowShortPhone
chemin: Remix, découpe, barre tirée au doigt, les trois envois | test: T1803EnvoiVisibleTest#sendsOnceThePlacedPieceIsPulledByAFinger
chemin: Remix, découpe, bout de la voix tiré sur la batterie | test: T1803EnvoiVisibleTest#sendsStayWhileAPieceChosenOnTheVoiceIsPulledOnTheDrums
chemin: Remix, découpe, bout déjà posé puis changé, « Mettre à jour aussi » | test: T1803EnvoiVisibleTest#updateAt130OnANarrowShortPhone
chemin: Remix, découpe, après « Mettre à jour aussi » | test: T1803GardeAncienTest#thePartStillKeepsTheOldPieceOnceThePadsAreUpToDate
chemin: Remix, découpe, bout reposé depuis l'atelier dans la même partie | test: T1803GardeAncienTest#putAgainFromTheWorkshopThePartIsNoLongerOld
chemin: Remix, atelier, bouts demandés seulement | test: T1803AtelierDemandesTest#onlyThePiecesIMadeAreInTheWorkshop
chemin: Remix, découpe, plus de 64 bouts entre deux projets | test: T1803AtelierDemandesTest#thePiecesAskedForInAnotherProjectComeBeforeThePlacedOnes
chemin: Remix, découpe, menu « Coupes », découpe déjà trouvée | test: T1803MenuCoupesTest#phrasesChosenInTheMenuAreAskedForEvenWhenTheScreenHadMadeThem
chemin: Remix, découpe, menu « Coupes » puis ↶ | test: T1803MenuCoupesTest#oneUndoTakesBackThePhrasesChosenAndNotTheEndPulledBefore

corrige: V2-019 | gravité: moyen
corrige: V2-059 | gravité: moyen
corrige: V2-090 | gravité: moyen
corrige: V2-046 | gravité: moyen
corrige: V2-045 | gravité: moyen
corrige: V1-035 | gravité: moyen

## Anciens tests adaptés
- C18t39LookTest (3 méthodes) : « J'ouvre l'atelier : je n'y vois que les bouts que j'ai demandés. » remplace « les bouts montrés sont les bouts gardés ».
- C18t39UpdateKeptTest, C18t39UpdateRefusedTest, RetouchAsksTest : « Mettre à jour aussi » est visible sans défiler ; ils ne font plus défiler jusqu'à lui.

## Contrôles
- Avant : 27 tests `T1803`, 27 rouges. Après les deux réparations : la liste « tests: » donne 472 tests, 0 rouge, 1 sauté.
- `garde-transverse.sh` sur `7a6bb43a8c` : 48 classes, 757 tests, vert. Elle avait trouvé `Ec17ThumbRowAfterSeparationTest#theSongsCardOffersItsCutAt200` rouge sur `b80cf803da` : du lot, réparé.
- `RemixParcoursVraieAppliTest` et `ReprisePourquoiV376Test` sur `7a6bb43a8c` : 11 tests, 0 rouge.
- Self-test du banc : `selftest.sh` sur `004f77ab1c` : vert, 401 verts, 0 rouge, 168 sautés.
- Aucun texte neuf : `t18_03.json` n'existe pas. Aucune clé orpheline connue.
- Captures des écrans touchés refaites sur `7a6bb43a8c` et regardées en entier : 18, de 360 à 411 dp de large, à 100 %, 130 % et 200 %. Non commitées.

## Ce qui n'est pas vert
- `ArchitectureRulesTest#oneSoundBrowser` : hérité (`AppRoot.kt`, `rememberPadSoundPicker`), déjà rouge à `e7846a9319`.
- `C18t49ApresAnnulerTest#aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload` : rouge une fois, vert seul et dans les autres passages. Instable, sans lien trouvé avec le lot.
- V2-045, cas 1 : le bout reposé dans la même partie est reconnu seulement si la découpe rouvre pendant que le message de l'atelier est là (6 s). Après, « garde l'ancien » reste affiché à tort. Il faut noter la pose quand elle arrive, dans `StemBoardRouter.landed` (fichier interdit). Ligne voulue : `CutVisits.landedAt(this, sel, landing)`, avec dans `PadPick.kt` une méthode `landedAt` qui range `PadBounds(emptySet(), sel.startFrame, sel.endFrame)` sous la clé de la partie. « Annuler » cette pose ne ramène pas non plus les anciennes bornes.
- V2-045, cas 2 : ces bornes ne vivent qu'en mémoire (`CutVisits`, `PadPick.kt`, interdit) ; l'appli relancée, « garde l'ancien » n'est plus dit.
- V1-035 : les bouts rangés avant cette version n'ont pas de marque, ils restent dans l'atelier.
- Détail : un geste annulé (second doigt) sur une autre piste peut laisser les envois en bas pour un bout posé par l'écran.
- Non joué : « Un bout » entre 500 et 690 dp de haut en gros texte, et une fenêtre très basse (300 dp environ). Non confirmé : un trou possible dans les bouts après ↶ puis « Annuler » du projet.
- Vu à côté, laissé : à 360 dp et 130 %, la durée sur la tuile d'un bout est coupée (« 0:0 » pour « 0:04 »), déjà là avant (`PieceTile`, marge de fin de 44 dp).
- Le commit de fusion `144e984f0d` porte une ligne « Co-Authored-By » qui nomme un modèle, contre la fiche ; pas d'amend permis, il reste. Les suivants n'en ont pas.
- Rien vu sur un téléphone.

## Ajouté après la relecture neuve (textes seuls, aucun code changé)
Relecture de `bfc1b2160e` : 0 bloquant, 0 grave. Ses constats, vérifiés dans le code, non réparés :
- V2-090 et V2-046, téléphone couché (620 dp de large au moins, moins de 560 dp de haut) : les envois et « Mettre à jour aussi » restent en bas de la colonne de droite, qui défile, comme avant le lot (`sendsPinned` exclut `wide`). Non mesuré : les deux phrases ne sont tentées que téléphone debout.
- V2-045, bout remis dans le Live après « Mettre à jour aussi » : l'écran dit encore que le Live garde l'ancien, à tort. Seule une arrivée dans le morceau est reconnue (`spanUse`). Quand des pads venaient d'être mis à jour, la phrase disparaissait avant ce lot : dans ce cas, c'est nouveau.
- « Début ici » ou « Fin ici » touché sans que la barre bouge ne compte pas comme un choix : en texte ordinaire sur un écran court, les envois restent alors dans ce qui défile.
- « moyen », dans les lignes `corrige:`, est le mot du barème de l'outil pour une gêne.
