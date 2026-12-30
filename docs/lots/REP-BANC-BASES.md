# REP-BANC-BASES : la porte et le pré-vol disent vrai sur les bases, l'intégration et les sièges

Rôle : correcteur du banc (scripts seulement). Branche `eq/rep-banc-bases`, partie de a3f79f354d.

1. **BASES-1** Quand rien n'a changé depuis la relecture d'un lot, la porte ne dit jamais que c'est changé ; quand un seul fichier a vraiment changé, elle le dit toujours. (Vécu : REP-DECOUPE-APPROOT, six bases communes ; `docs/lots/PAQUET-53.md` § 9.)
2. **BASES-2** Le pré-vol ne dit « déjà dans l'intégration » que si la tête de la branche y est vraiment. (Vécu : `pre-vol.sh bentest neuf`.)
3. **BASES-3** Un siège de contrôle joué et commité par un lot p ou t18 est reconnu ; un siège absent, d'un autre lot ou plus vieux que le dernier commit du tuto est toujours refusé.

Fichiers permis : `scripts/bench/fusion-equipes.sh`, `scripts/bench/pre-vol.sh`, leurs tests `scripts/bench/test_*`, `scripts/ci/controles-rapides.sh`, ce fichier, `docs/audits/ultra/rep-banc-bases-{rapport,relecture}.md`, `docs/decisions/rep-banc-bases.md`. Tout le reste est interdit ; aucun contrôle desserré, aucune dispense.
