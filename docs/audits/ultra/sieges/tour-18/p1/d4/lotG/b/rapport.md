code testé : 523b407e25d3c63f1c064346588b7c3432a684e1
joué par : sous-agent neuf
siege: b | profil: t181-Gb | lang: de | device: phone | font: 100 | mode: pro
mission: voix | buts: prise, ecoute, garde
promesse: id=P110 | texte: In den Takt rücken | ecran: 65 | tenue: oui | pourquoi: proposé après une mélodie au clavier (Wie gespielt / 50 % / 75 % / 100 %), gardé et vu dans « Noten » ; ni une prise au micro (écrans 77-80) ni une prise aux pads (écran 57) n'ont ce choix
promesse: id=P111 | texte: Einzähler: 2 Takte | ecran: 4 | tenue: oui | pourquoi: le compte à rebours part avant la prise au micro (écran 5) et avant celle aux pads, avec « Bereit? » (écran 54)
perdu:
  - geste: #8 | ecran: 9 Stimmgerät | je voulais: m'accorder | j'ai touché: onglet « Stimmgerät » | attendu: la note que je joue | obtenu: « Das Mikro konnte nicht geöffnet werden (Berechtigung, oder ein Take läuft). » alors que je venais d'enregistrer et que rien ne tournait | gestes pour m'en sortir: 7, sans succès | genre: cul-de-sac
  - geste: #40 | ecran: 40 Audiospuren | je voulais: recaler la prise de voix sur le rythme | j'ai touché: icône ⋮ de « Audio 2 », puis « Effekte dieser Spur », puis le bout de la rangée d'outils | attendu: une remise en rythme | obtenu: rien de tel pour une prise au micro, seulement « Take verschieben » en ms | gestes pour m'en sortir: 9 | genre: introuvable
  - geste: #49 | ecran: 49 Audiospuren | je voulais: choisir quoi enregistrer | j'ai touché: icône ● | attendu: la question « Was möchtest du aufnehmen? », comme à l'écran 3 | obtenu: une prise au micro démarre tout de suite | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: #68 | ecran: 68 Synth, Noten | je voulais: revenir à l'accueil | j'ai touché: retour | attendu: un pas en arrière à chaque appui | obtenu: 2 appuis sur 4 ne changent rien à l'écran (#68, #70) | gestes pour m'en sortir: 4 | genre: trop de pas
ecrans-vus:
  - Accueil « Was willst du machen? » : 1
  - Sounds, Drums : 2
  - Choix « Was möchtest du aufnehmen? » : 3
  - Enregistrement au micro : 5
  - Audiospuren, piste Audio 1 : 8
  - Stimmgerät : 9
  - Aide du Stimmgerät : 14
  - Reprise de la mesure 3 : 23
  - Menu ⋮ d'une piste audio : 41
  - Effekte dieser Spur : 46
  - Enregistrement aux pads, « Bereit? » : 54
  - Dein Take (pads) : 57
  - Synth, Tastatur : 62
  - Dein Take (mélodie) : 65
  - Synth, Noten : 68
maladresses:
  - geste: #49 | ● touché sans regarder : une prise au micro que je ne voulais pas démarre | aidé : « Abbrechen » arrête tout pendant le décompte, mes 2 prises sont intactes
  - geste: #50 | touché entre deux boutons pendant le décompte | sans effet, rien de cassé
  - geste: #40 | ouvert le menu ⋮ de la mauvaise piste puis retour | aidé : retour ferme seulement le menu
fonctions:
  - fonction: SYN-005 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 4 | preuve: #39 | pourquoi: « + Audiospur » crée Audio 2 du premier coup, mais il est tout en bas, sous tous les réglages d'Audio 1
  - fonction: SYN-102 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #7 | pourquoi: décompte, niveau du micro, « Stoppen und behalten » : la prise de 14,0 s est là
  - fonction: SYN-120 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #38 | pourquoi: −5 deux fois donne −10 ms, le sens est expliqué ; il faut descendre tout en bas de la piste
  - fonction: SYN-121 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 4 | preuve: #22 | pourquoi: « Takt 3 neu » s'arrête seul et garde l'ancienne prise, mais « Take 2 » ne rappelle pas que seule la mesure 3 est neuve
  - fonction: SYN-122 | trouvee: seul | gestes: 1 | marche: pas jugé | facile: 5 | faite: - | preuve: #8 | pourquoi: onglet trouvé tout de suite, mais le micro ne s'ouvre pas aux 3 visites (écrans 9, 13, 81) ; c'est peut-être le micro du banc
  - fonction: SYN-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #2 | pourquoi: trois choix clairs et le décompte au même endroit ; depuis Vocals, ● ne pose pas la question
