# Relecture C18T-N11
relu : 9c332166ddd0d9a8081868fcfd434a845e71fa9c

Relecteur neuf : je n'ai pas écrit ce code. Base 77ed28e5. Le point 8 (49a62d9f..84a0f366) est relu le plus durement.

## Lu
- Tout le diff hors docs, le code autour (AcidScreen, AppRoot, TutoController, TutoChecks, TutoPlay, TutoPanel), le rapport, les décisions.
- Le siège n11c : son rapport, son départ, son self-test ; ses écrans 19, 33 et 34, regardés en entier.
- Les 14 traductions de « Touche une case barrée pour la vider. » : présentes et justes.

## Pas fait
- Aucun test, compilation ni Gradle (interdit par la consigne) : les chiffres de tests autres que le self-test sont ceux du rapport.
- Les autres écrans de n11c, et les sièges n11 et n11b : pas regardés. Aucun essai sur téléphone.

## Contrôles
- Ligne « fichiers: » : égale au diff hors docs. Aucun code changé entre 84a0f366, 3349904d (code du siège) et 9c332166.
- Commits rouges et verts : tous présents, chaque rouge avant son vert.
- Self-test : 341 verts, 0 rouge, 108 sautés, comme dit ; son « code testé » b7cf32e8 est une empreinte du code, pas un commit : elle correspond à 3349904d.
- Siège : 9 chapitres sur 9, 133 commandes ; les écrans 19, 33 et 34 montrent ce que dit le rapport.
- Ni secret, ni nom de modèle d'IA, ni audio, ni image, ni lien symbolique dans les fichiers commités.

## Phrases d'acceptation (à la lecture)
- 1, 2, 3, 4 et 7 : tenues. Pour la 4, le basson n'est reconnu que sous ses noms français et anglais (déclaré).
- 5 : en partie. Déclaré : une croix en mesure 1 peut être dite « mesure 2/8 » (V1-258) ; grille un peu couverte à 200 % (V1-129).
- 6 : tenue tant que le tuto reste ouvert (déclaré, V1-115).
- 8 : tenue, vue à l'écran pour une note en trop dans la mesure et la partie montrées ; voir les défauts 1 et 2 pour les autres cas.

## Défauts du point 8, non déclarés
1. Mineur, sûr. `TutoChecks.kt:1544` et `:1554` : le texte juge la 303 la plus proche de toutes les parties, les croix ne viennent que de la partie montrée. Scénario : note en trop dans la partie A, passer sur une partie B sans elle : le tuto dit « Touche une case barrée pour la vider. » et rien n'est barré. Sortie : revenir à la partie A, que le texte ne nomme pas.
2. Mineur, sûr. `AcidScreen.kt:231-236` : la grille saute à la mesure de la case barrée à chaque note modifiée dans une mesure sans pointillé à écrire, et coupe « Suivre ». Scénario : ligne de 2 mesures (acid_techno), note en trop en mesure 1, écrire d'avance en mesure 2 : chaque toucher ramène en mesure 1, et le suivant peut y changer une bonne note. Sortie : vider d'abord la case barrée.
3. Mineur, plausible. Même endroit : la mesure montrée n'est pas une clé de l'effet. En lecture avec « Suivre », le saut dépend de la mesure entendue au moment de la modification ; il peut ne pas se faire.
4. Mineur, sûr. Aide sous la grille (écran 33) : « Touche une case pour la changer » reste affiché, alors qu'un toucher vide la case barrée. Le panneau replié coupe justement la phrase qui l'explique (coupure déclarée, contradiction non).
5. Mineur, sûr. `C18tN11NoteEnTropTest` : ne couvre ni la lecture en cours, ni une autre partie, ni « Annuler » après la case vidée ; il refait le branchement d'`AppRoot` (limite déclarée pour C18tN11AcidTest seulement).

## Défauts de la relecture d'avant
- Les 6 mineurs (sur 8b9ddeff) sont maintenant écrits dans « Restes » du rapport ; non corrigés, gravité inchangée.

## Moyens laissés ouverts, déjà déclarés (pour docs/REVIEW.md)
- « Montre-moi » garde ce qu'il pose sur la 303 seulement ; ailleurs il remet comme avant, étape non cochée : le testeur ne l'a pas compris.
- Un second appui sur « Écris-moi une ligne », chapitre fini, invente une autre ligne et le chapitre n'est plus fait.

## Vérifié sans défaut
- Croix périmée après la fermeture du tuto ou un changement d'étape, double toucher, 303 hors tuto, assistant, ligne plus longue que demandé.
- Rouge hérité, déclaré : I18nCatalogTest, de 12 à 15 clés. À régler avant ou avec le paquet, sinon sa CI sera rouge.

Verdict : 0 bloquant, 0 grave
