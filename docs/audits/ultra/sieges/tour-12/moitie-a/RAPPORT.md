# Tour 12, moitié 1 (lots A à C) : rapport de lot

Code testé : BenStudio v25, commit `3c6abd3a5` (voir `lot*/code-teste.tsv`).
Rôle : banc + coordinateur de sièges. Pas de tri ni de correction ici.
Gravités (vocabulaire des sièges) : `bloquant` / `grave` (mission impossible), `contourne-N` (contourné en N gestes de plus), `finition`.
`banc?` = le siège soupçonne le banc (temps, son, clavier), à vérifier au tri.

## Synthèse

| Siège | Langue | Niveau | Mode | Mission | Buts |
|---|---|---|---|---|---|
| Aa | fr | 0 | simple | premier-morceau | 3/3 (son, partie, partage) |
| Ab | ja | 1 | simple | tuto-facile | 3/3 (chap. 1, chap. 3, bravo) |
| Ac | ar (130 %) | 0 | simple | simple | 3/3 (son, partie, jamais-pro) |
| Ba | de | 2 | pro | mon-morceau | 3/3 (son, mélodie, structure) |
| Bb | hi | 1 | simple | voix | 3/3 (prise, écoute `banc?: son`, garde) |
| Bc | pt-BR (tablette 8) | 3 | pro | synthe | 3/3 (son, règle, garde) |
@@C@@

## Aa : fr, niveau 0, simple, premier-morceau

