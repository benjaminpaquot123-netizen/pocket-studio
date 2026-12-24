code testé : edd52d64f78d0a12bd7f1bca31f5b0cea4dddcd4
joué par : sous-agent neuf
siege: e | profil: t183-Be | lang: de | device: phone | font: 100 | mode: pro
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P044 | texte: « hör ohne, dann mit, gleich laut, dann behalten oder entfernen » | ecran: 37 | tenue: non | pourquoi: sur la carte « Das habe ich eingesetzt », l'écoute affiche « Mit dem Effekt ▸ Ohne den Effekt · gleich laut », l'ordre inverse (écrans 37 et 40) ; sur la carte des effets de Drums (écran 23), « Ohne ▸ Mit » est bien dans l'ordre promis
promesse: id=P045 | texte: - | ecran: - | tenue: pas vue | pourquoi: phrase jamais rencontrée, même en ouvrant « Wo wir stehen » (écrans 32 et 116)
perdu:
  - geste: #41 | ecran: 41, carte « Das habe ich eingesetzt » | je voulais: retirer l'écho de la Snare 2 et rester dans la liste | j'ai touché: « Entfernen » | attendu: la liste, avec l'écho retiré | obtenu: « Erledigt: Entfernen. » et la carte « Die Snare und der Clap » | gestes pour m'en sortir: 7 | genre: retour surprenant
  - geste: #91 | ecran: 91, carte mono | je voulais: valider puis passer à la vérification suivante | j'ai touché: « Geprüft » | attendu: la carte de vérification suivante | obtenu: retour à la carte de la Kick, il faut redescendre tout le plan | gestes pour m'en sortir: 6 | genre: retour surprenant
  - geste: #11 | ecran: 11, Guide ouvert | je voulais: lire la suite de la carte coupée | j'ai touché: « ↓ Weiter unten » | attendu: la carte descend | obtenu: c'est la page derrière qui descend | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Départ, « Mach mir einen Track », styles : 1 à 8
  - Struktur et Guide, carte de la Kick : 10
  - Comparaison des effets de Drums : 23
  - « Wo wir stehen » : 32 et 116
  - « Das habe ich eingesetzt » : 35
  - Mix : 54
  - Mehr : 57
  - Einstieg du deuxième morceau : 63
  - Notes : 71
  - Struktur du deuxième morceau : 74
  - Pegel und Master : 87
  - Carte mono : 89
  - « Neben einem Song, den du liebst » : 98
  - Effets de la piste Lead : 104
  - « Was spielt » : 110
maladresses:
  - geste: 109 | ouvert « Was spielt » par erreur, puis retour | l'appli m'a remis exactement au même endroit du Mix
  - geste: 99 | ouvert le sélecteur de fichiers pour une musique de référence, reparti sans rien choisir | rien de cassé, la carte du Guide est restée telle quelle
  - geste: 101 | retour pendant que le Guide était ouvert au milieu d'une carte | le Guide se replie ; rouvert, il est revenu sur la même carte (écran 112)
fonctions:
  - fonction: TUT-094 | trouvee: seul | gestes: 20 | marche: oui | facile: 4 | faite: 4 | preuve: #57 | pourquoi: Mehr → « Mein erster Song, mit dem Guide », puis les trois étapes son, mélodie, structure se cochent jusqu'à la Kick (écran 77) ; l'écran d'arrivée ne dit pas que c'est ce parcours et crée un morceau neuf au lieu de reprendre le mien
  - fonction: TUT-096 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 4 | preuve: #23 | pourquoi: ▶ à gauche de chaque proposition, « Ohne ▸ Mit · gleich laut » dit clairement ce qui joue ; le ▶ est loin du pouce droit
  - fonction: TUT-097 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #25 | pourquoi: un geste, « Erledigt: Kompakter. » avec Rückgängig et 29 → 32 % ; mais on est renvoyé à la carte de la Kick
  - fonction: TUT-104 | trouvee: seul | gestes: 13 | marche: en partie | facile: 3 | faite: 4 | preuve: #89 | pourquoi: « Stereo ▸ Mono · unverändert » marche, trouvé après avoir cherché en vain dans le Mix ; la comparaison à une chanson et son changement n'ont pas pu être jugés (#99, pas de fichier sur le banc), l'écoute téléphone n'a pas été essayée
  - fonction: TUT-106 | trouvee: seul | gestes: 12 | marche: oui | facile: 3 | faite: 3 | preuve: #52 | pourquoi: écoute, retrait puis « Zurücksetzen » répondent (« entfernt » affiché écran 51) ; chaque geste me jette hors de la liste, le mot est obscur, et je n'ai pas revu la ligne après la remise
