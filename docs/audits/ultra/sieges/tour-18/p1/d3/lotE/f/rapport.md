code testé : 4f22d773b4d73a832861e857c5f539427fdaa65e
joué par : sous-agent neuf
siege: f | profil: t181-Ef | lang: ko | device: tablet11Land | font: 130 | mode: pro
mission: synthe | buts: son oui, regle oui, garde non (vu par moi) ; verdict du banc : non (« aucune piste de synthé avec des notes » : ma piste porte 4 notes, mais jouées par un son de voix, pas par le synthé)
promesse: id=P085 | texte: « 사운드 찾기 (스네어, 콩가, 사이렌…) » | ecran: 7 | tenue: oui | pourquoi: 스네어 donne 2 sons (#9), 콩가 1 (#14), 사이렌 3 (#16), et 목소리 trouve aussi des voix (#18)
perdu:
  - geste: 5 | ecran: 5 사운드, onglet 샘플 | je voulais: choisir mon son | j'ai touché: onglet « 샘플 » | attendu: voir les boutons 라이브러리 et 파일 | obtenu: le texte en parle, mais les boutons sont sous le bord du clavier, il faut défiler | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 46 | ecran: 46 panneau 이펙트 | je voulais: essayer une autre ambiance après « 드림 » | j'ai touché: l'endroit où était « 앰비언스 » | attendu: l'ambiance change | obtenu: rien, le choix de « 드림 » a poussé la liste environ 450 px plus bas | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 49 | ecran: 49 menu ⋮ de la piste | je voulais: garder mon son sous un nom | j'ai touché: « ⋮ » de la piste | attendu: un bouton pour enregistrer le son | obtenu: changer, renommer, dupliquer, geler, supprimer, mais rien pour garder ; « 이 사운드 저장 » est quatre défilements plus bas, sous les sons de synthé | gestes pour m'en sortir: 5 | genre: trop de pas
  - geste: 79 | ecran: 79 바로 쓰는 사운드 | je voulais: savoir quel son joue ma piste | j'ai touché: rien, je lisais | attendu: ma voix « Go! » montrée comme son choisi | obtenu: « 리드 톱니파 » reste entouré, et 사운드 설정 montre une onde de synthé, alors que la piste joue la voix | gestes pour m'en sortir: 0 | genre: bouton ambigu
ecrans-vus:
  - accueil « 무엇을 할까요? » : 1
  - 사운드, piste 드럼 : 2
  - 트랙 추가 : 3
  - 사운드, 건반 : 4
  - 사운드 라이브러리 : 7
  - 노트 (grille) : 36
  - 이펙트 (panneau) : 44
  - menu ⋮ de la piste : 49
  - fenêtre du nom du son : 72
  - 즐겨찾기 des 바로 쓰는 사운드 : 92
maladresses:
  - geste: 46 | touché dans le vide, là où la liste des ambiances était avant de bouger | pas d'aide : rien ne se passe, aucun message
  - geste: 49 | ouvert le mauvais menu (⋮ de la piste), puis parti au milieu avec retour (#50) | aidé : retour me ramène au même endroit, rien n'a changé
  - geste: 75 | voulu enregistrer un nom vide | aidé : le bouton 저장 est grisé, mais aucun mot ne dit pourquoi
  - geste: 101 | visé « 이펙트 » et touché la piste 코드, car les boutons se décalent quand la piste choisie change | en partie : la grille montre 0 note, c'est ce qui m'a fait comprendre
fonctions:
  - fonction: RYT-093 | trouvee: seul | gestes: 4 | marche: en partie | facile: 4 | faite: 3 | preuve: #20 | pourquoi: le son de la bibliothèque devient tout de suite un instrument (#20, #21) ; mais le son gardé rejoué sur les touches d'une autre piste (#93, #94) est un synthé, plus ma voix
  - fonction: SYN-050 | trouvee: seul | gestes: 3 | marche: pas jugé | facile: 4 | faite: - | preuve: #87 | pourquoi: « 파일 » ouvre bien le sélecteur, mais le banc n'y propose aucun son ici
  - fonction: SYN-051 | trouvee: seul | gestes: 8 | marche: en partie | facile: 4 | faite: 3 | preuve: #33 | pourquoi: tous les réglages sont sous le son et bougent, Temps de glisse apparaît avec 글라이드 ; mais la note d'origine change toute seule ensuite (#51)
  - fonction: SYN-002 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: « + 트랙 » puis « 멜로디 (리드) », chaque genre a sa phrase d'explication
  - fonction: SYN-054 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #37 | pourquoi: 노트 puis une case vide : la note est posée et sonne
  - fonction: MOR-096 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #105 | pourquoi: 이펙트 puis « 드림 » : un effet 페이저 et trois réglettes sont ajoutés
creation: finie | ce que j'ai fait: une voix « Go! » de la bibliothèque jouée sur les touches, réglée, avec une mélodie de 4 notes et l'ambiance « 드림 », écoutée en boucle (#107) ; seul le son gardé sous un nom est raté
note-navigation: 3 | meilleur ecran: 트랙 추가 (3) | pire ecran: 바로 쓰는 사운드 avec une voix choisie (79) | phrase: Faire chanter une voix est rapide, mais la garder ne marche pas : l'appli dit que c'est enregistré et me rend un synthé.
abandon: ecran 116 | parce que le budget de 120 (114 gestes et des images) s'est fini pendant que je refaisais l'enregistrement du son ; la création était déjà faite
incidents-banc:
  - geste: 87 | attente: 0 | vu: le sélecteur de fichiers s'ouvre, le banc dit qu'il n'y propose une chanson que pour le Remix : SYN-050 pas jugé jusqu'au bout
  - geste: 78 | attente: 0 | vu: le message « 즐겨찾기에 저장된 사운드 » est resté sur le clavier jusqu'à ce que je touche 알겠어요 (#88) ; peut-être l'horloge du banc, pas compté comme défaut
  - geste: 116 | attente: 0 | vu: le banc a fermé sur le budget avant mon geste suivant ; « fin » lancé ensuite, même réponse
  - geste: 0 | attente: 0 | vu: numéros : ici geste n = le geste qui a donné l'écran n (dans journal.txt il est noté à la ligne n-1)
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : cat du brief et des consignes ; avant d'avoir lu la règle, un ls de p1/d3, lotE et lotE/f, un git status et un git log (3 lignes) ; Read sur les captures du siège ; grep et sed sur les réponses du banc (des lignes m'étaient donc cachées) ; après la fin, cat, tail, grep et ls dans le dossier du siège ; écriture de ce rapport. Plusieurs gestes enchaînés dans une même commande, dont certains à l'aveugle (#46, #102). Aucun code ni document de l'appli lu
defauts:
  - geste: 78 | ecran.vu: 93 | cible: « 꿈꾸는 고 톱니파 · 길게 » | geste.type: touche
    attendu: le son gardé rend ma voix « Go! » avec ses réglages | obtenu: enregistré depuis la piste de voix avec le message « 즐겨찾기에 저장된 사운드: “꿈꾸는 고”. », il est rangé comme onde 톱니파 ; chargé sur la piste 코드, il passe celle-ci de 샘플 à 신스 et « 리드 » est choisi. La voix n'est pas gardée et rien ne le dit. Une ☆ existe dans la bibliothèque pour le son brut, sans nom ni réglages (pas essayée)
    symptome: incompris
    gravite: mission-impossible | revu: non (résultat constaté sur les écrans 92 à 95, mais enregistrement fait une seule fois : le budget s'est fini pendant la reprise) | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 51 | cible: « A#4 » | geste.type: touche
    attendu: la note d'origine reste sur A#3, comme je l'ai réglée | obtenu: elle passe seule à A#4 quand je pose la première note dans la grille, sans message ; annuler cette note la remet à A#3 (#61), reposer une note la remet à A#4 (#67). Pour revenir en gardant la note : 12 touches sur « − » (compté, pas joué)
    symptome: incompris
    gravite: contourne-en-12-gestes | revu: oui: ecran 67 | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 74 | cible: ✕ du champ du nom | geste.type: touche
    attendu: le champ se vide et je tape mon nom | obtenu: le champ se vide mais perd le curseur : rien ne s'écrit, il faut retoucher le champ (#76)
    symptome: rien
    gravite: contourne-en-1-geste | revu: non | banc?: clavier | promesse: -
  - geste: 45 | ecran.vu: 105 | cible: « “드림”가 같이 조절하는 것: » | geste.type: touche
    attendu: « “드림”이 같이 조절하는 것: » | obtenu: la particule 가 après une consonne, faute de coréen
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 105 | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 115 | cible: « 건반 전체에 “« Go! »”. » | geste.type: touche
    attendu: un seul jeu de guillemets, comme « “Go!” » dans la bibliothèque | obtenu: des guillemets français dans des guillemets coréens, et « Go! » entre guillemets français sur la piste
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 115 | banc?: non | promesse: -
mots-faux:
  - ecran: 44 | vu: 기성 분위기 | attendu: 바로 쓰는 분위기 (comme « 바로 쓰는 사운드 »)
  - ecran: 105 | vu: “드림”가 | attendu: “드림”이
