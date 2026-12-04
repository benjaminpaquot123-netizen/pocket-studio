code testé : d90274353 (le siège a joué bc0c6574, qui ne diffère de d90274353 que par sa fiche sous `docs/`)
joué par : sous-agent neuf (siège a, « Lucie », niveau 4 confirmé, mode Pro) ; rendu et écoute : testeur-compositeur du tour 14

# Tour 14 : un morceau ACIDCORE de 3 minutes en mode Pro

## Méthode (celle du tour 13, reprise telle quelle)
1. Banc vérifié d'abord : `scripts/bench/selftest.sh` vert (320 verts, 0 rouge, 104 sautés), tampon dans `docs/audits/ultra/sieges/tour-14/acidcore/lotA/`.
2. Un siège neuf compose le morceau sur le téléphone simulé (`scripts/human-tester.sh`), 269 gestes, verdict du banc « ok ». Brief : `docs/audits/ultra/sieges/tour-14/acidcore/brief-a.md` ; rapport du siège : `lotA/a/rapport.md`.
3. Le projet sauvé par l'appli est copié hors du dépôt et rejoué par `scripts/real-projects.sh` : import, lecture en direct par `ps_live` (le chemin du téléphone, niveau seconde par seconde) puis export par `ps_render`.
4. Le banc remplace les sons de la bibliothèque rééchantillonnés par une sinusoïde de 220 Hz (`app/src/test/java/com/pocketstudio/app/human/BenchResample.kt:58`) : le kick du projet était donc un son de remplacement. Pour juger le kick, le rendu a été refait avec le vrai kick du kit acid techno de l'appli à la place (test sans banc). Les chiffres ci-dessous viennent de ce second rendu.

## Le morceau
« Acidcore Lucie », 160 BPM, 120 mesures, 3 min 00 s. Intro (16 mes.), Montée (16), Drop 1 (32, « Joue dans » une variante de batterie), Pont (16), Montée 2 (8), Drop 2 (24), Fin (8, Acid coupée). Kick du kit acid techno, ligne Acid 303 à pas (accents, glissés, octave), saturation sur l'Acid, réverbe, effet « Pompe », 3 automatisations (courbe « Live : Montée », coupure du kick dans la montée, coupure de filtre enregistrée au bouton). Projet sauvé, fermé, rouvert identique, exporté.

Écoute : page Artifact privée https://claude.ai/artifact/V31fRSdiwTFM6dtL5qeo6a (MP3 du rendu en direct, jamais dans git).

## Mesures (rendu en direct, vrai kick)
- Direct : « OK: 0 flags over 182 s », aucune allocation dans le callback (0 sur 91 000 rappels), aucun NaN.
- Export : 180,0 s, −9,5 LUFS, crête vraie −1,18 dBTP (avec le kick de remplacement : −8,0 LUFS, −1,20 dBTP).
- Kick : part du grave (35-110 Hz) −2,8 dB dans les drops, comme la référence jump-up (−2,8 dB). Le kick n'est ni noyé ni absent.
- Limiteur en direct : jusqu'à 6,9 LU de perte avec la cible Club (référence jump-up : 6,1 LU). Même ordre que la référence, rien de neuf.

| Partie | Secondes | Niveau (dBFS RMS) | Part du grave |
|---|---|---|---|
| Intro | 0-24 | −9,0 | −3,6 dB |
| Montée | 24-48 | −9,4 | −4,7 dB |
| Drop 1 | 48-96 | −8,6 | −2,8 dB |
| Pont | 96-120 | −8,6 | −2,7 dB |
| Montée 2 | 120-132 | −8,7 | −2,7 dB |
| Drop 2 | 132-168 | −8,6 | −2,8 dB |
| Fin | 168-180 | −21,2 | −14,2 dB |

## Défauts neufs

Compte : 0 bloquant, 3 graves, 9 gênes.

### Graves
1. **La fin fabriquée laisse 8 secondes de quasi-silence.** Rejouer : projet acidcore, « Ajouter une fin » (8 mesures), lecture du morceau en direct. Le son fond en environ 3 s (t = 170 à 174 s, de −11 à −47 dBFS), puis reste à −56 dBFS de 174 à 182 s. Pour l'auditeur, le morceau s'arrête et le silence dure jusqu'au bout. Acceptation : « Quand j'ajoute une fin, le morceau se termine en musique sur toute sa longueur, sans long silence à la fin. » Zone probable : « Ajouter une fin » (contenu de la partie Fin et fondu de sortie).
2. **« Montée avant · 8 mes. » dit « Fait » mais n'ajoute ni partie ni mesures.** Geste #120 (écran 121) : menu de la partie, « Montée avant · 8 mes. ». Seule une courbe « Live : Montée » apparaît sur l'intro ; la testeuse a dû construire sa montée à la main (environ 15 gestes). Acceptation : « Montée avant ajoute bien 8 mesures de montée juste avant la partie, et je les vois dans la liste. » Zone probable : menu de partie de l'arrangement, action « Montée avant ».
3. **« Partir de zéro » promet une Acid 303 qui n'est pas là.** Geste #4 (écran 5) : « Je pars de zéro… une batterie, une Acid 303 et un synthé attendent les tiennes. » Le projet créé n'a pas de piste Acid 303 (revu écran 258). Il faut l'ajouter par « + Piste ». Acceptation : « Quand je pars de zéro, je trouve une batterie, une Acid 303 et un synthé prêts. » Zone probable : création de projet « Partir de zéro » (gabarit de pistes).

