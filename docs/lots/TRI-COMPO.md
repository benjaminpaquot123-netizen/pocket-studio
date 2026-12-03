# TRI-COMPO : tri des rapports des compositeurs IA

Base lue : `ccr-80af1a1b-mn0wec` (tête du 2026-12-03). Rapports : tour 12 pro (code 547302ee9), tour 12 simple (547302ee9), tour 13 pro (b746c6beb), tour 13 simple (eb0e3a25b).
Les envies d'écoute de Benjamin (kick en rétro-techno, nappe d'intro en dubstep) ne sont pas comptées : elles vont à la prochaine vague de compositeurs.
Sigles : `M/` = `project-model/src/main/kotlin/com/pocketstudio/model`, `A/` = `app/src/main/java/com/pocketstudio/app`, `MT/` = `project-model/src/test/kotlin/com/pocketstudio/model`, `AT/` = `app/src/test/java/com/pocketstudio/app`.

## 1. Défauts encore à prendre

| n° | gravité | défaut | encore vrai ? | preuve fichier:ligne | phrase d'acceptation | fichiers | test |
|---|---|---|---|---|---|---|---|
| C1 | bloquant | Énergie 2 rend muettes l'intro, le break et l'outro (71 s de silence en Rétro techno) | oui | `M/PartIntents.kt:411-414` : à 2, batterie et toutes les pistes hors basse/nappes sont coupées, sans vérifier qu'il reste un son ; Rétro techno n'a ni nappe ni Acid (`M/StyleRecipes.kt:633`, `parts = Bass, Lead`) ; le bouton dit « 2 · + basse » (`A/session/PartSheet.kt:250`) | « Je baisse l'énergie d'une partie à 2 : elle reste audible (au moins un instrument joue), plus légère mais jamais muette ; si elle allait devenir muette, l'appli me le dit. » | `M/PartIntents.kt`, `A/session/PartSheet.kt` (message) | `MT/PartIntentsTest.kt` : nouveau cas « énergie 2 sur un morceau Rétro techno de l'assistant : au moins une piste avec des notes reste ouverte dans chaque partie » |
| C2 | grave | Acid 303 vide dans tout le morceau Rétro techno de l'assistant (0 note sur 24 parties) | oui | `M/StyleRecipes.kt:614-640` : la recette `retro_techno` n'a pas de `acid =` ; `M/StarterWizard.kt:764` : `withAcid` faux, la piste reste vide mais montrée | « Un morceau Rétro techno composé par l'assistant fait entendre sa ligne Acid dans au moins les grooves et les drops. » (ou, si le style n'en veut pas, la piste Acid vide n'est pas proposée) | `scripts/packs/recipes/techno.json` (puis `M/StyleRecipes.kt` régénéré, jamais à la main), `M/StarterWizard.kt` | `MT/StarterWizardTest.kt` : nouveau cas « Rétro techno : la ligne Acid a des notes dans les grooves et les drops » |
| C3 | gêne | Les pièces « mélange » d'une même partie ont chacune leur énergie (3 réglages pour un drop) | oui | `M/PartIntents.kt:404` : `withPartEnergy(index, …)` ne touche qu'une pièce ; `A/session/SessionScreen.kt:740` les montre comme des lignes à part | « Je règle l'énergie d'un drop une fois : toutes ses pièces suivent. » | `M/PartIntents.kt` | `MT/PartIntentsTest.kt` : nouveau cas « l'énergie d'une pièce mélange s'applique à toutes les pièces de la même partie » |
| C4 | gêne (CS-4) | Morceau trop découpé : 43 lignes, beaucoup de « mélange » d'une mesure, Intro dans l'ordre E, F, A, mot « mélange » obscur | oui | `A/session/SessionScreen.kt:740` : chaque pièce mélangée est une ligne avec « · mélange » | « La structure montre peu de parties, nommées clairement, dans l'ordre. » | `A/session/SessionScreen.kt`, `M/StarterWizard.kt` | nouveau `AT/session/SongRowsGroupedTest.kt` (les pièces d'une partie forment une seule ligne, lettres dans l'ordre) |
| C5 | gêne | Le « + » collé à « mesures 8 » double la partie (×2 · 16 mes.) au lieu d'ajouter une mesure | oui | `A/session/PartSheet.kt:264` : `+` envoie `PartIntent.Length(1)`, qui ajoute une reprise (`M/PartIntents.kt`, `lengthenPart`) | « Le + collé au nombre de mesures ajoute une mesure ; doubler la partie se fait par un bouton nommé "×2". » | `A/session/PartSheet.kt`, `M/PartIntents.kt` | `MT/PartIntentsTest.kt` (une mesure de plus) + nouveau `AT/session/PartSheetBarsPlusTest.kt` |
| C6 | gêne (CS-3) | Pas de Couplet dans la forme Dubstep : il faut renommer le Break (4 gestes) | probable (le nom existe, `M/Scenes.kt:51`, mais la forme Dubstep de l'assistant n'en propose pas) | `M/StyleRecipes.kt` (forme dubstep), `M/Scenes.kt:51` | « Je peux ajouter une partie Couplet à mon morceau Dubstep. » | `scripts/packs/recipes/bass.json` (puis `M/StyleRecipes.kt` régénéré) | `MT/StarterWizardTest.kt` : nouveau cas « Dubstep : une partie Couplet s'ajoute en un geste » |
| C7 | gêne (P-g12) | Le nom du projet ne se choisit pas à la création | oui (essai 1152085c annulé par ce6d31ee ; décision : demander le nom à la création) | `A/library/NewProjectPage.kt`, `A/library/ProjectsViewModel.kt` | « Je crée un morceau : l'appli me demande son nom, et c'est ce nom que je vois partout. » | `A/library/NewProjectPage.kt`, `A/library/ProjectsViewModel.kt` | nouveau `AT/library/NewProjectNameTest.kt` |
| C8 | gêne | « Joue dans » d'un effet propose encore les parties retirées du morceau | oui | `A/rhythm/RhythmViewModel.kt:8289` : `sceneLabels` = toutes les scènes (`allScenes`), même hors du morceau ; `A/mixer/EffectsBox.kt:215` les montre toutes | « La liste "Joue dans" ne montre que les parties présentes dans le morceau. » | `A/mixer/EffectsBox.kt`, `A/rhythm/RhythmViewModel.kt` (seulement `sceneLabels`) | nouveau `AT/mixer/PlaysInSongPartsTest.kt` |
| C9 | gêne (N2) | Après Partager → WAV, aucune preuve que le fichier est fait (ni nom, ni dossier) | oui | `A/export/ShareSheet.kt` : aucun texte de fin avec nom ou dossier ; `A/export/ExportService.kt:149,166` : la notification dit l'étape, pas l'endroit | « Après l'export, je vois sans chercher que mon fichier est prêt, son nom et le dossier où il est. » | `A/export/ShareSheet.kt`, `A/export/ExportService.kt` | nouveau `AT/export/ExportDoneShowsFileTest.kt` |
| C10 | gêne | Volume affiché « −7,5 » mais l'export mesure −10,2 LUFS | oui (le chiffre montré est la cible, pas la mesure) | `A/mixer/MasterLoudness.kt:101-105` : la puce dit la cible du style ; rien ne dit le niveau obtenu | « Le volume annoncé pour mon export est celui que mesure le fichier, à 1 LU près ; sinon l'appli dit l'écart. » | `A/mixer/MasterLoudness.kt`, `A/export/ExportService.kt` | `./scripts/host-tests.sh` : nouveau cas de rendu hors-ligne « export Techno à ±1 LU de sa cible » + `AT/mixer/MasterLoudnessTest.kt` |
| C11 | gêne | ▶ « le morceau » repart de la position courante, pas du début | à confirmer par le correcteur (hésitation du siège) | `A/ui/PlayStrip.kt` | « ▶ le morceau joue depuis le début, ▶ cette partie dit qu'elle boucle. » | `A/ui/PlayStrip.kt` | nouveau `AT/ui/PlaySongFromStartTest.kt` |
| C12 | gêne | ▶ « cette partie » boucle sans le dire | à confirmer (même zone que C11) | `A/ui/PlayStrip.kt` | (même phrase que C11) | `A/ui/PlayStrip.kt` | même test que C11 |
| C13 | gêne | Environ 10 s de silence après le fondu de fin à l'export | à mesurer (banc) | `M/StarterWizard.kt:2355` (coupe de fin) ; longueur d'export | « Mon export s'arrête au plus 2 s après la dernière note ou la fin du fondu. » | `A/export/ExportService.kt` | `./scripts/host-tests.sh` : nouveau cas « queue de silence ≤ 2 s » |
| C14 | à mesurer | 1 032 sauts > 0,5 aux drops (écrêteur), à confirmer à l'oreille | à mesurer | `scripts/live-bench.sh` (alerte saut) | « Aux drops, je n'entends ni craquement ni saut de niveau. » | aucun avant mesure | `./scripts/live-bench.sh` sur le morceau Rétro techno |

