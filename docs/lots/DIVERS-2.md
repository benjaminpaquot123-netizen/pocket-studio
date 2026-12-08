# Lot DIVERS-2 (correcteur, branche eq/divers-2, base 4564b2eb3)

Les trois défauts étaient déjà réglés sur la base : chacun est prouvé par un test qui passe, sans changer le code de l'appli.

| Défaut | Phrase d'acceptation | Preuve | Pourquoi le siège l'a vu |
|---|---|---|---|
| DIALOG-125 (grave) | Quand je crée un morceau après le téléchargement des sons du style, il utilise ces sons (pas de « n'ont pas pu être lus »). | `Dialog125DownloadedStyleSoundsTest` (pack servi en local, vrais FLAC, `BenchFlac`) : lignes sur `pack:dnb`, morceau créé, aucun avis de repli. | Ancien banc sans décodeur FLAC. |
| DIALOG-93 (gêne) | Quand je glisse sur la feuille Tempo, elle défile sans taper de chiffre. | `TempoSheetSwipeScrollsTest` (2 tests) : sur 360×540 dp la feuille défile et rien n'est tapé ; sur 360×780 dp (elle tient entière) rien n'est tapé. | La ligne DOIGT nomme la touche sous le doigt au départ du glissé, pas une frappe ; l'empreinte n'a pas changé. |
| LP-53 (gêne) | Quand une boucle joue déjà et que je touche un autre pad boucle, il attend la mesure suivante avec un anneau pâle. | Test hôte `lp53_second_loop_waits_for_the_next_bar` (état Waiting, muet jusqu'à la barre, part pile dessus) + `Lot6PadWaitingRingTest` existant (anneau pâle, « en attente »). | Le banc lit l'écran environ 1,1 s plus tard, la mesure était déjà passée. |

Fin : shards selftest et policy OK, garde transverse, relecture neuve.

Fin : relecture neuve faite (preuves resserrées, 49808395) ; tests ciblés verts ; shards selftest et policy OK ; garde transverse VERT (14 classes, 548 tests).
