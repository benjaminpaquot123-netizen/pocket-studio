code testé : 6dff00539c6acd581bf595ee734402040999597f
joué par : sous-agent neuf
siege: a | profil: debutant-complet | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto « Detroit » en entier jusqu'à « Bravo » : réussie (écran 160 ; mesures.json : reussie, 13 chapitres sur 13) | buts: aucun id au brief
hesitations:
  - ecran: 23 | cherchais: comment faire « un coup fort, un coup doux » | regarde: la carte ; l'explication ne vient qu'après les 12 cases (29)
  - ecran: 150 | cherchais: quoi faire, Mélodie déjà baissée et toujours demandée | regarde: la carte, « Lire », puis « Y aller »
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 60 | vu: « le banc démarre encore » au premier regarde, puis écran 1
  - geste: 60 | attente: 0 | vu: « Plafond d'images atteint » (aussi 66) : écrans lus en texte
  - geste: 60 | attente: 0 | vu: ÉCART : plusieurs commandes (une par geste) envoyées d'un coup dans des séries évidentes (cases, tempo, pointillés 60-86, 101-110, 116-125, 130-133, 138-143, 180-182, 190-192) : geste suivant parti sans avoir lu l'écran d'avant
  - geste: 5 | attente: 0 | vu: ÉCART : sorties souvent filtrées (haut, lignes du clavier ou bas omis), donc beaucoup d'écrans non lus en entier (5-7, 26-50 en partie, 60-192 en grande partie)
defauts:
  - geste: #149 | ecran.vu: 150 | cible: Glisse vers le bas le curseur entouré : « Mélodie ». Lire | geste.type: glisse
    attendu: une fois Mélodie baissée (−5), la carte passe à « Accords » | obtenu: elle redemande « Mélodie » (150, 151, 152) ; « Accords » seulement après un nouveau « Y aller » (153) ; baisser Accords sans cela n'a pas été essayé
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #98 | ecran.vu: 99 | cible: Écouter ton résultat | geste.type: touche
    attendu: entendre l'Intro 2 (puis la Fin « sans la basse », #110) | obtenu: toute la boucle Groove joue et l'étape est validée quand même
    symptome: incompris | gravite: finition | revu: oui: ecran 111 | banc?: non | promesse: -
  - geste: #137 | ecran.vu: 140 | cible: À toi : à la fin du Break, efface les coups du dernier temps | geste.type: touche
    attendu: un silence à la fin du Break seulement | obtenu: motif « Longueur 1 mesure » dans un Break de 16 mesures : à l'écran, le trou vaut pour chaque mesure (déduit de l'écran, pas écouté)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #56 | ecran.vu: 57 | cible: Écouter mon morceau | geste.type: touche
    attendu: le bouton lisible en entier | obtenu: « Écouter mon morc… »
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 73 | banc?: non | promesse: -
  - geste: #173 | ecran.vu: 174 | cible: 2 (numéro de mesure) | geste.type: touche
    attendu: voir Copier, Dupliquer, Supprimer après avoir choisi une mesure sous « Tout voir » | obtenu: ils sont au-dessus de l'écran, il faut remonter ; ensuite « Dupliquer » est à demi effacé (178)
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
defauts-avant:
  - V2-121 | corrigé | ecran: 171 | 1/2 choisi sur Basse (170) ; sur Mélodie, où je n'avais rien choisi, 1/8 est allumé
  - V2-131 | corrigé | ecran: 192 | Accords : les notes sont là au retour ; aussi Mélodie (162, 188). Réserve : pendant le tuto, carte ouverte, aucune note visible à l'écran 92
  - V2-072 | corrigé | ecran: 178 | mesure 2 vidée d'abord par moi ; les 6 notes de la mesure 1 copiées dès le début de la mesure 2 (le numéro 1 reste vert)
  - V2-143 | corrigé | ecran: 172 | les 40 notes sur 8 mesures tiennent à l'écran
  - V2-145 | corrigé | ecran: 186 | « tiens d'abord le doigt sur une case vide, puis glisse » ; aide sous la grille, il faut défiler
  - V2-095 | corrigé | ecran: 166 | l'aide dit deux touches (« Aucune », puis la note) ; essayé : enlevée ainsi (182), un seul toucher ne fait que la désélectionner (179)
