code testé : 4e7f6d868e43fe48d39531e76d4582707cd1f923
joué par : sous-agent neuf
siege: e | profil: t183-Ge | lang: fr | device: phone411 | font: 100 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P042 | texte: Ça sonne déjà juste | ecran: 65 | tenue: oui | pourquoi: un toucher (#65) et le Guide passe à l'étape suivante sans rien changer que je voie ; mais aucun message ne le dit, et l'étape était déjà marquée « ✓ fait » quand je l'ai rouverte
promesse: id=P045 | texte: (jamais affiché) | ecran: - | tenue: pas vue | pourquoi: cherchée sur un morceau neuf dans la fiche du Guide (É98 à É103), dans « Le guide de ton morceau » (É100) et dans « Recette » (É105) ; je n'ai pas rouvert « Où on en est » sur ce morceau neuf
perdu:
  - geste: 14 | ecran: 14 fiche du Guide, liste « Aller plus loin » | je voulais: revenir à la carte de l'étape | j'ai touché: texte « ↓ La carte » | attendu: remonter à la carte | obtenu: la liste descend encore | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: 31 | ecran: 31 carte du Guide | je voulais: « Plus tard » | j'ai touché: texte « ↓ Les choix » | attendu: voir Plus tard et Sauter tout de suite | obtenu: arrêt avant ces boutons, il faut encore glisser, et pareil à chaque étape | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 56 | ecran: 56 Guide, « Écouter en mono » | je voulais: sauter une étape que je ne comprends pas | j'ai touché: bouton « Sauter » | attendu: « Sauté » | obtenu: « C'est fait : C'est vérifié. » et le Guide file à « Partager le morceau » | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 72 | ecran: 72 Mon morceau, les parties | je voulais: agir sur mon refrain de 8 mesures | j'ai touché: icône ⋮ de « C · Refrain 8 mes. » | attendu: la fiche de ce refrain | obtenu: « Partie 8 · C · Refrain », « 1 mes. », « Revient à plusieurs endroits du morceau (17) » : je ne sais plus de quoi on parle | gestes pour m'en sortir: 2 | genre: perdu
  - geste: 92 | ecran: 92 Accueil, bas de page | je voulais: reprendre mon premier morceau | j'ai touché: icône (drapeau) « Reprendre Mon premier morceau » | attendu: mon morceau là où je l'avais laissé | obtenu: « Étape 1 : choisis un style », tout à refaire | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 109 | ecran: 109 choix du style, ouvert depuis l'Accueil | je voulais: revenir à l'Accueil | j'ai touché: retour | attendu: l'Accueil | obtenu: la page « Plus » du morceau | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro : 2
  - Fais-moi un morceau, choix du style : 3
  - Mon morceau avec le Guide ouvert : 6
  - Guide, « Aller plus loin » : 12
  - Son de la piste Lead : 19
  - Clavier : 21
  - Guide, où on en est et le plan : 61
  - Mon morceau, mes pistes : 67
  - Fiche d'une piste (volume) : 68
  - Mon morceau, les parties : 71
  - Fiche d'une partie : 73
  - Clavier, Notes : 82
  - Plus : 85
  - Aide : 86
  - Fais-moi un morceau, étape 2 sur 12 : 96
  - Le guide de ton morceau : 100
  - Recette : 105
  - Mes projets : 111
maladresses:
  - geste: 89 | je quitte la création au milieu, avec la croix, style déjà ouvert | aidé : mon lo-fi est intact et « Sauvegardé » ; mais je reviens à « Plus » et non à « Aide » d'où je venais
  - geste: 73 | je touche « Dupliquer » sans avoir compris la fiche | aidé : « Annuler » (#74) remet tout, avec le message « Annulé : la structure du morceau »
  - geste: 61 | je touche « Les volumes » à moitié caché sous « ↓ La suite » | pas aidé : rien ne se passe, je dois glisser
fonctions:
  - fonction: TUT-094 | trouvee: aide | gestes: 3 | marche: en partie | facile: 2 | faite: 1 | preuve: #86, #92, #108 | pourquoi: trouvé d'abord dans Plus › Aide, puis tout en bas de l'Accueil ; commencer marche (morceau créé, Guide ouvert), mais « Reprendre » recommence à l'étape 1, deux fois sur deux
  - fonction: TUT-097 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #46, #53 | pourquoi: un toucher et « C'est fait », mais il ne dit pas quelles pistes ont changé
  - fonction: TUT-099 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #33, #36, #40 | pourquoi: les trois boutons marchent avec un message clair, mais ils sont sous le bord : « Les choix » puis glisser à chaque fois ; un « Sauter » plus tard a donné autre chose (#56)
  - fonction: TUT-102 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #28 | pourquoi: « ▶ Écouter seul » joue la piste en boucle et dit quoi faire pendant ce temps
  - fonction: TUT-103 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #8 | pourquoi: le mot se lit et son exemple joue ; le morceau continuait de jouer en même temps
  - fonction: TUT-108 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #11, #13 | pourquoi: « Aller plus loin 15 étapes de plus » s'ouvre bien, mais les titres sont du jargon (« du punch et de la colle »)
creation: finie | ce que j'ai fait: lo-fi de l'assistant : mélodie en « Voix robot », 5 notes à moi sur une piste neuve, une note du Lead déplacée et une ajoutée, intro passée de 4 à 8 mesures, volumes placés par le Guide (verdict du banc : mission réussie)
note-navigation: 3 | meilleur ecran: carte du Guide avec « Écouter seul » (É29) | pire ecran: fiche d'une partie (É73) | phrase: le Guide m'emmène loin sans peur de casser, mais il change d'étape tout seul et ses boutons « ↓ » ne vont pas où je crois
abandon: jamais
incidents-banc:
  - geste: 23 | attente: 0 | vu: faute de méthode de ma part : gestes 23 et 24 (deux « tape ») envoyés en parallèle ; résultat cohérent (3 puis 5 notes)
  - geste: 47 | attente: 40 | vu: « Le Guide écoute chaque piste… » a duré environ 40 s, durée non jugée (temps du banc)
  - geste: 74 | attente: 0 | vu: un « echo » vide lancé en parallèle du geste, sans effet sur l'appli
  - geste: 111 | attente: 0 | vu: « Corbeille (1) » dans Mes projets alors que je n'ai rien jeté ; je ne sais pas si cela vient du banc
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat de la fiche et des consignes, ls du dossier du siège, cat de rapport.md, lecture de 3 captures du siège, un tail -30 de journal.txt (il montre des noms internes), écritures de rapport.md
defauts:
  - geste: 92 | ecran.vu: 93 | cible: icône (drapeau) « Reprendre Mon premier morceau » | geste.type: touche
    attendu: retrouver mon premier morceau là où je l'ai laissé | obtenu: « Étape 1 : choisis un style », rien n'est repris, même après avoir créé un morceau par ce chemin
    symptome: mauvais-ecran | gravite: contourne-en-2-gestes | revu: oui: ecran 109 | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 74 | cible: icône (deux feuilles) « Dupliquer » | geste.type: touche
    attendu: le refrain de 8 mesures joué une deuxième fois | obtenu: le refrain passe de 8 à 9 mesures, une seule mesure est copiée, sans rien dire
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 77 | banc?: non | promesse: -
  - geste: 56 | ecran.vu: 57 | cible: bouton « Sauter » | geste.type: touche
    attendu: étape « Écouter en mono » sautée | obtenu: « C'est fait : C'est vérifié. » : une vérification que je n'ai pas faite est notée faite ; la carte a sans doute changé sous mon doigt
    symptome: incompris | gravite: finition | revu: non | banc?: temps | promesse: -
  - geste: 52 | ecran.vu: 53 | cible: texte « ↓ La carte » | geste.type: touche
    attendu: la même étape, « Écouter en mono » | obtenu: l'étape est devenue « Écouter comme sur un téléphone », puis est revenue ; plus tard, allonger l'intro (#71) a remplacé « Partager le morceau » par « Écouter en mono »
    symptome: perdu | gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 64 | ecran.vu: 65 | cible: texte « ✓ Le volume de chaque piste » | geste.type: touche
    attendu: pistes à leur place, puisque le Guide a dit « C'est fait : Placer chaque piste pour moi. » | obtenu: « ✓ fait » et, dessous, « Pas à leur place : Doublure −8,9 dB, Texture −22,2 dB. » ; la Texture est déjà au maximum (+4, É68)
    symptome: texte-faux | gravite: finition | revu: non | banc?: son | promesse: -
  - geste: 101 | ecran.vu: 102 | cible: texte « ↓ La suite » | geste.type: touche
    attendu: la fiche du Guide descend, le bouton est dedans | obtenu: c'est la liste des parties derrière qui descend, la fiche ne bouge pas
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 50 | cible: texte « Master à −1,0 dB, cible −12 LUFS. » | geste.type: touche
    attendu: des mots de débutant en mode Simple | obtenu: « Master », « LUFS », « faders », « mono » sans explication sur la carte
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 75 | ecran.vu: 76 | cible: texte « C · Refrain 8 mes.  ·  Voir les bouts (3) » (le dernier) | geste.type: touche
    attendu: le même nom dans la fiche | obtenu: la fiche s'appelle « Partie 14 · G · Refrain 2 » ; le plan dit aussi « Refrain 2 », la liste non
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 109 | ecran.vu: 110 | cible: retour | geste.type: retour
    attendu: l'Accueil, d'où je venais | obtenu: la page « Plus » du morceau
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 45 | ecran.vu: 46 | cible: bouton « C'est fait » | geste.type: touche
    attendu: que « Ta touche à toi » me fasse faire quelque chose | obtenu: l'étape est validée alors que je n'ai rien fait, et parle de « fill » sans l'expliquer
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 39 | vu: « Nappe » (long son doux) pour la piste « Piano » | attendu: le mot « Piano » ou « Accords »
  - ecran: 87 | vu: « Fais-moi un morceau » après avoir touché « Mon premier morceau, avec le Guide » | attendu: « Mon premier morceau »
