# Rapport du lot T18-11 (correcteur) : les barres, et « Annuler » pendant la découpe, 9 gênes

Branche `eq/t18-11`, partie de dd0573e0486699721a60c29436e915b310329999, qui contient déjà le paquet 52 (78733ee77a) : rien à fusionner. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).

| Point | État | Preuve (rouge, puis vert) |
|---|---|---|
| V2-020, « Annuler » après une coupe | tenté | T1811CutTest#undoAtTheThumbTakesTheLastCutBackAndRedoGivesItAgain, #aTempoChangedAfterTheCutIsTakenBackFirst, #aCutTakenBackDoesNotComeBackOnceTheScreenIsClosed, #cutsAndTheTempoGoBackOneByOneAndComeAgain, #aCutOfALibrarySongIsTakenBackAtTheThumbToo ; T1811CutTurnTest#aCutThatLeavesTheProjectAloneLightsTheBars |
| V1-110, le tempo dans « Découper la chanson » | tenté | T1811CutTest#theTempoSheetOpensOverTheCut |
| V2-137, la partie annoncée au Live | tenté | T1811BarsTest#theLiveSaysThePartItsPlayWillPlay, #thePartOfTheLiveIsReadInArabicWithBigLetters |
| V2-111, les boucles des pads dans Structure | tenté | T1811BarsTest#structureNamesTheLoopsOfThePadsAndStopsThem, #theLoopsOfThePadsAreNamedWhileTheSongPlays, #theLoopsOfThePadsReadWholeInArabicWithBigLetters |
| V2-009, un solo ne pousse plus les pistes | tenté | T1811BarsTest#aSoloLeavesTheTracksWhereTheyAre |
| V2-004, « Plus » au même endroit | tenté | T1811BarsTest#plusKeepsItsPlaceInEveryTab |
| V2-024, les pads visibles avant la fin du décompte | tenté | T1811BarsTest#thePadsChosenToRecordStandWholeOnTheScreen |
| V2-028, la création des fichiers dite en haut | tenté | T1811BarsTest#theFilesBeingMadeAreSaidAtTheTopOfEveryTab, #theFilesBeingMadeAreSaidOverTheLive ; T1811CutTest#theFilesBeingMadeAreSaidOverTheCut |
| V2-013, « Plus » annonce sa suite | tenté | T1811BarsTest#plusSaysThereIsMoreBelow, #plusSaysThereIsMoreBelowUnderASmallCard |

Sans rouge à eux : `#aTempoChangedAfterTheCutIsTakenBackFirst`, ajouté après le vert de V2-020, et `#aCutOfALibrarySongIsTakenBackAtTheThumbToo`, vert d'emblée.

## Ce qui change

- Écran de découpe : ↶ et ↷ des barres défont et remettent la dernière coupe. Un geste plus récent sur le morceau s'annule d'abord, puis la coupe, un par un. Une coupe défaite ne revient pas quand on ferme l'écran.
- Écran de découpe : le tempo ouvre son panneau par-dessus.
- Live, à l'arrêt : le bandeau dit la partie que ▶ va jouer, « en boucle ».
- Hors du Live : le bandeau nomme les boucles de pads qui jouent, avec un ■, que le morceau joue ou non, même à 360 dp avec un solo et « ⟳ » allumé.
- Solo : une pastille dans le bandeau, plus de bande dessous.
- Barre du pouce : « Plus » toujours au bout, même largeur.
- « Enregistrer › Les pads » : la page se place seule, les pads entiers et hors du fondu du haut.
- Barre du haut : un trait qui avance et « 40 % » pendant la création des fichiers, dans tous les onglets. Au Live, sur la ligne du temps en grand, les pads en grand, la découpe et Pad Live, le trait seul passe tout en haut.
- « Plus » : la pastille « ↓ n autres » quand la liste continue.

Aucun texte neuf : `t18_11.json` reste vide dans les 14 langues. Choix et retours arrière : `docs/decisions/t18-11.md`.

