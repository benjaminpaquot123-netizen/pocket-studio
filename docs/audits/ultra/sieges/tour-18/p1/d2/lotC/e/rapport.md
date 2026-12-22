code testé : 8df3d75e44930aacecea47791183da3dff1cbf8f
joué par : sous-agent neuf
siege: e | profil: t181-Ce | lang: fr | device: phone | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P086 | texte: « Sifflet » est dans ta bibliothèque (Kicks) : tu le retrouves dans « Changer le son », pour tous tes projets. | ecran: 30 | tenue: oui | pourquoi: « Changer le son » l'a montré aussitôt (écran 31) ; réserves : depuis un autre pad il faut d'abord trouver le bon onglet de famille (47-49), et je n'ai pas vérifié dans un autre projet
promesse: id=P087 | texte: Touche ☆ sur un son pour le retrouver dans « Favoris ». | ecran: 5 | tenue: oui | pourquoi: deux étoiles posées, un dossier « Favoris 2 sons » apparaît et contient les deux (écrans 11 et 12)
perdu:
  - geste: #16 | ecran: 17, Ma bibliothèque (encore vide) | je voulais: ranger mes sons préférés chez moi | j'ai touché: bouton ★ « Ma bibliothèque » | attendu: un endroit à moi, ou comment y mettre un son | obtenu: les mêmes sons que « Bibliothèque de sons », seul le titre change, aucun mot sur la façon de garder un son | gestes pour m'en sortir: 13 | genre: introuvable
  - geste: #25 | ecran: 26, Ma voix | je voulais: enregistrer un petit son pour ma collection | j'ai touché: bouton « Enregistrer ma voix » | attendu: un son court à ranger | obtenu: une page d'enregistrement de piste ; une piste « Audio 1 » vide est restée dans mon projet | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #37 | ecran: 38, Ma bibliothèque | je voulais: voir mon son renommé et rangé en Voix | j'ai touché: bouton « Enregistrer » | attendu: rester sur mon son avec son nouveau nom | obtenu: retour aux dossiers, mon son et le dossier « Ma bibliothèque » ont disparu, aucun message | gestes pour m'en sortir: 3 | genre: perdu
  - geste: #46 | ecran: 47, Changer le son du pad 11 | je voulais: poser mon son gardé sur un autre pad | j'ai touché: Rim (appui long) | attendu: mon dossier « Ma bibliothèque » | obtenu: l'onglet Caisses claires, sans ce dossier ; il fallait deviner l'onglet Voix | gestes pour m'en sortir: 2 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 2
  - Rythme (pads et pas) : 3
  - Changer le son : 5
  - Dossier Fête : 6
  - Dossier Favoris : 12
  - Menu Plus : 16
  - Ma bibliothèque : 17
  - Bibliothèque de sons : 21
  - Ma voix : 26
  - Son du pad (bas de Rythme) : 29
  - Fiche « Mon son » : 32
  - Confirmation « Supprimer ce son ? » : 72
  - Menu des parties : 77
  - Mon morceau : 86
  - Clavier : 87
  - Mix : 88
  - Partager : 89
  - Préparation du fichier : 90
  - Choix de l'appli d'envoi : 91
  - Bilan « C'est prêt » : 92
maladresses:
  - geste: #25 | entré par erreur dans « Enregistrer ma voix », ressorti par l'onglet Rythme | pas vraiment aidé : sortie facile, mais une piste « Audio 1 » vide est restée
  - geste: #24 | quitté la bibliothèque en pleine recherche par retour | l'appli a gardé mon étoile (Favoris 3 sons)
  - geste: #72 | commencé à supprimer mon klaxon, annulé, puis changé d'avis et supprimé (#74) | bien aidé : question claire, fiche intacte après « Annuler »
  - geste: #96 | changé encore d'avis : mon son passe de Voix à Kicks | changement bien fait, mais le son a de nouveau disparu de la vue
fonctions:
  - fonction: RYT-079 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: je touche « Klaxon de DJ », « En écoute… » s'affiche et rien n'est encore posé
  - fonction: RYT-087 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #16, #20 | pourquoi: Plus mène aux deux, mais sans son gardé « Ma bibliothèque » et « Bibliothèque de sons » montrent la même chose
  - fonction: RYT-090 | trouvee: seul | gestes: 3 | marche: en partie | facile: 3 | faite: 2 | preuve: #46, #48, #49, #52 | pourquoi: retrouvé et posé, mais il faut deviner l'onglet de famille, et le toucher pour l'écouter n'a jamais rien montré (peut-être le banc)
  - fonction: RYT-091 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #31, #37, #74 | pourquoi: le crayon fait tout (nom, famille, suppression confirmée), mais après « Enregistrer » le son sort de la vue sans un mot
  - fonction: RYT-002 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: l'écran dit « Appui long : changer le son », et ça ouvre le bon choix par-dessus les pads
  - fonction: ACC-075 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #85, #86, #87, #88, #43 | pourquoi: les cinq onglets s'ouvrent d'un toucher et l'onglet ouvert est allumé
