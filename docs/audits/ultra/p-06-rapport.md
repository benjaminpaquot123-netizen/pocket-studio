# P-06 : rapport (enregistrement, MIDI, lexique, retours)

Branche `eq/p-06`, base `942162519b53002aa60ee9340c7997291e07ee53`. Dernier code de l'appli : `3e42aaf805c1b75c6c19cce55c3d044811043e3c`.

État : 19 points de la fiche et un point du chef : 16 tentés, 3 déjà faits, 1 non pris (V2-276, fichier interdit).

## Phrases d'acceptation et état

| Défaut | Phrase | État |
|---|---|---|
| S-10-1 | Texte à 200 % sur un téléphone de 360 dp, je lance une prise : la barre ne grandit pas d'un coup et je peux jouer toutes les touches. | déjà fait |
| V2-240 | Pendant la prise, je lis « Enregistrement » d'un seul tenant. | tenté |
| V2-328 | Sur un appareil sans MIDI, je ne lis plus « Branche ton clavier ». | tenté |
| V2-329 | Je lis à côté du bouton gris pourquoi il ne s'ouvre pas. | tenté |
| V2-168 | Je cherche « tonalité » dans le lexique : je lis sa définition. | tenté |
| V2-180 | Je garde un son à l'onde mélangée : sa carte annonce la même onde que le bouton Onde. | tenté |
| V2-200 | Je regarde le spectre : chaque mot est sous sa zone. | tenté |
| V2-370 | La pastille de capture ne couvre aucun bouton de la barre du bas. | tenté |
| V1-203 | Appli en arabe : le nom de l'écran en tête de la note s'écrit en arabe. | tenté |
| V2-167 | En coréen, chaque mot reste entier à la ligne. | tenté |
| V2-276 | Je glisse depuis la bande vide à côté du bouton « Clavier » et la page défile. | non pris (`SynthScreen.kt`) |
| R-35-130 | À 130 % de police et 130 % d'interface, je lis « Enregistrement » en entier pendant la prise. | tenté |
| S-10-5 | Texte à 130 %, première note : la touche du milieu se voit en entier au-dessus des onglets. | déjà fait |
| S-92-4 | Avec l'interface agrandie, le titre du clavier flottant se lit en entier. | tenté |
| S-barreprise-1 | Écran très étroit (253 dp) : aucun mot de la barre de prise n'est coupé (« Enregistre/ment »). | tenté |
| S-barreprise-2 | Texte à 150 % et nom de partie très long : la barre de prise ne grandit pas après le décompte. | tenté |
| S-barreprise-3 | Au décompte, TalkBack lit « Prêt ? » avant « La prise commence après le décompte. ». | tenté |
| S-t17mix-1 | Je touche « Enregistrer » : les touches et les pas ne descendent pas. | tenté |
| S-16-9 | Je lis le même pourcentage au clavier et au Mix. | déjà fait |
| Point du chef | « Garder », « Refaire » et « Remettre en rythme » se lisent en entier en gros texte. | tenté |

