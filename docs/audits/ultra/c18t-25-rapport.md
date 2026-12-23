# C18T-25 : rapport

Branche `eq/c18t-25`, partie de `eq/base-c18t` (`ddcdae61`). Rouge : `ed3cbc04`. Vert : `4c1c26d8`. Intégration `f63bece5` fusionnée : `96706739`. Suite d'une première relecture neuve (1 grave) : rouge `b9bbf7dc`, vert `2f982b56`. État des 15 défauts : « tenté ». Aucun « déjà fait » : au départ, 33 tests, 25 rouges, au moins un par défaut.

## Ce qui change
- Fin, fondu et montée se posent sur la bonne partie, que la courbe compte en mesures ou en temps ; sur une partie d'une mesure, la pente est dans la mesure.
- La montée finit juste avant la partie choisie ; les mesures ajoutées pour elle jouent comme la partie d'avant.
- Pas de deuxième fill (même après une variation) ni de deuxième « Fin ». « Ajouter une fin » est grisé quand le morceau a la sienne.
- Le passage de la chanson remixée continue quand on coupe une partie ou qu'on ajoute un Fill.
- L'énergie ne touche que la partie choisie. Quand la partie est en plusieurs morceaux d'énergies différentes, un bouton « Énergie N sur tout « Drop » » la porte à tous en une touche, annulable d'un coup.
- La chanson remixée posée sur une partie la suit ; la voix qui part un peu avant le « 1 » suit sa partie ; toutes les prises gardées bougent, chacune depuis sa place, aussi au changement de mesure.
- La confirmation de « Retirer la partie du morceau » vient en entier à l'écran. « OK » tient sur une ligne.
- Un nom long garde son numéro de variation. Le fondu déjà là se dit ; un fondu trop loin dans le morceau (au-delà de la mesure 255) aussi.

## Ancien test changé
`PartIntentsTest#theEnergyOfAPartGoesToAllItsPieces` exigeait le défaut V1-058 (règle C3). Il devient `theEnergyOfAPartStaysOnThatPiece`, qui cite la phrase « l'énergie des autres parties affichées ne bouge pas ».

## À savoir
- Énergie depuis une ligne repliée de la structure : la pastille change la première pièce, le bouton « sur tout » change la partie entière (`SessionScreen.kt` est hors liste, la ligne repliée ouvre toujours la première pièce).
- `RhythmViewModel.kt:4005` (interdit) appelle `refusal()` sans le projet : par ce chemin, le message donne les deux raisons possibles (« déjà là, ou les 16 courbes sont prises »).
- Une « Fin » se reconnaît à son nom (« Fin », « Fin 2 »). Renommée par l'utilisateur, elle n'est pas reconnue.
- Les images de référence de la fiche de partie peuvent différer ; aucune n'est commitée.
- Fusion de l'intégration : un seul conflit, `PadLiveScreen.kt`, réglé comme prévu en gardant les deux déclarations.
- Clés orphelines de ce lot : aucune. Les quatre clés de `c18t_25.json` servent.

## Reste, vu par la relecture neuve de `2f982b56` (0 bloquant, 0 grave), non pris
- gêne : « Fill à la fin » est grisé à tort sur une partie suivie d'un fill d'une mesure venu d'une autre partie de même racine de nom (« Drop 1 » puis « Drop 2 »), ou de deux parties sans nom (`PartIntents.kt`, `endsOnFill`).
- gêne : la chanson posée sur le Drop arrive à 0 quand on retire tout ce qui précède ; si l'on ajoute ensuite une partie devant, elle reste à 0 (`Arrangement.kt`, choix « posée à 0, elle y reste »).
- détail : une voix en avance sur le Refrain devenu première partie part à 0, deux temps trop tard au plus.
- détail : après « Énergie N sur tout », le message nomme la pièce ouverte, pas toute la partie, et ne nomme pas la variante « + » créée.
- détail : une montée ajoutée après la seconde moitié d'une partie coupée repart du début de la boucle.
- détail : sur une pièce qui garde un son au niveau 1, le bouton « sur tout » propose le niveau relu (2).
- détail : fondu touché deux fois sur une partie à cheval sur la mesure 256 : le message parle des 16 courbes.
- détail : en italien, polonais, turc et arabe, deux mots pour « fondu » dans nos quatre textes ; en turc et en polonais, celui du message « premières mesures » est approximatif.

