# REP-BANC-LOTS : relecture

relu : 74ae2dc53c586676fa3fea7784eb15d45f9f0a68

Onzième relecture, par un sous-agent neuf ; les dix premières ont mené aux corrections listées dans le rapport. Le code a été lu sur af5a5306c ; depuis, seul le rapport a changé (0cd4605b3, 74ae2dc53), et le même relecteur a relu ces changements. Le relecteur a lu le script en entier, monté une trentaine de petits dépôts, comparé l'ancien et le neuf, joué 1 300 tirages au hasard et mis git et python3 en panne exprès. Sur 648 acceptations tirées : 1 texte en double sans avertissement (constat 1), aucune ligne perdue ni revenue.

## Constats
1. **Moyen, neuf, limite écrite.** Le même bloc retiré d'un fichier par les deux lots, puis rangé ailleurs par chacun : accepté, le bloc existe deux fois après la fusion et git ne dit rien. L'ancien refusait. Avis du relecteur : c'est le constat le plus proche d'un grave ; gardé en moyen parce qu'il faut deux fiches qui demandent le même déplacement, à la ligne près, et que la fiche dit d'ignorer un même patch-id de fichier. « Si le chef juge ce cas plausible chez lui, sa définition en fait un grave. »
2. **Moyen, neuf.** Un fichier supprimé en entier par les deux peut encore passer si l'un le découpe et l'autre le range dans un fichier que les deux touchent déjà par une copie, sans autre fichier à lui (lignes 441-442) : texte en double. Le rapport disait le contraire : corrigé après la relecture (74ae2dc53). L'en-tête du script (lignes 17-18) ne dit pas cette exception.
3. **Moyen, faux refus restant.** Une simple suppression recopiée est refusée dès que chaque lot a un autre fichier à lui (l'ancien refusait aussi). La première phrase d'acceptation n'est pas tenue dans ce cas ; prudent, sans danger.
4. **Moyen, neuf** (trouvé au complément). Le commit recopié supprime un fichier et en crée un autre sans rapport : l'outil le prend pour un renommage (lignes 448-456). Si chaque lot remet ensuite le texte supprimé en morceaux dans ses propres fichiers, c'est accepté, texte en double ; l'ancien refusait. Même famille que 1 et 2, plus rare.
5. **Mineur, ancien.** Un fichier dont le nom commence par « commit » suivi d'une espace n'est jamais vu (ligne 115).
6. **Mineur, ancien, limite écrite.** `comm` en panne donne « aucun fichier commun ».

Pas vérifié par le relecteur : les temps, les vraies branches c18t, le clone superficiel, les pannes d'`awk`, `sort`, `grep` et `sed` ; `--libres` et `--depuis` seulement par le test et la lecture.

## Phrases du rapport à corriger (le rapport est resté tel que relu)
- « l'en-tête dit « toujours », c'est trop sévère » : faux, l'en-tête a raison ; une copie déjà entrée dans la base est parfois acceptée, parfois refusée.
- « Si le fichier entier disparaît, c'est refusé, sauf… » : il y a deux exceptions connues, les constats 2 et 4 ; de même « un même commit entier le renomme » veut dire « le supprime et crée un autre fichier ».
- « environ 200 lignes de plus » : faux, environ 300 (202 avant, 499 après).
- L'en-tête du script (lignes 17-18) promet trop de la même façon : texte à reprendre au prochain passage dans ce script.

## Contrôles joués par l'équipe
| Contrôle | Commit | Résultat |
|---|---|---|
| `scripts/bench/selftest.sh` | 0cd4605b3 (même code) | 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (tous « only with -Phuman.dir ») |
| `scripts/bench/test_pre_vol.sh` | 74ae2dc53 | 141 verts, 0 rouge |
| `scripts/ci/controles-rapides.sh` | 74ae2dc53 | tout est vert |
| `scripts/bench/test_lots_ouverts.sh` | 74ae2dc53 | 149 verts, 0 rouge |

Verdict : 0 bloquant, 0 grave
