# Tour 9, lot ECRANS-LENTS 1215 : rapport

Branche `eq/tour-9-ecrans-lents-1215`, depuis `0fdbdf9c3`.

Mesure : `FrameBudget1215Test` montre chaque écran pendant 4 s de lecture simulée (120 lectures, 30 par seconde : le
16e et ses lumières, l'horloge du Live, les vumètres, la mesure, la partie) et compte les scopes recomposés. Les comptes
sont exacts (les mêmes à chaque passage).

| Écran | Base `0fdbdf9c3` | Après | Seuil |
|---|---|---|---|
| Témoin (Plus) | 42 | 42 | 50 |
| Structure, ligne du temps | 140 | 140 | 160 |
| Structure, parties | **483** | **369** | 400 |
| Bibliothèque de sons | 41 | 41 | 50 |
| Live | 97 | 97 | 110 |
| Mes projets | 42 | 42 | 50 |

- E1 (Structure) : cause trouvée sur les parties : chaque ligne de partie (`songNow`, un `derivedStateOf` sur le pas)
  et l'horloge du morceau se recomposaient à chaque 16e (90 recompositions de lignes en 4 s). Corrigé dans
  `SessionScreen.kt` (`rememberWhenChanged` : calcul hors composition, état écrit seulement quand le résultat change).
  Rouge prouvé (`d2395c85`, 483 > 400), vert (`7300167d`, 369).
  Reste : à chaque changement de partie, `AppRoot.kt` (fichier interdit) reconstruit `SessionScreenUi` et toute la
  carte se recompose (≈ 8 fois en 4 s) ; la ligne du temps ne se recompose qu'à ce moment-là (en-têtes de pistes).
  À proposer : un lot sur `AppRoot.kt` (passer le pas et la partie lus en état, pas dans un objet neuf).
- E2 (bibliothèque), E3 (Live), E4 (Mes projets) : « déjà fait » au sens de cette mesure : la bibliothèque et Mes
  projets se recomposent autant que le témoin pendant la lecture ; le Live se recompose une fois par temps (compteur et
  ses deux textes ajustés, lot G), rien à chaque 16e. Leurs images lentes sur le téléphone ne viennent donc pas des
  recompositions pendant la lecture : à mesurer au dessin ou au défilement (hors de ce test).
- Le Mix (87-91 %) : bloqué jusqu'à l'entrée de ecrans-1214-v2.

Ce qui n'est pas vert : rien dans les tests ; E1 seulement en partie (le reste dans `AppRoot.kt`, interdit) ; E2, E3, E4
non reproduits par cette mesure.

tests: FrameBudget1215Test
chemin: Plus (témoin, pendant la lecture) | test: FrameBudget1215Test#witness
chemin: Structure › parties et ligne du temps, pendant la lecture | test: FrameBudget1215Test#structure
chemin: Bibliothèque de sons, pendant la lecture | test: FrameBudget1215Test#sounds
chemin: Live, pendant la lecture | test: FrameBudget1215Test#live
chemin: Mes projets, pendant la lecture | test: FrameBudget1215Test#projects
fichiers: app/src/test/java/com/pocketstudio/app/perf/FrameBudget1215Test.kt app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt docs/audits/ultra/tour-9-ecrans-lents-1215-rapport.md docs/audits/ultra/tour-9-ecrans-lents-1215-relecture.md
