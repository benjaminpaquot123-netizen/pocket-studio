code testé : 9251c88da385378d320b19c53ae9a4a05743762f
joué par : sous-agent neuf
siege: c | profil: t16-Jc | lang: en | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: Already set to sound like dubstep: the style's drum sounds, tuned (volumes, effects, place: “L 30”, “R 45”); compressor, saturation and clipper on “Drums”… | ecran: 22 | tenue: oui | pourquoi: kit prêt, badges FX sur Kick, Snare, Clap, Rim, Cymbal (mais voir défaut écran 185)
promesse: id=P059 | texte: Well done, you did it! / Well done, chapter finished! / Passed | ecran: 14 | tenue: oui | pourquoi: chaque étape réussie affiche bien la réussite, chapitres 1 à 16
promesse: id=P061 | texte: - | ecran: 229 | tenue: pas vue | pourquoi: fin bloquée sur « Almost done! 2 steps left » (courbe du chap. 14 et partage du chap. 17)
hesitations:
  - ecran: 3 | cherchais: le tutoriel | regarde: « I'm learning » caché sous « ↓ 4 more », il a fallu défiler
  - ecran: 16 | cherchais: le réglage de la tonalité | regarde: la puce « A ▾ » ressemble à la tonalité mais c'est « Part to edit » ; aucune puce de tonalité, passé par Take me there
  - ecran: 201 | cherchais: la zone où dessiner la courbe | regarde: elle est sous le panneau du tuto, et « Show me » ne la montre pas non plus
abandon: ecran 238 | parce que la courbe du chap. 14 reste introuvable sous le panneau, « I'll do it » ne fait rien, et le partage du chap. 17 n'est jamais validé
incidents-banc:
  - geste: 218 | attente: 60 | vu: export M4A bloqué à 100 % « Then pick the app to send it with. », aucun choix d'appli, étape « export and share » jamais validée (le banc ne sait sans doute pas partager)
defauts:
  - geste: 58 | ecran.vu: 58 | cible: Some hits still need to be softer, on cells bar 1: 1, 3, 5, 7, 11, 13, 15, 16; bar 2: … hold each one, then “Soft” | geste.type: appui-long
    attendu: seule la frappe de fin à adoucir, comme dit la consigne, ou un réglage groupé | obtenu: il faut adoucir les 16 frappes une par une (environ 48 gestes), sans option groupée ; étape sautée
    symptome: incompris | gravite: contourne-en-2 | revu: non | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 33 | cible: consigne caisse claire / clap du chapitre 3 | geste.type: touche
    attendu: la consigne dit qu'il faut aussi la mesure 2 | obtenu: seul un petit « Bar 2 · 1 cell → » le laisse deviner
    symptome: incompris | gravite: contourne-en-3 | revu: non | banc?: non | promesse: -
  - geste: 201 | ecran.vu: 236 | cible: Your turn: automate the filter “Cutoff” of the “Chords” track on the Build-up… draw a curve rising | geste.type: glisse
    attendu: la zone de dessin visible, ou « Show me » et « I'll do it » qui dessinent la courbe | obtenu: zone cachée sous le panneau ; défiler la remet en haut ; « Show me » ne montre que le choix ; « I'll do it » ne fait rien (2 essais)
    symptome: cache | gravite: mission-impossible | revu: oui: ecran 236 | banc?: non | promesse: P061
  - geste: 24 | ecran.vu: 24 | cible: Example skipped without listening. Read | geste.type: touche
    attendu: la consigne de l'étape reste lisible | obtenu: elle est cachée derrière « Read on », seul « Example skipped without listening. » se voit
    symptome: sans-aide | gravite: contourne-en-1 | revu: non | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 73 | cible: Well done, you did it! + Step skipped without doing it: it is still to do… | geste.type: touche
    attendu: un seul message, juste | obtenu: « Well done » à côté d'un vieux « Step skipped… still to do », contradictoire
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 11 | ecran.vu: 11 | cible: tempo 174 au lieu de 140 (bourde volontaire) | geste.type: touche
    attendu: le tuto signale que le tempo n'est pas celui demandé | obtenu: aucun retour, seul Undo répare
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 95 | ecran.vu: 95 | cible: Bass Wobble | geste.type: glisse
    attendu: le nom de piste reste « Bass Wobble » | obtenu: après cutoff et résonance, l'étiquette devient « Bass Synth » ; la consigne dit « by at least 15 » sans unité
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 141 | ecran.vu: 141 | cible: Energy | geste.type: touche
    attendu: étiquette et courbe Energy lisibles | obtenu: cachées derrière les tuiles
    symptome: cache | gravite: finition | revu: oui: ecran 141 | banc?: non | promesse: -
  - geste: 185 | ecran.vu: 185 | cible: Effects in place: 0 of 8 | geste.type: touche
    attendu: les effets annoncés par le badge « Kick FX » | obtenu: le pad Kick dit 0 effet en place
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P056
  - geste: 186 | ecran.vu: 186 | cible: Snare: next | geste.type: retour
    attendu: fermer la feuille de reverb garde le fil guidé vers la caisse claire | obtenu: le fil est perdu, il faut repasser par Take me there
    symptome: perdu | gravite: contourne-en-2 | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 95 | vu: Bass Synth | attendu: Bass Wobble
  - ecran: 95 | vu: by at least 15 | attendu: by at least 15 % (ou l'unité)
