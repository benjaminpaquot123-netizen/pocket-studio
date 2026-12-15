# Tour 9 — lot EC17-S17 : rapport

Branche `eq/ec17-s17`. Commits : 134181ce (rouge), f991d786 (vert), cd70b01b (garde du doublon).

## t6-ec17 (Remix, pt-BR, 200 %, Simple, téléphone)
- Cause : à 200 % la page Remix est « courte » ; la rangée du pouce passe alors en bout de défilement, mais la carte de la chanson cachait quand même son « Cortar o que eu quiser » (renvoi vers une rangée hors de vue). Le premier `cut_song_*` à l'écran était la ligne d'aide, pas un bouton.
- Correctif (`RemixScreen.kt`) : sur page courte, la carte garde son bouton et la rangée du bas ne porte plus la chanson ; sur page normale, rien ne change (F53bCutAtThumbTest vert).
- Test : `Ec17ThumbRowAfterSeparationTest` rouge avant, vert après (bouton de la carte, un seul `cut_song_<id>`, écran de découpe ouvert).
- Rejeu `t6-ec17-un-bout-courbe` : oracle tenu.

## t9-s17 (tuto ch.5 detroit, lead_do, pt-BR, Pro, 130 %, phone360)
- Déjà fait : `S17TutoRollBringsDottedTest` vert d'emblée. Toucher `tuto_notes_left` replie et cadre le rouleau : les trois hauteurs pointillées (69, 72, 76) sont visibles ; toucher la première fait passer de 10 à 9 notes restantes. Aucun changement dans `PianoRoll.kt`.
- L'appli nomme ces notes « Lá3, Dó4, Mi4 » ; le siège a dit « La4, Do5, Mi5 » (octave du banc).
- Rejeu `t9-s17-glisse-pointille` : oracle non tenu, attendu. L'oracle « Falta tocar 1 nota pontilhada » vient d'un siège où il ne restait que 2 notes ; depuis l'amenée il en reste 10, et le glissé du rejeu ne croise aucune note pointillée. Rejeu à réécrire côté banc (hors lot).

## Vérifications
- `remix.*` : 74 classes vertes. `garde-transverse.sh` : VERT (14 classes, 550 tests).
- Ce qui n'est pas vert : le rejeu s17 (oracle du banc, voir ci-dessus).
