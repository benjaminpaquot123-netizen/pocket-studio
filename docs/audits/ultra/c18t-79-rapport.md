# Rapport du lot C18T-79 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-79`, partie d'`eq/c18t-82` (`85878be76`), sans autre fusion.
Rouge des 15 points : `e52cb1906`. Verts : `f095980de` (224, 225, 227), `6d9d93174` (63, 73, 74, 145, 237, 402, 447, 448, 449), `bd16d6543` (385, 91, 404). Après une première lecture critique : rouges `6537a61a7` et `af0fc3c06`, vert `76d0c644c`. Après une première relecture neuve : rouge `0ac09b473`, vert `1982785d4`. Après une seconde : vert `30c3b5ade`, son rouge juste avant (`68a7f6b60`).
Choix : `docs/decisions/c18t-79.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-224 | grave | tenté | C18t79AccordsEssayesTest#chordsOnlyTriedAreNotSavedWhenTheSongMovesOn |
| C18-rythme-225 | gêne | tenté | C18t79AccordsEssayesTest#theSoundLandedDuringTheTryStays ; #undoNeverBringsBackRefusedChords ; C18t79ReplacerTest#anEditMadeDuringTheTryStaysWhateverBecomesOfTheChords ; #anOlderStepWithTheSameChordsIsLeftAlone |
| C18-rythme-227 | gêne | tenté | C18t79AccordsEssayesTest#theSongMovesOnWhenItAlreadyPlayed ; #theSongMovesOnAfterASecondTry ; #theSongMovesOnAfterTheChordsAreRefused |
| C18-rythme-63 | gêne | tenté | C18t79PrisesTest#thePlayPointFollowsItsPartWhenOneIsPutInBefore ; #thePlayPointFollowsItsPartWhenOneIsRemovedBefore ; C18t79ReplacerTest#thePlayPointFollowsItsPartThroughAMoveUndoneAndRedone ; #undoingARemovalGivesBackWhatWasOnThePart ; #theTopOfTheSongStaysTheStart ; #undoingAPartAddedPutsTheStartBack |
| C18-rythme-73 | gêne | tenté | C18t79AudioTest#aLongPartPlayedOnItsOwnStillLoopsOnceItIsMoved |
| C18-rythme-74 | gêne | tenté | C18t79PrisesTest#recordingFromAPartFollowsThisPartOnceMoved ; C18t79ReplacerTest#recordingFromAPartFollowsItsPartWhenOneIsPutInBeforeAndUndone ; #aVersionPutBackSendsTheTakeToAPartItHas ; #aVersionPutBackThenUndoneGivesTheLoopBack |
| C18-rythme-447 | gêne | tenté | C18t79CouperEnLectureTest#cuttingThePartBehindThePlayheadDoesNotSendTheSongBack ; #aFillAskedDuringThePartsLastBarDoesNotSendTheSongBack ; #undoingTheCutDuringTheSecondHalfKeepsTheSongsPlace ; #removingTheHalfThatPlaysThenUndoingKeepsTheSongsPlace ; #aHitJustBeforeTheNextPartIsWrittenWhereItWasHeard ; C18t79ReplacerTest#undoingSomethingElseLetsTheRemovedPartFinish ; #undoingAnotherSongEditLetsTheRemovedPartFinish |
| C18-rythme-448 | gêne | tenté | C18t79PlacePerdueTest#aVariationOfThePartPlayingKeepsTheSongsPlace ; #aVariationOfAPartPlayedOnceLetsTheSongGoOn |
| C18-rythme-449 | gêne | tenté | C18t79PlacePerdueTest#undoingAPartAddedEarlierKeepsThePartPlaying ; #undoingACopyWhileItPlaysGoesOnAfterTheFirst |
| C18-rythme-145 | gêne | tenté | C18t79ReplacerTest#undoingARemovedEmptyPartKeepsThePartPlaying ; #undoingARemovedEmptyPartKeepsTheSongGoing ; #undoingARemovedEmptyPartKeepsThePartChosenNext |
| C18-rythme-237 | gêne | tenté | C18t79ResteTest#playStartsTheSongOnceTheLoopedPartIsGone ; #theLoopGoesWithThePartItCovered ; #theLoopGoesWhenUndoTakesItsPartAway ; C18t79ReplacerTest#theLoopShrinksToWhatIsLeft ; #theLoopKeepsItsPartsWhenTheSongMoves ; #theLoopGoesWhenAVersionTakesItsPartAway ; #theLoopDoesNotGrowWhenSeveralPartsChange ; #anOlderChoiceNeverComesBackOverANewerOne |
| C18-rythme-385 | gêne | tenté | C18t79AllerRetourTest#aKeyTriedAndSetBackLeavesTheEmpty303InItsOctave ; #theKeysTriedInARowLeaveTheEmpty303InItsOctave |
| C18-rythme-404 | gêne | tenté | C18t79CopieSansSuivreTest#aCopyWithTheScreensOnTheirPartIsUndoneAtOnce ; #aCopyAfterAnEmptyPartIsUndoneAtOnce |
| C18-rythme-91 | gêne | tenté | C18t79SoupconsTest#chordsMadeAfterAnArpeggioArePlayedAsChords ; C18t79ReplacerTest#aBassMadeAfterAnArpeggioIsPlayedAsWritten |
| C18-rythme-402 | détail | tenté | C18t79PartieAttendueTest#aCopyInAnEmptyPartUndoneNoLongerWaits |

Phrases d'acceptation :
- C18-rythme-224 : « J'essaie des accords pendant que tout le morceau joue et je quitte sans « Appliquer » : je retrouve mes accords d'avant. »
- C18-rythme-225 : « Un son arrivé sur un pad pendant un essai d'accords y reste quand je refuse les accords. »
- C18-rythme-227 : « J'essaie des progressions pendant que le morceau joue, j'en compare, j'en refuse : il continue jusqu'au bout, partie après partie. »
- C18-rythme-63 : « ▶ part de la partie choisie, où qu'elle soit passée. »
- C18-rythme-73 : « La partie écoutée continue de tourner, où qu'elle soit déplacée. »
- C18-rythme-74 : « La prise part de la partie choisie, où qu'elle soit passée. »
- C18-rythme-447 : « Quand je coupe en deux la partie qui joue, que j'annule la coupe ou que j'ajoute un fill, le morceau continue à sa place, où que soit la coupure. »
- C18-rythme-448 : « Je fais une variation de la partie que j'entends : le morceau continue avec la partie d'après, comme si je n'avais rien touché. »
- C18-rythme-449 : « J'annule un ajout fait plus haut dans le morceau : la partie que j'entends reste la même et la suite est la bonne. »
- C18-rythme-145 : « Annuler rend la partie vide sans changer ce qui joue ni ce qui est montré. »
- C18-rythme-237 : « Je retire la partie en boucle : « Boucle » s'éteint (ou se réduit à ce qui reste) et ▶ joue le morceau. »
- C18-rythme-385 : « Si j'essaie d'autres tonalités et que je reviens à la première, la base d'une 303 vide revient à la même note, à la même octave. »
- C18-rythme-404 : « Quand j'ajoute une copie pendant que le morceau joue, un seul ↶ l'enlève, que les écrans suivent le morceau ou non. »
- C18-rythme-91 : « « Accords » ou « Basse » touché après « Arpège » s'entend tel quel, sans arpège. »
- C18-rythme-402 : « Quand j'annule une copie de partie avant qu'elle joue, la partie en cours continue. »

tests: C18t79AccordsEssayesTest, C18t79AllerRetourTest, C18t79AudioTest, C18t79CopieSansSuivreTest, C18t79CouperEnLectureTest, C18t79PartieAttendueTest, C18t79PlacePerdueTest, C18t79PrisesTest, C18t79ReplacerTest, C18t79ResteTest, C18t79SoupconsTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/SongPlaces.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79AccordsEssayesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79AllerRetourTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79AudioTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79CopieSansSuivreTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79CouperEnLectureTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79PartieAttendueTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79PlacePerdueTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79PrisesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79ReplacerTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79ResteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t79SoupconsTest.kt, docs/audits/ultra/c18t-79-rapport.md, docs/decisions/c18t-79.md

mesure avant: sur le code de départ, 35 des 50 tests C18t79 d'alors échouent et les 15 points ont chacun au moins un test rouge ; les 15 témoins sont verts.

mesure après: sur `30c3b5ade` (dernier code), toutes les classes C18t79 sont vertes, seules et dans le passage large.

chemin: Accords, essai pendant que le morceau joue, puis fermeture | test: C18t79AccordsEssayesTest#chordsOnlyTriedAreNotSavedWhenTheSongMovesOn
chemin: Accords, son posé sur un pad pendant l'essai, puis refus | test: C18t79AccordsEssayesTest#theSoundLandedDuringTheTryStays
chemin: Accords, plusieurs essais pendant que le morceau joue | test: C18t79AccordsEssayesTest#theSongMovesOnAfterASecondTry
chemin: Morceau, partie insérée avant le départ de ▶ | test: C18t79PrisesTest#thePlayPointFollowsItsPartWhenOneIsPutInBefore
chemin: Morceau, partie écoutée seule puis déplacée | test: C18t79AudioTest#aLongPartPlayedOnItsOwnStillLoopsOnceItIsMoved
chemin: Morceau, prise depuis une partie déplacée | test: C18t79PrisesTest#recordingFromAPartFollowsThisPartOnceMoved
chemin: Morceau, partie qui joue coupée en deux | test: C18t79CouperEnLectureTest#cuttingThePartBehindThePlayheadDoesNotSendTheSongBack
chemin: Morceau, moitié qui joue retirée puis ↶ | test: C18t79CouperEnLectureTest#removingTheHalfThatPlaysThenUndoingKeepsTheSongsPlace
chemin: Morceau, variation de la partie qui joue | test: C18t79PlacePerdueTest#aVariationOfThePartPlayingKeepsTheSongsPlace
chemin: Morceau, ↶ d'un ajout plus haut | test: C18t79PlacePerdueTest#undoingAPartAddedEarlierKeepsThePartPlaying
chemin: Parties, partie vide retirée puis ↶ | test: C18t79ReplacerTest#undoingARemovedEmptyPartKeepsThePartPlaying
chemin: Morceau, partie en boucle retirée | test: C18t79ResteTest#playStartsTheSongOnceTheLoopedPartIsGone
chemin: Tonalité, essais puis retour, 303 vide | test: C18t79AllerRetourTest#aKeyTriedAndSetBackLeavesTheEmpty303InItsOctave
chemin: Morceau, copie ajoutée écrans non suivis, puis ↶ | test: C18t79CopieSansSuivreTest#aCopyWithTheScreensOnTheirPartIsUndoneAtOnce
chemin: Clavier, « Accords » après « Arpège » | test: C18t79SoupconsTest#chordsMadeAfterAnArpeggioArePlayedAsChords
chemin: Parties, copie en attente annulée | test: C18t79PartieAttendueTest#aCopyInAnEmptyPartUndoneNoLongerWaits

corrige: C18-rythme-224 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t79AccordsEssayesTest#chordsOnlyTriedAreNotSavedWhenTheSongMovesOn
corrige: C18-rythme-225 | gravité: moyen
corrige: C18-rythme-227 | gravité: moyen
corrige: C18-rythme-63 | gravité: moyen
corrige: C18-rythme-73 | gravité: moyen
corrige: C18-rythme-74 | gravité: moyen
corrige: C18-rythme-447 | gravité: moyen
corrige: C18-rythme-448 | gravité: moyen
corrige: C18-rythme-449 | gravité: moyen
corrige: C18-rythme-145 | gravité: moyen
corrige: C18-rythme-237 | gravité: moyen
corrige: C18-rythme-385 | gravité: moyen
corrige: C18-rythme-404 | gravité: moyen
corrige: C18-rythme-91 | gravité: moyen
corrige: C18-rythme-402 | gravité: mineur

## Anciens tests changés
Aucun. Des tests de ce lot ont été ajustés dans des commits verts : `6d9d93174` corrige le faux moteur (`absoluteStep` compté depuis la scène) dans C18t79CouperEnLectureTest et C18t79PlacePerdueTest, et la scène choisie dans `undoingARemovedEmptyPartKeepsThePartPlaying` (1 devient 2) ; `1982785d4` change l'attendu de la prise dans `theTopOfTheSongStaysTheStart` (0 devient 1). Les « 35 rouges » valent pour la première version de ces tests ; les versions ajustées n'ont pas été rejouées sur le code de départ.

## Déjà faits
Aucun.

## Non pris
Aucun. Aucun point n'est « en partie » ; aucune ligne n'est à écrire dans un fichier interdit (237 se règle dans `RhythmViewModel.kt`, sans `AppRoot.kt`).

## Trouvé en route
La lecture critique du premier vert a donné huit constats, sept réparés, test rouge d'abord sauf pour celui qui est nommé :
- La moitié qui joue retirée puis rendue par ↶ renvoyait le morceau en arrière ; un ↶ d'autre chose coupait la fin de la partie retirée.
- « Boucle » grandissait quand plusieurs parties changeaient à la fois.
- ↶ d'un retrait ne rendait ni le départ de ▶, ni celui de la prise, ni « Boucle ».
- Un coup joué juste avant la partie suivante, après une coupe, s'écrivait une mesure trop tôt.
- ↶ d'une partie vide retirée perdait la partie choisie « ensuite ».
- Une version du morceau remise gardait un départ de prise de l'ancienne.
- Sans test à lui, corrigé à la lecture : la place dans la partie (`partOffset`) est remise à zéro quand on quitte le morceau pour le Live (`leaveSongForLive`).
- Le huitième, accepté, est dans les décisions (ligne changée à la main pendant un essai d'accords).

Les deux relectures neuves ont trouvé en plus, réparé avec un test rouge d'abord :
- Rien de choisi, une intro mise devant : ▶ sautait l'intro (régression de ce lot).
- Une partie ajoutée puis enlevée par ↶ : ▶ partait de la dernière partie (régression de ce lot).
- Deux ↶ ramenaient une « Boucle » éteinte entre-temps.
- ↶ d'une copie pendant qu'elle joue envoyait le morceau à la dernière partie pareille (d'avant ce lot).
- La partie qui joue retirée, puis une autre modifiée ou retirée, puis ↶ : la place se perdait (d'avant ce lot).
- ↶ d'une version remise ne rendait ni « Boucle », ni les départs.

## Restes mineurs
- Un ↶ qui remonterait plus haut que l'ouverture de la feuille Accords pendant un essai pourrait laisser des accords refusés dans ↷ : pas atteignable à l'écran, la feuille couvre le bouton.
- « Jouer depuis… » une partie, arrêt, « + partie », puis une autre partie dupliquée, puis ↶ ↶ ; ou « + partie » d'abord, puis « Jouer depuis… » une partie, arrêt, la partie neuve touchée, puis ↶ ↶ : le ▶ général part du haut, alors que « ▶ le morceau » part bien de la partie choisie. Rare, et déjà ainsi avant ce lot.
- Tests : `C18t79ResteTest#playStartsTheSongOnceTheLoopedPartIsGone` vérifie que le morceau joue, pas par quelle partie il commence ; `C18t79ReplacerTest#undoingAPartAddedPutsTheStartBack` ne couvre qu'un ajout à la fin, ni au milieu, ni la ligne ci-dessus ; `partOffset` remis à zéro au passage en Live n'a pas de test à lui ; le commit intermédiaire `6d9d93174` n'a pas été testé seul (la tête l'est).
- Une partie déjà coupée une fois, avec une mélodie dont la boucle ne tombe pas juste avec elle, recoupée derrière la tête de lecture là où cette mélodie revient à son début : la mélodie se décale jusqu'à la partie suivante. Très rare ; avant ce lot, la même coupe renvoyait le morceau en arrière.
- Une ligne changée à la main pendant un essai d'accords garde les notes de l'essai quand on refuse (voir décisions).
- Réimporter un morceau en choisissant les briques à la main, quand il n'a qu'une partie : « Boucle » ne couvre plus que la première des nouvelles, et la lecture en cours n'est pas recalée tout de suite. Vu à la lecture, sans rejeu ; déjà ainsi avant ce lot et avant la fusion.

