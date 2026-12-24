# REP-BANC-LOTS : relecture

relu : bf8b225c1bf35ff713627ff17336e43f38ab0c52

Douzième relecture, par un sous-agent neuf, sur le complément du chef : un changement que la base tient déjà sous un autre sha (af5a5306c → bf8b225c1). Le même relecteur a relu les deux corrections que ses constats ont demandées. Il a joué environ 4 100 tirages au hasard, l'ancien script contre le neuf, et des cas montés à la main. La onzième relecture (74ae2dc53) portait sur tout le script ; ses constats restent valables, voir plus bas.

## Constats de la douzième relecture
1. **Moyen, neuf : corrigé** (883ea3bd2 → 56b8f94af). Un relais qui défait une ligne de son prédécesseur, quand la base tient déjà cette ligne par cherry-pick, était accepté ; selon l'ordre d'entrée, la ligne disparaissait sans conflit. L'outil essaie maintenant les deux ordres.
2. **Moyen, neuf : corrigé** (da77025ab → 2b79e4c60). Le même trou restait ouvert quand un troisième lot ouvert portait le commit partagé.
3. **Moyen, ancien, limite écrite au rapport.** Un relais défait un commit partagé dans un fichier où l'un des deux lots n'a rien d'autre : accepté avant comme après pour ce fichier ; si la base en tient une copie, le résultat dépend de l'ordre d'entrée.
4. **Mineur, rapport, non repris** : « accepté avant comme après » (constat 3) est vrai fichier par fichier. Une paire que l'ancien refusait pour un autre fichier peut maintenant passer avec cette limite.
5. **Mineur, faux refus restant** : la base a renommé le fichier après avoir reçu la copie. Prudent, sans danger.

Pas vérifié par le relecteur : les temps, les vraies branches c18t (mesurés par l'équipe, voir le rapport), une panne de git provoquée dans l'essai des deux ordres, `--libres` et `--depuis`.

## Constats de la onzième relecture, toujours ouverts
Les numéros de ligne sont ceux de 74ae2dc53. L'en-tête du script et les phrases du rapport qu'elle disait inexactes ont été repris depuis.
1. **Moyen, neuf, limite écrite.** Le même bloc retiré d'un fichier par les deux lots, puis rangé ailleurs par chacun : accepté, le bloc existe deux fois après la fusion et git ne dit rien. L'ancien refusait. Avis du relecteur : c'est le constat le plus proche d'un grave ; gardé en moyen parce qu'il faut deux fiches qui demandent le même déplacement, à la ligne près, et que la fiche dit d'ignorer un même patch-id de fichier. « Si le chef juge ce cas plausible chez lui, sa définition en fait un grave. »
2. **Moyen, neuf.** Un fichier supprimé en entier par les deux peut encore passer si l'un le découpe et l'autre le range dans un fichier que les deux touchent déjà par une copie, sans autre fichier à lui (lignes 441-442) : texte en double. Le rapport disait le contraire : corrigé après la relecture (74ae2dc53). L'en-tête du script (lignes 17-18) ne dit pas cette exception.
3. **Moyen, faux refus restant.** Une simple suppression recopiée est refusée dès que chaque lot a un autre fichier à lui (l'ancien refusait aussi). La première phrase d'acceptation n'est pas tenue dans ce cas ; prudent, sans danger.
4. **Moyen, neuf** (trouvé au complément). Le commit recopié supprime un fichier et en crée un autre sans rapport : l'outil le prend pour un renommage (lignes 448-456). Si chaque lot remet ensuite le texte supprimé en morceaux dans ses propres fichiers, c'est accepté, texte en double ; l'ancien refusait. Même famille que 1 et 2, plus rare.
5. **Mineur, ancien.** Un fichier dont le nom commence par « commit » suivi d'une espace n'est jamais vu (ligne 115).
6. **Mineur, ancien, limite écrite.** `comm` en panne donne « aucun fichier commun ».

Pas vérifié par le relecteur : les temps, les vraies branches c18t, le clone superficiel, les pannes d'`awk`, `sort`, `grep` et `sed` ; `--libres` et `--depuis` seulement par le test et la lecture.

## Contrôles joués par l'équipe, tous sur bf8b225c1
| Contrôle | Résultat |
|---|---|
| `scripts/bench/selftest.sh` | 401 verts, 0 rouge, 0 en quarantaine, 168 sautés |
| `scripts/bench/test_pre_vol.sh` | 141 verts, 0 rouge |
| `scripts/ci/controles-rapides.sh` | tout est vert |
| `scripts/bench/test_lots_ouverts.sh` | 166 verts, 0 rouge |

Verdict : 0 bloquant, 0 grave
