# Rapport du lot C18T-82 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-82`, partie d'`eq/c18t-81` (`5e5765ab3`), têtes de 22, 44, 50, 32, 33, 74, n1 et n2 fusionnées (`34fc6bc42`, puis leurs textes ajoutés depuis).
Rouges `9bf446170`, `8245f40c6`, `86c884ccf`, `68ee74477`, témoins `eb426cb87`, vert `18d457e57`. Après la première relecture : rouge `12f4ee693`, vert `82b63e58a`. Après la deuxième : rouge `a39acbed0`, vert `b1c9f0fb2`. Intégration fusionnée en `54c21a5a0` (hors de l'appli).
Choix : `docs/decisions/c18t-82.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-355 | grave | tenté | C18t82OctaveTest#aLowNoteWrittenIsHeardInTheOctaveTheProjectKeeps ; #aLayersOctaveIsHeardAsTheProjectKeepsIt ; #aLowCellCopiedElsewhereIsHeardInTheOctaveTheProjectKeeps |
| C18-rythme-50 | gêne | tenté | C18t82BanksTest#tryingAgainAfterALackOfMemoryDoesNotDownloadAgain |
| C18-rythme-51 | gêne | tenté | C18t82BanksTest#aBankChosenWhileAnotherOpensShowsItsOwnState |
| C18-rythme-52 | gêne | tenté | C18t82BanksTest#theBankShownIsTheOneTheTrackPlays |
| C18-rythme-65 | gêne | déjà fait | C18t82PadToKeysTest#aPadSentToTheKeyboardLandsOnTheTrackShownAtTheTouch |
| C18-rythme-104 | gêne | tenté | C18t82InstrumentsTest#theOtherTrackDeletedTheRefusedInstrumentPlays ; #theOtherTrackBackOnTheSynthTheRefusedInstrumentPlays ; #theOtherTrackOnABankInstrumentTheRefusedInstrumentPlays ; #theOtherTrackOnASoundTheRefusedInstrumentPlays ; C18t82ChangeOfMindTest#theInstrumentRefusedWhileTheOtherIsReadPlaysOnceItsTrackLeavesIt ; #theInstrumentRefusedWhileTheOtherIsReadPlaysWhenThatOneCannotBeRead ; #aRefusalIsSaidOnce |
| C18-rythme-152 | gêne | tenté | C18t82ChosenSoundsTest#aPlaitsSoundTakesThePianosPlace |
| C18-rythme-354 | gêne | tenté | C18t82PlaitsGainTest#aModelTappedAfterThePluckedBassDoesNotKeepItsCorrection ; #theSameModelTappedAgainKeepsItsCorrection |
| C18-rythme-356 | gêne | tenté | C18t82OctaveTest#an808ChosenInAnEmptyPartKeepsTheChordsOfTheOther |
| C18-rythme-131 | détail | tenté | C18t82KeptSoundsTest#aKeptPlaitsSoundIsHeardWhenTouched |
| C18-rythme-133 | détail | tenté | C18t82KeptSoundsTest#aTrackPutOnThe808LosesTheOldSoundsName ; #aTrackNamedByAPianoSinceLeftTakesTheNextSoundsName |
| C18-rythme-134 | détail | tenté | C18t82InstrumentsTest#anInstrumentThatCannotBeReadIsSaid ; #aPackWhoseDescriptionIsDamagedIsSaid |
| C18-rythme-169 | détail | tenté | C18t82RealInstrumentsTest#aTrackNamedByADeletedKeptSoundTakesTheNameOfItsNewSound ; C18t82KeptSoundsTest#aDeletedKeptSoundsNameIsStillTheAppsAfterReopening |
| C18-rythme-170 | détail | tenté | C18t82RealInstrumentsTest#aDamagedBankIsSaidWhenTheProjectOpens |
| C18-rythme-309 | détail | tenté | C18t82ChangeOfMindTest#theInstrumentChosenWhileAnotherIsReadPlays |
| AIL-18 | gêne | déjà fait | C18t82ImportTest#anImportedSoundGoesOnTheTrackItWasAskedFor |
| reste a du lot 81 | gêne | tenté | C18t82DuringExportTest#anInstrumentStillBeingReadThenChangedIsInTheFile |
| reste b du lot 81 | gêne | tenté | C18t82DuringExportTest#aBigInstrumentChosenDuringTheExportIsReadAfterIt |

Phrases d'acceptation :
- C18-rythme-355 : « Le son entendu en écrivant mes notes est celui que je retrouve après ■, à la réouverture et dans l'export. »
- C18-rythme-50 : « Après un manque de mémoire, « Réessayer » rouvre la banque déjà là, sans la retélécharger. »
- C18-rythme-51 : « Chaque banque montre son propre état, même choisie pendant qu'une autre s'ouvre. »
- C18-rythme-52 : « Le panneau montre la banque de l'instrument que joue la piste choisie. »
- C18-rythme-65 : « « Jouer ce sample au clavier » pose le son sur la piste montrée au moment du toucher, même si j'en change ensuite. »
- C18-rythme-104 : « Quand je retire un instrument comme le message le demande, l'instrument refusé se met à jouer et le message ne revient pas. »
- C18-rythme-152 : « Le son que je touche est celui que j'entends, même si la piste jouait un instrument de banque. »
- C18-rythme-354 : « Le même modèle Plaits sonne aussi fort quel que soit le son choisi juste avant. »
- C18-rythme-356 : « Une 808 posée sur une piste qui a des accords, dans n'importe quelle partie, garde tous les sons des accords. »
- C18-rythme-131 : « À l'arrêt, toucher un son Plaits gardé le fait entendre, comme les autres. »
- C18-rythme-133 : « Une piste nommée par l'appli prend le nom de son nouveau son, 808 comprise ; un nom que j'ai tapé reste. »
- C18-rythme-134 : « Quand un instrument ne peut pas être lu, l'appli le dit et propose de le reprendre. »
- C18-rythme-169 : « Une piste nommée par l'appli prend le nom de son nouveau son, même si l'ancien son gardé est supprimé. »
- C18-rythme-170 : « À l'ouverture du morceau, l'appli dit que la bibliothèque est abîmée et propose de la reprendre. »
- C18-rythme-309 : « Si je change d'avis pendant « Préparation… », c'est le dernier instrument choisi qui joue, dès que le premier est lâché. »
- AIL-18 : « J'importe un son pour une piste et je passe à une autre pendant la lecture du fichier : il va sur la première. »
- reste a du lot 81 : « Un instrument encore en chargement au départ de l'export, puis changé, est entendu dans le fichier. »
- reste b du lot 81 : « Un gros instrument choisi pendant l'export se charge quand l'export est fini. »

tests: C18t82BanksTest, C18t82ChangeOfMindTest, C18t82ChosenSoundsTest, C18t82DuringExportTest, C18t82ImportTest, C18t82InstrumentsTest, C18t82KeptSoundsTest, C18t82OctaveTest, C18t82PadToKeysTest, C18t82PlaitsGainTest, C18t82RealInstrumentsTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t82RealInstrumentsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82BanksTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82ChangeOfMindTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82ChosenSoundsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82DuringExportTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82ImportTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82InstrumentsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82KeptSoundsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82OctaveTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82PadToKeysTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t82PlaitsGainTest.kt, docs/audits/ultra/c18t-82-rapport.md, docs/audits/ultra/c18t-82-relecture.md, docs/decisions/c18t-82.md, project-model/src/main/resources/i18n/ar/c18t_82.json, project-model/src/main/resources/i18n/de/c18t_82.json, project-model/src/main/resources/i18n/en/c18t_82.json, project-model/src/main/resources/i18n/es/c18t_82.json, project-model/src/main/resources/i18n/hi/c18t_82.json, project-model/src/main/resources/i18n/id/c18t_82.json, project-model/src/main/resources/i18n/it/c18t_82.json, project-model/src/main/resources/i18n/ja/c18t_82.json, project-model/src/main/resources/i18n/ko/c18t_82.json, project-model/src/main/resources/i18n/nl/c18t_82.json, project-model/src/main/resources/i18n/pl/c18t_82.json, project-model/src/main/resources/i18n/pt-BR/c18t_82.json, project-model/src/main/resources/i18n/tr/c18t_82.json, project-model/src/main/resources/i18n/zh-CN/c18t_82.json

fichiers apportés: tout autre fichier de la branche vient de ses fusions (têtes d'autres lots, intégration) ; aucun commit du lot ne l'écrit.

mesure avant: sur les commits rouges, 14 des 15 défauts et les deux restes échouent à leur test ; les témoins sont verts.

mesure après: sur `b1c9f0fb2`, les 43 tests C18t82 sont verts.

chemin: Clavier, note grave écrite sur un sample | test: C18t82OctaveTest#aLowNoteWrittenIsHeardInTheOctaveTheProjectKeeps
chemin: Instruments, « Réessayer » après un manque de mémoire | test: C18t82BanksTest#tryingAgainAfterALackOfMemoryDoesNotDownloadAgain
chemin: Instruments, banque choisie pendant l'ouverture d'une autre | test: C18t82BanksTest#aBankChosenWhileAnotherOpensShowsItsOwnState
chemin: Instruments, panneau ouvert sur une piste de banque | test: C18t82BanksTest#theBankShownIsTheOneTheTrackPlays
chemin: Clavier, instrument refusé puis place faite sur une autre piste | test: C18t82InstrumentsTest#theOtherTrackDeletedTheRefusedInstrumentPlays
chemin: Clavier, son Plaits sur une piste d'instrument | test: C18t82ChosenSoundsTest#aPlaitsSoundTakesThePianosPlace
chemin: Clavier, modèle Plaits changé | test: C18t82PlaitsGainTest#aModelTappedAfterThePluckedBassDoesNotKeepItsCorrection
chemin: Clavier, 808 posée depuis une partie vide | test: C18t82OctaveTest#an808ChosenInAnEmptyPartKeepsTheChordsOfTheOther
chemin: Clavier, son Plaits gardé touché à l'arrêt | test: C18t82KeptSoundsTest#aKeptPlaitsSoundIsHeardWhenTouched
chemin: Clavier, 808 sur une piste nommée par son ancien son | test: C18t82KeptSoundsTest#aTrackPutOnThe808LosesTheOldSoundsName
chemin: Clavier, instrument échantillonné illisible | test: C18t82InstrumentsTest#anInstrumentThatCannotBeReadIsSaid
chemin: Clavier, nouveau son après la suppression d'un son gardé | test: C18t82RealInstrumentsTest#aTrackNamedByADeletedKeptSoundTakesTheNameOfItsNewSound
chemin: Ouverture d'un morceau, banque abîmée | test: C18t82RealInstrumentsTest#aDamagedBankIsSaidWhenTheProjectOpens
chemin: Clavier, instrument changé pendant « Préparation… » | test: C18t82ChangeOfMindTest#theInstrumentChosenWhileAnotherIsReadPlays
chemin: Exporter, instrument encore en lecture puis changé | test: C18t82DuringExportTest#anInstrumentStillBeingReadThenChangedIsInTheFile

corrige: C18-rythme-355 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t82OctaveTest#aLowNoteWrittenIsHeardInTheOctaveTheProjectKeeps
corrige: C18-rythme-50 | gravité: moyen
corrige: C18-rythme-51 | gravité: moyen
corrige: C18-rythme-52 | gravité: moyen
corrige: C18-rythme-104 | gravité: moyen
corrige: C18-rythme-152 | gravité: moyen
corrige: C18-rythme-354 | gravité: moyen
corrige: C18-rythme-356 | gravité: moyen
corrige: C18-rythme-131 | gravité: mineur
corrige: C18-rythme-133 | gravité: mineur
corrige: C18-rythme-134 | gravité: mineur
corrige: C18-rythme-169 | gravité: mineur
corrige: C18-rythme-170 | gravité: mineur
corrige: C18-rythme-309 | gravité: mineur

## Anciens tests changés
Aucun.

## Déjà faits
- C18-rythme-65 et AIL-18 : verts dès le premier passage, sans toucher au code ; leurs tests restent comme garde.

## Non pris
Aucun.

## Trouvé en route
- Le sample d'une couche ne partait au moteur qu'au prochain envoi complet : à l'ouverture, la couche restait muette. Réparé avec 355.
- Première relecture (0 bloquant, 0 grave) : sept constats réparés (tests rouges d'abord dans `12f4ee693`, sauf ceux nommés plus bas) ; le huitième, accepté, est dans les décisions.
- Deuxième relecture (0 bloquant, 0 grave) : un instrument refusé pendant la lecture d'un autre restait muet (reste de 104 et 309), et l'avis « Trop d'instruments » revenait après chaque export ; le modèle Plaits déjà choisi changeait de volume si on le retouchait. Réparés, tests rouges d'abord : `a39acbed0` pour les deux premiers ; pour le modèle Plaits, rouge vu sur la machine en remettant l'ancienne ligne, sans commit rouge.
- Sans test à eux, vus à la lecture : la banque gardée ouverte pendant la lecture d'un kit (`kitBank`), une banque saine refusée qui n'est pas redite à chaque ↶ (`refusedBanks`), les instruments de l'utilisateur gardés pendant une démonstration du tuto (`tutoDemoBefore`).

## Restes mineurs
Vus aux relectures, non reproduits, non réparés :
- D'avant ce lot, bord de 355 : pendant une prise, reprendre la dernière note juste après un changement de partie peut laisser l'ancienne octave au moteur jusqu'au prochain envoi. Remède proposé : appeler `followRoots(id)` dans `pushTakeNotes`.
- Si la note d'origine d'un sample change d'octave pendant qu'une de ses notes sonne, cette note saute avec elle. Le moteur n'a qu'une note d'origine par piste (lot 28A).
- Bord de 52 : panneau déjà ouvert, un ↶ qui change l'instrument de la piste laisse l'ancienne banque affichée jusqu'au prochain choix de piste.
- Une banque saine refusée est revérifiée en entier, et redite, quand on revient sur sa piste ; si la mémoire manque avant la lecture, l'avis peut revenir à un ↶ qui touche les pistes.
- D'avant ce lot : si l'écran se ferme pendant l'ouverture d'une banque, sa mémoire n'est pas rendue (`readBank`).
- D'avant ce lot, non prouvé : un projet déjà enregistré avec un instrument de banque posé sur un instrument échantillonné garde sans doute celui-ci caché, avec sa place, jusqu'au prochain choix.
- La première lecture des noms donnés par l'appli se fait sur le fil de l'écran (petit fichier, 300 noms au plus).

## Clés orphelines
Aucune créée. Une clé neuve, dans les 14 `c18t_82.json` : « « %s » n'a pas pu être lu : sa piste joue un son de synthé. Choisis-le à nouveau, ou supprime son pack dans la bibliothèque et retélécharge-le. »

## Tests joués
- `*C18t82*` sur `b1c9f0fb2` (dernier code) : 43 tests, tous verts.
- 388 classes de `:app` qui touchent `RhythmViewModel`, avec les C18t82, sur `b1c9f0fb2` : 1 943 tests, 5 rouges, tous détaillés plus bas.
- `:project-model:test` en entier sur `b1c9f0fb2` : 2 218 tests, 1 rouge hérité, 1 sauté.
- Garde transverse sur `b1c9f0fb2` : 48 classes, 757 tests, aucun rouge ; sortie en erreur pour le seul rouge hérité des langues.
- Self-test du banc : vert sur `8f150f040` (même code), 401 verts, 0 rouge, 168 sautés.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité, aucune clé de ce lot. La garde transverse sort donc en erreur.
- `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` et `C18t65KitTest` (`aLongKitNameIsNotCutInTheMiddleOfAWord`, `aLongKitNameOfOneWordSaysItGoesOn`, `theTileOfAPackOfAVeryLongNameIsMarked`) : hérités, rouges aussi sur l'arbre de départ `34fc6bc42`.
- `C18t20LivePriseTest#aShorterSoundPutOnALoopPlayingIsInTheTakeAtOnce` : instable, d'avant ce lot. Rouge dans des passes à plusieurs classes, vert seul et dans la dernière passe ; sur `34fc6bc42`, une attente ajoutée avant l'échange du son le fait rougir aussi.
- `C18t13RemixSonSurPisteTest#aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo` : instable, d'avant ce lot. Rouge dans la dernière passe large (le décompte était déjà fini quand le test l'a regardé), vert seul ; sur `34fc6bc42`, une attente de 3 s ajoutée au même endroit le fait échouer à la même vérification.
- `C18t82KeptSoundsTest#aTrackNamedByAPianoSinceLeftTakesTheNextSoundsName` et `#aDeletedKeptSoundsNameIsStillTheAppsAfterReopening` ont été écrits après la réparation : jamais vus rouges.
- `C18t82OctaveTest#aLayersOctaveIsHeardAsTheProjectKeepsIt` (355) est entré avec la réparation, dans `18d457e57` : aucun commit ne le montre rouge.
- Deux tests disent moins que leur phrase : celui de 52 rouvre la bibliothèque après le changement de piste ; celui de 133 vérifie que l'ancien nom est parti, pas que le nouveau est celui de la 808.
- Rien n'a été écouté ni essayé sur un téléphone : le moteur de ces tests est simulé.
