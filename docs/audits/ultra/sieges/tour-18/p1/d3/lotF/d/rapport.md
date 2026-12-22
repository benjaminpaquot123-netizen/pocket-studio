code testé : 25b9225dd56af352bc6095356958546b65c1ca10
joué par : sous-agent neuf
siege: d | profil: t181-Fd | lang: fr | device: phone | font: 200 | mode: simple
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P005 | texte: « Extraire la voix d'une chanson Choisis une chanson du téléphone : l'appli sépare la voix, la batterie, la basse et le reste. » | ecran: 4 | tenue: oui | pourquoi: écran 17, ma chanson est en quatre pistes : Batterie, Basse, Reste, Voix ; chacune se coupe.
promesse: id=P040 | texte: - | ecran: - | tenue: pas vue | pourquoi: phrase jamais affichée ; cherchée dans le Guide, « ? », Plus, Aide et les chapitres du tuto.
perdu:
  - geste: 8 | ecran: 8, « D'abord le modèle de séparation » | je voulais: finir de lire puis choisir ma chanson | j'ai touché: bouton « Choisir la chanson, puis télécharger le modèle » (bas du bouton) | attendu: choisir ma chanson | obtenu: la fenêtre se ferme sans rien dire | gestes pour m'en sortir: 4 | genre: bouton ambigu
  - geste: 21 | ecran: 20-21, « Mettre Ma chanson préférée dans mon projet » | je voulais: voir ma chanson posée dans mon projet | j'ai touché: « Mettre dans mon projet » | attendu: arriver sur ma chanson, avec son titre | obtenu: le milieu d'un panneau de réglages (« Partir de la mesure 1 », « Vers le pad »), sans titre | gestes pour m'en sortir: 3 | genre: perdu
  - geste: 32 | ecran: 32, « « Voix 1 » est sur le pad live 1. » | je voulais: voir mon pad | j'ai touché: « Voir » | attendu: le pad « Voix 1 » | obtenu: la grille de cases d'Acid 303, sans « Voix 1 » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 73 | ecran: 73, Mon morceau | je voulais: retrouver la piste Voix coupée | j'ai touché: titre « MES PISTES » | attendu: la liste avec Voix | obtenu: la rubrique se replie ; rouverte, elle est vide ; le Mix n'a pas la voix non plus | gestes pour m'en sortir: 6, abandonné (elle est derrière « Remix · Ma chanson préférée ») | genre: introuvable
ecrans-vus:
  - accueil : 1
  - Simple ou Pro : 5
  - Remix, séparer une chanson : 6
  - modèle de séparation : 8
  - téléchargement du modèle : 14
  - chanson séparée : 15
  - Mettre dans mon projet : 20
  - réglages de calage : 22
  - Tableau des pistes : 28
  - Live, cases : 33
  - Live, pads : 34
  - Partager : 40
  - C'est prêt : 44
  - Mon morceau : 46
  - Guide : 49
  - « ? » : 51
  - Plus : 53
  - Aide : 58
  - choix du style : 62
  - tuto : 63
  - chapitres du tuto : 64
  - Mes projets : 71
  - Mix : 79
maladresses:
  - geste: 8 | fenêtre du modèle quittée en cours de route, en touchant trop bas | pas aidé : elle se ferme sans un mot
  - geste: 44 | touché l'onglet « Mon morceau » sous la fenêtre « C'est prêt » | aidé un peu : la fenêtre se ferme, rien n'est perdu, il faut retoucher
  - geste: 70 | quitté le tuto au milieu par l'icône dossier | aidé : le tuto (« tuto en cours ») et mon remix sont tous deux gardés
fonctions:
  - fonction: REM-001 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #4 | pourquoi: la phrase dit exactement ce que je veux, mais il faut défiler pour la voir.
  - fonction: REM-003 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #13 | pourquoi: ma chanson est choisie puis séparée ; le bouton « Choisir une chanson » est sous le bas de l'écran à l'arrivée.
  - fonction: REM-004 | trouvee: seul | gestes: 1 | marche: en partie | facile: 3 | faite: 1 | preuve: #11 | pourquoi: accepter marche (#13) et le poids comme le forfait sont annoncés ; « Plus tard » est invisible et prend le toucher du bouton orange.
  - fonction: REM-010 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #17 | pourquoi: « Écouter » lance les quatre pistes ; avant, elles étaient toutes dites « Coupée » alors que rien n'était coupé.
  - fonction: REM-011 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: je touche « Voix », elle passe à « Coupée » et le reste continue.
  - fonction: REM-012 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #21 | pourquoi: mon morceau dure toute la chanson, sans la voix ; mais « brique A » est obscur, et rien ne dit d'avance si la voix restera coupée.
