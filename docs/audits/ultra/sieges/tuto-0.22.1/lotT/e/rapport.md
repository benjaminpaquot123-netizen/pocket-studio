code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: e | profil: tx-Te | lang: de | device: phone360 | font: 130 % | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=tx-Te-1 | texte: Fast fertig! · Noch 10 Schritte | ecran: 277 | tenue: non | pourquoi: impasses ch.5/7/11/13/14 sautées par Weiter×2, Bravo jamais atteint
promesse: id=tx-Te-2 | texte: Ziel-Lautheit [coupé] | ecran: 265 | tenue: non | pourquoi: tout en allemand, mais beaucoup de textes coupés (étapes, noms de parties, Ziel-Lautheit)
promesse: id=tx-Te-3 | texte: „Pumpen“ / „Stab“ / „Roll“ vs „1/32-Salve“ | ecran: 230 | tenue: non | pourquoi: sidechain appelé Pumpen, accords appelés Stab, Schlag pour step, termes incohérents
promesse: id=tx-Te-4 | texte: + Teil [coupé] | ecran: 190 | tenue: non | pourquoi: puce 120 BPM, Füllen 1/2, boutons + Teil sous le panneau ; piano roll sous la barre
oeil-neuf: q1 | ecran: 277 | image: 277 | liste « Fast fertig! » des étapes manquantes, sans Bravo
oeil-neuf: q6 | ecran: 277 | image: 277 | titres de cartes coupés (« Die Teile verste… », textes en « … »)
oeil-neuf: q9 | ecran: 277 | image: 277 | ch.9 (lu, Verstanden) compté encore manquant : incohérent
hesitations:
  - ecran: 97 | cherchais: écrire les notes du bass | regarde: le roll saute verticalement, la note tombe ailleurs
  - ecran: 190 | cherchais: le bon « + Teil » | regarde: boutons à moitié sous le panneau, liste qui revient en haut
abandon: ecran 277 | parce que 10 étapes manquantes, budget de gestes épuisé ; Bravo inaccessible
incidents-banc:
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat/ls de consignes, tail journal.txt, Read des images, grep/sed/head/cut sur sortie, boucles for de gestes, rm d'un fichier /home/user/tmp_null créé par erreur
defauts:
  - geste: #97 | ecran.vu: 97 | cible: Ich mach's | geste.type: touche | attendu: écrire/guider la note | obtenu: rien de visible, le roll saute (F 584→546→470)
    symptome: perdu | gravite: mission-impossible | revu: oui: ecran 110 | banc?: non | promesse: tx-Te-1
  - geste: #148 | ecran.vu: 148 | cible: case fantôme Melodie | geste.type: touche | attendu: note posée | obtenu: rien de posé, étape bloquée
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 151 | banc?: non | promesse: tx-Te-1
  - geste: #158 | ecran.vu: 158 | cible: dreh „Cutoff“ und „Resonanz“ | geste.type: glisse | attendu: curseur Resonanz | obtenu: aucun curseur Resonanz (Cutoff, Morph, Decay, Farbe, Release)
    symptome: texte-faux | gravite: mission-impossible | revu: non | banc?: non | promesse: tx-Te-1
  - geste: #190 | ecran.vu: 190 | cible: + Teil | geste.type: touche | attendu: bouton visible, liste stable | obtenu: sous le panneau, liste revient en haut, mauvaises parties ajoutées
    symptome: cache | gravite: mission-impossible | revu: oui: ecran 209 | banc?: non | promesse: tx-Te-4
  - geste: #242 | ecran.vu: 242 | cible: Reverb-Send | geste.type: glisse | attendu: curseur bouge | obtenu: reste à 0 %
    symptome: rien | gravite: mission-impossible | revu: non | banc?: non | promesse: tx-Te-1
  - geste: #255 | ecran.vu: 255 | cible: fader Melodie | geste.type: glisse | attendu: mixer défile | obtenu: fader inaccessible ; piste « Acid 303 » inattendue
    symptome: hors-pouce | gravite: mission-impossible | revu: non | banc?: non | promesse: tx-Te-1
  - geste: #270 | ecran.vu: 274 | cible: Tippe auf „Teilen“ und schick deinen Track | geste.type: touche | attendu: étape validée | obtenu: fichier M4A sauvé 2 fois, étape non cochée ; puis ch.9 lu compté manquant
    symptome: perdu | gravite: mission-impossible | revu: oui: ecran 277 | banc?: non | promesse: tx-Te-1
  - geste: #218 | ecran.vu: 218 | cible: lösche die 3 Schläge des Pads „Hi-Hat“ | geste.type: touche | attendu: consigne = écran | obtenu: écran dit « Clap · 1 Schlag zu viel » ; grille saute 595→636
    symptome: texte-faux | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: tx-Te-3
  - geste: #5 | ecran.vu: 5 | cible: 120 BPM / Füllen 1/2 | geste.type: touche | attendu: cible visible | obtenu: cachée sous le panneau du tuto
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 60 | banc?: non | promesse: tx-Te-4
  - geste: #112 | ecran.vu: 112 | cible: texte étape / noms des parties / Ziel-Lautheit | geste.type: touche | attendu: texte entier | obtenu: [coupé] à 130 % (étapes ch.5/13/15, Intro/Drop/Break)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 265 | banc?: non | promesse: tx-Te-2
mots-faux:
  - ecran: 30 | vu: Pumpen | attendu: Sidechain
  - ecran: 118 | vu: Stab | attendu: Akkorde
  - ecran: 40 | vu: Schlag (pour un step) | attendu: Step
chapitres:
  - 1 | Bienvenue/Tempo | hésité | gestes: 1-? | 120 BPM caché, « Beispiel übersprungen » à tort
  - 2 | Kick | hésité | gestes: ?-? | grille invisible, Zeig's mir nécessaire
  - 3 | Sidechain/Clap | compris | gestes: ?-? | « Noch 3 gestrichelte » alors que 2 visibles
  - 4 | Hi-Hat/Füllen | compris | gestes: ?-77 | Füllen 1/2 sous le panneau
  - 5 | Der Bass | bloqué | gestes: 78-117 | Schritt 3 sauté, roll qui saute
  - 6 | Der Stab (Akkorde) | hésité | gestes: 118-138 | Ich mach's ne fait que défiler
  - 7 | Das Riff | bloqué | gestes: 139-162 | notes non posées, Resonanz absent
  - 8 | Groove | compris | gestes: 163-165 | -
  - 9 | Die Teile verstehen | compris | gestes: 166-172 | pourtant compté manquant à la fin
  - 10 | Bau deine Teile | compris | gestes: 173-186 | -
  - 11 | Ordne deine Teile | bloqué | gestes: 187-216 | + Teil caché, sauté
  - 12 | Die Übergänge | hésité | gestes: 217-238 | consigne Hi-Hat vs Clap
  - 13 | Die Effekte | bloqué | gestes: 239-250 | Reverb-Send immobile
  - 14 | Der Mix | bloqué | gestes: 251-261 | fader Melodie inaccessible
  - 15 | Das Mastering | compris | gestes: 262-265 | textes coupés
  - 16 | Teile deinen Track | bloqué | gestes: 266-277 | Teilen fait mais non validé, Fast fertig sans Bravo
bravo: non | geste: - | ecran: 277
