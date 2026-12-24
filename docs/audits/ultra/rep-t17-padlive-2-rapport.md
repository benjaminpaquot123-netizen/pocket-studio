# REP-T17-PADLIVE-2 : rapport

Branche `eq/rep-t17-padlive-2`, partie de `e703b6b1` (`eq/paquet-47`). Code : `633f2037` puis `29f13351`. État : « tenté ».

## Phrase d'acceptation (chef, option a ; remplace les précédentes)
« Téléphone debout : à toute taille de texte, là où la ligne est dite, elle se lit et ne couvre rien ; sinon elle est vraiment absente et TalkBack ne la lit pas. »
Tenu dans la matrice, et par une sonde provisoire, retirée : 15 langues, texte à 100, 115, 130, 150 et 200 %, 360 et 411 de large, de 600 à 900 dp utiles tous les 20 dp. 2400 écrans : ligne dite sur 1579, jamais coupée, sans recouvrir aucun élément ; absente de l'arbre sur les 821 autres, aucun fantôme. Téléphone debout, sans note affichée. À 200 %, la ligne rétrécit pour tenir (calcul de la relecture : environ 15 dp au lieu de 22 en français sur 360, contre 11 à 100 %).

## Hors de ce lot : le défaut couché, pour un lot à part (décision du chef)
- Ce qu'on voit : téléphone couché, la ligne des deux prises finit par « … », sa fin est perdue.
- Où : `PadLiveScreen.kt:433` (dite sans condition de place) et `TwoTakesLine` (deux lignes au plus, `TWO_TAKES_LINES`), dans une colonne de 36 % de la largeur.
- Mesuré (largeurs utiles jouées : 640, 692, 720, 752, 780, 800, 866, 914 ; hauteurs 336 et 387 ; 15 langues ; 100, 115, 130, 150, 200 %) : allemand à 130, 150 et 200 %, coupée à 640, 692, 720 et 752 ; français à 200 %, coupée à 640 et 692. Aucune autre coupure, aucun fantôme, aucun recouvrement.
- Déjà là avant : résultat identique, ligne pour ligne, sur la base `a4433e741`.
- Pourquoi rien ne le voit : la matrice tolère les « … » de Pad Live (`CaptureMatrixTest.kt:179`) et `RepT17PadliveWordsTest` ne joue le couché qu'à 100 %.
- Piste, non essayée : couché, la colonne défile, donc permettre une troisième ligne à `TwoTakesLine` devrait suffire. Test rouge possible : 752 × 336, allemand, 130 %, la ligne ne finit pas par « … ».

