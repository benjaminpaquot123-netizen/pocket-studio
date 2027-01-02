# Tour 9 · lot écrans-1214 (fiche A de TRI-RETOURS-1214) : rapport

Base : ccr-80af1a1b-mn0wec. Branche : eq/tour-9-ecrans-1214-v2 (même commit que eq/ecrans-1214-v2), refaite depuis debdd395 après le refus du portail (sur eq/ecrans-1214, deux « vert » n'avaient pas de « rouge » du même sujet). Elle a deux paires rouge/vert, et le contenu reste celui de eq/ecrans-1214, avec les deux changements notés plus bas.

fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt, app/src/test/java/com/pocketstudio/app/AcidGenerateBringsGridTest.kt, app/src/test/java/com/pocketstudio/app/MixDrumsExpandVisibleTest.kt, app/src/test/java/com/pocketstudio/app/ModeChoiceFillsScreenTest.kt, app/screenshots/, docs/audits/ultra/tour-9-ecrans-1214-rapport.md, docs/audits/ultra/tour-9-ecrans-1214-relecture.md, docs/audits/ultra/tour-9-ecrans-1214-v2-rapport.md, docs/audits/ultra/tour-9-ecrans-1214-v2-relecture.md

tests: *AcidGenerateBringsGridTest *MixDrumsExpandVisibleTest *ModeChoiceFillsScreenTest *SimpleMixWholeWordsTest *ModeStepCenteredTest *ModeStepNoGapTest *ModeStepThumbTest *Tour11ModeStepTallTest *F08ModeStepThumbWideTest *BenchSelfTest *SimpleMixTest *SimpleMixArabicScreenshotTest *SimpleMixScale130ScreenshotTest *SimpleMixTabletScreenshotTest *L02MixTest *Tour9MixFaderNoBenchTest *Tour9MixCapturesTest

chemin: acid (Écris-moi une ligne / Génère-moi un pattern) | test: AcidGenerateBringsGridTest#theGridComesIntoViewAfterWriteMeALine
chemin: acid Pro (Génère-moi un pattern) | test: AcidGenerateBringsGridTest#theGridComesIntoViewAfterGenerateAPattern
chemin: Mix Simple, tranche Batterie | test: MixDrumsExpandVisibleTest#theDrumsStripSaysItOpens
chemin: Mix Pro, tranche Batterie | test: MixDrumsExpandVisibleTest#theProMixerSaysTheDrumsOpen
chemin: nouveau projet, Simple ou Pro ? | test: ModeChoiceFillsScreenTest#theCardsStartInTheTopHalf

## Défauts
- A1 corrigé (tenté) : après la génération, l'écran amène la grille de la 303 en vue (bringIntoView). Pas de capture : la ligne générée est tirée au hasard, son image change d'un passage à l'autre (constaté en v2 : deux enregistrements de suite donnent deux images différentes). Le test vérifie la position de la grille, pas son image.
- A2 corrigé (tenté) : sous la tranche Batterie du Mix Simple, un bouton « Voir ses sons » / « Replier » avec flèche. Captures : app/screenshots/nav/simple_mix.png et simple_mix_drums.png ; en v2, celles de la tablette, du 130 % et de l'arabe ont aussi été réenregistrées (tablet/, scale130/, i18n/ar_simple_mix*).
- A3 corrigé (tenté, fiche réécrite avec Console.kt) : sous la tranche Batterie du Mix Pro, un bouton « Voir ses sons » (chevron + mots) ouvre les pads. Il est posé sous la tranche, pas dedans : toutes les tranches gardent la même hauteur (le fond dégradé suit la hauteur ; L02MixTest#cma69 l'a vu). Captures : app/screenshots/tour9/mix_pro.png (et mix_simple.png, réenregistrée après A2).
- A4 corrigé (tenté) : le choix du mode part du haut (titre à 72 dp au plus, cartes dans la moitié haute) ; l'image prend la place restante, la première carte reste à portée du pouce. Capture : app/screenshots/mode_choice_fills_screen.png.
  Test ancien remplacé : ModeStepCenteredTest, phrase « the whole step centred » (le bloc n'est plus centré, il part du haut).

## Vérifications
- Tests ciblés : verts (dont 25 tests ModeStep/mode, 52 du grand lot acid/mix, SimpleMixWholeWordsTest 130 % et 200 %).
- Garde transverse : premier passage rouge sur BenchSelfTest#everyIconOfTheAppHasItsShape (icône KeyboardArrowLeft inconnue d'IconShapes) ; corrigé par la flèche droite retournée.
- v2 : tests ciblés verts (79 tests). Au premier passage, BenchSelfTest a échoué une fois (« no line at thumb_more », la barre du pouce, en dehors du lot) ; il passe seul, puis dans le passage ciblé complet suivant.
