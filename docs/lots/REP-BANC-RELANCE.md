# REP-BANC-RELANCE : un test instable se relance seul dans son job (réglage 2)

Rôle : CORRECTEUR (banc). Branche `eq/rep-banc-relance`. Base : intégration du moment.
Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; dans `docs/REGLES-CHEF.md`, la seule ligne « Réglage 2 » ; raison et mesures : `docs/audits/ultra/METHODE-RAPIDE.md` (R4, miette 1.3 : 11 rouges de paquet sur 33 étaient des tests instables).

## Défauts
- D1. La relance dans le job (`org.gradle.test-retry`, déjà dans `app/build.gradle.kts:14` et `:141`, option `-Ptest.retry`) est éteinte par la garde FR-6 (`scripts/ci/garde-workflow.py:88-94`, commentaire de `.github/workflows/ci.yml:271-273`) : un test sauté par `assume` perdait sa raison dans le XML.
- D2. Une relance des jobs rouges republie ses artefacts sous le même nom que la première tentative (`ci.yml`, envois vers les lignes 301, 350, 361, 369 ; reprise vers 329).

## Phrases d'acceptation
1. Preuve d'abord : sur un test sauté par `assume`, le XML garde la raison avec la relance allumée ; alors seulement FR-6 se retire, par un test.
2. Un test de l'appli qui tombe puis passe à sa seule relance ne rougit plus la CI ; une seule relance par test dans un même job ; aucun test sauté.
3. Un test vraiment rouge (deux échecs de suite) rougit toujours la CI.
4. Le job publie la liste des tests relancés ; la CI ne pousse rien.
5. Le contrôle « chaque classe a tourné une seule fois » et `python3 scripts/ci/shards.py policy` restent verts.
6. Chaque tentative d'un job publie ses artefacts sous un nom qui porte le numéro de la tentative ; la reprise lit ceux de sa tentative.

## Fichiers permis
`.github/workflows/ci.yml`, `scripts/ci/garde-workflow.py`, `app/build.gradle.kts`, un script neuf `scripts/ci/tests-relances.py` avec son test, un test neuf de la garde. Interdits : `scripts/ci/shards.py`, `scripts/ci/etendue.py`, `scripts/bench/*`, tout test existant de l'appli. Hors liste = « bloqué ».

## Outil existant
`org.gradle.test-retry` (Apache-2.0), déjà au dépôt : vérifier sa dernière version et sa ligne dans `THIRD_PARTY.md` (si elle manque, la donner dans le « fini » : le chef l'ajoute).

## Preuves
Commit « rouge: … » puis « vert: … ». Tests ciblés, `scripts/ci/controles-rapides.sh`, `python3 scripts/ci/shards.py policy` et `selftest` verts. Relecture neuve en dernier, qui cherche comment un vrai rouge pourrait passer pour instable. Ton « fini » propose le texte de la règle d'usage et cite le texte de « Paquet » qu'elle remplace (« son lot banc s'ouvre aussitôt »).

Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/audits/ultra/GABARIT-FICHES-V3.md`.
