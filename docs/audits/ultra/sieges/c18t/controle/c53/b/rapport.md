code testé : af000d4551fa0cbb99f325d8fe51dc77c1116bc0
joué par : sous-agent neuf

siege: controle/c53/b | profil: débutant | lang: fr | device: téléphone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 oui, mais seulement à l'écran 136 (étape tempo passée au premier tour) ; chap3 oui (écran 78) ; bravo non
verdict du banc: partielle (25 étapes, 8 chapitres entiers sur 9, sans Bravo) ; c'est aussi ce que j'ai vu
promesse: id=tempo | texte: « À toi : règle le tempo sur 120 BPM. « Y aller » ouvre la fiche Tempo. » | ecran: 24 | tenue: non | pourquoi: à 120 rien ne se valide ; à 130 l'étape passe
promesse: id=ligne303 | texte: « « Montre-moi » y écrit la ligne : regarde ses 13 notes se poser. » | ecran: 35 | tenue: non | pourquoi: la ligne s'affiche puis s'efface, l'étape reste à faire
promesse: id=rappel | texte: « Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera. » | ecran: 25 | tenue: oui | pourquoi: la fin liste les 2 étapes et y mène d'une touche (écran 126)
hesitations:
  - ecran: 24 | cherchais: pourquoi « trop lent » alors que je suis à 120 comme demandé | regarde: la consigne, puis le tempo en haut
  - ecran: 41 | cherchais: ce que veulent dire « notes : 12, accents : 5, slides : 3 » | regarde: la grille, sans modèle à comparer
  - ecran: 49 | cherchais: comment vider une case | regarde: la phrase d'aide sous la grille
abandon: ecran 159 | parce que la ligne 303 demandée ne reste jamais et je ne sais pas vider une case (tout le reste du tuto est fait)
incidents-banc:
  - geste: 19 à 21 | attente: 0 | vu: ma faute : touches 1, 2, 0 envoyées dans un même bloc
  - geste: 83 et 84 | attente: 0 | vu: ma faute : écoute et attente envoyées dans un même bloc
  - geste: 1, 7, 37, 61, 85, 141, 153 | attente: 0 | vu: images ouvertes avec l'outil Read, parfois dans le même bloc qu'un autre appel ; après `fin`, relu mes écrans avec `cat` pour copier les textes
  - aucun gel, aucun autre siège
defauts:
  - geste: 130 | ecran.vu: 129 | cible: bouton « 120 » @ 250,678 | geste.type: touche
    attendu: tempo à 120 comme demandé, donc étape réussie | obtenu: 120 affiché, étape toujours à faire ; elle passe à 130 (écran 136, « Bravo, chapitre fini ! »)
    symptome: texte-faux
    gravite: contourne-en-28-gestes | revu: oui: ecran 131 (déjà vu écrans 8, 12, 22) | banc?: non | promesse: tempo
  - geste: 24 | ecran.vu: 23 | cible: icône « Suivant  » → @ 493,978 | geste.type: touche
    attendu: qu'on me dise ce qui manque | obtenu: « Sans ça, ton morceau reste trop lent pour danser. » alors que j'ai la vitesse demandée ; le bon nombre (130) ne se voit que dans la démo (je n'ai pas déplié « Pourquoi ? »)
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: tempo
  - geste: 155 | ecran.vu: 154 | cible: bouton (œil) «  Montre-moi » @ 433,897 | geste.type: touche
    attendu: la ligne écrite reste et l'étape se valide | obtenu: la bonne ligne s'affiche, puis mes notes reviennent (écran 156) ; « Arrêter » l'efface aussi (écran 159)
    symptome: texte-faux
    gravite: mission-impossible | revu: oui: ecran 43 et ecran 159 | banc?: non | promesse: ligne303
  - geste: 39 | ecran.vu: 38 | cible: bouton (étincelles) « Écris-moi une ligne » @ 294,348 | geste.type: touche
    attendu: la ligne du tuto, car « Je le fais » entoure ce bouton | obtenu: une autre ligne, refusée : « Ta ligne 303 n'est pas encore celle demandée. »
    symptome: perdu
    gravite: mission-impossible | revu: oui: ecran 45 | banc?: non | promesse: ligne303
  - geste: 153 | ecran.vu: 152 | cible: bouton « La » @ 325,577 | geste.type: touche
    attendu: vider la case 5, comme demandé (« cases à vider : 5 10 ») | obtenu: 13 touches en tout font le tour des notes sans donner « – » ; l'appui long change la force ; l'aide ne dit pas comment vider (je n'ai pas fouillé plus bas que la grille)
    symptome: incompris
    gravite: mission-impossible | revu: oui: ecran 49 et ecrans 142 à 153 | banc?: non | promesse: -
  - geste: 117 | ecran.vu: 116 | cible: texte « • Break : un moment plus calme, le kick et la basse se taisent. » @ 294,723 | geste.type: touche
    attendu: des explications qui s'accordent | obtenu: la basse se tait, mais on me fait écouter la 303, « une petite machine à basse », dans ce même Break
    symptome: incompris
    gravite: finition | revu: oui: ecran 91 et ecran 105 | banc?: non | promesse: -
defauts-avant: (aucun défaut visé donné par la fiche)
chapitres :
  1. La vitesse et la couleur du morceau : bloqué au tempo (120 demandé, 130 attendu), passé, puis réussi à la fin en essayant le 130 aperçu dans la démo ; tonalité très claire
  2. La 303 d'abord : bloqué à l'étape 2/2, jamais réussie, reprise à la fin (dans la partie Intro) sans succès ; beaucoup de mots nouveaux
  3. La boîte à rythmes : compris ; cases en pointillé et « Encore 4 cases » très clairs, le meilleur chapitre
  4. Ta première partie : le Drop : compris, une seule touche
  5. Comprendre les parties : compris, mais que de l'écoute ; « filtre » n'est pas expliqué et la phrase « 909, 808, 707, 303 » revient sans cesse
  6. Construis tes parties : compris, très clair
  7. Range tes parties : compris, la liste « Encore : … » guide très bien
  8. Les boutons qui tournent : compris, mais hésitation : aucun bouton à tourner malgré le titre, juste une écoute
  9. Exporte ton morceau : compris, fichier annoncé dans Musique › BenStudio ; pas de « Bravo » du tuto, il restait 2 étapes, puis 1
