# P-26 : accueil et cadre de l'appli

Branche `eq/p-26`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `861378368b450c47787161336fe4508c333ad236`.

État : 20 points ; 10 réparés, 1 partiel (V2-213), 6 déjà faits et prouvés (V2-250 sans l'onglet Live en Pro), 3 non pris (cause dans un fichier interdit au lot par sa consigne d'ouverture, ou hors de sa fiche).

tests: P26AcidTileTest, P26AlreadyDoneTest, P26EffectsNameTest, P26EmptyStyleTest, P26LessonLeftTest, P26LoopLeftTest, P26NewPartNamesTest, P26NewRemixTest, P26PadSoundCardTest, P26TakeLineTest, P26WizardGuideTest
controle: tuto-sweep | code testé: 57b2d115ba1cafd0634793a767c2ac731b867b37 | bloqués: 0 | graves neufs: 0
fichiers: app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt, app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/synth/TrackAdd.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/library/P26WizardGuideTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P26EffectsNameTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/P26EmptyStyleTest.kt, app/src/test/java/com/pocketstudio/app/projects/P26NewRemixTest.kt, app/src/test/java/com/pocketstudio/app/record/P26TakeLineTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P26PadSoundCardTest.kt, app/src/test/java/com/pocketstudio/app/session/P26LoopLeftTest.kt, app/src/test/java/com/pocketstudio/app/session/P26NewPartNamesTest.kt, app/src/test/java/com/pocketstudio/app/synth/P26AcidTileTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P26LessonLeftTest.kt, app/src/test/java/com/pocketstudio/app/ui/P26AlreadyDoneTest.kt, docs/audits/ultra/p-26-rapport.md, docs/audits/ultra/p-26-relecture.md, docs/decisions/p-26.md, project-model/src/main/resources/i18n/ar/p_26.json, project-model/src/main/resources/i18n/de/p_26.json, project-model/src/main/resources/i18n/en/p_26.json, project-model/src/main/resources/i18n/es/p_26.json, project-model/src/main/resources/i18n/hi/p_26.json, project-model/src/main/resources/i18n/id/p_26.json, project-model/src/main/resources/i18n/it/p_26.json, project-model/src/main/resources/i18n/ja/p_26.json, project-model/src/main/resources/i18n/ko/p_26.json, project-model/src/main/resources/i18n/nl/p_26.json, project-model/src/main/resources/i18n/pl/p_26.json, project-model/src/main/resources/i18n/pt-BR/p_26.json, project-model/src/main/resources/i18n/tr/p_26.json, project-model/src/main/resources/i18n/zh-CN/p_26.json

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-280 | « J'ouvre les effets de la mélodie et je lis « Pour : Mélodie ». » | tenté |
| C18-rythme-444 | « Je tiens un pad au son importé alors qu'un autre est choisi : ses curseurs règlent bien le pad tenu, et « Importer », « Micro », « .zip », « Dossier », « Découper en tranches » et « Revenir au son… » n'agissent jamais sur l'autre pad. » | tenté |
| V2-015 | « Avant de créer un morceau vide depuis l'accueil, je vois son style et je peux le changer. » | tenté, au premier lancement ; « Nouveau morceau » le montrait déjà |
| V1-086 | « Je touche « Extraire la voix d'une chanson » dans « Nouveau morceau » : un morceau neuf s'ouvre, l'ancien reste intact. » | tenté |
| R-35-bandeau | « En grand texte, pendant ma première prise, je vois toujours la barre et le bouton « Arrêter ». » | tenté |
| V2-202 | « Je quitte la grande vue : ma boucle reste allumée, ou un mot dit qu'elle s'arrête. » | tenté, par le mot |
| V2-238 | « Ma structure est vide : je peux ajouter une intro, un couplet ou un refrain par leur nom. » | tenté |
| V2-357 | « Pendant ma prise, le bandeau ne cache aucun bouton de piste, ou s'en va seul. » | tenté : il part seul après 12 secondes |
| V2-319 | « Je choisis de faire mon premier morceau avec le Guide : l'écran suivant dit que le Guide m'accompagne. » | tenté |
| V1-185 | « Je quitte la leçon pendant l'extrait : le son s'arrête aussitôt sur l'accueil. » | tenté |
| V2-213 | « J'ajoute la piste 303 : Annuler la retire. » | partiel, par le mot : toucher la tuile n'ajoute encore rien ; un texte dessous dit que la piste naît avec ses cases et qu'« Annuler » la retire |
| V2-250 | « Je vois partout que la prise tourne. » | déjà fait, preuve : `P26AlreadyDoneTest#aVoiceTakeShowsOnEveryTabInSimple`, `#aVoiceTakeShowsOnEveryTabInPro` (Sons, Structure, Mix, Plus ; l'onglet Live en Pro n'est pas essayé) |
| V2-320 | « Je change d'onglet : la bulle « Le réglage est ici » disparaît. » | déjà fait, preuve : `C18t43GuideTest#theBubbleWaitsForMeAndGoesWithThePage` |
| V2-436 | « Un avis est affiché : je touche l'onglet « Rythme » et il s'ouvre. » | déjà fait, preuve : `P26AlreadyDoneTest#theRhythmTabOpensUnderANotice` |
| C18-rythme-327 | « Je refais un passage sur un son gelé sans micro autorisé : l'appli dit d'abord pourquoi elle refuse, sans demander le micro. » | déjà fait, preuve : `P26AlreadyDoneTest#aPassageOnAFrozenSoundAsksNoMicrophone` |
| C18-rythme-254 | « Je choisis « Trap (808) » ou « Drill (808) » : en rouvrant la feuille des kits, cette tuile est marquée comme choisie. » | déjà fait, preuve : `C18t65KitTest#theTrapKitChosenIsMarkedInTheSheet`, `#theDrillKitChosenIsMarkedInTheSheet`, `C18t57aAppRootTest#theKitsSheetOfChangerLeSonMarksTheKitInUse` |
| V1-268 | « Le numéro de version est le même partout, et le compte des restants correspond au « 1/11 ». » | déjà fait, preuve : `C18tN9NamesTest#theReleaseHasTheAppsVersionName`, `#thePreviewsNotesSayTheAppsVersionName`, `C18tN5ScrollHintTest#theChipSaysWhatRemainsOutOfEleven`, `VersionUniqueTest` |
| V2-271 | « Je lis dans le texte les mêmes noms que sur les onglets » | non pris : `ui/AppRootSceneInfo.kt`, l. 34, interdit au lot ou hors de sa fiche |
| V1-131 | « Je recommence le tuto : le message nomme le nouveau morceau, celui affiché en haut. » | non pris : `ui/AppRootTutoOpen.kt`, l. 71, interdit au lot ou hors de sa fiche |
| V2-257 | « J'essaie plusieurs sons sans rouvrir la feuille. » | non pris : `ui/AppRootTrackSheet.kt` l. 140, `ui/AppRootSounds.kt` l. 200, 203 et 247, `library/MySoundsOnKeys.kt` l. 33 (absent de la fiche), interdit au lot ou hors de sa fiche |

