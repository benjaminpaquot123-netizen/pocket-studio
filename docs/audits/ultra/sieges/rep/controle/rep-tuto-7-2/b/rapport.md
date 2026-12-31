code testé : 0a0ae6b56707b4141266d2cb89b91d6abb52aa0a
joué par : sous-agent neuf
siege: b | profil: - | lang: fr | device: téléphone debout | font: 100 | mode: pro
mission: tuto-pro (tuto Boom bap, 14 chapitres) | buts: reussie (mesures.json : 38 étapes, 14 chapitres entiers sur 14, Bravo) ; 154 gestes sur 300

chapitre 1, Le tempo et la tonalité : joué (exemple passé) ; compris du premier coup ; écrans 1-11
chapitre 2, La batterie : joué (écoute de l'étape 9 passée) ; hésitation (étape 6 : quels coups de caisse restent à décaler, et de combien) ; écrans 12-71. Écran 22 : panneau déplié tout seul par-dessus la grille, 1 geste de plus (relevé seul, image non regardée)
chapitre 3, La basse : joué ; compris du premier coup ; écrans 72-81. La consigne de l'étape 2 décrit déjà les mesures 2 à 4 et les « Copier », mais l'étape est réussie après la mesure 1
chapitre 4, La boucle : joué ; compris du premier coup ; écrans 82-89
chapitre 5, La mélodie : joué ; compris du premier coup ; écrans 90-96
chapitre 6, Ta première partie : le Refrain : joué (écoute passée) ; compris du premier coup ; écrans 97-99
chapitre 7, Comprendre les parties : joué (écoutes passées avec « Suivant ») ; compris du premier coup ; écrans 100-106
chapitre 8, Construis tes parties : joué (boutons « Créer la partie » du tuto) ; compris du premier coup ; écrans 107-110
chapitre 9, Range tes parties : étape 1 jouée à la main, étape 2 faite avec le bouton « Donner les durées conseillées » que la consigne propose (réglage à la main non essayé) ; compris du premier coup ; écrans 111-122
chapitre 10, Les transitions : joué ; compris du premier coup ; écrans 123-125
chapitre 11, Les effets : joué ; hésitation (étape 2 : après le Kick, le panneau replié n'a pas changé) ; écrans 126-139. « Garde-le léger » ne dit pas quel réglage ; l'effet arrive avec « Mélange 100 % » et je l'ai laissé ainsi, l'étape est réussie
chapitre 12, Le mix : joué ; compris du premier coup ; écrans 140-146
chapitre 13, Le mastering : joué ; compris du premier coup ; écrans 147-148
chapitre 14, Exporte ton morceau : joué, export M4A et partage simulé compris ; compris du premier coup ; écrans 149-155
Ni « Poser ce qui manque » ni le passage direct au chapitre suivant n'ont servi.

defauts-avant:
  - RT6-4 | pas atteint | ecran: - | ce tuto n'a ni Drop ni courbe à dessiner ; courbe trop courte non essayée
  - RT6-5 | pas atteint | ecran: - | aucune étape de courbe à dessiner
  - RT6-6 | pas atteint | ecran: - | ni « Aller dans la partie » ni « Mettre « Drop » dans le morceau » dans ce tuto
  - RT6-7a | corrigé | ecran: 112-120 | les 8 parties ajoutées à la suite ; les trois boutons « + » restent à la même place, aucun défilement ; le panneau replié liste ce qui reste (« Encore : … »)
  - RT6-7b | pas atteint | ecran: - | aucune étape « Résonance » après « Coupure ». Cas voisin seulement : chapitre 12, écran 142, le panneau replié passe bien de « Accords » à « Mélodie » ; 1 geste pour amener ce curseur
  - RT7-2 | pas atteint | ecran: 108, 110 | après « Créer la partie « Intro » » puis « Couplet », le panneau reste déplié et l'étape est déjà réussie ; le cas « replié avec quelque chose à faire » ne s'est pas présenté

Bravo : oui (écran 155)

oeil-neuf: q1 | ecran: 155 | image: 155 | Semblent touchables : Écouter mon morceau, Recommencer, Fermer, Chapitres, le chevron, Créer le fichier du morceau, la barre du haut et celle du bas ; le relevé les donne tous comme boutons, icônes ou onglets (non touchés un par un). Rien de trompeur vu ; « Rétablir » est bien grisé
oeil-neuf: q6 | ecran: 155 | image: 155 | Preuve claire : « Bravo, ton morceau est fini ! », barre verte pleine, nom du fichier et dossier affichés. Suite claire : écouter, recommencer ou fermer
oeil-neuf: q9 | ecran: 155 | image: 155 | Aucun chevauchement gênant ; la ligne « −11,1 LUFS intégrés… » est coupée par le haut du panneau du tuto (zone qui défile)

hesitations:
  - ecran: 52 | cherchais: quels coups de caisse étaient déjà décalés et combien il en restait | regarde: la grille, la feuille du coup, le panneau replié
  - ecran: 134 | cherchais: si le Kick était compté et comment ouvrir la Caisse | regarde: le panneau replié, resté sur le même texte
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: écart du testeur : `regarde` et `regarde image` envoyés dans le même bloc (écran 1), et les deux fichiers de consignes lus en parallèle
  - geste: 74 | attente: 0 | vu: écart du testeur : `touche 110 639` et `regarde image` dans le même bloc (écran 75), un seul geste joué
  - geste: 127 | attente: 0 | vu: écart du testeur : `glisse` et `regarde image` dans le même bloc (écran 128), un seul geste joué
  - geste: 154 | attente: 0 | vu: écart du testeur : `fin` et la lecture de rapport.md dans le même bloc
  - aucun incident du banc lui-même
defauts:
  - geste: 51 | ecran.vu: 52 | cible: Décalage du coup | geste.type: glisse
    attendu: savoir quel décalage viser, quels coups sont faits et combien il en reste | obtenu: ni cible dans la feuille, ni compteur, ni repère des coups faits (vu aussi écrans 55, 56, 59)
    symptome: incompris
    gravite: finition | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: 133 | ecran.vu: 134 | cible: À toi : dans Mix, mets l'effet « Bitcrusher » (…) sur le pad « Kick », puis sur le pad « Caisse ». | geste.type: touche
    attendu: après le Kick, lire « encore : Caisse » panneau replié | obtenu: texte inchangé ; il faut déplier puis « Y aller », qui ouvre bien la Caisse
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 104 | cible: Suivant | geste.type: touche
    attendu: passer à l'étape 5 directement, comme aux étapes 2 et 3 | obtenu: « Bravo, c'est réussi ! » avec « Exemple passé sans l'écouter », puis un geste de plus
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 127 | ecran.vu: 128 | cible: Envoi réverbe | geste.type: glisse
    attendu: le curseur réglé reste entier sous le doigt | obtenu: à la réussite, la feuille descend de 42 px : curseur coupé en deux en bas, et la bulle « Bravo » couvre le titre
    symptome: cache
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 147 | vu: « Auto (style) » dans la consigne | attendu: « Auto (Boom bap) », le nom écrit sur le bouton
