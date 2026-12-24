code testé : b2c20444794373f77fa829801bfc34ccf0d971f5
joué par : sous-agent neuf
siege: d | profil: t183-Ed | lang: pt-BR | device: phoneLand | font: 100 | mode: simple
mission: synthe | buts: son, regle, garde
promesse: id=P053 | texte: « Escrever uma melodia para mim » | ecran: 62 | tenue: oui | pourquoi: un toucher crée une piste Melodia déjà écrite, le message le dit, et ↶ l'enlève
promesse: id=P058 | texte: « Acordes » | ecran: 6 | tenue: pas vue | pourquoi: première moitié tenue (un toucher = 3 notes, écrans 8 et 104) ; « copier sur les mesures suivantes » jamais vu, seulement « Duplicar », « Copiar », « Colar comp. 3 » (écran 101)
perdu:
  - geste: 11 | ecran: 12 Teclado > Notas | je voulais: descendre dans la page | j'ai touché: dessin « Grade de notas » | attendu: la page défile | obtenu: la grille défile, et trois notes sonnent ; il faut attraper une bande étroite autour | gestes pour m'en sortir: 7 | genre: trop de pas
  - geste: 30 | ecran: 31 Teclado > Notas, O SOM | je voulais: voir les réglages du son | j'ai touché: (glissé vers le bas de la page) | attendu: les réglages du son | obtenu: un panneau « Teclado » s'ouvre seul et couvre tout ; il revient aux écrans 40, 45 et 61 | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 34 | ecran: 35 Mix | je voulais: trouver une ambiance pour ma piste | j'ai touché: onglet « Mix » | attendu: une ambiance toute prête | obtenu: rien de tel dans Mix, le menu ⋮ de la piste, « Som », Minha música, les curseurs, l'aide « ? » ni le Guia | gestes pour m'en sortir: 25 | genre: introuvable
  - geste: 105 | ecran: 106 Teclado > Notas | je voulais: voir ce qu'il y a sous la grille | j'ai touché: dessin « Si3 » | attendu: la page descend | obtenu: la grille défile et des notes sonnent | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 112 | ecran: 113 Teclado > Notas, en enregistrement | je voulais: jouer ma mélodie | j'ai touché: bouton « Uma melodia no teclado » | attendu: un clavier | obtenu: l'enregistrement tourne sans aucun clavier à l'écran | gestes pour m'en sortir: 3 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Choix Simples ou Pro : 4
  - Ritmo : 5
  - Teclado (clavier) : 6
  - Teclado > Notas : 9
  - Escala e acordes : 19
  - Panneau flottant Teclado : 31
  - Mix : 35
  - Menu ⋮ de la piste : 41
  - Trocar o som : 42
  - Feuille Som : 46
  - Minha música : 49
  - Panneau des curseurs de la piste : 51
  - Aide « ? » : 54
  - Menu Mais : 56
  - Guia : 57
  - + Faixa : 62
  - Guardar este som (nom) : 73
  - O que você quer gravar? : 81
maladresses:
  - geste: 62 | j'ai fait écrire une mélodie puis je l'ai annulée | oui : le message annonce « Desfazer », ↶ enlève la piste et dit « Desfeito: as notas »
  - geste: 110 | j'ai éteint « Acordes » dans Notas en croyant l'éteindre partout | non : celui du clavier est resté allumé, sans rien dire
  - geste: 107 | j'ai glissé dans le mauvais sens et perdu la barre d'outils | non : rien ne ramène en haut de la page
fonctions:
  - fonction: SYN-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #92 | pourquoi: toucher le nom de la piste suffit, les notes affichées suivent ; mais ● change de piste sans prévenir
  - fonction: SYN-136 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #71 | pourquoi: « Aleatório » change le son mais ne dit pas lequel est sorti
  - fonction: SYN-086 | trouvee: seul | gestes: 15 | marche: oui | facile: 3 | faite: 3 | preuve: #23 | pourquoi: les accords sont écrits (12 notes, écran 97), mais loin en bas de Notas et sans aucun message
  - fonction: SYN-087 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #26 | pourquoi: arpège, vitesse et strum se choisissent pendant que ça joue ; « Strum » n'est pas expliqué
  - fonction: SYN-018 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #117 | pourquoi: chaque touche sonne et se compte (« Seu take: 1 nota ») ; l'accord resté allumé m'a gêné pour la mélodie
  - fonction: MOR-096 | trouvee: non | gestes: 25 | marche: pas jugé | facile: 0 | faite: - | preuve: #34 | pourquoi: cherchée dans sept endroits, aide comprise, jamais vue ; mode Pro pas essayé
