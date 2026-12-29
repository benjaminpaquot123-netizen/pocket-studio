# Relecture neuve : lot C18T-23

relu : 73c7e83302c5662b83bce598dd2fb143a99e22ac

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

## Deuxième relecture neuve (2026-12-25, paquet 52)
La première relecture, ci-dessus, porte sur `b60d4579ca261a0f522de51c916e187342fe8165`. Un autre relecteur neuf a lu ce qui s'est ajouté jusqu'à `d71e91c02d` : la fusion de C18T-85 (`fa6458892b`) et la ligne « fichiers: » du rapport. Par lecture, sans test.
- La fusion est celle que git fait seul ; un seul fichier de code commun, `RhythmViewModel.kt`, ajouts éloignés et tous présents ; aucun conflit de sens vu entre les deux lots.
- La ligne « fichiers: » est exacte et complète pour ce lot.
- Gêne, antérieure à ce lot et à la fusion, laissée : les prises ignorent le gel de piste (`RvmNoteTakes.kt:371` et `:267-272`). Carte de prise ouverte, piste gelée ensuite : « Remettre en rythme », « Comme joué » ou « Refaire » changent quand même les notes et les envoient au moteur, qui devrait jouer l'instrument en plus du son gelé (déduit du code, pas entendu). « Refaire » relance aussi l'enregistrement sur la piste gelée (`RvmToggleRecord.kt:73` ne refuse que l'allongement de la boucle).
- Détail : le rapport ne parle pas de la fusion de 85. Tests joués par la discussion du paquet 52 sur `d71e91c02d` : `C18t23*` et `C18t85*`, 67 joués, 0 rouge, 0 sauté.
- Pas vérifié par ce relecteur : compilation, son, corps des tests, traductions de 85 hors anglais et arabe.

## Relecture neuve pour le paquet 52 (2026-12-25)
La relecture précédente porte sur `d71e91c02d583fced817a882a49353f87fba860a`. Un autre relecteur neuf a lu ce qui a changé depuis, par git seul, sans test.
- Aucun code ni test ne bouge : le filtre `*MoveScene*` du rapport ne visait aucune classe ; `*SceneMove*` vise `F14StopAfterSceneMoveTest`, `RvmSceneMoveDuringTakeTest` et `SceneMoveTest`.
- Détail : `SceneMoveTest` est dans `project-model`, il ne tourne que si ce module est lancé.
- Tests joués par la discussion du paquet 52 : `*SceneMove*` de l'appli, 5 joués, 0 rouge.

Verdict : 0 bloquant, 0 grave
