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
- Rien de neuf. Le texte d'aide est réglé par la suite du lot (ci-dessous).

## Suite : texte d'aide (fiche réécrite, depuis 847bf008)
- `PianoRoll.kt:637` (Dessiner) dit maintenant « Touche une note : l'enlève ». Sélection (l. 636) dit toujours « …pour les choisir ».
- Clé et traduction changées dans les 14 `i18n/*/ultra2z5.json` (seule cette clé). L'ancienne clé n'existe plus nulle part.
- Rouge 4a57967e, vert 7433cb1e. Test : `PianoRollRound2Test.theHelpSaysATouchRemovesWithThePencilAndChoosesInSelect` (texte fr dans les deux modes, plus une traduction non vide dans chaque langue).
- Tests ciblés : `model.i18n.*`, `synth.PianoRoll*`, AppTexts, CountWords, TextsAudit, PseudoLocale : 168 verts. Garde transverse : 14 classes, 551 tests, VERT.
- Relecture neuve : aucun bloquant. Les 14 traductions sont justes et gardent la forme de leur phrase. Deux points mineurs, acceptés :
  - en ja et ko, « 削除 » et « 삭제 » reviennent aussi dans le menu de l'appui long ;
  - la phrase fr est écrite en dur dans le test.
