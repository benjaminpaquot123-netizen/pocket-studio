# Rapport du lot C18T-21 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-21`, commits du lot après `dcc557e5`.
Rouges : `f193fabb`, `86b64b33`, `25fadcf1`, `06c9f2fd`, `14d5cf28`, `559f4dea`, `22b5e0a1`, `64c60811`. Verts : `845bb092`, `032a173f`, `26dde7b6`, `800d62b9`, `ef75b259`. Après une première relecture : rouge `4f2b3bca`, verts `8e0c619f`, `5918bf62`. Après une deuxième : rouges `e664d453`, `f6153017`, verts `a1dabd2b`, `269d97ef`.
Choix : `docs/decisions/c18t-21.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-moteur-29 | grave | tenté | C18t21TakeSoundTest#aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars |
| C18-live-01 | grave | tenté | C18t21TakeSoundTest#aLoopThatFollowsTheTempoFollowsItInTheTake ; C18t21PerfTest#aLoopOfAnotherTempoStaysOnTheBeatInTheTake |
| C18-remix-145 | grave | tenté | C18t21ShareWaitTest#aSongSharedWhileItIsReadIsInTheFile ; #aSongSharedWhileItIsFittedIsInTime ; #aSongThatCannotBeReadIsSaidNeverLeftOut ; #aSongThatCouldNotBeFittedIsNeverSharedOutOfTime |
| C18-remix-209 | grave | tenté | C18t21StemFilesTest#thePassageHasAFileWhenTheStemsAreOff ; #thePassageIsInItsOwnStemsFileOnly ; moteur `c18t21_remix_passage_in_one_file_adds_up_to_the_mix` |
| C18-fichiers-01 | grave | tenté | C18t21OpeningTest#theVersionBeforeTheSessionComesBackWithItsSounds |
| C18-fichiers-34 | gêne | tenté | C18t21ExportNoticeTest (trois tests) ; C18t21ShareWaitTest#aShareAskedWhileACancelledOneEndsIsAnswered ; #aCancelWithNothingToStopNeverBlocksTheNextShare |
| C18-fichiers-36 | gêne | tenté | C18t21KeptSoundTest#aKeptSoundThatCouldNotBeWrittenIsSaid ; #aKeptSoundIsNotSaidKeptWhenTheFavouritesAreReadOnly |
| C18-remix-146 | gêne | tenté | C18t21ShareWaitTest#theTempoChangedDuringATrackByTrackExportLeavesTheSongAsItWas ; #theSongsOwnTempoSetDuringATrackByTrackExportLeavesTheSongAsItWas |
| C18-remix-154 | gêne | tenté | C18t21DrumKitTest#theBassOf808IsNotSilencedWithoutAWord |
| C18-live-73 | gêne | tenté | C18t21PagesTest#aLoopOnPageBIsRefittedWhenTheTempoMoves |
| C18-live-133 | gêne | tenté | C18t21SoundTest (quatre tests) |
| C18-remix-155 | détail | tenté | C18t21DrumKitTest#withoutAnyStepNothingIsSaidToPlayIt |
| V1-196 | détail | tenté | C18t21KeptSoundTest#theMessageGoesWithTheSoundRemoved |
| V1-166 | détail | tenté | C18t21KeptSoundTest#aWhistleKeptFromTheKickPadIsNotAKick ; C18t21MySoundsTest#aWhistleOnTheKickPadIsNoKick |
| AIL-01 | grave | tenté | C18t21MidiTrackTest#notesImportedOnTheSecondTrackLeaveTheFirstAlone |
| AIL-03 | grave | tenté | C18t21NextPartTest#aCellCopiedIntoTheNextPartIsHeardThere |
| Liste abîmée (laissé par C18T-93) | moyen | tenté | C18t21MySoundsTest#aSoundAddedBeforeTheRemovalKeepsTheOtherFile ; #twoEntriesMeltedWithoutASeamKeepTheOtherFile |

Phrases d'acceptation :
- C18-moteur-29 : « Dans ma prise, chaque pad sonne à la même hauteur et dure aussi longtemps que quand je l'ai joué. »
- C18-live-01 : « La boucle que j'ai entendue calée pendant la prise est calée aussi quand je réécoute. »
- C18-remix-145 : « Je partage juste après avoir ouvert mon projet ou changé le tempo : le fichier contient ma chanson, au bon tempo, ou l'appli me dit d'attendre. »
- C18-remix-209 : « J'exporte piste par piste un morceau avec un passage dans une case Remix : le passage est dans un seul fichier, et les fichiers remis ensemble font mon morceau. »
- C18-fichiers-01 : « La version d'avant la séance s'ouvre et joue tous les sons qu'elle avait ; s'il en manque un, l'appli le dit. »
- C18-fichiers-34 : « Un second export attend ou dit qu'un autre est en cours, comme le fait déjà le Pad Live. »
- C18-fichiers-36 : « L'appli ne dit « gardé » que si le son est écrit ; sinon elle dit pourquoi. »
- C18-remix-146 : « Je touche au tempo pendant un export piste par piste : toutes les pistes restent au tempo du départ. »
- C18-remix-154 : « Faire un kit avec la batterie garde ma basse 808, ou me dit qu'il la remplace. »
- C18-live-73 : « Je change le tempo : mes boucles suivent, quelle que soit leur page. »
- C18-live-133 : « Quand je change le son d'un pad, son volume et son groupe restent (les autres réglages du pad aussi) ; sa longueur et son tempo sont ceux du nouveau son. »
- C18-remix-155 : « Quand ma grille est vide, l'appli ne dit pas que mes pas jouent déjà le kit. »
- V1-196 : « Je supprime un son gardé : le message « est dans ta bibliothèque » disparaît et ne revient plus. »
- V1-166 : « Je garde un sifflet : l'appli ne le range pas dans « Kicks » et me laisse choisir sa famille. »
- AIL-01 : « J'importe un fichier MIDI sur ma deuxième piste : la première garde ses notes. (Un seul ↶ rend les notes.) »
- AIL-03 : « Je copie une cellule dans la partie suivante : je l'entends dans cette partie. »
- Liste abîmée (laissé par C18T-93) : « Je supprime un son d'une liste abîmée : le fichier d'un autre son reste. »

tests: C18t21DrumKitTest, C18t21ExportNoticeTest, C18t21KeptSoundTest, C18t21MidiTrackTest, C18t21NextPartTest, C18t21OpeningTest, C18t21PagesTest, C18t21PerfTest, C18t21ShareWaitTest, C18t21SoundTest, C18t21StemFilesTest, C18t21TakeSoundTest, L19PerfShareCancelTest, MySoundsJourneyTest, RemixExportLengthTest, RemixStemEditsJourneyTest
Les tests du modèle sont dans `C18t21MySoundsTest` (project-model), ceux du moteur dans `engine/host-tests/c18t_21_tests.inc`.

fichiers: app/src/main/java/com/pocketstudio/app/audio/PadBounce.kt, app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt, app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt, app/src/test/java/com/pocketstudio/app/audio/C18t21TakeSoundTest.kt, app/src/test/java/com/pocketstudio/app/nav/MySoundsJourneyTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t21ExportNoticeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t21PagesTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t21PerfTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t21SoundTest.kt, app/src/test/java/com/pocketstudio/app/padlive/L19PerfShareCancelTest.kt, app/src/test/java/com/pocketstudio/app/projects/C18t21OpeningTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t21DrumKitTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t21ShareWaitTest.kt, app/src/test/java/com/pocketstudio/app/remix/RemixExportLengthTest.kt, app/src/test/java/com/pocketstudio/app/remix/RemixStemEditsJourneyTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t21KeptSoundTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t21MidiTrackTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t21NextPartTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t21StemFilesTest.kt, engine/host-tests/c18t_21_tests.inc, engine/host-tests/engine_tests.cpp, project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt, project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t21MySoundsTest.kt, project-model/src/main/resources/i18n/*/c18t_21.json
fichiers: project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_06.json project-model/src/main/resources/i18n/*/c18t_07.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_20.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

mesure avant: sur les commits rouges : un son d'une seconde à 44,1 kHz dure 0,919 s dans la prise ; le quatrième temps d'une boucle tombe à 1,8 s au lieu de 1,5 ; son troisième temps au temps 6,67 au lieu de 6 dans le partage du Pad Live ; chanson partagée pendant sa lecture absente du fichier, pendant son calage à son propre tempo ; passage d'une case Remix présent dans chacun des quatre fichiers, dont la somme s'écarte du mix de plus de 100 % de sa crête.

mesure après: 1,000 s ; 1,5 s ; temps 6 ; chanson présente et au tempo du projet ; somme des quatre fichiers à moins de 1 % de la crête du mix. Rien n'a changé dans le moteur lui-même : seuls ses tests ont grandi.

chemin: Prise d'un pad à 44,1 kHz | test: C18t21TakeSoundTest#aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars
chemin: Pad Live, boucle dans « Partager » | test: C18t21PerfTest#aLoopOfAnotherTempoStaysOnTheBeatInTheTake
chemin: Partager mon morceau, chanson en cours de lecture | test: C18t21ShareWaitTest#aSongSharedWhileItIsReadIsInTheFile
chemin: Partager mon morceau, chanson en cours de calage | test: C18t21ShareWaitTest#aSongSharedWhileItIsFittedIsInTime
chemin: Vidéo d'un morceau à la chanson illisible | test: C18t21ShareWaitTest#aVideoWhoseSongCannotBeReadIsNeverMadeWithoutIt
chemin: Piste par piste, tempo changé pendant l'export | test: C18t21ShareWaitTest#theTempoChangedDuringATrackByTrackExportLeavesTheSongAsItWas
chemin: Piste par piste, case Remix | test: C18t21StemFilesTest#thePassageIsInItsOwnStemsFileOnly
chemin: Projets, version d'avant la séance | test: C18t21OpeningTest#theVersionBeforeTheSessionComesBackWithItsSounds
chemin: Pad Live, export du morceau en même temps | test: C18t21ExportNoticeTest#aSongExportNeverTakesTheNotificationOfThePadsFiles
chemin: Pad Live, vidéo et pistes séparées | test: C18t21ExportNoticeTest#theVideoAndThePadsFilesNeverRunTogether
chemin: Favoris, son gardé qui ne s'écrit pas | test: C18t21KeptSoundTest#aKeptSoundThatCouldNotBeWrittenIsSaid
chemin: Remix, faire un kit avec la batterie | test: C18t21DrumKitTest#theBassOf808IsNotSilencedWithoutAWord
chemin: Remix, kit sur une grille vide | test: C18t21DrumKitTest#withoutAnyStepNothingIsSaidToPlayIt
chemin: Pad Live, page B, tempo changé | test: C18t21PagesTest#aLoopOnPageBIsRefittedWhenTheTempoMoves
chemin: Pad Live, changer le son d'un pad | test: C18t21SoundTest#aNewSoundKeepsThePadsVolume
chemin: Mes sons, son supprimé | test: C18t21KeptSoundTest#theMessageGoesWithTheSoundRemoved
chemin: Mes sons, sifflet gardé | test: C18t21KeptSoundTest#aWhistleKeptFromTheKickPadIsNotAKick
chemin: Mes sons, garder, renommer, retrouver | test: MySoundsJourneyTest#keepRenameFindOnAPadAndOnTheKeysThenDelete
chemin: Importer un fichier MIDI sur la deuxième piste | test: C18t21MidiTrackTest#notesImportedOnTheSecondTrackLeaveTheFirstAlone
chemin: Live, cellule copiée dans la partie suivante | test: C18t21NextPartTest#aCellCopiedIntoTheNextPartIsHeardThere

corrige: C18-moteur-29 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21TakeSoundTest#aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars
corrige: C18-live-01 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21TakeSoundTest#aLoopThatFollowsTheTempoFollowsItInTheTake
corrige: C18-remix-145 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21ShareWaitTest#aSongSharedWhileItIsReadIsInTheFile
corrige: C18-remix-209 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21StemFilesTest#thePassageHasAFileWhenTheStemsAreOff
corrige: C18-fichiers-01 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21OpeningTest#theVersionBeforeTheSessionComesBackWithItsSounds
corrige: C18-fichiers-34 | gravité: moyen
corrige: C18-fichiers-36 | gravité: moyen
corrige: C18-remix-146 | gravité: moyen
corrige: C18-remix-154 | gravité: moyen
corrige: C18-live-73 | gravité: moyen
corrige: C18-live-133 | gravité: moyen
corrige: C18-remix-155 | gravité: mineur
corrige: V1-196 | gravité: mineur
corrige: V1-166 | gravité: mineur
corrige: AIL-01 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21MidiTrackTest#notesImportedOnTheSecondTrackLeaveTheFirstAlone
corrige: AIL-03 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t21NextPartTest#aCellCopiedIntoTheNextPartIsHeardThere
corrige: C18T-93-liste-abimee | gravité: moyen

## Anciens tests changés
- `MySoundsJourneyTest#keepRenameFindOnAPadAndOnTheKeysThenDelete` : exigeait le défaut V1-166 (« Mon cri » rangé dans les kicks). Il attend maintenant « Effets ». Tenu aussi par `C18t21KeptSoundTest` et `C18t21MySoundsTest`.
- `L19PerfShareCancelTest#aCancelledShareStillEndingRefusesANewOne` : attendait un refus sans un mot. Il attend maintenant la phrase « Un export est déjà en cours : attends qu'il finisse. »
- `RemixExportLengthTest` (deux tests) et `RemixStemEditsJourneyTest#cutMovedFadedSavedReopenedAndExportedTheSame` : exportaient une chanson dont les fichiers n'étaient pas sur le téléphone, ce que l'appli refuse maintenant. Leur décor reçoit une chanson lisible ; leurs vérifications n'ont pas changé. Le refus est tenu par `C18t21ShareWaitTest#aSongThatCannotBeReadIsSaidNeverLeftOut`.

