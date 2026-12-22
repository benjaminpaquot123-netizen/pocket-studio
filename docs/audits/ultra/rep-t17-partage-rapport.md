# REP-T17-PARTAGE : rapport

Branche `eq/rep-t17-partage`, code `09f8de07`, tête fusionnée `54f93b36` (intégration `340f3476`, `eq/rep-t17-prises` `4f0a536e` et `eq/rep-aide` `6b72ab23` fusionnées). État : neuf points « tenté », un « déjà fait », une moitié de T17-83 non prise.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-48 | Quand « Partager » est gris parce que le nom est vide, une phrase dit « Donne un nom à ton morceau ». | tenté |
| T17-82 | Sans volume visé, la ligne du partage dit « Entendu jusqu'ici » et non le volume du fichier. | tenté |
| T17-144 | En arabe, un nom de fichier, « 84 BPM » et « −12 LUFS » se lisent dans le bon ordre. | tenté, dans le partage seulement |
| T17-83 | Le chiffre annoncé est celui du fichier à 0,5 LU près. | (b) tenté par la ligne de T17-82 ; (a) non pris |
| T17-139 | La liste vide de Mes fichiers dit Musique, Films et Documents. | tenté |
| T17-148 | Le nom du fichier vidéo ne mêle pas « video » au nom arabe. | tenté |
| T17-101 | Dans Mes fichiers, je peux écouter un fichier avant de l'envoyer. | tenté |
| T17-17 | Je ferme « Mes fichiers » et le Mix est à la même hauteur qu'avant. | déjà fait (test vert d'emblée) |
| T12-81-SUITE | Quand un partage en vidéo donne son nom à mon morceau, « Annuler » ne s'allume pas ; « renomme » garde son effet. | tenté |
| PARTAGE-SILENCE | Quand le fichier est silencieux, le bilan le dit. | tenté |

## Rouge puis vert
- Tous les points tentés : rouge `75390bcb` (15 rouges sur 22), vert `08ad3784`.
- T17-144, vu sur une capture (le jour « 22 » collé à la taille « 2.3 » se lisait « 222.3 ») : rouge `54cf23c1`, vert `bf61b4a6`.
- T17-101 et T17-148, suite de la relecture (appel en cours, casque débranché, nom à deux alphabets) : rouge `87ed713d`, vert `09f8de07`.

