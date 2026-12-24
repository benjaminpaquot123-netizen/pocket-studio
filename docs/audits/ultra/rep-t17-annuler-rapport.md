# Rapport du lot REP-T17-ANNULER (correcteur)

Branche `eq/rep-t17-annuler`. Contient l'intégration `27794fe57`, `eq/rep-t17-retour` `464d6c71e`, `eq/rep-synthe` `10fc4456d`, `eq/rep-rouges-t17-annuler` `da18b3a5f`.
État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge avant : 15 tests, 14 rouges, 1 vert (T17-81, retiré de la fiche). Vert après : 15 sur 15. La relecture a ajouté un 16e test (« Vider » d'une courbe ouverte depuis un bouton), rouge puis vert.

| Défaut | État | Preuve (`RepT17AnnulerRougesTest`) |
|---|---|---|
| T17-38 | tenté | t17_38_aBlockTouchedSaysTheTrackIsOffInThatPart |
| T17-39 | tenté | t17_39_clearSaysHowManyNotesWent |
| T17-40 | tenté | t17_40_theTrashOfACurveSaysSo, t17_40_emptyingACurveOpenedFromAKnobIsSaidWithNoSheetInFront |
| T17-42 | tenté | t17_42_aNewPatternSaysItTookTheLinesPlace |
| T17-43 | tenté | t17_43_aKeptSoundRemovedShowsUndoOverTheSheet |
| T17-44 | tenté | t17_44_poserSaysWhichPadAndWhatItReplaced |
| T17-51 | tenté | t17_51_stopAllStopsTheLivePadsWithoutTheTransport |
| T17-31 | tenté | t17_31_listeningAloneSaysThePartItWentTo |
| T17-57 | tenté | t17_57_aMessageLeavesTheTabsOfTheLiveFree |
| T17-57 | tenté | t17_57_aMessageLeavesListenAndShareOfPadLiveFree |
| T17-131 | tenté | t17_131_undoingASoundSaysTheSound |
| T17-96 | tenté | t17_96_aKitChosenWearsItsNameOrSaysMySoundsStayed |
| T17-41 | tenté | t17_41_allToZeroSaysTheVolumesAreBack |
| T17-56 | tenté | t17_56_recordTheKnobsSaysItIsTheirMoves |
| T17-81 | retiré de la fiche | rien fait |

## Mises en place de tests changées (l'exigence reste la même)

- T17-31 : le ▶ de la dernière piste est hors de l'écran sur le côté ; le toucher au centre ne l'atteignait pas. Le test appelle l'action du bouton.
- T17-40 : la phrase d'aide de la carte de la courbe contient le mot « Annuler » et part avec la courbe. Le test ne compte plus que les boutons (12 lettres au plus).
- T17-56 : le bouton est sous le pli de la page à l'ouverture. Le test le fait défiler avant de mesurer.

## Non pris

- T17-43, le navigateur de sons de `guide/TrackSheet.kt` (vers la ligne 776) : fichier hors liste. D'après la relecture, sa croix ne supprime rien (`deleteFavorite` n'y est pas branché) : un bouton mort, ancien, pour un autre lot. Les fiches du synthé et de la 303 sont faites.
- Même cause ailleurs, le message passe derrière une fiche restée ouverte : cocher une partie dans la fiche de la piste (`guide/TrackSheet.kt`, l. 515), « Écouter seul » et le choix d'un son pendant l'écoute seule dans la fiche d'un pad (`rhythm/KitAndPadSheets.kt`, l. 249 et 254). Fichiers hors liste.
- « Vider dans la partie … » du menu d'une piste (`synth/TrackBar.kt`, l. 240) efface les notes sans rien dire. Fichier hors liste.
- Les autres mineurs sont dans la relecture.

## Ce qui n'est pas vert

- `RepT17RetourRougesTest#t17_59_continueAfterPadLiveGivesTheLastSongBack` : rouge par moments, hérité, non réparé, pas dans la liste annoncée. Il a rougi au dernier passage des tests de la fiche (201 tests, 1 rouge, 1 sauté). Mesuré seul, 40 fois de chaque côté : 7 rouges avec ce lot, 6 sans (`08e9cfaa3^`), avec la même trace.
  - Ce qui se voit : à l'ouverture de « Mes projets », la liste relue contient les 3 morceaux (`ProjectsViewModel.state`, `loading=false`), mais l'écran n'en montre qu'un, l'ancien, et ne se met plus à jour.
  - Écarté par la mesure : une relecture lente (retenue exprès, le test reste vert), l'attente du premier projet (finie), l'envoi des changements à Compose (relancé, rien ne change). La cause exacte n'est pas trouvée. On ne sait pas si un téléphone peut le montrer.
  - Fichiers en jeu, hors liste : `projects/ProjectsScreen.kt`, `projects/ProjectsViewModel.kt`, et la lecture de `projectsVm.state` dans `ui/AppRoot.kt` (vers la ligne 1184), que ce lot n'a pas changée.
