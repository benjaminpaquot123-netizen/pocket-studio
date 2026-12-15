# Tour 9, lot « regle-sieges-v2 » : rapport

Branche : eq/regle-sieges-v2, partie de 0fdbdf9c3. Refait en une branche le contenu utile de eq/regle-sieges (6ffabb62, recalée au pré-vol : ni rapport, ni « fichiers: », ni relecture) et de eq/secretaire-1215 (2ff8c9190, écartée parce qu'elle contenait regle-sieges). Aucun cherry-pick ni fusion de ces branches : le contenu a été réappliqué à la main.
Tout est « tenté » : aucun « corrigé » tant qu'un testeur neuf ne l'a pas constaté.

tests: aucun : lot du banc et des règles écrites (pre-vol.sh, documents), prouvé par scripts/bench/test_pre_vol.sh et scripts/bench/test_socle.py
fichiers: CLAUDE.md docs/decisions/tour-9-regle-sieges-v2.md docs/PROMESSES.md docs/REGLES-CHEF.md docs/audits/ultra/EN-COURS.md docs/audits/ultra/ERREURS-PASSEES.md docs/audits/ultra/GABARIT-FICHES-V3.md scripts/bench/pre-vol.sh scripts/bench/test_pre_vol.sh docs/audits/ultra/tour-9-regle-sieges-v2-rapport.md docs/audits/ultra/tour-9-regle-sieges-v2-relecture.md

Aucun écran touché : la seule ligne de chemin nomme le test d'appli le plus proche du sujet (les sièges HumanTester), sans qu'il change.

- chemin: aucun écran ; sièges HumanTester (KNOWN_SKIPS, procuration du 2026-12-15) | test: HumanTesterSaysWhatItSkipsTest#anUnreadableShapeIsSaid

## Ce qui change (« tenté »)

- Commit 728e14b1 (documents, repris tels quels de eq/secretaire-1215) : procuration de Benjamin sur les sièges absents de KNOWN_SKIPS (CLAUDE.md « Rôles ») ; plafond de 10 discussions sans fichier partagé (CLAUDE.md « Chef d'orchestre », ancien texte cité dans les décisions du lot, renvoi dans REGLES-CHEF.md) ; règles « Petit Poucet » et « Audit commenté » (CLAUDE.md et GABARIT-FICHES-V3.md) ; lignes datées dans PROMESSES.md, EN-COURS.md, ERREURS-PASSEES.md. Seul écart : dans PROMESSES.md, le sha 73775070f (commit de la branche écartée, qui n'entrera jamais) devient « eq/regle-sieges-v2 ».
- Décisions : les quatre lignes du 2026-12-15 que les deux branches mettaient dans docs/DECISIONS.md passent mot pour mot dans docs/decisions/tour-9-regle-sieges-v2.md (le pré-vol recale docs/DECISIONS.md ; le portail les y liste après la fusion), plus une ligne pour le contrôle neuf du pré-vol.
- `scripts/bench/pre-vol.sh` (rouge a5725bbb, vert daed4d2c) : sur l'arbre fusionné, le pré-vol extrait `scripts/ci` (et `app/src/test`, `.github` s'ils y sont) dans un dossier jetable et joue `shards.py selftest` puis `policy` ; un rouge donne RECALÉ avec la parade (siège neuf dans KNOWN_SKIPS, daté, procuration du 2026-12-15).
- Écart avec la première version (6ffabb62) : elle passait les trois chemins à `git archive`, qui refuse tout dès qu'un chemin manque (« pathspec did not match », vérifié ici) ; le contrôle se taisait alors en un simple « À VOIR ». La v2 n'archive que les chemins présents. Le test rouge le montre : son arbre jouet n'a ni `app/src/test` ni `.github`.
- `scripts/bench/test_pre_vol.sh` : hors de la liste des deux branches, c'est le test du script qu'elles changent (la fiche demande le test rouge d'abord). Deux cas : un shards.py de doublure rouge au selftest → RECALÉ avec le message ; vert → PRÊT avec la ligne « ok scripts/ci/shards.py policy ».

## Tests lancés

- `scripts/bench/test_pre_vol.sh` sur a5725bbb (rouge) : 2 ROUGES, exactement les deux cas neufs (exit 0 sans aucune ligne shards.py). Un premier essai avait un troisième rouge venu du test lui-même (deux lots jouets sur le même fichier, règle G3) : la branche du premier lot est supprimée avant le second, comme dans le bloc G3.
- `scripts/bench/test_pre_vol.sh` sur daed4d2c (vert) : « tout est vert » (6 min 25 s ici).
- `python3 -I scripts/bench/test_socle.py` : 29 tests OK.
- `python3 scripts/ci/shards.py selftest` et `policy` sur la base 0fdbdf9c3 : verts (le contrôle neuf ne recale pas l'intégration du moment).
- Ni Gradle ni appli : aucun fichier de `app/` ni d'`engine/` touché, donc ni garde transverse ni self-test du banc.

## Ce qui n'est pas vert

- shellcheck absent de cette machine : non joué sur pre-vol.sh.
- Le test du pré-vol est passé de quelques secondes (AIDE-FUSIONS-TESTS.md) à plus de 6 minutes ici, avant ce lot déjà ; non mesuré sur la base.