corrige: V2-280 | gravité: mineur
corrige: C18-rythme-444 | gravité: mineur
corrige: V2-015 | gravité: mineur
corrige: V1-086 | gravité: mineur
corrige: R-35-bandeau | gravité: mineur
corrige: V2-202 | gravité: mineur
corrige: V2-238 | gravité: mineur
corrige: V2-357 | gravité: mineur
corrige: V2-319 | gravité: mineur
corrige: V1-185 | gravité: mineur

## Chemins
chemin: la fenêtre « Effets · … » | test: P26EffectsNameTest#theEffectsWindowNamesTheTrack
chemin: la fiche du son, page Rythme | test: P26PadSoundCardTest#aButtonHeldActsOnItsOwnPad
chemin: accueil du premier lancement | test: P26EmptyStyleTest#theWelcomesEmptySongTakesTheStyleChosen
chemin: Nouveau morceau | test: P26NewRemixTest#theVoiceOfASongIsTakenOutInASongOfItsOwn
chemin: prise qui agrandit la boucle, texte à 200 % | test: P26TakeLineTest#theTakesBarShowsUnderTheLineAtTwoHundredPercent
chemin: la grande vue | test: P26LoopLeftTest#leavingWithTheLoopLitSaysItStops
chemin: Structure, morceau vide | test: P26NewPartNamesTest#anEmptySongTakesAnIntro
chemin: prise qui agrandit la boucle | test: P26TakeLineTest#theLineGoesByItselfDuringTheTake
chemin: l'assistant | test: P26WizardGuideTest#myFirstSongSaysTheGuideComesAlong
chemin: l'accueil, après une leçon | test: P26LessonLeftTest#theExampleStopsAsIGoHome
chemin: « + Piste » | test: P26AcidTileTest#theTileSaysWhenTheTrackComesAndHowItGoes
chemin: la carte « Effets » de la page Sons | test: P26EffectsNameTest#theCardUnderTheSoundNamesTheTrack

