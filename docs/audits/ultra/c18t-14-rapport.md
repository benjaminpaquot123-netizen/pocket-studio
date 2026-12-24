# Rapport du lot C18T-14 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-14`, partie de `eq/c18t-03` `a24df732`.
Rouge : `a930ccac`. Vert : `342f1bb7`.
Un grave trouvé par une première relecture (l'avertissement « pas gardés » couvert par la fin d'un envoi) et un détail (bout porté envoyé deux fois) : rouge `dbe4755e`, vert `5847c906`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-remix-25 | grave | tenté | C18t14GardeTest#piecesThatCouldNotBeSavedAreSaid |
| C18-remix-161 | gêne | tenté | C18t14BoutPorteTest#aNameTypedIsKeptWhenTheSongAboveIsTouched |
| C18-remix-79 | gêne | tenté | C18t14MesBoutsTest#myPiecesEmptiedNeverOffersADeadButton |
| C18-remix-80 | gêne | tenté | C18t14MesBoutsTest#myPiecesNeverPromisesToEraseTheTracksItKeeps |
| C18-remix-168 | gêne | tenté | C18t14DeuxDoigtsTest#thePieceCarriedIsTheOnePutEvenWhenAnotherFingerTouchesAnotherPiece |
| C18-remix-160 | gêne | tenté | C18t14BoutPorteTest#overTheSongAPieceCarriedByTheFingerReachesTheLastPads |
| C18-remix-159 | gêne | tenté | C18t14BoutPorteTest#inArabicTheLiftedPieceFollowsTheFinger |
| C18-remix-48 | gêne | tenté | C18t14PadsTest#theFirstFreePadWithNoneFreeAnswersInTheWorkshop |
| C18-remix-162 | détail | tenté | C18t14BoutPorteTest#thePadsOpenStayOpenWhenThePhoneIsTurned |
| C18-remix-194 | détail | tenté | C18t14PartiesJumellesTest#aPartThatComesBackIsToldFromItsTwin |
| C18-remix-120 | détail | tenté | C18t14SuiteTest#theNextSongOpensWhenTheOneTouchedIsDeleted |
| C18-remix-122 | détail | tenté | C18t14ChercheTest#aPieceHiddenByAFilterIsNotSaidMissing |
| C18-remix-148 | détail | tenté | C18t14TriTest#theOpenSongTouchedUnderAFilterAnswers |
| C18-remix-153 | détail | tenté | C18t14NomDuBoutTest#theFieldSaysTheNameThePieceKept |
| V1-035 | gêne | ordre : déjà fait ; bouts non demandés : bloqué | C18t14DemandesTest#theWorkshopOpenedForASongShowsItsPiecesOnlyInOrder |

tests: --tests '*C18t14*' --tests '*.remix.Workshop*' --tests '*.remix.C18t03*' --tests '*.remix.PieceSheetTest' --tests '*.remix.Drop*' --tests '*.remix.BusyPad*' --tests '*.remix.Shelf*' --tests '*.remix.Removed*' --tests '*.remix.RepT17Remix*' --tests '*.remix.StemBoard*' --tests '*.remix.RepPlanche*' --tests '*MyPieces*' --tests '*RepApprootRougesTest*'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutShelfStore.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopDock.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopDrag.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopPieceSheet.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14BoutPorteTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14ChercheTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14DemandesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14DeuxDoigtsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14GardeTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14MesBoutsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14NomDuBoutTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14PadsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14PartiesJumellesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14SuiteTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t14TriTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/CutShelf.kt, project-model/src/main/resources/i18n/ar/c18t_14.json, project-model/src/main/resources/i18n/de/c18t_14.json, project-model/src/main/resources/i18n/en/c18t_14.json, project-model/src/main/resources/i18n/es/c18t_14.json, project-model/src/main/resources/i18n/hi/c18t_14.json, project-model/src/main/resources/i18n/id/c18t_14.json, project-model/src/main/resources/i18n/it/c18t_14.json, project-model/src/main/resources/i18n/ja/c18t_14.json, project-model/src/main/resources/i18n/ko/c18t_14.json, project-model/src/main/resources/i18n/nl/c18t_14.json, project-model/src/main/resources/i18n/pl/c18t_14.json, project-model/src/main/resources/i18n/pt-BR/c18t_14.json, project-model/src/main/resources/i18n/tr/c18t_14.json, project-model/src/main/resources/i18n/zh-CN/c18t_14.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t14ModelTest.kt, docs/decisions/c18t-14.md, docs/audits/ultra/c18t-14-rapport.md, docs/audits/ultra/c18t-14-relecture.md

