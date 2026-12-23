# REP-T17-LIVE : rapport

Branche `eq/rep-t17-live`, partie de `eq/rep-mots` (`3a76d1ff`), intégration du moment fusionnée, code `31903b48`. État : 8 défauts « tenté », 1 « bloqué (hors liste) », aucun « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-06 | Avant de remplacer ma chanson par une prise du Live, l'appli me le dit et me propose de garder les deux. | tenté |
| T17-19 | Dans les réglages d'un effet du Live, le retour ferme les réglages ; je reste dans le Live. | tenté |
| T17-67 | L'écran ouvert par « Briques » porte le nom « Briques » en haut, à côté de la flèche. | tenté |
| T17-69 | Des boucles tournent dans Pad Live, j'ouvre Briques : l'écran ne dit pas « Arrêté ». | tenté |
| T17-68 | Dans les briques, l'onglet des pads ne se confond pas avec l'écran « Pad Live ». | bloqué (hors liste), voir « À savoir » |
| T17-133 | Au Live, « Morceau écrit » ne se coupe pas au milieu d'un mot. | tenté |
| T17-136 | Le message de prise au Live nomme le bouton « M » (muet) en clair. | tenté |
| T17-145 | En arabe, la flèche « autres pistes » du Live ne couvre pas un nom. | tenté |
| T17-146 | En arabe, arrêter la prise ne porte pas le nom de la partie Fin. | tenté |

## Rouge puis vert
- Rouge `c377f2ff` : 23 tests, 19 rouges ; les 4 autres sont des gardes, verts d'emblée exprès.
- Vert `cf509290` ; textes italien, espagnol et japonais remis aux règles du catalogue dans le commit vert suivant.
- La garde transverse a rougi sur « prise terminée » (`ScreenScanTest`, `liveRecDone`, contraste 6 > 2) : la phrase sur sa propre ligne poussait les réglages du bas dans le fondu. Rouge `f959d279`, vert `6087d13c` : la phrase reste à côté des boutons où elle tient entière.
- Première relecture : 1 grave et 2 moyens (la grille bougeait sous le doigt au début de la prise, message coupé, mot « Arrêter » coupé à 200 %). Rouge puis vert `e6b3323e`, « the take's note never moves the grid… ».

## À savoir
- T17-68, non pris : le mot « Pads » de l'onglet est tenu par `T11RLiveModeBarTest:41` et `TabletSideBySideTest:71`, et l'en-tête de la page qu'il ouvre est dans `LivePadsFullScreen.kt`, interdit. Proposition : « Pads du morceau », dans un lot qui a ces trois fichiers.
- T17-67 : sur un téléphone étroit, le nom est au-dessus de ▶, contre la flèche, et la barre grandit d'environ 20 dp : la grille perd cette hauteur.
- T17-146 : le français change aussi. Phrase d'acceptation qui remplace un test ancien : `LiveScreenTest`, « Fin » attendu sur `live_record`, devient « Arrêter ».
- T17-145 : la bande de la flèche vaut pour toutes les langues, seulement quand les colonnes défilent.
- Clé orpheline de ce lot, à purger à l'entrée : « Pads enregistrés, pas M : pour un break, utilise ■. » (`record.json`). Attention, `F62PolishWordsTest.kt:36` lit sa valeur polonaise et interdit un « M » seul, que le nouveau texte porte exprès (T17-136) : ce test est à réécrire en même temps que la purge.
- Clé orpheline héritée : « La basse qui couine de l'acid house, case par case » (`mode.json`).
- « ■ Fin » reste écrit dans `LiveCellMenu.kt:193`, hors liste.
- Le premier texte de T17-136 (« Pads enregistrés, pas le bouton M (muet)… ») a été raccourci : « Enregistré sans le bouton M (muet). Break : ■. »
- Grille : elle ne bouge plus quand la prise démarre sur un morceau vide ; avec un morceau déjà écrit ou à 130 %, elle bouge encore entre « Prêt » et « REC », comme avant ce lot. Au-delà de 130 %, la note prend jusqu'à quatre lignes et la grille peut bouger pendant la prise.
- La fin de prise et la disparition d'« Annuler » peuvent faire bouger la grille (relecture finale, supposé, mineur).
- Captures à refaire (REP-CAPTURES) : toutes celles du Live debout, dont la barre du haut a changé.

