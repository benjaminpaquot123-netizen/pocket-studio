relu : be962928

# Relecture neuve : REP-T17-REPRISE

Relecteur : sous-agent neuf, n'a pas écrit le code. Lu : `AppRoot.kt`, `TutoResume.kt`, `TutoPanel.kt`, les deux tests neufs, la décision, le rapport et les sorties des tests.

## Juste
- Les trois boutons passent par `restartTuto` (`fresh = true`). Le choix d'un tuto et l'accueil passent `false` : ils reprennent toujours.
- Aucun autre chemin ne ramène l'ancien chapitre : la progression est rangée par projet, une neuve est écrite avant l'ouverture.
- L'ancienne chanson et sa progression sont gardées.
- Tests : attentes bornées sur un état, aucun héritage de `HumanTester`, rouge vu sur l'ancien code pour les raisons écrites.

## Mineurs, non bloquants
1. `AppRoot.kt:1047-1073`, déduit du code, non joué : deux touchers très rapides sur « Recommencer le tuto » peuvent créer deux chansons vides.
2. `T17TutoRestartTest.kt:50-59` ne vérifie ni la chanson vide ni « chapitre 1 » à l'écran ; les deux autres boutons le prouvent par le même `restartTuto`.
3. `RepT17RepriseTest.kt:76` : `"1/N" in it` accepterait aussi « 11/N » ; sans effet ici.
4. `RepT17RepriseTest.kt:77` vérifie la progression gardée de l'ancienne chanson, pas son kick.
5. « 27 tests, 0 rouge » : le journal confirme le succès, le détail par classe n'est plus sur le disque.

Verdict : 0 bloquant, 0 grave
