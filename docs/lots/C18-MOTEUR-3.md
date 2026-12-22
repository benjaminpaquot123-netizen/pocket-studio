# C18-MOTEUR-3 : morceau, pistes audio et pads

Rôle : CORRECTEUR. Branche `eq/c18-moteur-3`, partie de l'intégration ; la fusionner avant la relecture. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après** : REP-ECOUTE et REP-RESTES-A (`StemPlayer`). **Entre après C18-MOTEUR-1**, qui branche les tests.
Vérifier aussi qu'aucun lot `C18-*` d'une autre zone ne tient un de ces fichiers.

## Défauts, dans l'ordre (gestes, causes et mesures : `docs/audits/ultra/cherche-18/moteur.md`, même numéro ; code lu à `3d7ac8d15`)
1. **C18-moteur-25** (grave) « Tout couper » et ■ font taire tous les pads, même retapés. Où : `ClipLauncher.cpp:46-51,124-152`. Rouge : `testStopAllSilencesARetappedOneShot`.
2. **C18-moteur-22** (gêne) Une piste que j'ai coupée ne s'entend pas du tout, dès ▶. Où : `StemPlayer.cpp:172-179,394-402,459-465` (même chemin à l'export, lu). Rouge : `testMutedSongTrackIsSilentFromTheStart`.
3. **C18-moteur-23** (gêne) Quand je pose un bout sur un autre, on passe de l'un à l'autre sans clac. Où : `StemPlayer.cpp:328-392`. Rouge : `testSongPieceOverAnotherDoesNotClick`.
4. **C18-moteur-24** (gêne) Quand j'enlève un bout en jouant, il s'éteint sans clac. Où : `StemPlayer.cpp:300-326` (`commitClips`). Rouge : `testSongPieceRemovedWhilePlayingDoesNotClick`.
5. **C18-moteur-27** (gêne) Je lance la lecture au milieu d'une prise sans clac. Où : `AudioTracks.cpp:137-160`. Rouge : `testClipPickedUpInItsMiddleDoesNotClick`.
6. **C18-moteur-26** (détail) Après ■, aucune prise ne se met à sonner. Où : `AudioTracks.cpp:183-192`. Rouge : `testShiftedClipStaysSilentAfterStop`.
7. **C18-moteur-28** (détail) Quand je bouge le volume d'une prise en jouant, il glisse sans clac. Où : `AudioTracks.cpp:96`. Rouge : `testClipVolumeGlides`.

Le grave (25) d'abord. 22 : vérifier aussi l'export, lu mais non joué. Rejouer les tests de REP-ECOUTE sur `StemPlayer` : ils doivent rester verts.

## Fichiers permis
`engine/src/main/cpp/core/StemPlayer.cpp` ; `engine/src/main/cpp/core/StemPlayer.h` ; `engine/src/main/cpp/core/ClipLauncher.cpp` ; `engine/src/main/cpp/core/ClipLauncher.h` ; `engine/src/main/cpp/core/AudioTracks.cpp` ; `engine/src/main/cpp/core/AudioTracks.h`
Neufs : `engine/host-tests/c18_moteur_3.cpp` ; `docs/decisions/c18-moteur-3.md` ; `docs/audits/ultra/c18-moteur-3-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`, `engine_tests.cpp`, `cherche18_moteur_tests.inc`, `engine/host-tests/CMakeLists.txt`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`. Thread audio : ni allocation, ni verrou, ni journal.

## Travail et tests de fin
Les tests rouges : `git checkout origin/eq/cherche-moteur -- engine/host-tests/cherche18_moteur_tests.inc engine/host-tests/cherche18_moteur_main.cpp`, laissés tels quels (les lots 1 à 3 prennent la même copie, sans conflit). `c18_moteur_3.cpp` inclut le `.inc` et ne joue que les tests de ce lot ; tant que C18-MOTEUR-1 n'est pas entré, le construire avec la commande de `moteur.md`.
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Un son de référence qui change : le mesurer et le dire, jamais le régénérer sans un mot.
Fin : `c18_moteur_3` vert ; `./scripts/host-tests.sh` ; `./scripts/live-bench.sh`.
Puis : rapport (tests, fichiers, mesure avant et après) ; relecture neuve par un sous-agent, seule dans le dernier commit (« relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; pré-vol PRÊT. Un seul message au chef : « fini <sha> » et les points laissés, ou « bloqué : … ».
