# Tour 10 — lot T10-PLACE partie 1 (place et rangées coupées)

Branche `eq/tour-10-place`, base 971fb9c8. Rouge puis vert pour chaque défaut, tests `*Tour10Place*`.

## Fait (tenté jusqu'au constat d'un testeur)
- mo28 (3fde47e4) : écran Découper, la liste des bouts coupée en bas montre un fondu (bande `cut_pieces_more`).
- mo26, part CutScreen (bf8d46d7) : en Mode simple, « Mesures 13 à 20 » en entier au lieu de « Mes. ».
- MISC-24 (978aa239) : accordeur, titre « Accorder ton instrument » traduit dans les 14 langues (zone `tour10place`).
- A4-L5 et mo25, part SoundTile (49792fb7) : titre de tuile sur 3 lignes, sous-titre sur 2, lus en entier à 130 %.
- mo6, mo7, part composant (73ab938e) : `ChipRow` montre une flèche « → » (« ← » en RTL) au bout coupé tant qu'il reste des puces (tag `chip_row_more`).

## Bloqué (hors de ma liste de fichiers)
- T13 : la cause est dans `TrackBar.kt`.
- mo26, « mes. » de la barre de lecture : `PlayStrip.kt` (BarsFitting), interdit.
- Titre du glossaire de l'accordeur, encore « Accordeur » : `help/Glossary.kt`.
- mo25 : barre du haut (`TopBar.kt`) et `LibraryScreen`, hors liste.
- mo6/mo7 sur les écrans d'autres lots : `ChipRow` n'est utilisé que dans `PianoRoll.kt` ; les 33 `fadingHorizontalScroll` (PianoRoll, EffectsBox, TrackSheet, ControllerUi, Rythme) n'ont qu'un fondu. Il faudrait le même indice dans `FadingScroll.kt`, à faire écran par écran avec un lot qui possède ces fichiers.

## Captures de référence à réenregistrer
- `cut_screen`, `cut_screen_magnifier` : fondu en bas de la liste des bouts (vu, le reste de l'écran ne bouge pas).
- Sans doute aussi : `cut_bout*`, `nav_sons_*`, les captures de l'accordeur, de RealInstruments et de la bibliothèque (tuiles sur plus de lignes), et celles du piano roll où une rangée de puces déborde.
