code testé : 1de4640534423052c6f9f794d02bf90622d4bf17
joué par : sous-agent neuf

siege: f | profil: t181-Jf | lang: fr | device: phone360 | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P002 | texte: Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie. | ecran: 2 | tenue: oui | pourquoi: 13 chapitres faits de ma main, il compte les cases et barre celles en trop ; il a pourtant laissé passer un Groove en trop (#157-169) et coché « Fin » sans que je l'écoute (#138)
promesse: id=P059 | texte: Bravo, c'est réussi ! / Réussi / Fait | ecran: 19 | tenue: oui | pourquoi: apparaît après chaque étape faite ; une fois (#70) accompagné d'un « Étape passée sans la faire » qui le contredit
promesse: id=P061 | texte: Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. | ecran: 227 | tenue: oui | pourquoi: « Écouter mon morceau » le joue (#230-231), et après « Fermer le tuto » la grille est là, avec la phrase qui invite à la toucher (#232) ; je n'ai rien changé après
perdu:
  - geste: 32 | ecran: 32, grille du Kick | je voulais: retoucher la mauvaise case pour l'enlever | j'ai touché: rien (texte « 1 coup en trop ici (barré) ») | attendu: la case s'efface | obtenu: la grille avait glissé d'environ 130 points vers le bas quand le message est apparu, mon double toucher est tombé à côté | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 56 | ecran: 56, étape du Charley | je voulais: finir après avoir touché les 12 cases | j'ai touché: bouton « Y aller » | attendu: « Réussi » | obtenu: il faut encore adoucir les 12 coups un par un (appui long, « Doux », ✕) ; j'en ai fait 2 puis j'ai passé l'étape | gestes pour m'en sortir: 36 (6 au début, 30 au rappel de la fin) | genre: trop de pas
  - geste: 156 | ecran: 155, Mon morceau, « Ajouter » | je voulais: ajouter « + B · Intro » | j'ai touché: le petit bout visible de « + B · Intro » | attendu: Intro ajoutée | obtenu: rien, le bouton est sous le panneau du tuto | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 164 | ecran: 163, Mon morceau, « Ajouter » | je voulais: ajouter la partie suivante au même endroit | j'ai touché: l'endroit où étaient les boutons | attendu: partie ajoutée | obtenu: la liste était remontée, deux touches dans le vide (#164-165) | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: 185 | ecran: 185, Mix | je voulais: baisser la Mélodie puis passer aux Accords | j'ai touché: curseur Mélodie, à −4 puis −9 | attendu: la consigne passe à « Accords » | obtenu: elle demande toujours la Mélodie | gestes pour m'en sortir: 4 | genre: perdu
  - geste: 227 | ecran: 227, fin du tuto | je voulais: fermer la fiche du 16e coup avec ✕ | j'ai touché: bouton « ? » | attendu: fiche fermée | obtenu: au 12e « Doux » la fiche s'était fermée seule sur le Bravo final ; j'ai touché ✕ sans regarder et ouvert les étiquettes par-dessus le Bravo | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 3
  - J'apprends, liste des styles : 4
  - Panneau du tuto, sur Rythme : 5
  - Fiche Tempo : 12
  - Fiche Tonalité : 23
  - Grille d'un pad : 28
  - Réglage d'un coup (« Coup 4 ») : 58
  - Clavier, grille des notes : 86
  - Carte des parties : 129
  - Mon morceau, ligne du temps : 155
  - Mix : 184
  - Partager : 192
  - Je prépare ton morceau : 193
  - Choix de l'appli de partage : 194
  - C'est prêt : 195
  - Presque fini ! : 197
  - Bravo final : 227
  - Étiquettes de l'écran (« ? ») : 228
maladresses:
  - geste: 30 | touché une mauvaise case du Kick, puis deux fois au même endroit | aidé : « 1 coup en trop ici (barré) », la case est barrée
  - geste: 43 | arrêté la démonstration du Charley en plein milieu | aidé : toutes les cases sont remises comme avant (#44)
  - geste: 157 | ajouté « + A · Groove » au lieu d'« Intro » | pas aidé : rien ne dit que ce Groove est en trop, l'étape finit « Réussi » (#169)
fonctions:
  - fonction: ACC-008 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 4 | preuve: #5 | pourquoi: « J'apprends », « Simple », le style, et le tuto s'ouvre ; seul bémol, il faut faire défiler l'accueil (« ↓ 8 autres »)
  - fonction: TUT-002 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #5 | pourquoi: choix clair ; j'ai choisi « Simple » et le tuto écrit « Facile » ; le niveau Pro n'a pas été essayé
  - fonction: TUT-005 | trouvee: seul | gestes: 14 | marche: oui | facile: 4 | faite: 4 | preuve: #19 | pourquoi: tempo 126 et La dorienne posés, bons boutons entourés (#25) ; aucun réglage de swing rencontré dans ce tuto
  - fonction: TUT-007 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 4 | preuve: #35 | pourquoi: cases en pointillé et compte à rebours très clairs, mais la grille glisse quand un message arrive ; forces Fort / Moyen / Doux vues sur le Charley (#58), pas sur le Kick
  - fonction: TUT-044 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #6 | pourquoi: l'exemple joue et s'arrête seul, le bouton devient « Arrêter » ; le son lui-même n'est pas jugé
  - fonction: TUT-045 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #43 | pourquoi: doigt fantôme bien visible, « Je le fais » rend la main et tout est remis ; pour le tempo rien ne disait que la démonstration était finie (#13)
creation: finie | ce que j'ai fait: morceau techno de Detroit à 126, La dorienne : batterie, accords, basse, cloche, 7 parties à la suite (Groove en trop compris), volumes, fichier M4A préparé ; 13 chapitres, 221 gestes
note-navigation: 3 | meilleur ecran: grille avec cases en pointillé et « Encore N cases » (#28) | pire ecran: étape du Charley à adoucir (#56) | phrase: On me tient la main du début à la fin et j'ai mon morceau, mais en grosses lettres je passe mon temps à ouvrir « Lire la suite ».
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : cat/ls du brief, de consignes-testeur.md, des dossiers d5/ et lotJ/ (noms seulement) et de mes fichiers de siège (journal.txt, start.txt, screen-N.txt) ; Read de mes captures ; sorties filtrées par grep/sed ; tail/awk sur mon journal ; notes et rapport écrits par heredoc. Aucun code, aucun autre siège lu
  - geste: 201 | attente: 0 | vu: gestes #202 à #228 enchaînés par une boucle de commandes, sans relire l'écran entre deux ; c'est ce qui a causé le toucher de trop #227
  - geste: 195 | attente: 0 | vu: le banc prévient que la taille et la durée du fichier exporté ne sont pas représentatives ; pas jugées
defauts:
  - geste: #56 | ecran.vu: 56 | cible: Il reste à adoucir les coups des cases 1, 2, 4, 5, 6, 8, 9, 10, 12, 13, 14, 16 : appui long sur chacun, puis « Doux » | geste.type: appui-long
    attendu: « un coup fort, un coup doux » : quelques coups à adoucir, annoncés dès le départ | obtenu: une fois les 12 cases touchées, il faut les adoucir TOUTES, une par une, 3 gestes chacune ; aucun coup fort ne reste, ce qui contredit la consigne ; les numéros 1 à 16 ne sont pas ceux écrits sur les cases (le « 4 » affiché est la case 13)
    symptome: incompris | gravite: contourne-en-36-gestes | revu: oui: ecran 198 | banc?: non | promesse: P002
  - geste: #198 | ecran.vu: 232 | cible: Chapitre 2/13 · La batterie À toi : sur le pad « Charley », touche les cases en pointillé | geste.type: touche
    attendu: l'étape rappelée à la fin corrige le Charley de mon morceau | obtenu: elle s'ouvre sur « Partie : D · Drop », je n'y adoucis que cette partie ; dans « A · Groove » 10 des 12 coups restent forts (#232) et le Bravo final ne le dit pas ; pendant la reprise la consigne parle encore de « cases en pointillé » alors qu'il n'y en a plus (#201-225) ; autres parties non regardées
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P061
  - geste: #69 | ecran.vu: 70 | cible: Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera. | geste.type: touche
    attendu: seulement « Bravo, c'est réussi ! » pour le Charley ouvert que je viens de poser | obtenu: juste sous le Bravo, « Étape passée sans la faire », message de l'étape d'avant ; de même « Exemple passé sans l'écouter. » remplace la consigne de l'étape suivante (#136, #137)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 137 | banc?: non | promesse: P059
  - geste: #185 | ecran.vu: 185 | cible: Glisse vers le bas le curseur entouré : « Mélodie ». | geste.type: glisse
    attendu: Mélodie baissée à −4, la consigne passe aux « Accords » | obtenu: elle réclame toujours la Mélodie, même à −9 (#186 à #188) ; elle ne passe aux Accords qu'après un nouveau « Y aller » (#189), et là −4 suffit (#190)
    symptome: perdu | gravite: contourne-en-4-gestes | revu: oui: ecran 186 | banc?: non | promesse: P002
  - geste: #5 | ecran.vu: 5 | cible: icône « Lire la suite » ⌄ | geste.type: touche
    attendu: lire la consigne de l'étape sans rien ouvrir | obtenu: en lettres 200 % elle est coupée à une ou deux lignes par « … » à presque chaque étape (images #5, #35, #41, #81, #184) ; parfois deux touches pour tout lire (#20 à #22) ; en #134 elle est coupée alors qu'il reste un grand vide dessous
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 184 | banc?: non | promesse: -
  - geste: #142 | ecran.vu: 142 | cible: onglet (lignes et note) « Mon morceau » | geste.type: touche
    attendu: lire le nom des onglets du bas, comme en #86, #108 et #124 | obtenu: après le chapitre 7 les cinq noms sont réduits à des points illisibles, jusqu'à la fin, sur Mon morceau, Rythme, Mix et Partager (images #142, #173, #184, #192), même tuto fermé (#232)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 232 | banc?: non | promesse: -
  - geste: #155 | ecran.vu: 155 | cible: + B · Intro | geste.type: touche
    attendu: « Y aller » me montre le bouton demandé | obtenu: le cadre jaune ne laisse voir que « + A · Groove » ; « + B · Intro » est caché sous le panneau du tuto et son petit bout visible ne répond pas ; j'ai ajouté Groove par erreur
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #163 | ecran.vu: 163 | cible: Ajouter | geste.type: touche
    attendu: la liste « Ajouter » reste en place pour ajouter les parties à la suite | obtenu: après l'ajout de Break, puis de Drop 2, elle remonte d'environ 260 points ; il faut la refaire glisser à chaque fois (#164-165 dans le vide)
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 167 | banc?: non | promesse: -
  - geste: #169 | ecran.vu: 169 | cible: Réussi | geste.type: touche
    attendu: comme pour les cases en trop, on me signale le Groove ajouté en trop au début | obtenu: « Encore : Intro, Intro 2,… » puis « Réussi », sans un mot ; mon morceau garde ce Groove en tête (#230)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P002
  - geste: #35 | ecran.vu: 35 | cible: Écoute ton résultat, puis touche « Étape suivante » quand tu veux. | geste.type: touche
    attendu: un texte entier, ou coupé proprement | obtenu: dans l'encadré du Bravo la dernière ligne est tranchée à mi-hauteur (images #35, #81, #142, #146) ; même chose en haut de la grille (#94, #108) ; à la fin, « Écouter mon morceau » s'affiche « Écouter mon » (image #229)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 229 | banc?: non | promesse: -
mots-faux:
  - ecran: 5 | vu: Facile | attendu: Simple (le mot que j'ai choisi à l'écran 3)
  - ecran: 111 | vu: touche « Créer la piste Mélodie », puis… | attendu: la suite seulement, la piste est déjà créée
