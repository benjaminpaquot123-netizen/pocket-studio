# Lot CŒUR-R2 (réparation du paquet cœur 2, CI 1073)

Branche `eq/l33-coeurr2`, base `eq/paquet-coeur2` `4bd8b8bb`. Les 10 rouges reproduits par tests ciblés sur la base.

## Coupables et réparations
- I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource : C06 `036dc3fb` (le bouton d'effet affiche `param.format(v)`, la valeur jouée). Source contrôlée mise à jour, entrée unique (`543afd9f`).
- BenchTour1Test, Tour5BloquantsTest ×2, ThumbBarBigTextTest, ThumbBarBigTextSmallPhoneTest, Coquille3SeatTest ×2, Tour8KeyboardBigFontTest ×2 : CŒUR-R RECBAR-48 (`fb2f5925`, `ec83467a`, RecordBar.kt). La ligne propre de « Garder… » prenait la place des touches et des notes. Réparé (`8022fd3c`) : sur le clavier, si le carré ne tient pas, il quitte la rangée et la seconde place n'a sa ligne que s'il y a quelque chose à garder ou à dire ; les pads gardent la règle de CŒUR-R.
- Captures : 19 réenregistrées, toutes des changements voulus du paquet (noms des pads, MIDI en tête de l'export, « Mes fichiers », barre d'enregistrement, phrase Frigio, barre du bas uniforme), regardées en entier (`15dbc8d5`).

## Vérifications (tête 15dbc8d5)
- 18 classes ciblées vertes (les 10 rouges, record.*, LanguagesScanTest, RhythmHeadTutoTest, T14, T11R).
- Captures : test + compareRoborazziDebug sur les 45 classes à captures : 672 tests verts, 0 écart (c02_voice_row n'a pas de référence, capture de lot seulement). verifyRoborazziDebug entier dépasse 100 min sur cette machine.
- Garde transverse : 9 classes, 482 tests, VERT. shards selftest et policy OK ; `selftest.sh --cas` vert.
- Relecture neuve : aucun défaut bloquant. Note : sur le clavier quand le carré ne tient pas, la barre gagne une ligne au moment où une prise devient gardable (voulu ici, à l'encontre du « ne bouge jamais » de SONS-48 dans le commentaire).
