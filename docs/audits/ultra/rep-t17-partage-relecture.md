# Relecture neuve : lot REP-T17-PARTAGE
relu : 11aa0f67ceb28871a17082134483802f3182bcee

Relecteur : sous-agent neuf, n'a pas écrit le code. Lecture seule, aucun test lancé par lui. Première passe sur `faa31b6e`, seconde sur `98feb56e` avec le rapport et les décisions, puis la ligne du rapport corrigée dans `11aa0f67`.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | mineur | Mes fichiers : casque débranché pendant l'écoute, le son continuait sur le haut-parleur. | tenté, `09f8de07` |
| 2 | mineur | Mes fichiers : pendant un appel, le fichier se lançait même quand Android refusait le son. | tenté, `09f8de07` |
| 3 | mineur | Un nom à deux alphabets (« ليلة remix ») gardait « -video » dans le nom de la vidéo. | tenté, `09f8de07` |
| 4 | mineur | Aucun test pour l'arrêt de l'écoute quand on partage le fichier ou qu'on quitte l'appli. | tests ajoutés, `87ed713d` |
| 5 | mineur | « 84 BPM » en arabe : aucun test. | test ajouté, `87ed713d` ; les écrans hors du partage restent ouverts, hors de la fiche |
| 6 | mineur | Aucun test pour la perte du son pendant l'écoute (un appel arrive, une autre appli joue) ; le code l'arrête. | ouvert, laissé pour un autre lot |
| 7 | mineur | Rapport : l'intégration `340f3476` était donnée avec le code `09f8de07`, alors qu'elle est entrée après. | corrigé, `11aa0f67` |

T17-83 (a), l'écart de 0,5 LU entre le volume entendu et celui du fichier, n'est pas pris par ce lot : il demande un test du moteur, hors de la fiche.

Verdict : 0 bloquant, 0 grave
