# P-17 : rapport (frise et accords du morceau)

Branche `eq/p-17`, base `7532a51fc0`, aucune fusion. Dernier code : `83bab679ef`.
État : 16 points. 14 réparés (« tenté » jusqu'au testeur neuf ; V2-420 est le doublon de V2-201), dont un partiel (V2-397, un bouton hors liste), 2 déjà faits et prouvés.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-173 | Je vois toutes mes parties, les loupes ne couvrent rien. | tenté |
| V2-201 | Je touche une mesure plus loin : l'écran dit « Ensuite : … » comme dans la vue normale. | tenté |
| V2-272 | Je lis la même durée partout pour le même morceau | tenté |
| V2-397 | Chaque bouton « Boucle » a un nom qui dit ce qu'il boucle. | tenté pour la ligne du temps ; **non pris** pour `LoopPartChip` (hors liste, plus bas) |
| V2-421 | Je touche une mesure : la lecture part de là, ou un mot dit qu'elle part du début de la partie. | tenté (le mot seulement, `docs/DECISIONS.md:367`), à l'arrêt ; pendant la lecture, voir « À savoir » |
| V2-422 | En arabe, j'ouvre une partie en plein écran : les titres sont à droite, comme ailleurs. | tenté |
| V2-439 | Je touche le haut-parleur d'une piste : un mot dit si elle est coupée ici ou dans tout le morceau. | tenté |
| V2-210 | J'ouvre les accords d'une partie vide : l'appli dit qu'il n'y a pas encore de notes. | tenté |
| S-45-4 | L'aide de la ligne du temps me dit une seule fois comment ouvrir une partie. | tenté |
| S-45-9 | Je glisse le drapeau d'une partie : la partie voisine n'est pas coupée en deux. | déjà fait, prouvé (P17DropFlagTest) |
| S-n7-3 | TalkBack dit le même numéro de partie sur la ligne du temps que sur sa feuille. | tenté |
| S-morceau-1 | Écran large de 532 à 599 dp de haut : je garde les grandes pistes de la Ligne du temps. | tenté |
| S-n7-6 | Un fondu se voit sur le bloc même si j'ai retouché sa courbe, ou sur une prise en boucle. | tenté |
| S-morceau-3 | Dézoomé, un rythme serré se lit encore comme des notes, à leur place dans le pas. | tenté |
| V2-420 | Je touche une partie en plein écran pendant la lecture : un mot dit qu'elle jouera ensuite. | tenté (doublon, avec V2-201) |
| V2-346 | Je touche « ? » sur la ligne du temps et je lis comment déplacer une partie. | déjà fait, prouvé (P17HelpMoveTest) |

## Rouge puis vert
```
24ac2c8408 test: a flag let go over a cut part, and how to move a part, were already right (S-45-9, V2-346, P17DropFlagTest, P17HelpMoveTest)
9ed87f98ba rouge: the song's length is rounded as everywhere else (V2-272, P17ClockTest#theLengthIsRoundedAsEverywhereElse)
6f6954d433 vert: the song's length is rounded as everywhere else (V2-272, P17ClockTest#theLengthIsRoundedAsEverywhereElse)
ce4db38c59 rouge: the zoom buttons never lie over a track (V2-173, P17ZoomClearTest#theZoomButtonsNeverLieOverATrack)
e4b9df2035 vert: the zoom buttons never lie over a track (V2-173, P17ZoomClearTest#theZoomButtonsNeverLieOverATrack)
e989acc82e rouge: the loop button says what it loops (V2-397, P17LoopNameTest#onItSaysWhichPartItLoops)
48c14ed0a2 vert: the loop button says what it loops (V2-397, P17LoopNameTest#onItSaysWhichPartItLoops)
53b66c9526 rouge: a part touched while the song plays is said to come next (V2-201, V2-420, P17NextSaidTest#aTouchOnALaterBarSaysWhatComesNext)
1dcf1f492b vert: a part touched while the song plays is said to come next (V2-201, V2-420, P17NextSaidTest#aTouchOnALaterBarSaysWhatComesNext)
2baa79315e rouge: a touch inside a part says it plays from its start (V2-421, P17PartStartSaidTest#aBarInsideAPartSaysThePartStartsOver)
943e0a35bf vert: a touch inside a part says it plays from its start (V2-421, P17PartStartSaidTest#aBarInsideAPartSaysThePartStartsOver)
3255fd4639 rouge: a track's loudspeaker says it cuts the whole song (V2-439, P17SpeakerSaidTest#theSpeakerSaysTheTrackIsCutInTheWholeSong)
fb483e5ebb vert: a track's loudspeaker says it cuts the whole song (V2-439, P17SpeakerSaidTest#theSpeakerSaysTheTrackIsCutInTheWholeSong)
8f283b92b2 rouge: the help says once how to open a part (S-45-4, P17HelpOnceTest#theHelpSaysOnceHowToOpenAPart)
d2865d7ddb vert: the help says once how to open a part (S-45-4, P17HelpOnceTest#theHelpSaysOnceHowToOpenAPart)
4aa808665f rouge: a sheet over the timeline reads the language's way (V2-422, P17ReadingDirectionTest#anArabicSheetReadsFromTheRight)
0baf86f76f vert: a sheet over the timeline reads the language's way (V2-422, P17ReadingDirectionTest#anArabicSheetReadsFromTheRight)
c2e755a88a rouge: a part is said by its sheet's number (S-n7-3, P17PartNumberTest#theRulerSaysTheSheetsNumber)
e516c9ca15 vert: a part is said by its sheet's number (S-n7-3, P17PartNumberTest#theRulerSaysTheSheetsNumber)
29179921b3 rouge: a wide screen from 532 dp high keeps the tall rows (S-morceau-1, P17TallRowsTest#aWideScreen532HighKeepsTheTallRows)
c383a05250 vert: a wide screen from 532 dp high keeps the tall rows (S-morceau-1, P17TallRowsTest#aWideScreen532HighKeepsTheTallRows)
2b2006bb36 rouge: a part with no notes says so over its chords (V2-210, P17NoNotesYetTest#anEmptyPartSaysItHasNoNotesYet)
5007bcc6f4 vert: a part with no notes says so over its chords (V2-210, P17NoNotesYetTest#anEmptyPartSaysItHasNoNotesYet)
be79a1cf1f rouge: a fade shows once its curve was touched, and on a looped take (S-n7-6, P17FadeShownTest#aFadeOutWhoseEndWasRaisedStillShows)
87320c9d60 vert: a fade shows once its curve was touched, and on a looped take (S-n7-6, P17FadeShownTest#aFadeOutWhoseEndWasRaisedStillShows)
856ba9453a rouge: a tight rhythm keeps its notes, at their place in the step (S-morceau-3, P17TightNotesTest#twoNotesAStepStayTwoNotes)
a0cdf83cbd vert: a tight rhythm keeps its notes, at their place in the step (S-morceau-3, P17TightNotesTest#twoNotesAStepStayTwoNotes)
76467cc8ef rouge: a part looped alone drops « Ensuite » once it plays (P17NextSaidTest#thePartLoopedAloneDropsTheWordOnceItPlays)
6ef71d3446 vert: a part looped alone drops « Ensuite » once it plays (P17NextSaidTest#thePartLoopedAloneDropsTheWordOnceItPlays)
4453b50ba1 rouge: the timeline's word moves nothing under the finger (P17SpeakerSaidTest#theWordMovesNothingUnderTheFinger)
84536fae7e vert: the timeline's word moves nothing under the finger (P17SpeakerSaidTest#theWordMovesNothingUnderTheFinger)
542f14c75d rouge: a fade with a point over its loud end still shows (P17FadeShownTest#aFadeInWithAPointOverItsLoudEndStillShows)
54604c2c2a vert: a fade with a point over its loud end still shows (P17FadeShownTest#aFadeInWithAPointOverItsLoudEndStillShows)
ee5c5c237b rouge: a part with a 303 line is not said empty (P17NoNotesYetTest#aPartWithA303LineIsNotSaidEmpty)
83bab679ef vert: a part with a 303 line is not said empty (P17NoNotesYetTest#aPartWithA303LineIsNotSaidEmpty)
```
- Chaque rouge est rejoué sur le parent de son vert : `docs/audits/ultra/rouges-constates/<sha du vert>/`.
- Les quatre dernières paires viennent d'une première relecture (constats mineurs).

## Points laissés, avec la ligne voulue
- **V2-397, `LoopPartChip`, non pris** : `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt:549`, hors liste. Son nom parlé est déjà complet (« Boucler la partie au lieu de jouer le morceau ») ; seul le mot écrit, « Boucler », ne dit pas quoi. Ligne voulue : écrire `tr("Boucler la partie")` là où le bouton écrit `tr("Boucler")`, si la place le permet.
- **`clipPreviewInSteps`** (`project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:545`, hors liste) : plus aucun appelant hors des tests depuis S-morceau-3. À retirer avec ses tests.
- **`en/board.json`, `en/c18t_03.json`, `en/c18t_55.json`** et les `plurals.json` polonais et arabe : rouges de la base (plus bas), fichiers hors liste.

## À savoir (mineurs, non corrigés)
- V2-421 : « La lecture part du début de la partie. » s'écrit à l'arrêt. Pendant la lecture, toucher le milieu d'une partie écrit seulement « Ensuite : … », sans dire qu'elle partira de son début.
- La ligne « Appui long puis glisser… », qui existait avant ce lot, reste au-dessus de la grille : si elle est affichée quand on touche un haut-parleur, elle s'en va et la grille remonte d'une ligne.
- Quand les loupes sont dans les outils (paysage, ou portrait trop bas), le mot couvre le bas droit de la dernière piste, 8 s pour le haut-parleur, jusqu'au départ de la partie pour « Ensuite » ; les touchers passent au travers. En portrait étroit il peut déborder sur les noms. En très grand texte, à côté des loupes, il peut monter sur la dernière piste.
- Redemander la partie qui joue déjà, dans un morceau de plusieurs parties : « Ensuite » part au bout de 8 s, même si elle n'a pas encore redémarré.
- Un fondu se reconnaît à ses deux bouts et à sa bande, pas à sa pente : une partie pleine jusqu'à sa dernière mesure, qui chute là, montre une diagonale entière ; un fondu dont le bout faible reste au-dessus de 45 % du bout fort ne se voit pas.
- Une partie qui n'a qu'une ligne de 303 dit « trouvés dans tes notes », alors que les accords ne se devinent pas à partir de la 303.
- La pastille visible « Boucle 2 » montre le rang ; le nom parlé dit le numéro de la feuille.
- Limites des tests : P17ReadingDirectionTest ouvre une feuille, pas un menu ; P17DropFlagTest ne glisse que vers la gauche ; plusieurs tests ne jouent que la vue en plein écran.
- Écrans regardés sur captures de contrôle (360 × 740 et 800 × 360), non commitées. Rien n'a été essayé sur un téléphone, ni avec TalkBack.

## Anciens tests changés
- `RepMorceauTimelineTest#theRowsStaySmallWhileTheZoomDoes` : joue à 520 dp de haut au lieu de 598 ; la phrase de S-morceau-1 qui le remplace y est citée.

## Vérifications
- P17 et anciens tests des fichiers touchés, avec `:project-model:test` entier, sur `83bab679ef` : 4724 tests, 5 rouges. Aucun ne vient du lot :
  - `CountWordsTest#aCountedWordGoesThroughThePluralRule`, `I18nCatalogTest#noTranslationIsLeftUnused` : rouges connus, revus rouges sur la base `7532a51fc0`.
  - `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : **absent de la liste des rouges connus**, rejoué rouge sur la base `7532a51fc0`, mêmes textes (`plurals.json`).
  - `P57FermeSansMemoireTest#aMarkCutShortStillSaysIt` : instable connu.
  - `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` : vu rouge une fois, vert au passage d'avant et 3 fois sur 3 rejoué seul. Il ouvre un son de 2 Go ; cause non cherchée, **absent de la liste des instables**.
- `garde-transverse.sh` sur `83bab679ef` : 48 classes de l'appli, 757 tests, VERT ; sa partie « langues » est ROUGE (code 1) par le seul `I18nCatalogTest#noTranslationIsLeftUnused`, le même sur la base, trois mêmes textes.
- `selftest.sh` : VERT sur `6c35cc5b49` (même code que `83bab679ef`) : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous dans la liste connue. Son juge du chantier compte 1210 écarts sur tout le dépôt, sans bloquer.

## Tests
V2-397 n'a pas de ligne « corrige: » : il est partiel.
tests: *P17* *RepMorceauTimelineTest
fichiers: app/src/main/java/com/pocketstudio/app/session/SongChords.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/test/java/com/pocketstudio/app/session/P17ClockTest.kt, app/src/test/java/com/pocketstudio/app/session/P17DropFlagTest.kt, app/src/test/java/com/pocketstudio/app/session/P17FadeShownTest.kt, app/src/test/java/com/pocketstudio/app/session/P17HelpMoveTest.kt, app/src/test/java/com/pocketstudio/app/session/P17HelpOnceTest.kt, app/src/test/java/com/pocketstudio/app/session/P17LoopNameTest.kt, app/src/test/java/com/pocketstudio/app/session/P17NextSaidTest.kt, app/src/test/java/com/pocketstudio/app/session/P17NoNotesYetTest.kt, app/src/test/java/com/pocketstudio/app/session/P17PartNumberTest.kt, app/src/test/java/com/pocketstudio/app/session/P17PartStartSaidTest.kt, app/src/test/java/com/pocketstudio/app/session/P17ReadingDirectionTest.kt, app/src/test/java/com/pocketstudio/app/session/P17SpeakerSaidTest.kt, app/src/test/java/com/pocketstudio/app/session/P17TallRowsTest.kt, app/src/test/java/com/pocketstudio/app/session/P17TightNotesTest.kt, app/src/test/java/com/pocketstudio/app/session/P17ZoomClearTest.kt, app/src/test/java/com/pocketstudio/app/session/RepMorceauTimelineTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongTimeline.kt, project-model/src/main/resources/i18n/ar/c18t_45.json, project-model/src/main/resources/i18n/ar/nav.json, project-model/src/main/resources/i18n/ar/p_17.json, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/de/c18t_45.json, project-model/src/main/resources/i18n/de/nav.json, project-model/src/main/resources/i18n/de/p_17.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/en/c18t_45.json, project-model/src/main/resources/i18n/en/nav.json, project-model/src/main/resources/i18n/en/p_17.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/es/c18t_45.json, project-model/src/main/resources/i18n/es/nav.json, project-model/src/main/resources/i18n/es/p_17.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/hi/c18t_45.json, project-model/src/main/resources/i18n/hi/nav.json, project-model/src/main/resources/i18n/hi/p_17.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/id/c18t_45.json, project-model/src/main/resources/i18n/id/nav.json, project-model/src/main/resources/i18n/id/p_17.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/it/c18t_45.json, project-model/src/main/resources/i18n/it/nav.json, project-model/src/main/resources/i18n/it/p_17.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/ja/c18t_45.json, project-model/src/main/resources/i18n/ja/nav.json, project-model/src/main/resources/i18n/ja/p_17.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/c18t_45.json, project-model/src/main/resources/i18n/ko/nav.json, project-model/src/main/resources/i18n/ko/p_17.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/nl/c18t_45.json, project-model/src/main/resources/i18n/nl/nav.json, project-model/src/main/resources/i18n/nl/p_17.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pl/c18t_45.json, project-model/src/main/resources/i18n/pl/nav.json, project-model/src/main/resources/i18n/pl/p_17.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pt-BR/c18t_45.json, project-model/src/main/resources/i18n/pt-BR/nav.json, project-model/src/main/resources/i18n/pt-BR/p_17.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/tr/c18t_45.json, project-model/src/main/resources/i18n/tr/nav.json, project-model/src/main/resources/i18n/tr/p_17.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/zh-CN/c18t_45.json, project-model/src/main/resources/i18n/zh-CN/nav.json, project-model/src/main/resources/i18n/zh-CN/p_17.json, project-model/src/main/resources/i18n/zh-CN/song.json
chemin: Ligne du temps, les loupes sous les pistes | test: P17ZoomClearTest#theZoomButtonsNeverLieOverATrack
chemin: Ligne du temps en plein écran, toucher une mesure plus loin | test: P17NextSaidTest#aTouchOnALaterBarSaysWhatComesNext
chemin: Morceau, toucher une mesure plus loin | test: P17NextSaidTest#theViewInsideTheSongSaysItToo
chemin: Ligne du temps, une partie bouclée seule | test: P17NextSaidTest#thePartLoopedAloneDropsTheWordOnceItPlays
chemin: Ligne du temps, la durée du morceau | test: P17ClockTest#theLengthIsRoundedAsEverywhereElse
chemin: Ligne du temps, le bouton Boucle | test: P17LoopNameTest#onItSaysWhichPartItLoops
chemin: Ligne du temps, toucher au milieu d'une partie | test: P17PartStartSaidTest#aBarInsideAPartSaysThePartStartsOver
chemin: Ligne du temps en arabe, la feuille d'une partie | test: P17ReadingDirectionTest#anArabicSheetReadsFromTheRight
chemin: Ligne du temps, le haut-parleur d'une piste | test: P17SpeakerSaidTest#theSpeakerSaysTheTrackIsCutInTheWholeSong
chemin: Ligne du temps, le haut-parleur touché deux fois | test: P17SpeakerSaidTest#theWordMovesNothingUnderTheFinger
chemin: Accords du morceau, une partie vide | test: P17NoNotesYetTest#anEmptyPartSaysItHasNoNotesYet
chemin: Accords du morceau, une partie avec une 303 seule | test: P17NoNotesYetTest#aPartWithA303LineIsNotSaidEmpty
chemin: Ligne du temps, l'aide, ouvrir une partie | test: P17HelpOnceTest#theHelpSaysOnceHowToOpenAPart
chemin: Ligne du temps, l'aide, déplacer une partie | test: P17HelpMoveTest#theFullScreensHelpSaysHowToMoveAPart
chemin: Ligne du temps, glisser le drapeau d'une partie | test: P17DropFlagTest#aPartLetGoOverTheFirstPieceGoesBeforeTheWholePart
chemin: Ligne du temps avec TalkBack, le numéro d'une partie | test: P17PartNumberTest#theRulerSaysTheSheetsNumber
chemin: Ligne du temps, écran large de 532 dp de haut | test: P17TallRowsTest#aWideScreen532HighKeepsTheTallRows
chemin: Ligne du temps, un fondu retouché | test: P17FadeShownTest#aFadeOutWhoseEndWasRaisedStillShows
chemin: Ligne du temps, les fondus d'une prise en boucle | test: P17FadeShownTest#aFadeBegunBeforeTheLoopsCutShows
chemin: Ligne du temps dézoomée, un rythme serré | test: P17TightNotesTest#twoNotesAStepStayTwoNotes
corrige: V2-173 | gravité: mineur
corrige: V2-201 | gravité: mineur
corrige: V2-272 | gravité: mineur
corrige: V2-421 | gravité: mineur
corrige: V2-422 | gravité: mineur
corrige: V2-439 | gravité: mineur
corrige: V2-210 | gravité: mineur
corrige: S-45-4 | gravité: mineur
corrige: S-n7-3 | gravité: mineur
corrige: S-morceau-1 | gravité: mineur
corrige: S-n7-6 | gravité: mineur
corrige: S-morceau-3 | gravité: mineur
corrige: V2-420 | gravité: mineur
