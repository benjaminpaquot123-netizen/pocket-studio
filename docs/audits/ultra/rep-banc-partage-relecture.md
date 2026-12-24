# REP-BANC-PARTAGE : relecture neuve
Relu : de41d13a1fee6c42ce00995a277871184a17cc3b

## Trouvailles (toutes petites)
1. **petit** · `HumanTester.kt:396` : sans `cmd-N.txt`, le geste vient du journal. Or un geste par étiquette y est écrit en
   pixels (`#n > touche X Y`), l'étiquette restant sur la ligne `ETIQUETTE`, que le rejeu ne lit pas. En strict, c'est sans
   effet (même mise en page). En mode oracle, les écrans ne sont pas comparés : si une correction a déplacé le bouton, le
   doigt tombe à côté et le verdict « oracle tenu / non tenu » peut être faux. Aucun siège touché aujourd'hui : les 63 journaux
   de la vague 1 du tour 18 n'ont aucune ligne `ETIQUETTE`. Le rapport ne dit pas cette limite.
2. **petit** · `HumanTester.kt:357-385` : quand ni `sound-N.txt` ni empreinte n'existent, le verdict reste « reproduit » tout
   court ; rien dans `rejeu.txt` ne dit que le son n'a pas été comparé. La règle est écrite dans le fichier de décisions, pas là où on
   lit le verdict. En reprise de main (`replayHandBack`), une différence de son seul ne rend plus la main non plus.
3. **petit** · `BenchReplayReadableTest.kt:128` `aScreenThatDiffersStillDiverges` : il change l'empreinte du journal, pas l'écran,
   et le rejeu divergeait aussi au premier écran avant la réparation. `BenchRecetteTest.kt:271`
   `aSoundCutByTheAppIsNoLongerPlaying` passe aussi sans la réparation. Ce sont des garde-fous, pas des preuves.
4. **petit** · `seat-metrics.py:671-679` : le juge prend le meilleur projet du testeur, pas celui qu'il avait ouvert. La phrase
   « Le juge compte les pistes de synthé du projet que le testeur a ouvert » n'est tenue qu'en partie. Le rapport le dit.

## Vérifié
- **Partage** : la mémoire de FileProvider est vidée à chaque `freshInstall`. Le test n'a plus son propre vidage, et le self-test joue
  les `Bench*Test` : la panne serait vue si elle revenait.
- **Rejeu** : j'ai recalculé les empreintes de 162 sièges commités qui ont leurs sons : 14 727 écrans, aucun écart avec le journal.
  L'empreinte du journal est donc une référence sûre. Le cas réparé existe : 39 sièges de la vague 1
  (`origin/eq/tour-18-tri-1`) n'ont ni son ni geste en fichier.
- **Son** : l'appli crée un lecteur neuf par écoute et l'arrête par `stop()`. Je n'ai trouvé ni « joue » sans fin, ni son qui passe d'un
  siège à l'autre (`forgetOutings`). « a joué … (fini) » compte comme un son entendu chez le juge : c'est voulu.
- **Juge** : les parties enregistrées contiennent la partie affichée (`Scenes.kt`, `syncScenes`), donc pas de double compte ni d'oubli.
  La nouvelle règle « morceau de l'assistant » suit l'appli : ses deux chemins de création passent par `songMade`, un projet vide
  avec un style n'a pas ce repère.
- **Règles** : aucun code de l'appli, aucun audio, secret, nom de modèle ni `| grep -q` ajouté. L'annulation de `KNOWN_SKIPS` est
  réelle (`shards.py` absent du diff).
- **Joués** : `test_ultra_bench.py` OK ; `shards.py selftest` OK.

## Pas vérifié
- Gradle et `selftest.sh` : interdits ici. Les tests Kotlin sont lus, pas joués ; « 401 verts » vient du rapport seul.
- Les essais sur Aa, Ca et Fc et l'explication de l'Acid au hasard : non rejoués.
- Un siège joué avant ce lot peut diverger à un écran d'écoute, car la ligne « Son » a changé : dit au rapport, non mesuré.

Verdict : 0 bloquant, 0 grave
