# P-65 : rapport (tuto : panneau et cours)
Branche `eq/p-65`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `01b59f4c5d3adbf5ea23e977bb271416f80e3698`.
État : 16 points ; 13 tentés, dont 1 partiel (S-56-8) ; 2 déjà faits ; 1 à moitié (S-parties-5 : dubstep déjà fait, pop non pris).

tests: P65ArabicTempoTest, P65ChooserTest, P65CopyNameTest, P65DemoTouchTest, P65EndCountTest, P65GridLineTest, P65KeySheetTest, P65ListenMapTest, P65PlainWordsTest, P65WholeWordsTest
fichiers: app/src/main/java/com/pocketstudio/app/export/Loudness.kt, app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoPanelTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65ArabicTempoTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65ChooserTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65CopyNameTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65DemoTouchTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65EndCountTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65GridLineTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65KeySheetTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65ListenMapTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65PlainWordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P65WholeWordsTest.kt, project-model/src/main/resources/i18n/ar/p_65.json, project-model/src/main/resources/i18n/ar/tuto.json, project-model/src/main/resources/i18n/ar/tuto_techno.json, project-model/src/main/resources/i18n/de/p_65.json, project-model/src/main/resources/i18n/de/tuto.json, project-model/src/main/resources/i18n/de/tuto_techno.json, project-model/src/main/resources/i18n/en/p_65.json, project-model/src/main/resources/i18n/en/tuto.json, project-model/src/main/resources/i18n/en/tuto_techno.json, project-model/src/main/resources/i18n/es/p_65.json, project-model/src/main/resources/i18n/es/tuto.json, project-model/src/main/resources/i18n/es/tuto_techno.json, project-model/src/main/resources/i18n/hi/p_65.json, project-model/src/main/resources/i18n/hi/tuto.json, project-model/src/main/resources/i18n/hi/tuto_techno.json, project-model/src/main/resources/i18n/id/p_65.json, project-model/src/main/resources/i18n/id/tuto.json, project-model/src/main/resources/i18n/id/tuto_techno.json, project-model/src/main/resources/i18n/it/p_65.json, project-model/src/main/resources/i18n/it/tuto.json, project-model/src/main/resources/i18n/it/tuto_techno.json, project-model/src/main/resources/i18n/ja/p_65.json, project-model/src/main/resources/i18n/ja/tuto.json, project-model/src/main/resources/i18n/ja/tuto_techno.json, project-model/src/main/resources/i18n/ko/p_65.json, project-model/src/main/resources/i18n/ko/tuto.json, project-model/src/main/resources/i18n/ko/tuto_techno.json, project-model/src/main/resources/i18n/nl/p_65.json, project-model/src/main/resources/i18n/nl/tuto.json, project-model/src/main/resources/i18n/nl/tuto_techno.json, project-model/src/main/resources/i18n/pl/p_65.json, project-model/src/main/resources/i18n/pl/tuto.json, project-model/src/main/resources/i18n/pl/tuto_techno.json, project-model/src/main/resources/i18n/pt-BR/p_65.json, project-model/src/main/resources/i18n/pt-BR/tuto.json, project-model/src/main/resources/i18n/pt-BR/tuto_techno.json, project-model/src/main/resources/i18n/tr/p_65.json, project-model/src/main/resources/i18n/tr/tuto.json, project-model/src/main/resources/i18n/tr/tuto_techno.json, project-model/src/main/resources/i18n/zh-CN/p_65.json, project-model/src/main/resources/i18n/zh-CN/tuto.json, project-model/src/main/resources/i18n/zh-CN/tuto_techno.json, project-model/src/main/resources/tutos/acid_house.json, project-model/src/main/resources/tutos/acid_techno.json, project-model/src/main/resources/tutos/acidcore.json, project-model/src/main/resources/tutos/detroit.json, project-model/src/main/resources/tutos/gabber.json, project-model/src/main/resources/tutos/hard_techno.json, project-model/src/main/resources/tutos/industrial_techno.json, project-model/src/main/resources/tutos/minimal.json, project-model/src/main/resources/tutos/retro_techno.json, project-model/src/main/resources/tutos/techno.json, project-model/src/main/resources/tutos/trance.json, project-model/src/test/kotlin/com/pocketstudio/model/P65CoursesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60bTextsTest.kt
Tests du modèle, à part : `P65CoursesTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-48-1 | « Je copie une mesure au tuto ou au piano roll : le bouton porte le même nom. » | tenté |
| S-tuto2-2 | « La ligne de la grille dit toujours quoi faire, jamais le seul nom du pad. » | tenté |
| S-tuto2-3 | « Chinois et japonais : un mot du tuto n'est pas coupé en fin de ligne. » | tenté |
| S-tuto5-3 | « J'ouvre la feuille Tonalité du tuto : je vois tout de suite le bouton pour valider. » | tenté |
| S-tuto5-4 | « Petit écran à 130 % avec des cours en route : je vois un style en arrivant, et toucher une famille m'y amène. » | tenté |
| S-parties-2 | « Pendant une étape d'écoute, le bloc de la partie s'allume sur la carte du morceau. » | tenté |
| S-56-8 | « Je lis la liste « 909, 808… » une seule fois dans la consigne, et les mots sur le volume d'export sont clairs (« assez doux », « comme en streaming »). » | partiel : un morceau qui sature et reste doux dit encore « assez doux », hors de la fiche |
| S-tuto2-1 | « Pendant une démo, « Chapitres » se tait, et une case touchée hors du panneau me dit que la démo joue, TalkBack aussi. » | tenté (une touche qui ne change pas le morceau, comme une page ou un défilement, reste sans mot : voir plus bas) |
| S-tuto3-2 | « Tuto techno, Drop 2 : le texte dit ce qui change (sans le Rim), pas « avec toute son énergie ». » | tenté |
| S-n11-5 | « En Pro, l'étape du tempo d'Acid house garde son explication, avec le bon tempo. » | tenté |
| S-parties-3 | « J'écoute le Drop 2 ou la Montée : j'entends les mêmes briques que celles que « À toi » me fera garder. » | tenté |
| N-5-53-1 | « À la fin du tuto, je lis une seule fois combien d'étapes il me reste. » | tenté |
| N-5-partage-2 | « En arabe, « 84 BPM » se lit dans le bon ordre dans le tuto. » | tenté |
| S-parties-1 | « Tuto techno : le Drop 2 et la Fin ont leur étape d'écoute. » | déjà fait, preuve : `P65CoursesTest#technoHasTheDrop2AndTheFinToHear`, vert d'emblée |
| S-parties-5 | « Tutos pop et dubstep : le texte de la Fin nomme tout ce qui reste. » | partiel : dubstep déjà fait, preuve : `P65CoursesTest#dubstepsFinNamesAllThatIsLeft`, vert d'emblée ; pop non pris, `pop.json` hors de la fiche |
| S-parties-4 | « J'écoute l'Intro d'un tuto : j'entends les briques que le texte annonce, pas d'autres. » | déjà fait, preuve : `P65CoursesTest#theIntroPlaysTheBricksItAnnounces`, vert d'emblée |

