# Décisions du lot REP-T17-REMIX (2026-12-22)

- **T17-36** : une chanson ouverte, « Choisir une chanson » (à contour) reste sous le pouce, au-dessus de « Découper la chanson » ; côte à côte sur une page courte. Raison : il ne restait que tout en bas de la page. Retour arrière : enlever `pickButton` de `RemixThumbRow`.
- **T17-103** : un bout de l'atelier garde son nom (« Voix · Phrase 3 ») sur un pad, une piste, une case Remix ou un pad live ; un second exemplaire prend un numéro de plus ; un nom trop long pour une piste garde son numéro. Sur la tuile, le nom tient sur deux lignes. Un passage pris au vol, sans bout à l'atelier, garde « Voix 1 ». Retour arrière : `pieceName` rend null.
- **T17-104** : « Mes bouts » a sa propre bande de 72 dp sous la page, au lieu de flotter dessus. Raison : une place réservée ne protège que la fin d'une page qui défile, jamais ce qui passe dessous. Prix : la page perd 72 dp quand il y a des bouts. Retour arrière : l'ancien `Box` et `LocalFloatingRoom` à 72 dp.
- **T17-106** : l'atelier et le retour de découpe se ferment quand le projet change ; le même morceau rouvert retrouve son atelier. Retour arrière : enlever `workshopIn`.
- **T17-105** : la boucle reste calée à la mesure (la rallonger décalerait la musique) ; le message le dit : « Coupé à la mesure : la boucle dure 4 temps, la fin du bout ne s'entend pas. » En dessous d'un quart de temps perdu, rien n'est dit. Retour arrière : `cutAtTheBar` rend un texte vide.
- **T17-100** : écouter un bout arrête toujours la musique, et l'écran le dit. Poser un bout ne l'arrête pas. Retour arrière : enlever `musicPaused`.
- **COUPE-ENVOI** : un passage qui suivait sur une autre piste n'y devient un bout qu'une fois l'envoi arrivé. Retour arrière : `CutModel.sent` appelle `settle` avant l'envoi.
- **COUPE-DOUBLE** : « Annuler » d'un envoi rend à la piste le bout envoyé, avec son nom et sa couleur, si rien d'autre ne s'en sert et si les repères n'ont pas bougé. Retour arrière : `letGo` redevient `free`.
- **Textes comptés** : le nombre de temps passe par « %d temps », déjà traduit avec ses pluriels ; aucune forme neuve dans `plurals.json`, hors de la liste du lot.
