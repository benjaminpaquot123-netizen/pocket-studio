# Relecture neuve du lot REP-T17-FEUILLES

relu : 8d6682110b8978c3b139428315d0ed4a11a2fcd0

Relecteur neuf, en lecture seule, sans lancer de test. Après ce commit : seulement des fichiers de `docs/`.
Une première relecture, par un autre relecteur sur `2f0bf4f8`, avait trouvé 1 grave (T17-91 : prise arrêtée par ■, rien n'est dit) ; corrigé dans le commit relu ici.

## Trouvailles, toutes mineures

1. T17-132, sûr : une copie placée avant son origine laisse l'origine se dire la copie après réouverture, ou quand la copie vient de l'en-tête des éditeurs (`AppRoot.kt:5367`). Il faut une place libre avant l'origine.
2. T17-132, soupçon : le souvenir de la copie (`AppRoot.kt:634`) est fait de numéros de parties ; un déplacement de partie ou un changement de projet peut le tromper. En bonne part antérieur au lot.
3. T17-124, sûr : l'explication disparaît pendant la lecture ou la boucle d'un morceau, téléphone couché, et dans Rythme pendant un tuto en mode Pro. Absente de Structure et de la frise.
4. T17-91, sûr : une prise coupée par sa durée maximale depuis un autre onglet donne deux messages.
5. T17-91, soupçon : changer de projet pendant une prise ne donne sans doute pas le message ; aucune perte vue.
6. T17-03-SUITE, soupçon : la garde se lève après 5 s ; une ouverture plus longue laisserait passer un second toucher.
7. T12-38-SUITE, sûr : l'« Annuler » propre à Pad Live (`PadLiveRoute.kt:156`, hors liste) ne dit rien.
8. Tests, sûr : manquent le cas rouvert de T17-132, une prise en Mode simple ou annulée, le téléphone couché pour T17-124, et une autre langue que le français.
9. Rapport encore inachevé au moment de la relecture ; complété depuis.

## Par défaut

- Tenus : T17-118, T17-88, T17-91, T17-95, T17-151, T17-03-SUITE (toucher double), T12-38-SUITE (fichiers permis).
- T17-132 : tenu dans l'usage courant, pas dans les cas rares de la trouvaille 1.
- T17-124 : tenu à l'arrêt, téléphone debout.
- T17-154 : non vérifiable par lecture ; aucun code changé, le test est là.

Non vérifié : les résultats de test, le rendu réel à l'écran, la conformité à `docs/DESIGN.md`, la rencontre avec `eq/rep-v1-graves` dans `Scenes.kt`.

## Mise à jour du 2026-12-23, par un autre relecteur neuf

Depuis `15049eaf` : aucun code, aucun test, aucune décision changés. `514790a8` pose le rapport, neuf ; `8d668211` pose cette relecture.

- Rapport comparé au code : défauts, limites, essai retiré de T17-118, « Non pris » et décisions disent vrai. Les têtes fusionnées sont les bonnes.
- 10 tests d'origine et 10 ajoutés, tous en `@Test` sans `@Ignore` ; chaque « chemin: » existe (`rapport-zone.py` accepte le rapport).
- Recompté par script : 13 clés orphelines, aucune du lot. Les trois cas sautés sont ceux annoncés dans `scripts/ci/shards.py`.
- « fichiers: » : complète pour le code, les tests et les langues. Les trois fichiers de `docs/` du lot n'y sont pas ; le pré-vol ne les demande pas.
- Non vérifié, aucun test lancé : les résultats annoncés. Les rouges d'avant ne se voient dans un commit « rouge » à part que pour les 10 tests d'origine et les trois de T17-91 ; les autres tests ajoutés sont entrés avec leur correction.
- Mineur : la ligne « tests: » joue `RepT17RetourRougesTest`, dont T17-59 rougit par moments (mesuré dans le rapport de REP-T17-ANNULER). Ce rapport dit « aucun rouge » sans prévenir de ce rouge hérité.

Verdict : 0 bloquant, 0 grave