creation: en partie | ce que j'ai fait: un afro house avec un son changé (Glocke), une note ajoutée et le Groove doublé (son, mélodie, structure changés, mission réussie selon le banc) ; Guide arrêté à 40 %, et le tri des effets a été fait sur le premier morceau, pas sur celui-ci
note-navigation: 3 | meilleur ecran: 23, on sait ce qu'on entend avant de choisir | pire ecran: 42, éjecté de la liste après « Entfernen » | phrase: Le Guide conseille bien, mais il me ramène à la Kick dès que je décide quelque chose.
abandon: jamais
incidents-banc:
  - geste: 99 | attente: 0 | vu: le sélecteur s'est ouvert, mais le banc ne propose aucune chanson hors Remix : comparaison à une référence et changement de référence non jugés
  - geste: 93 | attente: 0 | vu: faute du testeur, pas du banc : les gestes #93 et #94 sont partis dans le même message, donc #94 a été choisi sans avoir lu l'écran 94 ; quelques « regarde image » (vers #53, #57, #66, #74, #90) sont aussi partis avec le geste suivant, l'image n'a été lue qu'après
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : lecture de la fiche, des consignes et de mes propres captures, écriture de ce rapport
defauts:
  - geste: 41 | ecran.vu: 42 | cible: bouton « Entfernen » | geste.type: touche
    attendu: rester dans la liste des effets de la piste | obtenu: renvoyé à « Die Snare und der Clap », 7 gestes pour revenir ; pareil avec « Zurücksetzen »
    symptome: mauvais-ecran | gravite: contourne-en-7-gestes | revu: oui: ecran 53 | banc?: non | promesse: -
  - geste: 91 | ecran.vu: 92 | cible: bouton « Geprüft » | geste.type: touche
    attendu: la vérification suivante du même chapitre | obtenu: retour à la carte de la Kick, il faut redescendre le plan
    symptome: mauvais-ecran | gravite: contourne-en-6-gestes | revu: non | banc?: non | promesse: -
  - geste: 36 | ecran.vu: 37 | cible: « Mit dem Effekt ▸ Ohne den Effekt · gleich laut » | geste.type: touche
    attendu: d'abord sans, puis avec, comme le dit la carte | obtenu: l'étiquette annonce l'ordre inverse
    symptome: texte-faux | gravite: finition | revu: oui: ecran 40 | banc?: temps | promesse: P044
  - geste: 11 | ecran.vu: 12 | cible: texte « ↓ Weiter unten » | geste.type: touche
    attendu: la carte coupée du Guide descend | obtenu: la page derrière le Guide descend
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 29 | banc?: non | promesse: -
  - geste: 75 | ecran.vu: 76 | cible: « Break danach · 4 Takte » | geste.type: touche
    attendu: ajouter la partie que le Guide conseille | obtenu: trop haut pour le pouce droit ; j'ai pris « Duplizieren »
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 67 | ecran.vu: 68 | cible: « ● Meine Melodie aufnehmen » | geste.type: touche
    attendu: enregistrer la mélodie demandée par le Guide | obtenu: hors de portée du pouce droit ; j'ai dessiné une note à la place
    symptome: hors-pouce | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 58 | cible: « Mach mir einen Track · Schritt 1: Wähl einen Stil » | geste.type: touche
    attendu: un écran qui annonce le premier morceau avec le Guide | obtenu: l'écran ordinaire de création, à moitié vide, sans un mot du Guide
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 77 | ecran.vu: 78 | cible: « Die Einstellung ist hier. Der Guide wartet… » | geste.type: touche
    attendu: la bulle disparaît quand je change d'onglet | obtenu: elle reste affichée dans le Mix, où elle ne montre plus rien
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 97 | ecran.vu: 98 | cible: « Guide · Die Kick: Sound, Pattern, wo sie spielt » | geste.type: touche
    attendu: l'en-tête nomme la carte affichée | obtenu: il dit toujours « Die Kick » sur la carte de comparaison à une chanson ; ce long titre se coupe aussi mal en deux lignes (écran 10)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 112 | banc?: non | promesse: -
mots-faux:
  - ecran: 52 | vu: « Zurücksetzen » (se lit « réinitialiser ») | attendu: « Wieder einsetzen »
  - ecran: 42 | vu: « Erledigt: Entfernen. » (ne dit pas quoi) | attendu: « Echo von Snare 2 entfernt »
  - ecran: 64 | vu: « Diesen Sound behalten » (ici : mettre en favori ; dans le Guide : valider l'étape) | attendu: « Als Favorit merken »
