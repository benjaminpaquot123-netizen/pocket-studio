# Tour 10 — lot T10-AIDE (partie 1, aide et navigation)

Branche `eq/tour-10-aide`. Chaque défaut : commit « rouge » (test ciblé qui échoue) puis « vert ». Tout est « tenté » tant qu'un testeur neuf ne l'a pas constaté.

## Fait (tenté)
| Défaut | Rouge → vert | Test |
|---|---|---|
| G-5, MISC-16 | ffb32cb4 → 45b22fe9 | `Tour10AideHelpLabelsTest` (étiquettes d'aide jamais posées sur leur commande à 130 %, l'onglet Rythme dit « Rythme ») |
| A4-G6, F105-reste | 1cf13f96 → c6271b2a | `Tour10AidePlayStripTest` (bandeau solo garde « +n », nom de partie entier à 130 % et 200 %) |
| V10 | 31c341fb → 58e57de8 | `Tour10AideSpaceBarTest` (aucun onglet coupé ni réduit à l'icône à 130 %) |
| mo16, MISC-05 | 992de6a9 → fd7fc45c, puis 7f2a41d0 et correctif suivant | `Tour10AideModeChoiceTest` (badge entier, carte Pro lisible, « Fermer » visible à 200 %) |
| MISC-13 | 1449958f → 88cf74aa | `Tour10AidePlusLandscapeTest` (Plus en paysage : « ↓ n autres » sur la liste coupée) |

## Notes
- mo16 : la première version (BoxWithConstraints) cassait l'étape « mode » sur tablette (`Tour8PlusRowsFitTest`, cartes côte à côte en `IntrinsicSize.Min`). Remplacée par un `Layout` avec ses propres hauteurs intrinsèques ; capture tablette identique à avant (800×140).
- « Fermer » hors de la zone qui défile : le rouge vient du même test que le badge, pas d'un test isolé.
- Aucun texte neuf : pas de `tour10aide.json` ni de ligne dans `I18n.AREAS`.

## Self-test du banc
Vert sur 071387e4 : 379 verts, 0 rouge, 0 en quarantaine, 163 sautés.

## Bloqué
Rien.

## Captures à réenregistrer (le chef, `recordRoborazziDebug`)
Nav*ScreenshotTest (barre des espaces, Plus paysage), UiScale (play strip, solo, barre des espaces), dialogue et étape du choix du mode.

## Relecture neuve (sous-agent à l'aveugle, rien de grave)
- Spotlight : quand les 20 places autour d'un contrôle sont prises, son étiquette ne s'affiche pas (avant aussi possible, la place « dessus » ne sert plus) ; `Tour10AideHelpLabelsTest` ne compte pas les étiquettes perdues. À surveiller au tour de testeurs.
- PlayStrip : sous 300 dp de place (téléphone à 130 %), la flèche ▾ du nom de partie disparaît et le tempo passe sur deux lignes, aussi à 100 % en écran partagé.
- Onglet Rythme (Simple) : l'étiquette dit « Rythme », comme demandé, mais n'explique rien de plus.
