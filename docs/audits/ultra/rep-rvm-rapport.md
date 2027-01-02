# REP-RVM : rapport

Branche `eq/rep-rvm`, base `6e4a9abc`, code `e2d96329` (intégration `653dd533` fusionnée). État : les 8 défauts de la fiche sont pris, 7 « tenté », 1 « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T12-38 | Quand Annuler efface ma prise, le message dit « ta prise » et me montre ↷ pour la retrouver, 14 langues. | tenté |
| REV-L680 | Un projet que l'appli n'arrive pas à lire n'est jamais écrasé, même si le mettre de côté échoue. | tenté |
| T12-02 | Quand je touche Annuler pendant un partage, il s'arrête et je reviens à l'écran d'avant. | déjà fait |
| T12-56 | Pad Live ne reste jamais sur « Préparation… » : il s'ouvre, ou dit pourquoi. | tenté |
| T12-69 | « Arrêter » pendant un enregistrement arrête l'enregistrement et la lecture d'un seul geste. | tenté |
| L-C3 | Quand j'annule la suppression d'un favori, un autre favori ajouté entre-temps reste. | tenté |
| SONS-31 | Quand je pose ou j'allonge une note sur une autre de même hauteur, elles ne se chevauchent pas (la première est coupée). | tenté |
| T12-81 | Exporter n'allume pas « Annuler ». | tenté |

## Rouge puis vert
- T12-38 : rouge `9a63ac11`, vert `7eeedd53`.
- REV-L680 : rouge `0fea677c`, vert `d181a2a7`.
- T12-02 : vert d'emblée, preuve `RepRvmExportTest#cancelDuringAShareStopsItAndClosesItsWindow` (`3219eacb`).
- T12-56 : rouge `f9aad86e`, vert `afe4457c`.
- T12-69 : rouge `89c001a9`, vert `9917b2cd`.
- L-C3 : rouge `1a0eddc1`, vert `db1b61b7`.
- SONS-31 : rouge `31acbca5`, vert `8ec6b5d7` (une note) ; rouge `f5f5c6b6`, vert `81b44feb` (un groupe lâché, dupliqué ou lié) ; rouge `6e2b1e47`, vert `e2d96329` (un groupe glissé en diagonale n'avale plus une note croisée en route).
- T12-81 : rouge `f0373408`, vert `189a4ca4`.

## À savoir
- T12-38 : en mode pro, l'avis d'annulation ne s'affiche pas (`AppRoot.kt:3129`, à REP-APPROOT).
- T12-81 : le partage en vidéo renomme par un autre chemin (`ShareSheet.kt:1169`, hors fiche) : un nom changé là allume encore « Annuler ».
- T12-56 : si un autre son se prépare ou s'enregistre au même moment, l'échec n'affiche pas son message ; Pad Live s'ouvre quand même.
- T12-69 : la lecture s'arrête seulement si la prise l'avait lancée ; une prise faite par-dessus une musique déjà en route ne la coupe pas.
- SONS-31 : ◀ ▶, ▲ ▼ et les outils de rythme ne coupent rien, donc un chevauchement reste possible par ces boutons (`docs/decisions/rep-rvm.md`).

## Tests
tests: *RepRvm*, *C04UndoSaysWhatTest, *Coquille7KeptSoundsTest, *F09ExportTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt, project-model/src/main/kotlin/com/pocketstudio/model/Notes.kt, app/src/test/java/com/pocketstudio/app/rhythm/C04UndoSaysWhatTest.kt, app/src/test/java/com/pocketstudio/app/coquille/Coquille7KeptSoundsTest.kt, app/src/test/java/com/pocketstudio/app/export/F09ExportTest.kt, project-model/src/main/resources/i18n/*/rep_rvm.json, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmExportTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmKeptSoundsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmMicTakeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmNotesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmTakeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmUnreadableTest.kt, app/src/test/java/com/pocketstudio/app/synth/RepRvmRollTest.kt, docs/decisions/rep-rvm.md
chemin: Rythme, ↶ après une prise | test: RepRvmTakeTest#undoingATakeSaysMyTakeAndShowsRedo
chemin: Ouverture, projet illisible | test: RepRvmUnreadableTest#aProjectThatCannotBeMovedAsideIsNeverWrittenOver
chemin: Partager, Annuler pendant le rendu | test: RepRvmExportTest#cancelDuringAShareStopsItAndClosesItsWindow
chemin: Pad Live, « Préparation… » | test: RepRvmExportTest#padsThatNeverComeDoNotHoldPadLive
chemin: Barre d'enregistrement, « Arrêter » | test: RepRvmTakeTest#stoppingATakeThatStartedTheMusicStopsTheMusicToo
chemin: Mes sons, annuler une suppression | test: RepRvmKeptSoundsTest#undoingADeletionKeepsAFavouriteAddedMeanwhile
chemin: Piano, une note posée ou allongée | test: RepRvmNotesTest#aNoteLengthenedOverTheNextStopsThere
chemin: Piano, un groupe lâché | test: RepRvmRollTest#aGroupDroppedOnAHeldNoteCutsIt
chemin: Piano, un groupe glissé en diagonale | test: RepRvmRollTest#aGroupDraggedAcrossARowSparesItsNotes
chemin: Partager, ↶ reste éteint | test: RepRvmExportTest#aNameTypedWhenSharingLeavesUndoUnlit

Résultats sur le code `e2d96329`, intégration `6707700b` fusionnée :
- appli, tests ciblés et tout `com.pocketstudio.app.synth` : 244 joués, 0 rouge, 6 sautés (des sièges, hors d'un tour de sièges) ;
- `:project-model:test` seul : 1627 joués, 0 rouge. Au premier passage, lancé en même temps que ceux de l'appli, `Tour7TutoNeedCostTest` (une mesure au chronomètre) était rouge ; rejoué seul : 15 ms au pire pour 60 permis ;
- `scripts/bench/garde-transverse.sh` : 14 classes, 551 tests, vert ;
- `scripts/bench/selftest.sh` : 389 verts, 0 rouge, 167 sautés.

Puis rejoué après la fusion du paquet 41 (`8020c3ce`) : `:project-model:test` 1627, 0 rouge ; tests de la fiche 77, 0 rouge, 1 sauté (siège) ; garde-transverse 551, vert ; self-test 389 verts, 0 rouge. `com.pocketstudio.app.synth` en entier n'a pas été rejoué après cette fusion.

Clés orphelines : aucune (`I18nCatalogTest` vert).
