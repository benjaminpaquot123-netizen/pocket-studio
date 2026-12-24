# Rapport du lot C18T-N12 (correcteur) : trois graves du tour 18 et restes du Remix et du Live

Branche `eq/c18t-n12`, partie de `eq/c18t-n7` (3623dd23f). Fusionnées : `eq/c18t-n6` (4187fb741), `eq/c18t-71` (9026ef8c0), `eq/c18t-77` (6f3fe2631), `eq/c18t-n9` (6ea050c98) ; `origin/ccr-80af1a1b-mn0wec` et `eq/base-c18t` déjà contenues. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Graves : rouge 6885dfb02 (12 tests, 8 rouges, 4 témoins), vert 8520ff278. Gênes : rouge f9fdbf3ca (23 tests, 16 rouges, 7 témoins ou déjà verts), vert cb5dcacaa. Aucun point « déjà fait ».

| Point | Défaut | État |
|---|---|---|
| 1 | V2-001, grave, « Envoyer encore » | tenté : la copie va sur le premier pad live libre et le message le nomme ; aucun libre : « Les 16 pads live sont pris : vides-en un dans Live › Pads. » |
| 2 | V2-002, grave, « Accords du morceau » | tenté : le retour demande « Appliquer à tout le morceau » ou « Annuler » ; ne contredit pas C18T-79 |
| 3 | V2-003, grave, « annuler » d'une boucle rangée en Pad Live | tenté : la question est posée aussi après être sorti et revenu ; une limite |
| 4 | Reste de C18T-71, boucle agrandie pendant l'essai d'une mesure | tenté, retouches à la main comprises ; `Project.kt` accordé par le chef pour `withSteps` (voir « Point 4 : la suite ») ; des limites |
| 5 | Reste de C18-rythme-174, briques neuves en 3/4 ou 6/8 | tenté aux trois endroits de la fiche |
| 6 | Reste de C18T-N6, copie dans une brique vide placée avant l'original | tenté pour les copies faites à partir de maintenant ; une limite |
| 7 | Reste de C18T-N6, projet enregistré avant la réparation | tenté : reposer un passage dans la case suffit ; une limite |
| 8 | « Crash 808 », « Drop 2 808 » dans les autres langues | tenté, « Drop B » aussi |
| 9 | Reste de C18T-77, case allumée des pads | tenté |

tests: C18tN12CopiesTest, C18tN12ChordsAskTest, C18tN12TakeUndoBackTest, C18tN12LiveRemixTest, C18tN12SceneNameTest, C18tN12HeardCellTest, C18tN6LiveRemixTest

(Les points 4 à 6 ont aussi leurs tests dans project-model : `C18tN12MetreTest`, `C18tN12PartsTest`.)

fichiers: app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/session/SongChords.kt, app/src/main/java/com/pocketstudio/app/ui/TopBar.kt, app/src/test/java/com/pocketstudio/app/live/C18tN12LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/live/C18tN6LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18tN12TakeUndoBackTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN12CopiesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18tN12HeardCellTest.kt, app/src/test/java/com/pocketstudio/app/session/C18tN12ChordsAskTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18tN12SceneNameTest.kt, docs/decisions/c18t-n12.md, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN12MetreTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN12PartsTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt

