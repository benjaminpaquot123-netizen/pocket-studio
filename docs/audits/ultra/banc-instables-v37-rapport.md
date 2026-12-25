# Lot S0 v37 : « BANC-INSTABLES-V37 » (rapport)

Base : `d830862a6`. Branche : `eq/banc-instables-v37`. Tout est « tenté » (pas encore constaté par un testeur neuf).

- S0-1 `BenchSelfTest#theScreenInTextWritesWhatIsDrawnNotTalkBacksNames` : déjà fait par 27fdbc07 (lecture du milieu et des lignes sur la même image stable ; cause : entrée animée du bouton ↷ de la rangée du bas). Preuve : 20/20 seul, 20/20 avec sa voisine de shard BenchSnapshotPumpTest, aucun test sauté.
- S0-2 `LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle` (BenchPristine.kt:240) : non reproduit (0 rouge sur 19 passages variés, puis 20/20 d'affilée avec PreviewLevelBench). 4af28744 : chaque chanson vérifie les exceptions non attrapées après son nettoyage et écrit style et pile dans OUT/log/uncaught.txt. Piste non prouvée : les 3 retombées précèdent c9be81c99 (catalogue épinglé).
- Garde transverse : vert (14 classes, 551 tests). Self-test du banc : vert (388 verts, 0 rouge).

corrige: S0-1 | gravité: moyen | rejeu impossible : déjà fait par 27fdbc07, preuve en boucles 20/20
corrige: S0-2 | gravité: moyen | rejeu impossible : non reproduit ici en 39 passages, instrumenté par 4af28744

tests: *BenchSelfTest *BenchSnapshotPumpTest *LiveSongRecorder *PreviewLevelBench

fichiers: app/src/test/java/com/pocketstudio/app/bench/LiveSongRecorder.kt, docs/audits/ultra/INSTABLES.md

## Chemins

chemin: Banc > lecture de l'écran en texte | test: BenchSelfTest#theScreenInTextWritesWhatIsDrawnNotTalkBacksNames
chemin: Banc > écoute en direct de chaque style | test: LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle
