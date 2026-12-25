code testé : af000d4551fa0cbb99f325d8fe51dc77c1116bc0
joué par : sous-agent neuf

siege: controle/c53/a | profil: débutant | lang: fr | device: téléphone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 (atteint, écran 13), chap3 (atteint, écran 79), bravo (atteint, écran 159)
promesse: id=- | texte: « Encore 1 note en pointillé, plus bas ↓ Touche ici » | ecran: 96 | tenue: oui | pourquoi: la note cachée plus bas est apparue
promesse: id=- | texte: « touche les 3 notes de la mesure 4 » | ecran: 77 | tenue: non | pourquoi: une seule note restait à toucher
promesse: id=- | texte: « Ensuite, choisis l'appli pour l'envoyer. » | ecran: 156 | tenue: oui | pourquoi: la liste WhatsApp, Messages, Gmail… est venue
hesitations:
  - ecran: 77 | cherchais: les 2 autres notes de la mesure 4 | regarde: la grille ; je les croyais cachées sous le panneau du tuto
  - ecran: 106 | cherchais: comment écouter l'Intro | regarde: le gros bouton orange « Écouter ton résultat », qui joue autre chose
  - ecran: 127 | cherchais: le bouton « + C · Couplet », passé derrière le panneau après ma 1re touche | regarde: « Y aller », qui réduit le panneau (1 geste)
abandon: jamais
incidents-banc:
  - geste: 1, 5-6, 75-76 | attente: 0 | vu: ma faute, pas le banc : deux appels envoyés dans la même réponse, sans lire l'écran entre les deux ; sans effet visible
  - geste: - | attente: 0 | vu: hors human-act.py : cat de la fiche, lecture de 11 captures et du rapport.md du siège, écriture du rapport ; n° de geste = écran − 1, déduits
defauts:
  - geste: 148 | ecran.vu: 149 | cible: Glisse vers le bas le curseur entouré : « Accords ». | geste.type: glisse
    attendu: « Accords » baissé (−2), la consigne passe à « Mélodie » | obtenu: elle redemande « Accords », même après 2 s et « Lire » ; « Mélodie » n'arrive qu'après « Y aller »
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 150 | banc?: non | promesse: -
  - geste: 147 | ecran.vu: 148 | cible: Sous le curseur, « Normal » devient « −1 ». | geste.type: touche
    attendu: voir la valeur sous le curseur entouré pendant que je le baisse | obtenu: le bas des curseurs est hors de vue, aucune valeur visible (image 148)
    symptome: cache
    gravite: finition | revu: oui: ecran 150 | banc?: non | promesse: -
  - geste: 106 | ecran.vu: 107 | cible: bouton « Écouter ton résultat » | geste.type: touche
    attendu: l'étape dit « Écoute l'Intro », le gros bouton la joue | obtenu: « Refrain en boucle », et l'étape est cochée quand même ; l'Intro est sous « Écouter l'exemple »
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 107 | banc?: non | promesse: -
  - geste: 76 | ecran.vu: 77 | cible: touche les 3 notes de la mesure 4, puis « Copier » encore. | geste.type: touche
    attendu: 3 notes en pointillé | obtenu: une seule, et le bandeau dit « Encore 1 note » : les deux textes se contredisent
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 78 | banc?: non | promesse: -
  - geste: 83 | ecran.vu: 84 | cible: « …tout l'accord se p… » | geste.type: touche
    attendu: la consigne entière | obtenu: phrase coupée au milieu d'un mot, il faut toucher « Lire » (image 84)
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 104 | cible: bouton « Écouter mon morceau » | geste.type: touche
    attendu: le nom entier du bouton | obtenu: « Écouter mon morc… » (image 104)
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 142 | ecran.vu: 143 | cible: Écoute la réverbe : la caisse claire et la boucle, d'abord sans, puis avec. | geste.type: touche
    attendu: qu'on m'explique « réverbe » | obtenu: seul « Boucle » est expliqué ; « Pourquoi ? » répète « réverbe » sans dire ce que c'est
    symptome: incompris
    gravite: finition | revu: oui: ecran 144 | banc?: non | promesse: -
chapitres :
  - 1 La vitesse et la couleur du morceau : compris ; les deux boutons à toucher sont entourés
  - 2 Le boom et le bap : hésitation (écran 15, deux consignes à la fois) ; charley long, 20 cases une par une, l'astuce « glisse le doigt » vient après ; haut du bandeau coupé (image 25)
  - 3 La basse : hésitation (« 3 notes » annoncées, une seule à toucher)
  - 4 La boucle : compris, malgré la consigne coupée
  - 5 La mélodie : compris ; bien guidé vers la note hors de vue
  - 6 Ta première partie : le Refrain : compris
  - 7 Comprendre les parties : hésitation (bouton orange) ; « shaker », « scratchait », « DJ » pas expliqués (écrans 112-113)
  - 8 Construis tes parties : compris ; un bouton fait tout et dit ce qu'il a mis dedans
  - 9 Range tes parties : hésitation courte (écran 127), puis très clair (« Encore : … ») ; à la fin, « Écoute ton morceau » mais le bouton dit « Arrêter » (écran 137)
  - 10 Les transitions : compris ; la croix rouge montre la case à effacer
  - 11 Les effets : hésitation (« réverbe » inconnu)
  - 12 Le mix : les volumes : hésitation (consigne restée sur « Accords » alors que c'était fait)
  - 13 Exporte ton morceau : compris ; partagé en M4A, puis « Bravo, ton morceau est fini ! »