chemin: Remix, Découpe, « Envoyer encore » | test: C18tN12CopiesTest#sendAgainPutsACopyOnAnotherFreePadAndSaysWhich
chemin: Remix, Découpe, « Envoyer encore » avec plusieurs bouts | test: C18tN12CopiesTest#sendAgainCopiesEveryPieceChosen
chemin: Remix, Découpe, « Envoyer encore », aucun pad libre | test: C18tN12CopiesTest#withNoPadFreeNothingIsPromised
chemin: Remix, Découpe, plus de copies que de pads libres | test: C18tN12CopiesTest#aCopyLeftWithoutAPadIsSaid
chemin: Accords du morceau, essai puis retour, garder | test: C18tN12ChordsAskTest#backAsksAndKeepingKeepsThem
chemin: Accords du morceau, essai puis retour, annuler | test: C18tN12ChordsAskTest#backAsksAndRefusingPutsTheOldOnesBack
chemin: Accords du morceau, sortir de la question | test: C18tN12ChordsAskTest#leavingTheQuestionGoesBackToTheSheet
chemin: Pad Live, boucle rangée, sortir, revenir, « annuler » | test: C18tN12TakeUndoBackTest#undoStillAsksOncePadLiveWasLeftAndOpenedAgain
chemin: Pad Live, « annuler » d'un autre changement fait dehors | test: C18tN12TakeUndoBackTest#anotherChangeMadeOutsideIsUndoneWithoutTheLoopsQuestion
chemin: Live, grille Remix, passage reposé dans un ancien projet | test: C18tN12LiveRemixTest#aProjectSavedBeforeTheRepairPlaysTheCellPutAgain
chemin: Live, grille Remix, briques ajoutées en 3/4 | test: C18tN12LiveRemixTest#theBricksAddedInThreeFourLastABar
chemin: Barre du haut et briques, noms « 808 » en langue étrangère | test: C18tN12SceneNameTest#a808SceneKeepsItsName
chemin: Rythme, grille des pads, case allumée | test: C18tN12HeardCellTest#thePadsGridLightsTheCellHeardWhenTheDrumsCarryOn
chemin: Rythme, « Tous les pads », case allumée | test: C18tN12HeardCellTest#allPadsLightsTheCellHeardWhenTheDrumsCarryOn

corrige: V2-001 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; le test refait le geste, rouge (6885dfb02) puis vert (8520ff278) : C18tN12CopiesTest#sendAgainPutsACopyOnAnotherFreePadAndSaysWhich
corrige: V2-002 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; le test refait le geste, rouge (6885dfb02) puis vert (8520ff278) : C18tN12ChordsAskTest#backAsksAndKeepingKeepsThem
corrige: V2-003 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; le test refait le geste, rouge (6885dfb02) puis vert (8520ff278) : C18tN12TakeUndoBackTest#undoStillAsksOncePadLiveWasLeftAndOpenedAgain

## Ancien test remplacé

- `C18tN6LiveRemixTest#controlAnotherPassageInTheSameCellMovesNothing` exigeait qu'une case déjà pleine ne change rien au morceau : c'est le défaut du point 7. Il devient `anotherPassageInTheSameCellIsTheOnePlayed`. Phrase qui le remplace : « Un projet enregistré avant la réparation profite aussi de la bonne écoute du morceau. »

## Décisions

`docs/decisions/c18t-n12.md` ; une décision de `c18t-71.md` (coups laissés de côté par un essai de mesure) y est citée et remplacée sur un point.

## Résultats

- `:project-model:test` en entier sur 513361b9b : 2300 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité, nommé par la fiche ; ce lot n'ajoute aucune phrase et n'écrit aucun catalogue).
- 274 classes de l'appli qui citent les écrans touchés, et les classes `CaptureMatrix*`, sur 513361b9b : 2240 tests, 412 sautés (411 dans trois classes de captures d'écran, 1 siège), 2 rouges, tous deux dans `GestureBudgetTest` (`changingATracksSoundFromItsNameIsTwoGestures`, `changingASoundFromTheReadyCardIsTwoTouches`).
- **Ces 2 rouges viennent de `eq/c18t-77`, pas de ce lot ; ils ne sont pas dans la liste d'héritage de la fiche.** Preuve : verts à mon départ (3623dd23f) et après la fusion de n6 (4fdcf266e), rouges sur les têtes propres de 77 (00970a5de et 6f3fe2631). À rendre à l'équipe de 77 : aucun fichier de ce lot ne les répare.
- Garde transverse sur 513361b9b : côté appli verte (48 classes, 757 tests) ; part langues (`KoreanRegisterTest`, `I18nCatalogTest`) rouge, donc code de sortie 1. La garde ne nomme pas la méthode ; dans le passage entier du modèle, sur le même commit, ces deux classes n'ont qu'un rouge, `noTranslationIsLeftUnused`.
- Self-test du banc sur 513361b9b : vert, 401 verts, 0 rouge, 168 sautés (sièges).

