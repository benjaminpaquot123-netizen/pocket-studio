# REP-T17-PADLIVE-2 : rapport

Branche `eq/rep-t17-padlive-2`, partie de `e703b6b1` (`eq/paquet-47`). Code : `633f2037` puis `29f13351`. État : « tenté ».

## Phrase d'acceptation (décision du chef, option a ; remplace celle de la fiche)
« À 100 %, la ligne « ● REC : ta perf… » se lit et ne couvre rien ; à 130 %, sur un petit écran où elle ne tient pas, elle est vraiment absente et TalkBack ne la lit pas. » `RepT17PadliveStillPadsTest` reste comme il est.
Tenu dans la matrice (14 langues, français et pseudo-langue, téléphones 360 × 780 et 411 × 914, tablette 8 pouces). Un écart à 100 % hors matrice : voir « Où la ligne est absente ».

## Cause
La même pour les téléphones et la tablette. `PadLiveUpright` mesurait toujours la ligne, mais ne la plaçait pas quand elle aurait fait bouger les pads (règle de `f6c621cd`). Une ligne mesurée et non placée reste en haut à gauche pour TalkBack et pour la matrice, par-dessus « Pad Live », « ? », « 124 » et « REC ». À l'écran, elle ne se voyait pas du tout.

## Rouge puis vert
- Rouge, rejoué sur `e703b6b1` sans rien changer : 385 tests, 14 échecs. Téléphone 360 `padlive` à 1.0 en fr, de, it, pl, tr, id, hi, ar, ja, ko, zh-CN et pseudo ; téléphone 411 `padlive_en_1.3` ; tablette 8 `padlive_es_1.0`.
- Vert : la ligne n'est composée que si elle est dite. Quand elle prendrait la place des notes, cette place est réservée d'avance : les pads sont un peu plus bas, tout le temps, et ne bougent plus quand une note arrive.
- `29f13351` : la ligne reste dite à 130 % sur un téléphone de 411, et le nom d'un pad garde sa distance avec le mot du coin quand le texte est agrandi (sans cela, les pads plus bas le faisaient toucher en arabe et en chinois).
- Aucun test, aucune attente, aucune exception de la matrice, aucun texte changé.

## Où la ligne est absente
Sur des téléphones courts pour leur taille de texte (hauteurs utiles). Mesuré en français :
- 360 de large : à 115 %, 760 et 768 dp ; à 130 %, de 760 à 800 dp ; à 150 %, de 760 à 872 dp ;
- 411 de large : à 130 %, de 784 à 800 dp ; à 150 %, de 800 à 848 dp.

En hindi : 360 à 130 %, 708 dp.

**À 100 % aussi, dans une bande étroite, hors des écrans de la matrice** : 360 de large, mesuré tous les 12 dp de 560 à 896 dp, dans les 15 langues : absente à 668 et 680 dp (fr, nl, es, pt-BR, de, it, tr, id), à 656, 668 et 680 (en, pl), à 668, 680 et 692 (ja), à 656 seulement (hi, ar, ko, zh-CN) ; dite partout ailleurs. 411 de large : dite partout. Un téléphone de 360 × 740 avec barre d'état et trois boutons (24 + 48 dp) tombe à 668 dp. Quand elle est absente, elle n'est pas dans l'arbre du tout. `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` exige l'absence à 360 × 780 à 130 % ; aucun test ne l'exige à 100 %. Avant ce lot, elle ne se voyait pas non plus sur ces écrans (à 100 %, dans la bande : déduit du code de la base par la relecture, pas mesuré).

## À trancher par le chef
La bande à 100 % contredit la phrase d'acceptation (1 grave à la relecture, pas un recul). Soit elle est acceptée par écrit, soit la ligne y est dite, avec des pads sous le seuil de 64 dp : code à changer, donc tests et relecture à refaire.

## À savoir
- Prix : là où la ligne apparaît maintenant, les pads sont plus bas qu'avant. Mesuré en français, hauteur d'un pad, base puis lot : 360 × 708 à 100 %, 80 puis 69 dp ; 360 × 740 à 100 %, 87 puis 77 ; 411 × 842 à 130 %, 97 puis 83 (une première version donnait des pixels d'écran de test pour des dp) ; aucun changement à 360 × 780 et 411 × 891 à 100 %. La place gardée sous eux est vide, ou montre le tempo sur un écran d'au moins 760 dp.
- Repli de « Plus » (constat 2 de la relecture, calculé) : mesuré ensuite image par image par une sonde provisoire, retirée, sur 8 téléphones où la ligne est dite. Les pads ne passent jamais sous leur taille de départ. Aucun test permanent ne le garde.
- Déjà rouges avant ce lot, hors matrice, vus par une sonde provisoire (toutes les langues, 100 et 130 %, retirée) : arabe 360 à 130 %, le mot du coin touche deux noms de pads de 3 dp ; allemand 411 à 130 %, « Acid-303-Loop » coupé entre deux lignes.
- Déjà là aussi : sur un écran court à 130 %, une note prend encore 14 dp aux pads.
- Le commentaire de `PadLiveScreen.kt:592` promet que la ligne se tait dès que les pads sont trop bas : ce n'est vérifié que quand la place des notes est réservée. Laissé tel quel, pour ne pas changer le code après la relecture.
- Des images de référence `app/screenshots/padlive*.png` ne correspondent plus au nouvel écran. Aucune n'est commitée (consigne) ; `scripts/screenshot-diff.py` le signale sans faire rougir la CI.
- `scripts/bench/garde-classes.txt` : les six classes `CaptureMatrix*` y sont. Aucune ne porte l'étiquette de la garde transverse, donc pas de double jeu.

## Tests
La fusion de l'intégration (`a4433e741`) n'apporte que des documents : le code testé n'a pas bougé, rien n'est rejoué.
Sur `29f13351`, tous verts : les six classes `CaptureMatrix*` entières (470 tests), tout `com.pocketstudio.app.padlive`, toutes les classes `*PadLive*`, `StillPadsEverywhereTest`, `TalkBackNamesTest`, `A11yTargetsFixTest`. `garde-transverse.sh` : 48 classes, 754 tests, vert.
Écrans entiers regardés : téléphone 360, tablette 8 et téléphone 411 à 130 %, en fr, es et ar ; téléphone 360 aussi à 100 % en fr et ar ; tablette aussi à 100 % en es.

tests: *CaptureMatrixPhone360Test, *CaptureMatrixPhone411Test, *CaptureMatrixPhoneLandTest, *CaptureMatrixTablet8Test, *CaptureMatrixTablet11LandTest, *CaptureMatrixBigFontTest, *Lot6PadKeptBandTest, *RepT17PadliveStillPadsTest, *RepT17PadliveWordsTest, *RepT17PadliveScreenTest, *StillPadsEverywhereTest
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, scripts/bench/garde-classes.txt, docs/audits/ultra/rep-t17-padlive-2-rapport.md, docs/audits/ultra/rep-t17-padlive-2-relecture.md
chemin: Pad Live, téléphone 360, toutes les langues | test: CaptureMatrixTest#screenFits
chemin: Pad Live, téléphone 411 à 130 % | test: CaptureMatrixTest#screenFits
chemin: Pad Live, tablette 8 pouces | test: CaptureMatrixTest#screenFits
chemin: Pad Live, « Perf gardée » s'affiche | test: Lot6PadKeptBandTest#padsKeepSizeAndPlaceWhenTheKeptBandShows
