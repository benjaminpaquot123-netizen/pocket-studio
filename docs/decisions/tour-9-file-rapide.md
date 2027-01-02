# Tour 9, lot file-rapide : décisions

- 2026-12-15 · Étendue de la CI choisie par la CI elle-même (`scripts/ci/etendue.py`), jamais par celui qui pousse :
  « léger », « aperçu », « tests » ou « complet ». Raison : un `[skip ci]` oublié coûtait 33 minutes et 16 machines,
  et la règle « pas de CI complète pour un texte » ne tenait que par la mémoire du chef. Au moindre doute (GitHub
  illisible, plus de 300 fichiers, fichier lu par un script ou un test, branche en retard) : « complet ».
  Retour arrière : dans `.github/workflows/ci.yml`, remettre `etendue=complet` en dur dans le job « Quick checks ».
- 2026-12-15 · Un texte est « léger » seulement si aucun script, test ou fichier de build ne le nomme (liste calculée
  à chaque passage, pas une liste écrite à la main) : `CLAUDE.md`, `docs/REGLES-CHEF.md`, `docs/DECISIONS.md` et
  `docs/audits/ultra/EN-COURS.md` restent gardés par les contrôles rapides, joués dans toutes les étendues.
  Retour arrière : aucun à prévoir, la liste se recalcule.
- 2026-12-15 · Les tests du banc sortent de « Quick checks » et tournent à côté des longs jobs (job « Bench tests and
  pre-flight », une seule liste : `scripts/ci/controles-rapides.sh`). Raison : 5 min 38 d'attente avant tout le reste.
  « Quick checks » ne garde que le calcul de l'étendue (35 s mesurées, CI 1156). Retour arrière : `needs: [quick, outils]`.
- 2026-12-15 · Neuf lots de tests au lieu de six, et « Sound benches » coupé en deux (écoute en direct ; projets réels
  et endurance). Pointe : 20 jobs côte à côte, le plafond d'un compte GitHub gratuit. Retour arrière : `SHARDS_MIN`
  et la matrice de `ci.yml`.
- 2026-12-15 · `preuve` ne refuse qu'une base **connue** rouge (la CI complète finie la plus proche dans son histoire
  est rouge). Une preuve verte stricte aurait refusé à tort : le chef range sans CI des fichiers de suivi qui ne sont
  pas des textes (`scripts/bench/garde-classes.txt`, `portail-paquet.txt`). Retour arrière : code 3 traité en refus
  dans `scripts/bench/entree-paquet.sh`.
- 2026-12-15 · Une seule relance, jamais deux : un passage déjà à sa deuxième tentative n'est pas relancé, et une CI
  « tests » ou légère n'est jamais prise pour la CI du paquet (`paquet-verifie.sh`, `ci-attente.sh`, `entree-paquet.sh`).
- 2026-12-15 · `--ensemble` (CI lancée pendant le pré-vol) est livré mais éteint par défaut : il contredit la règle
  écrite « pré-vol rouge ou base connue rouge = pas de CI » (`CLAUDE.md`). Au chef et à Benjamin de l'allumer, par
  une ligne de `docs/DECISIONS.md` qui cite ce texte.
- 2026-12-15 · Le compteur (`scripts/ci/sante-file.py`) rougit la nuit au lieu d'écrire un rapport : une nuit rouge
  est déjà lue à chaque début de session, un rapport de plus ne l'aurait pas été. Seuils : CI verte médiane au-dessus
  de 30 min (sur 7), moins d'un paquet sur deux vert du premier coup (sur 10, dès 6 connus), plus de 3 CI complètes
  rejouées sur le même code en 7 jours. Retour arrière : retirer le job « Queue health » de `nightly.yml`.
- 2026-12-15 · Le compteur dit « complète » à partir des jobs réellement joués, pas de la durée seule : une CI
  « tests » de 14 minutes ne doit pas faire croire que la CI complète est rapide.
