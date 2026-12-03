# Lot BANC-SONS (banc en direct et sons des packs)

- D1 fait : `LiveSongRecorder` installe les packs nommés par un style avant d'ouvrir son morceau (`BenchPackSounds.prepare`) : le banc ne joue plus le kit intégré. Test : `BenchPackSoundsTest`.
- D3 fait : avec `-Pbench.packs` (seul `rendre.sh` le passe), chaque FLAC des packs du style est donné tel que ffmpeg le décode (16 s au plus) ; les autres gardent le ton de `BenchFlac`. Deux plucks de deux packs : deux rendus, chacun l'empreinte de son fichier (`BenchPackSoundsTest`). Vérifié en direct sur boom_bap et trap (2/2 sans alerte, 2 min).
- D2 fait : `_packs.py` refuse un index fusionné auquel il manque un pack nommé par une recette (`tests/test_recipe_packs.py`). Les index publiés : sons-packs-4, -5 et -6 n'ont pas les sel_* ; -7, -9 et le catalogue les ont tous.
- D4 bloqué, hors des fichiers de la fiche. Avec les vrais packs, SonReelTest veut 146 sons : 40 à ajouter (sel_*, voix_adlib), 24 à retirer. La liste se régénère depuis `project-model/build/son-reel/default-sounds.txt`, avec les sha des packs. Elle passe avec deux changements :
  1. `defaultSoundsRelease` doit passer à `sons-packs-9`, une ligne hors du bloc : sons-packs-6 n'a aucun sel_*. Les 106 sons gardés ont le même sha.
  2. Le plafond de 3 Mo de `DefaultSoundsTest` doit monter : les 146 sons font 5 568 138 octets.
