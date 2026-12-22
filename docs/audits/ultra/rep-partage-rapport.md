# REP-PARTAGE : rapport

Branche `eq/rep-partage`, code `9fe74800` (intégration `3215aa8c` fusionnée). État : fiche faite, un point non pris.

Phrase d'acceptation : « sur Partager, Mes fichiers et le Mix, chaque chiffre et chaque « ? » se comprend sans demander : la crête a une valeur ou dit comment l'obtenir, et l'aide dit où sont les fichiers ».

## Fait
| Défaut | État | Ce que voit l'utilisateur |
|---|---|---|
| DIALOG-136 | tenté | Le « ? » de « Mes fichiers » dit où sont les fichiers, comment les partager de nouveau et comment les supprimer. |
| T12-79 | tenté | Partager, détails du Mix, bilan : crête en chiffres, ou une phrase (« touche « Écouter » pour la mesurer »), jamais « — » seul. |
| REV-L1213 | tenté / déjà fait | Japonais : リズム補正 dit dans l'aide de Caler, « ベースを薄く表示 » pour la basse en fantôme, シンセ「Plaits」. Déjà faits : 小節 et Plaits au glossaire, nom du morceau au-dessus de M4A/WAV. |
| CMA-76 | déjà fait | Aucune image au coin haut gauche : page et feuille regardées entières, boucle et morceau, 360 dp. |
| T12-42 | déjà fait | Le plus récent d'abord, chacun avec son heure. À confirmer sur téléphone. |
| REV-L1225 | déjà fait | Rien sous « Mes fichiers » : le bas de la feuille est le bas du bouton (0 dp). |
| REV-L1153 | non pris | Benjamin a tranché « laisser tel quel, le message suffit » ; voir `docs/decisions/rep-partage.md`. Le message, lui, existe déjà (`TargetReachTest`, vert). |

## Rouge puis vert
- `RepPartageTest` (14 tests, dont 4 captures sans assertion) sur le code d'avant : 6 rouges (aide des fichiers, crête de Partager avant et pendant l'écoute, détails du Mix, bilan, mots japonais), 8 verts d'emblée.
- Second couple, après la première relecture : une crête lue avant le volume laissait « — LUFS » au Mix, rouge en `426e7f37`, vert en `9fe74800`.
- Après correction : tous verts. Les 4 captures sont retirées du fichier une fois regardées.

## À savoir
- CMA-76 n'a pas de test : c'est l'œil sur les captures qui tranche, comme la fiche le demandait.
- Les captures viennent de Robolectric, pas d'un téléphone.
- Un tiret de volume (« Volume : — » avant toute lecture) reste au Mix : le défaut ne parle que de la crête.
- Mots japonais à reprendre par REP-TUTO-3 : tableau de `docs/decisions/rep-partage.md`.
- Clés orphelines : aucune (`I18nCatalogTest` entier vert).

## Tests
tests: *RepPartage*, *MyFilesBenchClockTest, :project-model:test, *I18nCatalogTest, com.pocketstudio.app.CountWordsTest, *TutoReadabilityBudgetTest, *TutoLot4Test, *Coquille2SeatTest
fichiers: app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/export/ExportBilan.kt, app/src/main/java/com/pocketstudio/app/export/MyExports.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt, project-model/src/main/resources/i18n/ja/learn.json, project-model/src/main/resources/i18n/ja/synth.json, project-model/src/main/resources/i18n/ja/tools.json, project-model/src/main/resources/i18n/ja/nav.json, project-model/src/main/resources/i18n/*/rep_partage.json, app/src/test/java/com/pocketstudio/app/export/RepPartageTest.kt
chemin: Partager, Mes fichiers, « ? » | test: RepPartageTest#theFilesHelpSaysWhereHowToSendAgainAndHowToDelete
chemin: Partager, détails du volume | test: RepPartageTest#beforeListeningTheSheetSaysHowToMeasureThePeak
chemin: Mix, détails du volume | test: RepPartageTest#theMixDetailsExplainAPeakNotMeasuredYet
chemin: Partager, bilan du fichier | test: RepPartageTest#theReportExplainsAPeakItDoesNotHave

- Tests de fin de la fiche : verts en `9fe74800`, `:project-model:test` entier compris.
- Voisins : *MasterLoudnessUnitsTest, *Tour9L8ShareWordsTest, *ShareSignedRtlTest, *OneTargetExportTest, *OneLoudnessExportTest, *RollToolsWordsTest, *Tour6WordsOnScreenTest, *TargetReachTest : verts en `5b96c38a` ou avant ; *MasterLoudnessUnitsTest et *Tour9L8ShareWordsTest rejoués verts en `9fe74800`.
- `garde-transverse.sh` : VERT, 14 classes, 551 tests, rejouée entière en `9fe74800`.
- `selftest.sh` : rejoué entier en `e0fd1261` (intégration `8020c3ce` fusionnée) : vert, 389 verts, 0 rouge, 167 sautés (sauts connus du banc).
- Après cette fusion, tests du lot (`RepPartageTest`, `MyFilesBenchClockTest`, `CountWordsTest`, `Tour9L8ShareWordsTest`, `MasterLoudnessUnitsTest`, `I18nCatalogTest`, `LangTest`, `F58HindiSimpleTest`) rejoués en `73d74b69` : verts.
- Suite du pré-vol du paquet 43 (`87921097` fusionné) : « Renvoyer un fichier » refusé par `Tour10MotsTest#mo5_shareIsTheOneVerb` (un seul verbe dans l'appli, « Partager »). La phrase dit maintenant « Partager de nouveau un fichier », dans les 14 langues aussi. Rouge dans le commit « rouge » avant `d861bb12`, vert dans `d861bb12`.
- En `d861bb12` : `Tour10MotsTest`, `RepPartageTest`, `*MyFiles*`, `Tour9L8ShareWordsTest`, `MasterLoudnessUnitsTest`, `CountWordsTest`, `I18nCatalogTest` verts ; `garde-transverse.sh` VERT (14 classes, 551 tests) ; `:project-model:test` entier : 1627 tests, 1 rouge, hors de ce lot : `F58HindiSimpleTest`, « म्यूट » dans `hi/rep_coupe.json` (REP-COUPE, corrigé par ce lot dans `82f8a85c0`, à entrer). Self-test pas rejoué.
