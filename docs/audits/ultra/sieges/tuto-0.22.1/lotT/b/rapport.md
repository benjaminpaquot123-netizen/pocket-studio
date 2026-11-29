code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: b | profil: tx-Tb ado-15-anglais | lang: en | device: phone411 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=tx-Tb-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 188 | tenue: oui | pourquoi: 15 chapitres finis, « Tutorial finished: well done! » au geste 188, aucune impasse (détours de 1 à 2 gestes)
promesse: id=tx-Tb-2 | texte: Chaque étape dit clairement quoi toucher, sans mot de musicien non expliqué | ecran: 39 | tenue: non | pourquoi: « set this last hit to Soft » ne dit pas d'appuyer longtemps ; offbeats, hi-hat, Velocity, scale, rumble, BPM, LUFS jamais expliqués
promesse: id=tx-Tb-3 | texte: Tous les textes vus sont en anglais, aucun en français ni coupé | ecran: 62 | tenue: non | pourquoi: tout en anglais, mais « 100% » coupé (écran 62), « Add: » et « Hear alone » coupés (écran 128)
promesse: id=tx-Tb-4 | texte: Je peux quitter le tuto puis le reprendre là où je l'avais laissé | ecran: 35 | tenue: oui | pourquoi: retour à l'accueil puis « Keep going » : chapitre 3 étape 1/2, ma case gardée
oeil-neuf: q1 | ecran: 188 | image: 188 | la ligne trophée « Tutorial finished: well done! » ressemble à un bouton mais ne mène nulle part ; le reste correspond
oeil-neuf: q6 | ecran: 188 | image: 188 | preuve = ligne trophée verte ; aucune suite proposée (ni fermer le tuto, ni « et maintenant ? »)
oeil-neuf: q9 | ecran: 188 | image: 188 | rien de coupé ici ; mais le petit trait orange de la barre du bas est sous « More » alors que l'onglet Share est choisi
hesitations:
  - ecran: 39 | cherchais: comment mettre le coup en « Soft » | regarde: rien d'entouré, le texte ne dit pas « appui long »
  - ecran: 81 | cherchais: la 8e note de la mesure 4 | regarde: elle était hors écran en haut, ma touche ne comptait pas
  - ecran: 103 | cherchais: combien de notes restaient | regarde: le compteur disait « 2 more » puis « 1 left, higher up » sans cohérence avec ce que je voyais
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : cat/ls/grep des consignes et du dossier du siège, Read des images PNG, redirection vers /tmp/claude-0/s.txt et /tmp/claude-0/r.md, filtres grep/sed sur les sorties, boucles shell enchaînant 2 à 5 gestes
  - geste: 185 | attente: 10 | vu: « Getting your song ready… 29% » (export, durée du banc non représentative)
defauts:
  - geste: #40 | ecran.vu: 39 | cible: Your turn: set this last hit on the “Handclap” pad to “Soft”.
    attendu: l'étape dit « appui long sur la case » et entoure la case | obtenu: rien d'entouré ; ma touche simple a effacé le coup, il a fallu un appui long
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui: ecran 41 | banc?: non | promesse: tx-Tb-2
  - geste: #13 | ecran.vu: 43 | cible: offbeats / hi-hat / offset / Velocity / scale / rumble / Ghost bass / LUFS
    attendu: chaque mot de musicien expliqué en une ligne (comme « Chord », « Riff », « Bar ») | obtenu: ces mots apparaissent sans explication (écrans 3, 13, 27, 41, 43, 48, 62, 184)
    symptome: incompris | gravite: finition | revu: oui: ecran 48 | banc?: non | promesse: tx-Tb-2
  - geste: #4 | ecran.vu: 5 | cible: bouton « Download the Techno kit (4 MB) » / « Later »
    attendu: les définitions Kick/Drop/Beat restent visibles | obtenu: la carte de téléchargement les remplace et elles ne reviennent pas après « Later »
    symptome: cache | gravite: finition | revu: oui: ecran 6 | banc?: non | promesse: tx-Tb-2
  - geste: #20 | ecran.vu: 21 | cible: Example skipped without listening.
    attendu: pas ce message, j'avais lancé l'exemple au geste 19 | obtenu: le tuto dit que je l'ai sauté sans écouter
    symptome: texte-faux | gravite: finition | revu: non | banc?: possible (lecture courte du banc) | promesse: -
  - geste: #75 | ecran.vu: 81 | cible: 1 dotted note left, higher up ↑ Tap here
    attendu: toutes les notes pointillées visibles, ou la grille qui défile seule | obtenu: la note haute était hors écran, il a fallu « Tap here »
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 82 | banc?: non | promesse: tx-Tb-2
  - geste: #102 | ecran.vu: 104 | cible: Melody · bar 1/8 ↑ 2 more dotted notes to tap
    attendu: un compteur qui baisse de 1 à chaque note | obtenu: « 2 more » avec 3 notes, puis « 1 left » deux fois ; mesure 2 : « 3 more » puis « 4 more » sans rien toucher
    symptome: texte-faux | gravite: finition | revu: oui: ecran 108 | banc?: non | promesse: -
  - geste: #62 | ecran.vu: 128 | cible: « 100% » (écran 62) ; « Add: » et « Hear alone » (écran 128)
    attendu: textes entiers | obtenu: coupés (le panneau du tuto ou l'en-tête passent dessus)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 128 | banc?: non | promesse: tx-Tb-3
mots-faux:
  - ecran: 184 | vu: Level | attendu: Volume (le mot de l'écran)
chapitres:
  - 1 | The song's speed and colour | compris | gestes: 4-16 | tempo et tonalité faits, « scale » et « BPM » pas expliqués
  - 2 | The kick and the rumble | compris | gestes: 17-30 | « Example skipped without listening » alors que j'avais écouté
  - 3 | The clap | hésité | gestes: 31-42 | « Soft » sans dire « appui long », ma touche a effacé le coup
  - 4 | The hi-hats | compris | gestes: 43-57 | offbeats, hi-hat, offset pas expliqués
  - 5 | The bass | hésité | gestes: 58-84 | note haute hors écran à la mesure 4
  - 6 | The stab (a short chord) | compris | gestes: 85-96 | « ↑ Tap here » ne bouge rien, accords déjà visibles
  - 7 | The riff | hésité | gestes: 97-113 | compteur de notes incohérent
  - 8 | Your first part: the Groove, your basic loop | compris | gestes: 114-120 | rien à redire
  - 9 | Understanding parts | compris | gestes: 121-138 | sept écoutes à la suite, un peu long
  - 10 | Build your parts | compris | gestes: 139-152 | rien à redire
  - 11 | Arrange your parts | compris | gestes: 153-163 | 7 touches sans compteur de progression
  - 12 | Transitions: moving from one part to the next | compris | gestes: 164-172 | cases barrées claires
  - 13 | Effects | compris | gestes: 173-178 | rien à redire
  - 14 | The mix: the volumes | compris | gestes: 179-182 | deux glissés suffisent
  - 15 | Share your song | compris | gestes: 183-188 | texte d'étape très long pour moi
bravo: oui | geste: 188 | ecran: 188
