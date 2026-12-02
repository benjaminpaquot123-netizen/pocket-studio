code testé : 52fb59facfa9a39285ec0bba886d76baa7e02c5b
joué par : sous-agent neuf
siege: a | profil: t12-Aa | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Réussi Étape suivante | ecran: 16 | tenue: oui | pourquoi: après le tempo 116, le rond coché « Réussi » est apparu tout de suite
promesse: id=P061 | texte: Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. | ecran: 167 | tenue: oui | pourquoi: vu après le partage du chapitre 15
promesse: id=P062 | texte: Voilà. Je remets comme avant… | ecran: 21 | tenue: oui | pourquoi: « Montre-moi » a joué le geste puis a tout remis, j'ai pu le refaire moi-même
promesse: id=P055 | texte: Avant de commencer : le kit de la pop est déjà chargé, avec ses réglages. Tu n'as rien à régler, seulement à jouer. | ecran: 28 | tenue: oui | pourquoi: rien à régler en effet, mais j'avais dû télécharger le kit moi-même au chapitre 1
oeil-neuf: q1 | ecran: 167 | image: 167 | écran Partager avec le panneau du tuto « Bravo, ton morceau est fini ! » et une coupe
oeil-neuf: q6 | ecran: 167 | image: 167 | preuve : le texte vert « Bravo » ; ensuite : « Écouter mon morceau » (gros bouton orange) ou « Fermer le tuto »
oeil-neuf: q9 | ecran: 167 | image: 167 | rien de coupé ici ; le champ « Nom du morceau » est grisé et à moitié collé au bord haut du défilement
hesitations:
  - ecran: 3 | cherchais: le style Pop | regarde: 36 styles, Pop tout en bas après 4 glissés, aucun repère « Facile »
  - ecran: 17 | cherchais: les « deux boutons entourés » | regarde: rien d'entouré avant d'ouvrir la feuille, j'ai pris « Montre-moi »
  - ecran: 124 | cherchais: l'ordre des 11 parties à toucher | regarde: le texte du tuto couvre les boutons « Ajouter », il faut « Y aller » puis retenir la liste par cœur
abandon: jamais
incidents-banc:
defauts:
  - geste: #52 | ecran.vu: 53 | cible: Chapitre 4/15 · Fait · Facile | geste.type: touche
    attendu: « Bravo, chapitre fini ! » comme aux autres chapitres | obtenu: juste « Fait » et un rond coché, pas de Bravo (pareil chap. 9 écran 113 et chap. 13 écran 156, chapitres qui finissent par une écoute)
    symptome: rien | gravite: finition | revu: oui: ecran 156 | banc?: non | promesse: -
  - geste: #32 | ecran.vu: 33 | cible: Écouter mon morceau | geste.type: touche
    attendu: le bouton lisible en entier | obtenu: « Écouter mon morc… » coupé (revu écran 103)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 103 | banc?: non | promesse: -
  - geste: #162 | ecran.vu: 163 | cible: « Partager » renomme aussi le morceau « Mon projet 1 ». | geste.type: touche
    attendu: la phrase entière, à côté de l'interrupteur | obtenu: phrase coupée après « Mon », l'interrupteur mange la fin ; et le nom du champ (« Mon morceau ») n'est pas celui du projet
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #112 | ecran.vu: 113 | cible: Exemple passé sans l'écouter. | geste.type: touche
    attendu: le message disparaît quand j'écoute l'exemple du Pont | obtenu: « Exemple passé sans l'écouter. » reste affiché alors que je l'ai écouté jusqu'au bout
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #8 | ecran.vu: 28 | cible: le kit de la pop est déjà chargé | geste.type: touche
    attendu: kit déjà là comme le dit le chapitre 2 | obtenu: au chapitre 1, « Écouter l'exemple » m'a d'abord demandé « Télécharger le kit Pop (3 Mo) » / « Plus tard »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P055
  - geste: #92 | ecran.vu: 93 | cible: À toi : écris les 4 notes de la mesure 2. | geste.type: touche
    attendu: « Réussi » après la 4e note | obtenu: pas de Réussi, il faut deviner qu'il faut toucher « Copier » (« Motif posé ! La suite se copie : »)
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P059
  - geste: #87 | ecran.vu: 88 | cible: Encore 3 notes en pointillé, plus haut ↑ Touche ici | geste.type: touche
    attendu: les 4 notes à écrire visibles à l'écran | obtenu: une seule visible, les 3 autres au-dessus, hors écran ; « Touche ici » a sauvé
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 90 | banc?: non | promesse: -
  - geste: #157 | ecran.vu: 158 | cible: À toi : monte ce qui doit s'entendre, baisse ce qui gêne. | geste.type: touche
    attendu: une seule consigne | obtenu: en haut du Mix une 2e consigne « À toi » différente de celle du tuto (« baisse un peu Accords et Mélodie »)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 38 | vu: sur le pad « Claquement de mains » (un claquement de mains) | attendu: sur le pad « Claquement de mains »
  - ecran: 140 | vu: dernier coup de « Caisse » avant le dernier temps | attendu: la 4e case avant le chiffre 4 (trop flou pour un débutant, réussi au hasard)
