# Lot C18T-09 : rapport

Branche : `eq/c18t-09`, partie de `eq/paquet-47` (ad557a3e). Fiche : `docs/lots/C18T-09.md`. Décisions : `docs/decisions/c18t-09.md`. Dernier code : 377e76c2. Les deux bases n'ont pas avancé depuis.

## Défauts

Tous rouges avant correction, aucun « déjà fait ».

| Défaut | État | Preuve |
|---|---|---|
| C18-remix-02 (les bouts des autres passages restent) | tenté | C18t09CutToolsTest#attacksOnTheBeginningKeepTheEndsPieces, C18t09CutToolsTest#tooManyPiecesFoundAreRefusedInWords |
| C18-remix-01 (la coupe en mesures dit où elle s'arrête) | tenté | C18t09CutToolsTest#barsOnALongSongReachItsEndOrSayTheyStop |
| C18-remix-109 (la boucle fait des temps entiers, sans manger le voisin) | tenté | C18t09CutModelTest#aLoopNextToAnotherPieceLastsAWholeNumberOfBeats, C18t09CutModelTest#aLoopBetweenTwoNeighboursTakesTheLongestPlaceThatFitsIt |
| C18-remix-150 (« Un bout » tout seul : une mesure, sur un temps) | tenté | C18t09CutModelTest#theFirstPieceIsAWholeBarWhenTheFirstBeatComesLate, C18t09CutModelTest#theFirstPieceOfAnOldProjectStartsOnABeatToo |
| C18-remix-06 (« Début » et « Fin » : jamais une miette) | tenté | C18t09CutToolsTest#endOnAPhraseOffTheBeatNeverLeavesASliver, C18t09CutToolsTest#startNearTheEndOfAPhraseOffTheBeatNeverLeavesASliver |
| C18-remix-07 (↶ défait ce qu'on voit) | tenté | C18t09CutToolsTest#undoWhileTheDrumsAreShownNeverUndoesTheVoiceUnseen, C18t09CutModelTest#undoingACutFromOnePieceShowsThePiecesAgain |
| C18-remix-03 (64 bouts : l'écran le dit) | tenté | C18t09CutToolsTest#aCutWithSixtyFourPiecesIsMadeOrRefusedInWords |
| C18-remix-04 (« Couper ici » coupe le bout sous la tête) | tenté | C18t09CutToolsTest#cutHereInsideAPhraseCutsThatPhraseOrSaysWhyNot |
| C18-remix-107 (« Enlever » retire les bouts montrés cochés) | tenté | C18t09CutModelTest#removeTakesTheTickedPieceEvenAfterItsEndWasMoved, CutZoomGestureTest#removeAfterTouchesTakesThePiecesShownTicked |
| C18-remix-08 (la marque « boucle » part quand le bout n'est plus d'un temps entier) | tenté | C18t09CutToolsTest#aLoopWhoseEndIsMovedOffTheBeatNoLongerSaysLoop, C18t09CutModelTest#aLoopShortenedByANewAutoCutNoLongerSaysLoop |
| C18-remix-05 (couper dans un vide : l'écran le dit) | tenté | C18t09CutToolsTest#aToolInTheSilenceBetweenTwoPhrasesSaysWhyNothingHappens |
| C18-remix-64 (« Enlever » après ↶) | tenté | C18t09CutModelTest#removeTakesThePieceTheUndoTickedAgain |
| V1-158 (toucher la courbe ne coche rien) | non pris | `CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads` exige le contraire et n'est pas dans la liste du lot ; les décisions passées se contredisent : au chef de trancher |

corrige: C18-remix-02 | gravité: grave | rejeu impossible : les sièges sont suspendus, preuve par test de l'écran seulement
corrige: C18-remix-01 | gravité: moyen
corrige: C18-remix-109 | gravité: moyen
corrige: C18-remix-150 | gravité: moyen
corrige: C18-remix-06 | gravité: moyen
corrige: C18-remix-07 | gravité: moyen
corrige: C18-remix-03 | gravité: moyen
corrige: C18-remix-04 | gravité: moyen
corrige: C18-remix-107 | gravité: moyen
corrige: C18-remix-08 | gravité: mineur
corrige: C18-remix-05 | gravité: mineur
corrige: C18-remix-64 | gravité: mineur
ne corrige pas: V1-158 : un test ancien hors de la liste des fichiers exige le contraire

## Ce qui n'est pas vert

Rien dans ce qui a été joué. Les rouges hérités annoncés par le chef ne sont pas apparus dans les classes jouées ici.

## Ce qui reste

- V1-158 : tant que toucher la courbe coche le bout, « Enlever » retire tous les bouts touchés pour écouter (montrés cochés ; ↶ les rend). Avant ce lot, seul celui sous la ligne orange partait. Même cause : toucher un bout, « Couper ici », puis « Enlever » retire les deux moitiés.
- Neuf, détail : choisir « Attaques », puis « Un bout » avant la fin de la recherche ; si la coupe est refusée, l'écran quitte « Un bout » tout seul (`CutScreen.kt`, `autoCut`). Correction possible : ne remettre l'ancien mode que si le menu n'a pas changé entre-temps.
- Déjà là avant : « Phrases », puis « Attaques », puis ↶ : les bouts de « Phrases » reviennent, mais le menu dit encore « Attaques ». Même décalage quand rien n'est trouvé.
- Déjà là avant : « Mesures » sur toute une chanson de plus de 64 mesures remplace aussi les anciens bouts placés après l'arrêt ; le message dit seulement « Coupé jusqu'à … » (↶ les rend).
- « Coupé jusqu'à … » s'affiche à tort au retour sur « Mesures » si la piste a 64 bouts faits à la main.
- Chanson très courte : le premier bout peut être hors d'un temps ou plus court qu'une mesure. Un bout de moins de 100 ms ne se coupe pas, alors que le message dit d'éloigner la ligne.
- Tests : plusieurs acceptent n'importe quel message de l'écran ; le refus de la boucle faute de place n'est pas nommé par un test ; aucun test ne tombe si on retire le filtre des temps entiers dans `Cuts.loopPiece`.
- Clés orphelines : aucune du lot.

## Tests

tests: com.pocketstudio.app.remix.C18t09CutModelTest com.pocketstudio.app.remix.C18t09CutToolsTest com.pocketstudio.app.remix.CutZoomGestureTest com.pocketstudio.app.ArchitectureRulesTest

Verts sur 377e76c2 : les 56 classes de l'appli qui touchent la coupe (dont les quatre ci-dessus), `:project-model:test` en entier (424 classes).
Garde transverse entière : verte (48 classes, 754 tests).
Self-test du banc : joué sur ce commit de rapport, résultat dans le « fini ».
Tests anciens changés : les quatre `CutZoomGestureTest#removeAfterTouches…`, réécrits d'après C18-remix-107. `RemixLeftThumbSeatTest` n'a pas eu besoin de changer.
Captures regardées entières, non commitées : écran de coupe avec chacun des messages (arrêt à 64, trop près du bord, piste pleine, vide sous la ligne, trop de bouts).
Captures de référence de l'appli : pas comparées ici.

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutWave.kt, app/src/test/java/com/pocketstudio/app/remix/C18t09CutModelTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t09CutToolsTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutZoomGestureTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongCuts.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/, project-model/src/main/resources/i18n/

Les deux dossiers `i18n/` viennent du commit des zones de texte (cherry-pick de C18T-01) ; ce lot n'y écrit que `c18t_09.json`, en 14 langues.

chemin: Découper la chanson (les bouts des autres passages restent) | test: C18t09CutToolsTest#attacksOnTheBeginningKeepTheEndsPieces
chemin: Découper la chanson (les bouts des autres passages restent) | test: C18t09CutToolsTest#tooManyPiecesFoundAreRefusedInWords
chemin: Découper la chanson (la coupe en mesures dit où elle s'arrête) | test: C18t09CutToolsTest#barsOnALongSongReachItsEndOrSayTheyStop
chemin: Découper la chanson (la boucle fait des temps entiers, sans manger le voisin) | test: C18t09CutModelTest#aLoopNextToAnotherPieceLastsAWholeNumberOfBeats
chemin: Découper la chanson (la boucle fait des temps entiers, sans manger le voisin) | test: C18t09CutModelTest#aLoopBetweenTwoNeighboursTakesTheLongestPlaceThatFitsIt
chemin: Découper la chanson (« Un bout » tout seul : une mesure, sur un temps) | test: C18t09CutModelTest#theFirstPieceIsAWholeBarWhenTheFirstBeatComesLate
chemin: Découper la chanson (« Un bout » tout seul : une mesure, sur un temps) | test: C18t09CutModelTest#theFirstPieceOfAnOldProjectStartsOnABeatToo
chemin: Découper la chanson (« Début » et « Fin » : jamais une miette) | test: C18t09CutToolsTest#endOnAPhraseOffTheBeatNeverLeavesASliver
chemin: Découper la chanson (« Début » et « Fin » : jamais une miette) | test: C18t09CutToolsTest#startNearTheEndOfAPhraseOffTheBeatNeverLeavesASliver
chemin: Découper la chanson (↶ défait ce qu'on voit) | test: C18t09CutToolsTest#undoWhileTheDrumsAreShownNeverUndoesTheVoiceUnseen
chemin: Découper la chanson (↶ défait ce qu'on voit) | test: C18t09CutModelTest#undoingACutFromOnePieceShowsThePiecesAgain
chemin: Découper la chanson (64 bouts : l'écran le dit) | test: C18t09CutToolsTest#aCutWithSixtyFourPiecesIsMadeOrRefusedInWords
chemin: Découper la chanson (« Couper ici » coupe le bout sous la tête) | test: C18t09CutToolsTest#cutHereInsideAPhraseCutsThatPhraseOrSaysWhyNot
chemin: Découper la chanson (« Enlever » retire les bouts montrés cochés) | test: C18t09CutModelTest#removeTakesTheTickedPieceEvenAfterItsEndWasMoved
chemin: Découper la chanson (« Enlever » retire les bouts montrés cochés) | test: CutZoomGestureTest#removeAfterTouchesTakesThePiecesShownTicked
chemin: Découper la chanson (la marque « boucle » part quand le bout n'est plus d'un temps entier) | test: C18t09CutToolsTest#aLoopWhoseEndIsMovedOffTheBeatNoLongerSaysLoop
chemin: Découper la chanson (la marque « boucle » part quand le bout n'est plus d'un temps entier) | test: C18t09CutModelTest#aLoopShortenedByANewAutoCutNoLongerSaysLoop
chemin: Découper la chanson (couper dans un vide : l'écran le dit) | test: C18t09CutToolsTest#aToolInTheSilenceBetweenTwoPhrasesSaysWhyNothingHappens
chemin: Découper la chanson (« Enlever » après ↶) | test: C18t09CutModelTest#removeTakesThePieceTheUndoTickedAgain
