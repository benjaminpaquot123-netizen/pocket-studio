# Rapport du lot REP-MIX (réparateur)

Branche `eq/rep-mix`, partie de `eq/rep-textes-0`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).

| Défaut | État | Preuve |
|---|---|---|
| T12-44 | tenté | RepMixExportTest, rouge avant, vert après |
| T12-74 | tenté | RepMixWhoPlaysTest, rouge avant, vert après |
| T12-74, sons audio et pistes figées (1re relecture) | tenté | RepMixWhoPlaysTest, 3 tests rouges avant, verts après |
| T12-74, partie sans note (2e relecture) | tenté | RepMixWhoPlaysTest#aPartWithoutNotesDoesNotSayThatNothingIsOn, rouge avant, vert après |
| T12-43 | tenté | RepMixExportTest, rouge avant, vert après |
| DIALOG-70 | tenté | RepMixMuteWordTest, rouge avant, vert après (« Activer » au lieu de « Remettre » : `docs/decisions/rep-mix.md`) |
| DIALOG-70, langues où « Couper » se lisait « Muet » (1re relecture) | tenté | RepMixMuteWordTest#aTrackThatPlaysIsNeverCalledMuted, rouge avant, vert après |
| CMA-74 | tenté | RepMixSimpleAlignTest, rouge avant, vert après ; capture 800 × 780 dp regardée en entier : 4 colonnes entières, mêmes hauts et mêmes bas |
| T12-28 | déjà fait | RepMixPanArabicTest, vert sans toucher à l'appli |
| T12-45 | déjà fait | RepMixOtherFilesTest, vert sans toucher à l'appli |
| T12-41 | non pris | conflit avec `DisclosureEverywhereTest` (hors liste) ; changement exact dans `docs/decisions/rep-mix.md` |
| DIALOG-110 | non pris | plainte d'origine introuvable |

Clés orphelines, laissées dans `mixer.json` et `f38b.json` (14 langues), seul rouge admis (`I18nCatalogTest.noTranslationIsLeftUnused`, vert après `purge-orphans.py`, essai annulé) :
- « Un fichier par piste (batterie, acide, synthé, remix) pour les reprendre ailleurs. Les pistes vides ou coupées sont sautées. Sur tout le morceau. »
- « Un fichier par piste (batterie, acide, synthé, remix) pour les reprendre ailleurs. Les pistes vides ou coupées sont sautées. Sur %s. »
- « rien n'est allumé » (celle-ci dans `f38b.json`)

Ce qui n'est pas vert ou pas vérifié : ce rouge admis ; les textes neufs dans les 14 langues n'ont pas été relus par un natif ; rien n'a été vu sur un téléphone ; avec « Sans les envois », les fichiers de réverbe et d'écho ne sont pas nommés dans « Tu recevras… » (l'option le dit elle-même) ; « Qui joue où » cite une piste dont les notes tombent après la fin d'une partie raccourcie, et ne nomme pas le remix ; la phrase sur les bits reste affichée après un autre choix qui ne les change pas ; l'alignement du Mix est testé en français, à 800 dp et taille de police normale seulement.

tests: --tests '*RepMix*' --tests '*T11AppFlacLimiterTextTest' --tests '*F38BSongHelpTest' --tests '*ExportCardTest' --tests '*Round3Zone2Test' --tests '*HelpCoverageTest' --tests '*PanSliderTest' --tests '*KickPanJourneyTest' --tests '*T13StemBitsTest' --tests '*MuteSoloEverywhereTest' --tests '*SimpleMixWholeWordsTest' --tests '*AccessibilityScanTest' --tests '*Coquille7GuideOnMixTest'

fichiers: app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt, app/src/main/java/com/pocketstudio/app/ui/MuteSolo.kt, app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt, app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt, app/src/test/java/com/pocketstudio/app/mixer/RepMixExportTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepMixSimpleAlignTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepMixWhoPlaysTest.kt, app/src/test/java/com/pocketstudio/app/nav/RepMixOtherFilesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepMixPanArabicTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepMixMuteWordTest.kt, project-model/src/main/resources/i18n/, docs/decisions/rep-mix.md, docs/audits/ultra/rep-mix-rapport.md, docs/audits/ultra/rep-mix-relecture.md

chemin: Mix, carte Export, aide de « Piste par piste » | test: RepMixExportTest#trackByTrackNamesMyTracksAndWhatIWillGet
chemin: Mix, carte Export, morceau remix | test: RepMixExportTest#theRemixStemsAreNamedWithTheirSong
chemin: Mix, carte Export, toutes les pistes vides ou coupées | test: RepMixExportTest#nothingToReceiveIsSaid
chemin: Mix, carte Export, Avancé, bits | test: RepMixExportTest#theBitsChangedByTrackByTrackAreSaid
chemin: Morceau, « Qui joue où » | test: RepMixWhoPlaysTest#eachPartNamesTheTracksWithSomethingInIt
chemin: Morceau, « Qui joue où », prise d'une seule partie | test: RepMixWhoPlaysTest#aTakeOfOnePartIsNotNamedInTheOthers
chemin: Morceau, « Qui joue où », piste figée | test: RepMixWhoPlaysTest#aFrozenTrackIsNamedWhereItsNotesAre
chemin: Mix en mode Simple, colonnes | test: RepMixSimpleAlignTest#everyColumnStartsAndEndsOnTheSameLines
chemin: tout bouton muet en mode Simple | test: RepMixMuteWordTest#theWordSaysWhatATouchDoes
chemin: réglage gauche-droite en arabe | test: RepMixPanArabicTest#theSideIsReadBeforeTheFigure
chemin: Envoyer, « Plus de fichiers » | test: RepMixOtherFilesTest#theSendPageSaysItLeadsToTheTracks

## Suite : le rouge du paquet 43 (2026-12-22)

- Rouge : `AccessibilityScanTest.screenFits[mixer_export]`, « Annuler » vu sur 14 dp de haut. Reproduit sur la tête du paquet (87921097).
- Cause mesurée : le nouveau texte de « Piste par piste » est plus court de 36 dp. Le bouton est donc remonté, pas descendu. Avant le lot, il était entièrement sous le cadre du test, qui ne le voyait pas : le vert d'avant ne prouvait rien. Le cadre du test ne défile pas ; dans l'appli, la page défile et amène « Annuler » à l'écran au départ de l'export.
- Correction (tenté) : pendant l'export, les choix sont figés, leur explication se replie. « Annuler » est entier dans la capture (bouton dessiné de 40 dp de haut, zone de toucher de 48 dp). Le test n'a pas été touché.
- Test ajouté : `RepMixExportTest.aRunningExportBringsCancelUpInsteadOfExplainingLockedChoices`, rouge avant, vert après.
- Rejoué sur 930b9d02 : `AccessibilityScanTest` entier (29) et `Coquille7GuideOnMixTest` (4) verts ; garde transverse verte (14 classes, 551 tests) ; les autres tests ciblés du lot verts.
- Deux rouges, pas de ce lot : `Coquille2SeatTest#n2` échoue avec la même erreur quand `MixerScreen.kt` est remis comme avant la correction (REP-CI-42) ; `F58HindiSimpleTest` vise un mot de `hi/rep_coupe.json` (REP-COUPE, réparé dans 82f8a85c0 d'après le rapport du paquet 43). `:project-model:test` n'est donc pas vert en entier ici : 1627 tests, ce seul échec.
- Restent, mineurs : le repli touche les quatre explications d'« Avancé », pas la seule de « Piste par piste » ; après « Annuler », l'explication revient et ce qui la suit redescend d'autant.
