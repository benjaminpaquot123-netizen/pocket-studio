# Relecture neuve des trois preuves et des cinq branches closes du paquet 55
relu : d4402de4ed8b2d82b890974eae99f45aff262f8b

Le relecteur n'a rien rejoué : ni test, ni compilation. Il a lu les sorties. Les lignes « rouge constaté » disent ce que j'ai lu dans les XML déposés, comparé au code des deux commits.

## Ce qui est vérifié
- **Parents** : chacun des trois verts a un seul parent, celui écrit dans `rouge.txt`. Les trois verts sont dans l'histoire de la tête relue.
- **Appli** : chaque vert ne change que du code d'appli (`AppRoot.kt`, `AppRootTopBar.kt` et `TopBar.kt` ; `TopBar.kt` ; `PianoRoll.kt`). Aucun test touché.
- **Tests** : chaque test nommé existe au parent et au vert, sans `@Ignore` ; son fichier est identique aux deux commits (même empreinte git).
- **XML** : chaque test nommé échoue dans `TEST-*.xml` et passe, non sauté, dans `vert.xml`. Les trois messages sont des assertions du test, et la ligne de la pile tombe juste (263, 104, 200) ; ce n'est ni une compilation, ni un outil, ni un délai.
- **Sorties brutes** : les six XML déposés sont identiques, octet pour octet, à ceux des rejeux. Les journaux montrent des constructions allées jusqu'aux tests, rouges au parent et réussies au vert.
- **Code** : les trois différences lues s'accordent avec le passage au vert. `01d2cf79` dessine la ligne d'avancement au-dessus de la Découpe ; `24e06fd7` remplace l'icône sans forme par « Share », que la table connaît ; `e723c11c` ne lit plus la place du doigt au moment où il se lève.
- **Dates** : chaque rejeu est postérieur au commit vert, le rouge est joué avant le vert, et tout précède le commit qui range la preuve.
- **Contenu** : ni secret, ni chemin personnel, ni nom de chanson trouvés dans les trois dossiers (recherche par motifs, lecture des messages) ; machine « vm ».
- **Juge** : la fonction `red_seen`, appelée seule en lecture, rend le bon test pour les trois verts.

## Réserves sur les preuves
1. **Mineur, `01d2cf79`** : la preuve ne couvre que la Découpe. Le même commit vise aussi le Live, la ligne du temps, les pads en plein écran et Pad Live. Pour le Live, le rouge et le vert de `T1811BarsTest` sont dans les sorties brutes, mais pas dans le dossier rangé. Je n'ai pas cherché de test pour les autres écrans.
2. **Mineur, `24e06fd7`** : le test lit les sources, pas l'écran. Il prouve que l'icône a une forme connue du banc, pas qu'elle est la plus parlante : « Partager » dit maintenant « fichiers en cours ».
3. **Mineur, `e723c11c`** : deux tests sont rouges au parent. `rouge.txt` donne le nombre, pas le nom du second (`theStrengthIsSetInTwoGesturesWithoutScrolling`) ; il est rouge pour la même raison visible, le réglage de la force absent, et vert ensuite.
4. **Mineur, `e723c11c`** : le XML dit que le menu manque, pas pourquoi. Que la vue ait bougé sous le doigt vient du titre du commit et du code, je ne l'ai pas mesuré. Le commit corrige aussi le déplacement d'un groupe de notes ; ce test ne le joue pas.

## Commit 748f2c8256284c78fd74ccc865610b80beddfe08 (cinq branches closes)
- **Changement** : un seul fichier, cinq lignes ajoutées, rien d'autre touché.
- **Format** : « branche, date, raison », comme les lignes d'avant et comme le lit `lots-ouverts.sh` (premier mot = nom exact de la branche). Les cinq branches existent sur origin sous ces noms.
- **Livrées** : `EN-COURS.md` note la livraison de v37 (5269967f), v37.4 (a17d2a76), v37.5 (175f9ae4) et v37.7 (f182b1e1) à la tête actuelle de leur branche. Pour v37.6, la livraison est notée sur fffd5adc ; la tête a un commit de plus, une ligne de texte dans `INSTABLES.md`.
- **Contenu** : ce qui reste hors de l'histoire n'est que numéros de version, changelogs, commentaires et épingles de test. C'est dépassé : la tête relue porte déjà le `versionCode` 44 et la mention v37.7, et la ligne d'`INSTABLES.md` y est. Aucun code d'appli ne se perd.
- **Décision** : elle existe dans `docs/DECISIONS.md` au commit c401ae05ef, sur la branche d'intégration `ccr-80af1a1b-mn0wec`, et nomme les cinq mêmes branches.

Réserve :
5. **Mineur** : c401ae05ef n'est pas dans l'histoire de la tête relue ; la décision n'y sera lisible qu'après la fusion avec l'intégration.

## Non mesuré
- Que les XML viennent bien des commits annoncés repose sur `rouge.txt` : les journaux n'écrivent pas le sha. Les messages et les numéros de ligne s'accordent avec le code de ces commits.
- `lots-ouverts.sh` et le juge entier n'ont pas été lancés ; le format est vérifié par lecture.
- Les APK livrées n'ont pas été ouvertes : « livrée » vient des notes du chantier.

## Preuves
rouge constaté : 01d2cf79f0aa5f73ef717e8e170c9607cd2793fa : rejoué sur 62e97afad5405891a7081c7b19fd54dff2af0746 : pendant la création des fichiers, la Découpe ouverte ne montre aucun signe d'avancement (« a sign over the cut », ligne 263) ; vert quand la ligne d'avancement se dessine aussi au-dessus de la Découpe
rouge constaté : 24e06fd70378a8fe1399381683c749fb24085c67 : rejoué sur 6c8e84d3d1e58ca6c68cff2402a14f83f500ba35 : l'icône des fichiers en cours est inconnue de la table du banc (« icons with no shape in IconShapes: [Downloading] », ligne 104) ; vert quand la barre du haut emploie l'icône « Share », que la table décrit
rouge constaté : e723c11c5b508feec155a2d77cde692d6433addd : rejoué sur fdb1e4caa266d3fb76cd14ab992e9842fb4ce0d9 : après un appui long sur une note, le réglage de sa force manque à l'écran (« The component with TestTag = 'roll_note_force' is not displayed! », ligne 200) ; vert quand la place du doigt se lit tant qu'il est posé, et plus quand il se lève

Verdict : 0 bloquant, 0 grave
