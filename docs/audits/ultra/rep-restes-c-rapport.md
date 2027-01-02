# REP-RESTES-C : rapport

Branche `eq/rep-restes-c`, code `077cc6bb`, partie de `eq/paquet-46` (4e97f0f6), `eq/rep-aide` (6b72ab23) et l'intégration du moment fusionnés. États : « tenté », à constater par un testeur neuf.

| Défaut | État | Rouge → vert | Test qui le garde |
|---|---|---|---|
| REMISE-PRISE | tenté | 35893df3 → d70dadbf | `RepRestesCRemiseTest#theTakeSheetIsClosedByItsOwnButtonAndKeepsNothing` |
| APERCU-TICS | tenté | 7dd142f7 → 5a86eac4 | `RepRestesCPreviewTest#bothPreviewsAreTheSame` |
| PARTIE-CONTRASTE | tenté | 3cfabd2a → 99679684 | `RepRestesCPartContrastTest` (3 thèmes) |
| REGLAGE-MOT | non pris : la condition de la fiche n'est pas remplie | 50187501 → cd01cd6e, défait en 077cc6bb | aucun |
| CHIMBAL | tenté | 1057474a → 8902ffce | `RepRestesCWordsTest#theHiHatHasOneNameInBrazilianPortuguese` |
| TECHNO-ZH | déjà fait : vert d'emblée | aucun | `RepRestesCWordsTest#eachTechnoStyleHasOneNameInChinese` |
| MOTS-MORTS | tenté | 1057474a → f6d17e40 | `RepRestesCWordsTest#noFrenchWordIsDead` |

## Précisions

- REMISE-PRISE : la « Remise » est essayée sur un faux écran ; pas jouée dans une vraie BenStudio Test, ni sur `eq/rep-t17-prises`, où seule l'étiquette `padlive_take_drop` a été vérifiée dans le code.
- APERCU-TICS : à l'écran, la chronologie était déjà juste grâce au contournement de `Scenes.kt` ; `#everyNoteIsDrawnAtItsPlaceFromStartToEnd`, qui suit le chemin de l'appli, était vert d'emblée. Seule la source `clipPreview` était fausse, et elle ne convertit pas deux fois.
- APERCU-TICS : `SongTimelineTest` écrivait ses notes en pas ; elles sont en tics, ses attentes n'ont pas bougé. La fiche ne nomme pas ce fichier dans sa liste, seulement dans ses tests de fin (« ceux de SongTimeline ») : la phrase d'acceptation remplace cet ancien test.
- PARTIE-CONTRASTE, mesuré avant : « OK » éteint 2,17 (Studio), 2,10 (sombre), 2,17 (daltonien) ; « ×2 » 4,22 (daltonien), déjà au-dessus de 4,5 ailleurs. L'appli n'a pas de thème clair. « ×2 » éteint, à la longueur maximale, n'est pas mesuré ; il a la même encre que « OK » éteint.
- REGLAGE-MOT : la fiche ne le permet que si le Guide parle du bouton des courbes. Il n'emploie « Ouvrir l'écran du réglage » que pour ses propres liens (`GuidePanel.kt` l. 631, 636, 681). De plus, pour la réverbe ou l'écho communs et la sortie générale, ce bouton n'ouvre pas d'autre écran (`AppRoot.kt` l. 3867 à 3874). Fait d'abord, défait après la relecture neuve. À trancher par le chef : le français affiche « Montrer le bouton ».
- Vu en passant, hors liste : `app/src/main/assets/recette.json` l. 28 dit « touche « Voir le réglage » », un nom que l'écran français ne montre pas (il dit « Montrer le bouton »).
- MOTS-MORTS : trois entrées retirées sur les quatre d'abord visées ; « Voir le réglage » sert encore au bouton d'une courbe.
- CHIMBAL : `model.json` pt-BR dit encore « chimbal » sur cette branche ; `eq/rep-t17-mots` le change. Tant que les deux ne sont pas réunies, deux noms coexistent.
- TECHNO-ZH : `model.json`, tenu par REP-MOTS, dit déjà « 工业 techno » et « 复古 techno » ; REP-T17-MOTS n'a pas touché au chinois.

## Contrôles de fin (le 2026-12-22)

