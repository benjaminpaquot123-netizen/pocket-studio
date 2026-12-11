code testé : 17ed798bb23587106afd1c4e43e84f429898544d
joué par : sous-agent neuf
siege: a | profil: t16-Ia | lang: pt-BR | device: tablet8 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: « O kit do estilo ainda não está nos seus pads: o cartão dele vai oferecê-lo mais adiante » | ecran: 32 | tenue: non | pourquoi: la phrase « Déjà prêt pour toi… le kit » n'apparaît jamais ; badges FX présents (écran 8) mais le tuto dit que le kit du style n'est pas encore là
promesse: id=P059 | texte: « Parabéns, deu certo! » | ecran: 21 | tenue: oui | pourquoi: chaque étape réussie le dit (écrans 21, 91, 127, 134, 191), puis « Muito bem, capítulo concluído! » (écran 31)
promesse: id=P062 | texte: « Mostre-me » | ecran: 24 | tenue: oui | pourquoi: l'appli choisit Lá · Maior toute seule puis remet comme avant ; marche aussi pour la basse (écran 179) ; mais au chap. 4 étape 3 elle ne montre rien (écran 152)
hesitations:
  - ecran: 4 | cherchais: le style Afrobeats | regarde: longue liste sans recherche, 3 glissés pour trouver « Afrobeats 105 BPM »
  - ecran: 33 | cherchais: le pad Shaker que le tuto demande | regarde: l'éditeur ouvre « PASSOS: HI-HAT », je ne sais pas si je suis au bon endroit
  - ecran: 213 | cherchais: où poser les notes de la mélodie | regarde: « Faltam tocar 5 notas pontilhadas », « Eu faço » ne fait rien, aucune aide sur la note fausse
abandon: ecran 220 | parce que mélodie du chap. 7 : deux notes mal posées, pas d'aide pour les retirer ni de « nota a mais », budget presque fini ; Bravo pas atteint (chap. 7/16)
incidents-banc:
  - geste: 1-220 | attente: 0 | vu: sorties de human-act.py filtrées par grep/sed dans Bash (seul outil hors human-act.py)
  - geste: 8 | attente: 0 | vu: « regarde image » demandé une fois, png non ouvert (interdit de la consigne)
defauts:
  - geste: 34 | ecran.vu: 34 | cible: « PASSOS: HI-HAT » | geste.type: touche
    attendu: le tuto dit « shaker », l'éditeur et « Eu faço » ouvrent le pad Shaker | obtenu: le rythme va dans Hi-hat ; même décalage au chap. 3 (rim → « PASSOS: CAIXA », écran 93) et au chap. 4 (congas → « Rim », écran 116) ; vue « Todos os pads » (écran 148) : Shaker et Conga restent vides
    symptome: texte-faux
    gravite: contourne-en-0 | revu: oui: ecran 148 | banc?: non | promesse: -
  - geste: 36 | ecran.vu: 36 | cible: « Ainda falta suavizar toques, nas casas 1, 2, 4, 5, 6, 8, 9, 10, 12, 13, 14, 16 » | geste.type: touche
    attendu: les temps plus forts, comme dit le texte (« as batidas dos tempos são mais fortes ») | obtenu: exigence cachée qui adoucit aussi les temps 1, 5, 9, 13 ; 12 appuis longs + « Suave » + ✕
    symptome: incompris
    gravite: contourne-en-30 | revu: non | banc?: non | promesse: P059
  - geste: 35 | ecran.vu: 35 | cible: « Preencher » | geste.type: touche
    attendu: « Preencher tudo » est un seul bouton | obtenu: toucher « Preencher » ne fait rien, seul « tudo » marche ; les deux mots sont des textes séparés, pas un bouton
    symptome: rien
    gravite: contourne-en-1 | revu: oui: ecran 136 | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 41 | cible: « Intensidade » | geste.type: touche
    attendu: la grille reste en place | obtenu: en mode Intensidade la grille saute et rétrécit, le toucher suivant tombe sur une autre case (batida 12)
    symptome: cache
    gravite: contourne-en-3 | revu: non | banc?: non | promesse: -
  - geste: 82 | ecran.vu: 82 | cible: « 1 batida a mais aqui (riscada) » | geste.type: touche
    attendu: la consigne dit où va le coup doux du « e do 4 » | obtenu: il est voulu au compasso 2 seulement, la consigne ne le dit pas, il est barré au compasso 1 ; au rim, casa 14 en plus au compasso 2 sans explication (écran 96)
    symptome: incompris
    gravite: contourne-en-2 | revu: oui: ecran 96 | banc?: non | promesse: -
  - geste: 76 | ecran.vu: 77 | cible: « O kick e o rim » | geste.type: retour
    attendu: une question ou un mot avant de quitter le tuto | obtenu: retour à l'accueil sans rien ; « Continuar Pro Meu projeto 1 » reprend bien au même endroit (l'appli aide à s'en sortir)
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 77 | banc?: non | promesse: -
  - geste: 152 | ecran.vu: 152 | cible: « Mostre-me » | geste.type: touche
    attendu: l'appli montre le « Deslocamento da batida » sur les congas | obtenu: « Olha, eu faço… » puis rien ne bouge ; aucun « Faltam… » pour savoir combien de batidas il reste (réussi après 5 batidas décalées, sans le savoir)
    symptome: sans-aide
    gravite: contourne-en-15 | revu: non | banc?: non | promesse: P062
  - geste: 139 | ecran.vu: 139 | cible: « Deslocamento da batida 1 » | geste.type: glisse
    attendu: atteindre +5 ms facilement | obtenu: un glissé de 22 px donne +3 puis +4 ms, ni + ni −, trois essais
    symptome: hors-pouce
    gravite: contourne-en-2 | revu: oui: ecran 143 | banc?: non | promesse: -
  - geste: 212 | ecran.vu: 213 | cible: « Eu faço » | geste.type: touche
    attendu: l'appli pose les 9 notes de la mélodie | obtenu: le panneau se replie, « Grade de notas: 0 nota » ; plus loin une note mal placée ne donne aucun message et ne s'efface pas d'un toucher (écran 220)
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 220 | banc?: non | promesse: P062
  - geste: 203 | ecran.vu: 203 | cible: « Compasso 1: Lá maior em 5 batidas (3-3-4-3-3), depois “Copiar” » | geste.type: touche
    attendu: le bouton « Copiar » demandé | obtenu: étape « Feito » sans « Copiar » ; il vient à l'étape suivante, qui l'appelle « Copiar nos próximos compassos » alors que le bouton dit « Copiar »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 204 | banc?: non | promesse: -
mots-faux:
  - ecran: 12 | vu: com diferença de 2 | attendu: com margem de 2
  - ecran: 28 | vu: Tom da música: nenhuma | attendu: Tom da música: nenhum
  - ecran: 88 | vu: nas casas compasso 2: 15 | attendu: no compasso 2, casa 15
  - ecran: 108 | vu: nas casas 5, 13 | attendu: nas casas 5 e 13 (compassos 1 e 2)
  - ecran: 75 | vu: Etapa 1/2 · 1/2 | attendu: Etapa 1/2
