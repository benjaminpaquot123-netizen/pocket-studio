code testé : 5e6dcaa331f8a71e40bdcd3e30b28598e28fec0f
joué par : sous-agent neuf
siege: c | profil: t02212-Uc grand-pere-74-police200 | lang: fr | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02212-Uc-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 219 | tenue: oui | pourquoi: « Tuto fini : bravo ! » vu à l'écran 219 ; une seule impasse (chap. 3), levée par « Montre-moi »
promesse: id=t02212-Uc-2 | texte: À 200 %, le texte du tuto est lisible en entier et l'élément montré est à l'écran | ecran: 103 | tenue: non | pourquoi: presque chaque consigne est coupée (« Lire la suite », « Encore 1 note en pointi… ») ; le « plus haut ↑ » invisible (103) ; la carte et la courbe d'énergie cachées sous la carte du tuto (159)
promesse: id=t02212-Uc-3 | texte: Chaque étape dit clairement quoi toucher, sans mot de musicien non expliqué | ecran: 46 | tenue: non | pourquoi: « mets en Doux » sans dire « appui long » ; BPM, kick, Fa phrygien, contretemps, Plaits, mes., −8, −∞ jamais expliqués
promesse: id=t02212-Uc-4 | texte: Chaque étape se valide quand je fais le geste demandé | ecran: 92 | tenue: oui | pourquoi: chaque geste fait a validé ; mais l'étape basse a validé avec 5 notes fausses en plus, sans les signaler
oeil-neuf: q1 | ecran: 219 | image: 219 | je comprends que le tuto est fini (coupe + « Tuto fini : bravo ! ») et que je peux partager mon morceau
oeil-neuf: q6 | ecran: 219 | image: 219 | l'étiquette « Nom du morceau (et du projet) » chevauche le cadre et « Mon morceau » est coupé en bas
oeil-neuf: q9 | ecran: 219 | image: 219 | « mes. 1/128 » en haut ne me dit rien ; « Mode retours » en bas non plus
hesitations:
  - ecran: 46 | cherchais: comment mettre le coup en « Doux » | regarde: la phrase coupée, puis « Montre-moi »
abandon: jamais
incidents-banc:
  - geste: 0 et 115-116 | attente: 0 s | vu: un `ls`/`cat` du dossier tuto-0.22.1-2 au départ (brief, consignes) ; deux gestes mal écrits par moi (« touche 195,714 »), rien fait
