# Lot BENTEST-V16 : « Contrôler puis découvrir » dans BenStudio Test

Fiche du chef (2026-12-04). Branche `eq/bentest-v16` (= `eq/bentest-v15` + intégration 29a169084).
Demande de Benjamin (2026-12-04) : « Ben Studio APK avec en premier tout ce qui doit être contrôlé et ensuite tu
laisses les scénarios qui n'ont pas encore été testés. »

Contrôles neufs : `app/src/benTest/java/com/pocketstudio/bentest/ScenariosV16.kt` (recettes jouées par
`ScenariosTour10.jouerRecette`, même modèle que `ScenariosV15`). Test : `V16BenTestTest`.

Sources : paquets entrés depuis la v15 : bc (BANC-COMPO, d63506303), ters (RESTES + FIX-TE2, 8fae5e9e0),
cm (COMPO-MODELE + FIX-CM + FIX-CM2, 565e10da5), cap (CAPTURES, 29a169084), et `docs/lots/*.md`.

Légende : **contrôle** = le robot rejoue le geste et lit le résultat (vert, rouge, ou gris si le téléphone ne peut
pas le jouer) ; **œil de Benjamin** = un geste existe mais le robot ne sait pas lire le résultat (mot dans une autre
langue, libellé exact) ; **écoute de Benjamin** = défaut de son que seule l'oreille juge (le robot vérifie seulement
que le style joue sans trou) ; **sans geste** = défaut interne (tests, banc, outils), rien à voir sur le téléphone.

## Nouvel ordre du robot

Bouton principal de l'accueil : « Contrôler puis découvrir », avec le compteur
« À contrôler : n vérifiés, m à revoir · Jamais joués : k ».

1. L'ouverture (préalable, toujours).
2. Le groupe « À contrôler » : les contrôles v15 pas encore vus verts, puis tous les contrôles v16 pas vus verts.
3. Les scénarios jamais joués (absents du dernier relevé gardé), dans leur ordre actuel.
   Sans relevé gardé : tous les autres scénarios, dans leur ordre.
4. L'écran éteint, toujours en dernier.

Les scénarios déjà joués (verts ou non) ne sont pas rejoués par ce bouton. « Tout tester » rejoue tout.

## Contrôles (7)

| Contrôle | Défaut (lot) | Ce qu'il vérifie |
|---|---|---|
| `v16_fix_c1` | C1 (COMPO-MODELE) | À l'énergie 2, la partie n'est pas muette : son ▶ fait sortir du son. |
| `v16_fix_c2` | C2 (COMPO-MODELE) | Le style rétro techno joue en direct sans trou ni silence (sa ligne acid : écoute de Benjamin). |
| `v16_fix_c4` | C4 (COMPO-MODELE) | Dans Le morceau, les bouts d'une même partie sont rangés sur une ligne « Voir les bouts ». |
| `v16_fix_c5_double` | C5 (COMPO-MODELE) | La fiche d'une partie a un bouton « ×2 » qui double sa longueur ; la fiche reste ouverte. |
| `v16_fix_c5_mesure` | C5 (COMPO-MODELE) | + et − changent la partie d'une mesure ; la fiche reste ouverte. |
| `v16_fix_c11` | C11 (COMPO-MODELE) | Après une partie, « ▶ le morceau » rejoue tout le morceau (barre de position visible). |
| `v16_fix_fix_te2` | FIX-TE2 (RESTES) | Pendant la lecture, la barre du haut montre la position du morceau. |

## Tous les correctifs depuis la v15

| Code | Lot | Où le voir |
|---|---|---|
| C1 | COMPO-MODELE | contrôle `v16_fix_c1` |
| C2 | COMPO-MODELE | contrôle `v16_fix_c2` + écoute de Benjamin (la ligne acid s'entend) |
| C3 | COMPO-MODELE | écoute de Benjamin : le drop garde son énergie (Le morceau ▶, passage au drop) |
| C4 | COMPO-MODELE | contrôle `v16_fix_c4` |
| C5 | COMPO-MODELE | contrôles `v16_fix_c5_double` et `v16_fix_c5_mesure` |
| C6 | COMPO-MODELE | œil de Benjamin : « Ajouter un Couplet » dans la fiche d'une partie (seulement quand c'est possible) |
| C7 | COMPO-MODELE | sans geste : resté hors du lot |
| C11 | COMPO-MODELE | contrôle `v16_fix_c11` |
| S-g21 | RESTES (R2) | œil de Benjamin : la cible du style du tuto ; l'écran de partage montre encore −9 (correctif partiel) |
| B1 | BANC-COMPO | sans geste : banc de composition |
| B2 | BANC-COMPO | sans geste : banc de composition |
| B3 | BANC-COMPO | sans geste : banc de composition |
| B4 | RESTES (R3) | sans geste : banc |
| B5 | BANC-COMPO | sans geste : banc de composition |
| B6 | BANC-COMPO | sans geste : banc de composition |
| B7 | RESTES (R4) | sans geste : banc |
| R5 | RESTES | sans geste : tests et outils |
| R6 | RESTES | sans geste : tests et outils |
| R7 | RESTES | sans geste : tests et outils |
| FIX-TE | RESTES | œil de Benjamin : en arabe à 200 %, la barre du haut tient sur l'écran |
| FIX-TE2 | RESTES | contrôle `v16_fix_fix_te2` |
| FIX-CM | COMPO-MODELE | œil de Benjamin : « Voir les bouts (N) » / « Cacher les bouts (N) » ; « ? » d'aide dans Le morceau. Tests du parcours : sans geste |
| FIX-CM2 | COMPO-MODELE | œil de Benjamin : en indonésien, « Kurang/Tambah satu birama » sur + et − |
| CAPTURES | CAPTURES | sans geste : captures de référence |

## Relecture neuve (points restants)

- Les contrôles C1, C5, C11 et FIX-TE2 visent la partie 0 ou 1 du morceau ouvert ; si elle est repliée dans un
  groupe de bouts, le contrôle sort rouge sans que le correctif soit en cause (à regarder avant de conclure).
  C4 sort rouge si le morceau n'a aucun groupe de bouts.
- La liste « Retester les corrections » joue aussi les contrôles en premier (même ordre que le bouton principal).
