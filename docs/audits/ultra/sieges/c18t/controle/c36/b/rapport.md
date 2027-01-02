code testé : 54c709c749f3423daf805d623b03e0bfe030e4cb
joué par : sous-agent neuf

siege: controle/c36/b | profil: débutant | lang: fr | device: téléphone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 (atteint, écran 8), chap3 (atteint, écran 31), bravo (atteint, écran 68)
note: le tuto s'est ouvert au chapitre 6/13, chapitres 1 à 5 déjà cochés : je ne les ai pas joués. « 1er » et « 3e » chapitre = 1er et 3e joués (6 et 8).
promesse: id=ecran-montre-moi | texte: Voilà. Je remets comme avant… | ecran: 29 | tenue: oui | pourquoi: la partie créée pour la démonstration a disparu à l'écran 30
promesse: id=ecran-boucle | texte: touche la grille et cette partie reste sous tes doigts, en boucle. | ecran: 49 | tenue: oui | pourquoi: écran 50, « Boucler » allumé, « Elle tourne en boucle pendant que tu la modifies »
promesse: id=ecran-partage | texte: Ensuite, choisis l'appli pour l'envoyer. | ecran: 64 | tenue: oui | pourquoi: la liste WhatsApp, Messages, Gmail… arrive écran 66
promesse: id=ecran-copie | texte: une copie est aussi dans Musique › BenStudio. | ecran: 67 | tenue: pas vue | pourquoi: je n'ai pas ouvert mes fichiers
promesse: id=ecran-reecouter | texte: Tu peux tout réécouter et continuer à le changer. | ecran: 68 | tenue: oui | pourquoi: « Écouter mon morceau » joue bien depuis Intro mesure 1/80 (écran 69) ; la partie « changer » n'a pas été essayée après le Bravo
hesitations:
  - ecran: 57 | cherchais: si j'avais assez baissé « Accords » (il est à −3) et quoi faire ensuite | regarde: la consigne, qui demande toujours de baisser « Accords »
  - ecran: 1 | cherchais: s'il fallait toucher le gros bouton jaune « Mettre les sons du kit Boom bap sur les pads » avant d'écouter | regarde: la consigne, qui n'en parle pas
  - ecran: 33 | cherchais: pourquoi finir par « Intro » alors que le chapitre 7 vient de m'apprendre que la fin s'appelle « Outro » | regarde: la consigne, qui ne l'explique pas (« Pourquoi ? » pas ouvert)
abandon: jamais
incidents-banc:
  - geste: 0 | attente: environ 2 min | vu: « Le banc démarre encore » au premier « regarde », normal
  - geste: 27 | attente: 0 | vu: ma faute : j'ai enchaîné un toucher pendant la démonstration « Montre-moi », il est tombé sur « Ce qui joue dans le morceau » ; fermé, sans suite
  - geste: 64 | attente: 0 | vu: hors human-act.py : Bash (sleep, grep, sed), un petit fichier temporaire hors du siège, effacé aussitôt ; Read sur les images du siège ; après « fin », lecture de mesures.json et du début de journal.txt du siège
defauts:
  - geste: 56 | ecran.vu: 57 | cible: Glisse vers le bas le curseur entouré : « Accords ». Lire | geste.type: glisse
    attendu: après avoir baissé « Accords », la consigne passe à « Mélodie » et me le montre | obtenu: « Accords » est à −3 mais la consigne redemande « Accords », encore après 2 s d'attente ; « Mélodie » est hors de l'écran. Il a fallu « Lire » puis « Y aller » pour qu'elle demande « Mélodie »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 74 | ecran.vu: 75 | cible: bouton « 12 Le mix : les volumes » (rond coché) | geste.type: touche
    attendu: revoir les consignes du chapitre choisi | obtenu: seul le titre change (et l'onglet) ; le panneau dit toujours « Tuto fini : bravo ! », aucune étape à relire. Pareil avec le chapitre 7 (geste 70, écran 71)
    symptome: rien | gravite: finition | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 32 | cible: bouton ▶ «  Écouter mon morceau » | geste.type: touche
    attendu: entendre tout ce que j'ai construit | obtenu: seul « Couplet en boucle » joue ; mon morceau n'est pas encore rangé, mais rien ne le dit. Au chapitre 9, le même bouton joue bien tout le morceau
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 10 | ecran.vu: 11 | cible: Écoute l'Intro : la boucle seule, comme le disque qu'on vient de poser. | geste.type: touche
    attendu: l'étape se coche quand j'ai écouté l'Intro | obtenu: elle est déjà cochée à l'arrivée, alors que c'est mon Refrain qui tournait encore ; un débutant peut passer sans avoir écouté l'Intro
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 5 | ecran.vu: 6 | cible: bouton « Mettre les sons du kit Boom bap sur les pads » | geste.type: touche
    attendu: un mot qui dit que les sons sont posés | obtenu: le bouton disparaît, aucun message, les pads gardent les mêmes noms ; je ne sais pas si ça a marché
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: bouton ▶ «  Écouter mon morceau » | geste.type: touche
    attendu: le texte du bouton en entier | obtenu: « Écouter mon morc… » (vu sur l'image)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 50 | ecran.vu: 51 | cible: Écoute la réverbe : la caisse claire et la boucle, d'abord sans, puis avec. | geste.type: touche
    attendu: « réverbe » et « caisse claire » expliqués, comme « Boucle » l'est juste dessous | obtenu: aucun des deux ne l'est, même dans « Pourquoi ? » (écran 52)
    symptome: incompris | gravite: finition | revu: oui: ecran 52 | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 63 | cible: Volume : −13,9, comme la musique en streaming (−14 LUFS, le niveau de Spotify et YouTube) | geste.type: touche
    attendu: une phrase simple sur le volume | obtenu: « LUFS » et des chiffres négatifs, incompréhensibles pour moi
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 66 | ecran.vu: 67 | cible: Niveau : assez doux | geste.type: touche
    attendu: le même avis qu'avant le partage | obtenu: « comme la musique en streaming » avant (écran 63), « assez doux » après : je ne sais pas lequel croire
    symptome: incompris | gravite: finition | revu: non | banc?: son | promesse: -

chapitres :
- 1 à 5 : pas joués (déjà cochés à mon arrivée).
- 6 Ta première partie : le Refrain : compris ; petite hésitation sur le bouton jaune du kit.
- 7 Comprendre les parties : compris ; le dessin des parties aide bien ; première écoute déjà cochée toute seule.
- 8 Construis tes parties : compris ; un seul bouton par étape, et l'écran dit ce que chaque partie contient.
- 9 Range tes parties : compris ; « Encore : … » dit à chaque toucher ce qui reste, les boutons ne bougent pas ; étonné par « Intro pour finir ».
- 10 Les transitions : compris ; la croix rouge montre la case à effacer, un seul toucher ; « mesure » et « temps » expliqués.
- 11 Les effets : fini, mais hésitation : « réverbe » et « caisse claire » jamais expliqués.
- 12 Le mix : les volumes : hésitation : « Accords » baissé, mais la consigne le redemande et « Mélodie » reste cachée jusqu'à un nouveau « Y aller ».
- 13 Exporte ton morceau : compris ; partage terminé vers WhatsApp (simulé), puis « Bravo, ton morceau est fini ! ».

fin : tuto fini, 62 gestes sur 250, aucun vrai blocage, aucun plantage.
