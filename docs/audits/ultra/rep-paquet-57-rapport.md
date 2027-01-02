# REP-PAQUET-57 : rapport (neuf rouges du paquet 57, et un défaut trouvé en relecture)
Branche `eq/rep-paquet-57`, base `804451979531b6f71fbe21fdf537d43ebb83a0fd`. Dernier code : première passe `76c7537478300fad639461dc591f1d903355d3e1`, deuxième passe `1dd63d1bef7aa7e63f2c04352604150d791701a9`, troisième passe `8babbcf15ab4dedca5ef8153efb189203d2cf003` et `6f421528a6df762e68f07cb994ad3813c48213c4`.
État : 9 points, 9 réparés (« tentés » tant qu'un testeur neuf ne les a pas vus). Aucune limite élargie, aucun test sauté ni affaibli.

tests: CountWordsTest, PieceSheetTest, Coquille2SeatTest, P20HelpLabelsTest, RepT17RetourRougesTest, RepPaquet57WizardBigTextTest, RepPaquet57WizardFingerTest, L31GuideMelodyInReachTest, L31PlusTilesSeenTest, P26WizardGuideTest
fichiers: app/src/test/java/com/pocketstudio/app/RepT17RetourRougesTest.kt, project-model/src/main/resources/i18n/hi/p_25.json, app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/test/java/com/pocketstudio/app/remix/PieceSheetTest.kt, app/src/test/java/com/pocketstudio/app/ui/Coquille2SeatTest.kt, project-model/src/main/resources/i18n/ar/p_20.json, project-model/src/main/resources/i18n/ar/plurals.json, project-model/src/main/resources/i18n/de/p_20.json, project-model/src/main/resources/i18n/en/p_20.json, project-model/src/main/resources/i18n/es/p_20.json, project-model/src/main/resources/i18n/hi/p_20.json, project-model/src/main/resources/i18n/id/p_20.json, project-model/src/main/resources/i18n/it/p_20.json, project-model/src/main/resources/i18n/ja/p_20.json, project-model/src/main/resources/i18n/ko/p_20.json, project-model/src/main/resources/i18n/nl/p_20.json, project-model/src/main/resources/i18n/pl/p_20.json, project-model/src/main/resources/i18n/pl/plurals.json, project-model/src/main/resources/i18n/pt-BR/p_20.json, project-model/src/main/resources/i18n/tr/p_20.json, project-model/src/main/resources/i18n/zh-CN/p_20.json, docs/decisions/rep-paquet-57.md, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/test/java/com/pocketstudio/app/guide/RepPaquet57WizardBigTextTest.kt, app/src/test/java/com/pocketstudio/app/library/RepPaquet57WizardFingerTest.kt, scripts/ci/test-durations.tsv, scripts/ci/shards.py

## Phrases d'acceptation et état
| Point | Phrase | État |
|---|---|---|
| 1, S-55-3 | « Le test lit le nouveau nom, aussi précisément qu'avant. » | tenté, test seul : REP-GEL (294391375a) a bien voulu « Pad A5 du Live », l'appli n'est pas touchée |
| 2, S-n7-5 | « Le test lit la nouvelle forme et vérifie toujours la même longueur. » | tenté, test seul : REP-GEL (28ef308ebc) a bien voulu « mesure 4.1/4 » ; la longueur comparée est la même |
| 3, P-44 | « Toutes les formes existent, en vrai polonais et en vrai arabe. » | tenté : dix formes ajoutées (pl few, many ; ar two, few, many, pour deux phrases) |
| 4, P-20 | « « Pas moins de … pads » passe par trCount, juste dans les 14 langues. » | tenté : forme au singulier ajoutée dans les 14 langues, formes polonaises et arabes ; le nombre vaut 6, 8 ou 12 à l'écran |
| 5, P-17 et P-20 | « L'étiquette ne dépasse plus la limite, et rien de ce que P-17 et P-20 ont réparé ne recule. » | tenté : une place qui couvre plus de 13 % d'un bouton voisin étiqueté coûte 60 dp de plus ; la place du zoom (P-17) et la limite du test (13,5 %) n'ont pas bougé |
| 6, T17-20 | « C'est toujours le même pad qui doit revenir, et un autre pad doit faire échouer le test. » | tenté, test seul : l'écran dit « le pad A1 » au lieu de « le pad live 1 » (f7f2068615, REP-GEL, S-55-3) ; la page et le pad reviennent bien |
| 7, F58 et P-25 | « Les textes hindis que le test nomme disent un mot hindi courant. » | tenté : « le volume » (après « Annulé : ») se dit « आवाज़ का स्तर », le niveau de la voix ou du son ; ni l'anglais refusé par F58, ni « आवाज़ » seul, que P-25 avait écarté (a8c00fa9b8) car il veut dire « le son » |
| 8, V2-319 | « En texte 200 %, petit téléphone compris, avec « Mon premier morceau », on voit une tuile de style et on la touche sans tomber sur un autre bouton ; la phrase du Guide reste lisible en entier. » | tenté : en grandes lettres (plus de 110 %), la phrase défile en tête de la page, sur toute la largeur ; une famille ouverte d'un toucher montre sa première tuile entière ; en taille habituelle, rien ne change |
| 9, défaut de cette passe | « En texte 200 %, après avoir ouvert une famille, un coup de doigt laisse la page où il l'a menée : elle ne revient pas seule. » | tenté : le doigt qui fait défiler, ou qui ouvre une carte, annule l'arrivée de la première tuile |

Point 5, cause : le placement protégeait le milieu d'un voisin et comptait la surface commune par rapport à l'étiquette, jamais la part du voisin couverte ; « Mes projets » mordait sur REC de 15 %. C'est un surcoût, pas un interdit : un écran trop plein garde toutes ses étiquettes, et peut encore dépasser.

corrige: REP-PAQUET-57-1 | gravité: mineur
corrige: REP-PAQUET-57-2 | gravité: mineur
corrige: REP-PAQUET-57-3 | gravité: mineur
corrige: REP-PAQUET-57-4 | gravité: mineur
corrige: REP-PAQUET-57-5 | gravité: mineur
corrige: REP-PAQUET-57-6 | gravité: mineur
corrige: REP-PAQUET-57-7 | gravité: mineur
corrige: REP-PAQUET-57-8 | gravité: mineur
corrige: REP-PAQUET-57-9 | gravité: mineur

## Chemins
chemin: Fiche d'un morceau, supprimer | test: PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong
chemin: Pad Live, « Plus », « Briques », prise dans une brique, compteur | test: Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard
chemin: Live, carte « Pads live », « Pads : 4 6 8 12 16 », taille grisée | test: CountWordsTest#aCountedWordGoesThroughThePluralRule
chemin: Structure, « ? », étiquettes | test: P20HelpLabelsTest#structure
chemin: Pad Live, un pad, « Changer le son », « Bibliothèque de sons », Retour | test: RepT17RetourRougesTest#t17_20_backFromTheLibraryGivesChangeTheSoundBack
chemin: Accueil, « Mon premier morceau », texte 200 %, famille « Techno », tuile « Techno », « Choisir ce style » | test: RepPaquet57WizardBigTextTest#hindiSmallPhoneAt200
chemin: Accueil, « Mon premier morceau », texte 200 %, famille « Techno », coup de doigt vers le haut aussitôt | test: RepPaquet57WizardFingerTest#aFlickRightAfterTheOpeningKeepsThePageWhereItWent

## Rouge puis vert
Les tests rouges existaient déjà : pas de commit « rouge: ». Preuves des points 3, 4 et 5 dans `docs/audits/ultra/rouges-constates/`, rejouées avant chaque correction ; 1 et 2 (tests seuls) vus rouges sur la base, sans pièce jointe.
- `f075046a1a` tests: the live pad's new name and the counter's beat, as REP-GEL writes them (S-55-3, S-n7-5)
- `d169d25a1b` vert: every count has its forms in Polish and Arabic, the sounds and pads missing too (P-44, CountWordsTest#everyCountHasItsFormsInEveryLanguage)
- `6615af319b` vert: the smallest number of pads goes through the plural rule, right in the 14 languages (P-20, CountWordsTest#aCountedWordGoesThroughThePluralRule)
- `76c7537478` vert: a « ? » label covers no more than a corner of a neighbour, REC beside « Mes projets » too (P-20, P-17, P20HelpLabelsTest#structure)
- `6cdf3ba97a` docs: red seen for the three greens of REP-PAQUET-57

## Contrôles
- Base rejouée : les cinq rouges de la fiche, rien d'autre dans leurs classes.
- Classes P17*, P20*, P44*, RepGel*, CountWordsTest, PieceSheetTest, Coquille2SeatTest, tests d'étiquettes, SpacesTest, ScreenScanTest, RepT17RetourRougesTest : 59 classes, 630 tests, 1 rouge, hérité (réparé en deuxième passe).
- `:project-model:test` en entier : 2775 tests, 1 rouge, hérité (réparé en deuxième passe) ; I18nCatalogTest vert.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges, liste connue)
- Captures regardées en entier, avant et après, non commitées : Structure à 100 % et à 130 %, Live, toutes avec « ? ». À 100 %, « Mes projets » et « Boucler la partie » sont revenues à côté de leur bouton et REC est dégagé. À 130 % et dans le Live, rien n'a changé.

## Deuxième passe (points 6 et 7)
- `61b5741a8a` vert: le texte hindi (parent `037f5a0216`) ; `1dd63d1bef` tests: le nom du pad (parent `61b5741a8a`). Les deux rouges sont rejoués sur leur parent, preuves dans `rouges-constates/`.
- Point 6, le test garde ses dents : l'appli modifiée exprès pour rendre le pad A2, A10 ou B1 au lieu de A1 le fait échouer les trois fois (modifications retirées, rien de commité).
- `:project-model:test` en entier : 2775 tests, 0 rouge. RepT17RetourRougesTest en entier : 27 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests, sur `1dd63d1bef`. Self-test non rejoué : aucun fichier de `scripts/` n'a changé depuis le premier.

## Troisième passe (point 8)
- D'abord fusionnée : `0436d51fa0` (eq/paquet-57). Elle apporte 294 fichiers (code, textes, tests), pas seulement des notes ; rien n'y est de ce lot.
- `13602b4218` rouge: le test neuf ; `8babbcf15a` vert: la réparation. Les deux tests L31 n'ont pas été touchés.
- Mesuré avant de réparer, écran entier : aucun bouton ne couvre la tuile. L'en-tête fixe prend la place (jusqu'à 458 px sur 1278 en français, la ligne du mode jusqu'à 614) : le milieu de « Techno » tombe à 1304, sous l'écran ; en hindi, petit téléphone, on voit 16 px des 253 de la tuile. Le toucher tombe hors de la fenêtre, l'assistant se ferme et le morceau vide apparaît : c'est le « rien à toucher » des deux tests.
- Un vrai doigt pouvait faire défiler la page ; le défaut est qu'en ouvrant une famille, rien ne montrait ses styles.
- Captures après, regardées en entier, non commitées : phrase entière dès l'ouverture, tuile entière une fois la famille ouverte, « Choisir ce style » entier, aux deux formats.
- Une première relecture neuve (tête `dd536f58ec`) a trouvé un grave, né de cette réparation : après l'ouverture d'une famille, un coup de doigt était pris pour le dépliage, et la page revenait seule en arrière une seconde plus tard. `0a383bb224` rouge: le test du geste (-935 px, puis retour à 88) ; `6f421528a6` vert: la réparation. La relecture du dossier est refaite par un relecteur neuf sur ce code.
- Les deux L31, P26WizardGuideTest, les deux tests neufs et les autres classes de l'assistant : 36 classes, 165 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests. Self-test entier non rejoué : de `scripts/`, seules ont changé deux lignes de durée et une ligne de `shards.py` (`shards.py selftest` et `policy` rejoués, verts).
- Hors de la liste de la fiche : `scripts/ci/shards.py`, une ligne dans `KNOWN_SKIPS`. Le test neuf est un siège du banc et `shards.py selftest` le réclamait ; ajouté par la procuration de Benjamin du 2026-12-15 (`CLAUDE.md`). Ajouté dans un commit à part : le test était déjà poussé, et l'amend est interdit.

## Ce qui n'est pas vert, et que ce lot n'a pas touché
- Aucun test rouge connu dans ce que le lot a joué ; les deux rouges hérités de la première passe sont les points 6 et 7.
- Vu sur les captures, déjà là avant : à 130 %, « Volumes », « Tes pistes » et « Projets, aide » sont loin de leur bouton, reliées par un trait.
- Point 8 : en français à 200 %, à l'ouverture, « Calme » est entière mais « Techno » ne montre que son haut : la phrase et les explications tiennent la place ; il faut faire défiler pour les autres familles. Non mesuré : les douze autres langues à 200 %.

## En pause (2027-01-02, demandée par Benjamin) : inachevé
- Fait et poussé : tout le code et les tests de la troisième passe (dernier vert `6f421528a6`), 36 classes et garde transverse vertes, zone et corrections contrôlées sur `291436bd15`.
- Manque : la relecture neuve du code corrigé, arrêtée en route sans rien rendre ; le pré-vol. `rep-paquet-57-relecture.md` est encore celle de la deuxième passe. La première relecture de cette passe (tête `dd536f58ec`, 1 grave, réparé depuis) n'est pas commitée.
- Prochaine étape exacte, au mot « reprise » du chef : retirer cette section et commiter ; lancer un relecteur neuf sur cette tête (diff depuis `09c8e36925`), qui rejoue les deux paires `13602b4218` → `8babbcf15a` et `0a383bb224` → `6f421528a6` ; écrire sa relecture (« relu : <sha> », les cinq lignes « rouge constaté » d'avant gardées plus ces deux-là, verdict en dernière ligne), seule dans son commit ; `scripts/bench/pre-vol.sh rep paquet-57` ; puis le seul message au chef.
