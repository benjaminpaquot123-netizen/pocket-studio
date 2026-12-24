# Rapport du lot C18T-N7 (correcteur) : restes de Structure, de la ligne du temps et de la barre du haut

Branche `eq/c18t-n7`, têtes finies de `eq/c18t-81` (5e5765ab3) et de `eq/c18t-44` (83961e208) fusionnées à l'ouverture ; `origin/ccr-80af1a1b-mn0wec` et `eq/base-c18t` déjà contenues (vérifié avant la relecture). État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 3912bf3a (28 tests, 17 rouges, chacun pour son défaut ; les 11 verts gardent les cas contraires). Vert : 4d747573, e9773e7e. Aucun point « déjà fait ».

| Point | Défaut | État |
|---|---|---|
| 1 | V1-004, partie repliée « Drop 2 » avec un morceau « + » | tenté : le morceau devient « Drop 2 2 + », sans toucher `Scenes.kt` |
| 2 | V1-173, fondus de la feuille d'une partie et des pistes audio | tenté |
| 3 | V1-228, barre du haut | tenté : même calcul que Structure (`stepInSong`) |
| 4 | V1-004, renommer depuis un drapeau, un bloc, un morceau déplié | tenté : la fenêtre dit que seul ce bout change |
| 5 | V1-054, drapeau glissé ; « Renommer » après « Monter » | tenté |
| 6 | V1-209 et V1-161 | tenté ; une limite pour V1-209 (voir « Limites ») |
| 7 | V1-239, phrase « touche la grille » | tenté |
| 8 | V1-246, texte de la ligne du temps vide en mode Simple | tenté, pour `TimelineScreen.kt` seulement |
| 9 | Reste de C18T-74, emoji coupé dans un nom de remix | tenté |

tests: C18tN7FadeTest, C18tN7StructureTest, PlayStripLogicTest

(Le point 9 a son test dans project-model : `C18tN7RemixNameTest`.)

fichiers: app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt, app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt, app/src/test/java/com/pocketstudio/app/session/C18tN7FadeTest.kt, app/src/test/java/com/pocketstudio/app/session/C18tN7StructureTest.kt, app/src/test/java/com/pocketstudio/app/ui/PlayStripLogicTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt, project-model/src/main/resources/i18n/ar/c18t_45.json, project-model/src/main/resources/i18n/de/c18t_45.json, project-model/src/main/resources/i18n/en/c18t_45.json, project-model/src/main/resources/i18n/es/c18t_45.json, project-model/src/main/resources/i18n/hi/c18t_45.json, project-model/src/main/resources/i18n/id/c18t_45.json, project-model/src/main/resources/i18n/it/c18t_45.json, project-model/src/main/resources/i18n/ja/c18t_45.json, project-model/src/main/resources/i18n/ko/c18t_45.json, project-model/src/main/resources/i18n/nl/c18t_45.json, project-model/src/main/resources/i18n/pl/c18t_45.json, project-model/src/main/resources/i18n/pt-BR/c18t_45.json, project-model/src/main/resources/i18n/tr/c18t_45.json, project-model/src/main/resources/i18n/zh-CN/c18t_45.json, project-model/src/test/kotlin/com/pocketstudio/model/C18tN7RemixNameTest.kt

