# Paquet 21 : notes du portier (PORTAIL-P4)

Paquet = file-rapide 333efcf27 + reglage2-v2 661afb3ed, sur l'intégration 7ee2220cb.

## Reprise
- Branche eq/paquet-21 : deux fusions --no-ff faites ; conflit unique ci.yml (« Every class ran once ») résolu comme f3491007e (9 lots + --ignores-from-source). Arbre identique à eq/tour-9-file-rapide-fusion f3491007e.
- Relance -Ptest.retry reste éteinte dans le job (garde FR-6).
- Étape suivante : pré-vol (garde-transverse, :project-model:test, garde-classes, pytest scripts/ci, shards policy + selftest), puis CI.