defauts:
  - geste: #46 | ecran.vu: 46 | cible: À toi : mets en « Doux » ce dernier coup | geste.type: touche
    attendu: la consigne dit « appui long » | obtenu: le toucher efface le coup ; « Appui long » caché dans le texte coupé
    symptome: sans-aide | gravite: contourne-en-4-gestes | revu: oui: ecran 49 | banc?: non | promesse: t02212-Uc-3
  - geste: #82 | ecran.vu: 82 | cible: Basse · mesure 1/8 Encore … notes en pointillé | geste.type: touche
    attendu: la grille reste en place | obtenu: la grille saute (y≈647 puis ≈730), mes touches posent 5 notes fausses
    symptome: perdu | gravite: contourne-en-6-gestes | revu: oui: ecran 87 | banc?: non | promesse: t02212-Uc-4
  - geste: #92 | ecran.vu: 92 | cible: Réussi Étape suivante | geste.type: touche
    attendu: les notes fausses barrées « en trop » | obtenu: étape validée avec 5 notes fausses, rien de signalé
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: t02212-Uc-4
  - geste: #103 | ecran.vu: 103 | cible: Encore 1 note en pointillé, plus haut ↑ | geste.type: regarde
    attendu: lire « plus haut ↑ » | obtenu: coupé en « Encore 1 note en pointi… », trouvé au hasard
    symptome: texte-coupe | gravite: contourne-en-2-gestes | revu: oui: ecran 126 | banc?: non | promesse: t02212-Uc-2
  - geste: #159 | ecran.vu: 159 | cible: Regarde la carte : chaque case est une partie | geste.type: regarde
    attendu: voir la carte et la courbe d'énergie | obtenu: la carte du tuto couvre tout l'écran, rien à regarder
    symptome: cache | gravite: finition | revu: oui: ecran 144 | banc?: non | promesse: t02212-Uc-2
  - geste: #177 | ecran.vu: 180 | cible: + C · Intro 2 | geste.type: touche
    attendu: la liste « Ajouter » reste sous le doigt | obtenu: après chaque ajout la liste redescend sous la carte, il faut glisser 1 à 2 fois
    symptome: hors-pouce | gravite: contourne-en-7-gestes | revu: oui: ecran 190 | banc?: non | promesse: -
  - geste: #209 | ecran.vu: 209 | cible: À toi : dans l'onglet … | geste.type: regarde
    attendu: la consigne lisible | obtenu: une seule ligne visible ; textes coupés à presque chaque étape (17, 103, 136, 141, 202 « Bravo, chapit… ») ; « RéussiÉtape » collés (13)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 210 | banc?: non | promesse: t02212-Uc-2
  - geste: #3 | ecran.vu: 15 | cible: Fa phrygien | geste.type: regarde
    attendu: des mots simples | obtenu: BPM, kick, Fa phrygien, contretemps, Plaits, mes., FX/D 45/G 30, −8/−∞/+4 sans explication
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: t02212-Uc-3
  - geste: #4 | ecran.vu: 4 | cible: Télécharger le kit Techno (4 Mo) / Plus tard | geste.type: regarde
    attendu: la carte s'en va après « Plus tard » | obtenu: elle revient à chaque étape et mange la place ; tempo à 120 alors que « Techno 132 »
    symptome: cache | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: -
mots-faux: « Exemple passé sans l'écouter » (122) alors que je l'avais lancé ; « Écouter ton résultat » / « Écouter mon morceau » ; compteur « Encore 2 notes » pour 3 notes (123) et « Encore 3 » pour 4 (129) ; « kick » puis « Grosse caisse studio »
chapitres:
  - 1 | La vitesse et la couleur du morceau | hésité | gestes: 4-18 | texte coupé, Fa phrygien, tempo 120 au lieu de 132
  - 2 | Le kick et le grondement | compris | gestes: 19-37 | « kick » pas expliqué, en-tête coupé
  - 3 | Le clap | bloqué | gestes: 38-56 | « Doux » sans « appui long » ; fini grâce à « Montre-moi »
  - 4 | Les charleys | compris | gestes: 57-73 | contretemps, charleys pas expliqués
  - 5 | La basse | hésité | gestes: 74-106 | grille qui saute, notes fausses acceptées, « plus haut » coupé
  - 6 | Le stab (un accord court) | compris | gestes: 107-119 | 2 gestes mal écrits par moi
  - 7 | Le riff | compris | gestes: 120-135 | compteur de notes faux d'une unité
  - 8 | Ta première partie : le Groove | compris | gestes: 136-142 | pas de « Chapitre 8/15 » visible
  - 9 | Comprendre les parties | hésité | gestes: 143-160 | la carte à regarder est cachée
  - 10 | Construis tes parties | compris | gestes: 161-174 | simple, un bouton par étape
  - 11 | Range tes parties | hésité | gestes: 175-193 | liste qui redescend à chaque ajout
  - 12 | Les transitions | compris | gestes: 194-202 | « Bravo, chapit… » coupé
  - 13 | Les effets | compris | gestes: 203-208 | pas d'écran « chapitre fini »
  - 14 | Le mix : les volumes | compris | gestes: 209-213 | consigne réduite à une ligne ; −8 pas expliqué
  - 15 | Partage ton morceau | compris | gestes: 214-219 | export et partage OK
bravo: oui | geste: 218 | ecran: 219
