code testé : 40329fc8d7c6ddc78db8f6c20d21ae7312c3146e
joué par : sous-agent neuf
siege: e | profil: t02213-Ve | lang: de | device: tablet8 | font: 130 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=t02213-Ve-1 | texte: Willkommen … Bravo sans impasse | ecran: 246 | tenue: non | pourquoi: chap. 5 étape 3/4 (copier la basse) impossible, Teilen jamais coché : « Fast fertig! », pas de Bravo
promesse: id=t02213-Ve-2 | texte: l'élément montré n'est jamais caché par le panneau | ecran: 218 | tenue: non | pourquoi: chap. 13 étape 2, la zone de dessin de la courbe est sous le panneau (aussi écran 9, 44)
promesse: id=t02213-Ve-3 | texte: une étape se valide dès que le geste est fait, et seulement s'il est juste | ecran: 113 | tenue: non | pourquoi: chap. 6, validé après 4 notes sur 6 cases ; ailleurs juste (mauvaise case refusée, courbe validée)
promesse: id=t02213-Ve-4 | texte: après l'export, « Partager » ouvre le partage et l'étape se coche | ecran: 239 | tenue: non | pourquoi: 3 essais (#237, #240, #265) : export fini, aucun choix d'appli, étape 16/2 jamais cochée
oeil-neuf (écran 267) : q1 je sais où je suis : oui, éditeur Bass, Teil D · Drop, panneau tuto chap. 16 | q6 rien de coupé ni caché : non, l'en-tête dit « Intro Takt 1/128 » alors qu'on est dans le Drop, le panneau couvre la moitié du piano-roll | q9 je sais quoi faire ensuite : non, j'ai touché « Teilen » 3 fois, rien ne dit pourquoi l'étape n'est pas faite
hesitations:
  - ecran: 246 | cherchais: pourquoi « Fast fertig, noch 6 Schritte » | regarde: les étapes texte passées par « Weiter » au lieu de « Verstanden » comptent comme non faites
abandon: ecran 267 | parce que l'étape Teilen ne se coche jamais et le chap. 5 étape 3 est impossible
incidents-banc:
  - geste: - | attente: 0 | vu: erreurs de ma part : un `ls` du siège, un /tmp/x écrit puis supprimé ; #210 « touche 762,1437 » mal écrit, refusé
defauts:
  - geste: #95 | ecran.vu: 97 | cible: « Auf die nächsten Takte kopieren » | geste.type: touche
    attendu: la basse copiée sur 4 mesures, mesure 4 éditable | obtenu: le rôle reste « Bass · Takt 1/1 » (#95, #96, #100, #101, #258, #259) ; Zeig's mir montre 1/8 puis revient
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 260 | banc?: non | promesse: t02213-Ve-1
  - geste: #237 | ecran.vu: 239 | cible: «   Teilen » | geste.type: touche
    attendu: le choix d'appli s'ouvre, l'étape 16 2/2 se coche | obtenu: export M4A fini (« Bereit zum Teilen »), aucun choix d'appli, étape pas cochée (refait #240, #265)
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 267 | banc?: fichier | promesse: t02213-Ve-4
  - geste: #217 | ecran.vu: 218 | cible: « Pro Teil » | geste.type: touche
    attendu: la zone de dessin de la courbe visible | obtenu: la grille commence sous le panneau tuto (y 1032), il faut défiler pour la trouver
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 219 | banc?: non | promesse: t02213-Ve-2
  - geste: #112 | ecran.vu: 113 | cible: case pointillée du Stab (6 cases) | geste.type: touche
    attendu: validation quand les 2 accords de Fa mineur sont complets | obtenu: « Geschafft » après 4 notes
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: t02213-Ve-3
  - geste: #102 | ecran.vu: 104 | cible: « Weiter » | geste.type: touche
    attendu: Weiter refuse ou dit clairement que l'étape restera à faire | obtenu: 1er Weiter « noch nicht erledigt », 2e Weiter saute ; même chose pour les étapes texte (9/1, 14/2, 14/3, 16/1) : on ne l'apprend qu'à la fin (« noch 6 Schritte »)
    symptome: incompris | gravite: contourne-en-6-gestes | revu: oui: ecran 246 | banc?: non | promesse: t02213-Ve-1
  - geste: #213 | ecran.vu: 214 | cible: « Intro Takt 1/128 » | geste.type: touche
    attendu: l'en-tête suit le teil ouvert (D · Drop) | obtenu: reste « Intro Takt 1/128 » partout (écrans 197, 214, 267)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 267 | banc?: non | promesse: -
  - geste: #229 | ecran.vu: 230 | cible: « Laut wie im Club (−8 LUFS), gemessen an der lautesten Stelle. » | geste.type: touche
    attendu: un terme juste (LUFS intégrés, comme affiché écran 256 « −8,0 LUFS integriert ») | obtenu: « an der lautesten Stelle » contredit « integriert »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 256 | banc?: non | promesse: -
  - geste: #106 | ecran.vu: 107 | cible: « Dreh den Cutoff um mindestens 15 auf » | geste.type: glisse
    attendu: une unité ; mêmes unités partout | obtenu: basse en Hz (265 Hz → 1,3 kHz), lead sans unité (« 60 ») ; aucun « Kapitel geschafft » à la fin des chap. 5 et 14
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 1 | vu: warten auf deine | attendu: warten auf dich
chapitres:
  1 | Tempo und Tonart | compris | gestes: 1-20 | phrygien appelé « accord »
  2 | Die Kick und das Grollen | compris | gestes: 21-38 | mauvaise case bien refusée
  3 | Der Clap | compris | gestes: 39-43 | popup « Schlag 16 » sur le panneau
  4 | Hi-Hats und Percussion | compris | gestes: 44-80 | « Dein Ergebnis anhören » disparaît pendant la lecture
  5 | Der Bass | bloqué | gestes: 81-107 | copie sur 4 mesures impossible, reste 3/4 (rejoué 255-261)
  6 | Der Stab | compris | gestes: 108-125 | validé trop tôt
  7 | Das Riff | compris | gestes: 126-144 | guide « Hier tippen » clair
  8 | Dein erster Teil | compris | gestes: 145-151 | renommage par le bouton
  9 | Die Teile verstehen | hésité | gestes: 152-170 | étape 1 texte non comptée, finie à 253
  10 | Bau deine Teile | compris | gestes: 171-184 | boutons de création efficaces
  11 | Ordne deine Teile | compris | gestes: 185-195 | « Empfohlene Längen » utile
  12 | Die Übergänge | compris | gestes: 196-207 | roll ×4 ok
  13 | Die Effekte | compris | gestes: 208-220 | zone de courbe sous le panneau
  14 | Der Mix | hésité | gestes: 221-227 | étapes texte finies à 248-250
  15 | Das Mastering | compris | gestes: 228-229 | LUFS « lauteste Stelle » faux
  16 | Teile deinen Track | bloqué | gestes: 230-265 | 3 Teilen, aucun partage, jamais coché
bravo: non | geste: 266 | ecran: 267
