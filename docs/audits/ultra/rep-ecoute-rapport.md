# REP-ECOUTE (rapport)

Base : `ccr-80af1a1b-mn0wec`. Branche : `eq/rep-ecoute`. Aucun « corrigé » : L-R1 et L-R2 sont « tentés » (pas encore constatés par un testeur neuf), T18-STEM et REV-L1091 « déjà faits ».

- L-R2 : tenté, en partie. `ps_live` joue une chanson séparée et sa copie au nouveau tempo ; `scripts/live-bench.sh` le vérifie à chaque passage, avec une chanson de sons purs. Un vrai projet Remix enregistré par l'appli n'y passe pas encore (voir la fin). Rouge 8693c655, vert 96a44474.
- T18-STEM : déjà fait par les chemins de l'appli : stem coupé (Mute) ou tout arrêté, puis tempo changé, rien ne revient (`remixson_cut_stem_stays_cut_across_tempo`, vert d'emblée, joué par `Engine`). En plus, `StemPlayer` seul relançait un lecteur arrêté si on lui donnait une position, un état que l'appli n'atteint pas : fermé aussi, rouge 1121ea59, vert 72181791.
- L-R1 : tenté. Rouge 1121ea59, vert 72181791. La relecture a trouvé que cette première version rendait muette une chanson choisie au-delà de sa fin, dont la copie plus longue a encore de la musique : rouge a336c26a, vert 93a2cb8c.
- REV-L1091 : déjà fait. `Hit.within` coupe déjà le triolet au bout de la boucle ; preuve f386d865, verte d'emblée.

mesure avant: chanson finie, niveau le plus fort après le changement de tempo 0,074 ; stem arrêté 0,162 ; chanson choisie au-delà de sa fin, première version du lot 0,000 ; banc : sortie 2, « unknown line: SONGSTEMS »
mesure après: 0,000 et 0,000 ; chanson choisie au-delà de sa fin 0,068 ; banc : tempo divisé par deux à 3 s, chanson entendue vers -17 dBFS jusqu'à sa fin, à la bonne place, puis silence

tests: aucun : lot du moteur, du banc et du modèle, sans test dans l'appli ; joué par :project-model:test (RepEcouteTrioletTest), scripts/host-tests.sh et scripts/live-bench.sh
tests moteur: remixson_finished_song_stays_over_across_tempo, remixson_stopped_song_stays_stopped_across_tempo, remixson_unheard_songs_longer_copy_is_heard, remixson_cut_stem_stays_cut_across_tempo
fichiers: engine/bench/ps_live.cpp scripts/live-bench.sh scripts/bench/test_live_bench_report.py engine/src/main/cpp/core/StemPlayer.cpp engine/src/main/cpp/core/StemPlayer.h engine/host-tests/remixson_tests.inc project-model/src/test/kotlin/com/pocketstudio/model/RepEcouteTrioletTest.kt docs/decisions/rep-ecoute.md docs/audits/ultra/rep-ecoute-rapport.md docs/audits/ultra/rep-ecoute-relecture.md

## Chemins

chemin: banc, écoute en direct | test: LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle

Ce test est celui que lance `scripts/live-bench.sh` : il enregistre les styles, il ne contient pas de chanson séparée. Les vraies preuves du lot sont ailleurs que dans `app/src/test`, seul dossier que le contrôle du rapport accepte :

- Banc, chanson séparée jouée, au nouveau tempo, retirée, numéro inconnu : bloc « separated song » de `scripts/live-bench.sh`.
- Remix, une piste finie puis le tempo changé : `remixson_finished_song_stays_over_across_tempo`.
- Remix, un stem coupé ou tout arrêté, puis le tempo changé : `remixson_cut_stem_stays_cut_across_tempo` ; `StemPlayer` seul : `remixson_stopped_song_stays_stopped_across_tempo`.
- Remix, chanson choisie au-delà de sa fin, puis sa copie plus longue : `remixson_unheard_songs_longer_copy_is_heard`.
- Rythme, triolet au bout, boucle du pad raccourcie, motif raccourci, boucle rallongée : les trois tests de `RepEcouteTrioletTest`.

## Ce qui reste, hors des fichiers de la fiche

- L'enregistreur de l'appli (`app/src/test/java/com/pocketstudio/app/bench/RecordingSink.kt:84` et 91) n'écrit pas encore les lignes `SONGSTEMS` : un projet Remix enregistré par l'appli ne se rejoue donc pas tout seul dans `ps_live`. Le banc sait jouer la chanson ; il manque l'enregistrement.
- `ps_render` (`engine/bench/ps_render.cpp:207`), l'export du banc, ne sait toujours que vider les stems.
- T18-STEM est prouvé dans le moteur, pas rejoué sur l'écran.
- `RepEcouteTrioletTest` refait le calcul de l'envoi avec `Hit.within` ; il ne passe pas par `RhythmViewModel.pushHitNow`.
- Défaut plus ancien que le lot, vu à la relecture, lu dans le code et pas rejoué : projet plus lent que la chanson, copie encore en calcul, ▶ lancé loin dans le morceau. `remixStemStart` (`project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt:143`) compte déjà au tempo du projet, et `StemPlayer::install` multiplie encore ce départ par le rapport : la copie jouerait trop loin jusqu'au prochain ▶. À prouver par un test rouge, dans un autre lot.
- Retour du paquet 44 : le contrôle neuf de `scripts/live-bench.sh` passait avant le bloc du rapport, et `scripts/bench/test_live_bench_report.py` lançait le premier bloc Python venu (2 tests rouges sur 2). Le test vise maintenant le bloc du rapport par sa ligne de lancement, attentes inchangées : vert 9af8f21c6, self-test entier vert (389 verts, 0 rouge, 167 sautés). Fichier hors de la fiche, permis par le chef pour ce seul retour. Aucun autre script ne lit les blocs de `live-bench.sh`.
