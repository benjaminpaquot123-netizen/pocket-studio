# Rapport du lot C18T-27 (correcteur)

Branche `eq/c18t-27`, partie de `eq/c18t-21` (f1a4dcbd2) et `eq/c18t-30` (911c1de3a). État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 09564928a, puis fea5ff119 (relecture). Vert : cf0ff0b07, puis d1cf37e21. Aucun « déjà fait », aucun « non pris ».

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| V1-059 | tenté | C18t27WordsTest#theReportSaysTheRateChosen |
| C18-fichiers-38 | tenté | C18t27WordsTest#aFileNotCopiedIsNeverSaidInMyFiles , theWindowOfAFileNotCopiedOpensTheShareMenuAgain (témoin controlAFileCopiedIsStillSaidInMyFiles) |
| V1-177, V1-183 | tentés | C18t27SheetTest#theNameSwitchSaysWhatItDoesOnAndOff |
| V1-193 | tenté | C18t27VideoSheetTest#aVideoSaysItsPartAndItsLength, aVideoMadeBeforeSaysItsLengthAtLeast |
| V1-218 | tenté | C18t27SheetTest#theEndMessageComesInSight |
| V1-217 | tenté | C18t27VideoSheetTest#theChosenPartIsInSightInItsRow |
| V1-222 | tenté | C18t27VideoSheetTest#eachPartSaysWhenItStarts |
| V1-219 | tenté | C18t27VideoTest#anImportedSoundIsNotTheVoice, aSeparatedVoiceIsNotTheUsersOwn, aSoundNamedAfterAPieceIsNotATake (project-model) |
| V1-123 | tenté | C18t27WordsTest#theHelpNamesTheZipButtonWordForWord (toutes les langues) |
| C18-langues-30 | tenté | C18t27WordsTest#theRateIsWrittenAsTheLanguageDoes |
| C18-parcours-09 | tenté | C18t27WordsTest#theSecondSongOfAStyleIsAskedForARealName |
| V1-065 | tenté | C18t27SheetTest#aboveTheOpenGuideEverySlideLeadsToTheLastButton |
| V1-091 | tenté | C18t27SheetTest#slidingFromAnyHeightMovesThePage |
| V1-201 | tenté sur la page Partager ; les « Versions » allaient déjà bien | C18t27SheetTest#durchgaengeStaysOnOneLineAt130 (vert d'emblée pour les « Versions » : durchgaengeIsWholeInTheVersionsToo) |
| V1-216 | tenté | C18t27SheetTest#lyingDownStreamingKeepsShareInSight ; siège v1_216 rejoué : vert |
| V1-223 | tenté | C18t27SheetTest#differentPartsIsInWholeWordsAt200 |

## Tests changés

- `ExportDoneShowsFileTest#theTextSaysTheNameAndTheFolder` exigeait « Mes fichiers » quand la copie a échoué : c'est le défaut C18-fichiers-38. Il exige maintenant le menu de partage, et jamais « Mes fichiers ».
- `C18t27WordsTest#theSecondSongOfAStyleIsAskedForARealName` demandait que le champ propose « House » pour « House 2 » : c'était une régression, trouvée en relecture (deux morceaux pris pour deux versions du même). Il demande maintenant « House 2 ».
- `C18t27SheetTest#aboveTheOpenGuideEverySlideLeadsToTheLastButton` a changé après le commit rouge : il prenait « Enregistrer autrement » pour le dernier bouton, alors que c'est « Mes fichiers ». Il demande maintenant « Partager » et « Mes fichiers » entiers à la fin, et « Enregistrer autrement » vu entier en chemin. Rejoué sur l'ancien `ShareSheet.kt` : toujours rouge.
- `C18t27SheetTest#controlAtTheUsualSizeTheCountStaysBesideTheClock` demande en plus que la durée soit alignée à gauche avec la phrase du volume.

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : 18 clés, dont 17 héritées et une de ce lot, l'ancienne aide « Reprendre ton morceau sur un autre appareil : « Partager » › « Sauvegarder le morceau en .zip »… » de `I/*/tour10mots.json`, hors liste (14 langues). À purger par `scripts/i18n/purge-orphans.py`.

## Mesuré, sur cf0ff0b07

- `:project-model:test` en entier : 1962 tests, 1 rouge (ci-dessus).
- Appli, anciens tests des fichiers touchés (ligne « tests: ») : 190 tests, 1 rouge, `ExportDoneShowsFileTest` ci-dessus, vert une fois changé.
- `*C18t27*`, `ExportDoneShowsFileTest` changé, trois classes du banc et le siège v1_216 (copie temporaire, non commitée) : 53 tests, 0 rouge.
- Après la correction de relecture, sur d1cf37e21 : `*C18t27*` et les anciens tests du nom et de la fenêtre de fin, 0 rouge. La garde transverse et le self-test y ont été rejoués ; les autres mesures datent de cf0ff0b07.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; sa partie « langues » est rouge (code 1) à cause des seules clés orphelines.
- `scripts/bench/selftest.sh` : joué sur 841687dc1 (mêmes sources que d1cf37e21) ; son résultat est dans la relecture.
- Captures regardées en entier, non commitées : page Partager en français et en allemand, interrupteur éteint, volume visé couché (avant et après), message de fin, partie choisie de la vidéo, lignes de « Mes fichiers ».

## Reste vu sur les captures

- Téléphone couché, 330 dp de haut : après « Streaming », les formats et « Partager » restent bien entiers, mais la phrase du volume apparaît au-dessus et pousse la rangée « Volume visé » presque hors de vue ; il faut glisser un peu pour la revoir. La phrase d'acceptation de V1-216 est tenue ; non traité.

## Pas vérifié

- Rien n'a été vu sur un téléphone ; les trois textes neufs n'ont pas été relus par des natifs.
- La durée d'une ancienne vidéo vient de l'index d'Android, joué ici par un faux fournisseur : sur un vrai téléphone, elle peut manquer tant que la vidéo n'est pas indexée.
- La partie d'une vidéo faite avant ce lot reste inconnue : seule sa durée s'affiche.

tests: --tests '*C18t27*' --tests '*.ExportCheckTest' --tests '*.ExportDoneShowsFileTest' --tests '*.ExportTargetRound2Test' --tests '*.F09MyFilesTest' --tests '*.F30ShareNameTest' --tests '*.F30SizeTest' --tests '*.F30VersionsTest' --tests '*.F31bShareTabTest' --tests '*.MyFilesNamesTest' --tests '*.MyFilesWaitTest' --tests '*.MyFilesBenchClockTest' --tests '*.RepPartageTest' --tests '*.RepT17PartageFilesTest' --tests '*.RepT17PartageOrderTest' --tests '*.Round3Zone2Test' --tests '*.ShareNotSentTest' --tests '*.SharePathTest' --tests '*.ShareReadyTextTest' --tests '*.ShareSaysWhichFileTest' --tests '*.ShareScreenshotTest' --tests '*.ShareSheetSnapTest' --tests '*.ShareSongTest' --tests '*.T13MyFilesSizeTest' --tests '*.Tour11ShareMyFilesBigTextTest' --tests '*.Tour6ExportsNameWrapTest' --tests '*.Tour9L16ShareTextsTest' --tests '*.Tour9L8ShareWordsTest' --tests '*.ZipSavedWindowTest' --tests '*.T13MixExportShots' --tests '*.LearnScreenshotTest' --tests '*.L34ScreenWordsTest' --tests '*.F07MyExportsTest' --tests '*.RestesAShareNameAndPartsTest' --tests '*.PlusMyFilesTest' --tests '*.Tour6ExportsTargetInSightTest' --tests '*.NavigationMapTest' --tests '*human.BenchSelfTest' --tests '*Tour5AppProof3Test' --tests '*Tour5AppProof4Test'

