# BENTEST-SIMU2 : relecture neuve

relu : 8e16d5e1889b2a96e0da721eb4a7e3614c247db4

Faite par un relecteur neuf, sur le code et les textes seulement. Aucun test n'a été lancé.

## Vérifié

- Le lot n'ajoute que `SimuCma47EtatsTest.kt`, sa fiche, son rapport et sa relecture. Aucun code de l'appli, aucun test existant touché, aucun test sauté.
- La fusion 5bc0e14ea2 n'apporte que 4 lignes, dans les rapports de BENTEST-SIMU et de BENTEST-CMA47.
- Lignes « tests: » et « fichiers: » : justes (une classe, un fichier de code ; les textes du lot n'y sont pas).
- La classe a bien 20 tests. Les 10 rouges nommés existent et se rangent comme dit : 3 pour S2-1, 5 pour S2-2, 2 pour S2-3. L'addition 693 + 16 + 4 = 713 est juste.
- Les tests mesurent le sujet annoncé : « Morceau » entier à l'écran après « Coupure » ; le haut du graphe avant et pendant le trait, à 2 pixels près ; « Chapitres » entier et large d'au moins 48 dp ; la carte du kit qui ne couvre pas le bouton ; l'ancien morceau retrouvé intact.
- Les lignes de code citées pour S2-1, S2-2 et S2-3 sont les bonnes.
- Aucun nom de modèle, secret, chanson, pack ou vendeur ; aucun lien symbolique.

## Relecture précédente

- **Bloquant** : « tuto avancé, police à 200 % » annoncé alors que les tests partaient d'un morceau vide : **corrigé** (`veryLargeTextFromChapterNine` et `…Small` partent des chapitres 1 à 8 faits ; le tableau sépare les départs).
- **Grave** : cause de S2-2 incomplète, sans les 38 dp vers le bas en 360×640 : **corrigé** (le test imprime la hauteur de la carte avant et après, le rapport donne 148 à 186 dp et dit ce qui est déduit du code).

## Défauts du lot

- Bloquant : aucun. Grave : aucun.
- Mineur : les tests de S2-2 vérifient que le graphe ne bouge pas, ou que l'étape se valide. Les valeurs de la courbe sont imprimées, jamais comparées au doigt : une courbe fausse sur un graphe immobile resterait verte.
- Mineur : les parcours à 200 % acceptent un « Chapitres » de 5 dp de large. Le rapport le dit, et les tests de S2-3 le rattrapent.

Défauts de l'appli, décrits honnêtement et laissés rouges, non comptés ici : S2-1 (« Morceau » caché), S2-2 (le graphe bouge sous le doigt), S2-3 (« Chapitres » écrasé).

## REP-FILTRE (`eq/rep-filtre`)

Il a changé un seul endroit de `SimuCma47EtatsTest`, le parcours `jusquAuGraphe`, sans l'affaiblir : aucune des vérifications qui font les 10 rouges n'a bougé. Le toucher « · Drop » est retiré, car l'appli pose maintenant la partie ; « × 4 » est toujours exigé, et un seul « + » l'est en plus. Seule aide nouvelle : le test peut faire glisser la page pour trouver ce « + ». La consigne CMA-47 de BenStudio Test a changé de même.

## Complément : les 6 lignes « chemin: »

Depuis 5bc0e14ea2, seuls le rapport (6 lignes « chemin: ») et cette relecture ont changé. Les 6 tests nommés existent, avec `@Test`, et jouent bien l'écran annoncé. Les trois premiers sont rouges exprès : leur ligne dit l'écran joué et le résultat attendu, pas un résultat obtenu.

## Pas vérifié

- Les résultats des tests, les durées, les 93 classes, les dp et les pourcentages : ni fichier de résultats ni capture dans l'atelier.
- Que REP-FILTRE répare vraiment S2-1, S2-2 et S2-3 : seul son changement de ce test a été relu.
- Au chef de juger : les messages de commit portent un lien de session, dans un dépôt public.

Verdict : 0 bloquant, 0 grave
