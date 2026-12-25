# Tri du tour 16 (12 tutos par IA)

Source : `git show origin/eq/tour-16-tutos:docs/audits/ultra/sieges/tour-16/RAPPORT.md` (f7539d521, code testé 67ac4ba1b). Rapport et traces restent sur la branche (10 179 fichiers, texte seul).
Règle de Benjamin (2026-12-11) : tout est classé ; seuls les bloquants et graves se réparent, une discussion à la fois. Puis le chantier se met en pause : ces réparations attendent son go.

## Classement complet

| Classe | Relevés par les sièges | Dont neufs | Suite |
|---|---|---|---|
| Bloquant + grave | 12 (2 + 10) | 9 | 7 défauts uniques ci-dessous, à réparer (lot TUTO-8) |
| Contourne | 48 | 26 | gardés au rapport, pas de réparation (règle de Benjamin) |
| Finition | 61 (+ 32 du robot) | 34 | gardés au rapport, pas de réparation |
| Incidents banc | export figé T12-49 (8 sièges), outils hors human-act T12-47 (9), sortie incomplète T12-48 (2), Ic clos | | banc, à prouver avant tout verdict |

Plantages 0, gels 0. Buts : chapitre 1 12/12, chapitre 3 11/12, Bravo 0/12.

## Bloquants et graves, dédoublonnés (file de réparation, une discussion)

- T16-01 grave, 7 sièges (Ga, Gb, Gc, Hb, Hc, Jb, + Jc) : le chapitre final « Exporte / Partage ton morceau » ne se valide jamais après un export ou un partage réussi ; pas de Bravo. Soupçon banc (partage simulé) : d'abord un test sans banc. Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- T16-02 grave, Ib (T12-49) : export figé à « 100 % » plus de 150 s. Lié à T16-01 ; banc? à prouver. Acceptation : « L'export finit en quelques secondes et le tuto me dit Bravo. »
- T16-03 bloquant, Gb (es, reggaeton, chap. 12) : la consigne demande un pad « timbales » qui n'existe pas ; « Llévame » ouvre Rim ; « Lo hago yo » ne fait rien. Acceptation : « La consigne nomme un pad qui existe, me montre où toucher, et "Je le fais" pose les coups. »
- T16-04 bloquant, Gb (chap. 14 Mix, T12-65 aggravé) : faders Acordes −4 et Melodía −2 jamais validés ; Melodía caché à droite ; « Lo hago yo » ne fait rien. Acceptation : « Au Mix, toute baisse franche du bon curseur valide l'étape, et "Je le fais" la fait. »
- T16-05 grave, Ia (pt-BR, tablette, chap. 7 mélodie) : « Eu faço » laisse « 0 nota » ; une note mal placée ne s'enlève pas d'un toucher. Acceptation : « Quand je touche "Je le fais", les notes se posent, et une note mal placée s'enlève d'un toucher. »
- T16-06 grave, Ic (ko, dnb, chap. 3 ; vu aussi tour 15 Ca) : le ✕ du panneau « 히트 8 » ne ferme pas le panneau. Acceptation : « Le ✕ du panneau des coups le ferme, quel que soit le nombre de coups. »
- T16-07 grave, Jc (dubstep, chap. 14, T12-62) : la zone de dessin de l'automation est cachée sous le panneau du tuto ; « I'll do it » ne fait rien. Acceptation : « Je vois et je dessine la courbe demandée, et "Je le fais" la dessine. »

Lot prévu : TUTO-8 (zone tuto, un seul lot), après les paquets 19 et 20, sur le go de Benjamin (pause).
