# Relecture neuve : lot REP-T17-PRISES
relu : 062e5c32

Relecteur : sous-agent neuf, n'a pas écrit le code. Deux passes en lecture seule : les commits du lot jusqu'à `1aadc4ad`, puis `1aadc4ad..ebd57aa2` avec le rapport et les décisions. Après la seconde, seuls sont entrés l'exactitude d'une phrase des décisions et l'intégration ; ces ajouts n'ont pas été relus par le sous-agent.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | gêne | Après une prise vide, « Rien n'a été joué pendant la prise » restait caché s'il restait quelque chose à garder. | tenté, `ec522e9a` |
| 2 | gêne | Une seule touche essayée après l'arrêt : « Garder » ne prend plus que cette touche, la phrase d'avant est oubliée. | ouvert, choix écrit |
| 3 | détail | La première note d'une prise au clavier oublie aussi les pads joués avant et pas gardés. | ouvert |
| 4 | détail | « Garder » n'est pas tenu par piste : il s'offre sur le clavier d'un autre instrument. | ouvert |
| 5 | détail | Aucun test pour une prise offerte deux fois. | tenté, `60b9297b` |
| 6 | détail | Aucun test pour le changement d'horloge au départ d'une prise, ni pour la feuille glissée vers le bas. | ouvert |
| 7 | détail | Si on rejoue dans les 6 s après une prise vide, « Garder » attend la fin du message. | ouvert, choix écrit |
| 8 | détail | Une phrase des décisions était inexacte (« la mémoire se vide » pendant une prise). | tenté |

Verdict : 0 bloquant, 0 grave
