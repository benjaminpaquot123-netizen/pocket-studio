code testé : 9251c88da385378d320b19c53ae9a4a05743762f
joué par : sous-agent neuf
siege: a | profil: t16-Ja | lang: fr | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: « Déjà prêt pour toi, pour que ça sonne drum & bass tout de suite : le kit, des effets sur plusieurs pads (badge FX)… » | ecran: 12 | tenue: pas vue | pourquoi: style hard techno choisi ; l'équivalent existe (pads « Kick dur FX », « Rumble FX », « Rim FX », écran 30 « Déjà prêt : le kick dur … ») mais le texte drum & bass n'est jamais apparu
promesse: id=P059 | texte: « Bravo, c'est réussi ! » / « Réussi » / « Fait » | ecran: 24 | tenue: oui | pourquoi: vu aux écrans 24, 28, 34, 154, 186, 218 et « Chapitre N/14 · Fait » à chaque fin de chapitre
promesse: id=P061 | texte: « Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. » | ecran: 234 | tenue: pas vue | pourquoi: budget de gestes épuisé au chapitre 11/14 fini, chapitres 12 à 14 non joués
hesitations:
  - ecran: 60 | cherchais: un « Remplir » pour poser les 24 charleys d'un coup | regarde: la ligne Remplir n'est pas visible en vue 2 mesures, j'ai touché 24 cases une par une
  - ecran: 150 | cherchais: l'effet « Distorsion » demandé sur Mélodie | regarde: j'ai d'abord touché l'ambiance « Distorsion » (écran 149, « Effets en place : 0 sur 8 ») qui n'est pas acceptée ; il fallait « Ajouter un effet » → « Distorsion »
  - ecran: 222 | cherchais: le réglage « Coupure » de la Mélodie demandé par le tuto | regarde: la liste « Ce qui bouge » ne montre pas « Coupure » ; il est caché sous « Filtre (balayage) » (le mot « Filtre Coupure » n'apparaît qu'après le choix, écran 228)
abandon: ecran 234 | parce que budget de 250 gestes épuisé après le chapitre 11/14 (« Les effets · Fait »)
incidents-banc:
  - geste: 127 | attente: 0 | vu: outil hors human-act : lecture (outil Read) de screen-127.png, chemin donné par « regarde image », pour voir les notes en pointillé du piano roll
  - geste: 129 | attente: 0 | vu: idem, lecture de screen-129.png via le chemin de « regarde image »
  - geste: 135 | attente: 0 | vu: idem, lecture de screen-135.png via le chemin de « regarde image »
  - geste: 139 | attente: 0 | vu: idem, lecture de screen-139.png via le chemin de « regarde image »
