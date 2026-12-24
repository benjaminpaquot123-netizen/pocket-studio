code testé : c248f3c9c5b2f0c55421f6dfefec0c42943e2c3f
joué par : sous-agent neuf

siege: e | profil: t183-Fe | lang: hi | device: phone360 | font: 130 | mode: pro
mission: premier-morceau | buts: son, partie, partage
promesse: id=P019 | texte: हर कदम पर सब अपने आप सेव होता है। | ecran: 14 | tenue: oui | pourquoi: fill ajouté sur H (63), autre morceau ouvert (65), retour sur Techno (67) : le changement est là (« टुकड़े दिखाएँ (3) » au lieu de 2), sans jamais sauvegarder ; phrase lue dans la visite rapide, pas mot pour mot celle du brief ; appli quittée ou tuée : non testable ici
perdu:
  - geste: 9 | ecran: 9 panneau d'une partie | je voulais: agir sur le groove de 24 mesures | j'ai touché: icône ⋮ [coupé] @ 462,834 (ligne « B · ग्रूव 24 बार ») | attendu: un panneau « B · ग्रूव » | obtenu: « पार्ट 5 · G · ग्रूव 2 », 7 बार | gestes pour m'en sortir: 0 (j'ai continué sans être sûr de la partie touchée) | genre: bouton ambigu
  - geste: 22 | ecran: 22 envoi des retours | je voulais: raconter un bug | j'ai touché: bouton « मेरी प्रतिक्रिया भेजो » | attendu: un formulaire pour écrire | obtenu: une liste « नोट्स और स्क्रीनशॉट · 0.0 MB · notes.zip » à envoyer, rien pour écrire | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 26 | ecran: 26 bas de « और » | je voulais: trouver « signaler un bug » | j'ai touché: rien, j'ai fait défiler deux fois | attendu: le trouver dans मदद | obtenu: il est tout en bas de la longue liste « और », hors de मदद | gestes pour m'en sortir: 5 | genre: trop de pas
  - geste: 33 | ecran: 34 feuille du bug | je voulais: montrer le panneau ouvert | j'ai touché: bouton « 📸 कैप्चर » | attendu: l'image de ce que je voyais | obtenu: la vignette montre la liste des parties, sans le panneau | gestes pour m'en sortir: 3 (refait, même résultat, doublon enlevé) | genre: retour surprenant
  - geste: 35 | ecran: 35 feuille du bug | je voulais: agrandir la vignette pour vérifier | j'ai touché: image (image) @ 78,697 | attendu: l'image en grand | obtenu: rien | gestes pour m'en sortir: 0 | genre: cul-de-sac
  - geste: 49 | ecran: 49 panneau d'une partie | je voulais: enlever la partie | j'ai touché: rien, j'ai fait défiler | attendu: « हटाओ » visible tout de suite | obtenu: il est tout en bas, sous le premier écran, et rien n'annonce la suite | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 55 | ecran: 55 liste des parties | je voulais: savoir si la partie est bien partie | j'ai touché: bouton (poubelle) « पार्ट को गाने से हटाओ » | attendu: un « हो गया … पूर्ववत करो » comme à l'ajout | obtenu: aucun message, et l'en-tête affiche un instant « ब्रेक लूप में बार 8/8 » alors que la boucle est sur « ऑफ़ » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 61 | ecran: 61 liste des parties | je voulais: pouvoir revenir en arrière après avoir rouvert le morceau | j'ai touché: bouton « Techno अभी-अभी · 132 BPM · 176 बार · 5:20 » | attendu: ↶ encore actif (la visite dit « तुम हमेशा पीछे जा सकते हो ») | obtenu: ↶ [désactivé] après un passage par un autre morceau (revu écran 67) | gestes pour m'en sortir: 0 | genre: retour surprenant
ecrans-vus:
  - accueil : 1
  - nouveau morceau (styles) : 2
  - choix simple ou pro : 3
  - structure, ligne du temps avec guide : 4
  - structure, parties : 7
  - panneau d'une partie : 9
  - और : 12
  - मदद : 13
  - visite rapide (5 pages) : 14
  - envoi des retours : 22
  - feuille « बग रिपोर्ट करो » : 27
  - pastille de capture : 30
  - rapport déplié : 41
  - menu de partage du rapport : 44
  - mes projets : 58
  - sons, batterie (autre morceau) : 59
  - partage du morceau : 68
  - export en cours : 69
  - export prêt : 74
maladresses:
  - geste: 22 | mauvais bouton : « मेरी प्रतिक्रिया भेजो » pris pour le signalement de bug, puis fermé | aidé à moitié : « बंद करो » ramène au même endroit, mais rien ne dirige vers le signalement de bug
  - geste: 51 | retour au milieu de la suppression | aidé : la partie est toujours là, rien d'enlevé
  - geste: 79 | feuille du bug fermée par ✕ avec un texte non envoyé, puis rouverte (80) | aidé : le texte est gardé