Buts : son oui, partie oui, partage oui.
Promesses : P046 tenue ; P039 non tenue (les vérifications sont cachées sous « ↓ La suite », « Tout est fait… » n'apparaît jamais) ; P027 non tenue (pas de ⤴ en haut à droite).

Défauts :
- contourne-2 (`banc?: temps`) : un retour arrière pendant le partage le laisse bloqué à 33 %, sans moyen de le rouvrir ; il disparaît sans rien dire sur « Arrêter ». Acceptation : « après un retour arrière, je retrouve mon partage en cours ou un message clair qu'il a été arrêté ».
- contourne-2 (`banc?: temps`) : « Annuler » n'annule pas le partage (reste à 100 %). Acceptation : « quand je touche Annuler, le partage s'arrête et je reviens à l'écran d'avant ».
- finition : pas de ⤴ en haut à droite (P027). Acceptation : « je vois ⤴ en haut à droite pour partager ».
- finition : les vérifications sont cachées après le bouton Partager (P039). Acceptation : « je vois les vérifications avant le bouton Partager, et “Tout est fait” quand c'est bon ».
- finition (`banc?: son`) : messages de volume contradictoires (−8,5 puis −9,6). Acceptation : « le volume annoncé est le même partout ».

Incident banc : l'export est resté à 100 % environ 215 s.

## Ab : ja, niveau 1, simple, tuto-facile

Buts : chap. 1 oui (écran 20), chap. 3 oui (écran 44), bravo oui (écran 171).
Promesses : P059, P061 et P063 tenues (réserve sur P059, voir plus bas).

Défauts :
- contourne-2 : la consigne reste sur « コード » et le curseur メロディ est caché. Acceptation : « la consigne suit l'étape où je suis et ce qu'elle nomme est visible ».
- contourne-2 : toucher l'indice ne fait pas défiler le piano roll. Acceptation : « quand je touche l'indice, le piano roll montre la note visée ».
- contourne-1 : la carte repliée n'affiche que « exemple sauté ». Acceptation : « la carte repliée dit ce que j'ai fait dans ce chapitre ».
- finition (P059) : l'ancien message « écoute l'exemple » reste, et il n'y a pas de bouton 次の章. Acceptation : « à la fin d'un chapitre, je vois un bouton pour passer au suivant ».
- finition : le bouton s'appelle « コピー » au lieu de « 次の小節にコピー ». Acceptation : « le bouton porte le nom que la consigne donne ».
- finition : 例を聴く renomme un pad et allume 元に戻す. Acceptation : « écouter l'exemple ne change rien à mon morceau ».
- finition : « かん/たん » est coupé sur deux lignes. Acceptation : « aucun mot coupé en deux ».
- finition : la note du haut du piano roll est coupée. Acceptation : « je vois la note du haut en entier ».
- finition : aucun indice après un mauvais bouton. Acceptation : « après un mauvais bouton, le tuto me dit quoi faire ».
- finition : le champ tempo s'arrête à 3 chiffres sans rien dire. Acceptation : « si le tempo est trop grand, un message me le dit ».

Textes faux (ja) : パートイントロ 2 (sans guillemets) ; スタブ défini deux fois ; « 上のバッジ » invisible ; deux noms pour le morceau.
Incidents banc : export environ 40 s ; lignes doublées dans la vue texte, notes pointées absentes du texte.

## Ac : ar, niveau 0, police 130 %, simple, mission simple

Buts : son oui, partie oui, jamais-pro oui.
Promesses : P025 non tenue (5 onglets, dont المكس) ; P019 tenue ; P015 non tenue (« 5 تبويبات » et mots pro restants).

Défauts :
- contourne-3 : « اضغط على جزء » mais rien à toucher. Acceptation : « quand on me dit de toucher une partie, je la vois ».
- contourne-2 : « ↓ المزيد » fait défiler le guide, pas la page. Acceptation : « “↓ المزيد” me montre la suite de la page ».
- contourne-1 : boutons des pads coupés en deux par la barre du guide (police 130 %). Acceptation : « les boutons des pads sont entiers au-dessus de la barre du guide ».
- finition (P025) : 5 onglets en Mode simple. Acceptation : « en Mode simple, je vois 4 onglets, sans mixage ».
- finition (P015) : « 5 تبويبات » et jargon pro. Acceptation : « les textes du Mode simple n'ont ni nombre faux ni mot de pro ».
- finition : « Doublure » et « Texture » restent en français. Acceptation : « tous les noms sont en arabe ».
- finition : « Nappe 1 · Séle… » en français et coupé. Acceptation : « le nom de la piste est en arabe et entier ».
- finition : ordre L 30 / R 45 mélangé en écriture de droite à gauche. Acceptation : « les réglages gauche/droite se lisent dans le bon ordre ».
- finition : nouvelle partie nommée seulement « N ». Acceptation : « une nouvelle partie porte un nom lisible ».

Textes faux (ar) : Doublure, Texture, Nappe 1 · Sélection Drill, Impact, حشوة, باد/المكس.

## Ba : de, niveau 2, pro, mon-morceau

Buts : son oui, mélodie oui, structure oui.
Promesses : P030, P034 et P037 tenues.

Défauts :
- contourne-2 (`banc?: temps`) : le bandeau « Neuer Sound / Abbrechen » couvre la barre du haut. Acceptation : « le bandeau ne cache jamais la barre du haut ».
- contourne-1 : la grille des notes est cachée sous la barre du Guide. Acceptation : « je vois toute la grille au-dessus de la barre du Guide ».
- finition : « Leeren » efface 8 notes sans confirmation. Acceptation : « vider une piste me demande confirmation ou se défait d'un geste ».
- finition (`banc?: temps`) : l'ancien bandeau « Erledigt » revient après « Weiter ». Acceptation : « après Weiter, l'ancien bandeau ne revient pas ».

Textes faux (de) : « 1 Sounds » ; « Sélection House, Voix découpées » ; « Voix 1 » ; Doublure ; « Abbrechen » à la place de « Rückgängig ».

## Bb : hi, niveau 1, simple, voix

Buts : prise oui, écoute oui (`banc?: son`), garde oui.
Promesses : P007, P052 et P111 tenues (réserve sur P007, voir plus bas).

Défauts :
- contourne-2 (P007) : un retour arrière pendant l'enregistrement le laisse tourner en cachette, sans avertissement. Acceptation : « si je quitte pendant l'enregistrement, l'appli me prévient ou l'arrête ».
- contourne-1 : Annuler efface la prise avec un message flou (« पूर्ववत: ऑडियो ट्रैक »). Acceptation : « le message dit clairement que ma prise a été effacée et comment la retrouver ».
- finition : texte d'aide sur une grille dans l'écran voix, où il n'y a pas de grille. Acceptation : « l'aide parle de ce que je vois ».
- finition : « Sélection Trap / Voix : ad-libs rap » en français. Acceptation : « tout est en hindi ».
- finition : « Latency » en anglais. Acceptation : « tout est en hindi ».
- finition : piste « Acid 303 » inconnue dans le mixage. Acceptation : « je ne vois que les pistes que j'ai, ou je comprends d'où elles viennent ».

Incident banc : l'écran 8 est resté vide jusqu'à `attends 5`.

## Bc : pt-BR, niveau 3, tablette 8 pouces, pro, synthe

Buts : son oui, règle oui, garde oui.
Promesses : P090 tenue ; P086 tenue (le siège note pourtant l'absence de ☆, voir plus bas) ; P020 tenue.

Défauts :
- contourne-2 : le panneau « AJUSTES DO SOM » se replie tout seul et le titre ne le rouvre pas. Acceptation : « le panneau reste ouvert tant que je règle, et toucher le titre le rouvre ».
- finition : la liste montre Baixos au lieu de Leads ou Favoritos. Acceptation : « la liste s'ouvre sur la famille du son que je règle ».
- finition (`banc?: clavier`) : le champ du nom perd le curseur après ✕. Acceptation : « après ✕, je peux taper le nom tout de suite ».
- finition (P086) : pas de ☆ sur les sons. Acceptation : « je peux mettre un son en favori d'une étoile ».

Textes faux (pt-BR) : « Som de: Synth ».
Incident banc : Bc a passé grep, head, cat et rm sur les sorties de human-act dans son dossier de siège (« Broken pipe »).
@@CDETAIL@@

## Incidents du banc (tous lots)

- Selftest du lot C : premier passage rouge sur `BenchTutoAmeneeKitOfferTest#theChapterIsReached[fr pro]` (« amenée tuto:techno:3 : le tuto n'est jamais venu »). Ce test était vert pour les lots A et B sur le même code, et il est vert à la relance (327 verts, 0 rouge, 110 sautés). C'est donc un test instable, absent de `INSTABLES.md` : à inscrire par le chef.
- Exports lents : environ 215 s bloqué à 100 % (Aa) et environ 40 s (Ab).
- Vue texte : lignes doublées et notes pointées absentes (Ab).
- Écran vide jusqu'à `attends 5` (Bb).
- Un siège a lancé des commandes shell sur ses sorties (Bc) : la consigne « human-act seulement » n'a pas été tenue entièrement.
@@CINC@@
