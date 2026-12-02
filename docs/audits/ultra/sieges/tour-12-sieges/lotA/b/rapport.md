code testé : 52fb59facfa9a39285ec0bba886d76baa7e02c5b
joué par : sous-agent neuf
siege: b | profil: t12-Ab | lang: fr | device: tablet8 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « Bravo, c'est réussi ! » | ecran: 15 | tenue: oui | pourquoi: tempo mis à 96, la carte dit Bravo puis « Étape suivante »
promesse: id=P061 | texte: « Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. » | ecran: 195 | tenue: oui | pourquoi: vu après l'export M4A du chapitre 15, avec « Écouter mon morceau »
promesse: id=P020 | texte: icône ↶ « Annuler » / icône ↷ « Rétablir » | ecran: 24 | tenue: oui | pourquoi: le coup posé exprès dans la mauvaise case (#22) est parti avec ↶, et ↷ Rétablir s'est allumé
promesse: id=t12-Ab-1 | texte: « À toi : écris les 4 notes de la mesure 2. » | ecran: 92 | tenue: oui | pourquoi: carte dépliée, les notes en pointillé restent visibles au-dessus ; « Y aller » ramène toujours la cible à l'écran
oeil-neuf: q1 | ecran: 195 | image: 195 | Partager, M4A/WAV, Écouter, Mes fichiers, interrupteur, ✕ du nom, 3 gros boutons de la carte : tout ce qui a l'air touchable l'est ; « Refrain mesure 17/84 ▾ » est petit et ne fait pas bouton
oeil-neuf: q6 | ecran: 195 | image: 195 | preuve claire : coupe + « Bravo, ton morceau est fini ! » en vert ; la suite proposée : Écouter mon morceau / Recommencer / Fermer le tuto
oeil-neuf: q9 | ecran: 195 | image: 195 | rien de coupé ; la carte du tuto cache seulement le bas de l'onglet Partager (« Mes fichiers » est collé à son bord)
hesitations:
  - ecran: 5 | cherchais: le reggaeton « Facile » | regarde: la liste des styles n'affiche pas de niveau, reggaeton trouvé après 3 glissés
  - ecran: 86 | cherchais: les 5 notes en pointillé | regarde: l'image, les notes ne se repèrent qu'à l'œil, pas de nom de note dans la carte
  - ecran: 147 | cherchais: le pad « timbales » | regarde: aucun pad ne s'appelle ainsi (Tom grave, Conga, Bord de caisse…)
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : Read sur les images screen-N-grille.png du siège ; Bash pour filtrer la sortie du banc (fichier brouillon dans /tmp) et lire journal.txt / screen-N.txt du siège pour retrouver les numéros de geste
  - geste: 191 | attente: 13 | vu: export du morceau (le banc dit que taille et durée de l'export ne sont pas représentatives)
defauts:
  - geste: 152 | ecran.vu: 151 | cible: icône « À toi : dernière mesure, pad des timbales : touche 3 cases à la suite juste avant le dernier temps. Lire » ⌃ @ 450,1209 | geste.type: touche
    attendu: 3 cases juste avant le 4e temps (pas 10, 11, 12) valident l'étape | obtenu: rien ; seule la suite pas 11, 12, 13 (le 4e temps compris) valide, trouvée au 4e essai (#170)
    symptome: texte-faux
    gravite: contourne-en-18-gestes | revu: oui: ecran 170 | banc?: non | promesse: -
  - geste: 149 | ecran.vu: 150 | cible: bouton (œil) «  Montre-moi » @ 667,1128 | geste.type: touche
    attendu: la démo pose les 3 cases demandées | obtenu: la démo pose 4 coups (pas 11 à 14), pas 3
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 146 | ecran.vu: 147 | cible: bouton ⊕ «   Aller dans la partie « Pré-refrain » » @ 450,1044 | geste.type: touche
    attendu: comme aux autres étapes, les cases à toucher en pointillé | obtenu: pad Bord de caisse, mesure 4, aucune case en pointillé, aucune ligne « Encore N cases »
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 168 | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 31 | cible: bouton «   Passer à 2 mesures » | geste.type: touche
    attendu: une seule consigne | obtenu: la grille dit « Caisse · Encore 4 cases en pointillé ici » pendant que la carte dit « touche « Passer à 2 mesures » »
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 10 | cible: « Télécharger le kit Reggaeton (2 Mo) » | geste.type: touche
    attendu: un message « kit téléchargé » | obtenu: aucun message ; le kit passe en « Kit : Reggaeton » et le pad devient « Grosse caisse 1 » sans rien dire
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 42 | ecran.vu: 43 | cible: texte « Mesure » [coupé] @ 79,224 | geste.type: touche
    attendu: la ligne « Mesure ◀ 1 2 ▶ Suivre » entière | obtenu: coupée en haut sous « Partie : A » ; j'ai dû passer par « Mesure 2 · 4 cases → »
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 53 | ecran.vu: 53 | cible: texte « tout » | geste.type: touche
    attendu: un bouton « Remplir tout » | obtenu: « Remplir » et « tout » sont deux textes séparés ; « tout » ne ressemble pas à un bouton
    symptome: sans-nom
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: texte « Tonalité du morceau » | geste.type: touche
    attendu: la consigne du tuto reste lisible | obtenu: la feuille Tonalité couvre la carte ; on ne lit que « touche les deux boutons entourés »
    symptome: cache
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 130 | ecran.vu: 131 | cible: texte « À toi : sous « Ajouter », touche dans l'ordre : Intro, Couplet, Pré-refrain, Refrain, Post-refrain, Couplet, Pré-refrain, Refrain, Pont, Refrain, et Intro pour finir. » | geste.type: touche
    attendu: le même plan qu'au chapitre 9 (qui finit par « Fin ») | obtenu: la consigne finit par « Intro »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 61 | ecran.vu: 62 | cible: icône ↶ @ 527,42 | geste.type: touche
    attendu: ↶ Annuler au même endroit qu'à l'onglet Rythme (barre du bas) | obtenu: à l'onglet Clavier la barre du bas disparaît, ↶ passe en haut
    symptome: perdu
    gravite: finition | revu: non | banc?: non | promesse: P020
mots-faux:
  - ecran: 147 | vu: timbales | attendu: Bord de caisse
