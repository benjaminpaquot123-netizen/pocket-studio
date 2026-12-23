# REP-T17-PADLIVE-2 : rapport

Branche `eq/rep-t17-padlive-2`, partie de `e703b6b1` (`eq/paquet-47`). Code : `633f2037` puis `29f13351`. État : « tenté », avec une limite à trancher par le chef (plus bas).

## Phrase d'acceptation
La ligne des deux prises ne recouvre rien et n'est recouverte par rien, sur téléphone 360 et 411 et sur tablette 8 pouces, dans toutes les langues, et elle reste lisible. Les pads gardent leur taille et leur place quand « Perf gardée » s'affiche.
- Rien n'est recouvert par la ligne : tenu dans les 14 langues traduites, en français et en pseudo-langue, à 100 % et 130 %, sur les trois appareils.
- Ligne visible : tenu à 100 %. À 130 %, elle manque encore dans les cas de la section « À trancher ».

## Cause
La même pour les téléphones et la tablette. `PadLiveUpright` mesurait toujours la ligne, mais ne la plaçait pas quand elle aurait fait bouger les pads (règle de `f6c621cd`). Une ligne mesurée et non placée reste en haut à gauche pour TalkBack et pour la matrice, par-dessus « Pad Live », « ? », « 124 » et « REC ». À l'écran, elle ne se voyait pas du tout.

## Rouge puis vert
- Rouge, rejoué sur `e703b6b1` sans rien changer : 385 tests, 14 échecs. Téléphone 360 `padlive` à 1.0 en fr, de, it, pl, tr, id, hi, ar, ja, ko, zh-CN et pseudo ; téléphone 411 `padlive_en_1.3` ; tablette 8 `padlive_es_1.0`.
- Vert : la ligne n'est composée que si elle est dite. Quand elle prendrait la place des notes, cette place est réservée d'avance : les pads sont un peu plus bas, tout le temps, et ne bougent plus quand une note arrive.
- `29f13351` : la ligne reste dite à 130 % sur un téléphone de 411, et le nom d'un pad garde sa distance avec le mot du coin quand le texte est agrandi (sans cela, les pads plus bas le faisaient toucher en arabe et en chinois).
- Aucun test, aucune attente, aucune exception de la matrice, aucun texte changé.

## À trancher par le chef
**À 130 % de taille de texte, la ligne n'est pas dite sur certains téléphones de 360** (le « grave » de la relecture). Mesuré : en français pour 760 à 800 dp de haut utiles, en hindi pour 708 dp.
`RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` exige que la ligne soit absente à 360 × 780 en 130 %. La fiche demande « ni disparue » et interdit de changer un test : les deux ne peuvent pas être vrais ensemble. Soit la phrase vaut à 100 %, soit ce test change. Avant ce lot, la ligne ne se voyait pas non plus sur ces écrans.

Tant que ce n'est pas tranché, `pre-vol.sh rep t17-padlive-2` est refusé pour ce seul grave de la relecture.

## À savoir
- Prix : là où la ligne apparaît maintenant, les pads sont un peu plus bas qu'avant, et une bande vide reste sous eux pour les notes.
- Déjà rouges avant ce lot, hors matrice, vus par une sonde provisoire (toutes les langues, 100 et 130 %, retirée) : arabe 360 à 130 %, le mot du coin touche deux noms de pads de 3 dp ; allemand 411 à 130 %, « Acid-303-Loop » coupé entre deux lignes.
- Déjà là aussi : sur un écran court à 130 %, une note prend encore 14 dp aux pads.
- Le commentaire de `PadLiveScreen.kt:592` promet que la ligne se tait dès que les pads sont trop bas : ce n'est vérifié que quand la place des notes est réservée. Laissé tel quel, pour ne pas changer le code après la relecture.
- Des images de référence `app/screenshots/padlive*.png` ne correspondent plus au nouvel écran. Aucune n'est commitée (consigne) ; `scripts/screenshot-diff.py` le signale sans faire rougir la CI.
- `scripts/bench/garde-classes.txt` : les cinq classes `CaptureMatrix*` y sont. Aucune ne porte l'étiquette de la garde transverse, donc pas de double jeu.

## Tests
Sur `29f13351`, tous verts : les cinq classes `CaptureMatrix*` entières (464 tests), tout `com.pocketstudio.app.padlive`, toutes les classes `*PadLive*`, `StillPadsEverywhereTest`, `TalkBackNamesTest`, `A11yTargetsFixTest`. `garde-transverse.sh` : 48 classes, 754 tests, vert.
Écrans entiers regardés : téléphone 360, tablette 8 et téléphone 411 à 130 %, en fr, es et ar ; téléphone 360 aussi à 100 % en fr et ar ; tablette aussi à 100 % en es.

tests: *CaptureMatrixPhone360Test, *CaptureMatrixPhone411Test, *CaptureMatrixPhoneLandTest, *CaptureMatrixTablet8Test, *CaptureMatrixTablet11LandTest, *Lot6PadKeptBandTest, *RepT17PadliveStillPadsTest, *RepT17PadliveWordsTest, *RepT17PadliveScreenTest, *StillPadsEverywhereTest
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, scripts/bench/garde-classes.txt, docs/audits/ultra/rep-t17-padlive-2-rapport.md, docs/audits/ultra/rep-t17-padlive-2-relecture.md
chemin: Pad Live, téléphone 360, toutes les langues | test: CaptureMatrixTest#screenFits
chemin: Pad Live, téléphone 411 à 130 % | test: CaptureMatrixTest#screenFits
chemin: Pad Live, tablette 8 pouces | test: CaptureMatrixTest#screenFits
chemin: Pad Live, « Perf gardée » s'affiche | test: Lot6PadKeptBandTest#padsKeepSizeAndPlaceWhenTheKeptBandShows
