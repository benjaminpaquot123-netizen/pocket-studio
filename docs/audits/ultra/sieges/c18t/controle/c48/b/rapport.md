code testé : 68c6c553808aa9151514ca36d64392e74256da27
joué par : sous-agent neuf

siege: controle/c48/b | profil: débutant | lang: fr | device: téléphone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 oui (écran 31, avec l'étape 2 passée sans être validée ; entier à l'écran 162), chap3 oui (écran 78), bravo oui (écran 162)
promesse: id=p1 | texte: « Montre-moi » y écrit la ligne : regarde ses 13 notes se poser. | ecran: 34 | tenue: non | pourquoi: les notes se montrent un instant puis disparaissent, l'étape reste à faire (écrans 38, 43, 49, 138)
promesse: id=p2 | texte: Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera. | ecran: 26 | tenue: oui | pourquoi: l'écran 126 liste les 2 étapes passées et chacune se touche pour y aller
hesitations:
  - ecran: 8 | cherchais: comment régler sur 120 un tempo déjà à 120 | regarde: le bouton 120, Montre-moi, + et −, les chiffres
  - ecran: 35 | cherchais: le bouton « Montre-moi » annoncé par la consigne | regarde: le bandeau replié, qui n'offre que « Lire »
  - ecran: 40 | cherchais: ce que veut dire « À revoir : notes : 13, accents : 4, slides : 4 » | regarde: la grille, sans voir que les cases bordées de jaune étaient à toucher
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 150 | vu: au premier regarde, « Le banc démarre encore », puis écran 1 normal
  - geste: 0 | attente: 0 | vu: écran 1, le texte donne « Télécharger le kit Acid house » là où l'image montre une ligne d'explication
  - geste: 84 | attente: 0 | vu: écrans 81 à 86, le texte place deux lignes à la même hauteur, l'image de l'écran 85 est normale
  - geste: 0 | attente: 0 | vu: numéros : le geste N donne l'écran N+1 (vérifié à la fin dans journal.txt du siège) ; mesures.json lu aussi à la fin. Hors human-act.py : cat de la fiche, un sleep au démarrage, ouverture des images, écriture de ce rapport ; pas de script
defauts:
  - geste: 7 | ecran.vu: 8 | cible: À toi : règle le tempo sur 120 BPM. « Y aller » ouvre la fiche Tempo. | geste.type: touche
    attendu: 120 affiché = étape réussie | obtenu: jamais validée à 120 (bouton, + et −, chiffres, retour de 90 à 120) ; validée dès que je mets 130, valeur vue par hasard dans « Montre-moi » (écran 157)
    symptome: texte-faux | gravite: contourne-en-30-gestes | revu: oui: ecran 131 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: À toi : la 303 a son propre écran. « Y aller » l'ouvre et « Montre-moi » y écrit la ligne : regarde ses 13 notes se poser. | geste.type: touche
    attendu: la ligne reste écrite et l'étape est réussie | obtenu: la bonne ligne se montre puis s'efface, 4 fois sur 4 (dont une que j'ai arrêtée) ; il faut toucher soi-même les cases bordées de jaune, ce que rien ne dit
    symptome: texte-faux | gravite: contourne-en-17-gestes | revu: oui: ecran 138 | banc?: non | promesse: p1
  - geste: 39 | ecran.vu: 40 | cible: Écris-moi une ligne | geste.type: touche
    attendu: le bouton entouré par « Je le fais » fait réussir l'étape | obtenu: il écrit une autre ligne, aussitôt refusée : « Ta ligne 303 n'est pas encore celle demandée »
    symptome: perdu | gravite: contourne-en-14-gestes | revu: oui: ecran 45 | banc?: non | promesse: -
  - geste: 39 | ecran.vu: 40 | cible: Ta ligne 303 n'est pas encore celle demandée. À revoir : notes : 13, accents : 4, slides : 4. | geste.type: touche
    attendu: savoir quoi toucher | obtenu: des chiffres sans dire que c'est ce qui reste, ni de toucher les cases jaunes ; « accents » et « slides » jamais expliqués
    symptome: incompris | gravite: finition | revu: oui: ecran 134 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: Sans ça, ton morceau reste trop lent pour danser. Touche encore « Suivant » pour la passer quand même. | geste.type: touche
    attendu: un message qui dit ce qui manque | obtenu: « trop lent » alors que l'écran affiche les 120 demandés
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 35 | cible: Lire | geste.type: touche
    attendu: « Montre-moi » visible après « Y aller » | obtenu: le bandeau se replie, il faut le rouvrir pour le trouver
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 135 | banc?: non | promesse: -
  - geste: 116 | ecran.vu: 117 | cible: • Break : un moment plus calme, le kick et la basse se taisent. | geste.type: touche
    attendu: des explications qui vont ensemble | obtenu: la consigne fait écouter la 303 dans le Break, et la 303 est dite « une petite machine à basse »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 104 | cible: Écouter mon morceau | geste.type: touche
    attendu: entendre tout le morceau | obtenu: l'écran affiche « Fin en boucle mesure 1/1 », la dernière partie seule
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 79 | ecran.vu: 80 | cible: Écouter mon morceau | geste.type: touche
    attendu: le texte du bouton entier | obtenu: à l'image, « Écouter mon morc… »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 7 | vu: 120 BPM | attendu: 130 BPM (la seule valeur que j'ai vue acceptée)
  - ecran: 121 | vu: −14 LUFS | attendu: des mots simples

chapitres :
1. La vitesse et la couleur du morceau : bloqué sur le tempo (120 demandé, 130 attendu), réussi seulement à la fin ; la gamme en La, compris.
2. La 303 d'abord : bloqué au premier passage, réussi au retour en touchant les cases jaunes, découvertes par essai ; « Montre-moi » n'aide pas.
3. La boîte à rythmes : compris ; cases en pointillé et compte de ce qui reste, très clair.
4. Ta première partie : le Drop : compris, un seul bouton.
5. Comprendre les parties : compris, mais répétitif ; « filtre » pas expliqué.
6. Construis tes parties : compris, très facile.
7. Range tes parties : compris ; petite hésitation, boutons cachés sous le panneau jusqu'à « Y aller ».
8. Les boutons qui tournent : compris, mais on ne tourne aucun bouton malgré le titre.
9. Exporte ton morceau : compris ; « −14 LUFS » incompris. Fin au geste 161 (143 au compte du banc) sur 250.