## À savoir
- **Non pris, T17-83 (a)** : comparer à 0,5 LU près le volume entendu et celui du fichier demande un test du moteur (`engine/host-tests/`), hors de la fiche.
- **T17-144 hors du partage** : les BPM ne s'affichent pas dans le partage ; ceux des autres écrans sont hors de la fiche. `wholeFigures` les traite déjà (test direct).
- **Clé devenue orpheline** : « Rien ici pour l'instant. Tout ce que tu partages s'ajoute ici, dans Musique › BenStudio sur cet appareil. »
- **Rouges d'avant ce lot** : `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` ; `F58HindiSimpleTest` (`rep_coupe`) ; `I18nCatalogTest#noTranslationIsLeftUnused` (trois clés d'AIDE, plus celle ci-dessus).
- **Rouge intermittent, dans un test de REP-RVM (hors de la fiche, non réparé)** : `RepRvmExportTest#aNameTypedWhenSharingLeavesUndoUnlit`, rouge dans la liste de fin (128 tests) et dans un lancement sur trois de sa classe seule. Le test annule l'export puis finit sans attendre son arrêt ; `end()` retire le faux moteur et l'export encore en route appelle le vrai (`UnsatisfiedLinkError`). Remède proposé : attendre `!vm.export.value.running` à la fin, comme `aShareLeavesUndoUnlit` ; `anOlderEditUndoneKeepsTheSharedName` a le même manque.
- **Rouge une fois** : `RepRvmExportTest#cancelDuringAShareStopsItAndClosesItsWindow` (« its window is shown ») dans un lancement de 311 tests, jamais revu depuis ; cause non établie.
- **Liste de fin rejouée sur le code final** : 128 tests, 2 rouges, `Coquille2SeatTest#n2` (d'avant ce lot) et `aNameTypedWhenSharingLeavesUndoUnlit` ci-dessus. Garde transverse : 551 tests verts, langues rouges pour les seules clés orphelines (vertes après `purge-orphans.py`, puis annulé). Self-test : 391 verts, 0 rouge.
- La lecture vraie d'un fichier n'a été essayée qu'avec le lecteur simulé de Robolectric, pas sur un téléphone.
- Écrans regardés (360 × 780) : la feuille de partage au nom vide (français) et en arabe, Mes fichiers en français et en arabe, Mes fichiers vide en allemand.

## Tests
tests: *RepT17Partage*, *RepRvm*, *RepPartage*, *ShareSheetTest, *F30ShareRunningTest, *T12LoudnessOneSourceTest, *OneLoudnessExportTest, *Lot6UiShareLevelTest, *MyFiles*, *F07MyExportsTest, *VideoExport*, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/export/ExportBilan.kt, app/src/main/java/com/pocketstudio/app/export/MyExports.kt, app/src/main/java/com/pocketstudio/app/export/ShareSongUi.kt, app/src/main/java/com/pocketstudio/app/export/TextDirection.kt, app/src/main/java/com/pocketstudio/app/export/video/VideoExport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/export/RepT17PartageSheetTest.kt, app/src/test/java/com/pocketstudio/app/export/RepT17PartageOrderTest.kt, app/src/test/java/com/pocketstudio/app/export/RepT17PartageFilesTest.kt, app/src/test/java/com/pocketstudio/app/export/RepT17PartageVideoTest.kt, project-model/src/main/resources/i18n/ar/rep_t17_partage.json, project-model/src/main/resources/i18n/de/rep_t17_partage.json, project-model/src/main/resources/i18n/en/rep_t17_partage.json, project-model/src/main/resources/i18n/es/rep_t17_partage.json, project-model/src/main/resources/i18n/hi/rep_t17_partage.json, project-model/src/main/resources/i18n/id/rep_t17_partage.json, project-model/src/main/resources/i18n/it/rep_t17_partage.json, project-model/src/main/resources/i18n/ja/rep_t17_partage.json, project-model/src/main/resources/i18n/ko/rep_t17_partage.json, project-model/src/main/resources/i18n/nl/rep_t17_partage.json, project-model/src/main/resources/i18n/pl/rep_t17_partage.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_partage.json, project-model/src/main/resources/i18n/tr/rep_t17_partage.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_partage.json, docs/decisions/rep-t17-partage.md, docs/audits/ultra/rep-t17-partage-rapport.md, docs/audits/ultra/rep-t17-partage-relecture.md
chemin: Partager, nom vide | test: RepT17PartageSheetTest#anEmptyNameIsAskedForOverTheGreyButton
chemin: Partager, sans volume visé | test: RepT17PartageSheetTest#withoutATargetTheLevelIsSaidAsHeardSoFar
chemin: Partager, bilan d'un fichier silencieux | test: RepT17PartageSheetTest#aSilentFileIsSaidSilent
chemin: Partager, en arabe | test: RepT17PartageOrderTest#theSheetKeepsItsNamesAndFiguresInOrder
chemin: Fenêtre d'après un partage, en arabe | test: RepT17PartageOrderTest#theWindowAfterASharingKeepsTheNamesWhole
chemin: Mes fichiers, date et taille en arabe | test: RepT17PartageOrderTest#aFilesDateAndSizeAreTwoBlocks
chemin: Mes fichiers, liste vide | test: RepT17PartageFilesTest#theEmptyListNamesTheThreeFolders
chemin: Mes fichiers, écouter | test: RepT17PartageFilesTest#aSoundIsHeardBeforeItIsSent
chemin: Mes fichiers, écouter pendant un appel | test: RepT17PartageFilesTest#aSoundAndroidRefusesIsNotPlayedAndIsSaid
chemin: Mes fichiers, casque débranché | test: RepT17PartageFilesTest#headphonesPulledOutStopIt
chemin: Mix, fermer Mes fichiers | test: RepT17PartageFilesTest#closingMyFilesLeavesTheMixWhereItWas
chemin: Partager, vidéo d'un morceau au nom arabe | test: RepT17PartageVideoTest#anArabicSongsVideoHasNoLatinWordInItsName
chemin: Partager, vidéo qui renomme le morceau | test: RepT17PartageVideoTest#aNameGivenByAVideoLeavesUndoUnlit
