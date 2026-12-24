# Paquet 50 : troisième train, répétition à blanc (lot TRAIN-3)

Branche d'essai `eq/train-3-essai`, partie de `ccr-80af1a1b-mn0wec` (`2eeb2d6538`). **Elle ne se fusionne jamais** : elle sert à trouver
conflits et rouges avant la vraie porte. Tête assemblée, code : `82b7b0099` (62 lots, aucune tête n'a bougé pendant l'essai).

## 1. Ordre d'entrée

Calculé avec `git merge-base --is-ancestor` : les indépendants d'abord, les empilés après ceux qu'ils contiennent.

| N° | Zone | Tête | Fusion d'essai |
|---|---|---|---|
| 1 | rep banc-lots | `424b0b65da` | `0f2cd237c` |
| 2 | c18t 11 | `2e976b3df` | `85c4184e6` |
| 3 | c18t 02 | `8990b1eaf` | `65b9adce6` |
| 4 | c18t 03 | `a24df7324` | `7b76d8060` |
| 5 | c18t 04 | `ddea3749f` | `b0c85ab39` |
| 6 | c18t 05 | `c09224b9f` | `56a1b903b` |
| 7 | c18t 06 | `8163963e1` | `0b2b0a5c3` |
| 8 | c18t 07 | `acdd3dfd6` | `b8e731a0e` |
| 9 | c18t 08 | `b4cab0817` | `0c054ed97` |
| 10 | c18t 09 | `33e93bf2b` | `39941d09d` |
| 11 | c18t 15 | `6a44655e9` | `fc0475782` |
| 12 | c18t 16 | `2e2e544a8` | `fa918dcb2` |
| 13 | c18t 17 | `8c0f39e46` | `21568d60b` |
| 14 | c18t 18 | `5cf21c4d8` | `15dacab79` |
| 15 | c18t 25 | `c976e9977` | `37d58ae10` |
| 16 | c18t 38 | `2b6e16fce` | `ddde9a20b` |
| 17 | c18t 58 | `da768d0f2` | `8b4b361e7` |
| 18 | c18t 60 | `ef19f79aa` | `515ff4ff2` |
| 19 | c18t 62 | `0c34af666` | `ecc3a4e31` |
| 20 | c18t 63 | `9ca86f82b` | `f7aa545a1` |
| 21 | c18t 12 | `2d79c5515` | `d975d927c` |
| 22 | c18t 14 | `b70069a1c` | `74bbe83e7` |
| 23 | c18t 30 | `911c1de3a` | `988578a2b` |
| 24 | c18t 36 | `54c709c74` | `b04898fd9` |
| 25 | c18t 59 | `c7a3dfb2c` | `9bdcc3c30` |
| 26 | c18t 61 | `fddb93bf2` | `31d36af59` |
| 27 | c18t 68 | `8f2ae8ced` | `2e5b97290` |
| 28 | c18t 73 | `e2d9836d2` | `a9879b20d` |
| 29 | c18t 93 | `52fab9109` | `dc13cf63b` |
| 30 | c18t 13 | `7f23caf37` | `5297c791f` |
| 31 | c18t 19 | `551bce716` | `3971dc3a3` |
| 32 | c18t 64 | `441e9b3ec` | `43bfa3447` |
| 33 | c18t 69 | `7fa4b5e74` | `2d7044a34` |
| 34 | c18t 65 | `dd1fba258` | `77ea3c125` |
| 35 | c18t 92 | `25cac421e` | `fbf1ae5ef` |
| 36 | c18t 20 | `17e78667a` | `18d87ecbd` |
| 37 | c18t 31 | `9d25b3b1b` | `cbd299a19` |
| 38 | c18t 39 | `139c323a3` | `54b786664` |
| 39 | c18t 40 | `41b3399d7` | `6a6946c91` |
| 40 | c18t 70 | `312ef071b` | `815ff1717` |
| 41 | c18t 46 | `eb5e1671b` | `a009f1d45` |
| 42 | c18t 48 | `25a7464d8` | `26ecd0273` |
| 43 | c18t 67 | `d68d5fe8a` | `a671b19ce` |
| 44 | c18t 21 | `f1a4dcbd2` | `42c571c15` |
| 45 | c18t 75 | `cda66a05d` | `223d5d2a5` |
| 46 | c18t 72 | `399969c40` | `892d86e28` |
| 47 | c18t 32 | `3dff0069d` | `dd4b9c753` |
| 48 | c18t 66 | `e7c2954be` | `5d631f379` |
| 49 | c18t 51 | `6963c5549` | `6a24ea9f4` |
| 50 | c18t 80 | `5fb5cf8e7` | `5c9508f13` |
| 51 | c18t 34 | `3d5611fe4` | `022138913` |
| 52 | c18t 55 | `3e5a6f781` | `b0f611578` |
| 53 | c18t n2 | `84295aa81` | `feac58b1a` |
| 54 | c18t 27 | `eb9f49e11` | `00b8098ea` |
| 55 | c18t 37 | `9d25d425e` | `c5b943e12` |
| 56 | c18t 26 | `afe07c6cb` | `0523f3512` |
| 57 | c18t n1 | `211d349c6` | `f0c245bb3` |
| 58 | c18t 33 | `6eb64e9fb` | `0983c006e` |
| 59 | c18t 53 | `af000d455` | `ac0555dac` |
| 60 | c18t 78 | `143d92790` | `2f2cd2810` |
| 61 | c18t 74 | `f952d23f1` | `38b4d0147` |
| 62 | c18t 50 | `ed0e31191` | `82b7b0099` |

- c18t-01 et c18t-10 sont déjà dans la base.
- 31 et 26 : 26 contient la tête de 31, donc 31 passe avant ou avec lui. La raison pour laquelle 31 ne peut pas entrer seul n'a pas été vérifiée.
- Douze têtes contiennent tout le reste : banc-lots, 11, 32, 33, n1, 74, n2, 78, 53, 65, 69, 50.
- Aucun commit des lots en vol, d'`ailleurs` ni de `doutes` dans les lots finis.
- `eq/c18t-ailleurs` et `eq/c18t-doutes` ne se fusionnent jamais.

## 2. Conflits

**Code : 2 distincts (3 arrêts).**

| Fichier | Lots | Résolution |
|---|---|---|
| `app/…/padlive/PadLiveScreen.kt`, vers les lignes 550 à 560 | 39 contre ce qui était entré ; le même revient à 74 | les deux gardés : `padWithRoom(height, room = NOTES_ROOM)` et `SOUNDS_LAND_MS = 300L`, une fois chacun |
| `app/…/remix/SongImportSheet.kt`, bouton « Mettre dans mon projet », vers la ligne 157 | n2 (AIL-42, plus de case libre) contre 11 (C18T-11, attendre les parties, passage en mesures) | les deux gardés : on attend les parties, puis `put(asked.copy(bricks = read.isNotEmpty() && partsWithoutBrick(project, read) == 0), read)` |

**Textes** : dans les catalogues `c18t_NN.json`, toujours un vide contre un rempli (le rempli gardé), jamais deux remplis. `I18n.kt` : liste des zones,
la plus longue gardée, 91 zones, chacune une fois. Contrôle sur la tête : 3184 JSON valides, aucune clé en double dans un fichier, aucune clé d'un lot perdue.
