code testé : 18777196419e37cf09d6ead906f340878c7a661c
joué par : sous-agent neuf

siege: e | profil: t183-Ie | lang: en | device: tablet8 | font: 100 | mode: simple
mission: simple | buts: son oui, partie oui, jamais-pro oui (mesures.json : reussie)
promesse: id=P102 | texte: « Raise the slider… Under “Output”, a word judges the final volume: “Good” or “Loud and clean” means ready to share » | ecran: 26 | tenue: non | pourquoi: chaque réglage a un nom, mais les volumes s'affichent « +3 », « −5 » sans unité et Output n'a qu'un mot, pas de chiffre ; aucun effet vu en Mode simple, donc cette moitié n'est pas jugée
perdu:
  - geste: 12 | ecran: 12 Mix | je voulais: entendre la mélodie seule | j'ai touché: bouton ▶ sous « Lead » | attendu: la mélodie seule | obtenu: la partie « Build-up » tourne en boucle, l'aiguille du Lead reste vide, rien ne dit qu'il ne joue pas ici | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: 4 | ecran: 4 styles « Other » | je voulais: du disco | j'ai touché: « Other » | attendu: le disco | obtenu: pas de disco ; il est tout en bas de « House » | gestes pour m'en sortir: 2 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Simple or Pro? : 2
  - Make me a song (styles) : 3
  - My song : 8
  - Mix : 9
  - Play from… : 13
  - Mix, sons de la batterie : 19
  - Aide « ? » du Mix : 26
  - Aide « ? » de Loop the part : 41
  - Réglages de la piste Lead : 50
  - Étiquettes du « ? » du haut : 53
maladresses:
  - geste: 38 | touché le nom « Lead » dans le Mix en croyant l'ouvrir, comme dans My song | pas aidé : rien ne se passe
  - geste: 55 | baissé la mélodie tout en bas (−50) au lieu de la monter, puis Undo | aidé : un seul Undo remet +3 et dit « Undone: the mix »
  - geste: 28 | touché le chiffre « −5 » pour le remettre à zéro | pas aidé : rien ne se passe
fonctions:
  - fonction: MOR-088 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #10 | pourquoi: grand curseur sous le nom, Lead à +3 et Stabs à −5 du premier coup ; le chiffre n'a pas d'unité
  - fonction: MOR-089 | trouvee: seul | gestes: 2 | marche: en partie | facile: 3 | faite: 2 | preuve: #34 | pourquoi: le double-appui remet « Normal » mais n'est écrit nulle part ; « Put all back to normal » remet les pistes et laisse Output à +5 (parti de −1), refait écran 46
  - fonction: MOR-091 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #17 | pourquoi: couper (16) et écouter seul en boucle marchent ; si la piste ne joue pas dans la partie, rien ne le dit (12, 58)
  - fonction: MOR-093 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #20 | pourquoi: « Show its sounds » ouvre les sons de la batterie, Open hi-hat baissé à −7 puis écouté seul (21)
  - fonction: MOR-094 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #25 | pourquoi: Output est caché derrière la flèche › ; il se règle, mais aucun chiffre ne s'affiche, « Good » ne change pas de −1 à +5
  - fonction: MOR-095 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #33 | pourquoi: basse trop forte, conseil « The bass and the kick clash. », un bouton la ramène de +4 à +2 et le conseil part ; aucun message ne dit ce qui a changé
creation: finie | ce que j'ai fait: morceau « Disco / funk », mélodie (Lead) montée à +3, Stabs baissés à −4, le reste à Normal ; équilibre vu à l'écran, son non jugé
note-navigation: 4 | meilleur ecran: Mix | pire ecran: choix des styles | phrase: « Je monte ma mélodie d'un pouce, mais "tout remettre" ne remet pas tout. »
abandon: jamais
incidents-banc:
  - geste: 15 | attente: 0 | vu: aucun gel ni écran manquant ; entorses de ma part : geste 15 envoyé avec la lecture d'une image, gestes 16 et 17 envoyés ensemble, geste 58 envoyé avec « regarde image », sans lire entre les deux
  - geste: 58 | attente: 0 | vu: outils hors human-act.py : lecture de la fiche, des consignes et de rapport.md, lecture des images écran 9, 12, 14, 22, 25, 58, écriture de rapport.md
defauts:
  - geste: 34 | ecran.vu: 34 | cible: bouton « ↺ Put all back to normal »
    geste.type: touche
    attendu: tous les volumes reviennent au départ, Output compris (l'aide dit « brings back the starting volumes ») | obtenu: les pistes reviennent, Output reste à +5 alors qu'il partait de −1, sous le message « Volumes back to the start. »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 46 | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 12 | cible: bouton ▶ @ 457,759 (Lead)
    geste.type: touche
    attendu: entendre la piste seule, ou lire qu'elle ne joue pas dans cette partie | obtenu: la partie tourne, aiguille de la piste vide, aucun mot ; pareil avec Acid 303 dans le Drop
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 58 | banc?: son | promesse: -
  - geste: 25 | ecran.vu: 25 | cible: curseur Output [état « +5 »]
    geste.type: glisse
    attendu: un chiffre sous Output comme sous les autres pistes | obtenu: seulement « Good », le même mot à −1 et à +5
    symptome: sans-nom | gravite: finition | revu: oui: ecran 48 | banc?: non | promesse: P102
  - geste: 10 | ecran.vu: 10 | cible: texte « +3 »
    geste.type: glisse
    attendu: une unité à côté du chiffre | obtenu: « +3 » tout court, aussi dans les réglages de la piste (50)
    symptome: sans-nom | gravite: finition | revu: oui: ecran 50 | banc?: non | promesse: P102
  - geste: 29 | ecran.vu: 29 | cible: curseur « Stabs »
    geste.type: touche
    attendu: que l'écran ou l'aide dise comment remettre une seule piste à Normal | obtenu: le double-appui marche, mais ni le « ? » du Mix (26) ni les étiquettes (53) n'en parlent
    symptome: sans-aide | gravite: finition | revu: oui: ecran 53 | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: texte « No tip for now: trust your ears. »
    geste.type: glisse
    attendu: un conseil quand la mélodie est presque muette | obtenu: « No tip for now » à −18, puis à −50 après 8 s
    symptome: incompris | gravite: finition | revu: oui: ecran 56 | banc?: son | promesse: -
mots-faux:
  - ecran: 9 | vu: Acid 303 | attendu: un nom de piste présent dans « My song » (la piste n'y est pas dans la liste)
