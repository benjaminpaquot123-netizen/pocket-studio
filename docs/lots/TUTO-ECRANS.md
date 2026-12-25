# Lot TUTO-ECRANS (branche eq/tuto-ecrans)

| Défaut | État | Preuve |
|---|---|---|
| 1. Bulle « Clap · Encore 3 cases… » sur une ligne, sans mordre les cases (fr, ja, 360 dp, 200 %) | fait | rouge f255401a, vert b6f35d51 ; RhythmHeadTutoTest, T11M1ClapWordsWholeTest |
| 2. Au moins une case entière au-dessus du panneau du tuto (fr, ja, 360 dp, 200 %, Pro, techno ch. 3) | fait | rouge f255401a, vert b6f35d51 ; RhythmHeadTutoTest[fr, ja, de], T11G4PanelLeavesCellsTest |
| 3. Même chose en arabe | fait | rouge f255401a, vert b6f35d51 ; RhythmHeadTutoTest[ar] |
| 4. S-g21 : pastille de volume et export visent la cible du style du tuto | bloqué | il faut `ui/AppRoot.kt` (startTuto) ou `RhythmViewModel.kt` pour passer le style du tuto au mix : fichiers interdits |
| 5. P-g12 : un nouveau morceau demande son nom (proposé, modifiable) et le garde dans « Mes projets » | fait | rouge bab339fd, vert a411263b ; NewProjectNameTest, BenchRecetteTest |
| 6. « Simple ou Pro ? » après « J'apprends » sans grand vide sombre | fait | rouge 82b1c908, vert 44a51a0a ; ModeStepCenteredTest, capture nav/mode_step_learn.png |

Notes
- Le nom du morceau : une ligne « Nom du morceau : … ✎ » ouvre une petite fenêtre (un champ dans la liste bloquait le défilement du banc).
- RhythmHeadTutoTest[de] : une fois sur trois, l'amenée n'a pas ouvert la liste des chapitres quand il tournait avec beaucoup d'autres tests. Seul, il est vert. À surveiller.
- Auto-test du banc : vert (382 verts, 0 rouge, 166 sautés).
- Relecture neuve : rien de grave. Corrigé : le nom demandé n'est plus gardé que 1 minute (avant : 10), pour qu'une création ratée ne le passe pas à la suivante. Le nom proposé est aussi gardé après un redémarrage de l'écran.
- Reste, mineur :
  - « Nom du morceau : » a ses deux-points à la française dans toutes les langues. Il faudrait une nouvelle clé « %s », absente des 14 langues.
  - Pour « Fais-moi un morceau », « J'apprends », les styles en une touche et les rythmes de départ, la ligne du nom n'est pas appliquée : un nom tapé à la main est ignoré, et le nom proposé non plus (le morceau prend le nom du style ou du rythme de départ).
  - À 200 %, les flèches du tuto ne gardent que leurs icônes.
  - « Simple ou Pro ? » est maintenant centré au lieu d'être en bas.
- Balayage du tuto (`scripts/bench/tuto-sweep.sh`) :
  - Après : 0 grave, 5 finitions (texte coupé, ar foldable 200 %), 9 « banc : amenée ratée » (« le tuto repris n'est jamais venu »).
  - Avant (même balayage sur l'ancien code) : 1 grave (grille cachée, ar phone360 200 %), 9 finitions, les mêmes 9 amenées ratées. Ces 9 viennent du banc, pas de ce lot.
  - Bilan : 0 grave neuf, 1 grave en moins.
