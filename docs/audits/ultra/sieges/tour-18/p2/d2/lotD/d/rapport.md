code testé : 75132bcc9106b5f0918fbc60988e0178810163ba
joué par : sous-agent neuf
siege: Dd | profil: t182-Dd | lang: pl | device: phoneLand | font: 100 | mode: pro
mission: padlive | buts: son, stop, prise
promesse: id=P075 | texte: Każdy wiersz to klocek (A, B, C…), każda kolumna to ścieżka. Dotknij pola, by je odpalić, litery, by odpalić cały wiersz, ■, by zatrzymać. | ecran: 18 | tenue: oui | pourquoi: case lancée (20), ligne B lancée par sa lettre (30), accords arrêtés par leur ■ à la mesure (24-25)
promesse: id=P077 | texte: To, co uruchamiasz, startuje w następnym wybranym miejscu (1 takt, 2 lub 4 takty, 1 ćwierćnuta, ½ taktu): wszystko zostaje w rytmie… | ecran: 27 | tenue: oui | pourquoi: essayé à 1 et à 4 mesures, le départ tombe au moment choisi ; les options « tout de suite » et « d'un coup » n'ont pas été vues sur le bouton (29-35)
perdu:
  - geste: 11 | ecran: 11 Rytm | je voulais: la page pour jouer en direct | j'ai touché: l'onglet Rytm | attendu: lancer mes pistes | obtenu: des pads de batterie | gestes pour m'en sortir: 6 | genre: introuvable
  - geste: 44 | ecran: 44 Live, prise en cours | je voulais: enregistrer en partant du silence | j'ai touché: texte « REC » | attendu: ça enregistre, et je fais entrer mes pistes | obtenu: tout le morceau démarre d'un coup | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: 42 | ecran: 42 Live | je voulais: enregistrer | j'ai touché: « ● REC » du bas | attendu: une prise du morceau | obtenu: le bouton devient « … », sans explication | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Autres choix de l'accueil : 2
  - Choix Prosty / Pro : 3
  - Liste des styles : 4
  - Mój utwór : 10
  - Rytm : 11
  - Menu ⋮ : 14
  - Panneau du mode : 15
  - Live (Klocki) : 17
  - Aide de la grille : 18
  - Aide du départ en rythme : 27
  - Aide de la page en bulles : 38
  - Live, prise en cours : 44
  - Confirmation « Anulować nagranie? » : 46
  - Live plein écran : 50
  - Prise enregistrée (Anuluj / Słuchaj / Wersje) : 66
maladresses:
  - geste: 42 | j'ai pris le « ● REC » du bas pour celui de la musique | pas aidé : « … » sans un mot
  - geste: 46 | j'ai touché Anuluj juste après ma prise | aidé : l'appli demande confirmation avant de jeter
  - geste: 37 | appui long sur le bouton du départ, en espérant une liste | pas aidé : agit comme un toucher simple
fonctions:
  - fonction: LIV-001 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #41 | pourquoi: ▶ lance et ■ arrête tout de suite, en haut de la page ; mais la page Live elle-même est cachée en mode Prosty
  - fonction: LIV-002 | trouvee: aide | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #30 | pourquoi: la lettre B lance toute la ligne à la mesure suivante
  - fonction: LIV-003 | trouvee: aide | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #20 | pourquoi: un toucher et la case part ; en attente, elle montre une flèche
  - fonction: LIV-004 | trouvee: aide | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #25 | pourquoi: une piste s'arrête bien à la mesure ; « ■ Wszystko » attend le départ choisi et ne coupe donc pas net à 2 ou 4 mesures
  - fonction: LIV-006 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #25 | pourquoi: le haut-parleur se barre, un second toucher (26) remet le son
  - fonction: LIV-007 | trouvee: aide | gestes: 7 | marche: oui | facile: 3 | faite: 4 | preuve: #35 | pourquoi: batterie demandée à la mesure 10 avec 4 mesures, partie à la 13 ; mais il faut toucher en boucle pour voir les choix
