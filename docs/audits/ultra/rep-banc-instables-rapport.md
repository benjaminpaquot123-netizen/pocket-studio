# REP-BANC-INSTABLES : rapport et pages de cause

Branche `eq/rep-banc-instables`, partie de `ccr-80af1a1b-mn0wec`. Écrit au fil de l'eau (Petit Poucet).

## I2 : `WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters`

### Constat (mesuré, 2026-12-22)
- `./gradlew :app:testDebugUnitTest --tests '*Wizard*' --offline` : 76 tests, 1 rouge :
  `WizardPlainWordsTest.kt:91`, « The component with TestTag = 'wizard_plain_words' is not displayed! ».
  La classe seule : verte.
- Rejeu dans une seule JVM (`JUnitCore.runClasses`), les dix classes « Wizard » jouées avant elle : rouge, même message.
- Bissection : chaque classe seule devant elle : 0 rouge sur 10. Retrait une à une : il en faut deux, dans cet ordre.
  Ordre minimal fautif : `L35WizardFoldsTest` → `Restes4WizardPreviewTest` → `WizardPlainWordsTest`.

### Cause (prouvée par sonde, pas par impression)
Sonde jetable (non commitée) : même écran que le test, lecture du magasin de plis et du cache des titres.

| Classes jouées avant | pli « Kick (grosse caisse) » dans le magasin | cache du titre avant / après | hauteur de la carte |
|---|---|---|---|
| L35 seule | plié | 64 / 64 | 411 dp (ouverte) |
| Restes4 seule | ouvert | 192 / 64 | 411 dp (ouverte) |
| L35 puis Restes4 | plié | 192 / 64 | 80 dp (pliée) : les mots simples sont coupés |

1. `app/src/test/java/com/pocketstudio/app/library/L35WizardFoldsTest.kt:46` (`aFoldedLineCardStillShowsItsSwitch`) plie la
   carte du kick par un clic sur son titre. Elle ne fournit pas de magasin de plis : le pli va dans le défaut de
   `LocalFoldStore` (`ui-components/src/main/java/com/pocketstudio/ui/Components.kt:110`), un seul magasin en mémoire
   pour tout le processus. Rien ne le remet à zéro entre deux tests (`BenchPristine` ne connaît pas les plis).
2. `app/src/test/java/com/pocketstudio/app/library/Restes4WizardPreviewTest.kt:22` montre la même carte en xxhdpi : elle
   laisse la hauteur du titre en pixels (192) dans le cache statique `headerBottoms` (`Components.kt:157` et `:162`).
3. `WizardPlainWordsTest` (densité 1) montre l'assistant sans magasin de plis à lui : la carte part avec 192, le
   titre se mesure à 64, la valeur change, la carte se recompose et se plie (`Components.kt:181`).
   `wizard_plain_words` existe mais il est coupé : « is not displayed ».

