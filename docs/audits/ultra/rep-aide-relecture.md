# REP-AIDE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code ; aucun test ni Gradle lancé par lui. Cinq passages : deda58d3, 583cc950, b7d75a9b (tout le code), puis 74210971 et 3dedc907 (docs seulement depuis b7d75a9b).

relu : 3dedc907c22c23ca84e97b6ecc16237c920921dc

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | `Spotlight.kt` : les étiquettes se placent sur le fil d'affichage ; une saccade est possible. | ouvert, écrit au rapport : mesuré dans la JVM de test seulement (95 ms en médiane, 444 ms au pire), à mesurer sur un téléphone |
| 2 | mineur | Une étiquette peut se poser sur le début des mots de la barre du Guide si toute autre place est à plus de 60 dp ; aucun test ne le mesure. | ouvert, écrit au rapport |
| 3 | mineur | Le seuil de 180 px des tests à 130 % sert aussi à la tablette. | ouvert, écrit au rapport |
| 4 | mineur | Un mot plus large que 150 dp serait partagé sur deux lignes, sans tiret (non prouvé). | ouvert, écrit au rapport |
| 5 | mineur | Décisions et rapport : seuils, recherche par échantillon et bornes mal dits. | corrigé en 117861c7 et 3dedc907 |
| 6 | mineur | Décisions, ligne L-C11 : « les autres gardent le texte qu'elles avaient à l'ouverture » est trop fort. Phrase exacte : « rien n'est changé pour les autres aides ». | ouvert : la phrase seule est en cause, pas le code |

Vérifié sans rien à signaler : chaque rouge avant son vert, classes et méthodes citées présentes, comptes du rapport égaux aux journaux des tests ciblés, de la garde et du self-test, aucun fichier hors de la fiche, aucune image commitée.

Non vérifiable par le relecteur : le passage de `:project-model:test` sur deda58d3, les durées de placement, l'origine des deux rouges hérités, le vert d'emblée de LP-11.

Verdict : 0 bloquant, 0 grave
