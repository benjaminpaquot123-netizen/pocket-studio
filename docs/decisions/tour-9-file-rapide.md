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
