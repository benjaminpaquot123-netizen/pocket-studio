# Siège de contrôle n11 : tuto Acid house, débutant, Facile
code testé : 5501010f0936ab0dc505f059a8c734916b207ff3
joué par : sous-agent neuf, sans lecture du code
siege: n11 | profil: phone | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto Acid house, Facile, chapitres 1 à 9 | buts: finir chaque chapitre avec les seules consignes à l'écran ; vérifier trois phrases d'acceptation

chapitres:
  - 1 : fini (écran 17), à la main
  - 2 : fini (écrans 26, 33, 40), par « Montre-moi », puis après « Annuler » par « Écris-moi une ligne »
  - 3 : fini (écran 75), Kick, Clap, Rim et Charley ouvert à la main (49, 52, 66, 71), Charley par « Remplir » (56)
  - 4 : fini (écran 77)
  - 5 : fini (écran 91), écoutes seulement ; exemples 1 à 4 pas écoutés jusqu'au bout, le chapitre passe quand même « Fait »
  - 6 : fini (écran 102)
  - 7 : fini (écran 116), six parties rangées à la main
  - 8 : fini (écran 119), écoute seulement
  - 9 : fini (écran 130), partage M4A, « Tuto fini : bravo ! »
Coche : aucune étape vue cochée avant d'être faite ; aucune étape faite restée non cochée (sauf défaut 1, où l'appli retire elle-même ce qu'elle a posé).

promesse: id=ch1-tempo | texte: Le chapitre 1 demande un tempo et valide ce tempo-là. | ecran: 12 | tenue: oui | pourquoi: demande 130 (6), 130 tapé, « Réussi » (12)
promesse: id=ch2-montre-moi | texte: Ce que Montre-moi pose reste posé et valide l'étape. | ecran: 26 | tenue: oui | pourquoi: à la ligne 303, 13 notes posées, « chapitre fini », toujours là 15 s après (28, 29) ; pas vrai aux chapitres 3 et 6 (défaut 1)
promesse: id=ch2-bouton | texte: La ligne écrite par le bouton que le tuto entoure valide l'étape. | ecran: 33 | tenue: oui | pourquoi: « Écris-moi une ligne » donne « Fait » (33, 40) ; mais le cadre jaune entoure la grille, pas ce bouton

hesitations:
  - ecran: 23 | cherchais: le bouton à toucher | regarde: le cadre jaune autour de toute la grille ; la consigne ne nomme pas « Écris-moi une ligne »
  - ecran: 37 | cherchais: ce que je dois corriger | regarde: « notes : 13, accents : 4, slides : 4, cases à vider : 5 10 »
perdu: aucun
abandon: jamais
incidents-banc: aucun

defauts: (son jamais jugé : moteur du banc)
  - 1 | moyen | geste: #59, #98 | ecran.vu: 60, 99 | cible: « Montre-moi » | geste.type: touche
    attendu: comme au chapitre 2, ce qui est montré reste et valide | obtenu: Rim (59) et Break (98) apparaissent, puis « Voilà. Je remets comme avant… » les enlève ; étape à refaire. C'est annoncé à l'écran, donc peut-être voulu, mais le même bouton a deux effets
    symptome: incompris | gravite: contourne-en-1-à-4-gestes | revu: oui: écran 99 | banc?: non | promesse: ch2-montre-moi
  - 2 | moyen | geste: #35 | ecran.vu: 35, 37 | cible: « Écris-moi une ligne » | geste.type: touche
    attendu: un chapitre « Fait » le reste, ou un message simple | obtenu: un second appui écrit une autre ligne, le chapitre n'est plus fait, avec « À revoir : notes : 13, accents : 4, slides : 4, cases à vider : 5 10 » en vert
    symptome: incompris | gravite: contourne-en-1-gestes (40) | revu: non | banc?: non | promesse: ch2-bouton
  - 3 | mineur | ecran.vu: 23, 39 | attendu: le cadre jaune autour du bouton à toucher | obtenu: il entoure toute la grille « Ligne de basse »
    symptome: incompris | gravite: finition | revu: oui: écran 39 | banc?: non | promesse: ch2-bouton
  - 4 | mineur | ecran.vu: 78 | attendu: « Écouter mon morceau » en entier | obtenu: « Écouter mon morc… »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - 5 | mineur | ecran.vu: 76, 92, 115 | attendu: un seul compteur d'étape | obtenu: « Étape 1/1 · 1/2 », « Étape 2/2 · 1/2 » : le second chiffre n'est pas expliqué
    symptome: incompris | gravite: finition | revu: oui: écran 115 | banc?: non | promesse: -
  - 6 | mineur | ecran.vu: 62 | cible: « Je le fais » | attendu: un effet clair | obtenu: seulement un cadre ; le bouton reste affiché pendant que je pose les cases
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - 7 | mineur | ecran.vu: 18, 20, 41, 72, 80, 85, 87, 89, 117 | attendu: une explication donnée une fois | obtenu: « 909, 808, 707, 303 : des machines… » revient à chaque fois et allonge la consigne
    symptome: incompris | gravite: finition | revu: oui: écran 117 | banc?: non | promesse: -
  - 8 | mineur | ecran.vu: 117 | attendu: des explications d'accord entre elles | obtenu: on demande d'écouter la 303 (« petite machine à basse ») dans le Break, défini juste dessous par « le kick et la basse se taisent »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - 9 | mineur | ecran.vu: 94 | attendu: un panneau à la taille du texte | obtenu: grand vide dans le panneau de réussite
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -

defauts-avant:
  - phrase 1 (tempo du chapitre 1) | corrigé | ecran: 12 | demande 130 et accepte 130
  - phrase 2 (Montre-moi, ligne 303 du chapitre 2) | corrigé | ecran: 26, 28, 29 | les 13 notes restent, chapitre fini ; ailleurs, voir défaut 1
  - phrase 3 (ligne écrite par le bouton) | corrigé | ecran: 33, 40 | la ligne est acceptée ; réserves : défauts 2 et 3

bloqués : 0
graves neufs : 0
