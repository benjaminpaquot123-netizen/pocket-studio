# C18-MOTEUR-4 : prises, retouches et écoutes

Rôle : CORRECTEUR. Branche `eq/c18-moteur-4`, partie de l'intégration ; la fusionner avant la relecture. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après** : REP-RVM, REP-T17-ANNULER, REP-T17-PARTAGE et REP-T17-PRISES (`RhythmViewModel`) ; REP-PADLIVE, REP-RESTES-B et REP-T17-PADLIVE (`Challenge`, `PerfShare`) ; REP-GUIDE et REP-T17-SONS (`SoundLibraryViewModel`). Indépendant de C18-MOTEUR-1 à 3.
Vérifier aussi qu'aucun lot `C18-*` d'une autre zone ne tient un de ces fichiers.

## Défauts, dans l'ordre (gestes, causes et mesures : `docs/audits/ultra/cherche-18/moteur.md`, même numéro ; code lu à `3d7ac8d15`)
1. **C18-moteur-29** (grave) Dans ma prise, chaque pad sonne à la même hauteur et dure aussi longtemps que quand je l'ai joué. Où : `PadBounce.kt:40-57` ; appelé par `RhythmViewModel.kt:6023` et `PerfShare.kt:94`. Rouge : `aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars`.
2. **C18-moteur-30** (grave) Dans ma prise, une boucle qui suit le tempo reste calée sur la batterie, comme en jouant. Où : `RhythmViewModel.kt:6010-6023` (la copie étirée n'est pas passée, comparer `:883-898`), `PadBounce.kt:60-78`. Rouge : `aLoopThatFollowsTheTempoFollowsItInTheTake`.
3. **C18-moteur-31** (grave) Les mesures que je refais remplacent exactement ces mesures-là, quel que soit le fichier. Où : `RhythmViewModel.kt:2806-2816`, `AudioEdits.kt:99-131`. Rouge : `redoneBarsOfA44100SoundFallInTheirBars`.
4. **C18-moteur-32** (grave) La mesure refaite est là en entier, à sa place, même si l'ancienne prise commençait au milieu. Où : `AudioEdits.kt:101` ; `RhythmViewModel.kt:2820-2825` garde l'ancien départ de la prise (le test ne juge que la longueur : la place reste à prouver par le correcteur). Rouge : `redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart`.
5. **C18-moteur-36** (grave) Le défi me joue l'exemple en entier, quels que soient mes sons. Où : `Challenge.kt:336,235-239`. Rouge : `theChallengesExampleIsHeardWithSoundsAt44100`.
6. **C18-moteur-34** (gêne) Quand j'importe un fichier 5.1, la voix reste au milieu. Où : `AudioDecoder.kt:244-272`. Rouge : `theVoiceOfAFiveOneFileStaysInTheMiddle`.
7. **C18-moteur-35** (gêne) Quand je débranche mon casque, l'écoute s'arrête et le bouton le montre. Où : `PcmPlayer.kt:19-53` ; `SoundLibraryViewModel.kt:302,503-557` (le bouton doit aussi revenir à l'arrêt). Rouge : `aLibraryPreviewStopsWhenTheHeadphonesAreUnplugged`.
8. **C18-moteur-33** (détail) Si je ne touche pas au début, l'attaque reste intacte. Où : `AudioEdits.kt:74-92`. Rouge : `keepingTheStartOfASoundKeepsItsAttack`.

29, 31 et 36 ont la même cause : une seule conversion à 48 kHz, partagée. 30 et 32 : le test rouge ne juge que la fonction ; ajouter un test qui passe par `RhythmViewModel` (32 : la place de la prise, pas seulement sa longueur). 30 contredit `docs/DECISIONS.md:975`, qui promet la boucle au tempo.

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/audio/{PadBounce,AudioEdits,AudioDecoder,PcmPlayer}.kt` ; `app/src/main/java/com/pocketstudio/app/padlive/{PerfShare,Challenge}.kt` ; `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt` (seulement `bouncePerformancePads` et `placePunch`) ; `app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt` (seulement l'écoute) ; `app/src/test/java/com/pocketstudio/app/audio/Cherche18Moteur{Prises,Ecoute}Test.kt`
Neufs : tests `C18Moteur4*Test.kt` ; `docs/decisions/c18-moteur-4.md` ; `docs/audits/ultra/c18-moteur-4-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `I18n.kt`, `scripts/ci/shards.py`, tout `engine/`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Les tests rouges : `git checkout origin/eq/cherche-moteur -- app/src/test/java/com/pocketstudio/app/audio/Cherche18MoteurPrisesTest.kt app/src/test/java/com/pocketstudio/app/audio/Cherche18MoteurEcouteTest.kt`.
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Aucun texte neuf attendu.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `*Cherche18Moteur*`, `C18Moteur4*`, TakeAudioTest, VoiceTakeTest, PadLiveExportTest, PerfStemsStripVolumeTest ; `scripts/bench/garde-transverse.sh`.
Puis : rapport (tests, fichiers, mesure avant et après) ; relecture neuve par un sous-agent, seule dans le dernier commit (« relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; pré-vol PRÊT. Un seul message au chef : « fini <sha> » et les points laissés, ou « bloqué : … ».
