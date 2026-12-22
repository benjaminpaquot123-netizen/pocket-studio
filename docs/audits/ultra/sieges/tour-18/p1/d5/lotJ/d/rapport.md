code testé : 1de4640534423052c6f9f794d02bf90622d4bf17
joué par : sous-agent neuf
siege: d | profil: t181-Jd | lang: nl | device: tablet11Land | font: 130 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P063 | texte: « De modus kiest ook het niveau van de tutorial. Je kunt altijd van modus wisselen met het label bovenaan. » + « Met de tutorial Eenvoudig » | ecran: 206 | tenue: non | pourquoi: tenue au départ (« Eenvoudig » choisi au 207, tuto « Makkelijk » au 208), pas tenue par le « label bovenaan » cité juste à côté : puce vers Eenvoudig, le tuto reste « Pro » (37, 38) ; puce vers Pro, il reste « Makkelijk » (202) ; seule la liste des chapitres change les deux
perdu:
  - geste: #15 | ecran: 14 Klavier | je voulais: effacer ma fausse note | j'ai touché: la croix de la grille | attendu: une croix rouge (« rood kruis ») | obtenu: la croix est jaune pâle sur orange ; note effacée | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #22 | ecran: 22 Klavier | je voulais: savoir quoi faire après mes 4 notes | j'ai touché: « Kopiëren » | attendu: que le panneau du tuto me le dise | obtenu: il dit encore « schrijf de 4 noten van maat 2 », la bonne consigne est dans le bandeau en haut | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #29 | ecran: 29 liste des chapitres | je voulais: continuer en Pro | j'ai touché: « Verder in Pro (alle tools) » | attendu: retour au morceau en Pro | obtenu: la liste reste ouverte sans message, seul un bouton a changé de nom | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #30 | ecran: 30 Klanken en Pro | je voulais: voir mes notes | j'ai touché: ✕ de la liste | attendu: la grille | obtenu: le panneau du tuto cache toute la grille | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #37 | ecran: 37 | je voulais: revenir au niveau facile | j'ai touché: « Eenvoudig » dans « Modus van dit nummer » | attendu: tuto Makkelijk | obtenu: appli en Simple, tuto encore « Pro » | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: #71-72 | ecran: 71 Mijn nummer | je voulais: enlever la partie Brug posée par erreur | j'ai touché: « Verwijderen » @ 893,1152 | attendu: elle part ou on me demande | obtenu: rien de visible, la confirmation s'est ouverte plus bas, hors de l'écran | gestes pour m'en sortir: 4 | genre: cul-de-sac
  - geste: #86-88 | ecran: 86 Mijn nummer | je voulais: ajouter la dernière partie | j'ai touché: ⋮ puis le texte déplié du tuto | attendu: un bouton « + Einde » comme pour les autres | obtenu: il n'existe pas, il fallait remettre l'Intro | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #174 | ecran: 174 Klavier | je voulais: relire la consigne, panneau replié | j'ai touché: rien | attendu: la consigne de l'étape | obtenu: « Voorbeeld overgeslagen zonder te luisteren. » | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #183-194 | ecran: 183 à 194 Klavier | je voulais: régler longueur puis force d'une note de basse | j'ai touché: appui long, barre d'outils, « ? » | attendu: « lengte » et « kracht » dans un menu | obtenu: ni l'un ni l'autre ; la longueur se tire au bout droit, la force est sous la grille, hors de vue | gestes pour m'en sortir: 11 | genre: introuvable
ecrans-vus:
  - Klavier avec le tuto (mélodie) : 1, 198
  - Liste des chapitres : 27
  - Klanken en Pro : 30, 202
  - Modus van dit nummer : 36, 201
  - Mijn nummer (parties) : 61
  - Feuille d'un coup de batterie (Slag 12) : 94-96
  - Mix : 108
  - Delen (export) : 112, 203
  - Fin « Bijna klaar! » : 121
  - Tempo et Toonsoort : 128, 135
  - Ritme : 140
  - Geluid van… : 165, 199
  - Aide affichée sur l'écran (« ? ») : 189
  - Meer : 205
  - Eenvoudig of Pro? : 206
  - Ik leer (choix du style) : 207
