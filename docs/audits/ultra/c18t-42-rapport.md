# Rapport du lot C18T-42 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-42`, partie de `eq/c18t-33` 6eb64e9fb.
Rouges : `de62dfb6d`, puis après une première relecture `d5ce9eabd`. Verts : `0e930b619`, `cec0fa685`, `be706a319`, `bf7ea1d57`, puis `7c0dbe557` (dernier code).
Choix : `docs/decisions/c18t-42.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-remix-163 | gêne | tenté | C18t42DoigtTest#slidingThePageUpWithAFingerOnACurveKeepsTheStretchChosen ; #slidingThePageUpWithAFingerOnACurveMovesThePage ; #slidingAlongACurveOnTheSamePageStillChooses |
| C18-remix-70 | gêne | tenté | C18t42ArretTest#touchingTheWaveNeverLeavesAPassagePlayingWithoutAStop ; #zoomingWithTwoFingersLetsThePassagePlay |
| V1-109 | gêne | tenté | C18t42LisibleTest#theBoardSaysItsTitleTheSongAndTheStretchWhole ; #theLargestLettersKeepTheTitleWhole |
| C18-remix-183 | détail | tenté | C18t42TropLongTest#anInstrumentNeverSpeaksOfAPad ; #theLiveCellNeverSpeaksOfAPad |
| C18-remix-172 | détail | tenté | C18t42AnnulerTest#undoingASecondPadDoesNotMakeTheFirstOneForgotten ; #theProjectsOwnUndoDoesNotMakeTheFirstPadForgotten ; #aPieceOnAPadIsKnownAgainWhenTheAppRestarts ; #aPadOfBeforeTheRestartSurvivesTheProjectsOwnUndo ; C18t42ShelfTest#aPieceWhoseEndMovedIsNoLongerTheOneOnThePad ; #aMarkPutBackDoesNotPassForTheSoundOfNow |
| C18-remix-14 | détail | tenté | C18t42MorceauTest#severalPiecesInTheSongSayWhereInTheWorkshop |
| C18-remix-124 | détail | tenté | C18t42LotTest#undoOfThreePiecesSentTogetherTakesTheThreeBack |
| C18-remix-22 | détail | tenté | C18t42PhrasesTest#phrasesLeftOutAreSaid |
| C18-remix-171 | détail | tenté | C18t42AnnulerTest#undoingTheSecondPutInTheSamePartKeepsTheBadgeOfTheFirst ; #undoingAFourthPutGivesTheThreePlacesBack |
| C18-remix-175 | détail | tenté | C18t42DoigtTest#aFingerHeldStillBesideAHandleLeavesTheStretchAsItWas |
| C18-remix-164 | détail | tenté | C18t42DoigtTest#aPinchBegunNearAHandleLeavesTheStretchAsItWas ; #aPinchAcrossTwoCurvesLeavesTheStretchAsItWas ; #aPinchAcrossTwoCurvesAfterASlideLeavesTheStretchAsItWas ; #afterAPinchAcrossTwoCurvesOneFingerChoosesAgain |
| V1-202 | détail | tenté | C18t42LisibleTest#aLongSongNameIsReadWholeInTheHeaderOfTheBoard ; #aLongSongNameIsReadWholeInTheWorkshop |
| V1-226 | détail | tenté | C18t42LisibleTest#aTrackCutInTheMixSaysSoOnTheBoard |
| V1-149 | détail | tenté | C18t42LisibleTest#theTracksKeepTheirNamesClearWhileTheCurvesLoad |
| AIL-20 | détail | tenté pour le nom ; mise à jour non prise | C18t42NomDuPadTest#aPadOfPageBIsCalledByTheNameItsScreenGives |

Phrases d'acceptation :
- C18-remix-163 : « Glisser vers le haut fait défiler la page, même depuis une courbe, et mon passage reste choisi ; glisser de côté choisit toujours. »
- C18-remix-70 : « Tant qu'un passage joue, je vois toujours de quoi l'arrêter, ou il s'arrête quand je le lâche. »
- V1-109 : « Dans le tableau des pistes, le titre, le nom de la chanson et le passage choisi se lisent en entier. »
- C18-remix-183 : « Quand un bout est trop long pour l'endroit que j'ai choisi, l'appli me parle de cet endroit, pas d'un pad. »
- C18-remix-172 : « Tant que ce bout est sur un pad live, « Le premier pad libre » me dit lequel et ne pose pas de copie, même si j'ai annulé un autre envoi. »
- C18-remix-14 : « Plusieurs bouts mis dans le morceau ont dans l'atelier la même marque qu'un seul. »
- C18-remix-124 : « Quand j'envoie plusieurs bouts ensemble, “Annuler” les reprend tous, ou ne m'est pas proposé. »
- C18-remix-22 : « S'il y a plus de phrases que de pads, le message dit combien sont restées de côté. »
- C18-remix-171 : « Après « Annuler », le bout affiche exactement les endroits qu'il affichait avant cet envoi. »
- C18-remix-175 : « Tant que je ne fais pas glisser le doigt, le passage choisi ne change pas, même si je reste appuyé près d'une poignée. »
- C18-remix-164 : « Zoomer à deux doigts ne change jamais le passage choisi. »
- V1-202 : « J'ouvre une chanson au nom long : son nom se lit en entier au moins à un endroit de l'écran. »
- V1-226 : « Je coupe une piste : le tableau la montre grisée avec le mot « coupée ». »
- V1-149 : « Pendant « Chargement des courbes… », les noms des pistes restent lisibles, sans texte par-dessus. »
- AIL-20 : « Un bout posé sur la page B des pads se met à jour, et l'écran l'appelle « Pad B2 ». »

tests: C18t42AnnulerTest, C18t42ArretTest, C18t42DoigtTest, C18t42LisibleTest, C18t42LotTest, C18t42MorceauTest, C18t42NomDuPadTest, C18t42PageBTest, C18t42PhrasesTest, C18t42ShelfTest, C18t42TropLongTest, WhereUsedBadgeTest

fichiers: app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42AnnulerTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42ArretTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42DoigtTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42LisibleTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42LotTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42MorceauTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42NomDuPadTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42PageBTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42PhrasesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42TropLongTest.kt, app/src/test/java/com/pocketstudio/app/remix/WhereUsedBadgeTest.kt, docs/decisions/c18t-42.md, project-model/src/main/kotlin/com/pocketstudio/model/CutShelf.kt, project-model/src/main/resources/i18n/ar/c18t_42.json, project-model/src/main/resources/i18n/de/c18t_42.json, project-model/src/main/resources/i18n/en/c18t_42.json, project-model/src/main/resources/i18n/es/c18t_42.json, project-model/src/main/resources/i18n/hi/c18t_42.json, project-model/src/main/resources/i18n/id/c18t_42.json, project-model/src/main/resources/i18n/it/c18t_42.json, project-model/src/main/resources/i18n/ja/c18t_42.json, project-model/src/main/resources/i18n/ko/c18t_42.json, project-model/src/main/resources/i18n/nl/c18t_42.json, project-model/src/main/resources/i18n/pl/c18t_42.json, project-model/src/main/resources/i18n/pt-BR/c18t_42.json, project-model/src/main/resources/i18n/tr/c18t_42.json, project-model/src/main/resources/i18n/zh-CN/c18t_42.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t42ShelfTest.kt, docs/audits/ultra/c18t-42-rapport.md, docs/audits/ultra/c18t-42-relecture.md

mesure avant: 30 tests du lot, 20 rouges ; après la première relecture, 6 rouges de plus
mesure après: 40 tests du lot (11 classes), 0 rouge

chemin: tableau des pistes, courbes | test: C18t42DoigtTest#slidingThePageUpWithAFingerOnACurveKeepsTheStretchChosen
chemin: tableau des pistes, courbes | test: C18t42DoigtTest#slidingThePageUpWithAFingerOnACurveMovesThePage
chemin: tableau des pistes, courbes | test: C18t42DoigtTest#slidingAlongACurveOnTheSamePageStillChooses
chemin: tableau des pistes, ▶ du passage | test: C18t42ArretTest#touchingTheWaveNeverLeavesAPassagePlayingWithoutAStop
chemin: tableau des pistes, ▶ du passage | test: C18t42ArretTest#zoomingWithTwoFingersLetsThePassagePlay
chemin: tableau des pistes, en-tête | test: C18t42LisibleTest#theBoardSaysItsTitleTheSongAndTheStretchWhole
chemin: tableau des pistes, en-tête | test: C18t42LisibleTest#theLargestLettersKeepTheTitleWhole
chemin: tableau des pistes, « Mettre dans… » | test: C18t42TropLongTest#anInstrumentNeverSpeaksOfAPad
chemin: tableau des pistes, « Mettre dans… » | test: C18t42TropLongTest#theLiveCellNeverSpeaksOfAPad
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42AnnulerTest#undoingASecondPadDoesNotMakeTheFirstOneForgotten
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42AnnulerTest#theProjectsOwnUndoDoesNotMakeTheFirstPadForgotten
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42AnnulerTest#aPieceOnAPadIsKnownAgainWhenTheAppRestarts
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42AnnulerTest#aPadOfBeforeTheRestartSurvivesTheProjectsOwnUndo
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42ShelfTest#aPieceWhoseEndMovedIsNoLongerTheOneOnThePad
chemin: tableau des pistes et atelier, « Le premier pad libre » | test: C18t42ShelfTest#aMarkPutBackDoesNotPassForTheSoundOfNow
chemin: découpe › dans le morceau, puis atelier | test: C18t42MorceauTest#severalPiecesInTheSongSayWhereInTheWorkshop
chemin: découpe › plusieurs bouts › Annuler | test: C18t42LotTest#undoOfThreePiecesSentTogetherTakesTheThreeBack
chemin: tableau des pistes, découpe en phrases | test: C18t42PhrasesTest#phrasesLeftOutAreSaid
chemin: atelier, marques du bout | test: C18t42AnnulerTest#undoingTheSecondPutInTheSamePartKeepsTheBadgeOfTheFirst
chemin: atelier, marques du bout | test: C18t42AnnulerTest#undoingAFourthPutGivesTheThreePlacesBack
chemin: tableau des pistes, poignées | test: C18t42DoigtTest#aFingerHeldStillBesideAHandleLeavesTheStretchAsItWas
chemin: tableau des pistes, zoom | test: C18t42DoigtTest#aPinchBegunNearAHandleLeavesTheStretchAsItWas
chemin: tableau des pistes, zoom | test: C18t42DoigtTest#aPinchAcrossTwoCurvesLeavesTheStretchAsItWas
chemin: tableau des pistes, zoom | test: C18t42DoigtTest#aPinchAcrossTwoCurvesAfterASlideLeavesTheStretchAsItWas
chemin: tableau des pistes, zoom | test: C18t42DoigtTest#afterAPinchAcrossTwoCurvesOneFingerChoosesAgain
chemin: tableau des pistes et atelier, en-tête | test: C18t42LisibleTest#aLongSongNameIsReadWholeInTheHeaderOfTheBoard
chemin: tableau des pistes et atelier, en-tête | test: C18t42LisibleTest#aLongSongNameIsReadWholeInTheWorkshop
chemin: tableau des pistes | test: C18t42LisibleTest#aTrackCutInTheMixSaysSoOnTheBoard
chemin: tableau des pistes | test: C18t42LisibleTest#theTracksKeepTheirNamesClearWhileTheCurvesLoad
chemin: atelier et découpe, marque du pad | test: C18t42NomDuPadTest#aPadOfPageBIsCalledByTheNameItsScreenGives

corrige: C18-remix-163 | gravité: moyen
corrige: C18-remix-70 | gravité: moyen
corrige: V1-109 | gravité: moyen
corrige: C18-remix-183 | gravité: mineur
corrige: C18-remix-172 | gravité: mineur
corrige: C18-remix-14 | gravité: mineur
corrige: C18-remix-124 | gravité: mineur
corrige: C18-remix-22 | gravité: mineur
corrige: C18-remix-171 | gravité: mineur
corrige: C18-remix-175 | gravité: mineur
corrige: C18-remix-164 | gravité: mineur
corrige: V1-202 | gravité: mineur
corrige: V1-226 | gravité: mineur
corrige: V1-149 | gravité: mineur
ne corrige pas: AIL-20 : la vraie grille ne sait pas écrire au-delà de la page A (`RhythmViewModel.kt`, interdit ici) ; seul le nom du pad est fait

## Anciens tests changés
- `WhereUsedBadgeTest#eachTileSaysWhereItsPieceServesTheLatestFirst` attendait « Live · Refrain · Pad 5 » ; il attend « Live · Refrain · Pad 5 du Live », le nom choisi par C18T-55 (V1-213). C'était un rouge hérité : la phrase attendue change, rien n'est affaibli. Ce fichier n'est pas dans la liste de la fiche.

