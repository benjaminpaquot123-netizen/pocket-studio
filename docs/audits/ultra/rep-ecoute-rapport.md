# REP-ECOUTE (rapport)

Base : `ccr-80af1a1b-mn0wec`. Branche : `eq/rep-ecoute`. Tout est « tenté » (pas encore constaté par un testeur neuf).

- L-R2 : tenté. `ps_live` joue une chanson séparée et sa copie au nouveau tempo ; `scripts/live-bench.sh` le vérifie à chaque passage. Rouge 8693c655, vert 96a44474.
- T18-STEM : tenté. Même cause que L-R1. Rouge 1121ea59, vert 72181791.
- L-R1 : tenté. Rouge 1121ea59, vert 72181791.
- REV-L1091 : déjà fait. `Hit.within` coupe déjà le triolet au bout de la boucle ; preuve f386d865, verte d'emblée.

mesure avant: chanson finie, niveau le plus fort après le changement de tempo 0,074 ; stem arrêté 0,162 ; banc : sortie 2, « unknown line: SONGSTEMS »
mesure après: 0,000 et 0,000 ; banc : chanson entendue de la 2e à la 11e seconde, vers -17 dBFS, tempo changé à 3 s

tests: aucun : lot du moteur, du banc et du modèle, sans test dans l'appli ; joué par :project-model:test (RepEcouteTrioletTest), scripts/host-tests.sh et scripts/live-bench.sh
tests moteur: remixson_finished_song_stays_over_across_tempo, remixson_stopped_song_stays_stopped_across_tempo
fichiers: engine/bench/ps_live.cpp scripts/live-bench.sh engine/src/main/cpp/core/StemPlayer.cpp engine/host-tests/remixson_tests.inc project-model/src/test/kotlin/com/pocketstudio/model/RepEcouteTrioletTest.kt docs/decisions/rep-ecoute.md docs/audits/ultra/rep-ecoute-rapport.md docs/audits/ultra/rep-ecoute-relecture.md

## Chemins

chemin: banc, écoute en direct | test: LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle

Ce test est celui que lance `scripts/live-bench.sh` : il enregistre les styles, il ne contient pas de chanson séparée. Les vraies preuves du lot sont ailleurs que dans `app/src/test`, seul dossier que le contrôle du rapport accepte :

- Banc, chanson séparée jouée, au nouveau tempo, retirée, numéro inconnu : bloc « separated song » de `scripts/live-bench.sh`.
- Remix, une piste finie puis le tempo changé : `remixson_finished_song_stays_over_across_tempo`.
- Remix, un stem arrêté puis le tempo changé : `remixson_stopped_song_stays_stopped_across_tempo`.
- Rythme, triolet au bout, boucle du pad raccourcie, motif raccourci, boucle rallongée : les trois tests de `RepEcouteTrioletTest`.

## Ce qui reste, hors des fichiers de la fiche

- L'enregistreur de l'appli (`app/src/test/java/com/pocketstudio/app/bench/RecordingSink.kt:84` et 91) n'écrit pas encore les lignes `SONGSTEMS` : un projet Remix enregistré par l'appli ne se rejoue donc pas tout seul dans `ps_live`. Le banc sait jouer la chanson ; il manque l'enregistrement.
- `ps_render` (`engine/bench/ps_render.cpp:207`), l'export du banc, ne sait toujours que vider les stems.
- T18-STEM est prouvé dans le moteur, pas rejoué sur l'écran.
