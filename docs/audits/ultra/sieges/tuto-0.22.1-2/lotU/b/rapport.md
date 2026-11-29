code testé : 5e6dcaa331f8a71e40bdcd3e30b28598e28fec0f
joué par : sous-agent neuf
siege: b | profil: t02212-Ub pere-nl-52-petit-ecran | lang: nl | device: phone360 | font: 130 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02212-Ub-1 | texte: Tutorial klaar: goed gedaan! | ecran: 207 | tenue: oui | pourquoi: de Bienvenue à Bravo sans impasse, toutes les étapes passées sans « passer »
promesse: id=t02212-Ub-2 | texte: Goed gedaan, hoofdstuk k… | ecran: 17 | tenue: non | pourquoi: tout est en néerlandais, mais beaucoup de textes coupés à 130 % (titres, consignes, boutons, carte des delen)
promesse: id=t02212-Ub-3 | texte: Basdrum | ecran: 23 | tenue: non | pourquoi: le panneau cache plusieurs fois l'élément montré (cases Basdrum, page Meer, boutons + Deel, page Mijn nummer)
promesse: id=t02212-Ub-4 | texte: Doorgaan | ecran: 44 | tenue: oui | pourquoi: sorti par Meer puis Start, repris au chap. 3 étape 1 par « Doorgaan »
oeil-neuf: q1 | ecran: 207 | image: 207 | boutons du panneau final bien visibles ; la carte trophée « Tutorial klaar » se touche aussi sans en avoir l'air
oeil-neuf: q6 | ecran: 207 | image: 207 | preuve claire (trophée + « goed gedaan »), suite proposée : écouter / recommencer / fermer
oeil-neuf: q9 | ecran: 207 | image: 207 | le champ « Naam van het nummer (en van het project) » de l'écran Delen est coupé à droite
hesitations:
  - ecran: 44 | cherchais: les cases du Clap après la reprise | regarde: le pad, qui joue seulement un son ; 2 glisse pour trouver les cases
  - ecran: 170 | cherchais: le bouton suivant (Break, Opbouw, Drop 2, Einde) | regarde: la liste qui remonte après chaque + Deel, bouton caché sous le panneau
  - ecran: 116 | cherchais: les notes déjà posées | regarde: la vue a défilé, notes posées hors écran ; « Nog 2 » alors que le texte dit 3 notes
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 0 | vu: j'ai lancé un « ls » dans le dossier du siège (hors human-act, à tort)
  - geste: 97 | attente: 0 | vu: j'ai lancé « ls | grep 98 » dans le dossier du siège (hors human-act, à tort)
  - geste: 207 | attente: 0 | vu: après « fin », lecture par grep/sed du brief et des consignes pour remplir le gabarit (hors human-act)
  - geste: 205 | attente: 0 | vu: message du banc : la taille de l'export n'est pas représentative
defauts:
  - geste: 22 | ecran.vu: 23 | cible: Basdrum | geste.type: touche
    attendu: les cases Basdrum visibles au-dessus du panneau | obtenu: le panneau du tuto les recouvre
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: t02212-Ub-3
  - geste: 35 | ecran.vu: 36 | cible: Meer | geste.type: touche
    attendu: voir la page Meer | obtenu: la page est entièrement cachée par le panneau
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: t02212-Ub-3
  - geste: 43 | ecran.vu: 44 | cible: Doorgaan | geste.type: touche
    attendu: à la reprise, les cases du Clap montrées | obtenu: cases hors écran, le pad ne fait que sonner, 2 glisse nécessaires
    symptome: perdu | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: t02212-Ub-3
  - geste: 167 | ecran.vu: 170 | cible: + Deel | geste.type: touche
    attendu: le bouton suivant reste visible | obtenu: la liste saute en haut, les boutons Break/Opbouw/Drop 2/Einde passent sous le panneau, ~12 gestes
    symptome: cache | gravite: contourne-en-6-gestes | revu: oui: ecran 175 | banc?: non | promesse: t02212-Ub-3
  - geste: 130 | ecran.vu: 131 | cible: Mijn nummer | geste.type: touche
    attendu: voir la page Mijn nummer | obtenu: le panneau couvre presque toute la page
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: t02212-Ub-3
  - geste: 16 | ecran.vu: 17 | cible: Goed gedaan, hoofdstuk k… | geste.type: touche
    attendu: titres entiers | obtenu: « Goed gedaan, hoofdstuk k… », « Mijn p… », « Eenvo… », bouton « Spoor » coupés
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 200 | banc?: non | promesse: t02212-Ub-2
  - geste: 112 | ecran.vu: 113 | cible: Gestippelde akko… | geste.type: touche
    attendu: consigne du piano-roll entière | obtenu: bandeau coupé ; texte d'étape coupé qui demande « Verder lezen »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t02212-Ub-2
  - geste: 149 | ecran.vu: 150 | cible: Opbou | geste.type: touche
    attendu: carte des delen lisible dans le panneau | obtenu: cases coupées à moitié (« Intro », « Opbou »)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t02212-Ub-2
  - geste: 199 | ecran.vu: 200 | cible: Melodie | geste.type: touche
    attendu: écran Mix lisible | obtenu: l'aide du haut à moitié sous l'en-tête, bande Melodie coupée à droite
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t02212-Ub-2
  - geste: 115 | ecran.vu: 116 | cible: Nog 2 | geste.type: touche
    attendu: le compteur suit le texte (3 notes) | obtenu: le texte dit 3 notes / 4 noten, le bandeau dit « Nog 2 » / « Nog 3 » ; note aiguë hors écran
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
chapitres:
  - 1 | Tempo en toonsoort | compris | gestes: 1-16 | tempo affiché 120 au lieu de 132 au départ, deux boutons lecture ; « F Frygisch » est du jargon
  - 2 | Basdrum | hésité | gestes: 17-33 | panneau sur les cases
  - 3 | Clap | hésité | gestes: 34-52 | sortie/reprise réussie, mais cases cachées à la reprise
  - 4 | Hi-hats | compris | gestes: 53-68 | ras
  - 5 | Bas | hésité | gestes: 69-96 | une touche à côté (mauvaise colonne) avant la bonne
  - 6 | Stab | compris | gestes: 97-108 | ras
  - 7 | Riff | hésité | gestes: 109-125 | compteur « Nog » différent du texte, note hors écran atteinte par « Tik hier »
  - 8 | Groove | compris | gestes: 126-131 | piste « Acid 303 Acid-loop » non expliquée
  - 9 | Delen begrijpen | compris | gestes: 133-151 | carte des delen coupée ; « Volgende stap » seulement après la fin de l'exemple
  - 10 | Bouw je delen | compris | gestes: 152-165 | ras
  - 11 | Volgorde | hésité | gestes: 166-181 | liste qui saute, boutons sous le panneau
  - 12 | Overgangen | compris | gestes: 182-190 | ras
  - 13 | Effecten | compris | gestes: 191-196 | écoute seulement
  - 14 | Mix | compris | gestes: 197-200 | texte très long, haut coupé
  - 15 | Delen | compris | gestes: 201-207 | export M4A → Bestanden → OK, champ du nom coupé
bravo: oui | geste: 206 | ecran: 207
