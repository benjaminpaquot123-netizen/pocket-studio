# Lot P-41 : sons gardés, banques, contrôleur MIDI (rapport)

Branche `eq/p-41`, partie de dd0573e048 ; l'intégration (textes seuls) fusionnée avant la relecture. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés (14) : S-10-4, S-10-2, S-81-5, S-82-4, S-21-5, S-88-2, S-n3-6, S-40-3, S-n8-6, S-82-3, S-89-4, S-07-5, N-1-75-1, N-87-2. Pour chacun, un test rouge commité avant la correction.
- Déjà faits (2), tests verts d'emblée : S-80-1 et S-62-1.
- Déjà fait en partie (1) : S-76-1 (le panneau des vrais instruments ; pas la page des packs).
- Non pris (2) : S-77-1 et S-44-3 : la cause est dans un fichier hors de la liste du lot. Lignes voulues plus bas.
- Choix et retours arrière : `docs/decisions/p-41.md`.

## Ce que l'utilisateur voit, et le test

| Défaut | Maintenant | Test |
|---|---|---|
| S-10-4 | la question « Jeter ce son ? » ou « Supprimer le modèle ? » reste quand le téléphone tourne ; elle part avec son sujet | `P41GenerateTest#theQuestionBeforeThrowingASoundStaysAsITurnThePhone`, `#theQuestionBeforeRemovingTheModelStaysAsITurnThePhone`, `#theQuestionStaysWhenTheTurnMakesTwoPanes` |
| S-10-2 | « Annuler » affiche tout de suite « Annulation… » | `P41GenerateTest#annulerIsSeenToBeHeardDuringTheCheck`, `#annulerIsSeenToBeHeardDuringTheMaking` |
| S-81-5 | une banque quittée pendant un export, ou encore en ouverture quand le morceau se ferme, rend sa mémoire | `P41BanquesTest#aBankLeftDuringAnExportGivesItsMemoryBackAfterIt`, `#aBankStillOpeningAsTheSongClosesGivesItsMemoryBack` |
| S-82-4 | une banque refusée est dite une fois à chaque ouverture du projet | `P41BanquesTest#aBankTooBigForTheMemoryIsSaidOnce`, `#aBankThatWouldNotOpenIsSaidOnce` |
| S-21-5 | « gardé » ne se lit qu'après l'écriture, et ne couvre pas un message paru entre-temps | `P41SonsGardesTest#aSoundThatCouldNotBeWrittenIsNeverSaidKept`, `#aWordSaidMeanwhileIsNotCoveredByKept`, `#aSoundReplacedThatCouldNotBeWrittenIsNeverSaidKept`, `#theSecondOfTwoSoundsKeptQuicklyIsToldToo`, `#aKept303SoundTakenOutIsSaidAtOnce` |
| S-n3-6 | un enregistrement interrompu n'est plus annoncé comme son perdu | `P41SonsGardesTest#aTakeCutShortIsNotAKeptSoundOfAListReadInPart`, `#aTakeCutShortIsNotAKeptSoundOnceTheListIsWrittenAgain` |
| S-88-2 | l'import nomme les sons coupés | `P41PackTest#thePackSaysWhichSoundsWereCut` |
| N-87-2 | l'import arrêté dit combien de sons ne sont pas sur les pads | `P41PackTest#anImportStoppedSaysHowManySoundsDidNotGoIn`, `#theSoundsWithoutAPadAreCountedWithThem` |
| S-40-3 | relâcher le bouton appris ne joue rien | `P41MidiTest#theLearntPadLetGoPlaysNothing`, `#aNoteHeldBeforeEndsEvenPressedAgainToBeLearnt` |
| S-n8-6 | panoramique ou réverbe déjà mis ailleurs : pas en double, sur aucune page | `P41MidiTest#aKnobAlreadyOnPanOrReverbIsNotOfferedTwice`, `#noPageOffersPanOrReverbTwice`, `#aChoiceOfAnotherTrackMakesNoSettingTwice` |
| S-82-3 | « Annuler » panneau ouvert : la liste relit la banque de l'instrument revenu | `P41InstrumentTest#theBankOfTheInstrumentBackIsAskedFor` |
| S-89-4 | toucher le moteur déjà allumé ne rechoisit rien | `P41InstrumentTest#theEngineAlreadyOnIsNoNewChoice` |
| N-1-75-1 | le temps de glisse revient après la fermeture de l'appli, jamais celui d'un autre projet ; même éteinte par « Annuler » | `P41InstrumentTest#theGlideTimeOfThisProjectComesBackAfterTheAppWasClosed`, `#aGlideSwitchedOffByUndoComesBackAtTheTimeISet`, `#theGlideTimeOfAnotherProjectNeverComes` |
| S-07-5 | la copie ou le .zip qui part sans une pièce ou une prise le dit | `P41CopieTest#aCopyThatLeavesWithoutThePieceSaysSo`, `#aZipThatLeavesWithoutThePieceSaysSo`, `#aPieceThatLandsBeforeTheCopyIsMadeIsNotSaidMissing` |

