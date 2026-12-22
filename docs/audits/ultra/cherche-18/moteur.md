# CHERCHE-18, zone « moteur »

Code testé : même appli que `3d7ac8d15` (branche `eq/cherche-moteur`, partie de `3412c5719`). Rien n'est réparé ici.

Rejouer les tests rouges du moteur (hors de `CMakeLists.txt` exprès : ils sont rouges aujourd'hui), depuis la racine :

```
cmake -S engine/host-tests -B /tmp/ht -DCMAKE_BUILD_TYPE=Release && cmake --build /tmp/ht --target ps_core -j4
T=engine/third_party; g++ -std=gnu++20 -O1 -Wall -Wextra -Werror -include $T/daisysp_rand_override.h -Iengine/src/main/cpp/core \
  -isystem $T/DaisySP/Source -isystem $T/DaisySP/Source/Utility -isystem $T/libsamplerate/include -isystem $T/hiir \
  engine/host-tests/cherche18_moteur_main.cpp /tmp/ht/libps_core.a -o /tmp/c18 -lpthread && /tmp/c18
```

« Test » = nom dans `engine/host-tests/cherche18_moteur_tests.inc` (`/tmp/c18 <nom>` en joue un seul).

## Miettes (en cours)

- Piste retirée puis rendue : `Engine.cpp:325-335` (`allNotesOff` = relâchement, la piste coupée n'est plus rendue, la queue reste gelée). Rouge : `track_given_back_is_silent` (0,16 au retour).
- Pompe et kick décalé : `Engine.cpp:975-976` (événement posé sur la grille, sans `stepExtra_.offset`). Rouge : `pump_starts_with_the_shifted_kick`.

### Miettes, passe 1 (suite)
Rouges joués (`cherche18_moteur_tests.inc`) :
- note longue : garde la fin de l'ancien tempo (`NoteTrack.cpp:48,61-62`, `Engine.cpp:146-150`) ;
- arpège avec swing : une note de trop puis retard pour toujours (`InstrumentTrack.h:230-269`) ;
- 808 : la molette ne plie pas la note tenue (`Track808.h:64,126`) ; toutes les notes au-dessus de sol 4 (MIDI 67) sonnent à 400 Hz (`StudioVoices.h:161`) ;
- synthé avec Glide : relâcher la 2e touche coupe la 1re, encore tenue (`Synth.cpp:303-325`) ;
- 303 : une tape très brève reste tenue (`AcidTrack.cpp:140-180`).
Écartés, test vert : 808 refrappée (pas de clic), même touche du synthé refrappée plus doucement (pas de clic).
Mesuré, rouge à écrire : réglages d'effet en escalier sous une courbe (`Effects.cpp:1361`, `Engine.cpp:1467`).
Candidats lus, à prouver : Distorsion « Type », Écrêteur « Douceur », Arrêt de bande et Frein relâchés, Auto-pan lent, macro Couleur, queue de réverbe gelée ; stem coupé qui fuit au départ (`StemPlayer.cpp:394`), pad « une fois » impossible à couper (`ClipLauncher.cpp:46`), clip décalé après ■ (`AudioTracks.cpp:183`), clip parti en son milieu, bouts de stem qui se recouvrent ; côté appli : fréquence du fichier ignorée par `PadBounce.kt:39` et `RhythmViewModel.kt:2806`, « Tout couper » oublié dans la prise, `AudioEdits.kt:101`, `Headphones.kt:26`, `Challenge.kt:336`, `PcmPlayer.kt:19`, `LatencyViewModel.kt:58`.
