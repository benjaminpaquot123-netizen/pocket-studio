code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: c | profil: tx-Tc | lang: es | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=tx-Tc-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 205 | tenue: oui | pourquoi: « Tutorial terminado: ¡bravo! » atteint en 205 gestes, aucun chapitre bloqué
promesse: id=tx-Tc-2 | texte: À 200 %, le texte du tuto est lisible en entier et l'élément montré est à l'écran | ecran: 43 | tenue: non | pourquoi: consignes coupées (« … » partout), aide « Mantén pulsado » cachée sous la carte (43), « Mira el mapa » sans carte visible (144), note hors écran (82, 117)
promesse: id=tx-Tc-3 | texte: Tous les textes vus sont en espagnol, aucun en français ni coupé | ecran: 47 | tenue: non | pourquoi: aucun français vu, mais beaucoup d'anglais (kick, clap, stab, riff, loop, reverb, faders, Hi-hat, FX) et de textes coupés
promesse: id=tx-Tc-4 | texte: Chaque étape se valide quand je fais le geste demandé | ecran: 112 | tenue: oui | pourquoi: chaque geste demandé a validé son étape (Conseguido / ¡Bravo!)
oeil-neuf: q1 | ecran: 205 | image: 205 | on comprend que c'est fini (trophée vert), mais le texte « Tutorial terminado:… » est coupé
oeil-neuf: q6 | ecran: 205 | image: 205 | texte coupé dans la carte du bas et dans le champ « Nombre de la canción (y del proyecto) »
oeil-neuf: q9 | ecran: 205 | image: 205 | carte verte du bravo cohérente avec les autres ; boutons alignés
hesitations:
  - ecran: 43 | cherchais: cómo poner el golpe en « Suave » | regarde: la casilla ; mon toque a effacé le coup
abandon: jamais
incidents-banc:
  - geste: 204 | attente: 0 | vu: boutons « Ver mis archivos » et « OK » visibles sur l'image mais absents du texte du banc ; outils hors human-act.py : ls/cat/grep/sed sur mon siège et les consignes, Read des images screen-*-grille.png
defauts:
  - geste: #43 | ecran.vu: 43 | cible: « Mantén pulsado… » (aide sous la grille) | geste.type: touche
    attendu: voir qu'il faut un appui long pour « Suave » | obtenu: l'aide est cachée sous la carte du tuto, mon toque efface le coup
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 43 | banc?: non | promesse: tx-Tc-2
  - geste: #16 | ecran.vu: 16 | cible: « Fa » (feuille Tonalidad) | geste.type: touche
    attendu: choisir Fa | obtenu: la feuille se décale après « Frigio », « Do » est choisi, mon toque rate
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 17 | banc?: non | promesse: tx-Tc-4
  - geste: #82 | ecran.vu: 89 | cible: « Toca aquí ↑ Queda 1 nota punteada… » | geste.type: touche
    attendu: voir la dernière note | obtenu: note hors écran, indice « más arriba ↑ » coupé ; idem 117 (riff) et compteur « Quedan 2 » puis « Quedan 3 » (108-109, 114)
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 118 | banc?: non | promesse: tx-Tc-2
  - geste: #144 | ecran.vu: 144 | cible: « Mira el mapa: cada casilla es una parte… » | geste.type: regarde
    attendu: voir le mapa et la courbe | obtenu: la carte du tuto couvre tout l'écran ; repliée, toujours pas de mapa visible
    symptome: cache | gravite: finition | revu: oui: ecran 145 | banc?: non | promesse: tx-Tc-2
  - geste: #4 | ecran.vu: 4 | cible: consignes du tuto (« Te toca: … ») | geste.type: regarde
    attendu: lire la consigne en entier à 200 % | obtenu: presque chaque consigne finit en « … » / [coupé], il faut « Seguir leyendo » ; carte repliée « ConseguidoPaso » collé, « siguiente » coupé (13), titre sans « Capítulo n/15 » aux chap. 8 et 12
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: tx-Tc-2
  - geste: #47 | ecran.vu: 47 | cible: « Ocultar las etiquetas » (étiquettes d'aide) | geste.type: touche
    attendu: étiquettes lisibles | obtenu: « Reproduci r esta pa… », « Volúmene s », « Desliza para col… » coupés en plein mot
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 47 | banc?: non | promesse: tx-Tc-3
  - geste: #165 | ecran.vu: 164 | cible: « + C · Intro 2 » … « + H · Fin » | geste.type: touche
    attendu: ajouter les 7 partes à la suite | obtenu: après chaque ajout la liste remonte et les boutons repassent sous la carte : un glissé à chaque fois, « + H · Fin » coupé sous la carte ne répond pas (176)
    symptome: cache | gravite: contourne-en-7-gestes | revu: oui: ecran 177 | banc?: non | promesse: tx-Tc-2
  - geste: #37 | ecran.vu: 37 | cible: « El clap » / « Palmada » | geste.type: regarde
    attendu: un seul mot espagnol | obtenu: titres en anglais (kick, clap, hi-hats, stab, riff, loop, reverb, faders) alors que les pads disent « Palmada », « Bombo »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 92 | banc?: non | promesse: tx-Tc-3
mots-faux:
  - ecran: 37-196 | vu: clap, stab, riff, loop, faders | attendu: palmada, acorde corto, melodía repetida, bucle, deslizadores
chapitres:
  - 1 | La velocidad y el color del tema | hésité | gestes: 3-18 | toque sur Fa raté après saut de la feuille
  - 2 | El kick y el retumbo | compris | gestes: 19-35 | ok
  - 3 | El clap | hésité | gestes: 36-48 | « Suave » : appui long non montré, coup effacé
  - 4 | Los hi-hats | compris | gestes: 48-65 | ok
  - 5 | El bajo | hésité | gestes: 65-92 | dernière note hors écran, « Toca aquí ↑ » peu clair
  - 6 | El stab (un acorde corto) | compris | gestes: 92-103 | ok
  - 7 | El riff | hésité | gestes: 104-120 | compteur de notes faux puis note hors écran
  - 8 | Tu primera parte: el Groove, tu bucle de base | compris | gestes: 121-127 | ok
  - 9 | Entender las partes | hésité | gestes: 128-147 | « Mira el mapa » sans mapa visible
  - 10 | Construye tus partes | compris | gestes: 148-161 | ok
  - 11 | Ordena tus partes | hésité | gestes: 162-180 | un glissé par ajout, H · Fin caché
  - 12 | Las transiciones: el paso de una parte a otra | compris | gestes: 181-189 | ok
  - 13 | Los efectos | compris | gestes: 190-195 | ok
  - 14 | La mezcla: los volúmenes | compris | gestes: 196-199 | ok
  - 15 | Comparte tu tema | compris | gestes: 200-205 | ok
bravo: oui | geste: 205 | ecran: 205
