# Décisions : REP-RVM (2026-12-22)

- **T12-38, repère d'une prise par profondeur d'annulation.** Choix : retenir la profondeur du pas, pas son étiquette. Raison : l'étiquette change quand un réglage est réappliqué partout. Une mesure refaite au micro compte comme une prise. Retour arrière : `takeSteps` et `redoTakes` dans `RhythmViewModel`.
- **REV-L680, projet illisible impossible à mettre de côté.** Choix : l'appli s'ouvre sur un projet neuf en mémoire, jamais enregistré, et le dit. Raison : perdre un essai vaut mieux que perdre un projet. Retour arrière : `OpenedProject.writable`.
- **T12-56, délai de 90 s.** Choix : au-delà, Pad Live s'ouvre sans ses pads prêts et dit pourquoi. Raison : quelques secondes suffisent sur un téléphone lent. Retour arrière : `LIVE_STARTER_MS`.
- **T12-69, « Arrêter » n'arrête la lecture que si la prise l'avait lancée.** Raison : une prise faite par-dessus une musique déjà en route ne doit pas la couper (comportement d'avant, gardé). Retour arrière : `takeStartedPlay`.
- **L-C3, liste de favoris pleine.** Choix : le favori supprimé ne revient pas et le message existant le dit. Raison : le faire revenir effacerait un favori ajouté depuis. Un nom repris entre-temps reçoit un numéro.
- **SONS-31, la note posée gagne.** Choix : celle qui sonnait est coupée au début de la nouvelle, et la nouvelle s'arrête où commence la suivante de même hauteur. Changer la force seule ne coupe rien.
- **T12-81, le nom donné au partage n'entre pas dans « Annuler »** (décision de la fiche). Choix : seulement si le renommage précède le partage de 300 ms au plus ; un renommage à la main reste annulable. Raison : l'écran de partage renomme puis partage d'un trait, et ce fichier est hors de la fiche.