## Déjà faits
Aucun.

## Non pris
- AIL-20, la mise à jour sur les pages B à D : `rhythm/RhythmViewModel.kt`, `putOnLivePad`. Ligne 7975, `LivePads.SIZES.first { it > pad }` échoue dès le pad 17 ; ligne 7982, `.with(pad, …)` ignore ces pads. À changer : ne grandir la grille que pour `pad < LivePads.MAX`, et écrire avec `withAt(pad, …)`. En attendant, l'appli dit « Ancien son gardé », et chaque essai laisse un son inutile sur le téléphone (ligne 7971, avant l'échec). `C18t42PageBTest#aPieceIsUpdatedOnAPadOfPageB` passe avec un faux hôte qui sait écrire là : il ne prouve pas la phrase dans l'appli.
- C18-remix-172, pads remplis depuis Pad Live : `ui/AppRoot.kt` 868 et 6086 notent le pad sans son fichier ni les bornes du bout. « Le premier pad libre » peut alors poser une copie. À changer : `PieceUse(PAD, pad).of(<fichier du pad>, listOf(début, fin))`.
- Reste de C18T-33 : les bouts écoutés dans l'atelier, la découpe et le tableau ne demandent pas le son au téléphone et n'écoutent pas le casque débranché. Il faut des appels hors de mes fichiers.
- Autres restes de C18T-33 : tous dans `RemixScreen.kt`, `RemixViewModel.kt`, `StemStore.kt` ou `Windows.kt`.

