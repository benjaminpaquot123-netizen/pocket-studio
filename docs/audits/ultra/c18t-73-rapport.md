# Rapport du lot C18T-73 (correcteur) : ajouter, copier, supprimer une piste

Branche `eq/c18t-73`, partie de `eq/c18t-58` (da768d0f), avec `eq/c18t-01`, `eq/c18t-10` et l'intégration `ccr-80af1a1b-mn0wec` (f63bece5) fusionnées ; puis, par 11acc3b28, la nouvelle tête d'`eq/c18t-10` (af30e0ef0), qui apporte le paquet 49 : ce lot doit donc entrer avec ou après lui. Enfin 8069dbc63, sa tête suivante (zones de texte vides 58 à 91, aucun code des écrans). État : « tenté » (un testeur neuf doit le constater).
Rouges : 241f5faa, 55d3d30a, b0df247c, 472dd63b, 7ba578dd. Verts : 794a77d3, c3cdc160, 47c5e540 (ce dernier répond à la première relecture). Aucun « déjà fait », aucun « non pris », aucun texte neuf, aucune clé orpheline de ce lot.

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| C18-rythme-285 | tenté | C18t73CopyModelTest#aCopyNamedAsTheAssistantsSecondBassStaysOnItsOwnOnceReopened, C18t73CopyTest#theCopyOfTheBassKeepsItsNotesWhenTheBassIsEmptied |
| C18-rythme-403 | tenté | C18t73CopyModelTest#aCopyOfTheBassEmptiedLeavesTheSubAlone |
| C18-rythme-62 | tenté | C18t73WaltzMelodyTest (dont everyMetreHasTheSameBarsAsFourFour) |
| C18-rythme-107 | tenté | C18t73FirstTrackPartsTest, C18t73TracesTest#aTrackInTheFirstOnesPlacePlaysThePartsAsTheyAre |
| C18-rythme-176 | tenté | C18t73DuckTest#aTrackAddedToTheAssistantsSongDucksUnderTheKick, aDuplicatedTrackOfTheAssistantsSongStillDucksUnderTheKick, aTrackInADeletedOnesPlaceDucksUnderTheKick |
| C18-rythme-333 | tenté | C18t73HistoryTest (cinq tests) |
| C18-rythme-413 | tenté | C18t73FirstTrackVersionTest (trois tests) |
| C18-rythme-121 | tenté | C18t73TracesTest#aKnobLearnedOnADeletedTrackDoesNotMoveTheNextOne, theFirstTracksKnobGoesWithIt |
| C18-rythme-122 | tenté | C18t73TracesTest#aNewTrackDoesNotTakeTheDeletedOnesStartVolume |
| C18-rythme-166 | tenté | C18t73MidiKnobTest#theKnobOfAReplacedEffectLeavesTheNewOneAlone |
| C18-rythme-244 | tenté | C18t73SoundNameTest#theKeyboardPanelNamesTheSoundAsThePadDoes, theTracksSoundIsNamedAsThePadIs, aKitsSoundIsNamedAsOnThePad |

Gardes, vertes dès leur écriture : tous les `control_…`, `C18t73CopyModelTest#theBassEmptiedLeavesItsCopyAlone`, `C18t73DuckTest#aCopyOfTheSubDropStaysOut` et `aTrackAddedDoesNotTickTheGuidesSidechainStep`, `C18t73MidiKnobTest#undoGivesTheKnobBackWithItsEffect` (« Annuler » le rendait dès la première réparation).

Choix et limites : `docs/decisions/c18t-73.md`. Ce qu'on verra de nouveau : un son de kit joué au clavier s'appelle « Caisse », sans le nom du kit, comme sur le pad.

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : 8 clés orphelines, héritées, aucune de ce lot.

## Restes, écrits sans les réparer

- Fichiers d'avant ce lot : une copie déjà faite reste liée à sa basse ; une piste ajoutée à la main reste hors du bus « Musique », sa copie aussi ; une première piste déjà supprimée puis remplacée peut encore retrouver ses anciennes notes par « Remettre ».
- « Tout remettre à normal » met la copie d'une piste à 0 dB, pas au volume que l'assistant avait donné à l'original (hérité, hors fiche).
- `RhythmScreen.kt:1557` montre encore le nom du kit devant le son du pad ; un nom que seul `StarterWizard.shownLabel` traduit n'est pas traduit sur le pad. Fichiers hors liste ; le second cas n'est pas prouvé.
- `GuideActions.kt` (hors liste, hérité, lu et non prouvé par un test) : le « coupe-bas » du Guide décale les effets d'une case et leurs courbes, mais pas les boutons MIDI appris dessus (`:453-462`) ; « Ramener » après « Copier cette chaîne sur… » laisse un bouton appris sur l'effet copié piloter l'effet revenu (`:217-245`). C18-rythme-166 est donc tenu pour un effet remplacé à la main, pas par ces deux chemins du Guide.
- Une ligne du Guide qui ne parlait que des silences d'une piste supprimée reste dans l'historique, sans effet.
- `TutoChecks.kt:1708` (hors liste) fait revenir la première piste sans le ménage de ce lot ; sans effet si elle a été supprimée depuis ce lot.
- `C18t73MidiKnobTest` ne joue que le remplacement à la main ; `C18t73FirstTrackPartsTest` ne joue que le silence d'une partie, le reste est prouvé sur le modèle par `C18t73TracesTest`.
- La moitié « Accords » de C18-rythme-62 est au lot C18T-88.

