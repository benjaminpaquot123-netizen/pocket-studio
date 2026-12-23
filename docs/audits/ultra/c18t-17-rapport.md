# C18T-17 : Live, effets et pavé XY (rapport)

Branche `eq/c18t-17`, partie de `eq/paquet-47` ad557a3e0 ; `ccr-80af1a1b-mn0wec` 27794fe5 y est contenu. Fiche : `docs/lots/C18T-17.md` au commit 5962f9357. Code final : 0e56977b.
Onze défauts **tentés**, aucun « déjà fait », aucun « non pris ». Rien n'est « corrigé » tant qu'un testeur neuf ne l'a pas constaté.

L = `C18t17LiveTest`, S = `C18t17SensTest`, C = `C18t17CoupesTest`.

| Défaut | État | Rouge → vert | Test |
|---|---|---|---|
| C18-live-111 | tenté | ae8f3bd1 → 76d5e85d | L `putBackWorksOnTheSpacePadOfATrack`, `putBackWorksOnTheWobblePadOfATrack` (témoin : `putBackWorksOnTheBrokenSoundPadOfATrack`) |
| C18-live-127 | tenté | ae8f3bd1 → 76d5e85d ; b7878200 → 0e56977b | L `theCutsAreWholeOnAUsualPhone`, `…OnASmallPhone`, `…LyingDown` (témoin : `…OnATallPhone`), `aFingerThatSlidesALittleKeepsItsEffectOnAUsualPhone`, `theHeldPageNeverScrollsForARoundedPixel` |
| C18-live-29 | tenté | ae8f3bd1 → 76d5e85d | S `rightToLeftTheRollTouchedPlays` (témoin de gauche à droite dans la même classe) |
| C18-langues-15 | tenté | ae8f3bd1 → 76d5e85d | C `theHeldEffectsKeepTheirNames_frenchLargeText` |
| C18-langues-06 | tenté | ae8f3bd1 → 76d5e85d | C `resetEverythingIsWhole_german`, `resetEverythingIsWhole_frenchLargeText` |
| C18-live-112 | tenté | ae8f3bd1 → 76d5e85d | L `theDragStaysOnItsTrack` |
| C18-live-128 | tenté | ae8f3bd1 → 76d5e85d | L `theFirstStepOfTheFilterLeavesTheResonance` |
| V1-254 | tenté | ae8f3bd1 → 76d5e85d ; 23a98399 → 2ba90bb1 | L `theArrowThePadlockAndTheWheelHaveTheirWord`, `theWheelHasItsWordOnAWidePanelToo` ; C `theWordsUnderTheIconsAreWholeInEveryLanguage` |
| C18-live-35 | tenté | ae8f3bd1 → 76d5e85d | L `putBackWithTheLockOnDoesNotLockTheFilter` |
| C18-live-34 | tenté | ae8f3bd1 → 76d5e85d | L `aCountdownEndedByStopDoesNotComeBack` |
| C18-live-30 | tenté | ae8f3bd1 → 76d5e85d | L `aTrackChopperHeldThroughATrackChangeIsFreedByTheUnlock` |

Une attente a changé entre le rouge et le vert : le mot sous la roue est « Régler », pas « Réglages » (raison dans `docs/decisions/c18t-17.md`).

## Vérifications

Sur le code final (0e56977b, tête 8a46a26b) :
- tests ciblés (les trois classes du lot, les classes Live voisines, les captures `ScreenshotTest.live*`) : 128 verts, 0 rouge ;
- `scripts/bench/selftest.sh` : 391 verts, 0 rouge, 168 sautés ;
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 754 tests.

Avant la dernière correction (un arrondi de hauteur dans `LiveFx.kt`), pas rejoués depuis :
- `:project-model:test` en entier : 1 694 tests, 0 rouge (module non touché) ;
- captures de tablette, accessibilité et tailles d'écran : 73 tests, 0 rouge ;
- captures entières regardées en français, allemand et arabe, à 100 et 130 %, petit téléphone et couché. Aucune commitée.

## Ce qui n'est pas vert, ou reste à savoir

