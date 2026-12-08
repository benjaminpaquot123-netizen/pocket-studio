# Lot B « synthé, mixage, tuto » (branche eq/lot-b-synthe, base 631d1934f)

| Défaut | Cause | Rouge | Vert | État |
|---|---|---|---|---|
| CMA-89 | déjà corrigé : le bouton d'enregistrement démarre sans que la page bouge | d863331d5 (test-preuve vert d'emblée) | — | déjà fait |
| CMA-92 | déjà corrigé : choisir une prise pendant la lecture du morceau garde la lecture du morceau | d863331d5 (test-preuve vert d'emblée) | — | déjà fait |
| SONS-29 | toucher : accord parasite dans le piano roll ; « même temps » : l'accord de la mesure 2 de gabber tombait au pas 24 | 6d3721f37, 24df4f6d8 | 0f99d9ee1, d06befbdb, 3cd5a26dc | fait (pas 16, tenu 12 pas : une copie exacte de la mesure 1 cochait l'étape Facile pad_2 à l'arrivée) |
| CMA-10 | l'écran Découpe ne montrait aucun moyen de retirer un morceau choisi | 8fbd3b0a4 | a7cc049f2 | fait (bouton « Retirer ») |
| DIALOG-94 | la ligne des pads (« Les pads sonnent… », « Kit ▾ ») restait coupée à moitié sous le panneau du tuto | 750732459 | 1859ae6bd | fait (ligne entière ou pas du tout) |
| SONS-84 | téléphone couché (720 dp à côté du rail) : deux panneaux, mais les pads gardaient leur hauteur debout ; sous le tuto, la tête « Pas : … » poussait la 2e rangée de pas | 63a32b526 | 593d3682a | fait |

## Relecture neuve (sous-agent, diff 631d1934f..HEAD) : rien de grave
- Mineur : couché + tuto, la tête de la grille (avec « Tous les pads ») s'efface ; aucun chapitre du tuto ne vise `all_pads` (vérifié par grep).
- Mineur : « Retirer » décoche tous les bouts choisis, une sauvegarde par bout ; une case seule se décoche toujours sur sa tuile.
- CMA-89 et CMA-92 : tests-preuves « déjà fait », sans code changé.

## Tests de fin
Tests ciblés verts ; garde-transverse VERT (14 classes, 548 tests) ; `:project-model:test` vert ; selftest vert (383 verts, 0 rouge) ; tuto-sweep : 0 chapitre bloqué, 3 graves `velocite-non-verifiee` déjà connus (afro_house, disco, liquid_dnb), aucun neuf.

## Suite SONS-29 (gabber.json)
Tests ciblés tuto + lotb verts ; `:project-model:test` vert ; garde-transverse VERT (14 classes, 548 tests). Relecture neuve : test complété (la mesure 2 reste écrite à la main). Mineur noté : les « why » du pad gabber disent « une frappe toutes les deux mesures » (inexact depuis toujours) ; les changer touche les traductions, hors liste.

## Rouge de paquet HumanLucasBugsTest (2026-12-08)
- `aDoubleTapOnCreerLaPisteBasseWritesNoNote` : la garde SONS-29 (0f99d9ee1) avalait aussi un toucher simple loin des pointillés. Garde limitée au mode « Accords » (le défaut SONS-29 est l'accord parasite). Test non modifié.
- Verts : HumanLucasBugsTest (8 + 1 assume préexistant), tests lotb, garde-transverse (14 classes, 548 tests).