chapitres:
chapitre: 1 La vitesse et la couleur du morceau | ecran: 1 | compris du premier coup | tempo et tonalité guidés
chapitre: 2 La batterie | ecran: 14 | hésitation | « coup fort, coup doux » expliqué après coup (23, 29)
chapitre: 3 Les cordes | ecran: 49 | compris du premier coup | pointillé visible (52), accord posé à sa place sur toute la mesure (55), Copier 8 → 16 (57)
chapitre: 4 La basse | ecran: 58 | compris du premier coup | 6 pointillés visibles (59), bonne place et longueur (65), Copier 12 → 48 (73)
chapitre: 5 La cloche | ecran: 74 | compris du premier coup | pointillés visibles (75), notes justes (81), Copier 10 → 40 (87)
chapitre: 6 Ta première partie : le Groove | ecran: 88 | compris du premier coup | écouter, puis nommer la partie
chapitre: 7 Comprendre les parties | ecran: 94 | compris du premier coup | mais « Écouter ton résultat » ne joue pas la partie décrite (99, 111)
chapitre: 8 Construis tes parties | ecran: 114 | compris du premier coup | un bouton par partie, compte rendu clair
chapitre: 9 Range tes parties | ecran: 126 | compris du premier coup | « Y aller » dégage les boutons cachés par la carte (127)
chapitre: 10 Les transitions | ecran: 136 | compris du premier coup | croix rouges et pointillé clairs
chapitre: 11 Les effets | ecran: 145 | compris du premier coup | une écoute
chapitre: 12 Le mix : les volumes | ecran: 148 | hésitation | la carte redemande « Mélodie » déjà baissée
chapitre: 13 Exporte ton morceau | ecran: 155 | compris du premier coup | partagé, puis « Bravo, ton morceau est fini ! » (160)
bloqués : 0
graves : 0
limites: son jamais jugé (moteur factice) ; vrai partage et taille du fichier non jugés ; cadre de « Sélectionner » lu mais pas tracé ; écrans lus en partie (voir écarts)

## Ajout du vérificateur : seconde lecture des écrans, après la partie

Tout ce qui précède est du testeur, inchangé. Comme il a reconnu avoir lu beaucoup d'écrans en partie, un autre sous-agent neuf (ni code de l'appli, ni rapport du lot, ni ce rapport) a relu les écrans enregistrés 1 à 192 en texte et 68 images. Il a lu les textes par différences d'un écran à l'autre, menus fixes filtrés ; il n'a pas dépouillé les alertes automatiques de mise en page après l'écran 10. Personne n'a rejoué.

- Bloquant : aucun. Les 40 étapes sont validées (écran 159).
- Grave selon lui : 1, **ancien, pas neuf**. Écrans 150-152 : « Mélodie » est baissée à −5, la carte la redemande et plus rien n'est entouré ; « Lire » puis « Y aller » amènent « Accords » (153). Le testeur l'a classé « contourné en 2 gestes ».
  Preuve qu'il existait sans le lot : deux testeurs l'ont vu avec « Accords » au même chapitre (sieges/c18t/controle/c36, rapports a et b, code testé 54c709c749f3423daf805d623b03e0bfe030e4cb, ancêtre de la base 5b1bf5b1908ab853b6372405b0f2ecf469c42739), et le dossier app/…/tuto est identique entre la base et le code testé ici. Pas rejoué sur la base.
- Gênes et mineurs en plus de ceux du testeur :
  - 74 et 92 : la bande de grille visible au-dessus de la carte est vide alors que la piste a 48 et 40 notes. L'étape n'en a pas besoin. Pas comparé avec la base.
  - 52-53 : consigne coupée par « … », même carte ouverte.
  - 75-81 : la carte demande encore « Créer la piste Mélodie » alors que la piste est créée.
  - 66-72 et 75-87 : pointillés visibles mais très fins ; toutes les notes ont été posées du premier coup.
  - 149-154 : colonne « Mélodie » coupée au bord droit du Mix.
  - 101, 119, 156, 160, 162-192 : mots obscurs pour un débutant (« ride », « LUFS », « Basse en fantôme »).
  - 129-133 : l'Intro 2 perd son nom dans la liste des parties.
  - 161 : juste après « Bravo », le Guide affiche un reproche sur la basse, coupé.
  - 175-183 : « Coller mes. 4 » alors que la mesure 1 ou 2 est choisie.

Bilan du siège : bloqués 0, graves neufs 0, grave ancien 1.
