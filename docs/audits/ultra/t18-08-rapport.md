# T18-08 : rapport (Morceau, les parties)

Branche `eq/t18-08`, base `d035aae3` (tête finie de T18-07), fusion de `82767c22` faite en premier. Dernier code : `14dacc2eac`.
État : neuf défauts tentés, deux déjà faits. Aucun bloqué, aucun non pris.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-033 | Je duplique un bloc : la copie a la longueur affichée sur le bloc. | tenté |
| V2-107 | J'ouvre le ⋮ d'un groupe replié : la fiche dit quel bout elle règle. | tenté |
| V2-043 | Je reste appuyé sur une partie faite de plusieurs bouts : son panneau s'ouvre, comme pour une partie simple. | tenté |
| V2-068 | La liste donne à chaque refrain son vrai nom. | tenté |
| V2-034 | Je touche « Toutes les 4 » : un message dit que mes changements valent pour les quatre passages. | tenté (couvre aussi V2-054) |
| V2-052 | Je touche l'énergie 4 et elle ne peut pas monter : la feuille dit la vraie raison, jamais « Fait ». | tenté |
| V2-158 | Je choisis une énergie impossible : la feuille me dit tout de suite pourquoi. | tenté |
| V2-055 | J'ajoute une partie déjà réglée : elle reprend la longueur et l'énergie de la première. | tenté |
| V2-079 | La brique dure autant que ma boucle. | tenté |
| V2-088 | Je touche deux fois « Descendre » et ma partie descend de deux places. | déjà fait (T1808MoveTwiceTest, vert sur la base) |
| V1-188 | J'ajoute une partie : la liste « Ajouter » reste à la même hauteur. | déjà fait (T1808AddListTest, vert sur la base) |

## Rouge puis vert
```
0fb644eede rouge: the song's parts are copied, opened, named, added and set as their rows say (T18-08)
f657932482 vert: the song's parts are copied, opened, named, added and set as their rows say (T18-08)
46397921c0 rouge: why an energy is refused is on the screen at once (T18-08, V2-158)
c92c19f74d vert: why an energy is refused is on the screen at once (T18-08, V2-158)
365f544172 rouge: a cut part is added whole, and an energy's refusal counts the 808 and the recordings (T18-08, V2-055, V2-079, V2-158)
3c964b45fc vert: a cut part is added whole, and an energy's refusal counts the 808 and the recordings (T18-08, V2-055, V2-079, V2-158)
e272b78be5 rouge: an added part keeps its own drums and length, and a recording is not a bass (T18-08, V2-055, V2-079, V2-158)
ed0865dbe9 vert: an added part keeps its own drums and length, and a recording is not a bass (T18-08, V2-055, V2-079, V2-158)
07947ca20a rouge: energy 2 after 1 on a recording, and a very long part added in one piece (T18-08, V2-055, V2-158)
7cc64b6602 vert: energy 2 after 1 on a recording, and a very long part added in one piece (T18-08, V2-055, V2-158)
f733c54937 rouge: a part just as long as its silent voice added in one piece (T18-08, V2-055)
6738d1c29e vert: a part just as long as its silent voice added in one piece (T18-08, V2-055)
5e3587c81d rouge: a very long part cut by a crash added in one piece (T18-08, V2-055)
14dacc2eac vert: a very long part cut by a crash added in one piece (T18-08, V2-055)
```
- Les tests rouges des neuf défauts sont dans un seul commit, leurs corrections aussi : elles se partagent `PartSheet.kt` et `RvmSongParts.kt`.
- Le second couple vient des captures regardées en entier : téléphone couché, la raison d'une énergie refusée restait hors de l'écran.
- Le troisième couple répond à une première relecture (1 grave, 6 moyens ou mineurs corrigés) : une partie coupée par son crash ou son fill se copiait à la longueur de son premier bout.
- Le quatrième couple répond à une deuxième relecture (3 moyens, 2 mineurs). Dans son rouge, `aPartLongerThanItsSilentVoiceKeepsItsLength` était rouge par une erreur de préparation du test ; réparé dans le vert, il a été revu rouge (3 mesures au lieu de 8) avec la correction retirée, puis vert.
- Le cinquième couple corrige les 2 mineurs de la troisième relecture. Le sixième corrige le seul mineur de la quatrième. Le septième, celui de la cinquième. Dans son rouge, `aVeryLongPartCutByACrashComesInOnePart` était rouge par une erreur de préparation (3 mesures) ; réparé dans le vert, il a été revu rouge pour la bonne raison (16 + 16) avec la correction retirée.
- `aFoldedPartIsCopiedWhileNotesAreRecorded` est commité avec ce rouge sans avoir été joué seul avant la correction.
- `energyOneWithTheBassAloneSaysItWouldBeSilent` a changé entre le premier rouge et son vert. Le rouge voulait un refus complet ; un ancien test, `GestureBudgetTest#energyIsTwoGestures`, veut que la batterie parte. La batterie part donc, la fiche dit « Fait : énergie 2 » et pourquoi pas 1. Un second appui, qui ne peut plus rien retirer, est refusé avec la raison.
- `aPartWithNoRoomForAllItsPiecesIsNotHalfCopied` a été ajouté avec le vert : il n'a pas été vu rouge.