## Tests
tests: *RepT17Live*, *LiveGesturesTest, *LiveScreenTest, *LiveWholeWordsTest, *LiveArabicTitlesTest, *LiveTopBarTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/test/java/com/pocketstudio/app/LiveScreenTest.kt, app/src/test/java/com/pocketstudio/app/live/RepT17LiveTest.kt, docs/audits/ultra/rep-t17-live-rapport.md, docs/audits/ultra/rep-t17-live-relecture.md, docs/decisions/rep-t17-live.md, project-model/src/main/resources/i18n/ar/rep_t17_live.json, project-model/src/main/resources/i18n/de/rep_t17_live.json, project-model/src/main/resources/i18n/en/rep_t17_live.json, project-model/src/main/resources/i18n/es/rep_t17_live.json, project-model/src/main/resources/i18n/hi/rep_t17_live.json, project-model/src/main/resources/i18n/id/rep_t17_live.json, project-model/src/main/resources/i18n/it/rep_t17_live.json, project-model/src/main/resources/i18n/ja/rep_t17_live.json, project-model/src/main/resources/i18n/ko/rep_t17_live.json, project-model/src/main/resources/i18n/nl/rep_t17_live.json, project-model/src/main/resources/i18n/pl/rep_t17_live.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_live.json, project-model/src/main/resources/i18n/tr/rep_t17_live.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_live.json
chemin: Live, quitter pendant une prise | test: RepT17LiveTest#leavingATakeThatReplacesTheSongSaysSoAndOffersToKeepBoth
chemin: Live, quitter une prise ajoutée au morceau | test: RepT17LiveTest#leavingATakeAddedToTheSongDoesNotTalkOfReplacing
chemin: Live, quitter une prise armée | test: RepT17LiveTest#leavingAnArmedTakeDoesNotTalkOfReplacing
chemin: Live, réglages d'un effet, retour | test: RepT17LiveTest#backClosesTheEffectsSettingsAndStaysInTheLive
chemin: Live, titre | test: RepT17LiveTest#theBricksPageIsTitled
chemin: Live, titre à 200 % | test: RepT17LiveTest#theBricksPageIsTitledAt200
chemin: Live, titre, taille 130 | test: RepT17LiveTest#theBricksPageIsTitledAtTaille130
chemin: Live, titre, petit téléphone | test: RepT17LiveTest#theBricksPageIsTitledOnASmallPhone
chemin: Live, titre, grand téléphone | test: RepT17LiveTest#theBricksPageIsTitledOnABigPhone
chemin: Live, titre, couché | test: RepT17LiveTest#theBricksPageIsTitledLyingDown
chemin: Live, − + du tempo à côté du titre | test: RepT17LiveTest#theTitleLeavesTheTempoItsButtons
chemin: Live, compteur, boucles des pads seules | test: RepT17LiveTest#loopsPlayingAloneAreNotSaidStopped
chemin: Live, compteur, rien ne joue | test: RepT17LiveTest#nothingPlayingIsStillSaidStopped
chemin: Live, « Morceau écrit » | test: RepT17LiveTest#theWrittenLineIsWhole
chemin: Live, « Morceau écrit » à 200 % | test: RepT17LiveTest#theWrittenLineIsWholeAt200
chemin: Live, « Morceau écrit », taille 130 | test: RepT17LiveTest#theWrittenLineIsWholeAtTaille130
chemin: Live, « Morceau écrit », petit téléphone | test: RepT17LiveTest#theWrittenLineIsWholeOnASmallPhone
chemin: Live, message de prise, bouton muet | test: RepT17LiveTest#theTakesNoteNamesTheMuteButton
chemin: Live, message de prise entier | test: RepT17LiveTest#theTakesNoteIsWhole
chemin: Live, message de prise à 130 % | test: RepT17LiveTest#theTakesNoteIsWholeAt130
chemin: Live, flèche « autres pistes » | test: RepT17LiveTest#theMoreTracksArrowCoversNoName
chemin: Live, flèche, petit téléphone | test: RepT17LiveTest#theMoreTracksArrowCoversNoNameOnASmallPhone
chemin: Live, arrêter la prise | test: RepT17LiveTest#stoppingTheTakeIsNotNamedAsTheEndPart
chemin: Live, grille au début d'une prise | test: RepT17LiveTest#theNoteNeverMovesTheGrid
chemin: Live, grille, morceau écrit | test: RepT17LiveTest#theNoteNeverMovesTheGridOfASong
chemin: Live, arrêter la prise à 200 % | test: RepT17LiveTest#stoppingTheTakeIsWholeAt200
chemin: Live, grille à 130 % | test: RepT17LiveTest#theNoteNeverMovesTheGridAt130
chemin: Live, grille, petit téléphone | test: RepT17LiveTest#theNoteNeverMovesTheGridOnASmallPhone
chemin: Live, grille, couché | test: RepT17LiveTest#theNoteNeverMovesTheGridLyingDown
chemin: Live, « Morceau écrit » sur une rangée | test: RepT17LiveTest#theWrittenLineStaysOneRowWhereItFits

## Résultats
- Classes voisines du Live et tests de la fiche : verts, sur `6087d13c`. Les tests nommés par la fiche ont été rejoués après la fusion, sur `31903b48` : 82 tests, verts, `Coquille2SeatTest` compris.
- `garde-transverse.sh` entière : 14 classes, 551 tests, verts ; son volet « langues » est rouge pour les seules deux clés orphelines.
- `:project-model:test` entier : 1642 tests, 2 rouges. `I18nCatalogTest.noTranslationIsLeftUnused` (la clé orpheline de ce lot et celle de MOTS) et `F58HindiSimpleTest` (hérité). Purge des orphelines essayée puis défaite : `I18nCatalogTest` et `KoreanRegisterTest` passent au vert.
