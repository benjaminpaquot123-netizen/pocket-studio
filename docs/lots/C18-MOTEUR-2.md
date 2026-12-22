# C18-MOTEUR-2 : effets et mixeur

Rôle : CORRECTEUR. Branche `eq/c18-moteur-2`, partie de l'intégration ; la fusionner avant la relecture. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après** : aucun lot REP ne tient ces fichiers : s'ouvre en même temps que C18-MOTEUR-1 et 3 (aucun fichier commun), **entre après C18-MOTEUR-1**, qui branche les tests.
Vérifier aussi qu'aucun lot `C18-*` d'une autre zone ne tient un de ces fichiers.

## Défauts, dans l'ordre (gestes, causes et mesures : `docs/audits/ultra/cherche-18/moteur.md`, même numéro ; code lu à `3d7ac8d15`)
1. **C18-moteur-12** (grave) Un « Lancer » dure un temps, même si je le touche juste avant ▶. Où : `Mixer.cpp:1163-1173`, `:577-587`, `:1125-1140` ; `Engine.cpp:1684`. Rouge : `testThrowPressedBeforePlayLastsOneBeat`.
2. **C18-moteur-13** (grave) Quand je change le type de distorsion en jouant, le niveau ne saute jamais. Où : `DriveShaper.h:166-195`, `ExtraEffects.cpp:82-126`. Rouge : `testDistortionTypeTurnedHasNoBurst`.
3. **C18-moteur-14** (gêne) Quand je bouge « Douceur », le son ne dépasse jamais le plafond. Où : `Effects.cpp:698-745`. Rouge : `testClipperSoftnessTurnedHasNoBurst`.
4. **C18-moteur-15** (gêne) Quand je relâche l'arrêt de bande en route, la musique repart sans clac. Où : `ExtraEffects.cpp:466-505`. Rouge : `testTapeStopLetGoEarlyDoesNotClick`.
5. **C18-moteur-16** (gêne) Quand je lâche le freinage tôt, la musique repart sans clac. Où : `LiveEffects.cpp:491-501,615-628`. Rouge : `testBrakeLetGoEarlyDoesNotClick`.
6. **C18-moteur-17** (gêne) Je passe d'un côté à l'autre de « Couleur » sans clac. Où : `Effects.cpp:425-464` (`highPass_` bascule d'un coup). Rouge : `testColourMacroAcrossTheMiddleDoesNotClick`.
7. **C18-moteur-18** (gêne) À chaque ▶ et à l'export, l'auto-pan part du même côté. Où : `Effects.cpp:1346-1359` (`restartLfo` oublie l'auto-pan), `ExtraEffects.cpp:156-185`. Rouge : `testSlowAutoPanStartsOnTheSameSide`.
8. **C18-moteur-19** (gêne) Une courbe sur un bouton d'effet s'entend comme un mouvement continu, sans grésil. Où : `Engine.cpp:1435-1495`, `Effects.cpp:1361`. Rouge : `testEffectKnobCurvesHaveNoSteps`.
9. **C18-moteur-20** (détail) Quand j'applique en jouant le conseil du Guide qui coupe les aigus des retours, ils s'en vont sans clac. Où : `Mixer.cpp:437-445,903-945`. Rouge : `testMixerSwitchesDoNotClick`.
10. **C18-moteur-21** (détail) Je coupe « Grave en mono » en jouant sans clac. Où : `Mixer.cpp:447-456,997-1005`. Rouge : `testMixerSwitchesDoNotClick`.

Les deux graves d'abord. 20 et 21 partagent un test : le voir vert demande les deux. 12 et 19 citent `Engine.cpp`, tenu par C18-MOTEUR-1 : les régler dans `Mixer` et `Effects` ; si c'est impossible, le dire au chef et laisser le point.

## Fichiers permis
`engine/src/main/cpp/core/Effects.cpp` ; `engine/src/main/cpp/core/Effects.h` ; `engine/src/main/cpp/core/ExtraEffects.cpp` ; `engine/src/main/cpp/core/LiveEffects.cpp` ; `engine/src/main/cpp/core/DriveShaper.h` ; `engine/src/main/cpp/core/Mixer.cpp` ; `engine/src/main/cpp/core/Mixer.h`
Neufs : `engine/host-tests/c18_moteur_2.cpp` ; `docs/decisions/c18-moteur-2.md` ; `docs/audits/ultra/c18-moteur-2-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`, `engine_tests.cpp`, `cherche18_moteur_tests.inc`, `engine/host-tests/CMakeLists.txt`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`. Thread audio : ni allocation, ni verrou, ni journal.

## Travail et tests de fin
Les tests rouges : `git checkout origin/eq/cherche-moteur -- engine/host-tests/cherche18_moteur_tests.inc engine/host-tests/cherche18_moteur_main.cpp`, laissés tels quels (les lots 1 à 3 prennent la même copie, sans conflit). `c18_moteur_2.cpp` inclut le `.inc` et ne joue que les tests de ce lot ; tant que C18-MOTEUR-1 n'est pas entré, le construire avec la commande de `moteur.md`.
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Un son de référence qui change : le mesurer et le dire, jamais le régénérer sans un mot.
Fin : `c18_moteur_2` vert ; `./scripts/host-tests.sh` ; `./scripts/live-bench.sh`.
Puis : rapport (tests, fichiers, mesure avant et après) ; relecture neuve par un sous-agent, seule dans le dernier commit (« relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; pré-vol PRÊT. Un seul message au chef : « fini <sha> » et les points laissés, ou « bloqué : … ».
