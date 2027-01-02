# P-06 : relecture neuve

relu : a9508f04cec92309176a7cde90341da8acc4f8d3

Relecture par des sous-agents qui n'ont rien écrit du lot, en lecture seule (aucun test lancé par eux) : le lot sur `8d2ec06ab`, puis, par un relecteur neuf, le lot entier avec les corrections de la première relecture sur `e2a19d46f7c893bc3c24a25f7528ac0564406dfc`, puis le rapport sur `6438b7ebc`, puis le test `P06LexiqueTest` et le rapport jusqu'à la tête ci-dessus (aucun code de l'appli).

## Trouvés et réglés
1. Moyen : en gros texte, les mots de la légende du spectre se coupaient (espagnol, portugais, allemand…), et le test ne le voyait pas. Réglé par `76fb4a85b`.
2. Mineur : une page ouverte pendant une prise, ou des lettres agrandies pendant une prise, gardaient une hauteur de barre fausse. Réglé par `9f63115ff`.
3. Mineur : en mode simple, la note disait le nom du mode Pro. Réglé par `3e42aaf80`.
4. Mineur : des tests ne parcouraient pas les 14 langues. Élargis.
5. Mineur : rien ne prouvait que `:project-model:test` avait joué les textes du dernier commit. Rejoué en entier sur `6438b7ebc` par le correcteur (rien de `project-model` n'a changé depuis) : 2595 tests, 0 rouge.

## Ouverts
- Mineur : pendant la seule image où la barre se mesure (page ouverte ou lettres changées pendant une prise), le décompte et le « ? » de la copie invisible gardent leur clic (`RecordBar.kt:192` et `:195`). Un toucher pile à cet instant peut avancer le décompte d'un cran. La prise n'est pas touchée. Lu dans le code, non rejoué.
- Mineur : `P06OndeTest` recopie la formule du bouton Onde au lieu de lire l'écran (`SynthScreen.kt`, interdit au lot). Les deux concordent aujourd'hui.
- Mineur : à très petite largeur, les petites lignes de la barre descendent vers 11 dp, et le nom de partie coupé n'est entier que pour TalkBack. Choix noté dans `docs/decisions/p-06.md`.
- Les captures de référence des écrans touchés sont à refaire.
- V2-276 n'est pas pris : sa ligne est dans `SynthScreen.kt`. La cause et les numéros de ligne donnés dans le rapport ont été contrôlés.
- `P06LexiqueTest` ne joue que le français, à 360 dp et texte à 100 %, la page seule.
- Non contrôlé par le relecteur : le sha joué par chaque journal, le rendu réel (aucune capture regardée par lui), la traduction polonaise de « tonalité », les totaux 573 et 471 du rapport (journaux sans total, XML remplacés depuis).

## Rouges constatés
Rejoués par le correcteur, chaque commit parent sorti pour de bon, la classe entière jouée. Mêmes échecs que dans `rouges-constates/`.

rouge constaté : 74a6d4b1eb89de13bb5874c425bd0d28ca95e429 : rejoué sur e6286fa899b1eab14312a71c21caaf094346e973 : P06BarrePriseTest, 7 rouge(s) : #theThreeWaysOnReadWholeInHugeText, #onAVeryNarrowScreenNoWordIsCut, #aVeryLongPartNameDoesNotGrowTheBar, #theTakesTitleReadsWholeAt130And130, #theTakesTitleReadsInOnePiece, #theBarKeepsItsHeightFromTheButtonToTheTake, #talkBackSaysReadyBeforeTheSentence ; vu sur le premier : « 36: KEYS 253 dp × 1.3, strength null: « Garder » is cut inside a word KEYS 253 dp × 1.3, strength null: « Remettre en rythme » is »
rouge constaté : c0232fa83c490b284b42ac62b6c325bf2b9e081d : rejoué sur 8aad7477ea5db475bfae3ada351621be0724be2c : P06TonaliteTest, 2 rouge(s) : #itsExampleIsOneTuneInTwoKeys, #lookingForTheKeyFindsItsDefinitionFirst ; vu sur le premier : « Collection contains no element matching the predicate. »
rouge constaté : af4e04a7cd18f3fd0fd19d292ba2a6931c9c0546 : rejoué sur c44605fa5ed51ee327e9bd9160c6e1aa57bf7656 : P06MidiTest, 2 rouge(s) : #withoutMidiNothingAsksToPlugAKeyboard, #theGreyButtonSaysWhyAndTheLitOneDoesNot ; vu sur le premier : « still said without MIDI expected:<[]> but was:<[Aucun contrôleur branché. Branche ton clavier en USB : il est reconnu tout seul.]> »
rouge constaté : 7f9f04609d61a45cef903f542aef7ad17c1f068c : rejoué sur bf4861e28e551b17f69c59b0795849d70607aded : P06OndeTest, 1 rouge(s) : #theCardSaysTheWaveTheButtonShows ; vu sur le premier : « drawn at 0.25 expected:<Saw> but was:<Square> »
rouge constaté : 59b0e55d15db8d568680924c659b5aba55f623e4 : rejoué sur f7d080616d8ec60df77326b95c4b6036aeeebd65 : P06LegendeTest, 1 rouge(s) : #eachWordIsUnderItsZone ; vu sur le premier : « 135: FR × 1.0: « Graves » is written 0 times on its own FR × 1.0: « Médiums » is written 0 times on its own FR × 1.0: « Aigus » is »
rouge constaté : 6de1304af1c925aeaad808a0a18ea1a7320e35ca : rejoué sur 9e4e38ae8c6492aa2a8999aa324b8005cf8cae12 : P06PastilleTest, 7 rouge(s) : #simpleAt100, #simpleAt130, #proAt100, #proAt130, #proInHugeText, #simpleInHugeText, #simpleInBigText ; vu sur le premier : « simple true, interface 1.0, text 1.0: the chip ends at 1368 px, the bar starts at 1304.0 »
rouge constaté : b0de2d3750b83d13b1a3824109057e489111bc31 : rejoué sur 9b92fccc4aa942fe8f273e8b7d99c095ace52651 : P06NoteTest, 1 rouge(s) : #theNoteNamesItsScreenInTheLanguage ; vu sur le premier : « 109: FR: « Acid 303 » is not there for Acide FR: « Synthé » is not there for Synthe FR: « Partager » is not there for Envoyer EN: »
rouge constaté : 2139c1df793d9dc7d2d616d90e264fa87139fedc : rejoué sur cfb2fc4111bfa165fc17683600e616dce55da5a4 : P06PriseCoreenTest, 4 rouge(s) : #inBigText, #inHugeTextAndABigInterface, #inHugeText, #at130 ; vu sur le premier : « 1: the sheet: « 어디에 둘까요? 곡 템포로 반복돼요. » is cut inside a word »
rouge constaté : d4f270f71f9e3deea027d8aa598f073bc72627d7 : rejoué sur b509664e2e5e5eb724483e019c4e5b58c4df7d53 : P06ClavierTest, 1 rouge(s) : #theFloatingTitleReadsWholeAtEverySizeOfTheInterface ; vu sur le premier : « 116: FR × 1.05, 320 dp: «   Clavier » takes 2 lines FR × 1.05, 320 dp: «   Pads d'accords » takes 3 lines EN × 1.05, 320 dp: «   K »
rouge constaté : 76fb4a85b9df3fa3bfa0c9c6731438baf2ea2de2 : rejoué sur fdbfbf76aa3070f76f3e6a8a576ee4f5b4566578 : P06LegendeTest, 1 rouge(s) : #noWordIsCutInTheMixCard ; vu sur le premier : « 30: ES, 328 dp × 2.0: « Agudos » needs 197.5 px and has 157 PT_BR, 328 dp × 2.0: « Agudos » needs 197.5 px and has 157 DE, 328 dp »
rouge constaté : 9f63115ff1dcba2c61976fa2b67d88564d581418 : rejoué sur 0c73145c47058d67875b98aebd3f3b486c55963f : P06BarrePriseTest, 2 rouge(s) : #biggerLettersDuringATakeGiveTheButtonsNewHeight, #aPageOpenedDuringATakeHasTheButtonsHeight ; vu sur le premier : « 10: 253 dp, × 1.0 then × 2.0: 56.0 dp in the take, 135.0 after 253 dp, × 1.3 then × 2.0: 56.0 dp in the take, 135.0 after 253 dp, »
rouge constaté : 3e42aaf805c1b75c6c19cce55c3d044811043e3c : rejoué sur 82c2c6bed6521404c1d12ea75c2e996c60a3c413 : P06NoteTest, 1 rouge(s) : #inTheSimpleModeTheNoteSaysTheTabsWord ; vu sur le premier : « 45: FR: « Mon morceau » is not there for Morceau FR: « Clavier » is not there for Clavier FR: « Mix » is not there for Mix EN: « M »

Verdict : 0 bloquant, 0 grave
