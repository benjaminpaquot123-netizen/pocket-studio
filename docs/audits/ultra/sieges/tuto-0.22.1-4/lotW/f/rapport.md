code testé : 4e580df9f7f2831fc65c677c5e1ab15de81f3e95
joué par : sous-agent neuf
siege: f | profil: t02214-Wf | lang: en | device: phone360 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=t02214-Wf-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 199 | tenue: non | pourquoi: arrêt au chapitre 12/17, les boutons « Add » ont sauté après la 1re touche et le siège s'est arrêté
promesse: id=t02214-Wf-2 | texte: Chaque étape dit clairement quoi toucher, sans mot de musicien non expliqué | ecran: 127 | tenue: non | pourquoi: « Am9 = C E G B… voice leading », « A Dorian », « offbeat », « sidechain » jamais expliqués
promesse: id=t02214-Wf-3 | texte: « Je le fais » fait l'étape demandée sans défaire ce que j'ai déjà posé | ecran: 181 | tenue: pas vue | pourquoi: aucun bouton « Je le fais » vu ; « Take me there »/« Create… » n'ont rien défait
promesse: id=t02214-Wf-4 | texte: Après l'export, « Partager » ouvre le choix de l'appli et l'étape se coche | ecran: - | tenue: pas vue | pourquoi: chapitre du partage pas atteint
oeil-neuf: q1 | ecran: 199 | image: 199 | des boutons « + Intro, + Drop… » pour ranger les morceaux de la chanson, la carte du tuto en bas
oeil-neuf: q6 | ecran: 199 | image: 199 | rien ne dit que « + A · Groove… » a ajouté quelque chose : juste une ligne « B · Intro × 1 » en haut, et les boutons ont glissé
oeil-neuf: q9 | ecran: 199 | image: 199 | le mot « Add: » est loin de la consigne, la carte cache la fin de la liste (« + G · End » coupé)
hesitations:
  - ecran: 5 | cherchais: le choix du niveau le plus simple | regarde: rien proposé après Pro + House, je suis parti direct
  - ecran: 20 | cherchais: les lignes 3 et 4 de la grille | regarde: elles sont sous la carte du tuto
abandon: ecran 199 | parce que le banc a arrêté le siège (5 écrans identiques) : mes touches tombaient où les boutons « + … » étaient avant de descendre
incidents-banc:
  - geste: 0 | attente: 600 | vu: le premier écran a mis plus de 10 min (file du banc) ; attente par une boucle bash en arrière-plan ; outils hors human-act.py : grep/sed/head pour filtrer, boucles bash pour enchaîner les touches
  - geste: 199 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) », plus aucun geste possible
