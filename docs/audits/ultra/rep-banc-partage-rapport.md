# REP-BANC-PARTAGE : rapport

tests: *BenchShareMenuPicksTest, *BenchRecetteTest, *BenchReplayReadableTest, *BenchJudgeSynthTracksTest, *BenchShareTest, *BenchTour1Test, *BenchShortSeatTest, *BenchSeatOptionsTest
fichiers: app/src/test/java/com/pocketstudio/app/human/HumanTester.kt app/src/test/java/com/pocketstudio/app/human/BenchPristine.kt app/src/test/java/com/pocketstudio/app/human/BenchAudioTrack.kt app/src/test/java/com/pocketstudio/app/human/SeatState.kt app/src/test/java/com/pocketstudio/app/human/BenchShareMenuPicksTest.kt app/src/test/java/com/pocketstudio/app/human/BenchRecetteTest.kt app/src/test/java/com/pocketstudio/app/human/BenchReplayReadableTest.kt app/src/test/java/com/pocketstudio/app/human/BenchJudgeSynthTracksTest.kt scripts/bench/seat-metrics.py scripts/bench/test_ultra_bench.py docs/decisions/rep-banc-partage.md
chemin: Banc, « Partager » d'un deuxième testeur dans la même JVM | test: BenchShareMenuPicksTest#theOtherTesterSharesInTheSameProcess
chemin: Banc, rejeu strict d'un siège sans ses fichiers sound-N.txt | test: BenchReplayReadableTest#aSeatWithoutItsSoundFilesReplays
chemin: Banc, rejeu strict d'un siège sans ses fichiers cmd-N.txt | test: BenchReplayReadableTest#aSeatWithoutItsSoundsNorItsGesturesReplays
chemin: Banc, ligne « Son » d'une écoute dans la bibliothèque | test: BenchRecetteTest#aShortLibrarySoundIsHeardOnceOver
chemin: Banc, ligne « Son » d'une comparaison du Guide | test: BenchRecetteTest#aComparisonIsHeardWhileItPlaysThenOnceOver
chemin: Juge, pistes de synthé de toutes les parties | test: BenchJudgeSynthTracksTest#theNotesOfEveryPartAreCountedNotOnlyThePartShown
chemin: Juge, morceau vide avec un style | test: scripts/bench/test_ultra_bench.py

Branche `eq/rep-banc-partage`, partie de `eq/rep-banc-restes-2` (deccc698), intégration fusionnée. Aucun code de l'appli
touché. Tout est « tenté », à constater par un testeur neuf.

| Repère | État | Rouge | Vert |
|---|---|---|---|
| PARTAGE-MUET | tenté | a058fae9 | d4b19e5f |
| SONS-GARDES | tenté | cb2fa2ff | d36a1ce0 |
| RIEN-NE-JOUE | tenté | adaea55b | 6f318d22 |
| JUGE-PISTES | tenté, Fc à trancher | 6a7f2b10 | 523c0191 |

Les tests des trois premiers points sont nés dans trois classes neuves, puis rangés dans des classes déjà connues du
self-test (da545c3e) : une classe neuve de siège aurait demandé une ligne dans `selftest-sauts-connus.txt`, hors fiche.
Les commits rouges portent donc les anciens noms (`BenchTwoSeatsShareTest`, `BenchCommittedSeatReplayTest`,
`BenchListenedToTest`). b9bff7e3 (`KNOWN_SKIPS`) est annulé par le même commit.

## PARTAGE-MUET
La cause lue est prouvée. FileProvider garde les dossiers de la première appli qui partage, pour toute la JVM ; le fichier
du deuxième testeur était hors de ces dossiers et le partage échouait. `freshInstall` vide maintenant cette mémoire pour
chaque siège. `BenchShareMenuPicksTest` la vidait lui-même et cachait la panne : ce vidage est retiré. Si la panne
revient, le self-test est rouge (`Bench*`). `BenchShareTest` garde le sien : il n'hérite pas de HumanTester.

## SONS-GARDES
`.gitignore` n'est pas en cause : les fichiers n'ont pas été ajoutés par les discussions qui commitaient les sièges
(seuls les lots C, D, I et J les ont ; `GABARIT-FICHES-V3.md` ligne 48 les demande déjà). Sans `sound-N.txt`, le rejeu
compare avec l'empreinte écrite au journal, son compris ; sans elle, il compare les écrans seuls. Sans `cmd-N.txt`, il
prend le geste du journal. Un écran différent diverge toujours (`#aScreenThatDiffersStillDiverges`).
Essai sur trois vrais sièges de la vague 1, sur 6 pas : Aa et Ca « reproduit » ; Fc passe les écrans 1 et 2, puis diverge
au 3.
- Fc diverge parce que l'appli tire la ligne Acid au hasard, sans graine : deux rejeux du même dossier donnent « Ré# ↑ »
  puis « Do » là où l'origine dit « Ré ↑ ». `generateAcid` (`RhythmViewModel.kt:10388`) appelle `WizardAcid.generateFor`
  avec le hasard par défaut ; seul `randomAcid` reçoit la graine du banc. **Tout siège qui ouvre « Acid 303 » peut donc
  diverger.** La réparation est dans l'appli : hors fiche. Que ce soit bien cet appel-là se lit dans le code, sans test.
- La ligne « Son » change (point suivant) : un siège joué avant peut diverger à un écran d'écoute.

## RIEN-NE-JOUE
Deux causes : un son de bibliothèque dure souvent 0,2 s et finit avant l'écran ; la comparaison « Sans / Avec » n'était lue
par personne. Le banc dit maintenant ce que le lecteur d'Android a joué depuis l'écran d'avant, ou joue encore. La
ligne dit « … a joué depuis l'écran d'avant (fini) » quand le son est déjà terminé, pas « joue ». Que l'appli joue
vraiment est gardé sans banc par `V26LibraryPreviewPlaysTest`, non relancé ici. Les sièges cités n'ont pas été rejoués.

## JUGE-PISTES
- **Oubli réel** : seules les notes de la partie affichée étaient comptées. Réparé dans `SeatState.kt` et `seat-metrics.py`.
- **Ff** : son morceau, vide avec un style choisi, passait pour une chanson de l'assistant et était écarté. Réparé.
- **Fc : pas un oubli.** Il a annulé ses notes (« Grille des notes : 0 note » à la fin) et rempli ses buts sur l'Acid 303,
  que la règle du siège « synthe » ne compte pas. Le « non » suit la règle ; c'est la règle qui ne colle pas aux buts
  (`scripts/bench/fabrique-sieges.py` lignes 32 et 36), hors fiche : **au chef de trancher**.
- Le juge prend toujours le meilleur des projets du testeur, sans regarder lequel était ouvert à la fin : la phrase
  d'acceptation n'est donc tenue qu'en partie pour un testeur qui a plusieurs projets.
- Les dossiers `etat/` de Fc et Ff ne sont pas commités : leur vrai verdict n'a pas été recalculé.

## À savoir
- `seat-metrics.py` et `test_ultra_bench.py` sont le juge et son test : pris comme tels, ils sont dans `scripts/bench/`.
- `scripts/bench/human.sh`, nommé par la fiche, n'existe pas (le lanceur est `scripts/human-tester.sh`, non touché).

## Contrôles de fin
- Tests ciblés : verts. `shards.py selftest` : OK.
- `scripts/bench/selftest.sh` en entier sur da545c3e : vert, 401 verts, 0 rouge, 168 sautés (tous déclarés). Seuls des
  textes ont changé depuis.
- `garde-transverse.sh` : non lancée, le lot ne touche ni l'interface ni un texte de l'appli.
