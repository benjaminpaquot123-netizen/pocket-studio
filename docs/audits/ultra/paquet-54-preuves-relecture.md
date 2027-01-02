# Relecture neuve des six preuves du paquet 54
relu : 89d1289e0b9d26a3428eb8e8f31c78f1faa23653

Le relecteur n'a pas rejoué les tests : il a lu les sorties. Les lignes « rouge constaté » disent ce que j'ai lu dans les XML déposés, comparé au code des deux commits.

## Ce qui est vérifié
- **Parents** : chacun des six verts a un seul parent, celui écrit dans `rouge.txt`. Les six verts sont dans l'histoire de la tête relue.
- **Appli** : chaque vert change au moins un fichier d'appli (`f0ff96f9` : `RvmPadSamples.kt` ; `5e4309a7` : `PartIntents.kt`, dans `project-model`).
- **Tests** : chaque test nommé existe au parent et au vert, sans `@Ignore` ; son fichier est identique aux deux commits (même empreinte git). Cinq verts ne touchent aucun test. `f0ff96f9` ajoute un test à une autre classe (`C18t87ConseilTest`) et un refus réglable à son faux moteur, éteint par défaut : rien d'affaibli. Pour `5f7a6ca8`, la liste des défauts acceptés du recensement est inchangée.
- **XML** : chaque test nommé échoue dans `TEST-*.xml` et passe, non sauté, dans `vert.xml`. Les messages viennent des assertions des tests, jamais d'une compilation, d'un outil ou d'un délai. Pour les cinq preuves qui gardent leur pile, la ligne tombe juste. Aucun autre test rouge dans ces XML.
- **Code** : les six différences lues expliquent le passage au vert.
- **Dates** : chaque rejeu est postérieur au commit vert, le rouge est joué avant le vert, et tout précède le commit qui range la preuve.
- **Contenu** : ni secret, ni chemin personnel, ni nom de chanson trouvés (recherche par motifs, lecture des messages et des sorties) ; machine « vm ».

## Réserves
1. **Léger, `5f7a6ca8`** : le XML du parent est abrégé. Le message annonce 12 réglages sans aide, la liste n'en montre que 2 et la pile manque. `rouge.txt` dit seulement « réduits au seul test nommé » ; l'abrègement de la liste est écrit dans `p-03-relecture.md`. Le compte et le fondu en cause (`export_fade_Long`) y sont. L'échec tient à un réglage près : 9 acceptés, plus une marge de 2 pour l'ordre des tests, donc 11 permis pour 12 vus.
2. **Léger, `b767b1ca`** : le rouge tombe au deuxième cas (12 temps, mesure à 4). Il montre qu'une boucle de 3 mesures n'a aucune longueur choisie sur la carte. Le vert le répare (`loopLengths`), mais le titre du commit parle des mots de la longueur. Les cas des mots en mesure à 3 temps, plus loin dans le même test, ne sont pas atteints au parent : seul leur vert est montré.
3. **Note, `8e815507`** : le commit change aussi le nom du bouton « Annuler » en hindi, japonais et néerlandais ; le test nommé ne le prouve pas.
4. **Note, `f0ff96f9`** : le rouge tombe au premier des deux cas du test (motif raccourci) ; l'autre n'est montré que vert. Le test ajouté dans `C18t87ConseilTest` (son refusé par le moteur) n'est pas couvert par cette preuve.

## Non mesuré
- Rien n'a été rejoué : ni test, ni compilation, ni juge. Que les XML viennent bien des commits annoncés repose sur `rouge.txt` ; les messages, et les numéros de ligne quand la pile est là, s'accordent avec le code de ces commits.

