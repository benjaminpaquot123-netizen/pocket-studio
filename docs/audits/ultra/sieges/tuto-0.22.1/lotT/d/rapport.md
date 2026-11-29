code testé : 88806cfecb4fbeb361e1feeb5878bb8a3c13830d
joué par : sous-agent neuf
siege: d | profil: tx-Td | lang: fr | device: phone411 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=tx-Td-1 | texte: Du Bienvenue au Bravo sans impasse | ecran: 225 | tenue: oui | pourquoi: Bravo atteint en 213 gestes, aucune impasse (des détours seulement)
promesse: id=tx-Td-2 | texte: mots techniques justes | ecran: 8 | tenue: non | pourquoi: phrygien décrit comme « un seul accord mineur », Sol♭ dans le texte mais Fa♯ dans la grille, crash appelé « Cymbale (la ride) »
promesse: id=tx-Td-3 | texte: chaque étape se valide dès le geste demandé, sans geste en trop | ecran: 11 | tenue: non | pourquoi: un « Étape suivante » en plus après chaque réussite ; curseur Envoi réverbe et faders qui ne suivent pas les petits glissés
promesse: id=tx-Td-4 | texte: jamais refaire une étape déjà réussie | ecran: 60 | tenue: non | pourquoi: ch5, après « Copier », la mesure 4 oblige à replacer 6 notes déjà posées en mesure 1
oeil-neuf: q1 | ecran: 225 | image: 225 | on voit tout de suite le Bravo, le trophée et « Écouter mon morceau » ; clair
oeil-neuf: q6 | ecran: 225 | image: 225 | en haut, le titre « Avancé » est coupé sous la barre du tempo ; le bouton « Partager » gris a l'air désactivé alors qu'il marche
hesitations:
  - ecran: 76 | cherchais: la Coupure de la basse | regarde: « Régler le son de la piste ↓ » m'a posé sur INSTRUMENT ; passé par « Je le fais »
  - ecran: 165 | cherchais: le bouton « + part » suivant | regarde: la liste « Ajouter : » remonte en haut après chaque ajout
  - ecran: 192 | cherchais: comment monter Envoi réverbe | regarde: deux glissés sans effet, une touche à l'endroit a marché
abandon: jamais
incidents-banc:
  - geste: ~190 | attente: le curseur Envoi réverbe suit le glissé à y 1182 | vu: rien ne bouge ; l'image le montre vers y 1166 (décalage texte/image possible)
