code testé : b8d3ae861cec4bf6b6d4f1b8e041ebf28e0a4b55
joué par : sous-agent neuf

siege: f | profil: t183-Hf | lang: fr | device: phone | font: 130 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P049 | texte: « Tes choix seront perdus. Tu pourras le relancer depuis Mes projets › « Fais-moi un morceau ». » | ecran: 51 | tenue: oui | pourquoi: le bouton « Fais-moi un morceau » est bien dans Mes projets (82) et relance l'assistant à l'étape 1 (83) ; le nom écrit diffère du brief (« Nouveau morceau guidé ») mais correspond au bouton. J'ai touché « Continuer » : la perte des choix elle-même n'a pas été vérifiée
promesse: id=P054 | texte: « La house d'Afrique du Sud portée par les percussions : congas, shaker, marimba et nappes chaudes. » | ecran: 7 | tenue: oui | pourquoi: l'assistant propose d'office Conga (22), Shaker (26), une nappe (53) et Marimba (58) ; vérifié pour Afro house seulement, les phrases d'exemple du brief n'ont pas été vues
perdu:
  - geste: 24 | ecran: 24, étape Percussion | je voulais: une conga du style | j'ai touché: bouton (disque) « Percu 3 Afro house » | attendu: un nom qui dit l'instrument | obtenu: « Percu 2, 3, 4… » : rien ne dit conga, cloche ou shaker, il faut tout écouter | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 46 | ecran: 46, étape Basse | je voulais: choisir le motif de la basse | j'ai touché: la liste des sons (défilement) | attendu: les motifs près du choix du son | obtenu: ils sont sous toute la liste des sons, 3 défilements, et rien en haut ne les annonce | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: 64 | ecran: 64, Son de : Lead | je voulais: comparer plusieurs sons | j'ai touché: bouton « Vibraphone Sons numériques des années 80 » | attendu: rester dans la liste | obtenu: le panneau s'est fermé tout seul (j'y étais venu par le Guide) | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 73 | ecran: 74, Jouer depuis… | je voulais: retrouver mes parties | j'ai touché: icône « Intro 2 en boucle » | attendu: Intro, Groove, Montée… comme au résumé | obtenu: plus de 15 lignes, « Intro 2 » avant « Intro », « Drop » trois fois de suite | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - Accueil de bienvenue : 1
  - Simple ou Pro : 2
  - Assistant, choix du style : 3
  - Assistant, durée et ambiance : 8
  - Assistant, lignes de batterie : 11
  - Assistant, basse : 44
  - Assistant, nappe / accords : 53
  - Assistant, mélodie : 58
  - Assistant, résumé : 59
  - Quitter sans créer le morceau : 51
  - Mon morceau : 62
  - Son de : Lead : 64
  - Clavier : 66
  - Rythme : 73
  - Jouer depuis… : 74
  - Mes projets : 82
maladresses:
  - geste: 26 | coupé le charley fermé puis changé d'avis | oui : « Cette ligne restera vide : tu pourras l'ajouter plus tard… », et tout revient en rallumant
  - geste: 50 | touché ✕ au milieu de l'étape 10 | oui : l'appli demande confirmation, « Continuer » ramène au même endroit avec mes choix
  - geste: 86 | touché ✕ à l'étape 2 d'un second morceau | non : l'assistant se ferme sans rien demander
fonctions:
  - fonction: TUT-083 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #34 | pourquoi: interrupteur en haut de chaque étape, l'effet est expliqué, choix gardé après Retour et « pas utilisée » au résumé (61)
  - fonction: TUT-084 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #19 | pourquoi: un toucher joue et choisit le son, « Avec le rythme » le joue avec les autres lignes ; mais les sons du pack ne sont que des numéros
  - fonction: TUT-090 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #53 | pourquoi: « Créer cette piste » cache et rend les sons, mais éteint il ne dit pas ce qui se passera, alors que la batterie le dit ; essayé sur la nappe seulement, puis rallumé
  - fonction: TUT-091 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #45 | pourquoi: Basse ronde puis Nappe chaude choisies d'un toucher, noms parlants, reprises au résumé
  - fonction: TUT-092 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #49 | pourquoi: « 3-2-2-3 Ça chaloupe » choisi et joué aussitôt ; il a fallu défiler toute la liste des sons, et le résumé ne rappelle pas le motif
  - fonction: TUT-093 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #61 | pourquoi: résumé clair avec chaque son choisi, sons de batterie retrouvés sur les pads (73) ; le plan obtenu n'est pas tout à fait celui annoncé
creation: finie | ce que j'ai fait: un afro house à 122 BPM ; batterie (sauf le shaker gardé), basse et nappe choisies par moi, marimba changé ensuite en vibraphone, 3 notes enregistrées au clavier, Groove doublé
note-navigation: 4 | meilleur ecran: Assistant, résumé | pire ecran: Jouer depuis… | phrase: On me tient la main sans me presser, mais une fois le morceau créé il y a des pistes et des parties que je n'ai pas demandées.
abandon: jamais
incidents-banc:
  - geste: 67 | attente: 0 | vu: faute de méthode du testeur : gestes #67 et #68 envoyés dans un même message, le second sans avoir lu l'écran 68 ; les deux notes ont bien été comptées (écran 69)
  - geste: 1 | attente: 0 | vu: faute de méthode du testeur : le premier `regarde` a été groupé avec la lecture de rapport.md
  - geste: 88 | attente: 0 | vu: outils hors human-act.py : lecture du brief, des consignes et de rapport.md, liste du dossier du siège, lecture des 2 images, notes et rapport écrits au shell, journal.txt et mesures.json lus après `fin` pour les numéros de gestes
defauts:
  - geste: 77 | ecran.vu: 78 | cible: texte « Plan : Intro → Groove → Montée → Drop → Break → Montée → Drop → Intro → Fin » | geste.type: glisse
    attendu: le plan du résumé (60) : « … Montée → Drop → Fin » | obtenu: une « Intro » de plus avant la fin
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 76 | ecran.vu: 77 | cible: bouton « Doublure Changer le son » › | geste.type: glisse
    attendu: les pistes que j'ai choisies | obtenu: en plus « Sub » et « Doublure », jamais annoncées par l'assistant ni par le résumé, sans explication
    symptome: incompris
    gravite: finition | revu: oui: ecran 88 | banc?: non | promesse: -
  - geste: 86 | ecran.vu: 87 | cible: icône ✕ @ 546,54 | geste.type: touche
    attendu: la même question qu'à l'étape 10 (« Quitter sans créer le morceau ? ») | obtenu: retour direct à Mes projets, style choisi abandonné sans un mot
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 60 | ecran.vu: 61 | cible: texte « Basse ronde » | geste.type: glisse
    attendu: le motif de basse choisi (3-2-2-3) rappelé au résumé | obtenu: seulement le nom du son
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 62 | vu: Lead | attendu: Mélodie (le mot de l'assistant et du résumé)