## Preuves
rouge constaté : 5f7a6ca84a34734c453549eef609d465bf29b8b9 : rejoué sur 6469a434ca71213c27b19b6a5962c9a6798ba5f1 : sur la carte d'export, 12 réglages sans « ? » pour 9 acceptés, dont le fondu de fin `export_fade_Long` (« more than accepted (HELP 12 > 9) ») ; vert quand l'aide de « Fichier final » couvre tous les fondus
rouge constaté : 8e815507f674da1f7e1a1bfb1fc881b6e9ce0d6b : rejoué sur 620bf2f09c38459bc600f2d2d8830e896c7d91f5 : après « Lisser » puis « Vider », la phrase « Toute la courbe est lissée » reste à l'écran (ligne 114) ; vert quand « Vider » efface ce souvenir
rouge constaté : 2a03e0a4fa2c62256d47b834ef6898d8648a1e37 : rejoué sur 89b2889276c3579ff38383a44f5e941d4cdb71dc : la liste des projets est annoncée deux fois hors du fil principal (« 0 songs » et « 2 songs on DefaultDispatcher-worker-1 », ligne 50) ; vert quand l'annonce passe toujours par le fil principal
rouge constaté : b767b1ca1fc27f0d878ea4fb07fd7bfd04388a8d : rejoué sur 4e1926d9f0d0bb7488113edb5b46105df772d0ec : une boucle de 12 temps n'a aucune longueur choisie sur la carte de Session (« expected:<[[3 mes.]]> but was:<[]> », ligne 61) ; vert quand la carte propose la longueur de la boucle et compte en mesures du projet
rouge constaté : 5e4309a7cff390caecd5affb984bbbab5e6c40b6 : rejoué sur 669b9c58554139a769f93470f08f974f364d326d : la première partie, rendue indépendante puis déplacée en second, ne reconnaît plus son roulement (« its fill is no longer known », ligne 83) ; vert quand la règle suit l'ordre des scènes et non la place dans le morceau
rouge constaté : f0ff96f95f6623f40368f5eff763ecb1fe8f5bd4 : rejoué sur 965266f7b269121cb3ffa005b7d510898b9a61ad : un pad vidé en 3 temps rejoue un coup au retour en 4 temps (« expected:<[]> but was:<[13]> », ligne 154) ; vert quand vider le pad efface aussi les coups mis de côté par le changement de mesure

## Septième preuve
relu : a6322802d50c68254da7e063165da6483217bcad

Même méthode : les sorties déposées et le code des deux commits sont lus, rien n'est rejoué.

- **Commit** : un seul parent, celui de `rouge.txt` ; un seul fichier changé, `SynthScreen.kt` (appli) ; il est dans l'histoire de la tête relue.
- **Test** : `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText` existe au parent et au vert, sans `@Ignore`, fichier identique (même empreinte git).
- **XML** : au parent, 5 tests joués, lui seul échoue, sur son assertion de la ligne 53 ; dans `vert.xml`, les 5 passent, aucun sauté. Rouge à 16:56:42Z, vert à 16:57:42Z le 2026-12-30, après le commit vert (2026-12-23) et avant le rangement (17:08Z).
- **Code** : au parent, seules les grandes lettres du téléphone remontent les touches ; le vert compte aussi la taille de l'interface de l'appli. Cela explique le passage au vert.
- **Contenu** : ni secret, ni chemin personnel, ni nom de chanson trouvés.

Réserves :
1. **Léger** : le rouge tombe avant la première note, sur la place de la touche. Il prouve « touches sous les onglets à 130 % » (défaut décrit dans `c18t-10-rapport.md` et `c18t-92-rapport.md`), pas un déplacement des touches, dont parle le titre du commit. Que rien ne bouge à 130 % n'est montré que vert.
2. **Note** : le commit fait aussi compter ensemble les lettres du téléphone et la taille de l'appli, et ignore une taille sous 100 % ; ce test ne joue que 130 % avec les lettres normales du téléphone.

rouge constaté : 19cd164954a598eeed6567780b5bd23e25537b37 : rejoué sur 2d7a7ad01ce6b6638be2c2e6a0d4d4651a754d46 : à 130 % (taille de l'appli), la première touche du clavier n'a pas 48 dp visibles au-dessus des onglets (« key_60 is on screen, above the tabs », ligne 53) ; vert quand la taille de l'interface compte comme les grandes lettres du téléphone

Verdict : 0 bloquant, 0 grave
