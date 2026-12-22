code testé : 523b407e25d3c63f1c064346588b7c3432a684e1
joué par : sous-agent neuf
siege: e | profil: t181-Ge | lang: en | device: foldable | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P026 | texte: Appui long sur un pas ou une note : plus fort ou plus doux. / Sur un potard : glisse vers le haut ou le bas ; deux touchers le remettent à zéro. | ecran: 93 | tenue: non | pourquoi: vrai pour un pas de batterie (Strong / Medium / Soft, écran 93) et pour un potard (70 → 54 → 70, écrans 89 à 91 : retour à la valeur d'origine, pas à zéro) ; faux pour une note du synthé (menu Copy / Duplicate / Delete, écran 17) et pour un pas de l'Acid 303 (l'appui long change la note, écrans 85 et 97)
perdu:
  - geste: 19 | ecran: 19 Notes | je voulais: choisir la note E après avoir vidé le choix avec « None » | j'ai touché: Note grid: 4 notes (la note E) | attendu: la note est choisie | obtenu: la note est effacée, sans message (4 notes → 3) | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 26 | ecran: 26 Notes | je voulais: monter la note de la fin et la voir monter | j'ai touché: ▲ ½ step | attendu: la vue suit la note | obtenu: la note sort par le haut de la grille | gestes pour m'en sortir: 1 (« See all ») | genre: perdu
  - geste: 41 | ecran: 41 Notes | je voulais: deviner ou verrouiller la gamme | j'ai touché: 120  BPM, puis More, puis ⋮ de la piste | attendu: un réglage de tonalité | obtenu: tempo, réglages généraux, menu de piste ; la section « SCALE AND CHORDS » est trois défilements sous la grille | gestes pour m'en sortir: 9 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Batterie (Drums) : 2
  - Synth, onglet Keyboard : 3
  - Feuille « Sound of: Synth » : 4
  - Sons « Leads » : 6
  - Synth, onglet Notes : 8
  - Menu d'une note : 17
  - Choix de notes (Select) : 23
  - Clavier « Scale » : 36
  - Tempo : 42
  - More : 44
  - Menu de piste : 46
  - Import notes : 49
  - Scale and chords : 50
  - Effects · Trance lead : 68
  - Liste des effets : 69
  - Sound settings : 77
  - Mix : 82
  - Acid 303 : 84
  - Potards de l'Acid 303 : 89
  - Réglages d'un pas de batterie (Hit 5) : 93
  - Keep this sound (nom) : 101
  - Favourites : 108
maladresses:
  - geste: 19 | toucher une note pour la choisir alors que l'outil était repassé en Draw | rien ne prévient ; « Undo » la ramène en un geste
  - geste: 103 | retour en plein milieu du nom du son | la fenêtre se ferme sans rien garder et sans message ; son et réglages intacts, le bouton « Keep this sound » rouvre la fenêtre
fonctions:
  - fonction: SYN-056 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #14, #15 | pourquoi: un toucher efface D♯, un glissé déplace C5 sur D♯ ; seul détail, le même toucher efface aussi quand on croit choisir
  - fonction: SYN-077 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #24, #28, #31 | pourquoi: ½ ton, ▶ et Delete marchent (octave et ◀ vus, pas essayés) ; la vue ne suit pas la note montée, et ◀ et ▶ sont sur deux lignes
  - fonction: SYN-079 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 3 | preuve: #63, #64, #65 | pourquoi: Legato, Humanize et Put in time changent bien les notes à l'image, sans un mot ; essayé avec les 5 notes choisies, donc « seulement les notes choisies » n'est pas prouvé
  - fonction: SYN-082 | trouvee: seul | gestes: 9 | marche: oui | facile: 3 | faite: 4 | preuve: #50, #52 | pourquoi: « Guess » propose trois gammes et une touche les applique, Key et Scale se choisissent ; trois mauvais écrans avant de trouver, tout en bas de la page Notes
  - fonction: SYN-084 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #53, #54, #58 | pourquoi: D♯ → D et C♯ → C5, et le verrou agit même en dessinant ; mais rien ne dit ce qui a bougé
  - fonction: MOR-105 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #69, #71 | pourquoi: Effects, Add an effect, Echo ; réglages clairs, Mix descendu de 35 % à 22 %
creation: finie | ce que j'ai fait: mélodie de 5 notes ramenée en la mineur, dernière note montée de E à G, notes liées et assouplies, écho léger à 22 %, cutoff à 1.4 kHz, son gardé sous « Night train »
note-navigation: 3 | meilleur ecran: Effects | pire ecran: Notes | phrase: « Tout y est, mais la page Notes est un rouleau sans fin : je passe mon temps à défiler entre la grille et ses outils. »
abandon: jamais
incidents-banc:
  - geste: 111 | attente: 0 | vu: le banc a fermé le siège à 111 gestes (« budget (120 gestes, 111 faits, 18 images) »), je n'ai pas pu refaire « Put in time » sur une seule note choisie
  - geste: 111 | attente: 0 | vu: verdict du banc « mission synthe : partielle (un son sur une seule piste avec des notes) » ; de mon côté j'ai vu les trois buts : son choisi (écran 7), cutoff changé pendant la lecture (écrans 79 et 80), son gardé (écran 108)
  - geste: 70 | attente: 0 | vu: ma faute, geste envoyé avant d'avoir lu l'écran : toucher dans le vide, rien à reprocher à l'appli
  - geste: 111 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes, de mes images, de mon journal, de mes textes d'écran et de mesures.json ; écriture de rapport.md ; un petit fichier temporaire hors du dossier (les deux lignes d'en-tête de ce rapport), supprimé depuis
defauts:
  - geste: 19 | ecran.vu: 20 | cible: Note grid: 4 notes | geste.type: touche
    attendu: après « None », toucher une note la choisit, ou l'écran dit qu'on est repassé en dessin | obtenu: l'outil est revenu en Draw sans le dire et la note touchée est effacée sans message
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 27 | cible: ▲ ½ step | geste.type: touche
    attendu: la grille suit la note que je monte | obtenu: la note sort par le haut, je ne vois plus ce que je règle ; il faut « See all »
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: Copy the note | geste.type: appui-long
    attendu: plus fort ou plus doux, comme promis | obtenu: seulement Copy the note, Duplicate, Delete the note ; aucune force
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P026
  - geste: 84 | ecran.vu: 85 | cible: D# ↑ | geste.type: appui-long
    attendu: plus fort ou plus doux, comme promis | obtenu: la note du pas passe de D# à E sans message, la mélodie de basse est changée
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 97 | banc?: non | promesse: P026
  - geste: 54 | ecran.vu: 55 | cible: Move the 2 notes outside the scale into it | geste.type: touche
    attendu: un mot qui dit quelles notes ont bougé | obtenu: le bouton disparaît, la page saute sous le doigt, aucun message ; trois défilements pour aller vérifier dans la grille
    symptome: incompris | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 50 | cible: SCALE AND CHORDS | geste.type: glisse
    attendu: la gamme près de la grille, ou un raccourci | obtenu: section trois défilements plus bas, trouvée après Tempo, More et le menu de piste
    symptome: cache | gravite: contourne-en-9-gestes | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: Notes | geste.type: touche
    attendu: la grille de notes à l'ouverture de l'onglet | obtenu: les outils prennent la place, une seule rangée coupée visible, il faut défiler
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 59 | cible: The keyboard, chord pads and MIDI only play notes in the scale: no wrong notes. | geste.type: touche
    attendu: le texte du verrou parle aussi de la grille | obtenu: dessinée sur D♭, la note se pose sur C5 sans explication ; le texte ne cite que clavier, pads d'accords et MIDI
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 101 | ecran.vu: 103 | cible: Sound name | geste.type: touche
    attendu: vider le nom avec ✕ laisse le curseur pour écrire | obtenu: champ vide mais sans curseur, rien ne s'écrit ; il faut toucher le champ
    symptome: rien | gravite: contourne-en-1-gestes | revu: non | banc?: clavier | promesse: -
mots-faux:
  - ecran: 111 | vu: C♯, F♯ à côté de E♭, A♭, B♭ | attendu: une seule écriture, dièses ou bémols