- 2026-12-15 · L'entrée d'un paquet passe la garde de l'intégration sans pardon, à deux conditions vérifiées par
  `scripts/bench/garde-integration.sh` : le message nomme le paquet et sa CI verte, et le code après la fusion est
  celui de la tête du paquet (seuls des `.md` diffèrent). Raison : chaque entrée coûtait une ligne de pardon et une
  CI rouge (1156 sur 37a6ff466). La garde ne lit pas GitHub : le numéro de CI écrit n'est pas vérifié par elle, il
  l'est par `entree-paquet.sh` qui donne la ligne. Retour arrière : retirer `package_entry` de la garde.
- 2026-12-15 · Après la relecture à l'aveugle : l'entrée d'un paquet doit nommer, dans son message, le commit qu'elle
  fusionne (un message recopié d'un autre paquet ne passe plus), et un « texte » est un `.md` de la racine ou de
  `docs/` pour la garde comme pour l'étendue. Retour arrière : `not_a_text` et la ligne « named » de `package_entry`.
- 2026-12-15 · La ligne de fusion donnée par `entree-paquet.sh` garde `[skip ci]`. Raison : `docs/REGLES-CHEF.md`,
  « Paquet », le demande quand rien d'autre que des textes ne diffère du sha vert, et la CI du paquet vient de jouer
  ce code en entier. La CI suivante sur l'intégration retrouve la preuve sur la tête du paquet (CI lancée à la main).
  Retour arrière : retirer `[skip ci]` de la ligne imprimée (la CI qui suit sera alors un « aperçu »).
- 2026-12-15 · Une CI verte de « pull request » ne prouve un commit que s'il contenait sa base (elle a joué la fusion,
  pas le commit). Raison : sans cela, un texte poussé sur une branche en retard aurait pu passer en « aperçu » sur une
  preuve qui n'était pas la sienne. Coût : quand `main` avance, les preuves d'avant sont perdues jusqu'à la prochaine
  CI complète de l'intégration (qui contient alors `main`). Retour arrière : `tested_the_commit` rend vrai.
- 2026-12-15 · Un script de test qu'un long job lance (ou qu'un de ses scripts nomme) est une racine de lecture, sauf
  si les contrôles rapides le nomment aussi (ce qu'il lit est alors testé dans toutes les étendues ; limite connue :
  « nommé » n'est pas « joué », un script derrière une condition compte comme joué partout). Le forcer sans cette exception rendait lourds
  `docs/PROGRESS.md` et `EN-COURS.md` (par `scripts/bench/sortie-de-siege.py`, voisin de `test_ultra_bench.py`) :
  chaque rangement du chef aurait repayé une CI complète. Retour arrière : l'argument `anyway` de `script_closure`.
- 2026-12-15 · Le calcul de l'étendue a 150 secondes ; au-delà, « complet ». Une étendue vide se lit « complet »
  dans le workflow, et `scripts/ci/garde-workflow.py` (FR-1) le garde.
- 2026-12-15 · La relance d'un test dans le job (Réglage 2, `-Ptest.retry`, lot `reglage2-v2` sur lequel ce lot est
  posé) est éteinte dans `.github/workflows/ci.yml`, et `scripts/ci/garde-workflow.py` (FR-6) refuse son retour.
  Raison : relance allumée, Gradle 9.8.1 et test-retry 1.6.6 (dernière version) écrivent un test sauté par `assume`
  sans sa raison ; `shards.py check` y lit des `@Ignore` neufs (CI 1159 : 152 classes refusées, 0 test rouge).
  Compter un `<skipped/>` nu comme un saut permis aurait rendu aveugle la garde des `@Ignore` : écarté. Un job rouge
  est relancé une fois à l'entrée du paquet (`scripts/bench/entree-paquet.sh`). Le plugin reste appliqué (sans
  relance, la raison est gardée : mesuré). Retour arrière : remettre `-Ptest.retry` dans l'étape « Unit tests and
  screenshots » et retirer FR-6, après la preuve que la raison survit.
