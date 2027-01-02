# Paquet 51 : deux petits lots du banc

Branche `eq/paquet-51`, partie de l'intégration `2eeb2d6538`. Aucun code de l'appli. La CI GitHub n'est pas lancée : c'est le chef qui le fait.

| N° | Lot | Tête entrée | Fusion par la porte |
|---|---|---|---|
| 1 | REP-BANC-MARGE | `fe20451a2f9757cc309122078ae1fca67ab8d220` | `f7e71cf2b` |
| 2 | REP-BANC-LOTS, deuxième tête | `424b0b65da45ecc2224d1aed2474b0ac54c3020a` | `121f53328` |

Aucun conflit, aucun lot décroché, aucune fusion à la main. Tête du paquet après la porte : `e18731d0d`.

## Refus

- Un seul, au premier pré-vol : MARGE, « changé après la relecture (23f706ca4) », son rapport ayant bougé. Un relecteur neuf a tout relu sur
  `c4c253632` : 0 bloquant, 0 grave, quatre constats mineurs laissés ouverts (dans la relecture du lot). Poussé sur la branche du lot
  (`fe20451a2`), sans force-push, avec l'accord du chef.
- Un second, de ma faute : `traces` lancé avec `PS_JUGE_BOOST=1`, comme au paquet 49, alors que la ligne « boost: actif » avait expiré le
  2026-12-23 à 23:59. Refusé en 1 s. Rejoué **sans boost**, contrôle entier : vert. La ligne d'`EN-COURS.md` n'a pas été touchée.

## Commandes

```
export ANDROID_HOME=/opt/android-sdk
scripts/bench/pre-vol.sh rep banc-marge banc-lots
scripts/bench/porte-paquet.sh --large eq/paquet-51 rep banc-marge banc-lots      # 8 s
scripts/bench/entree-paquet.sh --morceau <morceau> eq/paquet-51                  # les six morceaux
```

`entree-paquet.sh` est pris par ses morceaux parce que l'appel simple lance la CI après le pré-vol.

## Contrôles

| Morceau | Code testé | Résultat | Durée |
|---|---|---|---|
| rejeux-1 (avec le self-test) | `e18731d0d` | vert | 2231 s |
| traces, avec boost | `e18731d0d` | refusé (boost expiré) | 7 s |
| traces, sans boost | `e18731d0d`, pousse `92be93fcb` | vert | 144 s |
| prevol-garde | `92be93fcb` | vert | 616 s |
| prevol-modele | `92be93fcb` | vert | 191 s |
| prevol-classes | `92be93fcb` | vert | 611 s |
| prevol-controles | la tête finale, cette note comprise | dit au chef dans le message de fin | |

Aucun rouge de code. Une répétition de `controles-rapides.sh` en deux parts, dans deux clones, sur `e18731d0d` : vertes (249 s et 319 s) ;
elle ne remplace pas `prevol-controles`.

## À savoir

- Réglage de machine, hors dépôt : pour la garde, le modèle et les classes, un script d'init Gradle du conteneur met deux files de tests
  (`maxParallelForks = 2`) au lieu d'une. Même liste de tests, un seul Gradle à la fois.
- Le commit de relecture `fe20451a2` porte dans son message une ligne de co-auteur avec un nom de modèle, contre la règle. Il était déjà
  poussé : ni amend ni force-push. Les commits suivants écrits à la main ne la portent pas.
