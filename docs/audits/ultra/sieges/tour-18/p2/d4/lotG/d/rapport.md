code testé : b0f115eec75472a1fd74afb7fd573e57f4a5181c
joué par : sous-agent neuf

siege: d | profil: t182-Gd | lang: it | device: phone360 | font: 200 | mode: simple
mission: voix | buts: prise, ecoute, garde
promesse: id=P052 | texte: Metti le cuffie (meglio con il filo): altrimenti la musica viene registrata con la tua voce. | ecran: 7 | tenue: oui | pourquoi: le conseil est là avant et pendant la prise, et la musique du projet tourne pendant l'enregistrement (#9) ; ce que le micro entend vraiment ne se juge pas ici
perdu:
  - geste: 4 | ecran: 1 à 5, accueil | je voulais: enregistrer ma guitare | j'ai touché: bouton « ↓ 8 altri » @ 414,1056 | attendu: voir la carte tout de suite | obtenu: la carte « Registra la mia voce o la chitarra » n'arrive qu'après 4 touches sur le bouton de défilement | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: 7 | ecran: 6 à 8, La mia voce | je voulais: le bouton pour enregistrer | j'ai touché: texte « Metti le cuffie (meglio con il filo)… » (glissé) | attendu: « Registra » en haut | obtenu: il faut passer deux longs textes pour voir « ● Registra » | gestes pour m'en sortir: 2 | genre: trop de pas
  - geste: 29 | ecran: 29, La mia voce | je voulais: arrêter l'écoute seule | j'ai touché: le bouton « Ferma » à moitié sorti de l'écran, @ 402,364 | attendu: le son s'arrête | obtenu: rien, mon doigt est tombé à côté ; le ■ du haut a arrêté | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 31 | ecran: 31, La mia voce | je voulais: descendre vers les outils de la prise | j'ai touché: la zone du dessin de l'onde (glissé @ 270,780) | attendu: la page descend | obtenu: rien ne bouge ; en glissant ailleurs, elle descend | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 72 | ecran: 44 à 83, piste, Aiuto, Pro | je voulais: recaler la prise sur le tempo | j'ai touché: bouton « Aiuto » @ 270,736, puis le mode Pro | attendu: un bouton qui recale tout seul | obtenu: seulement « Sposta la take » en millisecondes ; rien dans ce que j'ai lu de l'aide ni dans ce que j'ai déroulé en Pro | gestes pour m'en sortir: 14 | genre: introuvable
  - geste: 77 | ecran: 77, Struttura (Pro) | je voulais: ouvrir mes pistes audio | j'ai touché: texte « Tracce audio » @ 134,316 | attendu: la piste s'ouvre | obtenu: rien, c'est une étiquette ; « Voce » à côté ouvre | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - La mia voce, avant la prise : 6
  - Enregistrement en cours : 9
  - Piste Voce, liste des prises : 11
  - Ritmo : 16
  - Il mio brano : 17
  - Menu ⋮ de la piste : 56
  - Aide « Traccia audio » : 59
  - Menu « Parte: A » : 61
  - Étiquettes d'aide du « ? » du haut : 63
  - Altro : 65
  - La mia libreria : 68
  - Aiuto : 71
  - Choix du mode : 73
  - Altro en Pro : 74
  - Struttura (Pro) : 76
  - Piste Voce en Pro : 78
  - Guida ouverte : 88
  - Accueil avec « Continua » : 92
