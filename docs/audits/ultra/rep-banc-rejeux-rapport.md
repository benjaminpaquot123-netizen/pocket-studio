# REP-BANC-REJEUX : un seul self-test pour tous les rejeux (rapport)

Fiche : `docs/lots/REP-BANC-REJEUX.md`. Branche : `eq/rep-banc-rejeux`. Rien n'est « corrigé » : tout ce qui suit est « tenté », à constater par un testeur neuf.

## Défauts

- **R2** (`docs/audits/ultra/METHODE-RAPIDE.md`), tenté : `rejeu-defauts.sh` joue les 13 rejeux derrière un seul self-test, dont le tampon nomme les 13 dossiers (options, gestes et oracle). Rouge 0d4306504 (29 rouges sur l'ancien script, 3 self-tests au lieu d'un), vert 34ed5c075. Relecture : rouges 134ccd845 et 6a209eacb, verts c06aaffad, 8c29abf50 et 67c08ce02.
- Refus : tampon d'un autre lot, d'un autre commit, d'un code changé, effacé, ou qui ne nomme pas un dossier tel qu'il est. Le contrôle se fait avant et après chaque série ; un rejeu du dépôt corrigé en cours de route est refusé aussi.
- Self-test rouge : aucun rejeu joué, code 1, la raison est dite.

## Mesures

Commande `scripts/bench/rejeu-defauts.sh` sans argument (les 13 rejeux), en vrai, chaque fois dans une copie neuve du dépôt, l'une après l'autre sur la même machine.

| | Code | Self-tests | Durée | Verdicts |
|---|---|---|---|---|
| Avant | 83d7d44eb | 3 | 81 min 20 s | 13 « oracle tenu » |
| Après | 67c08ce02 | 1 (415 verts, 0 rouge, 192 sautés ; 13 dossiers nommés) | 30 min 41 s | 13 « oracle tenu », liste identique |

L'« avant » est un peu gonflé : mes tests courts et les contrôles rapides ont tourné à côté, surtout pendant ses deux premiers self-tests. Son troisième, sans rien à côté, a pris environ 25 minutes avec son rejeu.

## Trouvé en route

- Réparé, même fichier : un siège sans journal arrêtait la commande et taisait les verdicts des rejeux suivants.
- Réparé, même fichier : le `start.txt` gardé d'un rejeu nommait un dossier temporaire déjà effacé.
- Limite d'avant : du code de l'appli changé pendant la dernière série n'est pas vu ; avant chaque série, il l'est.
- Reste : un tampon vidé (pas effacé) et un geste changé, tous deux pendant la dernière série, passent. Il faut deux gestes volontaires dans un dossier temporaire privé.
- Changement voulu : un nom de rejeu qui sort du dossier (« ../… ») est refusé ; aucun script n'appelle ainsi.
- Non pris, hors de la fiche : la description à `scripts/bench/test_ultra_bench.py:3475` dit encore « its first batch's self-test ».

## Tests et chemins

tests: aucun : lot du banc seul (scripts et leur test), aucun code de l'appli ni test Gradle changé ; banc : `scripts/bench/test_rejeu_defauts.sh`, `scripts/bench/test_selftest_couvre.sh`, `scripts/bench/selftest.sh`

fichiers: scripts/bench/rejeu-defauts.sh, scripts/bench/selftest.sh, scripts/bench/test_selftest_couvre.sh, scripts/bench/test_rejeu_defauts.sh

chemin: banc, siège joué depuis ses commandes, fin écrite dans fin.txt | test: BenchTour1Test#nothingChangesIgnoresLooksAndLongWork
chemin: banc, siège rejoué depuis les commandes d'un autre siège, verdict du rejeu | test: BenchReplayReadableTest#aMovedButtonIsSaidInTheVerdict
