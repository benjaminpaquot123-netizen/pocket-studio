code testé : baf3a4b2a47cd953bb72cf311787ff072d2fb9fb
joué par : sous-agent neuf

siege: c | profil: t182-Jc | lang: fr | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Bravo, c'est réussi ! | ecran: 7 | tenue: oui | pourquoi: chaque étape juste est annoncée aussitôt (« Bravo, c'est réussi ! », « Réussi Étape suivante », ou « Fait » en fin de chapitre : écrans 7, 28, 36, 79, 95, 113, 129), jamais à tort
perdu:
  - geste: #43 | ecran: 43 Sons, Acid 303 | je voulais: écrire la ligne acide case par case, comme le dit la consigne | j'ai touché: bouton (étincelles) « Génère-moi un pattern » @ 294,354 | attendu: que « Y aller » m'ait mis devant la bonne chose à toucher | obtenu: une ligne au hasard, « pas encore celle demandée », à annuler | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #47 | ecran: 47 Sons, Acid 303 | je voulais: voir comment on écrit la ligne | j'ai touché: bouton (œil) « Montre-moi » | attendu: qu'on me montre des cases qu'on touche | obtenu: il ne montre que le bouton du pattern au hasard, puis « Voilà ! À toi maintenant. » | gestes pour m'en sortir: 3 | genre: cul-de-sac
  - geste: #51 | ecran: 51 à 62 Sons, grille de la 303 | je voulais: copier la mesure 1 vers la mesure 2, je la croyais déjà écrite | j'ai touché: texte « Copier → 2 » @ 116,544 | attendu: la mesure 2 se remplit | obtenu: rien, sans un mot : la mesure 1 était vide, ce que je prenais pour des notes était le modèle | gestes pour m'en sortir: 11 | genre: perdu
  - geste: #109 | ecran: 102 à 111 Structure, Parties | je voulais: ajouter « Fin » | j'ai touché: icône « Encore : Fin. Lire » ⌃ @ 294,978 | attendu: un bouton « Fin », ou « Créer la partie « Fin » » comme pour les autres | obtenu: la même consigne ; seul « Montre-moi » laisse voir que Fin = l'Intro rejouée | gestes pour m'en sortir: 3 | genre: introuvable
ecrans-vus:
  - Sons, Batterie (grille) : 1
  - Chapitres (« Tuto de A à Z ») : 37
  - Sons, Acid 303 (grille) : 39
  - Éditeur de pas de la 303 (« PAS 29 ») : 58
  - Structure, Parties : 86
  - Menu d'une partie (« Partie 3 · D · Drop ») : 116
  - Nommer la partie : 117
  - Mix, Courbes : 121
  - Que veux-tu faire bouger ? : 123
  - Courbe de la Coupure 303 : 124
maladresses:
  - geste: #9 | j'ai mis un clap sur une mauvaise case (la 4) | aidé : « 1 coup en trop ici (barré) », la case est barrée, je l'enlève en une touche (#10)
  - geste: #118 | parti par retour au milieu du changement de nom du Drop (« Refrain » choisi, pas validé) | correct : retour à la liste, le nom est resté « Drop », rien de perdu ; aucun message ne le dit
fonctions:
  - fonction: TUT-015 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #35 | pourquoi: toute la batterie en un seul chapitre, cases en pointillé et compteur « Encore N cases » très clairs ; la fin (« Fait ») est discrète et « la ride » s'appelle « Cymbale » sur le pad
  - fonction: TUT-018 | trouvee: seul | gestes: 47 | marche: oui | facile: 1 | faite: 3 | preuve: #78 | pourquoi: ligne, accents et glissés réussis (#78), filtre réussi au chapitre 9 (#128) ; mais 38 gestes pour la ligne, car le modèle ressemble à de vraies notes et l'aide pousse vers un bouton au hasard ; le filtre, lui, est bien expliqué
  - fonction: TUT-027 | trouvee: seul | gestes: 6 | marche: oui | facile: 5 | faite: 4 | preuve: #85 | pourquoi: une touche et la partie s'appelle « A · Groove », vérifiée par le tuto ; « scène » et « partie » disent la même chose
  - fonction: TUT-056 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #114 | pourquoi: crée Intro, Intro 2, Drop, Break, Montée, Drop 2 (nommées, copiées du Groove, contenu expliqué) et donne toutes les durées d'un coup ; mais rien ne dit quoi faire pour « Fin »
  - fonction: TUT-062 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #38 | pourquoi: « Chapitres » puis le chapitre, fait quatre fois en tout (#38, #90, #96, #120) ; le chapitre 12 est caché sous la liste et « il reste l'étape N » est inexact
