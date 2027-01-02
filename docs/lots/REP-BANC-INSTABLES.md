# REP-BANC-INSTABLES : deux tests qui rougissent sans faute de l'appli

Rôle : CORRECTEUR (banc), discussion Fable (accord permanent de Benjamin du 2026-12-22 : cause pas claire ; le chef le lui signale en une ligne). Branche `eq/rep-banc-instables`. Base : intégration du moment.
Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; registre : `docs/audits/ultra/INSTABLES.md` ; raison : `docs/audits/ultra/METHODE-RAPIDE.md` (R4).

## Défauts
- I1. `com.pocketstudio.app.bench.LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle` (`BenchPristine.kt:240`) : tombé sur les CI 1146, 1154 et 1183 ; pas reproduit en 39 passages sur une machine le 2026-12-16.
- I2. `com.pocketstudio.app.library.WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters` : rouge selon l'ordre des classes, vert seul.
(`Coquille3SeatTest` est déjà réparé, 2026-12-17 : hors de ce lot.)

## Phrases d'acceptation
1. I2 : un test rejoue, dans la même JVM, l'ordre de classes qui le fait tomber : rouge avant, vert après ; la classe qui laisse un état sale est nommée.
2. I1 : d'abord une page de cause (ce qui a été essayé, ce qui a été mesuré, les artefacts des trois CI lus par `scripts/bench/ci-rouge.sh`) ; puis un test rouge qui reproduit la chute et sa correction, ou « bloqué : pas reproduit », avec la page.
3. Aucun test sauté, aucun délai allongé à l'aveugle, et aucun des deux tests ne vérifie moins qu'avant.

## Fichiers permis
`app/src/test/java/com/pocketstudio/app/bench/LiveSongRecorder.kt`, `app/src/test/java/com/pocketstudio/app/bench/BenchPristine.kt`, `app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsTest.kt`, un test neuf par défaut, son rapport sous `docs/audits/ultra/`. La classe qui salit l'état (I2) n'est pas connue d'avance : la nommer au chef (« bloqué : il me faut <fichier> »), il l'ajoute si elle est libre. Interdits : `app/src/main/**`, `scripts/**`, `ci.yml`. Hors liste = « bloqué ».

## Preuves
Petit Poucet : la page de cause s'écrit au fur et à mesure, un commit local à chaque étape. Commit « rouge: … » puis « vert: … » pour chaque défaut. I2 : vingt passages verts de suite dans l'ordre fautif. I1 : le nombre de passages joués et de chutes, écrit dans le « fini ». Relecture neuve en dernier. Ton « fini » donne les deux lignes à porter dans `docs/audits/ultra/INSTABLES.md` (le chef les écrit).

Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/audits/ultra/GABARIT-FICHES-V3.md`.
