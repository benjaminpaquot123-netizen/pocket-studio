# Relecture neuve : lot C18T-23

relu : b60d4579ca261a0f522de51c916e187342fe8165

Relecteur neuf (sous-agent), en lecture seule, aucun test lancé : les chiffres de tests du rapport ne sont pas vérifiés par lui. Code lu à `5de316b7e` ; depuis, seul le rapport a changé, relu à `b60d4579c`.

## Bloquant, grave
Aucun trouvé.

## Gêne (laissées, dites dans le rapport)
1. `RvmNoteTakes.kt`, `takeNotesIn` : j'efface une note de ma prise puis j'en dessine une autre de même durée, et de même hauteur, place ou force ; « Refaire » enlève ma note, « Remettre en rythme » la déplace. Annulable. La phrase de remix-53 n'est donc pas absolue.
2. `RvmSceneFollow.kt`, `followSceneMove` (interdit au lot) : prise en partie 3, je supprime la partie 2 vide, puis « Refaire » vise l'ancien numéro. Des coups de l'utilisateur dans une autre brique peuvent partir, et la prise reste. Annulable. Reste de remix-55.
3. `RvmKeepNoteTake.kt:16`, `showTheTakesPart` (interdit au lot) : une prise faite seulement de coups rejoués dans une autre partie montre sa carte, l'écran reste sur la partie affichée. Suite de remix-41.

## Détail (laissés)
4. `takeEnded` : le journal dit 0 coup pour une prise toute rejouée, la carte dit N.
5. `RvmMovePlay.kt:13` : puce « Sustain » et pédale en même temps, changer de piste lâche aussi la pédale pour la prise ; le commentaire dit le contraire.
6. `nextPartsFirstStep` : une partie lancée à la main hors du morceau garde l'ancien comportement.
7. Tests : celui de remix-41 ne joue pas « Refaire » ; aucun n'annule après un déplacement de brique, ni ne change de partie avant « Refaire » une prise acid. Les neuf tests de bords n'ont jamais été rouges.

## Suivi et trouvé juste, par lecture
- live-123 : `brickAt` lit les lancements réels de la prise, un appui avant son début et une piste arrêtée compris.
- remix-91 : le coup écrit dans la partie suivante déjà préparée est renvoyé au moteur.
- remix-53, 55, 49, 84, 98 : courbes, déplacement (échange et remplacement), longueur de boucle, piste de la prise et pistes liées suivent, dans le même pas d'annulation. remix-92 : bien « déjà fait ».
- Annuler et rétablir ferment la carte : aucun numéro périmé vu, ni pas d'annulation de trop ou manquant.
- Périmètre : sept fichiers de production, tous permis ; deux lignes dans `RhythmViewModel.kt`. Dépôt public : rien d'interdit vu.

Verdict : 0 bloquant, 0 grave
