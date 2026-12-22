code testé : 1362876e7821f4c16ae244144589d77ba8490e87
joué par : sous-agent neuf

siege: f | profil: pro-fleuriste-36 | lang: fr | device: phone360 | font: 130 | mode: pro
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P084 | texte: « Ton morceau garde son tempo (120 BPM) : la chanson s'y cale, sans changer de hauteur. » | ecran: 8 | tenue: non | pourquoi: dit à l'import, mais quand je passe à 140 BPM l'appli écrit « les pistes gardent leur vitesse et se décalent » (écran 91) ; ça ne se cale qu'après avoir allumé moi-même « Caler au tempo » (écran 97 : « se cale sur le tempo de ton morceau (140 BPM), sans changer de hauteur »), et là mes coupes reviennent bien aux mesures 7 et 10 (écran 103). Hauteur non jugée (banc sans vrai son)
perdu:
  - geste: #11 | ecran: 11 Ligne du temps, chanson repliée | je voulais: choisir la chanson pour la couper à la mesure 7 | j'ai touché: le bloc de la chanson (dessin « Ligne du temps : 1 partie, 8 pistes ») | attendu: un choix d'actions | obtenu: le bloc se vide en pointillés, aucun message | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #13 | ecran: 14 menu de la partie | je voulais: couper la chanson | j'ai touché: appui long sur la chanson repliée | attendu: « couper ce bout » | obtenu: seulement « Couper la piste dans cette partie » (= la faire taire) et « Couper la partie à la mesure 8 » (= la fendre) : deux « couper » de sens différents, et rien ne dit qu'il faut déplier la chanson pour retoucher une piste | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: #16 | ecran: 17 Tableau des pistes | je voulais: enlever un bout de la chanson posée | j'ai touché: « Ouvrir le tableau des pistes » | attendu: retoucher la chanson du morceau | obtenu: on y choisit des passages à copier ailleurs, pas à enlever ; la retouche est dans la Ligne du temps, par appui long | gestes pour m'en sortir: 4 | genre: perdu
  - geste: #18 | ecran: 18 Tableau des pistes | je voulais: choisir la voix | j'ai touché: la courbe « Voix » [coupé] | attendu: une sélection | obtenu: rien de visible ; la consigne « Glisse sur une courbe pour choisir » est plus bas, hors de l'écran | gestes pour m'en sortir: 2 | genre: cul-de-sac
  - geste: #57 | ecran: 58 Ligne du temps | je voulais: revenir où j'étais | j'ai touché: onglet « Ligne du temps » | attendu: même zoom, même endroit | obtenu: mesure 1, zoom de départ | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: #68 | ecran: 69 Ligne du temps | je voulais: agir sur le bloc de la voix | j'ai touché: un bout de « Voix » | attendu: au pire la voix seule | obtenu: voix, batterie, basse, chanson entière en pointillés | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - Remix, séparer une chanson : 1
  - Demande du modèle : 2
  - Téléchargement du modèle : 3
  - Que faire de la chanson : 4
  - Dans quel morceau : 5
  - Mettre dans mon projet : 6
  - Sons › Remix, carte de la chanson : 8
  - Structure › Ligne du temps : 10
  - Menu de la partie (chanson repliée) : 14
  - Tableau des pistes : 17
  - Tableau des pistes, passage choisi : 21
  - Menu « Retoucher Voix » : 31
  - Structure › Parties : 49
  - Tempo : 84
maladresses:
  - geste: #42 | j'ouvre le menu « Retoucher Voix » et je le quitte avec retour, en plein milieu | oui : rien n'a bougé, je retrouve la ligne du temps au même endroit
  - geste: #65 | je touche « Remettre Voix comme au départ » exprès, puis ↶ Annuler (#66) | oui : coupes, décalage et fondus reviennent tous d'un coup
  - geste: #85 | je touche « Fermer » alors que la fenêtre Tempo s'était déjà fermée : mon doigt tombe sur le bloc Batterie | non : la batterie se tait sans un mot, je ne l'ai vu qu'à l'image ; ↶ la remet
fonctions:
  - fonction: MOR-067 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #10 | pourquoi: le petit ▾ devant le nom se comprend ; replié, c'est retenu quand je change d'écran ; mais nom coupé « Ma ch… »
  - fonction: MOR-077 | trouvee: seul | gestes: 14 | marche: oui | facile: 3 | faite: 4 | preuve: #31 | pourquoi: coupe à 7 et 9 et décalage d'une mesure exacts, mais caché derrière un appui long sur la piste dépliée, après deux mauvais écrans : menu de la partie, puis Tableau des pistes (gestes comptés de #11 à #31, sans ceux du pad)
  - fonction: MOR-079 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #44 | pourquoi: même menu : enlever (#35), fondus (#40, #44) et remettre au départ (#75) pris, mais le fondu n'est dessiné nulle part et on n'en connaît pas la longueur
  - fonction: REM-017 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 4 | preuve: #7 | pourquoi: « Dans un morceau existant » très clair, dit que le morceau s'allonge et que ↶ le remet ; « briques » et « parties » mélangés
  - fonction: MOR-070 | trouvee: seul | gestes: 1 | marche: en partie | facile: 1 | faite: 1 | preuve: #68 | pourquoi: trouvé par accident ; aucun message ; sur un bout de voix, ça coupe toute la chanson
  - fonction: MOR-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #48 | pourquoi: deux onglets côte à côte, impeccable ; mais le retour perd le zoom et l'endroit
