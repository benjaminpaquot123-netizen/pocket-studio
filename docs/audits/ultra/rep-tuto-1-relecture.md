Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code. Trois passages : 3f9013ce, da3a5879, puis 13dddb0c (deux lignes du rapport depuis da3a5879).

relu : 13dddb0c

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | Classé grave au premier passage : le rapport laissait croire RET-326/327 traités pour Benjamin, alors qu'il suivait très probablement `acid_techno` ou `acidcore`, où l'Intro 2 et la Montée n'ont pas d'étape. | réglé pour ce lot (rapport réécrit, « cours techno seulement ») ; les json sont hors de la fiche : point ouvert GRAVE pour un autre lot, au chef |
| 2 | moyen | `TutoController.kt` : « Suivant » sans écouter l'exemple laissait « Écoute maintenant l'exemple » sous « Bravo ». | réglé en a3f83fb5, rouge 923d2141 |
| 3 | mineur | D'avant le lot : la garde du double toucher ne couvre pas « C'est fait » / « J'ai compris ». | ouvert, dit dans le rapport |
| 4 | mineur | La décision sur `heldBySong` oubliait la réouverture du projet. | réglé |
| 5 | mineur | Le rapport ne nommait plus le code sur lequel la garde transverse a tourné. | réglé en 13dddb0c |

Vérifié sans rien à signaler : aucun fichier hors de la fiche, aucune donnée privée, remise à zéro de `nextShown`, `heldBySong` et `leftToHear`, ordre des parties dans `techno`, Bravo de fin de chapitre et fin de cours gardés, les tests rouges échoueraient bien sans la correction. Le relecteur n'a pas lancé gradle : il a contrôlé les journaux.

Verdict : 0 bloquant, 0 grave
