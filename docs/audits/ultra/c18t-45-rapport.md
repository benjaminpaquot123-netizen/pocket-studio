# Rapport du lot C18T-45 (correcteur) : Structure et ligne du temps

Branche `eq/c18t-45`, têtes de `eq/c18t-53`, `eq/c18t-78` et `eq/c18t-69` fusionnées à l'ouverture, `origin/ccr-80af1a1b-mn0wec` (2eeb2d653) fusionnée à la fin. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 2d284bf79. Vert : e654cab19, e6fed6bea, 124d3fda2.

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
chemin: Structure, ⋮ d'une partie repliée | test: C18t45StructureTest#theSheetOfAFoldedPartBearsItsNameAndRenamesIt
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

## Résultats

- Tests du lot et 65 classes qui citent les écrans touchés : 632 tests, 1 rouge hérité (`MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons`, qui nomme `RhythmScreen.kt`). Rejoué sur mon départ 757ae783b : déjà rouge, même message.
- `:project-model:test` entier, joué avant 124d3fda2 : 2 rouges. `KoreanRegisterTest` était de moi (espace avant une particule en japonais), réparé et rejoué vert avec toutes les classes de langues. `I18nCatalogTest#noTranslationIsLeftUnused` est hérité, avec une clé de plus venue de ce lot (ci-dessous). Le reste n'a pas été rejoué entier après 124d3fda2, qui ne change que deux phrases traduites.
- Garde transverse, jouée elle aussi avant 124d3fda2 : 48 classes, 757 tests, verte côté appli ; sa part « langues » était rouge pour les deux mêmes tests.
- Self-test sur 124d3fda2 : 401 verts, 0 rouge.
- Un rouge venu de ce lot a été trouvé et réparé en route : `T11AppTallPartKeepsButtonsTest`, l'aide trop longue poussait les boutons « + partie ».

## Non pris

- V1-228, barre du haut : `PlayStrip.kt:101` et suivantes (position affichée), lot 44. L'horloge de Structure et celle de la ligne du temps sont faites.

## Clé orpheline à retirer (`song.json`, 14 langues, hors liste)

- « − / + : répétitions. Gris : durée fixée (conseillée ou Live) ou 1 seule fois. » : plus aucun écran ne l'emploie depuis V1-161.

## Limites

- Déplacer une partie devant une voisine en plusieurs bouts se fait en plusieurs crans : il peut falloir plusieurs ↶ pour tout défaire.
- L'aide des répétitions n'explique pas le « + » gris (16 fois ou 256 mesures).
- Le rangement « boutons sous le doigt » dépend de la longueur de l'aide ; il n'est prouvé qu'en français à taille normale.
- Traductions écrites sans relecture par un locuteur.
- Rien n'a été vu sur un téléphone, seulement sur des captures de test (Structure à 100, 130 et 200 %, ligne du temps à 100 et 130 %, menu d'un bloc).
