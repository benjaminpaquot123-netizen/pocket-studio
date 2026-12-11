code testé : 6c51ae9b16189d9dd79987baff43de30fc2d6547
joué par : sous-agent neuf
siege: c | profil: t16-Gc | lang: en | device: phone | font: 130 | mode: simple
mission: tuto-facile | buts: chap1 chap3 bravo
promesse: id=P055 | texte: Before you start: the pop kit is already loaded, with its settings. You have nothing to set, just play. | ecran: 25 | tenue: oui | pourquoi: rien à régler, mais le kit « pop » montre une piste « Acid 303 » (Mix, écrans 13 et 179) et des accords « Hoover », pas très pop
promesse: id=P059 | texte: Passed / Next step ; Done! The song's colour is chosen. | ecran: 19 | tenue: oui | pourquoi: chaque pas réussi dit « Passed » ou « Done », sauf chapitre 8 (écrans 111-113) et la dernière étape (export) jamais validée
promesse: id=P061 | texte: - | ecran: 238 | tenue: pas vue | pourquoi: l'étape « share your song » (chapitre 15) n'est jamais validée après 5 partages réussis, l'écran « Bravo » ne vient jamais
hesitations:
  - ecran: 3 | cherchais: le style Pop | regarde: liste de 36 styles, Pop tout en bas, 5 glissés
  - ecran: 142 | cherchais: l'ordre des parties à ajouter | regarde: consigne de 11 éléments coupée en « … », boutons Add cachés sous le panneau
  - ecran: 160 | cherchais: quelle frappe de « Snare » tenir | regarde: aucune case marquée, j'ai deviné la dernière avant le dernier temps
abandon: ecran 238 | parce que l'étape finale d'export ne se valide pas, 5 partages (M4A et WAV, WhatsApp, Files, Drive) sans « Passed »
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : Bash cat sur Gc.txt, consignes-testeur.md, start.txt, rapport.md ; Bash grep/sed/head pour filtrer la sortie de human-act.py (aucun geste en plus) ; Read sur les screen-*-grille.png du siège ; écriture de rapport.md par heredoc
  - geste: 188 | attente: 120 | vu: export bloqué à 100 % 1 à 3 minutes avant la feuille de partage (banc : export non représentatif), à chaque partage (écrans 188-190, 200-202, 208-210, 223-225, 234-236)
defauts:
  - geste: 238 | ecran.vu: 238 | cible: Your turn: share your song, the app turns it into a sound file. | geste.type: touche
    attendu: après le partage (« It's ready ») l'étape passe et l'écran « Bravo, ton morceau est fini » arrive | obtenu: 5 partages réussis (écrans 192, 203, 211, 226, 237), l'étape reste « Your turn », « 1 step left » (écran 228)
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 238 | banc?: fichier | promesse: P061
  - geste: 96 | ecran.vu: 92 | cible: Your turn: write the 4 notes of bar 2. | geste.type: touche
    attendu: la consigne dit quoi faire ensuite | obtenu: les 4 notes posées et « Show me » ne valident pas ; la sous-étape « 1/2 : tap “Copy to the next bars” » n'apparaît qu'en rouvrant le panneau au 2e retour (écran 215) ; avant, Next refuse puis saute l'étape
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui: ecran 215 | banc?: non | promesse: P059
  - geste: 105 | ecran.vu: 105 | cible: Well done, you did it! | geste.type: touche
    attendu: un seul message clair | obtenu: « Well done, you did it! » avec juste dessous « This chapter is not finished: step 3 is left. »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 180 | ecran.vu: 182 | cible: Drag the circled slider down: “Chords” | geste.type: glisse
    attendu: baisser un peu les accords valide, ou on me dit pourquoi non | obtenu: à −4 rien ne se passe, aucun message, aucun cercle visible ; seul −1 pile valide (écran 183)
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui: ecran 182 | banc?: non | promesse: -
  - geste: 154 | ecran.vu: 154 | cible: Still to add: … End | geste.type: touche
    attendu: la liste dit d'ajouter « Intro » pour finir, comme la consigne | obtenu: elle demande « End », qui n'existe pas ; c'est « Intro » qui valide (écran 156)
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: oui: ecran 156 | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: Your turn: on the “Snare” pad, tap th … | geste.type: touche
    attendu: titre du chapitre et consigne entière lisibles en police 130 | obtenu: ligne de titre absente au début d'un chapitre et consigne coupée (aussi écrans 11, 42, 163)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 35 | banc?: non | promesse: -
  - geste: 59 | ecran.vu: 59 | cible: Listen to the chords on piano | geste.type: touche
    attendu: les notes du bas de la grille d'accords visibles | obtenu: une rangée de pastilles apparaît et pousse les notes du bas sous le panneau du tuto
    symptome: cache | gravite: finition | revu: oui: ecran 59 | banc?: non | promesse: -
  - geste: 82 | ecran.vu: 82 | cible: two identical notes, then it rises; the answer comes back down | geste.type: touche
    attendu: la mélodie monte après deux notes pareilles | obtenu: G♯4 G♯4 F♯4 E4 puis B4 : elle descend d'abord
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 53 | ecran.vu: 53 | cible: Now listen to the example to finish the step | geste.type: touche
    attendu: texte mis à jour une fois l'étape faite | obtenu: vieux texte resté (aussi écran 184 : « Drag the circled slider down » sur la carte « chapitre fini »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 184 | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 73 | cible: + Track | geste.type: touche
    attendu: bouton entier à l'écran | obtenu: coupé au bord droit
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 54 | vu: piano | attendu: Hoover (nom de la piste)
  - ecran: 154 | vu: End | attendu: Intro
