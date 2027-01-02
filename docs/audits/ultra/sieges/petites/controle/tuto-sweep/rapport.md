code testé : a595e2fd9aaaac099c7b9ad694f1c63d6ded83fe

# Balayage complet du tuto (robot du banc, lot P-11), 2027-01-02

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du lot, avec `scripts/bench/tuto-sweep.sh`.

Rejoué en entier sur a595e2fd, après le changement du bouton « Y aller » en 11 langues : les quatre fichiers (`comptes.txt`, `validation.tsv`, `text.tsv`, `screen.tsv`) sont identiques, octet pour octet, à ceux du balayage précédent, joué sur c3786d0ee.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran). Validation et texte : identiques ligne à ligne au balayage de P-10. À l'écran : aucun texte neuf ; quatre lignes de moins (allemand deux fois, français et japonais en mode Pro), et quelques textes dessinés plus bas. P-65, fusionné dans ce lot, en comptait déjà 14.
- étendue : 1927 étapes validées, 6761 textes, 15 langues, 32 cas à l'écran ; 34 tests joués, 0 rouge (tests comptés au balayage de c3786d0ee ; celui de a595e2fd finit sans échec, ses tests n'ont pas été recomptés). Les 32 sautés sont les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée, pas celle de la 303.
