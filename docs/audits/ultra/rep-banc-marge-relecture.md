# REP-BANC-MARGE : relecture neuve

Relecteur : un sous-agent neuf, qui n'a pas écrit le lot. Deux passages : le lot (57a0ed0be), puis le delta 23f706ca4.

relu : 23f706ca4

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | mineur | `test_controles_parts.py` prenait le script pour référence : un contrôle effacé lors d'un futur redécoupage ne rougissait rien (prouvé par essai) | corrigé (23f706ca4), test |
| 2 | mineur, faux rouge | un contrôle rangé ailleurs que dans `scripts/ci` ou `scripts/bench` n'avait pas de doublure (prouvé par essai) | corrigé (23f706ca4) |
| 3 | mineur | deux chiffres différents pour l'appel rapide (0,5 s et 0,1 s) | rapport précisé : ils mesurent deux choses |
| 4 | mineur | la ligne de `test_controles_parts.py` lui-même peut être effacée sans rouge | ouvert, limite écrite au rapport (fichier hors du lot) |

Vérifié sans constat : aucun échec avalé, aucun contrôle perdu, aucun cas de `test_pre_vol.sh` vidé de son sens par la suppression des branches jouets (suivi par lecture et par script), `publish` attend toujours le job entier, aucun script ne cherche l'ancien nom du job.

Joué par le relecteur, dans sa copie : `test_controles_parts.py`, `shards.py policy`, `garde-workflow.py`, `test_selftest_couvre.sh`, `test_socle.py`, des ajouts fautifs et des effacements d'une ligne. Pas joué : `test_pre_vol.sh`, Gradle ; les durées de CI viennent du rapport.

Verdict : 0 bloquant, 0 grave
