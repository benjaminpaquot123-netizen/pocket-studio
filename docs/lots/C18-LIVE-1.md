# C18-LIVE-1 : les prises du Live

Rôle : CORRECTEUR. Branche `eq/c18-live-1`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Ne pas fusionner `eq/cherche-live` : les tests rouges de tous les lots y sont mêlés ; les lire par `git show origin/eq/cherche-live:<chemin>`.
**Après : REP-RVM, REP-T17-ANNULER, REP-T17-PARTAGE, REP-T17-PRISES (ils tiennent `RhythmViewModel.kt`). Un seul lot à la fois sur ce fichier.**
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RVM = A/rhythm/RhythmViewModel.kt. Lignes notées sur `3d7ac8d15`.

## Défauts, dans l'ordre (tests déjà écrits ; vert d'emblée = « déjà fait », avec le test en preuve)
1. **C18-live-01** (grave) La boucle que j’ai entendue calée pendant la prise est calée aussi quand je réécoute. Aujourd'hui : une boucle d’un autre tempo se décale dans « Pads live ». Où : RVM:6018-6023 (le direct cale par 882-894, `TempoFits.want`), A/padlive/PerfShare.kt:168-169 (même faute). Tests : `…PerfTest#aLoopOfAnotherTempoStaysOnTheBeatInTheTake`.
2. **C18-live-02** (grave) Ce que j’ai joué pendant la prise y est, même si j’ai vidé le pad ensuite. Aujourd'hui : un pad vidé pendant une prise perd ce qu’il a joué. Où : RVM:6120, PM/LivePadTake.kt:30 (`spans`). Tests : `…PriseTest#aPadClearedDuringATakeKeepsWhatItPlayed`.
3. **C18-live-03** (grave) Toute boucle entendue pendant la prise est dans la prise. Aujourd'hui : une boucle en attente au moment de ● manque dans la prise. Où : RVM:5643 (`performancePadsAtStart` ne garde que l’état 2). Tests : `…PriseTest#aLoopWaitingWhenRecordIsPressedIsInTheTake`.
4. **C18-live-04** (gêne) Après ma prise, la suite de la chanson sonne comme avant, même si j’ai touché un effet au dernier moment. Aujourd'hui : un effet allumé sur le dernier temps d’une prise reste allumé jusqu’au bout de la chanson. Où : PM/Performance.kt:377-382 (`writeTake`). Tests : `…PriseModelTest#anEffectTappedOnTheLastBeatEndsWithTheTake`.
5. **C18-live-05** (gêne) Un effet annulé avant de partir ne laisse rien dans ma prise. Aujourd'hui : « Tout remettre » pendant l’attente d’un effet écrit quand même l’effet. Où : RVM:5146 (`livePressLine.clear()` sans oublier le geste dans la prise, voir 5080-5097). Tests : `…PriseTest#resetWhileAnEffectWaitsWritesNothing`.
6. **C18-live-06** (gêne) La prise joue le coup comme je l’ai entendu. Aujourd'hui : deux taps rapides sur un « Coup » l’écrivent deux fois au même endroit. Où : PM/LivePadTake.kt:30 (`spans`). Tests : `…PriseModelTest#aOneShotTappedTwiceBeforeItsBeatIsNotWrittenTwice`.
7. **C18-live-07** (détail) Annuler la prise n’enlève que la prise. Aujourd'hui : annuler une prise change aussi le nombre de lignes de la grille. Où : PM/Performance.kt:315-318. Tests : `…PriseModelTest#undoingATakeKeepsTheGridSize`.
8. **C18-live-08** (détail) L’appli ne m’annonce la fin de la prise que si elle va vraiment s’arrêter. Aujourd'hui : fausse alerte « Plus aucune partie possible : la prise va s’arrêter. ». Où : RVM:5539-5546, 5629, 6202. Tests : `…PriseTest#replacingALongSongDoesNotSayTheSongIsFull`.

« … » = `Cherche18Live`. Gestes et preuves : `docs/audits/ultra/cherche-18/live.md`.

## Fichiers permis
`A/rhythm/RhythmViewModel.kt` ; `A/audio/PadBounce.kt` ; `PM/{LivePadTake,Performance}.kt`.
Tests rouges déjà écrits, sur `eq/cherche-live` : `T/padlive/Cherche18LivePerfTest.kt`, `T/Cherche18LivePriseTest.kt`, `TM/Cherche18LivePriseModelTest.kt`. Recopier dans les fichiers neufs du lot les seuls tests cités plus haut (et ce dont ils ont besoin), sans changer ce qu'ils vérifient ; ne jamais commiter un fichier `Cherche18*`. Neufs : tests `C18LivePrises*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_live_1.json` (14 langues ; zone à déclarer par le chef dans `I18n.kt` avant l'ouverture) ; `docs/decisions/c18-live-1.md` ; `docs/audits/ultra/c18-live-1-rapport.md` et `c18-live-1-relecture.md`.
## Interdits
`A/padlive/*` (C18-LIVE-4 et 5), `A/live/*` (C18-LIVE-3), le moteur. Et tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `AppRoot.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> » (le test recopié, joué rouge), puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent en dernier. Un test ancien qui contredit une phrase d'acceptation : le citer dans le rapport avant d'y toucher. À réparer ensemble : C18-live-02 et C18-live-03. C18-live-01 a la même faute dans `A/padlive/PerfShare.kt:168-169` : la laisser à C18-LIVE-5, le dire dans le « fini ».
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18LivePrises*` et `LiveTakeUndoTest`, `PadLiveTakeTest`, `PadLiveTakeAfterTest`, `PartPlayDuringTakeTest` ; `./gradlew :project-model:test --tests '*I18nCatalogTest' --tests '*C18LivePrises*' --tests '*RecordTakesTest' --tests '*LivePadTakeTest' --tests '*PerformanceTakeTest'` ; `scripts/bench/garde-transverse.sh` en entier.
Puis rapport, relecture neuve par un sous-agent seule dans le dernier commit (« Verdict : 0 bloquant, 0 grave »), et `scripts/bench/pre-vol.sh c18 live-1` dit PRÊT.

**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. **Travailler en silence.** Un seul message à la fin : « fini <sha> » ou « bloqué : … ». **Regrouper ses lectures.** Tout demander en un appel, par tranches ; jamais en entier un fichier de plus de 2 000 lignes.