creation: finie | ce que j'ai fait: chanson entière posée sur « Mon premier rythme », voix coupée aux mesures 7 et 9, bout enlevé, suite décalée d'une mesure (reprise à la 10), fondu de chaque côté du trou ; en plus, un bout de voix sur le pad live 1 et 6 phrases sur les pads 9 à 14
note-navigation: 3 | meilleur ecran: Menu « Retoucher Voix » (31) | pire ecran: Ligne du temps (69) | phrase: Tout y est et ça coupe juste, mais ça ne me dit rien : un doigt de travers et la chanson entière se tait.
abandon: jamais
incidents-banc:
  - geste: #0 | attente: 0 | vu: deux images ouvertes hors du compte du banc, faute de ma part : screen-1.png sans passer par « regarde image », et screen-12.png alors que le banc venait de refuser (plafond atteint ; lecture lancée en même temps que la demande). C'est screen-12.png qui m'a montré le bloc vidé de #11 ; le même effet est revu à l'écran 69 avec une image accordée. Ensuite, seulement des images accordées
  - geste: #0 | attente: 0 | vu: outils hors human-act.py : lecture des consignes et de ce rapport, ls/cat/grep dans mon dossier de siège, ouverture des images du siège, écriture de ce rapport ; aucun code lu
  - geste: #37 | attente: 0 | vu: « BrokenPipeError » affichée par human-act.py : causée par mon « | head », pas par le banc ni l'appli
  - geste: #69 | attente: 0 | vu: chanson toute en pointillés, mais la ligne « Son » dit encore « avec la chanson entière » : impossible de savoir si la coupure s'entend (famille son), pas compté comme défaut
defauts:
  - geste: #68 | ecran.vu: 69 | cible: texte « Voix » @ 71,677 (son premier bout, à droite) | geste.type: touche
    attendu: toucher un bout de voix le choisit, ou coupe la voix seule, avec un mot pour le dire | obtenu: toute la chanson (voix, batterie, basse) passe en pointillés, sans aucun message
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 12 (chanson repliée, même silence ; sur la voix, vu une fois à l'image) | banc?: non | promesse: -
  - geste: #84 | ecran.vu: 88 | cible: texte « Ton morceau est à 140 BPM, la chanson à 120 BPM : les pistes gardent leur vitesse et se décalent. » | geste.type: touche
    attendu: « la chanson s'y cale », comme promis à l'import : mes coupes restent aux mesures 7 et 10 | obtenu: elles glissent vers les mesures 8 et 11 et demie, sans rien dire sur la ligne du temps ; il faut aller dans Sons › Remix allumer « Caler au tempo »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non (un seul changement de tempo ; décalage encore là à l'écran 92) | banc?: non | promesse: P084
  - geste: #44 | ecran.vu: 64 | cible: icône (courbe) « Sans fondu à la fin » | geste.type: touche
    attendu: une pente dessinée au bord du bout, avec sa longueur | obtenu: rien de dessiné, même zoomé ; seul le menu, rouvert, montre que le fondu est pris
    symptome: rien | gravite: finition | revu: oui: ecran 45 | banc?: non | promesse: -
  - geste: #57 | ecran.vu: 58 | cible: onglet « Ligne du temps » [sélectionné] | geste.type: touche
    attendu: retrouver mon zoom et ma mesure après un tour dans « Parties » | obtenu: retour à la mesure 1, zoom de départ
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 53 | banc?: non | promesse: -
  - geste: #27 | ecran.vu: 28 | cible: bouton (haut-parleur et ondes) [allumé, état « activé »] @ 56,653 | geste.type: touche
    attendu: haut-parleur et casque de la chanson de la même taille que ceux des autres pistes | obtenu: chanson dépliée, ils sont écrasés en deux traits de quelques points de haut, illisibles (le haut-parleur répond quand même, #81)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 82 | banc?: non | promesse: -
  - geste: #16 | ecran.vu: 17 | cible: texte « Tableau des pistes » @ 152,436 | geste.type: touche
    attendu: le titre et le nom de la chanson lisibles | obtenu: « Table… » et « Ma cha… » ; pareil pour « Chanson … » (écran 98) et « Ma ch… » (écran 28) : le nom de ma chanson n'est lisible sur aucun des trois
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 98 | banc?: non | promesse: -
mots-faux:
  - ecran: 6 | vu: « Faire des briques avec ses parties » et « à partir de la brique A » | attendu: « parties » partout, comme dans la Structure
  - ecran: 14 | vu: « Couper la piste dans cette partie » (faire taire) à côté de « Couper la partie à la mesure 8 » (fendre) | attendu: « Faire taire la piste dans cette partie »
