# FIX-T144

| défaut | état | commits | preuve |
|---|---|---|---|
| 1. Fusion eq/restes-d (REV-275 en double) | fait | a1c65e3e | RestesD* (5), T14Tuto4*, MutedSongPlayTest verts ; 14 tuto.json valides |
| 2. BenchTutoAmeneeKitOfferTest[fr pro] : amenée techno:3 jamais venue | fait | 9a454f7e, vert | CI 1013 : `saw=-`, `tuto_chapters` absent 2 min : étape faite + tête du tuto cachée (gros texte) = seul « Étape suivante → », aucun « Chapitres ». Rouge T14Tuto4ChaptersOnStepDoneTest (24/24 cas sans chapitres) ; vert : « Chapitres » reste dans la ligne des étapes (fr, de, ar, ja ; 100, 130, 200 %) ; banc non touché |
| 3. RhythmHeadTutoTest#cellsInSightAt200[ar] : aucune case entière au-dessus du tuto | fait | 391e8cb1, d20c3eb1 | rouge sur a1c65e3e (ar seul ; de, fr, ja verts) : la ligne « 1 → » (grid_reading_dir) ajoutée à STEP_CELLS_HEAD devient la tête la plus proche, la ligne du tuto sort de l'écran et la 1re rangée reste sous le panneau  ; vert : RhythmHeadTutoTest (de, fr, ja, ar), T14Tuto4* et Tour9L4RtlGridTest verts |
