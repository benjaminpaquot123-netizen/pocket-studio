code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf

siege: c | profil: t12-Dc | lang: it | device: phone | font: 100 | mode: pro
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P021 | texte: Registra la mia melodia | ecran: 63 | tenue: oui | pourquoi: 4 touches du clavier enregistrées sur les temps de la mesure 1 (« La tua take: 4 note »)
promesse: id=P022 | texte: il brano | ecran: 49 | tenue: non | pourquoi: lecture et arrêt marchent partout, mais sans partie sur la ligne de temps « il brano » boucle sans fin malgré « Alla fine: fermati »
promesse: id=P058 | texte: Accordi | ecran: 45 | tenue: oui | pourquoi: un toucher sur Do3 pose Do-Mi-Sol, sur La3 pose La-Do-Mi ; « Copia sulle battute seguenti » pas vue (absent du menu de piste, écran 77)
hesitations:
  - ecran: 15 | cherchais: changer de ligne de pas (kick vers caisse claire) | regarde: toucher le titre « PASSI: KICK » ouvre « SUONO DEL PAD » au lieu de changer de son
  - ecran: 29 | cherchais: ajouter une piste basse | regarde: « + Traccia » coupé au bord des onglets, il faut d'abord glisser la rangée
  - ecran: 74 | cherchais: descendre dans la grille de notes | regarde: glisser sur la grille ne fait pas défiler la page, il faut glisser plus haut
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 600 | vu: le premier « regarde » a dépassé 10 minutes (démarrage du banc), puis a répondu
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : Bash/Read sur les seuls fichiers du siège (captures, en-tête du rapport) et les consignes
defauts:
  - geste: 52 | ecran.vu: 53 | cible: Accordi del brano | geste.type: touche
    attendu: la partie A (Do majeur puis La mineur, basse Do Do Sol Fa) affiche Do et Lam | obtenu: « A / Fa », « trovati nelle tue note » propose « Fa »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 53 | banc?: non | promesse: -
  - geste: 61 | ecran.vu: 66 | cible: Registra la mia melodia | geste.type: touche
    attendu: l'enregistrement garde la partie A à 1 mesure, ou le demande | obtenu: la boucle passe à « Loop 4 batt. » sans prévenir, et « Annulla » retire les notes mais laisse 4 mesures
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 68 | banc?: non | promesse: P021
  - geste: 47 | ecran.vu: 49 | cible: il brano | geste.type: touche
    attendu: avec « Alla fine: fermati », le morceau s'arrête seul | obtenu: ligne de temps vide : la lecture boucle sans fin (arrêt seulement à la main) ; avec la partie A posée, ça s'arrête (écran 56)
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 56 | banc?: temps | promesse: P022
  - geste: 64 | ecran.vu: 64 | cible: Ferma | geste.type: touche
    attendu: « Ferma » arrête l'enregistrement et la lecture | obtenu: l'enregistrement s'arrête mais la lecture continue en boucle
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P022
  - geste: 29 | ecran.vu: 29 | cible: + Traccia | geste.type: touche
    attendu: le bouton s'ouvre au premier toucher | obtenu: coupé au bord droit de la rangée d'onglets, le toucher ne fait rien ; il faut glisser la rangée
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: oui: ecran 31 | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 33 | cible: Basso | geste.type: touche
    attendu: la nouvelle piste basse est sélectionnée, comme la piste accords plus tard (écran 43) | obtenu: l'écran reste sur la batterie
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 43 | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: Guida | geste.type: touche
    attendu: la grille de pas visible en entier | obtenu: le bas de la grille est caché sous la barre « Guida », il faut faire défiler
    symptome: cache | gravite: finition | revu: oui: ecran 76 | banc?: non | promesse: -
  - geste: 74 | ecran.vu: 74 | cible: Accordi | geste.type: touche
    attendu: le mode « Accordi » montre le même état sur chaque piste où il est actif | obtenu: allumé sur la piste Synth (écran 59), éteint sur la piste Accordi Pad alors que les accords y ont été posés avec
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P058
