# L29-TUTO-1 : rapport (tuto 3/6)

Branche `eq/l29-tuto-1`, base `dc2a28f23`.

| Défaut | État | Preuve (rouge → vert) |
|---|---|---|
| SONS-78 | tenté | 343a8553, 88aa7916 → 97ded902, f92c3c0b (`L29Tuto1TwoBassesTest` : retro_techno, Facile et Pro) |
| TUTOA-32 | tenté | 75e77eac → 62f5c9a2, cba908ce (`L29Tuto1ButtonStaysTest` ; parcours et siège adaptés) |
| TUTOA-34 | tenté | 7f42cba0 → 20d7bdd6 (`L29Tuto1SkipLineTest`) |
| TUTOA-35 | tenté | 06dcea6e → 56edb433 (`L29Tuto1FoldArrowTest`) |
| TUTOA-37 | tenté | 86009c87 → 1f081818 (`L29Tuto1EndListTest`) |
| SWING-TEXTES | tenté | cb8708ac → 7b41666b (`L29Tuto1SwingWordsTest`, 14 langues) |
| CI-L04 | tenté | rouge = CI 1047 → a0f7535c (`Coquille2SeatTest`) |

## Notes
- SONS-78 : dans un style avec une ligne 303, quand la piste Basse est créée, le tuto dit que « Acid 303 » est une autre machine et que les étapes parlent de la piste Basse. La puce Acid elle-même (AppSpaces) est hors de mes fichiers : laissée.
- TUTOA-32 : quand une étape d'écoute se coche pendant qu'elle est affichée, le gros bouton garde sa place et son rôle (Écouter ou Arrêter), et « Suivant → » reste à sa place. Une étape déjà faite à l'arrivée, ou affichée avec « Bravo », garde l'ancien « Étape suivante ». `TutoJourneyTest` et `Tour6TutoCellsPanel100Test` passent maintenant par « Suivant → ».

## Tests de fin
- `:project-model:test` : 1477 tests, 0 échec.
- Classes ciblées de l'appli (L29Tuto1*, TutoJourneyTest, Tour9L14TutoPanelTest, Tour6TutoCellsPanel100Test, Coquille2SeatTest) : 95 + 17 tests verts. Aucune capture n'a changé.
- `scripts/bench/selftest.sh --cas` : vert.
- Groupe `*Tuto*` entier et `tuto-sweep.sh` : pas rejoués en local, sur consigne du chef (c'est la CI du paquet l05 qui s'en charge). Le premier passage du groupe entier a montré trois classes cassées par TUTOA-32, corrigées dans cba908ce.

## Relecture neuve (sous-agent)
Rien de grave. Points mineurs laissés :
1. TUTOA-32 : `arrivedDone` (remember) se perd si la barre quitte la composition (repli ou dépli) ; l'étape revient alors au gros « Étape suivante ».
2. TUTOA-34 : la branche « ma musique entendue » n'a pas de test dédié.
3. La ligne effacée après `save()` se compare à l'ancien `made` (sans danger).
