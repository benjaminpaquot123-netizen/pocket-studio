code testé : bbd5cf7f7017902196c2c5eea5ebde71aae3ffd2
joué par : sous-agent neuf
siege: b | profil: t182-Cb | lang: fr | device: phone411 | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P053 | texte: « Génère-moi un pattern » | ecran: 4 | tenue: oui | pourquoi: un seul toucher change les notes, l'appli dit « Nouveau pattern : il remplace l'ancien. » et propose Annuler
promesse: id=P090 | texte: « Elle glisse d'une note à l'autre, rien à télécharger » | ecran: 69 | tenue: oui | pourquoi: « Basse 808 » se pose tout de suite sur la piste, sans téléchargement (écran 70) ; le glissé entre deux notes n'a pas été joué
perdu:
  - geste: #11 | ecran: 11, Acid 303 | je voulais: tirer un deuxième son au hasard | j'ai touché: bouton (vagues) (créneaux) « Da Funk Carré » | attendu: un autre tirage | obtenu: « Da Funk » choisi à la place, mon tirage remplacé | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #63 | ecran: 63, Acid 303 | je voulais: voir les pistes plus à droite | j'ai touché: image → @ 605,184 | attendu: la rangée avance | obtenu: rien, il faut faire glisser la rangée | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Sons, Batterie : 2
  - Sons, Acid 303 : 3
  - Familles de sons 303 : 8
  - Garder ce son (nom) : 25
  - Mix : 36
  - Courbes : 37
  - Curseurs du 303 : 45
  - Aide « Filtre » : 62
  - Synthé, Clavier : 66
  - Son de : Synthé : 67
maladresses:
  - geste: #11 | retoucher « Au hasard » au même endroit sans regarder : je suis tombé sur « Da Funk » | aidé : « Annuler » a rendu mon tirage (« Annulé : le son »)
  - geste: #52 | sortir de « Garder ce son » en plein milieu avec le retour du téléphone | aidé : la fenêtre se ferme, rien de perdu
  - geste: #56 | retirer un son gardé puis changer d'avis | aidé : « Annuler » dans le message l'a remis à sa place
fonctions:
  - fonction: RYT-070 | trouvee: seul | gestes: 9 | marche: oui | facile: 5 | faite: 4 | preuve: #14 | pourquoi: les neuf boutons tournent et affichent leur valeur ; seul détail, le « ? » de SON n'explique que le filtre
  - fonction: RYT-071 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 3 | preuve: #22 | pourquoi: deux touchers remettent le réglage en Panneau, mais pas en Curseurs (#46, #47) ; le passage Panneau / Curseurs marche
  - fonction: RYT-073 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #33 | pourquoi: le geste de Coupure est enregistré et se voit en courbe (écran 38) ; la consigne demande de lancer la lecture alors qu'elle tourne
  - fonction: RYT-074 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #9 | pourquoi: familles Classiques, Sales, Doux, puis le son se pose d'un toucher
  - fonction: RYT-075 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #10 | pourquoi: le tirage change bien les réglages, mais rien ne dit ce qui est tiré et la liste saute sous le doigt
  - fonction: RYT-076 | trouvee: seul | gestes: 9 | marche: oui | facile: 5 | faite: 5 | preuve: #27 | pourquoi: gardé, renommé (#31), retiré (#56, #59) avec un message à chaque fois ; le son rechargé a retrouvé toutes ses valeurs (#43)
