# Relecture neuve du lot REP-TUTO-4

Relecteur : sous-agent neuf, lecture seule

relu : 9d80d8c80fd14f9c2a8e06d46f9710ed92b6696a

Première passe sur 0c9311ce3, puis suite sur tout le diff 0c9311ce3..9d80d8c80.

## Vérifié

Tout ce qui suit est vérifié par lecture et par recherche. Je n'ai lancé aucun test ni gradle.

### Suite, depuis 0c9311ce3

- **Tête** : c'est bien le commit demandé, arbre sans fichier modifié.
- **Code du lot inchangé** : aucune différence dans les dossiers `tuto`, `guide` et `ui` de l'appli, dans les trois tests RepTuto4, ni dans `project-model` (les 14 traductions comprises).
- **Ce que les fusions apportent au code** : un seul fichier de l'appli, `RhythmScreen.kt`, et deux tests, `RepTuto3GridTest` et `TutoJourneyTest`. Le reste est du texte.
- **`RhythmScreen.kt`** : seuls changent la couleur et le fond des numéros de case et de temps. Le numéro de case ne s'affiche que pendant un tuto ; celui du temps ne change que sur une case pointillée. Rien ne touche la bande du haut, « Je le fais » ou le panneau Guide.
- **`TutoJourneyTest.kt`** : le robot attend `TWICE_MS` + 100 ms (600 ms) avant « C'est fait » et contrôle que l'étape ne s'est pas cochée seule. Le test n'est pas affaibli, et la garde de 500 ms de l'appli reste en place.
- **Rapport, code testé** : a3214a542 est bien dans 83a8d9b0e. Depuis 83a8d9b0e, hors documents, seule une ligne de `RepTuto3GridTest` a changé : « un test changé, aucun code de l'appli » est exact. Aucun fichier de `project-model` n'a changé entre c2de03f89 et 83a8d9b0e : exact.
- **Rapport, formules corrigées** : la phrase sur le panneau Guide n'est plus trop large. La gêne, les principaux détails et la limite de la preuve de T12-64 y sont repris fidèlement.
- **Rapport, parcours du tuto** : la cause donnée (garde du double toucher) et la correction bb3272e3 concordent avec le code et avec le rapport de REP-TUTO-3.
- **Secrets et audio** : rien trouvé dans le nouveau diff.

### Première passe, toujours valable

- **Fichiers touchés** : les 7 commits nommés du lot ne touchent que des fichiers permis.
- **Garde contre le double toucher** : 8627cade7 est antérieur au lot.
- **TUTOB-48** : code et test réellement retirés, sans trace dans le diff final du lot.
- **« départ »** : la position est recalculée quand le projet, la lecture, la session ou le point de départ changent. Je n'ai pas trouvé de cas où le mot resterait affiché à tort. À l'arrêt, changer de partie déplace déjà le départ vers elle si elle est dans le morceau (`RhythmViewModel.kt:3681`).
- **Traductions** : une clé et un seul `%s` dans chacun des 14 fichiers, guillemets et mot pour « partie » conformes aux phrases voisines. « départ » existe dans les 14 langues.
- **Test du tempo** : `theTempoIsBackAfterItsDemonstration` prouve ce qu'il annonce.

## Pas vérifié

- Les chiffres et résultats du rapport, non rejoués : 820 tests, garde transverse, robot à 0 bloqué, parcours verts sur 6a67f8b8a, `RepTuto3GridTest` et `RepTuto4*` verts après la dernière fusion, rouges puis verts de chaque défaut.
- Les « 25 parcours » dits rouges sur 0c9311ce3.
- Les deux rouges de `Tour9L5bTutoWordsTest`, leur cause, et les clés orphelines.
- Le contraste des numéros de case, mesuré par REP-TUTO-3.
- Les captures et le rendu sur un vrai téléphone, dont la lisibilité de « départ » à sa plus petite taille (7 sp).
- La qualité des traductions pour un lecteur natif.
- Les constats ci-dessous viennent de la lecture ; aucun n'a été reproduit.

## Constats

### Gêne

1. **`app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt:812`** : `elsewhere()` compare le nom de la partie mot pour mot, alors que `TutoChecks.labelIs` (`TutoChecks.kt:784-788`), utilisé par `inItsPart`, accepte aussi le nom traduit. Si la partie porte son nom traduit, « Je le fais » peut rester muet alors que le geste se fait dans une autre partie. Piste : utiliser `labelIs` ici aussi. Déclaré au rapport, non corrigé.

### Détail

2. **`TutoController.kt:800-801` et `1304`** : si l'on retouche « Je le fais » juste après être passé dans la bonne partie, avant le passage de `check()`, l'ancienne phrase peut rester affichée jusqu'au changement d'étape ou à une autre phrase. Déclaré.
3. **`TutoController.kt:1303` et `TutoPanel.kt:1252`** : si l'étape se coche pendant qu'une autre partie est affichée, le « Bravo » peut porter « Ce geste se fait dans la partie… » au lieu de son texte normal. Déclaré.
4. **`TutoController.kt:785-802`** : la phrase est gardée déjà traduite ; si l'on change de langue pendant qu'elle est affichée, elle reste dans l'ancienne, comme d'autres phrases existantes.
5. **`app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt:89-96`** : `start` est hors de l'égalité de `PlayPosition`. Les tests qui comparent des positions ne voient pas « départ », et un futur `derivedStateOf` pourrait figer le mot. Aucun effet trouvé aujourd'hui.
6. **`PlayStrip.kt:129` (TUTOB-35)** : le nom de l'autre partie s'affiche toujours, seulement précisé par « départ ». La phrase d'acceptation est tenue dans l'esprit, pas à la lettre, et le rapport ne le dit pas. Pour T17-30, la seconde solution permise est tenue.
7. **`UnderTopBar.kt:95` (page Live)** : à l'arrêt, « départ » peut nommer une partie que le ▶ de cette page ne jouera pas. Le nom décalé existait avant le lot. Déclaré.
8. **`RepTuto4TutoTest`, `chapterFiveBringsItsOwnScreenInChinese`** : le test contrôle la destination demandée, pas l'écran affiché. Le tableau du rapport dit toujours « déjà fait », mais la limite est maintenant écrite plus bas.
9. **`RepTuto4TutoTest`, `doItSaysThePartItWorksIn…`** : seul le filtre du chapitre techno est couvert. Ni la branche `heldElsewhere`, ni un nom de partie traduit (constat 1), ni le texte à l'écran ne sont testés.
10. **`RepTuto4GuidePanelTest`** : « Morceau : %s » n'est pas exercé, et pour le plan seule la dernière ligne est comparée au bas du panneau.
11. **`TutoPanel.kt:1682`** : panneau replié, la phrase est limitée à 2 lignes. Le rapport la dit entière en français et en arabe, sans rien dire de l'allemand replié ; il ne signale la coupure à 130 % que panneau déplié.
12. **Rapport, parcours (nouveau)** : l'en-tête annonce « code testé 83a8d9b0e », mais les parcours du tuto ont été joués sur 6a67f8b8a, avant le changement de `RhythmScreen.kt`. Le rapport donne bien ce sha, sans signaler l'écart. Le changement ne touche que des couleurs et des fonds : risque faible, à couvrir par la CI du paquet.
13. **Rapport, captures (nouveau)** : elles datent de e880bdb5, avant les derniers commits du lot et avant les nouveaux numéros de case. Le sha est donné, l'écart n'est pas signalé.

Le constat 11 de la première passe (« plus de texte rogné dans le panneau Guide ») est levé : la phrase du rapport est corrigée.

Verdict : 0 bloquant, 0 grave
