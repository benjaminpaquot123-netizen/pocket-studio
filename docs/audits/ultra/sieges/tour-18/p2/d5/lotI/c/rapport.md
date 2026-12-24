code testé : dc9ee8d62fc28adfe40d756b580724344316135c
joué par : sous-agent neuf
siege: c | profil: t182-Ic | lang: fr | device: phone411 | font: 100 | mode: simple
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P005 | texte: Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste. | ecran: 4 | tenue: oui | pourquoi: après le téléchargement du modèle, quatre pistes Batterie, Basse, Reste, Voix (écran 7), qui s'écoutent et se coupent une par une (écrans 8 et 9)
promesse: id=P104 | texte: C'est prêt / House-morceau-20261224-051439.m4a, une copie est aussi dans Musique › BenStudio. | ecran: 79 | tenue: oui | pourquoi: le bilan s'affiche après l'envoi et la copie est bien listée dans « Mes fichiers » (écran 80)
perdu:
  - geste: 11 | ecran: 12, Remix | je voulais: séparer une deuxième chanson | j'ai touché: « + Choisir une chanson » | attendu: une deuxième carte, ou « tu as déjà cette chanson » | obtenu: la même carte seule, sans un mot (le banc n'offre qu'une chanson) | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 12 | ecran: 13, Découper la chanson | je voulais: mettre le bout sur un pad | j'ai touché: rien, je cherchais le bouton | attendu: le bouton annoncé par « Place Début et Fin, puis mets ce bout sur un pad ou dans le morceau. » | obtenu: aucun bouton visible, il faut deviner qu'on doit faire défiler | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 18 | ecran: 19, Découper la chanson | je voulais: passer à la batterie | j'ai touché: « Batterie » | attendu: la piste change, c'est tout | obtenu: en plus, « 27 bouts rangés dans l'atelier » : je n'ai rien rangé et je ne connais pas l'atelier | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 26 | ecran: 27, Mettre Ma chanson préférée dans mon projet | je voulais: partir sur un nouveau morceau | j'ai touché: « Jouer avec mon morceau » | attendu: le choix « nouveau morceau » | obtenu: seulement le morceau ouvert, et « à partir de la brique A » que je ne comprends pas | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 32 | ecran: 33, L'atelier | je voulais: poser une phrase de voix | j'ai touché: « Dans le morceau » | attendu: c'est posé | obtenu: une question sur la partie, avec une seule réponse possible, « Au début du morceau » | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 37 | ecran: 38, Briques | je voulais: jouer mon pad | j'ai touché: « Aller aux pads » | attendu: les pads | obtenu: une grille « Briques » A, B, C… | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 50 | ecran: 51, Remix | je voulais: un nouveau morceau avec ma chanson séparée | j'ai touché: « Extraire la voix d'une chanson », dans « Nouveau morceau » | attendu: un morceau neuf | obtenu: je reviens dans mon ancien morceau, sans un mot | gestes pour m'en sortir: 17 | genre: cul-de-sac
  - geste: 58 | ecran: 59, Aide | je voulais: savoir comment mettre ma chanson dans un nouveau morceau | j'ai touché: « Aide » | attendu: une réponse ou une recherche | obtenu: ni l'une ni l'autre ; le « ? » du Remix (54) et Ma bibliothèque (57) ne le disent pas non plus | gestes pour m'en sortir: 9 | genre: introuvable
  - geste: 62 | ecran: 63, Mon morceau | je voulais: regarder mon nouveau morceau House | j'ai touché: « House » | attendu: le morceau, au calme | obtenu: la musique part toute seule et le Guide s'ouvre sur la moitié de l'écran | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 3
  - Remix, Séparer une chanson : 4
  - D'abord le modèle de séparation : 5
  - Découper la chanson : 13
  - Mon morceau : 21
  - Mettre Ma chanson préférée dans mon projet : 27
  - L'atelier : 30
  - Briques : 38
  - Pads : 39
  - Mes projets : 46
  - Nouveau morceau : 47
  - Aide « Remix » : 54
  - Plus : 56
  - Ma bibliothèque : 57
  - Aide : 59
  - Remix, chanson dans le morceau : 68
  - Prêt à partager ? : 76
  - Je prépare ton morceau… : 77
  - Choix de l'appli d'envoi : 78
  - C'est prêt : 79
  - Mes fichiers : 80
maladresses:
  - geste: 28 | j'ai commencé à mettre la chanson dans le morceau, choisi « Juste la voix sur mon beat », puis changé d'avis avec « Annuler » | aidé : retour au même endroit, rien de perdu
  - geste: 34 | j'ai posé une phrase de voix par-dessus la première, puis touché « Annuler » dans le message | très bien aidé : « Annulé : le bout est retiré. »
