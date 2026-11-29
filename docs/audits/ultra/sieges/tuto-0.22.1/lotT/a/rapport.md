code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: a | profil: tx-Ta curieuse 45 ans, aucun mot de musique | lang: fr | device: phone360 | font: 130 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=tx-Ta-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse. | ecran: 206 | tenue: oui | pourquoi: Bravo atteint, détour de 10 gestes au chap 11 mais pas d'impasse
promesse: id=tx-Ta-2 | texte: Chaque étape dit clairement quoi toucher, sans mot de musicien non expliqué. | ecran: 4, 14, 42 | tenue: non | pourquoi: kick, Drop, kit, Fa phrygien, Tonalité non expliqués ; « mets en Doux » ne dit pas comment
promesse: id=tx-Ta-3 | texte: Chaque étape se valide quand je fais le geste demandé. | ecran: 206 | tenue: oui | pourquoi: chaque étape s'est validée sur mon geste
promesse: id=tx-Ta-4 | texte: L'élément montré par le tuto est visible à l'écran, jamais caché par le panneau du tuto. | ecran: 92, 141 | tenue: non | pourquoi: « Touche ici » montre une zone vide (92) ; la carte reste cachée par le panneau (141)
oeil-neuf: q1 | ecran: 206 | image: 206 | écran de partage, tuto fini ; le champ du nom est coupé à droite, texte long
oeil-neuf: q6 | ecran: 141 | image: 141 | le panneau du tuto couvre la carte et la courbe qu'il demande de regarder
oeil-neuf: q9 | ecran: 125 | image: 125 | le mot « Énergie ⋯ » de l'écran derrière se voit à travers le panneau du tuto
hesitations:
  - ecran: 42 | cherchais: comment mettre le clap « en Doux » | regarde: la grille, trouvé l'indice « Appui long »
  - ecran: 141 | cherchais: la carte et la courbe d'énergie | regarde: panneau replié, défilement, rien trouvé
  - ecran: 162 | cherchais: le bon bouton « Ajouter » | regarde: les boutons qui descendent après chaque ajout
abandon: jamais
incidents-banc:
  - geste: #195 | attente: la consigne « À toi : dans l'onglet « Mix »… » dans la liste texte | vu: absente du texte, visible sur l'image 196
defauts:
  - geste: #4 | ecran.vu: 4 | cible: texte du chap 1 | geste.type: lecture | attendu: mots expliqués | obtenu: kick, Drop, kit sans explication
    symptome: incompris | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #14 | ecran.vu: 14 | cible: choix de la couleur | geste.type: lecture | attendu: mots expliqués | obtenu: « Fa phrygien », « Tonalité » sans explication
    symptome: incompris | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #36 | ecran.vu: 36 | cible: consigne du chap 3 | geste.type: lecture | attendu: consigne entière à 130 % | obtenu: coupée à une ligne
    symptome: texte-coupe | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #42 | ecran.vu: 42 | cible: étape « mets en Doux » | geste.type: touche | attendu: dire quel geste faire | obtenu: rien, trouvé l'appui long par l'indice de la grille
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #91 | ecran.vu: 92 | cible: bouton « Touche ici » | geste.type: touche | attendu: voir les notes | obtenu: zone vide de la grille, 2e appui nécessaire
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui | banc?: non | promesse: tx-Ta-4
  - geste: #141 | ecran.vu: 141 | cible: carte et courbe d'énergie | geste.type: glisse | attendu: voir la carte | obtenu: cachée par le panneau même replié et après défilement
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui | banc?: non | promesse: tx-Ta-4
  - geste: #161 | ecran.vu: 162 | cible: boutons « Ajouter » des parties | geste.type: touche | attendu: ajouter la partie voulue | obtenu: les boutons bougent, mauvaise partie ajoutée, Annuler
    symptome: perdu | gravite: contourne-en-10-gestes | revu: oui | banc?: non | promesse: tx-Ta-1
  - geste: #104 | ecran.vu: 105 | cible: message du riff | geste.type: touche | attendu: pas de reproche, j'ai écouté l'exemple | obtenu: « Exemple passé sans l'écouter »
    symptome: texte-faux | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #9 | ecran.vu: 9 | cible: vitesse affichée | geste.type: lecture | attendu: 132 après Techno 132 | obtenu: 120
    symptome: texte-faux | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
  - geste: #66 | ecran.vu: 66 | cible: piste « Acid 303 Boucle acide » | geste.type: lecture | attendu: seulement les pistes du tuto | obtenu: piste inconnue jamais expliquée
    symptome: incompris | gravite: finition | revu: oui | banc?: non | promesse: tx-Ta-2
mots-faux:
  - ecran: 18 | vu: « Revenir au tu… » | attendu: « Revenir au tuto » entier
  - ecran: 20-62 | vu: pads, FX, charleys, contretemps, mesure | attendu: un mot simple ou une explication
  - ecran: 181 | vu: « Intro mesure 1/128 » | attendu: le nom de la partie jouée (Montée)
  - ecran: 206 | vu: streaming | attendu: un mot français expliqué
chapitres:
  - 1 | La vitesse et la couleur du morceau | hésité | gestes: 4-19 | mots non expliqués, tempo 120 au lieu de 132
  - 2 | Le kick et le grondement | compris | gestes: 20-35 | pads, effet non expliqués
  - 3 | Le clap | hésité | gestes: 36-45 | consigne coupée, « Doux » sans dire comment
  - 4 | Les charleys | compris | gestes: 46-62 | charleys, contretemps non expliqués
  - 5 | La basse | hésité | gestes: 63-89 | piste Acid 303 inconnue, note cachée
  - 6 | Le stab (un accord court) | hésité | gestes: 90-102 | « Touche ici » montre une zone vide
  - 7 | Le riff | compris | gestes: 103-118 | message faux sur l'exemple, « Encore 2 notes » pour 3
  - 8 | Ta première partie : le Groove | compris | gestes: 119-124 | ok
  - 9 | Comprendre les parties | hésité | gestes: 125-145 | carte cachée par le panneau
  - 10 | Construis tes parties | compris | gestes: 146-159 | ok
  - 11 | Range tes parties | hésité | gestes: 160-180 | boutons Ajouter qui bougent, mauvaise partie
  - 12 | Les transitions : les passages entre les parties | compris | gestes: 181-189 | en-tête « Intro » faux
  - 13 | Les effets | compris | gestes: 190-195 | réverbe bien expliquée
  - 14 | Le mix : les volumes | compris | gestes: 196-200 | ok
  - 15 | Partage ton morceau | compris | gestes: 201-205 | texte long, champ du nom coupé
bravo: oui | geste: #205 | ecran: 206
