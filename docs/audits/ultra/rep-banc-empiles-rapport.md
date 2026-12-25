# REP-BANC-EMPILES : rapport

Branche `eq/rep-banc-empiles`, partie de l'intégration `d284995ff0`. Lot de scripts : rien dans l'appli.

tests: aucun : lot de scripts, prouvé par `scripts/bench/test_pre_vol.sh`

- fichiers: scripts/bench/decisions-empilees.sh, scripts/bench/pre-vol.sh, scripts/bench/fusion-equipes.sh, scripts/bench/test_pre_vol.sh, scripts/bench/lots-abandonnes.txt

corrige: BANC-EMPILES-01 | gravité: moyen

| Phrase | État |
|---|---|
| Un lot empilé qui apporte, intact, le fichier de décisions d'un autre lot est accepté par le pré-vol et par le portail | tenté |
| Le même fichier changé (texte ou mode), retiré, remis à une version plus vieille que l'intégration ou reprise depuis par son lot, venu d'un lot sans branche poussée ou lu dans un clone tronqué est refusé | tenté |

## Mesures
- Rouge avant le script, vert après : `scripts/bench/test_pre_vol.sh`, cas « EMPILES » (27). Trois trous et un faux refus trouvés par la relecture ont eu leur propre rouge, puis leur vert.
- Sur les vraies branches 87 et 47b face à 62be7f230e : 3 à 9 s chacune selon la charge ; il ne reste que `docs/decisions/c18t-46.md`, vraiment changé par le lot N6.
- Self-test complet sur `69f5e86e39` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; contrôles rapides, parties 1 et 2 : verts.
- chemin: contrôle d'un lot empilé avant la porte (pré-vol et portail) | test: scripts/bench/test_pre_vol.sh
- Ancêtres communs demandés une fois par branche : rouge avant (4 demandes pour 2 fichiers, 22 pour 20), vert après (4 et 4). Le self-test complet ci-dessus est d'avant ce changement ; `test_pre_vol.sh` est rejoué vert après, `test_lots_ouverts.sh` l'a été juste avant (son script ne change pas).
