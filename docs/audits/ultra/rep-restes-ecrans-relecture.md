# REP-RESTES-ECRANS : relecture neuve

relu : 4cb6fbbcb26cdbe365e0ae70d2d5f96b84befe56

La relecture précédente portait sur d46d0021cd1137b4a9393679cd489e3d6478a950 ; ses constats sont gardés tels quels ci-dessous, et la fusion a sa section à la fin.

Relecture en lecture seule par un sous-agent neuf : code, tests, décisions, rapport et preuves des rouges. Rien n'a changé dans le code après elle.

## Rouges constatés

rouge constaté : d2950c551c99f32fed6fb286d67132493260ca1d : rejoué sur 2db836697099ebc115ce20b7b7224f4fd7c344c3 : 8 rouges sur 9, puis 9 verts
rouge constaté : bbcaba599bba50c7f0c955aa5b2bb58baa34aed4 : rejoué sur d2950c551c99f32fed6fb286d67132493260ca1d : 10 rouges sur 12, puis 12 verts
rouge constaté : 9d789d8e3e9725541319334b417404ff27bbd2c6 : rejoué sur 7b955fa4b406181262054dd652e91ad44e164ba1 : 8 rouges sur 11, puis 12 verts (un test ajouté avec le vert)
rouge constaté : 99ee52131e3012a2d25c636d1c717404a18862bd : rejoué sur 7b093e7c95095f69a5259fd9e96a245ee1cb12f1 : 3 rouges sur 15, puis 15 verts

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

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)

Fusion lue : 4cb6fbbcb2, parents 8d251b2a97 (ce lot) et f841d69de6 (REP-FILTRE, T18-14, paquet 55). Par un sous-agent neuf, en lecture seule : aucun test joué.

Contrôlé :

- Entre d46d0021cd et 8d251b2a97, seul ce fichier de relecture change : aucun code.
- Un seul conflit, `scripts/bench/garde-classes.txt` : les lignes des deux côtés sont gardées, sans doublon ni marqueur.
- `CutScreen.kt`, `ui/AppRootNotices.kt`, `ui/AppRootTopBar.kt` : identiques à ceux du lot ; le paquet ne les avait pas changés. Face au paquet, la fusion n'apporte que les fichiers du lot.
- Aucun fichier de test supprimé, aucun `@Test` retiré, aucun saut ajouté. `CountWordsTest`, `scripts/bench/test_portes_bases.py` et le dossier `bentest` sont exactement ceux du paquet.
- Les anciens tests retouchés le sont par le paquet, pas par la fusion. `SimuConsignesTest` y perd l'étape « + … · Drop », que le paquet remplace par « Créer la partie « Drop » » (ade3bed5e7).
- Les tags lus par les tests du lot existent encore ; aucun usage restant trouvé des textes que le paquet a retirés.
- Aucun lien symbolique, audio ou archive ajouté ; aucun motif de secret trouvé.

Pas contrôlé :

- Compilation, tests, self-test et CI sur la tête fusionnée. Le « Code testé » du rapport est d'avant la fusion.
- Le fond des lots du paquet, qui ont leurs propres relectures : seulement leurs croisements avec ce lot.

Constats :

- Bloquant : aucun.
- Grave : aucun.
- Moyen : aucun.
- Mineur : `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt:117-126`, `324-352`, `531-578` : le paquet a refait la barre de prise et le choix après la prise, donc leurs hauteurs. `RepRestesEcransNoticeBarsTest` (les cas à 200 %) a été écrit avec l'ancienne barre : à rejouer.
- Mineur : `app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceTake.kt:96-102` : la ligne « Fait » peut maintenant joindre deux phrases, donc être plus haute, là où `app/src/main/java/com/pocketstudio/app/ui/AppRootNotices.kt:558-573` lui fait une place. Cela renforce le soupçon 6 ci-dessus ; pas mesuré.
- Mineur : `docs/audits/ultra/rep-restes-ecrans-rapport.md` (fin) : « Garder / Refaire se coupent » décrit l'ancienne barre, que le paquet semble avoir réparée ; à revoir après rejeu.

Verdict : 0 bloquant, 0 grave