fonctions:
  - fonction: REM-001 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #3 | pourquoi: « Extraire la voix d'une chanson » est clair, mais il faut descendre dans l'accueil et le mot « Remix » n'y est pas
  - fonction: REM-010 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #7 | pourquoi: « Écouter » est sous la chanson, et on coupe chaque piste pendant que ça joue
  - fonction: REM-013 | trouvee: seul | gestes: 23 | marche: oui | facile: 1 | faite: 4 | preuve: #67 | pourquoi: aucun chemin direct et l'aide n'en dit rien ; il faut créer un morceau House, puis y rouvrir le Remix ; ensuite la voix se cale toute seule sur 122 BPM et l'appli le dit
  - fonction: REM-077 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 3 | preuve: #16 | pourquoi: message clair « est sur le pad live 1 », mais boutons cachés sous le bas de l'écran, et « Aller aux pads » (depuis l'atelier) mène aux Briques
  - fonction: REM-079 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #17 | pourquoi: l'appli dit « nouvelle piste audio, à la mesure 1 » et « Voir » y mène ; depuis l'atelier, une question à réponse unique en trop
  - fonction: REM-098 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #78 | pourquoi: onglet « Partager » toujours visible, choix de l'appli, puis un bilan et la copie retrouvée
creation: en partie | ce que j'ai fait: la voix de « Ma chanson préférée » seule sur une batterie House, calée à 122 BPM, puis envoyée par WhatsApp ; pas de batterie d'une deuxième chanson, car le banc n'en propose qu'une
note-navigation: 3 | meilleur ecran: Prêt à partager ? | pire ecran: Nouveau morceau, « Extraire la voix d'une chanson » | phrase: Séparer, écouter et envoyer, ça roule tout seul ; mais pour mettre ma chanson dans un nouveau morceau, j'ai fait tout le tour de la gare.
abandon: jamais
incidents-banc:
  - geste: 10 | attente: 40 | vu: le sélecteur n'offre que « Ma chanson préférée » : le vrai remix de deux chansons n'a pas pu être joué
  - geste: 8 | attente: 0 | vu: deux demandes d'image refusées par le plafond (écrans 8 et 12), sans effet
  - geste: 22 | attente: 0 | vu: faute du testeur, pas du banc : les gestes #22 et #23 envoyés dans la même réponse, sans lire l'écran entre les deux ; tous deux sont arrivés où je voulais ; de même #20 envoyé en même temps que la lecture d'une image (texte de l'écran déjà lu)
  - geste: 88 | attente: 0 | vu: outils hors human-act.py : lecture des consignes (deux fois), cat et ls dans mon seul dossier de siège (journal, mesures et textes d'écran relus après « fin », pour les numéros), lecture de mes captures, écriture de rapport.md et d'un brouillon dans le dossier temporaire de la session
  - geste: 78 | attente: 0 | vu: volume annoncé « −8,0, le volume habituel de ton style » avant l'envoi (76), puis « moins fort que la cible · −10,2 » après (79) ; chiffres du banc, non jugés
defauts:
  - geste: 50 | ecran.vu: 51 | cible: Extraire la voix d'une chanson L'appli sépare une chanson en batterie, basse, voix et le reste : rejoue-la à ta façon. | geste.type: touche
    attendu: depuis « Nouveau morceau », un morceau neuf avec le Remix ouvert | obtenu: le Remix du morceau déjà ouvert, aucun morceau créé, aucun message ; pareil la deuxième fois depuis « House » (geste 87)
    symptome: mauvais-ecran
    gravite: contourne-en-17-gestes | revu: oui: ecran 88 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: Aller aux pads | geste.type: touche
    attendu: la page des pads, avec mon bout sur le pad 2 | obtenu: la page « Briques » ; il faut encore toucher « Pads »
    symptome: mauvais-ecran
    gravite: contourne-en-1-geste | revu: oui: ecran 44 | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 13 | cible: Place Début et Fin, puis mets ce bout sur un pad ou dans le morceau. | geste.type: touche
    attendu: voir les boutons pour mettre le bout sur un pad ou dans le morceau | obtenu: « Sur un pad », « Dans le morceau » et « Dans le Live » sont sous le bas de la zone, sans signe qu'il faut descendre
    symptome: cache
    gravite: contourne-en-1-geste | revu: oui: ecran 14 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 27 | cible: Mettre Ma chanson préférée dans mon projet | geste.type: touche
    attendu: pouvoir choisir « dans un nouveau morceau » | obtenu: seul le morceau ouvert est proposé, et rien ne dit comment faire autrement, ni ici ni dans l'aide (54, 59)
    symptome: sans-aide
    gravite: contourne-en-7-gestes | revu: oui: ecran 65 | banc?: non | promesse: -
  - geste: 10 | ecran.vu: 12 | cible: + Choisir une chanson | geste.type: touche
    attendu: si je reprends la même chanson, un mot du genre « déjà séparée » | obtenu: aucun message, la même carte, on ne sait pas si quelque chose s'est passé
    symptome: incompris
    gravite: finition | revu: non | banc?: fichier | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: 27 bouts rangés dans l'atelier | geste.type: touche
    attendu: choisir la piste Batterie, sans autre effet | obtenu: un message sur 27 bouts que je n'ai pas demandés, dans un « atelier » jamais présenté
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 33 | cible: Au début du morceau | geste.type: touche
    attendu: le bout est posé tout de suite, ou j'ai un vrai choix | obtenu: « Dans quelle partie ? » avec une seule réponse
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 27 | vu: à partir de la brique A | attendu: depuis le début du morceau
  - ecran: 30 | vu: Batterie · Bout 21 | attendu: Batterie 1, le nom donné au même bout dans le morceau (écran 20)
