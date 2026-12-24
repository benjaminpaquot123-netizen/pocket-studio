code testé : 327f9214022dbeb75cad713b5991022e405446da
joué par : sous-agent neuf

siege: c | profil: t182-Fc | lang: es | device: phone | font: 100 | mode: pro
mission: padlive | buts: son, stop, prise
promesse: id=P069 | texte: « Golpe: el sonido suena una vez en cada toque. Bucle: un toque lo lanza a ritmo, otro lo para. Mantener: suena mientras tu dedo siga en el pad. » | ecran: 8 | tenue: pas vue | pourquoi: vérifiée aux deux tiers : Golpe tenue (« Caja 2 » joue une fois, écran 35), Bucle tenue (lancé écran 21, arrêté écran 49) ; Mantener : rien ne joue après le relâché (écrans 25 et 53), mais le banc ne montre pas le son pendant l'appui
promesse: id=P070 | texte: « Los pads de un mismo grupo se cortan entre sí » / « Ataque: el sonido entra suave en vez de golpear de golpe. Final: cuando el pad se para, el sonido se apaga poco a poco » | ecran: 13 | tenue: pas vue | pourquoi: moitié groupe tenue (A8 lancé, A1 s'éteint, écran 21) ; moitié attaque et fin : les réglages bougent (0,49 s écran 15 ; 0,13 s écran 63) mais leur effet s'écoute, le banc ne peut pas le montrer
perdu:
  - geste: 2 | ecran: 3, Pad Live | je voulais: un set drum & bass prêt à jouer | j'ai touché: texte « Drum & bass » | attendu: le tempo du style (vers 174) avec les pads | obtenu: les pads changent, le tempo reste à 124 BPM et rien ne me le dit | gestes pour m'en sortir: 2 | genre: trop de pas
  - geste: 30 | ecran: 31, Pad Live | je voulais: juste remplacer le son du pad A12 | j'ai touché: bouton « Usar » | attendu: même pad, autre son | obtenu: le pad « golpe » est devenu « bucle », volume passé de 80 à 100 %, sans un mot | gestes pour m'en sortir: 3 | genre: bouton ambigu
ecrans-vus:
  - Pad Live : 1
  - Liste des packs : 2
  - Tempo : 5
  - Réglages du pad (haut) : 7
  - Aide « Golpe, bucle, mantener » : 8
  - Réglages du pad (bas) : 12
  - Aide « Ataque y final » : 13
  - Cambiar el sonido, Stabs y hoovers : 28
  - Cambiar el sonido, Cajas : 29
  - Actuación guardada + message « Pads live » : 55
  - Accueil : 59
maladresses:
  - geste: 43 | j'ai vidé le pad A11 puis changé d'avis | oui : « Pad A11 vaciado » avec un bouton pour annuler ; le pad est revenu (écran 45)
  - geste: 58 | je suis sorti de Pad Live par ← sans rien enregistrer | oui : en revenant, pads, réglages et tempo étaient tous là (écran 60)
fonctions:
  - fonction: LIV-079 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #22 | pourquoi: trois choix clairs en haut des réglages ; Golpe et Bucle vérifiés, son de Mantener pendant l'appui non visible au banc ; étiquette « mant… » coupée sur le pad
  - fonction: LIV-080 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #20 | pourquoi: A8 coupe bien A1, mais sur la grille le numéro du groupe est coupé (« bucl… »)
  - fonction: LIV-081 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #9 | pourquoi: de 1 temps à 8 mesures, un toucher ; passé de 4 à 2 mesures
  - fonction: LIV-082 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #10 | pourquoi: curseur visible tout de suite dans les réglages, 100 à 75 %
  - fonction: LIV-083 | trouvee: seul | gestes: 3 | marche: en partie | facile: 4 | faite: 1 | preuve: #30 | pourquoi: le son change et s'écoute avant, mais le mode, le groupe et le volume du pad sont perdus sans avertir (refait #40)
  - fonction: LIV-084 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 5 | preuve: #43 | pourquoi: « Vaciar » est tout en bas des réglages ; le message nomme le pad et permet d'annuler
creation: finie | ce que j'ai fait: set drum & bass à 174 BPM : Batería (2 mesures) et Canción en boucle dans le groupe 1, Bajo en boucle, Voz et Stabs 10 en « mantener », Caja 2 en « golpe », prise de 0:12 enregistrée puis réécoutée
note-navigation: 4 | meilleur ecran: réglages du pad | pire ecran: Pad Live juste après « Cambiar el sonido » | phrase: Tout est dans le petit bouton du pad, mais si je change le son il me défait ma tactique sans prévenir.
abandon: jamais
incidents-banc:
  - geste: 3 | attente: 0 | vu: faute de conduite du testeur, pas du banc : gestes #3 et #4 envoyés dans un même message, donc #4 (toucher le tempo) décidé sans avoir lu l'écran 4 ; ensuite un geste par message
  - geste: 62 | attente: 0 | vu: verdict du banc « partielle : premier son en 3 gestes (visé : 1) » ; j'ai choisi le pack avant de jouer, et le premier pad touché a sonné du premier coup (écran 4) ; stop vu écran 57, prise vue écran 55
  - geste: 24 | attente: 0 | vu: le banc ne dit rien du son d'un pad « mantener » pendant l'appui long (pareil #52)
  - geste: 62 | attente: 0 | vu: numérotation : le banc n'affiche que « écran N » ; mes numéros de geste sont écran moins 1 (62 gestes, 63 écrans)
  - geste: 62 | attente: 0 | vu: outils hors human-act.py : lecture des consignes, de rapport.md, de mesures.json et de 2 images du siège, relecture de mes propres écrans dans l'historique de ma discussion (après « fin », pour vérifier les citations), écriture de rapport.md
defauts:
  - geste: 30 | ecran.vu: 31 | cible: texte « bucle » @ 479,514 | geste.type: touche
    attendu: « Cambiar el sonido » remplace le son et garde les réglages du pad | obtenu: A12 « golpe » à 80 % devient « bucle » de 2 tiempos à 100 % (écran 32) ; A11 « mantener » en groupe 2 devient « bucle » sans groupe (écrans 41 et 42) ; aucun message, pas d'annulation proposée
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 41 | banc?: non | promesse: -
  - geste: 56 | ecran.vu: 57 | cible: texte « bucle · 1 » @ 479,357 | geste.type: touche
    attendu: lire le mode et le numéro de groupe sur chaque pad | obtenu: sur l'image, l'étiquette est réduite et coupée : « bucl… » (le groupe 1 disparaît) sur A8, « mant… » sur A6, A11 et A16
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 54 | ecran.vu: 55 | cible: texte « Los pads live de tu toma están en la pista de audio “Pads live”. » | geste.type: touche
    attendu: un message qui laisse jouer après la prise | obtenu: il couvre les onglets A-D, le choix du pack et le haut de la première rangée de pads (réglages compris) ; encore là deux gestes plus tard, parti avec « Entendido »
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 44 | vu: ↶ Cancelar (pour revenir en arrière après « Pad A11 vaciado », aussi écran 3) | attendu: Deshacer
  - ecran: 29 | vu: el pad 12 del Live | attendu: el pad A12 (nom écrit partout ailleurs)
  - ecran: 41 | vu: Stabs 10 | attendu: Stab 10 (nom choisi dans la liste, écran 40)
