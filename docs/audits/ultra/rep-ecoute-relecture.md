# Relecture neuve : lot REP-ECOUTE

relu : a00fd4e1f

Relecteur : sous-agent neuf, n'a pas écrit le code ; lecture seule, aucun test lancé par lui. Trois passages sur le lot : c55d6613, bcd79da6, puis a8fb94e2. Un autre sous-agent neuf a relu à a00fd4e1f la seule réparation du paquet 44 ; depuis a8fb94e2, rien d'autre n'a changé que des docs de l'intégration.

- Premier passage, 1 grave : une chanson choisie au-delà de sa fin restait muette quand sa copie plus longue arrivait. Corrigé : rouge a336c26a, vert 93a2cb8c ; code relu au deuxième passage.
- Premier passage, 2 moyens : le test de T18-STEM joue un état que l'appli n'atteint pas, et L-R2 n'est fait qu'en partie. Traités : test ajouté par `Engine`, rapport corrigé.
- Contrôle du banc resserré : place de la chanson après le changement de tempo, message de la chanson inconnue.
- Fil audio : ni allocation, ni verrou, ni log ajouté. Fichiers : tous dans la fiche. Ni audio, ni secret.
- Réparation du paquet 44 : le test du rapport d'écoute lit bien le bloc du rapport, attentes inchangées, échec clair s'il y a zéro ou deux blocs, aucun autre lecteur de ces blocs. Test relancé par le relecteur : 2 sur 2 verts.

Reste ouvert (rien de grave dans le lot) :
- Une autre chanson posée directement sur celle qui joue, à une place au-delà de sa fin, resterait muette ainsi que sa copie. Théorique : `pushRemix` retire d'abord l'ancienne chanson.
- Le commentaire de `install` (`StemPlayer.h:87`) est un peu plus large que le code : après un ▶ lancé au-delà de la fin, la copie ne démarre pas non plus.
- Le banc laisserait passer une fin de chanson en retard de moins d'une seconde.
- Si la chanson finit avant l'arrivée de sa copie plus longue, le reste attend le prochain ▶ (accepté dans les décisions).
- Ancien, hors du lot, lu et pas rejoué : copie posée trop loin après un ▶ lancé loin dans le morceau (`Remix.kt:143`, `StemPlayer::install`).
- `RecordingSink.kt` (hors de la fiche) n'écrit pas encore les lignes `SONGSTEMS`.
- Le test du rapport dépend du texte exact de la ligne qui lance le bloc : la changer le fait échouer avec un message clair.
- Rien écouté, rien essayé sur un téléphone.

Verdict : 0 bloquant, 0 grave
