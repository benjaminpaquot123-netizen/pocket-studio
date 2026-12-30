code testé : 8d0d85489b05eafa0dfb17a43c06576a16e4262c
joué par : sous-agent neuf
siege: b | profil: testeur neuf | lang: fr | device: phone (portrait) | font: 100 | mode: pro
mission: tuto-pro (Boom bap, 14 chapitres) | buts: aller jusqu'à « Bravo » ; 179 gestes sur 300, environ 53 min sur 120 ; verdict du banc : reussie, 14 chapitres sur 14
promesse: id=V2-154 | texte: « Montre-moi » | ecran: 145 | tenue: non | pourquoi: le doigt ne se voit que sur la grille de batterie, pas dans les fiches ni dans Structure
oeil-neuf: q1 | ecran: 180 | image: 180 | tout ce qui semble bouton l'est ; « Volume visé » et le reste du Mix restent derrière la fiche, sans gêner
oeil-neuf: q6 | ecran: 177 | image: 177 | la preuve est claire : coupe verte « Bravo, ton morceau est fini ! », nom et dossier du fichier ; la suite : « Écouter mon morceau »
oeil-neuf: q9 | ecran: 180 | image: 180 | rien de coupé ni superposé dans la carte du tuto
hesitations:
  - ecran: 71 | cherchais: quels coups de caisse restent à décaler | regarde: la grille et la consigne, qui ne le disent pas
  - ecran: 152 | cherchais: le réglage de « Garde-le léger » | regarde: Bits, Échantillonnage, Mélange, Volume ; 154 : si le Bitcrusher était fini
abandon: jamais
incidents-banc:
  - aucun gel | hors human-act.py : lecture des images (bien plus que 1 par 5 gestes) et du brief, filtres sed/grep/tail sur les écrans, ls/cat du siège, journal.txt et mesures.json relus après `fin`
  - gestes des écrans 7 à 9 envoyés groupés par erreur ; écran 8 : BrokenPipe d'affichage, sans effet
