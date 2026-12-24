code testé : b8d3ae861cec4bf6b6d4f1b8e041ebf28e0a4b55
joué par : sous-agent neuf

siege: e | profil: t183-He | lang: fr | device: phone | font: 100 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P051 | texte: - | ecran: - | tenue: pas vue | pourquoi: aucune des trois phrases n'est apparue sur mes 119 écrans ; le plus proche est « Entendue seulement quand tout le morceau joue. » (écran 105, sous Souffle montant), un autre texte
perdu:
  - geste: #1 | ecran: 1, premier lancement | je voulais: me faire créer un morceau | j'ai touché: « Fais-moi un morceau L'appli compose, tu écoutes et tu changes. » | attendu: l'assistant s'ouvre | obtenu: trop loin du pouce, deux refus (#1, #2) | gestes pour m'en sortir: 8 | genre: trop de pas
  - geste: #30 | ecran: 30, étape 2 de l'assistant | je voulais: aucune mélodie, mais garder la ligne acide | j'ai touché: « Pas de mélodie pour l'instant Juste la batterie : tu ajouteras les notes plus tard. » | attendu: la ligne acide reste | obtenu: elle a disparu, vu seulement au récapitulatif (écrans 37 et 38) | gestes pour m'en sortir: 13 | genre: retour surprenant
  - geste: #108 | ecran: 108, Clavier | je voulais: changer des notes de ma ligne acide dans le morceau créé | j'ai touché: « Notes » | attendu: la grille de notes | obtenu: trop loin du pouce ; j'ai cherché par le Guide et la fiche de piste, pas d'entrée vers les notes sur ce que j'en ai vu | gestes pour m'en sortir: 10, sans succès | genre: cul-de-sac
ecrans-vus:
  - Premier lancement : 1
  - Rythme : 5
  - Plus : 6
  - Mes projets : 7
  - Accueil « Que veux-tu faire ? » : 9
  - Nouveau morceau : 10
  - Simple ou Pro ? : 11
  - Assistant, choix du style : 12
  - Mon morceau : 15
  - Guide ouvert : 16
  - Assistant, durée et ambiance : 25
  - Assistant, étapes de batterie : 32
  - Assistant, récapitulatif : 37
  - Assistant, ligne acide : 51
  - Assistant, basse, nappe, mélodie : 66
  - Feuille d'une partie : 76
  - Clavier : 83
  - Mix : 86
  - Changer le son d'un pad : 90
  - Ce qui joue : 100
  - Carte du Guide : 113
  - Fiche : Acid 303 : 118
maladresses:
  - geste: #30 | j'ai choisi « Pas de mélodie » trop vite, puis six fois « Retour » (#38 à #43) | l'appli ne m'a pas prévenu, mais le retour marche bien
  - geste: #51 | j'ai coupé la ligne acide, puis je l'ai remise (#52) | l'appli m'a aidé : elle dit ce que ça change et tout est revenu
fonctions:
  - fonction: ACC-021 | trouvee: seul | gestes: 14 | marche: en partie | facile: 3 | faite: 2 | preuve: #14 | pourquoi: le morceau est créé et joue, mais au premier lancement le bouton direct est hors du pouce ; il a fallu passer par Plus, Mes projets et l'accueil
  - fonction: TUT-080 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 1 | preuve: #30 | pourquoi: « Gamme La mineure · accords i – i – VII – VII » se lit bien, mais « Pas de mélodie » enlève aussi la ligne acide sans le dire
  - fonction: TUT-082 | trouvee: seul | gestes: 1 | marche: pas jugé | facile: - | faite: - | preuve: #25 | pourquoi: les trois durées se voient tout de suite, mais « Moyen » est hors du pouce ; un seul essai, je suis resté sur « Complet »
  - fonction: TUT-085 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 3 | preuve: #57 | pourquoi: garder, enlever, changer une note, accentuer et glisser marchent (#51, #52, #57 à #60) ; le signe ↑ n'est pas expliqué dans la consigne
  - fonction: TUT-087 | trouvee: seul | gestes: 8 | marche: oui | facile: 4 | faite: 3 | preuve: #56 | pourquoi: 2 mesures, densité 47 %, ligne générée moins dense, modèle Saturée, coupure, résonance faits ; « Celle du style » et plus dense pas essayés ; pas d'écoute possible en tournant les boutons
  - fonction: TUT-073 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #14 | pourquoi: « Créer et écouter » crée et joue aussitôt, mais la lecture était déjà à la montée, mesure 57 sur 176