creation: finie | ce que j'ai fait: la ligne acide de 2 mesures (accents, glissés), devenue la première partie « Groove » ; en plus, les autres parties rangées avec leurs durées et le filtre de la 303 qui s'ouvre puis se ferme sur le Drop
note-navigation: 4 | meilleur ecran: Sons, Batterie avec les cases en pointillé | pire ecran: la grille de la 303 à l'étape « écris la ligne » | phrase: « La batterie, on me tient la main ; la 303, je croyais que c'était déjà écrit. »
abandon: jamais
incidents-banc:
  - geste: #4 | attente: 0 | vu: écart de ma part, pas un incident du banc : deux commandes dans la même réponse (une touche et un « regarde », qui n'a rien changé) ; une seule par réponse ensuite, sauf la dernière : « fin » est parti avec une lecture de rapport.md
  - geste: #129 | attente: 0 | vu: outils hors human-act.py pendant la partie : lecture du brief et des consignes, 5 images de mon dossier ouvertes (écrans 1, 37, 43, 62, 128), notes dans rapport.md
  - geste: #129 | attente: 0 | vu: après « fin » : relu mon journal et mes écrans enregistrés pour les numéros et les lignes citées ; le journal contient aussi des noms internes et des mesures du banc, rien n'en est repris dans ce rapport
  - geste: #129 | attente: 0 | vu: le banc dit « mission partielle, 5 chapitres entiers sur 12, sans Bravo » ; c'est juste : chap1 et chap3 atteints, bravo non (arrêt volontaire vers 128 gestes sur 250, création finie et 5 fonctions jugées)
defauts:
  - geste: #51 | ecran.vu: 62 | cible: texte « Copier → 2 » @ 116,544 | geste.type: touche
    attendu: distinguer d'un coup d'œil les notes à écrire (annoncées « en pointillé ») de celles qui sont écrites
    obtenu: le modèle a un trait jaune plein et le nom de la note, sans pointillé ; je l'ai pris pour une ligne déjà écrite, alors que la batterie montre de vrais pointillés
    symptome: incompris
    gravite: contourne-en-11-gestes | revu: oui: ecran 62 | banc?: non | promesse: -
  - geste: #43 | ecran.vu: 43 | cible: bouton (étincelles) « Génère-moi un pattern » @ 294,354 | geste.type: touche
    attendu: « Y aller » et « Montre-moi » me mènent aux cases, puisque la consigne dit « case par case »
    obtenu: les deux désignent ce bouton, qui écrit une ligne au hasard refusée par le tuto (« À revoir : notes : 21, accents : 9, slides : 6. ») ; la grille reste hors de vue
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: #110 | ecran.vu: 110 | cible: texte « Encore : Fin. » @ 82,594 | geste.type: touche
    attendu: le tuto dit ce qu'est « Fin », ou propose de la créer comme les autres
    obtenu: aucun bouton « Fin » et aucune explication ; il faut deviner, dans « Montre-moi », que c'est « + B · Intro » ajoutée une seconde fois
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 112 | banc?: non | promesse: -
  - geste: #51 | ecran.vu: 52 | cible: texte « Copier → 2 » @ 116,544 | geste.type: touche
    attendu: un mot si la mesure à copier est vide
    obtenu: rien, pas de message ; la copie marche bien quand la mesure 1 est écrite (écran 76)
    symptome: rien
    gravite: finition | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: #96 | ecran.vu: 96 | cible: bouton « 6 Construis tes parties En cours · il reste l'étape 3 2/7 » @ 294,562 | geste.type: touche
    attendu: « il reste 5 étapes » ou « reprendre à l'étape 3 »
    obtenu: « il reste l'étape 3 » alors qu'il en reste cinq ; pareil au chapitre 5, « il reste l'étape 1 » à côté de 7/9
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 90 | banc?: non | promesse: -
  - geste: #37 | ecran.vu: 37 | cible: bouton « Revenir en Simple » @ 294,1038 | geste.type: glisse
    attendu: voir les 12 chapitres, ou un signe que la liste continue
    obtenu: la liste s'arrête à « 11 Le mastering » ; « 12 Exporte ton morceau » n'apparaît qu'en glissant, rien ne l'annonce
    symptome: cache
    gravite: finition | revu: oui: ecran 120 | banc?: non | promesse: -
mots-faux:
  - ecran: 29 | vu: la ride | attendu: Cymbale (le nom écrit sur le pad)
  - ecran: 85 | vu: scène | attendu: partie