## Test ancien modifié

`GestureBudgetTest` : la bande `solo_banner` y devient la pastille `solo_chip`, au nom de la phrase V2-009 « Je mets un solo : les boutons des pistes restent en place. »

`ArchitectureRulesTest#oneUndoPath` : sa liste des fichiers qui savent annuler gagne `CutScreen.kt`, au nom de la phrase V2-020 « Je touche « Annuler » après une coupe : cette coupe est défaite, et « Rétablir » la remet. » `CutHand` y donne la main à l'un des deux historiques permis et n'en garde aucun lui-même ; le test y refuse maintenant les listes d'étapes usuelles (`ArrayDeque`, `mutableListOf`, `mutableStateListOf`), pas toutes les façons d'en écrire une. Il était rouge depuis le lot, vu au dernier passage seulement, quand la liste des tests de la découpe a été élargie.

## Trouvé en route

- La première garde transverse a pris deux défauts du lot : « en boucle » rogné au Live en arabe à 200 %, et une icône que le banc ne sait pas écrire. Réparés.
- La première réparation du mot arabe passait la garde, mais la capture montrait un mot réduit à un point. « départ », au même endroit, avait déjà ce défaut avant le lot. Réparés ensemble dans 9b4aa52e85, avec un test sur la taille dessinée. La garde ne voit pas ce genre de défaut : elle juge un mot rogné, pas un mot minuscule.
- V2-024 : la première version montrait la rangée du haut des pads entière, mais assombrie par le fondu de la page. Vu sur la capture, réparé dans 4adb20cb0d.
- Le commit 4e41a2c3c2 (vert V2-111) porte aussi le code de V1-110, V2-137 et V2-009, écrit dans les mêmes fichiers.
- Une première relecture neuve, sur 9b4aa52e85, a rendu 0 bloquant, 0 grave, 5 gênes et 4 détails. Trois phrases n'étaient tenues qu'en partie : une coupe défaite pouvait revenir en fermant l'écran (V2-020), rien ne disait la création des fichiers au Live et sur la découpe (V2-028), et à 360 dp les boucles perdaient leur nom quand le morceau jouait (V2-111). Tests rouges 2ec3012ec5 et e90f986f70, réparés dans 85bbf43dec, 62e97afad5 et 01d2cf79f0. Les tests rouges de V2-028 sont donc dans les deux commits rouges de V2-020b et V2-111b.
- Une deuxième relecture neuve, sur 01d2cf79f0, a rendu 0 bloquant, 1 grave. Une chanson de la bibliothèque se coupe sans toucher au projet : ↶ pouvait rester gris après la coupe, tant que rien d'autre ne redessinait la barre. Test rouge 7fd392dccc (T1811CutTurnTest), réparé dans 56630e409d. Dans l'appli, le parcours complet passait déjà par chance ; il est gardé comme test.

## Points laissés