## À savoir
- V2-033 : depuis la ligne repliée, « Dupliquer » copie tous les bouts. Dépliée, la fiche d'un bout ne copie que ce bout.
- V2-055 : ajoutée après la première, la nouvelle prend aussi ses courbes. Insérée avant elle, elle prend la longueur et les choix, pas les courbes (donc pas un filtre posé par l'énergie). Raison : `SongTakesTest#songCurvesAndTakesFollowEachArrangementEditInTheSameUndoStep`.
- V2-055, exception voulue : une voix chantée une fois, déjà entière dans la première, ne demande qu'un passage (règle C18T-54).
- V2-055 : une première partie coupée en bouts vient en un seul bloc, longueur du tout, sans son crash ni son fill (en plusieurs si aucun bout ne dépasse 16 passages et que le tout les dépasse).
- V2-158 : un enregistrement qui joue compte comme un son ; l'énergie 1 d'une batterie avec une boucle enregistrée passe donc.
- V2-055, point laissé : « Couper la partie » juste entre deux tours de boucle fait deux parties complètes, que rien ne distingue de deux parties posées exprès. « + » reprend alors la longueur de la première des deux.
- V2-079 : une boucle commune à toutes les parties n'allonge pas une brique.
- V2-034 : la fiche se ferme et le message passe par la ligne « Fait » de l'appli.
- V2-158 : la réponse à une énergie est sous ses boutons ; celle des autres gestes reste en haut de la fiche. Couché, après un autre geste fait en bas de fiche (longueur, par exemple), la ligne du haut peut donc encore être hors de l'écran : le chiffre touché, lui, change sous le doigt.
- Textes : `t18_08.json`, 14 langues, 15 phrases, traductions non relues par des locuteurs.
- Anciens tests : aucun changé, aucun retiré.
- Gravité : le pré-vol n'accepte pas « gêne », les lignes « corrige: » disent « moyen », comme T18-07.
- Captures regardées en entier, non commitées : liste, fiche et énergie refusée, en français debout et couché, en allemand sur petit écran à grandes lettres. Pas essayé sur un téléphone.

## Vérifications
- Sur `14dacc2eac` (code final) : `*T1808*` et les anciens tests des parties et du morceau, 1088 joués, 2 rouges ; `:project-model:test` entier vert (2460) ; garde transverse verte (48 classes, 757 tests) ; self-test vert (401 verts, 0 rouge, 168 sautés, 0 en quarantaine).
- Premier rouge : `C18t20LivePriseTest#aShorterSoundPutOnALoopPlayingIsInTheTakeAtOnce`, connu instable. Rouge une fois dans le grand passage, puis sa classe jouée seule trois fois de suite : verte trois fois. Cause non cherchée ; il peut rougir en CI.
- Relectures : six passes, la dernière sans constat ; les constats sont dans `t18-08-relecture.md`.
- Second rouge, hérité, nommé par le chef : `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`.

## Tests
tests: *T1808*
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmPartIntent.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1808AddPartTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1808EnergySaidTest.kt, app/src/test/java/com/pocketstudio/app/session/T1808AddListTest.kt, app/src/test/java/com/pocketstudio/app/session/T1808GroupSheetTest.kt, app/src/test/java/com/pocketstudio/app/session/T1808MoveTwiceTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/resources/i18n/ar/t18_08.json, project-model/src/main/resources/i18n/de/t18_08.json, project-model/src/main/resources/i18n/en/t18_08.json, project-model/src/main/resources/i18n/es/t18_08.json, project-model/src/main/resources/i18n/hi/t18_08.json, project-model/src/main/resources/i18n/id/t18_08.json, project-model/src/main/resources/i18n/it/t18_08.json, project-model/src/main/resources/i18n/ja/t18_08.json, project-model/src/main/resources/i18n/ko/t18_08.json, project-model/src/main/resources/i18n/nl/t18_08.json, project-model/src/main/resources/i18n/pl/t18_08.json, project-model/src/main/resources/i18n/pt-BR/t18_08.json, project-model/src/main/resources/i18n/tr/t18_08.json, project-model/src/main/resources/i18n/zh-CN/t18_08.json
chemin: Morceau, « Dupliquer » une partie repliée | test: T1808GroupSheetTest#aFoldedPartIsCopiedWhole
chemin: Morceau, « Dupliquer » un bout d'une partie dépliée | test: T1808GroupSheetTest#anUnfoldedPieceIsCopiedAlone
chemin: Morceau presque plein, « Dupliquer » une partie repliée | test: T1808GroupSheetTest#aPartWithNoRoomForAllItsPiecesIsNotHalfCopied
chemin: Morceau presque plein, bouton « Dupliquer » | test: T1808GroupSheetTest#theCopyThatCannotFitIsGreyed
chemin: Morceau, « ⋮ » d'une partie repliée | test: T1808GroupSheetTest#theSheetOfAFoldedPartSaysWhichPieceItSets
chemin: Morceau, fiche d'un bout, fiche d'une partie simple | test: T1808GroupSheetTest#theSheetOfAPieceSaysWhichOneAndASimplePartNothing
chemin: Morceau, appui long sur une partie repliée | test: T1808GroupSheetTest#aLongPressOpensTheSheetOfAFoldedPart
chemin: Morceau, noms des bouts d'une partie repliée | test: T1808GroupSheetTest#theFoldedRowNamesEachOfItsRefrains
chemin: Morceau, la même partie deux fois de suite | test: T1808GroupSheetTest#aPartPutTwiceIsNotNamedTwice
chemin: Fiche d'une partie, « Toutes les N » | test: T1808GroupSheetTest#editAllSaysTheChangesGoToEveryPassage
chemin: Fiche d'une partie, énergie 4, toutes les parties prises | test: T1808EnergySaidTest#energyFourWithEveryPartTakenSaysSo
chemin: Fiche d'une partie, énergie 1, batterie seule | test: T1808EnergySaidTest#energyOneOnDrumsAloneSaysThereIsNothingElse
chemin: Fiche d'une partie, énergie 2, batterie seule | test: T1808EnergySaidTest#energyTwoOnDrumsAloneSaysThereIsNothingElse
chemin: Fiche d'une partie, énergie 2, sans basse | test: T1808EnergySaidTest#energyTwoWithoutABassSaysThereIsNone
chemin: Fiche d'une partie, énergie 1, batterie et basse | test: T1808EnergySaidTest#energyOneWithTheBassAloneSaysItWouldBeSilent
chemin: Fiche d'une partie, énergie 2, 808 dans la batterie, toutes les parties prises | test: T1808EnergySaidTest#energyTwoOnAn808WithEveryPartTakenSaysSo
chemin: Fiche d'une partie, énergie 1, batterie et enregistrement | test: T1808EnergySaidTest#energyOneOnDrumsAndARecordingLeavesTheRecording
chemin: Fiche d'une partie, énergie 2, batterie et enregistrement | test: T1808EnergySaidTest#energyTwoOnDrumsAndARecordingSaysThereIsNoBass
chemin: Fiche d'une partie, énergie 1 puis 2, batterie et enregistrement | test: T1808EnergySaidTest#energyTwoAfterOneOnARecordingSaysThereIsNoBass
chemin: Fiche d'une partie, énergies possibles | test: T1808EnergySaidTest#controlTheLevelsItCanHaveAreDone
chemin: Fiche d'une partie repliée, énergie sur tout | test: T1808EnergySaidTest#theWholePartSaysThatAPieceCouldNotFollow
chemin: Fiche d'une partie, téléphone couché, énergie impossible | test: T1808EnergySaidTest#theReasonIsOnTheScreenWhenThePhoneLiesDown
chemin: Morceau, « + » une partie déjà réglée | test: T1808AddPartTest#aPartAddedAgainTakesTheLengthAndTheEnergyOfTheFirst
chemin: Morceau, insérer une partie déjà réglée | test: T1808AddPartTest#aPartInsertedTakesTheRepeatsOfTheFirst
chemin: Morceau, « + » une partie neuve | test: T1808AddPartTest#controlAPartNotInTheSongYetPlaysOnce
chemin: Morceau, « + » une brique à longue boucle de notes | test: T1808AddPartTest#aPartLastsAsLongAsItsLoopOfNotes
chemin: Morceau, « + » une brique à longue boucle enregistrée | test: T1808AddPartTest#aPartLastsAsLongAsItsRecordedLoop
chemin: Morceau, « + » une partie coupée par son crash | test: T1808AddPartTest#aPartCutByItsCrashIsAddedWhole
chemin: Morceau, « + » une partie avec un fill à la fin | test: T1808AddPartTest#aPartWithAFillIsAddedWhole
chemin: Morceau, « + » une partie dont la voix est coupée | test: T1808AddPartTest#aPartWhoseVoiceIsCutKeepsItsEnergy
chemin: Morceau, « Nouvelle partie » en copie, avec une longue boucle | test: T1808AddPartTest#aNewPartCopiedLastsAsLongAsItsLoop
chemin: Morceau, « Dupliquer » une partie repliée pendant un enregistrement de notes | test: T1808AddPartTest#aFoldedPartIsCopiedWhileNotesAreRecorded
chemin: Morceau, « + » un fill devenu une partie à part | test: T1808AddPartTest#aFillMadeItsOwnKeepsItsDrumsWhenAdded
chemin: Morceau, « + » une longue partie dont la voix est muette | test: T1808AddPartTest#aPartLongerThanItsSilentVoiceKeepsItsLength
chemin: Morceau, « Nouvelle partie » en copie, boucle de 20 mesures | test: T1808AddPartTest#aNewPartCopiedHoldsAVeryLongLoop
chemin: Morceau, « + » une partie de 32 mesures dont la voix est muette | test: T1808AddPartTest#aVeryLongPartWithASilentVoiceComesInOnePart
chemin: Morceau, « + » une partie de 20 mesures, juste comme sa voix muette | test: T1808AddPartTest#aPartJustAsLongAsItsSilentVoiceComesInOnePart
chemin: Morceau, « + » une partie de 32 mesures coupée par un crash, voix muette | test: T1808AddPartTest#aVeryLongPartCutByACrashComesInOnePart
chemin: Morceau, « Descendre » deux fois | test: T1808MoveTwiceTest#aSimplePartGoesDownTwoPlaces
chemin: Morceau, « Monter » deux fois | test: T1808MoveTwiceTest#aSimplePartGoesUpTwoPlaces
chemin: Morceau en lecture, « Descendre » deux fois | test: T1808MoveTwiceTest#aPartGoesDownTwoPlacesWhileTheSongPlays
chemin: Morceau, partie repliée, « Descendre » deux fois | test: T1808MoveTwiceTest#aFoldedPartGoesDownTwoPlaces
chemin: Morceau, bout déplié, « Descendre » deux fois | test: T1808MoveTwiceTest#anUnfoldedPieceGoesDownTwoPlaces
chemin: Morceau, liste « Ajouter », téléphone | test: T1808AddListTest#onAPhone
chemin: Morceau, liste « Ajouter », petit téléphone, gros texte | test: T1808AddListTest#onASmallPhoneWithBigText
chemin: Morceau vide, liste « Ajouter » | test: T1808AddListTest#fromAnEmptySong
chemin: Long morceau, liste « Ajouter » | test: T1808AddListTest#inALongSong
chemin: Tablette, liste « Ajouter » | test: T1808AddListTest#onATablet
corrige: V2-033 | gravité: moyen
corrige: V2-107 | gravité: moyen
corrige: V2-043 | gravité: moyen
corrige: V2-068 | gravité: moyen
corrige: V2-034 | gravité: moyen
corrige: V2-052 | gravité: moyen
corrige: V2-158 | gravité: moyen
corrige: V2-055 | gravité: moyen
corrige: V2-079 | gravité: moyen
