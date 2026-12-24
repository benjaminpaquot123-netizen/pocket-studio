# C18T-N4 : relecture neuve

relu : c7922793faae20756051710e2cb8608f319db4bf

Deux relecteurs neufs, en lecture seule, sans test lancé. Le premier (code 392fc904e) a trouvé 1 grave : la longueur annoncée à l'import, au tempo trop loin, dans un projet sans structure ; réparé (rouge e7f3a7f4d, vert 29ffcff4b). Le second, un autre, a relu tout le lot (2bc32af4e..29ffcff4b) et les brouillons du rapport et des décisions : ses constats suivent. Depuis 29ffcff4b, aucun code changé : seulement le rapport et les décisions, corrigés d'après lui.

## Constats

1. gêne (existait avant ; cause dans `SongSections.kt`, hors lot) : projet à 3 temps sans structure, « Faire des briques » : la longueur annoncée ne compte pas les briques plus courtes. Dans le rapport.
2. gêne : chanson trop rapide, projet sans structure : rien de faux n'est dit, mais la partie plus longue que la chanson est tue. Dans le rapport.
3. détail (existait avant) : chanson de plus de 256 mesures avec briques, tempo proche : une fin coupée est annoncée alors que les briques la contiennent.
4. détail (existait avant) : passage qui déborde la fin de la chanson : la longueur annoncée est celle du reste, la partie créée est plus longue.
5. détail : `LivePads.kt:56` coupe encore à 40 sans `takeWhole`. Dans le rapport.
6. détail : numéros de lignes faux dans le « reste de 74 » du rapport. Corrigé.
7. détail : décision inexacte sur les espaces des boutons, qui suivent la taille de l'interface. Corrigé.
8. gêne, hors lot : `remixOverrunSteps` ne voit pas la coupure d'une chanson trop lente. Dans le rapport.
9. gêne, hors lot : avis d'`AppRoot.kt` et de `useSong` faux au-delà du double ; `sampleFiles` ne voit pas un son nommé seulement par une version. Dans le rapport.

Vérifié sans rien trouver : borne 0,5 à 2 partout la même ; import en 4 temps, passage, voix seule ; rangée des boutons et ses appelants, droite à gauche compris ; `withoutSounds` ; `autoFocus` ; guillemets ; `takeWhole` ; les 14 traductions.

Verdict : 0 bloquant, 0 grave
