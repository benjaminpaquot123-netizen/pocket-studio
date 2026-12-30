# REP-RESTES-ECRANS : relecture neuve

relu : d46d0021cd1137b4a9393679cd489e3d6478a950

Relecture en lecture seule par un sous-agent neuf : code, tests, décisions, rapport et preuves des rouges. Rien n'a changé dans le code après elle.

## Rouges constatés

- rouge constaté : d2950c551c99f32fed6fb286d67132493260ca1d : rejoué sur 2db836697099ebc115ce20b7b7224f4fd7c344c3 : 8 rouges sur 9, puis 9 verts
- rouge constaté : bbcaba599bba50c7f0c955aa5b2bb58baa34aed4 : rejoué sur d2950c551c99f32fed6fb286d67132493260ca1d : 10 rouges sur 12, puis 12 verts
- rouge constaté : 9d789d8e3e9725541319334b417404ff27bbd2c6 : rejoué sur 7b955fa4b406181262054dd652e91ad44e164ba1 : 8 rouges sur 11, puis 12 verts (un test ajouté avec le vert)
- rouge constaté : 99ee52131e3012a2d25c636d1c717404a18862bd : rejoué sur 7b093e7c95095f69a5259fd9e96a245ee1cb12f1 : 3 rouges sur 15, puis 15 verts

## Trouvé par cette relecture : 7 mineurs, écrits, pas réparés

1. `ui/PlayStrip.kt` (vers 236-242) : tant que le message replie ou couvre la bande, la puce « Solo » et le ■ des boucles de pads sont cachés aussi ; ils reviennent avec « Compris ». La décision ne citait que la position, « ? » et la boucle.
2. `ui/AppRootNotices.kt` (vers 127) : jusqu'à lettres × interface = 1,6, l'ancienne carte reste. Lettres de 130 à 160 % avec l'interface à 100 % : pas prouvé par un test.
3. `RepRestesEcransNoticeTest#messageIsReadAndClosed` : il ne vérifie que la présence du message et de « Compris ». La ligne entière lisible n'est prouvée qu'en français et en Mode complet ; le glissement jusqu'à la fin du texte ne l'est pas.
4. `RepRestesEcransNoticeBarsTest#overTheCutTheMessageKeepsItsCard`, Mode simple : une garde, déjà verte sur le commit rouge ; seule la variante du Mode complet était rouge.
5. `remix/CutScreen.kt` (vers 790, `besideMore`) : 9d789d8e3 change aussi le bas de la place, sans test rouge pour ce morceau.
6. `ui/AppRootNotices.kt` (vers 560, `DoneLine`), soupçon non mesuré : en lettres 200 %, le bas de « Fait : … · Annuler » pourrait passer sous le message.
7. `ui/AppRootNotices.kt` (vers 144), soupçon non mesuré : message ouvert, quand « Tempo calé » s'en va seul, la bande se replie et la page remonte.

## Relectures d'avant

- a4da83822d062d990bc39098bda207e8759021ca et 6feab75f541a0699afea675555fad5e15bffa5e6 : 0 bloquant, 0 grave chacune. Le moyen de la seconde (le message couvrait la prise de notes) est réparé par 99ee52131 ; le reste est réparé ou écrit au rapport.

## Self-test : ROUGE, un seul test, déjà rouge avant ce lot

- `scripts/bench/selftest.sh` sur d46d0021c : 399 verts, 2 rouges, 168 sautés. Les 2 rouges sont le même test, joué deux fois (seul, puis sous charge) : `BenchAmeneesProfilesTest#theAmeneeIsReady[tuto:jersey_club:8 lang=zh-CN device=foldable font=200 mode=pro]`, « le tuto repris n'est jamais venu ».
- Rejoué à part : même échec sur 209196e91 (mon départ, avant tout changement) et sur ab2dff43c (la branche fusionnée), 1 rouge à chaque fois. Il ne vient donc pas de ce lot. Il touche le tuto ou le banc, interdits par la fiche : pas réparé ici.
- Ce rouge manque à la section « Ce qui n'est pas vert » du rapport, écrite avant lui.

## Pas vert

- `L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto` : point 2 de la fiche, bloqué (détail au rapport).
- Le self-test, ci-dessus.

Verdict : 0 bloquant, 0 grave