## Régression de ce lot, réparée : des noms de pads coupés
- Trouvée par la relecture neuve, dans `29f13351` (déjà dans l'intégration) ; la matrice la tolérait (`CaptureMatrixTest.kt:179`).
- Ce qu'on voyait : téléphone debout, texte à 130, 150 ou 200 %, des noms entiers avant ce lot finissaient par « … » (360 × 780, 130 %, en espagnol : deux pads disaient « Bucle de … »).
- Cause : la place gardée pour le mot du coin passait d'un coup de 24 à 31 dp à partir de 64 dp de pad.
- Correction : cette place ne grandit que si le nom y tient entier (`nameFits`), sinon 24 dp comme avant ; elle suit le texte jusqu'à 150 % au lieu de 130.
- Mesuré sur 3899 écrans (15 langues, 100 à 200 %, 360 et 411 de large, 600 à 900 dp utiles tous les 12 dp), contre la base `a4433e741`, avant tout ce lot :
  - densité 1,5, noms coupés : base 3889, avant correction 4117 (81 écrans en perdaient), maintenant 3889, aucun écran n'en perd ;
  - cadres du nom et du mot du coin qui se croisent : base 3677, avant correction 3025 (deux écrans neufs, arabe à 150 %, 411 de large), maintenant 2906, aucun écran n'en gagne.
  - aux densités de vrais téléphones, 5159 écrans chacune (115 à 200 %, 601 à 900 dp tous les 7 dp) : 2,625, base 6155 noms coupés, maintenant 6155 ; 3, base 6550, maintenant 6550 ; aucun écran n'en perd, aucun croisement neuf. Une première correction perdait encore 14 écrans à 2,625 par un arrondi d'un pixel : signalé par la relecture, réparé.
- Restent, comme dans la base : les noms déjà coupés à gros texte ; ce lot ne les a pas créés et ne les répare pas.
- Tests : `RepT17PadliveWordsTest#aLargeTextLeavesTheNamesWhole` (25 écrans, 15 langues), `#aLargeTextLeavesTheNamesWholeOnADenserScreen` (14 écrans) et `#aLargeTextKeepsTheNamesUnderTheCornersWord`, rouges sans la correction, verts avec.
- La sonde de la ligne des deux prises n'a pas été rejouée : son code n'a pas changé.

## Cause
La même pour les téléphones et la tablette. `PadLiveUpright` mesurait toujours la ligne, mais ne la plaçait pas quand elle aurait fait bouger les pads (règle de `f6c621cd`). Une ligne mesurée et non placée reste en haut à gauche pour TalkBack et pour la matrice, par-dessus « Pad Live », « ? », « 124 » et « REC ». À l'écran, elle ne se voyait pas du tout.

## Rouge puis vert
- Rouge, rejoué sur `e703b6b1` sans rien changer : 385 tests, 14 échecs. Téléphone 360 `padlive` à 1.0 en fr, de, it, pl, tr, id, hi, ar, ja, ko, zh-CN et pseudo ; téléphone 411 `padlive_en_1.3` ; tablette 8 `padlive_es_1.0`.
- Vert : la ligne n'est composée que si elle est dite. Quand elle prendrait la place des notes, cette place est réservée d'avance : les pads sont un peu plus bas, tout le temps, et ne bougent plus quand une note arrive.
- `29f13351` : la ligne reste dite à 130 % sur un téléphone de 411, et le nom d'un pad garde sa distance avec le mot du coin quand le texte est agrandi (sans cela, les pads plus bas le faisaient toucher en arabe et en chinois).
- Aucune attente, aucune exception de la matrice, aucun texte changé. Trois tests ajoutés dans `RepT17PadliveWordsTest`, pour les noms des pads.

## Où la ligne est absente
Sur des téléphones courts pour leur taille de texte (hauteurs utiles). Mesuré en français, en ne regardant que de 760 à 920 dp :
- 360 de large : à 115 %, 760 et 768 dp ; à 130 %, de 760 à 800 dp ; à 150 %, de 760 à 872 dp ;
- 411 de large : à 130 %, de 784 à 800 dp ; à 150 %, de 800 à 848 dp.

En hindi : 360 à 130 %, 708 dp.

Plus bas que 760 dp, elle manque aussi : sur les 32 écrans de la sonde (360 et 411, de 600 à 900 dp), absente selon la langue sur 1 à 2 à 100 % ; 2 à 4 à 115 % ; 14 à 17 à 130 % ; 18 à 19 à 150 % ; 12 à 18 à 200 %.

**À 100 % aussi, dans une bande étroite, hors des écrans de la matrice** : 360 de large, mesuré tous les 12 dp de 560 à 896 dp, dans les 15 langues : absente à 668 et 680 dp (fr, nl, es, pt-BR, de, it, tr, id), à 656, 668 et 680 (en, pl), à 668, 680 et 692 (ja), à 656 seulement (hi, ar, ko, zh-CN) ; dite partout ailleurs. 411 de large : dite partout. Un téléphone de 360 × 740 avec barre d'état et trois boutons (24 + 48 dp) tombe à 668 dp. Quand elle est absente, elle n'est pas dans l'arbre du tout. `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` exige l'absence à 360 × 780 à 130 % ; aucun test ne l'exige à 100 %. Avant ce lot, elle ne se voyait pas non plus sur ces écrans (à 100 %, dans la bande : déduit du code de la base par la relecture, pas mesuré).

## À savoir
- Prix : là où la ligne apparaît maintenant, les pads sont plus bas qu'avant. Mesuré en français, hauteur d'un pad, base puis lot : 360 × 708 à 100 %, 80 puis 69 dp ; 360 × 740 à 100 %, 87 puis 77 ; 411 × 842 à 130 %, 97 puis 83 (une première version donnait des pixels d'écran de test pour des dp) ; aucun changement à 360 × 780 et 411 × 891 à 100 %. La place gardée sous eux est vide, ou montre le tempo sur un écran d'au moins 760 dp.
- Repli de « Plus » (constat 2 de la relecture, calculé) : mesuré ensuite image par image par une sonde provisoire, retirée, sur 8 téléphones où la ligne est dite. Les pads ne passent jamais sous leur taille de départ. Aucun test permanent ne le garde.
- Déjà rouges avant ce lot, hors matrice, vus par une sonde provisoire (toutes les langues, 100 et 130 %, retirée) : arabe 360 à 130 %, le mot du coin touche deux noms de pads de 3 dp ; allemand 411 à 130 %, « Acid-303-Loop » coupé entre deux lignes.
- Déjà là aussi : sur un écran court à 130 %, une note prend encore 14 dp aux pads.
- Le commentaire de `PadLiveScreen.kt:592` promet que la ligne se tait dès que les pads sont trop bas : ce n'est vérifié que quand la place des notes est réservée. Laissé tel quel, pour ne pas changer le code après la relecture.
- Des images de référence `app/screenshots/padlive*.png` ne correspondent plus au nouvel écran. Aucune n'est commitée (consigne) ; `scripts/screenshot-diff.py` le signale sans faire rougir la CI.
- `scripts/bench/garde-classes.txt` : les six classes `CaptureMatrix*` y sont. Aucune ne porte l'étiquette de la garde transverse, donc pas de double jeu.

## Tests
Sur la tête du code `75bba796`, tous verts : 996 tests, 0 échec, 274 sautés (tous dans `PadLiveScreenshotTest` et `PadLiveSmallPhoneScreenshotTest`) : les six classes `CaptureMatrix*` entières, tout `com.pocketstudio.app.padlive`, `Lot6PadKeptBandTest`, `StillPadsEverywhereTest`, `TalkBackNamesTest`, `A11yTargetsFixTest`. `garde-transverse.sh` : 48 classes, 754 tests, vert. Aucune capture de cette tête n'a été regardée.

Historique :
La fusion de l'intégration (`a4433e741`) n'apporte que des documents : le code testé n'a pas bougé, rien n'est rejoué.
Sur `29f13351`, tous verts : les six classes `CaptureMatrix*` entières (470 tests), tout `com.pocketstudio.app.padlive`, toutes les classes `*PadLive*`, `StillPadsEverywhereTest`, `TalkBackNamesTest`, `A11yTargetsFixTest`. `garde-transverse.sh` : 48 classes, 754 tests, vert.
Écrans entiers regardés : téléphone 360, tablette 8 et téléphone 411 à 130 %, en fr, es et ar ; téléphone 360 aussi à 100 % en fr et ar ; tablette aussi à 100 % en es.

tests: *CaptureMatrixPhone360Test, *CaptureMatrixPhone411Test, *CaptureMatrixPhoneLandTest, *CaptureMatrixTablet8Test, *CaptureMatrixTablet11LandTest, *CaptureMatrixBigFontTest, *Lot6PadKeptBandTest, *RepT17PadliveStillPadsTest, *RepT17PadliveWordsTest, *RepT17PadliveScreenTest, *StillPadsEverywhereTest
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveWordsTest.kt, scripts/bench/garde-classes.txt, docs/audits/ultra/rep-t17-padlive-2-rapport.md, docs/audits/ultra/rep-t17-padlive-2-relecture.md
chemin: Pad Live, téléphone 360, toutes les langues | test: CaptureMatrixTest#screenFits
chemin: Pad Live, téléphone debout, gros texte, noms des pads | test: RepT17PadliveWordsTest#aLargeTextLeavesTheNamesWhole
chemin: Pad Live, téléphone 411 à 130 % | test: CaptureMatrixTest#screenFits
chemin: Pad Live, tablette 8 pouces | test: CaptureMatrixTest#screenFits
chemin: Pad Live, « Perf gardée » s'affiche | test: Lot6PadKeptBandTest#padsKeepSizeAndPlaceWhenTheKeptBandShows
