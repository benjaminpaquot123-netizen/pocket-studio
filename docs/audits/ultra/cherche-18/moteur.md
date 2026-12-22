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
Un défaut du moteur a son test dans ce `.inc` ; un défaut côté appli l'a dans `app/src/test/java/com/pocketstudio/app/audio/` (`scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests '*Cherche18Moteur*'`).

Relu par trois relecteurs neufs : ils ont rejoué les tests du moteur et relu le chemin dans l'appli. Les tests ont ensuite été rejoués après nettoyage : 27 du moteur sur 27 et 8 côté appli sur 8 sont rouges. **Ce que ces tests ne montrent pas** : ils jouent le moteur ou la fonction en cause, pas l'écran. Les gestes sont lus dans le code, aucun n'a été joué sur un téléphone.

**Avant d'intégrer cette branche** : les deux classes `Cherche18Moteur*Test` sont rouges et entreraient dans la CI. Les laisser dehors ; C18-MOTEUR-4 les apporte avec leur réparation. Le reste peut entrer : documents, `.inc` et son lanceur, que `CMakeLists.txt` ne compile pas.

Chemins : moteur = `engine/src/main/cpp/core/` ; `RhythmViewModel.kt` = `app/src/main/java/com/pocketstudio/app/rhythm/` ; autres fichiers Kotlin = `audio/`, `padlive/` ou `library/` du même paquet. Marches et crêtes : 1,0 = pleine échelle.

## Pistes, notes et synthé (lot `C18-MOTEUR-1`)

### C18-moteur-01 (gêne) Une piste rendue revient avec un vieux bout de note
- Écran et gestes : Rythme, ▶ ; supprimer une piste qui sonne, puis « Annuler ».
- On constate : la fin de l'ancienne note ressort toute seule (0,41 avant, 0 pendant, 0,16 au retour).
- Cause : `Engine.cpp:323-334` : la piste est relâchée mais plus calculée, sa queue reste gelée.
- Acceptation : « Quand j'annule la suppression d'une piste, je n'entends que ses notes à venir, jamais un reste d'avant. »
- Test rouge : `cherche18_moteur_tests.inc#testTrackGivenBackIsSilent`

### C18-moteur-02 (gêne) Une piste supprimée pendant qu'elle sonne claque
- Écran et gestes : Rythme, ▶ ; supprimer une piste au milieu d'une note.
- On constate : un clac (marche de 0,248, la note seule 0,028).
- Cause : `Engine.cpp:323-334`.
- Acceptation : « Quand je supprime une piste pendant la lecture, son son s'éteint sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testTrackRemovedWhileItSoundsDoesNotClick`

### C18-moteur-03 (gêne) La pompe part à côté du kick décalé
- Écran et gestes : Rythme › « Décalage du coup » sur le kick, Pompe sur « Les coups de la grille » (réglage de départ).
- On constate : la musique se creuse sur la grille, pas quand le kick frappe.
- Cause : `Engine.cpp:975-976` : l'événement ignore le décalage du pas.
- Acceptation : « Quand je décale le kick, la pompe se creuse exactement avec lui. »
- Test rouge : `cherche18_moteur_tests.inc#testPumpStartsWithTheShiftedKick`

### C18-moteur-04 (détail) Une note longue garde l'ancien tempo
- Écran et gestes : Piano roll, note longue, ▶ ; changer le tempo pendant qu'elle sonne.
- On constate : elle s'arrête trop tôt ou trop tard sur la grille.
- Cause : `NoteTrack.cpp:48,61-62`, `Engine.cpp:146-150`.
- Acceptation : « Quand je change le tempo, une note déjà partie finit à la case où elle est écrite. »
- Test rouge : `cherche18_moteur_tests.inc#testLongNoteFollowsTheNewTempo`

### C18-moteur-05 (gêne) L'arpège se décale avec beaucoup de swing
- Écran et gestes : Synthé ou Clavier › « Arpège » 1/16, touches tenues, ▶, « Swing » du Rythme à 67 % ou plus.
- On constate : une note de trop, puis l'arpège reste en retard.
- Cause : `InstrumentTrack.h:230-237` (`arpSync`).
- Acceptation : « Avec n'importe quel swing, l'arpège tombe sur les pas de la batterie. »
- Test rouge : `cherche18_moteur_tests.inc#testArpeggioStaysOnTheBeatWithSwing`

