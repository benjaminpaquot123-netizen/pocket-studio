# Rapport du lot C18T-45 (correcteur) : Structure et ligne du temps

Branche `eq/c18t-45`, têtes de `eq/c18t-53`, `eq/c18t-78` et `eq/c18t-69` fusionnées à l'ouverture, `origin/ccr-80af1a1b-mn0wec` (dernière fusion : c4af831a6) fusionnée à la fin. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 2d284bf79, 99b247dbb. Vert : e654cab19, e6fed6bea, 124d3fda2, 2e1271c69.
Une première relecture neuve (sur 8da56e0fa) a trouvé 2 graves ; 99b247dbb les prouve par des tests rouges, 2e1271c69 les répare (voir « Après la première relecture »).

| Défaut | État |
|---|---|
| V1-054 | tenté |
| V1-004 | tenté |
| V1-047 | tenté : le menu annonce « Batterie seulement » |
| C18-morceau-30 | tenté |
| V1-046 | tenté |
| V1-209 | tenté |
| V1-172 | tenté |
| V1-251 | tenté : l'aide dit d'ouvrir la partie, puis de toucher un bout |
| V1-161 | tenté |
| V1-173 | tenté |
| V1-157 | tenté |
| C18-langues-23 | tenté |
| C18-morceau-32 | tenté |
| V1-194 | déjà fait à 100 % (vert d'emblée) ; tenté à 130 et 200 % (rouges puis verts) |
| V1-182 | tenté |
| V1-228 | tenté en partie : la barre du haut (`PlayStrip.kt`) reste, voir « Non pris » |

tests: C18t45LanguesCoupesTest, C18t45StructureTest, C18t45TimelineLooksTest, C18t45TimelineTest, Tour8RepeatsGreyedWhyTest, Tour8RepeatsHelpTest

fichiers: app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/test/java/com/pocketstudio/app/audit/C18t45LanguesCoupesTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t45StructureTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t45TimelineLooksTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t45TimelineTest.kt, app/src/test/java/com/pocketstudio/app/session/Tour8RepeatsGreyedWhyTest.kt, app/src/test/java/com/pocketstudio/app/session/Tour8RepeatsHelpTest.kt, project-model/src/main/resources/i18n/ar/c18t_45.json, project-model/src/main/resources/i18n/de/c18t_45.json, project-model/src/main/resources/i18n/en/c18t_45.json, project-model/src/main/resources/i18n/es/c18t_45.json, project-model/src/main/resources/i18n/hi/c18t_45.json, project-model/src/main/resources/i18n/id/c18t_45.json, project-model/src/main/resources/i18n/it/c18t_45.json, project-model/src/main/resources/i18n/ja/c18t_45.json, project-model/src/main/resources/i18n/ko/c18t_45.json, project-model/src/main/resources/i18n/nl/c18t_45.json, project-model/src/main/resources/i18n/pl/c18t_45.json, project-model/src/main/resources/i18n/pt-BR/c18t_45.json, project-model/src/main/resources/i18n/tr/c18t_45.json, project-model/src/main/resources/i18n/zh-CN/c18t_45.json, docs/decisions/c18t-45.md

chemin: Structure, feuille d'une partie, Monter / Descendre | test: C18t45StructureTest#upPassesBeforeTheWholeNeighbour
chemin: Structure, feuille d'une partie, Monter / Descendre | test: C18t45StructureTest#downPassesAfterTheWholeNeighbour
chemin: Structure, feuille d'une partie, Monter / Descendre | test: C18t45StructureTest#aFoldedPartMovesWhole
chemin: Ligne du temps, feuille d'un drapeau, Monter / Descendre | test: C18t45TimelineTest#aFlagsSheetNeverCutsTheNeighbour
chemin: Ligne du temps, feuille d'un drapeau, Monter / Descendre | test: C18t45TimelineTest#aFlagsSheetMovesPastTheWholeNeighbour
chemin: Structure, ⋮ d'une partie repliée | test: C18t45StructureTest#theSheetOfAFoldedPartBearsItsNameAndRenamesIt
chemin: Structure, ⋮ d'une partie repliée, « Renommer » | test: C18t45StructureTest#aRenamedFoldedPartStaysOnePart
chemin: Structure, ⋮ d'une partie repliée, « Renommer » | test: C18t45StructureTest#aFoldedPartWithoutItsFirstPieceIsRenamedToo
chemin: Structure, ⋮ d'une partie repliée, « Renommer » | test: C18t45StructureTest#aFoldedPartGivenATakenNameStaysOnePart
chemin: Ligne du temps, menu d'un bloc d'une partie sans nom | test: C18t45TimelineTest#aClipsMenuSaysItsPartsNumber
chemin: Ligne du temps, menu d'un bloc, « Changer de partie… » | test: C18t45TimelineLooksTest#theMenuSaysOnlyThisTrackChangesPart
chemin: Ligne du temps, deux cases touchées vite | test: C18t45TimelineTest#twoClipsTouchedFastAreBothCut
chemin: Structure, dialogue du nom, téléphone couché | test: C18t45StructureTest#theNameFieldKeepsItsHeightLyingDown
chemin: Structure, feuille d'une partie sans nom | test: C18t45StructureTest#theSheetOfAnUnnamedPartSaysItsRowsNumber
chemin: Structure, « × 1 » entre − et + | test: C18t45StructureTest#everyCountStandsOnOneLineDown
chemin: Structure, « × 1 » entre − et + | test: C18t45StructureTest#theCountIsLevelWithItsButtons
chemin: Structure, phrase d'aide du haut | test: C18t45StructureTest#touchingAPartAsTheScreenSaysShowsItsLength
chemin: Structure, phrase d'aide du haut | test: C18t45StructureTest#withoutAPartInPiecesTheHelpStaysShort
chemin: Structure, aide sous les parties | test: C18t45StructureTest#theRepeatsHelpSaysWhyInPlainWords
chemin: Ligne du temps, bloc avec un fondu | test: C18t45TimelineLooksTest#aFadeInIsDrawnAtTheStart
chemin: Ligne du temps, bloc avec un fondu | test: C18t45TimelineLooksTest#aFadeOutIsDrawnAtTheEnd
chemin: Ligne du temps, « Couper la partie » gris | test: C18t45TimelineLooksTest#aPartPlayedOnceSaysWhyItIsNotCut
chemin: Ligne du temps, « Couper la partie » gris | test: C18t45TimelineLooksTest#aPartOfOneBarSaysWhyItIsNotCut
chemin: Ligne du temps, « Couper la partie » gris | test: C18t45TimelineLooksTest#aFullSongSaysWhyNoPartIsCut
chemin: Ligne du temps, « Couper la partie » gris | test: C18t45TimelineLooksTest#aPartThatCutsSaysNothingMore
chemin: Structure à 130 %, « Ce qui joue dans le morceau » | test: C18t45LanguesCoupesTest#whatPlaysKeepsItsEnd_frenchLargeText
chemin: Ligne du temps, aide | test: C18t45TimelineTest#theHelpSaysWhatATouchOnAFlagDoes
chemin: Structure, « 16 mes. » | test: C18t45StructureTest#theBarsAreReadWhole
chemin: Structure, « 16 mes. » | test: C18t45StructureTest#theBarsAreReadWholeAt130
chemin: Structure, « 16 mes. » | test: C18t45StructureTest#theBarsAreReadWholeAt200
chemin: Ligne du temps, chanson dépliée, haut-parleurs | test: C18t45TimelineLooksTest#everySpeakerIsReadable
chemin: Ligne du temps, chanson dépliée, haut-parleurs | test: C18t45TimelineLooksTest#everySpeakerIsReadableAt130
chemin: Structure et ligne du temps, horloge d'une partie en boucle | test: C18t45StructureTest#theClockNeverPassesTheLength
chemin: Structure et ligne du temps, horloge d'une partie en boucle | test: C18t45TimelineLooksTest#theClockNeverPassesTheLength

corrige: V1-054 | gravité: moyen
corrige: V1-004 | gravité: moyen
corrige: V1-047 | gravité: moyen
corrige: C18-morceau-30 | gravité: moyen
corrige: V1-046 | gravité: moyen
corrige: V1-209 | gravité: mineur
corrige: V1-172 | gravité: mineur
corrige: V1-251 | gravité: mineur
corrige: V1-161 | gravité: mineur
corrige: V1-173 | gravité: mineur
corrige: V1-157 | gravité: mineur
corrige: C18-langues-23 | gravité: mineur
corrige: C18-morceau-32 | gravité: mineur
corrige: V1-194 | gravité: mineur
corrige: V1-182 | gravité: mineur
corrige: V1-228 | gravité: mineur

(Gravités du lot : « gêne » est écrit « moyen », « détail » est écrit « mineur ».)

## Anciens tests adaptés

- `Tour8RepeatsGreyedWhyTest` et `Tour8RepeatsHelpTest` exigeaient l'ancienne aide des répétitions (« Gris : durée fixée… »), le défaut V1-161. Ils exigent maintenant la nouvelle phrase, au même endroit et traduite.

## Après la première relecture

- Grave, V1-054 : la feuille ouverte depuis un drapeau de la ligne du temps coupait encore la voisine. Elle passe maintenant par `songMoves`, comme la liste, et suit sa partie.
- Grave, V1-004 : « Renommer » depuis une partie repliée ne renommait que sa brique de base, et la rangée éclatait. Tous les bouts prennent maintenant le nom et gardent leur numéro (`wholePartNames`).
- Mineur, V1-209 : le menu d'un bloc et les choix qu'il ouvre disent le même numéro que la feuille.
- Mineur, C18-morceau-30 : deux lignes de la chanson dépliée touchées vite dans la même partie sont de nouveau deux touches sur la même piste. Sans test à lui.
- Mineur, tests : `C18t45LanguesCoupesTest` exige maintenant que la phrase soit à l'écran ; constante inutile retirée ; commentaire de `stepInSong` corrigé.
- Laissés, voir « Limites » : les autres actions de la feuille d'une partie repliée, les deux lignes d'aide voisines, le « + » gris à 256 mesures.

## Résultats

Joués sur 2e1271c69 (code final ; la fusion c4af831a6 n'apporte que des outils et des textes) :

- Tests du lot et classes qui citent les écrans touchés : 79 classes, 709 tests, 2 rouges, tous deux rejoués sur mon départ 757ae783b et déjà rouges avec le même message :
  - `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons` (nomme `RhythmScreen.kt`) ;
  - `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` (« Fait : fondu de sortie » au lieu d'un refus). Il n'est pas dans la liste des rouges connus de la fiche : à ranger par le chef.
- Garde transverse : 48 classes, 757 tests, verte côté appli ; part « langues » rouge pour le seul `I18nCatalogTest#noTranslationIsLeftUnused`, hérité, avec une clé de plus venue de ce lot (ci-dessous).
- `:project-model:test` entier, sur 124d3fda2 : 2152 tests, ce même seul rouge. Rien du modèle n'a changé depuis.
- Self-test sur c4af831a6 : 401 verts, 0 rouge.

Trouvés et réparés en route : `T11AppTallPartKeepsButtonsTest` (l'aide trop longue poussait les boutons « + partie ») et `KoreanRegisterTest` (espace avant une particule).

## Non pris

- V1-228, barre du haut : `PlayStrip.kt:101` et suivantes (position affichée), lot 44. L'horloge de Structure et celle de la ligne du temps sont faites.

## Clé orpheline à retirer (`song.json`, 14 langues, hors liste)

- « − / + : répétitions. Gris : durée fixée (conseillée ou Live) ou 1 seule fois. » : plus aucun écran ne l'emploie depuis V1-161.

## Limites

- Déplacer une partie entière en plusieurs bouts, ou la renommer, se fait en plusieurs crans : il peut falloir plusieurs ↶ pour tout défaire.
- « Sans nom » sur une partie en plusieurs bouts retire le nom de chacun : la rangée se sépare, rien ne relie plus ses bouts.
- Dans la feuille d'une partie repliée, « Retirer », « Dupliquer », la longueur et « Ce qui joue » n'agissent toujours que sur le premier bout, sous le titre de la partie entière. La fiche ne demandait que le nom et le renommage ; un lot à part serait utile.
- Le « + » gris à 16 fois est expliqué par une ligne qui existait déjà ; à 256 mesures, rien ne le dit.
- L'aide de la ligne du temps a deux lignes voisines sur les drapeaux (toucher, appui long) : elles ouvrent la même feuille.
- V1-228 : le cas d'une boucle sur plusieurs parties n'a pas été établi ; le temps est ramené dans la durée du morceau entier.
- Le rangement « boutons sous le doigt » dépend de la longueur de l'aide ; il n'est prouvé qu'en français à taille normale.
- Traductions écrites sans relecture par un locuteur.
- Rien n'a été vu sur un téléphone, seulement sur des captures de test (Structure à 100, 130 et 200 %, ligne du temps à 100 et 130 %, menu d'un bloc).
