code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: b | profil: t12-Fb | lang: fr | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: « Déjà prêt pour sonner drum & bass : le kit « Drum & bass » ; des effets sur des pads (« FX ») ; compresseur, saturation et clipper sur « Batterie »… » | ecran: 18 | tenue: oui | pourquoi: badges FX vus sur Kick studio, Caisse, Rim ; Batterie a 3 effets dans Mix
promesse: id=P059 | texte: « Bravo, c'est réussi ! » / « Réussi » / « Fait » | ecran: 11 | tenue: oui | pourquoi: vu à chaque étape réussie (11, 16, 139, 158, 186, 227) et « Fait » en tête de chapitre
promesse: id=P061 | texte: - | ecran: - | tenue: pas vue | pourquoi: arrêt au budget au chapitre 14/17, fin du tuto pas atteinte
hesitations:
  - ecran: 1 | cherchais: l'entrée du tuto | regarde: « J'apprends » caché sous « ↓ 4 autres », il a fallu dérouler
  - ecran: 221 | cherchais: « la tranche du pad « Caisse » » dans Mix | regarde: Batterie, Acid 303, Basse, Sub, Accords, Mélodie, Remix : aucune tranche Caisse
  - ecran: 137 | cherchais: le bouton « Accords » annoncé | regarde: piano roll sans bouton Accords, seulement 3 notes en pointillé
abandon: jamais (arrêt au budget de gestes, écran 236, chapitre 14/17 ; buts chap1 écran 17, chap3 écran 56)
incidents-banc:
defauts:
  - geste: #30 | ecran.vu: 30 | cible: « Mesure 2 · 7 cases → » [coupé] | geste.type: touche
    attendu: après la dernière case de la mesure 1, le lien vers la mesure 2 reste visible | obtenu: la grille remonte, le lien passe à moitié sous la barre des pistes, il faut glisser ou viser à l'aveugle
    symptome: cache | gravite: contourne-en-1-geste | revu: oui: ecran 82 et 93 | banc?: non | promesse: -
  - geste: #223 | ecran.vu: 224 | cible: « Fais pareil sur la tranche du pad « Caisse » » | geste.type: touche
    attendu: une tranche « Caisse » dans Mix | obtenu: aucune tranche Caisse ni en ouvrant Batterie ; seul « Y aller » ouvre « Effets · pad 3 (… · Caisse) »
    symptome: sans-aide | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: #236 | ecran.vu: 236 | cible: « dessine une courbe qui monte du début à la fin de la Montée » | geste.type: glisse
    attendu: grille de courbe entière visible, étape validée | obtenu: le bas de la grille (sous 849 Hz) est caché par le panneau du tuto ; courbe montante dessinée mes. 25 à 32, étape pas validée
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #104 | ecran.vu: 105 | cible: « effet « Pompe » déjà sur sa tranche » | geste.type: touche
    attendu: Pompe présent sur Basse | obtenu: Basse n'a que Distorsion, OTT multibande, EQ paramétrique (écran 127) ; le chapitre 6 demande ensuite de l'ajouter
    symptome: texte-faux | gravite: finition | revu: oui: ecran 127 | banc?: non | promesse: -
  - geste: #144 | ecran.vu: 145 | cible: « crée la piste Mélodie (un « Supersaw ») » | geste.type: touche
    attendu: piste Mélodie en Supersaw | obtenu: piste créée « Mélodie Pluck »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #52 | ecran.vu: 53 | cible: « Il reste à adoucir les coups des cases 10 : appui long sur chacun… » | geste.type: touche
    attendu: « de la case 10 » et la mesure précisée | obtenu: pluriel pour une seule case, mesure non dite (avant : « des cases 8, 10 »)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #102 | ecran.vu: 103 | cible: « Écoute maintenant l'exemple pour finir l'étape. » | geste.type: touche
    attendu: « Bravo, chapitre fini ! » et « Chapitre suivant » comme aux autres chapitres | obtenu: chapitre 4 marqué « Fait » mais vieil indice resté affiché, seul « Suivant »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: #138 | ecran.vu: 137 | cible: « « Accords » pose la triade d'un toucher » | geste.type: touche
    attendu: un bouton « Accords » visible | obtenu: pas de bouton ; toucher une note en pointillé pose les 3 notes d'un coup
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #36 | ecran.vu: 37 | cible: « Exemple passé sans l'écouter. » | geste.type: touche
    attendu: la consigne « Doux » (ghost notes) dite avant de poser les coups | obtenu: consigne d'adoucir montrée seulement après toutes les cases, le reste caché sous « Lire la suite »
    symptome: incompris | gravite: finition | revu: oui: ecran 53 | banc?: non | promesse: -
  - geste: #160 | ecran.vu: 160 | cible: « Acid 303 » | geste.type: touche
    attendu: seules les pistes créées dans le tuto dans Mix | obtenu: pistes « Acid 303 » et « Remix » jamais créées ni expliquées (aussi dans « Automatiser un réglage »)
    symptome: incompris | gravite: finition | revu: oui: ecran 224 | banc?: non | promesse: -
mots-faux:
  - ecran: 185 | vu: ride | attendu: Cymbale (nom de la piste, écran 186 « sans Cymbale »)
  - ecran: 191 | vu: les charleys | attendu: le charley (le Break garde Charley, pas Charley ouvert)
  - ecran: 120 (chap. 6) | vu: Coupure d'au moins 15 | attendu: une valeur avec son unité (Hz ou kHz)
