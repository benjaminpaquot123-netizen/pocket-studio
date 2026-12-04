code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae
joué par : sous-agent neuf
siege: a | profil: t14-Aa | lang: fr | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Bravo, c'est réussi ! | ecran: 134 | tenue: oui | pourquoi: chaque étape bonne affiche « Réussi » (écran 22) ou « Bravo, c'est réussi ! » (écran 134)
promesse: id=P061 | texte: Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. | ecran: 196 | tenue: oui | pourquoi: affiché après l'export du chapitre 13
promesse: id=P062 | texte: Montre-moi | ecran: 186 | tenue: oui | pourquoi: l'appli fait le geste puis remet comme avant (écrans 93-96, 120-123, 186-188)
promesse: id=P055 | texte: (aucun « Avant de commencer » vu) | ecran: 11 | tenue: non | pourquoi: le tuto lofi démarre sans cette phrase, tempo affiché 120
oeil-neuf: q1 | ecran: 196 | image: 196 | boutons Écouter, Recommencer, Fermer, Chapitres, onglets ; la bande « M4A · pour partager » en haut a l'air touchable mais est coupée sous la carte
oeil-neuf: q6 | ecran: 196 | image: 196 | preuve : coupe et « Bravo, ton morceau est fini ! » en vert ; suite : « Écouter mon morceau » ou « Fermer le tuto »
oeil-neuf: q9 | ecran: 196 | image: 196 | « Écouter mon morceau » coupé en bas par « Recommencer le tuto » ; mots des onglets minuscules, illisibles
hesitations:
  - ecran: 4 | cherchais: le tuto lofi | regarde: il a fallu 7 glissés dans la liste des styles pour trouver Lo-fi
  - ecran: 23 | cherchais: quels boutons sont « entourés » | regarde: rien d'entouré visible à 200 %, j'ai essayé Montre-moi
  - ecran: 136 | cherchais: la note de la mesure 4 | regarde: elle était à moitié cachée au bord haut de la grille
abandon: jamais
incidents-banc:
  - geste: 20 | attente: 0 | vu: j'ai enchaîné deux commandes human-act dans un seul appel (écrans 20-21), faute de ma part
  - geste: 151 | attente: 0 | vu: deux appels human-act envoyés en même temps (écrans 151-152), faute de ma part
defauts:
  - geste: 24 | ecran.vu: 25 | cible: Montre-moi | geste.type: touche
    attendu: la démo choisit la tonalité Fa Majeure demandée | obtenu: la démo affiche Do Majeure
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P062
  - geste: 186 | ecran.vu: 186 | cible: bouton (œil) «  Montre-moi » | geste.type: touche
    attendu: la démo baisse à « −1 » comme le dit l'étape | obtenu: la démo met Accords et Mélodie à « −4 »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P062
  - geste: 160 | ecran.vu: 161 | cible: Créer la partie « Couplet » | geste.type: touche
    attendu: passer à l'étape suivante du chapitre 8 | obtenu: « Étape 1/3 · Déjà fait ! », retour à l'étape 1
    symptome: mauvais-ecran
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 170 | ecran.vu: 171 | cible: bouton « + C · Couplet » [coupé] | geste.type: touche
    attendu: voir les 4 boutons « Ajouter » demandés par l'étape | obtenu: « + D · Pont » caché sous la carte du tuto, il faut glisser la liste
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 172 | banc?: non | promesse: -
  - geste: 146 | ecran.vu: 146 | cible: icône ⌃ @ 531,921 | geste.type: touche
    attendu: la carte ouverte laisse voir la grille et les onglets | obtenu: la carte couvre tout l'écran et cache les onglets du bas
    symptome: cache
    gravite: finition | revu: oui: ecran 155 | banc?: non | promesse: -
  - geste: 136 | ecran.vu: 136 | cible: Y aller | geste.type: touche
    attendu: la note longue à toucher bien visible | obtenu: la note est à moitié cachée au bord haut de la grille
    symptome: cache
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 41 | cible: Regarde, j… | geste.type: touche
    attendu: lire la phrase de la démo en entier | obtenu: « Regarde, j… » coupé à 200 %
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 121 | banc?: non | promesse: P062
  - geste: 18 | ecran.vu: 18 | cible: Appui long : changer le s… | geste.type: touche
    attendu: l'aide sous les pads et le nom « Cymbale FX » lisibles | obtenu: aide et badge coupés à 200 %
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 1 | ecran.vu: 1 | cible: J'apprends | geste.type: touche
    attendu: la carte « J'apprends » de l'accueil entière | obtenu: carte coupée par « ↓ 7 autres »
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 47 | ecran.vu: 47 | cible: Copier sur les mesures suivantes | geste.type: touche
    attendu: un seul bouton pour copier | obtenu: deux boutons identiques « Copier sur les mesures suivantes », lequel toucher ?
    symptome: incompris
    gravite: finition | revu: oui: ecran 127 | banc?: non | promesse: -
mots-faux:
