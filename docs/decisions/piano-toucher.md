# Piano roll : un toucher enlève une note (lot PIANO-TOUCHER, 2026-12-17)

Défaut T16-05 (suite), grave (`docs/audits/ultra/tri-tour16/TRI.md:23`).
Phrase d'acceptation : « Dans le piano roll, avec l'outil crayon (dessin), une note mal placée s'enlève d'un toucher. »

## Choix
- Le roll a bien un outil crayon distinct : la puce « ✏ Dessiner » (par défaut), à côté de « ⬚ Sélectionner ».
- Outil « ✏ Dessiner », aucune note choisie : un toucher court sur une note l'enlève (`actions.remove`, une étape d'annulation : « Annuler » la ramène). Façon FL Studio Mobile.
- Outil « ✏ Dessiner », des notes déjà choisies (après un appui long) : le toucher ajoute ou retire la note du choix, comme avant ; on est alors dans un geste de choix, pas de dessin.
- Outil « ⬚ Sélectionner » : inchangé, le toucher choisit.
- Appui long : inchangé (menu Copier, Dupliquer, Supprimer).
- Glisser une note : la déplace toujours (le bout : l'allonge) ; jamais de suppression au glisser.
- Tuto avec des notes en pointillés à écrire : inchangé (le toucher écrit la note en pointillés la plus proche).

## Comportement remplacé
« Phase 37 : un toucher choisit la note » (commentaire `PianoRoll.kt`, branche `else` du geste). Aucun test ne vérifiait ce choix au toucher en mode Dessiner (tests du roll, du tuto, `GestureBudgetTest`, `HumanThreeTouchesTest` verts après la correction).

## Retour arrière
Retirer la branche `selection.isEmpty() -> actions.remove(note)` dans `PianoRoll.kt` et le test `PianoRollRound2Test#aTapOnANoteWithThePencilRemovesIt`.