creation: finie | ce que j'ai fait: ma chanson séparée, sans la voix, sur 0:40, exportée en fichier (#40-43) ; plus un bout de voix posé sur le pad 1. Le banc dit « mission remix-voix : reussie ».
note-navigation: 3 | meilleur ecran: Partager (40) : il prévient « Coupé dans Mes pistes, donc absent du fichier : Voix » | pire ecran: la fenêtre du modèle (8), avec son « Plus tard » caché | phrase: J'ai mon karaoké pour ce soir ; mais en grande police les barres mangent la moitié de l'écran, et le Guide me parle de kick quand je veux juste chanter.
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucun gel ; quelques « regarde image » refusés par le quota d'images (normal).
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat et ls au départ (fiche, consignes, dossier du siège et son dossier parent d3) ; journal.txt du siège lu une fois (#4) pour la numérotation ; Read sur les images du siège (une n'existait pas) ; grep pour raccourcir les réponses du banc ; écriture de rapport.md.
defauts:
  - geste: 11 | ecran.vu: 11 | cible: « Choisir la chanson, puis télécharger le modèle » | geste.type: touche
    attendu: tout le bouton orange ouvre le choix de la chanson, et « Plus tard » se voit | obtenu: le bas du bouton ferme la fenêtre : « Plus tard » est là (450,1054), mais invisible à l'image
    symptome: cache
    gravite: contourne-en-4-gestes | revu: oui: ecran 12 | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 33 | cible: « Voir » | geste.type: touche
    attendu: le pad où « Voix 1 » vient d'être posé | obtenu: la grille de cases d'Acid 303 ; il faut encore toucher « Pads »
    symptome: mauvais-ecran
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: « Mettre dans mon projet » | geste.type: touche
    attendu: arriver en haut de ma chanson posée | obtenu: page ouverte au milieu de réglages, sans titre
    symptome: perdu
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 76 | ecran.vu: 78 | cible: titre « MES PISTES » | geste.type: touche
    attendu: ma piste Voix, puisque Partager dit « Coupé dans Mes pistes » | obtenu: rubrique ouverte mais sans aucune piste, avec la consigne « Touche le nom d'une piste pour changer son son »
    symptome: incompris
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 28 | cible: « Tableau des pistes » / « Ma chanson préférée · 120 BPM » | geste.type: touche
    attendu: lire le titre et le nom de la chanson | obtenu: à l'image, « T… » et « M… » ; plus tard la sélection est coupée aussi (« Voix · 0:1… », écran 32) : le passage choisi ne se lit pas
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 28 | cible: « Chargement des courbes… » | geste.type: touche
    attendu: le nom de chaque piste reste lisible pendant le chargement | obtenu: ce texte s'écrit par-dessus « Reste » et « Voix »
    symptome: cache
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 33 | cible: « Ta première boucle tourne. Touche un point pour y ajouter un son. » | geste.type: touche
    attendu: voir les points à toucher | obtenu: la bulle couvre ces points ; encore là quand je reviens
    symptome: cache
    gravite: finition | revu: oui: ecran 38 | banc?: non | promesse: -
  - geste: 68 | ecran.vu: 69 | cible: « Déjà fait ! Ton morceau avait déjà ce que demande cette étape : rien à toucher. » | geste.type: touche
    attendu: dans un tuto tout neuf, le chapitre 15 reste à faire | obtenu: il est coché et dit « déjà fait », alors que ce morceau n'a rien et n'a jamais été partagé
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 69 | ecran.vu: 70 | cible: « Presque fini ! Il te reste 45 étapes. » | geste.type: touche
    attendu: une phrase qui dit où j'en suis | obtenu: « presque fini » avec 45 étapes devant moi
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 48 | ecran.vu: 49 | cible: « Guide · Pose un rythme 14 % » | geste.type: touche
    attendu: une aide sur mon remix, déjà fini et exporté | obtenu: « Touche les cases de la grille : le kick sur chaque temps… », 14 %, alors que ma chanson a déjà sa batterie
    symptome: incompris
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
mots-faux:
  - ecran: 20 | vu: « brique A » | attendu: « partie A »
  - ecran: 17 | vu: « Coupée » (les quatre pistes, avant l'écoute) | attendu: « Prête »
