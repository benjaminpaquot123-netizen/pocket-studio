# P-42 : kits, roulements, parties coupées (rapport)

Base : c401ae05e (`eq/t18-06` déjà dedans). Branche : `eq/p-42`. Zones de textes : cherry-pick de e4b9d2364 (eab4e8029f, `I18n.kt` et les zones p_41 à p_68), rien d'autre fusionné. Code testé : 662ac655419b0ae59fecf2e04f133ac905a6fddc. Tout ce qui est « réparé » est « tenté » tant qu'un testeur neuf ne l'a pas constaté. Choix : `docs/decisions/p-42.md`.

tests: *P42SonAbandonneTest *P42RumbleKitTest *P42CouperEnLectureTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPutKit.kt project-model/src/main/kotlin/com/pocketstudio/model/DrumArrangement.kt project-model/src/main/kotlin/com/pocketstudio/model/SongTimeline.kt project-model/src/main/resources/i18n/ar/p_42.json project-model/src/main/resources/i18n/de/p_42.json project-model/src/main/resources/i18n/en/p_42.json project-model/src/main/resources/i18n/es/p_42.json project-model/src/main/resources/i18n/hi/p_42.json project-model/src/main/resources/i18n/id/p_42.json project-model/src/main/resources/i18n/it/p_42.json project-model/src/main/resources/i18n/ja/p_42.json project-model/src/main/resources/i18n/ko/c18t_27.json project-model/src/main/resources/i18n/ko/p_42.json project-model/src/main/resources/i18n/ko/tour10mots.json project-model/src/main/resources/i18n/nl/p_42.json project-model/src/main/resources/i18n/pl/p_42.json project-model/src/main/resources/i18n/pt-BR/p_42.json project-model/src/main/resources/i18n/tr/p_42.json project-model/src/main/resources/i18n/zh-CN/p_42.json

Et `:project-model:test` : P42FillTest, P42SongPartsTest, P42KoreanShareTest.
Test ancien changé : `project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepT17MotsTextsTest.kt`.

## Réparés (7)

corrige: S-72-2 | gravité: mineur
corrige: S-87-4 | gravité: mineur
corrige: S-70-3 | gravité: mineur
corrige: S-79-2 | gravité: mineur
corrige: S-68-3 | gravité: mineur
corrige: S-68-8 | gravité: mineur
corrige: N-t17-mots-2 | gravité: mineur

