code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: f | profil: tx-Tf beatmaker-pro-US | lang: en | device: tablet8 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=tx-Tf-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 70 | tenue: pas vue | pourquoi: arrêté au chap. 5/16 (piano roll qui saute sous le doigt, puis le banc a clos le siège) ; aucune impasse avant
promesse: id=tx-Tf-2 | texte: Tous les textes vus sont en anglais, aucun en français ni coupé | ecran: 31 | tenue: non | pourquoi: tout en anglais, mais l'étiquette « Studio kick · 4 more dotted cells here » est coupée sous « Part: A »
promesse: id=tx-Tf-3 | texte: Chaque étape se valide dès que je fais le geste demandé, sans geste en trop | ecran: 11 | tenue: non | pourquoi: « Well done » arrive tout de suite, mais chaque étape exige encore un « Next step » en plus
promesse: id=tx-Tf-4 | texte: Les mots techniques du tuto sont justes (ceux d'un logiciel de musique) | ecran: 12 | tenue: non | pourquoi: « F Phrygian: a single minor chord » (un mode n'est pas un accord), « off-beat hit » pour une figure syncopée, « Plaits » annoncé mais piste « Round »
oeil-neuf: q1 | ecran: 70 | image: - | une barre d'édition (Duplicate, Copy, Paste bar 1, Put in time, Legato, Humanize, Delete) apparue sans que je la demande ; ligne F du piano roll cachée sous le panneau du tuto
oeil-neuf: q6 | ecran: 70 | image: - | après ma 1re note, seule preuve « 7 dotted notes left, lower down ↓ Tap here » ; la grille a bougé, je ne sais plus où taper
oeil-neuf: q9 | ecran: 70 | image: - | « B♭ » et le dessin de la grille [coupé] ; rien qui se chevauche dans le panneau du tuto
hesitations:
  - ecran: 12 | cherchais: où régler la tonalité en Pro (aucun réglage visible en haut) | regarde: « I'll do it » a ouvert « Song key »
  - ecran: 17 | cherchais: où est le swing | regarde: « I'll do it » a ouvert un volet de pad avec « Swing »
  - ecran: 66 | cherchais: la ligne F après ma 1re note | regarde: la grille est descendue de ~225 px, F passe sous le tuto
abandon: ecran 70 | parce que le banc a clos le siège (5 écrans identiques) après des touches tombées à côté de la grille déplacée
incidents-banc:
  - geste: 69 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » ; plus aucun geste accepté, pas d'image finale possible
  - geste: - | attente: 0 | vu: outils hors human-act : cat/ls du brief, des consignes et du gabarit (demandés par le chef), ls/grep/Read dans mon dossier de siège (journal, images)
defauts:
  - geste: 65 | ecran.vu: 66 | cible: bouton « Bass · bar 1/1 7 dotted notes left, lower down ↓ Tap here » | geste.type: touche
    attendu: poser la 2e double-croche sur F à côté de la 1re | obtenu: une barre d'édition (Duplicate…Delete) s'ouvre, la grille descend, F passe sous le tuto
    symptome: perdu | gravite: mission-impossible | revu: non | banc?: non | promesse: tx-Tf-1
  - geste: 5 | ecran.vu: 6 | cible: texte « Example skipped without listening. » | geste.type: touche
    attendu: rien de tel, l'exemple jouait (encore 7 s) quand j'ai touché Next | obtenu: message qui contredit ce que je viens de faire (répété écran 11)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 12 | cible: texte « Your turn: set the key to F Phrygian: a single minor chord that sometimes goes up a semitone (G♭), the colour of Berlin techno. » | geste.type: touche
    attendu: Phrygian décrit comme un mode/une gamme mineure à seconde bémol | obtenu: « a single minor chord », faux pour un pro
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: tx-Tf-4
  - geste: 26 | ecran.vu: 31 | cible: texte « Studio kick · 4 more dotted cells here » [coupé] | geste.type: touche
    attendu: le nom du pad et le compteur lisibles au-dessus de la grille | obtenu: à moitié caché sous la bande « Part: A » (même chose pour Rumble, Clap, Hi-hat, Rim, Cymbal)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 46 | banc?: non | promesse: tx-Tf-2
  - geste: 10 | ecran.vu: 11 | cible: bouton « Next step  » → | geste.type: touche
    attendu: étape réussie = étape suivante, ou passage automatique | obtenu: « Well done, you did it! » puis un « Next step » à toucher à chaque étape
    symptome: rien | gravite: finition | revu: oui: ecran 43 | banc?: non | promesse: tx-Tf-3
  - geste: 21 | ecran.vu: 22 | cible: texte « Already set: the techno sounds from “Make me a song” (kick tuned to F, rumble), their volumes and their effects (“FX” badge). » | geste.type: touche
    attendu: un texte qui parle de mon parcours (« I'm learning ») | obtenu: renvoie à « Make me a song » que je n'ai pas choisi, et à une « Techno kit card » absente de cet écran
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: curseur [état « 1% », à 1 %, poignée @ 120,984] | geste.type: glisse
    attendu: glisser la poignée vers 7 % | obtenu: rien ne bouge, il a fallu taper 6 fois « + »
    symptome: rien | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: tx-Tf-3
  - geste: 62 | ecran.vu: 63 | cible: bouton « Bass Round » ⋮ | geste.type: touche
    attendu: piste Bass avec le son « Plaits » annoncé par le tuto | obtenu: la piste s'appelle « Round » ; je ne sais pas si c'est le bon son
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: tx-Tf-4
  - geste: 45 | ecran.vu: 46 | cible: texte « Your turn: on the “Rim” pad, put the off-beat hit, the little rhythmic hook that goes round in a loop. » | geste.type: touche
    attendu: « off-beat » = contretemps (comme l'open hat) | obtenu: 4 cases pointées en syncope (pas les contretemps), mot « hit » au singulier pour 4 coups
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: tx-Tf-4
  - geste: 44 | ecran.vu: 45 | cible: texte « Your turn: on the “Hi-hat” pad, put the sixteenths, except the offbeats (the “Open hi-hat” plays there already), softer under the kick. » | geste.type: touche
    attendu: « softer under the kick » vérifié ou expliqué | obtenu: validé avec tous les coups à 100 %, la consigne de vélocité est ignorée
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
chapitres:
  - 1 | Tempo and key | hésité | gestes: 4-20 | tempo direct, tonalité et swing trouvés seulement via « I'll do it », glisser du swing raté
  - 2 | The kick and the rumble | compris | gestes: 21-32 | Fill 1/4 a validé le Rumble d'un coup
  - 3 | The clap | compris | gestes: 33-37 | appui long + « Soft » clair
  - 4 | Hi-hats and percussion | compris | gestes: 38-56 | Fill « all » a sauté les contretemps tout seul
  - 5 | The bass | bloqué | gestes: 57-69 | 1 note posée, la grille a sauté, puis siège clos par le banc
  - 6-16 | (titres non vus) | pas atteint | gestes: - | siège clos au geste 69
bravo: non | geste: - | ecran: 70
