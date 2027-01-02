# Paquet 56 : relecture neuve des corrections

Commits relus : `abd00e129a` et `70e1fae2c0` (tests et durées seulement), par un sous-agent neuf, sans rien modifier ni lancer. **0 bloquant, 0 grave, 2 mineurs.**

## Vérifié
- `CountWordsTest.kt:55` : phrase identique à `RvmPackImport.kt:113` et aux clés de `p_41.json`. Le nombre vaut toujours 2 (`AudioDecoder.kt:26`, 120 s divisées par 60), jamais 1.
- `test-durations.tsv` : deux colonnes, trié, aucun doublon ; 2680 lignes puis 2785, aucune perdue ni changée. Les 105 classes existent, et leurs durées sont celles mesurées.
- `P38MidiImportTest.kt:100-108` : test déterministe, pas affaibli. Assertions inchangées ; la piste est retirée après la prise de repère (`RvmImportMidi.kt:23-26`) et avant la fin de la lecture. Sans le contrôle de la ligne 46, les deux tests rougiraient (déduit du code, pas rejoué). Pas de blocage : lecture hors du fil principal, verrou relâché même en cas d'échec.

## Mineurs
1. `P38MidiImportTest.kt:103` : si les 30 s expirent, le message du contrôle ressort dans la phrase d'erreur de l'appli ; le second test dit alors seulement « the track gone was never said ». Laissé.
2. `Tour9TutoSweepScreenTest` : 120,6 s mesurées contre 2,2 s dans le fichier. Mesure prise pendant un balayage (`-Pbench.out`), que la CI ne joue pas : valeur gardée.

## Non vérifié par la relecture
Aucun test lancé par elle (les deux classes ont été jouées vertes avant le commit) ; les dates et la machine citées dans l'en-tête du fichier de durées.

# Troisième correction : `5b01d10ca3` (nom arabe coupé sur Pad Live)
Relue par un autre sous-agent neuf, lecture seule, aucun test lancé par lui. **0 bloquant, 0 grave, 4 mineurs.**
- Vérifié : seuls changent les noms qu'aucune taille ne montrait entiers ; `FitText` garde la taille trouvée ; le mot du coin reste dans sa place ; fonctions privées, aucun autre écran ; aucun test ne fige l'ancien plancher.
- Mineur 1, lisibilité (`PadLiveScreen.kt:1217`) : à 200 %, un nom sauvé passe entier à 7 dp, au lieu d'être coupé vers 10 dp. Ce compromis existait déjà (7,5 dp). Laissé.
- Mineur 2 : marge mince (seuil 3,484 pour un cran à 3,5). Laissé, le test garde.
- Mineur 3 : tailles du commentaire non mesurées par la relecture ; mesurées ici : 116 px à 3,5 sp et 124 px à 3,75, pour 118 px de place.
- Mineur 4 : des noms tolérés par le test sont peut-être entiers maintenant ; la liste pourrait raccourcir. Laissé.

# Quatrième correction : `1a9d9b849f` (P35StemTempoTest) et `d04fbf9bf5` (garde-classes.txt)
Relues par un autre sous-agent neuf, lecture seule, aucun test lancé par lui. **0 bloquant, 0 grave, 1 mineur.**
- Vérifié : `touch()` écrit « "analysis":1 » tout de suite, l'ancienne attente passait donc avant l'analyse ; « "analysis":2 » n'est écrit qu'après elle. Mêmes vérifications, attente plus stricte. Les six lignes désignent chacune une seule classe.
- Mineur, déjà là avant (`P35StemTempoTest.kt:97`) : le tempo comparé est lu juste avant le fichier, il peut dater d'avant la fin de l'analyse. Laissé.
