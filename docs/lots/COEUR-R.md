# Lot CŒUR-R (réparation du paquet cœur, CI 1070)

Branche `eq/l33-coeurr`, base C07 `5661273e`. Rouge prouvé sur la base par tests ciblés (5 rouges).

## Fait
- NOTECH-C04 : « le nom du morceau » (RhythmViewModel `undoneWhat`) et les 14 traductions `c04.json`.
- RECBAR-48 : le carré 48 dp reste dans la rangée seulement si « ● Enregistrer » y tient en entier sur une ligne et hors grands textes (≥ 150 %) ; sinon « Garder… » reprend sa ligne, comme avant C02-R. Verts : LanguagesScanTest (de 200 %), RhythmHeadTutoTest[ar], T14Tuto4GridTextsWholeTest[ar phone360 pro 200].
- OPENPADS-SEA80 : OpenOnPadsTest réécrit, « Continuer » ramène sur l'onglet quitté (AppRoot intouché).
- RENAME-IDLE : Tour3RenameIdleTest attend « Plus tard » ou la liste (20 s), écrit les balises à l'échec.
- GARDE-TRANSVERSE : `scripts/bench/garde-transverse.sh` (9 classes, `--list`, sortie résumée).

## Garde transverse (entière, tête ec83467a)
9 classes, 482 tests : 7 vertes, 2 rouges hors de ce lot :
- Tour11NoTechWordTest : « export » dans `export/ShareSheet.kt:706` et `:1095` (fichier interdit).
- PlayingRecomposeTest#mixComposesLittleWhilePlaying : 1637 recompositions, surtout `MasterLoudness.kt:256/258/230/252` (fichier interdit ; commits SEA-67, SEA-67-bis, SEA-53).

## Fin
shards selftest et policy OK ; `selftest.sh --cas` vert ; relecture neuve faite : un grave hors liste, `app/src/test/java/com/pocketstudio/app/rhythm/C04UndoSaysWhatTest.kt:42` attend encore `tr("le nom du projet")` (à passer en « le nom du morceau ») ; commentaire de sortie de la garde corrigé.