## Rouge puis vert
```
bef4dc307 rouge: the record bar keeps its height, its words whole and « Prêt ? » first (P06BarrePriseTest#theBarKeepsItsHeightFromTheButtonToTheTake)
e6286fa89 rouge: the record bar keeps its height, its words whole and « Prêt ? » first (P06BarrePriseTest#theBarKeepsItsHeightFromTheButtonToTheTake)
74a6d4b1e vert: the record bar keeps its height, its words whole and « Prêt ? » first (P06BarrePriseTest#theBarKeepsItsHeightFromTheButtonToTheTake)
8aad7477e rouge: the glossary knows the key (P06TonaliteTest#lookingForTheKeyFindsItsDefinitionFirst)
c0232fa83 vert: the glossary knows the key (P06TonaliteTest#lookingForTheKeyFindsItsDefinitionFirst)
c44605fa5 rouge: the MIDI page says why it is grey and asks for no keyboard it cannot use (P06MidiTest#withoutMidiNothingAsksToPlugAKeyboard)
af4e04a7c vert: the MIDI page says why it is grey and asks for no keyboard it cannot use (P06MidiTest#withoutMidiNothingAsksToPlugAKeyboard)
bf4861e28 rouge: a sound's card says the wave its button shows (P06OndeTest#theCardSaysTheWaveTheButtonShows)
7f9f04609 vert: a sound's card says the wave its button shows (P06OndeTest#theCardSaysTheWaveTheButtonShows)
f7d080616 rouge: each word of the spectrum is under its zone (P06LegendeTest#eachWordIsUnderItsZone)
59b0e55d1 vert: each word of the spectrum is under its zone (P06LegendeTest#eachWordIsUnderItsZone)
9e4e38ae8 rouge: the capture chip stays above the bar at the bottom (P06PastilleTest#proAt100)
6de1304af vert: the capture chip stays above the bar at the bottom (P06PastilleTest#proAt100)
9b92fccc4 rouge: a note names its screen in the language of the app (P06NoteTest#theNoteNamesItsScreenInTheLanguage)
b0de2d375 vert: a note names its screen in the language of the app (P06NoteTest#theNoteNamesItsScreenInTheLanguage)
cfb2fc411 rouge: Korean words stay whole on the sheet of a take (P06PriseCoreenTest#inBigText)
2139c1df7 vert: Korean words stay whole on the sheet of a take (P06PriseCoreenTest#inBigText)
b509664e2 rouge: the floating keyboard reads its title whole at every size (P06ClavierTest#theFloatingTitleReadsWholeAtEverySizeOfTheInterface)
d4f270f71 vert: the floating keyboard reads its title whole at every size (P06ClavierTest#theFloatingTitleReadsWholeAtEverySizeOfTheInterface)
fdbfbf76a rouge: the spectrum's legend reads whole in big letters (P06LegendeTest#noWordIsCutInTheMixCard)
76fb4a85b vert: the spectrum's legend reads whole in big letters (P06LegendeTest#noWordIsCutInTheMixCard)
0c73145c4 rouge: the take's bar measures the button it replaces (P06BarrePriseTest#aPageOpenedDuringATakeHasTheButtonsHeight, #biggerLettersDuringATakeGiveTheButtonsNewHeight)
9f63115ff vert: the take's bar measures the button it replaces (P06BarrePriseTest#aPageOpenedDuringATakeHasTheButtonsHeight, #biggerLettersDuringATakeGiveTheButtonsNewHeight)
82c2c6bed rouge: the note says the simple mode's words (P06NoteTest#inTheSimpleModeTheNoteSaysTheTabsWord)
3e42aaf80 vert: the note says the simple mode's words (P06NoteTest#inTheSimpleModeTheNoteSaysTheTabsWord)
```
- La barre de prise a deux commits rouges de suite : le premier test était incomplet, le second le complète ; le vert suit le second.
- Preuves : `rouges-constates/<sha du vert>/`, une par commit vert. Les rouges ont été joués dans l'arbre de travail avant la correction de leur sujet, au contenu exact du commit rouge. Les `vert.xml` ont été joués sur l'arbre qui portait toutes les corrections du moment, pas sur chaque commit vert seul.
- Les trois derniers couples (légende en gros texte, hauteur de la barre pendant une prise, note en mode simple) viennent de la première relecture.

## Déjà fait (test vert d'emblée)
- S-10-1 : `P06BarrePriseTest#inHugeTextTheTakeStartsWithoutMovingTheKeys`.
- S-10-5 : `P06ClavierTest#afterTheFirstNoteInBigTextTheMiddleKeyIsWholeAboveTheTabs`.
- S-16-9 : `P06ClavierTest#thePercentAtTheKeysIsTheMixOne` ; fait par c18t-92 (`C18t92NoteLengthTest`).