maladresses:
  - geste: #9 | note posée au mauvais endroit | l'appli m'a aidé, un peu tard : aucun avertissement tout de suite, un nouvel appui n'enlève rien (#10), puis à la fin le bandeau dit d'effacer 1 « slag » à la croix (#14)
  - geste: #67 | mauvaise partie (Brug) ajoutée à la place du Refrein | l'appli m'a bien aidé : « Niet in volgorde: na ‘Pre-refrein’ komt ‘Refrein’ » et où l'enlever ; mais la confirmation s'ouvre hors écran
  - geste: #68-69 | parti sur Ritme en pleine étape, puis revenu | l'étape m'attendait, rien de perdu
fonctions:
  - fonction: TUT-020 | trouvee: seul | gestes: 22 | marche: oui | facile: 3 | faite: 3 | preuve: #194 | pourquoi: piste Bas et notes posées sans peine (173-182), longueur au bout de la note (188), force dans la bande « Kracht » (194), mais rien ne dit que ces deux réglages existent ; basse seulement, 808 pas essayée
  - fonction: TUT-023 | trouvee: seul | gestes: 14 | marche: oui | facile: 5 | faite: 4 | preuve: #171 | pourquoi: un appui sur la note du bas pose l'accord entier, son changé en « Elektrische piano » (168) ; le texte dit piano alors que la piste arrive en « Hoover »
  - fonction: TUT-025 | trouvee: seul | gestes: 26 | marche: oui | facile: 4 | faite: 3 | preuve: #23 et #200 | pourquoi: riff écrit (7-23) et son choisi dans la liste (198-200) ; croix « rouge » jaune, consigne en retard ; son choisi seulement, pas réglé en détail
  - fonction: TUT-063 | trouvee: seul | gestes: 11 | marche: en partie | facile: 4 | faite: 2 | preuve: #29, #37, #41 | pourquoi: aller en Pro et revenir marche par la liste des chapitres ; par la puce du haut le tuto reste en Pro
  - fonction: TUT-056 | trouvee: seul | gestes: 5 | marche: oui | facile: 5 | faite: 5 | preuve: #7, #23, #31, #51-60, #89 | pourquoi: piste, copie sur les mesures, nom « Refrein », parties et durées faites en un appui chacune, avec un compte rendu clair pour les parties
creation: en partie | ce que j'ai fait: mélodie pop écrite, copiée et écoutée, chapitres 7 à 14 finis dont le 8 en Pro, morceau de 100 mesures enregistré en M4A et WAV ; puis tuto recommencé, chapitres 1, 2, 3, 5 et 6 finis ; pas de « Bravo »
note-navigation: 4 | meilleur ecran: Mijn nummer aux chapitres 10 et 11 (« Nog: … » se met à jour, chaque partie créée est expliquée) | pire ecran: Klanken en Pro avec le tuto (30, la grille disparaît) | phrase: « On me tient la main du début à la fin, mais quand je me trompe ou que je veux régler une note, je dois chercher tout seul. »
abandon: jamais
incidents-banc:
  - geste: #115-125 | attente: 0 | vu: export réussi (M4A deux fois, WAV une fois, « Opgeslagen in Muziek › BenStudio ») mais aucune fenêtre de partage sur le banc ; chapitre 15 non validé, fin « Bijna klaar! Nog 1 stap te gaan » (121). But bravo non atteint, sans doute à cause du banc : à vérifier sur un vrai appareil
  - geste: #208 | attente: 0 | vu: verdict du banc : 41 étapes, 14 chapitres sur 15, sans Bravo ; chap1 (139) et chap3 (152) vus finis à l'écran dans « Mijn project 2 »
  - geste: #26 | attente: 0 | vu: « Plafond d'images atteint » une fois, normal
  - geste: #63, #76, #78, #79, #80, #94, #97, #113, #146, #169 | attente: 0 | vu: mes appuis à d'anciennes coordonnées, pas des défauts de l'appli
  - geste: hors gestes | attente: 0 | vu: outils utilisés hors human-act.py : cat de la fiche et des consignes, ls du dossier d5 et de mon siège, cat, head, echo et mv sur rapport.md, ls, grep et tail sur mes propres écrans et journal.txt, Read de mes images et du rapport, sortie filtrée par grep, sed, head et tail, plusieurs gestes enchaînés par appel ; aucun git, aucun code lu