creation: finie | ce que j'ai fait: prise synthwave en direct : batterie, accords, mélodie, basse, riser entrés un par un, puis arrêt net au ■ du haut ; réécoutée en entier (67-69), entrées et arrêt y sont (verdict du banc : mission partielle, premier son en 9 gestes pour 1 visé ; 64 gestes comptés ; j'ai vu les buts son, stop et prise atteints)
note-navigation: 3 | meilleur ecran: Live plein écran | pire ecran: Rytm en mode Prosty, sans rien qui mène au Live | phrase: une fois dans le Live je me débrouille au pouce, mais il a fallu le dénicher
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: aucun gel ni écran manquant
  - geste: 56 | attente: 0 | vu: faute du testeur, pas du banc : deux gestes envoyés ensemble (56 et 57), et des appels groupés geste + notes (44) ou image + lecture (10, 17, 38, 50) ; toutes les réponses ont été lues
  - geste: 69 | attente: 0 | vu: numérotation : le n° de geste noté partout est celui de l'écran obtenu (écran 1 = premier regard)
defauts:
  - geste: 17 | ecran.vu: 10 | cible: onglet Live, absent en mode Prosty | geste.type: touche
    attendu: trouver où jouer en direct, ou un mot qui y mène | obtenu: rien dans Prosty ; il faut ouvrir la plakietka « Prosty » et passer en Pro
    symptome: perdu
    gravite: contourne-en-6-gestes | revu: oui: ecran 14 | banc?: non | promesse: -
  - geste: 53 | ecran.vu: 53 | cible: bouton « ■ Wszystko » @ 90,438 | geste.type: touche
    attendu: tout s'arrête d'un coup | obtenu: avec un départ à 2 ou 4 mesures la musique continue, et aucun mot ne dit que l'arrêt attend
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 48 | banc?: non | promesse: P075
  - geste: 44 | ecran.vu: 44 | cible: texte « REC » @ 1152,36 | geste.type: touche
    attendu: enregistrer depuis le silence, puis faire entrer les pistes une par une | obtenu: toutes les pistes partent ensemble dès REC ; il faut lancer une case avant
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 17 | cible: noms des pistes au-dessus des colonnes | geste.type: touche
    attendu: lire quelle colonne est quelle piste | obtenu: à l'image, de minuscules tirets illisibles et la ligne B à moitié cachée ; le plein écran (50) règle les deux
    symptome: texte-coupe
    gravite: contourne-en-1-gestes | revu: oui: ecran 38 | banc?: non | promesse: -
  - geste: 10 | ecran.vu: 10 | cible: noms des onglets sur le côté | geste.type: touche
    attendu: lire le nom sous chaque icône | obtenu: à l'image, de petits tirets sous les icônes ; j'ai deviné et ouvert Rytm
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 17 | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 38 | cible: bulles « Zatrzymaj wszystko » et « Zatrzymaj tę ścieżkę » | geste.type: touche
    attendu: chaque bulle au-dessus de son bouton | obtenu: décalées d'une colonne, elles se chevauchent ; « Ukryj podpisy » couvre le dernier ■
    symptome: cache
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 44 | ecran.vu: 44 | cible: texte « Nagranie bez przycisku M (wyciszenie). Przerwa: ■. » | geste.type: touche
    attendu: un texte qui nomme les boutons que je vois | obtenu: il parle d'un bouton M, à l'écran c'est un haut-parleur
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 61 | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: bouton « Start w rytmie: 1 takt » @ 135,117 | geste.type: touche
    attendu: voir la liste des départs et choisir | obtenu: chaque toucher passe au suivant ; cinq touchers pour revenir au premier
    symptome: incompris
    gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: P077
mots-faux:
  - ecran: 9 | vu: générique | attendu: un mot polonais (texte français dans l'interface polonaise)
  - ecran: 44 | vu: przycisku M | attendu: le haut-parleur affiché à l'écran
