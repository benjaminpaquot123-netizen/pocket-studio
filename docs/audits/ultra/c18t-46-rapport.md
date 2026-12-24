# Rapport du lot C18T-46 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-46`, partie de `eq/c18t-39` `139c323a3`, qui contient `eq/base-c18t` `ddcdae611` et l'intégration `f63bece5d`.
Rouge : `4fb24beec`. Vert : `363ed31fe`, `b10f1eb68`. Puis la puce sur les menus en très gros texte : rouge `773cc21b9`, vert `72e7b3b37`. Retrait de V1-147 : `73291983d`. Après la première relecture (« Boucle » qui change les bornes, piste vidée à la main) : rouge `5c4e3ce75`, vert `b5ef05943`.
Verts dès leur écriture (gardes, pas des preuves de correction) : `C18t46MoveAndUndoTest#undoGivesTheMenuTheModeOfThePiecesShown`, `C18t46PlaceTest#aMessageLeavesTheCutsPadButtonInItsPlace`, `#aMessageLeavesTheBoardsPadButtonInItsPlace`, `#aMessageLeavesTheBoardsPadButtonInItsPlaceLyingDown`, et les témoins.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V1-044 | gêne | tenté | C18t46ChipTest#theChipCoversNothingOnAShortScreen, C18t46ChipTest#theChipCoversNothingOnTheReferencePhone, C18t46ChipTest#theChipCoversNothingInLargeText, C18t46ChipTest#theChipCoversNothingOnANarrowPhone, C18t46ChipTest#theChipCoversNoMenuInVeryLargeText, C18t46ChipTest#theChipCoversNoMenuInTheLargestText |
| V1-073 | gêne | tenté | C18t46PlaceTest#aTileTickedAtTheBottomStaysInSight, C18t46PlaceTest#aTileTickedAtTheBottomStaysInSightInLargeText |
| V1-077 | gêne | tenté ; planche à 411 × 700, planche couchée et écran de coupe : déjà fait (verts dès le rouge) | C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlace, C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceOnAShortScreen, C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceInLargeText, C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceInTheLargestText, C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceLyingDown, C18t46PlaceTest#aMessageLeavesTheCutsPadButtonInItsPlace |
| C18-remix-165 | gêne | tenté | C18t46PadPickTest#lyingDownTheLastPadCanBeChosen |
| C18-remix-156 | gêne | tenté | C18t46NumberTest#aTouchOnTheNumbersEdgeStillTicksThePiece |
| C18-remix-169 | gêne | tenté | C18t46FingerTest#slidingUpFromTheBigCurveMovesThePage, C18t46FingerTest#slidingUpFromTheBigCurveMovesThePageOnTheReferencePhone, C18t46FingerTest#slidingUpFromTheWholeSongMovesThePage, C18t46FingerTest#slidingUpFromTheLineAboveTheCurveMovesThePage, C18t46FingerTest#slidingUpFromTheLineAboveTheCurveMovesThePageOnTheReferencePhone, C18t46FingerTest#slidingUpBesideALineLeavesTheCutsAsTheyWere, C18t46FingerTest#slidingUpFarFromAnyLineLeavesTheCutsAsTheyWere, C18t46FingerTest#oneFingerAloneStillMovesTheLine |
| V1-232 | détail | tenté | C18t46ChipTest#theChipCountsWhatIsHidden600, C18t46ChipTest#theChipCountsWhatIsHidden660, C18t46ChipTest#theChipCountsWhatIsHidden720, C18t46ChipTest#theChipCountsWhatIsHiddenInLargeText, C18t46ChipTest#theChipCountsWhatIsHiddenInALongList |
| V1-233 | détail | tenté | C18t46ChipTest#theChipCoversNothingOnTheReferencePhone |
| V1-147 | détail | non pris | voir plus bas |
| C18-remix-21 | détail | tenté | C18t46RefusedSendTest#aSilentPieceRefusedIsNotSaidToBeOnAPad |
| C18-remix-63 | détail | tenté | C18t46SendTakenBackTest#aSendTakenBackIsNoLongerSaidToBeOnAPad |
| C18-remix-131 | détail | tenté | C18t46LoopHeardTest#loopTouchedWhileThePieceIsHeardLoopsIt, C18t46LoopHeardTest#loopThatMovesTheEndsOfThePieceHeardDoesNotCutIt |
| C18-remix-151 | détail | tenté | C18t46TotalTest#aShortPieceTickedDoesNotTellNothing |
| C18-remix-152 | détail | tenté | C18t46RetouchBarsTest#theBarsAreThereAfterARetouch, C18t46RetouchBarsTest#aStemEmptiedByHandStaysEmpty |
| C18-remix-170 | détail | tenté | C18t46FingerTest#aPinchAfterASmallSlideOnALineLeavesTheCutsAsTheyWere, C18t46FingerTest#aPinchWithoutASlideLeavesTheCutsAsTheyWere |
| AIL-22 | détail | tenté | C18t46MoveAndUndoTest#aLineMovedAndBroughtBackTicksNothingNew |
| AIL-41 | détail | déjà fait (C18-remix-67, lot C18T-39) | C18t46MoveAndUndoTest#undoGivesTheMenuTheModeOfThePiecesShown |

