code testé : c8383a1c8327924b85b9e5367cebfbf77fae25f4

# Balayage complet du tuto (robot du banc, lot P-21), 2027-01-02

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du paquet 57, sur la branche du lot relayée, avec `scripts/bench/tuto-sweep.sh`.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran).
- étendue : 1927 étapes validées, 6761 textes, 15 langues, 32 cas à l'écran ; 34 tests joués, 0 rouge. Les 32 sautés sont les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Comparé au balayage de P-26 (27 finitions), joué la même nuit : validation, textes et écran identiques à l'octet près. P-21 touche la zone du tuto par les fichiers `guide/` (`GuidePanel.kt`, `TrackSheet.kt`, `GuideActions.kt`).

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée.