## Point laissé, avec la ligne voulue
- **V2-276, non pris.** Mesuré en Pro, 392 × 852 dp : glisser de 140 px depuis 12 points de la bande du bouton « Clavier » déplace la page de 0 px ; le même geste sur la page, de 108 px. Cause : `FloatingKeyboard` est posé sous la page dans la `Column` de `SynthScreen.kt` (l. 334), hors de tout défilement. En Simple, ce bouton n'est pas sur la page. Lignes voulues dans `SynthScreen.kt` :
  - sortir au-dessus de la `Column` (l. 334) les deux états de défilement : `val page = rememberScrollState()` (l. 505) et celui de la page des notes (l. 338), nommé `notesPage` ;
  - à l'appel `FloatingKeyboard(...)` (l. 578) : `modifier = Modifier.scrollable(if (notes != null && showNotes) notesPage else page, Orientation.Vertical, reverseDirection = true)`.

  Ces lignes ont été essayées sur une maquette de test non commitée : 0 px sans elles, la page défile dans les deux sens avec elles. Pas essayées dans l'écran réel.

## Anciens tests et textes changés
- `C18t10LegendeTest` attendait une seule ligne « Graves  ·  Médiums  ·  Aigus » ; remplacé par la phrase V2-200 (« chaque mot est sous sa zone »). La clé est retirée des 14 `audio.json`.
- Quatre clés neuves dans les 14 `p_06.json`.

## Vérifications
- Sur le dernier code du lot (`3e42aaf80`) : `*P06*`, les 28 anciennes classes de la barre de prise, celles du spectre et des retours, et les classes de captures (Learn, LyingSheets, BugReport) : 573 tests, 0 rouge. `CaptureMatrix*` : 471 tests, 0 rouge.
- Sur `8d2ec06ab`, avant les trois derniers couples : les anciennes classes des autres fichiers touchés (MIDI, clavier flottant, Pad Live, sons, tuto), 0 rouge. Pas toutes rejouées ensuite : les trois derniers couples ne touchent que le spectre, la barre de prise et la note.
- `:project-model:test` en entier, rejoué sur la tête `6438b7ebc` : 2595 tests, 0 rouge.
- `P06LexiqueTest`, la recherche « tonalité » sur la page elle-même, ajouté après la correction : 1 test vert sur la tête, rouge sur `8aad7477e` (parent du vert `c0232fa83`) : « The component with TestTag = 'glossary_word_key' is not displayed! ».
- Garde transverse : VERT (48 classes, 757 tests).
- Self-test : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés, les sièges).
- Captures regardées : barre de prise (repos, décompte, prise, prise finie) à 336 dp en texte 100 et 200 %, à 253 dp en 200 % ; spectre à 100, 130 et 200 % ; page MIDI sans MIDI ; clavier flottant ; pastille ; prise en coréen. Non commitées.

## Corrigé après la première relecture
Première relecture sur `8d2ec06ab` : 0 bloquant, 0 grave.
- En gros texte, un mot de la légende du spectre dépassait sa part (défaut entré avec V2-200) ; `P06LegendeTest#noWordIsCutInTheMixCard` le garde, en 14 langues.
- Page ouverte ou lettres changées pendant une prise : la barre n'avait pas la hauteur du bouton ; deux tests de `P06BarrePriseTest`.
- En mode simple, la note nommait l'écran avec le mot du mode Pro ; `P06NoteTest#inTheSimpleModeTheNoteSaysTheTabsWord`.
- Les tests de la barre jouent maintenant les 14 langues.

## À savoir
- Barre de prise : en gros texte ou sur un écran étroit, les petites lignes descendent jusqu'à la moitié de leur taille (vers 11 dp) et un nom de partie trop long n'est dit qu'à TalkBack. C'est le prix d'une barre qui ne bouge pas (`docs/decisions/p-06.md`).
- La pastille de capture couvre maintenant la ligne « Guide », au-dessus de la barre du bas.
- Captures suivies par git à refaire par le paquet, non commitées ici : `record_bar`, `record_states`, `c01_rythme_record_bar`, `c01_clavier_take`, `padlive_take`, `floating_keyboard`, `learn_midi*`, `bug_*`, `take_sheet`, le spectre, et leurs versions `scale130` et `tablet`.

