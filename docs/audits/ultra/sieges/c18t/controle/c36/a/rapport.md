code testé : 54c709c749f3423daf805d623b03e0bfe030e4cb
joué par : sous-agent neuf

siege: controle/c36/a | profil: débutant | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 atteint (écran 13), chap3 atteint (écran 78), bravo atteint (écran 156)
promesse: id=- | texte: « Copier » remplit la suite. | ecran: 77 | tenue: oui | pourquoi: un toucher sur « Copier » finit le chapitre 3 (écran 78)
promesse: id=- | texte: touche la note du bas de chaque accord en pointillé de la mesure 1 : tout l'accord se pose. | ecran: 84 | tenue: oui | pourquoi: une touche pose 4 notes (écran 85)
promesse: id=- | texte: Sous le curseur, « Normal » devient « −1 ». | ecran: 144 | tenue: oui | pourquoi: vrai pour « Mélodie » (écran 150), mais ce texte était caché pour « Accords » (écran 145)
promesse: id=- | texte: l'appli en fait un fichier son | ecran: 151 | tenue: oui | pourquoi: « C'est prêt », fichier M4A de 3 min 29 s (écran 155)
hesitations:
  - ecran: 147 | cherchais: pourquoi « Accords » est encore demandé alors que je l'ai baissé | regarde: la carte du tuto, puis « Lire », puis « Y aller »
  - ecran: 97 | cherchais: quoi faire après la note longue | regarde: la carte (inchangée), puis le bandeau « Motif posé ! « Copier » remplit la suite. »
  - ecran: 126 | cherchais: le bouton « + C · Couplet », passé sous la carte du tuto | regarde: « Y aller », qui réduit la carte et le montre (écran 127)
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 58 | vu: « Le banc démarre encore », réussi en recommençant
  - geste: 14 | attente: 0 | vu: une image refusée (plafond d'images), continué en texte
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat, ls, tail, grep, head et Read, sur ma fiche et mon dossier de siège seulement (journal, mesures.json, écrans, captures) ; rapport écrit par le shell
  - geste: - | attente: 0 | vu: écart à la fiche : plusieurs gestes souvent enchaînés dans un même appel, et sorties filtrées (un filtre m'a caché la consigne de l'écran 144, relue aussitôt en entier)
defauts:
  - geste: 145 | ecran.vu: 146 | cible: curseur « Accords » | geste.type: glisse
    attendu: une fois « Accords » baissé (−2), la consigne passe à « Mélodie » et la montre | obtenu: elle reste « Glisse vers le bas le curseur entouré : « Accords ». », le cadre jaune a disparu, « Mélodie » est hors écran ; « Lire » puis « Y aller » débloquent (écran 149)
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: écrans 147 et 148 | banc?: non | promesse: -
  - geste: 75 | ecran.vu: 76 | cible: À toi : touche les 3 notes de la mesure 4, puis « Copier » encore. | geste.type: touche
    attendu: 3 notes à toucher | obtenu: une seule note en pointillé, bandeau « Encore 1 note en pointillé à toucher », et une seule touche suffit
    symptome: texte-faux | gravite: finition | revu: oui: écran 77 | banc?: non | promesse: -
  - geste: 144 | ecran.vu: 145 | cible: Sous le curseur, « Normal » devient « −1 ». | geste.type: touche
    attendu: voir la valeur sous le curseur « Accords » | obtenu: après « Y aller », le bas des pistes est coupé, aucune valeur visible pendant le geste
    symptome: cache | gravite: finition | revu: oui: écran 146 | banc?: non | promesse: -
  - geste: 139 | ecran.vu: 140 | cible: Écoute la réverbe : la caisse claire et la boucle, d'abord sans, puis avec. | geste.type: touche
    attendu: le mot « réverbe » expliqué | obtenu: seul « Boucle » l'est ; « Pourquoi ? » reparle de réverbe sans dire ce que c'est
    symptome: incompris | gravite: finition | revu: oui: écran 141 | banc?: non | promesse: -
  - geste: 64 | ecran.vu: 65 | cible: Le boom et le bap Chapitre 2/13 · Fait · Facile | geste.type: touche
    attendu: « Bravo, chapitre fini ! » comme aux autres chapitres | obtenu: seulement « Fait » et une coche (geste réel : attends, pendant l'exemple) ; pareil aux chapitres 7 et 11
    symptome: incompris | gravite: finition | revu: oui: écrans 120 et 143 | banc?: non | promesse: -
  - geste: 144 | ecran.vu: 145 | cible: Acid 303 | geste.type: touche
    attendu: seulement les pistes que j'ai faites | obtenu: une piste « Acid 303 » que je n'ai pas créée et dont le tuto n'a pas parlé
    symptome: incompris | gravite: finition | revu: oui: écran 149 | banc?: non | promesse: -
  - geste: 151 | ecran.vu: 152 | cible: Volume : −14,1, comme la musique en streaming (−14 LUFS, le niveau de Spotify et YouTube) | geste.type: touche
    attendu: des mots simples en mode Simple | obtenu: « LUFS » n'est pas expliqué
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 134 | ecran.vu: 135 | cible: C · Couplet 8 mes. | geste.type: touche
    attendu: les lignes des parties alignées pareil | obtenu: sur « Couplet », − + ⋮ passent une ligne plus bas et « × 1 » n'est pas à leur hauteur ; « Refrain » et « Intro » tiennent sur une ligne
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 138 | vu: efface les coups de kick | attendu: efface le coup de kick (un seul est barré)
chapitres :
1. La vitesse et la couleur du morceau : compris, boutons à toucher entourés
2. Le boom et le bap : compris ; Charley long (20 touches) ; léger doute écran 15 (« Passer à 2 mesures » et « Encore 3 cases » en même temps) ; Swing réglé en 3 gestes
3. La basse : compris, malgré « les 3 notes » de la mesure 4
4. La boucle : compris, un doigt pose tout l'accord
5. La mélodie : hésitation, « Copier » n'est pas dit dans la carte
6. Ta première partie : le Refrain : compris, un bouton
7. Comprendre les parties : compris, le dessin des parties aide
8. Construis tes parties : compris, deux boutons
9. Range tes parties : légère hésitation (« Couplet » sous la carte), puis « Encore : … » guide très bien
10. Les transitions : compris grâce à « Y aller » et à la croix rouge
11. Les effets : fait sans savoir ce qu'est la réverbe
12. Le mix : les volumes : hésitation, consigne restée sur « Accords »
13. Exporte ton morceau : compris, partage simulé avec Files, puis « Bravo, ton morceau est fini ! »
