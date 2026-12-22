# REP-AIDE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code ; aucun test ni Gradle lancé par lui. Six passages : deda58d3, 583cc950, b7d75a9b (tout le code), 74210971 et 3dedc907 (docs seulement), puis bd78515e (fusion des corrections de REP-MIX et de REP-PARTAGE : rien de perdu, `MixerScreen.kt` garde les changements des deux lots).

relu : bd78515e63f3cf57f2bab29baf28673163e3bfb7

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | `Spotlight.kt` : les étiquettes se placent sur le fil d'affichage ; une saccade est possible. | ouvert, écrit au rapport : mesuré dans la JVM de test seulement (95 ms en médiane, 444 ms au pire), à mesurer sur un téléphone |
| 2 | mineur | Une étiquette peut se poser sur le début des mots de la barre du Guide si toute autre place est à plus de 60 dp ; aucun test ne le mesure. | ouvert, écrit au rapport |
| 3 | mineur | Le seuil de 180 px des tests à 130 % sert aussi à la tablette. | ouvert, écrit au rapport |
| 4 | mineur | Un mot plus large que 150 dp serait partagé sur deux lignes, sans tiret (non prouvé). | ouvert, écrit au rapport |
| 5 | mineur | Décisions et rapport : seuils, recherche par échantillon et bornes mal dits. | corrigé en 117861c7 et 3dedc907 |
| 6 | mineur | Décisions, ligne L-C11 : « les autres gardent le texte qu'elles avaient à l'ouverture » est trop fort. Phrase exacte : « rien n'est changé pour les autres aides ». | ouvert : la phrase seule est en cause, pas le code |
| 7 | mineur | Rapport : la liste des tests non rejoués après les fusions est incomplète, et « seuls `Spotlight.kt`, son test et des textes de `docs/` ont changé » ne vaut qu'avant elles. | complété ci-dessous |

Rejoués par l'équipe sur bd78515e, après cette relecture : `AccessibilityScanTest` et `Tour10MotsTest`, 36 tests verts ; `:project-model:test` entier, 1 627 tests, 2 rouges connus (`noTranslationIsLeftUnused` ; `F58HindiSimpleTest`, réparé par `82f8a85c0`, absent de cette branche). Pas rejoués depuis b7d75a9b : `garde-transverse.sh` et le self-test.

Vérifié sans rien à signaler : chaque rouge avant son vert, classes et méthodes citées présentes, comptes du rapport égaux aux journaux des tests ciblés, de la garde et du self-test, aucun fichier hors de la fiche, aucune image commitée.

Non vérifiable par le relecteur : le passage de `:project-model:test` sur deda58d3, les durées de placement, l'origine des deux rouges hérités, le vert d'emblée de LP-11.

Verdict : 0 bloquant, 0 grave