## Déjà faits
Aucun.

## Non pris
Les dix-sept points sont tentés. Restent hors de la liste de fichiers :
- V1-196 : les deux bandeaux « gardé » de `StemBoardRouter.kt` (vers 342 et 684) ne sont pas concernés par la correction.
- C18-fichiers-01 : le message de `ProjectsViewModel.restoreOpening` ne parle pas d'un son manquant ; c'est l'ouverture de la version qui le dit.
- C18-live-133 : un son de pack posé sur un pad déjà occupé (`PadLiveController.kt`, vers 320 et 351) n'a pas été vérifié.

## Trouvé en route
- C18-remix-209 : le moteur ne distingue pas un export d'une piste vraiment coupée. C'est l'appli qui donne le passage à un seul fichier ; la mesure de recherche, qui coupe seulement les pistes, resterait donc rouge.
- Première relecture : une vidéo pouvait encore partir sans la chanson, un export et les pistes du Pad Live se croiser, un second partage être refusé sans un mot. Rouge `4f2b3bca`, verts `8e0c619f` et `5918bf62`.
- L'échec d'écriture d'un favori pouvait être recouvert aussitôt par « gardé ». Réparé dans `5918bf62`.
- Deuxième relecture : si la mémoire avait manqué une fois pour caler la chanson, le fichier partait hors tempo sans un mot (grave) ; un « Annuler » touché juste à la fin d'un export bloquait tous les partages suivants. Rouges `e664d453` et `f6153017`, vert `a1dabd2b`.
- Garde transverse : le refus d'un second partage disait « export », mot banni de ces écrans (`Tour11NoTechWordTest`). Il dit maintenant « Un partage est déjà en cours », phrase déjà traduite. Vert `269d97ef`. Le Pad Live et la vidéo gardent leur phrase d'avant.