## Vu en passant, hors du lot
- Pastille de capture à 200 % de texte et 130 % d'interface : « Va sur l'écran à montrer » se réduit à « V … » et la croix ✕ (`bug_capture_cancel`) est écrasée hors de vue. Hérité (`CaptureChipContent`, `BugReportSheet.kt`), hors des phrases de la fiche.

## Pour le portail
tests: *P06*
fichiers: app/src/main/java/com/pocketstudio/app/analysis/AnalysisViews.kt, app/src/main/java/com/pocketstudio/app/midi/ControllerUi.kt, app/src/main/java/com/pocketstudio/app/midi/KnobHintUi.kt, app/src/main/java/com/pocketstudio/app/midi/MidiScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/main/java/com/pocketstudio/app/report/BugReportSheet.kt, app/src/main/java/com/pocketstudio/app/retours/RetoursUi.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundLooks.kt, app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt, app/src/test/java/com/pocketstudio/app/analysis/C18t10LegendeTest.kt, app/src/test/java/com/pocketstudio/app/analysis/P06LegendeTest.kt, app/src/test/java/com/pocketstudio/app/learn/P06LexiqueTest.kt, app/src/test/java/com/pocketstudio/app/midi/P06MidiTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P06PriseCoreenTest.kt, app/src/test/java/com/pocketstudio/app/record/P06BarrePriseTest.kt, app/src/test/java/com/pocketstudio/app/report/P06PastilleTest.kt, app/src/test/java/com/pocketstudio/app/retours/P06NoteTest.kt, app/src/test/java/com/pocketstudio/app/sounds/P06OndeTest.kt, app/src/test/java/com/pocketstudio/app/synth/P06ClavierTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/learn/SoundGlossary.kt, project-model/src/main/resources/i18n/ar/audio.json, project-model/src/main/resources/i18n/ar/p_06.json, project-model/src/main/resources/i18n/de/audio.json, project-model/src/main/resources/i18n/de/p_06.json, project-model/src/main/resources/i18n/en/audio.json, project-model/src/main/resources/i18n/en/p_06.json, project-model/src/main/resources/i18n/es/audio.json, project-model/src/main/resources/i18n/es/p_06.json, project-model/src/main/resources/i18n/hi/audio.json, project-model/src/main/resources/i18n/hi/p_06.json, project-model/src/main/resources/i18n/id/audio.json, project-model/src/main/resources/i18n/id/p_06.json, project-model/src/main/resources/i18n/it/audio.json, project-model/src/main/resources/i18n/it/p_06.json, project-model/src/main/resources/i18n/ja/audio.json, project-model/src/main/resources/i18n/ja/p_06.json, project-model/src/main/resources/i18n/ko/audio.json, project-model/src/main/resources/i18n/ko/p_06.json, project-model/src/main/resources/i18n/nl/audio.json, project-model/src/main/resources/i18n/nl/p_06.json, project-model/src/main/resources/i18n/pl/audio.json, project-model/src/main/resources/i18n/pl/p_06.json, project-model/src/main/resources/i18n/pt-BR/audio.json, project-model/src/main/resources/i18n/pt-BR/p_06.json, project-model/src/main/resources/i18n/tr/audio.json, project-model/src/main/resources/i18n/tr/p_06.json, project-model/src/main/resources/i18n/zh-CN/audio.json, project-model/src/main/resources/i18n/zh-CN/p_06.json, project-model/src/test/kotlin/com/pocketstudio/model/learn/P06TonaliteTest.kt, docs/decisions/p-06.md, docs/audits/ultra/p-06-rapport.md, docs/audits/ultra/p-06-relecture.md, docs/audits/ultra/rouges-constates/
chemin: Barre de prise, texte 200 % sur 360 dp | test: P06BarrePriseTest#inHugeTextTheTakeStartsWithoutMovingTheKeys
chemin: Barre de prise | test: P06BarrePriseTest#theTakesTitleReadsInOnePiece
chemin: Page MIDI, appareil sans MIDI | test: P06MidiTest#withoutMidiNothingAsksToPlugAKeyboard
chemin: Page MIDI, bouton gris | test: P06MidiTest#theGreyButtonSaysWhyAndTheLitOneDoesNot
chemin: Lexique, recherche « tonalité » | test: P06LexiqueTest#typingTheKeyShowsItsDefinitionWhole
chemin: Sons, carte d'un son gardé | test: P06OndeTest#theCardSaysTheWaveTheButtonShows
chemin: Mix, spectre | test: P06LegendeTest#eachWordIsUnderItsZone
chemin: Capture d'un bug, pastille | test: P06PastilleTest#proAt100
chemin: Retours, « Écrire une note » | test: P06NoteTest#theNoteNamesItsScreenInTheLanguage
chemin: Pad Live, feuille de la prise en coréen | test: P06PriseCoreenTest#inBigText
chemin: Barre de prise, police et interface à 130 % | test: P06BarrePriseTest#theTakesTitleReadsWholeAt130And130
chemin: Clavier, première note, texte 130 % | test: P06ClavierTest#afterTheFirstNoteInBigTextTheMiddleKeyIsWholeAboveTheTabs
chemin: Clavier flottant, interface agrandie | test: P06ClavierTest#theFloatingTitleReadsWholeAtEverySizeOfTheInterface
chemin: Barre de prise, écran de 253 dp | test: P06BarrePriseTest#onAVeryNarrowScreenNoWordIsCut
chemin: Barre de prise, nom de partie très long | test: P06BarrePriseTest#aVeryLongPartNameDoesNotGrowTheBar
chemin: Décompte avec TalkBack | test: P06BarrePriseTest#talkBackSaysReadyBeforeTheSentence
chemin: Barre de prise, du bouton à la prise | test: P06BarrePriseTest#theBarKeepsItsHeightFromTheButtonToTheTake
chemin: Clavier et Mix, pourcentage | test: P06ClavierTest#thePercentAtTheKeysIsTheMixOne
chemin: Prise finie, gros texte | test: P06BarrePriseTest#theThreeWaysOnReadWholeInHugeText
chemin: Mix, spectre en gros texte | test: P06LegendeTest#noWordIsCutInTheMixCard
chemin: Page ouverte pendant une prise | test: P06BarrePriseTest#aPageOpenedDuringATakeHasTheButtonsHeight
chemin: Taille des lettres changée pendant une prise | test: P06BarrePriseTest#biggerLettersDuringATakeGiveTheButtonsNewHeight
chemin: Retours, note en mode simple | test: P06NoteTest#inTheSimpleModeTheNoteSaysTheTabsWord
corrige: V2-240 | gravité: mineur
corrige: V2-328 | gravité: mineur
corrige: V2-329 | gravité: mineur
corrige: V2-168 | gravité: mineur
corrige: V2-180 | gravité: mineur
corrige: V2-200 | gravité: mineur
corrige: V2-370 | gravité: mineur
corrige: V1-203 | gravité: mineur
corrige: V2-167 | gravité: mineur
corrige: R-35-130 | gravité: mineur
corrige: S-92-4 | gravité: mineur
corrige: S-barreprise-1 | gravité: mineur
corrige: S-barreprise-2 | gravité: mineur
corrige: S-barreprise-3 | gravité: mineur
corrige: S-t17mix-1 | gravité: mineur

« corrige: » est le mot que lit le portail : ces points sont tentés, un testeur neuf doit les constater.
