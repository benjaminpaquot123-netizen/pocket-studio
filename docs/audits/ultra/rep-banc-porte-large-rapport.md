# REP-BANC-PORTE-LARGE : la porte d'un paquet sur plusieurs machines (rapport)

Fiche : `docs/lots/REP-BANC-PORTE-LARGE.md`. Branche : `eq/rep-banc-porte-large`. Rien n'est « corrigé » : tout ce qui suit est « tenté », à constater par un testeur neuf.

## Comment ça marche

1. `scripts/bench/porte-paquet.sh --large <paquet> <tour-N> <zones…>` fusionne les zones, écrit la fiche du paquet et pousse sa tête sur `eq/…`. Rien n'est joué.
2. Sur chaque machine, à partir de cette tête : `scripts/bench/entree-paquet.sh --morceau <nom> <paquet>`. Le tampon part tout seul sur `eq/porte/<paquet>/<morceau>`, vert ou rouge.
3. `scripts/bench/entree-paquet.sh --large <paquet>` relit les tampons. Tout vert sur le même code : la suite d'aujourd'hui (CI du paquet). Sinon : « REFUSÉ », avec une ligne par morceau manquant, rouge ou joué sur un autre code.

Morceaux : `rejeux-1` (puis `rejeux-2`… au-delà de 18 rejeux), `filtres`, `traces`, `prevol-garde`, `prevol-modele`, `prevol-classes`, `prevol-controles`.

## Défauts

Phrases de la fiche, toutes tentées, chacune avec son test dans `scripts/bench/test_porte_large.py` (classes `Sentence1` à `Sentence7`) :

- 1 : rouge 2835bbcc5, vert 2db1cbcdf.
- 2 à 7 : rouge 492eab5e5, vert 1d95b8c99.
- Suites des relectures : rouges e724dae8f, 6f7fbc289, 89f9f7618, 39fd87c7a, 8d24cab61 et 78eef20e6d ; verts e583d9973, 11c4a4034, 35dabfe66, 814ca928f, df247fe0f et 98bf1b3808. Trois réglages de 814ca928f n'ont pas de test à eux : effacement impossible des anciens résultats, un document de plus lu par le self-test, charge du self-test dite par l'entrée.

## Mesures : l'essai réel

Tête du paquet 42 (déjà entré), trois clones d'une même machine (4 cœurs) à la place de trois machines, morceaux joués l'un après l'autre.

| Morceau | Clone | Verdict | Durée |
|---|---|---|---|
| rejeux-1 (le plus long) | m1 | vert | 41 min 34 s |
| filtres | m2 | vert | 5 min 41 s |
| prevol-garde | m3 | vert | 11 min 16 s |
| prevol-modele | m3 | vert | 6 min 40 s |
| prevol-classes | m3 | rouge, 18 tests | 22 min 42 s |
| traces | m1 | vert, traces déjà dans la tête, gardées | 29 s |
| prevol-controles | m3 | rouge | 13 min 15 s, puis 13 min 45 s |
| entrée `--large` | m1 | « REFUSÉ », les deux rouges nommés avec leur commit | 4 s |

Bout à bout : 102 min. Sur trois machines, par calcul et non mesuré : environ 56 min (42 min de rejeux et de traces, pendant lesquels le reste tient sur les deux autres machines, puis 14 min de contrôles). `rejeux-1` est gonflé : des tests et une relecture tournaient à côté.

Les deux rouges ne viennent pas de ce lot :

- `prevol-classes` : 17 parcours `TutoJourneyPart1/2/3Test` et `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`. Ce sont les 18 rouges de la CI de ce paquet, déjà notés dans `EN-COURS.md` (08:30Z et 08:37Z) et confiés à REP-CI-42.
- `prevol-controles`, premier passage : mon faux dépôt distant était un clone incomplet, sa garde ne pouvait pas le lire. Réparé. Second passage : la garde du marbre voit une ligne de `CLAUDE.md` changée sans être citée dans `docs/DECISIONS.md` ; elle est arrivée avec les documents de l'intégration que j'ai fusionnés dans la tête d'essai, comparés à une base d'essai plus ancienne.

Gradle, vérifié en vrai sur un petit test du modèle : relancé tel quel, il répond `UP-TO-DATE` ; anciens résultats effacés, il répond `FROM-CACHE` ; effacés et cache coupé (ce que fait un morceau), il rejoue.

## Ce que l'essai ne prouve pas

