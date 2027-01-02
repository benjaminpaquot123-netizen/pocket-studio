# REP-TESTS : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code. Un passage, rien n'a été lancé.

relu : e77f620f

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | détail | `Tour5BloquantsTest.kt`, `takeLeftForPadLive` : une grille lente (20 s au plus) passe au vert ; une vraie perte de notes reste rouge. | voulu |
| 2 | détail | `RepTestsEmulatorRuleTest#theWaitsOfTheEmulatorTestsMoveTheClock` lit les sources et ne connaît que `RealUse.waitFor(` sur une ligne ; une boucle `Thread.sleep` lui échapperait. | ouvert |
| 3 | détail | `RepTestsGateThreadTest` rejoue le mécanisme avec un flux fabriqué, pas avec `ProjectGate` ; seul le test du point 2 empêche le retour à la règle v1. | ouvert |
| 4 | détail | `SmokeTest.kt:89` avance l'horloge sans la garde `autoAdvance` des trois autres classes ; sans effet aujourd'hui. | ouvert |
| 5 | détail | `JourneyTest` et `EnduranceTest` (`listen`) gardent des `Thread.sleep` nus : l'interface y est figée en v2 ; pas de blocage vu à la lecture. | à surveiller en CI |

Vérifié sans rien à signaler : les 11 fichiers sont permis ; aucun saut ajouté, aucun test neuf n'hérite de `HumanTester` ; plus d'import v1 de la règle dans `androidTest` ; les attentes de `Journey` avancent l'horloge ; `HumanLucasBugsTest` reste rouge si le pack est nommé deux fois ; la ligne 272 de `dd20cacd` est bien le comptage de « Boom bap ».

Pas pu vérifier : les quatre tests sur émulateur (la CI le dira) ; les chiffres des passages donnés par le rapport, non rejoués.

Verdict : 0 bloquant, 0 grave