fonctions:
  - fonction: ACC-111 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: और › मदद › « त्वरित टूर फिर से देखें » ; 5 pages, « स्किप » présent, retour au même endroit
  - fonction: ACC-115 | trouvee: seul | gestes: 8 | marche: oui | facile: 3 | faite: 5 | preuve: #27 | pourquoi: un mauvais écran avant (मदद) ; ensuite champ simple avec un exemple, texte gardé même après ✕ ; le raccourci « ? » appui long marche (76)
  - fonction: ACC-117 | trouvee: seul | gestes: 4 | marche: en partie | facile: 5 | faite: 1 | preuve: #33 | pourquoi: aller à un autre écran, joindre le morceau, retirer une image : bien ; mais un panneau ouvert n'est pas sur l'image, 2 fois sur 2
  - fonction: ACC-120 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 3 | preuve: #45 | pourquoi: résumé en hindi clair, copie confirmée, partage fait ; mais le rapport à relire est en français, et aucun mot de l'appli après l'envoi
  - fonction: ACC-048 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #11 | pourquoi: « गाना » en bas joue depuis la mesure 1 (11) et arrête (5, 57) ; je n'ai pas écouté le morceau jusqu'au bout
  - fonction: MOR-043 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #55 | pourquoi: ⋮ de la partie, défiler, « हटाओ » puis confirmation ; partie enlevée (180 → 176 mesures), mais sans message
creation: finie | ce que j'ai fait: morceau techno, break de 4 mesures ajouté, nom bizarre raconté aux créateurs avec une image et le morceau, rapport relu, copié et envoyé, break en trop enlevé, un fill ajouté, morceau partagé
note-navigation: 4 | meilleur ecran: feuille « बग रिपोर्ट करो » (elle dit tout ce qui part) | pire ecran: panneau ⋮ d'une partie (long, et pas toujours la partie touchée) | phrase: J'ai tout fait seul, mais je ne savais pas toujours sur quelle partie j'agissais.
abandon: jamais
incidents-banc:
  - geste: 72 | attente: 80 | vu: export du morceau lent, de 94 à 97 %, puis menu de partage normal (durée du banc)
  - geste: 1 | attente: 0 | vu: outils hors human-act.py : avant de jouer, cat du brief, des consignes et de ce rapport, ls des dossiers d3, briefs et du siège, git status et git log ; pendant le jeu, Read sur les images données par « regarde image », et l'écriture de ce rapport
  - geste: 4 | attente: 0 | vu: deux fois (écrans 1 et 4), la lecture de l'image est partie dans le même message qu'un « regarde » ; jamais deux gestes ensemble
  - geste: 1 | attente: 0 | vu: les n° de geste de ce rapport sont ceux de l'écran obtenu (« écran N ») : le banc n'a pas affiché d'autre numéro
defauts:
  - geste: 33 | ecran.vu: 34 | cible: bouton « 📸 कैप्चर » @ 130,924 | geste.type: touche
    attendu: l'image jointe montre l'écran que je vois, panneau « पार्ट 1 · E · इंट्रो 2 » ouvert | obtenu: la vignette montre la liste des parties sans le panneau ; vu sur la petite vignette seulement ; je ne peux pas exclure que ce soit le banc qui dessine mal un panneau
    symptome: incompris
    gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: texte « B · ग्रूव 24 बार  ·  टुकड़े दिखाएँ (5) » [coupé] @ 234,819 | geste.type: touche
    attendu: le ⋮ d'une ligne ouvre la partie écrite sur la ligne, ou dit qu'il n'agit que sur son premier morceau | obtenu: B 24 mesures ouvre « G · ग्रूव 2 », 7 mesures ; A 32 mesures ouvre « E · इंट्रो 2 », 8 mesures (32) ; H 8 mesures ouvre 4 mesures (62) ; mon break est tombé après 7 mesures, pas après le groove
    symptome: incompris
    gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 41 | cible: icône ⌄ «   रिपोर्ट वैसे देखो जैसे भेजी जाएगी » @ 264,1117 | geste.type: touche
    attendu: pouvoir relire ce qui part dans ma langue, ou être prévenu qu'il est en français | obtenu: tout le rapport est en français (« Ce qui s'est passé », « Erreurs », « Pièces jointes »), sans un mot d'explication
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 42 | banc?: non | promesse: -
  - geste: 55 | ecran.vu: 55 | cible: bouton (poubelle) « पार्ट को गाने से हटाओ » @ 270,1065 | geste.type: touche
    attendu: un message « enlevé », avec « पूर्ववत करो », comme pour l'ajout (10) et le fill (63) | obtenu: aucun message ; l'en-tête dit un instant « ब्रेक लूप में बार 8/8 », boucle sur « ऑफ़ » (redevenu juste à l'écran 56)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 30 | cible: texte « जो स्क्रीन दिखानी है वहाँ जाओ » @ 325,924 | geste.type: touche
    attendu: la pastille de capture laisse voir les boutons du bas | obtenu: elle recouvre annuler, refaire, lecture, tempo et partage (vu sur l'image)
    symptome: cache
    gravite: finition | revu: oui: ecran 31 | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 4 | cible: bouton « 132 BPM » @ 46,126 | geste.type: touche
    attendu: le tempo se lit en entier | obtenu: le haut de « 132 » est rogné dans son bouton, en grande police (vu sur l'image) ; le rond ▶ « यह पार्ट » touche aussi le bord haut de l'écran
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 30 | banc?: non | promesse: -
mots-faux:
  - ecran: 9 | vu: एक अंतरा जोड़ें | attendu: एक अंतरा जोड़ो (à côté de « अंत जोड़ो » : l'appli tutoie partout ailleurs)
  - ecran: 9 | vu: गीत में कई जगह फिर आता है (2)। बदलें: | attendu: गाने में कई जगह फिर आता है (2)। बदलो:
  - ecran: 44 | vu: rapport-pocket-studio-20261224-062059.zip | attendu: un nom de fichier avec BenStudio, pas en français
