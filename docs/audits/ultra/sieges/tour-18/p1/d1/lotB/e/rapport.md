code testé : 8a416633a656f9f60bd3fce6f82d27a8ebc14e80
joué par : sous-agent neuf
siege: e | profil: t181-Be | lang: fr | device: tablet11Land | font: 130 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P024 | texte: Structure : les parties du morceau sur la ligne du temps ; deux touches sur un bloc l'ouvrent. | ecran: 94 | tenue: oui | pourquoi: en mode Pro, la ligne du temps montre les parties (81) et deux touches sur le bloc Lead de « F · Intro 3 » ont ouvert ses notes (#83, écran 84)
promesse: id=P038 | texte: Duplique ta partie et change-la : un couplet, un refrain. Donne-leur un nom pour t'y retrouver. | ecran: - | tenue: pas vue | pourquoi: phrase jamais rencontrée (visite rapide lue en entier, « J'apprends » non suivi) ; copier, nommer et changer la copie a marché quand même (#34, #44, #67)
perdu:
  - geste: #18 | ecran: 18 Nommer la partie | je voulais: appeler Refrain tout le bloc « C · Drop 32 mes. » | j'ai touché: texte « Valider » | attendu: le bloc entier s'appelle Refrain | obtenu: le bloc éclate en Refrain, Drop 2, Drop 3, Drop 2 | gestes pour m'en sortir: 0 (laissé comme ça) | genre: retour surprenant
  - geste: #27 | ecran: 28 Mon morceau, bas de la liste | je voulais: choisir quelle partie copier | j'ai touché: rien, j'ai lu « + Nouvelle partie (copie de J · Drop 2) » | attendu: un choix de la partie à copier à cet endroit | obtenu: le bouton copie la partie qui joue ; il a fallu faire jouer le couplet d'abord | gestes pour m'en sortir: 6 | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 2
  - Choix du style : 3
  - Mon morceau : 8
  - Panneau d'une partie : 10
  - Nommer la partie : 12
  - Guide ouvert : 55
  - Choix du son de la mélodie : 56
  - Clavier : 59
  - Grille des notes : 60
  - Menu Partie à modifier : 64
  - Étiquettes du « ? » : 72
  - Jouer depuis… : 74
  - Mode de ce morceau : 80
  - Structure, ligne du temps (Pro) : 81
  - Aide de la ligne du temps : 82
  - Notes en Pro : 84
  - Plus et Aide : 90
  - Visite rapide : 91
maladresses:
  - geste: #24 | touché « − » là où il était avant ; la liste avait glissé après « + » | pas aidé : rien ne s'est passé, j'ai revisé (#25)
  - geste: #39 | touche retour au milieu du renommage | dialogue et panneau fermés sans rien dire, nom inchangé, rien de perdu
  - geste: #52 | monté la partie un cran de trop | aidé : « Descendre » est juste à côté (#53)
  - geste: #92 | retouché « Suivant » au même endroit dans la visite | pas aidé : le bouton avait descendu, rien ne s'est passé
fonctions:
  - fonction: MOR-002 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #21 | pourquoi: les « + Couplet » sont tout en bas de la liste ; la partie se range avant la Fin, sans message
  - fonction: MOR-003 | trouvee: seul | gestes: 7 | marche: oui | facile: 3 | faite: 3 | preuve: #34 | pourquoi: copie et partie vide (#48) créées ; la copie part de la partie qui joue, et rien n'annonce la nouvelle partie
  - fonction: MOR-005 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #30 | pourquoi: ▶ sur la partie joue de là ; « Jouer depuis… » marche aussi (Refrain #74, du début #77)
  - fonction: MOR-006 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #23 | pourquoi: + donne × 2, − revient à × 1 (#25) ; la légende dessous est obscure
  - fonction: MOR-010 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 3 | preuve: #13 | pourquoi: noms tout prêts, très bien ; mais un bloc qui cache plusieurs parties éclate quand on le nomme
  - fonction: MOR-040 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #51 | pourquoi: Monter et Descendre marchent ; le panneau cache la liste, on ne voit bouger qu'un numéro
creation: finie | ce que j'ai fait: l'appli m'a donné une chanson entière, pas une seule partie ; j'ai nommé couplet et refrain et fini par Couplet, Refrain, Couplet 2 (copie avec 3 notes à moi), Pont, Refrain, Fin, avec un autre son de mélodie
note-navigation: 4 | meilleur ecran: Nommer la partie | pire ecran: le bas de la liste de Mon morceau | phrase: ça joue tout de suite et je trouve tout, mais la liste est longue et un bloc peut en cacher quatre
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucun gel ; le banc a rendu un écran à chaque geste ; `fin` : mission réussie (son, mélodie et structure changés)
  - geste: - | attente: 0 | vu: outils hors `human-act.py` : Read sur les images de mon siège et sur la consigne ; Bash (ls, cat, grep, tail) sur mon dossier, dont mon journal et mes écrans ; Bash et un court python en ligne pour écrire ce rapport ; au départ un `ls` du dossier lotB, hors de mon siège, sans lire le contenu d'un autre siège
defauts:
  - geste: #111 | ecran.vu: 112 | cible: texte « A · Intro 32 mes.  ·  Voir les bouts (5) » | geste.type: touche
    attendu: ⋮ puis Renommer nomme le bloc affiché en entier | obtenu: la carte « A · Intro » ouvre « E · Intro 2 » ; seuls ses 8 mes. changent de nom et la carte se coupe en « E · Groove 8 mes. » et « A · Intro 24 mes. » (1re fois : C · Drop, #18, écran 19)
    symptome: incompris | gravite: finition | revu: oui: ecran 112 | banc?: non | promesse: -
  - geste: #93 | ecran.vu: 94 | cible: bouton « Suivant » | geste.type: touche
    attendu: la visite nomme les vrais onglets du mode simple | obtenu: « n'en garde que quatre : Mon morceau, Rythme, Clavier, Partager » alors qu'il y en a cinq, avec Mix (écran 103), et que le choix du mode dit « 5 onglets » (écran 80)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #59 | ecran.vu: 60 | cible: bouton « Notes » | geste.type: touche
    attendu: voir assez de notes pour dessiner une mélodie | obtenu: réglages au-dessus, il reste environ 5 notes visibles en bas de l'écran
    symptome: cache | gravite: finition | revu: oui: ecran 66 | banc?: non | promesse: -
  - geste: #27 | ecran.vu: 28 | cible: bouton « + P · Fill » | geste.type: glisse
    attendu: savoir quel Fill ou quel Crash j'ajoute | obtenu: deux « Crash » et six « Fill », seule la lettre change
    symptome: incompris | gravite: finition | revu: oui: ecran 71 | banc?: non | promesse: -
  - geste: #27 | ecran.vu: 28 | cible: bouton (barres de son) «   Ce qui joue dans J · Drop 2 » | geste.type: glisse
    attendu: le nom de la partie en entier | obtenu: à l'image, « Ce qui joue dans J · Dro… », nom coupé
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #27 | ecran.vu: 28 | cible: texte « − / + : répétitions. Gris : durée fixée (conseillée ou Live) ou 1 seule fois. » | geste.type: glisse
    attendu: une phrase simple qui dit pourquoi « − » est gris | obtenu: « durée fixée (conseillée ou Live) » ne me dit rien
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 37 | vu: Partie 43 · V | attendu: Partie 22, comme dans la liste (écran 36)