creation: en partie | ce que j'ai fait: solo enregistré, mesure 3 refaite, prise avancée de 10 ms, tout retrouvé après Retour ; pas pu m'accorder, et le recalage sur le rythme n'existe pas pour une prise au micro
note-navigation: 4 | meilleur ecran: Audio 1, « Eine Stelle neu aufnehmen » | pire ecran: Stimmgerät | phrase: J'enregistre et je refais une mesure sans rien demander à personne, mais l'accordeur me ferme la porte au nez.
abandon: jamais
incidents-banc:
  - geste: #11 | attente: 0 | vu: affichage coupé par mon propre « | head -20 » (BrokenPipeError) ; geste bien fait, pas une faute du banc
  - geste: #81 | attente: 0 | vu: aucun écran manquant. Outils hors human-act.py : Bash (cat et ls du brief, des consignes et du dossier du siège, sed/head/tail sur les réponses, grep du journal du siège après « fin », écriture de ce rapport via un brouillon dans le dossier temporaire), Read des captures du siège, SubagentHandback
defauts:
  - geste: #8 | ecran.vu: 9 | cible: onglet « Stimmgerät » | geste.type: touche
    attendu: l'accordeur écoute, je viens d'enregistrer avec ce même micro | obtenu: « Das Mikro konnte nicht geöffnet werden (Berechtigung, oder ein Take läuft). », affichage « — », aucun bouton pour réessayer ou autoriser, et l'aide « ? » n'en parle pas ; seul l'accordeur est bloqué, pas la prise
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 81 | banc?: micro | promesse: -
  - geste: #48 | ecran.vu: 49 | cible: bouton « Umkehren » (dernier outil de la rangée) | geste.type: glisse
    attendu: une remise en rythme de la prise au micro, comme « In den Takt rücken » pour la mélodie | obtenu: rien de tel dans les outils, le menu ou les effets, et rien ne le dit ; il reste le décalage en ms
    symptome: perdu | gravite: contourne-en-9-gestes | revu: oui: ecran 80 | banc?: non | promesse: P110
  - geste: #31 | ecran.vu: 32 | cible: dessin sous « Take 2 · 14,0 s » | geste.type: glisse
    attendu: la page descend | obtenu: rien ne bouge quand le doigt part du dessin de la prise ; il faut partir d'à côté
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 33 | banc?: non | promesse: -
  - geste: #68 | ecran.vu: 69 | cible: bouton « Noten » [sélectionné] | geste.type: retour
    attendu: chaque retour fait un pas visible | obtenu: l'écran reste identique, il faut un second appui ; pareil ensuite depuis « Tastatur » (#70)
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 71 | banc?: non | promesse: -
  - geste: #49 | ecran.vu: 50 | cible: icône ● | geste.type: touche
    attendu: la question « Was möchtest du aufnehmen? », comme depuis Drums | obtenu: depuis Vocals, l'enregistrement au micro part sans demander
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #25 | ecran.vu: 26 | cible: bouton « Take 2 · 14,0 s » | geste.type: glisse
    attendu: voir que cette prise est l'ancienne avec la mesure 3 refaite | obtenu: même nom et même durée que « Take 1 » ; pendant la reprise (écran 24), seul le petit « Takt 2/8 » du haut aide à savoir quand jouer
    symptome: incompris | gravite: finition | revu: oui: ecran 77 | banc?: non | promesse: -
mots-faux:
  - ecran: 74 | vu: Loop von 8 Takte | attendu: Loop von 8 Takten