chemin: Structure, ⋮ d'une partie repliée, « Renommer » | test: C18tN7StructureTest#aFoldedPartNamedWithANumberStaysOnePart
chemin: Structure, ⋮ d'un morceau déplié, « Renommer » | test: C18tN7StructureTest#namingAnUnfoldedPieceSaysOnlyItChanges
chemin: Ligne du temps, feuille d'un drapeau, « Renommer » | test: C18tN7StructureTest#namingAFlagSaysOnlyThisPieceChanges
chemin: Ligne du temps, drapeau glissé vers la gauche | test: C18tN7StructureTest#aFlagDraggedLeftGoesBeforeTheWholeNeighbour
chemin: Ligne du temps, drapeau glissé vers la droite | test: C18tN7StructureTest#aFlagDraggedRightGoesAfterTheWholeNeighbour
chemin: Ligne du temps, drapeau glissé dans sa propre partie | test: C18tN7StructureTest#aFlagDraggedInsideItsOwnPartGoesWhereItIsDropped
chemin: Structure, feuille d'une partie, « Monter » puis « Renommer » | test: C18tN7StructureTest#aPartMovedNextToItsOwnNameIsRenamedWithTheWholeCard
chemin: Structure, titres des feuilles de parties | test: C18tN7StructureTest#twoSheetsNeverSayTheSameNumber
chemin: Structure, aide sous les parties, maximum de mesures | test: C18tN7StructureTest#theHelpSaysWhyPlusIsGreyAtTheMostBars
chemin: Barre du haut, position dans le morceau | test: C18tN7StructureTest#theTopBarComesBackToTheStartWithTheSong
chemin: Ligne du temps vide, mode Simple | test: C18tN7StructureTest#theEmptyTimelineNamesTheSimpleTab
chemin: Ligne du temps vide, mode Complet | test: C18tN7StructureTest#theEmptyTimelineNamesTheFullTab
chemin: Ligne du temps, bloc d'une partie avec un fondu d'entrée | test: C18tN7FadeTest#aPartsFadeInShowsOnItsBlock
chemin: Ligne du temps, bloc d'une partie avec un fondu de sortie | test: C18tN7FadeTest#aPartsFadeOutShowsOnItsBlock
chemin: Ligne du temps, partie d'une seule mesure avec un fondu | test: C18tN7FadeTest#aOneBarPartsFadeShowsToo
chemin: Ligne du temps, piste audio, fondu d'entrée | test: C18tN7FadeTest#aTakesFadesShowWhereItStartsAndEnds
chemin: Ligne du temps, piste audio, fondu de sortie | test: C18tN7FadeTest#aTakesFadeOutShowsInThePartItEndsIn
chemin: Bandeau « Le morceau joue » des éditeurs | test: PlayStripLogicTest#theEditorsSayWhichPartIsEditedAndWhenItLoops

corrige: V1-004 | gravité: moyen
corrige: V1-173 | gravité: moyen
corrige: V1-228 | gravité: mineur
corrige: V1-054 | gravité: mineur
corrige: V1-209 | gravité: mineur
corrige: V1-161 | gravité: mineur
corrige: V1-239 | gravité: mineur
corrige: V1-246 | gravité: mineur

## Ancien test adapté

- `PlayStripLogicTest#theEditorsSayWhichPartIsEditedAndWhenItLoops` exigeait « touche la grille et cette partie reste sous tes doigts », le défaut V1-239. Il exige maintenant « modifie cette partie et elle reste sous tes doigts », sans « grille ».

## Fusions d'ouverture

- `PadLiveScreen.kt` (attendu) : `SOUNDS_LAND_MS` et `padWithRoom` gardés tous les deux.
- `engine/host-tests/engine_tests.cpp` (non annoncé par la fiche) : la fusion de `eq/c18t-44` y était aussi en conflit ; les lignes `c18t_37_tests.inc` et `PS_C18T37_TESTS` venues de `eq/c18t-81` sont gardées. Tests du moteur rejoués (voir « Résultats »).
- Zones de `I18n.kt` : toutes, une fois chacune.
- Avant la relecture, `eq/c18t-81` avait avancé (dafa43e7a, relue) : sa tête est fusionnée dans 006bdbcc2, sans conflit. Code neuf : `Challenge.kt`, `PartyMode.kt`, `PadChallenge.kt` seulement. `eq/c18t-44` avait avancé aussi (1fa9b289d), par des fusions seulement ; une fois relue (48fe07da8), sa tête est fusionnée dans 87255ea4. Un conflit, dans `engine/host-tests/engine_tests.cpp`, au même endroit qu'à l'ouverture : les deux lignes de `c18t_37` sont gardées. Cette fusion ne change aucun code, seulement `c18t-44-relecture.md`.

## Résultats

- `:project-model:test` en entier et les six classes `CaptureMatrix*`, sur a8495c5b : 2631 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité ; une clé de plus par ce lot, voir plus bas).
- 112 classes qui citent les écrans touchés, sur 4d747573 : 4 rouges avec le modèle entier (2969 tests). Deux hérités (`C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve`, `noTranslationIsLeftUnused`) ; deux à moi dans `I18nCatalogTest` (`dutchAndEnglishWording`, `catalogsAreValidAndHaveTheSameKeysInEveryLanguage`), réparés dans e9773e7e et rejoués verts. Les 112 classes n'ont pas été toutes rejouées après e9773e7e, qui ne change que la phrase d'aide « + gris » et ses traductions ; la garde transverse l'a été.
- `CountWordsTest` : ses 2 rouges hérités, aucune phrase de ce lot dedans.
- Garde transverse sur e9773e7e : côté appli verte (48 classes, 757 tests) ; part langues rouge pour le seul `noTranslationIsLeftUnused`, donc code de sortie 1.
- Après la fusion de 006bdbcc2 : modèle entier, tests de ce lot, `C18t45*`, `CaptureMatrix*`, tests apportés et tests du Défi et du mode Soirée : 3068 tests, 4 rouges, tous nommés comme hérités par la fiche (`CountWordsTest` deux fois, `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve`, `noTranslationIsLeftUnused`). Garde transverse rejouée après elle : côté appli verte (48 classes, 757 tests), part langues rouge pour le seul `noTranslationIsLeftUnused`, code de sortie 1. Le self-test et les tests du moteur datent d'avant elle et n'ont pas été rejoués ; ni `engine/` ni `scripts/` n'ont changé depuis.
- Self-test du banc sur a8495c5b : vert, 401 verts, 0 rouge, 168 sautés (sièges).
- Tests du moteur (`scripts/host-tests.sh`), à cause du conflit résolu dans `engine_tests.cpp` : verts, y compris les tests de coût comptés.