## Déjà faits, avec la preuve

- S-80-1 : `P41MidiTest#theFirstKeyLetGoIsTheOnlyOneToStop`, `#theLastKeyLetGoIsTheOnlyOneToStop`, `#twoKeysOnOneNoteTheNoteSoundsUntilTheLastOneGoes`, `#allNotesOffEndsBothKeysOfOneNote` (le clavier débranché, réparé par 7cae48d93c). Reste, vu à la lecture par le lot 80 et non rejoué ici (code du Live interdit) : dans une prise Live, une case enregistrée ou « Garder », deux touches ramenées à la même note comptent pour une.
- S-62-1 : `P41MidiTest#theDecayKnobMovesTheDecayOfTheSoundIPlay`, `#noDecayKnobForASoundThatDoesNotHearIt`.
- S-76-1, panneau des vrais instruments : anciens tests `C18tN10InstrumentsTest#offlineIsSaidEvenWithTheListReadBefore`, `#offlineIsSaidWhenTheNetworkWentAwaySinceTheList`.

## Non pris, avec la ligne voulue

- **S-77-1**, `midi/AutoKnobsVm.kt`, action `ControllerAction.Stop` (l. 332) : hors de la page Pad Live, le mot « Arrêt » dépend de `playing` seul. Ligne voulue pour la branche `else` : `{ val pads = <des pads du Live sonnent> ; vm.stop(); if (playing || pads) tr("Arrêt") else null }`, la valeur lue avant `vm.stop()` par `padsSoundingNow()` (corps dans `rhythm/RvmLivePads.kt`, l. 130).
- **S-44-3**, `onboarding/LaunchChoice.kt`, `LaunchScreen` (l. 385-390) : la fiche visait la page « Nouveau projet », qui n'a pas de carte de cours ; le défaut est sur l'accueil. Mesuré en 360 × 780, cours commencé : 102 dp visibles sur les 114 de la carte Remix ; 114 sur 114 sans cours. Il manque 12 dp : quand `ui.tuto != null`, mettre `16.dp` au lieu de `28.dp` à la marge verticale (ou l'espacement à `12.dp` au lieu de `16.dp`).
- **S-76-1, page des packs**, `library/LibraryScreen.kt`, branche `is IndexState.Ready` (vers la ligne 557) : `index.offline` n'y est pas lu. Quand il est vrai, dire sous le titre que la liste n'est pas à jour faute de réseau.

## Ancien test changé

- `KeptSoundTest#aKeptSoundComesBackWithItsEffectsNamedAndNeverTwice` lisait « gardé » avant la fin de l'écriture. Il attend maintenant le mot, à cause de la phrase de S-21-5 : « Je garde un son et l'écriture rate : je ne lis pas « gardé » d'abord. » Rien d'autre n'y change.

## Limites

- S-07-5 : pour la copie, la phrase passe dans une bulle, au-dessus de « Mes projets », puis reste sur la ligne de messages du studio ; pour le .zip, dans la bulle et la liste de ce qui manque. La ligne verte « Copie faite… » reste telle quelle : `ProjectsViewModel.kt` est hors du lot.
- N-1-75-1 : le temps d'une glisse éteinte est gardé sur le téléphone, pas dans le projet : une copie du projet ne l'a pas, et supprimer le projet n'efface pas ce petit nombre.
- S-82-4 : un projet fermé puis rouvert redit la banque refusée, une fois.
- N-1-75-1 : « Annuler » en plusieurs pas passe aussi par les temps de glisse essayés entre-temps ; c'est voulu.
- S-10-2 : le travail lui-même ne s'arrête pas plus vite qu'avant.
- Les phrases neuves (14 langues) n'ont pas été relues par des natifs. Rien n'a été vu sur un téléphone.

## Contrôles

Sur `19adf5478e` (depuis, seulement des textes de l'intégration, le rapport et la relecture) :

- Tests ciblés du lot et des voisins : 238 tests, 0 rouge, 0 sauté.
- Garde transverse : verte (48 classes, 757 tests).
- Self-test du banc : sorti à 0, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, aucun saut refusé.
- `:project-model:test` en entier : joué plus tôt, sur `8e4e97b296` : 2466 tests, 0 rouge, 1 sauté. Le code du module n'a pas changé depuis dans ce lot ; pas rejoué sur la tête finale.
- Captures de l'écran de génération, regardées en entier et non commitées : « Création du son… 40 % » et « Annulation… » sont à la même place, avec la même barre ; le bouton « Annuler » disparaît, rien ne se décale. Le panneau d'instrument n'a pas changé de mise en page.
- Relectures : quatre, chacune par un lecteur neuf. Les trois premières ont trouvé des défauts moyens ou mineurs, corrigés avec un test rouge avant, sauf ceux dits plus haut ; la dernière est dans `p-41-relecture.md`.

## Fichier hors de la liste

- Le commit `23b6c9c8a9` (zones de textes p_41 à p_68, dans `I18n.kt` et des catalogues vides) est repris tel quel de `eq/p-zones`, à la demande du chef. Il entre avec ce lot.

tests: --tests '*P41*' --tests '*KeptSoundTest' --tests '*T1804PageNamedTest' --tests '*C18t07CopiePendantPriseTest' --tests '*C18t02PassageFermeTest' --tests '*TakeVaultTest'

fichiers: app/src/main/java/com/pocketstudio/app/export/SaveProjectZip.kt, app/src/main/java/com/pocketstudio/app/generate/GenerateScreen.kt, app/src/main/java/com/pocketstudio/app/generate/GenerateViewModel.kt, app/src/main/java/com/pocketstudio/app/instruments/InstrumentPanel.kt, app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt, app/src/main/java/com/pocketstudio/app/library/MySoundLibrary.kt, app/src/main/java/com/pocketstudio/app/midi/KnobPages.kt, app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptSounds.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPackImport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSoundBanks.kt, app/src/test/java/com/pocketstudio/app/P41CopieTest.kt, app/src/test/java/com/pocketstudio/app/P41SonsGardesTest.kt, app/src/test/java/com/pocketstudio/app/generate/P41GenerateTest.kt, app/src/test/java/com/pocketstudio/app/instruments/P41InstrumentTest.kt, app/src/test/java/com/pocketstudio/app/midi/P41MidiTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/KeptSoundTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P41BanquesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P41PackTest.kt, docs/decisions/p-41.md, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/ar/p_41.json, project-model/src/main/resources/i18n/de/p_41.json, project-model/src/main/resources/i18n/en/p_41.json, project-model/src/main/resources/i18n/es/p_41.json, project-model/src/main/resources/i18n/hi/p_41.json, project-model/src/main/resources/i18n/id/p_41.json, project-model/src/main/resources/i18n/it/p_41.json, project-model/src/main/resources/i18n/ja/p_41.json, project-model/src/main/resources/i18n/ko/p_41.json, project-model/src/main/resources/i18n/nl/p_41.json, project-model/src/main/resources/i18n/pl/p_41.json, project-model/src/main/resources/i18n/pt-BR/p_41.json, project-model/src/main/resources/i18n/tr/p_41.json, project-model/src/main/resources/i18n/zh-CN/p_41.json, docs/audits/ultra/p-41-rapport.md, docs/audits/ultra/p-41-relecture.md

chemin: génération, « Jeter ce son » | test: P41GenerateTest#theQuestionBeforeThrowingASoundStaysAsITurnThePhone
chemin: génération, « Supprimer le modèle » | test: P41GenerateTest#theQuestionBeforeRemovingTheModelStaysAsITurnThePhone
chemin: génération, téléphone couché en deux volets | test: P41GenerateTest#theQuestionStaysWhenTheTurnMakesTwoPanes
chemin: génération, « Annuler » pendant la vérification | test: P41GenerateTest#annulerIsSeenToBeHeardDuringTheCheck
chemin: génération, « Annuler » pendant la fabrication | test: P41GenerateTest#annulerIsSeenToBeHeardDuringTheMaking
chemin: morceau, banque quittée pendant un export | test: P41BanquesTest#aBankLeftDuringAnExportGivesItsMemoryBackAfterIt
chemin: morceau fermé, banque en ouverture | test: P41BanquesTest#aBankStillOpeningAsTheSongClosesGivesItsMemoryBack
chemin: morceau, banque trop lourde | test: P41BanquesTest#aBankTooBigForTheMemoryIsSaidOnce
chemin: morceau, banque qui ne s'ouvre pas | test: P41BanquesTest#aBankThatWouldNotOpenIsSaidOnce
chemin: synthé, garder un son | test: P41SonsGardesTest#aSoundThatCouldNotBeWrittenIsNeverSaidKept
chemin: mes sons, liste lue en partie | test: P41SonsGardesTest#aTakeCutShortIsNotAKeptSoundOfAListReadInPart
chemin: batterie, import d'un pack, sons coupés | test: P41PackTest#thePackSaysWhichSoundsWereCut
chemin: batterie, import d'un pack arrêté | test: P41PackTest#anImportStoppedSaysHowManySoundsDidNotGoIn
chemin: contrôleur, apprentissage d'un pad | test: P41MidiTest#theLearntPadLetGoPlaysNothing
chemin: contrôleur, gros boutons du synthé | test: P41MidiTest#aKnobAlreadyOnPanOrReverbIsNotOfferedTwice
chemin: panneau d'instrument, « Annuler » | test: P41InstrumentTest#theBankOfTheInstrumentBackIsAskedFor
chemin: panneau d'instrument, moteurs | test: P41InstrumentTest#theEngineAlreadyOnIsNoNewChoice
chemin: panneau d'instrument, glisse d'un 808 | test: P41InstrumentTest#theGlideTimeOfThisProjectComesBackAfterTheAppWasClosed
chemin: accueil, copie d'un projet | test: P41CopieTest#aCopyThatLeavesWithoutThePieceSaysSo
chemin: partage, envoi du .zip | test: P41CopieTest#aZipThatLeavesWithoutThePieceSaysSo

corrige: S-10-4 | gravité: mineur
corrige: S-10-2 | gravité: mineur
corrige: S-81-5 | gravité: mineur
corrige: S-82-4 | gravité: mineur
corrige: S-21-5 | gravité: mineur
corrige: S-88-2 | gravité: mineur
corrige: S-n3-6 | gravité: mineur
corrige: S-40-3 | gravité: mineur
corrige: S-n8-6 | gravité: mineur
corrige: S-82-3 | gravité: mineur
corrige: S-89-4 | gravité: mineur
corrige: S-07-5 | gravité: mineur
corrige: N-1-75-1 | gravité: mineur
corrige: N-87-2 | gravité: mineur