## Trouvé en route (relectures)
- Deux doigts posés sur deux pistes différentes changeaient encore le passage : réparé, rouge puis vert.
- Les pads d'un bout étaient oubliés après la flèche ↶ ou une relance : réparé, rouge puis vert.
- Un pincement arrêtait le passage qui joue : réparé, rouge puis vert.
- Régression de ma réparation, vue par `C18t39UpdateKeptTest#aSendUnderWayIsNotTakenForTheUpdate` (rouge sur `be706a319`) : un bout dont on a bougé la fin était cru « déjà sur le pad ». Réparé dans `bf7ea1d57` ; cet ancien test est la preuve rouge, il n'y a pas de commit « rouge » à part.
- Deux de mes phrases avec un nombre n'avaient pas toutes leurs formes en polonais et en arabe, et trois « secondes au plus » passaient à côté de la règle : elles allongeaient un rouge hérité, `CountWordsTest`. Réparé dans `7c0dbe557` (« Annulé, bouts retirés : 3. », « 120 s au plus ») ; preuve rouge : ce test, joué sur `cd7ae527e`.

## Restes mineurs
- Un bout posé sur un pad avant cette version n'est pas reconnu après une relance : l'étagère ne sait pas avec quelles bornes. Une copie reste possible.
- Même chose après une relance pour un bout mis par « Dans le Live », ou pour un pad sorti des trois dernières marques.
- Après une relance, changer seulement les fondus d'un bout puis le renvoyer : l'appli le dit « déjà sur le pad ».
- Les pads sont retenus par numéro, sans le projet : le même bout sur le pad 1 de deux projets peut donner une copie.
- Deux bouts de mêmes bornes aux marques différentes : « Annuler » ne rend que les marques communes.
- Bornes bougées entre l'envoi et « Annuler » : la marque du pad peut rester.
- « Annuler » interrompu en route dit combien de bouts sont retirés, pas qu'il en reste.
- « Plus de pad libre pour les … dernières » parle des dernières alors que ce sont les plus courtes qui restent ; `StemBoardRouterTest` demande cette phrase.
- Un bout muet parmi plusieurs reçoit la marque « Morceau ».
- Glisser vers le haut en partant de la règle ne fait pas défiler la page.
- Un geste interrompu par le téléphone peut effacer le passage, comme avant.
- « coupée » se lit à l'ouverture du tableau, pas en direct.
- Des tests prouvent moins que leur phrase : TropLong (« pad » absent, pas l'endroit nommé), Morceau (la marque existe, pas qu'elle est la même), Lisible pour la piste coupée (le mot, pas le gris), Lot (faux hôte). Le tableau couché n'a pas de test du lot.

