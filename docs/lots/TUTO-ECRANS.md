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