creation: en partie | ce que j'ai fait: techno acide sans mélodie, ligne 303 générée puis retouchée dans l'assistant, kick changé, intro raccourcie de 176 à 172 mesures ; verdict du banc : partielle, manque la mélodie (son et structure faits) ; mes notes n'ont changé que dans l'assistant, pas dans le morceau créé
note-navigation: 3 | meilleur ecran: Assistant, ligne acide (51) | pire ecran: Clavier (108) | phrase: l'assistant fait vite un vrai morceau, mais d'une seule main les boutons importants sont trop haut
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucune panne du banc
  - geste: #7 | attente: 0 | vu: faute de méthode de ma part : #7 et #8 envoyés dans le même message, contre la consigne ; un seul geste par message ensuite
  - geste: - | attente: 0 | vu: outils hors human-act.py : pendant le jeu, Read sur 4 images de mon siège (écrans 2, 15, 51, 61) ; avant, cat et ls sur la fiche, la consigne et mon dossier ; après « fin », lecture de journal.txt, mesures.json, textes d'écran et images 26 et 109 de mon siège, puis écriture de ce rapport ; aucun code lu
  - geste: - | attente: 0 | vu: notes non écrites en route : ma mémoire a été résumée vers l'écran 82, les gestes d'avant sont revérifiés dans le journal
defauts:
  - geste: #1 | ecran.vu: 1 | cible: « Fais-moi un morceau L'appli compose, tu écoutes et tu changes. » | geste.type: touche
    attendu: ouvrir l'assistant dès le premier lancement, d'une main | obtenu: carte trop haute pour le pouce droit, refusée au milieu et au bord
    symptome: hors-pouce | gravite: contourne-en-8-gestes | revu: oui: ecran 3 | banc?: non | promesse: -
  - geste: #25 | ecran.vu: 25 | cible: « Moyen environ 2 min 50 » | geste.type: touche
    attendu: choisir la durée moyenne | obtenu: rangée des durées trop haute pour le pouce, déjà en haut de l'écran donc impossible à rapprocher en défilant ; un seul essai
    symptome: hors-pouce | gravite: mission-impossible | revu: non | banc?: non | promesse: -
  - geste: #30 | ecran.vu: 37 | cible: « Pas de mélodie pour l'instant Juste la batterie : tu ajouteras les notes plus tard. » | geste.type: touche
    attendu: en Acid techno, garder l'étape de la ligne acide ou dire clairement qu'elle part aussi | obtenu: 12 étapes deviennent 8, plus de ligne acide, alors que l'étape du clap dit encore « toute la place reste à la ligne acide »
    symptome: incompris | gravite: contourne-en-13-gestes | revu: non | banc?: non | promesse: -
  - geste: #108 | ecran.vu: 108 | cible: « Notes » | geste.type: touche
    attendu: ouvrir les notes de la piste | obtenu: bouton trop haut pour le pouce, même liste ramenée en haut (écran 83) ; un seul essai du bouton, aucun autre chemin trouvé avant la fin du budget
    symptome: hors-pouce | gravite: mission-impossible | revu: non | banc?: non | promesse: -
  - geste: #117 | ecran.vu: 118 | cible: « Joue dans 34 parties sur 34. » | geste.type: touche
    attendu: le même compte que « Ce qui joue » | obtenu: « Ce qui joue » donne la batterie seule dans les parties 1, 2 et 34 (écrans 100 et 102), la fiche de l'Acid 303 dit 34 sur 34
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #118 | ecran.vu: 119 | cible: « Aucune courbe ne la fait bouger. » | geste.type: glisse
    attendu: une fiche qui ne se contredit pas | obtenu: plus haut, la même fiche conseille une acide qui « bouge tout le morceau », sans dire que la mienne ne bouge pas ni comment faire
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #61 | ecran.vu: 63 | cible: « Avec le rythme » | geste.type: glisse
    attendu: écouter la ligne en réglant modèle, coupure et résonance | obtenu: le bouton d'écoute est sorti de l'écran quand on arrive aux boutons du son
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #72 | ecran.vu: 74 | cible: « Une petite visite te montre ensuite comment jouer tout le morceau et écouter chaque partie. » | geste.type: touche
    attendu: la petite visite annoncée | obtenu: pas de visite vue, le Guide s'ouvre sur « Le kick (le « boum ») »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #111 | ecran.vu: 112 | cible: « ↓ La carte » | geste.type: touche
    attendu: arriver à la carte du Guide | obtenu: la page descend un peu sans montrer la carte, il faut toucher une deuxième fois
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 76 | vu: « 8 mes. · × 4 » en haut et « ×2 » près de la longueur | attendu: dire que ×2 est un bouton qui double
  - ecran: 82 | vu: « A · Intro » juste avant « L · Fin » | attendu: un nom de fin, par exemple « Sortie »
  - ecran: 58 | vu: « La# » dans l'assistant | attendu: « Si♭ », car le clavier du morceau nomme les notes en bémols (écran 83)
