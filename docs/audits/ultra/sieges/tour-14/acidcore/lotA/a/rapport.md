code testé : bc0c6574d9345aa1d9a05b73311cbcf8a84b29b9
joué par : sous-agent neuf

siege: a | profil: acidcore-confirmee-lucie | lang: fr | device: telephone-simule | font: 100 | mode: pro
mission: acidcore-3min | buts: G1, G2, G3
promesse: id=partir-de-zero | texte: Je pars de zéro Aucune note : une batterie, une Acid 303 et un synthé attendent les tiennes. | ecran: 5 | tenue: non | pourquoi: aucune piste Acid 303 dans le projet créé (revu écran 258), ajoutée à la main par « + Piste »
hesitations:
  - ecran: 121 | cherchais: une vraie section « Montée » de 8 mesures ajoutée avant le drop | regarde: le menu de la partie (Montée avant, Énergie, Longueur)
  - ecran: 232 | cherchais: la courbe de Coupure de l'Acid 303 enregistrée | regarde: la page Courbes, qui ne montre que « Live : Montée »
  - ecran: 188 | cherchais: les onglets cachés à droite | regarde: la flèche → des onglets, puis glissé la rangée
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: outil Read utilisé sur mes propres captures (regarde image enregistrées dans mon dossier)
  - geste: - | attente: 0 | vu: Bash cat/ls/grep sur cmd-N.txt et screen-N.txt de mon dossier pour retrouver les numéros de gestes
  - geste: fin | attente: 0 | vu: BrokenPipeError dû à mon propre « | head » ; le geste fin est bien passé (« Fin du test »)
defauts:
  - geste: 4 | ecran.vu: 5 | cible: Je pars de zéro Aucune note : une batterie, une Acid 303 et un synthé attendent les tiennes. | geste.type: touche
    attendu: « Quand je pars de zéro, je trouve une batterie, une Acid 303 et un synthé prêts » | obtenu: pas de piste Acid 303
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: oui: ecran 258 | banc?: non | promesse: partir-de-zero
  - geste: 24 | ecran.vu: 25 | cible: Kick 2 | geste.type: touche
    attendu: « Le pad porte le nom du son choisi (Kick 2 Gabber), sans doublon » | obtenu: deux pads « Kick 2 », la ligne de la grille dit encore « Kick »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 35 | cible: Tous les pads | geste.type: glisse
    attendu: « En glissant sur une rangée, j'allume toutes les cases parcourues » | obtenu: aucune case allumée, il faut toucher pas à pas
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 120 | ecran.vu: 121 | cible: Montée avant · 8 mes. | geste.type: touche
    attendu: « Montée avant ajoute 8 mesures de montée avant la partie » | obtenu: « Fait » mais ni partie ni mesures en plus, seulement une courbe « Live : Montée » sur l'intro
    symptome: incompris | gravite: contourne-en-15-gestes | revu: non | banc?: non | promesse: -
  - geste: 121 | ecran.vu: 122 | cible: Énergie | geste.type: touche
    attendu: « Changer l'énergie me dit qu'une variante est créée et où elle se trouve » | obtenu: partie « D · Drop 1 + » créée sans le dire
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 142 | ecran.vu: 143 | cible: Renommer | geste.type: touche
    attendu: « Le message Fait ne déplace pas les boutons sous mon doigt » | obtenu: la feuille descend, le toucher tombe à côté (aussi #119, et liste d'effets #206)
    symptome: rien | gravite: finition | revu: oui: ecran 145 | banc?: non | promesse: -
  - geste: 151 | ecran.vu: 152 | cible: Monter | geste.type: touche
    attendu: « Je peux monter une partie de plusieurs places sans rouvrir le menu » | obtenu: le menu se ferme à chaque déplacement, 3 places = environ 9 gestes
    symptome: lent | gravite: contourne-en-9-gestes | revu: oui: ecran 155 | banc?: non | promesse: -
  - geste: 187 | ecran.vu: 188 | cible: icône → | geste.type: touche
    attendu: « La flèche des onglets montre les onglets suivants » | obtenu: rien ne bouge, il faut glisser la rangée
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 231 | ecran.vu: 232 | cible: Live : Montée | geste.type: touche
    attendu: « La courbe de Coupure enregistrée sur l'Acid 303 apparaît dans Courbes » | obtenu: le mixeur dit « 3 réglages bougent tout seuls », mais Courbes ne la montre pas
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 133 | ecran.vu: 134 | cible: × 16 | geste.type: touche
    attendu: « Chaque partie affiche sa longueur de la même façon, et les boutons −/+ marchent » | obtenu: « × 16 » à côté de « 32 mes. », −/+ grisés sans explication
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
