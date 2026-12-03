# FIX-TE (CI 911 du paquet te, shard 3/6)

- Rouge sur 0dbd5996c : `LanguagesScanTest#screenReadsWhole` 7 rouges, tous `*_ar_2.0` (simple_song, simple_rhythm,
  simple_keys, simple_more, structure, sons, plus) : « المازورة 1/3 » lines cut (taller than its box).
- Cause : b6f35d510 (PlayStrip) a ramené la barre à 80 dp en arabe à 200 % ; le nom de la partie y prend 44 dp, la ligne
  de la mesure n'a plus que ~31 dp pour une ligne arabe de 44 dp.
- Correction (PlayStrip.kt seul) : la ligne de la mesure doit tenir aussi en hauteur ; sinon les mêmes mots une taille
  plus petite (jusqu'à 7 sp), avant les seuls chiffres. Hauteur de la barre inchangée (96 dp essayé : plus aucune case
  entière au-dessus du tuto en arabe, RhythmHeadTutoTest[ar] rouge).
- Verts : LanguagesScanTest 110/110, RhythmHeadTutoTest 4/4 (+4 drive sautés : banc seul), ModeStepCenteredTest 3/3,
  NewProjectNameTest 3/3.
