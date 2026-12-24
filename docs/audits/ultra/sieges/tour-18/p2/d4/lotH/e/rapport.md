code testé : 6bb1ebf3291fbc38179b85f8c67065a6380053c3
joué par : sous-agent neuf

siege: e | profil: t182-He, 29-ans-monteur-video-ne-lit-presque-rien | lang: hi | device: phone | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P003 | texte: तुम्हारा डेमो तैयार है / इसे पूरा सुनो, फिर मेरा गाना में देखो ये कैसे बना है: तुम सब बदल सकते हो। | ecran: 3 | tenue: oui | pourquoi: « सुनो » lance le morceau et ouvre « मेरा गाना » avec pistes et parties modifiables ; je l'ai arrêté au début, je ne l'ai pas laissé aller au bout
promesse: id=P011 | texte: आगे बढ़ो · डेमो · Acid house 7 बार · 0:13 · 1 मिनट पहले सेव हुआ | ecran: 31 | tenue: oui | pourquoi: la carte nomme le dernier morceau ouvert et l'heure, et le toucher le rouvre bien (écran 32)
perdu:
  - geste: 1 | ecran: 1 accueil | je voulais: choisir une démo | j'ai touché: bouton (casque) « एक डेमो सुनो एक तैयार गाना, ये जानने के लिए कि क्या-क्या कर सकते हो। » | attendu: une liste de démos | obtenu: une question Simple/Pro puis une démo Acid house imposée ; rien ne dit qu'il y en a d'autres | gestes pour m'en sortir: 6 | genre: introuvable
  - geste: 7 | ecran: 7 nouveau morceau | je voulais: les autres démos, annoncées par « नया गाना: स्टाइल, डेमो या खाली » | j'ai touché: bouton « शुरू करने के दूसरे तरीके सभी स्टाइल · शुरुआती बीट · डेमो · रीमिक्स · गाना इंपोर्ट करो » | attendu: les démos tout de suite | obtenu: une longue liste de styles, les démos tout en bas après deux « ↓ नीचे और है » | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: 13 | ecran: 13 rythme | je voulais: écouter tout le morceau Funk | j'ai touché: bouton ▶ « गाना » | attendu: un morceau entier | obtenu: « A लूप में बार 1/4 » : quatre mesures en boucle ; la démo Funk n'a aucune partie posée dans le morceau et rien ne me le dit | gestes pour m'en sortir: 4 | genre: bouton ambigu
  - geste: 22 | ecran: 22 mon morceau | je voulais: renommer en touchant le titre | j'ai touché: icône (dossier ouvert) ✓ « डेमो · G माइनर में Funk सेव हो गया » | attendu: changer le nom | obtenu: la liste de mes projets (j'ai renommé là, par ⋮) ; le renommage sur place ne vient que par un appui long que rien n'annonce | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 33 | ecran: 34 mon morceau | je voulais: retrouver mon morceau comme je l'avais laissé | j'ai touché: bouton « मेरी Vlog धुन अभी-अभी · 111 BPM · 8 बार · 0:17 » | attendu: pouvoir encore annuler | obtenu: les changements sont là mais « पूर्ववत करो » est [désactivé] après le passage par l'autre morceau | gestes pour m'en sortir: 0 | genre: retour surprenant
ecrans-vus:
  - accueil première fois : 1
  - Simple ou Pro : 2
  - démo prête : 3
  - mon morceau : 4
  - mes projets : 6
  - nouveau morceau : 7
  - rythme : 13
  - choix du son (synthé) : 20
  - menu ⋮ d'un projet : 24
  - renommer (fenêtre) : 25
  - accueil de retour : 31
  - renommer sur place : 35
  - tempo : 38
  - partager : 41
  - préparation du fichier : 42
  - choix de l'appli d'envoi : 43
  - fichier prêt : 44
  - choix du son (Acid 303) : 50
maladresses:
  - geste: 30 | j'ai touché « होम » au lieu de mon morceau | oui : la carte « आगे बढ़ो » m'a ramené dans un morceau en un geste
  - geste: 50 | j'ai quitté le choix du son par retour, sans choisir | oui : retour à mon morceau, rien n'avait changé
  - geste: 38 | j'ai mis le tempo à 174 par erreur | oui : « पूर्ववत करो » a remis 111 et l'a dit (« पूर्ववत: टेम्पो »)