- Le pavé « Couleur » d'une piste (`mixer/QuickFx.kt`, hors de la fiche) n'a toujours pas de « Remettre » pour TalkBack : la phrase de C18-live-111 n'est donc pas tenue pour lui.
- Sur un petit téléphone ou couché, les trois « Sans… » s'atteignent en faisant défiler. Le doigt qui défile sur un bouton allume l'effet le temps du geste ; verrou mis, l'effet reste allumé jusqu'à un nouvel appui. La page d'une piste faisait déjà ainsi.
- Le titre « L'effet » (`LiveScreen.kt`, hors de la fiche) est coupé en allemand à 360 dp. Par estimation, non mesurée, il manquait déjà de place avant ; les outils élargis lui en prennent environ 22 dp de plus.
- Rouges hérités, non touchés : F58HindiSimpleTest, AccessibilityScanTest mixer_export, I18nCatalogTest.noTranslationIsLeftUnused (clés d'autres lots).
- Rien n'a été essayé sur un vrai téléphone.

## Zones de textes

Le commit 1af1dab4 reprend tel quel le commit 563d42d340 (zones de textes `c18t_*`, `I18n.kt` et ses fichiers), qui n'est pas de ce lot : ses fichiers ne sont pas dans la ligne « fichiers: ».

## Clés orphelines

Aucune : le lot n'ajoute ni ne retire de clé.

## Lignes pour les outils

tests: C18t17LiveTest, C18t17SensTest, C18t17CoupesTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/live/LiveXy.kt, app/src/test/java/com/pocketstudio/app/audit/C18t17CoupesTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t17LiveTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t17SensTest.kt, docs/audits/ultra/c18t-17-rapport.md, docs/audits/ultra/c18t-17-relecture.md, docs/decisions/c18t-17.md
chemin: Live, effets, pavé Espace d'une piste | test: C18t17LiveTest#putBackWorksOnTheSpacePadOfATrack
chemin: Live, effets, pavé Wobble d'une piste | test: C18t17LiveTest#putBackWorksOnTheWobblePadOfATrack
chemin: Live, effets, page Tenu, téléphone courant | test: C18t17LiveTest#theCutsAreWholeOnAUsualPhone
chemin: Live, effets, page Tenu, petit téléphone | test: C18t17LiveTest#theCutsAreWholeOnASmallPhone
chemin: Live, effets, page Tenu, couché | test: C18t17LiveTest#theCutsAreWholeLyingDown
chemin: Live, effets, page Répéter, de droite à gauche | test: C18t17SensTest#rightToLeftTheRollTouchedPlays
chemin: Live, effets, noms de la page Tenu, grande police | test: C18t17CoupesTest#theHeldEffectsKeepTheirNames_frenchLargeText
chemin: Live, effets, Tout remettre, allemand | test: C18t17CoupesTest#resetEverythingIsWhole_german
chemin: Live, effets, Tout remettre, grande police | test: C18t17CoupesTest#resetEverythingIsWhole_frenchLargeText
chemin: Live, effets, changement de piste pendant un geste | test: C18t17LiveTest#theDragStaysOnItsTrack
chemin: Live, effets, pavé Filtre avec TalkBack | test: C18t17LiveTest#theFirstStepOfTheFilterLeavesTheResonance
chemin: Live, effets, flèche, cadenas et roue | test: C18t17CoupesTest#theWordsUnderTheIconsAreWholeInEveryLanguage
chemin: Live, effets, Remettre avec le verrou | test: C18t17LiveTest#putBackWithTheLockOnDoesNotLockTheFilter
chemin: Live, effets, compte à rebours après Stop | test: C18t17LiveTest#aCountdownEndedByStopDoesNotComeBack
chemin: Live, effets, hachoir d'une piste et déverrouillage | test: C18t17LiveTest#aTrackChopperHeldThroughATrackChangeIsFreedByTheUnlock
corrige: C18-live-111 | gravité: moyen
corrige: C18-live-127 | gravité: moyen
corrige: C18-live-29 | gravité: moyen
corrige: C18-langues-15 | gravité: moyen
corrige: C18-langues-06 | gravité: moyen
corrige: C18-live-112 | gravité: moyen
corrige: C18-live-128 | gravité: moyen
corrige: V1-254 | gravité: mineur
corrige: C18-live-35 | gravité: mineur
corrige: C18-live-34 | gravité: mineur
corrige: C18-live-30 | gravité: mineur
