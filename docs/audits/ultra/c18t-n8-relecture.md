# C18T-N8 : relecture neuve

relu : 6db9bfa78ab01c0f4fe77f12d1265f706f179ca0

Ce commit est le lot (relu à df8188b66) plus deux fusions, relues à part : voir « Les deux fusions ».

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

## Les deux fusions

7abfaf825 (tête de C18T-74, fad99140e) et 6db9bfa78 (tête de C18T-N2, 9b5d195f2), relues par un second relecteur neuf, en lecture seule, sans test lancé. Aucun code, aucune traduction ni aucun test perdu ; aucune clé en double ; la longueur annoncée à l'import suit ce que l'appli construit.

Conflits : `PadLiveScreen.kt` (ordre de deux déclarations, notre côté), `PadSamples.kt` (côté 74, 60 lettres), `SongImportSheet.kt` (les deux côtés ; tempo trop loin et briques à la fois : la longueur est comptée sur les briques faites, avec un test neuf). `C18tN8PadNamesTest` suit la limite de 60 lettres.

13. gêne, née de la fusion (`SongImportSheet.kt`, commentaire au-dessus d'`importNotes`) : il dit que les briques gardent la chanson entière ; c'est faux quand le tempo est trop loin. Commentaire seul, laissé.
14. mineur, déjà dans N2 (`AppRoot.kt:6012`) : `padMutes` n'est pas passé à `SimpleMixUi` ; un pad coupé n'est pas dit « coupée » dans le Mix simple. AIL-51 reste à brancher : ligne dans `c18t-n2-rapport.md:16-20`.
15. mineur, déjà dans les parents, lu mais non exécuté (`RhythmViewModel.useSong`) : tempo trop loin, l'avis peut dire « aussi long que la chanson » après l'annonce d'une coupe. Déjà noté dans `c18t-n4-rapport.md:55`.

Tests ciblés : premier passage, 334 tests dont 137 sautés (captures de `PadLiveScreenshotTest`), 5 rouges. Trois venaient de tests à ajuster (limite de 60 lettres, arrondi du test neuf) et sont verts au second passage : 282 tests, 0 rouge, 0 sauté. Restent les 2 rouges de `CountWordsTest`, hérités : les phrases citées sont déjà dans les têtes d'origine. Self-test du banc, garde transverse et `:project-model:test` non rejoués après les fusions.

Verdict : 0 bloquant, 0 grave