- Clavier d'ordinateur : Ctrl+Z et Ctrl+Maj+Z, sur l'écran de découpe, défont encore le morceau, pas la coupe. `AppRootMidi.kt` n'est pas dans la fiche. Lignes voulues, dans `KeyShortcuts.Handler` (vers la ligne 122), avec `val history = barHistory(rhythmVm, context)` juste avant : `undo = history.undo,` et `redo = history.redo,`.
- Le ↶ dessiné dans l'écran de découpe lui-même défait toujours la dernière coupe, même si un tempo a été changé après. Les deux ↶ des barres suivent l'ordre des gestes.
- V2-004 : la barre du pouce n'existe pas au Live, sur les touches en grand quand l'écran fait moins de 700 dp de haut, ni sur les très petits écrans. C'était déjà le cas avant le lot. Partout où elle est là, « Plus » ne bouge pas.
- Une chanson de la bibliothèque est coupée, puis le projet est renommé (ou un autre geste qui réécrit tout l'historique) : ↶ défait d'abord une étape du projet, pas la coupe. Rien n'est perdu : « Rétablir » la remet, et le ↶ de l'écran de découpe marche.
- Couper à la main, « Annuler », puis demander des coupes par un mode (« Phrases »…) : « Rétablir » reste allumé, et le toucher remet l'ancienne coupe à la place des nouvelles. ↶ devrait rendre les nouvelles. Lu dans le code par la relecture, pas joué. Déjà ainsi avant le lot. Laissé : il faudrait retenir l'état du « Rétablir » du projet à chaque coupe, trop risqué en fin de lot pour un cas rare.
- V2-111 : les tests posent l'état des boucles à la main, sans vraie boucle qui sonne. V2-013 : « Plus » est monté seul, à la hauteur que laisse un tuto, pas sous un vrai tuto.
- V2-137 : le test vérifie ce que la bande annonce, pas ce que ▶ lance ensuite. Que ce soit la même partie est lu dans le code, pas prouvé par un test.
- V2-004 et V2-024 : testés à 780 dp de haut seulement, V2-004 en Mode simple seulement (en Mode Pro, le bouton du bout est « Partager »).
- Sous 400 dp de large, le solo n'est plus qu'une icône dans la bande : le nom de la piste ne s'y lit plus.
- Sur Pad Live et les pads en grand, le trait d'avancement n'a pas de test à lui : le même code est prouvé au Live et sur la découpe.
- V2-024 : si l'écran Rythme ne s'affiche pas après « Les pads », la page se place à la visite suivante seulement. Lu dans le code, pas joué. Cette visite peut tomber pendant une étape de tuto.
- V2-024 sous un tuto : « Enregistrer › Les pads » y fait aussi défiler la page, alors que le défilement voisin de `RhythmScreen.kt` s'en abstient sous le panneau du tuto. La grille demandée par l'étape peut sortir de la vue. Aucune étape trouvée ne demande ce geste ; ni testé, ni joué par le robot.
- `SoloBanner` reste dans `PlayStrip.kt` : l'appli ne l'appelle plus, quatre anciens tests l'affichent encore. À retirer avec eux.
- Page « Plus » défilée jusqu'au bout : un vide de 56 dp au plus sous la dernière entrée, place de la pastille.
- Rien n'a été vu sur un téléphone.

## Mesuré

- Sur 56630e409d (dernier code de l'appli) : tous les tests qui touchent la découpe, avec les deux parcours REMIX de 17 min : 604 tests, dont 139 sautés, 1 rouge, `ArchitectureRulesTest#oneUndoPath`, traité plus haut ; vert ensuite, avec les `T1811*` (26 tests, 0 rouge).
- Sur 01d2cf79f0 : bandeau, barre du haut, Live, `ScreenshotTest`, `BenchSelfTest` : 304 tests, 0 rouge. Seul `CutModel.kt` a changé depuis dans l'appli.
- Sur f10e668282 : garde transverse VERT, 48 classes, 757 tests, 0 rouge, dont 27 sautés, 15 min.
- Sur f10e668282 : `selftest.sh` vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Captures regardées en entier : Structure avec les boucles (à l'arrêt, morceau en lecture, avec solo, avec solo et « ⟳ »), à 360 dp en 100 % et 130 %, et à 800 dp ; Live pendant un export. Avant cela, sur 9b4aa52e85 : la découpe, Mix avec solo et export, « Plus », l'enregistrement des pads.
- Sur 78af0335d6 : `scripts/bench/tuto-sweep.sh`, parce que `RhythmScreen.kt` est un fichier partagé avec le tuto : 0 chapitre bloqué, 0 grave, 31 finitions déjà connues, aucune neuve. C'est le robot : aucun débutant n'a rejoué le tuto, et seule la partie écran affiche `RhythmScreen` : 32 vues du chapitre 3 de Techno, téléphone 360 et pliable ; ni tablette, ni couché, ni enregistrement. Ce balayage prouve donc peu sur V2-024.
- `:project-model:test` : pas lancé, aucun catalogue ni code du modèle n'a changé.

tests: T1811CutTest, T1811CutTurnTest, T1811BarsTest, GestureBudgetTest, ArchitectureRulesTest

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLivePage.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootRecord.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTabRemix.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootThumbBar.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTopBar.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt, app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt, app/src/main/java/com/pocketstudio/app/ui/TopBar.kt, app/src/main/java/com/pocketstudio/app/ui/UnderTopBar.kt, app/src/test/java/com/pocketstudio/app/ArchitectureRulesTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1811CutTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1811CutTurnTest.kt, app/src/test/java/com/pocketstudio/app/ui/GestureBudgetTest.kt, app/src/test/java/com/pocketstudio/app/ui/T1811BarsTest.kt, docs/decisions/t18-11.md, docs/audits/ultra/t18-11-rapport.md, docs/audits/ultra/sieges/t18/controle/tuto-sweep-t18-11/rapport.md, docs/audits/ultra/sieges/t18/controle/tuto-sweep-t18-11/comptes.txt, docs/audits/ultra/sieges/t18/controle/tuto-sweep-t18-11/validation.tsv, docs/audits/ultra/sieges/t18/controle/tuto-sweep-t18-11/text.tsv, docs/audits/ultra/sieges/t18/controle/tuto-sweep-t18-11/screen.tsv

chemin: Découper la chanson, « Annuler » et « Rétablir » | test: T1811CutTest#undoAtTheThumbTakesTheLastCutBackAndRedoGivesItAgain
chemin: Découper la chanson, coupes et tempo mêlés | test: T1811CutTest#cutsAndTheTempoGoBackOneByOneAndComeAgain
chemin: Découper une chanson de la bibliothèque, « Annuler » | test: T1811CutTest#aCutOfALibrarySongIsTakenBackAtTheThumbToo
chemin: Découper la chanson, tempo | test: T1811CutTest#theTempoSheetOpensOverTheCut
chemin: Découper la chanson, pendant un export | test: T1811CutTest#theFilesBeingMadeAreSaidOverTheCut
chemin: Live, bandeau à l'arrêt | test: T1811BarsTest#theLiveSaysThePartItsPlayWillPlay
chemin: Live, pendant un export | test: T1811BarsTest#theFilesBeingMadeAreSaidOverTheLive
chemin: Structure, boucles des pads | test: T1811BarsTest#structureNamesTheLoopsOfThePadsAndStopsThem
chemin: Structure, boucles des pads et morceau en lecture | test: T1811BarsTest#theLoopsOfThePadsAreNamedWhileTheSongPlays
chemin: Morceau, solo | test: T1811BarsTest#aSoloLeavesTheTracksWhereTheyAre
chemin: Barre du pouce, « Plus » | test: T1811BarsTest#plusKeepsItsPlaceInEveryTab
chemin: Enregistrer › Les pads | test: T1811BarsTest#thePadsChosenToRecordStandWholeOnTheScreen
chemin: Barre du haut, pendant un export | test: T1811BarsTest#theFilesBeingMadeAreSaidAtTheTopOfEveryTab
chemin: Page « Plus », sous un tuto | test: T1811BarsTest#plusSaysThereIsMoreBelow

controle: tuto-sweep-t18-11 | code testé: 78af0335d6 | bloqués: 0 | graves neufs: 0

La fiche dit « gêne » ; le pré-vol ne connaît que bloquant, grave, moyen et mineur : « moyen », comme les autres lots T18.

corrige: V2-020 | gravité: moyen
corrige: V1-110 | gravité: moyen
corrige: V2-137 | gravité: moyen
corrige: V2-111 | gravité: moyen
corrige: V2-009 | gravité: moyen
corrige: V2-004 | gravité: moyen
corrige: V2-024 | gravité: moyen
corrige: V2-028 | gravité: moyen
corrige: V2-013 | gravité: moyen