defauts:
  - geste: #202 | ecran.vu: 202 | cible: bouton « Pro Om verder te gaan: alle gereedschappen, structuur, klanken, mix en live. » @ 960,762 | geste.type: touche
    attendu: changer de mode par la puce change aussi le niveau du tuto, ou l'appli dit que non | obtenu: appli en Pro, tuto toujours « Hoofdstuk 7/15 · Makkelijk » ; dans l'autre sens (37), appli en Simple et tuto « 8/16 · Pro », chapitre suivant compris (38)
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 202 | banc?: non | promesse: P063
  - geste: #71 | ecran.vu: 71 | cible: « Verwijderen » @ 893,1152 | geste.type: touche
    attendu: la confirmation se voit tout de suite | obtenu: « Deel uit het nummer halen » s'ouvre sous le bord de l'écran, le bouton semble mort ; vue seulement en faisant défiler (74)
    symptome: cache
    gravite: contourne-en-4-gestes | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: #86 | ecran.vu: 86 | cible: « Nog: Einde. » | geste.type: touche
    attendu: un bouton « Einde » sous « Toevoegen », ou « voeg Intro toe als slot » dans la ligne « Nog » | obtenu: pas de bouton de ce nom ; il faut déplier le texte pour lire « dan Intro als slot » ; le menu ⋮ propose un « Einde toevoegen » sans rapport
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #30 | ecran.vu: 30 | cible: icône ✕ (liste des chapitres) | geste.type: touche
    attendu: en Pro, la grille reste visible à côté du tuto | obtenu: le panneau déplié la couvre entièrement ; il faut le replier
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #191 | ecran.vu: 193 | cible: texte « Kracht » @ 242,858 | geste.type: glisse
    attendu: longueur et force d'une note se trouvent depuis la note (appui long ou barre d'outils) | obtenu: ni l'un ni l'autre n'y est ; « Kracht » est sous la grille hors de vue, et glisser sur la grille ne fait que changer de hauteur
    symptome: sans-aide
    gravite: contourne-en-11-gestes | revu: non | banc?: non | promesse: -
  - geste: #158 | ecran.vu: 159 | cible: « Spoor Akkoorden maken » | geste.type: touche
    attendu: un piano, comme le dit « Luister naar de akkoorden op piano » | obtenu: la piste s'appelle « Akkoorden · Hoover », un son de synthé
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #127 | ecran.vu: 127 | cible: « Tutorial opnieuw beginnen (nieuw leeg nummer) » | geste.type: touche
    attendu: un message sur le nouveau morceau | obtenu: « Tutorial Pop (Makkelijk) loopt in het nummer „Mijn project 1”. » alors que je suis dans « Mijn project 2 »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #14 | ecran.vu: 14 | cible: « Melodie · maat 2/8 · Wis hier 1 slag (rood kruis) » | geste.type: touche
    attendu: une croix rouge, « noot », et la bonne mesure | obtenu: la croix est jaune pâle, « slag » pour une note, et « maat 2/8 » alors que la croix est dans la mesure 1
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #22 | ecran.vu: 22 | cible: « Nu jij: schrijf de 4 noten van maat 2 » | geste.type: touche
    attendu: le panneau passe à « tik op Kopiëren » quand les 4 notes sont posées | obtenu: l'ancienne consigne reste, la nouvelle n'est que dans le bandeau du haut
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #193 | ecran.vu: 193 | cible: bouton « Eenvoudig » @ 1390,42 | geste.type: touche
    attendu: le nom du mode en entier | obtenu: « Eenvo… », sur une tablette avec de la place libre à côté
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 194 | banc?: non | promesse: -
mots-faux:
  - ecran: 206 | vu: Met de tutorial Eenvoudig | attendu: Met de tutorial Makkelijk (le nom que le tuto se donne partout)
  - ecran: 165 | vu: Geluid van: Synth | attendu: Geluid van: Akkoorden (le nom de la piste)
  - ecran: 51 | vu: tik op ‘Deel Intro maken’ | attendu: le texte du bouton, « Deel ‘Intro’ maken »
  - ecran: 38 | vu: Een blok is de loop van één instrument | attendu: la même définition qu'au 35 (« Een blok = de drums, de acid en de noten van een deel »)
  - ecran: 112 | vu: Delen (partager) | attendu: un autre mot que « delen » (les parties du morceau)
