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
