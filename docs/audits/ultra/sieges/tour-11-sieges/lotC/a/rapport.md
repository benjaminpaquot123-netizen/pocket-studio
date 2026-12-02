code testé : 20d57f7a1c48d3a2ac0525e27827d4172befd5f4
joué par : sous-agent neuf
siege: a | profil: t11-Ca-moyen-22-trap | lang: en | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Well done, you did it! | ecran: 13 | tenue: oui | pourquoi: après 140 BPM choisi, le tuto dit tout de suite que l'étape est bonne (aussi écran 29, et « Well done, chapter finished! » écrans 24, 31, 33)
promesse: id=P062 | texte: Show me | ecran: 16 | tenue: oui | pourquoi: la feuille « Song key » s'ouvre et l'appli choisit seule « Minor » et « F » (« Song key: F · Minor »), puis « Watch, I'll do it… »
promesse: id=P061 | texte: - | ecran: - | tenue: pas vue | pourquoi: siège arrêté au chapitre 4/16, le « Bravo » final n'est pas atteint
promesse: id=P058 | texte: - | ecran: - | tenue: pas vue | pourquoi: le chapitre des accords n'est pas atteint (arrêt au chapitre 4/16)
oeil-neuf: q1 | ecran: 57 | image: 57 | la feuille « Hit 13 » : tout ce qui a l'air touchable l'est (puces, curseur, ✕) ; « Whole beat at ×2 (1/32 burst) » en orange ressemble à un lien sans en être un
oeil-neuf: q6 | ecran: 57 | image: 57 | la preuve est la puce allumée (×2, ↗ Rising) ; pour la suite, seulement ✕, pas de « OK » ni rappel de la cellule suivante à faire
oeil-neuf: q9 | ecran: 57 | image: 57 | sous la feuille, la ligne du tuto « Read ^ » est à moitié recouverte par le bas de la feuille
hesitations:
  - ecran: 5 | cherchais: le style Trap | regarde: liste d'une quarantaine de styles sans groupe ni recherche, Trap n'apparaît qu'après 3 glissés (écran 8)
  - ecran: 35 | cherchais: « cell 13 », « cell 15 », « cell 10 » | regarde: la grille ne numérote que les temps 1 à 4, il faut compter les cases soi-même ; les cases pointillées m'ont sauvé
  - ecran: 19 | cherchais: la suite après « Show me » | regarde: le panneau du tuto s'est replié en une ligne, il faut toucher « Read ^ » pour retrouver « Take me there »
abandon: ecran 57 | parce que le banc a arrêté le siège (5 écrans identiques), à cause de ma propre suite de gestes répétés dans la feuille « Hit 13 » (chapitre 4, étape 1/3)
incidents-banc:
  - geste: 57 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » ; cause : mes gestes répétés en série dans la feuille « Hit 13 » restée ouverte (erreur du testeur, pas de l'appli)
  - geste: 0 | attente: 0 | vu: outils hors human-act : cat du brief et des consignes au départ ; ls/cat/tail dans mon seul dossier de siège (journal.txt, fin.txt) pour comprendre l'arrêt
defauts:
  - geste: 14 | ecran.vu: 18 | cible: bouton (œil) «  Show me » | geste.type: touche
    attendu: la démonstration dit clairement que c'est à moi de refaire le geste | obtenu: la feuille affiche « Done! The song's colour is chosen. » + « Back to the tutorial », puis le tuto dit « There. Putting it back as it was… » et remet la tonalité à zéro (message qui contredit le précédent)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 28 | ecran.vu: 29 | cible: texte « Example skipped without listening. » | geste.type: touche
    attendu: après « Well done, you did it! », une ligne qui dit quoi faire ensuite | obtenu: « Example skipped without listening. » sonne comme un reproche juste sous le bravo, à la place de « Tap “Next step” whenever you like. »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 8 | ecran.vu: 9 | cible: bouton « Download the Trap kit (5 MB) » | geste.type: touche
    attendu: le bouton de téléchargement du kit Trap visible dans le panneau du tuto | obtenu: listé à l'écran (y 708) mais invisible sur l'image : le paragraphe occupe cette place, je ne l'ai jamais vu
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: texte « Your turn: “Switch to 2 bars”, then on “Hi-hat”, the dotted cells (“Fill 1/2” places the eighths). Bar 1: hold cell 13, “Triplet” › “3 over 2 cells”, same on cell 15. Bar 2: cell 10, “Roll” ×3; cells 13 to 16, ×2 each, “↗ Rising” (the burst climbs). » | geste.type: touche
    attendu: une étape = une consigne courte, ou des sous-étapes cochées | obtenu: 6 actions dans un seul pavé coupé (« Read on »), qui parle de numéros de cases que la grille n'affiche pas ; on perd le fil après chaque feuille ouverte
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