defauts:
  - geste: #5 | ecran.vu: 5 | cible: « Simple » (écran 4 « Simple ou Pro ? ») | geste.type: retour
    attendu: maladresse 1 : après Simple par erreur, ← ramène au choix Simple/Pro | obtenu: ← ouvre le studio en Simple (écran 6), l'accueil dit « Continuer Simple » : le mode a changé sans prévenir ; rattrapable en relançant « J'apprends » (écran 10)
    symptome: mauvais-ecran
    gravite: contourne-en-4-gestes | revu: oui: ecran 10 | banc?: non | promesse: -
  - geste: #18 | ecran.vu: 19 | cible: « Sans ça, ton morceau reste à 120 BPM : la hard techno va bien plus vite. » | geste.type: touche
    attendu: le texte tient compte du tempo affiché (160) | obtenu: le tuto parle de 120 BPM alors que le tempo affiché est 160
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #13 | ecran.vu: 13 | cible: « Kick dur FX » | geste.type: touche
    attendu: Suivant ne change rien au projet | obtenu: le pad devient « Kick FX » et « Annuler » s'allume alors que je n'ai rien fait
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P056
  - geste: #55 | ecran.vu: 54 | cible: grille de pas (ligne « Mesure 2 · N cases → ») | geste.type: touche
    attendu: la grille reste en place pendant que je touche les cases | obtenu: quand la ligne « Mesure 2 · N cases → » disparaît, toute la grille remonte (~623 → 554, écrans 54-58 et 72) : risque de toucher la mauvaise case
    symptome: cache
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: #102 | ecran.vu: 103 | cible: « la ride sur les contretemps » | geste.type: touche
    attendu: les pointillés sont sur les contretemps et le pad s'appelle « Ride » | obtenu: pointillés aussi sur les temps 2, 3, 4 (pas 5, 9, 13) et le pad s'appelle « Cymbale »
    symptome: incompris
    gravite: finition | revu: oui: ecran 214 (« Cymbale ») | banc?: non | promesse: -
  - geste: #121 | ecran.vu: 122 | cible: « Ton résultat est entendu. Écoute maintenant l'exemple pour finir l'étape. » | geste.type: touche
    attendu: fin de chapitre 3 avec « Bravo, chapitre fini ! » et « Chapitre suivant » | obtenu: « Chapitre 3/14 · Fait » mais l'ancien texte reste et aucun bouton « Chapitre suivant » ; même texte figé au chapitre 6 (écran 160) sans « Réussi » après l'exemple
    symptome: texte-faux
    gravite: contourne-en-2-gestes | revu: oui: ecran 160 | banc?: non | promesse: P059
  - geste: #148 | ecran.vu: 149 | cible: « Distorsion » (ambiances toutes prêtes) | geste.type: touche
    attendu: l'ambiance « Distorsion » compte pour « mets l'effet Distorsion » | obtenu: « Effets en place : 0 sur 8 », étape non validée ; il faut « Ajouter un effet » → « Distorsion »
    symptome: incompris
    gravite: contourne-en-4-gestes | revu: oui: ecran 154 | banc?: non | promesse: -
  - geste: #164 | ecran.vu: 164 | cible: « Chaque nombre : la durée de la partie en mesures. » | geste.type: touche
    attendu: textes lisibles | obtenu: cette phrase (y 733) et « ▸ Pourquoi ? » (y 741, écran 167) se superposent à la légende « Intro / Intro 2 / Drop… » (y 733)
    symptome: cache
    gravite: finition | revu: oui: ecran 167 | banc?: non | promesse: -
  - geste: #222 | ecran.vu: 222 | cible: « À toi : automatise la « Coupure » de la piste « Mélodie » sur le Drop » | geste.type: touche
    attendu: un choix « Coupure » dans « Ce qui bouge sur Mélodie » | obtenu: pas de « Coupure » dans la liste ni dans « Voir les 5 autres réglages » ; c'est « Filtre (balayage) » ; puis la courbe se dessine sous le panneau du tuto (« dessine-la ci-dessous » mais zone cachée, écran 228) et l'étape ne passe qu'avec le bouton « Par partie » du panneau
    symptome: sans-aide
    gravite: contourne-en-6-gestes | revu: oui: ecran 233 | banc?: non | promesse: -
  - geste: #123 | ecran.vu: 123 | cible: « Chapitres » | geste.type: touche
    attendu: les 14 chapitres visibles ou une indication qu'il y en a d'autres | obtenu: 11 chapitres visibles, 12 à 14 seulement après défilement sans indice ; compteurs « Étape 1/8 · 1/2 » (écran 176) peu clairs
    symptome: incompris
    gravite: finition | revu: oui: ecran 176 | banc?: non | promesse: -
mots-faux:
  - ecran: 19 | vu: 120 BPM | attendu: 160 BPM (tempo affiché)
  - ecran: 103 | vu: Cymbale | attendu: Ride
  - ecran: 181 | vu: Accords (« Dedans : Charley, Accords ») | attendu: Hoover (le tuto dit « le hoover et les charleys »)
  - ecran: 220 | vu: Acid 303 | attendu: Rumble (piste d'un projet hard techno)
