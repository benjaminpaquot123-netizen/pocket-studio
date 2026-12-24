# Relecture neuve : lot C18T-05

relu : a52ec4a0da09e96022df556e22905d40f14aed40

## Relecture à la porte du paquet 50

Lecture seule du code, aucun test joué par le relecteur.

- Fusion : la tête du paquet (78bd264476) est bien absorbée. Seuls conflits : I18n.kt et des catalogues, résolus en gardant le côté rempli. Les 91 catalogues sont valides et ont les mêmes clés dans les 14 langues ; aucune phrase perdue.
- Depuis l'ancienne relecture, hors fusion : des textes seulement, aucun code.
- Code : les appels de la feuille de prise et du bouton de jeu suivent leurs nouvelles signatures ; rien d'ajouté dans le thread audio ; les sons des prises gardées restent protégés du ménage. La liste « fichiers: » est exacte.
- Gêne : une prise peut se perdre si une autre est armée pendant un échec d'écriture.
- Gêne ancienne : la longueur d'une brique ne passe que par 1, 2, 4, 8 et 16 mesures.
- Détail : le manque de place est reconnu d'après le texte de l'erreur, ce qui est fragile ; l'annonce de limite n'est dite qu'une fois ; une clé orpheline reste dans padlive.json.
- Dépôt public : aucun secret, audio, fichier binaire, nom de chanson, de pack ou de vendeur, ni lien symbolique trouvé.

## Relecture d'avant l'absorption
relu alors sur 54cec2b4b255c80b500994ef4cc749a8aa31727d

Lecture du code seulement : aucun test lancé. A/ = `app/src/main/java/com/pocketstudio/app/`.

## Trouvailles

1. `A/padlive/PlayedTake.kt:171-178` : la limite est calculée sur 60 s, mais le moteur reçoit 61 s (`arm`, ligne 228). En 4/4, entre 59,1 et 59,9 BPM environ, l'appli annonce 14 mesures au plus et en garde 15. Gravité : détail.
2. `A/padlive/PlayedTake.kt:175-176` : la limite n'est dite qu'une fois. Si je change le tempo après l'annonce, le nombre dit peut être faux. Gravité : détail.
3. `A/padlive/PerfShare.kt:166` : le résultat s'efface dès que `song` change. Si je modifie le morceau pendant l'écriture des pistes, la phrase de fin (« C'est prêt » ou « Pads sans leur son ») disparaît aussitôt, pour la même perf. Le partage s'ouvre quand même. Gravité : détail.
4. `A/padlive/PerfShare.kt:193, 208` : nouvelle perf pendant que les pistes de l'ancienne s'écrivent : sa feuille montre l'avancement de l'ancienne, boutons grisés, jusqu'à la fin. Elle repart ensuite de zéro. Gravité : détail.
5. `C18t05PerfTest#aFullPhoneIsSaidInWords` : le test ne prouve que la phrase générale, pas « L'appareil est plein… » (`A/padlive/PerfShare.kt:174`). Le code, lu, est juste. Gravité : détail.

## « Non pris » du rapport

- Brique : hors des fichiers permis, c'est vrai, mais le rapport la décrit trop petite. `LiveCells.loopBars` (`LiveCells.kt:69-75`) prend la plus proche de 1, 2, 4, 8, 16… : 3 mesures tournent sur 4 (une de silence), mais 5 tournent sur 4 et 9, 10 ou 11 sur 8, donc la fin de la prise ne s'entend pas. Vu dans le code, pas à l'écoute. Ancien, pas créé par ce lot. Mal classé : à ouvrir comme défaut à part, gravité gêne.
- Prise perdue si une autre est armée pendant l'échec : bien classé, détail.

## État des 14 défauts (à la lecture)

1. C18-live-75 : tenu, sur un pad comme dans une brique ; la prise revient et la feuille dit pourquoi.
2. C18-live-77 : tenu.
3. C18-live-78 : tenu sur un pad ; pas dans une brique (voir « Non pris »).
4. C18-live-76 : tenu (3/4 : 16 mesures ; 5/4 : 12 mesures).
5. V1-098 : tenu, avec les trouvailles 1 et 2.
6. C18-live-81 : tenu.
7. C18-live-88 : tenu.
8. C18-live-85 : tenu.
9. V1-229 : tenu.
10. C18-live-84 : tenu ; les retouches de la piste gardent le nom du son, les pistes séparées restent proposées.
11. C18-live-86 : tenu.
12. C18-live-121 : tenu, même loi que `Mixer.cpp:513-516`.
13. C18-live-83 : tenu, avec les trouvailles 3 et 4.
14. C18-live-82 : tenu, avec la trouvaille 5.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
