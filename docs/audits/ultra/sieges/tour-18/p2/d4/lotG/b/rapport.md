code testé : b0f115eec75472a1fd74afb7fd573e57f4a5181c
joué par : sous-agent neuf
siege: b | profil: t182-Gb | lang: fr | device: phone | font: 100 | mode: pro
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P083 | texte: « D'autres sons pour le même pad, selon la force du coup : les coups doux gardent le son du pad, les coups forts en jouent un autre. La batterie sonne plus vivante. » | ecran: 39 | tenue: oui | pourquoi: j'ai ajouté Rim, il joue « dès 62 % », le seuil se règle et se retire ; je n'ai pas jugé à l'oreille si c'est « plus vivant »
perdu:
  - geste: #14 | ecran: 14 « Changer le son » | je voulais: mettre un son à moi sur le pad | j'ai touché: appui long sur le pad Zap | attendu: un choix « importer / micro » | obtenu: des sons et des packs de l'appli, pas d'import, même en descendant | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #33 | ecran: 33 Son du pad (bas de page) | je voulais: ajouter un second son pour les frappes fortes | j'ai touché: glisse vers le bas, puis remontée | attendu: la couche avec les réglages du son | obtenu: enveloppe et découpe ; la couche est dans « Réglages du pad », plus haut | gestes pour m'en sortir: 5 | genre: trop de pas
  - geste: #57 | ecran: 57 Notes, bande des pistes | je voulais: voir la suite des pistes | j'ai touché: image → @ 577,187 | attendu: la bande avance | obtenu: rien, il faut glisser | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Sons, Batterie : 2
  - Tempo : 3
  - Tous les pads : 9
  - Changer le son : 14
  - Son du pad : 18
  - Effets du pad : 19
  - Importer (sélecteur de fichier) : 23
  - Enregistrement micro : 24
  - Régler le son (début, fin, hauteur) : 27
  - Réglages du pad et Couches : 37
  - Aide « Couches » : 39
  - Clavier : 52
  - Notes : 54
  - Ajouter une piste : 59
  - Mix : 71
  - Voir ses sons : 73
maladresses:
  - geste: #14 | mauvais bouton : appui long sur le pad pour importer, puis fermeture par ✕ | aidé : retour immédiat, rien de changé
  - geste: #46 | touché « Retirer » de la couche, juste à côté du pourcentage | aidé à moitié : la couche part sans un mot et sans Annuler dans le panneau ; il faut fermer, puis « Annuler » la rend (revue à #50 avec Rim dès 62 %)
  - geste: #71 | parti dans Mix en pleine lecture depuis les Notes | aidé : la musique continue, et mes 6 notes d'accords sont là au retour (#75)
fonctions:
  - fonction: RYT-033 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #19 | pourquoi: « Effets du pad » s'ouvre au nom du pad 16, après deux défilements ; avec « Petite pièce » choisie, il dit pourtant « 0 sur 8 » effets en place
  - fonction: RYT-039 | trouvee: seul | gestes: 13 | marche: oui | facile: 3 | faite: 4 | preuve: #45 | pourquoi: couche Rim ajoutée, seuil passé de 79 à 62 %, retirée (#46) puis rendue ; cherchée d'abord au mauvais endroit, liste des sons ouverte sous le bord de l'écran
  - fonction: RYT-041 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #52 | pourquoi: une piste clavier s'ouvre avec mon son et les touches sonnent (#53) ; la piste s'appelle « Synthé »
  - fonction: RYT-042 | trouvee: seul | gestes: 6 | marche: pas jugé | facile: 3 | faite: - | preuve: #23 | pourquoi: « Importer » ouvre bien le sélecteur, mais le banc n'a pas de fichier à donner ; j'ai fait mon son au micro à la place
  - fonction: RYT-047 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 5 | preuve: #30 | pourquoi: début à 0,37 s, fin à 1,05 s, durée affichée 0,68 s, partie gardée visible sur l'onde ; Annuler et Rétablir marchent (#31, #32)
  - fonction: RYT-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #8 | pourquoi: toucher Caisse la fait sonner et le titre passe à « PAS : CAISSE »
creation: finie | ce que j'ai fait: mon son pris au micro sur le pad 16, raccourci à 0,68 s, doublé par Rim dès 62 %, un coup à 100 % au pas 8, et deux notes du même son au clavier (mi pas 1, do pas 9)
note-navigation: 4 | meilleur ecran: Notes (un toucher pose un accord entier) | pire ecran: Réglages du pad (longue feuille, couches tout en bas) | phrase: « Ça va vite et rien ne se perd, mais les réglages d'un pad sont rangés à trois endroits. »
abandon: jamais
incidents-banc:
  - geste: #23 | attente: 0 | vu: le sélecteur de fichier s'ouvre sans rien à choisir (famille fichier) ; import non jugé
  - geste: #4 et #5 | attente: 0 | vu: faute du testeur, pas du banc : deux gestes envoyés dans la même réponse, sans lire l'écran entre les deux ; sans effet visible, un geste à la fois ensuite
  - geste: #6 à #11 | attente: 0 | vu: le projet du départ avait déjà grosse caisse, caisse claire et charleston comme demandé ; je n'ai fait que régler le tempo et retirer un charley ouvert en trop, donc le but « rythme » ne prouve pas que je sais le poser
  - geste: fin | attente: 0 | vu: verdict du banc, mission boucle-imposee réussie (rythme, basse et accords comme la fiche), 81 gestes sur 120
  - geste: aucun | attente: 0 | vu: outils utilisés hors human-act.py : lecture du brief et des consignes, de mes images et de mes propres fichiers du siège (ls, cat), écriture de ce rapport ; deux de ces commandes sont parties en même temps qu'un geste (#54, #72)
defauts:
  - geste: #83 | ecran.vu: 82 | cible: image → @ 577,184 | geste.type: touche
    attendu: la bande des pistes avance | obtenu: rien ne bouge, la flèche n'est qu'un dessin
    symptome: rien
    gravite: contourne-en-1-gestes | revu: oui: ecran 83 (déjà vu à #57) | banc?: non | promesse: -
  - geste: #46 | ecran.vu: 45 | cible: texte « Retirer » @ 511,1032 | geste.type: touche
    attendu: un mot qui confirme, ou un « Annuler » dans le panneau | obtenu: la couche et son réglage disparaissent sans message ; il faut fermer le panneau pour annuler
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #48 | ecran.vu: 47 | cible: icône ↶ « Annuler » @ 147,1062 | geste.type: touche
    attendu: savoir ce qui revient (la couche Rim) | obtenu: « Annulé : la batterie », le même message que pour le rognage à #31 ; j'ai dû rouvrir le panneau pour vérifier
    symptome: incompris
    gravite: finition | revu: oui: ecran 31 | banc?: non | promesse: -
  - geste: #20 | ecran.vu: 20 | cible: texte « Effets en place : 0 sur 8 » @ 171,123 | geste.type: touche
    attendu: que l'ambiance choisie compte comme un effet, ou qu'on m'explique | obtenu: « Petite pièce » choisie et Espace à 25 %, mais « 0 sur 8 »
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #52 | ecran.vu: 52 | cible: bouton « Synthé Micro 05:13:03 » ⋮ @ 340,186 | geste.type: touche
    attendu: une piste au nom de mon son | obtenu: elle s'appelle « Synthé », et seulement « Synthé » dans le Mix, sans mon son
    symptome: incompris
    gravite: finition | revu: oui: ecran 71 | banc?: non | promesse: -
