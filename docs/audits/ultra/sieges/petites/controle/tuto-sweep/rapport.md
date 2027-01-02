code testé : dc52926c3c794f4f831f524a24320e6d978c998c

# Balayage complet du tuto (robot du banc, lot P-11), 2027-01-02

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du paquet 57, sur la branche du lot relayée, avec `scripts/bench/tuto-sweep.sh`.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran).
- étendue : 1927 étapes validées, 6761 textes, 15 langues, 32 cas à l'écran ; 34 tests joués, 0 rouge. Les 32 sautés sont les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Comparé au balayage de P-65, joué la même nuit : `comptes.txt`, `validation.tsv`, `text.tsv` et `screen.tsv` identiques à l'octet près. Seules des sorties annexes, qui n'entrent pas dans le compte, diffèrent : `text-long200.tsv` et seize journaux d'écran (arabe, hindi, japonais).

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée, pas celle de la 303.