tests: --tests '*C18t46*' --tests '*.remix.C*' --tests '*.remix.S*' --tests '*.remix.DropOnPart*' --tests '*F51Cut*' --tests '*LoopNotUnder*'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutWave.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46ChipTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46FingerTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46LoopHeardTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46MoveAndUndoTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46NumberTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46PadPickTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46PlaceTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46RefusedSendTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46RetouchBarsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46SendTakenBackTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46TotalTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutLocalNoteScrollTest.kt, docs/decisions/c18t-46.md

chemin: Remix, écran de coupe, puce « ↓ » sur un écran court | test: C18t46ChipTest#theChipCoversNothingOnAShortScreen
chemin: Remix, écran de coupe, puce « ↓ », téléphone de référence | test: C18t46ChipTest#theChipCoversNothingOnTheReferencePhone
chemin: Remix, écran de coupe, puce « ↓ » à 130 % | test: C18t46ChipTest#theChipCoversNothingInLargeText
chemin: Remix, écran de coupe, puce « ↓ » à 360 dp | test: C18t46ChipTest#theChipCoversNothingOnANarrowPhone
chemin: Remix, écran de coupe, puce « ↓ » et menus à 150 % | test: C18t46ChipTest#theChipCoversNoMenuInVeryLargeText
chemin: Remix, écran de coupe, puce « ↓ » et menus à 200 % | test: C18t46ChipTest#theChipCoversNoMenuInTheLargestText
chemin: Remix, écran de coupe, tuile cochée en bas | test: C18t46PlaceTest#aTileTickedAtTheBottomStaysInSight
chemin: Remix, écran de coupe, tuile cochée en bas à 130 % | test: C18t46PlaceTest#aTileTickedAtTheBottomStaysInSightInLargeText
chemin: Remix, planche, message | test: C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlace
chemin: Remix, planche, message, écran court | test: C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceOnAShortScreen
chemin: Remix, planche, message à 130 % | test: C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceInLargeText
chemin: Remix, planche, message à 200 % | test: C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceInTheLargestText
chemin: Remix, planche, message, couché | test: C18t46PlaceTest#aMessageLeavesTheBoardsPadButtonInItsPlaceLyingDown
chemin: Remix, écran de coupe, message | test: C18t46PlaceTest#aMessageLeavesTheCutsPadButtonInItsPlace
chemin: Remix, « Sur quel pad ? », couché | test: C18t46PadPickTest#lyingDownTheLastPadCanBeChosen
chemin: Remix, écran de coupe, numéro d'un bout près d'une coupe | test: C18t46NumberTest#aTouchOnTheNumbersEdgeStillTicksThePiece
chemin: Remix, écran de coupe, glisser vers le haut depuis la courbe | test: C18t46FingerTest#slidingUpFromTheBigCurveMovesThePage
chemin: Remix, écran de coupe, le même, téléphone de référence | test: C18t46FingerTest#slidingUpFromTheBigCurveMovesThePageOnTheReferencePhone
chemin: Remix, écran de coupe, glisser vers le haut depuis la vue d'ensemble | test: C18t46FingerTest#slidingUpFromTheWholeSongMovesThePage
chemin: Remix, écran de coupe, glisser vers le haut depuis la ligne au-dessus de la courbe | test: C18t46FingerTest#slidingUpFromTheLineAboveTheCurveMovesThePage
chemin: Remix, écran de coupe, le même, téléphone de référence | test: C18t46FingerTest#slidingUpFromTheLineAboveTheCurveMovesThePageOnTheReferencePhone
chemin: Remix, écran de coupe, glisser vers le haut à côté d'un trait | test: C18t46FingerTest#slidingUpBesideALineLeavesTheCutsAsTheyWere
chemin: Remix, écran de coupe, glisser vers le haut loin des traits | test: C18t46FingerTest#slidingUpFarFromAnyLineLeavesTheCutsAsTheyWere
chemin: Remix, écran de coupe, un doigt déplace le trait | test: C18t46FingerTest#oneFingerAloneStillMovesTheLine
chemin: Remix, écran de coupe, nombre de la puce, 600 dp | test: C18t46ChipTest#theChipCountsWhatIsHidden600
chemin: Remix, écran de coupe, nombre de la puce, 660 dp | test: C18t46ChipTest#theChipCountsWhatIsHidden660
chemin: Remix, écran de coupe, nombre de la puce, 720 dp | test: C18t46ChipTest#theChipCountsWhatIsHidden720
chemin: Remix, écran de coupe, nombre de la puce à 130 % | test: C18t46ChipTest#theChipCountsWhatIsHiddenInLargeText
chemin: Remix, écran de coupe, nombre de la puce, 14 bouts | test: C18t46ChipTest#theChipCountsWhatIsHiddenInALongList
chemin: Remix, écran de coupe, envoi refusé d'un bout muet | test: C18t46RefusedSendTest#aSilentPieceRefusedIsNotSaidToBeOnAPad
chemin: Remix, écran de coupe, envoi sur un pad annulé | test: C18t46SendTakenBackTest#aSendTakenBackIsNoLongerSaidToBeOnAPad
chemin: Remix, écran de coupe, « Boucle » pendant l'écoute | test: C18t46LoopHeardTest#loopTouchedWhileThePieceIsHeardLoopsIt
chemin: Remix, écran de coupe, « Boucle » pendant l'écoute, bornes changées | test: C18t46LoopHeardTest#loopThatMovesTheEndsOfThePieceHeardDoesNotCutIt
chemin: Remix, écran de coupe, total d'un petit bout | test: C18t46TotalTest#aShortPieceTickedDoesNotTellNothing
chemin: Remix, écran de coupe, « Mesures » après une retouche | test: C18t46RetouchBarsTest#theBarsAreThereAfterARetouch
chemin: Remix, écran de coupe, piste vidée à la main | test: C18t46RetouchBarsTest#aStemEmptiedByHandStaysEmpty
chemin: Remix, écran de coupe, pincer après un petit glissé sur un trait | test: C18t46FingerTest#aPinchAfterASmallSlideOnALineLeavesTheCutsAsTheyWere
chemin: Remix, écran de coupe, pincer sans glisser | test: C18t46FingerTest#aPinchWithoutASlideLeavesTheCutsAsTheyWere
chemin: Remix, écran de coupe, trait déplacé puis remis | test: C18t46MoveAndUndoTest#aLineMovedAndBroughtBackTicksNothingNew
chemin: Remix, écran de coupe, menu « Coupes : » après ↶ | test: C18t46MoveAndUndoTest#undoGivesTheMenuTheModeOfThePiecesShown