- `I18nCatalogTest.noTranslationIsLeftUnused` : 13 clés orphelines. Deux viennent de ce lot (T17-56) : « Enregistrer les boutons » (`record.json`) et « Enregistrer ce que je joue sur la 303 » (`ultra1_export.json`). Les 11 autres sont héritées, dans `access`, `home`, `master`, `mode`, `nav`, `partage`, `rep_rvm`, `ultra1z1`, `ultra3z5`. Vert après `purge-orphans.py` (essai annulé).
- `RepRestesCWordsTest.noFrenchWordIsDead` : hérité de `eq/rep-t17-retour` (`464d6c71e`) : 22 mots morts dans `FrenchWords.kt` sur sa tête, 0 à l'intégration `27794fe57`. Fichier hors liste, non touché. N'était pas dans la liste des rouges annoncés.
- `F58HindiSimpleTest` : rouge hérité pour `rep_coupe` seulement. Un mot de ce lot y était aussi, il est changé.
- `Coquille5BackFromNotesTest#backFromTheNotesGoesToTheKeysThenToTheRhythm` et `AccessibilityScanTest` (mixer_export) : annoncés rouges par la consigne d'ouverture, non rejoués.
- `Coquille2SeatTest` a un cas sauté, comme avant ce lot.
- `AppRoot()` pèse 63 325 octets sur 65 535 : toujours presque plein.

tests: --tests '*RepT17Annuler*' --tests '*SongArrangementTest' --tests '*T12ClearTrackUndoTest' --tests '*Tour5AppProof3Test' --tests '*F12DLiveTest' --tests '*RemixNoticeOverBarsTest' --tests '*C04UndoSaysWhatTest' --tests '*T14KitNameFollowsStyleTest' --tests '*Kit808Test' --tests '*F02TutoKitWholeTest' --tests '*LiveRemixCellTest' --tests '*LiveCellJourneyTest' --tests '*RepPadliveStateTest' --tests '*PadLiveSceneTest' --tests '*PadLiveTakeTest' --tests '*PadLayersTest' --tests '*WizardAcidStepTest' --tests '*MySoundZipTest' --tests '*L26SameNamePadsTest' --tests '*PlaceFromLibraryTest' --tests '*MySoundsJourneyTest' --tests '*SimpleMixTest' --tests '*RepT17MixSimpleTest' --tests '*TakeLoopLineTest' --tests '*TakeLoopTest' --tests '*RepApprootRougesTest' --tests '*CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest' --tests '*RepT17RetourRougesTest'

fichiers: app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/RepT17AnnulerRougesTest.kt, project-model/src/main/resources/i18n/ar/rep_t17_annuler.json, project-model/src/main/resources/i18n/de/rep_t17_annuler.json, project-model/src/main/resources/i18n/en/rep_t17_annuler.json, project-model/src/main/resources/i18n/es/rep_t17_annuler.json, project-model/src/main/resources/i18n/hi/rep_t17_annuler.json, project-model/src/main/resources/i18n/id/rep_t17_annuler.json, project-model/src/main/resources/i18n/it/rep_t17_annuler.json, project-model/src/main/resources/i18n/ja/rep_t17_annuler.json, project-model/src/main/resources/i18n/ko/rep_t17_annuler.json, project-model/src/main/resources/i18n/nl/rep_t17_annuler.json, project-model/src/main/resources/i18n/pl/rep_t17_annuler.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_annuler.json, project-model/src/main/resources/i18n/tr/rep_t17_annuler.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_annuler.json, docs/decisions/rep-t17-annuler.md, docs/audits/ultra/rep-t17-annuler-rapport.md, docs/audits/ultra/rep-t17-annuler-relecture.md

chemin: Timeline, toucher un bloc | test: RepT17AnnulerRougesTest#t17_38_aBlockTouchedSaysTheTrackIsOffInThatPart
chemin: Notes, « Effacer » | test: RepT17AnnulerRougesTest#t17_39_clearSaysHowManyNotesWent
chemin: Mix, courbe, poubelle | test: RepT17AnnulerRougesTest#t17_40_theTrashOfACurveSaysSo
chemin: Bouton de réglage, « Automatiser », « Vider » | test: RepT17AnnulerRougesTest#t17_40_emptyingACurveOpenedFromAKnobIsSaidWithNoSheetInFront
chemin: Acide, « Génère-moi un pattern » | test: RepT17AnnulerRougesTest#t17_42_aNewPatternSaysItTookTheLinesPlace
chemin: Fiche des sons, son gardé supprimé | test: RepT17AnnulerRougesTest#t17_43_aKeptSoundRemovedShowsUndoOverTheSheet
chemin: Bibliothèque, « Poser » | test: RepT17AnnulerRougesTest#t17_44_poserSaysWhichPadAndWhatItReplaced
chemin: Live, « ■ Tout », lecture arrêtée | test: RepT17AnnulerRougesTest#t17_51_stopAllStopsTheLivePadsWithoutTheTransport
chemin: Mode simple, Mix, ▶ d'une piste seule | test: RepT17AnnulerRougesTest#t17_31_listeningAloneSaysThePartItWentTo
chemin: Live, message affiché | test: RepT17AnnulerRougesTest#t17_57_aMessageLeavesTheTabsOfTheLiveFree
chemin: Pad Live, message affiché | test: RepT17AnnulerRougesTest#t17_57_aMessageLeavesListenAndShareOfPadLiveFree
chemin: Annuler un changement de son | test: RepT17AnnulerRougesTest#t17_131_undoingASoundSaysTheSound
chemin: Rythme, choix du kit | test: RepT17AnnulerRougesTest#t17_96_aKitChosenWearsItsNameOrSaysMySoundsStayed
chemin: Mix, tout remettre au départ | test: RepT17AnnulerRougesTest#t17_41_allToZeroSaysTheVolumesAreBack
chemin: Acide, bouton d'enregistrement | test: RepT17AnnulerRougesTest#t17_56_recordTheKnobsSaysItIsTheirMoves
