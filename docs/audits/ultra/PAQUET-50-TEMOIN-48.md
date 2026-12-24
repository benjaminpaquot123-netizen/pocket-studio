# Siège témoin du lot 48 (Acid house, sans le lot) : rapport tel quel

Pas un siège de contrôle : il sert seulement à dater les trois graves de `c48/b`.

```
code testé : 2d6182eefff772f92553da15f304d4ca3cf4e486
joué par : sous-agent neuf

siege: controle/c48t/b | profil: débutant | lang: fr | device: téléphone (588x1278) | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 non (étape 2/3 jamais validée, passée outre), chap3 oui (écran 89), bravo non (écran 134 : « Presque fini ! », il reste l'étape du tempo) | verdict du banc : partielle, 25 étapes, 8 chapitres entiers sur 9, sans Bravo
promesse: id=p1 | texte: « Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera. » | ecran: 32 | tenue: oui | pourquoi: écran 134, « Il te reste 1 étape. Touche-la pour y aller », et le bouton y mène
promesse: id=p2 | texte: « « Montre-moi » y écrit la ligne : regarde ses 13 notes se poser. » | ecran: 39 | tenue: non | pourquoi: essayé deux fois (écrans 43 et 49), aucune des 13 notes posée
promesse: id=p3 | texte: « « Y aller » ouvre la fiche Tempo. » | ecran: 136 | tenue: oui | pourquoi: écran 140, la fiche Tempo s'ouvre
promesse: id=p4 | texte: « Ensuite, choisis l'appli pour l'envoyer. » | ecran: 130 | tenue: oui | pourquoi: écran 131, liste WhatsApp, Messages, Gmail, Drive, Files
hesitations:
  - ecran: 8 | cherchais: ce qu'il fallait faire, le tempo étant déjà à 120 | regarde: le volet du tuto, la fiche Tempo, « Montre-moi »
  - ecran: 49 | cherchais: comment corriger la ligne 303 ; rien ne dit de toucher les cases au contour jaune | regarde: la grille, puis essayé au hasard
  - ecran: 45 | cherchais: le sens de « À revoir : notes : 13 » (lu d'abord comme « il faut 13 notes ») | regarde: le bandeau du tuto
abandon: ecran 143 | parce que l'étape du tempo ne se valide par aucun moyen essayé ; tout le reste du tuto est fait (environ 143 gestes sur 250)
incidents-banc:
  - geste: 0 | attente: 0 | vu: aucun gel ni mauvais siège ; outils hors human-act.py : cat de la fiche, lecture de mes captures 1, 14, 43, 49, 55, 95, écriture de ce rapport
  - geste: 14 | attente: 0 | vu: écart de ma part : pour 3 ou 4 captures (écrans 14, 43, 49, 55), « regarde image » et la lecture de l'image demandés dans la même réponse ; aucun geste enchaîné
  - geste: 0 | attente: 0 | vu: le numéro #N n'est pas affiché ; les « geste » ci-dessous valent « écran moins 1 », à une unité près ; les écrans d'avant le 118 viennent de mes notes résumées en cours de route
defauts:
  - geste: 7 | ecran.vu: 8 | cible: bouton « 120 » [sélectionné] @ 250,678 | geste.type: touche
    attendu: tempo à 120, donc étape « règle le tempo sur 120 BPM » réussie | obtenu: jamais validée : 120 touché, − puis 120, 1-2-0 et OK, 140 puis 120, « Montre-moi », et en fin de tuto 120, « Écouter l'exemple », + puis − ; le « Bravo » est donc hors d'atteinte
    symptome: rien | gravite: mission-impossible | revu: oui: ecrans 12, 24, 30, 136, 143 | banc?: non | promesse: -
  - geste: 42 | ecran.vu: 43 | cible: bouton (œil) «  Montre-moi » | geste.type: touche
    attendu: les 13 notes de la 303 se posent sous mes yeux | obtenu: aucune note posée, au 2e essai « Voilà ! À toi maintenant. » mais toujours 13 notes à revoir ; 13 cases touchées une par une
    symptome: rien | gravite: contourne-en-20-gestes | revu: oui: ecran 49 | banc?: non | promesse: p2
  - geste: 25 | ecran.vu: 26 | cible: icône « Suivant  » → @ 493,978 | geste.type: touche
    attendu: passer, ou une vraie raison | obtenu: « Sans ça, ton morceau reste trop lent pour danser. » alors que le tempo est à 120, celui demandé
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 124 | ecran.vu: 125 | cible: texte « • Break : un moment plus calme, le kick et la basse se taisent. » @ 294,723 | geste.type: touche
    attendu: une définition qui colle à l'exemple | obtenu: l'écran fait écouter la 303, « une petite machine à basse », pendant ce Break ; le Break créé contient aussi Acid 303 (écran 112)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 126 | banc?: non | promesse: -
  - geste: 131 | ecran.vu: 132 | cible: texte « Niveau : assez doux » @ 128,637 | geste.type: touche
    attendu: le même avis qu'avant l'envoi | obtenu: écran 129 disait « Volume : −13,1, comme la musique en streaming » ; je ne sais plus si c'est assez fort
    symptome: incompris | gravite: finition | revu: non | banc?: moteur | promesse: -
  - geste: 124 | ecran.vu: 125 | cible: texte « • 303 : une petite machine à basse, son son qui couine et grogne fait l'acid. » @ 294,780 | geste.type: touche
    attendu: une phrase simple | obtenu: « son son » se lit comme une faute ; la phrase « 909, 808, 707, 303… » revient aux ch. 2, 3, 5 et 8 ; « filtre » jamais expliqué
    symptome: incompris | gravite: finition | revu: oui: ecran 126 | banc?: non | promesse: -
  - geste: 88 | ecran.vu: 89 | cible: icône « Suivant  » → @ 493,978 | geste.type: touche
    attendu: « Bravo, chapitre fini ! » comme aux ch. 2, 4, 6 et 7 | obtenu: seulement « Fait » en haut, aux ch. 3, 5 et 8
    symptome: rien | gravite: finition | revu: oui: ecrans 106, 127 | banc?: non | promesse: -
mots-faux:
  - ecran: 90 | vu: « Drop » sans explication (elle vient au ch. 5, écran 98) | attendu: l'explication dès le ch. 4
defauts-avant: (aucun donné)

chapitres :
1. La vitesse et la couleur du morceau : bloqué à l'étape 2/3 (tempo déjà à 120, jamais validé), passé outre ; exemple et tonalité compris.
2. La 303 d'abord : hésitation, « Montre-moi » n'écrit pas les notes ; fini en touchant les 13 cases jaunes.
3. La boîte à rythmes : compris, le plus clair (« Encore N cases en pointillé ici ») ; « Rim » pas expliqué.
4. Ta première partie : le Drop : compris, un seul toucher ; mot « Drop » inconnu à ce moment.
5. Comprendre les parties : compris, cinq écoutes, textes un peu répétés.
6. Construis tes parties : compris, un toucher par partie, le message dit ce qu'il y a dedans.
7. Range tes parties : compris, « Encore : Drop, Break, Drop, Fin. » guide très bien ; durées données en un toucher.
8. Les boutons qui tournent : compris, mais une seule écoute : je n'ai tourné aucun bouton malgré le titre.
9. Exporte ton morceau : compris, fichier fait et « envoyé » (simulé) ; pas de « Bravo » à cause du ch. 1.
```