defauts:
  - geste: #194 | ecran.vu: 195 | cible: bouton « + C · Build-up » @ 149,333 | geste.type: touche
    attendu: les boutons « Add » restent en place pour taper la suite | obtenu: après « + B · Intro » tous descendent de 204 px, mes 4 touches suivantes tombent dans le vide
    symptome: perdu | gravite: mission-impossible | revu: oui: ecran 199 | banc?: non | promesse: t02214-Wf-1
  - geste: #13 | ecran.vu: 14 | cible: « Your turn: set the key to A Dorian: a minor with the major sixth (F♯), which gives a major IV. » | geste.type: touche
    attendu: une consigne simple ; le bouton nommé dans le texte | obtenu: jargon, et le texte dit « Take me there » alors que le bouton s'appelle « Song key »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: t02214-Wf-2
  - geste: #19 | ecran.vu: 20 | cible: bouton « 3 » [coupé, état « empty, dotted: tap it »] | geste.type: touche
    attendu: toute la grille visible | obtenu: lignes 3-4 coupées sous la carte du tuto
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 20 | banc?: non | promesse: t02214-Wf-2
  - geste: #27 | ecran.vu: 28 | cible: grille du clap | geste.type: touche
    attendu: le nom de la piste sur la ligne à taper | obtenu: grille serrée sans nom tant que je n'ai pas fait « Take me there », mesure 2 pas remplie comme pour le kick
    symptome: sans-nom | gravite: contourne-en-2-gestes | revu: oui: ecran 30 | banc?: non | promesse: t02214-Wf-2
  - geste: #88 | ecran.vu: 89 | cible: « set the swing to 33%: the even sixteenths arrive a little late, between Chicago house (55-60% on an MPC) and New York house (70-80% on an MPC). » | geste.type: touche
    attendu: une valeur claire | obtenu: 33 % « entre » 55 et 80 %, jargon MPC ; petit glisser du curseur sans effet, il a fallu « + » ×6
    symptome: texte-faux | gravite: contourne-en-6-gestes | revu: non | banc?: non | promesse: t02214-Wf-2
  - geste: #110 | ecran.vu: 111 | cible: bouton « Copy » @ 437,312 | geste.type: touche
    attendu: un seul bouton copier | obtenu: « Copy » en haut et « Copy to the next bars » en bas ; copies #110 (« 2 more dotted notes ») et #113 (« All the dotted notes are placed »), puis accords #133 (« 9 to tap ») et #144 (fini)
    symptome: incompris | gravite: finition | revu: oui: ecran 134 | banc?: non | promesse: t02214-Wf-2
  - geste: #126 | ecran.vu: 127 | cible: « write the stabs, rootless (the bass has the root): Am9 = C E G B (bars 1-2), D9 = C E F♯ A (bars 3-4). Two notes stay, two move: the pianists' “voice leading”. » | geste.type: touche
    attendu: dire quoi toucher | obtenu: un cours de solfège ; seuls les pointillés m'ont guidé
    symptome: incompris | gravite: finition | revu: oui: ecran 128 | banc?: non | promesse: t02214-Wf-2
  - geste: #181 | ecran.vu: 182 | cible: « create the Intro from the Groove: all the drums, without the bass, the piano or the loop. » | geste.type: touche
    attendu: l'Intro sans la boucle | obtenu: « Part “Intro” made… without Bass, Sub, Chords, Melody. » : la boucle Remix n'est pas citée
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 14 | vu: Take me there | attendu: Song key
chapitres:
  - 1 | Tempo and key | hésité | gestes: 5-18 | jargon de tonalité
  - 2 | The kick: the bass drum | hésité | gestes: 19-26 | grille coupée sous la carte
  - 3 | The clap | hésité | gestes: 27-33 | ligne sans nom, mesure 2 à chercher
  - 4 | Hi-hats, drum rim and swing | hésité | gestes: 34-98 | « offbeat », swing contradictoire, curseur dur
  - 5 | The bass | hésité | gestes: 99-114 | deux boutons copier
  - 6 | The low end and the pump | compris | gestes: 115-123 | « Take me there » ouvre les effets de chaque piste
  - 7 | The piano stabs | hésité | gestes: 124-144 | texte d'accords illisible, pointillés OK
  - 8 | The arpeggio | compris | gestes: 145-168 | 16 notes + Copy, echo send
  - 9 | Your first part: the Groove, your basic loop | compris | gestes: 169-172 | -
  - 10 | Understanding parts | compris | gestes: 173-179 | sauté vite avec Next
  - 11 | Build your parts | compris | gestes: 180-191 | un bouton par partie
  - 12 | Arrange your parts | bloqué | gestes: 192-198 | boutons « Add » qui bougent, siège arrêté
mots-incompris: BPM, Build-up, Drop (écran 5) ; key, A Dorian, major sixth, major IV (14) ; TR-909, jack, step 15 (20) ; clap, hi-hat, offbeat (35) ; swing, sixteenths, MPC (89) ; octave jump, transposed, turnaround (103) ; Sub, sidechain (116) ; rootless, Am9, D9, voice leading (127) ; bars (174)
bravo: non | geste: - | ecran: -