## Clé orpheline à retirer (`common.json`, 14 langues, hors liste)

- « Le morceau joue : touche la grille et cette partie reste sous tes doigts, en boucle. » : plus aucun écran ne l'emploie depuis V1-239. Elle s'ajoute à la liste du rouge hérité `I18nCatalogTest#noTranslationIsLeftUnused`.

## Limites

- V1-209 : la même partie sans nom placée deux fois garde le même numéro sur ses deux feuilles, comme sur ses deux lignes (c'est la même partie jouée deux fois) : la phrase n'est donc pas tenue à la lettre dans ce cas, et aucun test ne le couvre. Une partie nommée dont le rang est déjà pris par une partie sans nom ne dit plus que son nom.
- V1-004 : un nom presque au maximum de 20 caractères, qui finit par un nombre et dont le début existe déjà ailleurs, peut encore détacher un morceau « 2 + » (coupe par longueur, déjà là avant le lot). La grille des briques (`SessionScreen.kt`) et le menu de partie de la barre du haut (`TopBar.kt`, hors liste) ouvrent la fenêtre de renommage sans l'avertissement : hors de la phrase.
- V1-054 : après « Monter » à côté d'une partie du même nom, « Renommer » prend toute la carte, mais « Retirer », « Dupliquer » et « Monter / Descendre » n'agissent toujours que sur un morceau.
- Emoji : le nom d'une partie (`renameScene` dans `Scenes.kt`, hors liste, et `wholePartNames`) se coupe encore sans `takeWhole`. Seul le nom d'un remix est traité.
- La lecture d'écran de la ligne du temps dit encore le rang (« Jouer depuis la partie %d »), pas le numéro de la feuille.
- V1-239 : la phrase ne parle plus d'une grille absente, mais sa promesse de boucle reste fausse sur la page Audio : changer une prise pendant que le morceau joue ne met pas la partie en boucle (`editedShownScene`, `Scenes.kt:747`, hors liste, ne regarde pas les pistes audio). Même chose quand « Suivre » est coupé. L'ancienne phrase avait déjà ce défaut. À décider : que la boucle parte aussi pour une prise, ou une phrase à part pour la page Audio (`AppRoot.kt`, hors liste).
- V1-228 : le test ne passe que par la première partie. La barre du haut reçoit une mesure entière (`UnderTopBar.kt`, hors liste) ; elle dit la bonne mesure et la bonne durée, pas les temps.
- V1-173 : le fondu d'une partie est reconnu à la forme que la feuille écrit dans la courbe de volume général. Une courbe retouchée à la main ne se dessine plus sur les blocs. Un fondu de moins de 0,05 s sur une piste audio ne se dessine pas (0,01 s est mis d'office contre les clics). Une prise en boucle coupée par sa boucle n'a pas de fondu de sortie dessiné. Les prises en boucle ou jouées une fois par partie n'ont pas de test à elles.
- V1-246 : les autres textes, hors de `TimelineScreen.kt`, ne sont pas de ce lot (« Modifier la courbe dans Mix » est juste : l'onglet s'appelle « Mix » dans les deux modes) ; `AudioTracksScreen.kt` reste comme le dit `c18t-16-rapport.md`.
- V1-161 : l'aide dit « son maximum de mesures » sans le nombre : un nombre demande des formes de pluriel dans `plurals.json`, hors liste.
- Renommer ou déplacer une partie en plusieurs bouts demande toujours plusieurs ↶ (`AppRoot.kt`, hors liste).
- Traductions écrites sans relecture par un locuteur. Rien n'a été vu sur un téléphone ; deux captures de test regardées en entier (ligne du temps avec fondus de partie et de piste audio, fenêtre de renommage d'un bout).
