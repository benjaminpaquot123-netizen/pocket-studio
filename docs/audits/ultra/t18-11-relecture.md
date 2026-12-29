# Relecture neuve du lot T18-11

relu : 2c4bdec2a6514361e14a22393d66c916f77236b8

Par un sous-agent neuf, en lecture seule, contre la base dd0573e0486699721a60c29436e915b310329999 : le code de l'appli à 56630e409d, puis la suite. Rien lancé, aucun écran joué. Depuis le sha relu, seul le rapport a changé, pour les constats 3, 4 et 5 et les 27 tests sautés de la garde.

## Les neuf phrases, à la lecture

V2-020, V1-110, V2-137, V2-111, V2-009, V2-004 (Mode simple), V2-024 (pads qui rentrent dans la vue), V2-028 et V2-013 tiennent. V2-020 a deux cas de bord : constats 1 et 2.

## Constats

1. Gêne, supposé. `CutModel.kt` ~500, `AppRootThumbBar.kt` ~82 : couper à la main, « Annuler », choisir « Phrases » : « Rétablir » reste allumé et remet l'ancienne coupe à la place des nouvelles. Laissé, écrit dans le rapport.
2. Gêne, supposé, rare. `History.rebase` : coupe d'une chanson de bibliothèque ou coupe discrète, puis projet renommé : ↶ défait une étape du projet, pas la coupe. Laissé, écrit.
3. Détail, supposé. `RhythmScreen.kt:345`, `AppRootRecord.kt:181` : si l'écran Rythme ne s'affiche pas après la demande, le défilement se fait à une visite suivante. Ajouté au rapport.
4. Détail, prouvé. `ArchitectureRulesTest.kt:79` ne cherche que trois façons d'écrire une liste d'étapes ; le commentaire « The only other undo », ligne 73, est dépassé. Règle élargie à bon droit ; phrase du rapport adoucie.
5. Détail, prouvé. `#aTempoChangedAfterTheCutIsTakenBackFirst` n'a pas eu de rouge à lui. Ajouté au rapport.
6. Détail, prouvé. V2-137 : ce que ▶ lance n'est pas testé. V2-111 : boucles posées à la main. V2-013 : pas sous un vrai tuto. V2-004 : Mode simple, 780 dp seulement. Écrit.
7. Détail, prouvé. `SoloBanner` (`PlayStrip.kt:622`) : code mort, à retirer avec ses quatre tests. Écrit.
8. Gêne, prouvé, hors fiche, déjà ainsi avant le lot. `AppRootMidi.kt:122` : Ctrl+Z et Ctrl+Maj+Z défont le morceau, pas la coupe. Écrit.

## Contrôles

Aucun fichier interdit touché, rien dans `engine/`, aucun nom de modèle dans les commits, aucun audio ni secret vu. Les shas, les tests, les lignes « fichiers: » et « chemin: » du rapport sont justes.

## Pas pu vérifier

Les chiffres 604, 304 et ceux du selftest ; que chaque « rouge » l'était vraiment ; les captures, le son, un vrai téléphone ; V2-024 couché ou en grandes lettres.

Verdict : 0 bloquant, 0 grave
