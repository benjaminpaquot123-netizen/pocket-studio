# CODE-REMIX-1215 : coder la suite de l'audit remix (1c26e1fc)

Branche : `eq/tour-9-remix-code` (base `origin/ccr-80af1a1b-mn0wec` + atelier-rangement 8eb16205 + remix-1214 9f891bc9 + remix-retouches 218da31c).

## Reprise (à jour à chaque push)
- Fait : branche et trois fusions (8e870f2c) ; 3b branchement A2 : rouge becef476 + c338951c, vert 66981f8e (étagère du téléphone passée au `CutModel` par `StemBoardActions.cutShelf()`, titre = nom de la chanson, rien rangé avant le premier geste, tout envoi range, « Un bout » envoyé laisse place à un autre, chauffe sur Dispatchers.IO, les étiquettes de l'atelier ne font plus d'étape « Annuler »). Test ancien remplacé : `ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst` (ouvrir ne range plus rien).
- Fait : A8, rouge b9a424d6, vert (ce commit) : « Découper ce que je veux » sur une chanson qui n'est pas celle du projet ouvre son écran de coupe à part (`RhythmViewModel.cutApart`, crêtes lues une fois, au calme) ; la chanson du projet, ses coupes et son « Annuler » ne bougent plus ; les bouts vont dans l'atelier. Test : `CutFromLibraryLeavesSongTest` (3). Comportement remplacé : l'import muet `useSong(asSource = true)` et son message « … est dans ton morceau, muette, pour la découper » (aucun test ne le gardait ; `RemixKeepsTheSongTest` teste `useSong` lui-même, inchangé).
- En cours : 3b suite (A9).
- Reste : 3b (A9, rouvrir le modèle au retour de l'atelier), lot 2 (P6, P7, P8), lot 4 (W1 à W12), lot 5 (X1 à X8), puis garde transverse, pré-vol, relecture neuve, captures.

## Carnet du grincheux
- 3b, première trouvaille : le rapport du rangement envoyait brancher l'étagère dans `StemBoardRouter`. Le routeur ne construit aucun `CutModel` ; c'est `CutScreen.kt:114-125` (`rememberCutModel`) qui le fait, dans un `remember`, sans étagère ni titre. On a donc une étagère neuve, solide, testée… et aucun fil qui y mène. Une armoire livrée sans porte.
- 3b, A2 : à chaque envoi, l'appli collait une étiquette (identité, nom, couleur) sur le bout, puis comptait l'étiquette comme un coup de ciseaux : une étape « Annuler » qui n'annule rien de visible. Le bouton « Annuler » qui annule une étiquette, c'est la bureaucratie faite logiciel. Réglé : `userCutSetting` ne regarde plus que les bornes et la boucle.
- 3b, A2 : ouvrir l'écran de coupe rangeait déjà des bouts dans l'atelier, avant le moindre geste. Un atelier qui se remplit tout seul pendant qu'on regarde : on appelle ça un grenier.
- 3b, A8 : « Découper ce que je veux » sur une chanson de la bibliothèque la faisait entrer, muette, dans le morceau, en guise de magasin. Venir couper une tranche de jambon et repartir avec le cochon dans le salon. Réglé : la chanson s'ouvre à part, le morceau ne voit rien passer.
