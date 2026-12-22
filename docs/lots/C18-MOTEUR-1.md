# C18-MOTEUR-1 : pistes, notes et synthé

Rôle : CORRECTEUR. Branche `eq/c18-moteur-1`, partie de l'intégration ; la fusionner avant la relecture. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après** : aucun lot REP ne tient ces fichiers : peut s'ouvrir tout de suite.
Vérifier aussi qu'aucun lot `C18-*` d'une autre zone ne tient un de ces fichiers.

## Défauts, dans l'ordre (gestes, causes et mesures : `docs/audits/ultra/cherche-18/moteur.md`, même numéro ; code lu à `3d7ac8d15`)
1. **C18-moteur-01** (gêne) Quand j'annule la suppression d'une piste, je n'entends que ses notes à venir, jamais un reste d'avant. Où : `Engine.cpp:323-334` : la piste est relâchée mais plus calculée, sa queue reste gelée. Rouge : `testTrackGivenBackIsSilent`.
2. **C18-moteur-02** (gêne) Quand je supprime une piste pendant la lecture, son son s'éteint sans clac. Où : `Engine.cpp:323-334`. Rouge : `testTrackRemovedWhileItSoundsDoesNotClick`.
3. **C18-moteur-03** (gêne) Quand je décale le kick, la pompe se creuse exactement avec lui. Où : `Engine.cpp:975-976` : l'événement ignore le décalage du pas. Rouge : `testPumpStartsWithTheShiftedKick`.
4. **C18-moteur-05** (gêne) Avec n'importe quel swing, l'arpège tombe sur les pas de la batterie. Où : `InstrumentTrack.h:230-237` (`arpSync`). Rouge : `testArpeggioStaysOnTheBeatWithSwing`.
5. **C18-moteur-06** (gêne) Quand je bouge « Bend » sur une 808 tenue, la note monte ou descend tout de suite. Où : `Track808.h:64,126` : la valeur n'est lue qu'à la frappe. Rouge : `testPitchWheelBendsAHeld808`.
6. **C18-moteur-07** (gêne) Chaque note que j'écris sur la 808 a sa hauteur, même dans l'aigu. Où : `StudioVoices.h:161` : borne à 400 Hz. Rouge : `testHigh808NotesAreInTune`.
7. **C18-moteur-08** (gêne) Quand je relâche la deuxième touche, le son revient à celle que je tiens encore. Où : `Synth.cpp:303-325`. Rouge : `testGlideGoesBackToTheKeyStillHeld`.
8. **C18-moteur-11** (gêne) Une courbe sur un bouton du synthé s'entend comme un mouvement continu, sans grésil. Où : `Synth.cpp:123-235`, menés par `Engine.cpp` (`applyAutomation`). Rouge : `testSynthKnobCurvesHaveNoSteps`.
9. **C18-moteur-04** (détail) Quand je change le tempo, une note déjà partie finit à la case où elle est écrite. Où : `NoteTrack.cpp:48,61-62`, `Engine.cpp:146-150`. Rouge : `testLongNoteFollowsTheNewTempo`.
10. **C18-moteur-09** (détail) Une tape brève sur la 303 donne une note brève. Où : `AcidTrack.cpp:140-180`. Rouge : `testShortTapOnThe303LetsGo`.
11. **C18-moteur-10** (détail) Quand je bouge le volume pendant une note, il glisse sans clac. Où : `SampleInstrument.cpp:255`. Rouge : `testSampledSettingsTurnedDoNotClick`.

01 et 02 ont la même cause : une seule réparation (la piste s'éteint en quelques millisecondes puis se vide). 11 se règle dans `Synth` (valeurs lissées), pas dans `Engine::applyAutomation`, pour laisser l'effet 19 à C18-MOTEUR-2.
**Branchement des tests, pour les lots 1, 2 et 3** : dans `CMakeLists.txt`, une boucle sur `file(GLOB … CONFIGURE_DEPENDS c18_moteur_[0-9].cpp)`, sur le modèle de MOTEUR-V21 (programme joué juste après sa construction, un échec casse `host-tests.sh`).

## Fichiers permis
`engine/src/main/cpp/core/Engine.cpp` ; `engine/src/main/cpp/core/Engine.h` ; `engine/src/main/cpp/core/NoteTrack.cpp` ; `engine/src/main/cpp/core/NoteTrack.h` ; `engine/src/main/cpp/core/InstrumentTrack.h` ; `engine/src/main/cpp/core/Track808.h` ; `engine/src/main/cpp/core/StudioVoices.h` ; `engine/src/main/cpp/core/Synth.cpp` ; `engine/src/main/cpp/core/Synth.h` ; `engine/src/main/cpp/core/AcidTrack.cpp` ; `engine/src/main/cpp/core/AcidTrack.h` ; `engine/src/main/cpp/core/SampleInstrument.cpp` ; `engine/src/main/cpp/core/SampleInstrument.h` ; `engine/host-tests/CMakeLists.txt`
Neufs : `engine/host-tests/c18_moteur_1.cpp` ; `docs/decisions/c18-moteur-1.md` ; `docs/audits/ultra/c18-moteur-1-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`, `engine_tests.cpp`, `cherche18_moteur_tests.inc`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`. Thread audio : ni allocation, ni verrou, ni journal.

## Travail et tests de fin
Les tests rouges : `git checkout origin/eq/cherche-moteur -- engine/host-tests/cherche18_moteur_tests.inc engine/host-tests/cherche18_moteur_main.cpp`, laissés tels quels (les lots 1 à 3 prennent la même copie, sans conflit). `c18_moteur_1.cpp` inclut le `.inc` et ne joue que les tests de ce lot.
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Un son de référence qui change : le mesurer et le dire, jamais le régénérer sans un mot.
Fin : `c18_moteur_1` vert ; `./scripts/host-tests.sh` ; `./scripts/live-bench.sh`.
Puis : rapport (tests, fichiers, mesure avant et après) ; relecture neuve par un sous-agent, seule dans le dernier commit (« relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; pré-vol PRÊT. Un seul message au chef : « fini <sha> » et les points laissés, ou « bloqué : … ».
