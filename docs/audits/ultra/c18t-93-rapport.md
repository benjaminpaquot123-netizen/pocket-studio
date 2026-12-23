# Rapport du lot C18T-93 (correcteur) : le nettoyage de « Mes sons »

Branche `eq/c18t-93`, partie de `eq/c18t-06` (8163963e), qui contient déjà `origin/ccr-80af1a1b-mn0wec` du 2026-12-23. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : abc3e0ca, puis 393591c0. Vert : 2934689f, puis 31302480 (quatre constats d'une première relecture neuve : 0 bloquant, 0 grave, 4 moyens).

Le soupçon était fondé pour deux cas : liste absente, et liste lue en partie. Une heure après, le nettoyage effaçait les sons que la liste ne nommait plus.

| Cas de la fiche | État | Preuve (C18t93MySoundsCleanUpTest, project-model) |
|---|---|---|
| 1. Liste illisible, coupée, vide (0 octet) ou pleine de zéros | déjà bon (réglé par C18T-06) | anUnreadableList, aListCutInTheMiddle, anEmptyFile, aFileOfZeros : verts d'emblée |
| 1 bis. Fichier lisible mais sans liste (`{}`, ou liste nulle) | tenté | aFileWithoutItsList, aNullList : rouges puis verts |
| 2. Liste absente, sons présents | tenté | aLostList, aLostListThenANewSoundFirst : rouges puis verts |
| 3. Liste mise de côté, appli relancée, puis un son ajouté | déjà bon (réglé par C18T-06) | les tests du cas 1 jouent deux relances, un ajout, puis deux relances |
| 4. Liste lisible, des entrées refusées | tenté | anEntryWhoseIdIsRefused, anEntryWhoseFileIsRefused, twoEntriesWithTheSameId, anEntryThatNamesAnotherFile, whatARefusedEntrySaidIsNotLost : rouges puis verts |
| 4 bis. Deux entrées sur le même fichier (le son de l'autre n'est plus nommé) | tenté | twoEntriesOnTheSameFile, deletingOneOfTwoEntriesOnTheSameFileKeepsTheOther : rouges puis verts |
| 4 ter. Un second accident après un premier | tenté | whatARefusedEntrySaidIsNotLostAfterAFirstAccident : rouge puis vert ; témoin controlOneAccidentIsRememberedOnce |
| 5. Témoin : un vieux reste, liste saine | déjà bon | controlAnOldLeftoverBesideAWholeListIsRemoved, controlAnOldLeftoverBesideAListEmptiedByTheUserIsRemoved, controlTheFirstSoundsLeaveTheCleanUpAtWork |

## Ce qui change

- Le nettoyage n'enlève rien si la liste manque, si une de ses entrées est refusée, si une entrée n'a pas son fichier, ou si deux entrées nomment le même.
- Avant de réécrire une telle liste, l'appli garde l'ancienne sous le nom `index-incomplet-<heure>.json` (fichier vide s'il n'y avait pas de liste), quand le dossier contient un son que la nouvelle liste ne nommera pas. La copie se fait en une fois (`.tmp`, puis renommage), par lecture du code : aucun test ne joue la coupure. Tant qu'un tel fichier est là, plus rien n'est nettoyé.
- Supprimer un son n'efface plus un fichier qu'une autre entrée nomme encore (défaut ancien, même cause).
- Un fichier sans liste est mis de côté comme une liste illisible, et l'avis existant s'affiche.

## Qui appelle le nettoyage (lecture seule)

Un seul appelant : `MySoundLibrary.refresh` (`MySoundLibrary.kt:51`), juste avant de relire la liste. Il part à l'ouverture de la bibliothèque (`AppRoot.kt:836`), du choix d'un son pour un pad Live (`AppRoot.kt:6013`) et de « Mes sons » sur le clavier (`MySoundsOnKeys.kt:36`). Le premier passage après l'accident pouvait donc suffire à tout effacer.

## Tests anciens

Aucun n'est modifié et aucun ne change de sens.

## Limites

- Liste absente ou lue en partie : les sons restent sur le téléphone, mais ceux que la liste ne nomme plus ne s'affichent pas, et rien ne le dit à l'utilisateur. Le dire, ou les remettre dans la liste, demande `MySoundLibrary.kt` et un texte : hors liste.
- Si l'appli est coupée pendant la toute première garde d'un son, avant la première liste, le reste ressemble à un son perdu. Il n'est pas effacé, et le nettoyage s'arrête pour cette bibliothèque. Choix voulu : un peu de place perdue plutôt qu'un son.
- Même arrêt du nettoyage, pour toujours, si deux tout premiers sons sont gardés en même temps, ou si une entrée saine a perdu son fichier.
- Rien n'a été vu sur un téléphone.

## Mesuré, sur 31302480

- `:project-model:test` en entier : 1727 tests, 1 rouge hérité (`I18nCatalogTest.noTranslationIsLeftUnused`, 8 textes orphelins d'autres lots), 1 sauté.
- Appli : 8 classes, 38 tests, 0 rouge, 0 sauté (la ligne « tests: » plus bas).
- `scripts/bench/selftest.sh` : 391 verts, 0 rouge, 168 sautés.
- `garde-transverse.sh` : pas joué, le lot ne touche ni écran ni texte.
- Rouges annoncés par la fiche : `AccessibilityScanTest` mixer_export, pas rejoué ici ; `F58HindiSimpleTest` et `RepRestesCWordsTest` ont tourné ici, verts.

tests: --tests '*C18t93*' --tests '*C18t06LibraryTest' --tests '*MySoundZipTest' --tests '*MySoundsJourneyTest' --tests '*MySoundsScreenTest' --tests '*StemBoardVmTest' --tests '*V36PadChangeSoundTest' --tests '*PadLivePickTest'

fichiers: project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t93MySoundsCleanUpTest.kt, app/src/test/java/com/pocketstudio/app/C18t93LibraryCleanUpTest.kt, docs/audits/ultra/c18t-93-rapport.md, docs/audits/ultra/c18t-93-relecture.md

chemin: bibliothèque ouverte sans sa liste, puis un son ajouté | test: C18t93LibraryCleanUpTest#openingTheLibraryWithoutItsListKeepsTheSounds
chemin: bibliothèque ouverte, une entrée refusée, puis un son renommé | test: C18t93LibraryCleanUpTest#openingTheLibraryWithARefusedEntryKeepsItsSound
chemin: bibliothèque ouverte, un vieux reste | test: C18t93LibraryCleanUpTest#controlOpeningTheLibraryStillRemovesALeftover
