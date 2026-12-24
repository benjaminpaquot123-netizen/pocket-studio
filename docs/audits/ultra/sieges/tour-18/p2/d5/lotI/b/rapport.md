code testé : dc9ee8d62fc28adfe40d756b580724344316135c
joué par : sous-agent neuf

siege: b | profil: t182-Ib | lang: fr | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: Pad Live NOUVEAU Des pads prêts à jouer, tes sons, des effets live. Ça sonne tout de suite. | ecran: 2 | tenue: oui | pourquoi: 16 pads déjà remplis à l'arrivée, le premier que j'ai touché a joué (#4) ; l'écran dit « effets live », pas « effets de scène » ; je n'ai pas essayé les effets
promesse: id=P073 | texte: (message jamais affiché) | ecran: 4 | tenue: pas vue | pourquoi: les pads étaient déjà pleins dès l'ouverture de Pad Live, aucun message de préparation sur mes écrans
perdu:
  - geste: #5 | ecran: 5 Pad Live | je voulais: lancer la ligne du haut, celle des boucles | j'ai touché: bouton ▶ @ 550,260 | attendu: les boucles tournent | obtenu: trop loin de mon pouce, #6 pareil | gestes pour m'en sortir: 2 | genre: cul-de-sac
  - geste: #15 | ecran: 15 Gros pads | je voulais: fermer | j'ai touché: bouton ✕ @ 54,54 | attendu: retour à Pad Live | obtenu: trop loin du pouce, sorti avec le retour du téléphone | gestes pour m'en sortir: 1 | genre: cul-de-sac
  - geste: #22 | ecran: 22 Pad Live | je voulais: réécouter ma prise posée sur B1 | j'ai touché: onglet « B » @ 108,135 | attendu: voir le pad B1 | obtenu: trop loin du pouce ; glisser vers le bas ou de côté ne change pas de page | gestes pour m'en sortir: 3 | genre: cul-de-sac
  - geste: #25 | ecran: 25 Pad Live | je voulais: changer de pack | j'ai touché: bouton (notes sur une pile) « Fête » @ 321,135 | attendu: une liste de packs | obtenu: trop loin du pouce, pareil au #55 | gestes pour m'en sortir: jamais sorti | genre: cul-de-sac
  - geste: #31 | ecran: 31 Changer le son | je voulais: revenir d'un cran, aux réglages du pad | j'ai touché: retour | attendu: le panneau « Pad A16 » | obtenu: directement Pad Live | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: #38 | ecran: 38 Pad Live, Plus | je voulais: comprendre « Briques » | j'ai touché: le bouton « Briques » de Plus | attendu: d'autres carrés de couleur | obtenu: un grand tableau vide avec A à H, Batterie, Acid 303, Synthé | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Pad Live : 4
  - Pad Live, Plus : 9
  - Gros pads : 10
  - Ta prise (où la mettre) : 21
  - Réglages du pad A16 : 28
  - Changer le son : 31
  - Aide « Enregistrer ce que je joue » : 33
  - Aide de Plus (Tout couper, Briques…) : 37
  - Briques : 39
  - Briques en grand : 49
  - Briques, onglet Pads : 50
maladresses:
  - geste: #30 | j'ai ouvert « Changer le son » puis changé d'avis (retour, #31) | rien de perdu, mais l'appli m'a ramené un écran trop loin
  - geste: #42 | j'ai touché « Tout couper » en plein enregistrement | l'appli m'a aidé : tout s'est arrêté et la prise d'une mesure m'a été proposée au lieu d'être perdue
fonctions:
  - fonction: ACC-005 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #3 | pourquoi: il faut d'abord descendre dans la liste, et le milieu de la carte était trop loin du pouce
  - fonction: LIV-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: un toucher, un son, et les noms sont écrits sur les pads
  - fonction: LIV-069 | trouvee: seul | gestes: 1 | marche: pas jugé | facile: - | faite: - | preuve: #34 | pourquoi: le ▶ du haut se voit mais mon pouce ne l'atteint pas ; la musique est partie en lançant une boucle (#50, ▶ devient ■) et s'est arrêtée avec « Tout couper » (#54), jamais avec ce bouton
  - fonction: LIV-071 | trouvee: seul | gestes: 3 | marche: en partie | facile: 3 | faite: 3 | preuve: #7 | pourquoi: le ▶ de la ligne 3 joue ses quatre pads (ligne 4 aussi, #41) ; l'arrêt d'une ligne n'est pas vérifié, la seule ligne avec des boucles est trop haute
  - fonction: LIV-073 | trouvee: non | gestes: 2 | marche: pas jugé | facile: 0 | faite: - | preuve: #55 | pourquoi: « Fête » semble être le choix du pack, touché deux fois à deux endroits, hors de portée ; pas d'autre chemin vu dans Plus ni dans l'aide
  - fonction: LIV-076 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #54 | pourquoi: deux boucles tournaient, un toucher et plus rien ne joue
creation: finie | ce que j'ai fait: joué des pads et des roulements, enregistré deux prises (3 mesures sur le pad B1, 1 mesure dans une brique), puis fait tourner la basse et l'Acid 303 ensemble ; je n'ai pas pu réécouter mes prises
note-navigation: 3 | meilleur ecran: Pad Live | pire ecran: Briques | phrase: Les carrés, c'est génial tout de suite, mais d'une seule main la moitié du haut est interdite.
abandon: jamais
incidents-banc:
  - geste: #52 | attente: 0 | vu: aucun incident du banc. Outils utilisés hors human-act.py : lecture des consignes, de mes images (1, 4, 11, 39, 52) et des fichiers de mon dossier de siège, dont journal.txt et mesures.json après « fin » pour les numéros de gestes ; une fois (écran 52), image, lecture et retour demandés d'un coup au lieu d'un par un ; pas de notes écrites au geste 40, tout est écrit à la fin
  - geste: #56 | attente: 0 | vu: verdict du banc : mission partielle, « premier son en 4 gestes (visé : 1) » ; de mon côté, les trois buts ont été atteints : son #4, prise #20 et #21, stop #42 et #54
defauts:
  - geste: #55 | ecran.vu: 56 | cible: bouton (notes sur une pile) « Fête » @ 321,135 | geste.type: touche
    attendu: la liste des packs s'ouvre | obtenu: trop loin du pouce, aucun autre chemin trouvé
    symptome: hors-pouce | gravite: mission-impossible | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: #6 | ecran.vu: 7 | cible: bouton ▶ @ 550,260 | geste.type: touche
    attendu: les boucles de la première ligne partent | obtenu: hors de portée, alors que les trois seules boucles sont sur cette ligne ; atteintes plus tard par Plus, Briques, plein écran, Pads
    symptome: hors-pouce | gravite: contourne-en-5-gestes | revu: oui: ecran 7 | banc?: non | promesse: -
  - geste: #22 | ecran.vu: 23 | cible: onglet « B » @ 108,135 | geste.type: touche
    attendu: voir et rejouer la prise que l'appli vient de poser sur le pad B1 | obtenu: hors de portée, et glisser ne change pas de page : ma prise est rangée là où je ne peux pas aller
    symptome: hors-pouce | gravite: mission-impossible | revu: non | banc?: non | promesse: -
  - geste: #34 | ecran.vu: 35 | cible: bouton ▶ @ 237,45 | geste.type: touche
    attendu: la musique démarre | obtenu: hors de portée ; pour l'arrêt, « Tout couper » en bas dépanne
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #28 | ecran.vu: 29 | cible: bouton « Boucle : un toucher lance, un autre arrête » @ 259,313 | geste.type: touche
    attendu: le pad du bas devient une boucle | obtenu: hors de portée, le choix est en haut du panneau
    symptome: hors-pouce | gravite: mission-impossible | revu: non | banc?: non | promesse: -
  - geste: #15 | ecran.vu: 16 | cible: bouton ✕ @ 54,54 | geste.type: touche
    attendu: fermer les gros pads | obtenu: hors de portée, le retour du téléphone ferme
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #31 | ecran.vu: 32 | cible: texte « Changer le son » @ 124,151 | geste.type: retour
    attendu: revenir aux réglages du pad A16 | obtenu: retour direct à Pad Live, les réglages sont fermés aussi
    symptome: mauvais-ecran | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #36 | ecran.vu: 37 | cible: texte « Tout couper (le carré rouge, en bas) arrête tout : les pads, la musique et le temps. » | geste.type: touche
    attendu: la couleur annoncée est celle du bouton | obtenu: avec mon thème daltonien, le bouton est orange, pas rouge
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #38 | ecran.vu: 39 | cible: titre « Briques » @ 126,13 | geste.type: touche
    attendu: lire le titre en entier | obtenu: le haut du titre est coupé par le bord de l'écran
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #51 | ecran.vu: 52 | cible: texte « 1 mes. » @ 367,665 | geste.type: touche
    attendu: lire la durée sous le nom de la boucle | obtenu: seul le haut des lettres dépasse sur les pads au nom de deux lignes (boucles, Cri « Go go go! », Charley ouvert)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 37 | vu: le carré rouge | attendu: le carré « Tout couper »
