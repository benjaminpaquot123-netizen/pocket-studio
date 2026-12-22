# C18-LIVE-4 : Pad Live et ses défis

Rôle : CORRECTEUR. Branche `eq/c18-live-4`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Ne pas fusionner `eq/cherche-live` : les tests rouges de tous les lots y sont mêlés ; les lire par `git show origin/eq/cherche-live:<chemin>`.
**Après : REP-PADLIVE, REP-T17-PADLIVE, REP-RESTES-B (`Challenge.kt`, `PadLiveScreen.kt`). Aucun fichier commun avec les autres C18-LIVE : peut marcher à côté.**
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RVM = A/rhythm/RhythmViewModel.kt. Lignes notées sur `3d7ac8d15`.

## Défauts, dans l'ordre (tests déjà écrits ; vert d'emblée = « déjà fait », avec le test en preuve)
1. **C18-live-32** (grave) Le groupe fait ce que son texte annonce. Aujourd'hui : un « Coup » du même groupe est rejoué au lieu de couper. Où : A/padlive/PadLiveController.kt:119-123 et 169 (`launchRow`, même faute) ; le texte promis : A/padlive/PadModes.kt:79. Tests : `…PriseTest#aHitOfTheSameGroupIsNotPlayedAgain`.
2. **C18-live-33** (gêne) Je lâche la touche : le son s’arrête, quelle que soit la page montrée. Aujourd'hui : un pad tenu au clavier reste bloqué si la page change. Où : A/padlive/PadLiveController.kt:96. Tests : `…PadsTest#aMidiPadHeldThroughAPageChangeStopsWhenLetGo`.
3. **C18-live-34** (gêne) Chaque page neuve se remplit, même si je vais vite. Aujourd'hui : une page ouverte pendant qu’une autre se remplit reste vide. Où : A/padlive/PadLiveController.kt:221. Tests : `…PadsTest#aPageOpenedWhileAnotherFillsGetsItsPackToo`.
4. **C18-live-35** (gêne) Si un pack ne se charge pas, l’appli me le dit. Aujourd'hui : un pack qui échoue ne dit rien. Où : A/padlive/PadLiveController.kt:255-258. Tests : `…PadsTest#aPackThatFailsIsSaid`.
5. **C18-live-36** (détail) Si je vide un pad du défi, l’appli refait le défi ou me dit quoi faire. Aujourd'hui : vider un pad du défi pendant l’essai : le défi attend un son qui ne viendra plus. Où : A/padlive/PadLiveController.kt:115-118 (un pad vide sort avant `challenge.tapped`), A/padlive/Challenge.kt:185-187 (`refresh` n’agit pas pendant l’essai). Tests : `…PadsTest#aChallengePadEmptiedDoesNotLeaveAnEndlessTry`.
6. **C18-live-37** (gêne) Mes étoiles restent gagnées quand j’annule autre chose. Aujourd'hui : annuler une modification plus ancienne enlève les étoiles gagnées. Où : A/padlive/Challenge.kt:294. Tests : `…PadsTest#undoingAnEarlierEditKeepsTheStars`.
7. **C18-live-38** (gêne) « Annuler » parle de ma dernière action, même après « Gros pads ». Aujourd'hui : après « Gros pads », « Annuler » se trompe de sujet. Où : A/padlive/PadLiveScreen.kt:226, 298. Tests : `…PadsEcranTest#undoAfterBigPadsNamesTheRightThing`.
8. **C18-live-39** (gêne) Avec TalkBack, « Filtre » et « Roulement » s’allument et s’éteignent. Aujourd'hui : « Filtre » et « Roulement » ne répondent pas à TalkBack. Où : A/padlive/PadLiveScreen.kt:905-910, 1026-1028. Tests : `…PadsEcranTest#theFilterAndTheRollAnswerTalkBack`.
9. **C18-live-40** (gêne) Je reviens à « Boucle » : ma boucle a sa longueur d’avant. Aujourd'hui : essayer « Coup » sur une boucle change sa longueur. Où : PM/PadLive.kt:165-166 (garder 4 pour un vrai « Coup » : PadLiveTest.kt:59). Tests : `…PadsTest#aLoopTriedAsAHitKeepsItsLength`.
10. **C18-live-41** (détail) Si je laisse le nom vide, le pad garde son nom entier. Aujourd'hui : un nom effacé lettre par lettre laisse sa première lettre. Où : A/padlive/PadLiveController.kt:197-201. Tests : `…PadsTest#aNameWipedLetterByLetterStays`.

« … » = `Cherche18Live`. Gestes et preuves : `docs/audits/ultra/cherche-18/live.md`.

## Fichiers permis
`A/padlive/{PadLiveController,PadLiveScreen,PadModes,Challenge}.kt` ; `PM/PadLive.kt`.
Tests rouges déjà écrits, sur `eq/cherche-live` : `T/Cherche18LivePriseTest.kt`, `T/padlive/Cherche18LivePadsTest.kt`, `T/padlive/Cherche18LivePadsEcranTest.kt`. Recopier dans les fichiers neufs du lot les seuls tests cités plus haut (et ce dont ils ont besoin), sans changer ce qu'ils vérifient ; ne jamais commiter un fichier `Cherche18*`. Neufs : tests `C18LivePads*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_live_4.json` (14 langues ; zone à déclarer par le chef dans `I18n.kt` avant l'ouverture) ; `docs/decisions/c18-live-4.md` ; `docs/audits/ultra/c18-live-4-rapport.md` et `c18-live-4-relecture.md`.
## Interdits
`RhythmViewModel.kt`, `PlayedTake.kt`, `PerfShare.kt` (C18-LIVE-5), `PadLivePages.kt`, `A/live/*`, le moteur. Et tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `AppRoot.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> » (le test recopié, joué rouge), puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent en dernier. Un test ancien qui contredit une phrase d'acceptation : le citer dans le rapport avant d'y toucher. À réparer ensemble : C18-live-34 et C18-live-35 (même `loadPack`).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18LivePads*` et `ChallengeControllerTest`, `PadLiveChallengeTest`, `PadLiveLetGoTest`, `F15ChallengePackTest`, `RepPadlive*` ; `./gradlew :project-model:test --tests '*I18nCatalogTest' --tests '*PadLiveTest'` ; `scripts/bench/garde-transverse.sh` en entier.
Puis rapport, relecture neuve par un sous-agent seule dans le dernier commit (« Verdict : 0 bloquant, 0 grave »), et `scripts/bench/pre-vol.sh c18 live-4` dit PRÊT.

**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. **Travailler en silence.** Un seul message à la fin : « fini <sha> » ou « bloqué : … ». **Regrouper ses lectures.** Tout demander en un appel, par tranches ; jamais en entier un fichier de plus de 2 000 lignes.
