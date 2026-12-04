# FIX-P4C : « Mes projets » ne montre pas l'autre projet (quitter_en_jouant)

Branche `eq/fix-p4c`, base `fa1025ff`. État : **bloqué**, cause non établie, diagnostic posé.

## Le défaut
`theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` rouge en CI 958 (téléphone, paquet mx, shard 1)
et CI 965 (tablette, run 47398616598, shard 1/6) : après 20 s d'attente, le modèle de « Mes projets » contient
`autre_robot` et `nav-test` (loading=false, busy=false, file vide, activité RESUMED), mais l'écran n'a que la ligne
`nav-test`. Les deux échecs durent ~20,7 s (l'attente entière ; aucun blocage long de waitForIdle avant).

## Ce qui a été essayé (tout vert, jamais reproduit)
- Le test seul, les 4 classes du shard, le shard 1 de la CI 958 dans le même ordre (test précédent :
  `anUnpluggedHeadsetStopsThenPlayBringsTheSoundBack`) : verts.
- Le même shard sous charge (8 boucles CPU sur 2 cœurs, Gradle épinglé sur ces 2 cœurs, sans démon) :
  2 passages du shard + 1 passage téléphone+tablette, verts.
- Pompe Compose forcée bloquée au clic sur « Mes projets » (drapeaux d'AndroidUiDispatcher levés, puis
  `GlobalSnapshotManager.sent` levé) : vert, la pompe se répare seule. Hypothèse « pompe de snapshot figée » écartée
  comme cause suffisante.
- Géométrie mesurée dans le cas vert (téléphone) : liste 268–768, `nav-test` 268–412, `autre_robot` 420–512.
  La ligne n'est pas hors de la zone visible : hypothèse « hors écran » écartée.
- Lecture d'ui-test 1.12.1 : `waitForIdle` envoie les notifications de snapshot et redemande la mise en page des
  racines en attente (`RobolectricIdlingStrategy.requestLayoutIfNeeded`) ; rien n'y explique un écran figé.

## Hypothèse restante
La liste paresseuse du dialogue a été recomposée avec les deux projets mais pas re-mesurée (la nouvelle ligne
n'est composée qu'à la mesure) : mise en page du dialogue non faite, en CI seulement. Non prouvée.

## Ce qui est posé (commit sur `eq/fix-p4c`, tests seuls)
`ScenariosVraisEcransTest` : si `quitter_en_jouant` échoue, le message porte l'état de la pompe, la géométrie de
toutes les lignes `project*` et de la liste (portée de défilement), puis le résultat de chaque sortie essayée tour à
tour (attente, notifications de snapshot, pompe relancée, 1 s d'images). Le test n'est pas affaibli : il échoue
toujours, avec la cause écrite. La prochaine CI rouge dit quelle sortie fait apparaître la ligne.

## Tests de fin
- Le test seul, téléphone et tablette : verts.
- Les 10 passages d'affilée : non tenus comme preuve (le rouge ne se reproduit pas en local, 10 verts n'y prouvent rien).