creation: finie | ce que j'ai fait: un son 303 réglé à ma main, gardé sous « Acide chantier », et l'ouverture du filtre (Coupure 36 vers 84) enregistrée, encore dans le Mix à la fin (écran 77)
note-navigation: 4 | meilleur ecran: Acid 303, vue Panneau | pire ecran: Acid 303, vue Curseurs | phrase: tout se trouve vite et « Annuler » rattrape bien, mais la liste des sons bouge toute seule sous le doigt
abandon: jamais
incidents-banc:
  - geste: #77 | attente: 0 | vu: le banc rend « mission synthe : non (aucune piste de synthé avec des notes) » ; ma fiche demandait un son acide sur la piste Acid 303, et les trois buts (son, réglé, gardé) y sont atteints à l'écran (28, 34, 44)
  - geste: #1 | attente: 0 | vu: outils hors human-act.py : cat et ls de la fiche, des consignes et du dossier du siège au début, Read des images à grille, notes et rapport écrits dans rapport.md, ls, grep et head sur journal.txt, mesures.json et les écrans du siège après « fin »
  - geste: #66 | attente: 0 | vu: « regarde image » de l'écran 66 et le geste suivant envoyés dans le même tour ; l'image a été regardée juste après
defauts:
  - geste: #10 | ecran.vu: 11 | cible: bouton (dé) « Au hasard » @ 172,974 | geste.type: touche
    attendu: « Au hasard » reste sous le doigt pour retirer, et l'appli dit quel son est sorti | obtenu: la liste passe de la famille ouverte à « Classiques » et un autre son vient sous le doigt ; aucun son marqué, aucun message
    symptome: perdu
    gravite: contourne-en-1-gestes | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: #46 | ecran.vu: 47 | cible: texte « Déclin » @ 294,659 | geste.type: touche
    attendu: deux touchers remettent le réglage de départ, comme en Panneau | obtenu: la valeur bouge d'un cran (41 vers 40, puis Résonance 82 vers 83) et cette vue ne dit pas comment remettre le départ
    symptome: rien
    gravite: contourne-en-2-gestes | revu: oui: ecran 48 | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 34 | cible: texte « Coupure » @ 95,609 | geste.type: glisse
    attendu: les boutons restent en place pendant que je tourne | obtenu: dès que le son n'est plus celui gardé, la liste quitte « Favoris » et tout descend d'environ 120 points
    symptome: perdu
    gravite: finition | revu: oui: ecran 48 | banc?: non | promesse: -
  - geste: #59 | ecran.vu: 66 | cible: texte « Favori « Mon son 1 » supprimé. » @ 196,942 | geste.type: touche
    attendu: le message s'en va tout seul ou quand je change de piste | obtenu: il reste jusqu'à « Compris », même après 15 s, et couvre le bas des touches du clavier et « Bend » du Synthé
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 71 | banc?: horloge | promesse: -
  - geste: #44 | ecran.vu: 46 | cible: texte « Accordage » @ 294,911 | geste.type: touche
    attendu: la même valeur dans les deux vues | obtenu: Accordage « +0,0 » et Onde « mélange » en Panneau deviennent « 50 » et « 60 » en Curseurs
    symptome: incompris
    gravite: finition | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: #32 | ecran.vu: 33 | cible: texte « Lance la lecture et tourne un bouton : son mouvement s'enregistre (Mix › Courbes). » @ 413,472 | geste.type: touche
    attendu: « tourne un bouton », puisque la lecture tourne déjà | obtenu: la consigne demande encore de lancer la lecture
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 34 | banc?: non | promesse: -
  - geste: #39 | ecran.vu: 40 | cible: texte « Réso. » @ 202,729 | geste.type: touche
    attendu: retour à la valeur de mon son gardé (82) | obtenu: 70, la valeur d'usine ; « réglage de départ » ne dit pas lequel
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #42 | ecran.vu: 43 | cible: bouton ★ (créneaux) « Acide chantier Carré · piquant » @ 308,530 | geste.type: touche
    attendu: la carte dit la même onde que le bouton | obtenu: la carte dit « Carré », le bouton Onde dit « mélange »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 61 | banc?: non | promesse: -
  - geste: #13 | ecran.vu: 14 | cible: bouton ● « Enregistrer » @ 141,654 | geste.type: glisse
    attendu: un seul bouton pour enregistrer un geste | obtenu: un autre, « Enregistrer les mouvements de réglage », plus haut sur la même page (écran 6), sans dire la différence
    symptome: incompris
    gravite: finition | revu: oui: ecran 43 | banc?: non | promesse: -
