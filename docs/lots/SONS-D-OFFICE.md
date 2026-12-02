# Lot SONS-D'OFFICE (2026-12-02): note de suivi

Branche `eq/sons-d-office`. Rapport source : `docs/sons/SON-REEL-2026-12-02.md`. Décision du chef : A + B.

## D1 (A) : les sons de batterie des 37 styles voyagent dans l'appli
- Tâche Gradle `defaultSounds` (`app/build.gradle.kts`) : liste figée « pack/fichier sha256 » (bloc `default-sounds:begin … end`),
  prise sur l'étiquette publiée `sons-packs-6` par plages HTTP dans chaque zip (seulement les fichiers listés), vérifiée au sha,
  mise en cache dans `~/.gradle/caches/pocket-studio-default-sounds/`, écrite dans `app/build/generated/default-sounds/packs-defaut/`
  (jamais dans git ni sous `src/`), branchée en assets générés de chaque variante.
- Chaque pack d'office porte un `pack.json` réduit à ses sons, en version 0 : le vrai pack, téléchargé, le remplace.
- `PackStore.installed()` copie d'abord les packs d'office absents (une fois par empreinte de la liste, via `.part` puis renommage).
- Poids ajouté à l'APK : 137 fichiers, 2,74 Mo (liste) ; 2 764 550 octets sur le disque avec les 40 `pack.json` et l'index. Sous 3 Mo.
  Le rapport disait 132 fichiers / 2,66 Mo : les voix (vocal_chops) nommées sans extension sont résolues en `.flac`, une voix absente du
  catalogue n'apporte rien (SonReelTest vérifie la liste fichier par fichier avec les vrais packs).
- Repli : étiquette injoignable ou `--offline` sans cache : avertissement Gradle, index vide, la compilation passe ; DefaultSoundsTest le signale.
- Tests : `DefaultSoundsTest` (5), `SonReelTest` (liste = ce que jouent les styles, sha compris, avec `SON_REEL_PACKS`).

## D2 (B) : l'assistant télécharge seul les packs du style
- `WizardScreen.kt` : au choix d'un style, ses packs manquants (instrument compris) partent seuls, une fois par style et par lancement ;
  la carte « Les vrais sons du style » reste avec son avancement ; sans réseau, la carte reste et le repli joue.
- Coupé sous Robolectric (sauf test qui l'allume) : les bancs et les captures ne téléchargent rien.
- Test : `AutoStylePacksTest` (3).

## Tests de fin
- `:project-model:test` vert ; tests library touchés verts ; captures de l'assistant (`ScreenshotTest`) inchangées.
- `BrowserScreenshotTest` : 3 captures de rayons (`library_shelves`, `library_shelf_party`, `library_shelf_techno`) diffèrent,
  à l'identique sur la base `cc1b24de` sans ce lot : défaut d'avant, hors de ce lot (non réenregistrées).
- `shards.py policy` vert, 0 lien symbolique, `test_no_audio_in_git.py` vert.

## Hors liste, pour le chef
- Les bancs : `ps.defaultSounds=1` sous les propriétés de banc, donc les packs d'office sont copiés ; mais `BenchFlac.register` n'est appelé
  par `LiveSongRecorder` qu'avec `-Pbench.packs`. Sans cela, ces FLAC restent illisibles au banc et le kit intégré joue.
  Il faut une ligne dans `LiveSongRecorder.kt` (hors de ma liste) : `BenchFlac(app, PackStore.dir(app)).register()` avant d'ouvrir le morceau.
- Écoute avant-après : rendue avec `--packs` sur le dossier des sons d'office ; BenchFlac rendant des tons doux, un correctif local
  non commité lui a fait décoder les vrais FLAC (ffmpeg) le temps de l'écoute.
