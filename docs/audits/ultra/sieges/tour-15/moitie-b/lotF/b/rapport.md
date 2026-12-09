code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: F b | profil: t15-Fb | lang: fr | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: Déjà prêt pour sonner drum & bass : le kit « Drum & bass » ; des effets sur des pads (« FX ») | ecran: 17 | tenue: oui | pourquoi: kit chargé et badges FX visibles sur plusieurs pads
promesse: id=P059 | texte: Bravo, c'est réussi ! | ecran: 11 | tenue: oui | pourquoi: s'affiche à chaque étape réussie, puis « Bravo, chapitre fini ! » (sc16, 56, 113…)
promesse: id=P061 | texte: - | ecran: 247 | tenue: pas vue | pourquoi: chap. 17 étape 2/2 : l'export reste à 100 % sans finir, le Bravo final n'arrive pas
hesitations:
  - ecran: 45 | cherchais: le choix de la mesure 1 | regarde: il est caché sous le panneau du tuto
  - ecran: 117 | cherchais: le réglage « Coupure » (8 gestes) | regarde: il est au-dessus d'Épaisseur, pas dans Réglages avancés
  - ecran: 222 | cherchais: la zone où dessiner la courbe | regarde: sous le panneau, il faut faire défiler deux fois
abandon: ecran 247 | parce que budget de gestes fini, export bloqué à 100 % (chapitre 17/17 étape 2/2)
incidents-banc:
  - geste: 241 | attente: 25 | vu: « Je prépare ton morceau… 100 % » ne finit jamais (partage M4A), même chose sc246-247 avec « Créer le fichier » (45 s)
defauts:
  - geste: 46 | ecran.vu: 45 | cible: Y aller | geste.type: touche
    attendu: aller à la mesure 1 où restent les cases 8, 10 | obtenu: le panneau se replie seulement, on reste sur la mesure 2
    symptome: rien | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 45 | ecran.vu: 45 | cible: Il reste à adoucir les coups des cases 8, 10 | geste.type: touche
    attendu: le nom de la mesure dans l'aide | obtenu: pas de mesure citée alors qu'on est sur la mesure 2 et que c'est la 1
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 145 | ecran.vu: 145 | cible: crée la piste Mélodie (un « Supersaw ») | geste.type: touche
    attendu: une piste Mélodie Supersaw | obtenu: la piste créée s'appelle « Mélodie Pluck »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 228 | ecran.vu: 229 | cible: Glisse vers le bas le curseur entouré : « Accords » | geste.type: glisse
    attendu: l'aide passe à « Mélodie » une fois Accords baissé | obtenu: l'aide redemande Accords alors qu'il est déjà à −4,9 dB
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 101 | ecran.vu: 101 | cible: Écoute maintenant l'exemple pour finir l'étape. | geste.type: touche
    attendu: « Bravo, chapitre fini » avec l'état Fait | obtenu: le chapitre 4 dit « Fait » mais le texte demande encore d'écouter l'exemple
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 132 | ecran.vu: 132 | cible: effet « Pompe » déjà sur sa tranche | geste.type: touche
    attendu: Pompe déjà présente sur la Basse (texte du chap. 5) | obtenu: Basse a Distorsion, OTT, EQ, pas de Pompe ; le chap. 6 demande de l'ajouter
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 39 | ecran.vu: 39 | cible: environ 35 % | geste.type: touche
    attendu: « Doux » donne environ 35 % | obtenu: « Doux » donne 20 %
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 88 | ecran.vu: 88 | cible: Cymbale · Encore 4 cases en pointillé ici | geste.type: touche
    attendu: le titre de la grille lisible | obtenu: à moitié caché sous les onglets des pistes (vu sur l'image)
    symptome: cache | gravite: finition | revu: oui: ecran 88 | banc?: non | promesse: -
  - geste: 124 | ecran.vu: 124 | cible: d'au moins 15 | geste.type: glisse
    attendu: une unité (Hz, kHz, %) | obtenu: le nombre n'a pas d'unité, alors que le curseur Coupure est en Hz
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 19 | cible: Lire la suite | geste.type: touche
    attendu: la consigne « À toi » visible en premier | obtenu: « Exemple passé sans l'écouter » passe devant, la consigne est cachée derrière « Lire la suite »
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 36 | vu: mesure 1 : 8, 10; mesure 2 | attendu: mesure 1 : 8, 10 ; mesure 2
  - ecran: 211 | vu: Écrêteur doux | attendu: clipper (mot du chapitre 2)
  - ecran: 77 | vu: pad de percussion | attendu: pad « Rim »
