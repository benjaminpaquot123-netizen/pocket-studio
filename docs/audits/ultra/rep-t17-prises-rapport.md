# REP-T17-PRISES : rapport

Branche `eq/rep-t17-prises`, code `ec522e9a` (intégration `524a5cff`, `eq/rep-padlive` `50591ca0` et `eq/rep-rvm` `90fd0841` fusionnées). État : les 6 défauts de la fiche sont pris, tous « tenté ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-01 | Quand je ferme « Ta prise » par le retour ou en touchant à côté, ma prise est gardée, ou l'appli me demande avant de la jeter. | tenté |
| T17-02 | Quand j'arrête la lecture, ce que je viens de jouer est encore là : je peux le garder. | tenté |
| T17-94 | Quand garder ce que j'ai joué allonge la boucle, le message le dit (« 7 mesures, maintenant 11 »). | tenté |
| T17-92 | Le bouton « garder » ne s'offre que s'il a quelque chose à garder pour cet instrument. | tenté |
| PRISES-RYTHME | En mode Simple, les messages disent « Rythme », le nom de la page, jamais « Batterie ». | tenté |
| LP-40-SUITE | Quand j'annule la mise en brique, « Ta prise est dans une brique du Live » disparaît. | tenté |

## Rouge puis vert
- T17-01 : rouges `b99e91f9` et `d2ded9e7`, vert `cf381674`.
- T17-02, T17-92, T17-94 : rouges `54bd8a78` et `f4f7ff0f`, vert `6109b1a0`.
- T17-02, suite de la relecture : rouge `60b9297b`, vert `ec522e9a` (« Rien n'a été joué pendant la prise » se montre même quand il reste quelque chose à garder).
- PRISES-RYTHME : rouge `8c7e4d24`, vert `3aa26371`.
- LP-40-SUITE : rouge `abf83dcb`, vert `a7168a54`.
- `1aadc4ad` : les phrases neuves ne comptent plus de mots elles-mêmes (`CountWordsTest`).
- `RepT17PrisesKeepTest#keepingTheKeysLeavesThePadsToKeep` a changé dans `6109b1a0` : il comptait tous les coups du pad, il compte ceux ajoutés (le projet neuf en a déjà deux).

## À savoir
- **Banc, hors fiche** : `app/src/benTest/java/com/pocketstudio/bentest/Remise.kt:138` ferme `padlive_take_sheet` par le seul retour, qui ne la ferme plus. À changer en `listOf("padlive_take_drop")`, sinon le robot reste devant la question.
- **Rouge d'avant ce lot** : `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` (« the export is not running »), rouge deux fois ici et une fois sur l'intégration nue `3ddd2756`, seul dans sa copie.
- T17-02 : une seule touche essayée après l'arrêt ouvre une nouvelle mémoire ; « Garder » ne prend alors que cette touche (`docs/decisions/rep-t17-prises.md`).
- T17-92 : la mémoire est tenue par famille (touches, pads), pas par piste. Jouer sur un instrument puis ouvrir le clavier d'un autre propose encore « Garder » ; les notes vont sur la piste où elles ont été jouées.
- Jouer pendant une prise au clavier oublie aussi les pads joués avant et pas encore gardés.
- « Enlever » retire les notes gardées, mais la boucle reste allongée (déjà vrai avant).
- Écrans regardés : la feuille « Ta prise », sa question en français et en allemand, la barre « Ta prise » avec la boucle allongée (téléphone 360 × 780).

## Tests
tests: *RepT17Prises*, *T17TakeSheetBackTest, *T17StopKeepsPlayedTest, *RecordWithoutFearTest, *RecordZone4Test, *F15TakeUndoConfirmTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/test/java/com/pocketstudio/app/human/T17TakeSheetBackTest.kt, app/src/test/java/com/pocketstudio/app/human/T17StopKeepsPlayedTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PrisesBrickTest.kt, app/src/test/java/com/pocketstudio/app/record/RepT17PrisesKeepTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17PrisesRythmeTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepT17PrisesModelTest.kt, project-model/src/main/resources/i18n/*/rep_t17_prises.json (14 langues), docs/decisions/rep-t17-prises.md, docs/audits/ultra/rep-t17-prises-rapport.md, docs/audits/ultra/rep-t17-prises-relecture.md
chemin: Pad Live, « Ta prise », retour | test: T17TakeSheetBackTest#backOnTheTakeSheetDoesNotThrowTheTakeAway
chemin: Pad Live, « Ta prise », toucher à côté | test: T17TakeSheetBackTest#touchingBesideTheTakeSheetDoesNotThrowTheTakeAway
chemin: Pad Live, « Garder ta prise ? » | test: T17TakeSheetBackTest#theQuestionBringsBackThePlacesOrThrowsTheTakeAway
chemin: Clavier, arrêter la lecture puis garder | test: T17StopKeepsPlayedTest#whatWasPlayedOverTheMusicCanStillBeKeptOnceStopped
chemin: Barre d'enregistrement, prise vide avec des notes à garder | test: RepT17PrisesKeepTest#anEmptyTakeIsSaidEvenWithSomethingToKeep
chemin: Barre d'enregistrement, une prise n'est pas offerte deux fois | test: RepT17PrisesKeepTest#whatATakeWritesIsNotOfferedAgain
chemin: Rythme, « Garder » sans pad joué | test: RepT17PrisesKeepTest#aKeyIsOfferedOnTheKeyboardAndNotOnThePads
chemin: Clavier, garder allonge la boucle | test: RepT17PrisesKeepTest#aLoopGrownByWhatIsKeptIsSaid
chemin: Remix, découpe en phrases, mode Simple | test: RepT17PrisesRythmeTest#thePhrasesSayRythmeInSimpleMode
chemin: Pad Live, annuler la mise en brique | test: RepT17PrisesBrickTest#undoingTheBrickTakesItsWordAway