### C18-moteur-06 (gêne) La molette ne plie pas une 808 tenue
- Écran et gestes : Piste « Basse 808 », tenir une touche, bouger « Bend » ou la molette MIDI.
- On constate : rien ne bouge avant la note suivante.
- Cause : `Track808.h:64,126` : la valeur n'est lue qu'à la frappe.
- Acceptation : « Quand je bouge « Bend » sur une 808 tenue, la note monte ou descend tout de suite. »
- Test rouge : `cherche18_moteur_tests.inc#testPitchWheelBendsAHeld808`

### C18-moteur-07 (gêne) Les notes aiguës de la 808 sonnent toutes pareil
- Écran et gestes : Piste 808, notes au-dessus de sol 4 (piano roll ou clavier).
- On constate : 69, 72 et 76 donnent la même note, 400 Hz.
- Cause : `StudioVoices.h:161` : borne à 400 Hz.
- Acceptation : « Chaque note que j'écris sur la 808 a sa hauteur, même dans l'aigu. »
- Test rouge : `cherche18_moteur_tests.inc#testHigh808NotesAreInTune`

### C18-moteur-08 (gêne) Avec le glissé, relâcher la deuxième touche coupe la première
- Écran et gestes : Synthé › « Glissé entre les notes » au-dessus de 0 ; tenir une touche, en taper une autre, la relâcher.
- On constate : silence, alors que la première est toujours tenue.
- Cause : `Synth.cpp:303-325`.
- Acceptation : « Quand je relâche la deuxième touche, le son revient à celle que je tiens encore. »
- Test rouge : `cherche18_moteur_tests.inc#testGlideGoesBackToTheKeyStillHeld`

### C18-moteur-09 (détail) Une tape très brève sur la 303 reste tenue
- Écran et gestes : Live, cellule 303 en enregistrement, tape très courte.
- On constate : la note dure un pas de trop.
- Cause : `AcidTrack.cpp:140-180`.
- Acceptation : « Une tape brève sur la 303 donne une note brève. »
- Test rouge : `cherche18_moteur_tests.inc#testShortTapOnThe303LetsGo`

### C18-moteur-10 (détail) Le volume d'un instrument échantillonné claque
- Écran et gestes : Instrument fait d'un son, note tenue, toucher « Volume » loin de sa position.
- On constate : un clac (0,247, la note seule 0,007).
- Cause : `SampleInstrument.cpp:255`.
- Acceptation : « Quand je bouge le volume pendant une note, il glisse sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testSampledSettingsTurnedDoNotClick`

### C18-moteur-11 (gêne) Les courbes du synthé grésillent
- Écran et gestes : Synthé › « Automatiser » sur Volume, Saturation, Formant ou Couche médium, ▶.
- On constate : un grésil de −29 à −40 dB (bouton immobile : −100 à −130).
- Cause : `Synth.cpp:123-235`, menés par `Engine.cpp` (`applyAutomation`).
- Acceptation : « Une courbe sur un bouton du synthé s'entend comme un mouvement continu, sans grésil. »
- Test rouge : `cherche18_moteur_tests.inc#testSynthKnobCurvesHaveNoSteps`

## Effets et mixeur (lot `C18-MOTEUR-2`)

### C18-moteur-12 (grave) « Lancer réverbe » ou « Lancer écho » juste avant ▶ ne s'arrête plus
- Écran et gestes : Live › Effets ; toucher « Lancer réverbe » moins d'un temps avant ▶, ou tout au début d'une prise ●.
- On constate : l'effet reste ouvert jusqu'à ■, Drop, « Tout remettre » ou un nouveau lancer.
- Cause : `Mixer.cpp:1163-1173`, `:577-587`, `:1125-1140` ; `Engine.cpp:1684`.
- Acceptation : « Un « Lancer » dure un temps, même si je le touche juste avant ▶. »
- Test rouge : `cherche18_moteur_tests.inc#testThrowPressedBeforePlayLastsOneBeat`

