# Relecture neuve du lot REP-PREUVES-53
Relu : 61827a707cc4c1f659b3b224c750b43748f64cdc

Le relecteur n'a rien rejoué : les rejeux sont ceux de l'équipe. Les lignes « rouge constaté » disent ce que j'ai lu dans les XML déposés, comparé au code des deux commits.

## Ce qui est vérifié
- **Parents** : les neuf verts ont un seul parent, celui de `rouge.txt`.
- **Tests** : chacun existe au parent et au vert, sans `@Ignore`, avec le même corps. Le fichier de test entier est identique pour sept verts ; `37b4ede8` y ajoute un autre test, `e5ad9779` en change un autre (`theKeysAreNamedInTheirKey`).
- **XML** : le test nommé échoue dans le rouge et passe dans `vert.xml`. Message et ligne de pile tombent sur la bonne assertion ; aucun échec ne vient du banc ni de la compilation.
- **Code** : les neuf différences lues expliquent le passage au vert.
- **Règle du juge** : la fonction `red_seen`, appelée seule sur les neuf dossiers, rend les neuf tests nommés.
- **Fichiers** : 30 fichiers ajoutés, tous permis par la fiche ; rien de modifié ni retiré.
- **Contenu des XML** : ni secret, ni courriel, ni adresse web, ni chemin personnel, ni nom de chanson trouvés (recherche par motifs et lecture des messages d'échec) ; machine « vm ».

## Constats
1. **Léger, MISC-12 (`e5ad9779`)** : le rapport dit « l'octave », mais sur le parent les contrôles de l'octave du clavier flottant passent (`wholeOctave`). Le rouge vient de l'assertion suivante : le titre « Clavier » cassé sur trois lignes. C'est bien ce que le vert répare (son commentaire MISC-12 le dit). L'octave repoussée hors de la carte est montrée par un autre test du même XML, `theOctaveIsWholeOnTheCard`, rouge puis vert.
2. **Léger, SONS-39 (`2cfe6b97`)** : « Failed to inject touch input » ressemble à un ennui de banc. La suite du message l'écarte : le choix « 16 mesures » (`loop_bars_16`) n'existe pas sur le parent ; le vert crée ce menu. Le rapport aurait dû citer cette suite.
3. **Léger, candidats écartés** : les rejeux verts sur le parent de `ba2eb1cff3` et `3769a7b794` n'ont aucune trace déposée ; je ne peux pas les confirmer. Aucune preuve du lot n'en dépend.
4. **Note, portée** : une preuve ne vaut que pour le test nommé. Plusieurs verts annoncent d'autres défauts, que ce lot ne prouve pas un par un ; le rapport le dit.
5. **Note, `db283041`** : `theWholeSongMakesTheBrickAPassageHadLost` y devient rouge, comme le rapport le dit. Ce test n'existe plus dans la tête relue ; `theWholeSongStaysInABrickThatLostItsName` le remplace.

## Non mesuré
Les chiffres du juge (1194, 1214, 1202, 1188), les « quatorze lignes » et le piège des chemins relatifs n'ont pas été rejoués : le contrôle du chantier en fait foi. Le compte se tient (9 verts + 5 rouges = 14 = 1202 - 1188), et ces quatorze lignes figurent bien parmi les écarts du self-test déposé le 2026-12-25 (`portail/2026-12-25-t18-01`).

## Preuves
rouge constaté : e69fc7bf21282d50b8264bdea484dbaa3f8c95f0 : rejoué sur bad52d10e21c7cd69bc19fc9971a13c199b061ac : au premier point, la grille monte de 504 à 462 dp sous le doigt (ligne 84) ; verte une fois la phrase d'aide passée sous la grille
rouge constaté : c45c254f56f1dcd9c848e0d4a7462429cc5b5617 : rejoué sur e69fc7bf21282d50b8264bdea484dbaa3f8c95f0 : le ▶ finit à 634,5 dp, sous le bord de page à 624, et rien ne dit que la page continue (ligne 87) ; vert avec l'indice de défilement
rouge constaté : 06e2d6a9743475501bac7289a58d7201c558011c : rejoué sur c45c254f56f1dcd9c848e0d4a7462429cc5b5617 : le panneau ouvert par « Voir ses sons » s'intitule « Effets du pad » (ligne 61) ; vert avec la liste des sons sous le bon titre
rouge constaté : 53af8d8d05d79ba36c4701954c55a0294b82bd51 : rejoué sur d84fdcb9605035d1172eb3bb3844ec635b90005f : WAV choisi, « Avancé » fermé dit FLAC (ligne 46) ; vert quand le résumé dit le format choisi
rouge constaté : 37b4ede8e38648995fd9bc0cae8789c8cfccf854 : rejoué sur 9b863d3e632033698b0f60c7cb99c6cb39eee56d : une note trop courte sur une longue pointillée, et plus aucune ligne « Encore 1 note » (ligne 86) ; vert quand la longueur compte
rouge constaté : 2cfe6b972f67e73a8f4ef9557d1d171a10cee058 : rejoué sur 5f518bbd7ffc2410c9196d4915e32dc883a2f5df : toucher le nombre de mesures n'ouvre aucun choix, « loop_bars_16 » est introuvable (ligne 138) ; vert avec le menu des longueurs
rouge constaté : e5ad97798d8cfe41705f6bf619c65bf316c77268 : rejoué sur 393302e22e65b5f6a62809199606bf73b0ec44af : à 200 %, le titre « Clavier » du clavier flottant se casse sur 3 lignes à côté de l'octave (ligne 180) ; vert quand titre et octave peuvent prendre chacun leur ligne
rouge constaté : d04c7857a0303c777d0081337d314258e4cc9e57 : rejoué sur e5ad97798d8cfe41705f6bf619c65bf316c77268 : en chinois, la sous-basse s'affiche « Sub 贝斯 », avec des lettres latines (ligne 19) ; vert avec les noms chinois et hindi traduits
rouge constaté : db2830417ec4bbd179b861142ec3b233ed42a8df : rejoué sur fb1d7ea5d47fd697e73bdeb15a6e2bb41732795e : batterie vidée, la case du passage Remix dit « vide » au lieu de « prêt » (ligne 320) ; verte quand un passage garde sa brique

Verdict : 0 bloquant, 0 grave
