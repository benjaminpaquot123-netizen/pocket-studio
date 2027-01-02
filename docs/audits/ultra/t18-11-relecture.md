# Relecture neuve du lot T18-11

relu : 700ed1fdafe768d0b6d7e0e3c7707676ba3b47ff

Par un sous-agent neuf, en lecture seule, contre la base dd0573e0486699721a60c29436e915b310329999 : le code de l'appli à 56630e409d, puis la suite. Rien lancé, aucun écran joué. Cette première relecture allait jusqu'à 2c4bdec2a6. Un second sous-agent neuf a relu la suite jusqu'à 2570e24493ec5773184b38969072b6ed77785773 : le rapport et le dossier du balayage du tuto, rien hors de `docs/`.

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

## Seconde relecture (2c4bdec2a6 à 2570e24493)

- A. Moyen, supposé, écrit au rapport, ni corrigé ni testé. `RhythmScreen.kt:345-349` : « Enregistrer › Les pads » pendant un tuto fait aussi défiler la page, alors que le défilement voisin s'en abstient sous le panneau du tuto. La grille demandée par l'étape peut sortir de la vue. Aucune étape trouvée ne demande ce geste.
- B. Détail, supposé, écrit : une demande non servie peut déplacer la page pendant une étape de tuto ultérieure.
- C. Détail, prouvé, écrit : seules les 32 vues de la partie écran du robot affichent `RhythmScreen` ; le balayage prouve peu sur V2-024.
- D. Détail, prouvé : 139 des 604 tests étaient sautés (écrit) ; les sautés des 304 tests n'ont pas été relevés.
- E. Détail, prouvé, antérieur au lot : `tuto-sweep.sh` peut cacher un échec de Gradle (`|| true`) ; sans effet ici, les 32 fichiers écran existent.
- Justes : les tsv sont identiques à ceux de `sieges/rep/controle/tuto-sweep/` ; « moyen » suit l'usage des lots T18 ; la ligne « fichiers: » est exacte.

## Fusion de relais du paquet 55, relue par un relecteur neuf

Tête lue : 700ed1fdafe768d0b6d7e0e3c7707676ba3b47ff, fusion de 7cf5cbe59d (le lot) et de 994f0a0314 (le paquet 55), base commune dd0573e048. Lecture seule, rien lancé. L'ancien sha de tête de ce fichier était 2570e24493ec5773184b38969072b6ed77785773.

Lu et vu :
- Un seul conflit, et un seul fichier changé des deux côtés : `CutScreen.kt`. La résolution garde les deux comportements.
- « Annuler » de la coupe : les cinq `AutoRow` (`CutScreen.kt:673`, `682`, `691`, `724`, `751`) passent par `CutHand.undo()`, écran debout et couché.
- « Mettre à jour aussi » : couché, il est dans la barre d'envoi, une seule fois (`CutScreen.kt:732`) ; debout, dans celle du bas de colonne (`697`) ou dans celle qui reste en vue (`741`), jamais les deux. `SpanRow` et `SpanUses` sont affichés une fois dans chaque sens.
- Ce que `CutHand` lit du projet existe toujours ; les ajouts du paquet à l'annulation (note de mélodie, tempo choisi) ne créent pas d'étape.
- Recherche par nom : aucune déclaration retirée d'un côté et employée dans les ajouts de l'autre.
- Les 454 fichiers JSON changés se lisent, sans clé en double. Aucun lien symbolique, fichier audio ni marqueur de conflit ; aucun secret trouvé par recherche de motifs.

Constats :
- Mineur, supposé, vient du paquet et non de la fusion. `CutScreen.kt:732` : couché, « Mettre à jour aussi » n'est plus réservé à « Un bout » ; il pourrait se montrer en « Phrases » si un bout déjà posé a été déplacé avant. Debout en grandes lettres (`741`), c'était déjà ainsi avant.

Pas vérifié : la compilation, les tests, les captures, le jeu sur un écran ; les autres fichiers du paquet n'ont été vus que là où ils touchent la coupe et l'annulation.

Verdict : 0 bloquant, 0 grave