Classes qui salissent : **`L35WizardFoldsTest`** (le pli fuit) avec la complicité de **`Restes4WizardPreviewTest`**
(le cache en pixels d'une autre densité). Les deux sont hors de ma liste de fichiers.

### Trouvaille hors lot (à trier par le chef, non touchée : `ui-components/src/main/**`)
Ligne « L35 seule » du tableau : le pli est bien dans le magasin, le cache vaut la mesure (64), et la carte s'affiche
**ouverte** (411 dp). Elle ne se plie que si la hauteur mesurée diffère du cache. Hypothèse, non prouvée : la clé du pli
est écrite pendant la composition du titre (`Components.kt:288-290`), après que la carte l'a lue (`:181`), et cette
écriture ne recompose pas la carte. Si c'est aussi vrai dans l'appli, une carte pliée par l'utilisateur peut se rouvrir
à l'affichage suivant. À vérifier par un test d'appli avant d'en dire plus.

### Rouge
`app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsOrderTest.kt` joue les trois classes dans l'ordre
fautif, dans sa JVM : rouge (1 test, 1 échec, 17 s).

### Vert
`app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsTest.kt` : ses trois écrans reçoivent leur propre
magasin de plis (`OwnFolds`, un `MemoryFoldStore` neuf), comme `FoldTest` et `L34ScreenWordsTest`. Aucune vérification
retirée, aucun délai touché.
- `WizardPlainWordsOrderTest` (ordre fautif, même JVM) : 20 passages de suite, 20 verts, 0 chute.
- `--tests '*Wizard*'` : 77 tests, 0 rouge, 35 sautés (les captures, sautées hors `recordRoborazzi`, comme avant).

### Après la relecture neuve (grave G1, mineurs M1 et M2)
Le relecteur a vu juste : en jouant `L35WizardFoldsTest` dans sa JVM, le test d'ordre laissait lui-même le pli du kick
aux classes suivantes de son lot de CI. Corrigé dans le même fichier : une quatrième classe, `DefaultFoldsOpenAgain`,
passe en dernier et rouvre toutes les cartes du magasin de plis par défaut (`unfoldAll`). Le test d'ordre refuse aussi
tout test sauté ou arrêté sur une hypothèse, vérifie que les quatre classes ont tourné dans l'ordre, et donne trois
lignes du message de chaque échec. Rejoué : 5 passages verts de plus (25 en tout, 0 chute) ; `--tests '*Wizard*'` avec
la classe neuve : 78 tests, 0 rouge, 35 sautés ; `shards.py selftest` et `policy` : OK ; `garde-transverse.sh` : VERT
(14 classes, 551 tests).

### Reste, hors de ma liste (pour le chef)
La fuite elle-même vit encore : toute autre classe qui montre la carte du kick après ces deux-là, sans magasin à elle,
tombera pareil. Remède proposé (un lot banc) : `BenchPristine` remet à zéro le magasin de plis par défaut et le cache
`headerBottoms` entre deux tests (il faut une porte d'accès dans `ui-components`), ou `L35WizardFoldsTest` joue avec
son propre `MemoryFoldStore`.

## I1 : `LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle` (page de cause)

### Ce que dit la ligne rouge
`BenchPristine.kt:240` (le vrai fichier : `app/src/test/java/com/pocketstudio/app/human/BenchPristine.kt:240` ; le chemin
`bench/BenchPristine.kt` de la fiche n'existe pas) est l'`AssertionError` de `uncaughtError` : « uncaught exception(s) of
coroutines during it (or after the test before it ended) ». Ce n'est donc pas le son qui tombe : une coroutine de
l'appli a jeté une exception que personne n'a attrapée, pendant l'enregistrement (ou juste avant), et le banc la rend
rouge. Laquelle ? C'est toute la question.

### Les trois CI, lues
`scripts/bench/ci-rouge.sh <run>` ne sert pas ici : il passe par `gh run download` (refusé dans cette machine) et cherche
l'artefact `unit-test-reports`, que le job « Sound benches (live listening) » ne produit pas (seul le run 1183 en a un,
et `LiveSongRecorder` y est simplement sauté, faute de `-Pbench.live`). Les artefacts `live-bench` ont été téléchargés
par `gh api …/actions/artifacts/<id>/zip` et lus à la main.

| CI | run | sha | date | tentative 1 | tentative 2 |
|---|---|---|---|---|---|
| 1146 | 49135489412 | d7b2c2755 | 2026-12-13 | rouge, 6 min 4 s | verte, 5 min 47 s |
| 1154 | 49576354352 | 6c51a7235 | 2026-12-15 | rouge, 5 min 13 s | verte, 7 min 39 s |
| 1183 | 49755392513 | 5743fabe4 | 2026-12-16 08:38 | rouge, 6 min 15 s | verte pour ce job, 5 min 21 s |

- L'artefact de chaque tentative rouge (21 Ko environ) ne contient **que `gradle.log`** : ni `log/`, ni `report.md`.
- Les trois `gradle.log` rouges disent la même chose, et rien de plus : `LiveSongRecorder >
  recordsTheLivePlaybackOfEveryStyle FAILED`, `java.lang.AssertionError at BenchPristine.kt:240`, `2 tests completed,
  1 failed`. Gradle n'écrit pas le message de l'exception dans son journal, et le XML JUnit du job n'est pas gardé.
- Les durées rouges (5 à 6 min) valent les durées vertes : la chute arrive à la fin de l'enregistrement, pas au début
  (pas un arrêt net au premier morceau).
- Conclusion : **l'identité de l'exception est perdue pour les trois chutes**. Aucune des trois ne dit le morceau, la
  classe de l'exception ni sa pile.

### Ce qui a changé depuis
- `4af287441` (2026-12-16 22:15, lot S0 v37) : chaque morceau vérifie les exceptions non attrapées après son nettoyage
  (`LiveSongRecorder.kt:162`), le test en vérifie le reste à la fin (`:165`), et le texte entier (classe, message, pile)
  s'écrit dans `OUT/log/uncaught.txt` (`:171-178`), dossier que l'artefact `live-bench` garde. Les trois chutes sont
  **antérieures** à ce commit : c'est pour cela qu'elles sont muettes.
- `c9be81c99` (2026-12-16 18:20, lot BANC-PRISTINE-V36) : tout test Robolectric part avec le catalogue des packs épinglé
  (`StrictTestApplication.kt:24`, `PinnedPackCatalogue.byDefault()`), donc plus aucun appel à github.com pendant
  l'enregistrement. Les trois chutes sont antérieures à ce commit aussi.

### Ce qui a été mesuré
- CI, depuis la dernière chute : les 47 runs qui suivent le 1183 (n° 1184 à 1230), job « Sound benches (live
  listening) », toutes tentatives : 57 passages relevés = **44 verts, 0 rouge**, 7 sautés (étendue de la CI), 6 annulés
  (1195, 1209, 1218, 1219, 1220, 1223).
- Lot S0 (2026-12-16, `docs/audits/ultra/INSTABLES.md`) : 0 rouge sur 19 passages (sous 3 et 7 boucles CPU, sur un seul
  cœur, catalogue lent de 7 s, catalogue réel), puis 20 sur 20 avec `4af287441`.
- Ce lot (2026-12-22, tête `2ef10258`, 4 cœurs) : l'enregistrement lancé comme `scripts/live-bench.sh` le lance
  (`LiveSongRecorder` et `PreviewLevelBench`, `--max-workers=1`, `-Pbench.seconds=150`, `ps_render` construit), les 37
  morceaux à chaque fois : **3 passages, 0 chute** (1 au calme, 218 s ; 1 sous 6 boucles CPU et une écriture disque en
  continu, 258 s ; 1 sous 12 boucles CPU, 261 s). Aucun `uncaught.txt`.

Total connu depuis la dernière chute : 44 passages de CI et 42 passages hors CI (19 + 20 + 3), **0 chute**.

### Verdict : pas reproduit
Aucun test rouge ne reproduit la chute, donc aucune correction : en écrire une serait deviner. Rien n'a été touché dans
`LiveSongRecorder.kt` ni dans `BenchPristine.kt` ; le test vérifie exactement ce qu'il vérifiait.

Deux lectures possibles, aucune prouvée :
1. La cause a disparu avec `c9be81c99` (plus de réseau pendant l'enregistrement). Pour elle : les trois chutes le
   précèdent, 0 chute sur 44 passages de CI depuis (avant : 3 chutes en 38 runs, du 1146 au 1183). Contre elle :
   `SoundLibraryViewModel.refreshPacks` attrape déjà les échecs du catalogue (`SoundLibraryViewModel.kt:325`), et le lot
   S0 n'a rien fait tomber avec un catalogue lent ni avec le vrai.
2. La cause dort encore et tombe moins d'une fois sur 44.

Ce qui tranchera : la prochaine chute, si elle vient. Depuis `4af287441`, elle laissera dans l'artefact `live-bench`
le fichier `log/uncaught.txt` (le morceau, la classe de l'exception, sa pile) : le lot de correction partira de là, avec
un vrai rouge.

Limite connue de cet instrument (proposition, non faite : pas de test rouge pour la justifier) : une exception relevée
par `BenchPristine` hors du corps du test (`BenchPristine.kt:175` et `:345`, à la fin d'un test) reste muette en CI, car
`gradle.log` n'a que la ligne et le job ne garde pas le XML JUnit. Remède hors de ma liste : garder
`app/build/test-results/` dans l'artefact du job (`ci.yml`, interdit ici).

## Écarts de la fiche et rouges hérités
- La fiche nomme `app/src/test/java/com/pocketstudio/app/bench/BenchPristine.kt` : ce fichier n'existe pas. Le vrai est
  `app/src/test/java/com/pocketstudio/app/human/BenchPristine.kt` (lu, non modifié).
- `scripts/bench/ci-rouge.sh` ne lit pas les rouges du job « Sound benches » (voir plus haut) : à savoir pour le
  prochain lot.
- Rouges hérités, notés et non réparés (REP-CI-42 les répare) :
  `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` et `TutoJourneyPart1Test`, `TutoJourneyPart2Test`,
  `TutoJourneyPart3Test#theWholeCourse`.

## Lignes proposées pour `docs/audits/ultra/INSTABLES.md` (le chef les écrit)
- 2026-12-22, lot REP-BANC-INSTABLES, RÉGLÉ (2ef10258) `com.pocketstudio.app.library.WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters` : rouge après `L35WizardFoldsTest` puis `Restes4WizardPreviewTest` dans la même JVM (le pli du kick reste dans le magasin de plis par défaut, le cache `headerBottoms` garde 192 px d'un écran xxhdpi : la carte se plie et coupe les mots). Le test a son propre magasin de plis ; `WizardPlainWordsOrderTest` rejoue l'ordre fautif (puis `DefaultFoldsOpenAgain` rouvre les cartes du magasin par défaut) : 25 passages, 0 chute. La fuite reste pour toute autre classe sans magasin à elle (remise à zéro à faire dans `BenchPristine`, avec une porte dans `ui-components`).
- 2026-12-22, lot REP-BANC-INSTABLES, NON REPRODUIT `com.pocketstudio.app.bench.LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle` (BenchPristine.kt:240) : les artefacts des CI 1146, 1154 et 1183 n'ont que `gradle.log` (une ligne, ni message ni pile) ; 0 chute sur 44 passages de CI depuis le 1183 et sur 3 passages ici (au calme, sous 6 boucles CPU et écriture disque, sous 12 boucles CPU). Les trois chutes précèdent `c9be81c99` (catalogue épinglé) et `4af287441` (`log/uncaught.txt`) : la prochaine chute dira le morceau et la pile. Page de cause : `docs/audits/ultra/rep-banc-instables-rapport.md`.

## Preuves
Détail des passages : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.library.WizardPlainWordsOrderTest' --offline --rerun` (rouge à `bbe9b412`, vert à `2ef10258`, 20 passages de suite verts, puis 5 à `3819ceea`) ; `--tests 'com.pocketstudio.app.library.WizardPlainWordsTest'` (6 verts) ; `--tests '*Wizard*' --tests '*DefaultFoldsOpenAgain' --rerun` (78 tests, 0 rouge, 35 sautés) ; `LiveSongRecorder` et `PreviewLevelBench` avec `-Pbench.live` (3 passages, 0 chute) ; `python3 scripts/ci/shards.py selftest` et `policy` : OK ; `scripts/bench/garde-transverse.sh` : VERT.
tests: *WizardPlainWordsOrderTest, *WizardPlainWordsTest, *DefaultFoldsOpenAgain
fichiers: app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsOrderTest.kt, app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsTest.kt, docs/audits/ultra/rep-banc-instables-rapport.md, docs/audits/ultra/rep-banc-instables-relecture.md
chemin: assistant, étape du kick (mode simple) | test: WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters
chemin: assistant, étape du kick après d'autres classes | test: WizardPlainWordsOrderTest#thePlainWordsShowAfterOtherClassesFoldedTheKickCard
chemin: magasin de plis par défaut | test: DefaultFoldsOpenAgain#everyCardOfTheDefaultStoreIsOpen
