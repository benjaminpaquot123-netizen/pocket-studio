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
| Ca | ko | 3 | pro | tuto-pro | 1/3 (chap. 1 oui ; chap. 3 et bravo non : siège fermé par le banc, faute du siège) |
| Cb | en | 4 | pro | pistes-separees | 3/3 (fichiers, format, durée) |

Totaux : 8 sièges joués, buts 22/24 (7 sièges sur 8 ont tout atteint), défauts 0 grave / 15 moyens (contourne) / 35 finitions, langues fr, ja, ar, de, hi, pt-BR, ko, en.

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

## Ca : ko, niveau 3, pro, tuto-pro

Buts : chap. 1 oui (écran 25) ; chap. 3 non, bravo non. Le banc a fermé le siège à l'écran 56, au milieu du 3e chapitre (« 스네어 »), après 5 écrans identiques. Le siège a enchaîné des touches à l'aveugle sur l'ancienne place du ✕ d'une bulle : c'est sa faute, pas un gel de l'appli. Pas de relance (ce n'est pas un gel de l'appli) ; le chef décide s'il faut rejouer le tuto Pro.
Promesses : P056 tenue (écran 26, compresseur du bus non vérifié) ; P059 tenue (écran 11) ; P062 tenue (écran 14).
Hésitations (le tuto compte toute hésitation comme défaut) : « 배울래요 » caché sous « ↓ 4개 더 » (écrans 2-3) ; quoi faire après les 2 cases du kick (écran 31) ; ghost notes à 35 % (écran 47).

Défauts :
- contourne-15 : les ghost notes (« o, 35% ») se posent à 100 %, il faut les adoucir une par une ; la consigne de départ est coupée (« 계속 읽기 »). Acceptation : « les cases des notes douces se posent déjà douces, ou la consigne me le dit avant que je tape ».
- contourne-1 (P059) : après les 2 cases du kick, plus de compteur ni de message ; il faut deviner « 2마디로 바꾸기 ». Acceptation : « après la dernière case, le tuto me dit la suite de l'étape ».
- finition : un mauvais choix (F 메이저 au lieu de F 마이너) ne donne aucun message. Acceptation : « si je me trompe de gamme, le tuto me dit laquelle il faut ».
- finition : la feuille « 곡의 키 » rouverte ne marque ni F ni 메이저 ; l'en-tête reste « F · 메이저 » après 마이너. Acceptation : « la feuille montre ce qui est choisi et l'en-tête suit mon choix ».
- finition (P059) : après un retour puis « 다음 단계 », le tuto dit que le morceau « avait déjà » ce qu'il fallait, alors que c'est moi qui l'ai fait. Acceptation : « une étape que j'ai faite est marquée comme faite par moi ».

Textes faux (ko) : « two-step » au lieu de « 투스텝 » (écran 28).
Incidents banc : siège fermé à l'écran 56 (5 écrans identiques) ; le siège a lu 2 de ses captures et utilisé grep, cat, ls et tail sur ses sorties et un fichier temporaire (effacé).

## Cb : en, niveau 4, pro, pistes-separees

Buts : fichiers oui, format oui, durée oui (8 WAV de même taille, donc même longueur depuis le début).
Promesses : P100 tenue (variante « sans les envois » non exportée ; la réverbe par piste ne se vérifie pas au banc) ; P101 tenue (écrans 11, 23) ; P099 tenue pour un fichier seul (écrans 15, 78-79).
Hésitations : « More files » ne dit pas qu'il mène au piste par piste (écran 5) ; l'option est cachée sous « Advanced » (écran 10) ; rien sur l'accueil ne montre l'export en cours (écran 31).

Défauts :
- finition : pendant l'export, un retour revient à l'accueil avec « ■ Stopped · Your song is saved. » alors que l'export continue. Acceptation : « si je quitte pendant l'export, on me dit qu'il continue en arrière-plan ».
- finition : piste « Doublure » en français, reprise dans le nom du fichier. Acceptation : « les noms de pistes et de fichiers sont en anglais ».
- finition : l'aide cite « drums, acid, synth, remix », qui ne sont pas les pistes du morceau. Acceptation : « l'exemple cite mes pistes ou reste générique ».
- finition : le résumé « Advanced » affiche FLAC alors que WAV est choisi. Acceptation : « le résumé dit le format choisi ».
- finition : la liste « Newest first » met le plus ancien en haut, et toutes les heures disent 4:20 PM. Acceptation : « le plus récent est en haut, chacun avec sa vraie heure ».
- finition (P101) : en décochant « Track by track », les bits passent sans rien dire de 32-bit float à 24 bits. Acceptation : « si les bits changent, un mot me le dit ».
- finition (P099) : en piste par piste, l'aide promet fondus et silences, qui n'y sont pas. Acceptation : « l'aide dit ce qui est proposé en piste par piste ».

Textes faux (en) : Doublure ; « drums, acid, synth, remix ».
Incident banc : l'export des 8 pistes avance au temps réel du banc (environ 40 « attends », environ 2400 s) (`banc?: temps`).

## Incidents du banc (tous lots)

- Selftest du lot C : premier passage rouge sur `BenchTutoAmeneeKitOfferTest#theChapterIsReached[fr pro]` (« amenée tuto:techno:3 : le tuto n'est jamais venu »). Ce test était vert pour les lots A et B sur le même code, et il est vert à la relance (327 verts, 0 rouge, 110 sautés). C'est donc un test instable, absent de `INSTABLES.md` : à inscrire par le chef.
- Exports lents : environ 215 s bloqué à 100 % (Aa) et environ 40 s (Ab).
- Vue texte : lignes doublées et notes pointées absentes (Ab).
- Écran vide jusqu'à `attends 5` (Bb).
- Un siège a lancé des commandes shell sur ses sorties (Bc) : la consigne « human-act seulement » n'a pas été tenue entièrement.
- Siège Ca fermé à l'écran 56 sur « 5 écrans identiques » : gestes à l'aveugle du siège, pas un gel de l'appli. Il manque chap. 3 et bravo du tuto Pro.
- Siège Ca : la consigne « human-act seulement » n'a pas été tenue (lecture de captures, grep, cat, ls, tail).
- Export piste par piste au temps réel (environ 2400 s, Cb).
- Les trois lots : sortie-de-siege « 0 fichier(s) hors des sièges », mesures.json produit pour chaque siège, rc=0.
