# Balayage du tuto, code 0.22.1 (série 4)

- Code testé : 4e580df9 (même code de l'appli que la série 4). Outil : `scripts/bench/tuto-sweep.sh build/tuto-sweep`, 0 plantage (rc=0). Comptes bruts : `comptes.txt` à côté.
- Un outil de mesure, pas un siège : le balayage joue chaque étape par le même chemin que l'appli (`TutoPlay.play`) et lit l'écran.

## Combinaisons jouées

- Validation : 37 tutos × 2 niveaux (Facile et Pro) = 74 parcours, 1920 étapes jouées, 788 lignes.
- Textes : 6407 textes en 15 langues, 231 lignes.
- Écran : 32 combinaisons (tuto techno, ch. 3 ; langues fr, de, ja, hi, ar ; phone360 et foldable ; police 100, 130, 200 %), 8 en simple et 24 en pro. 24 jouées, 8 non jouées (le banc n'a pas pu ouvrir le chapitre : « amenée ratée », 4 simple, 4 pro, toutes sur phone360 à 200 %).

## Ce qui bloque

- Aucune étape jamais validée, aucune impasse, aucun plantage (familles `jamais-validee`, `impasse`, `plantage` : 0). Aucune combinaison ne bloque le parcours.
- Mais l'écran rend une étape injouable à l'œil : 21 combinaisons sur 24 au ch. 3 (techno) ont la grille cachée (voir graves).

## Graves par famille

| Famille | Simple (Facile) | Pro | Total |
|---|---|---|---|
| deja-fait-faux (« rien à toucher » alors que le travail a été défait) | 381 | 336 | 717 |
| velocite-non-verifiee (étape cochée avec les vélocités d'avant) | 9 | 30 | 39 |
| compte-faux (house ch. 12, « touche 4 cases » cochée à 1 sur 4) | 1 | 0 | 1 |
| grille-cachee (aucune case visible à l'arrivée, panneau replié) | 6 | 12 | 18 |
| consigne-depliee-cache-grille (après « Lire la suite », 0 case sur 8) | 0 | 3 | 3 |
| Total graves | 397 | 381 | 778 |

- Graves de validation : présents dans les 37 tutos (de techno 26 à acidcore 7), Facile et Pro à parts presque égales.
- Graves d'écran par langue : de 5, fr 5, ja 5, hi 4, ar 2. grille-cachee : à 200 % sur foldable (toutes langues), et sur phone360 même à 100 et 130 % en pro (de, fr, ja). consigne-depliee : foldable 130 % pro (de, fr, ja).
- Finitions : textes coupés à l'écran 29 (6 simple, 23 pro) ; consigne trop longue à 100 % 180 (10 simple, 170 pro) ; nom cité absent 51 (12 simple, 39 pro) ; deja-fait-faux sur étape sans geste 22 ; montre-moi-court 5 ; validée 1 sur n 3 ; 1 vélocité.

## Défauts connus encore visibles

- Les 717 deja-fait-faux, 39 vélocités et le compte-faux (maracas/Shaker du Drop 2) sont exactement ceux du balayage du tour 9 (`tour-9/balayage/rapport.md` : 717, 40, 1) : aucun n'est corrigé dans ce code. Le compte-faux est sur le Drop 2 de la house (voisin de U24, qu'aucun siège de la série 4 n'a revu).
- T4 (cases ou notes sous le panneau) et T2 (200 %) : encore là, par grille-cachee et consigne-depliee. Tour 9 : 26 et 6 ; ici 18 et 3, mais 8 combinaisons n'ont pas été jouées : la baisse n'est pas une preuve de mieux.
- Langue : 0 texte en français dans une autre langue, 0 traduction identique (famille 1 propre, comme au tour 9).

## Vérifié moi-même (3 chiffres)

- 788 lignes de validation : `wc -l validation.tsv` = 789 avec l'en-tête.
- 717 deja-fait-faux graves : compté par grep sur `validation.tsv` (381 Facile + 336 Pro).
- 32 combinaisons d'écran : 32 journaux dans `screen/` ; 18 grille-cachee recomptées par grep.