creation: finie | ce que j'ai fait: trois favoris (Klaxon de DJ, Sifflet, Triple laser), un sifflet gardé, renommé « Entrée en scène » et rangé, tous posés dans un rythme en deux parties A et B, puis partagé
note-navigation: 3 | meilleur ecran: Changer le son (appui long sur un pad, ☆, Poser) | pire ecran: Ma bibliothèque | phrase: Poser des sons rigolos, c'est un jeu ; retrouver ceux que j'ai rangés, c'est chercher ses clés dans les coulisses.
abandon: jamais
incidents-banc:
  - geste: #29 | attente: 0 | vu: buts selon mesures.json : mission « partielle » (morceau ≥ 3 parties et ≥ 2 min : non ; fichier partagé : oui). J'ai fait 2 parties, 4 s. But son : atteint ; but partie : une partie B ajoutée, sous le seuil du banc ; but partage : atteint (écran 92). (Ligne d'information, pas liée à un geste précis.)
  - geste: #41 | attente: 0 | vu: « Son : rien ne joue » à chaque toucher d'un son gardé ; je ne sais pas si c'est l'appli ou le banc (voir défauts)
  - geste: #5 | attente: 0 | vu: image refusée par le plafond aux écrans 6, 12, 20 et 30 ; aucun gel
  - geste: #1 | attente: 0 | vu: hors human-act.py : lecture de la consigne ; ls de lotC (hors de mon dossier, tout au début, noms seulement) et de lotC/e ; dans mon dossier : head du rapport, lecture de mes images, de sound-42.txt, de plusieurs screen-N.txt (42 en cours de jeu, d’autres après fin pour vérifier mes citations) et du journal.txt (après fin), notes puis écriture du rapport
  - geste: #6 | attente: 0 | vu: plusieurs commandes lancées dans un même appel (écrans 7-9, 67-68, 89-90, 93-101), toujours l'une après l'autre ; sorties souvent raccourcies par sed ou grep, donc certains écrans n'ont été lus qu'en partie
defauts:
  - geste: #37 | ecran.vu: 38 | cible: bouton « Enregistrer » @ 429,695 | geste.type: touche
    attendu: après avoir changé le nom et la famille, je vois encore mon son, ou un mot me dit où il est rangé | obtenu: retour aux dossiers, plus de son ni de dossier « Ma bibliothèque », aucun message ; je l'ai cru perdu
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 98 | banc?: non | promesse: P086
  - geste: #46 | ecran.vu: 47 | cible: bouton « Rim » @ 364,456 | geste.type: appui-long
    attendu: mon dossier « Ma bibliothèque » avec tous mes sons, quel que soit le pad | obtenu: pas de dossier, car il ne montre que les sons de la famille ouverte ; à l'écran 66 il annonce « 1 son » alors que j'en ai 2, et rien ne le dit
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 66 | banc?: non | promesse: P086
  - geste: #41 | ecran.vu: 42 | cible: bouton (tête qui parle) « Entrée en scène À moi · 0,5 s » @ 294,453 | geste.type: touche
    attendu: je l'entends et « En écoute… » s'affiche, comme pour les sons de l'appli ; l'écran dit « Touche un son pour l'écouter » | obtenu: rien à l'écran, « rien ne joue » ; pourtant « Récents » passe de 3 à 4 sons après un de ces touchers (écran 101), donc le toucher est peut-être bien compté
    symptome: rien | gravite: finition | revu: oui: ecran 100 | banc?: son | promesse: -
  - geste: #16 | ecran.vu: 17 | cible: bouton ★ « Ma bibliothèque » @ 481,504 | geste.type: touche
    attendu: quand je n'ai rien gardé, un mot qui me dit comment garder un son ici | obtenu: le même contenu que « Bibliothèque de sons » (écran 21) sous un autre titre ; le bouton « Garder dans ma bibliothèque » est tout en bas de Rythme
    symptome: sans-aide | gravite: contourne-en-13-gestes | revu: non | banc?: non | promesse: -
  - geste: #77 | ecran.vu: 78 | cible: texte « + Nouvelle partie (copie de A) » @ 188,374 | geste.type: touche
    attendu: ma partie B, sans message sur autre chose | obtenu: le message « « Klaxon de DJ » est dans ta bibliothèque (Percussions)… » revient alors que je venais de supprimer ce son (#74)
    symptome: texte-faux | gravite: finition | revu: non | banc?: temps | promesse: P086
  - geste: #29 | ecran.vu: 30 | cible: bouton «  Garder dans ma bibliothèque » @ 294,750 | geste.type: touche
    attendu: choisir où ranger, ou une famille qui ressemble au son | obtenu: mon sifflet est rangé tout seul dans « Kicks » (et le klaxon dans « Percussions », écran 62) ; il faut ouvrir le crayon pour corriger
    symptome: incompris | gravite: finition | revu: oui: ecran 62 | banc?: non | promesse: -
  - geste: #70 | ecran.vu: 71 | cible: icône (crayon) @ 491,417 | geste.type: touche
    attendu: voir dans « Famille » celle où mon son est rangé | obtenu: aucune famille allumée en vue pour le klaxon rangé en Percussions ; la rangée ne s'est pas placée dessus (lu dans la liste de l'écran, pas de capture)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 26 | vu: crée d'abord un morceau (Structure) | attendu: le nom d'un onglet que je vois en Simple (« Mon morceau »)
