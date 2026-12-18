# Relecture neuve : lot remix-code (tour 9), rouge de paquet 24

Relu : fc0efd956

Relecteur : sous-agent neuf, n'a pas écrit le code. Diff relu : `git diff b483317c1 fc0efd956` (47 fichiers).

- oneUndoPath : `fun undo(` ne reste que dans RhythmViewModel.kt et CutModel.kt (ShelfHistory retiré de CutShelf.kt, `undo()` retiré de CutShelfStore et de StemBoardHost). Aucun appelant restant de `canUndo`/`canRedo`/`lastEdit`/`store.undo` côté atelier, et aucun hôte de test qui surcharge encore `undo()`.
- « Annuler » du bandeau (StemBoardRouter.undoLast) : un pas périmé est toujours refusé avant (`lastStep() !== step`). Le vrai hôte (RhythmViewModel:7491) ne lance `undo()` que si `session.undoTop === step` et non nul, puis il confirme par le changement du sommet. Résultat : refusé pendant un enregistrement, et jamais l'annulation d'un autre geste. putOnLivePad et putOnNewAudioTrack font leur `session.edit` de façon synchrone avant `landed()`, donc le pas saisi est bien celui de la pose.
- takeBack(null) renvoie false sans rien annuler. TakeBackOwnStepOnlyTest peut échouer : `setTempo` crée un pas, et un `takeBack(null)` qui annulerait remettrait l'ancien tempo.
- Atelier : `putBack` ne remet que la dernière pièce supprimée, une seule fois, sous @Synchronized, par `CutShelf.restore` (à sa place, sinon en pièce libre). Aucune pièce ne se perd. L'offre tombe après un renommage, une couleur, une copie, une autre suppression ou un `removeSong`. ShelfUndoTest et CutShelfTest peuvent échouer (une seule fois, refus après une copie).
- Textes : « Déjà sur le pad %d : « %s ». » et « Mis à jour : pad live %d. » ont été changés dans les 14 langues. L'ordre %d puis %s est gardé partout et aucune ancienne clé n'est encore utilisée. Les 28 JSON modifiés sont valides, sans clé en double.
- Pluriels : pl few/many et ar two/few/many ont été ajoutés pour les 5 clés `trCount` (bouts, chansons, atelier, endroits, rangés). Les accords sont justes (kawałki/kawałków, w %d miejscach ; en arabe, pluriel de 3 à 10 et singulier de 11 à 99). En arabe, « two » sans %d suit l'usage déjà présent (« %d mesures|two »).
- Sièges a8 et Coquille2 : ils passent par « Mettre dans mon projet » (`use_`, `remix_dest_*`, `import_go`, tags présents) ou par `useSong(asSource = true)`. L'ancien texte est cité.

Relectures neuves précédentes du même rouge (sous-agents neufs) : 8a4d27bd1, un défaut tenu par le diff, `takeBack(null)` défaisait le geste d'à côté : rouge 467ef3786, vert 70185c275 ; 70185c275, un point mineur inatteignable, écrit en limite (eb137d933).

Mineurs (notés, pas bloquants) :
- StemBoardRouter.kt:448 : quand le pas saisi est nul (pose sans pas, cas rare côté projet), le refus affiche « Pas d'annulation pendant un enregistrement », message faux hors enregistrement, et le bandeau garde un « Annuler » qui n'aboutira jamais. Déjà écrit en limite (`docs/decisions/tour-9-remix-code.md`) : toute pose du projet passe par `session.edit`.
- WorkshopScreen.kt:211 : `lastRemoved` n'est pas observé par Compose. Après un renommage, le bandeau peut rester affiché jusqu'au prochain redessin ; le toucher ne fait alors rien (même schéma qu'avant avec `lastEdit`).

Verdict : 0 bloquant, 0 grave
