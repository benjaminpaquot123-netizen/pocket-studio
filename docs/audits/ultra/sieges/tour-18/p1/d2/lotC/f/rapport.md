code testé : 8df3d75e44930aacecea47791183da3dff1cbf8f
joué par : sous-agent neuf
siege: f | profil: 59 ans, travaille de nuit en entrepôt, débutant motivé | lang: id | device: tablet8 | font: 100 | mode: simple
mission: premier-morceau | buts: son (atteint #49), partie (atteint #86), partage (atteint #93)
promesse: id=P026 | texte: « Tekan lama step atau not: lebih keras atau lebih pelan. » / « Di knob: geser ke atas atau bawah; ketuk dua kali untuk reset. » | ecran: 76 | tenue: non | pourquoi: vrai sur un pas (#8), faux sur une note : le menu est « Salin not / Duplikat / Hapus not » (#103, #106) ; aucun potard rencontré en mode Simpel, je n'ai essayé que le curseur du Mix (glisser et deux touchers y marchent, #80-81)
perdu:
  - geste: 13 | ecran: 13 Ritme | je voulais: passer à deux mesures | j'ai touché: icône (chronomètre) «  1 » @ 546,780 | attendu: longueur 2 mesures | obtenu: le chiffre passe à 2, rien ne dit de quoi | gestes pour m'en sortir: 4 | genre: bouton ambigu
  - geste: 51 | ecran: 51 bibliothèque de sons | je voulais: couper le pad Clap par un appui long | j'ai touché: bouton « Clap » @ 123,420 | attendu: un menu du pad, avec couper | obtenu: « Ganti suara, Untuk pad 5 (Clap) » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 20 | ecran: 19 à 34 Ritme | je voulais: un seul coup plus fort que les autres | j'ai touché: bouton « Kuat » [sélectionné] @ 485,685 | attendu: un cran au-dessus | obtenu: tout coup neuf est déjà au plus fort (100 %) ; il faut baisser les autres un par un, environ 3 gestes chacun | gestes pour m'en sortir: 15 environ | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Simpel atau Pro? : 2
  - Ritme : 3
  - Panneau d'un coup (force, roll) : 8
  - Aide de la grille : 11
  - Menu des parties : 14
  - Semua pad (vue d'ensemble) : 35
  - Bibliothèque de sons : 51
  - Pengaturan pad : 55
  - Kit drum : 62
  - Étiquettes du « ? » du haut : 69
  - Lainnya : 71
  - Bantuan : 72
  - Visite courte : 73 à 77
  - Mix : 79
  - Keyboard : 82
  - Laguku : 84
  - Bagikan : 88
  - Préparation du fichier : 89
  - Choix de l'application : 92
  - Sudah siap : 93
  - Not (grille des notes) : 101
maladresses:
  - geste: 45 | posé exprès un coup dans la mauvaise case de Clap | oui : retoucher la case l'enlève (#46)
  - geste: 90 | quitté par retour pendant la préparation du fichier | à moitié : rien n'est cassé, mais l'appli ne dit pas que c'est annulé
  - geste: 98 | touché « Not » sans voir que la page était restée descendue : ouvert le « ? » du clavier | oui : petite bulle, « Oke, paham » et c'est fini
fonctions:
  - fonction: RYT-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: je touche, ça joue, et le titre devient « STEP: SNARE »
  - fonction: RYT-003 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #63 | pourquoi: « Selesai: kit Studio di 16 pad » avec « Batal », mes coups restent
  - fonction: RYT-004 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: un toucher pose, un autre enlève (#46)
  - fonction: RYT-007 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 3 | preuve: #17 | pourquoi: « Panjang » est caché sous la grille ; la mesure 2 est une copie de la 1 sans que rien le dise
  - fonction: RYT-021 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 2 | preuve: #8 | pourquoi: Kuat/Sedang/Lembut est clair, mais tout naît « Kuat » : pour un accent il faut baisser tous les autres
  - fonction: RYT-034 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #56 | pourquoi: solo en boucle (#56), couper (#58) et remettre (#67) marchent ; c'est loin, en bas, dans « Pengaturan pad », et un pad coupé est à peine grisé
creation: finie | ce que j'ai fait: rythme house de deux mesures (kick sur les 4 temps, clap sur 2 et 4, hi-hat à contretemps, kick plus fort au 3e temps de la mesure 2), copié en partie B et partagé en M4A ; l'accent ne dépasse que les autres kicks, clap et hi-hat sont restés à 100 %. Le banc dit « partielle » (il veut 3 parties et 2 min)
note-navigation: 4 | meilleur ecran: Semua pad (35) | pire ecran: Not, la grille des notes (101) | phrase: le rythme vient tout seul et le partage est simple ; ce qui me manque est souvent plus bas que l'écran
abandon: jamais
incidents-banc:
  - geste: 4 | attente: 0 | vu: image refusée, une par 5 gestes (règle du banc, pas une panne)
  - geste: 107 | attente: 0 | vu: trace Python « BrokenPipeError » causée par ma coupe de l'affichage (head), pas par l'appli ni le banc ; le geste est bien passé
  - geste: 111 | attente: 0 | vu: aucun gel. Hors human-act.py : lu consignes-testeur.md, listé mon dossier de siège, lu start.txt, rapport.md, mesures.json et quelques screen-N.txt déjà vus, après « fin », pour recopier les lignes exactes. Les numéros de geste de ce rapport sont les numéros d'écran obtenus
defauts:
  - geste: 103 | ecran.vu: 106 | cible: dessin « Grid not: 1 not » [coupé] @ 492,981 | geste.type: appui-long
    attendu: plus fort ou plus doux, comme le dit la visite (76) | obtenu: menu « Salin not / Duplikat / Hapus not », rien sur la force ; l'aide sous la grille (109) dit autre chose que la visite, la force est dans la ligne « Velocity » tout en bas (vue, pas essayée)
    symptome: texte-faux
    gravite: contourne-en-3-gestes | revu: oui: ecran 106 | banc?: non | promesse: P026
  - geste: 19 | ecran.vu: 19 | cible: texte « Pukulan 5 » @ 575,607 | geste.type: appui-long
    attendu: la case marquée « 2 » ouvre un panneau qui parle du temps 2 | obtenu: le panneau dit « Pukulan 5 » (case « 3 » = 9, case « 4 » = 13) : je crois m'être trompé de case
    symptome: incompris
    gravite: finition | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 13 | cible: icône (chronomètre) «  1 » @ 546,780 | geste.type: touche
    attendu: savoir ce que le chiffre règle | obtenu: il passe à 2 sans un mot ; je l'ai pris pour le nombre de mesures et laissé à 2
    symptome: sans-aide
    gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 26 | cible: bouton « Kuat » [sélectionné] @ 485,685 | geste.type: touche
    attendu: rendre un coup plus fort que les autres | obtenu: déjà au maximum ; il faut rouvrir et baisser chaque autre coup, un par un
    symptome: incompris
    gravite: contourne-en-15-gestes | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: 90 | ecran.vu: 96 | cible: bouton (trois points reliés) «   Bagikan » @ 450,998 | geste.type: retour
    attendu: un mot du genre « partage annulé » | obtenu: la fenêtre disparaît sans rien dire ; la 2e fois il reste en haut « Disimpan di Music › BenStudio » du fichier d'avant, on croit que c'est enregistré
    symptome: incompris
    gravite: finition | revu: oui: ecran 96 | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 61 | cible: bouton « Clap » @ 123,420 | geste.type: touche
    attendu: voir au premier coup d'œil que ce pad est coupé | obtenu: seuls le nom et le point sont un peu grisés, ni mot ni icône ; la carte SUARA PAD n'en dit rien (59)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 85 | ecran.vu: 85 | cible: texte « 0:56 / 0:04 » @ 351,325 | geste.type: touche
    attendu: une position dans la chanson de 4 secondes | obtenu: « 0:56 / 0:04 » et « birama 29.2 / 2 » pendant que la partie tourne en boucle
    symptome: incompris
    gravite: finition | revu: non | banc?: temps | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: « Hi-hat te… », « Tom ren… », « Tom ten… » (vue Semua pad, lus sur l'image) | geste.type: touche
    attendu: les noms entiers des pads | obtenu: noms coupés alors que la place existe sur deux lignes
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 101 | ecran.vu: 102 | cible: bouton « Not » @ 217,354 | geste.type: touche
    attendu: en mode Simpel, surtout les notes | obtenu: cinq rangées de réglages (Loop, Not, Grid, Ghost bass, Zoom 102%) ; il ne reste que 5 lignes de notes en bas de l'écran
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 8 | vu: Velocity | attendu: Kekuatan
  - ecran: 8 | vu: Roll | attendu: un mot courant
  - ecran: 55 | vu: Mute pad ini / di-mute | attendu: Bisukan pad ini / dibisukan
  - ecran: 4 | vu: STEP | attendu: Langkah
  - ecran: 88 | vu: Target loudness | attendu: Target kekerasan suara
  - ecran: 101 | vu: Ghost bass | attendu: un mot courant
  - ecran: 105 | vu: Legato, Humanize (expliqués entre parenthèses) | attendu: l'explication seule