chemin: Remix, atelier et « Mes bouts », bouts pas gardés | test: C18t14GardeTest#piecesThatCouldNotBeSavedAreSaid
chemin: Remix, « Mes bouts », nom tapé puis morceau touché | test: C18t14BoutPorteTest#aNameTypedIsKeptWhenTheSongAboveIsTouched
chemin: Remix, « Mes bouts » vidé | test: C18t14MesBoutsTest#myPiecesEmptiedNeverOffersADeadButton
chemin: Remix, « Mes bouts », supprimer une chanson | test: C18t14MesBoutsTest#myPiecesNeverPromisesToEraseTheTracksItKeeps
chemin: Remix, atelier, deux doigts | test: C18t14DeuxDoigtsTest#thePieceCarriedIsTheOnePutEvenWhenAnotherFingerTouchesAnotherPiece
chemin: Remix, « Mes bouts », bout porté jusqu'aux derniers pads | test: C18t14BoutPorteTest#overTheSongAPieceCarriedByTheFingerReachesTheLastPads
chemin: Remix, atelier en arabe, bout soulevé | test: C18t14BoutPorteTest#inArabicTheLiftedPieceFollowsTheFinger
chemin: Remix, atelier, « Sur un pad », 16 pads pris | test: C18t14PadsTest#theFirstFreePadWithNoneFreeAnswersInTheWorkshop
chemin: Remix, atelier, téléphone tourné | test: C18t14BoutPorteTest#thePadsOpenStayOpenWhenThePhoneIsTurned
chemin: Remix, atelier, « Dans quelle partie ? » | test: C18t14PartiesJumellesTest#aPartThatComesBackIsToldFromItsTwin
chemin: Remix, atelier, chanson ouverte supprimée | test: C18t14SuiteTest#theNextSongOpensWhenTheOneTouchedIsDeleted
chemin: Remix, atelier, recherche sous un tri | test: C18t14ChercheTest#aPieceHiddenByAFilterIsNotSaidMissing
chemin: Remix, atelier, titre touché pendant un tri | test: C18t14TriTest#theOpenSongTouchedUnderAFilterAnswers
chemin: Remix, atelier, fiche d'un bout, nom déjà pris puis OK | test: C18t14NomDuBoutTest#theFieldSaysTheNameThePieceKept
chemin: Remix, écran de coupe, geste après un refus d'écriture | test: C18t14GardeTest#theCutScreenSaysItWithItsNextGesture
chemin: Remix, atelier, titre d'une chanson repliée pendant un tri | test: C18t14TriTest#theFoldedSongTouchedUnderAFilterAnswers
chemin: Remix, écran de coupe, envoi pendant que l'écriture échoue | test: C18t14GardeTest#aSendNeverCoversThatThePiecesAreNotKept
chemin: Remix, atelier, deuxième doigt sur une destination pendant un port | test: C18t14DeuxDoigtsTest#aPieceCarriedIsPutOnceWhenAnotherFingerTouchesATarget

corrige: C18-remix-25 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; le test cité refait le geste
corrige: C18-remix-161 | gravité: moyen
corrige: C18-remix-79 | gravité: moyen
corrige: C18-remix-80 | gravité: moyen
corrige: C18-remix-168 | gravité: moyen
corrige: C18-remix-160 | gravité: moyen
corrige: C18-remix-159 | gravité: moyen
corrige: C18-remix-48 | gravité: moyen
corrige: C18-remix-162 | gravité: mineur
corrige: C18-remix-194 | gravité: mineur
corrige: C18-remix-120 | gravité: mineur
corrige: C18-remix-122 | gravité: mineur
corrige: C18-remix-148 | gravité: mineur
corrige: C18-remix-153 | gravité: mineur

## V1-035, la part bloquée
Rouge vu pendant l'écriture du test : trois bouts demandés, cinq dans l'atelier (« Phrase 1, Bout 1, Phrase 2, Phrase 3, Phrase 4 », attendu 3). Lu dans `CutModel.kt` : ce que l'écran de coupe place tout seul se range avec le premier geste. L'étagère ne sait pas distinguer un bout placé par l'écran d'un bout demandé ; la réparation est dans `CutModel.kt`, hors de la liste. Le test livré garde seulement ce qui tient : les bouts de la chanson, dans l'ordre. Les autres chansons restent, repliées (W3).

## Contrôles
- Avant : 30 tests `C18t14`, 16 rouges comptés à l'écriture (15 recomptés par le relecteur sur `a930ccac`). Après : verts, avec les anciens tests des fichiers touchés (456 tests avec ceux de l'écran de coupe, 0 échec).
- Rejoués sur `5847c906` : `:project-model:test` entier et `garde-transverse.sh`. `:project-model:test` : 1711 tests, 1 rouge hérité, `I18nCatalogTest.noTranslationIsLeftUnused` (7 clés de `home.json`, `record.json`, `ultra1_export.json`, aucune de ce lot).
- `garde-transverse.sh` : 48 classes, 754 tests ; ce même rouge et `Tour8KeyboardBigFontTest#phone360At200` (hérité, réparé par C18T-10).
- Self-test du banc : `selftest.sh` sur `5847c906` : vert, 391 verts, 0 rouge, 168 sautés.
- Clés orphelines créées par ce lot : aucune signalée par `I18nCatalogTest`.

## Ce qui n'est pas vert
- V1-035 (part bloquée) et les deux rouges hérités ci-dessus.
- C18-remix-120, en partie : avec beaucoup de chansons (8 debout, 5 couché), la suivante s'ouvre hors de vue, la liste n'y remonte pas (relecture, D1).
- C18-remix-25 : une longue écoute ou « Annuler » remplace l'avertissement sur l'écran de coupe jusqu'au changement suivant ; l'atelier le garde (D3). La raison « téléphone plein » n'a pas de test.
- C18-remix-161 : nom tapé sans OK, « Supprimer » puis « Annuler » : l'ancien nom revient (D4). C18-remix-48 : à 200 %, la ligne est sous les 16 pads (D5). C18-remix-153 : le nom vidé marche, sans test livré.
- Laissé : pistes d'une chanson retirée de l'atelier, le ménage peut les effacer plus tard si aucun projet ne s'en sert ; le titre se décale un peu quand sa flèche disparaît pendant un tri ; un doigt qui attend plus de 600 ms au bord du panneau le fait défiler, le pad visé change alors (il reste allumé en vert).
- Rien vu sur un téléphone ; traductions non relues par un natif.
