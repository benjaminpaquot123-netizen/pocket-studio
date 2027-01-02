# REP-PAQUET-57 : rapport (cinq rouges du paquet 57)
Branche `eq/rep-paquet-57`, base `804451979531b6f71fbe21fdf537d43ebb83a0fd`. Dernier code : `76c7537478300fad639461dc591f1d903355d3e1`.
État : 5 points, 5 réparés (« tentés » tant qu'un testeur neuf ne les a pas vus). Aucune limite élargie, aucun test sauté ni affaibli.

tests: CountWordsTest, PieceSheetTest, Coquille2SeatTest, P20HelpLabelsTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/test/java/com/pocketstudio/app/remix/PieceSheetTest.kt, app/src/test/java/com/pocketstudio/app/ui/Coquille2SeatTest.kt, project-model/src/main/resources/i18n/ar/p_20.json, project-model/src/main/resources/i18n/ar/plurals.json, project-model/src/main/resources/i18n/de/p_20.json, project-model/src/main/resources/i18n/en/p_20.json, project-model/src/main/resources/i18n/es/p_20.json, project-model/src/main/resources/i18n/hi/p_20.json, project-model/src/main/resources/i18n/id/p_20.json, project-model/src/main/resources/i18n/it/p_20.json, project-model/src/main/resources/i18n/ja/p_20.json, project-model/src/main/resources/i18n/ko/p_20.json, project-model/src/main/resources/i18n/nl/p_20.json, project-model/src/main/resources/i18n/pl/p_20.json, project-model/src/main/resources/i18n/pl/plurals.json, project-model/src/main/resources/i18n/pt-BR/p_20.json, project-model/src/main/resources/i18n/tr/p_20.json, project-model/src/main/resources/i18n/zh-CN/p_20.json, docs/decisions/rep-paquet-57.md

## Phrases d'acceptation et état
| Point | Phrase | État |
|---|---|---|
| 1, S-55-3 | « Le test lit le nouveau nom, aussi précisément qu'avant. » | tenté, test seul : REP-GEL (294391375a) a bien voulu « Pad A5 du Live », l'appli n'est pas touchée |
| 2, S-n7-5 | « Le test lit la nouvelle forme et vérifie toujours la même longueur. » | tenté, test seul : REP-GEL (28ef308ebc) a bien voulu « mesure 4.1/4 » ; la longueur comparée est la même |
| 3, P-44 | « Toutes les formes existent, en vrai polonais et en vrai arabe. » | tenté : dix formes ajoutées (pl few, many ; ar two, few, many, pour deux phrases) |
| 4, P-20 | « « Pas moins de … pads » passe par trCount, juste dans les 14 langues. » | tenté : forme au singulier ajoutée dans les 14 langues, formes polonaises et arabes ; le nombre vaut 6, 8 ou 12 à l'écran |
| 5, P-17 et P-20 | « L'étiquette ne dépasse plus la limite, et rien de ce que P-17 et P-20 ont réparé ne recule. » | tenté : une place qui couvre plus de 13 % d'un bouton voisin étiqueté coûte 60 dp de plus ; la place du zoom (P-17) et la limite du test (13,5 %) n'ont pas bougé |

Point 5, cause : le placement protégeait le milieu d'un voisin et comptait la surface commune par rapport à l'étiquette, jamais la part du voisin couverte ; « Mes projets » mordait sur REC de 15 %. C'est un surcoût, pas un interdit : un écran trop plein garde toutes ses étiquettes, et peut encore dépasser.

corrige: REP-PAQUET-57-1 | gravité: mineur
corrige: REP-PAQUET-57-2 | gravité: mineur
corrige: REP-PAQUET-57-3 | gravité: mineur
corrige: REP-PAQUET-57-4 | gravité: mineur
corrige: REP-PAQUET-57-5 | gravité: mineur

## Chemins
chemin: Fiche d'un morceau, supprimer | test: PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong
chemin: Structure, prise dans une brique, compteur | test: Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard
chemin: Live, carte « Pads live », « Pads : 4 6 8 12 16 », taille grisée | test: CountWordsTest#aCountedWordGoesThroughThePluralRule
chemin: Structure, « ? », étiquettes | test: P20HelpLabelsTest#structure

## Rouge puis vert
Les tests rouges existaient déjà : pas de commit « rouge: ». Preuves des points 3, 4 et 5 dans `docs/audits/ultra/rouges-constates/`, rejouées avant chaque correction ; 1 et 2 (tests seuls) vus rouges sur la base, sans pièce jointe.
- `f075046a1a` tests: the live pad's new name and the counter's beat, as REP-GEL writes them (S-55-3, S-n7-5)
- `d169d25a1b` vert: every count has its forms in Polish and Arabic, the sounds and pads missing too (P-44, CountWordsTest#everyCountHasItsFormsInEveryLanguage)
- `6615af319b` vert: the smallest number of pads goes through the plural rule, right in the 14 languages (P-20, CountWordsTest#aCountedWordGoesThroughThePluralRule)
- `76c7537478` vert: a « ? » label covers no more than a corner of a neighbour, REC beside « Mes projets » too (P-20, P-17, P20HelpLabelsTest#structure)
- `6cdf3ba97a` docs: red seen for the three greens of REP-PAQUET-57

## Contrôles
- Base rejouée : les cinq rouges de la fiche, rien d'autre dans leurs classes.
- Classes P17*, P20*, P44*, RepGel*, CountWordsTest, PieceSheetTest, Coquille2SeatTest, tests d'étiquettes, SpacesTest, ScreenScanTest, RepT17RetourRougesTest : 59 classes, 630 tests, 1 rouge, hérité (plus bas).
- `:project-model:test` en entier : 2775 tests, 1 rouge, hérité (plus bas) ; I18nCatalogTest vert.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges, liste connue)
- Captures regardées en entier, avant et après, non commitées : Structure à 100 % et à 130 %, Live, toutes avec « ? ». À 100 %, « Mes projets » et « Boucler la partie » sont revenues à côté de leur bouton et REC est dégagé. À 130 % et dans le Live, rien n'a changé.

## Ce qui n'est pas vert, et que ce lot n'a pas touché
- `RepT17RetourRougesTest#t17_20_backFromTheLibraryGivesChangeTheSoundBack` : rouge à l'identique sur la base. Le test cherche « Pad 1 » dans « Changer le son » et n'y trouve plus ce nom ; sans doute le même changement de nom que le point 1 (REP-GEL), non vérifié. Fichier hors de la liste permise.
- `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi` : un texte de `p_25.json`, connu comme hérité.
- Vu sur les captures, déjà là avant : à 130 %, « Volumes », « Tes pistes » et « Projets, aide » sont loin de leur bouton, reliées par un trait.