## Mesuré, sur la fusion 11acc3b28

- `:project-model:test` en entier : 1777 tests, 1 rouge (ci-dessus).
- Appli, ligne « tests: » avec les classes CaptureMatrix, C18t01, C18t10 et C18t58 : 594 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` sur aba0209cf (même code) : partie appli VERTE, 48 classes, 757 tests ; partie « langues » ROUGE, par le seul `I18nCatalogTest` (clés orphelines ; `KoreanRegisterTest`, nommé avec lui, est vert dans la suite entière) ; code 1.
- `scripts/bench/selftest.sh` sur aba0209cf (même code) : vert, 401 verts, 0 rouge, 168 sautés connus.
- Capture du panneau du clavier en anglais regardée en entier, non commitée.

Les endroits prouvés sur le modèle seulement (vider la copie d'une basse, baisse sous le kick, boutons MIDI et volume de départ d'une piste supprimée) n'ont pas de ligne « chemin: » : leurs tests sont dans `project-model`.

À jouer par le testeur neuf pour 285 et 403 : les sièges proposés 2-Ce et 3-Ee du tour 18 demandent ces gestes.

## Pas vérifié

Rien n'a été écouté : la baisse sous le kick est prouvée par la présence de la piste dans le bus, pas à l'oreille. Aucun clavier MIDI branché. Aucun essai sur un téléphone.

tests: --tests '*C18t73*' --tests '*TrackSoundNameTest' --tests '*Tour9TextesGuideSoundNameTest' --tests '*Tour9LayersOwnSoundNameTest' --tests '*Tour9RollFinishTest' --tests '*AddTrackKindTest' --tests '*DeleteEverywhereTest' --tests '*RecordWithoutFearTest' --tests '*Sea12VersionsPartCountTest' --tests '*Review3539AppTest' --tests '*RepT17LiveTest'

fichiers: app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t73SoundNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t73CopyTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t73FirstTrackPartsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t73MidiKnobTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t73WaltzMelodyTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Automation.kt, project-model/src/main/kotlin/com/pocketstudio/model/LinkedNotes.kt, project-model/src/main/kotlin/com/pocketstudio/model/NewTracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongVersions.kt, project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t73CopyModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t73DuckTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t73FirstTrackVersionTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t73HistoryTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t73TracesTest.kt

chemin: Mes pistes, dupliquer une basse | test: C18t73CopyTest#theCopyOfTheBassKeepsItsNotesWhenTheBassIsEmptied
chemin: Instruments, « Écrire une mélodie pour moi » en 3/4 et 5/4 | test: C18t73WaltzMelodyTest#theMelodyWrittenForMeInThreeFourHoldsWholeBars
chemin: Morceau, une piste ajoutée après la suppression de la première | test: C18t73FirstTrackPartsTest#theTrackAddedAfterTheFirstIsDeletedIsHeardEverywhere
chemin: Mixer, un effet remplacé et son bouton MIDI | test: C18t73MidiKnobTest#theKnobOfAReplacedEffectLeavesTheNewOneAlone
chemin: Panneau du clavier et nom du son de la piste | test: C18t73SoundNameTest#theKeyboardPanelNamesTheSoundAsThePadDoes

corrige: C18-rythme-285 | gravité: grave | rejeu impossible : le défaut est dans le modèle (lien entre pistes jugé au nom), aucun journal ni rejeu gardé dans le dépôt ne duplique puis vide une basse, et `rejeux/` est hors des fichiers de la fiche ; prouvé rouge puis vert par C18t73CopyTest
corrige: C18-rythme-403 | gravité: grave | rejeu impossible : le défaut est dans le modèle (lien entre pistes jugé au nom), aucun journal ni rejeu gardé dans le dépôt ne duplique puis vide une basse, et `rejeux/` est hors des fichiers de la fiche ; prouvé rouge puis vert par C18t73CopyModelTest
corrige: C18-rythme-62 | gravité: moyen
corrige: C18-rythme-107 | gravité: moyen
corrige: C18-rythme-176 | gravité: moyen
corrige: C18-rythme-333 | gravité: moyen
corrige: C18-rythme-413 | gravité: moyen
corrige: C18-rythme-121 | gravité: mineur
corrige: C18-rythme-122 | gravité: mineur
corrige: C18-rythme-166 | gravité: mineur
corrige: C18-rythme-244 | gravité: mineur
