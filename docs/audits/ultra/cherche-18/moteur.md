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

### Passe 1, effets, morceau, pistes audio, pads (tests rouges joués)
- `ExtraEffects.cpp:82-126`, `DriveShaper.h:184-192` : « Type » de la distorsion tourné en jouant : crête 224 au lieu de 0,56. `testDistortionTypeTurnedHasNoBurst`
- `Effects.cpp:698-736` : « Douceur » de l'écrêteur : crête 1,57 au lieu de 0,9. `testClipperSoftnessTurnedHasNoBurst`
- `ExtraEffects.cpp:475-495` : « Arrêt de bande » relâché avant la fin : saut 0,43 (pas naturel 0,0145). `testTapeStopLetGoEarlyDoesNotClick`
- `LiveEffects.cpp:483-501,615-628` : « Frein » relâché tôt, clac à la reprise : 0,437 (0,016). `testBrakeLetGoEarlyDoesNotClick`
- `Effects.cpp:1346-1359`, `ExtraEffects.cpp:156-185` : auto-pan d'une mesure : +48 / −48 / 0 dB droite-gauche selon le moment de ▶. `testSlowAutoPanStartsOnTheSameSide`
- `Effects.cpp:425-464` : macro « Couleur » d'un côté à l'autre : saut 0,555. `testColourMacroAcrossTheMiddleDoesNotClick`
- `Effects.cpp:1361-`, `Engine.cpp:1435-1495` : bouton d'effet mené par une courbe : grésil −26 à −51 dB, volume −94, bouton immobile −102 à −133. `testEffectKnobCurvesHaveNoSteps`
- `StemPlayer.cpp:172-179,394-402,459-465` : piste coupée du morceau : 0,389 dans les 100 premières ms. `testMutedSongTrackIsSilentFromTheStart`
- `StemPlayer.cpp:356-392` : morceau posé sur un autre : saut 0,495. `testSongPieceOverAnotherDoesNotClick`
- `ClipLauncher.cpp:46-51,124-152` : pad « une fois » retapé, puis « Tout couper » et ■ : joue encore (0,40). `testStopAllSilencesARetappedOneShot`
- `AudioTracks.cpp:175,183-188` : prise décalée, ■ avant son début : elle éclate après l'arrêt (0,40). `testShiftedClipStaysSilentAfterStop`
- `AudioTracks.cpp:137-163` : ▶ au milieu d'une prise : saut plein. `testClipPickedUpInItsMiddleDoesNotClick`
- `AudioTracks.cpp:77,190` : tempo baissé sous une boucle : coupure sèche. `testLoopUnderALowerTempoDoesNotClick`
- `AudioTracks.cpp:96` : volume d'une prise : marche de 0,20. `testClipVolumeGlides`

### Passe 2 (tests rouges joués)
- `StemPlayer.cpp:318-326` : bout de morceau retiré en jouant : marche 0,50. `testSongPieceRemovedWhilePlayingDoesNotClick`
- `Track808.h` (`apply`, branche « fin ») : fin d'une note 808 chevauchée : un kick de trop (0,31). `testEndOfAnOverlapped808NoteIsNotAHit`
- `Engine.cpp:323-334` : piste retirée pendant qu'elle sonne : marche 0,248. `testTrackRemovedWhileItSoundsDoesNotClick`
- `SampleInstrument.cpp:255` : Fin, chute, tenue, gain tournés en jouant : 0,25 à 0,49. `testSampledSettingsTurnedDoNotClick`
- `Synth.cpp:123-235` : courbes du synthé en escalier (−29 à −40 dB). `testSynthKnobCurvesHaveNoSteps`
- `LivePadTake.spans` : « Tout couper » ne coupe pas les sons « une fois » dans la prise. `Cherche18MoteurPadsPriseTest`
- `PadBounce.kt:29-87` : son à 44,1 kHz trop court et trop aigu dans la prise ; boucle qui suit le tempo : non étirée. `Cherche18MoteurPrisesTest`
- `AudioEdits.kt:74-130` : passage refait, début gardé. `Cherche18MoteurPrisesTest`
- `Headphones.kt:26-46`, `AudioDecoder.kt:244-272` : sortie HDMI prise pour le haut-parleur ; 5.1 : voix à gauche. `Cherche18MoteurPrisesTest`
- `Challenge.kt:336`, `PcmPlayer.kt:19-53` : exemple muet à 44,1 kHz ; écoute qui continue casque débranché. `Cherche18MoteurEcouteTest`

### Passe 3 (prouvé, tests rouges)
- `Mixer.cpp:1163-1173`, `:577-587`, `:1140`, `:1202` : « Lancer réverbe / écho » pressé juste avant ▶, ou écrit au pas 0 d'une courbe, ne se referme jamais. `testThrowPressedBeforePlayLastsOneBeat` : fin de note encore 0,0783 à 4 s au lieu de 0.
- `Mixer.cpp:903-945` : le premier cran du « coupe-aigu » d'un retour change le filtre d'un coup. `testMixerSwitchesDoNotClick` : marche 0,4794 pour 0,0075 au naturel.
- `Mixer.cpp:447-456`, `:997-1005` : « Grave en mono sous » remis sur « Non » pendant la lecture claque. Même test : 0,1576 pour 0,0011.