corrige: S-48-1 | gravité: mineur
corrige: S-tuto2-2 | gravité: mineur
corrige: S-tuto2-3 | gravité: mineur
corrige: S-tuto5-3 | gravité: mineur
corrige: S-tuto5-4 | gravité: mineur
corrige: S-parties-2 | gravité: mineur
corrige: S-56-8 | gravité: mineur
corrige: S-tuto2-1 | gravité: mineur
corrige: S-tuto3-2 | gravité: mineur
corrige: S-n11-5 | gravité: mineur
corrige: S-parties-3 | gravité: mineur
corrige: N-5-53-1 | gravité: mineur
corrige: N-5-partage-2 | gravité: mineur

## Chemins
chemin: Tuto, piano roll, « Copier sur les mesures suivantes » | test: P65CopyNameTest#theRollAndTheGridGiveTheSameName
chemin: Tuto, grille de batterie, ligne du haut | test: P65GridLineTest#theLineNeverSaysOnlyThePad
chemin: Tuto en chinois et en japonais | test: P65WholeWordsTest#noWordIsCutAtTheEndOfALine
chemin: Tuto, feuille Tonalité | test: P65KeySheetTest#theWayBackIsInSightAtOpening
chemin: Tuto, choix du cours | test: P65ChooserTest#aStyleIsInSightOnArrival
chemin: Tuto, carte du morceau | test: P65ListenMapTest#theBlockOfThePartHeardIsLit
chemin: Tuto, « Montre-moi » | test: P65DemoTouchTest#aCellTouchedOutsideSaysTheDemoPlays
chemin: Tuto, dernière carte | test: P65EndCountTest#theStepsLeftAreCountedOnce
chemin: Tuto en arabe | test: P65ArabicTempoTest#theStepsSayEachTempoInOrder
chemin: Tuto, consigne et niveau de l'export | test: P65PlainWordsTest#theMachinesAreExplainedOnceInACourse