## 2. Défauts du banc (vus par les compositeurs)

| n° | gravité | défaut | encore vrai ? | preuve | phrase d'acceptation | fichiers | test |
|---|---|---|---|---|---|---|---|
| B1 | gêne | `real-projects.sh` ne joue que 60 s | à revérifier | `scripts/bench/real-projects.sh` | « Le banc joue le morceau entier. » | `scripts/bench/real-projects.sh` | `scripts/bench/selftest.sh` (nouveau cas durée) |
| B2 | gêne | `real-projects.sh` exige un chemin TOOLS absolu | à revérifier | idem | « Le banc accepte un chemin relatif. » | idem | idem |
| B3 | gêne | `human-replay.sh` refuse `PS_SKIP_SELFTEST` | à revérifier | `scripts/bench/human-replay.sh` | « Le rejeu se lance avec le self-test déjà fait. » | `scripts/bench/human-replay.sh` | `scripts/bench/selftest.sh` |
| B4 | grave | Rejeu qui diverge au geste n° 36 (acid au hasard) | à revérifier | idem | « Un rejeu refait exactement le même morceau. » | idem | rejeu double, même empreinte |
| B5 | grave | L'export du banc rend un son fixe à 277 Hz | à revérifier | export du banc | « L'export du banc rend le morceau, pas un son d'essai. » | `scripts/bench/` (export) | `scripts/bench/selftest.sh` |
| B6 | gêne | Projet pas sous `etat/` ; la copie de `etat` perd ses sons | à revérifier | `scripts/bench/` (état) | « La copie d'état rejoue avec tous ses sons. » | `scripts/bench/` (état) | `scripts/bench/selftest.sh` |
| B7 | gêne | Le m4a du banc est illisible | à revérifier | `scripts/bench/` (audio) | « Le fichier audio du banc s'ouvre et s'écoute. » | `scripts/bench/` (audio) | `scripts/bench/selftest.sh` |

