# Paquet 56 : verdict (2027-01-01)

**CI 1255 (id 53165813524) verte sur `03880b116d`, à sa deuxième tentative.** Les commits d'après sont des papiers seuls.

## CI
- Tentative 1 : tous les jobs verts sauf « Emulator smoke test » : `adb: device offline` pendant l'installation, avant le premier test. Une seule relance des jobs rouges : verte. Noté dans `INSTABLES.md`.
- Tests des neuf lots : 20 503, 0 rouge, 4 989 sautés par leurs propres réglages. BenStudio Test en entier : 93 classes, 713 tests, 0 rouge, 0 sauté.
- Les sept rouges de la CI 1254 sont verts.
- « Nightly real use », lancée par l'outil sur l'intégration `e4b5f289aa` : verte (passage 55).

## Porte large, sept morceaux verts
- Sur `02a2a24e4e` : `rejeux-1`. Sur `82f3512a14` : `filtres`. Sur `2414836895` : `traces`. Sur `03880b116d` : `prevol-modele`, `prevol-garde`, `prevol-classes`, `prevol-controles`. Entre ces têtes, seuls des papiers changent.
- `filtres` a été rouge une fois, puis vert au rejeu sur le même code : `RemixLeftThumbSeatTest#a2`, cause inconnue, noté dans `INSTABLES.md`.
- Balayage du tuto sur `02a2a24e4e` (même code) : 0 bloqué, 0 grave neuf ; 14 `texte-coupe`, 8 `deja-fait-faux`, 5 `nom-cite-absent`, comme avant.
- Juge : 1175 compté à la main sur `03880b116d`, 1174 dit par l'outil du verdict (référence de l'intégration : 1180). L'écart de 1 entre les deux n'est pas expliqué.

## Captures
- 973 périmées, autant qu'à la CI 1254, mêmes noms de fichiers. C'est le seul motif du code 1 et du mot « ROUGE » de `entree-paquet.sh --large`. Aucune réenregistrée.
- Trente images rendues diffèrent de la CI 1254. Vingt-six : quelques pixels à peine visibles, mesurés mais pas regardés un à un. Quatre changent de taille et ont été regardées (`learn_glossary_playing`, `simple_mix`, `simple_mix_drums`, `welcome`) : vues au format téléphone d'un côté, tablette de l'autre, rien de cassé. Explication probable, pas prouvée : deux tests écrivent le même fichier, le dernier gagne.

## Ce qui n'est pas vert
- 973 captures périmées.
- Défaut ancien et grave, ouvert : l'instrument gelé se tait quand la partie boucle après un seul temps touché (`endSongFollow`), lot REP-GEL à venir.
- Deux dettes impayées du juge : `a5e892bec3` (P-08), `fe1558db47` (P-57).
- Cause inconnue : `RemixLeftThumbSeatTest#a2`, `TutoJourneyPart1Test`. Cause lue, non réparée : `P57FermeSansMemoireTest`.
- File lente : 35 min pour la CI complète verte, selon l'outil, au-dessus du seuil de 30.