defauts:
  - geste: #6 | ecran.vu: 6 | cible: « Exemple passé sans l'écouter » | geste.type: touche
    attendu: pas de reproche, l'exemple jouait | obtenu: message affiché, encore visible à côté de « Bravo, c'est réussi ! » (écran 11) | symptome: faux reproche | gravite: finition | revu: oui | banc?: non | promesse: tx-Td-3
  - geste: #10 | ecran.vu: 11 | cible: « Étape suivante » | geste.type: touche
    attendu: l'étape réussie passe seule | obtenu: une touche de plus à chaque étape, tout le tuto | symptome: geste en trop | gravite: contourne-en-1-gestes | revu: oui | banc?: non | promesse: tx-Td-3
  - geste: #55 | ecran.vu: 60 | cible: « Copier » | geste.type: touche
    attendu: mesure 4 = copie de la 1 sauf la fin | obtenu: 6 notes à replacer à la main + Fa aigu hors écran | symptome: refaire du déjà fait | gravite: contourne-en-8-gestes | revu: oui | banc?: non | promesse: tx-Td-4
  - geste: #68 | ecran.vu: 76 | cible: « Régler le son de la piste ↓ » | geste.type: touche
    attendu: arriver sur Coupure | obtenu: arrive sur INSTRUMENT | symptome: mauvaise cible | gravite: contourne-en-1-gestes | revu: oui | banc?: non | promesse: tx-Td-3
  - geste: #100 | ecran.vu: 114 | cible: piste « Lead filtré » (Mélodie) | geste.type: touche
    attendu: carte de l'instrument du lead | obtenu: « Charley / Charley analogique » | symptome: mauvais instrument affiché | gravite: finition | revu: oui | banc?: non | promesse: tx-Td-2
  - geste: #150 | ecran.vu: 165 | cible: « + part » (liste Ajouter :) | geste.type: touche
    attendu: la liste reste en place | obtenu: retour en haut, 2 mauvaises parties ajoutées, Annuler ×2 | symptome: cible qui bouge | gravite: contourne-en-6-gestes | revu: oui | banc?: possible | promesse: tx-Td-3
  - geste: #182 | ecran.vu: 193 | cible: curseur « Envoi réverbe » | geste.type: glisse
    attendu: le curseur suit | obtenu: rien, une touche marche | symptome: glissé ignoré | gravite: contourne-en-3-gestes | revu: oui | banc?: possible | promesse: tx-Td-3
  - geste: #200 | ecran.vu: 205 | cible: faders Accords / Mélodie | geste.type: glisse
    attendu: −2 dB à la main | obtenu: glissés < 20 px ignorés, −4,7 puis −1,8 | symptome: réglage fin difficile | gravite: contourne-en-4-gestes | revu: oui | banc?: possible | promesse: tx-Td-3
  - geste: #20 | ecran.vu: 20 | cible: « Télécharger le kit Techno / Plus tard » | geste.type: touche
    attendu: une seule fois | obtenu: revient à chaque étape jusqu'à « Plus tard » | symptome: carte insistante | gravite: finition | revu: oui | banc?: non | promesse: tx-Td-3
  - geste: #40 | ecran.vu: 45 | cible: étape charleys « plus doux sous le kick » | geste.type: touche
    attendu: l'étape vérifie la vélocité | obtenu: passe avec tout à 100 % | symptome: consigne non vérifiée | gravite: finition | revu: oui | banc?: non | promesse: tx-Td-2
mots-faux:
  - ecran: 8 | vu: phrygien = « un seul accord mineur qui monte parfois d'un demi-ton » | attendu: un mode (gamme), pas un accord ; ecran: 8 | vu: Sol♭ (texte) vs Fa♯ (grille) | attendu: le même nom partout
  - ecran: 184 | vu: « Cymbale (la ride) » pour le crash du début du Drop | attendu: crash
  - ecran: 218 | vu: « « aucun solo oublié » : aucune piste n'est restée en solo… » | attendu: phrase entière, sans bout collé
chapitres:
  - 1 | Le tempo et la tonalité | compris | gestes: 1-14 | faux reproche « exemple passé », mots modaux faux
  - 2 | Le kick et le grondement | compris | gestes: 15-25 | carte kit insistante
  - 3 | Le clap | compris | gestes: 26-31 | Bravo du chapitre
  - 4 | Charleys et percussions | compris | gestes: 32-46 | « plus doux » non vérifié
  - 5 | La basse | hésité | gestes: 47-72 | notes à replacer, flèche vers INSTRUMENT
  - 6 | Le stab (accords) | compris | gestes: 73-86 | compteur de notes hors écran
  - 7 | Le riff | compris | gestes: 87-106 | rythme pas dit, notes guides le sauvent
  - 8 | Ta première partie : le Groove | compris | gestes: 107-116 | renommer OK
  - 9 | Comprendre les parties | compris | gestes: 117-132 | 7 étapes d'écoute, beaucoup de touches
  - 10 | Construis tes parties | compris | gestes: 133-145 | boutons en 1 geste
  - 11 | Range tes parties | compris | gestes: 146-164 | liste qui remonte
  - 12 | Les transitions | compris | gestes: 165-174 | ride/crash
  - 13 | Les effets | compris | gestes: 175-189 | curseur réverbe rétif
  - 14 | Le mix | compris | gestes: 190-200 | faders peu sensibles
  - 15 | Le mastering | compris | gestes: 201-204 | Club −8 LUFS, définitions simplifiées
  - 16 | Partage ton morceau | compris | gestes: 205-213 | texte d'étape avec un bout collé
bravo: oui | geste: 213 | ecran: 225
