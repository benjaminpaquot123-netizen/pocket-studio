# Tour 9 · lot écrans-1214 (fiche A de TRI-RETOURS-1214) : rapport

Base : ccr-80af1a1b-mn0wec. Branche : eq/ecrans-1214 (imposée par le chef ; le pré-vol nomme par défaut eq/tour-9-ecrans-1214).

fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt, app/src/test/java/com/pocketstudio/app/AcidGenerateBringsGridTest.kt, app/src/test/java/com/pocketstudio/app/MixDrumsExpandVisibleTest.kt, app/src/test/java/com/pocketstudio/app/ModeChoiceFillsScreenTest.kt, app/screenshots/, docs/audits/ultra/tour-9-ecrans-1214-rapport.md, docs/audits/ultra/tour-9-ecrans-1214-relecture.md

tests: *AcidGenerateBringsGridTest *MixDrumsExpandVisibleTest *ModeChoiceFillsScreenTest *SimpleMixWholeWordsTest *ModeStep* *Tour11ModeStepTallTest *F08ModeStepThumbWideTest *BenchSelfTest com.pocketstudio.app.nav.SimpleMix* *L02MixTest *Tour9MixFaderNoBenchTest *Tour9MixCapturesTest

chemin: acid (Écris-moi une ligne / Génère-moi un pattern) | test: AcidGenerateBringsGridTest#theGridComesIntoViewAfterWriteMeALine
chemin: acid Pro (Génère-moi un pattern) | test: AcidGenerateBringsGridTest#theGridComesIntoViewAfterGenerateAPattern
chemin: Mix Simple, tranche Batterie | test: MixDrumsExpandVisibleTest#theDrumsStripSaysItOpens
chemin: Mix Pro, tranche Batterie | test: MixDrumsExpandVisibleTest#theProMixerSaysTheDrumsOpen
chemin: nouveau projet, Simple ou Pro ? | test: ModeChoiceFillsScreenTest#theCardsStartInTheTopHalf

## Défauts
- A1 corrigé (tenté) : après la génération, l'écran amène la grille de la 303 en vue (bringIntoView). Captures : app/screenshots/acid_generate_grid_simple.png, acid_generate_grid_pro.png.
- A2 corrigé (tenté) : sous la tranche Batterie du Mix Simple, un bouton « Voir ses sons » / « Replier » avec flèche. Captures : app/screenshots/nav/simple_mix.png, simple_mix_drums.png.
- A3 corrigé (tenté, fiche réécrite avec Console.kt) : sous la tranche Batterie du Mix Pro, un bouton « Voir ses sons » (chevron + mots) ouvre les pads. Il est posé sous la tranche, pas dedans : toutes les tranches gardent la même hauteur (le fond dégradé suit la hauteur ; L02MixTest#cma69 l'a vu). Captures : app/screenshots/tour9/mix_pro.png (et mix_simple.png, réenregistrée après A2).
- A4 corrigé (tenté) : le choix du mode part du haut (titre à 72 dp au plus, cartes dans la moitié haute) ; l'image prend la place restante, la première carte reste à portée du pouce. Capture : app/screenshots/mode_choice_fills_screen.png.
  Test ancien remplacé : ModeStepCenteredTest, phrase « the whole step centred » (le bloc n'est plus centré, il part du haut).

## Vérifications
- Tests ciblés : verts (dont 25 tests ModeStep/mode, 52 du grand lot acid/mix, SimpleMixWholeWordsTest 130 % et 200 %).
- Garde transverse : premier passage rouge sur BenchSelfTest#everyIconOfTheAppHasItsShape (icône KeyboardArrowLeft inconnue d'IconShapes) ; corrigé par la flèche droite retournée.