### C18-moteur-13 (grave) Glisser le « Type » de la distorsion fait exploser le son
- Écran et gestes : Mixeur › « Distorsion » › « Type », glissé pendant la lecture (ou mené par une courbe).
- On constate : une explosion : crête 224 au lieu de 0,56 à la sortie de l'effet.
- Cause : `DriveShaper.h:166-195`, `ExtraEffects.cpp:82-126`.
- Acceptation : « Quand je change le type de distorsion en jouant, le niveau ne saute jamais. »
- Test rouge : `cherche18_moteur_tests.inc#testDistortionTypeTurnedHasNoBurst`

### C18-moteur-14 (gêne) « Douceur » de l'écrêteur laisse passer une pointe
- Écran et gestes : Mixeur › « Écrêteur doux » › « Douceur », bougé en jouant.
- On constate : crête 1,57 au lieu de 0,90.
- Cause : `Effects.cpp:698-745`.
- Acceptation : « Quand je bouge « Douceur », le son ne dépasse jamais le plafond. »
- Test rouge : `cherche18_moteur_tests.inc#testClipperSoftnessTurnedHasNoBurst`

### C18-moteur-15 (gêne) L'arrêt de bande relâché trop tôt claque
- Écran et gestes : Mixeur › « Arrêt de bande » ; ramener « Arrêt » sous le milieu avant la fin.
- On constate : un clac (0,433, le son seul 0,0145).
- Cause : `ExtraEffects.cpp:466-505`.
- Acceptation : « Quand je relâche l'arrêt de bande en route, la musique repart sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testTapeStopLetGoEarlyDoesNotClick`

### C18-moteur-16 (gêne) Le freinage relâché trop tôt claque
- Écran et gestes : Live › « Tenus » › « Freinage » lâché vite, « Lâché, le freinage repart » ailleurs que sur « D'un coup ».
- On constate : un clac (0,437, le son seul 0,016).
- Cause : `LiveEffects.cpp:491-501,615-628`.
- Acceptation : « Quand je lâche le freinage tôt, la musique repart sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testBrakeLetGoEarlyDoesNotClick`

### C18-moteur-17 (gêne) « Couleur » claque en passant d'un côté à l'autre
- Écran et gestes : Live, pavé XY sur Couleur, taper de l'autre côté ; ou « Son cassé », ou une courbe.
- On constate : un clac (0,555, le son seul 0,007).
- Cause : `Effects.cpp:425-464` (`highPass_` bascule d'un coup).
- Acceptation : « Je passe d'un côté à l'autre de « Couleur » sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testColourMacroAcrossTheMiddleDoesNotClick`

