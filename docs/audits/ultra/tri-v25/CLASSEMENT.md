# Classement des défauts : BenStudio Test v25 + tour 12

Les mêmes défauts que `BASE.md`, rangés par priorité, puis regroupés en lots possibles (une zone = un lot, un fichier = un seul lot).

Règle de priorité : gravité d'abord (bloquant > grave > moyen > gêne), puis nombre de scénarios touchés, puis facilité (petit changement, preuve simple). Rien n'est réparé ici.

## 1. Priorités (v25)

| rang | id | gravité | catégorie | scénarios touchés | facilité | qui | pourquoi à ce rang |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | V25-01 | bloquant | robot-banc | 99 | moyenne | robot | Déjà connu, lot R. Tant qu'il reste, 99 recettes sur 112 ne disent rien : tout le reste du classement en dépend. |
| 2 | V25-02 | grave | robot-banc | 84 | facile (une ligne, `B/Carnet.kt` l. 248) | robot | Faux vert : le carnet dit « réussi » pour ce qui n'a pas été mesuré. Benjamin lit le carnet. |
| 3 | V25-03 | grave | son-moteur | 3 (2 styles) | difficile (mesurer avant de toucher) | appli | Seul défaut de son mesuré : risque de trous audio quand Structure est à l'écran pendant la lecture. |
| 4 | V25-05 | grave | tuto | 3 | moyenne | à trancher | Le texte du chapitre 2 parle d'une carte qui ne vient pas. |
| 5 | V25-06 | grave | guide | 1 | moyenne | à trancher | Étape Acid du guide jamais atteinte ; peut-être le robot. |
| 6 | V25-04 | moyen | robot-banc | 3 | facile | robot | La garde CPU transforme 3 recettes sans rapport en « échoué » ; à corriger avec V25-03 en tête pour ne pas cacher le vrai défaut. |
| 7 | V25-08 | moyen | interface-écran | 1 (chaque passage) | facile | à trancher | Deux touchers pour fermer la bienvenue. |
| 8 | V25-07 | gêne | robot-banc | 1 | facile | robot | Grande police jamais réglée. |

## 2. Lots possibles

### Lot R : robot du banc (zone `B/`, bentest) — 4 défauts

- Défauts : V25-01 (déjà ouvert au lot R), V25-02, V25-04, V25-07.
- Fichiers : `B/Remise.kt`, `B/InAppDriver.kt`, `B/RecetteReprise.kt`, `B/Carnet.kt`, `B/Garde.kt`, `B/Feux.kt`.
- Conseil : ajouter V25-02, V25-04 et V25-07 au lot R s'il est encore ouvert (mêmes fichiers bentest, un seul lot à la fois sur cette zone). Sinon, lot banc suivant.
- Test de fin : un rejeu BenStudio Test où les recettes après TUTOA-61 sont jugées, et où le compte « réussi » du carnet égale le compte « passé » du rapport.

### Lot son : charge CPU en lecture sur Structure (zone moteur `C/` + ligne du temps) — 1 défaut

- Défaut : V25-03.
- Fichiers : `C/Engine.cpp`, `C/Mixer.cpp`, `C/Effects.cpp`, `C/Sequencer.h` (à mesurer d'abord) ; `A/session/TimelineScreen.kt` si la mesure montre que le dessin de l'écran vole du temps au son.
- Première étape : `scripts/live-bench.sh` sur techno et acid_techno, avec le pire bloc et l'écart entre blocs ; rouge si pire bloc > 70 %.
- Trop petit pour un lot plein : à remplir avec les défauts son du tour 12.

### Lot tuto (zone tuto, un seul lot à la fois) — 1 défaut

- Défaut : V25-05.
- Fichiers : `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt`.
- À remplir avec les défauts tuto du tour 12.

### Lot guide (zone guide) — 1 défaut

- Défaut : V25-06.
- Fichiers : `A/guide/GuidePanel.kt`, `A/guide/GuideViewModel.kt`, `A/guide/GuideChecks.kt`.
- À remplir avec les défauts guide du tour 12.

### Lot accueil (zone onboarding) — 1 défaut

- Défaut : V25-08.
- Fichier : `A/onboarding/Welcome.kt`.
- À joindre au lot interface-écran du tour 12 qui touche l'accueil, ou à faire en lot de fin de liste (moins de 15 défauts ouverts).

## 3. Ordre conseillé

1. Lot R (robot) : sans lui, le prochain BenStudio Test ne mesure toujours que 13 recettes sur 112.
2. Après le lot R, rejouer BenStudio Test (voir `NON-MESURES.md` § 4) avant d'ouvrir des lots appli sur la seule base v25 : 99 recettes peuvent encore révéler des défauts.
3. Lots appli dans l'ordre son, tuto, guide, accueil, remplis avec le tour 12.

## Tour 12

En attente des deux `RAPPORT.md` : les défauts T12-xx seront rangés ici et les lots ci-dessus remplis.
