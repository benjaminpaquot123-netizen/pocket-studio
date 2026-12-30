# Relecture neuve des neuf preuves du paquet 53
Relu : ed6d21b6ebcc5a9d0e0ae7f10c68a9de5095e80f

Le relecteur n'a rien rejoué. Les lignes « rouge constaté » disent ce que j'ai lu dans les XML déposés, comparé au code des deux commits.

## Ce qui est vérifié
- **Parents** : chacun des neuf verts a un seul parent, celui écrit dans `rouge.txt`.
- **Tests** : chaque test nommé existe au parent et au vert, sans `@Ignore`, avec le même corps. Le fichier de test entier est identique pour huit verts ; `6d49b6c7` change d'autres tests du même fichier et en ajoute un, sans toucher au test nommé.
- **XML** : chaque test nommé échoue dans `TEST-*.xml` et passe dans `vert.xml`. Message et ligne de pile tombent sur une assertion du test ; aucun de ces échecs n'est une panne de banc, de compilation ou de délai.
- **Code** : les neuf différences lues expliquent le passage au vert.
- **Contenu des XML** : ni secret, ni courriel, ni adresse web, ni chemin personnel, ni nom de vendeur trouvés (recherche par motifs, lecture des messages d'échec et d'un tri des sorties) ; machine « vm », noms de projet d'essai seulement.

## Constats
1. **Léger, `1bb74ab6`** : le rouge tombe à la ligne 243, avant le changement d'onglet. Il montre un zoom tout frais annulé, pas « la grille se recadre seule au retour » (ligne 246), que dit le nom du test. C'est bien un défaut que le vert répare : au parent, le second cadrage ne regarde que la hauteur des lignes, pas le zoom en largeur ; le vert ajoute cette comparaison (`putStep`). L'autre moitié du vert (la page laissée en place) n'est pas prouvée par ce test.
2. **Léger, `3e109208`, `6d49b6c7`, `76e4201a`** : leur `vert.xml` garde d'autres tests rouges de la même classe (1, 2 et 8). Tous étaient déjà rouges au parent et concernent d'autres points du lot ; le test nommé, lui, passe. `rouge.txt` ne le dit pas.
3. **Note, portée** : une preuve ne vaut que pour le test nommé. `6d49b6c7` annonce aussi V2-128 et V2-115, `76e4201a` aussi V2-133 : ces points ne sont pas prouvés par le test nommé.
4. **Note, `439bd262`** : le test lit le texte du code source, pas l'écran affiché. Le rouge est réel, sur la phrase que le vert change.

## Non mesuré
- Je n'ai rien rejoué : ni test, ni compilation, ni juge. Que les XML viennent bien des commits annoncés repose sur `rouge.txt` ; les numéros de ligne et les messages s'accordent avec le code de ces commits.
- Les comptes du juge (1194, 1214, 1202) et les dix lignes dites « non payables » de `docs/lots/PAQUET-53.md` n'ont pas été vérifiés.

## Preuves
rouge constaté : 00fe5228b824132c5c8cb23c2fb425e24d07d223 : rejoué sur 4c203dbcc71582727e646e8aa780225234722128 : replier la famille lance l'extrait en préparation au lieu de tout arrêter (« expected:<null> but was:<StyleDemo(styleId=detroit)> », ligne 227) ; vert quand le repli n'envoie plus qu'un seul appel
rouge constaté : 1bb74ab6f984242b6a5fb1c73de66b754d8490ac : rejoué sur aae8d11cba206a2cec8946c4537a73cd2a55f3bb : après six touches sur le zoom, les quatre mesures sont encore toutes à l'écran (ligne 243) ; vert quand le second cadrage s'abstient dès que le zoom en largeur a changé
rouge constaté : 3e1092086f3b003f1b8698235bfb04d9b1977642 : rejoué sur 6d49b6c736b436066477959a4b1234fa1a56de6e : dernière place prise, la liste dit encore « ils s'ajoutent à la suite » et jamais « première place libre » (ligne 237) ; vert avec la phrase propre à ce cas
rouge constaté : 439bd26208c52c94dae3f3d1ba81a5df60e48954 : rejoué sur 4dbf3b945c0491548b0b01339325941b8afd46be : la question avant de supprimer un pack dit « Tes projets » (WizardScreen.kt:584, assertion ligne 32) ; vert avec « Tes morceaux »
rouge constaté : 6d49b6c736b436066477959a4b1234fa1a56de6e : rejoué sur 76e4201ac43c6b1fadd30ad4ba5109f649971440 : deux touches juste à côté du point 5 d'une boucle ne l'effacent pas (« expected:<[12]> but was:<[5, 12]> », ligne 147) ; vert quand le point le plus proche sous le doigt est pris
rouge constaté : 6d55bbaaca3d18f5f0ac848896ea1ada045e60d4 : rejoué sur 9951fed0cfd201861a29088409363066ae6bf95e : un texte hindi de t18_05 garde « वॉल्यूम », de l'anglais écrit en lettres hindi (ligne 24) ; vert avec le mot courant « आवाज़ »
rouge constaté : 701ef2c5b9a71bcdd7a6e97a1718a47d35f86cd2 : rejoué sur 003d5be13f66f12cf174a7c8d6d9f9561822651a : étagère reprise de sa sauvegarde, la tuile d'un morceau découpé est introuvable à l'écran (ligne 58) ; vert quand rien n'est rangé à part après une reprise de sauvegarde
rouge constaté : 76e4201ac43c6b1fadd30ad4ba5109f649971440 : rejoué sur 6c231bb05d23a61cbc42cd94c9c5122c13a1e541 : aucune phrase du Mix simple ne dit que les ambiances sont en Pro (ligne 215) ; vert avec la phrase ajoutée sous les conseils
rouge constaté : 9951fed0cfd201861a29088409363066ae6bf95e : rejoué sur 3e1092086f3b003f1b8698235bfb04d9b1977642 : la phrase du pad dit « Glisse le doigt » sans parler du point (ligne 252) ; vert avec « Pose le doigt sur le point et glisse »

Verdict : 0 bloquant, 0 grave
