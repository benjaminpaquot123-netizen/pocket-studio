## Fin de lot et relecture neuve (sous-agent, 2026-12-13)

Fin : `shards.py policy` OK (11 jobs, 6 lots, 50 min) ; `shards.py selftest` OK ; `pytest scripts/ci` 25 verts ;
`garde-transverse.sh` VERT (14 classes, 550 tests) ; `RecetteRepriseTest` vert ; `garde-marbre.py` sur la branche : 0 ligne.

Relecture : V1 sans défaut (un seul `<testcase>` par test relancé, rouge deux fois = rouge, YAML/heredoc justes,
chemin d'artefact juste, aucune limite de temps touchée). Garde du marbre :
1. Corrigé (rouge 2ab7e0c8^, vert 2ab7e0c8) : une ligne de règle retirée commençant par « -- » passait pour un en-tête
   de diff (faux vert) ; seules les lignes des blocs `@@` comptent désormais.
2. Limite, non corrigée (hors fiche) : la CI ne tourne pas sur une poussée de l'intégration (`push` : `main` seul) ;
   en `workflow_dispatch` sur l'intégration, la base retombe sur `head^1`, donc seul le dernier commit est vérifié.
   Parade proposée au chef : avant de pousser l'intégration, `GARDE_MARBRE_BASE=origin/ccr-80af1a1b-mn0wec
   python3 scripts/ci/garde-marbre.py` (toute la poussée), dans le pré-vol.
3. Limite admise par la phrase d'acceptation : 30 signes communs avec n'importe quelle ligne ajoutée de DECISIONS
   suffisent (un chemin de fichier partagé peut faire passer une citation sans rapport).

Défauts : V1 (relance unique) et V2 (garde du marbre) corrigés ; limites 2 et 3 notées, hors fiche.

Relu : 0925c1aca (rapport de zone ajouté, texte seul, relu).

Verdict : 0 bloquant, 0 grave