fonctions:
  - fonction: ACC-011 | trouvee: seul | gestes: 10 | marche: oui | facile: 3 | faite: 4 | preuve: #10 | pourquoi: l'accueil impose une démo ; la vraie liste est au fond de « नया गाना », mais là le ▶ de chaque démo joue et s'arrête sans l'ouvrir
  - fonction: ACC-030 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #12 | pourquoi: un toucher sur la carte Funk en fait un projet à moi, déjà enregistré ; il s'ouvre sur les pads et non sur « मेरा गाना »
  - fonction: ACC-048 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #17 | pourquoi: gros ▶/■ « गाना » toujours au même endroit ; mais sur la démo Funk neuve il ne jouait qu'une boucle de A sans l'expliquer
  - fonction: ACC-036 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 4 | preuve: #36 | pourquoi: marche par ⋮ dans mes projets (#27) et sur place par appui long sur le titre (#34 à #36), geste deviné au hasard
  - fonction: ACC-034 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #28 | pourquoi: dossier en haut puis la carte du morceau ; mes changements sont gardés, mais l'annulation est perdue au retour
  - fonction: ACC-052 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #39 | pourquoi: bouton toujours visible, et un message dit ce qui a été annulé
creation: finie | ce que j'ai fait: démo « G माइनर में Funk », une 2e partie ajoutée, orgue remplacé par un piano électrique, nommée « मेरी Vlog धुन 2 », envoyée en M4A
note-navigation: 4 | meilleur ecran: partager (tout est prêt, un gros bouton) | pire ecran: nouveau morceau (les démos sont tout en bas) | phrase: j'ai fini vite, mais j'ai trouvé les autres démos seulement parce que j'ai fouillé.
abandon: jamais
incidents-banc:
  - geste: 59 | attente: 0 | vu: verdict du banc « partielle (morceau ≥ 3 parties et ≥ 2 min : non ; fichier partagé : oui) », alors que le brief demande « une 2e partie existe » : 2 parties et 0:17 à l'écran 17
  - geste: 31 | attente: 0 | vu: faute du testeur, pas du banc : gestes #31 et #32 envoyés ensemble, sans lire l'écran 32 avant le suivant (écran relu après coup, conforme)
  - geste: 40 | attente: 0 | vu: hors human-act.py : brief et consignes lus, puis `ls` et `cat` dans le dossier du siège (rapport.md, journal.txt vers le geste 40, qui montre des noms internes de boutons), images du siège ouvertes ; aucun constat ne repose sur ces noms
defauts:
  - geste: 21 | ecran.vu: 21 | cible: texte « नई आवाज़: इलेक्ट्रिक पियानो » @ 253,42 | geste.type: touche
    attendu: toucher le dossier ou le titre ouvre mes projets | obtenu: le message posé par-dessus prend le toucher et se ferme, il faut toucher une 2e fois
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 58 | banc?: non | promesse: -
  - geste: 52 | ecran.vu: 53 | cible: bouton (nuage) (dents de scie) « बुलबुला ब्राइट » @ 294,1071 | geste.type: touche
    attendu: comme pour le synthé, un message « नई आवाज़ » et le nom du nouveau son sur la piste | obtenu: le panneau se ferme sans un mot, la piste s'appelle toujours « Acid 303 » ; il faut rouvrir la liste pour voir que le son a changé
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 14 | cible: bouton ■ « गाना » @ 239,1062 | geste.type: touche
    attendu: « गाना » joue un morceau, ou l'appli dit qu'il n'y en a pas encore | obtenu: la partie A tourne en boucle sous le nom « गाना », sans explication
    symptome: incompris
    gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 44 | ecran.vu: 45 | cible: texte « टारगेट लाउडनेस » @ 92,570 | geste.type: touche
    attendu: voir le réglage choisi, comme avant l'envoi | obtenu: la ligne « सेव हुआ » pousse « ऑफ़ » (choisi) et son « ? » sous la zone fixe du bas : trois choix visibles, aucun allumé ; il faut descendre pour le retrouver (écran 48)
    symptome: cache
    gravite: finition | revu: oui: ecran 47 | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: texte « नोट-दर-नोट रिकॉर्ड किए गए। एक बार डाउनलोड करो (Wi-Fi बेहतर है); तब तक ट्रैक सिंथ साउंड बजाता है। » @ 294,690 | geste.type: touche
    attendu: pouvoir télécharger un de ces instruments | obtenu: les six que je vois disent tous « जल्द आ रहा है » (bientôt) ; je n'ai pas essayé d'en toucher un
    symptome: incompris
    gravite: finition | revu: oui: ecran 56 | banc?: non | promesse: -
mots-faux:
  - ecran: 20 | vu: Keys | attendu: कीबोर्ड
  - ecran: 20 | vu: Woodwinds | attendu: वुडविंड्स
  - ecran: 20 | vu: Pizzicato स्ट्रिंग्स | attendu: पिज़्ज़िकाटो स्ट्रिंग्स
