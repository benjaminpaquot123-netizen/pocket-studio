# C18T-N8 : relecture neuve

relu : df8188b661fee6b90b8ab2a450cfae95b5dffbee

Un relecteur neuf, en lecture seule, sans test lancé, en deux temps : tout le lot à 9166f0844, puis la retouche 9166f0844..df8188b66 (code final ; depuis, seuls des textes ont changé). Son point 1 du premier temps, l'ancienne référence entendue pendant la lecture de la suivante, a été réparé (rouge 9e0ecf779, vert df8188b66).

## Constats

1. mineur, existait avant, reste ouvert (`MasterPro.kt:312`) : entre deux projets, si le nouveau ouvre son panneau avant que l'ancien soit fermé, le moteur garde la référence de l'ancien pendant la lecture de la nouvelle. Que cet ordre arrive vraiment dans l'appli est une supposition. Le relecteur conseille de vider dans tous les cas (`installedBy != null`) et de nettoyer les anciens tests qui laissent une référence.
2. mineur, existait avant (`ProjectCatalog.kt`, hors lot) : un projet dupliqué nomme le fichier de référence de l'original et peut le perdre. Dans le rapport.
3. mineur, existait avant, supposition (`ProjectCatalog.kt`, hors lot) : l'import d'un .zip garde le nom de la référence sans le fichier. Dans le rapport.
4. mineur, existait avant (`AppRoot.kt`, hors lot) : l'apprentissage MIDI propose « Déclin » et « Couleur » quel que soit le modèle. Dans le rapport.
5. mineur, existait avant, supposition : référence d'un projet à la corbeille dont l'identifiant serait repris. Dans le rapport.
6. gêne : pendant la lecture d'une référence, l'écoute « Référence » se tait sans le dire ; avec « Au même volume », le niveau peut bouger un instant ; la coupe est nette, sans fondu.
7. gêne : le test `theOneBeforeIsNotHeardWhileTheNextIsRead` prouve que le moteur est vidé avant la pose de la suivante, pas avant sa lecture.
8. gêne : « Gauche / droite » et « Envoi réverbe » peuvent doubler un gros bouton que l'on a déjà réglé dessus.
9. gêne : la liste des modèles sans « Déclin » ni « Couleur » existe en double ; un test tient les deux ensemble.
10. gêne : le message de fichier illisible ne dit pas qu'il s'agit de la référence.
11. gêne : `takeWhole` rend un nom vide si le premier emoji dépasse la limite à lui seul.
12. gêne, existait avant : d'autres noms sont coupés sans `takeWhole`, hors des fichiers du lot. Liste dans le rapport.

Non joué : la fermeture réelle de l'écran (`onCleared`) avec une sauvegarde qui échoue.

## Self-test du banc

`scripts/bench/selftest.sh` sur 91cfa0cd8 (même code que df8188b66) : vert, 401 verts, 0 rouge, 168 sautés.

Verdict : 0 bloquant, 0 grave
