# Lot REP-T17-PETITS : rapport

Branche : `eq/rep-t17-petits`. Fiche : `docs/lots/REP-T17-PETITS.md`. Décisions : `docs/decisions/rep-t17-petits.md`. Intégration fusionnée deux fois : c2ba7ff3 avant la relecture, puis 524a5cff (des textes seulement).

## Défauts

| Défaut | État | Preuve |
|---|---|---|
| T17-60 (la puce « ↓ N autres » reste jusqu'au dernier) | tenté | rouge d1096447, vert be871e45 |
| T17-61 (le pourcentage du Guide ne baisse pas quand on ajoute) | tenté | rouge ed6efa3e, vert 463b7a06 |
| T17-62 (rien à changer : le Guide le dit et passe) | tenté | rouge d26f95d4, vert f9d16e2a |
| T17-128 (« Tous les faders sont à 0 dB » : ceux du Mix) | tenté | rouge 88f9934f, vert 672fd203 |
| T17-63 (« C'est fait » une seule fois) | tenté | rouge 279a21a3, vert 5652f122 |
| T17-07 (« Accent » et « Glisse » dans les mots de la musique) | tenté | rouge a2cdc5e4, vert 0707a02d puis 01071c68 |
| T17-52 (« Touche la grille » sans grille) | bloqué | voir plus bas |
| T17-129 (les pistes au centre sont nommées) | tenté | rouge e228ff1d, vert 05a82219 |
| T17-53 (« Mesurer la latence » grisé dit pourquoi) | tenté | rouge 8473fa84, vert ec0ec9ce |

corrige: T17-60 | gravité: moyen
corrige: T17-61 | gravité: moyen
corrige: T17-62 | gravité: moyen
corrige: T17-128 | gravité: moyen
corrige: T17-63 | gravité: mineur
corrige: T17-07 | gravité: mineur
corrige: T17-129 | gravité: mineur
corrige: T17-53 | gravité: mineur

## T17-52 : bloqué sur deux fichiers hors liste

`PlayStripLogicTest` (ligne 65, hors liste) exige « touche la grille » mot pour mot, et `partHeader(...)` ne reçoit rien qui dise quel écran il surmonte ; ses appels sont dans `AppRoot.kt` (hors liste). Deux remèdes possibles : `AppRoot` dit si une grille est affichée (Audio : non ; Synthé : seulement la vue des notes), ou la phrase devient vraie partout et la ligne du test change.

## Ce qui n'est pas vert

- `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : « the export is not running ». Déjà rouge sans ce lot : même test, même message sur l'intégration c2ba7ff3 seule, rejouée à part sur la même machine. Pas touché.
- `RemixParcoursVraieAppliTest` : dépasse 10 minutes ici, jamais vérifié (hors des tests de la fiche).

## Ce qui reste

- T17-61 : « à décider » et « Étape n/N » restent les vrais comptes : après un ajout sur un plan fini, on lit 100 % avec des cartes à décider. C'est voulu (la fiche demande que le chiffre ne baisse pas), à revoir si cela gêne.
- T17-61 : une carte cochée toute seule par la mesure, qui se décoche, ne fait pas redescendre le chiffre ; renommer le morceau repart du calcul brut.
- T17-61 : le pourcentage retenu n'est pas enregistré avec le morceau ; à la réouverture, il repart du calcul brut.
- T17-53 : au banc, le gris vient du moteur absent. Le test prouve le bouton actif avec moteur et la phrase sans moteur, pas une panne réelle sur téléphone.
- Clés orphelines : aucune (`I18nCatalogTest` vert en entier).

## Tests

tests: com.pocketstudio.app.petits.RepT17PetitsScrollHintTest com.pocketstudio.app.petits.RepT17PetitsGuideScreenTest com.pocketstudio.app.petits.RepT17PetitsLatencyTest com.pocketstudio.app.onboarding.HomeScreensSayTheyScrollTest com.pocketstudio.app.remix.PiecesChipBringsThemUpV376Test com.pocketstudio.app.remix.Ec17ThumbRowAfterSeparationTest com.pocketstudio.app.export.Tour11ShareMoreBelowTest com.pocketstudio.app.CountWordsTest com.pocketstudio.app.PseudoLocaleTest com.pocketstudio.app.latency.LatencyScreenTest

Self-test du banc : vert (391 verts, 0 rouge, 168 sautés connus).
Garde transverse entière : verte (14 classes, 551 tests).
Aussi verts : TutoReadabilityBudgetTest, TutoLot4Test, et les classes qui citent la puce (LoopNotUnderChipTest, PiecesTwoRowsTest, BoardActionsVisibleTest, LayoutScanFloatTest, Lot6UiShareFormatRowTest, Tour10AidePlusLandscapeTest).
Captures regardées, non commitées : la puce, « Les mots de la musique » (recherche « acid » et « gliss »), Latence avec le bouton grisé. Pas de capture du Guide : ses changements sont prouvés par les tests seulement.
Aussi verts dans `:project-model:test` : `*guide*`, `*learn*`, I18nCatalogTest, HonestMixTest, F60IndonesianGlossaryTest, AcidNameTest, les ScaleWord.

fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt, app/src/main/java/com/pocketstudio/app/latency/LatencyScreen.kt, app/src/test/java/com/pocketstudio/app/onboarding/HomeScreensSayTheyScrollTest.kt, app/src/test/java/com/pocketstudio/app/petits/RepT17PetitsGuideScreenTest.kt, app/src/test/java/com/pocketstudio/app/petits/RepT17PetitsLatencyTest.kt, app/src/test/java/com/pocketstudio/app/petits/RepT17PetitsScrollHintTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt, project-model/src/main/kotlin/com/pocketstudio/model/learn/SoundGlossary.kt, project-model/src/test/kotlin/com/pocketstudio/model/guide/RepT17PetitsGuideTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/learn/RepT17PetitsGlossaryTest.kt, ui-components/src/main/java/com/pocketstudio/ui/ScrollHint.kt, project-model/src/main/resources/i18n/*/rep_t17_petits.json


chemin: Accueil et panneaux qui défilent (puce « ↓ N autres ») | test: RepT17PetitsScrollHintTest#theChipStaysAndCountsDownToTheLastCard
chemin: Guide (pourcentage) | test: RepT17PetitsGuideScreenTest#theGuidesPercentageDoesNotDropWhenAMelodyIsAdded
chemin: Guide (étape sans rien à changer) | test: RepT17PetitsGuideScreenTest#aStepWithNothingToChangeIsPassedAndNotSaidDone
chemin: Guide (« C'est fait ») | test: RepT17PetitsGuideScreenTest#theOptionDoneIsAnsweredOnce
chemin: Réglages, latence | test: RepT17PetitsLatencyTest#theGreyedButtonSaysWhyAndTheActiveOneDoesNot
