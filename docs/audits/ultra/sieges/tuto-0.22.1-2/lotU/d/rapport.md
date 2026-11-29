code testé : 5e6dcaa331f8a71e40bdcd3e30b28598e28fec0f
joué par : sous-agent neuf
siege: d | profil: t02212-Ud | lang: en | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=t02212-Ud-1 | texte: 1. Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 270 | tenue: oui | pourquoi: Bravo atteint, mais 3 passages n'ont été franchis qu'avec « I'll do it » (chap. 5, 7, 11)
promesse: id=t02212-Ud-2 | texte: 2. Les mots techniques du tuto sont justes (ceux d'un logiciel de musique) | ecran: 22 | tenue: non | pourquoi: « pump » pour sidechain, Cymbal appelée « ride », rim « off-beat » alors qu'il est syncopé
promesse: id=t02212-Ud-3 | texte: 3. Chaque étape se valide dès que je fais le geste demandé, sans geste en trop | ecran: 19 | tenue: non | pourquoi: curseur Swing et faders du Mix ignorent les glisses courtes ; accords validés avec des notes seules
promesse: id=t02212-Ud-4 | texte: 4. Le tuto ne m'oblige jamais à refaire une étape déjà réussie | ecran: 92 | tenue: non | pourquoi: barre 4 de la basse : retaper 6 notes déjà copiées
oeil-neuf: q1 | ecran: 270 | image: 270 | écran Mix + carte de fin « Well done, your song is finished! », trois boutons clairs, compréhensible d'un coup d'œil
oeil-neuf: q6 | ecran: 254 | image: 254 | les faders n'ont pas de graduation en dB : on vise -2 dB à l'aveugle, seule la valeur sous le fader aide
oeil-neuf: q9 | ecran: 270 | image: 270 | deux icônes Share (en haut 543,42 et barre 516,1062) ; pastille Pro orange comme les boutons d'action, on la prend pour un bouton
hesitations:
  - ecran: 130 | cherchais: le « high F » de la mélodie | regarde: piano roll, note au-dessus de la vue sans flèche ni indice
  - ecran: 196 | cherchais: les boutons « + Add » des parties | regarde: cachés sous le panneau du tuto, la liste bouge après chaque ajout
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 0 | vu: (faute du testeur) cat/ls hors du dossier du siège au début ; grep/sed sur la sortie
  - geste: 9 | attente: 0 | vu: « | head » a cassé le pipe (BrokenPipeError) aux gestes #9 et #12, gestes joués quand même
defauts:
  - geste: #19 | ecran.vu: 18 | cible: curseur Swing | geste.type: glisse
    attendu: le swing monte | obtenu: rien ; il a fallu toucher « + » 7 fois
    symptome: rien | gravite: contourne-en-7-gestes | revu: non | banc?: non | promesse: t02212-Ud-3
  - geste: #244 | ecran.vu: 244 | cible: curseur « +0.0 dB » Chords @ 444,390 | geste.type: glisse
    attendu: le fader descend d'un peu | obtenu: glisse de 12 px et de 10-22 px ignorées ; seules les glisses ≥30 px bougent, réglage fin impossible
    symptome: rien | gravite: contourne-en-6-gestes | revu: oui: ecran 247 | banc?: non | promesse: t02212-Ud-3
  - geste: #130 #140 | ecran.vu: 133 | cible: « high F » (piano roll mélodie) | geste.type: glisse
    attendu: un indice (flèche) vers la note hors vue ; « Show me » la montre | obtenu: aucun indice, Show me inutile, seul « I'll do it » fait défiler
    symptome: sans-aide | gravite: contourne-en-10-gestes | revu: oui: ecran 141 | banc?: non | promesse: t02212-Ud-1
  - geste: #196 #204 | ecran.vu: 200 | cible: « + B · Intro » / boutons Add | geste.type: touche
    attendu: ajouter les parties dans l'ordre | obtenu: panneau du tuto cache les Add, la liste bouge après un ajout, « I'll do it » ne corrige pas l'ordre
    symptome: cache | gravite: contourne-en-8-gestes | revu: oui: ecran 200 | banc?: non | promesse: t02212-Ud-1
  - geste: #91 #92 | ecran.vu: 92 | cible: barre 4 de la basse | geste.type: touche
    attendu: les notes copiées comptent | obtenu: retaper 6 F déjà copiés ; compteur « 1 more » incohérent (#98)
    symptome: incompris | gravite: contourne-en-6-gestes | revu: oui: ecran 100 | banc?: non | promesse: t02212-Ud-4
  - geste: #104 | ecran.vu: 104 | cible: « Set the track's sound ↓ » / Cutoff | geste.type: touche
    attendu: Cutoff visible | obtenu: caché sous le panneau du tuto (chap. 5) ; chap. 7 : longue liste de modèles, 4 glisses avant Cutoff
    symptome: cache | gravite: contourne-en-4-gestes | revu: oui: ecran 152 | banc?: non | promesse: t02212-Ud-3
mots-faux:
  - ecran: 22 | vu: pump | attendu: sidechain
  - ecran: 45 | vu: the ride (piste « Cymbal ») | attendu: Ride
  - ecran: 50 | vu: Rim « the off-beat hit » | attendu: syncopated hit
chapitres:
  - 1 | Tempo and key | hésité | gestes: 5-21 | carte de kit au milieu, Swing en glisse sans effet
  - 2 | The kick and the rumble | compris | gestes: 22-35 | texte « Make me a song » faux, « pump »
  - 3 | The clap | compris | gestes: 36-40 | rapide
  - 4 | Hi-hats and percussion | compris | gestes: 41-77 | mots ride/off-beat douteux
  - 5 | The bass | hésité | gestes: 78-106 | pas de noms de notes, notes copiées à retaper, Cutoff caché
  - 6 | The stab (chords) | compris | gestes: 107-120 | validé sans accords
  - 7 | The riff | hésité | gestes: 121-154 | high F hors vue sans indice, I'll do it nécessaire
  - 8 | Your first part: the Groove | compris | gestes: 155-162 | écoute + nommer
  - 9 | Understanding parts | compris | gestes: 163-180 | 7 étapes d'écoute, long pour un pro
  - 10 | Build your parts | compris | gestes: 181-194 | un bouton fait tout, aucun vrai geste
  - 11 | Arrange your parts | hésité | gestes: 195-215 | Add cachés, liste qui bouge, 2 Undo
  - 12 | Transitions | compris | gestes: 216-227 | roll et effacement ok
  - 13 | Effects | compris | gestes: 228-241 | 1 bar contre 4 bars, graphe à demi caché
  - 14 | The mix | hésité | gestes: 242-258 | faders ignorent les petites glisses
  - 15 | Mastering | compris | gestes: 259-262 | Club en un geste
  - 16 | Share your song | compris | gestes: 263-270 | export et fin nets
bravo: oui | geste: 270 | ecran: 270
