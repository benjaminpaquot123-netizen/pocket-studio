# Relecture neuve : lot P-40

relu : af4b85ea9718ac5f614aac076c0923495f00c2f9

Relecture faite par un sous-agent neuf, qui n'a pas écrit le code ; ce fichier recopie ses constats. Cinq passages : le lot sur `f5b011e7de`, la correction du journal sur `9ee477c2a9` (tête `c1f3fdb828`), sa suite sur `b4475f9fef` (tête `6cb8e105d4`), la fusion de `eq/p-39` sur `7a98641d9f`, puis le dernier texte du rapport sur `af4b85ea97`.

- Lancé par le relecteur, dans sa copie à `f5b011e7de` : `P40ModelTest` 13, `P40NamesTest` 5, `P40TranscribeTest` 4, `P40CallTest` 7, `P40WelcomeTest` 6, `P40RailSameSizeTest` 3, `P40FirstTrackSoundTest` 7, `P40AcidUndoTest` 4 : 0 rouge.
- Lancé par le relecteur, hors Gradle : `LogTail.kt` compilé seul en quatre versions, 480 noms fabriqués pour piéger × 12 phrases, 78 lignes de causes, des lignes jusqu'à 16 000 caractères.
- Pas lancé par le relecteur : `P40HyphenTest`, `P40CrashKeptTest`, `P40StudioWordsTest`, `P40MelodyEightTracksTest`, `P40WindowButtonsTest`, les anciens tests, les captures, ni `P40NamesTest` après `f5b011e7de` ; le correcteur les a lancés (rapport, « Vérifications »). S-86-10 non contrôlé. Ni téléphone, ni TalkBack.
- Rejoué par le correcteur sur la tête fusionnée `7a98641d9f`, sorties recoupées par le relecteur : `scripts/bench/selftest.sh` entier, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; `scripts/bench/garde-transverse.sh`, 48 classes, 757 tests, 0 rouge.

rouge constaté : 793303c917 : rejoué sur `8e77685080`, `P40ModelTest` 8 tests, 2 rouges (`aDrumOnThatPadIsNeverTheBass`, `aKickNamed808IsNotTheBass`).

## Constats

1. **moyen, réparé** (S-40-1), `LogTail.kt` : la cause d'un fichier ou d'une bibliothèque abîmés disparaissait avec le nom. Rouge `d6d45dfa89`, vert `9ee477c2a9`.
2. **moyen, réparé** (S-40-1), `LogTail.kt`, `namedUntilCause` : cette réparation laissait sortir la fin d'un nom qui contient les mots d'une cause (« Son illisible Zoulou : code 12 Marabout.wav »). Rouge `98037696a9`, vert `b4475f9fef`. Essais où un bout de nom sort : base 2 927, `f5b011e7de` 284, `9ee477c2a9` 640, `b4475f9fef` 288.
3. **mineur**, même fichier : fuites restantes sur des noms invraisemblables (« IOException: », « dlopen failed: library », « /sdcard/… » ou « son absent : » entre « »). Dit au rapport.
4. **mineur**, même fichier : une cause hors de la liste est cachée après un chemin ; un message inconnu qui contient « : » perd son début. Dit au rapport.
5. **mineur**, même fichier : jusqu'à 6,5 s sur une ligne irréaliste de 16 000 caractères, 0,4 s à 4 000. Dit au rapport.
6. **mineur**, S-73-3 : un bouton appris oublié revient par « Annuler », pas par « Ramener ». Dit au rapport.
7. **mineur** : les préférences `hand_made_sounds` d'un morceau supprimé restent, sans effet visible. Dit au rapport.

Aucun moyen ouvert.

## Vérifié sans constat

- Fusion de `eq/p-39` : refaite par `git merge-tree`, même arbre, aucun conflit ; `F60bTextsTest` garde les deux changements. À la lecture, aucun croisement de comportement entre les deux lots.
- Rapport : phrases, chiffres et liste des commits recoupés, exacts.

Verdict : 0 bloquant, 0 grave