### Gênes
4. **Le direct monte doucement pendant 18 s, l'export démarre fort.** Rejouer : lecture du morceau depuis le début avec la cible Club. La sortie passe de −20 à −11 dBFS en environ 18 s (« drive » de 0 à +13 dB), alors que l'export a l'intro à plein niveau dès la première seconde. Le téléphone et le fichier n'ont pas le même début. Acceptation : « Le début du morceau sonne au même volume sur le téléphone et dans le fichier exporté. » Zone probable : cible de volume en direct (Club).
5. **Changer « Monter » d'une partie referme le menu à chaque fois.** Geste #151 : pour monter une partie de 3 places, il faut environ 9 gestes. Acceptation : « Je peux monter une partie de plusieurs places sans rouvrir le menu. » Zone : liste des parties de l'arrangement.
6. **Deux pads portent le même nom « Kick 2 », la grille dit encore « Kick ».** Geste #24. Acceptation : « Le pad porte le nom du son choisi, sans doublon, et la grille affiche le même nom. » Zone : choix de son d'un pad (batterie).
7. **Glisser le doigt sur « Tous les pads » n'allume aucune case.** Geste #34. Acceptation : « En glissant sur une rangée, j'allume toutes les cases parcourues. » Zone : grille de pas de la batterie.
8. **Changer l'Énergie crée en silence une partie « D · Drop 1 + ».** Geste #121. Acceptation : « Changer l'énergie me dit qu'une variante est créée et où elle se trouve. » Zone : menu de partie, action Énergie.
9. **Le message « Fait » pousse la feuille vers le bas et le toucher suivant tombe à côté.** Gestes #119, #142 (Renommer), #206 (liste d'effets). Acceptation : « Le message Fait ne déplace pas les boutons sous mon doigt. » Zone : message de confirmation des feuilles du bas (commun à plusieurs écrans).
10. **La flèche → des onglets ne fait rien.** Geste #187 : il faut glisser la rangée. Acceptation : « La flèche des onglets montre les onglets suivants. » Zone : rangée d'onglets de l'éditeur.
11. **La courbe de coupure enregistrée n'apparaît pas dans Courbes.** Geste #231 : le mixeur dit « 3 réglages bougent tout seuls », mais Courbes ne montre que « Live : Montée ». Acceptation : « Toute courbe enregistrée au bouton apparaît dans Courbes, où je peux la retoucher. » Zone : page Courbes (liste des automatisations).
12. **Longueurs de parties écrites de deux façons, −/+ grisés sans raison.** Geste #133 : « × 16 » à côté de « 32 mes. ». Acceptation : « Chaque partie affiche sa longueur de la même façon, et les boutons −/+ marchent ou disent pourquoi ils sont grisés. » Zone : liste des parties de l'arrangement.

### Notes (non comptées)
- **Le banc ne peut pas juger le kick.** Il rejoue les sons de la bibliothèque par une sinusoïde de 220 Hz (`BenchResample.kt:58`). Avec le son de remplacement, le grave paraissait absent (−26 dB). Avec le vrai kick, il est à −2,8 dB. Tout jugement du kick sur un morceau du banc demande ce test sans banc.
- **Morceau plat (LRA 0,9 LU).** Intro, drops et pont sont des copies d'une même partie (« + Nouvelle partie (copie de X) »), jamais allégées. C'est le choix d'arrangement de la testeuse, pas un défaut de l'appli. Une aide « alléger cette partie » servirait un confirmé.

## Ce qui sonne et marche bien
- 0 alerte en direct sur 182 s, aucune saturation, crête vraie −1,2 dBTP, 0 allocation dans le callback.
- Le kick du kit acid techno est présent et bien placé dans les drops (part du grave −2,8 dB, comme la référence).
- La ligne Acid 303 (accent, glissé, octave) tourne proprement d'un bout à l'autre ; le bouton Satur. sonne.
- Selon la testeuse : pavé du tempo, recherche de kit et de sons, éditeur de pas de l'Acid 303, enregistrement d'un bouton, nommer les parties, « Ajouter une fin » (le geste, pas le son), « Joue dans », catalogue d'effets (« Pompe »), résumé de l'export, sauvegarde automatique (projet rouvert identique).

## Revue des défauts connus du tour 13
- Piste Acid vide au départ (tour 13) : devenu « pas de piste Acid 303 du tout » au départ de zéro (grave 3).
- Énergie qui crée une variante sans prévenir : toujours là (gêne 8).
- « Joue dans » : marche (Drop 1 joue la variante de batterie).
- Doublement par « + » : non revu (la testeuse a copié ses parties par « + Nouvelle partie »).

## Liste triée par zone
- Arrangement, menu de partie : grave 2 (Montée avant), gêne 8 (Énergie).
- Arrangement, liste des parties : gêne 5 (Monter), gêne 12 (longueurs, −/+).
- Arrangement, « Ajouter une fin » : grave 1 (silence final).
- Création de projet « Partir de zéro » : grave 3 (Acid 303 promise).
- Batterie, pads et grille : gêne 6 (noms « Kick 2 »), gêne 7 (glisser).
- Automatisation, page Courbes : gêne 11.
- Feuilles du bas, message « Fait » (commun) : gêne 9.
- Éditeur, rangée d'onglets : gêne 10.
- Moteur, cible de volume en direct (Club) : gêne 4.
- Banc (pas l'appli) : kick de remplacement à 220 Hz, note.
