# P-23 : rapport (Remix : écran et atelier, 19 petits défauts)
Branche `eq/p-23`, base `7532a51fc00bac5adec343ef11dfbbf95f9881fd`, sans fusion. Dernier code : `9f427dff67d5b091ce46fafd878c19b2b08fcfdf`.
État : 19 défauts ; 13 tentés ; 6 « déjà fait » (le test écrit pour la phrase est vert d'emblée) ; aucun non pris.

tests: P23ImportSheetTest, P23RemixPageTest, P23SongLoadTest, P23WorkshopTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopPieceSheet.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixLoad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixStart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseSong.kt, app/src/test/java/com/pocketstudio/app/remix/C18t11SheetTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN4ImportTempoTest.kt, app/src/test/java/com/pocketstudio/app/remix/P23ImportSheetTest.kt, app/src/test/java/com/pocketstudio/app/remix/P23RemixPageTest.kt, app/src/test/java/com/pocketstudio/app/remix/P23SongLoadTest.kt, app/src/test/java/com/pocketstudio/app/remix/P23WorkshopTest.kt, docs/decisions/p-23.md, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/resources/i18n/, project-model/src/test/kotlin/com/pocketstudio/model/P23PieceNamesTest.kt, docs/audits/ultra/p-23-rapport.md, docs/audits/ultra/p-23-relecture.md, docs/audits/ultra/rouges-constates/
Test du modèle, à part : `P23PieceNamesTest` (les noms des bouts, et ceux de Benjamin jamais traduits).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-remix-187 | « En 3/4, quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures et la chanson les remplit. » | tenté (`9d61279e0b`) |
| C18-remix-120 | « Je supprime la chanson ouverte dans l'atelier : la suivante s'ouvre et je vois ses bouts, même s'il y a beaucoup de chansons. » | tenté (`cf76536141`) |
| V2-162 | « Dans « Mes bouts », je retrouve un bout par son nom. » | tenté (`1f14afdea2`) |
| V2-233 | « En arabe, le nom de mes bouts est en arabe, « Voix » compris. » | tenté (`de767049d0`) |
| V2-236 | « J'écoute un bout : seule sa carte s'allume. » | tenté (`6690448dbc`) |
| V2-218 | « Je regarde les quatre pistes de la chanson dans Mix : chaque curseur écrit sa valeur. » | tenté (`14b63f974a`) |
| V2-235 | « En arabe, « 1 % » reste entier et la barre part de la droite. » | tenté (`97d5383582`) |
| V2-243 | « Je touche les mots « Caler au tempo » : le réglage change. » | tenté (`6d3d163d09`) |
| V2-267 | « Pendant la séparation, « Annuler » ne bouge pas et arrête au premier toucher. » | tenté (`c5841f25c6`) |
| V2-312 | « Dans une autre langue, le bouton « → Live » porte le même mot que l'aide. » | tenté (`47b506db8d`) |
| V2-415 | « Je mets une chanson « Dans un nouveau morceau » : l'écran dit que ses pistes sont coupées et comment les entendre. » | déjà fait : `P23RemixPageTest#theNewProjectSaysItsSongIsSilentAndHowToHearIt` vert sur la base |
| V2-416 | « « Faire un morceau… » : l'écran dit que « Reste » est coupé, comme à l'écoute. » | déjà fait : `P23RemixPageTest#theProjectBuiltSaysWhichPartWasOffWhileListening` vert sur la base |
| C18-remix-191 | « Tempo de la chanson inconnu : je choisis le départ ou on me dit que c'est impossible ; aucune mesure fausse n'est montrée. » | tenté (`6ba30ea88e`) |
| V1-225 | « Je touche « Mettre dans mon projet » : un message dit combien de pistes vides sont retirées. » | tenté (`537d44c00f`) |
| V2-244 | « Je lis « Annuler » en entier à côté de « Mettre dans mon projet ». » | déjà fait : `P23ImportSheetTest#cancelIsWholeOnASmallScreen` vert sur la base |
| V2-217 | « Je touche « Retirer du morceau » : un message dit que la chanson est retirée, reste dans Remix, et qu'« Annuler » la remet. » | tenté (`aaf0b02c56`) |
| C18-remix-54 | « Le message de calage s'en va dès qu'il n'y a plus rien à caler. » | déjà fait : `P23SongLoadTest#theFittingMessageGoesAtOnceWhenTheTempoIsTooFar` vert sur la base |
| C18-remix-143 | « La chanson que je choisis se charge, même si celle d'avant était abîmée. » | déjà fait : `P23SongLoadTest#theSongChosenLoadsThoughTheOneBeforeIsDamaged` vert sur la base |
| C18-parcours-04 | « J'ai retiré une chanson de mon morceau : je peux la jeter, ou l'appli me dit quelle copie la garde encore. » | déjà fait : `P23RemixPageTest#theWindowNamesTheCopyThatKeepsTheSong` vert sur la base |

corrige: C18-remix-187 | gravité: mineur
corrige: C18-remix-120 | gravité: mineur
corrige: V2-162 | gravité: mineur
corrige: V2-233 | gravité: mineur
corrige: V2-236 | gravité: mineur
corrige: V2-218 | gravité: mineur
corrige: V2-235 | gravité: mineur
corrige: V2-243 | gravité: mineur
corrige: V2-267 | gravité: mineur
corrige: V2-312 | gravité: mineur
corrige: C18-remix-191 | gravité: mineur
corrige: V1-225 | gravité: mineur
corrige: V2-217 | gravité: mineur

## Chemins
chemin: Remix, « Mettre dans mon projet » en 3/4 | test: P23SongLoadTest#eightBarsInThreeFourAreEightBarsOfMine
chemin: volet de mise dans le projet | test: P23ImportSheetTest#theSheetAsksForTheBarsItShows
chemin: atelier, chanson supprimée | test: P23WorkshopTest#theSongThatOpensAfterADeletionIsInSight
chemin: « Mes bouts », loupe | test: P23WorkshopTest#aPieceIsFoundByItsNameInTheHalfSheet
chemin: atelier, cartes des bouts | test: P23WorkshopTest#theNameThatTheAppGaveIsSaidInArabic
chemin: atelier, fiche du bout et recherche | test: P23WorkshopTest#theSheetAndTheSearchSayTheArabicName
chemin: atelier, écoute d'un bout | test: P23WorkshopTest#onlyTheCardHeardLightsUp
chemin: Mix, pistes de la chanson | test: P23RemixPageTest#eachOfTheFourSlidersWritesItsValue
chemin: Studio, ligne de la séparation | test: P23RemixPageTest#onePercentStaysWholeOnTheLineOfTheStudio
chemin: Remix, séparation | test: P23RemixPageTest#onePercentStaysWholeOnTheRemixPage
chemin: Remix, barre de la séparation en arabe | test: P23RemixPageTest#theBarStartsFromTheRightInArabic
chemin: Remix, « Caler au tempo » | test: P23RemixPageTest#theWordsOfTheSwitchChangeIt
chemin: Remix, « Annuler » pendant la séparation | test: P23RemixPageTest#cancelDoesNotMoveWhileTheSongIsSeparated
chemin: Remix, bouton « → Live » | test: P23RemixPageTest#theLiveButtonSaysTheWordOfTheHelp
chemin: « Dans un nouveau morceau » | test: P23RemixPageTest#theNewProjectSaysItsSongIsSilentAndHowToHearIt
chemin: « Faire un morceau… » | test: P23RemixPageTest#theProjectBuiltSaysWhichPartWasOffWhileListening
chemin: Remix, départ de la chanson | test: P23RemixPageTest#aBarThatIsNotHeardIsNotShown
chemin: Remix, départ demandé sans tempo | test: P23SongLoadTest#theStartOfASongWithNoTempoIsRefusedWithWords
chemin: volet de mise dans le projet, pistes vides | test: P23ImportSheetTest#theEmptyTracksThatGoAreCounted
chemin: volet de mise dans le projet, petit écran | test: P23ImportSheetTest#cancelIsWholeOnASmallScreen
chemin: Remix, « Retirer du morceau » | test: P23SongLoadTest#theSongTakenOutSaysWhereItStaysAndHowItComesBack
chemin: Remix, message de calage | test: P23SongLoadTest#theFittingMessageGoesAtOnceWhenTheTempoIsTooFar
chemin: Remix, chanson abîmée puis bonne | test: P23SongLoadTest#theSongChosenLoadsThoughTheOneBeforeIsDamaged
chemin: Remix, supprimer une chanson | test: P23RemixPageTest#theWindowNamesTheCopyThatKeepsTheSong

## Ce que le lot change, en clair
- Une chanson prise « 8 mesures » dans un morceau en 3/4 remplit 8 mesures de ce morceau : la conversion se fait à un seul endroit.
- « Mes bouts » a une loupe dans son en-tête : la recherche ne prend de la place que demandée.
- Les noms que l'appli donne aux bouts suivent la langue ; un nom tapé par Benjamin n'est jamais traduit ni réécrit.
- « Retirer du morceau » est une étape à part pour « Annuler ». Avant, une chanson mise puis retirée aussitôt ne revenait pas. `P23SongLoadTest#theSongTakenOutSaysWhereItStaysAndHowItComesBack` le joue.

## Anciens tests changés
- `C18t11SheetTest` : le volet demande désormais les mesures qu'il montre, l'import seul les convertit. Phrase qui remplace : « En 3/4, quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures et la chanson les remplit. » (C18-remix-187).
- `C18tN4ImportTempoTest` : la ligne des pistes vides s'ajoute aux lignes sur la chanson ; le test ne regarde que celles-ci. Phrase qui ajoute la ligne : « Je touche « Mettre dans mon projet » : un message dit combien de pistes vides sont retirées. » (V1-225).

## Vérifications de fin
- Grand passage sur `43b7d1f763` (`*P23*`, RepGel, P58, P44, P47, P55, P57, P14 et les anciens tests des fichiers touchés, 287 classes) : 1 754 tests, 10 rouges, tous déjà rouges sur la base (liste plus bas).
- Après ce passage, une seule retouche de code, `9f427dff67` : des noms de variables dans `DefaultNames.kt` et des guillemets italiens, demandés par `I18nCatalogTest`. Rejoués dessus : `*P23*`, `*P58*`, `*Workshop*` (1 rouge, `P49CutAskTest`, déjà rouge sur la base). Les autres anciens tests n'ont pas été rejoués après cette retouche.
- `:project-model:test` en entier sur `9f427dff67` : 2 748 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, déjà rouge sur la base.
- `scripts/bench/garde-transverse.sh` sur `9f427dff67` : partie appli verte (48 classes, 757 tests) ; partie langues rouge par le seul `I18nCatalogTest#noTranslationIsLeftUnused`.
- `scripts/bench/selftest.sh` sur `9f427dff67` : vert, 401 verts, 0 rouge, 168 sautés (liste connue du banc).
- Captures regardées en entier : « Mes bouts » en arabe, volet de mise dans le projet.
- Pas fait : siège de testeur IA, balayage du tuto, téléphone réel, essai sur un vrai moteur audio.

## Ce qui n'est pas vert
Rien de rouge ne vient de ce lot. Déjà rouges sur la base, prouvés en rejouant `7532a51fc0` nu (40 tests, les mêmes 10 rouges) :
1. Nommés par la fiche : `ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst`, `CountWordsTest#aCountedWordGoesThroughThePluralRule`, `P49CutAskTest` (deux tests).
2. Pas nommés par la fiche : `Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard`, `CutShelfWiredTest#openingKeepsNothingUntilSent`, `PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong`, `RetouchAsksTest#aPieceThatServesElsewhereSaysSoAndUpdatesItsPadsOnAsk`, `HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly`, `CountWordsTest#everyCountHasItsFormsInEveryLanguage` (le texte « Il manque %d pads dans ta prise… », d'un autre lot).
3. `I18nCatalogTest#noTranslationIsLeftUnused` : trois vieux textes (`en/board.json`, `en/c18t_03.json`, `en/c18t_55.json`), nommé par la fiche.

## Points laissés
Aucun défaut de la fiche n'est laissé. Limite connue : un bout joué d'un endroit qui ne nomme pas de bout allume encore les deux cartes, si deux bouts couvrent les mêmes mesures (V2-236).
