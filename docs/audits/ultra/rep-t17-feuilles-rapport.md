# Rapport du lot REP-T17-FEUILLES (correcteur)

Branche `eq/rep-t17-feuilles`. Contient l'intégration `27794fe57`, `eq/rep-t17-annuler` `2c86eff50`, `eq/rep-rouges-t17-feuilles` `560c27626`, `eq/rep-v1-graves` `2a62c457` (finie, fusionnée pour T17-132).
État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge avant : 10 tests, 9 rouges, 1 vert (T17-154). Vert après : 10 sur 10. Dix tests ajoutés aux endroits voisins : 9 rouges avant leur correction, 1 garde-fou vert d'emblée (pas de message de trop sur la page de la voix).
Première relecture (`2f0bf4f8`) : 1 grave, T17-91 muet quand ■ arrête la prise. Corrigé dans `15049eaf`, avec trois tests rouges d'abord ; relu ensuite par un relecteur neuf.

| Défaut | État | Preuve |
|---|---|---|
| T17-118 | tenté | RougesTest#t17_118_theSheetOfTheFirstTrackWearsItsName |
| T17-132 | tenté | RougesTest#t17_132_onlyTheCopySaysItIsACopy, PartiesTest#aCopyPutBeforeItsOriginIsTheOneThatSaysSo, PartiesTest#aCopyOfACopyStillSaysSo, VoisinsTest#aPartDuplicatedBeforeItselfStaysTheOrigin |
| T17-88 | tenté | RougesTest#t17_88_anEmptyPadAsksToChooseASound, VoisinsTest#theLibraryOfAnEmptyPadAsksToChooseASound |
| T17-91 | tenté | RougesTest#t17_91_aTakeStoppedFromAnotherTabSaysWhereItIs, VoisinsTest#aTakeStoppedByTheThumbsStopIsSaidToo, VoisinsTest#aTakeStoppedByTheTopStopIsSaidToo, VoisinsTest#aTakeStoppedFromTheTunersPageIsSaidToo, VoisinsTest#aTakeStoppedOnItsOwnPageSaysNothingMore |
| T17-95 | tenté | RougesTest#t17_95_onlyTheSoundThatPlaysIsTicked |
| T17-151 | tenté | RougesTest#t17_151_thePathWearsTheNameOfThePage |
| T17-124 | tenté | RougesTest#t17_124_crashAndFillAreExplainedWhereThePartIsRead, VoisinsTest#onlyCrashAndFillAreExplained |
| T17-154 | déjà fait (vert d'emblée) | RougesTest#t17_154_thePartTakenOutOfTheSongIsStillNamedWhileItPlays |
| T17-03-SUITE | tenté | RougesTest#t17_03_suite_restartTouchedTwiceMakesOneSong |
| T12-38-SUITE | tenté | RougesTest#t12_38_suite_undoSaysWhatItUndidOutsideTheModeSimple, VoisinsTest#theTimelinesUndoSaysWhatItUndid |

## Essai retiré

- T17-118 : la feuille de la première piste s'ouvrait aussi sur sa famille de sons (« Mélodies »). La fiche ne le demandait pas et `Zone3Round2Test#aTracksNewSoundAndItsDeletionAreSaid` cassait. Retiré : seul le titre change.

## Non pris

- L'« Annuler » propre à Pad Live (`padlive/PadLiveRoute.kt`, l. 156) ne dit pas ce qu'il défait : fichier hors liste.
- Le commentaire de `rhythm/RhythmViewModel.kt` au-dessus de `undoneSaid` parle encore du Mode simple seul : fichier hors liste.

- T17-132, limite : une copie placée avant son origine laisse l'origine se dire la copie après réouverture du morceau, ou quand la copie vient de l'en-tête des éditeurs en Mode simple. Il faut une place libre avant l'origine.
- T17-124, limite : l'explication ne se lit pas téléphone couché, ni quand une autre note passe devant (lecture, boucle), ni dans Rythme pendant un tuto en mode Pro, ni dans Structure et la Ligne du temps (fichiers hors liste).
- T17-91, redondance : une prise coupée par sa durée maximale depuis un autre onglet donne deux messages, l'ancien et le nouveau.

## Ce qui n'est pas vert

Rouges hérités, non réparés :
- `:project-model:test` entier, sur `2f0bf4f8` (rien n'y a changé depuis) : 1673 tests, 3 rouges, 2 sautés. `I18nCatalogTest#noTranslationIsLeftUnused` (13 clés orphelines, aucune de ce lot), `RepRestesCWordsTest#noFrenchWordIsDead`, `F58HindiSimpleTest`.
- `garde-transverse.sh` sur `15049eaf` : 14 classes, 551 tests, verts ; sa partie « langues » est rouge à cause des mêmes clés orphelines.

Tests de fin et voisins (ligne « tests: ») sur `15049eaf` : aucun rouge. Trois cas y sont sautés d'avance, aucun par ce lot (Tour5Bloquants, Zone3Round2, Coquille2Seat).
`AppRoot()` approche la limite de taille d'une méthode : le code neuf est dans des fonctions à part.

tests: --tests '*RepT17Feuilles*' --tests '*T17TutoRestart*' --tests '*RepRvm*' --tests '*TrackSoundNameTest' --tests '*V36PadChangeSoundTest' --tests '*PadLivePickTest' --tests '*NavigationMapTest' --tests '*Tour11SPartHeaderWordsTest' --tests '*F02TutoUnderWayToastTest' --tests '*SoundBrowserCurrentTest' --tests '*C04UndoSaysWhatTest' --tests '*RepT17Annuler*' --tests '*RepApprootRouges*' --tests '*Zone3Round2Test' --tests '*Tour6HomeStopsMusicTest' --tests '*C07CoquilleBackTest' --tests '*C08CoquilleTest' --tests '*RepT17RetourRougesTest' --tests '*Tour5BloquantsTest' --tests 'com.pocketstudio.app.CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest' --tests '*SceneInfoTest'

fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, app/src/test/java/com/pocketstudio/app/RepT17FeuillesRougesTest.kt, app/src/test/java/com/pocketstudio/app/RepT17FeuillesVoisinsTest.kt, app/src/test/java/com/pocketstudio/app/RepT17FeuillesPartiesTest.kt, project-model/src/main/resources/i18n/ar/rep_t17_feuilles.json, project-model/src/main/resources/i18n/de/rep_t17_feuilles.json, project-model/src/main/resources/i18n/en/rep_t17_feuilles.json, project-model/src/main/resources/i18n/es/rep_t17_feuilles.json, project-model/src/main/resources/i18n/hi/rep_t17_feuilles.json, project-model/src/main/resources/i18n/id/rep_t17_feuilles.json, project-model/src/main/resources/i18n/it/rep_t17_feuilles.json, project-model/src/main/resources/i18n/ja/rep_t17_feuilles.json, project-model/src/main/resources/i18n/ko/rep_t17_feuilles.json, project-model/src/main/resources/i18n/nl/rep_t17_feuilles.json, project-model/src/main/resources/i18n/pl/rep_t17_feuilles.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_feuilles.json, project-model/src/main/resources/i18n/tr/rep_t17_feuilles.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_feuilles.json

chemin: Frise, son de la première piste | test: RepT17FeuillesRougesTest#t17_118_theSheetOfTheFirstTrackWearsItsName
chemin: Parties, phrase sous la partie d'origine et sous sa copie | test: RepT17FeuillesRougesTest#t17_132_onlyTheCopySaysItIsACopy
chemin: Parties, phrase sous la partie d'origine et sous sa copie | test: RepT17FeuillesPartiesTest#aCopyPutBeforeItsOriginIsTheOneThatSaysSo
chemin: Parties, phrase sous la partie d'origine et sous sa copie | test: RepT17FeuillesPartiesTest#aCopyOfACopyStillSaysSo
chemin: Pad Live, pad vide, feuille du son puis bibliothèque | test: RepT17FeuillesRougesTest#t17_88_anEmptyPadAsksToChooseASound
chemin: Pad Live, pad vide, feuille du son puis bibliothèque | test: RepT17FeuillesVoisinsTest#theLibraryOfAnEmptyPadAsksToChooseASound
chemin: Barre du haut, ● qui arrête la prise de voix | test: RepT17FeuillesRougesTest#t17_91_aTakeStoppedFromAnotherTabSaysWhereItIs
chemin: Barre du haut, ● qui arrête la prise de voix | test: RepT17FeuillesVoisinsTest#aTakeStoppedOnItsOwnPageSaysNothingMore
chemin: Feuille des sons, coche | test: RepT17FeuillesRougesTest#t17_95_onlyTheSoundThatPlaysIsTicked
chemin: Réglages, fil d'Ariane des pages | test: RepT17FeuillesRougesTest#t17_151_thePathWearsTheNameOfThePage
chemin: Sons, ligne de la partie, « Crash » et « Fill » | test: RepT17FeuillesRougesTest#t17_124_crashAndFillAreExplainedWhereThePartIsRead
chemin: Sons, ligne de la partie, « Crash » et « Fill » | test: RepT17FeuillesVoisinsTest#onlyCrashAndFillAreExplained
chemin: Barre du haut, lecture d'une partie retirée du morceau | test: RepT17FeuillesRougesTest#t17_154_thePartTakenOutOfTheSongIsStillNamedWhileItPlays
chemin: « Recommencer le tuto » touché deux fois | test: RepT17FeuillesRougesTest#t17_03_suite_restartTouchedTwiceMakesOneSong
chemin: « Annuler », barres et frise | test: RepT17FeuillesRougesTest#t12_38_suite_undoSaysWhatItUndidOutsideTheModeSimple
chemin: « Annuler », barres et frise | test: RepT17FeuillesVoisinsTest#theTimelinesUndoSaysWhatItUndid
chemin: Barre du pouce, ■ qui arrête la prise de voix | test: RepT17FeuillesVoisinsTest#aTakeStoppedByTheThumbsStopIsSaidToo
chemin: Barre du haut, ■ qui arrête la prise de voix | test: RepT17FeuillesVoisinsTest#aTakeStoppedByTheTopStopIsSaidToo
chemin: Sons › Voix, page « Accordeur », ● qui arrête la prise | test: RepT17FeuillesVoisinsTest#aTakeStoppedFromTheTunersPageIsSaidToo
chemin: Structure, « Dupliquer » vers une place libre avant l'origine | test: RepT17FeuillesVoisinsTest#aPartDuplicatedBeforeItselfStaysTheOrigin