## 3. Déjà réglés ou déjà en route (à ne pas rouvrir)

- Corrigés sur ccr (à constater par un testeur neuf) :
  - toast « Fait » sur les ⋮ : bb2282db (rouge 898d7b3b) ;
  - CS-8 et N1 (nombre de parties différent) : 83f84849 (rouge 8d7f8ffb) ;
  - CS-G1 (3 min) : 10305dfe (rouge 9177338d) ;
  - CS-G2 (Dubstep caché) : 04574088 et b158bcc1, puis 10305dfe ;
  - CS-9 : b5360c8c (rouge b0d2b323) ;
  - P-g15 : 9daa0a91 (rouge 3d3d4550).
- Constatés corrigés au tour 13 (b746c6beb) : P-G3 (énergie sans effet), P-G4 (mono), P-g10, P-g13, P-g14, P-g18. Entre 547302ee9 et b746c6beb, aucun commit de code (docs seulement) : pour P-G3 et P-G4, la différence vient de la mesure du tour 12, pas d'une correction.
- Tentés dans `eq/paquet-ss2` (91c770027, pas encore sur ccr ; FIX-SS3 en cours) : on attend son entrée, puis un testeur neuf.
  - P-G1 automation : 4fd2293c.
  - P-G2 Montée : 5d09f8d5.
  - P-g7, CS-5, CS-6, CS-7 : 6b4eeb36, a2398d01, 10727cea, 56dcb686.
  - P-g5 : 782c42d8. P-g6 : 0517115e. P-g8 : 53cadde7. P-g9 : 543e4dca.
  - P-g11 : 251997cb et b630a489. P-g16 : f2f1b4d5.
- Laissé : P-g17 (export lent), car l'effet n'est pas prouvé.

## 4. Découpage proposé (aucun fichier partagé entre deux lots)

- **Lot COMPO-MODELE** (zone : modèle du morceau et assistant, 7 défauts) : C1, C2, C3, C4, C5, C6, C7.
  - Fichiers : `M/PartIntents.kt`, `M/StarterWizard.kt`, `scripts/packs/recipes/techno.json`, `scripts/packs/recipes/bass.json`, `M/StyleRecipes.kt` (régénéré), `A/session/PartSheet.kt`, `A/session/SessionScreen.kt`, `A/library/NewProjectPage.kt`, `A/library/ProjectsViewModel.kt`, plus les tests cités.
  - Ne part qu'après l'entrée de `eq/paquet-ss2` et de FIX-SS3 (`PartSheet.kt` y est pris).
- **Lot COMPO-SORTIE** (zone : mixage, export, lecture, 7 défauts) : C8, C9, C10, C11, C12, C13, C14 (C14 : mesure d'abord, correction seulement si le banc confirme).
  - Fichiers : `A/mixer/EffectsBox.kt`, `A/rhythm/RhythmViewModel.kt` (seulement `sceneLabels`), `A/export/ShareSheet.kt`, `A/export/ExportService.kt`, `A/mixer/MasterLoudness.kt`, `A/ui/PlayStrip.kt`, plus les tests cités.
  - Peut partir tout de suite, si aucun lot ouvert ne tient ces fichiers (`scripts/bench/lots-ouverts.sh`).
- **Lot BANC-COMPO** (zone : banc, 7 défauts) : B1 à B7.
  - Fichiers : `scripts/bench/real-projects.sh`, `scripts/bench/human-replay.sh`, export, état et audio du banc sous `scripts/bench/`.
  - Chaque réparation se prouve par un test rouge puis vert dans `scripts/bench/selftest.sh`.
  - À faire avant la prochaine vague de compositeurs.

Les trois lots ont 7 défauts chacun, sous la cible de 8 à 15. On peut les garder ainsi : les zones sont nettes et aucun fichier n'est partagé. On peut aussi fusionner COMPO-MODELE avec ce que le testeur neuf de paquet-ss2 trouvera encore ouvert.
