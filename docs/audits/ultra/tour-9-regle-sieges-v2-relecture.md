# Tour 9, lot « regle-sieges-v2 » : relecture neuve
Relu : ff07e8887fd80542d6f3f9c1ec45c846cf5fa6c7

Relecteur : sous-agent neuf, qui n'a pas écrit le lot ; diff relu : `git diff 0fdbdf9c ff07e888`.

- pre-vol.sh : `$tree` défini avant le bloc (même branche « se fusionne sans conflit ») ; `shpaths` jamais vide quand on archive ; seuls les chemins présents vont à `git archive` ; un selftest ou une policy rouge passe par `bad` (RECALÉ) ; `shards.py` lit l'arbre extrait (chemins depuis `__file__`), pas la copie de travail.
- test_pre_vol.sh : rouge et vert prouvés ; l'arbre jouet sans `app/src/test` ni `.github` couvre le trou de la v1 ; la branche du cas rouge est supprimée avant le cas vert.
- mineur, pre-vol.sh : dossier `mktemp -d` sans `trap` : reste dans /tmp si le script est coupé.
- mineur, test_pre_vol.sh : le cas vert ne cherche que la ligne « ok … policy » (le selftest est couvert par l'exit 0).
- mineur, CLAUDE.md (Plafond) : cite `docs/DECISIONS.md`, où la ligne n'arrive qu'après le portail (elle est dans docs/decisions/tour-9-regle-sieges-v2.md d'ici là).
- mineur, CLAUDE.md (Procuration) : « (règle du fichier) » pourrait nommer KNOWN_SKIPS de scripts/ci/shards.py.
- mineur, ERREURS-PASSEES.md : « lancer shards.py selftest avant fini » n'est écrit que là, pas encore règle permanente.
- mineur, nom de branche : poussée en eq/regle-sieges-v2 (fiche), le pré-vol et le portail lisent eq/tour-9-regle-sieges-v2 (même commit).
- Rien de sensible pour un dépôt public.

Verdict : 0 bloquant, 0 grave
