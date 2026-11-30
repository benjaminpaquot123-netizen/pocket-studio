# Balayage tuto (robot du banc) : 0.22.1

Code testé : `ccr-80af1a1b-mn0wec` à `f0727cfb1` (paquet tuto 0.22.1, CI 628 verte).
Outil : `scripts/bench/tuto-sweep.sh build/tuto-sweep` (avec --offline, 15 min, BUILD SUCCESSFUL).
Comparé au balayage du tour 9 (`docs/audits/ultra/sieges/tour-9/balayage/`, 2026-11-19).
Comptes bruts du script : `tuto-sweep-0.22.1/comptes.txt`.

## Graves avant → après : 790 → 79

| Famille | Avant | Après |
|---|---|---|
| deja-fait-faux (grave) | 717 | 16 |
| velocite-non-verifiee (grave) | 40 | 39 |
| compte-faux (grave) | 1 | 1 |
| grille-cachee (écran, grave) | 26 | 20 |
| consigne-depliee-cache-grille (écran, grave) | 6 | 3 |
| amenee-ratee (banc, pas une faute de l'appli) | 0 | 6 (neuf) |
| finitions : deja-fait-faux 22, montre-moi-court 5, validee-1-sur-n 3, velocite 1 | 31 | 31 |
| texte : trop-long-100 / nom-cite-absent | 188 / 53 | 180 / 51 |
| texte-coupe (écran) | 33 | 35 |
| textes en français / traduction identique | 0 | 0 |

## Ce qui a baissé
- « Déjà fait, rien à toucher » alors que l'étape n'est plus faite : 717 → 16 (la série 4, `takenBack`, a pris).
- Écran : sur téléphone 360 dp en Facile à 100 % et 130 %, la grille du ch. 3 de techno est de nouveau visible ;
  sur le pliable, plus de « Lire la suite » qui cache tout à 100 %.

## Ce qui reste (graves)
1. **deja-fait-faux, 16** : toutes sur l'étape « variation » des transitions (`changed:drums:Drop 2` / `Drop B`),
   house, deep_house, tech_house, speed_garage, afro_house, amapiano (Facile et Pro), jump_up, dubstep, neurofunk,
   jungle (Pro). Une seule cause : la règle `changed:` garde la coche quand le travail est repris.
2. **compte-faux, 1** : house Facile ch. 12, étape 3 « variation » : cochée après 1 case sur 4 (pad Shaker). Connu du tour 8.
3. **velocite-non-verifiee, 39** : étapes « fort / doux » cochées même avec les vélocités remises comme avant
   (ex. detroit ch. 2 hat_do, industrial_techno ch. 2 kick_do). Pas touché depuis le tour 9.
4. **Écran, techno ch. 3 (Le clap), 23** : grille invisible à 200 % (5 langues, pliable et téléphone), et en Pro sur
   téléphone 360 dp même à 100 % et 130 % (fr, de, ja) ; consigne dépliée qui couvre la grille sur le pliable à 130 %
   (fr, de, ja, Pro).

## Neuf
- Aucun défaut grave neuf de l'appli.
- 6 lignes « banc » : sur téléphone 360 dp à 200 %, le banc n'ouvre plus le chapitre (« le tuto n'est jamais venu » ou
  « tuto_chapters introuvable ») pour ar, de, fr, ja. Ces 6 cas étaient graves au tour 9 ; ils ne sont plus mesurés,
  donc la baisse des graves écran est en partie masquée. À réparer dans l'amenée du banc avant de compter ces cas.
