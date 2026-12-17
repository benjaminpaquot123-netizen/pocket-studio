# Lot PIANO-TOUCHER (2026-12-17) : rapport

Branche `eq/piano-toucher` depuis de46b32a7. Défaut T16-05 (suite), grave.
Phrase : « Dans le piano roll, avec l'outil crayon (dessin), une note mal placée s'enlève d'un toucher. »

## Fait
- Rouge 4409213d : `PianoRollRound2Test#aTapOnANoteWithThePencilRemovesIt` (rien d'enlevé au toucher).
- Vert 4ee36d1c : `PianoRoll.kt` (branche du toucher court sur une note) : outil « ✏ Dessiner », rien de choisi → `actions.remove(note)` (une étape d'annulation, `RhythmViewModel.removeNote` → `editTrackNotes`). Choix et retour arrière : `docs/decisions/piano-toucher.md`.
- Tests ciblés : `synth.*`, `tuto.Tour6*/Tour7*/Tour9*/T11*`, `GestureBudgetTest`, `HumanThreeTouchesTest`, `NotesLotTest` : 599 tests verts.
- Capture : l'écran ne change pas de dessin (geste seulement) ; capture `piano_roll` regardée en entier.

## Relecture neuve (sous-agent)
Aucun bloquant. Gestes gardés : glisser, appui long, tuto à pointillés, deux doigts, outil Sélectionner, sélection non vide. Points mineurs acceptés :
- un toucher annulé par le système (bord d'écran, volet) peut enlever la note : annulable ;
- double toucher rapide sur une case vide en Dessiner : écrit puis enlève (façon FL Studio Mobile) ;
- tuto, toutes les notes en pointillés écrites : un toucher enlève une note (une seule note d'un accord).
- Le KDoc de `GestureBudgetTest:877` était déjà périmé (hors liste).

## Ce qui n'est pas vert
- Le texte d'aide sous le roll (`PianoRoll.kt:637`) dit encore « Touche une note : la choisit ». Sa traduction vit dans `project-model/src/main/resources/i18n/*/ultra2z5.json`, hors de la liste du lot : à changer par un lot de textes (« Touche une note : l'enlève »).