### C18-moteur-18 (gêne) L'auto-pan lent ne part pas toujours du même côté
- Écran et gestes : Mixeur › « Auto-pan », Vitesse « 1 mesure » ; ▶ plusieurs fois, ou exporter.
- On constate : droite, gauche ou centre selon le moment (+48, −48, 0 dB).
- Cause : `Effects.cpp:1346-1359` (`restartLfo` oublie l'auto-pan), `ExtraEffects.cpp:156-185`.
- Acceptation : « À chaque ▶ et à l'export, l'auto-pan part du même côté. »
- Test rouge : `cherche18_moteur_tests.inc#testSlowAutoPanStartsOnTheSameSide`

### C18-moteur-19 (gêne) Les courbes sur un bouton d'effet grésillent
- Écran et gestes : Mixeur › Automation sur un bouton d'effet, ▶.
- On constate : un grésil de −26 à −40 dB (bouton immobile : −103 à −133).
- Cause : `Engine.cpp:1435-1495`, `Effects.cpp:1361`.
- Acceptation : « Une courbe sur un bouton d'effet s'entend comme un mouvement continu, sans grésil. »
- Test rouge : `cherche18_moteur_tests.inc#testEffectKnobCurvesHaveNoSteps`

### C18-moteur-20 (détail) Couper les aigus d'un retour claque
- Écran et gestes : ▶ ; appliquer (ou annuler) le conseil du Guide qui coupe les aigus des retours.
- On constate : un clac (0,479, le son seul 0,0075).
- Cause : `Mixer.cpp:437-445,903-945`.
- Acceptation : « Quand j'applique en jouant le conseil du Guide qui coupe les aigus des retours, ils s'en vont sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testMixerSwitchesDoNotClick`

### C18-moteur-21 (détail) « Grave en mono » remis sur « Non » claque
- Écran et gestes : ▶ ; Mixeur › master › « Avancé : master pro » › « Grave en mono sous » › « Non », grave décentré.
- On constate : un clac (0,158, le son seul 0,001).
- Cause : `Mixer.cpp:447-456,997-1005`.
- Acceptation : « Je coupe « Grave en mono » en jouant sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testMixerSwitchesDoNotClick`

## Morceau, pistes audio et pads (lot `C18-MOTEUR-3`)

### C18-moteur-22 (gêne) Une piste muette du morceau s'entend au départ
- Écran et gestes : Remix, « Les 4 pistes » ; à l'arrêt, couper une piste, puis ▶.
- On constate : on l'entend 100 ms (0,389).
- Cause : `StemPlayer.cpp:172-179,394-402,459-465` (même chemin à l'export, lu).
- Acceptation : « Une piste que j'ai coupée ne s'entend pas du tout, dès ▶. »
- Test rouge : `cherche18_moteur_tests.inc#testMutedSongTrackIsSilentFromTheStart`

### C18-moteur-23 (gêne) Un bout de morceau posé sur un autre claque
- Écran et gestes : Structure, appui long sur une piste du morceau, « Couper … à la mesure », puis « Déplacer ce bout d'une mesure ».
- On constate : un clac à la jonction (0,495).
- Cause : `StemPlayer.cpp:328-392`.
- Acceptation : « Quand je pose un bout sur un autre, on passe de l'un à l'autre sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testSongPieceOverAnotherDoesNotClick`

### C18-moteur-24 (gêne) Un bout de morceau enlevé en jouant claque
- Écran et gestes : Même menu, « Enlever ce bout » pendant la lecture.
- On constate : un clac (0,500).
- Cause : `StemPlayer.cpp:300-326` (`commitClips`).
- Acceptation : « Quand j'enlève un bout en jouant, il s'éteint sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testSongPieceRemovedWhilePlayingDoesNotClick`

### C18-moteur-25 (grave) « Tout couper » et ■ n'arrêtent pas un pad retapé
- Écran et gestes : Pad Live, musique en route ; pad « Coup » au son long, retapé pendant qu'il sonne, puis « Tout couper » ou ■.
- On constate : le son continue jusqu'à sa fin.
- Cause : `ClipLauncher.cpp:46-51,124-152`.
- Acceptation : « « Tout couper » et ■ font taire tous les pads, même retapés. »
- Test rouge : `cherche18_moteur_tests.inc#testStopAllSilencesARetappedOneShot`

### C18-moteur-26 (détail) Une prise décalée éclate après ■
- Écran et gestes : Pistes audio, « Décaler la prise » à +300 ms ; ▶, puis ■ avant qu'elle commence.
- On constate : un petit éclat de 5 ms après l'arrêt.
- Cause : `AudioTracks.cpp:183-192`.
- Acceptation : « Après ■, aucune prise ne se met à sonner. »
- Test rouge : `cherche18_moteur_tests.inc#testShiftedClipStaysSilentAfterStop`

### C18-moteur-27 (gêne) ▶ au milieu d'une prise claque
- Écran et gestes : Pistes audio, « Où elle joue : Tout le morceau » ; ▶ depuis une partie du milieu.
- On constate : un clac au départ (0,400).
- Cause : `AudioTracks.cpp:137-160`.
- Acceptation : « Je lance la lecture au milieu d'une prise sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testClipPickedUpInItsMiddleDoesNotClick`

### C18-moteur-28 (détail) Le volume d'une prise claque
- Écran et gestes : Pistes audio, toucher « Volume » de la prise pendant ▶.
- On constate : une marche (0,200).
- Cause : `AudioTracks.cpp:96`.
- Acceptation : « Quand je bouge le volume d'une prise en jouant, il glisse sans clac. »
- Test rouge : `cherche18_moteur_tests.inc#testClipVolumeGlides`

## Prises, retouches et écoutes (lot `C18-MOTEUR-4`)

### C18-moteur-29 (grave) Un pad à 44,1 kHz est trop aigu et trop court dans la prise
- Écran et gestes : Live, pad avec un son importé à 44,1 kHz ; ●, jouer, « Fin », écouter « Pads live ».
- On constate : le son gardé est plus aigu et plus court que ce qu'on a joué.
- Cause : `PadBounce.kt:40-57` ; appelé par `RhythmViewModel.kt:6023` et `PerfShare.kt:94`.
- Acceptation : « Dans ma prise, chaque pad sonne à la même hauteur et dure aussi longtemps que quand je l'ai joué. »
- Test rouge : `Cherche18MoteurPrisesTest#aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars`

### C18-moteur-30 (grave) Une boucle qui suit le tempo ne le suit plus dans la prise
- Écran et gestes : Live, pad en boucle qui suit le tempo du projet ; ●, jouer, « Fin » (et « Pistes séparées »).
- On constate : la boucle gardée est à sa vitesse d'origine, décalée de la batterie.
- Cause : `RhythmViewModel.kt:6010-6023` (la copie étirée n'est pas passée, comparer `:883-898`), `PadBounce.kt:60-78`.
- Acceptation : « Dans ma prise, une boucle qui suit le tempo reste calée sur la batterie, comme en jouant. »
- Test rouge : `Cherche18MoteurPrisesTest#aLoopThatFollowsTheTempoFollowsItInTheTake`

### C18-moteur-31 (grave) « Refaire un passage » tombe à côté sur un fichier à 44,1 kHz
- Écran et gestes : Pistes audio, fichier importé à 44,1 kHz, « Refaire un passage ».
- On constate : les mesures refaites ne sont pas au bon endroit.
- Cause : `RhythmViewModel.kt:2806-2816`, `AudioEdits.kt:99-131`.
- Acceptation : « Les mesures que je refais remplacent exactement ces mesures-là, quel que soit le fichier. »
- Test rouge : `Cherche18MoteurPrisesTest#redoneBarsOfA44100SoundFallInTheirBars`

### C18-moteur-32 (grave) Refaire la première mesure d'une prise coupée en perd le début
- Écran et gestes : Pistes audio, garder une sélection qui commence au milieu d'une mesure, puis « Refaire la mes. » sur cette mesure.
- On constate : le début de ce que je viens de chanter manque.
- Cause : `AudioEdits.kt:101` ; `RhythmViewModel.kt:2820-2825` garde l'ancien départ de la prise (le test ne juge que la longueur : la place reste à prouver par le correcteur).
- Acceptation : « La mesure refaite est là en entier, à sa place, même si l'ancienne prise commençait au milieu. »
- Test rouge : `Cherche18MoteurPrisesTest#redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart`

### C18-moteur-33 (détail) Garder le début d'un son adoucit son attaque
- Écran et gestes : Pistes audio, ne bouger que la poignée droite, « Garder la sélection ».
- On constate : l'attaque est fondue sur 2 ms.
- Cause : `AudioEdits.kt:74-92`.
- Acceptation : « Si je ne touche pas au début, l'attaque reste intacte. »
- Test rouge : `Cherche18MoteurPrisesTest#keepingTheStartOfASoundKeepsItsAttack`

### C18-moteur-34 (gêne) La voix d'un fichier 5.1 part d'un seul côté
- Écran et gestes : Importer un fichier 5.1.
- On constate : la voix, qui est au centre, sort à gauche.
- Cause : `AudioDecoder.kt:244-272`.
- Acceptation : « Quand j'importe un fichier 5.1, la voix reste au milieu. »
- Test rouge : `Cherche18MoteurPrisesTest#theVoiceOfAFiveOneFileStaysInTheMiddle`

### C18-moteur-35 (gêne) L'écoute d'un son continue quand le casque se débranche
- Écran et gestes : Bibliothèque de sons, écouter au casque, le débrancher.
- On constate : le son sort par le haut-parleur.
- Cause : `PcmPlayer.kt:19-53` ; `SoundLibraryViewModel.kt:302,503-557` (le bouton doit aussi revenir à l'arrêt).
- Acceptation : « Quand je débranche mon casque, l'écoute s'arrête et le bouton le montre. »
- Test rouge : `Cherche18MoteurEcouteTest#aLibraryPreviewStopsWhenTheHeadphonesAreUnplugged`

### C18-moteur-36 (grave) Le défi ne fait pas entendre l'exemple avec des sons à 44,1 kHz
- Écran et gestes : Pad Live › « Défi » › « Écouter » avec ses propres sons à 44,1 kHz.
- On constate : ces sons manquent ; s'ils le sont tous, aucun exemple, on passe à « À toi ».
- Cause : `Challenge.kt:336,235-239`.
- Acceptation : « Le défi me joue l'exemple en entier, quels que soient mes sons. »
- Test rouge : `Cherche18MoteurEcouteTest#theChallengesExampleIsHeardWithSoundsAt44100`

## Soupçons (lus ou mesurés en passant, sans test ni chemin prouvé ; non comptés comme défauts)

- Sorties HDMI, station d'accueil et prise auxiliaire prises pour le haut-parleur du téléphone (`Headphones.kt:26-46`) : il faut une catégorie à part, pas « casque » (larsen).
- Arpège à 1/32 : même décalage que C18-moteur-05, dès un swing de 0,25 (`InstrumentTrack.h:230-237`).
- File de notes pleine : `SoundFontPlayer::queue`, `SampleInstrument::queue` et `PlaitsSynth::noteOff` perdent le relâchement (note bloquée ?), `MultiSampler::queue` non.
- `PlaitsSynth` : niveau et gain changés par paliers de 12 échantillons.
- Mixeur : `setGroupMember`, `setGroupReturn` et `setLayerThrough` sans glissement (clac probable).
- Kick libre changé pendant qu'il sonne (`DrumKit::renderSample`) ; voisin de `docs/REVIEW.md:392`.
- Tom ou conga refrappé : la phase repart à zéro (`DrumKit.cpp:92-97`).
- Page Latence quittée pendant la mesure : elle continue (`LatencyViewModel.kt:58-64` ; seul arrêt : `AppRoot.kt:1319`).
- Mesure de latence et prise au micro qui se coupent l'une l'autre (`AudioHost.cpp:194,331-335,407-420,530-533`).
- Boucle de pad ré-étirée au nouveau tempo (`kRefit`) : reprise en retard possible.
- Effet ajouté en jouant : petite marche (flanger 0,095, OTT 0,050).
- Réverbe de groupe, deuxième bouton ramené à 0 : marche de 0,458.
- Synthé, type de filtre changé sous une note : marche de 0,537.
- Macros allumées ou éteintes en jouant : bascule sans glissement.
- Réverbe d'envoi rallumée : une vieille queue gelée peut ressortir (`Effects.cpp:1554,1592-1645`).
- Garde anti-NaN du master (`Mixer.cpp:977-985`) : retour au son non vérifié.
- Pads : volume et « À l'envers » changés en jouant, marche possible (`ClipLauncher.cpp:115-117`).
- Casque débranché pendant une prise Live et une prise micro ensemble (`RhythmViewModel.kt:10893`) : les deux sont-elles gardées ?

## Écartés
- « Tout couper » qui laisse sonner un pad dans la prise ; boucle coupée sec quand le tempo baisse ; coup de trop à la fin d'une note 808 chevauchée ; Fin, chute et tenue d'un instrument échantillonné : réfutés par les relecteurs, l'appli n'y mène pas.
- 808 refrappée, touche du synthé refrappée plus doucement : jouées, vertes.

## Vu ailleurs
- Rien de neuf hors zone. C18-moteur-36 vit dans `padlive`, et 29 à 32 et 35 touchent `rhythm`, `padlive` ou `library` : à rapprocher des rapports `live`, `morceau` et `fichiers`.

## Pas regardé
- `Analysis.cpp` après la ligne 250, `JniBridge.cpp` après la ligne 140, `NativeEngine.kt` en détail, `LatencyScreen.kt`.
- Ce que seul un vrai téléphone montre : Bluetooth, appel entrant, sortie audio perdue par le système.
- `engine_tests` et la CI n'ont pas été lancés (rien d'existant n'a changé).
- Arrêt : les passes 4 et 5 n'ont rien prouvé de neuf.

Total : 8 graves, 20 gênes, 8 détails, 18 soupçons