## Clés orphelines
Aucune ; aucun texte neuf.

## Tests joués
- `*C18t79*` avec SongArrangementTest, L26ChosenPart, PartPlayWholeRow et TimelineTest sur `30c3b5ade` : 103 tests, tous verts.
- 423 classes de `:app` qui touchent `RhythmViewModel`, avec les C18t79, sur `30c3b5ade` : 2 115 tests, 141 sautés, 6 rouges, tous détaillés plus bas.
- `:project-model:test` en entier sur `30c3b5ade` : 2 218 tests, 1 rouge hérité, 1 sauté.
- Garde transverse sur `30c3b5ade` : 48 classes, 757 tests, aucun rouge ; sortie en erreur pour le seul rouge hérité des langues.
- Self-test du banc : vert sur `30c3b5ade`, 401 verts, 0 rouge, 168 sautés.

### Après la fusion de `eq/c18t-n2` (`9b5d195f2`), sur `ab803810c`
Règle du relais, demandée par le chef : fusion sans conflit, aucune retouche. Elle n'apporte au code de l'appli que `SongImportSheet.kt` et `SongSections.kt` ; les fichiers de ce lot n'ont pas bougé.
- Les tests ciblés ci-dessus avec ceux des lots n2 et 11 : 140 tests, tous verts.
- Les mêmes 423 classes de `:app` : 2 115 tests, 5 rouges, tous nommés plus bas (de `C18t07CreationsTest`, seulement `aSongForMyProjectIsStillAskedAfterAKill`, « home: not in time »).
- `:project-model:test` en entier : 2 226 tests, le même rouge hérité, 1 sauté.
- Garde transverse : 48 classes, 757 tests, aucun rouge, même sortie en erreur pour les langues. Self-test du banc : vert.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité, aucune clé de ce lot. La garde transverse sort donc en erreur.
- `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` et `C18t65KitTest` (`aLongKitNameIsNotCutInTheMiddleOfAWord`, `aLongKitNameOfOneWordSaysItGoesOn`, `theTileOfAPackOfAVeryLongNameIsMarked`) : hérités, nommés dans la fiche.
- `C18t07CreationsTest`, instable, hors de la fiche. Dans le passage large, `backFromLearnGivesTheHomeScreenBack` et `aSongForMyProjectIsStillAskedAfterAKill` échouent (« home: not in time », délai de 40 s). La classe rejouée seule quatre fois sur `30c3b5ade` : un rouge (test non relevé), puis trois passages verts. Sur le départ `85878be76`, quatre fois aussi : un rouge (`aSongForMyProjectIsStillAskedAfterAKill`, en 0,7 s, donc pas le délai de 40 s), trois verts. Le délai de 40 s lui-même est déjà noté, sur un autre test de la classe, dans le rapport du lot 78, qui est dans mon départ. Instabilité d'avant ce lot, donc ; cause non trouvée, et je n'ai pas revu ce délai exact sur le départ.
- Rien n'a été écouté ni essayé sur un téléphone : le moteur de ces tests est simulé.