## Écran 45, juste après « Écris-moi une ligne »

```
Écran 45 (588x1278)
icône (dossier ouvert) ✓ « Mon projet 1 Sauvegardé » @ 163,42
bouton « Simple » @ 368,42
icône ● @ 456,42
bouton ▶ « cette partie » @ 535,42
bouton « 120  Tempo » @ 83,114
bouton « ? » @ 543,114
onglet « Acid 303 Boucle acide » [sélectionné] @ 103,183
bouton + «  Piste » @ 281,183
icône « Partie : A » ▾ @ 82,258
titre « LIGNE DE BASSE · BASE LA » @ 226,339
bouton « ? » @ 388,339
bouton « Do Ré Mi » @ 476,397
bouton « 1 mesure » [sélectionné] @ 209,481
bouton « 2 » @ 324,481
bouton « 3 » @ 405,481
bouton « 4 » @ 486,481
texte « Longueur » @ 86,481
bouton « 8 » @ 78,553
bouton « La » @ 70,641
bouton « La » @ 133,641
bouton « La!⌒ » @ 197,642
bouton « La↓ » @ 261,642
bouton « – » @ 325,642
bouton « La↓ » @ 389,642
bouton « La » @ 453,642
bouton « La↓ » @ 517,642
bouton « La » @ 70,736
bouton « La » @ 133,736
bouton « La » @ 197,737
bouton « La!⌒ » @ 261,737
bouton « La » @ 325,737
bouton « – » @ 389,737
bouton « La ⌒ » @ 453,737
bouton « La↓ » @ 517,737
texte « Touche une case pour la changer. Couleur pleine = plus fort, ⌒ = la note glisse vers la suivante, – = silence. » [coupé] @ 294,811
icône (liste) « Chapitres » @ 444,879
texte « La 303 d'abord Chapitre 2/9 · Étape 2/2 · Facile » @ 207,879
icône ⌃ @ 531,879
texte « Ta ligne 303 n'est pas encore celle demandée. À revoir : notes : 13, accents : 5, slides : 4. » @ 294,978
icône (doigt qui touche) «  Je le fais » @ 485,978
icône ↶ « Annuler » @ 69,1062
image ↷ @ 175,1052
bouton ▶ « le morceau » @ 288,1062
texte « 120 Tempo » @ 407,1062
icône ⋮ « Plus » @ 519,1062
onglet (lignes et note) « Mon morceau » @ 54,1158
onglet (quatre carrés) « Rythme » @ 174,1158
onglet (touches de piano) « Clavier » [sélectionné] @ 294,1158
onglet (curseurs) « Mix » @ 414,1158
onglet (trois points reliés) « Partager » @ 534,1158
texte « ●  REC » @ 360,1248
texte « ✎  Noter » @ 456,1248
texte « ⋯ » @ 540,1248
texte « Mode retours » @ 162,1248
```
