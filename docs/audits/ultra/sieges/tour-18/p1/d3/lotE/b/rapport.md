code testé : 4f22d773b4d73a832861e857c5f539427fdaa65e
joué par : sous-agent neuf

siege: b | profil: t181-Eb | lang: fr | device: phone360 | font: 200 | mode: pro
mission: premier-morceau | buts: son, partie, partage
promesse: id=P020 | texte: « ↶ ↷ Annuler et rétablir : on peut toujours revenir en arrière. » / « Une erreur ? ↶ répare tout, autant de fois que tu veux. » (phrases du brief, pas rencontrées à l'écran) | ecran: 27 | tenue: non | pourquoi: annuler et rétablir marchent (#24, #82, #83 annulent, #27 et #84 rétablissent), mais en gros texte aucun bouton ↶ ↷ n'est visible ; je ne les ai touchés que grâce aux coordonnées du texte du banc
promesse: id=P010 | texte: « Ouvrir un autre morceau, le copier ou le renommer. » | ecran: 15 | tenue: oui | pourquoi: ouvrir et copier marchent, « Renommer » est au menu mais je ne l'ai pas essayé ; la copie se fait sans rien montrer (voir défauts)
perdu:
  - geste: 6 | ecran: 7 Mes projets | je voulais: dupliquer mon morceau | j'ai touché: texte « Dupliquer » @ 312,718 | attendu: voir la copie ou un message | obtenu: le même écran, rien ; j'ai recommencé (#11) et je me suis retrouvé avec deux copies, vues seulement en revenant par l'accueil (écran 16) | gestes pour m'en sortir: 9 | genre: perdu
  - geste: 17 | ecran: 17 Mes projets | je voulais: ouvrir la bonne copie | j'ai touché: bouton « Mon premier rythme (copie) à l'instant · 120 BPM · Boucle de 1 mes. » | attendu: distinguer les morceaux | obtenu: à l'œil le nom s'arrête à « Mon premier ryth… » ; il faut ouvrir pour savoir | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 23 | ecran: 24 Sons | je voulais: annuler | j'ai touché: à côté de l'icône ↶ « Annuler » @ 187,939 | attendu: un bouton ↶ | obtenu: à l'image, un point entre « Morceaux » et « le morceau », rien à viser | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 26 | ecran: 27 à 32 Plus | je voulais: retrouver le morceau d'avant la séance | j'ai touché: onglet ⋮ « Plus » | attendu: une ligne « versions » ou « revenir en arrière » | obtenu: rien de tel dans ce que j'ai fait défiler ; c'est dans le ⋮ du morceau, sur « Mes projets » | gestes pour m'en sortir: 11 | genre: introuvable
  - geste: 33 | ecran: 34 Structure | je voulais: ouvrir le ⋮ du morceau | j'ai touché: icône ⋮ [coupé] @ 486,887 | attendu: le menu | obtenu: la liste se ferme et le morceau s'ouvre | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: 38 | ecran: 39 Mes projets | je voulais: ouvrir la copie d'avant la séance | j'ai touché: le message « Copie faite : … Touche-la pour l'ouvrir. » | attendu: ouvrir la copie | obtenu: le message part, la copie n'est pas à l'écran ; elle est plus haut dans la liste | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 45 | ecran: 46 Mes projets | je voulais: la corbeille | j'ai touché: j'ai fait défiler la liste | attendu: une corbeille visible en arrivant | obtenu: elle est tout en bas, repliée, dans une petite fenêtre de liste ; une fois dépliée (#48) rien ne bouge, il faut encore défiler | gestes pour m'en sortir: 5 | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Sons : 2
  - Mes projets : 3
  - Menu ⋮ d'un morceau : 6
  - Structure, Parties : 19
  - Menu « Partie à modifier » : 22
  - Plus : 27
  - Corbeille dépliée : 49
  - « Supprimer définitivement ? » : 58
  - « Vider la corbeille ? » : 67
  - Nouveau morceau : 74
  - Simple ou Pro ? : 75
  - Guide ouvert : 76
  - Prêt à partager ? : 87
maladresses:
  - geste: 33 | j'ai visé le ⋮ coupé par le haut de la liste et j'ai ouvert le morceau à la place | pas d'aide, mais rien de perdu : « Morceaux » ramène à la liste
  - geste: 58 | je suis parti au milieu de « Supprimer définitivement ? » avec le retour | l'appli m'a aidé : la question se ferme, le morceau est toujours dans la corbeille
  - geste: 23 | j'ai touché juste à côté de ↶ | rien ne se passe, aucun signe
fonctions:
  - fonction: ACC-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #1 | pourquoi: grande carte « Continuer » dès l'accueil, avec le nom et « Sauvegardé »
  - fonction: ACC-045 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 3 | preuve: #50 | pourquoi: « Restaurer » remet le morceau dans la liste, mais la corbeille est tout en bas, son libellé est écrasé et aucun message ne confirme
  - fonction: ACC-046 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #67 | pourquoi: un seul effacé (#61) puis corbeille vidée (#67), 2 gestes chacun, question claire à chaque fois ; la petite poubelle à croix se devine
  - fonction: ACC-042 | trouvee: seul | gestes: 11 | marche: oui | facile: 3 | faite: 3 | preuve: #37 | pourquoi: cherché d'abord dans « Plus » ; la copie ouverte (écrans 71-72) est bien sans mes ajouts, mais son nom est abîmé et elle arrive hors de vue
  - fonction: ACC-034 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #17 | pourquoi: « Morceaux » puis toucher le morceau ; les noms coupés empêchent de choisir, et on ne voit qu'un morceau et demi à la fois
  - fonction: ACC-002 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 4 | preuve: #75 | pourquoi: style touché, morceau complet ; il se met à jouer tout seul et le Guide ouvert prend une bonne part de l'écran
creation: finie | ce que j'ai fait: à l'arrivée un seul morceau et pas de corbeille visible, donc j'ai fabriqué la situation (copie jetée puis restaurée, autre copie modifiée puis reprise d'avant la séance), fait le ménage et commencé un Lo-fi hip-hop à l'intro doublée ; pas partagé
note-navigation: 3 | meilleur ecran: Nouveau morceau (74) | pire ecran: Mes projets (17) | phrase: « Tout y est, mais je regarde mes morceaux par le trou de la serrure. »
abandon: jamais
incidents-banc:
  - geste: 88 | attente: 0 | vu: feuille « Prêt à partager ? » : gestes 88 à 92 refusés par le banc (« un autre élément est dessiné par-dessus ce point et prend le toucher »), puis siège arrêté par le banc (« rien ne change, 5 écrans identiques ») à l'écran 93 sur 120 gestes ; le glissement 87, au même endroit de la feuille, était passé. But « partage » non atteint pour cette raison, ce n'est pas un défaut constaté de l'appli
  - geste: 59 | attente: 0 | vu: commande fausse de ma part (« touch 1 1 »), comptée comme un écran (60), sans effet
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat du brief et des consignes ; au départ, ls du dossier d3, lecture de ETAT.md, git status et git branch (hors consigne, avant de l'avoir lue) ; lecture des images du siège, de start.txt, journal.txt et mesures.json ; écriture de ce rapport
  - geste: - | attente: 0 | vu: verdict du banc : mission partielle, « morceau ≥ 3 parties et ≥ 2 min : oui ; fichier partagé : non »
defauts:
  - geste: 23 | ecran.vu: 27 | cible: icône ↶ « Annuler » @ 187,939 | geste.type: touche
    attendu: deux boutons ↶ et ↷ visibles et assez gros pour le doigt | obtenu: en gros texte ils sont écrasés entre « Morceaux » et « le morceau », invisibles à l'image ; « Partager » @ 528,939 ne se voit pas non plus, au bord droit ; pas vu d'autre bouton Annuler dans Sons, Structure et Plus
    symptome: cache | gravite: mission-impossible | revu: oui: ecran 33 | banc?: non | promesse: P020
  - geste: 6 | ecran.vu: 7 | cible: texte « Dupliquer » @ 312,718 | geste.type: touche
    attendu: la copie apparaît ou un message le dit | obtenu: rien ne change ; la copie est rangée au-dessus, hors de vue, alors on recommence et on en a deux
    symptome: rien | gravite: contourne-en-9-gestes | revu: oui: ecran 12 | banc?: non | promesse: P010
  - geste: 16 | ecran.vu: 17 | cible: bouton « Mon premier rythme (copie) à l'instant · 120 BPM · Boucle de 1 mes. » @ 270,1002 | geste.type: glisse
    attendu: lire le nom entier pour choisir le bon morceau | obtenu: « Mon premier ryth… », et « Mon pre… » pour le morceau ouvert ; la copie et la copie 2 se lisent pareil
    symptome: texte-coupe | gravite: contourne-en-1-gestes | revu: oui: ecran 33 | banc?: non | promesse: P010
  - geste: 2 | ecran.vu: 3 | cible: bouton « Mon premier rythme OUVERT à l'instant · 120 BPM · Boucle de 1 mes. » [coupé] @ 270,1017 | geste.type: touche
    attendu: voir la liste de mes morceaux sur « Mes projets » | obtenu: les quatre gros boutons restent fixes et prennent les trois quarts de l'écran ; la liste défile dans une bande en bas, un morceau et demi à la fois, avec des ⋮ coupés qu'on rate (#33)
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui: ecran 33 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: texte « Copie faite : « Mon premier rythme ( (avant la séance) ». Touche-la pour l'ouvrir. » @ 270,987 | geste.type: touche
    attendu: un nom propre, « Mon premier rythme (copie) (avant la séance) » | obtenu: « Mon premier rythme ( (avant la séance) », une parenthèse ouverte et un mot perdu ; le nom reste ainsi dans la liste et dans le morceau
    symptome: texte-faux | gravite: finition | revu: oui: ecran 71 | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 39 | cible: texte « Copie faite : « Mon premier rythme ( (avant la séance) ». Touche-la pour l'ouvrir. » @ 270,987 | geste.type: touche
    attendu: ouvrir la copie, ou la voir juste dessous | obtenu: le message disparaît sans rien ouvrir (ou s'est effacé au même moment) et la copie est au-dessus, hors de vue
    symptome: perdu | gravite: contourne-en-1-gestes | revu: non | banc?: temps | promesse: -
  - geste: 43 | ecran.vu: 44 | cible: texte « « Mon premier rythme (copie 2) » est dans la corbeille (30 jours). » @ 138,1017 | geste.type: touche
    attendu: lire où est parti le morceau | obtenu: le message couvre toute la liste et s'arrête à « est dans la » : le mot « corbeille » et les 30 jours sont coupés
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 50 | cible: texte « ▾ Corbeille (1) gardés 30 jours » [coupé] @ 69,922 | geste.type: glisse
    attendu: lire « Corbeille (1) gardés 30 jours » | obtenu: pastille très étroite à gauche de « Vider la corbeille » : le bas ne montre que « ga » ; je n'ai pas l'image du haut de la pastille
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 67 | banc?: non | promesse: -
  - geste: 87 | ecran.vu: 88 | cible: texte « 17 passages · 7 parties différentes » [coupé] @ 200,922 | geste.type: glisse
    attendu: une phrase lisible | obtenu: colonne si étroite que le mot est haché : « diff / ére / nte / s »
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 93 | banc?: non | promesse: -
  - geste: 1 | ecran.vu: 2 | cible: bouton « A » ▾ @ 330,150 | geste.type: touche
    attendu: lire la partie en cours, « A » | obtenu: à l'image la pastille ne montre que deux points « .. »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 38 | vu: « Mon premier rythme ( (avant la séance) » | attendu: « Mon premier rythme (copie) (avant la séance) »