## Point 4 : la suite

La première relecture (sur 27dcb921a) a trouvé un grave : une boucle agrandie pendant l'essai, retouchée à la main, puis encore agrandie ou raccourcie, perdait les coups laissés de côté. La cause était dans `DrumPattern.withSteps` (`Project.kt`), hors de la fiche ; le chef a accordé ces lignes.

- Rouge 640b1f5c5 (2 tests), vert fbfcadfc0 : `withSteps` garde la mémoire de l'essai même quand les mesures ajoutées ont été retouchées.
- Rouge aefb8c3d8 (1 test), vert 513361b9b, trouvé en vérifiant : la même boucle raccourcie sous la longueur de l'essai perdait un coup de sa mesure cachée, une fois rallongée. Réparé dans `Scenes.kt` seul.
- Tests : `C18tN12MetreTest#aGrownLoopChangedByHandThenGrownAgainLosesNothing`, `#aGrownLoopChangedByHandThenShortenedLosesNothing`, `#theHiddenBarOfAGrownLoopChangedByHandWaitsWhole`.

## Limites

- Point 3 : sortir de Pad Live pendant que la boucle est encore en train de se ranger n'est pas gardé : au retour, « annuler » l'efface alors sans question.
- Point 4 : une boucle agrandie puis retouchée à la main, trop longue pour tenir (256 pas) une fois rendue à la mesure d'avant, passe par la conversion ordinaire ; les coups laissés de côté peuvent alors manquer.
- Point 4, mesure plus longue (première relecture, constat 2) : boucle 4/4, essai du 5/4, Longueur 2, retour en 4/4 : la mesure 2 garde les places du 5/4, son rythme est décalé. Aucun coup n'est effacé, et le 5/4 revient pareil. C'est la conversion ordinaire d'une boucle de plusieurs mesures, déjà là avant le lot.
- Point 4 (première relecture, constat 4) : des coups cachés d'une boucle raccourcie avant l'essai peuvent revenir quelques pas plus loin. Non pris (détail).
- Point 4, **gêne élargie par ce lot** (relecture finale, constat 1) : boucle agrandie pendant l'essai, pad effacé, puis longueur changée : au retour à la mesure d'avant, les coups laissés de côté de ce pad reviennent. Avant ce lot, ils ne revenaient que sans changer la longueur. « Effacer » (`RhythmViewModel.clearPad`, fichier interdit) devrait aussi vider `metreBefore.under` pour ce pad ; import MIDI (`MidiFile.kt:436`) et `PartIntents.kt:178` à regarder de même.
- Point 4, détail neuf de ce lot (constat 2) : dans un cas rare, « Remplir » après avoir raccourci s'arrête avant la fin de la partie cachée (`Project.kt:419`). Non pris (détail).
- Point 4, gênes anciennes, identiques avant ce lot (constats 3 et 4) : essai d'une mesure plus longue puis Longueur 1, des coups de la mesure 2 manquent au retour ; trois mesures essayées à la suite avec des changements de longueur déplacent des coups. Un coup répété en trop, très rare (constat 5, détail).
- Point 5 : même idée vue à `SongSections.kt:120` (une partie neuve créée sans la mesure du morceau), hors liste, non prise.
- Point 6 : une copie déjà enregistrée avant l'original n'est toujours pas reconnue : rien ne la distingue de « Drop » suivi de « Drop 2 », deux parties voisines que N6 sépare exprès (`theFillLeftByDrop2IsNotTheOneOfDrop`).
- Point 7 : rien ne se répare à l'ouverture d'un ancien projet, il faut reposer un passage dans la case. Un passage lancé exprès dans une prise, pour une brique de la même famille, est alors remplacé par la case reposée.
- Rien n'a été vu sur un téléphone.
