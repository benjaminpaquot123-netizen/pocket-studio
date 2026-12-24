# Rapport du lot T18-01 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/t18-01`, partie de `9edabfe11`.
Rouges `c361c1fcd`, `731a04495`, `7adee6a1f`, `c2b5a1688`, `ac3c18b06`, `df4f907e2`, `a29dcc116`, `cb9cb46c1` ; verts `424fa31c8`, `75d318c82`, `345db1325`, `467d2875a`, `5f23b91ce`, `9d2926866`, `60cb39890`, `bb9d00de4`, `486b1e6b6`. Intégration fusionnée en `4cb947dd9` (textes seuls).
Choix : `docs/decisions/t18-01.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V1-085 | gêne | tenté | T1801RetoursDraftTest#theTextIsStillThereAfterATouchBesideAndGoneOnceSaved |
| V2-081 | gêne | tenté | T1801DropAsksTest#throwingTheTakeAwayAsksFirst |
| V2-136 | gêne | tenté | T1801PerfBarTest#theLastPerfCanBeHeardAgainOncePadLiveIsOpenedAgain ; #theLastPerfCanBeHeardAgainAfterAnotherProject ; #aPerfEndedByLeavingCanBeHeardAgain ; #closedOncePadLiveIsOpenedAgainItGoesAtOnce ; T1801TakeKeptTest#aTakeWaitingIsStillThereAfterAnotherProject |
| V2-016 | gêne | tenté | T1801DoneBarPlaceTest#playTouchedWhereItWasPlaysAndUndoesNothing |
| V1-030 | gêne | tenté | T1801CloseIsNotUndoTest#undoIsNotWhereCloseWas |
| V2-084 | gêne | tenté | T1801PadSizeTest#thePadsAreNoSmallerAt130 |
| V2-126 | gêne | tenté | T1801PadSizeTest#theNamesAreWholeWithTheEffectsOpen ; #aNameWithHyphensIsWholeWithTheEffectsOpen |
| durée de « Perf gardée » | gêne | tenté | T1801PerfBarTest#theBarSaysTheLengthOfTheLastPerfOnly |
| sortie pendant le placement | gêne | tenté | T1801TakeKeptTest#leftWhileItIsPlacedTheScreenSaysWhereItIs ; #aPadPlacementCutByTheProjectClosingGivesTheTakeBack ; #aBrickPlacementCutByTheProjectClosingGivesTheTakeBack |

Phrases d'acceptation :
- V1-085 : « J'écris une note, je touche à côté, je rouvre la note : mon texte est encore là. »
- V2-081 : « Je touche « Jeter la prise » par erreur : je peux reprendre ma prise. »
- V2-136 : « Je reviens dans Pad Live par « Continuer » : je peux réécouter ma dernière prise. »
- V2-016 : « Je touche « ▶ cette partie » juste après « Écris-moi une ligne » : la ligne joue, elle n'est pas retirée. »
- V1-030 : « Je choisis un son : « Annuler » apparaît ailleurs qu'à la place où était « Fermer ». »
- V2-084 : « Texte à 130 % : les pads gardent au moins leur taille de 100 %. »
- V2-126 : « J'ouvre les effets de Pad Live : je lis encore le nom de chaque pad. »
- durée de « Perf gardée » : « La durée dite est celle de ce qui vient d'être joué. »
- sortie pendant le placement : « La prise ne se perd pas, ne reste pas à moitié posée, et l'écran le dit. »

tests: T1801RetoursDraftTest, T1801DropAsksTest, T1801DoneBarPlaceTest, T1801CloseIsNotUndoTest, T1801PerfBarTest, T1801TakeKeptTest, T1801PadSizeTest, C18t50PadLiveScreenTest

fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt, app/src/main/java/com/pocketstudio/app/retours/RetoursUi.kt, app/src/main/java/com/pocketstudio/app/ui/DoneBar.kt, app/src/test/java/com/pocketstudio/app/T1801DoneBarPlaceTest.kt, app/src/test/java/com/pocketstudio/app/T1801DropAsksTest.kt, app/src/test/java/com/pocketstudio/app/T1801PadSizeTest.kt, app/src/test/java/com/pocketstudio/app/T1801PerfBarTest.kt, app/src/test/java/com/pocketstudio/app/T1801RetoursDraftTest.kt, app/src/test/java/com/pocketstudio/app/T1801TakeKeptTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t50PadLiveScreenTest.kt, docs/decisions/t18-01.md

mesure avant: chaque défaut a au moins un test qui échoue sur son commit rouge ; quatre tests neufs sont des gardes, verts dès le départ à la lecture (undoStillUndoesAndTheCardStillLetsItselfGo, aPerfClosedOrUndoneDoesNotComeBack, aTakeThrownAwayDoesNotComeBack, inPadLiveItIsSaidThereOnly).

mesure après: hauteur d'un pad à 100 % / 130 % (dp) : 360 x 592 : 53,7 / 59,3 ; 360 x 640 : 65,7 / 71,3 ; 360 x 696 : 65,7 / 80 ; 360 x 740 : 76,7 / 82,3 ; 384 x 800 : 91,7 / 95,7 ; 412 x 867 : 108,3 / 111,7. Aucun nom coupé, « Plus » ouvert ou non.

chemin: Retours, texte d'une note | test: T1801RetoursDraftTest#theTextIsStillThereAfterATouchBesideAndGoneOnceSaved
chemin: Pad Live, feuille de la prise jouée | test: T1801DropAsksTest#throwingTheTakeAwayAsksFirst
chemin: Pad Live, bandeau « Perf gardée » | test: T1801PerfBarTest#theBarSaysTheLengthOfTheLastPerfOnly
chemin: Pad Live, rouvert après une perf | test: T1801PerfBarTest#theLastPerfCanBeHeardAgainOncePadLiveIsOpenedAgain
chemin: Pad Live, rouvert après un autre projet | test: T1801PerfBarTest#theLastPerfCanBeHeardAgainAfterAnotherProject
chemin: Pad Live, quitté pendant une perf | test: T1801PerfBarTest#aPerfEndedByLeavingCanBeHeardAgain
chemin: Pad Live, quitté pendant le placement | test: T1801TakeKeptTest#leftWhileItIsPlacedTheScreenSaysWhereItIs
chemin: Barre du haut, « Annuler » et ▶ | test: T1801DoneBarPlaceTest#playTouchedWhereItWasPlaysAndUndoesNothing
chemin: Barre du haut, « Annuler » après « Fermer » | test: T1801CloseIsNotUndoTest#undoIsNotWhereCloseWas
chemin: Pad Live, texte à 130 % | test: T1801PadSizeTest#thePadsAreNoSmallerAt130
chemin: Pad Live, « Plus » ouvert | test: T1801PadSizeTest#theNamesAreWholeWithTheEffectsOpen

corrige: V1-085 | gravité: moyen
corrige: V2-081 | gravité: moyen
corrige: V2-136 | gravité: moyen
corrige: V2-016 | gravité: moyen
corrige: V1-030 | gravité: moyen
corrige: V2-084 | gravité: moyen
corrige: V2-126 | gravité: moyen

## Anciens tests changés
- C18t50PadLiveScreenTest, `theTakesLineDoesNotComeBackAfterTheBigPads` et `aNewTakeOfTheBigPadsIsSaidOnTheWayBack` : ils font défiler jusqu'à « Gros pads » avant de le toucher. Phrase qui le demande : V2-126, « J'ouvre les effets de Pad Live : je lis encore le nom de chaque pad. » Sur 360 x 640, ce bouton est maintenant sous le pli ; la rangée d'effets à demi visible montre que ça défile.

## Restes
- Une prise en attente ne survit pas à l'arrêt de l'appli par le téléphone ; une prise encore en train de s'enregistrer quand le projet se ferme est perdue, comme avant.
- Une seule prise est gardée : celle d'un autre projet la remplace, sans le dire (gêne, cas rare : relecture, constat 4 ; en garder plusieurs coûterait jusqu'à 23 Mo chacune).
- Non pris (détail, consigne du 24/12) : deux placements très rapprochés, le second n'est plus protégé si on quitte à cet instant ; une perf commencée dans Pad Live et finie dans la page Live n'est pas proposée au retour (elle est écrite dans le morceau).
- V2-084 n'est mesurée qu'à 130 % et sans « Perf gardée » à l'écran.

## Trouvé en route
- « Acid-303-Loop » (allemand) coupé en plein mot à 100 % sur les pads de 55 dp : vu par CaptureMatrixPhone360Test, réparé avec V2-126 (rouge `a29dcc116`, vert `bb9d00de4`).

- La première passe de la relecture a trouvé deux graves dans ce lot : ✕ de « Perf gardée » sans effet au retour, et la perf oubliée en ouvrant un autre projet. Réparés, avec la perf finie en sortant (rouge `cb9cb46c1`, vert `486b1e6b6`).

## Clés orphelines
Aucune. Aucun texte neuf : la zone t18_01 n'a pas été créée.

## Tests joués
- Sur `60cb39890` : toutes les classes de Pad Live et T1801 : 625 tests, 0 rouge ; garde transverse, partie appli : 48 classes, 757 tests, verte.
- Sur `bb9d00de4` : les six CaptureMatrix, T1801 et les écrans Pad Live : 890 tests, 0 rouge ; 185 tests voisins, 7 rouges, tous dans des classes données par le chef comme héritées ou instables : T4PadNamesClearOfFxTest (5), C18t07CreationsTest (1), C18t20LivePriseTest (1). Leur rouge n'a pas été rejoué sur la base.
- Sur `486b1e6b6`, code final : T1801 : 20 tests, 0 rouge ; Pad Live et perfs : 858 tests, 0 rouge ; garde transverse entière : partie appli verte, partie langues ROUGE par I18nCatalogTest#noTranslationIsLeftUnused seul (hérité, donné par le chef ; ce lot ne touche aucun catalogue).
- Les six CaptureMatrix et les voisins n'ont pas été rejoués après `bb9d00de4` : la suite ne change ni taille ni mise en page.
- Self-test sur `486b1e6b6` : vert, 401 verts, 0 rouge, 168 sautés.
- Pré-vol : lancé après la relecture ; son résultat est dans le message de fin.