creation: en partie | ce que j'ai fait: accords tristes (Dó menor, i–VI–III–VII) en arpège ↑↓ avec « Pad quente », un son tiré au hasard gardé sous « Som do bar », deux accords et une note de mélodie joués dessus ; pas d'ambiance, mélodie à peine commencée
note-navigation: 2 | meilleur ecran: O que você quer gravar? (81) | pire ecran: Teclado > Notas en paysage (9 à 34) | phrase: tout est là, mais je passe mon temps à faire défiler une page trop longue par une fente trop étroite
abandon: ecran 118 | parce que budget de gestes fini, enregistrement encore en cours
incidents-banc:
  - geste: 0 | attente: 0 | vu: numérotation : les gestes sont comptés « écran moins 1 » (le geste 7 mène à l'écran 8), l'écran ne donnant pas de « #N » séparé
  - geste: 117 | attente: 0 | vu: le banc a fermé le siège au geste suivant (« abandon : budget, 120 gestes, 117 faits ») : ma dernière note n'a pas été jouée
  - geste: 117 | attente: 0 | vu: verdict du banc : « mission synthe : partielle (un son sur une seule piste avec des notes (2 piste(s) de synthé jouée(s))) » ; à l'écran j'ai pourtant vu un son choisi (45), des réglages changés pendant la lecture (27, 28, 30) et un son gardé sous un nom (77)
  - geste: 62 | attente: 0 | vu: message « 4 compassos », compteur passé de /4 à 6/8, revenu à /4 après ↶ ; famille chiffres, sans gravité (banc?: son)
  - geste: 8 | attente: 0 | vu: une image refusée : plafond d'images atteint
  - geste: 111 | attente: 0 | vu: écart de ma part : gestes 110 et 111 envoyés ensemble sans lire l'écran 111 entre les deux ; même écart vers les gestes 7, 18 et 22
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : lecture du brief, des consignes et de ce rapport (cat) ; au tout début, avant d'avoir lu l'interdit, un git status, un git log et des ls des dossiers d3 et briefs ; lecture des images du siège ; écriture de ce rapport
defauts:
  - geste: 63 | ecran.vu: 64 | cible: « Entendi » | geste.type: touche
    attendu: le message se ferme | obtenu: rien, tant que le panneau Teclado est ouvert ; le message cache les touches et reste affiché même après l'annulation ; panneau fermé, « Entendi » marche (79)
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 67 | banc?: non | promesse: P053
    (doute : le banc dit qu'un autre élément prend le toucher, alors que l'image 64 montre le message au-dessus)
  - geste: 81 | ecran.vu: 82 | cible: bouton « Minha melodia Som do bar » ⋮ | geste.type: touche
    attendu: j'enregistre sur la piste choisie, « Melodia », qui était vide | obtenu: une piste de plus, « Minha melodia », est créée et choisie sans le dire ; au second essai, « Melodia » choisie, l'enregistrement repart encore sur « Minha melodia »
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 113 | banc?: non | promesse: -
  - geste: 112 | ecran.vu: 113 | cible: bouton « Uma melodia no teclado » | geste.type: touche
    attendu: le clavier apparaît | obtenu: depuis Notas, panneau fermé, l'enregistrement démarre sans clavier à l'écran
    symptome: cache
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 110 | ecran.vu: 116 | cible: bouton « Acordes » [sélectionné] | geste.type: touche
    attendu: un seul réglage « Acordes » | obtenu: deux boutons du même nom ; éteint dans Notas, encore allumé au-dessus du clavier
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P058
  - geste: 30 | ecran.vu: 31 | cible: titre « O SOM » | geste.type: glisse
    attendu: voir les réglages du son | obtenu: le panneau Teclado s'ouvre seul et couvre toute la section en paysage
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 40 | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 35 | cible: onglet « Mix » | geste.type: touche
    attendu: le nom de chaque piste avec son curseur | obtenu: Mix s'ouvre déjà défilé, curseurs sans nom ; il faut remonter pour lire « Bateria, Acid 303, Synth, Saída »
    symptome: sans-nom
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 6 | ecran.vu: 7 | cible: onglet « Teclado » | geste.type: touche
    attendu: lire le nom des onglets de gauche | obtenu: un minuscule trait illisible sous chaque icône
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 18 | banc?: non | promesse: -
  - geste: 23 | ecran.vu: 24 | cible: texte « Acordes » (ligne « Criar ») | geste.type: touche
    attendu: un mot qui dit que les accords sont écrits | obtenu: aucun message, l'écran se décale seulement
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 71 | ecran.vu: 72 | cible: « Aleatório » | geste.type: touche
    attendu: le nom du son tiré | obtenu: la sélection disparaît, aucun nom ni message
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 87 | vu: Strum | attendu: Dedilhado (ou Batida)
