# Tour 9, lot MOTEUR-1215 : rapport

## M3 (tenté) : « Quand le téléphone refuse l'exclusif, le rapport dit pourquoi ; quand il l'accepte, le flux est exclusif. »

Cause : `openOutputLocked` demande déjà Exclusive + LowLatency + MMAP en premier (puis deux reprises à 20 et 50 ms). Sur le téléphone de Benjamin, AAudio refuse le MMAP à l'appli (journal : « mmap mode denied for clientName … », RETOURS.md l.319-320) ; l'exclusif n'existe que sur le chemin MMAP, donc le flux retombe en partagé. L'appli ne peut pas forcer ce refus. Mais la raison écrite disait « exclusif refusé » sans dire que c'est le MMAP qui manque, et elle ne sortait pas de `StreamInfo`.

Correction (`engine/src/main/cpp/android/`) :
- `AudioHost.h` : deux raisons neuves, en ajout seulement (`MMapDenied = 7` « phone refused MMAP to the app, exclusive needs it », `NoMMapOnPhone = 8` « no MMAP on this phone, exclusive needs it ») ; `fallbackReason` les choisit quand le flux obtenu est partagé sans MMAP ; `StreamInfo.outputFallback`.
- `AudioHost.cpp` : `info()` remplit `outputFallback`.
- `JniBridge.cpp` : `nativeStreamInfo` exporte la raison à l'index 18 (les lecteurs Kotlin actuels s'arrêtent avant : rien ne casse).

- rouge : d317e52a (moteur_v21_output, `testSharedBecauseOfMMapSaysWhy`)
- vert : 32d7bc2b

Reste, hors fichiers permis : lire l'index 18 dans `engine/src/main/java/com/pocketstudio/engine/NativeEngine.kt` (`StreamInfo.fromArray`) et l'écrire dans le rapport (`app/.../report/EngineHealth.kt:130`, aujourd'hui « sans MMAP »). Ordre des demandes vérifié : déjà Exclusive → reprise → partagé (testOpenOrderAndFallbackReason, vert sur la base).

## M1, M2 (bloqués) : charge des styles lourds, reprise après phonk

Mesure (horloge comptée, `ps_live_counted` + `scripts/bench/charge-comptee.sh` de la branche eq/lot-moteur-charge-2, échelle téléphone ×4,16, callbacks de 192 trames, .pslive enregistrés par `scripts/live-bench.sh` sur la base) :

| style | base 0fdbdf9c | base + eq/lot-moteur-charge-2 (ba1d5651) |
|---|---|---|
| dnb | 98 % (à 1,0 s) | 68 % |
| jump_up | 128 % (à 1,0 s) | 75 % |
| phonk | 107 % (à 1,0 s) | 80 % |

Le pire bloc de la base est le tout premier bloc joué ; MOTEUR-CHARGE-2 (fini, en attente du paquet 20) le ramène sous 100 % sur les trois styles. Ses fichiers (`core/Mixer.*`, `core/Synth.*`, `core/TruePeak.h`) sont tenus par ce lot : un second lot ouvert sur eux est interdit. Live-bench en horloge réelle sur la base (machine partagée, non comparable au téléphone) : dnb max 194 %, jump_up 224 %, phonk 194 %, 0 alerte de son.

tests: com.pocketstudio.app.report.BugReportTextTest

chemin: rapport de bug, ligne du flux de sortie (mode, MMAP) | test: com.pocketstudio.app.report.BugReportTextTest#saysEverythingInFrench

Le lot ne touche que le moteur (preuve : engine/host-tests, moteur_v21_output) ; la classe ci-dessus garde la ligne du rapport qui lit le même StreamInfo, inchangée tant que l'index 18 n'est pas lu côté Kotlin.
fichiers: engine/src/main/cpp/android/AudioHost.h, engine/src/main/cpp/android/AudioHost.cpp, engine/src/main/cpp/android/JniBridge.cpp, engine/host-tests/moteur_v21_output.cpp