chapitre 1, Le tempo et la tonalité : joué (exemple passé) ; compris du premier coup ; écrans 1-20
chapitre 2, La batterie : joué ; hésitation (étape 6) ; écrans 21-87
chapitre 3, La basse : joué (exemple passé, piste créée par le bouton du tuto) ; compris du premier coup ; écrans 88-97
chapitre 4, La boucle : joué (exemple passé) ; compris du premier coup ; écrans 98-105
chapitre 5, La mélodie : joué ; compris du premier coup ; écrans 106-112
chapitre 6, Ta première partie : le Refrain : joué (écoute passée, nom mis par le bouton du tuto) ; compris du premier coup ; écrans 113-115
chapitre 7, Comprendre les parties : joué (« J'ai compris », 4 écoutes passées) ; compris du premier coup ; écrans 116-122
chapitre 8, Construis tes parties : joué (Intro et Couplet créés par les boutons du tuto) ; compris du premier coup ; écrans 123-126
chapitre 9, Range tes parties : joué (durées par « Donner les durées conseillées ») ; compris du premier coup ; écrans 127-140
chapitre 10, Les transitions : joué ; compris du premier coup ; écrans 141-143
chapitre 11, Les effets : joué ; hésitation (Bitcrusher) ; écrans 144-160
chapitre 12, Le mix : joué ; compris du premier coup ; écrans 161-167
chapitre 13, Le mastering : joué ; compris du premier coup ; écrans 168-170
chapitre 14, Exporte ton morceau : joué (M4A, partage simulé vers « Files ») ; compris du premier coup ; écrans 171-177
defauts-avant:
  - RF-7 | pas atteint | ecran: - | « Poser ce qui manque » jamais proposé (tout était posé) ; par « Y aller », le bandeau replié nomme le curseur (écran 162), ce qui ne prouve pas la phrase
  - V2-101 | corrigé | ecran: 23 | « Lire la suite » déplie toute la consigne
  - V2-154 | encore là | ecran: 145 | doigt visible et juste sur la grille (28-29), aucun doigt aux fiches Tempo (3) et Tonalité (11-14), à Structure (128-129), à la réverbe (145-146)
  - V1-023 | corrigé | ecran: 39 | panneau replié, case visible et marquée ; le bouton touché s'appelait « Y aller », pas « Je le fais »
  - V2-103 | corrigé | ecran: 78 | « Réussi » au dernier coup seulement ; rien après 1, 2, 3 coups (68, 71, 76)
  - V2-104 | corrigé | ecran: 110 | pointillés sur la note nommée ; aussi à la basse (90, 95)
  - V2-157 | pas atteint | ecran: - | aucune étape vue sous le nom « Regarde la carte » ; au chapitre 7 la carte des parties se voyait sans rien toucher (116)
  - V2-098 | pas atteint | ecran: - | ni carte du kit ni « Plus tard » rencontrées
  - p01a-D13 | corrigé | ecran: 25 | définition lue en entier
  - V2-159 | corrigé | ecran: 179 | après « Bravo », « Chapitres » puis chapitre 1 : étape 1/3 cochée, puis 2/3 (180) ; 3/3 pas ouverte
Bravo : oui (écran 177)
defauts:
  - geste: #144 | ecran.vu: 145 | cible: bouton (œil) «  Montre-moi » @ 433,897 | geste.type: touche | attendu: un doigt fait le geste | obtenu: le réglage bouge seul (30 % puis 0 %), sans doigt ; pareil gestes #2, #10, #127
    symptome: incompris | gravite: finition (moyen) | revu: oui: ecran 128 | banc?: non | promesse: V2-154
  - geste: #71 | ecran.vu: 72 | cible: bouton (doigt qui touche) «   Y aller » @ 294,813 | geste.type: touche | attendu: aller aux coups de caisse qui restent (mesure 1) | obtenu: retour à la mesure 2 déjà finie ; ni nombre restant ni repère sur les coups faits
    symptome: incompris | gravite: contourne-en-2-gestes (moyen) | revu: non | banc?: non | promesse: -
  - geste: #162 | ecran.vu: 163 | cible: icône « Glisse vers le bas le curseur entouré : « Mélodie ». Lire » ⌃ @ 294,978 | geste.type: glisse | attendu: « Mélodie » visible et entourée | obtenu: tranche hors écran ; amenée par la flèche, toujours pas entourée (164)
    symptome: cache | gravite: contourne-en-1-geste (moyen) | revu: oui: ecran 164 | banc?: non | promesse: -
  - geste: #153 | ecran.vu: 154 | cible: texte « Fermer » @ 482,1206 | geste.type: touche | attendu: « kick fait, reste la caisse » | obtenu: consigne inchangée et coupée ; « Lire » puis « Y aller » mènent à la caisse
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #157 | ecran.vu: 158 | cible: bouton « Bitcrusher » @ 141,723 | geste.type: touche | attendu: savoir quel curseur rend l'effet « léger » | obtenu: rien ne le dit, « Bravo, c'est réussi ! » avec Mélange à 100 %
    symptome: incompris | gravite: finition | revu: oui: ecran 152 | banc?: non | promesse: -
  - geste: #119 | ecran.vu: 120 | cible: icône « Suivant  » → @ 493,978 | geste.type: touche | attendu: « exemple passé » | obtenu: « Bravo, c'est réussi ! » à côté de « Exemple passé sans l'écouter. », grand vide dans la carte
    symptome: incompris | gravite: finition | revu: oui: ecran 122 | banc?: non | promesse: -
  - geste: #147 | ecran.vu: 148 | cible: texte « Acid 303 » @ 204,458 | geste.type: touche | attendu: seulement les pistes que j'ai faites | obtenu: une tranche « Acid 303 » que je n'ai jamais créée, sans explication
    symptome: incompris | gravite: finition | revu: oui: ecran 162 | banc?: non | promesse: -
mots-faux:
  - ecran: 38 | vu: « les coups des cases mesure 2 : 3, 14 » | attendu: « les coups des cases 3 et 14 de la mesure 2 »
