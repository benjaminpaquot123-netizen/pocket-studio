# REP-BANC-SCRIPTS : les scripts du banc des sièges (rapport)

Fiche : `docs/lots/REP-BANC-SCRIPTS.md`. Branche : `eq/rep-banc-scripts`. Rien n'est « corrigé » : tout ce qui suit est « tenté », à constater par un testeur neuf.

## Défauts

- **T12-47** (détail), tenté : `human-act.py` note chaque commande qu'il écrit ; la sortie de siège signale, siège par siège, toute commande venue d'ailleurs et les gestes joués à plusieurs dans un seul appel (`incidents-lot.tsv`, `lot.json`). Rouge 5a38df0a, vert c0994af2. Signalé, pas refusé. Limite : une commande qui ne laisse rien dans le dossier du siège n'est pas vue ; plusieurs gestes en un appel ne sont pas vus non plus si `human-act.py` est lancé par autre chose qu'un shell (`timeout …`, une boucle Python). Les gestes enchaînés par « ; » ou « && » sont vus aussi : rouge f6f2f580, vert 7f63031a.
- **T12-88** (détail), tenté : `mesures.json` s'écrit quand le siège finit, et `human-act.py` dit son verdict au testeur pour son rapport. Rouge 25cda993, vert 1846137c. L'écart de verdict vu au tour 16 n'est pas rejouable.
- **T12-89** (détail), tenté : le self-test reprend où il s'est arrêté quand on relance la même commande. Rouge bfb00217, vert 9899678b. Relecture : rouge f6f2f580, vert 7f63031a. Mesuré en vrai sur 7f63031a, avec un appel tué toutes les 9 min 30 comme par la limite du shell : trois coupures, puis vert au quatrième appel (327 verts, 0 rouge, 105 sautés, tampon posé), 32 minutes en tout, sans rejouer les morceaux finis. Le morceau le plus long prend 6 minutes. Un appel seul ne suffit donc pas : relancer la même commande, trois ou quatre fois sur une machine neuve.
- **T12-87** (détail, doute), tenté : le premier « regarde » répond en moins d'une minute, avec l'écran ou avec « le banc démarre encore », au lieu d'attendre jusqu'à 15 minutes. Rouge 9d4629c1, vert f00fa695. Après 15 minutes sans écran, il dit que l'appli ne s'est pas ouverte ; ces 15 minutes partent du lancement du banc, attente d'un autre Gradle comprise, et la phrase le dit. Le démarrage lui-même n'est pas plus rapide, et sa durée sur un vrai siège n'est pas mesurée (sièges suspendus).
- **PREVOL-257** (gêne), tenté : un lot bâti sur un lot déjà entré n'est plus refusé pour les fichiers de celui-ci ; un vrai fichier hors liste reste refusé, même un fichier du lot entré. Rouge 04e52d4d, vert 0e3c3e76. Sur deux vraies fusions, les fichiers comptés hors docs/ passent de 451 à 169 (53aad73c) et de 292 à 24 (3d504372).

## Trouvé en route

- Réparé, même fichier : dans `pre-vol.sh`, un refus « lot-fichiers » devenait une simple remarque de temps en temps (`grep -q` derrière un tuyau, avec `pipefail`).
- Réparé, même fichier : tué net, le self-test laissait ses boucles de charge tourner sur la machine.
- Non pris, hors de la fiche : `scripts/bench/fusion-equipes.sh:135` a le même `git merge-base` à un seul ancêtre que PREVOL-257.

- Première relecture neuve (code ef3761b4) : 1 bloquant, réparé. Le self-test neuf mourait juste après les cas des scripts de lancement, et le second appel le cachait. Le dépôt jouet des tests ne jouait pas ces cas ; il les joue maintenant. Rouge f6f2f580, vert 7f63031a.
- Limite connue : si seul le script est tué, pas son Gradle, l'appel suivant attend la fin de ce Gradle puis rejoue la passe ; un rouge capricieux vu par l'ancien Gradle est alors perdu. De même, une passe où Gradle s'arrête sans aucun résultat (gel, mémoire refusée), suivie d'une coupure, est rejouée : si elle passe, le self-test est vert.
- Restes, sans danger : si le banc meurt avant d'avoir sauvé l'état, `human-act.py` redemande « fin » au lieu de dire « incident banc » ; le verrou du self-test peut refuser à tort si le numéro de processus a été repris par un autre self-test, et deux lancements au même instant passent tous les deux.

## Tests et chemins

tests: aucun : lot du banc seul (scripts et leurs tests Python), aucun code de l'appli ni test Gradle changé ; banc : `python3 -I scripts/bench/test_constate.py`, `python3 -I scripts/bench/test_portail4.py`, `scripts/bench/selftest.sh`

fichiers: scripts/bench/sortie-de-siege.py, scripts/bench/seat-metrics.py, scripts/bench/test_constate.py, scripts/bench/selftest.sh, scripts/human-tester.sh, scripts/human-act.py, docs/AIDE-FUSIONS-TESTS.md, scripts/bench/pre-vol.sh, scripts/bench/test_portail4.py

Deux tests Kotlin inchangés, joués par le self-test, font jouer au banc de vrais sièges sur disque (`cmd-N.txt` lus ; `fin.txt`, `journal.txt`, écrans écrits). Ils gardent le côté banc, pas `human-act.py` ni les sorties de siège : les défauts eux-mêmes sont prouvés par les tests Python ci-dessus.

chemin: banc, siège joué depuis ses commandes, fin écrite dans fin.txt | test: BenchTour1Test#nothingChangesIgnoresLooksAndLongWork
chemin: banc, siège rejoué depuis les commandes d'un autre siège, verdict du rejeu | test: BenchReplayReadableTest#aMovedButtonIsSaidInTheVerdict