corrige: V1-044 | gravité: moyen
corrige: V1-073 | gravité: moyen
corrige: V1-077 | gravité: moyen
corrige: C18-remix-165 | gravité: moyen
corrige: C18-remix-156 | gravité: moyen
corrige: C18-remix-169 | gravité: moyen
corrige: V1-232 | gravité: mineur
corrige: V1-233 | gravité: mineur
corrige: C18-remix-21 | gravité: mineur
corrige: C18-remix-63 | gravité: mineur
corrige: C18-remix-131 | gravité: mineur
corrige: C18-remix-151 | gravité: mineur
corrige: C18-remix-152 | gravité: mineur
corrige: C18-remix-170 | gravité: mineur
corrige: AIL-22 | gravité: mineur

## Anciens tests qui exigeaient le défaut
- `CutLocalNoteScrollTest#theOldMessageBackUnderTheNoteDoesNotPullTheColumnDown` (cette seule méthode, plus le sélecteur de la colonne et ses imports, sur décision du chef) : « Un message s'affiche en bas : la rangée des coupes et ↶ restent exactement à la même place. » (V1-099)
- `CutF20bSendKeepsTest`, `CutJourneyTest` et `StemBoardRouterTest` : aucun changement, verts tels quels.

## V1-147, non pris
« Je touche « Dans le morceau » : l'appli me demande où poser le bout avant de le placer. » Écrit et vert dans `b10f1eb68`, puis retiré par `73291983d` : 19 des 31 parcours du banc attendent la pose immédiate après `cut_to_track`. Il faut changer trois fichiers interdits à ce lot, sous `app/src/benTest/java/com/pocketstudio/bentest/` : `ScenariosRemixMp3.kt` (l. 43, 95), `ScenariosRemix.kt` (l. 108), `RecetteRobot.kt` (l. 114-117). Pour le prendre : annuler `73291983d` et y ajouter un toucher `song_place_own` ou `song_place_start` après `cut_to_track`.