## Rouge puis vert
- `bbbdabc288` rouge: a pad card held keeps every button on its own pad (C18-rythme-444, P26PadSoundCardTest#aButtonHeldActsOnItsOwnPad)
- `1a25e9b71a` vert: a pad card held keeps every button on its own pad (C18-rythme-444, P26PadSoundCardTest#aButtonHeldActsOnItsOwnPad)
- `721414505d` rouge: an empty song takes an intro, a verse or a chorus by name (V2-238, P26NewPartNamesTest#anEmptySongTakesAnIntro)
- `d44c0b0e73` vert: an empty song takes an intro, a verse or a chorus by name (V2-238, P26NewPartNamesTest#anEmptySongTakesAnIntro)
- `16678b4129` rouge: the 303 tile says how its track comes and goes (V2-213, P26AcidTileTest#theTileSaysWhenTheTrackComesAndHowItGoes)
- `0e55913a4e` vert: the 303 tile says how its track comes and goes (V2-213, P26AcidTileTest#theTileSaysWhenTheTrackComesAndHowItGoes)
- `c13c5dbb80` rouge: the take line leaves the stop button in sight and goes by itself (R-35-bandeau, V2-357, P26TakeLineTest#theTakesBarShowsUnderTheLineAtTwoHundredPercent)
- `4ca1a38b80` vert: the take line leaves the stop button in sight and goes by itself (R-35-bandeau, V2-357, P26TakeLineTest#theTakesBarShowsUnderTheLineAtTwoHundredPercent)
- `ebdff51f1b` rouge: leaving the big view says that its loop ends (V2-202, P26LoopLeftTest#leavingWithTheLoopLitSaysItStops)
- `4a36c29f74` vert: leaving the big view says that its loop ends (V2-202, P26LoopLeftTest#leavingWithTheLoopLitSaysItStops)
- `a64299c768` rouge: a lesson left falls silent on the home page (V1-185, P26LessonLeftTest#theExampleStopsAsIGoHome)
- `ceadd1792e` vert: a lesson left falls silent on the home page (V1-185, P26LessonLeftTest#theExampleStopsAsIGoHome)
- `6aaf152eda` rouge: the assistant says that the Guide comes along (V2-319, P26WizardGuideTest#myFirstSongSaysTheGuideComesAlong)
- `1106c82748` vert: the assistant says that the Guide comes along (V2-319, P26WizardGuideTest#myFirstSongSaysTheGuideComesAlong)
- `cf3cc8cfae` rouge: a remix started from a new song gets a song of its own (V1-086, P26NewRemixTest#theVoiceOfASongIsTakenOutInASongOfItsOwn)
- `e177cdccb4` vert: a remix started from a new song gets a song of its own (V1-086, P26NewRemixTest#theVoiceOfASongIsTakenOutInASongOfItsOwn)
- `5dad870755` rouge: the empty song of the welcome takes the style chosen there (V2-015, P26EmptyStyleTest#theWelcomesEmptySongTakesTheStyleChosen)
- `4177e3fea1` vert: the empty song of the welcome takes the style chosen there (V2-015, P26EmptyStyleTest#theWelcomesEmptySongTakesTheStyleChosen)
- `2e597cfc02` test: a voice take shows on every tab, a tab opens under a notice, a frozen sound asks no microphone (V2-250, V2-436, C18-rythme-327, P26AlreadyDoneTest)
- `6919030347` docs: red seen for the 9 greens of P-26, and its decisions
- `591f79463d` docs: P-26 report
- `f66fa827ad` rouge: an intro asked for comes first, a name the song has is numbered (V2-238, P26NewPartNamesTest#aNameTheSongHasIsNumbered)
- `f121930fa1` vert: an intro asked for comes first, a name the song has is numbered (V2-238, P26NewPartNamesTest#aNameTheSongHasIsNumbered)
- `59000f325f` rouge: the 303 tile speaks of the first step alone (V2-213, P26AcidTileTest#theTileSaysWhenTheTrackComesAndHowItGoes)
- `faf1d3948a` vert: the 303 tile speaks of the first step alone (V2-213, P26AcidTileTest#theTileSaysWhenTheTrackComesAndHowItGoes)
- `b043f71892` rouge: the whole song is captured on the pad held (C18-rythme-444, P26PadSoundCardTest#theWholeSongIsCapturedOnThePadHeld)
- `2ae85a1d52` vert: the whole song is captured on the pad held (C18-rythme-444, P26PadSoundCardTest#theWholeSongIsCapturedOnThePadHeld)
- `0a106d921b` rouge: the voice of a song can be taken out with no song open (V1-086, P26NewRemixTest#theWayIsThereWithNoSongOpen)
- `6a2e93562d` vert: the voice of a song can be taken out with no song open (V1-086, P26NewRemixTest#theWayIsThereWithNoSongOpen)
- `fff3cb6c74` rouge: the take's line hidden under the big view keeps its time (V2-357, P26TakeLineTest#theLineHiddenUnderTheBigViewKeepsItsTime)
- `b90c186f67` vert: the take's line hidden under the big view keeps its time (V2-357, P26TakeLineTest#theLineHiddenUnderTheBigViewKeepsItsTime)
- `d5fdebda7e` rouge: the lesson's example stops on my projects too (V1-185, P26LessonLeftTest#theExampleStopsAsIOpenMyProjects)
- `cb8438d483` vert: the lesson's example stops on my projects too (V1-185, P26LessonLeftTest#theExampleStopsAsIOpenMyProjects)
- `fac4847db1` test: with no song left the remix makes its own (V1-086, P26NewRemixTest#withNoSongLeftItMakesItsOwn)
- `af40f0d38e` rouge: a second intro follows the first (V2-238, P26NewPartNamesTest#aSecondIntroFollowsTheFirst)
- `7eb45d44bd` vert: a second intro follows the first (V2-238, P26NewPartNamesTest#aSecondIntroFollowsTheFirst)
- `b2190a96c9` rouge: the take's line keeps its time under my projects (V2-357, P26TakeLineTest#theLineHiddenUnderMyProjectsKeepsItsTime)
- `0bb68ab1a3` vert: the take's line keeps its time under my projects (V2-357, P26TakeLineTest#theLineHiddenUnderMyProjectsKeepsItsTime)
- `560d4fc8f6` docs: red seen for the 8 later greens of P-26, and its decisions
- `53cfc9309a` fix: the quotes and the spaces of the P-26 texts in es, it, ja and ko (I18nCatalogTest#dutchAndEnglishWording, KoreanRegisterTest#noSpaceBeforeAParticleAfterASymbol)
- `2dbc06adeb` docs: the report and the decisions of P-26 after its second review
- `5622fbad98` rouge: the effects window says the track's name (V2-280, P26EffectsNameTest#theEffectsWindowNamesTheTrack)
- `4cff07503b` vert: the effects window says the track's name (V2-280, P26EffectsNameTest#theEffectsWindowNamesTheTrack)
- `adc315e043` docs: red seen for V2-280
- `e27cceab21` rouge: the effects card of the sounds page says the track's name (V2-280, P26EffectsNameTest#theCardUnderTheSoundNamesTheTrack)
- `861378368b` vert: the effects card of the sounds page says the track's name (V2-280, P26EffectsNameTest#theCardUnderTheSoundNamesTheTrack)
- `a35f7ed453` docs: red seen for the effects card of V2-280, and its decision
- `c95a833556` docs: the report of P-26 on its last code
- `63024f8d3d` docs: wording of the P-26 report after its last review
- `71b1a7c428` docs: fresh review of P-26

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert, chacune rejouée sur son parent, la classe entière.

## Points laissés, avec la ligne voulue
- **V2-271** (`ui/AppRootSceneInfo.kt`, l. 34) : remplacer « Remplis-la dans Rythme, Acide ou Synthé. » par les onglets du mode : « Rythme ou Clavier » en Simple, « Sons » en Pro ; la fonction `sceneInfo` doit recevoir le mode, et la phrase neuve ses 14 langues.
- **V1-131** (`ui/AppRootTutoOpen.kt`, l. 71) : `if (!fresh) TutoResume.underWay(…).firstOrNull()?.let { … }`, puis, une fois le morceau neuf créé, nommer celui-là.
- **V2-257** (`ui/AppRootTrackSheet.kt` l. 140, `ui/AppRootSounds.kt` l. 200, 203 et 247, `library/MySoundsOnKeys.kt` l. 33 (absent de la fiche)) : `afterPick = {}` (et un `close` vide pour ces choix) : la feuille ne se ferme que par son bouton ; `GestureBudgetTest` (« Changer un son ») attend aujourd'hui le contraire et devra citer cette phrase.

## À savoir
- V1-185 : sous Robolectric l'extrait ne sonne pas vraiment. Le test allume à la main l'état « ça joue » et vérifie que l'accueil l'éteint. Le son lui-même n'a pas été écouté sur un téléphone.
- V2-202 : si la boucle est éteinte pendant que la grande vue est encore ouverte, rien n'est dit, puisque rien n'est perdu en sortant. La boucle de la ligne du temps de Structure (`AppRootTimeline.kt`) n'a pas été touchée.
- V1-086 : `ProjectsActions.remix` (`projects/ProjectsScreen.kt` l. 99, rempli dans `ui/AppRootProjectsPage.kt`) n'a plus de lecteur ; ces fichiers sont hors de la fiche, la ligne morte reste à retirer. Une double touche très rapide sur la ligne n'a pas été essayée.
- V2-357 : sous la bibliothèque ouverte en pleine prise, les 12 secondes de la ligne courent encore ; lu dans le code, pas rejoué, et les autres pages plein écran n'ont pas été passées en revue.
- V2-280 : le nom est donné autour de la fenêtre et de la page Sons, depuis `AppRoot.kt`, car `AppRootEffects.kt` et `AppRootTabNotes.kt` sont interdits au lot. Un pad seul et Pad Live gardent la famille de leur son ; la carte de la 303 dit toujours « Acid 303 », son nom fixe.
- V2-213 : le texte sous la tuile est le même quand la 303 joue déjà ; « la piste apparaît » n'est alors pas exact. Le test lit le texte ; « première case, puis Annuler » n'est pas joué par un test du lot.
- V2-319 : après le choix, « Simple ou Pro ? » passe d'abord sans parler du Guide ; le mot est sur l'assistant qui suit. Le test entre par l'accueil du premier lancement, pas par « Que veux-tu faire ? » ; les deux mènent au même état.
- R-35-bandeau : les lettres de la ligne « boucle passée à 4 mesures » s'arrêtent à 115 %. C'est un choix : plus grandes, elles couvraient « Arrêter ».

## Tests joués
- Les tests P26, et tous ceux de `synth`, `nav` et `mixer`, sur `861378368b`, dernier code du lot : 1710 tests, 0 rouge, 174 sautés.
- `:project-model:test` en entier, sur `53cfc9309a` (rien n'a changé dans ce module depuis) : 2727 tests, 0 rouge, 1 sauté (déjà sauté avant le lot). Le passage d'avant avait montré deux rouges dus au lot (guillemets en espagnol et en italien, espaces en japonais et en coréen), corrigés par ce commit.
- `scripts/bench/garde-transverse.sh`, sur `861378368b` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh`, sur `861378368b` : vert, 401 verts, 0 rouge, 168 sautés.
- P58, P44, P47, P55, P57, P14, captures, langues, et les anciens tests des fichiers touchés, sur le code de `0bb68ab1a3` (ensuite, seules quatre traductions et le nom de la piste dans les effets, V2-280, ont changé) : 1806 tests, 3 rouges, 1024 sautés (les captures par langue, qui ne tournent que dans leur propre passe).

## Ce qui n'est pas vert
- `CountWordsTest#aCountedWordGoesThroughThePluralRule` et `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : rejoués sur la base `731fa005c2`, rouges tous les deux. Ils visent `RvmPackImport.kt:113` et deux phrases de `plurals.json`, hors du lot.
- `RepMotsWholeWordsTest#liveFont` : dans la liste des rouges connus de la base, non rejoué ; il vise « Pads du morceau », dans le Live, que le lot ne touche pas.
- Rien n'a été essayé sur un téléphone.
- Trois captures de référence sont vieilles : `app/screenshots/tour10/mix_pro_360_200_fr.png`, `roll_360_200_de.png` et `roll_360_200_fr.png` se réécrivent autrement quand on joue leurs tests (page Mix, phrase du tuto). Le lot ne touche pas ces endroits ; elles sont remises telles quelles.