fichiers: app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt, app/src/main/java/com/pocketstudio/app/export/ExportService.kt, app/src/main/java/com/pocketstudio/app/export/MyExports.kt, app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/export/ShareSong.kt, app/src/main/java/com/pocketstudio/app/export/ShareSongUi.kt, app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt, app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt, app/src/test/java/com/pocketstudio/app/export/C18t27SheetTest.kt, app/src/test/java/com/pocketstudio/app/export/C18t27VideoSheetTest.kt, app/src/test/java/com/pocketstudio/app/export/C18t27WordsTest.kt, app/src/test/java/com/pocketstudio/app/export/ExportDoneShowsFileTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/video/VideoPlan.kt, project-model/src/main/resources/i18n/ar/c18t_27.json, project-model/src/main/resources/i18n/de/c18t_27.json, project-model/src/main/resources/i18n/en/c18t_27.json, project-model/src/main/resources/i18n/es/c18t_27.json, project-model/src/main/resources/i18n/hi/c18t_27.json, project-model/src/main/resources/i18n/id/c18t_27.json, project-model/src/main/resources/i18n/it/c18t_27.json, project-model/src/main/resources/i18n/ja/c18t_27.json, project-model/src/main/resources/i18n/ko/c18t_27.json, project-model/src/main/resources/i18n/nl/c18t_27.json, project-model/src/main/resources/i18n/pl/c18t_27.json, project-model/src/main/resources/i18n/pt-BR/c18t_27.json, project-model/src/main/resources/i18n/tr/c18t_27.json, project-model/src/main/resources/i18n/zh-CN/c18t_27.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t27VideoTest.kt
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_07.json project-model/src/main/resources/i18n/*/c18t_08.json project-model/src/main/resources/i18n/*/c18t_09.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_14.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_20.json project-model/src/main/resources/i18n/*/c18t_30.json project-model/src/main/resources/i18n/*/c18t_36.json project-model/src/main/resources/i18n/*/c18t_39.json project-model/src/main/resources/i18n/*/c18t_48.json project-model/src/main/resources/i18n/*/c18t_55.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

chemin: page Partager, interrupteur du nom | test: C18t27SheetTest#theNameSwitchSaysWhatItDoesOnAndOff
chemin: page Partager, message de fin | test: C18t27SheetTest#theEndMessageComesInSight
chemin: page Partager, Guide ouvert, défilement | test: C18t27SheetTest#aboveTheOpenGuideEverySlideLeadsToTheLastButton
chemin: page Partager, défilement partout | test: C18t27SheetTest#slidingFromAnyHeightMovesThePage
chemin: page Partager, compte des parties | test: C18t27SheetTest#differentPartsIsInWholeWordsAt200
chemin: page Partager couchée, volume visé | test: C18t27SheetTest#lyingDownStreamingKeepsShareInSight
chemin: bilan d'export, fréquence | test: C18t27WordsTest#theReportSaysTheRateChosen
chemin: fin d'export, copie ratée | test: C18t27WordsTest#aFileNotCopiedIsNeverSaidInMyFiles
chemin: vidéo, rangée des parties | test: C18t27VideoSheetTest#theChosenPartIsInSightInItsRow
chemin: Mes fichiers, ligne d'une vidéo | test: C18t27VideoSheetTest#aVideoSaysItsPartAndItsLength
chemin: Réglages, aide « autre appareil » | test: C18t27WordsTest#theHelpNamesTheZipButtonWordForWord

corrige: V1-059 | gravité: moyen
corrige: C18-fichiers-38 | gravité: moyen
corrige: V1-065 | gravité: moyen
corrige: V1-091 | gravité: moyen
corrige: V1-123 | gravité: mineur
corrige: V1-177 | gravité: mineur
corrige: V1-183 | gravité: mineur
corrige: V1-193 | gravité: mineur
corrige: V1-201 | gravité: mineur
corrige: V1-216 | gravité: mineur
corrige: V1-217 | gravité: mineur
corrige: V1-218 | gravité: mineur
corrige: V1-219 | gravité: mineur
corrige: V1-222 | gravité: mineur
corrige: V1-223 | gravité: mineur
corrige: C18-langues-30 | gravité: mineur
corrige: C18-parcours-09 | gravité: mineur
