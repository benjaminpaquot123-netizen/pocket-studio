# REP-BANC-MARGE : relecture neuve

Relecteur : un sous-agent neuf, qui n'a pas écrit le lot. Deux passages : le lot (57a0ed0be), puis le delta 23f706ca4.

relu : c4c253632

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | mineur | `test_controles_parts.py` prenait le script pour référence : un contrôle effacé lors d'un futur redécoupage ne rougissait rien (prouvé par essai) | corrigé (23f706ca4), test |
| 2 | mineur, faux rouge | un contrôle rangé ailleurs que dans `scripts/ci` ou `scripts/bench` n'avait pas de doublure (prouvé par essai) | corrigé (23f706ca4) |
| 3 | mineur | deux chiffres différents pour l'appel rapide (0,5 s et 0,1 s) | rapport précisé : ils mesurent deux choses |
| 4 | mineur | la ligne de `test_controles_parts.py` lui-même peut être effacée sans rouge | ouvert, limite écrite au rapport (fichier hors du lot) |

Vérifié sans constat : aucun échec avalé, aucun contrôle perdu, aucun cas de `test_pre_vol.sh` vidé de son sens par la suppression des branches jouets (suivi par lecture et par script), `publish` attend toujours le job entier, aucun script ne cherche l'ancien nom du job.

Joué par le relecteur, dans sa copie : `test_controles_parts.py`, `shards.py policy`, `garde-workflow.py`, `test_selftest_couvre.sh`, `test_socle.py`, des ajouts fautifs et des effacements d'une ligne. Pas joué : `test_pre_vol.sh`, Gradle ; les durées de CI viennent du rapport.

## Troisième passage (paquet 51, 2026-12-24)

Un autre relecteur neuf a relu tout le lot sur c4c253632. Depuis 23f706ca4, seuls le rapport et cette relecture ont changé.

- Confirmé par lui : les 19 contrôles d'avant sont tous joués, sans perte ni double, plus le test neuf ; un contrôle rouge rend sa partie rouge ; limite toujours à 15 min ; `publish` attend toute la matrice ; `test_pre_vol.sh` ne perd aucune ligne ; les durées de CI et les comptes 1239 et 1241 du rapport sont exacts (lus sur GitHub).
- Joué par lui : `test_controles_parts.py`, `shards.py policy`, `garde-workflow.py`, `test_selftest_couvre.sh`, `test_socle.py`, verts ; `test_controles_parts.py` sur 18caaa972 : 5 échecs sur 6.
- Pas joué par lui : `test_pre_vol.sh`, `controles-rapides.sh` entier, `selftest.sh` ; leurs chiffres dans le conteneur viennent du rapport.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 5 | mineur | CI 1241, « tests » seulement, a sauté les jobs lourds et `publish` : son attente n'est prouvée que par lecture et par les tests | ouvert, à voir dans la CI complète du paquet |
| 6 | mineur | `test_controles_parts.py` ne ferme pas ses dossiers temporaires (`ResourceWarning` dans le journal) | ouvert, sans effet sur le verdict |
| 7 | mineur | `selftest.sh:167` dit encore « ≈ 6 min » pour `test_pre_vol.sh` | ouvert, fichier hors du lot |
| 8 | mineur | `shards.py` (`ci_jobs`) lira « outils » à 0 min dans les CI d'avant le nouveau nom (lecture, non essayé) | ouvert, passager |

Verdict : 0 bloquant, 0 grave
