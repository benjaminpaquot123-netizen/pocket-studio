# REP-BANC-FUSION : relecture

relu : f558a5873d423abffcd51394a30f5e0933dbe366

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : seul le rapport a changé depuis 858000dd ; les cinq preuves sont reprises à l'identique, la ligne « chemin: » dit ne pas prouver le lot. Un mineur : l'ancienne puce « RECALÉ », gardée sous « Avant : », semble encore ouverte si on la lit seule. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


relu : 858000dd5fc494ac763d3cf7dc2b73d010fcd3fd

Deuxième relecture, neuve ; la première avait lu 8d7c430c.

## Ce qui a été joué
- `ci-rouge.sh`, comparaison complète avec une règle écrite à part : les six états (rouge, rouge puis vert dans le job, rouge puis sauté dans le job, vert, sauté, absent) dans tous les ordres, pour toutes les combinaisons de 1 à 4 tentatives lues, un lot de tests par combinaison (15 lots, 2400 cas). Lu par `--dossier` puis par un faux `gh` : 0 écart, 0 rouge caché, aucun test dit deux fois. Le même essai sur l'outil de 8d7c430c, par `--dossier` : 68 rouges cachés, tous du type G1.
- Tests du lot, tous verts : `test_fusion_bases.py` (5), `test_shards.py` (7), `test_ci_rouge_relances.py` (11), `test_verifie_fiches.py` (6). `verifie-fiches.py selftest` voit ses fautes plantées.
- Le test neuf de G1, joué sur son commit « rouge » c9c89cf00 : rouge pour « absent » et pour « sauté », comme attendu.
- `common_base` sur un dépôt jouet à moi (lot empilé sur un lot entré, deux bases) : l'ancienne base attribue au lot 3 fichiers, la nouvelle le seul sien ; deux fichiers d'autrui modifiés ensuite sont vus.
- G4, le cas du texte long joué 20 fois : 20 verts avec la lecture neuve, 20 rouges avec l'ancien tuyau. Plus aucun `| grep -q` dans `test_pre_vol.sh`, aucun saut, aucune relance ajoutée.
- `verifie-fiches.py` sur les vraies fiches, à 8d7c430c, c67878781 et au commit relu.

## G1
Corrigé : un rouge ancien ne devient `INSTABLE` que si la dernière tentative lue de son lot est verte ; vérifié sur les 2400 cas, et un test le garde.

## Phrases d'acceptation
Portail, durées, partage des fiches, G4 : tenues. Le commentaire corrigé de `common_base` est juste (l'ancien D2 est réglé).

## Trouvailles
### R1, détail : les chiffres du rapport ont encore bougé
`docs/audits/ultra/rep-banc-fusion-rapport.md`, « Trouvé en route » : « 28 fautes » est vrai à c67878781, mais la fusion de l'intégration qui suit (858000dd) en donne 32. S'y ajoutent notamment `SoundBrowser.kt` partagé en vague 3 (REP-ACCUEIL et REP-APPROOT) et deux défauts hors du plan (ACCORDS-DE, MOTS-AR). Ces fautes viennent des fiches, pas de l'outil. « Plus aucune sur les six fichiers » reste vrai. Reproduire : `python3 docs/audits/ultra/prep-reparations/verifie-fiches.py`.

### R2, détail : deux petites inexactitudes du rapport
Même partie : `fusion-equipes.sh:213` est maintenant la ligne 214 ; « Cette baisse vient surtout de ceci » est séparée de la ligne dont elle parle par une autre trouvaille.

### R3, détail (déjà là avant le lot) : un effacement peut se lire comme un renommage
`scripts/bench/fusion-equipes.sh`, les `git diff --name-only` du portail : un fichier effacé dont le contenu ressemble à un fichier ajouté par le lot est pris pour un renommage, et seul le nom neuf sort. Reproduire : effacer un fichier d'autrui et ajouter le même contenu sous un autre nom ; avec `--no-renames`, l'effacé réapparaît. Vu sur les commandes git, pas sur le portail entier. Pour un autre lot, avec D1.

### R4, détail (déjà là avant le lot) : les rouges de `project-model` à la tentative 1 ne sont pas listés
`.github/workflows/ci.yml`, artefact « unit-test-reports » : il ne contient que les rapports de `app/`, et `ci-rouge.sh` ne prend les artefacts des lots qu'à partir de la tentative 2. Lu dans le code, pas joué.

## Reste de la première relecture
- D1, toujours vrai (déjà là avant le lot) : un lot relu qui fusionne l'intégration puis efface un fichier qu'elle vient d'apporter passe ce contrôle du portail ; le rapport le dit maintenant. Code relu et inchangé sur ce point, pas rejoué.
- D4, toujours vrai : `test_fusion_bases.py`, `test_ci_rouge_relances.py`, `test_verifie_fiches.py` et `test_shards.py` ne sont appelés ni par `selftest.sh` ni par la CI ; les lignes à ajouter sont dans le rapport.

## Pas vérifié
- `test_pre_vol.sh` en entier et le self-test complet : pas joués ici (machine occupée), seulement la syntaxe et le cas G4.
- Le portail entier sur un vrai lot, et le vrai cas `eq/rep-tuto-parties`.
- Le format réel des durées de Gradle après une relance dans le job, et une vraie CI à artefacts numérotés.
- Les mesures « 4 sur 24000 » et les deux vraies CI citées par le rapport.

Verdict : 0 bloquant, 0 grave
