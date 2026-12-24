code testé : cc3d34cc0a64e1da36286df35969be27f5cab745
joué par : sous-agent neuf

siege: e | profil: t183-De | lang: it | device: phone411 | font: 100 | mode: pro
mission: projet-vide | buts: pistes (atteint : 6 pistes), parties (atteint : 8 parties), export (atteint : Il-mio-brano-20261224-060558.m4a) ; verdict du banc : reussie
promesse: id=P023 | texte: « Tocca una parte per regolarne la durata; ▶ suona il brano da lì. » | ecran: 73 (relu 113) | tenue: oui | pourquoi: ▶ de B fait partir le morceau de B, mesure 9 (#74), et « Suona da… » > E le fait partir de E, mesure 17 (#97). La phrase exacte du brief n'a pas été vue : ici c'est ▶ qui joue, toucher la partie règle sa durée
perdu:
  - geste: 9 | ecran: 9 panneau Tempo | je voulais: les temps par mesure | j'ai touché: bouton « 140  BPM » | attendu: tempo et mesure au même endroit | obtenu: le tempo seul ; la mesure est dans Struttura > Parti | gestes pour m'en sortir: 3 | genre: introuvable
  - geste: 58 | ecran: 58 Linea del tempo | je voulais: glisser la brique B sur une autre partie | j'ai touché: dessin « Linea del tempo » | attendu: la brique suit le doigt | obtenu: la vue défile et le bouton » s'éteint tout seul | gestes pour m'en sortir: 15 (échange fait au #73 par « Sposta giù ») | genre: introuvable
  - geste: 64 | ecran: 64 Linea del tempo | je voulais: choisir combien de briques je vois | j'ai touché: icône ⇕ | attendu: plus ou moins de briques | obtenu: des pistes plus hautes | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 66 | ecran: 66 Linea del tempo | je voulais: choisir la brique C | j'ai touché: une brique de C, piste Batteria | attendu: la brique est choisie | obtenu: « “Batteria” non suona più in “C”. » | gestes pour m'en sortir: 1 (Annulla) | genre: retour surprenant
  - geste: 90 | ecran: 90 Struttura | je voulais: fermer le menu « Svuota la casella » | j'ai touché: retour | attendu: rester dans Live | obtenu: menu fermé, mais je suis dans Struttura | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 92 | ecran: 92 Live, Blocchi | je voulais: un menu pour déplacer la partie | j'ai touché: appui long sur la lettre A | attendu: un menu | obtenu: la ligne A part en boucle | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 111 | ecran: 111 accueil | je voulais: revenir de Mix à Suoni | j'ai touché: retour | attendu: Suoni | obtenu: l'accueil « Cosa vuoi fare? » ; « Continua » rend tout intact | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - accueil : 1, 111
  - styles : 3
  - Tempo : 9
  - Struttura, Parti : 12, 73, 100, 113
  - Struttura, Linea del tempo : 57, 65, 114
  - Linea del tempo en plein écran : 80
  - Suoni, batterie : 15
  - Suoni, Acid 303 : 23
  - Suoni, notes : 31, 109
  - Live, Blocchi : 84, 91
  - Mix : 110
  - Condividi : 105
  - fichier prêt : 108
maladresses:
  - geste: 90 | menu « Svuota la casella » ouvert puis abandonné par retour | rien de vidé, mais l'appli m'a sorti de Live sans le dire (pareil au #95)
  - geste: 110 | mauvais onglet, Mix au lieu de Struttura, puis retour | l'appli ne m'a pas ramené à l'onglet d'avant mais à l'accueil ; « Continua » et « Salvato proprio ora » m'ont rassuré
fonctions:
  - fonction: MOR-001 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #57 | pourquoi: deux onglets côte à côte, aller #57, retour #68 ; mais la hauteur des pistes et le zoom sont perdus à chaque passage
  - fonction: MOR-015 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: « Alla fine: ricomincia » se lit d'un coup ; le morceau est bien reparti du début (F au #76, C mesure 7 au #78)
  - fonction: MOR-016 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 3 | preuve: #101 | pourquoi: « resta sulla mia parte » tient dans Suoni (F pendant que H joue, #103) et » fait suivre la vue ou non (#76, #78) ; mais « Cosa suona in H » suit quand même, et » ne porte pas de nom hors du plein écran
  - fonction: MOR-017 | trouvee: seul | gestes: 3 | marche: oui | facile: 3 | faite: 3 | preuve: #13 | pourquoi: cherché d'abord dans Tempo ; 3/4 donne 12 pas à la batterie (#15), mais l'Acid 303 montre encore 16 cases
  - fonction: MOR-019 | trouvee: aide | gestes: 24 | marche: pas jugé | facile: 2 | faite: - | preuve: #81 | pourquoi: seule l'aide du plein écran dit « Pressione lunga poi trascina », geste que le banc ne sait pas faire d'un trait ; glisser simplement ne déplace rien (#58, #61, #86) ; B et C échangées par ⋮ > « Sposta giù » (#73) ; remplacer une partie par une autre : pas essayé
  - fonction: MOR-024 | trouvee: seul | gestes: 2 | marche: oui | facile: 3 | faite: 4 | preuve: #85 | pourquoi: « Caselle − 8 + » dans Live passe à 6, réglage gardé au retour (#91) ; cherché d'abord sur la ligne du temps (⇕ #64, loupe #65)
creation: finie | ce que j'ai fait: une valse à 3/4, 140 BPM, 6 pistes, 8 parties, 32 mesures, qui recommence à la fin, B et C échangées (par le menu, pas en glissant), exportée en M4A
note-navigation: 3 | meilleur ecran: Struttura > Parti (mesure, fin du morceau, ordre, tout au même endroit) | pire ecran: Linea del tempo (glisser ne déplace rien, un simple toucher coupe une piste) | phrase: J'ai fini ma valse sans me perdre longtemps, mais déplacer une partie au doigt reste un secret et le bouton retour m'emmène ailleurs que prévu.
abandon: jamais
incidents-banc:
  - geste: 10 | attente: 0 | vu: faute du testeur, pas de l'appli : deux gestes (#10, #11) dans un même message ; le second, à l'aveugle, a touché le pad Cowbell car le panneau Tempo s'était fermé seul
  - geste: 65 | attente: 0 | vu: faute du testeur : le geste et la demande d'image dans un même message ; sans effet sur l'écran
  - geste: 19 | attente: 0 | vu: numéro sans rapport avec un incident : outils employés hors de human-act.py = Read (brief, consignes, images et rapport de mon siège) et Write (ce rapport)
  - geste: 81 | attente: 0 | vu: limite du banc : pas de geste « appui long puis glisser » en un seul mouvement, donc le glisser de MOR-019 n'est pas jugé
defauts:
  - geste: 90 | ecran.vu: 90 | cible: menu « Svuota la casella / Annulla » | geste.type: retour
    attendu: le menu se ferme et je reste dans Live | obtenu: le menu se ferme et l'appli passe à Struttura
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 95 | banc?: non | promesse: -
  - geste: 81 | ecran.vu: 81 | cible: bouton « ? » de la ligne du temps, de IL BRANO et de Live | geste.type: touche
    attendu: l'aide de chaque écran dit comment déplacer une partie en glissant | obtenu: seule l'aide du plein écran le dit (« Pressione lunga poi trascina: su una bandierina, sposta la parte ») ; celles des #62, #69 et #87 n'en parlent pas
    symptome: sans-aide | gravite: contourne-en-15-gestes | revu: oui: ecran 87 | banc?: non | promesse: -
  - geste: 75 | ecran.vu: 75 | cible: onglet « Linea del tempo » | geste.type: touche
    attendu: la hauteur des pistes et le zoom que j'avais réglés | obtenu: tout est revenu au réglage de départ après un passage par « Parti »
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 117 (hauteur ; le zoom, vu une seule fois) | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 31 | cible: texte « Melodia scritta: 4 battute », boucle « 11 batt. » | geste.type: touche
    attendu: une boucle de 4 mesures en 3/4, comme annoncé | obtenu: la boucle affiche 11 mesures ; ramenée à 4 à la main, il reste 15 notes sur 32 sans un mot
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: oui: ecran 38 (autre piste) | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 24 | cible: grille de l'Acid 303 en 3/4 | geste.type: touche
    attendu: 12 cases par mesure, comme la batterie | obtenu: 16 cases, aucune longueur choisie ; « 1 battuta » n'y change rien de visible
    symptome: incompris | gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: -
  - geste: 102 | ecran.vu: 102 | cible: texte « Cosa suona in H » | geste.type: touche
    attendu: avec « resta sulla mia parte », tout l'écran reste sur F | obtenu: « copia di F » reste, mais « Cosa suona in H » suit le morceau
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 111 | ecran.vu: 111 | cible: onglet « Mix » puis retour | geste.type: retour
    attendu: l'onglet d'avant, Suoni | obtenu: l'accueil, sans prévenir ; le projet est intact
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 62 | cible: étiquettes du « ? » de la ligne du temps | geste.type: touche
    attendu: des étiquettes lisibles | obtenu: elles se chevauchent et cachent des boutons (vu sur l'image)
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 85 | ecran.vu: 85 | cible: titre « Blocchi » et texte « La take: » dans Live | geste.type: touche
    attendu: des mots entiers | obtenu: « Blocchi » coupé en haut, « La take: » coupé à gauche (vu sur l'image)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 24 | cible: message « Melodia scritta… » | geste.type: touche
    attendu: le message ne cache rien | obtenu: il recouvre la bulle de la Guida (vu sur l'image) et reste affiché du #30 au #47, même sur d'autres pistes
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