## Contrôles
Joués sur le code final `b5ef05943` ; seuls des textes ont changé ensuite.
- `*RemixParcours*`, `*C18t46*`, `*StemBoard*`, `*CountWords*`, `*F51Cut*`, `*LoopNotUnder*` : 396 cas, 276 sautés, 2 rouges hérités (`CountWordsTest`, plus bas). Les parcours Remix du banc sont verts.
- `*remix.C*`, `*remix.S*`, `*DropOnPart*`, `*HelpCoverage*` : 536 cas, 0 rouge.
- Un essai de tout `*.remix.*` d'un seul coup a été coupé en route sans résultat ; il ne compte pas et a été rejoué par les deux passages ci-dessus. Le paquet `remix` entier avait été vert sur `b10f1eb68`, avant le retrait de V1-147.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 2 rouges hérités.
- `scripts/bench/selftest.sh` : vert (391 verts, 0 rouge, 0 en quarantaine, 168 sautés).
- `:project-model:test` en entier : 1711 cas, 1 sauté, 1 rouge hérité ; joué sur `73291983d`, `project-model` n'a pas changé depuis.
- Captures regardées en entier (non commitées), prises sur `73291983d` et non refaites depuis (la suite ne change aucun dessin) : planche et coupe à 411 × 700, coupe à 360 × 640, et à 360 × 640 en texte 150 %. La puce ne couvre ni menu ni case.

## Ce qui n'est pas vert
- Rouges hérités, non réparés : `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés de `home.json`, `record.json`, `ultra1_export.json`) ; `Tour8KeyboardBigFontTest#phone360At200`.
- Rouges hérités **absents de la liste connue** : `CountWordsTest#everyCountHasItsFormsInEveryLanguage` (polonais et arabe, « Plus de brique libre pour les %d derniers bouts. ») et `CountWordsTest#aCountedWordGoesThroughThePluralRule`. Leurs phrases sont déjà dans `139c323a3`.
- V1-147 : voir plus haut.
- C18-remix-131 : si « Boucle » raccourcit le bout, le premier passage finit hors de lui ; un second « Boucle » à cet instant ne trouve plus le bout sous la ligne et le laisse marqué en boucle. ↶ juste après « Boucle » n'arrête pas le son (déjà dans la base).
- C18-remix-152 : s'il reste d'autres bouts sur la piste, « Mesures » choisi depuis « Un bout » rend la liste existante, avec le trou du bout retouché. Si c'était le seul bout, on arrive sur la piste avec « TES BOUTS · 0 » jusqu'au toucher de « Mesures ».
- V1-232, V1-233 : un bout visible à moitié ou plus n'est pas compté comme caché ; à 200 % sans place, pas de puce, seul le fondu reste ; la puce mord le coin de la vue d'ensemble et n'existe que debout, sous 800 dp de haut, hors « Un bout ».
- C18-remix-63 : même bout sur deux pads puis ↶ : l'appli peut taire « Déjà sur un pad » alors qu'un pad le tient encore.
- C18-remix-169 : un trait tiré plus vers le haut que de côté est lâché, même là où la page ne défile pas.
- « Un bout » : une barre déplacée puis remise laisse un pas ↶ qui ne change rien (hors de la phrase d'AIL-22).
- V1-077 : le message de la planche peut couvrir les autres actions de la carte jusqu'à « OK ».
- Les autres remarques de lecture sont dans `docs/audits/ultra/c18t-46-relecture.md`.
- Clés de texte orphelines de ce lot : aucune (les 14 `c18t_46.json` sont vides).
- Rien vu ni entendu sur un téléphone.
