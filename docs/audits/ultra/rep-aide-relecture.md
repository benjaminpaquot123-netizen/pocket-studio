# REP-AIDE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code ; aucun test ni Gradle lancé par lui. Huit passages : deda58d3, 583cc950, b7d75a9b (tout le code), 74210971 et 3dedc907 (docs seulement), bd78515e (fusion des corrections de REP-MIX et de REP-PARTAGE : rien de perdu, `MixerScreen.kt` garde les changements des deux lots), 4e6b3541 (la bulle Remix raccourcie après la CI 1235, et les fusions du paquet 43 et de l'intégration), puis d46b666d (rapport et décisions, contre les journaux).

relu : d46b666d69d6f9e65e76600e2fa552a06087dcec

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | `Spotlight.kt` : les étiquettes se placent sur le fil d'affichage ; une saccade est possible. | ouvert, écrit au rapport : mesuré dans la JVM de test seulement (95 ms en médiane, 444 ms au pire), à mesurer sur un téléphone |
| 2 | mineur | Une étiquette peut se poser sur le début des mots de la barre du Guide si toute autre place est à plus de 60 dp ; aucun test ne le mesure. | ouvert, écrit au rapport |
| 3 | mineur | Le seuil de 180 px des tests à 130 % sert aussi à la tablette. | ouvert, écrit au rapport |
| 4 | mineur | Un mot plus large que 150 dp serait partagé sur deux lignes, sans tiret (non prouvé). | ouvert, écrit au rapport |
| 5 | mineur | Décisions et rapport : seuils, recherche par échantillon et bornes mal dits. | corrigé en 117861c7 et 3dedc907 |
| 6 | mineur | Décisions, ligne L-C11 : « les autres gardent le texte qu'elles avaient à l'ouverture » est trop fort. Phrase exacte : « rien n'est changé pour les autres aides ». | corrigé en d46b666d |
| 7 | mineur | Rapport : la liste des tests non rejoués après les fusions est incomplète, et « seuls `Spotlight.kt`, son test et des textes de `docs/` ont changé » ne vaut qu'avant elles. | corrigé en d46b666d |
| 8 | mineur | Bulle Remix : l'allemand fait 319 caractères pour 320 permis ; un nom de bouton allongé ferait rougir le test. | ouvert, conforme aujourd'hui |
| 9 | mineur | Commits de la réparation intitulés « red: » et « green: », pas « rouge: » et « vert: même sujet » ; commentaire de `RepAideWordsTest.kt` : `GlossaryTest` ne lit qu'une langue, c'est le test neuf qui les lit toutes. | ouvert, historique non réécrit |
| 10 | mineur | Rapport : l'en-tête cite encore b7d75a9b et 313705d3 (le code final est 4e6b3541, avec daa95ae5 et 27794fe5 fusionnés) ; 2 tests sautés parmi les 1 642 de `:project-model:test` ne sont pas cités. | précisé ici |

Rejoués par l'équipe sur le code de 4e6b3541 : `GlossaryTest` et les tests ciblés, 20 classes de l'appli, 116 tests verts, 1 sauté ; `AccessibilityScanTest` et `Tour10MotsTest`, 36 verts ; `:project-model:test` entier, 1 642 tests, 1 rouge connu (`noTranslationIsLeftUnused`, les 3 clés orphelines) ; `garde-transverse.sh`, 14 classes, 551 tests, « VERT », sortie 1 pour ces mêmes clés. Pas rejoués : le self-test (dernier passage sur b7d75a9b) et le pré-vol du portail.

Vérifié sans rien à signaler : chaque rouge avant son vert, classes et méthodes citées présentes, comptes du rapport égaux aux journaux des tests ciblés, de la garde et du self-test, aucun fichier hors de la fiche, aucune image commitée.

Non vérifiable par le relecteur : le passage de `:project-model:test` sur deda58d3, les durées de placement, l'origine des deux rouges hérités, le vert d'emblée de LP-11.

Verdict : 0 bloquant, 0 grave
