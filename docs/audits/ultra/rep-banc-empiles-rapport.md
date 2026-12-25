# REP-BANC-EMPILES : rapport

Branche `eq/rep-banc-empiles`, partie de l'intégration `d284995ff0`. Lot de scripts : rien dans l'appli.

tests: aucun : lot de scripts, prouvé par `scripts/bench/test_pre_vol.sh`

- fichiers: scripts/bench/decisions-empilees.sh, scripts/bench/pre-vol.sh, scripts/bench/fusion-equipes.sh, scripts/bench/test_pre_vol.sh

corrige: BANC-EMPILES-01 | gravité: moyen

| Phrase | État |
|---|---|
| Un lot empilé qui apporte, intact, le fichier de décisions d'un autre lot est accepté par le pré-vol et par le portail | tenté |
| Le même fichier changé (texte ou mode), retiré, remis à une version plus vieille que l'intégration ou reprise depuis par son lot, venu d'un lot sans branche poussée ou lu dans un clone tronqué est refusé | tenté |

## Mesures
- Rouge avant le script, vert après : `scripts/bench/test_pre_vol.sh`, cas « EMPILES » (25). Trois trous trouvés par la première relecture ont eu leur propre rouge, puis leur vert.
- Sur les vraies branches rvm, 87 et 47b face à 62be7f230e : 2 à 3 s chacune (6,5 s pour 87 après la correction) ; il ne reste que `docs/decisions/c18t-46.md` (vraiment changé par le lot N6) et `docs/DECISIONS.md` (l'intégration a avancé depuis ces branches).
