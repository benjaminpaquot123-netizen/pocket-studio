# Lot B « synthé, mixage, tuto » (branche eq/lot-b-synthe, base 631d1934f)

| Défaut | Cause | Rouge | Vert | État |
|---|---|---|---|---|
| CMA-89 | déjà corrigé : le bouton d'enregistrement démarre sans que la page bouge | d863331d5 (test-preuve vert d'emblée) | — | déjà fait |
| CMA-92 | déjà corrigé : choisir une prise pendant la lecture du morceau garde la lecture du morceau | d863331d5 (test-preuve vert d'emblée) | — | déjà fait |
| SONS-29 | un toucher pendant la démo du tuto posait un accord parasite dans le piano roll | 6d3721f37 | 0f99d9ee1 | toucher : fait ; « même temps » : bloqué (l'accord pointillé vient de `tutos/gabber.json`, `24` → `16`, fichier hors liste) |
| CMA-10 | l'écran Découpe ne montrait aucun moyen de retirer un morceau choisi | 8fbd3b0a4 | a7cc049f2 | fait (bouton « Retirer ») |
| DIALOG-94 | la ligne des pads (« Les pads sonnent… », « Kit ▾ ») restait coupée à moitié sous le panneau du tuto | 750732459 | 1859ae6bd | fait (ligne entière ou pas du tout) |
| SONS-84 | téléphone couché (720 dp à côté du rail) : deux panneaux, mais les pads gardaient leur hauteur debout ; sous le tuto, la tête « Pas : … » poussait la 2e rangée de pas | 63a32b526 | 593d3682a | fait |

## Relecture neuve (sous-agent, diff 631d1934f..HEAD) : rien de grave
- Mineur : couché + tuto, la tête de la grille (avec « Tous les pads ») s'efface ; aucun chapitre du tuto ne vise `all_pads` (vérifié par grep).
- Mineur : « Retirer » décoche tous les bouts choisis, une sauvegarde par bout ; une case seule se décoche toujours sur sa tuile.
- CMA-89 et CMA-92 : tests-preuves « déjà fait », sans code changé.

## Tests de fin
Tests ciblés verts ; garde-transverse VERT (14 classes, 548 tests) ; `:project-model:test` vert ; selftest vert (383 verts, 0 rouge) ; tuto-sweep : 0 chapitre bloqué, 3 graves `velocite-non-verifiee` déjà connus (afro_house, disco, liquid_dnb), aucun neuf.
