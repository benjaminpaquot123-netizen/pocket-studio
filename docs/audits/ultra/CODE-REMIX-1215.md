# CODE-REMIX-1215 : coder la suite de l'audit remix (1c26e1fc)

Branche : `eq/tour-9-remix-code` (base `origin/ccr-80af1a1b-mn0wec` + atelier-rangement 8eb16205 + remix-1214 9f891bc9 + remix-retouches 218da31c).

## Reprise (à jour à chaque push)
- Fait : branche et trois fusions (8e870f2c) ; 3b branchement A2 : rouge becef476 + c338951c, vert 66981f8e (étagère du téléphone passée au `CutModel` par `StemBoardActions.cutShelf()`, titre = nom de la chanson, rien rangé avant le premier geste, tout envoi range, « Un bout » envoyé laisse place à un autre, chauffe sur Dispatchers.IO, les étiquettes de l'atelier ne font plus d'étape « Annuler »). Test ancien remplacé : `ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst` (ouvrir ne range plus rien).
- En cours : 3b suite (A8, A9).
- Reste : 3b (A8, A9, rouvrir le modèle au retour de l'atelier), lot 2 (P6, P7, P8), lot 4 (W1 à W12), lot 5 (X1 à X8), puis garde transverse, pré-vol, relecture neuve, captures.

## Carnet du grincheux
- 3b, première trouvaille : le rapport du rangement envoyait brancher l'étagère dans `StemBoardRouter`. Le routeur ne construit aucun `CutModel` ; c'est `CutScreen.kt:114-125` (`rememberCutModel`) qui le fait, dans un `remember`, sans étagère ni titre. On a donc une étagère neuve, solide, testée… et aucun fil qui y mène. Une armoire livrée sans porte.
- 3b, A2 : à chaque envoi, l'appli collait une étiquette (identité, nom, couleur) sur le bout, puis comptait l'étiquette comme un coup de ciseaux : une étape « Annuler » qui n'annule rien de visible. Le bouton « Annuler » qui annule une étiquette, c'est la bureaucratie faite logiciel. Réglé : `userCutSetting` ne regarde plus que les bornes et la boucle.
- 3b, A2 : ouvrir l'écran de coupe rangeait déjà des bouts dans l'atelier, avant le moindre geste. Un atelier qui se remplit tout seul pendant qu'on regarde : on appelle ça un grenier.
