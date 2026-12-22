# C18-LIVE-5 : prise jouée, partage et lecture

Rôle : CORRECTEUR. Branche `eq/c18-live-5`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Ne pas fusionner `eq/cherche-live` : les tests rouges de tous les lots y sont mêlés ; les lire par `git show origin/eq/cherche-live:<chemin>`.
**Après : C18-LIVE-1 et C18-LIVE-2 (`RhythmViewModel.kt`), REP-RVM, REP-T17-ANNULER, REP-T17-PARTAGE, REP-T17-PRISES, REP-PADLIVE, REP-T17-PADLIVE (`PlayedTake.kt`, `PerfShare.kt`).**
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RVM = A/rhythm/RhythmViewModel.kt. Lignes notées sur `3d7ac8d15`.

## Défauts, dans l'ordre (tests déjà écrits ; vert d'emblée = « déjà fait », avec le test en preuve)
1. **C18-live-42** (grave) Si ma prise ne peut pas être rangée, l’appli me le dit et je l’ai encore. Aujourd'hui : « Dans une brique » perd la prise et dit qu’elle est rangée. Où : A/padlive/PlayedTake.kt:243-246, RVM:5914, 5936, 5944. Tests : `…PadsTest#aTakeRefusedByTheBricksIsKept`.
2. **C18-live-43** (grave) Téléphone plein : l’appli me le dit, reste ouverte et garde ma prise. Aujourd'hui : téléphone plein : « Sur un pad » ferme l’appli et perd la prise. Où : A/padlive/PlayedTake.kt:221-224. Tests : `…PadsTest#aFullPhoneDoesNotLoseTheTake`.
3. **C18-live-44** (gêne) Le pad joue toute ma prise, ou l’appli me dit avant qu’elle est trop longue. Aujourd'hui : une longue prise à 5 temps est coupée. Où : A/padlive/PlayedTake.kt:226 (`coerceIn(1, LivePads.MAX_BEATS)`). Tests : `…PadsTest#aLongTakeInFiveKeepsAllItsBars`.
4. **C18-live-45** (gêne) Quatre mesures jouées font quatre mesures. Aujourd'hui : changer le tempo pendant la prise fausse sa longueur. Où : A/padlive/PlayedTake.kt:154 (`collect` lit le tempo à la fin ; bloquer le tempo ou finir la prise). Tests : `…PadsTest#aTempoChangedDuringTheTakeDoesNotMiscountIt`.
5. **C18-live-46** (gêne) Casque débranché : ma prise s’arrête et m’attend. Aujourd'hui : casque débranché ou « Arrêter » de la notification : la prise ne se termine pas. Où : RVM:10887-10897 (sans `padLive.played.endForCut()`, que `cutEverything` appelle l. 1074). Tests : `…PadsTest#headphonesOutDuringATakeEndsTheTake`.
6. **C18-live-47** (gêne) Pendant un appel, la musique ne part pas par-dessus. Aujourd'hui : ▶ pendant un appel joue par-dessus. Où : A/playback/PlaybackService.kt:114 (réponse de `requestAudioFocus` ignorée). Tests : `…AppelTest#playDuringACallDoesNotPlayOverIt`.
7. **C18-live-48** (gêne) L’appli me dit quel pad manque. Aujourd'hui : un pad dont le son est perdu manque sans un mot. Où : A/padlive/PerfShare.kt:166-175 et PM/LivePads.kt:175-178 (`sampleFiles` oublie `padLive.take.clips`) : les deux. Tests : `…PerfTest#aPadWithoutItsSoundIsNamed`.
8. **C18-live-49** (détail) L’appli me dit en mots simples ce qui bloque. Aujourd'hui : téléphone plein : un chemin de fichier s’affiche. Où : A/padlive/PerfShare.kt:188-191 (passer par `forUser()`, A/report/ErrorText.kt:16-22). Tests : `…PerfTest#aFullPhoneIsSaidInWords`.
9. **C18-live-50** (détail) La feuille d’une nouvelle perf repart de zéro. Aujourd'hui : une nouvelle perf montre les fichiers de l’ancienne. Où : A/padlive/PerfShare.kt:180, 210. Tests : `…PerfTest#aNewPerfDoesNotShowTheFilesOfTheOld`.
10. **C18-live-51** (détail) Chaque prise a son nom. Aujourd'hui : deux prises rangées en briques portent le même nom. Où : A/padlive/PlayedTake.kt:203. Tests : `…PadsTest#twoTakesInBricksHaveTwoNames`.

« … » = `Cherche18Live`. Gestes et preuves : `docs/audits/ultra/cherche-18/live.md`.

## Fichiers permis
`A/padlive/{PlayedTake,PerfShare}.kt` ; `A/playback/PlaybackService.kt` ; `A/rhythm/{PadSamples,RhythmViewModel}.kt` ; `PM/LivePads.kt`.
Tests rouges déjà écrits, sur `eq/cherche-live` : `T/padlive/Cherche18LivePadsTest.kt`, `T/playback/Cherche18LiveAppelTest.kt`, `T/padlive/Cherche18LivePerfTest.kt`. Recopier dans les fichiers neufs du lot les seuls tests cités plus haut (et ce dont ils ont besoin), sans changer ce qu'ils vérifient ; ne jamais commiter un fichier `Cherche18*`. Neufs : tests `C18LivePartage*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_live_5.json` (14 langues ; zone à déclarer par le chef dans `I18n.kt` avant l'ouverture) ; `docs/decisions/c18-live-5.md` ; `docs/audits/ultra/c18-live-5-rapport.md` et `c18-live-5-relecture.md`.
## Interdits
`A/live/*`, `PadLiveScreen.kt`, `PadLiveController.kt`, `Challenge.kt` (C18-LIVE-4), le moteur. Et tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `AppRoot.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> » (le test recopié, joué rouge), puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent en dernier. Un test ancien qui contredit une phrase d'acceptation : le citer dans le rapport avant d'y toucher. À réparer ensemble : C18-live-43 et C18-live-42 (n’abandonner la prise qu’une fois posée). C18-live-46 : ■ simple a la même suite de code ; avec des pads qui sonnent encore, la prise peut être voulue : ne pas y toucher, le dire dans le « fini ». Reprendre aussi dans `PerfShare.kt:168-169` la correction de C18-live-01 (C18-LIVE-1).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18LivePartage*` et `PadLiveTakeTest`, `PadLiveSceneTest`, `PadLiveExportTest`, `L19PerfShareCancelTest`, `PlaybackNotificationTest` ; `./gradlew :project-model:test --tests '*I18nCatalogTest' --tests '*LivePadsShapeTest' --tests '*LivePadPlanTest'` ; `scripts/bench/garde-transverse.sh` en entier.
Puis rapport, relecture neuve par un sous-agent seule dans le dernier commit (« Verdict : 0 bloquant, 0 grave »), et `scripts/bench/pre-vol.sh c18 live-5` dit PRÊT.

**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. **Travailler en silence.** Un seul message à la fin : « fini <sha> » ou « bloqué : … ». **Regrouper ses lectures.** Tout demander en un appel, par tranches ; jamais en entier un fichier de plus de 2 000 lignes.
