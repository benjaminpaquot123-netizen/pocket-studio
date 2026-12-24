code testé : b2c20444794373f77fa829801bfc34ccf0d971f5
joué par : sous-agent neuf
siege: c | profil: t183-Ec | lang: fr | device: phone360 | font: 100 | mode: simple
mission: voix | buts: prise, ecoute, garde
promesse: id=P035 | texte: « Enregistre une mélodie : touche « ● Enregistrer ma mélodie » et joue quelques notes : le clavier reste dans la gamme, aucune fausse note. » (texte du brief, jamais lu à l'écran) | ecran: - | tenue: pas vue | pourquoi: phrase exacte pas rencontrée (Clavier et ses deux « ? », Guide, visite rapide, haut de l'Aide) ; une phrase voisine, lue au n° 81, n'est pas tenue : voir le premier défaut
promesse: id=P021 | texte: « ● Enregistrer : ce que tu joues (clavier, pads, clavier MIDI) s'écrit en rythme. » | ecran: 80 | tenue: oui | pourquoi: les coups de pads sont écrits sur les cases (#15 à #24) et les notes du clavier dans la grille (#44) ; clavier MIDI pas essayé
promesse: id=P111 | texte: « Prêt ? » | ecran: 9 | tenue: oui | pourquoi: décompte chiffré et « La prise commence après le décompte. » avant les pads (#9, #14) et la mélodie (#29, #94)
perdu:
  - geste: 51 | ecran: 51, panneau Guide « Ajoute une basse » | je voulais: lire la suite de la carte du Guide | j'ai touché: « ↓ La suite » / « ↓ La carte » | attendu: la suite de la carte | obtenu: « La carte » fait défiler la carte, « La suite » fait défiler la page derrière ; les deux noms ne le disent pas | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: 67 | ecran: 67, Clavier › Notes | je voulais: retrouver ma mélodie après la page Ma voix | j'ai touché: « ← Retour au morceau » | attendu: mes notes sous les yeux | obtenu: une grille vide, ouverte autour de Do4, alors que mes 6 notes sont autour de Do3 | gestes pour m'en sortir: 2 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - « Simple ou Pro ? » : 3
  - Rythme : 4
  - « Que veux-tu enregistrer ? » : 5
  - Prise aux pads : 9
  - Carte « Ta prise » : 13
  - Clavier : 25
  - Aide « Enregistrer au clavier » : 26
  - Notes : 44
  - Guide : 50
  - Étiquettes du « ? » du haut : 56
  - Ma voix : 59
  - Mon morceau : 68
  - Plus : 77
  - Aide : 78
  - Visite rapide : 79
  - Aide « Clavier » : 92
maladresses:
  - geste: 36 | en pleine prise de mélodie, je pars sur l'onglet Rythme | bien aidé : la prise continue, « Arrêter » est là aussi, et la même carte « Ta prise » s'affiche sur les deux onglets
  - geste: 74 | je relance « Nouvelle prise » par erreur sur Ma voix, puis « Annuler » (#75) | bien aidé : rien d'enregistré et « Prise 1 · 10,2 s » toujours là (#76)
fonctions:
  - fonction: SYN-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #5 | pourquoi: le ● du haut demande tout de suite micro, mélodie ou pads ; les trois choix ont été essayés
  - fonction: SYN-093 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #29 | pourquoi: gros bouton clair, puis « Arrêter » (#37) ; un bandeau couvre les pistes pendant toute la prise
  - fonction: SYN-097 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: Refaire repart proprement après le décompte (#14), Garder garde (#24, #43)
  - fonction: SYN-098 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #39 | pourquoi: 50, 75, 100 % et Comme joué répondent (#39 à #42), mais les pourcentages ne sont pas expliqués et la carte pousse le piano presque hors de l'écran
  - fonction: ACC-103 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: un bouton fait tourner 1 mesure, 2 mesures, aucun (#6 à #8), et le choix est retenu (#58)
  - fonction: ACC-007 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #59 | pourquoi: ● puis micro, et aussi depuis l'accueil et Plus ; mais ça enregistre aussitôt et le conseil des écouteurs arrive trop tard
creation: finie | ce que j'ai fait: un rythme aux pads en 2 prises (21 coups, caisse claire recalée à la main sur les temps 1 et 3), une mélodie en 1 prise (do do do ré mi ré do, remise en rythme à 100 %), puis une prise de voix de 10,2 s ; calage jugé sur les cases, pas à l'oreille
note-navigation: 4 | meilleur ecran: « Que veux-tu enregistrer ? » | pire ecran: Notes au retour d'une autre page | phrase: On enregistre sans chercher, mais on ne retrouve pas toujours tout de suite ce qu'on vient d'enregistrer.
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucun écran manquant ni gel ; mission voix « reussie (1 prise(s) sur une piste audio) » selon mesures.json, annoncé par « fin »
  - geste: 73 | attente: 0 | vu: « Fichier son » ouvre le sélecteur, le banc n'y propose aucun fichier : import pas jugé
  - geste: - | attente: 0 | vu: écart de ma part : plusieurs fois, dont #61 à #72, j'ai envoyé d'un coup plusieurs appels d'un seul geste, donc sans lire chaque écran avant le geste suivant
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read (images du siège et rapport.md), Bash pour lire le brief et les consignes et pour écrire rapport.md ; avant le premier geste et avant d'avoir lu l'interdit, un « ls » du dossier d3 et un « git status »
defauts:
  - geste: 96 | ecran.vu: 81 | cible: « Clavier : joue et enregistre ta mélodie, toujours dans la gamme. » | geste.type: touche
    attendu: impossible de jouer une note hors de la gamme | obtenu: le piano a toutes ses touches noires ; un ré# joué en prise est gardé et écrit entre mes ré et mes mi (#99)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 99 | banc?: non | promesse: -
  - geste: 67 | ecran.vu: 67 | cible: « Grille des notes : 6 notes » | geste.type: touche
    attendu: la grille s'ouvre sur mes notes | obtenu: en revenant d'une autre page elle s'ouvre autour de Do4, vide à l'image, mes notes sont une octave plus bas ; on croit la mélodie perdue (juste après une prise, elle s'ouvre bien : #99)
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 86 | banc?: non | promesse: -
  - geste: 80 | ecran.vu: 80 | cible: « ▶ joue tout le morceau ; « ⟳ Boucler », juste dessous, boucle la partie affichée. » | geste.type: touche
    attendu: la visite « La barre du haut » décrit la barre que j'ai | obtenu: en haut, ▶ s'appelle « cette partie » ; pas de bouton « Boucler » dessous ; Annuler, « le morceau » et Rétablir sont en bas de l'écran
    symptome: texte-faux | gravite: finition | revu: oui: ecran 84 | banc?: non | promesse: -
  - geste: 44 | ecran.vu: 44 | cible: « Grille des notes : 6 notes » | geste.type: touche
    attendu: 7 notes, comme « Ta prise : 7 notes » (#37) | obtenu: 6 notes ; le dernier do, joué quand la boucle avait recommencé, manque ; sans doute confondu avec le premier do, et l'appli n'en dit rien
    symptome: incompris | gravite: finition | revu: oui: ecran 67 (même prise, pas rejouée) | banc?: rythme | promesse: -
  - geste: 59 | ecran.vu: 59 | cible: « Mets des écouteurs (filaires de préférence) : sinon la musique s'enregistre avec ta voix. » | geste.type: touche
    attendu: le conseil avant de lancer la prise | obtenu: par ● puis micro, le décompte part tout de suite et le conseil ne s'affiche qu'à ce moment-là
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 62 | cible: « Arrêter et garder » | geste.type: touche
    attendu: voir tout de suite la prise gardée | obtenu: l'écran revient sur les réglages, « Prise 1 · 10,2 s » est plus bas, sous le bord ; il faut faire défiler pour savoir qu'elle existe
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 29 | ecran.vu: 30 | cible: « Tu as 4 mesures pour jouer ta mélodie, puis elle recommence. » | geste.type: touche
    attendu: un message qui ne cache rien ou s'en va seul | obtenu: le bandeau couvre les boutons des pistes et reste toute la prise tant qu'on ne touche pas « Compris »
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 51 | ecran.vu: 51 | cible: « ↓ La carte » / « ↓ La suite » | geste.type: touche
    attendu: « La suite » montre la suite de la carte | obtenu: elle fait défiler la page derrière ; c'est « La carte » qui fait défiler la carte
    symptome: incompris | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 20 | cible: icône ↶ (à côté de « Arrêter ») | geste.type: touche
    attendu: savoir ce qu'elle annule | obtenu: aucun nom dessous ; elle enlève un seul coup à la fois (21 puis 20 puis 19), pas la prise
    symptome: sans-nom | gravite: finition | revu: oui: ecran 95 | banc?: non | promesse: -
mots-faux:
  - ecran: 51 | vu: « La suite » | attendu: « La page » (c'est elle qui défile)
