# Tuto 0.22.1 (fix) : rejeu du tuto, sièges neufs

Code testé : `28cfafa29` (eq/tuto-fix-0.22.1-close). Lot `lotX`, 5 sièges.
Self-test du lot : vert, 354 verts, 0 rouge, 0 en quarantaine, 125 sautés (juge : 18 écarts).

| Siège | Langue, mode | Parcours | Dernier écran | Chapitres | Oracle | Bravo |
|---|---|---|---|---|---|---|
| a | hi, simple | techno / Facile | 194 | 1 à 15 | tenu | PNG screen-194 |
| b | ar, simple | techno / Facile | 181 | 1 à 15 | tenu | texte écran 181 (PNG vu au passage 3) |
| c | pt-BR, simple | techno / Facile | 204 | 1 à 15 | tenu | texte écran 204 |
| d | zh-CN, pro | techno / Pro | 237 | 1 à 16 | tenu | PNG screen-237 |
| e | it, pro | house / Pro | 275 | 1 à 17 | tenu | texte écran 275 (PNG vu au passage 4) |

Compteurs : 0 chapitre bloqué, 0 grave neuf, 0 REFUS, 0 BENCH-FLAG, verdict du banc « ok » sur les 5 sièges.
Les mots « grave » trouvés dans les journaux sont du texte du tuto, pas des défauts.

## Réserves
- Ce sont des rejeux des sièges débutants de la série 4 (lotW), pas des testeurs vivants. Les commandes sont dans `source-rejeu/<siège>/` :
  - les touchers au pixel qui visaient un tag nommé sont devenus « touche <tag> » ;
  - le toucher au pixel d'origine est remis là où le tag est refusé (b 178, e 117 et 121) et pour la cible « vue » du partage (a, c, d) ;
  - l'attente de l'export est passée à quatre « attends 30 » (plafond de 30 s par attente).
- d et e sont des sièges de niveau 1 joués en mode pro : aucun siège de niveau pro (niveau 4) dans ce lot.
- Seule la dernière capture PNG de chaque siège est gardée ; les autres écrans sont en texte.
- Six passages ont été nécessaires (taps décalés, export trop lent, cible « vue ») ; seul le passage 6 est rangé ici, après un self-test neuf.

## Rejeux des défauts (étape 3)
T3 et T21 : oracle tenu ; T8 : non tenu. Les trois visent au pixel (bouton qui ne doit pas bouger, cases du piano roll sans étiquette) : la règle du banc les refuse dans `rejeux/`, ils sont rangés dans `rejeux-pixels/` (voir `docs/decisions/tour-9-tuto-fix-0.22.1-close.md`).
