# ROBOT-V21 (BenStudio Test v20, premier « Tout tester » sur le Xiaomi)

Source : `docs/rapports/v20-1/` (30 joués, 6 verts, 13 rouges, 11 non concluants). Test : `RobotV21Test`.
Les correctifs du robot restent « tenté » tant qu'ils n'ont pas tourné sur un appareil.

| Défaut | Cause | État |
|---|---|---|
| D1 feuille Partager restée ouverte | P-g15 ouvrait la feuille sans la refermer ; la remise ne fermait pas les feuilles | tenté : P-g15 finit par `share_close;pasvu=share_sheet` ; la remise et la fin de chaque recette ferment toute feuille `*_sheet` |
| D2 échec sous une autre fenêtre | compté comme rouge de l'appli | tenté : rejoué tout de suite après la remise ; s'il rate encore, feu gris « raté à cause du robot », hors des rouges |
| D3 N29 | recette périmée : le bouton ♪ Son n'apparaît qu'une piste allumée | fait : la recette allume une piste d'abord. Pas un bug de l'appli |
| D4 P-g12 | recette périmée : le nom se demande sur « Nouveau morceau » | fait. Pas un bug de l'appli |
| D5 REV-73, CS-G1 | recettes périmées : la scène est dans Sons ; la famille se choisit avant le style | fait. Pas un bug de l'appli |
| D6 L22, T14-N30 | police du téléphone à 1.0, le robot ne peut pas la changer | tenté : feu gris « à faire avec la grande police » avec le geste |
| D7 en-tête | « partiel » ne comptait que les verts et rouges ; un seul échec comptait comme vrai bug | tenté : « partiel » compte tous les joués (30 sur 246) ; vrai bug = plantage ou rouge vu deux fois ; sinon « rouge à confirmer » |
| D8 version | | fait : versionCode benTest 21, changelog « BenStudio Test v21 » |

Relecture neuve : un vrai manque de l'appli après le rejeu d'un raté robot passait gris (règle de cascade sur son propre premier essai) : corrigé, reste rouge (test `aRealMissAfterTheReplayStaysRed`). `guide_sheet` et `tl_part_sheet` ne sont pas des feuilles : jamais refermées. Un plantage robot s'affiche « raté à cause du robot » dans le tableau.