- Une entrée toute verte n'a été vue qu'en dépôt jouet. En vrai, seulement le refus.
- L'ouverture `--large` (fusion des zones) aussi : en jouet seulement.
- L'étape GitHub de l'entrée a parlé à un faux GitHub : aucune CI n'a été lancée.
- Les traces étaient déjà dans la tête : leur vraie durée n'est pas mesurée.
- L'essai a joué une version de mes scripts d'avant les quatre dernières corrections (35dabfe66, 814ca928f, df247fe0f et 98bf1b3808).

## Limites

- `docs/lots` est lu en entier par des tests : une fiche changée pendant une porte renvoie les filtres et les trois morceaux Gradle du pré-vol. Le geler pendant une porte.
- La liste des documents lus par le self-test (`SELFTEST_READS`) est tenue à la main. `docs/audits/ultra/corrections.tsv` en est exclu exprès.
- Des traces gardées ne sont pas refaites après une correction du code ; l'entrée le dit.
- `GRADLE_OPTS` et `JAVA_TOOL_OPTIONS` de la machine ne sont pas filtrés.
- Une machine tuée net, ou arrêtée au clavier, pendant les traces laisse son atelier à remettre en ordre. Un arrêt demandé remet l'atelier à la tête du paquet, sauf s'il tombe entre l'écriture de `docs/DECISIONS.md` (et des autres fichiers calculés du portail) et le commit des traces : il faut alors remettre l'atelier à la main, et le rejeu le refuse tant que ce n'est pas fait. Jamais un faux vert.
- L'effacement des anciens résultats se fait avant le verrou de Gradle : un seul morceau Gradle à la fois par atelier.

- Un document dont le nom porte des guillemets est pris pour du code (faux refus, jamais un faux vert) ; aucun nom de ce genre dans le dépôt.
- Un document changé puis remis tel quel pendant un morceau n'est pas vu : la comparaison se fait à la fin.
- Des fichiers de traces écrits à la main sous `docs/audits/ultra/portail/` par un commit direct ne sont pas signalés (lu, pas prouvé ; il faut le faire exprès).

## Trouvé en route, non pris

- Lu, pas prouvé : `porte-paquet.sh` sans option, quand des traces sont rouges après une zone verte, semble laisser l'atelier coincé (déjà ainsi avant ce lot). Elle ne voit pas non plus un rejeu retiré par un commit direct.
- Meilleure voie pour les documents lus par les tests : les déclarer en entrées des tâches Gradle (autre lot, fichiers `build.gradle.kts`).

## Règle d'usage proposée

« Porte large (`scripts/bench/porte-paquet.sh --large`, puis `entree-paquet.sh --morceau` et `--large`) : dès trois discussions libres, la porte d'un paquet se joue sur trois machines. Machine 1 : `rejeux-1`, puis `traces`. Machine 2 : `filtres`, `prevol-garde`, `prevol-modele`. Machine 3 : `prevol-classes`, puis, une fois les traces poussées, `prevol-controles` sur la tête finale. Un seul morceau à la fois par machine. Au-delà de 18 rejeux, une machine de plus par morceau `rejeux-N`. Personne ne recopie un verdict : seul `entree-paquet.sh --large` dit vert. Pendant une porte, `docs/lots` est gelé. Tout commit de code direct dans le paquet, et tout rejeu retiré ou changé, a sa ligne « correction: <sha> <raison> » dans la fiche du paquet. Une zone réparée après un rouge revient par `porte-paquet.sh --large <paquet> <tour-N> <zone>`, puis on rejoue les morceaux que l'entrée nomme. »

## Tests et chemins

tests: aucun : lot du banc seul (scripts et leur test), aucun code de l'appli ni test Gradle changé ; banc : `scripts/bench/test_porte_large.py`, `scripts/bench/test_porte_paquet.py`, `scripts/bench/test_entree_paquet.py`, `scripts/bench/selftest.sh`

fichiers: scripts/bench/entree-paquet.sh, scripts/bench/porte-paquet.sh, scripts/bench/tampon.sh, scripts/bench/test_entree_paquet.py, scripts/bench/test_porte_paquet.py, scripts/bench/test_porte_large.py

chemin: banc, siège joué depuis ses commandes, fin écrite dans fin.txt | test: BenchTour1Test#nothingChangesIgnoresLooksAndLongWork

## Contrôles finaux

Joués sur 92e7db198 (même code que 98bf1b3808, plus la fusion de l'intégration du moment) :
- `controles-rapides.sh` : vert, 12 min 16.
- `selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés, 37 min 49.
- `test_porte_paquet.py` 21/21, `test_porte_large.py` 68/68, `test_entree_paquet.py` 26/26.

Une fusion de l'intégration est venue après : dans `scripts/`, elle ne change que `garde-integration.sh`. Self-test et suites non rejoués après elle.