maladresses:
  - geste: 16 | je suis parti sur « Ritmo » en plein enregistrement | en partie : la prise a continué et je l'ai retrouvée par « Voce Apri la traccia », mais rien sur Ritmo ne le disait, sauf le ● rouge
  - geste: 26 | j'ai supprimé Take 3, changé d'avis, repris, puis resupprimé | oui : « Annulla » l'a rendue (#27)
  - geste: 33 | j'ai tiré la poignée de début en visant trop bas | non : rien n'a bougé ; au deuxième essai (#34) elle a suivi
  - geste: 57 | j'ai vidé la piste, puis regretté | oui : « Annulla » a tout rendu (#58)
fonctions:
  - fonction: SYN-102 | trouvee: seul | gestes: 11 | marche: oui | facile: 3 | faite: 4 | preuve: #11 | pourquoi: trois prises faites (10,6 s, 8,2 s, 8,7 s), mais « Registra » est loin sous les textes et « Ferma e tieni » change de place
  - fonction: SYN-109 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #57 | pourquoi: « Svuota la traccia » vide tout sans un mot, Annulla rend tout ; « Elimina la traccia » vue, pas essayée
  - fonction: SYN-110 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 3 | preuve: #26 | pourquoi: choisir, écouter seule et supprimer répondent ; la suppression ne dit rien, et je ne juge pas le son
  - fonction: SYN-111 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #35 | pourquoi: Take 2 passe de 8,2 s à 6,1 s ; la poignée accepte aussi un petit pas (11 %, #96), et rien ne dit où est le silence
  - fonction: SYN-112 | trouvee: seul | gestes: 14 | marche: en partie | facile: 1 | faite: 2 | preuve: #50 | pourquoi: volume, envers et décalage de -50 ms trouvés ; aucun recalage sur le tempo trouvé, et volume et envers ne disent pas qu'ils ont agi
  - fonction: SYN-114 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #43 | pourquoi: message clair, prise revue dans La mia libreria (#68), mais sous le nom « Take 05:18 » et non « Take 2 »
creation: finie | ce que j'ai fait: trois prises, Take 2 choisie (sans pouvoir juger à l'oreille laquelle est la meilleure), début coupé d'environ 2 s ; Take 1 reste dans la liste
note-navigation: 3 | meilleur ecran: la liste des prises (choisir, écouter, supprimer au même endroit) | pire ecran: la piste Voce en Pro, où il reste une bande étroite pour travailler | phrase: j'y suis arrivé, mais en grand texte je passe mon temps à faire défiler, et l'appli ne me dit pas toujours ce qu'elle vient de faire
abandon: jamais
incidents-banc:
  - aucun gel, aucune attente anormale
  - geste: 16 | attente: 0 | vu: faute du testeur, pas du banc : #16 est parti dans le même envoi que #15, avant d'avoir lu l'écran 15 ; au #7, une demande d'image est partie avec le geste
  - geste: 9 | attente: 0 | vu: image refusée (« Plafond d'images atteint »), demande de ma part trop tôt
defauts:
  - geste: 26 | ecran.vu: 26 | cible: icône ✕ @ 376,566 | geste.type: touche
    attendu: une question, ou un message qui dit que la prise est supprimée et comment la reprendre | obtenu: Take 3 disparaît aussitôt, sans un mot ; Annulla la rend
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 56 | ecran.vu: 57 | cible: « Svuota la traccia » @ 288,808 | geste.type: touche
    attendu: être prévenu, comme « Elimina la traccia » qui dit qu'on peut annuler | obtenu: toutes les prises partent sans question ni message ; Annulla les rend
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 36 | ecran.vu: 37 | cible: « Volume al massimo » @ 317,728 | geste.type: touche
    attendu: un mot qui dit que c'est fait | obtenu: aucun texte ne change, seul le dessin de l'onde grandit (image 37) ; « Al contrario » (#38) n'écrit rien non plus, son dessin n'a pas été regardé
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 84 | ecran.vu: 85 | cible: texte « Per registrare su tutto il brano, prima crea un brano (Struttura). » @ 270,700 | geste.type: touche
    attendu: un endroit qui porte ce nom en mode Semplice | obtenu: aucun onglet « Struttura » en Semplice (Il mio brano, Ritmo, Tastiera, Mix, Condividi) ; ce qui y ressemble s'appelle « IL BRANO » (#98)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 93 | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 50 | cible: bouton « −50 » @ 96,472 | geste.type: touche
    attendu: un bouton qui recale la prise sur le tempo | obtenu: seulement un décalage à la main, en millisecondes ; rien d'autre vu dans la piste en Semplice, ni en Pro jusqu'à « Tieni nella mia libreria » (le bas de la page Pro n'a pas été déroulé)
    symptome: perdu
    gravite: contourne-en-6-gestes | revu: oui: ecran 83 | banc?: non | promesse: -
  - geste: 67 | ecran.vu: 68 | cible: « La mia libreria » @ 270,642 | geste.type: touche
    attendu: ma bibliothèque, avec ma prise | obtenu: la prise y est, mais la page s'intitule « Da mettere sul pad 1 (Kick) » alors que je n'ai choisi aucun pad
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 6 | ecran.vu: 7 | cible: texte « Metti le cuffie (meglio con il filo): altrimenti la musica viene registrata con la tua voce. » | geste.type: glisse
    attendu: le bouton « ● Registra » visible en arrivant | obtenu: deux glissés sous les textes avant de le voir (#8)
    symptome: cache
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P052
  - geste: 12 | ecran.vu: 13 | cible: « Ferma e tieni » @ 270,587 | geste.type: touche
    attendu: un bouton d'arrêt qui ne bouge pas | obtenu: il saute de y=755 à y=587 quand la ligne du niveau du micro s'en va
    symptome: perdu
    gravite: finition | revu: oui: ecran 13 (déjà vu au 10) | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: texte « Take (2) » | geste.type: glisse
    attendu: le mot entier | obtenu: « Tak / e (2) » coupé en plein mot ; en haut, « Sempli… » est tronqué aussi (images 7 et 31)
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 34 pour « Sempli… » | banc?: non | promesse: -
  - geste: 78 | ecran.vu: 79 | cible: la piste « Voce » en Pro | geste.type: glisse
    attendu: assez de place pour travailler la prise | obtenu: à la police 200, il reste environ 135 px sur 1170 pour le contenu (image 79)
    symptome: cache
    gravite: finition | revu: oui: ecran 80 | banc?: non | promesse: -
mots-faux:
  - ecran: 98 | vu: La timeline | attendu: La linea del tempo (c'est le nom de l'onglet en Pro, #76)
  - ecran: 85 | vu: Struttura | attendu: Il mio brano (en mode Semplice)
