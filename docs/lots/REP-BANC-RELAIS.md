# REP-BANC-RELAIS : le contrôle des lots ouverts accepte un lot empilé

Rôle : CORRECTEUR (banc). Branche `eq/rep-banc-relais`, partie de l'intégration. Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; raison : `docs/audits/ultra/METHODE-RAPIDE.md` (relais).

## Défaut
`scripts/bench/lots-ouverts.sh` retire déjà d'un lot les commits de ceux dont il part, mais sa double boucle finale refuse tout fichier commun, même quand un lot est empilé sur l'autre ; `--libres` dit « tenu » pour un fichier tenu seulement par les lots dont le nouveau part.

## Phrases d'acceptation
1. Deux lots ouverts qui changent un même fichier passent le contrôle quand la tête de l'un est un ancêtre de l'autre.
2. Deux lots côte à côte sur un même fichier sont toujours refusés, même s'ils partent tous deux d'un même troisième lot.
3. `--libres` dit « libre » pour un fichier tenu seulement par les lots dont le nouveau lot part (à lui nommer par une option), et « tenu » dès qu'un autre lot ouvert le tient.
4. Une correction poussée par le précédent après le départ du relais donne un message clair (« fusionne la tête de X »), pas un simple refus.

## Fichiers permis
`scripts/bench/lots-ouverts.sh`, `scripts/bench/test_lots_ouverts.sh` (ou le nom exact du test existant : `git ls-files scripts | grep lots.ouverts`). Rien d'autre ; hors liste = « bloqué ».

## Preuves
Commit « rouge: … » (test des quatre phrases, sur un dépôt jetable) puis « vert: … ». `scripts/bench/selftest.sh` vert, `scripts/bench/controles-rapides.sh` vert. Relecture neuve en dernier. Mesurer que le contrôle réel sur l'intégration ne ralentit pas.
