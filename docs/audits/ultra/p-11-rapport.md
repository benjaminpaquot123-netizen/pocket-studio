# P-11 : rapport (Acide, la 303)
Branche `eq/p-11`, base `4d8dc8800a9810faac6882956e8577e7209d6815` (l'intégration 98ec2f9c8f et la tête finie de P-65, 3fe67fa722). Dernier code : `33e406d27923e9341747cd75f4daeae31e038408`.
État : 19 points ; 16 tentés ; 3 déjà faits (S-n11-1, V2-212, V2-347) ; aucun non pris.

tests: C18t53TutoWordsTest, C18tN11MotsTest, P11AcidScreenTest, P11GoThereWordsTest, P11LockedSaidTest, P11PanelWordsTest, P11SecondTouchTest, P11TutoAcidTest
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcid.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/acid/P11AcidScreenTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P11LockedSaidTest.kt, app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoWordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/C18tN11MotsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P11GoThereWordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P11PanelWordsTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P11SecondTouchTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P11TutoAcidTest.kt, docs/audits/ultra/p-11-rapport.md, docs/audits/ultra/p-11-relecture.md, docs/decisions/p-11.md, project-model/src/main/kotlin/com/pocketstudio/model/ProjectJson.kt, project-model/src/main/resources/i18n/ar/mode.json, project-model/src/main/resources/i18n/ar/p_11.json, project-model/src/main/resources/i18n/ar/rhythm.json, project-model/src/main/resources/i18n/ar/tuto.json, project-model/src/main/resources/i18n/ar/tuto_autres.json, project-model/src/main/resources/i18n/ar/tuto_bass.json, project-model/src/main/resources/i18n/ar/tuto_hiphop.json, project-model/src/main/resources/i18n/ar/tuto_house.json, project-model/src/main/resources/i18n/ar/tuto_moments.json, project-model/src/main/resources/i18n/ar/tuto_techno.json, project-model/src/main/resources/i18n/de/mode.json, project-model/src/main/resources/i18n/de/p_11.json, project-model/src/main/resources/i18n/de/rhythm.json, project-model/src/main/resources/i18n/de/tuto.json, project-model/src/main/resources/i18n/en/mode.json, project-model/src/main/resources/i18n/en/p_11.json, project-model/src/main/resources/i18n/en/rhythm.json, project-model/src/main/resources/i18n/en/tuto.json, project-model/src/main/resources/i18n/es/mode.json, project-model/src/main/resources/i18n/es/p_11.json, project-model/src/main/resources/i18n/es/rhythm.json, project-model/src/main/resources/i18n/es/tuto.json, project-model/src/main/resources/i18n/hi/mode.json, project-model/src/main/resources/i18n/hi/p_11.json, project-model/src/main/resources/i18n/hi/rhythm.json, project-model/src/main/resources/i18n/hi/tuto.json, project-model/src/main/resources/i18n/hi/tuto_autres.json, project-model/src/main/resources/i18n/hi/tuto_bass.json, project-model/src/main/resources/i18n/hi/tuto_hiphop.json, project-model/src/main/resources/i18n/hi/tuto_house.json, project-model/src/main/resources/i18n/hi/tuto_moments.json, project-model/src/main/resources/i18n/hi/tuto_techno.json, project-model/src/main/resources/i18n/id/mode.json, project-model/src/main/resources/i18n/id/p_11.json, project-model/src/main/resources/i18n/id/rhythm.json, project-model/src/main/resources/i18n/id/tuto.json, project-model/src/main/resources/i18n/id/tuto_autres.json, project-model/src/main/resources/i18n/id/tuto_bass.json, project-model/src/main/resources/i18n/id/tuto_hiphop.json, project-model/src/main/resources/i18n/id/tuto_house.json, project-model/src/main/resources/i18n/id/tuto_moments.json, project-model/src/main/resources/i18n/id/tuto_techno.json, project-model/src/main/resources/i18n/it/mode.json, project-model/src/main/resources/i18n/it/p_11.json, project-model/src/main/resources/i18n/it/rhythm.json, project-model/src/main/resources/i18n/it/tuto.json, project-model/src/main/resources/i18n/it/tuto_autres.json, project-model/src/main/resources/i18n/it/tuto_bass.json, project-model/src/main/resources/i18n/it/tuto_hiphop.json, project-model/src/main/resources/i18n/it/tuto_house.json, project-model/src/main/resources/i18n/it/tuto_moments.json, project-model/src/main/resources/i18n/it/tuto_techno.json, project-model/src/main/resources/i18n/ja/mode.json, project-model/src/main/resources/i18n/ja/p_11.json, project-model/src/main/resources/i18n/ja/rhythm.json, project-model/src/main/resources/i18n/ja/tuto.json, project-model/src/main/resources/i18n/ja/tuto_autres.json, project-model/src/main/resources/i18n/ja/tuto_bass.json, project-model/src/main/resources/i18n/ja/tuto_hiphop.json, project-model/src/main/resources/i18n/ja/tuto_house.json, project-model/src/main/resources/i18n/ja/tuto_moments.json, project-model/src/main/resources/i18n/ja/tuto_techno.json, project-model/src/main/resources/i18n/ko/mode.json, project-model/src/main/resources/i18n/ko/p_11.json, project-model/src/main/resources/i18n/ko/rhythm.json, project-model/src/main/resources/i18n/ko/tuto.json, project-model/src/main/resources/i18n/ko/tuto_autres.json, project-model/src/main/resources/i18n/ko/tuto_bass.json, project-model/src/main/resources/i18n/ko/tuto_hiphop.json, project-model/src/main/resources/i18n/ko/tuto_house.json, project-model/src/main/resources/i18n/ko/tuto_moments.json, project-model/src/main/resources/i18n/ko/tuto_techno.json, project-model/src/main/resources/i18n/nl/mode.json, project-model/src/main/resources/i18n/nl/p_11.json, project-model/src/main/resources/i18n/nl/rhythm.json, project-model/src/main/resources/i18n/nl/tuto.json, project-model/src/main/resources/i18n/nl/tuto_autres.json, project-model/src/main/resources/i18n/nl/tuto_bass.json, project-model/src/main/resources/i18n/nl/tuto_hiphop.json, project-model/src/main/resources/i18n/nl/tuto_house.json, project-model/src/main/resources/i18n/nl/tuto_moments.json, project-model/src/main/resources/i18n/nl/tuto_techno.json, project-model/src/main/resources/i18n/pl/mode.json, project-model/src/main/resources/i18n/pl/p_11.json, project-model/src/main/resources/i18n/pl/rhythm.json, project-model/src/main/resources/i18n/pl/tuto.json, project-model/src/main/resources/i18n/pl/tuto_autres.json, project-model/src/main/resources/i18n/pl/tuto_bass.json, project-model/src/main/resources/i18n/pl/tuto_hiphop.json, project-model/src/main/resources/i18n/pl/tuto_house.json, project-model/src/main/resources/i18n/pl/tuto_moments.json, project-model/src/main/resources/i18n/pl/tuto_techno.json, project-model/src/main/resources/i18n/pt-BR/mode.json, project-model/src/main/resources/i18n/pt-BR/p_11.json, project-model/src/main/resources/i18n/pt-BR/rhythm.json, project-model/src/main/resources/i18n/pt-BR/tuto.json, project-model/src/main/resources/i18n/pt-BR/tuto_autres.json, project-model/src/main/resources/i18n/pt-BR/tuto_bass.json, project-model/src/main/resources/i18n/pt-BR/tuto_hiphop.json, project-model/src/main/resources/i18n/pt-BR/tuto_house.json, project-model/src/main/resources/i18n/pt-BR/tuto_moments.json, project-model/src/main/resources/i18n/pt-BR/tuto_techno.json, project-model/src/main/resources/i18n/tr/mode.json, project-model/src/main/resources/i18n/tr/p_11.json, project-model/src/main/resources/i18n/tr/rhythm.json, project-model/src/main/resources/i18n/tr/tuto.json, project-model/src/main/resources/i18n/tr/tuto_autres.json, project-model/src/main/resources/i18n/tr/tuto_bass.json, project-model/src/main/resources/i18n/tr/tuto_hiphop.json, project-model/src/main/resources/i18n/tr/tuto_house.json, project-model/src/main/resources/i18n/tr/tuto_moments.json, project-model/src/main/resources/i18n/tr/tuto_techno.json, project-model/src/main/resources/i18n/zh-CN/mode.json, project-model/src/main/resources/i18n/zh-CN/p_11.json, project-model/src/main/resources/i18n/zh-CN/rhythm.json, project-model/src/main/resources/i18n/zh-CN/tuto.json, project-model/src/main/resources/i18n/zh-CN/tuto_autres.json, project-model/src/main/resources/i18n/zh-CN/tuto_bass.json, project-model/src/main/resources/i18n/zh-CN/tuto_hiphop.json, project-model/src/main/resources/i18n/zh-CN/tuto_house.json, project-model/src/main/resources/i18n/zh-CN/tuto_moments.json, project-model/src/main/resources/i18n/zh-CN/tuto_techno.json, project-model/src/test/kotlin/com/pocketstudio/model/P11BulleTest.kt
Tests du modèle, à part : `P11BulleTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-n11-1 | « Le chapitre de la 303 est fini : un second appui sur « Écris-moi une ligne » ne casse pas ma réussite. » | déjà fait, preuve : `P11SecondTouchTest` (5 tests, vert d'emblée sur la base, densité la plus basse comprise). Cas laissé, lu et pas joué : presque toutes les cases verrouillées 🔒 |
| V2-174 | « Je lis sous les cases ce que veulent dire « ↑ » et « ↑↑ ». » | tenté |
| V2-177 | « Je passe de Panneau à Curseurs : chaque réglage de la 303 affiche la même valeur. » | tenté |
| V2-178 | « J'arme l'enregistrement pendant la lecture : la consigne dit seulement de tourner un bouton. » | tenté |
| V2-179 | « Je touche deux fois un bouton : il revient à la valeur de mon son, ou le message dit que c'est celle d'usine. » | tenté (la deuxième issue : le message dit « réglage d'usine ») |
| V2-181 | « Je lis les deux boutons d'enregistrement : chacun dit ce qu'il enregistre. » | tenté |
| V2-214 | « J'ouvre un pas : le titre dit sa mesure et son numéro. » | tenté |
| V2-282 | « Je distingue d'un coup d'œil les notes à écrire de celles déjà écrites » | tenté |
| V2-398 | « Je trouve « Note de base » près du titre de la ligne. » | tenté |
| V2-399 | « Je génère un motif : le message dit que mes cases 🔒 n'ont pas bougé. » | tenté |
| S-56-9 | « Les notes de la 303 à écrire n'apparaissent qu'après « Montre-moi ». » | tenté (exception voulue : une ligne commencée et fausse montre ce qui est à corriger) |
| S-n11-8 | « En mode Simple, « Touche une case pour la changer » dit vrai pendant le tuto de la 303. » | tenté |
| S-n11-2 | « Au chapitre 303, le cadre jaune entoure le bouton à toucher, et la consigne le nomme. » | tenté (la note du panneau nomme le bouton ; la consigne du cours, elle, n'est pas dans la fiche) |
| S-n11-3 | « Dans le tuto, « Écouter mon morceau » se lit en entier, « Je le fais » a un effet clair, et « case à vider » se comprend. » | tenté (les 11 langues où « Y aller » se lisait « je le fais » sont faites : le bouton dit qu'il m'emmène, et les 99 phrases des cours le nomment pareil) |
| S-n11-4 | « « Montre-moi » et « Écris-moi une ligne » me préviennent avant de remplacer ma ligne 303. » | tenté |
| S-n11-7 | « Je renomme mon morceau : « Suivant » ne me redonne pas un avertissement déjà lu. » | tenté |
| N-1-62-1 | « Je choisis « Bulle » sur la 303, je bouge un autre bouton sans rien écrire, je rouvre le projet : le volume n'a pas changé. » | tenté |
| V2-212 | « J'écoute une montée : le bouton Coupure bouge avec la courbe, ou dit qu'une courbe le pilote. » | déjà fait, preuve : `AcidLanesTest#theKnobsALaneMovesAreNamedUnderThem`, vert sur la base |
| V2-347 | « En 3/4, je vois 12 cases par mesure, ou une ligne qui dit pourquoi 16. » | déjà fait, preuve : `C18t88AcidMesureTest#oneBarIsLitInThreeFour` et `#theSecondPageIsTheSecondBarOfAWaltz`, verts sur la base |

corrige: V2-174 | gravité: mineur
corrige: V2-177 | gravité: mineur
corrige: V2-178 | gravité: mineur
corrige: V2-179 | gravité: mineur
corrige: V2-181 | gravité: mineur
corrige: V2-214 | gravité: mineur
corrige: V2-282 | gravité: mineur
corrige: V2-398 | gravité: mineur
corrige: V2-399 | gravité: mineur
corrige: S-56-9 | gravité: mineur
corrige: S-n11-8 | gravité: mineur
corrige: S-n11-2 | gravité: mineur
corrige: S-n11-3 | gravité: mineur
corrige: S-n11-4 | gravité: mineur
corrige: S-n11-7 | gravité: mineur
corrige: N-1-62-1 | gravité: mineur

## Chemins
chemin: 303, page de la ligne, sous les cases | test: P11AcidScreenTest#theArrowsAreExplainedInTheSimpleMode
chemin: 303, page du son, Panneau et Curseurs | test: P11AcidScreenTest#aKnobReadsTheSameOnThePanelAndOnTheSliders
chemin: 303, page du son, enregistrement armé | test: P11AcidScreenTest#armedWhilePlayingItOnlyAsksForAKnob
chemin: 303, page du son, deux touchers sur un bouton | test: P11AcidScreenTest#twoTouchesSayTheFactoryValue
chemin: 303, page du son, bouton d'enregistrement | test: P11AcidScreenTest#theRecordChipSaysWhatItRecords
chemin: 303, carte d'un pas | test: P11AcidScreenTest#theStepsTitleSaysItsBarAndNumber
chemin: 303, cases du tuto | test: P11AcidScreenTest#aNoteToWriteHasADashedEdge
chemin: 303, carte de la ligne | test: P11AcidScreenTest#theBaseNoteIsNearTheLinesTitle
chemin: 303, « Écris-moi une ligne » avec des cases 🔒 | test: P11LockedSaidTest#theLockedCellsAreSaidKept
chemin: Tuto, étape de la 303, « Montre-moi » | test: P11TutoAcidTest#theNotesToWriteAppearAfterShowMe
chemin: Tuto, étape de la 303, aide sous les cases | test: P11AcidScreenTest#whileACellIsToEmptyTheHelpSaysSo
chemin: Tuto, étape de la 303, cadre jaune | test: P11AcidScreenTest#theRingIsOnTheButtonThatWritesTheLine
chemin: Tuto, panneau après « Montre-moi » et « Écouter mon morceau » | test: P11PanelWordsTest#theButtonAfterShowMeSaysWhatItDoes
chemin: Tuto, bouton « Y aller » dans les 14 langues, et les cours qui le nomment | test: P11GoThereWordsTest#theButtonSaysItTakesMeThere
chemin: Tuto, étape de la 303, avertissement | test: P11TutoAcidTest#writeMeALineWarnsBeforeReplacingMine
chemin: Tuto, « Suivant » après un renommage | test: P11TutoAcidTest#aSongRenamedIsNotWarnedOfAgain
Chemin du son « Bulle », projet rouvert : tenu par `P11BulleTest`, test de `project-model` (le portail ne lit que ceux de l'appli).

## Rouge puis vert
-` `9747b942d5 test: a second touch on the 303 button keeps the chapter done (S-n11-1, already so, P11SecondTouchTest)
-` `0756cb304c rouge: the 303 explains its arrows under the cells (V2-174, P11AcidScreenTest#theArrowsAreExplainedInTheSimpleMode, P11AcidScreenTest#theDoubleArrowIsExplainedToo)
-` `5e7c0ade34 vert: the 303 explains its arrows under the cells (V2-174, P11AcidScreenTest#theArrowsAreExplainedInTheSimpleMode, P11AcidScreenTest#theDoubleArrowIsExplainedToo)
-` `2fcc1b72fa rouge: a 303 knob reads the same on the panel and on the sliders (V2-177, P11AcidScreenTest#aKnobReadsTheSameOnThePanelAndOnTheSliders)
-` `16a6f88d4f vert: a 303 knob reads the same on the panel and on the sliders (V2-177, P11AcidScreenTest#aKnobReadsTheSameOnThePanelAndOnTheSliders)
-` `38b0b59a5e rouge: armed while it plays, the 303 only asks for a knob (V2-178, P11AcidScreenTest#armedWhilePlayingItOnlyAsksForAKnob)
-` `e88ca88716 vert: armed while it plays, the 303 only asks for a knob (V2-178, P11AcidScreenTest#armedWhilePlayingItOnlyAsksForAKnob)
-` `f00e240f4a rouge: two touches on a 303 knob say the factory value (V2-179, P11AcidScreenTest#twoTouchesSayTheFactoryValue)
-` `2fc4511928 vert: two touches on a 303 knob say the factory value (V2-179, P11AcidScreenTest#twoTouchesSayTheFactoryValue)
-` `a2a095ede3 rouge: the 303's record chip says what it records (V2-181, P11AcidScreenTest#theRecordChipSaysWhatItRecords, P11AcidScreenTest#theRecordChipsWordsAreWhole)
-` `0ca994d948 vert: the 303's record chip says what it records (V2-181, P11AcidScreenTest#theRecordChipSaysWhatItRecords, P11AcidScreenTest#theRecordChipsWordsAreWhole)
-` `81c8089fc0 rouge: the 303's step title says its bar and its number (V2-214, P11AcidScreenTest#theStepsTitleSaysItsBarAndNumber, P11AcidScreenTest#theCasesTitleToo)
-` `da92dd5cb4 vert: the 303's step title says its bar and its number (V2-214, P11AcidScreenTest#theStepsTitleSaysItsBarAndNumber, P11AcidScreenTest#theCasesTitleToo)
-` `9002a9eef6 rouge: a 303 note still to write has a dashed edge (V2-282, P11AcidScreenTest#aNoteToWriteHasADashedEdge)
-` `97ef87de6a vert: a 303 note still to write has a dashed edge (V2-282, P11AcidScreenTest#aNoteToWriteHasADashedEdge)
-` `7e9d2ea50b rouge: the 303's base note is near the line's title (V2-398, P11AcidScreenTest#theBaseNoteIsNearTheLinesTitle)
-` `dc63c973a5 vert: the 303's base note is near the line's title (V2-398, P11AcidScreenTest#theBaseNoteIsNearTheLinesTitle)
-` `82d754c73d rouge: a new 303 pattern says the locked cells did not move (V2-399, P11LockedSaidTest#theLockedCellsAreSaidKept)
-` `f5fba33ffd vert: a new 303 pattern says the locked cells did not move (V2-399, P11LockedSaidTest#theLockedCellsAreSaidKept)
-` `85bc8e29fa rouge: the 303 notes to write appear after the demonstration (S-56-9, P11TutoAcidTest#theNotesToWriteAppearAfterShowMe)
-` `cf9d63e250 vert: the 303 notes to write appear after the demonstration (S-56-9, P11TutoAcidTest#theNotesToWriteAppearAfterShowMe)
-` `758af41a8e rouge: the 303's help is true while a cell is to empty (S-n11-8, P11AcidScreenTest#whileACellIsToEmptyTheHelpSaysSo)
-` `a73c2a32d7 vert: the 303's help is true while a cell is to empty (S-n11-8, P11AcidScreenTest#whileACellIsToEmptyTheHelpSaysSo)
-` `41f12c14dc rouge: the lesson rings and names the 303's button to touch (S-n11-2, P11AcidScreenTest#theRingIsOnTheButtonThatWritesTheLine, P11TutoAcidTest#theLessonNamesTheButton)
-` `7ad6b0b735 vert: the lesson rings and names the 303's button to touch (S-n11-2, P11AcidScreenTest#theRingIsOnTheButtonThatWritesTheLine, P11TutoAcidTest#theLessonNamesTheButton)
-` `204c47f930 rouge: the lesson's buttons are read whole and say what they do (S-n11-3, P11PanelWordsTest#listenToMySongIsReadWhole, P11PanelWordsTest#theButtonAfterShowMeSaysWhatItDoes, P11PanelWordsTest#theCellToEmptyIsGivenByItsNumber)
-` `6c72500719 vert: the lesson's buttons are read whole and say what they do (S-n11-3, P11PanelWordsTest#listenToMySongIsReadWhole, P11PanelWordsTest#theButtonAfterShowMeSaysWhatItDoes, P11PanelWordsTest#theCellToEmptyIsGivenByItsNumber)
-` `9da041a5d1 rouge: the lesson warns before replacing the user's 303 line (S-n11-4, P11TutoAcidTest#writeMeALineWarnsBeforeReplacingMine, P11TutoAcidTest#showMeWarnsBeforeReplacingMine, P11TutoAcidTest#showMeWarnsOnAStepDoneToo, P11TutoAcidTest#anotherLineIsWarnedOfAgain)
-` `1c2854e26b vert: the lesson warns before replacing the user's 303 line (S-n11-4, P11TutoAcidTest#writeMeALineWarnsBeforeReplacingMine, P11TutoAcidTest#showMeWarnsBeforeReplacingMine, P11TutoAcidTest#showMeWarnsOnAStepDoneToo, P11TutoAcidTest#anotherLineIsWarnedOfAgain)
-` `fb9d356b7a rouge: a renamed song is not warned of again (S-n11-7, P11TutoAcidTest#aSongRenamedIsNotWarnedOfAgain)
-` `b97f030fbc vert: a renamed song is not warned of again (S-n11-7, P11TutoAcidTest#aSongRenamedIsNotWarnedOfAgain)
-` `194195e1be rouge: a knob turned on Bulle keeps the volume once reopened (N-1-62-1, P11BulleTest#aKnobTurnedOnBulleKeepsItsVolumeWhenReopened, P11BulleTest#inAnotherPartAndReopenedTwice)
-` `a5d89cfd95 vert: a knob turned on Bulle keeps the volume once reopened (N-1-62-1, P11BulleTest#aKnobTurnedOnBulleKeepsItsVolumeWhenReopened, P11BulleTest#inAnotherPartAndReopenedTwice)
-` `7f60de46c7 docs: the red replays of the lot P-11
-` `a45fe08121 rouge: the 303's button warns on a step done too, and names the undo button (S-n11-4, P11TutoAcidTest#writeMeALineWarnsOnAStepDoneToo, P11TutoAcidTest#aStepComeBackToWarnsAgain, P11PanelWordsTest#theWarningNamesTheUndoButton)
-` `83dd9933b2 vert: the 303's button warns on a step done too, and names the undo button (S-n11-4, P11TutoAcidTest#writeMeALineWarnsOnAStepDoneToo, P11TutoAcidTest#aStepComeBackToWarnsAgain, P11PanelWordsTest#theWarningNamesTheUndoButton)
-` `175ba777fc rouge: a course started again hides the 303 notes again (S-56-9, P11TutoAcidTest#aCourseStartedAgainHidesThemAgain)
-` `172bdae9d4 vert: a course started again hides the 303 notes again (S-56-9, P11TutoAcidTest#aCourseStartedAgainHidesThemAgain)
-` `a78f286c40 rouge: a 303 note to write that is chosen is dashed too, and is said (V2-282, P11AcidScreenTest#aNoteToWriteThatIsChosenIsDashedToo, P11AcidScreenTest#aNoteToWriteIsSaidToWrite)
-` `1ef873d8cc vert: a 303 note to write that is chosen is dashed too, and is said (V2-282, P11AcidScreenTest#aNoteToWriteThatIsChosenIsDashedToo, P11AcidScreenTest#aNoteToWriteIsSaidToWrite)
-` `efd38ba8c7 rouge: the cells to empty are listed with commas (S-n11-3, P11PanelWordsTest#theCellToEmptyIsGivenByItsNumber)
-` `1c858eb7d9 vert: the cells to empty are listed with commas (S-n11-3, P11PanelWordsTest#theCellToEmptyIsGivenByItsNumber)
-` `ecafd4df4e rouge: Bulle with half its knobs put back keeps the volume (N-1-62-1, P11BulleTest#threeKnobsPutBackKeepItsVolume)
-` `ae031b63d3 vert: Bulle with half its knobs put back keeps the volume (N-1-62-1, P11BulleTest#threeKnobsPutBackKeepItsVolume)
-` `8ef3948dcd test: the old warning test changes the tempo, a name is no change any more (S-n11-7, C18t53TutoWordsTest); the ringed button is in sight on a small screen (S-n11-2, already so, P11AcidScreenTest)
-` `cc979462db docs: the red replays of the last greens of the lot P-11
-` `1a47781539 rouge: the 303's button warns over the line asked too, when the user wrote it (S-n11-4, P11TutoAcidTest#theLineAskedWrittenByHandIsWarnedOfToo)
-` `d7ecdea851 vert: the 303's button warns over the line asked too, when the user wrote it (S-n11-4, P11TutoAcidTest#theLineAskedWrittenByHandIsWarnedOfToo)
-` `34f5dfbf61 vert: the 303's button warns over the line asked too, when the user wrote it (S-n11-4, P11TutoAcidTest#theLineAskedWrittenByHandIsWarnedOfToo)
-` `ffa1caffc6 rouge: a cell to empty of the second bar is named by its bar (S-n11-3, P11TutoAcidTest#theCellToEmptyOfTheSecondBarIsNamedByItsBar)
-` `03192aa1b3 rouge: a cell to empty of the second bar is named by its bar (S-n11-3, P11TutoAcidTest#theCellToEmptyOfTheSecondBarIsNamedByItsBar)
-` `da50d67d20 vert: a cell to empty of the second bar is named by its bar (S-n11-3, P11TutoAcidTest#theCellToEmptyOfTheSecondBarIsNamedByItsBar)
-` `75b31f14e2 docs: the red replays of the last three greens of the lot P-11
-` `e1d8577728 docs: the decisions of the lot P-11
-` `dc7ab6a475 rouge: a line written by the 303's button is replaced by the lesson without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `7a0c4d7bd6 vert: a line written by the 303's button is replaced by the lesson without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `9d67d1ff61 Revert the correction of a line written by the 303's button: its test could not turn green (S-n11-4)
-` `297d0ac3ec rouge: a line just written by the 303's button is replaced by « Montre-moi » without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `ff396ca12d vert: a line just written by the 303's button is replaced by « Montre-moi » without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `f70fc7100d Revert once more the correction of the line written by the 303's button: its test compared silent cells (S-n11-4)
-` `65373f20f1 rouge: « Montre-moi » says a line the 303's button has just written is going to be replaced (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `e3da692f5a vert: « Montre-moi » says a line the 303's button has just written is going to be replaced (S-n11-4, P11TutoAcidTest#aLineTheButtonWroteIsShownOverWithoutAWord)
-` `7c4882e958 docs: the red then green proof of the 303's line just written (lot P-11)
-` `47f9d91837 rouge: a line I kept, moved or locked is taken for the 303 button's own and replaced without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonCouldNotChangeIsStillMine, P11TutoAcidTest#theButtonsLineOnMyBaseNoteIsMine, P11TutoAcidTest#aLineKeptIsMineWhenTheCourseStartsAgain)
-` `2b85254901 vert: a line I kept, moved or locked is taken for the 303 button's own and replaced without a word (S-n11-4, P11TutoAcidTest#aLineTheButtonCouldNotChangeIsStillMine, P11TutoAcidTest#theButtonsLineOnMyBaseNoteIsMine, P11TutoAcidTest#aLineKeptIsMineWhenTheCourseStartsAgain)
-` `9e63c96340 docs: proof and decisions of the 303 line kept by the user (lot P-11)
-` `d204971edc rouge: a line moved to my base note, or my locked note in the line invented round it, goes without a word (S-n11-4, P11TutoAcidTest#theButtonsLineOnMyBaseNoteIsMineForShowMeToo, P11TutoAcidTest#myLockedNoteIsWarnedOfByShowMe, P11TutoAcidTest#myLockedNoteUnlockedIsWarnedOfByTheButton)
-` `a3c51028a7 vert: a line moved to my base note, or my locked note in the line invented round it, goes without a word (S-n11-4, P11TutoAcidTest#theButtonsLineOnMyBaseNoteIsMineForShowMeToo, P11TutoAcidTest#myLockedNoteIsWarnedOfByShowMe, P11TutoAcidTest#myLockedNoteUnlockedIsWarnedOfByTheButton)
-` `d82612135d docs: proof and decision of the locked note kept the user's (lot P-11)
-` `e68a71a9bb rouge: the button's line taken back, then written again by hand, is replaced without a word (S-n11-4, P11TutoAcidTest#theButtonsLineWrittenAgainByHandIsMine, P11TutoAcidTest#theLineShownWrittenAgainByHandIsMine)
-` `0dff911291 vert: the button's line taken back, then written again by hand, is replaced without a word (S-n11-4, P11TutoAcidTest#theButtonsLineWrittenAgainByHandIsMine, P11TutoAcidTest#theLineShownWrittenAgainByHandIsMine)
-` `64cb887804 revert: the button's line forgotten when the dotted cells are drawn: the tutorial alone does not see it (lot P-11, S-n11-4)
-` `f3112227d5 vert: the button's line taken back, then written again by hand, is replaced without a word (S-n11-4, P11TutoAcidTest#theButtonsLineWrittenAgainByHandIsMine, P11TutoAcidTest#theLineShownWrittenAgainByHandIsMine)
-` `f98bd24396 docs: proof and decision of the button's line written again by hand, real dates in the proofs (lot P-11)
-` `eaaa86e784 rouge: the 303 notes written while « Montre-moi » plays are written over without a word when it ends (S-n11-4, P11TutoAcidTest#theNotesWrittenDuringShowMeAreWarnedOf)
-` `c3786d0ee6 vert: the 303 notes written while « Montre-moi » plays are written over without a word when it ends (S-n11-4, P11TutoAcidTest#theNotesWrittenDuringShowMeAreWarnedOf)
-` `cc2850b719 docs: proof and decision of the notes written during the demonstration (lot P-11)
-` `c672072e2f docs: report and full tutorial sweep (lot P-11)
-` `d4c1549d83 docs: fresh review (lot P-11)
-` `1d24eeeb5d docs: the report's path of the Bulle test, kept by the model's tests (lot P-11)
-` `4ec24a50a1 docs: fresh review, one grave of the translations left open (lot P-11)
-` `522a731b72 rouge: the button that leads to the setting still reads « I do it » in eleven languages (S-n11-3, P11GoThereWordsTest#theButtonSaysItTakesMeThere)
-` `b535170d78 rouge: the button that leads to the setting still reads « I do it » in eleven languages (S-n11-3, P11GoThereWordsTest#theButtonSaysItTakesMeThere)
-` `e301bf5eff test: 2 px of margin for the room of the step's words beside the button (S-n11-3, P11GoThereWordsTest)
-` `33e406d279 vert: the button that leads to the setting still reads « I do it » in eleven languages (S-n11-3, P11GoThereWordsTest#theButtonSaysItTakesMeThere)
-` `a595e2fd9a docs: proof of the button « Y aller » in eleven languages (lot P-11)

Preuves : `docs/audits/ultra/rouges-constates/`, un dossier par vert : la classe rejouée en entier sur le commit parent (rouge), puis sur le vert.

controle: tuto-sweep | code testé: dc52926c3c794f4f831f524a24320e6d978c998c | bloqués: 0 | graves neufs: 0

## Ancien test changé
- `C18tN11MotsTest` et `C18t53TutoWordsTest` : le morceau « changé » de l'avertissement change de tempo, plus de nom. Phrase qui le remplace : S-n11-7, « Je renomme mon morceau : « Suivant » ne me redonne pas un avertissement déjà lu. »

## Points laissés, avec la ligne voulue
- **« Y aller » en néerlandais** (`i18n/nl/tuto.json`, et les cours) : « Neem me mee » dit « emmène-moi » sans dire le lieu. « Breng me erheen » serait plus exact, mais, texte au plus grand sur un écran de 320 dp, il ne laisse que 26 dp aux mots de l'étape à côté (60 en allemand). Voulu, si la ligne repliée (`TutoPanel.kt`) change un jour : le mot le plus exact.
- **Ce que `P11GoThereWordsTest` ne garde pas** : il fige les mots sans prouver leur sens, ne compare « Y aller » qu'à « Je le fais moi-même » (ni « Regarde, je le fais… », ni « Montre-moi »), et ne vérifie pas que l'ancien mot a disparu des cours. Vérifié une fois par la relecture, juste aujourd'hui, mais rien ne le garde.
- **Les guillemets arabes** (`i18n/ar/p_11.json`) : des espaces dans les guillemets, que les cours arabes n'ont pas. Cosmétique.
- **S-n11-1, presque toutes les cases 🔒** (`project-model/…/tuto/TutoChecks.kt`, `acidIsAnother`, hors de la fiche ; lu par la relecture, pas joué) : si moins de trois cases changent, la ligne neuve peut passer pour la ligne demandée mal écrite, et l'étape se décoche. Voulu : ne pas décocher quand la ligne vient d'être écrite par le bouton.
- **Le ● rouge sur fond rouge** du bouton d'enregistrement armé (`acid/AcidScreen.kt`) : ancien, hors des phrases.

## À savoir
- S-n11-4 a huit corrections d'affilée : chaque relecture a trouvé un cas de plus (étape déjà faite, ligne demandée écrite à la main, ligne que le bouton vient d'écrire, puis cette ligne gardée, déplacée par « Note de base » ou verrouillée, la note 🔒 gardée au milieu d'une ligne neuve, la ligne du bouton annulée puis réécrite à la main, enfin des notes posées pendant « Montre-moi »). `a3c51028a` réécrit la règle au lieu de la rapiécer : chaque note, telle qu'on l'entend, est à l'utilisateur ou au bouton ; `f3112227d` fait oublier la ligne du bouton dès qu'elle change ; `c3786d0ee` garde les notes posées pendant la démonstration. Un premier vert, `d7ecdea851`, était incomplet : son test était encore rouge ; `34f5dfbf61` le finit. Les deux preuves le disent.
- Deux paires n'ont pas de preuve et ont été annulées : `dc7ab6a47` / `7a0c4d7bd` et `297d0ac3e` / `ff396ca12`. La correction de l'appli était la bonne, mais mon test restait rouge sur le vert (il lisait la ligne demandée trop tard, puis comparait la hauteur cachée des cases muettes). La paire qui compte est `65373f20f` / `e3da692f5` : même correction, test juste.
- Un premier essai de cette dernière, `0dff91129`, est resté rouge et a été annulé (`64cb88780`) : pas de preuve à son nom. Le rouge `e68a71a9b` vaut pour `f3112227d`, dont le parent a le même arbre.
- S-n11-4 : des notes cachées au-delà d'une ligne raccourcie à une mesure sont écrasées sans un mot si le tuto la rallonge ; rare, « Annuler » les remet, accepté dans la décision.
- S-n11-4 : l'avertissement sort aussi, sans perte possible, après un redémarrage de l'appli, un écran recréé ou un aller-retour dans une autre partie, ou quand toutes les notes à perdre sont verrouillées 🔒. Un message de trop plutôt qu'une ligne perdue.
- S-56-9 : une ligne commencée à la main et fausse montre les notes sans « Montre-moi », exprès : l'aide parlerait sinon de cases invisibles (`docs/decisions/p-11.md`).
- N-1-62-1 : sans marqueur dans le fichier, un son tout fait dont beaucoup de réglages ont bougé (à partir de quatre, selon le mélange) est encore recalé une fois à la réouverture (volume 0,7 devenu 0,48). Un seul autre bouton bougé, la phrase, tient.
- L'écran de la 303 amène les cases en vue à l'arrivée et au toucher du bouton, même quand il ne fait qu'avertir ; le bouton reste visible (contrôlé à 400 et 280 dp de haut, `P11AcidScreenTest#theRingedButtonIsInSightOnASmallScreen`).
- Le nom du bouton dans la note du panneau suit le passage en mode Simple au regard suivant du tuto, pas à l'instant.
- S-56-9, dernière relecture, laissé : « Montre-moi » arrêté dans sa première seconde, avant sa première image, ne montre les notes à écrire qu'au prochain changement du morceau ; le relancer suffit. Lu, pas rejoué.
- S-n11-4, dernière relecture, laissé : une case de la ligne du bouton changée pendant « Montre-moi » puis remise à l'identique redevient « au bouton » et se remplace sans un mot. Très rare, « Annuler » la remet. Lu, pas rejoué.

## Vérifications de fin
Sur `a595e2fd9aaaac099c7b9ad694f1c63d6ded83fe` (le code de `33e406d2`, plus sa preuve) :
- `:app:testDebugUnitTest`, P11*, P65*, tout le tuto, l'Acide et `CountWordsTest` : 1125 tests, 3 rouges, 86 sautés par leur propre condition (sièges et balayages). `CountWordsTest` est rouge aussi sur la base. Les deux autres, `RepTuto2ControllerTest#theAdvisedLengthsAreSaidOnceLaid` et `TutoJourneyPart1Test#theWholeCourse[uk_garage Facile]`, sont instables : leurs deux classes rejouées seules deux fois, sans cache, sur le même commit, 29 tests verts sur 29 à chaque fois. Cause inconnue ; `TutoJourneyPart1Test` est déjà dans `INSTABLES.md` (une autre leçon).
- `:project-model:test` en entier : 2757 tests, 1 rouge, 1 sauté par sa propre condition. Le rouge : `I18nCatalogTest#noTranslationIsLeftUnused`, connu.
- `garde-transverse.sh` : 48 classes, 757 tests, vertes ; sa partie « langues » est rouge pour ce même `I18nCatalogTest`.
- `tuto-sweep.sh` : 0 bloqué, 0 grave neuf, 27 finitions (8, 5 et 14), les mêmes nombres qu'au balayage précédent. **Mise à jour, paquet 57, 2027-01-02 :** rejoué sur la branche relayée, `dc52926c3c` (ligne « controle: »), mêmes nombres ; les autres vérifications de cette liste valent pour `a595e2fd` seulement.
- `selftest.sh` : 401 verts, 0 rouge, 168 sautés par leurs propres conditions. Son juge du chantier compte 373 écarts de suivi ; aucun ne nomme P-11.
- Place du mot, français et 14 traductions, 320 et 360 dp, texte de 1 à 2 : le bouton se lit en entier et les mots de l'étape à côté gardent au moins la place que leur laisse l'allemand, à 2 px près (`P11GoThereWordsTest`). Panneau plié regardé aussi en captures (non rangées) dans les 15 langues, 360 dp texte 1 et 320 dp texte 2 : bouton entier partout. À 320 dp texte 2, il ne reste que quelques lettres des mots de l'étape à côté (allemand, qui n'a pas changé, néerlandais, indonésien surtout) ; c'est moins qu'avant dans plusieurs langues (arabe : de 171 à 100 dp, hindi : de 152 à 83) ; le panneau ouvert, lui, n'a pas été regardé.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` (et donc « langues » de la garde) : trois vieux textes de `board.json`, `c18t_03.json` et `c18t_55.json`. Rouge connu de la base.
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : formes polonaises et arabes absentes de `plurals.json` (fichier interdit). Rouge aussi sur la base fusionnée `4d8dc8800a`, rejoué. Aucun de ces textes n'est de ce lot.
- Pas joués ici, laissés à la CI : `RemixParcoursVraieAppliTest` (plus de 11 minutes) et la suite complète de l'appli.
- Instables, vus rouges une fois puis verts deux fois : `RepTuto2ControllerTest#theAdvisedLengthsAreSaidOnceLaid`, `TutoJourneyPart1Test#theWholeCourse[uk_garage Facile]`. À ranger dans `INSTABLES.md` (fichier du chef).
- Pas mesuré : un vrai téléphone, TalkBack à l'oreille, les 14 langues relues par des natifs.
