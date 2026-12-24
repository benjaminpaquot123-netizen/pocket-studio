code testé : 6bb1ebf3291fbc38179b85f8c67065a6380053c3
joué par : sous-agent neuf

siege: d | profil: t182-Hd | lang: nl | device: tablet8 | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P019 | texte: « Alles wordt vanzelf opgeslagen, bij elke handeling. » | ecran: 70 | tenue: oui | pourquoi: clap posé au geste 72, sortie vers Start au geste 74, « Doorgaan » : le clap est toujours là (écran 77) ; de même volume du Synth et clap de B (écrans 48 et 49). Pas testé : appli tuée par le téléphone.
perdu:
  - geste: 3 | ecran: 4, accueil d'arrivée | je voulais: agrandir et changer les couleurs avant de commencer | j'ai touché: « ↓ 2 more » | attendu: un bouton de réglages, comme pour la langue | obtenu: aucun réglage ; il a fallu créer un morceau, puis More et Settings | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: 37 | ecran: 38, Mix | je voulais: régler le son de ce que j'avais fait | j'ai touché: onglet « Mix » | attendu: Drums et Synth, comme dans « MY TRACKS » | obtenu: une piste « Acid 303 » en plus, que je n'ai jamais créée | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 75 | ecran: 76, menu Meer | je voulais: revenir à mon morceau | j'ai touché: « Doorgaan Eenvoudig Mijn project 1 » | attendu: mon morceau | obtenu: le menu Meer, d'où j'étais parti | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - Accueil d'arrivée : 1
  - Choix de la langue : 2
  - Choix du mode : 5
  - Rythme : 6
  - Menu More / Meer : 7
  - Réglages : 8
  - Clavier : 25
  - Notes (piano roll) : 27
  - Mon morceau : 33
  - Mix : 38
  - Partager : 40
  - Export en cours : 41
  - Choix de l'appli d'envoi : 42
  - Bilan du partage : 43
  - Mes projets : 45
  - Accueil de reprise : 46
  - Live : 51
  - Aide : 54
  - Étiquettes de l'écran (?) : 66
  - Visite rapide : 70
maladresses:
  - geste: 30 | touché deux fois la même case de Sol, la note s'est effacée | l'appli n'a rien dit sur le moment, mais Undo l'a rendue avec « Undone: the notes » (écran 32)
  - geste: 52 | retour en pleine lecture du Live | bien géré : revenu au menu More, la musique continue, rien de perdu
fonctions:
  - fonction: ACC-094 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #3 | pourquoi: bouton de langue dès l'accueil ; retour au néerlandais depuis les réglages sans couper la musique (écran 64)
  - fonction: ACC-095 | trouvee: seul | gestes: 7 | marche: oui | facile: 3 | faite: 5 | preuve: #11 | pourquoi: les couleurs changent aussitôt, mais on ne trouve le réglage qu'après avoir créé un morceau
  - fonction: ACC-096 | trouvee: seul | gestes: 6 | marche: en partie | facile: 3 | faite: 3 | preuve: #72 | pourquoi: 130 % puis 100 % immédiats et gardés, textes plus grands, mais les pads rapetissent (écrans 73 et 82)
  - fonction: ACC-097 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 3 | preuve: #30 | pourquoi: Do, Mi et Sol écrits en Do Ré Mi ; seul « Do » est écrit sur les touches ; « C D E » pas essayé
  - fonction: ACC-098 | trouvee: seul | gestes: 4 | marche: pas jugé | facile: 5 | faite: - | preuve: #16 | pourquoi: les deux interrupteurs changent et restent gardés (écran 61) ; la vibration elle-même ne se sent pas au banc
  - fonction: ACC-075 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #40 | pourquoi: les cinq onglets ouverts, chacun du premier coup, musique jamais coupée
creation: finie | ce que j'ai fait: appli passée en anglais, à 130 %, en thème daltonien et Do Ré Mi, puis un rythme kick, snare, hi-hat, trois notes, une partie B avec un clap, et un fichier partagé
note-navigation: 4 | meilleur ecran: Rythme | pire ecran: accueil d'arrivée (pas de taille ni de couleurs) | phrase: Je m'y retrouve vite et rien ne se perd, mais pour quelqu'un qui voit mal il faut d'abord savoir ouvrir un morceau.
abandon: jamais
incidents-banc:
  - geste: 10 | attente: 0 | vu: erreur du testeur, pas du banc : les gestes 10 et 11 sont partis dans le même envoi, sans lire l'écran 11 entre les deux ; les deux ont marché
  - geste: 5 | attente: 0 | vu: erreur du testeur : les gestes 5 et 7, le geste 72 et `fin` sont partis dans le même envoi qu'une demande ou une lecture d'image ; pour 5 et 7 le texte de l'écran était lu, pas encore l'image
  - geste: 80 | attente: 0 | vu: verdict du banc « partielle » (morceau ≥ 3 parties et ≥ 2 min : non ; fichier partagé : oui) ; les trois buts du brief sont atteints : son écran 24, partie B écran 34, partage écran 43 ; le morceau fait 2 parties et 0:04
defauts:
  - geste: 71 | ecran.vu: 73 | cible: bouton « 130% » | geste.type: touche
    attendu: à 130 %, les pads grandissent ou gardent au moins leur taille | obtenu: le texte grandit mais chaque pad passe d'environ 116 à 72 px de haut (écran 82 à 100 %, écran 73 à 130 %)
    symptome: incompris
    gravite: finition | revu: oui: ecran 82 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: texte « Acid 303 » | geste.type: touche
    attendu: le Mix montre les mêmes pistes que « MY TRACKS » (Drums et Synth, écran 33) | obtenu: une piste « Acid 303 » jamais créée, sans explication
    symptome: incompris
    gravite: finition | revu: oui: ecran 48 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 27 | cible: bouton « Notes » | geste.type: touche
    attendu: en Do Ré Mi, je lis le nom de chaque touche pour écrire ma note | obtenu: à l'image, seul « Do4 » est écrit, il faut compter pour trouver Mi et Sol
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 58 | cible: texte « Heartbeat at launch » | geste.type: glisse
    attendu: toutes les vibrations au même endroit, sous « TOUCH » | obtenu: une troisième vibration, au lancement, est rangée sous « SOUND » ; rien ne dit si « Vibrations » la coupe
    symptome: incompris
    gravite: finition | revu: oui: ecran 60 | banc?: non | promesse: -
mots-faux:
  - ecran: 75 | vu: Opgeslagen zojuist | attendu: Zojuist opgeslagen
