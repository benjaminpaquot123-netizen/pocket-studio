# Tri des défauts C10 et C13 (lot L09, 2026-12-04)

Source : `docs/lots/COMPO-SORTIE.md`. Lu dans le code de la tête `eq/l09-docs` (texte seul, aucun code touché).

| Défaut | Classement | Preuve lue dans le code |
|---|---|---|
| C10 (volume annoncé = volume mesuré à 1 LU près) | **encore là** (cas M4A baissé seulement) | `RhythmViewModel.kt:11847-11885` : `M4aGuard.run` rend `checked.gain` (gain baissé par `AacEncoder.headroomGain`, `ExportCheck.kt:183`), mais seul `checked.decodedPeakDb` est gardé (l. 11885) ; `tagAndReport` (l. 11393-11410) passe `report` tel que rendu à `ProReport.write`, et `ProReport.lines` (`ExportReport.kt:21-33`) affiche `r.lufs` sans le corriger de 20·log10(gain). En WAV et FLAC (gain 1), l'écart reste celui que `MasterLoudnessTest` constate. |
| C13 (l'export s'arrête ≤ 2 s après la fin) | **sans objet** dans l'usage normal ; **encore là** dans un cas limite | `ExportSpan.kt:39-41` : avec un fondu (par défaut), `tailFrames = 0` (le fichier finit pile à la fin du fondu) ; sans fondu, queue mesurée 1,69 s (banc, `COMPO-SORTIE.md` l. 18). Cas limite : sans fondu avec une réverbe ou un écho très longs, la queue va jusqu'au plafond `ExportSpan.MAX_TAIL_FRAMES` (10 s), coupée à −90 dBFS. |

## Restes (hors lot, code)

- C10 : corriger le volume affiché en M4A de 20·log10(`checked.gain`) dans `RhythmViewModel` (passer le gain à `tagAndReport`), avec un test rouge puis vert. À un lot export.
- C13 : si la règle « ≤ 2 s » doit tenir aussi sans fondu avec une longue réverbe, couper la queue au premier passage sous −60 dBFS plutôt qu'à −90 dBFS. Décision de produit, à un lot export.
