code testé : 68c6c553808aa9151514ca36d64392e74256da27
joué par : sous-agent neuf

siege: controle/c48/a | profil: débutant | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=rien-a-regler | texte: Tout est prêt : tu n'as rien à régler. | ecran: 1 | tenue: non | pourquoi: dès l'écran 2 on me propose « Mettre les sons du kit Boom bap sur les pads » ou « Plus tard », sans explication
promesse: id=copier-remplit | texte: « Copier » remplit la suite. | ecran: 58 | tenue: oui | pourquoi: les notes sont recopiées à l'écran 59
promesse: id=accord-se-pose | texte: tout l'accord se pose | ecran: 68 | tenue: oui | pourquoi: je touche une note, quatre apparaissent (écran 69)
promesse: id=intro-seule | texte: Écoute l'Intro : la boucle seule, comme le disque qu'on vient de poser. | ecran: 91 | tenue: non | pourquoi: le gros bouton « Écouter ton résultat » lance « Refrain en boucle », pas l'Intro
hesitations:
  - ecran: 2 | cherchais: s'il faut prendre les sons du kit ou passer à 2 mesures | regarde: deux propositions à la fois, j'ai suivi la phrase « À toi »
  - ecran: 82 | cherchais: quoi faire, ma note longue était déjà écrite | regarde: la consigne du tuto, dépliée, puis le bandeau du haut qui parle de « Copier »
  - ecran: 131 | cherchais: si j'avais assez baissé « Accords » | regarde: la consigne, qui ne changeait pas ; la valeur sous le curseur était hors de vue
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 150 | vu: le banc démarrait encore au premier « regarde », puis l'écran 1 est venu
  - geste: 131 | attente: 0 | vu: écart de ma part : j'ai envoyé le glissé 130 et « regarde image » dans la même réponse, sans lire l'écran 131 entre les deux ; outils hors human-act.py : Read (fiche, images du siège) et, après « fin », Bash sur les seuls fichiers de mon siège (numéros, citations, écriture du rapport)
defauts:
  - geste: 130 | ecran.vu: 131 | cible: Glisse vers le bas le curseur entouré : « Accords ». | geste.type: glisse
    attendu: « Accords » étant à −1, le tuto me dit de passer à « Mélodie » | obtenu: il redemande de baisser « Accords », même à −3 ; il ne passe à « Mélodie » qu'après « Lire » puis « Y aller »
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 133 | banc?: non | promesse: -
  - geste: 91 | ecran.vu: 92 | cible: Écouter ton résultat | geste.type: touche
    attendu: entendre l'Intro, comme dit la consigne | obtenu: « Refrain en boucle » joue et l'étape est cochée ; l'Intro n'existe pas encore, il fallait « Écouter l'exemple »
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: intro-seule
  - geste: 82 | ecran.vu: 82 | cible: À toi : écris la note longue de la mesure 2. | geste.type: touche
    attendu: une nouvelle consigne à l'étape 2/2 · 2/2 | obtenu: la consigne demande la note que je viens d'écrire ; seul le bandeau du haut parle de « Copier »
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 51 | ecran.vu: 51 | cible: Lire la suite | geste.type: touche
    attendu: après l'exemple, la consigne et sa coche restent visibles | obtenu: elles ont disparu, il reste « Pourquoi ? » et « Lire la suite », qui les ramène
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 109 | ecran.vu: 109 | cible: Encore : Couplet, Refrain, Couplet, Refrain, Couplet, Refrain, Intro. | geste.type: touche
    attendu: voir le bouton « + C · Couplet » à toucher ensuite | obtenu: il n'est pas à l'écran, le panneau du tuto prend la place ; « Y aller » le montre (jugé sur l'écran en texte, sans image)
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 60 | ecran.vu: 60 | cible: À toi : touche les 3 notes de la mesure 4, puis « Copier » encore. | geste.type: touche
    attendu: le même nombre de notes partout | obtenu: la consigne dit 3 notes, le bandeau dit « Encore 1 note en pointillé à toucher » ; une seule a suffi
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 1 | ecran.vu: 2 | cible: Mettre les sons du kit Boom bap sur les pads | geste.type: touche
    attendu: rien à régler, comme promis | obtenu: une question sur les sons, à côté d'une autre consigne, sans dire laquelle compte
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: rien-a-regler
  - geste: 48 | ecran.vu: 48 | cible: Suivant | geste.type: touche
    attendu: « Bravo, chapitre fini ! » comme aux autres chapitres | obtenu: juste « Fait » et une coche, la consigne d'écouter reste ; même chose à la fin des chapitres 7 et 11
    symptome: incompris
    gravite: finition | revu: oui: ecran 102 | banc?: non | promesse: -
chapitres :
  2/13 Le boom et le bap : compris, petite hésitation au début ; charley long (20 cases) ; nom de la ligne « Caisse » caché en haut (écran 12) ; le chapitre 1 était déjà passé à mon arrivée, je ne l'ai pas joué
  3/13 La basse : compris ; consigne disparue après l'exemple, puis « 3 notes » pour une seule
  4/13 La boucle : compris, l'accord se pose d'un seul toucher
  5/13 La mélodie : hésitation, la consigne redemande une note déjà écrite au lieu de « Copier »
  6/13 Ta première partie : le Refrain : compris
  7/13 Comprendre les parties : hésitation, mauvais bouton pour l'Intro ; « shaker » et « scratchait » non expliqués
  8/13 Construis tes parties : compris
  9/13 Range tes parties : compris, « Encore : … » guide bien
  10/13 Les transitions : compris, la croix rouge montre quoi enlever
  11/13 Les effets : fini par une simple écoute, « réverbe » pas expliqué
  12/13 Le mix : les volumes : hésitation, bloqué un moment sur « Accords » ; une piste « Acid 303 » dont le tuto n'a jamais parlé (écran 130)
  13/13 Exporte ton morceau : compris, fichier fait, « Tuto fini : bravo ! »
