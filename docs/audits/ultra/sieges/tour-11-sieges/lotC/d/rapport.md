code testé : 20d57f7a1c48d3a2ac0525e27827d4172befd5f4
joué par : sous-agent neuf
siege: d | profil: t11-Cd-retraite-68-dnb | lang: fr | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « Bravo, c'est réussi ! » / « Réussi » / « Chapitre 4/15 · Fait » | ecran: 144 | tenue: oui | pourquoi: vu à chaque étape réussie (écrans 16, 20, 82, 144), même si « Réussi » colle à « Étape » une fois plié
promesse: id=P061 | texte: « Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. » | ecran: 207 | tenue: oui | pourquoi: affiché en entier après le partage du chapitre 15
promesse: id=P056 | texte: (texte du tuto Pro, non joué) | ecran: 22 | tenue: pas vue | pourquoi: siège en Facile ; l'équivalent Facile (« FX veut dire qu'un effet y est déjà posé… Tout est prêt ») est bien là, badges FX visibles sur les pads (écran 16)
promesse: id=t11-Cd-1 | texte: « Réussi Étape suivante » | ecran: 16 | tenue: non | pourquoi: à 200 % le bouton plié du tuto montre « RéussiÉtape », « suivante » disparaît ; revu écrans 178, 32 (« Bravo, chapit… »)
oeil-neuf: q1 | ecran: 207 | image: 207 | les 3 boutons (Écouter mon morceau, Recommencer, Fermer le tuto) et les 5 onglets ont l'air touchables et le sont ; « M4A · pour partager » dépasse derrière le panneau, à moitié caché
oeil-neuf: q6 | ecran: 207 | image: 207 | preuve claire : trophée et « Bravo, ton morceau est fini ! » en vert ; ensuite « Écouter mon morceau » ou « Fermer le tuto »
oeil-neuf: q9 | ecran: 207 | image: 207 | « Écouter mon morceau » coupé en bas par « Recommencer le tuto » ; noms des onglets du bas minuscules (illisibles) ; « M4A · pour partager » coupé en haut
hesitations:
  - ecran: 3 | cherchais: le style Drum & bass | regarde: liste des styles dans une petite fenêtre sous un gros en-tête, 4 glissés avant de le trouver
  - ecran: 9 | cherchais: télécharger le kit | regarde: le bouton « Télécharger le kit Drum & bass (2 Mo) » caché sous « Lire la suite »
  - ecran: 158 | cherchais: le bouton « + D · Drop » | regarde: les boutons « + … » changent de place après chaque ajout
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat du brief et des consignes, ls du dossier du siège, tail/grep de journal.txt et cat/écriture de rapport.md dans le dossier du siège
defauts:
  - geste: 15 | ecran.vu: 16 | cible: icône (rond coché) → « Réussi Étape suivante » | geste.type: touche
    attendu: lire « Réussi » puis « Étape suivante » | obtenu: « RéussiÉtape » collés, « suivante » coupé (aussi écran 178)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 178 | banc?: non | promesse: t11-Cd-1
  - geste: 159 | ecran.vu: 160 | cible: bouton « + D · Drop » | geste.type: touche
    attendu: ajouter le Drop | obtenu: après chaque ajout la liste grandit au-dessus, les boutons « + … » descendent : j'ai ajouté Intro, Montée, Groove au lieu de Drop, Break…
    symptome: perdu | gravite: contourne-en-8-gestes | revu: oui: ecran 172 | banc?: non | promesse: -
  - geste: 93 | ecran.vu: 94 | cible: icône « À toi : touche les 3 notes de la mesure 2… Lire » ⌃ | geste.type: touche
    attendu: la barre pliée dit la vraie étape (« Copier sur les mesures suivantes ») | obtenu: elle répète l'ancienne consigne, la bonne n'apparaît qu'en ouvrant le panneau
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: oui: ecran 115 | banc?: non | promesse: -
  - geste: 194 | ecran.vu: 195 | cible: texte « À toi : le mix, c'est régler … » | geste.type: touche
    attendu: lire ce qu'il faut faire | obtenu: à 200 % la consigne tient sur une ligne avec « … », il faut « Lire la suite » (aussi écran 118)
    symptome: texte-coupe | gravite: contourne-en-1-gestes | revu: oui: ecran 118 | banc?: non | promesse: t11-Cd-1
  - geste: 26 | ecran.vu: 27 | cible: bouton « Suivre » [coupé] | geste.type: touche
    attendu: ▶ et « Suivre » visibles | obtenu: cachés sous l'en-tête « Partie : A » (écrans 27 à 32)
    symptome: cache | gravite: finition | revu: oui: ecran 182 | banc?: non | promesse: t11-Cd-1
  - geste: 143 | ecran.vu: 144 | cible: onglets du bas « Mon morceau / Rythme / Clavier / Mix / Partager » | geste.type: touche
    attendu: noms des onglets lisibles à 200 % | obtenu: noms minuscules sous les icônes (illisibles) ; ailleurs « Mon morceau » coupé et « Mix » plus gros
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 207 | banc?: non | promesse: -
  - geste: 143 | ecran.vu: 144 | cible: texte « Partie « Intro » créée (copie du Groove) : sans Cymbale, Basse, Mélodie. » [coupé] | geste.type: touche
    attendu: lire la phrase entière | obtenu: « Mélodie » coupé à mi-hauteur sous un « … »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 206 | ecran.vu: 207 | cible: bouton ▶ «  Écouter mon morceau » [coupé] | geste.type: touche
    attendu: bouton entier | obtenu: coupé en bas, collé à « Recommencer le tuto »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t11-Cd-1
  - geste: 15 | ecran.vu: 16 | cible: pad « Bord de caisse » badge « D 50 » | geste.type: touche
    attendu: badge entier | obtenu: « D 50 » coupé sur le pad
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 9 | cible: icône « Lire la suite » ⌄ | geste.type: touche
    attendu: le bouton de téléchargement du kit visible | obtenu: caché sous « Lire la suite » ; après 0 % la barre disparaît sans « kit prêt »
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
