# Lot C18T-11 : parties de la chanson et feuille d'import (rapport)

Base : `eq/paquet-47` ad557a3e0. Branche : `eq/c18t-11`. Tout est « tenté » (pas encore constaté par un testeur neuf).
Rouge : « rouge: a song's parts and the import sheet (C18T-11) » (21 tests rouges sur 28, les 7 verts sont des témoins). Vert : « vert: a song's parts and the import sheet (C18T-11) ».

- Tentés : C18-remix-97, 114, 113, 27, 187, 38, 184, 115.
- Déjà faits : aucun.
- Bloqué en partie, C18-remix-187 : la feuille est réparée, mais le test cité (`Cherche18RemixMesuresTest#inThreeBeatsABarEightBarsMakeASongOfEightBars`) reste rouge (11 mesures au lieu de 8) : il appelle `useSong` sans passer par la feuille, et `useSong` est dans `RhythmViewModel.kt`, interdit. Le même geste, fait par la feuille, est gardé par nos tests. Le jour où `useSong` compte en mesures du morceau, retirer la conversion de la feuille.
- Vu, non pris : C18-remix-186 (8 mesures qui en font 9 à certains tempos, 45 tempos sur 96) et C18-remix-188 (303 vide sur Do) restent rouges, hors lot.
- Vu, non pris : un beat dans la brique B seulement, briques décochées ou aucune partie trouvée : le morceau se pose sur la brique A, vide (`withRemixPlaced`, `Remix.kt`, hors liste).
- Trouvé par la relecture, réparé : beat dans la brique A et chanson de plus de 256 mesures, sa fin était coupée ; les briques restent alors cochées d'avance.
- Vu, non pris (relecture) : une prise au micro n'est pas copiée avec le beat dans les briques faites, et une brique qui n'a qu'une prise passe pour libre (`Scene.isEmpty`, `copySceneTo`, hors liste). Une chanson de plus de 256 mesures, quand il ne reste pas assez de briques libres, est coupée sans que la feuille le dise ; le message d'après le dit.
- Zones de texte : le commit ad40fb97 est la reprise telle quelle de 563d42d340 (lot C18T-01), demandée par le chef ; il touche `I18n.kt` et des catalogues vides, rien d'autre de ce lot n'y touche.
- Détails de la relecture, non pris : au bout de la chanson, « − » sur la longueur peut oublier la longueur voulue sans rien changer à l'écran ; aucun test ne garde l'annonce d'une vraie coupe (briques décochées, plus de 256 mesures).
- Pas de texte neuf, donc aucune clé orpheline et pas de `c18t_11.json` rempli.

Vérifications, sur 52c9d8b9 : `:project-model:test` entier et tests ciblés de l'appli, 1765 tests, 0 rouge, 3 sautés ; `garde-transverse.sh` vert (48 classes, 754 tests) ; `selftest.sh` vert (391 verts, 0 rouge, 168 sautés). Captures de la feuille d'import regardées entières, non commitées.

tests: *C18t11BeatTest *C18t11SheetTest *C18t11SongEndTest *F53ImportNotesTest *SongImportScreenshotTest *RepPlancheImportTest *RemixKeepsTheSongTest *Lot6VmSongOverrunTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongSections.kt, app/src/test/java/com/pocketstudio/app/remix/C18t11BeatTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t11SheetTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t11SongEndTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t11SectionsTest.kt, docs/decisions/c18t-11.md, docs/audits/ultra/c18t-11-rapport.md, docs/audits/ultra/c18t-11-relecture.md

Gardé aussi dans project-model : C18t11SectionsTest (mesures à 2 à 7 temps, tempo différent, plus de 256 mesures, beat dans une autre brique).

## Chemins

chemin: Remix > Mettre dans mon projet > Juste la voix sur mon beat | test: C18t11BeatTest#theVoiceAloneOnMyBeatIsHeardWithMyBeat
chemin: Remix > Mettre dans mon projet > Toute la chanson, avec un beat dans la brique A | test: C18t11BeatTest#theWholeSongFromBriqueAIsHeardWithMyBeat
chemin: Remix > Mettre dans mon projet > Faire des briques, coché à la main sur un beat | test: C18t11BeatTest#theBricksTickedByHandCarryMyBeat
chemin: Remix > Mettre dans mon projet, morceau en 3/4 : début des briques | test: C18t11SongEndTest#inThreeBeatsABarTheBricksFallOnThePartsOfTheSong
chemin: Remix > Mettre dans mon projet, morceau en 3/4 : chanson entière | test: C18t11SongEndTest#inThreeBeatsABarTheSongIsWhole
chemin: Remix > Mettre dans mon projet : fin de la chanson | test: C18t11SongEndTest#theEndOfASongWhosePartsBecameBricksIsNotCut
chemin: Remix > Mettre dans mon projet > phrases du bas (coupe) | test: C18t11SongEndTest#theSheetDoesNotAnnounceACutTheBricksAvoid
chemin: Remix > Mettre dans mon projet, beat en A et chanson très longue | test: C18t11SheetTest#aSongTooLongForOnePartIsWholeOnMyBeatToo
chemin: Remix > Mettre dans mon projet > Annuler | test: C18t11SheetTest#cancelWhileThePartsAreSoughtAddsNothing
chemin: Remix > Mettre dans mon projet > Seulement un passage, 3/4 | test: C18t11SheetTest#inThreeBeatsABarEightBarsOfTheSheetMakeASongOfEightBarsItFills
chemin: Remix > Mettre dans mon projet > Seulement un passage, longueur | test: C18t11SheetTest#aPassageNeverAsksForMoreBarsThanTheSongHasLeft
chemin: Remix > Mettre dans mon projet > Seulement un passage, De la mesure | test: C18t11SheetTest#backFromTheEndTheStartsAreTheSameAsOnTheWay

## À constater par un testeur neuf

« moyen » = gêne et « mineur » = détail de la fiche. Les lignes « corrige: » suivent le format du portail ; l'état reste « tenté ».

corrige: C18-remix-97 | gravité: grave | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11BeatTest
corrige: C18-remix-114 | gravité: moyen | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SongEndTest
corrige: C18-remix-113 | gravité: moyen | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SongEndTest
corrige: C18-remix-27 | gravité: moyen | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SheetTest
corrige: C18-remix-187 | gravité: mineur | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; la feuille seulement ; gardé par C18t11SheetTest
corrige: C18-remix-38 | gravité: mineur | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SheetTest
corrige: C18-remix-184 | gravité: mineur | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SheetTest
corrige: C18-remix-115 | gravité: mineur | rejeu impossible : aucun rejeu du banc n'importe une chanson séparée ; gardé par C18t11SongEndTest
