# REP-T17-PETITS : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code et n'a rejoué aucun test (il s'est fié aux journaux). Deux passages : 95b72685, puis 7e719cd2.

relu : 7e719cd2

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | T17-61 : le pourcentage retenu peut dire 100 % à côté de cartes à décider ; deux commentaires ne disaient plus vrai. | commentaires corrigés en 2c1f32cc ; le choix est assumé par écrit (la fiche demande que le chiffre ne baisse pas), accepté au deuxième passage |
| 2 | mineur | T17-61 : le morceau est reconnu à son nom et à son style. Le renommer repart du calcul brut ; un autre morceau de même nom et de même style, sans rien de moins, hérite du chiffre. | ouvert, assumé (le remède est à l'ouverture d'un morceau, `RhythmViewModel.kt`, interdit au lot) |
| 3 | mineur | T17-61 : une carte cochée par la mesure, puis décochée, ne fait pas redescendre le chiffre. | assumé par écrit |
| 4 | mineur | T17-62 : les choix « Ailleurs ? » ne comptent pas. | raison écrite dans le code, 2c1f32cc |
| 5 | mineur | T17-60 : la bande de la puce reste affichée, sans ligne de décision. | ligne ajoutée en 2c1f32cc |
| 6 | mineur | Rapport : garde transverse, TutoReadabilityBudgetTest et TutoLot4Test sans résultat. | écrits en 7e719cd2 |
| 7 | mineur | Six autres classes citent la puce. | jouées, vertes |
| 8 | mineur | Mots des traductions ja, tr et id. | ja et tr alignés en 2c1f32cc ; id « alur » laissé, le sens est juste |
| 9 | mineur | La garde transverse a tourné sur 2308cdde (code du lot), avant 2c1f32cc qui ne change que des commentaires et deux traductions. | dit ici ; tests ciblés rejoués sur ces changements, self-test joué sur 78cb2112 |
| 10 | mineur | Le Guide replié en pastille montre le pourcentage sans le compte « à décider ». | ouvert, au chef |

T17-52 : le blocage est fondé (test et appels hors liste).
`Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : rouge ancien, même échec sur l'intégration sans le lot, d'après le journal.

Verdict : 0 bloquant, 0 grave