## Rouge puis vert
- `47ac37fe74` rouge: the parts heard have the bricks the user keeps, techno's Drop 2 says what changes, Acid house's Pro tempo keeps its explanation (S-parties-3, S-tuto3-2, S-n11-5, P65CoursesTest)
- `5306f4a09d` vert: the parts heard have the bricks the user keeps, techno's Drop 2 says what changes, Acid house's Pro tempo keeps its explanation (S-parties-3, S-tuto3-2, S-n11-5, P65CoursesTest)
- `fcfb212fff` rouge: the grid's line always says what to do, never the pad alone (S-tuto2-2, P65GridLineTest#theLineNeverSaysOnlyThePad)
- `0c8495f2b6` rouge: no Chinese or Japanese word is cut at the end of a line of the tutorial (S-tuto2-3, P65WholeWordsTest#noWordIsCutAtTheEndOfALine)
- `23ba62f4e2` rouge: a tempo reads in order in the Arabic tutorial (N-5-partage-2, P65ArabicTempoTest#theStepsSayEachTempoInOrder)
- `cef0c11f7e` rouge: the roll's copy button bears the tutorial's name (S-48-1, P65CopyNameTest#theRollAndTheGridGiveTheSameName)
- `2791a199f0` rouge: the machines are explained once in a course, a level under streaming is said against it (S-56-8, P65PlainWordsTest#theMachinesAreExplainedOnceInACourse)
- `70f3d7229d` rouge: the steps left are counted once at the end (N-5-53-1, P65EndCountTest#theStepsLeftAreCountedOnce)
- `1dea3e057f` rouge: the block of the part heard is lit on the map (S-parties-2, P65ListenMapTest#theBlockOfThePartHeardIsLit)
- `ad03a6a05a` rouge: a style is in sight on arrival in the chooser of a small screen (S-tuto5-4, P65ChooserTest#aStyleIsInSightOnArrival)
- `97cdd4a44d` rouge: the key sheet shows its way back from the start (S-tuto5-3, P65KeySheetTest#theWayBackIsInSightAtOpening)
- `0e3623fa96` rouge: Chapters is off during a demonstration, a touch outside says it plays (S-tuto2-1, P65DemoTouchTest#aCellTouchedOutsideSaysTheDemoPlays)
- `311b284993` test: the oracles of three P-65 classes: a part that comes back or is compared, a word of two words in katakana, one roll all along
- `7c172a125d` vert: the grid's line always says what to do, never the pad alone (S-tuto2-2, P65GridLineTest#theLineNeverSaysOnlyThePad)
- `bf97e9f989` vert: no Chinese or Japanese word is cut at the end of a line of the tutorial (S-tuto2-3, P65WholeWordsTest#noWordIsCutAtTheEndOfALine)
- `7269a028be` vert: a tempo reads in order in the Arabic tutorial (N-5-partage-2, P65ArabicTempoTest#theStepsSayEachTempoInOrder)
- `94ebfe9d4d` vert: the roll's copy button bears the tutorial's name (S-48-1, P65CopyNameTest#theRollAndTheGridGiveTheSameName)
- `a38498691e` vert: the machines are explained once in a course, a level under streaming is said against it (S-56-8, P65PlainWordsTest#theMachinesAreExplainedOnceInACourse)
- `86b1c7341b` vert: the steps left are counted once at the end (N-5-53-1, P65EndCountTest#theStepsLeftAreCountedOnce)
- `5e27f96a34` vert: the block of the part heard is lit on the map (S-parties-2, P65ListenMapTest#theBlockOfThePartHeardIsLit)
- `6b26a2c39c` vert: a style is in sight on arrival in the chooser of a small screen (S-tuto5-4, P65ChooserTest#aStyleIsInSightOnArrival)
- `df878b5899` vert: the key sheet shows its way back from the start (S-tuto5-3, P65KeySheetTest#theWayBackIsInSightAtOpening)
- `be58f42c9b` vert: Chapters is off during a demonstration, a touch outside says it plays (S-tuto2-1, P65DemoTouchTest#aCellTouchedOutsideSaysTheDemoPlays)
- `73065843ae` rouge: the grid's line never denies the hits a step asks for (S-tuto2-2)
- `af36e1e7f5` vert: the grid's line never denies the hits a step asks for (S-tuto2-2)
- `9e4adb0cb8` docs: red seen for the 12 greens of P-65, and its decisions
- `8278bce13a` rouge: the Japanese line says to follow the step, not to go on to it (S-tuto2-2)
- `0ab0851bd7` vert: the Japanese line says to follow the step, not to go on to it (S-tuto2-2)
- `f8ecd0ac82` rouge: the bar is still read beside the roll's long button at large text (S-48-1, P65CopyNameTest#theBarIsStillReadBesideTheButton)
- `238215d67e` vert: the bar is still read beside the roll's long button at large text (S-48-1, P65CopyNameTest#theBarIsStillReadBesideTheButton)
- `b0e4f1cde8` test: the key sheet is checked at the phone's own text size, upright and on its side (S-tuto5-3, P65KeySheetTest)
- `0126768cd1` docs: the decision says how the roll's line keeps its height (P-65)
- `5c4c596ed7` docs: red seen at its exact commit for the last greens of P-65
- `2a423170e1` docs: the roll's button stands on two or three lines (P-65, words only)
- `e3d7694858` rouge: the roll's line is read whole and never moves, as wide as on the synth's page, at every text size (S-48-1, P65CopyNameTest)
- `71edcb2c72` vert: the roll's line is read whole and never moves, as wide as on the synth's page, at every text size (S-48-1, P65CopyNameTest)
- `3c935c38db` test: the way back of the key sheet is really played at 130 % (P65KeySheetTest)
- `e9e983897a` docs: the decision says how the roll's line keeps its height (P-65)
- `d8bd19128e` docs: the proof of the roll line's red, at its exact commit (P-65)
- `aabaf51283` rouge: the roll's line never moves from the first note to the last (S-48-1, P65CopyNameTest)
- `8bf768e9bb` vert: the roll's line never moves from the first note to the last (S-48-1, P65CopyNameTest)
- `e9f9e3ff27` docs: the decision says what the roll's line keeps room for (P-65)
- `1f9c474307` docs: the proof of the roll line's last red, at its exact commit (P-65)
- `2edf9f96ec` rouge: the roll's line keeps its height whatever the bar reads (S-48-1, P65CopyNameTest)
- `eeefbb75ee` vert: the roll's line keeps its height whatever the bar reads (S-48-1, P65CopyNameTest)
- `21bab43dd6` docs: the proof of the line's height whatever the bar reads, at its exact commit (P-65)
- `9673e0e777` docs: the decision says the bar's number moves nothing either (P-65)
- `24448d4e60` rouge: a far bar is read whole beside the roll's copy button (S-48-1, P65CopyNameTest)
- `fb0beaeea7` test: the line is as high at a far bar as at bar 1, each track name on its own (P65CopyNameTest)
- `01b59f4c5d` vert: a far bar is read whole beside the roll's copy button (S-48-1, P65CopyNameTest)
- `95f1500576` docs: the bar may take three lines beside the button (P-65)
- `a6d97b4320` docs: the proof of the far bar read whole, at its exact commit (P-65)

Preuves : `docs/audits/ultra/rouges-constates/`, un dossier par vert. Chaque rouge a été rejoué sur le commit parent de son vert, dans un arbre de travail à part, puis la même classe sur le vert.

controle: tuto-sweep | code testé: 28f75f003e3195bae848bc356edc48742b07f53d | bloqués: 0 | graves neufs: 0

## Ancien test changé
- `C18t53TutoPanelTest` : l'en-tête de fin ne porte plus que « Facile ». Phrase qui le remplace : N-5-53-1, « À la fin du tuto, je lis une seule fois combien d'étapes il me reste. » La ligne « Copier sur les mesures suivantes » est attendue sur le piano roll aussi : S-48-1, « Je copie une mesure au tuto ou au piano roll : le bouton porte le même nom. »
- `F60bTextsTest` : « Motif posé ! » remplace « Motif posé ! « Copier » remplit la suite. ». Phrase : S-48-1, la même.

## Points laissés, avec la ligne voulue
- **S-56-8, le volume d'un morceau qui sature** (`export/ExportCheck.kt`, l. 275, hors de la fiche) : il dit encore « assez doux ». Voulu : `tr("plus doux que la musique en streaming")` à la place de `tr("assez doux")`, le même mot que `Loudness.describe`.
- **S-tuto2-1, une touche qui ne change pas le morceau** (`rhythm/RhythmScreen.kt`, l. 960, `putDemoAway()`, et `AppRoot`, hors de la fiche) : tourner la page ou faire défiler pendant la démo ne dit rien. Voulu : y appeler le même message que `demoTouched` du `TutoController`.
- **S-parties-5, la pop** (`tutos/pop.json`, étape `map_fin`, hors de la fiche) : « Écoute la Fin : il ne reste que le kick, les charleys et la mélodie. » alors que le shaker y joue aussi. Voulu : « Écoute la Fin : il ne reste que le kick, les charleys, le shaker et la mélodie. », avec sa clé dans les 14 `tuto_rep3.json`.
- `L29TutoNotesCountTest.kt`, l. 37 (ancien test, hors de la fiche) : son commentaire cite encore « Motif posé ! « Copier » remplit la suite. ». Son contrôle reste juste. Voulu : « Motif posé ! » seul.
- **« die Clap » en allemand** (`i18n/de/tuto_rep3.json`, l. 3, cours gabber, et l. 6, cours amapiano, hors de la fiche) : voulu « der Clap » dans les deux, comme partout ailleurs.
- **Le compte coupé à 115 % en polonais, turc et indonésien** (`synth/PianoRoll.kt`, `TutoNotesLeft`, trouvé par la dernière relecture, mesuré, ancien comportement, hors des phrases de la fiche) : avec 4 notes dont une hors de vue, « ↑ Jeszcze 4 kropkowane nuty do dotknięcia » dépasse deux lignes à côté de « Touche ici ». Entier en français et dans les autres langues, à 100 et 115 %. Voulu : `val stacked = LocalDensity.current.fontScale >= 1.15f`.
- **Le numéro de mesure perdu sous un nom de piste renommé très long** (`synth/PianoRoll.kt`, `TutoMotifDone` et `TutoNotesLeft`, trouvé par la dernière relecture, lu et estimé, pas mesuré ; la ligne le coupait déjà plus tôt avant ce lot) : à partir de 130 %, un nom comme « Melodia principal » en portugais dépasse trois lignes et c'est « 10/16 » qui disparaît ; pendant le compte, la ligne unique l'abrège aussi à côté de « Touche ici ». Les noms « Basse » à « Basse 1111 » gardent la hauteur ; « Basse » est lu en entier dans les 15 langues une fois le motif posé. Voulu : la mesure dans son propre `Text`, et l'abrégé sur le nom seul.

## À savoir
- S-48-1 a plusieurs paires rouge/vert : les captures, puis quatre relectures, ont trouvé l'une après l'autre un nom coupé, une mesure illisible et une ligne qui bougeait encore (la place du bouton, le compte sur deux lignes, le numéro de mesure qui s'allonge, puis ce numéro coupé en portugais à partir de 130 % : « Baixo · compasso 10/16 »). Une place réservée par un bouton grisé invisible avalait l'appui : les anciens tests l'ont dit avant tout commit.
- Assumé : la ligne du piano roll est plus haute qu'avant, même aux étapes sans copie. En grands textes, pendant qu'on pose les notes, « Basse · mesure 1/1 » peut être abrégé à côté de « Touche ici » (ancien comportement) ; un nom de piste très long est abrégé après trois lignes. `P65CopyNameTest` joue une largeur, 360 dp.
- S-tuto2-2 a trois paires rouge/vert. La première phrase, « Rien à toucher ici », était fausse aux étapes qui demandent un appui long sur un coup déjà posé (décalage, triolet, roulement) : trouvé par la relecture neuve, corrigé avec son test. Le même vert remet « der Clap » dans six phrases allemandes. La troisième paire corrige le japonais, qui disait « passons à la consigne » au lieu de « suis la consigne » (seconde relecture) ; aucun Japonais ne l'a relu.
- S-parties-3 : la boucle écoutée n'a plus l'accélération du clap ni le silence de la Montée ; l'étape « À toi » et sa comparaison les jouent toujours.
- Limites des tests : `P65GridLineTest` joue la ligne seule, pas les étapes dans l'écran Rythme ; `P65WholeWordsTest` lit le cours techno Facile seulement ; `P65DemoTouchTest` change le morceau par le modèle, pas par un vrai doigt sur la grille.

## Vérifications de fin
Sur le code final (01b59f4c5d3adbf5ea23e977bb271416f80e3698), sauf mention :
- 72 classes P-65 et piano roll : 646 tests, 0 rouge.
- `:project-model:test` en entier : 575 classes, 2 734 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, VERT.
- `scripts/bench/tuto-sweep.sh` : 1 927 étapes, 15 langues ; validation 8, mots 5, écran 14, toutes des finitions, ligne pour ligne les mêmes que sur la base.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés. Joué après le balayage, sur le même code : un premier lancement n'avait pas démarré, son dossier de sortie manquait.
- Avant les dernières retouches de la ligne du piano roll, sur des commits plus anciens du lot, pas rejoué depuis : 435 classes de l'appli (2 860 tests, 0 rouge, 360 sautés), puis 53 autres (1 238 tests, 0 rouge, 412 sautés).
- Captures de la ligne du piano roll regardées en portugais, à 100, 115, 130 et 200 % : entières, même hauteur avant et après la pose.

## Ce qui n'est pas vert
- S-56-8 reste partiel, S-parties-5 (la pop) n'est pas pris : fichiers hors de la fiche, lignes voulues plus haut.
- La touche de page ou de défilement pendant la démo (S-tuto2-1) ne dit toujours rien : hors de la fiche.
- Le compte coupé à 115 % en polonais, turc et indonésien, et le numéro de mesure perdu sous un nom de piste renommé très long, restent.
- « Tenté » partout : aucun testeur neuf n'a encore constaté ces corrections dans l'appli. La CI n'a pas été attendue.
- Pré-vol RECALÉ, pour ce qui vient des bases seulement : 191 preuves de rouge des lots p-57 (26), p-14 (25), p-58 (22), p-55 (20), t18-12 (19), p-47 (18), p-10, p-44 et p-49 (16 chacun), p-68 (8), p-42 (5), absentes de ma relecture ; les fichiers de ces lots, hors de ma ligne « fichiers: » ; et le dossier du siège `tuto-sweep`, qui nomme encore le commit de P-14.
- Ce dossier (`docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md`, l. 1, hors de la fiche, laissé tel quel) : ligne voulue « code testé : 01b59f4c5d3adbf5ea23e977bb271416f80e3698 ». Les trois tableaux du balayage sont identiques à ceux de ma base. **Mise à jour, paquet 57, 2027-01-02 :** le balayage a été rejoué sur la branche relayée, `28f75f003e` (ligne « controle: »), et ce dossier le nomme.