Sur 5b22f475 (code de 077cc6bb, intégration du moment fusionnée) ; depuis, seuls des textes de `docs/` ont changé.
- `:project-model:test` entier : 1 638 tests, 2 rouges (plus bas).
- Tests ciblés de l'appli (`RepRestesC*`, courbes, fiche d'une partie, chronologie, remise, scénarios, Guide, `Coquille2SeatTest`) : 149 tests, 0 rouge.
- `garde-transverse.sh` entier : VERT (14 classes, 551 tests) ; sa ligne « langues » est rouge, et le script rend 1, à cause des seules clés orphelines.
- Compilation avec `-PbenTest` : verte.
- Self-test du banc : vert, 391 verts, 0 rouge, 168 sautés ; juge du chantier : 405 écarts.

Avant le retour arrière de REGLAGE-MOT et la dernière fusion, sur 268a5449 : 47 classes de l'appli qui touchent les fichiers changés, 475 tests, 0 rouge ; pas toutes rejouées depuis.

## Clés orphelines (dans les 14 langues ; non retirées)

- `nav.json` : « Voir le réglage : %s »
- `mixsimple.json` : « Tout à zéro »
- `access.json` : l'ancienne aide « Monte le curseur de ce qui doit s'entendre… « Tout à zéro » remet les volumes du départ. »

`I18nCatalogTest` ne nomme que la première et la dernière : il trouve encore « Tout à zéro » dans un commentaire. `F63TextsTest` l. 44 et 48 vérifie « Voir le réglage : %s » : il change avec elle.

## Ce qui n'est pas vert ou pas mesuré

- `I18nCatalogTest.noTranslationIsLeftUnused` : 5 clés, dont 3 héritées de REP-AIDE et 2 de ce lot.
- `F58HindiSimpleTest` : rouge hérité, dans `rep_coupe.json`.
- `TutoJourneyPart1/2/3Test#theWholeCourse` et `AccessibilityScanTest` (mixer_export), rouges hérités selon le chef : pas rejoués ici. `Coquille2SeatTest` est vert depuis l'entrée de REP-CI-42.
- Juge du chantier : 3 écarts viennent de ce lot. CHIMBAL et MOTS-MORTS partagent un seul commit rouge (1057474a) pour deux commits verts (8902ffce, f6d17e40), donc le juge ne les apparie pas. Le rouge a bien été joué avant ; l'historique n'est pas réécrit.
- Images de référence (Roborazzi) : pas comparées ni refaites ; celles de la fiche d'une partie peuvent différer.

## Endroits gardés par `:project-model:test` (le portail n'admet en « chemin » que des tests de `app/src/test`)

- Structure, aperçu des notes d'une partie : `RepRestesCPreviewTest#bothPreviewsAreTheSame`
- Pads et tuto en portugais du Brésil : `RepRestesCWordsTest#theHiHatHasOneNameInBrazilianPortuguese`
- Guide et tuto techno en chinois : `RepRestesCWordsTest#eachTechnoStyleHasOneNameInChinese`
- Mots morts : `RepRestesCWordsTest#noFrenchWordIsDead`, `L34WordsTest`

## Pour le portail
tests: *RepRestesC*, *F38PartSheetStaysTest, *L27SessionSheetTest, *CurvesFindTest, *T13AutomationDrawTest, *ScenariosRemiseTest
fichiers: app/src/benTest/java/com/pocketstudio/bentest/Remise.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/test/java/com/pocketstudio/app/session/RepRestesCPartContrastTest.kt, app/src/test/java/com/pocketstudio/bentest/RepRestesCRemiseTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongTimeline.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/FrenchWords.kt, project-model/src/main/resources/i18n/pt-BR/audit1z56.json, project-model/src/main/resources/i18n/pt-BR/padlive.json, project-model/src/main/resources/i18n/pt-BR/restes.json, project-model/src/main/resources/i18n/pt-BR/tuto.json, project-model/src/test/kotlin/com/pocketstudio/model/RepRestesCPreviewTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/SongTimelineTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/L34WordsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepRestesCWordsTest.kt, docs/decisions/rep-restes-c.md, docs/audits/ultra/rep-restes-c-rapport.md, docs/audits/ultra/rep-restes-c-relecture.md
chemin: Pad Live, feuille d'une prise (robot) | test: RepRestesCRemiseTest#theTakeSheetIsClosedByItsOwnButtonAndKeepsNothing
chemin: Structure, fiche d'une partie, « ×2 » | test: RepRestesCPartContrastTest#doubleReads
chemin: Structure, fiche d'une partie, « OK » | test: RepRestesCPartContrastTest#okReadsBeforeAndAfterALengthIsTyped
