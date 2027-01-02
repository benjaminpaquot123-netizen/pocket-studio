# Relecture neuve du lot REP-T17-RETOUR

Relu : de416ef9b27e42c32b7bbed8fc7e2e6eb69a4b47

Relecture neuve par des sous-agents, en lecture seule (aucun test lancé par eux). Six passages :

1. Le lot entier : 0 bloquant, 1 grave, 7 mineurs. Le grave et six mineurs corrigés, rouge puis vert pour ce qui se teste.
2. `c883c6eec` : 0 bloquant, 3 graves (choix de la prise, « Ce qui joue », pad au clavier), 6 mineurs. Les trois graves et trois mineurs corrigés, rouge puis vert.
3. `1ba1b0ae2` : 0 bloquant, 1 grave (T17-09, les notes d'un bloc de mélodie : il fallait deux retours pour revoir la Timeline), 8 mineurs. Le grave corrigé, rouge puis vert (`t17_09_backFromTheNotesOfABlockGivesTheTimelineBack`) ; un mineur corrigé sans test à lui (le tuto replié se déplie avant que le retour quitte la page Audio).
4. `6eba43c71`, relecteur neuf, le lot entier : les 14 phrases tiennent d'après le code lu ; aucune boucle, aucune perte de musique ou de prise trouvée ; aucun test sauté ; fichiers dans la liste. 0 bloquant, 0 grave, 5 mineurs.
5. `7dca9efa7`, même relecteur que le passage 4, le rapport et les textes : aucun code changé. 0 bloquant, 0 grave, 3 mineurs de texte ; deux corrigés dans `de416ef9b`, le troisième (ce fichier à remettre à jour, seul en dernier) l'est ici.
6. `de416ef9b`, même relecteur, les deux corrections de texte : exactes, rien d'autre n'a changé. 0 bloquant, 0 grave.

Depuis `6eba43c71`, aucun code n'a changé : seuls une fusion de l'intégration (deux fichiers de textes), le rapport, la décision et ce fichier ont changé.

Mineurs du passage 4, laissés tels quels :

- « Retour au morceau » écrit sur « ← » aussi pour le Mix, Envoyer, le Rythme et la Timeline.
- Lien depuis le Mix, puce Rythme, piste ouverte au synthé : le retour rend le Mix, pas le Rythme.
- Tuto : seul l'écran quitté par une ouverture est noté ; les guidages vers les notes, les effets, la tranche ou les réglages ne le notent pas.
- Accueil après Pad Live : « Continuer » touché avant la fin de l'enregistrement, ou pendant un export, reprend Pad Live.
- Supposé, non prouvé : « Continuer » après Pad Live peut proposer le projet du tuto ; appli tuée dans Pad Live, « Continuer » reste sans doute sur le Live au relancement.

Les mineurs des passages précédents sont dans le rapport.

Non vérifié : aucun essai sur téléphone, rotation réelle ni appli tuée avec une liste non vide ; barre du bas touchée pendant le décompte d'une prise. Le relecteur n'a pas pu confirmer les comptes de tests ni les rouges dits hérités.

Joué sur `6eba43c71` par l'équipe, pas par le relecteur :

- Self-test : 391 verts, 0 rouge, 168 sautés.
- 285 tests de l'appli, 0 rouge ; garde transverse, 551 tests de l'appli, 0 rouge ; seul rouge, l'hérité `I18nCatalogTest.noTranslationIsLeftUnused`.

Verdict : 0 bloquant, 0 grave