## Clés orphelines
Aucune des 10 clés de c18t_42.json. Les anciens textes que le lot remplace à un endroit servent encore ailleurs.

## Tests joués
Sur le dernier code, `7c0dbe557` (l'intégration `308c62f74` y est entrée ; elle n'apporte que du banc et des textes) :
- Le lot, le tableau, l'atelier et tout `app.remix`, avec `:project-model:test` entier : 232 classes, 1216 tests, 2 rouges hérités (`CountWordsTest`), 418 sautés (les sièges, d'eux-mêmes).
- `:project-model:test` : 458 classes, 1960 tests, 1 rouge hérité (`I18nCatalogTest#noTranslationIsLeftUnused`), 1 sauté.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verte ; elle sort pourtant en erreur, « ROUGE langues », à cause du seul `I18nCatalogTest` hérité (`KoreanRegisterTest`, qu'elle nomme aussi, est vert).
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés.
- Après ces passages, deux fusions de textes seulement sont entrées (`eq/c18t-33` 169683afe, intégration 9b03ff265) : aucun code n'a changé, rien n'a été rejoué.
- Rouges annoncés, joués à part sur `cd7ae527e`, juste avant la dernière réparation de textes : `F58HindiSimpleTest`, `AccessibilityScanTest`, `RepRestesCWordsTest`, `RepT17MixKeepTest`, `Tour8KeyboardBigFontTest` et `Oracles1215Test` sont verts ; `CountWordsTest` et `MuteSoloEverywhereTest` sont rouges.

## Ce qui n'est pas vert
- AIL-20 : la mise à jour sur les pages B à D n'est pas faite.
- `I18nCatalogTest#noTranslationIsLeftUnused` : rouge hérité, 9 clés d'autres lots.
- `CountWordsTest`, deux méthodes : rouge hérité. Restent `StemBoardRouter.kt` 415 et la phrase « Plus de brique libre… » (C18T-03), et `CutScreen.kt` 909, 910, 919. La réparation est dans `plurals.json` et la liste `never1` du test, hors de mes fichiers.
- `MuteSoloEverywhereTest` : rouge hérité, `RhythmScreen.kt`.
- `RemixLeftThumbSeatTest#a5_spanToolsWholeOnArrival` : rouge une fois dans un passage joué à trois en parallèle, sur `be706a319`, vert seul et vert dans les passages suivants. Instable ; cause non cherchée.
- Rien n'a été essayé sur un téléphone.
