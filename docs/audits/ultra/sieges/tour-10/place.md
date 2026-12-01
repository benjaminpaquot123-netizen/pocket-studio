# Tour 10 — lot T10-PLACE partie 1 (place et rangées coupées)

Branche `eq/tour-10-place`, base 971fb9c8. Rouge puis vert pour chaque défaut, tests `*Tour10Place*`.

## Fait (tenté jusqu'au constat d'un testeur)
- mo28 (3fde47e4) : écran Découper, la liste des bouts coupée en bas montre un fondu (bande `cut_pieces_more`).
- mo26, part CutScreen (bf8d46d7) : en Mode simple, « Mesures 13 à 20 » en entier au lieu de « Mes. ».
- MISC-24 (978aa239) : accordeur, titre « Accorder ton instrument » traduit dans les 14 langues (zone `tour10place`).
- A4-L5 et mo25, part SoundTile (49792fb7) : titre de tuile sur 3 lignes, sous-titre sur 2, lus en entier à 130 %.
- mo6, mo7, part composant : `fadingEdges` (FadingScroll.kt), sous toutes les rangées qui défilent de côté (33 `fadingHorizontalScroll` et `ChipRow`), dessine un petit chevron « › » au bout coupé tant qu'il reste quelque chose, à gauche en arabe. Test lu en pixels (Tour10PlaceChipTest). Un premier essai dans `ChipRow` (73ab938e) n'atteignait aucun écran (aucun appelant, vu à la relecture) : retiré.

## Bloqué (hors de ma liste de fichiers)
- T13 : la cause est dans `TrackBar.kt`.
- mo26, « mes. » de la barre de lecture : `PlayStrip.kt` (BarsFitting), interdit.
- Titre du glossaire de l'accordeur, encore « Accordeur » : `help/Glossary.kt`.
- mo25 : barre du haut (`TopBar.kt`) et `LibraryScreen`, hors liste.
- mo6/mo7 : une rangée qui ne passe pas par `fadingEdges` (LazyRow ou Row maison d'un autre écran) n'a pas le chevron ; à vérifier écran par écran par les lots qui possèdent ces fichiers.

## Captures de référence à réenregistrer
- `cut_screen`, `cut_screen_magnifier` : fondu en bas de la liste des bouts (vu, le reste de l'écran ne bouge pas).
- Chevron vu sur : `piano_roll_waltz`, `piano_roll_clipboard`, `drum_poly_chance`, `song_chords_strip`, `track_frozen` (à réenregistrer, et toute autre capture où une rangée déborde).
- Sans doute aussi : `cut_bout*`, `nav_sons_*`, les captures de l'accordeur, de RealInstruments et de la bibliothèque (tuiles sur plus de lignes), et celles du piano roll où une rangée de puces déborde.

## Selftest et relecture
- `scripts/bench/selftest.sh` vert sur d6264ffc (code final) : 379 verts, 0 rouge, 0 en quarantaine, 163 sautés connus.
- Relecture neuve à l'aveugle : un grave (la flèche dans `ChipRow` n'atteignait aucun écran), corrigé en la déplaçant dans `fadingEdges`. Mineurs laissés : retrait du code dans le nouveau Box de `CutScreen.PieceList` (cosmétique) ; le test de la liste des bouts lit la bande taggée, pas le dessin du fondu ; tuiles de son jusqu'à deux lignes plus hautes (grilles à regarder dans les captures réenregistrées).
