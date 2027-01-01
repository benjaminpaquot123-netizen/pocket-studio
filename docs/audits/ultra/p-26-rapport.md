# P-26 : accueil et cadre de l'appli

Branche `eq/p-26`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `4177e3fea13fc47d281b05d9625d2a329574e78f`.

État : 20 points ; 10 réparés (dont 1 partiel, V2-213), 6 déjà faits et prouvés, 4 non pris (cause dans un fichier interdit au lot).

tests: P26AcidTileTest, P26AlreadyDoneTest, P26EmptyStyleTest, P26LessonLeftTest, P26LoopLeftTest, P26NewPartNamesTest, P26NewRemixTest, P26PadSoundCardTest, P26TakeLineTest, P26WizardGuideTest
fichiers: app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt, app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/synth/TrackAdd.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/library/P26WizardGuideTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/P26EmptyStyleTest.kt, app/src/test/java/com/pocketstudio/app/projects/P26NewRemixTest.kt, app/src/test/java/com/pocketstudio/app/record/P26TakeLineTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P26PadSoundCardTest.kt, app/src/test/java/com/pocketstudio/app/session/P26LoopLeftTest.kt, app/src/test/java/com/pocketstudio/app/session/P26NewPartNamesTest.kt, app/src/test/java/com/pocketstudio/app/synth/P26AcidTileTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P26LessonLeftTest.kt, app/src/test/java/com/pocketstudio/app/ui/P26AlreadyDoneTest.kt, docs/decisions/p-26.md, project-model/src/main/resources/i18n/ar/p_26.json, project-model/src/main/resources/i18n/de/p_26.json, project-model/src/main/resources/i18n/en/p_26.json, project-model/src/main/resources/i18n/es/p_26.json, project-model/src/main/resources/i18n/hi/p_26.json, project-model/src/main/resources/i18n/id/p_26.json, project-model/src/main/resources/i18n/it/p_26.json, project-model/src/main/resources/i18n/ja/p_26.json, project-model/src/main/resources/i18n/ko/p_26.json, project-model/src/main/resources/i18n/nl/p_26.json, project-model/src/main/resources/i18n/pl/p_26.json, project-model/src/main/resources/i18n/pt-BR/p_26.json, project-model/src/main/resources/i18n/tr/p_26.json, project-model/src/main/resources/i18n/zh-CN/p_26.json, docs/audits/ultra/p-26-rapport.md, docs/audits/ultra/p-26-relecture.md

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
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
| V2-271 | « Je lis dans le texte les mêmes noms que sur les onglets » | non pris : `ui/AppRootSceneInfo.kt`, l. 34, interdit ou hors de la fiche |
| V2-280 | « J'ouvre les effets de la mélodie et je lis « Pour : Mélodie ». » | non pris : `ui/AppRootEffects.kt`, l. 66-67, interdit ou hors de la fiche |
| V1-131 | « Je recommence le tuto : le message nomme le nouveau morceau, celui affiché en haut. » | non pris : `ui/AppRootTutoOpen.kt`, l. 71, interdit ou hors de la fiche |
| V2-257 | « J'essaie plusieurs sons sans rouvrir la feuille. » | non pris : `ui/AppRootTrackSheet.kt` l. 140, `ui/AppRootSounds.kt` l. 200, 203 et 247, `library/MySoundsOnKeys.kt` l. 33, interdit ou hors de la fiche |

corrige: C18-rythme-444 | gravité: mineur
corrige: V2-015 | gravité: mineur
corrige: V1-086 | gravité: mineur
corrige: R-35-bandeau | gravité: mineur
corrige: V2-202 | gravité: mineur
corrige: V2-238 | gravité: mineur
corrige: V2-357 | gravité: mineur
corrige: V2-319 | gravité: mineur
corrige: V1-185 | gravité: mineur
corrige: V2-213 | gravité: mineur

## Chemins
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

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert, chacune rejouée sur son parent, la classe entière.

## Points laissés, avec la ligne voulue
- **V2-271** (`ui/AppRootSceneInfo.kt`, l. 34) : remplacer « Remplis-la dans Rythme, Acide ou Synthé. » par les onglets du mode : « Rythme ou Clavier » en Simple, « Sons » en Pro ; la fonction `sceneInfo` doit recevoir le mode, et la phrase neuve ses 14 langues.
- **V2-280** (`ui/AppRootEffects.kt`, l. 66-67) : ajouter `com.pocketstudio.app.mixer.LocalFxTrackName provides name` au `CompositionLocalProvider` qui entoure `EffectsBox`, comme `Console.kt` l. 519.
- **V1-131** (`ui/AppRootTutoOpen.kt`, l. 71) : `if (!fresh) TutoResume.underWay(…).firstOrNull()?.let { … }`, puis, une fois le morceau neuf créé, nommer celui-là.
- **V2-257** (`ui/AppRootTrackSheet.kt` l. 140, `ui/AppRootSounds.kt` l. 200, 203 et 247, `library/MySoundsOnKeys.kt` l. 33) : `afterPick = {}` (et un `close` vide pour ces choix) : la feuille ne se ferme que par son bouton ; `GestureBudgetTest` (« Changer un son ») attend aujourd'hui le contraire et devra citer cette phrase.

## À savoir
- V1-185 : sous Robolectric l'extrait ne sonne pas vraiment. Le test allume à la main l'état « ça joue » et vérifie que l'accueil l'éteint. Le son lui-même n'a pas été écouté sur un téléphone.
- V2-280 : la fiche plaçait la cause dans `AppRoot.kt` ; depuis le découpage, l'appel est dans `AppRootEffects.kt`.
- R-35-bandeau : les lettres de la ligne « boucle passée à 4 mesures » s'arrêtent à 115 %. C'est un choix : plus grandes, elles couvraient « Arrêter ».

