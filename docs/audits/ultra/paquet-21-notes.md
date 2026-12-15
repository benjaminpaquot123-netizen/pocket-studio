# Paquet 21 : notes du portier (PORTAIL-P4)

Paquet = file-rapide 333efcf27 + reglage2-v2 661afb3ed, sur l'intégration 7ee2220cb.

## Reprise
- Branche eq/paquet-21 : deux fusions --no-ff faites ; conflit unique ci.yml (« Every class ran once ») résolu comme f3491007e (9 lots + --ignores-from-source). Arbre identique à eq/tour-9-file-rapide-fusion f3491007e.
- Relance -Ptest.retry reste éteinte dans le job (garde FR-6).
- Étape suivante : pré-vol (garde-transverse, :project-model:test, garde-classes, pytest scripts/ci, shards policy + selftest), puis CI.
- 1er passage : pré-vol vert, CI 1165 verte sur 6c8d022bc (juge 27, avant 29) ; seul « rouge » de entree-paquet : captures 276 périmées (277 déjà sur l'intégration, avertissement comme les paquets d'avant).
- Paquet 20 entré pendant la CI (e964857b0) : intégration refusionnée dans le paquet (sans conflit, ci.yml inchangé), deuxième passage de entree-paquet.sh en cours.
