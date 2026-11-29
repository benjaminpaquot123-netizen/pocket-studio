code testé : 5e6dcaa331f8a71e40bdcd3e30b28598e28fec0f
joué par : sous-agent neuf
siege: a | profil: t02212-Ua | lang: it | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02212-Ua-1 | texte: « Tutorial finito: bravo! » | ecran: 184 | tenue: oui | pourquoi: 15 chapitres finis sans impasse, seulement des détours (ch. 3, 5, 7)
promesse: id=t02212-Ua-2 | texte: « La cassa e il rumble » | ecran: 17 | tenue: non | pourquoi: mots anglais non traduits (rumble, clap, stab, riff, Drop, slider, reverb, Velocity) et consignes coupées
promesse: id=t02212-Ua-3 | texte: « Ancora 3 note tratteggiate da toccare » | ecran: 103 | tenue: non | pourquoi: compteurs qui contredisent la consigne, BPM/Fa frigia/LUFS/Terzina pas expliqués
promesse: id=t02212-Ua-4 | texte: « Esempio saltato senza ascoltarlo » | ecran: 6 | tenue: non | pourquoi: écouté mais dit « saltato » ; au ch. 3 toucher le colpo l'efface au lieu d'ouvrir « Morbido »
oeil-neuf: q1 | ecran: 184 | image: 184 | tout ce qui a l'air touchable l'est (Condividi, M4A, WAV, I miei file) ; le bandeau « Tutorial finito: bravo! » ressemble à un bouton mais ne fait rien
oeil-neuf: q6 | ecran: 184 | image: 184 | preuve : « È pronto » vu (183) puis « Tutorial finito: bravo! » ; aucune indication de la suite (que faire après le tuto ?)
oeil-neuf: q9 | ecran: 184 | image: 184 | « Volume: −13,8 … (−14 LUFS, il livello di Spotify e YouTube) » serré sur 3 lignes contre « Ascolta », rien de coupé
chapitres:
- 1 | La velocità e il colore del brano | hésité | gestes: 4-16 | « Fa frigia », Scala, Tonica non spiegati
- 2 | La cassa e il rumble | compris | gestes: 17-30 | ok, titre en anglais (« rumble »)
- 3 | Il clap | hésité | gestes: 31-39 | « Morbido » : appui long jamais dit, mon toucher a effacé le colpo
- 4 | Gli hi-hat | compris | gestes: 40-54 | « in levare », « sfasato » non spiegati
- 5 | Il basso | hésité | gestes: 55-81 | compteur « Ancora 1 » contre 7 sur l'image, note cachée plus haut
- 6 | Lo stab (un accordo corto) | hésité | gestes: 82-93 | « nota bassa » mais la note entourée est en haut
- 7 | Il riff | hésité | gestes: 94-109 | compteur « Ancora 2 » pour 3 notes demandées, note cachée (Tocca qui)
- 8 | La tua prima parte: il Groove | compris | gestes: 110-116 | ok
- 9 | Capire le parti | compris | gestes: 117-134 | Intro/Drop/Break/Build-up en anglais
- 10 | Costruisci le tue parti | compris | gestes: 135-148 | ok, gros boutons clairs
- 11 | Ordina le tue parti | hésité | gestes: 149-159 | la liste saute après chaque ajout, l'ordre construit sort de l'écran
- 12 | Le transizioni: i passaggi tra le parti | compris | gestes: 160-168 | colpi barrati très clairs
- 13 | Gli effetti | compris | gestes: 169-174 | « reverb » en anglais
- 14 | Il mix: i volumi | compris | gestes: 175-178 | « slider » en anglais, colonne Melodia mangée par ›
- 15 | Condividi il tuo brano | compris | gestes: 179-184 | consigne coupée « … », LUFS non expliqué
hesitations:
  - ecran: 38 | cherchais: comment mettre « Morbido » | regarde: toute la grille entourée, rien ne dit « tieni premuto »
  - ecran: 151 | cherchais: l'ordre des parties déjà ajoutées | regarde: les boutons « + B · Intro » qui descendent, la timeline hors écran
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: j'ai lancé ls et cat sur le dossier tuto-0.22.1-2 (brief et consignes) avant de jouer
  - geste: 4 | attente: 0 | vu: texte du banc ≠ image (geste 4 : kit Techno au lieu du glossaire ; gestes 30 et 54 : « Capitolo successivo » absent du texte)
defauts:
  - geste: 37 | ecran.vu: 38 | cible: « Tocca a te: metti su “Morbido” » | geste.type: touche
    attendu: un geste dit par la consigne ouvre le réglage | obtenu: toucher le colpo l'efface ; l'appui long n'est dit qu'après l'erreur
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 38 | banc?: non | promesse: t02212-Ua-4
  - geste: 59 | ecran.vu: 59 | cible: « Ancora 1 nota tratteggiata da toccare » | geste.type: touche
    attendu: le compteur donne le vrai nombre de notes | obtenu: texte « Ancora 1 », image « Ancora 7 », 8 notes nécessaires (aussi 97, 103)
    symptome: incompris | gravite: finition | revu: oui: ecran 103 | banc?: non | promesse: t02212-Ua-3
  - geste: 6 | ecran.vu: 6 | cible: « Avanti » | geste.type: touche
    attendu: étape validée, j'ai écouté l'exemple | obtenu: « Esempio saltato senza ascoltarlo »
    symptome: texte-faux | gravite: finition | revu: non | banc?: temps | promesse: t02212-Ua-4
  - geste: 26 | ecran.vu: 26 | cible: « tocca le … » | geste.type: touche
    attendu: consigne lisible en entier | obtenu: coupée à une ligne par le bandeau « Scarica il kit Techno (4 MB) », il faut « Continua a leggere » (aussi 179)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 179 | banc?: non | promesse: t02212-Ua-2
  - geste: 3 | ecran.vu: 13 | cible: « Techno 132 BPM », « Fa frigia » | geste.type: touche
    attendu: mots de musicien expliqués | obtenu: BPM, Fa frigia, in levare, sfasato, Terzina, LUFS, M4A/WAV sans explication
    symptome: sans-aide | gravite: finition | revu: oui: ecran 180 | banc?: non | promesse: t02212-Ua-3
  - geste: 17 | ecran.vu: 17 | cible: « La cassa e il rumble » | geste.type: touche
    attendu: tout en italien | obtenu: rumble, clap, stab, riff, Drop, Break, Build-up, reverb, slider, Velocity, « Pattern messo! »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 169 | banc?: non | promesse: t02212-Ua-2
  - geste: 26 | ecran.vu: 117 | cible: « Scarica il kit Techno (4 MB) » | geste.type: touche
    attendu: bandeau disparu après « basta “Più tardi” » | obtenu: il reste sur chaque étape et prend la place de la consigne
    symptome: cache | gravite: finition | revu: oui: ecran 179 | banc?: non | promesse: -
mots-faux:
  - ecran: 17 | vu: rumble (aussi clap, Velocity, slider) | attendu: rombo grave (battimani, forza, cursori)
  - ecran: 169 | vu: reverb | attendu: riverbero
bravo: oui | geste: 184 | ecran: 184
