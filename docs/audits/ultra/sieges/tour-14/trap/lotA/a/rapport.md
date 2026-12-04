code testé : b874944180432dc9e7c0cacb3e0dcb432c0c668e
joué par : sous-agent neuf
siege: a | profil: t14-trap | lang: fr | device: phone | font: 100 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=t14-trap-1 | texte: « 104 mesures · 2:58 » | ecran: 190 | tenue: oui | pourquoi: 8 sections (intro, couplet, refrain, couplet, refrain, pont, refrain, fin) à 140 BPM = 2:58
promesse: id=t14-trap-2 | texte: « Mon projet 1 OUVERT à l'instant · 140 BPM · 104 mes. · 2:58 » | ecran: 188 | tenue: oui | pourquoi: après sortie et réouverture : ordre des parties, pas du Pont, Mix (808 +3, Charley ouvert −2) et tempo identiques (écrans 190-198)
promesse: id=t14-trap-3 | texte: « Trap-Nuit-morceau-20261204-143623.m4a, une copie est aussi dans Musique › BenStudio. Durée : 2 min 58 s » | ecran: 207 | tenue: oui | pourquoi: le fichier est nommé, dans Musique › BenStudio, et dure 2:58 comme le morceau
promesse: id=t14-trap-4 | texte: « Kit : Trap » | ecran: 33 | tenue: non | pourquoi: le kit Trap n'a pas de pad 808 ni de caisse trap (pads « Grosse caisse 1 », « Caisse (synthétisé) ») ; 808 trouvé seulement dans « Sélection Drill » ; les roulements (×2, ×3, ×4, Triolet) existent bien
oeil-neuf: q1 | écran Partager : on comprend tout de suite quoi faire (nom, durée 2:58, gros bouton Partager), l'emplacement du fichier est écrit en haut
oeil-neuf: q6 | « 5 parties » à côté de 2:58 alors que le morceau a 8 passages : un débutant peut croire qu'il en manque
oeil-neuf: q9 | le projet s'appelle maintenant « Trap Nuit » partout (titre en haut) : l'interrupteur du renommage l'annonçait, c'est cohérent
hesitations:
  - ecran: 4 | cherchais: le choix du style Trap | regarde: seulement « Kit » (Trap (808) et Trap pack), pas de style
  - ecran: 32 | cherchais: une caisse trap et un 808 dans le kit Trap | regarde: recherche « trap » : Stab, Grosse caisse 2, Clap 3, Charley 2, Percu 3, pas de 808
  - ecran: 141 | cherchais: mettre l'Intro en premier | regarde: ⋮ puis « Monter », une case à la fois, la feuille se ferme à chaque fois
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outil Read utilisé seulement sur la fiche, les consignes et les images screen-*-grille.png du dossier du siège
defauts:
  - geste: #17 | ecran.vu: 33 | cible: « Kit : Trap » | geste.type: touche
    attendu: un kit Trap avec 808, charleys et caisse trap | obtenu: pads génériques, pas de 808 ni de caisse trap ; 808 seulement dans « Sélection Drill »
    symptome: incompris | gravite: contourne-en-8-gestes | revu: oui: ecran 145 | banc?: non | promesse: t14-trap-4
  - geste: #145 | ecran.vu: 177 | cible: texte « Grosse caisse 2 » @ 96,451 | geste.type: touche
    attendu: lignes nommées « 808 1 » et « Claquement de mains 3 » (le Mix les nomme ainsi, écran 168) | obtenu: « Grosse caisse 2 », « Caisse » dans « Tous les pads »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 198 | banc?: non | promesse: t14-trap-4
  - geste: #22 | ecran.vu: 24 | cible: pad « Charley 2 » | geste.type: touche
    attendu: choisir le pad pour remplir ses pas | obtenu: panneau « Ta prise : 1 coup / Garder / Enlever » qui pousse la grille, mes touches suivantes tombent à côté et replient PAS
    symptome: mauvais-ecran | gravite: contourne-en-3-gestes | revu: oui: ecran 160 | banc?: non | promesse: -
  - geste: #120 | ecran.vu: 141 | cible: bouton « + B · Refrain » | geste.type: touche
    attendu: la partie ajoutée garde sa longueur (16 mes.) | obtenu: ajoutée « × 1 · 1 mes. », il faut ⋮ › Longueur › 16 › OK à chaque fois
    symptome: incompris | gravite: contourne-en-4-gestes | revu: oui: ecran 141 | banc?: non | promesse: t14-trap-1
  - geste: #130 | ecran.vu: 141 | cible: « Monter » | geste.type: touche
    attendu: déplacer l'Intro en tête facilement | obtenu: une case par geste, la feuille se ferme après chaque « Monter » (6 × 2 gestes + défilement)
    symptome: lent | gravite: contourne-en-13-gestes | revu: oui: ecran 165 | banc?: non | promesse: -
  - geste: #29 | ecran.vu: 29 | cible: champ de recherche « Changer le son » | geste.type: touche
    attendu: toucher le champ de recherche | obtenu: le champ a bougé (306 puis 564), ma touche a lancé « Tout compléter » (téléchargement)
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #40 | ecran.vu: 40 | cible: ✕ de la feuille du pas | geste.type: touche
    attendu: fermer la feuille | obtenu: le ✕ se déplace après le choix d'un roulement, première touche ratée
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #192 | ecran.vu: 192 | cible: « ⚠️ La basse et le kick se gênent. » | geste.type: touche
    attendu: le conseil lisible en entier | obtenu: texte coupé en bas du Mix
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 194 | banc?: non | promesse: -
mots-faux:
  - ecran: 168 | vu: Claquement de mains 3 (pad utilisé comme caisse trap) | attendu: Clap 3 Trap (nom vu dans la recherche, écran 33)
