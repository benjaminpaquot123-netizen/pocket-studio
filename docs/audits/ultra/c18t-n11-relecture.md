# Relecture C18T-N11
relu : 8b9ddeff63b820f268df4b0131f5d326bbce32b2

## Lu
- Tout le diff hors docs depuis 77ed28e58 : `AcidScreen.kt`, `TutoController.kt`, `TutoChecks.kt`, les JSON, les tests.
- Autour : `AppRoot.kt` (effet qui pose et retire la ligne de la 303), `GuideViewModel.markDone`, `ShareSent` (`WavExporter.kt`), `ShareSongUi.kt`, `RhythmViewModel` (partage, annulation), `TutoJourneyTest`.
- Le rapport du lot, ses décisions, le rapport du siège n11b, et cinq de ses écrans en entier (6, 11, 24, 28, 117).

## Pas fait
- Aucun test ni Gradle lancé, aucun rouge rejoué (interdit par la consigne) : les résultats de tests sont ceux du rapport.
- Pas regardé : les autres captures du siège, et aucune capture à 200 % de taille de texte. Traductions : seules les deux phrases à 130 BPM sont vérifiées dans les 14 langues.

## Contrôles
- Ligne « fichiers: » : égale au diff (26 fichiers hors docs). Commits rouge et vert cités : présents, dans le bon ordre.
- Code du siège (c26b40b0), du self-test (arbre 3907e96c) et de la tête : identiques hors docs.
- Self-test : 341 verts, 0 rouge, 108 sautés, comme dit. Siège : 117 commandes.
- Aucun secret, nom de modèle d'IA, audio, image ni lien symbolique trouvé dans ce qui est commité.

## Phrases d'acceptation (à la lecture)
- 1, 2, 3, 4 et 7 : tenues par le code. Pour la 4, le basson n'est reconnu que sous les noms prévus (limite déclarée).
- 5 : tenue en partie. Déclaré : une croix en mesure 1 peut être dite « mesure 2/8 » (V1-258), et la grille reste couverte en partie à 200 % (V1-129).
- 6 : tenue tant que le tuto reste ouvert ; voir le défaut 2.

## Défauts
1. Mineur, sûr, non déclaré. `TutoController.kt:1392` : l'avertissement de « Suivant » compare tout le projet, pas ce que l'étape demande. Scénario : « Suivant » trop tôt, renommer le morceau, « Suivant » : le tuto avertit encore alors que rien n'a bougé dans l'étape. Coût : un appui de plus.
2. Mineur, sûr, déclaré (V1-115). `TutoController.kt:295` : le « partagé vide » n'est gardé qu'en mémoire. Scénario : partager un morceau vide, fermer le tuto, le rouvrir, poser un coup : « Partage ton morceau » se coche sans vrai partage. Le rapport cite l'oubli, pas cette conséquence sur la phrase 6.
3. Mineur, sûr, déclaré à moitié. `TutoController.kt:985-991` : « Montre-moi » sur une étape 303 déjà cochée remplace la ligne que l'utilisateur a changée depuis ; avant ce lot, elle était remise. Un « Annuler » la rend. Le rapport ne parle que d'une ligne « déjà commencée ».
4. Mineur, sûr, non déclaré. `TutoJourneyTest.kt:292-295` : « Montre-moi » coche maintenant l'étape 303, donc le parcours saute `perform` et ne suit plus « Y aller », les cases pointées mesure par mesure, puis « Copier » (branche de la ligne 459). « Test ancien remplacé » ne dit pas cette perte. `L01AcidLineSaysWhatIsWrongTest` pose une ligne d'un bloc ; je n'ai pas trouvé d'autre test de ce chemin, sans les avoir tous lus.
5. Mineur, sûr, non déclaré. `C18tN11MotsTest.kt:99` et `:116` : la « retouche » du test est un changement du nom du projet. Il prouve que tout changement ramène l'avertissement, pas qu'une note corrigée le ramène ; il fige aussi le défaut 1.
6. Mineur, sûr, non déclaré. `C18tN11ModeleTest.kt:18` : le tempo demandé n'est vérifié que dans le texte français. Les 14 langues sont justes aujourd'hui (vérifiées à la main), mais une traduction fausse demain ne ferait rougir aucun test de ce lot.

## Moyens laissés ouverts, déjà déclarés (pour docs/REVIEW.md)
- « Montre-moi » garde ce qu'il pose sur la 303 seulement ; ailleurs il remet comme avant et l'étape n'est pas cochée : le testeur ne l'a pas compris.
- Un second appui sur « Écris-moi une ligne » invente une autre ligne à la place de celle du tuto.

## Pas trouvé
- Ni course entre fils d'exécution, ni double annulation, ni étape impossible à cocher, ni régression hors tuto.
- Rouge hérité, déclaré : I18nCatalogTest, de 12 à 15 textes en cause avec ce lot. À régler avant ou avec le paquet, sinon sa CI sera rouge.

Verdict : 0 bloquant, 0 grave