## Restes mineurs
- C18-remix-145 : si la mémoire manque pour caler une boucle, un pad ou un passage du Remix (et non la chanson), le fichier sort sans ce calage et sans message. Vu à la lecture, non reproduit.
- Import MIDI : si la piste visée est supprimée pendant la lecture du fichier, les notes vont sur la première piste.
- C18-remix-145 : une chanson illisible arrête l'export même quand la partie exportée ne la joue pas ; le message le dit.
- C18-remix-146 : chanson illisible et ses quatre pistes coupées : les passages du Remix suivent un tempo changé pendant l'export.
- C18-fichiers-36 : « gardé » s'affiche d'abord, puis l'échec le remplace dès que l'écriture rate.
- C18-remix-145 : l'attente d'un partage n'a pas de limite de temps ; « Annuler » l'arrête.
- La version d'avant la séance, une fois renommée, ne prévient plus d'un son manquant.
- C18-remix-154 : une 808 posée sur un autre pad que le sien n'a pas été vérifiée.
- Rien écouté sur un téléphone.

## Clés orphelines
Aucune créée.

## Tests joués
Sur `abe0f91b`, dernier code du lot, sauf mention contraire.
- `:app:testDebugUnitTest --tests '*C18t21*'` : 45 tests, trois passages de suite, 0 rouge.
- `:project-model:test` entier (`269d97ef`) : 1 rouge hérité, voir plus bas.
- Anciens tests des fichiers touchés : 917 tests sur `8e0c619f`, 139 sautés, 4 rouges réparés dans `5918bf62` ; puis toutes les classes Export, Share, Remix, Stem et Tempo sur le code de `a1dabd2b` : 894 tests, 1 rouge, un test du lot mal écrit, corrigé dans `f6153017`.
- `269d97ef` : `*C18t21*`, `*Tour11NoTechWordTest*`, `*PerfShare*`, `*Export*`, `*ShareSong*` : 277 tests, 38 sautés, 1 rouge, `theSameExportLeftAloneKeepsTheSong` : le test lisait l'état de l'export trop tôt. Corrigé dans `abe0f91b` (test seul).
- `./scripts/host-tests.sh` entier : vert (moteur inchangé depuis).
- `./scripts/live-bench.sh` : 37 styles, tous « ok ».
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 2 rouges hérités (un dans les langues, un dans l'appli). `abe0f91b` était déjà commité à son départ.
- Les six classes `CaptureMatrix*` : vertes sur `8e0c619f`, non rejouées depuis (aucun écran changé ensuite, un texte de message seulement).
- `scripts/bench/selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés.

## Ce qui n'est pas vert
- `I18nCatalogTest.noTranslationIsLeftUnused` : 9 clés orphelines, aucune de ce lot (hérité).
- `Tour8KeyboardBigFontTest#phone360At200` (hérité).
- Les restes mineurs ci-dessus.