## Tests (code `2f982b56`)
- Appli : lot, anciens tests des fichiers touchés et six CaptureMatrix* : 774 tests, 0 rouge.
- `:project-model:test` entier : 1715 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés d'autres lots).
- `garde-transverse.sh` : 754 tests, 2 rouges hérités (le même, et `Tour8KeyboardBigFontTest#phone360At200`).
- Fiche de la partie regardée entière à 360 dp, texte normal et à 200 %.
- Self-test vert : 391 verts, 0 rouge, 168 sautés (tous connus).

tests: *C18t25EarlyVoiceTest, *C18t25OtherTakesTest, *C18t25PartLengthOkTest, *C18t25PartSheetTest, *C18t25RemixPlaceTest, *C18t25RemoveConfirmTest, *C18t25WholeEnergyTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/test/java/com/pocketstudio/app/C18t25EarlyVoiceTest.kt, app/src/test/java/com/pocketstudio/app/C18t25OtherTakesTest.kt, app/src/test/java/com/pocketstudio/app/C18t25PartLengthOkTest.kt, app/src/test/java/com/pocketstudio/app/C18t25PartSheetTest.kt, app/src/test/java/com/pocketstudio/app/C18t25RemixPlaceTest.kt, app/src/test/java/com/pocketstudio/app/C18t25RemoveConfirmTest.kt, app/src/test/java/com/pocketstudio/app/C18t25WholeEnergyTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Arrangement.kt, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongTimeline.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t25PartsModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/PartIntentsTest.kt, project-model/src/main/resources/i18n/, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, docs/decisions/c18t-25.md, docs/audits/ultra/c18t-25-rapport.md, docs/audits/ultra/c18t-25-relecture.md
chemin: Morceau, fiche de la partie, ajouter une fin | test: C18t25PartSheetTest#aSongWithItsEndingOffersNoOther
chemin: Morceau, fiche de la partie, Fill touché deux fois | test: C18t25PartSheetTest#aSecondTouchOnFillIsNotAnotherFill
chemin: Morceau, fiche de la partie, montée avec mesures ajoutées | test: C18t25PartSheetTest#theAddedBarsOfABuildUpSoundLikeThePartBefore
chemin: Morceau, fiche de la partie, fondu déjà là | test: C18t25PartSheetTest#aFadeAlreadyThereIsNotSaidToLackACurve
chemin: Morceau, fiche de la partie, énergie sur toute la partie | test: C18t25WholeEnergyTest#theEnergyOfAPieceGoesToTheWholePartInOneTouch
chemin: Morceau, fiche de la partie, Fill après une variation | test: C18t25PartSheetTest#aVariationKeepsTheFillItEndsOn
chemin: Morceau, fiche de la partie, longueur | test: C18t25PartLengthOkTest#theOkOfThePartLengthIsOneWord
chemin: Morceau, fiche de la partie, Retirer, téléphone court | test: C18t25RemoveConfirmTest#theQuestionShowsWholeOnASmallPhone
chemin: Morceau, fiche de la partie, Retirer, téléphone couché | test: C18t25RemoveConfirmTest#theQuestionShowsWholeLyingDown
chemin: Remix, la chanson posée sur le Drop | test: C18t25RemixPlaceTest#aLongerIntroKeepsTheSongOnTheDrop
chemin: Remix, passage d'une partie coupée | test: C18t25RemixPlaceTest#aPassageOfTheSongGoesOnWhenThePartIsCut
chemin: Remix, passage sous un Fill | test: C18t25RemixPlaceTest#aPassageOfTheSongGoesOnUnderTheFill
chemin: Pistes audio, voix avant le « 1 » | test: C18t25EarlyVoiceTest#aLongerIntroMovesTheRefrainWithItsVoice
chemin: Pistes audio, autre prise | test: C18t25OtherTakesTest#theOtherTakeStartsWhereTheFirstDid
corrige: C18-morceau-01 | gravité: moyen
corrige: C18-morceau-02 | gravité: moyen
corrige: C18-morceau-03 | gravité: moyen
corrige: C18-morceau-07 | gravité: moyen
corrige: C18-morceau-05 | gravité: moyen
corrige: C18-morceau-04 | gravité: moyen
corrige: C18-remix-138 | gravité: moyen
corrige: V1-058 | gravité: moyen
corrige: C18-remix-137 | gravité: moyen
corrige: C18-remix-135 | gravité: moyen
corrige: C18-remix-118 | gravité: moyen
corrige: V1-020 | gravité: moyen
corrige: C18-morceau-06 | gravité: mineur
corrige: C18-morceau-08 | gravité: mineur
corrige: C18-langues-19 | gravité: mineur
