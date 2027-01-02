# Lot C · BenStudio Test final (v23)

Promesse du 2026-12-08 (docs/PROMESSES.md). Branche `eq/bentest-final`.

## Défauts et preuves

| Défaut | Test |
|---|---|
| D1 un seul menu à l'entrée, aucun vieux menu (v10 à v22, 0.22, tour 10) | `MenuUniqueTest.oneMenuAtTheEntry` |
| D2 recette de la reprise : un contrôle (geste + attendu) par correction entrée, plus 12 « en attente » | `RecetteRepriseTest.oneControlPerEnteredCorrectionAndTheTwelveWaiting`, `MenuUniqueTest.aPartShowsTheGestureAndWhatShouldHappen`, `MenuUniqueTest.aWaitingControlIsMarked` |
| D3 parties de 50 au plus, arrêt et reprise, progression gardée | `RecetteRepriseTest.partsOfFiftyAndTheProgressIsKept` |
| D4 un seul bouton en bas « Générer le rapport », toutes les parties commencées dedans | `MenuUniqueTest.oneReportButtonInEveryState`, `RecetteRepriseTest.theReportGathersEveryPartBegun` |
| D5 version de test v23 et changelog (5 lignes, Karadoc) | `RecetteRepriseTest.versionAndChangelog` |

## La liste

- 145 contrôles : 133 corrections entrées (fiches F01 à F3x de `docs/audits/ultra/FILE-COULOIRS.md` et `docs/lots/`), plus 12 en attente
  (CMA-85, CMA-92, CMA-89, SONS-77, CMA-10, SONS-84, SONS-29, DIALOG-94, DIALOG-80, LP-60, CMA-39, SONS-21).
- SONS-21 figure aussi parmi les corrections entrées, mais la fiche le donne en attente : il n'est compté qu'une fois, en attente.
- Trois parties : 50, 50 et 45.
- Geste et attendu viennent de la phrase d'acceptation : « Quand X, Y » donne le geste « Quand X » et l'attendu « Y ».
  Sans « Quand », le geste est « Va dans « zone » et regarde ».
- Les réponses vont dans `bentest/recette.tsv`, une ligne par touche, avec un fsync. « Tout recommencer » ne les efface pas.
- Le rapport contient `recette.md`.

## Tests anciens remplacés

- `V19BenTestTest.versionAndChangelog` (v22) est remplacé par `RecetteRepriseTest.versionAndChangelog`.
- `MenusV19Test` : le titre v20 et `bentest_envoyer_maintenant` passent à `BenTestVersion.TITRE` et `bentest_generer_rapport`.
- `V17BenTestTest` : `bentest_envoyer_maintenant` et `bentest_envoyer_partie` passent à `bentest_generer_rapport`.
- `BoutonMicroTest`, `InAppDriverTest` : `bentest_envoyer` passe à `bentest_generer_rapport`.

## Pour le chef

- `app/build.gradle.kts` dit encore `versionCode = 22` pour benTest. Ce fichier n'est pas dans ma liste : le passer à 23 avant
  de compiler BenStudio Test, pour qu'elle s'installe par-dessus v22. Le test accepte 22 ou 23.

## Captures

`C-BENTEST/menu.png` (l'entrée) et `C-BENTEST/recette.png` (un contrôle de la partie 1), sans la pastille de retours.
