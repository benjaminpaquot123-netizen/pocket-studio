# REP-PADLIVE-COUCHE : rapport

Branche `eq/rep-padlive-couche`, partie de `be5bc2d47` (tête finie de `eq/rep-t17-padlive-2`). Rouge : `ee1ff639`. Vert : `cfd494f5`. État : « tenté » (aucun testeur neuf ne l'a encore constaté).

corrige: PADC-01 | gravité: moyen
corrige: PADC-02 | gravité: moyen
corrige: PADC-03 | gravité: moyen
corrige: PADC-04 | gravité: moyen

tests: *RepPadliveCoucheTest, *RepT17PadliveWordsTest, *CaptureMatrix*, com.pocketstudio.app.padlive.*
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/test/java/com/pocketstudio/app/padlive/RepPadliveCoucheTest.kt, scripts/bench/garde-classes.txt, docs/audits/ultra/rep-padlive-couche-rapport.md, docs/audits/ultra/rep-padlive-couche-relecture.md
chemin: Pad Live couché, ligne des deux prises | test: RepPadliveCoucheTest#lyingDownTheLineOfBothTakesIsWhole
chemin: Pad Live couché, ligne atteinte en défilant | test: RepPadliveCoucheTest#lyingDownAScrollShowsTheLineOfBothTakes
chemin: Pad Live debout et couché, nom et mot du coin | test: RepPadliveCoucheTest#noNameTouchesTheWordOfItsPad
chemin: Pad Live debout, allemand 411 à 130 % | test: RepPadliveCoucheTest#theGermanAcidLoopIsWhole
chemin: Pad Live en gros texte, 15 langues | test: RepPadliveCoucheTest#aLargeTextCutsNothingNew
chemin: Pad Live en gros texte, écran plus dense | test: RepPadliveCoucheTest#aLargeTextCutsNothingNewOnAnotherScreen

## Ce qui change à l'écran
- PADC-01, « Téléphone couché, je lis la ligne des deux prises jusqu'au bout » : trois lignes au plus au lieu de deux, couché seulement. La colonne défile, les pads ne bougent pas. Il faut faire défiler la colonne pour voir la ligne, comme avant.
- PADC-02, « En arabe à gros texte, aucun mot de Pad Live n'en touche un autre » : à partir de 130 %, le mot du coin prend la hauteur que le nom lui laisse, il rapetisse au lieu de le croiser.
- PADC-03, « En allemand à gros texte, je lis le nom entier de ce pad » : « Acid-303-Loop » est entier, debout, 411 de large à 130 %, à partir d'environ 660 à 720 dp utiles selon la densité. **Pas partout**, voir plus bas.
- PADC-04 : un nom ou une ligne coupé en gros texte, debout ou couché, fait échouer `aLargeTextCutsNothingNew` ou `aLargeTextCutsNothingNewOnAnotherScreen`. Les noms déjà coupés sur des pads trop bas y sont listés un par un : le test refuse toute coupure hors de cette liste.

## Cause de PADC-03
`FitText` cherche la taille par moitiés, ce qui suppose que tout ce qui est plus petit tient aussi. Un trait d'union casse cette règle : « Acid-303-Loop » tient à 10,5 sp (« Acid-303- / Loop ») mais plus à 9 (« Acid-303-L / oop »). Réparé dans `PadLiveScreen.kt` pour les noms de pads seulement ; `FitText` (hors de ma liste) garde ce défaut pour les autres écrans qui montrent un texte à trait d'union.

## Mesures contre la base
Sonde provisoire, retirée : densités 1,5, 2,625 et 3 ; debout 360 et 411 de large, 600 à 900 dp ; couché 8 largeurs × 336 et 387 ; 15 langues ; 100, 115, 130, 150 et 200 %. Écran par écran :

| | 1,5 | 2,625 | 3 |
|---|---|---|---|
| Noms perdus | 0 | 0 | 0 |
| Mots du coin nouvellement coupés | 0 | 0 | 0 |
| Noms regagnés à 130 / 150 / 200 % | 21 / 35 / 8 | 11 / 10 / 0 | 11 / 10 / 4 |
| Croisements nom et mot, base puis lot (130 % et plus) | 4602 puis 0 | 3208 puis 0 | 3272 puis 0 |

- Ligne des deux prises, couché : entière sur tous les écrans joués.
- 100 et 115 % debout : identiques à la base.

## À savoir
- « Acid-303-Loop » reste coupé, comme dans la base, là où le pad est trop bas : 411 de large à 130 % de 600 à 648 dp utiles (et à 706 aux densités 2,625 et 3), à 150 % jusqu'à 664 et de 706 à 720, à 200 % jusqu'à environ 811, et presque toujours couché. Pour ces écrans : non pris, il faudrait agrandir les pads.
- Prix de PADC-02 : sur un pad de moins de 40 dp, à 130 % et plus, le mot du coin n'est plus dessiné. Ce n'était déjà plus qu'un « … » posé sur le nom ; TalkBack dit toujours le mode. Écrans joués concernés : surtout debout à 200 %. Ailleurs, des mots du coin rapetissent : de 16 dp de hauteur au plus, de plus de 4 dp pour environ un sur deux ou trois de ceux qui rapetissent (1035 sur 2759, 973 sur 2055, 931 sur 2003 selon la densité). Exemple : arabe, 411 × 852 à 200 %, de 36 à 20 dp. Ils restent entiers, jamais plus bas que le plus petit mot entier de la base (10,7 dp).
- Couché à 100 % (allemand) et à 115 % (allemand, français, néerlandais, et à la densité 2,625 italien et polonais), la ligne était déjà entière : elle passe à trois lignes parce que le texte s'y écrit plus grand (32, 48 et 32 écrans selon la densité). La colonne est alors plus longue d'environ 25 dp à faire défiler.
- À 100 et 115 %, nom et mot du coin se croisent encore de 3 dp au plus sur quelques dizaines de pads, comme dans la base : la fiche demandait de ne pas y toucher debout.
- La garde PADC-04 vaut pour les tailles d'écran jouées (deux debout, cinq couchées), les noms et la ligne des deux prises ; pas pour les sous-titres des effets ni le bouton d'enregistrement.
- Coût du calcul de `hyphenStyle` non mesuré : seulement à partir de 130 %, pour les noms à trait d'union, gardé en mémoire tant que le pad ne change pas de taille.
- Reste comme dans la base : à 200 %, sur des pads très bas, le nom passe sur la zone de toucher du réglage du pad.
- Vu sur les captures, déjà là et hors de ce lot : en allemand le mot du coin « Schlag » finit par « … » ; à 200 % en anglais, 360 de large, le bouton d'enregistrement montre « Re / c… » ; couché à 130 % en allemand, ce bouton n'a plus de texte lisible ; les sous-titres « beim A… » et « on the wa… » des effets sont coupés ; couché à 200 % en allemand 752 × 336, « Drücken und halten » se réduit à « Dr » et le bouton d'enregistrement ne se voit pas. Comparés à la base : tous les textes autres que les noms, les mots du coin et la ligne des deux prises sont identiques, à la place près, sur les 12000 écrans joués.

## Rouge puis vert
- Sur le code de la base : 6 tests, 5 échecs, chacun pour son défaut. Le sixième (`lyingDownAScrollShowsTheLineOfBothTakes`) était vert d'emblée : il accompagne PADC-01, il ne le prouve pas.
- Avec la correction : 6 tests, 0 échec.
- Après une première relecture, `noNameTouchesTheWordOfItsPad` refuse aussi un mot du coin absent d'un pad de 40 dp ou plus, un mot de moins de 10,5 dp de haut, et un mot coupé debout dans les langues où il était entier. Prouvé par deux sabotages retirés : mots effacés sous 90 dp de pad, mots mesurés dans le tiers de leur place ; les deux font échouer le test. Aucun code de l'appli changé depuis `cfd494f5`.

## Écrans regardés en entier
Allemand 752 × 336 à 130 et 200 %, français 640 × 336 à 200 %, arabe 752 × 336 à 130 %, 360 × 672 à 130 % et 411 × 853 à 150 %, allemand 411 × 853 à 130 %, anglais 360 × 624 à 200 %. Aucune image de référence n'est commitée.

## Tests
Sur `cfd494f5` : 1003 tests, 0 échec, 274 sautés (tous dans `PadLiveScreenshotTest` et `PadLiveSmallPhoneScreenshotTest`, comme au lot précédent) : les six classes `CaptureMatrix*`, tout `com.pocketstudio.app.padlive`, `Lot6PadKeptBandTest`, `StillPadsEverywhereTest`, `TalkBackNamesTest`, `A11yTargetsFixTest`.
`garde-transverse.sh` : 48 classes, 754 tests, vert.
Après le renforcement du test : `RepPadliveCoucheTest` rejoué, 6 tests, 0 échec.