- S-72-2 : « Un son préparé puis abandonné (pose annulée, kit trop gros) ne garde pas la mémoire pendant dix minutes. » (P42SonAbandonneTest). Le son part au premier ménage qui suit l'abandon ; un autre kit posé fait ce ménage, à la fin de son chargement. Un son encore attendu n'est jamais jeté (control_aSoundStillAwaitedIsNeverFreed, aSlowKitKeepsItsFirstSounds).
- S-87-4 : « Je change de kit : l'appli me dit aussi que mon « Rumble » reste. » (P42RumbleKitTest, avec ou sans la basse 808, en français et dans les 14 autres langues).
- S-70-3 et S-79-2 : « Je coupe une partie en deux : la seconde moitié enchaîne sans reprise du début. » et « Je coupe deux fois une partie : une mélodie d'une autre longueur reste calée. » Une seule cause : `splitSongPart` oubliait, à la coupe suivante, une piste déjà décalée. La première coupe d'une partie, elle, était déjà juste (control_aPartCutInTwoGoesOnWhereItWas et aRepeatedPartThatStartsInTheMiddleIsCutWithoutStartingOver, verts d'emblée) : la réparation porte sur une partie qu'on recoupe. (P42SongPartsTest, P42CouperEnLectureTest)
- S-68-3 : « Je pose un roulement : un coup déjà là n'est pas joué deux fois. » (P42FillTest#aTripletBeforeTheRollIsNotHeardOnTopOfIt, #aPadThatLoopsOnTwelveStepsIsPlayedWhereItIsInTheBarOfTheRoll)
- S-68-8 : « Sur une batterie de 8 pas, un roulement garde les autres pads. » (P42FillTest#onABeatOfEightStepsTheOtherPadsStay, #onABeatOfEightStepsTheRollIsTheOneOfTheBarWritten)
- N-t17-mots-2 : « En coréen, le bouton « Partager le morceau (.zip) » et son aide disent « partager », pas « enregistrer ». » (P42KoreanShareTest). Elle remplace « En coréen, le partage en .zip porte un seul nom. » (T17-152), qui donnait au bouton le nom de « Sauvegarder » : test ancien changé, `RepT17MotsTextsTest#koreanZipHasOneName`, qui vérifie maintenant un seul nom sur le bouton et dans l'aide.

Ancien projet : une chanson déjà coupée s'ouvre et se rejoue à l'identique (P42SongPartsTest#anOlderProjectWithPartsCutBeforeOpensAndPlaysTheSame). « Annuler » rend la chanson d'avant (P42CouperEnLectureTest#undoingTheSecondCutPutsTheSongBack).

## Déjà faits (2)

- S-70-2 : « Je change la mesure : une partie qui commence au milieu d'une scène est convertie aussi. » Verts d'emblée : P42SongPartsTest#aPartThatStartsInTheMiddleOfItsSceneStartsAtTheSameBarInEveryMetre et #aPartThatStartsInTheLastBarsIsInItsSceneAfterTheLoopLostABar.
- S-91-4 : « Je pose un kit en mode Simple : le message m'envoie dans « Rythme », pas dans « Batterie ». » Preuve existante, rejouée verte : T1804PageNamedTest#control_aKitNamesRythmeInTheSimpleMode (et #aKitNamesBatterieInTheFullMode en mode Complet).

## Non pris (2)

- S-23-1 : « Avec « Sustain » allumé et la pédale enfoncée, je change de piste : la pédale tient toujours. » `RvmMovePlay.kt:14` coupe le sustain ; le bouton et la pédale écrivent la même valeur (`sustainDown`), donc rien, dans ce fichier, ne dit si la pédale est enfoncée. Constat par lecture, sans test. Lignes voulues : `RhythmViewModel.kt` près de 2403, `internal var pedalDown = false` ; `RvmMidiControl.kt:23`, `pedalDown = value >= 64` (hors canal 9) avant `recordSustain` ; `RvmMovePlay.kt:14`, `if (_play.value.sustain) recordSustain(pedalDown)`.
- S-15-4 : « Sur Pad Live, je distingue la couleur d'un bout jaune de celle de la caisse claire. » Pas fait : un test d'essai, non commité, mesure un écart de couleur de 10 entre les deux jaunes (`FDD835`, `FFD54F`) contre 77 au moins pour les autres bouts. Ligne voulue, au choix : `CutWave.kt:80`, une autre première couleur dans `PIECE_COLORS`, ou `SoundLooks.kt:51`, une autre couleur `SNARE`.

## Limites

- S-72-2 : la mémoire part au premier ménage des sons après l'abandon, une fois le son ramassé par le téléphone, pas à la seconde même. Sans autre geste qui fait ce ménage (un autre kit posé, par exemple), il ne vient pas : si le kit suivant échoue lui aussi, les sons abandonnés restent. Et un son posé puis annulé, encore tenu par l'historique, voit son attente repartir à chaque son neuf. Pour l'instant même : `pruneSounds()` dans les chemins d'échec et d'annulation de `RvmLoadPackKit.kt`, `RvmLoadKit.kt` et `RvmSampleJob.kt` (hors fiche).
- S-87-4 : si plusieurs « Rumble » restent, le message ne nomme que le premier pad.
- S-68-8 : `fillAtEnd` (`PartIntents.kt`, vers 415, hors fiche) a la même limite de 8 pas pour les pads sans boucle à eux.
- S-70-2 : `PartIntents.kt:912` (`SongPart.lasting`, hors fiche) garde une partie qui commence au milieu sur ses propres mesures, au lieu de la remettre en répétitions. Le son est juste.

## Chemins

chemin: Rythme, « Kit ▾ », kit abandonné puis un autre | test: P42SonAbandonneTest#aKitGivenUpLeavesMemoryWhenAnotherKitIsPut
chemin: Rythme, « Kit ▾ », changer de kit avec un « Rumble » | test: P42RumbleKitTest#theRumbleThatStaysIsSaid
chemin: Chanson, couper deux fois une partie en lecture | test: P42CouperEnLectureTest#aPartCutAgainBehindThePlayheadKeepsTheMelodyWhereItIs
chemin: Chanson, couper puis « Annuler » | test: P42CouperEnLectureTest#undoingTheSecondCutPutsTheSongBack
chemin: Chanson, roulement sur une batterie de 8 pas | test: P42FillTest#onABeatOfEightStepsTheOtherPadsStay
chemin: Partager, en coréen | test: P42KoreanShareTest#theButtonSaysShare

## Tests de fin (code testé, plus les seuls tests retouchés après la relecture)

- Appli : 49 classes, 284 tests, 0 rouge, 0 sauté : les P42 et les anciennes classes des fichiers touchés (kits, sons, parties coupées, durée d'export, 808, parcours au hasard).
- `:project-model:test` en entier : 2612 tests, 0 rouge ; un seul sauté, il l'était déjà avant ce lot.
- `scripts/bench/garde-transverse.sh` : VERT.
- `scripts/bench/selftest.sh` : joué sur le commit de ce rapport ; son résultat est dans la relecture.

## Ce qui n'est pas vert

- S-23-1 et S-15-4 : non pris, voir plus haut.
- Aucun écran n'a été regardé en capture : le lot ne change que des phrases et du son. La phrase longue (808 et « Rumble » ensemble) reste à voir sur un téléphone.
- Le ramassage de la mémoire (S-72-2) est prouvé sur ordinateur, pas sur un téléphone.

