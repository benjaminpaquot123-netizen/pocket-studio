# FIX-TE (CI 911 du paquet te, shard 3/6)

- Rouge sur 0dbd5996c : `LanguagesScanTest#screenReadsWhole` 7 rouges, tous `*_ar_2.0` (simple_song, simple_rhythm,
  simple_keys, simple_more, structure, sons, plus) : « المازورة 1/3 » lines cut (taller than its box).
- Cause : b6f35d510 (PlayStrip) a ramené la barre à 80 dp en arabe à 200 % ; le nom de la partie y prend 44 dp, la ligne
  de la mesure n'a plus que ~31 dp pour une ligne arabe de 44 dp.
