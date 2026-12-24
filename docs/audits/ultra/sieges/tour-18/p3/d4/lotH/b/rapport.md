code testé : b8d3ae861cec4bf6b6d4f1b8e041ebf28e0a4b55
joué par : sous-agent neuf

siege: b | profil: t183-Hb | lang: pl | device: phone | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P053 | texte: Zrób mi pattern | ecran: 31 | tenue: oui | pourquoi: un toucher écrit une ligne neuve (#30, refait #52), mes 4 cases 🔒 restent identiques, « Cofnij » rend l'ancienne ligne (#53)
perdu:
  - geste: #14 | ecran: 15, Acid 303 | je voulais: ouvrir la case 5 pour la régler | j'ai touché: bouton « C » @ 325,301 | attendu: la case s'ouvre avec sa note C (« Dotknij kroku, żeby go edytować ») | obtenu: la case s'ouvre et sa note est passée de C à C# | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #8 | ecran: 9, Acid 303 | je voulais: seulement ouvrir la case 2, vide | j'ai touché: bouton « – » @ 133,306 | attendu: la case s'ouvre, toujours en pause | obtenu: elle s'est allumée en C toute seule | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #31 | ecran: 32, Acid 303 | je voulais: changer la note de base | j'ai touché: titre « LINIA BASU · PODSTAWA C » @ 242,455 | attendu: un choix de note, le titre affiche la note de base avec un ⌄ | obtenu: la section se replie et mes cases disparaissent | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #33 | ecran: 34, Acid 303 | je voulais: la note de base de toute la ligne | j'ai touché: texte « Nuta podstawowa » @ 214,861 (vu en descendant) | attendu: un réglage près de la ligne | obtenu: il est tout en bas, sous « KROK 10 », comme s'il ne valait que pour cette case ; il a fallu l'essayer pour savoir | gestes pour m'en sortir: 1 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Dźwięki, Perkusja : 2
  - Dźwięki, Acid 303 (ligne et case) : 3
  - Aide « Krok basu » : 18
  - Acid 303, DŹWIĘK (sons, puis potentiomètres) : 39
  - Fenêtre « Zachowaj ten dźwięk » : 43
  - Acid 303, EFEKTY (vu en passant) : 48
  - Acid 303, « Ulubione » avec « Nocny kurs » : 49
maladresses:
  - geste: #28 | touché l'endroit où le bouton « Zrób mi pattern » était caché sous « Część: A » après un défilement (raté de ma part) | rien ne s'est passé, rien de perdu ; l'image m'a montré pourquoi, j'ai remonté un peu
  - geste: #43 | parti par « retour » au milieu de l'enregistrement du son | l'appli m'a aidé : son et réglages intacts, j'ai recommencé tout de suite
  - geste: #31 | touché le titre de la ligne, mauvais bouton | rien de perdu, un second toucher a tout rouvert
fonctions:
  - fonction: RYT-058 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #30 | pourquoi: gros bouton « Zrób mi pattern » en haut ; un toucher raté car il était sorti de l'écran ; le message ne dit pas que les cases protégées restent
  - fonction: RYT-064 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 1 | preuve: #5 | pourquoi: le petit clavier règle la note du premier coup, mais toucher une case pour la choisir monte déjà sa note d'un demi-ton, même protégée (#14, #15, #19)
  - fonction: RYT-065 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #9 | pourquoi: « Nuta » tait (#9) puis rallume (#10) la case ; seul détail, une case vide s'allume dès qu'on la touche
  - fonction: RYT-066 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #12 | pourquoi: « Akcent » (#6, #21) et « Slide » (#12) sont côte à côte, s'allument, et ⌒ apparaît sur la case
  - fonction: RYT-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #7 | pourquoi: « Blokada » met un 🔒 ; les 4 cases ont tenu deux remplissages (#30, #52) ; le cadenas n'empêche pas mon propre doigt de changer la note
  - fonction: RYT-069 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 4 | preuve: #34 | pourquoi: + et − montent puis redescendent toute la ligne, cases protégées comprises ; mais rangé sous « KROK 10 »
creation: finie | ce que j'ai fait: 4 notes à moi (A accentué et lié, G lié, E accentué, A), protégées, le reste rempli par l'appli, son « Squelchy » plus ouvert gardé sous « Nocny kurs »
note-navigation: 4 | meilleur ecran: Acid 303, la case et son petit clavier (5) | pire ecran: Acid 303, le bas de la case avec « Nuta podstawowa » (34) | phrase: Tout tient sur une page et « Cofnij » me rassure, mais je ne peux pas toucher une case sans abîmer sa note.
abandon: jamais
incidents-banc:
  - geste: #54 | attente: 0 | vu: verdict du banc « mission synthe : non (aucune piste de synthé avec des notes) » ; je reprends ce verdict pour les 3 buts. À côté, vu à l'écran : son « Squelchy » choisi (#39), « Odcięcie » passé de 25 à 46 pendant la lecture (#41), son gardé « Nocny kurs » (#47), le tout sur Acid 303 ; le banc ne semble pas compter cette piste comme synthé (supposition)
  - geste: #3 | attente: 0 | vu: écart de méthode de ma part, pas une panne : à l'écran 3, deux appels dans le même message (« regarde image » et un `ls` de mon dossier de siège) ; aucun geste en double
  - geste: #54 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes, `ls` de mon dossier (avant de jouer et à l'écran 3), lecture de 2 images ; journal.txt et mesures.json lus après `fin` seulement, pour les numéros de gestes
defauts:
  - geste: #14 | ecran.vu: 15 | cible: bouton « C » @ 325,301 | geste.type: touche
    attendu: toucher une autre case l'ouvre sans la changer, comme l'écrit « Dotknij kroku, żeby go edytować » | obtenu: sa note monte d'un demi-ton (C → C#) sans message ; pareil sur la case 1 protégée 🔒 (A → A#, #15) ; l'aide « ? » n'en parle pas
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 16 | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 34 | cible: texte « Nuta podstawowa » @ 214,861 | geste.type: glisse
    attendu: la note de base de toute la ligne près du titre « LINIA BASU · PODSTAWA C » qui l'affiche | obtenu: rangée sous « KROK 10 », parmi les réglages d'une seule case, alors qu'elle déplace toute la ligne
    symptome: perdu | gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: -
  - geste: #30 | ecran.vu: 31 | cible: texte « Nowy pattern: zastępuje stary. » @ 267,42 | geste.type: touche
    attendu: le message dit que mes cases protégées sont restées | obtenu: il dit que l'ancien motif est remplacé, sans parler des cases 🔒 ; j'ai dû vérifier case par case
    symptome: incompris | gravite: finition | revu: oui: ecran 53 | banc?: non | promesse: P053
mots-faux:
  - ecran: 4 | vu: ↑ = oktawa wyżej (Up), ↓ = oktawa niżej (Down) | attendu: ↑ = oktawa wyżej, ↓ = oktawa niżej (sans les mots anglais)
  - ecran: 34 | vu: Oktawa (Down ↓ / Up ↑) | attendu: Oktawa (niżej ↓ / wyżej ↑)
