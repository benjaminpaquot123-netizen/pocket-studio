code testé : cc3d34cc0a64e1da36286df35969be27f5cab745
joué par : sous-agent neuf

siege: b | profil: t183-Db | lang: fr | device: phone360 | font: 130 | mode: simple
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P082 | texte: Les pads sonnent, les cases gardent les coups. Appui long : changer le son. | ecran: 5 | tenue: oui | pourquoi: le pad sonne au toucher (#5), l'appui long ouvre « Changer le son » (#6), les cases gardent les coups (#18, encore là #77)
promesse: id=P087 | texte: Touche ☆ sur un son pour le retrouver dans « Favoris ». | ecran: 13 | tenue: oui | pourquoi: ☆ touchée sur « Kick 3 » (#13), « Favoris 1 son » apparaît en tête de liste (#14) et contient ce son (#15)
perdu:
  - geste: 29 | ecran: 29 Rythme | je voulais: comparer plusieurs charleys dans « Réglages du pad » | j'ai touché: bouton « Charley 2 · Deep house » | attendu: le son change et le panneau reste ouvert | obtenu: le son change, le panneau se ferme ; il faut le rouvrir pour chaque essai | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 38 | ecran: 38 Réglages du pad | je voulais: ramener le son au milieu | j'ai touché: texte « Place du pad » (deux fois) | attendu: « Centre » | obtenu: rien, reste à « D 40 » ; seule la poignée du curseur répond aux deux touches (#40) | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 46 | ecran: 46 Rythme | je voulais: retrouver mon charley | j'ai touché: rien, je lis « Charley 4 FX » | attendu: pas de « FX », je n'ai mis aucun effet | obtenu: « FX : le pad a ses propres effets. » | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 49 | ecran: 49 Rythme | je voulais: passer d'un pad à ses réglages | j'ai touché: le pad, puis des glissés | attendu: les réglages près des pads | obtenu: 2 glissés pour descendre, 2 ou 3 pour remonter, à chaque pad (#44 à #49, #76 à #81, #89 à #94) | gestes pour m'en sortir: 2 | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 3
  - Rythme (pads) : 4
  - Changer le son : 6
  - Sons intégrés : 7
  - Favoris : 15
  - Tous les pads : 19
  - Réglages du pad : 28
  - Ma bibliothèque : 51
  - Tempo : 53
  - Clavier : 61
  - Ajouter une piste : 62
  - Grille des notes : 65
maladresses:
  - geste: 54 | touché « ×2 » dans le panneau Tempo : le tempo passe à 240 | l'appli m'a aidé : « Annuler » remet 120 et dit « Annulé : le tempo » (#56)
  - geste: 55 | quitté le panneau Tempo par retour en plein réglage | pas d'aide sur le moment : le tempo reste à 240 sans rien demander ; « Annuler » répare ensuite (#56)
fonctions:
  - fonction: RYT-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #5 | pourquoi: je touche le pad, il sonne et il est choisi
  - fonction: RYT-002 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: l'appui long est écrit sous les pads et ouvre « Changer le son » pour le bon pad
  - fonction: RYT-031 | trouvee: seul | gestes: 6 | marche: en partie | facile: 3 | faite: 3 | preuve: #40 | pourquoi: volume et place marchent (« D 30 », « G 20 » lisibles sur les pads) ; deux touches sur les mots « Place du pad » ne font rien, seule la poignée répond, et l'écran ne le dit pas
  - fonction: RYT-036 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 3 | preuve: #87 | pourquoi: son proposé (#29, #33), « Son d'origine » (#31) et « Revenir au son Charley » (#87) marchent ; mais plusieurs sons cochés à la fois et le panneau se ferme à chaque choix ; essayé après un son proposé, pas après un son enregistré par moi
  - fonction: RYT-038 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 5 | preuve: #51 | pourquoi: le message dit où retrouver le son, et il est bien dans « Ma bibliothèque »
  - fonction: RYT-080 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #16 | pourquoi: « Poser », puis un message clair avec « Annuler », et le pad change de nom
creation: finie | ce que j'ai fait: tempo 100, kick changé après trois essais et gardé, caisse à gauche (G 20), charley à droite (D 30), kick au centre, basse Do Do Sol Fa, accords do majeur et la mineur ; le banc dit « reussie »
note-navigation: 4 | meilleur ecran: Changer le son | pire ecran: Rythme, entre les pads et « Son du pad » | phrase: On trouve presque tout seul, mais on glisse beaucoup entre le pad et ses réglages.
abandon: jamais
incidents-banc:
  - geste: 10 | attente: 0 | vu: écart de ma part, pas du banc : écrans 9 et 10 demandés dans un même message, au lieu d'un geste par message
  - geste: 90 | attente: 0 | vu: même écart une deuxième fois : écrans 89 et 90 (deux glissés) demandés dans un même message ; le deuxième est parti sans que j'aie lu l'écran 89
  - geste: 100 | attente: 0 | vu: outils utilisés hors human-act.py : lecture de la fiche, des consignes, de mes captures et de mon rapport ; écriture de mon rapport
defauts:
  - geste: 30 | ecran.vu: 30 | cible: bouton « Charley 2 · Deep house » | geste.type: touche
    attendu: seul le son que j'ai choisi est coché | obtenu: six sons cochés à la fois, tous ceux nommés « Charley 2 » ; puis deux « Charley 4 » cochés (Disco / funk et Hard techno)
    symptome: incompris
    gravite: finition | revu: oui: ecran 34 et 82 | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 38 | cible: texte « Place du pad » | geste.type: touche
    attendu: deux touches sur « Place du pad » ramènent au centre | obtenu: rien ; il faut toucher deux fois la poignée du curseur, et rien à l'écran ne l'indique
    symptome: rien
    gravite: contourne-en-2-gestes | revu: oui: ecran 39 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: bouton « Charley 4 FX » | geste.type: glisse
    attendu: pas de « FX » sur un pad où je n'ai touché que le volume et la place | obtenu: « FX » s'affiche, avec « FX : le pad a ses propres effets. » ; la caisse, où je n'ai touché que la place, n'a pas ce « FX » (#100)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 91 | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 19 | cible: bouton « Tous les pads » | geste.type: touche
    attendu: la ligne porte le nom du pad, « Kick 3 » | obtenu: la ligne dit « Kick », l'ancien nom
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 19 | cible: bouton « Tous les pads » | geste.type: touche
    attendu: des noms de pads entiers | obtenu: noms coupés : « Charle… », « Tom g… », « Tom m… », « Tom ai… »
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 28 | ecran.vu: 28 | cible: bouton « Charley 2 · Akai MPC60 » | geste.type: touche
    attendu: le nom entier des sons proposés | obtenu: noms coupés : « Akai MPC… », « Lo-fi hip-… »
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 30 | banc?: non | promesse: -
