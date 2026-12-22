code testé : 8df3d75e44930aacecea47791183da3dff1cbf8f
joué par : sous-agent neuf

siege: a | profil: t181-Ca | lang: ko | device: phone360 | font: 130 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P031 | texte: « Un style, une ambiance : le morceau est prêt en une minute. » (texte du brief, jamais lu à l'écran) | ecran: - | tenue: pas vue | pourquoi: la phrase n'est apparue ni au premier accueil, ni dans l'assistant, ni sur « 새 곡 », ni dans « 배울래요 » ; dans les faits, style puis ambiance puis « 추천 설정으로 바로 만들기 » donnent bien un morceau
promesse: id=P050 | texte: « Ton morceau [style] est prêt. Il est fait de quatre briques… » (texte du brief, jamais lu à l'écran) | ecran: - | tenue: pas vue | pourquoi: après trois créations (#33, #79, #85) le guide n'a pas dit ce texte ; à #34 il dit seulement « 곡이 완성됐어요! 들어 보고, 내 것으로 만들어요 », sans les quatre briques
perdu:
  - geste: 39 | ecran: 39, panneau « 멜로디 사운드 » | je voulais: écouter plusieurs sons de mélodie avant d'en garder un | j'ai touché: 후버 | attendu: entendre le son et rester dans la liste | obtenu: le panneau se ferme tout de suite, « 새 사운드: 후버 » avec 취소 | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 46 | ecran: 46, liste des parties | je voulais: savoir quelle partie travailler | j'ai touché: la liste des parties | attendu: des noms différents | obtenu: L à P s'appellent toutes « 필인 », J et K toutes deux « 크래시 » | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 51 | ecran: 51, grille des notes | je voulais: ajouter une note | j'ai touché: une case de la grille | attendu: une note posée | obtenu: seulement la fin de la sélection que j'avais faite sans le vouloir à #50 | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 58 | ecran: 58, « 내 곡 », structure | je voulais: changer la longueur du break | j'ai touché: D · 브레이크 8마디 | attendu: un réglage de longueur, comme la phrase au-dessus le dit | obtenu: les morceaux de la partie se déplient, aucune longueur | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 59 | ecran: 59, panneau de partie | je voulais: régler l'intro A | j'ai touché: ⋮ de la ligne « A · 인트로 16마디 » | attendu: un panneau « A · 인트로 » | obtenu: « 파트 1 · E · 인트로 2 / 8마디 » | gestes pour m'en sortir: 2 | genre: perdu
  - geste: 64 | ecran: 64, panneau de partie | je voulais: enlever la partie | j'ai touché: 빼기 (là où il était à l'écran d'avant) | attendu: la partie enlevée | obtenu: la partie descendue d'un rang (아래로) : les boutons avaient bougé après le « − » | gestes pour m'en sortir: 0 (j'ai gardé le changement) | genre: bouton ambigu
  - geste: 96 | ecran: 96, « 내 곡 » de Techno | je voulais: fermer l'assistant et revenir à l'accueil d'où je venais | j'ai touché: ✕ | attendu: l'accueil | obtenu: le dernier morceau ouvert ; pareil refait (écran « 리듬 » du tuto) | gestes pour m'en sortir: 2 | genre: retour surprenant
ecrans-vus:
  - accueil du premier lancement : 1
  - « 간단 또는 프로? » : 5
  - assistant étape 1, styles : 6
  - assistant étape 2, durée et ambiance : 16
  - assistant étape 3, kick : 27
  - assistant étape 4, charley ouvert : 28
  - question « 곡을 만들지 않고 나갈까요? » : 29
  - assistant étape 5, clap : 32
  - 내 곡 et son guide : 33
  - panneau « 멜로디 사운드 » : 38
  - étiquettes d'aide « ? » : 40
  - 건반 : 43
  - liste des parties : 46
  - onglet 노트 : 48
  - panneau d'une partie (⋮) : 59
  - 내 프로젝트 : 70
  - corbeille dépliée : 71
  - 새 곡 : 82
  - accueil « 무엇을 할까요? » : 92
  - 배울래요, choix du style : 102
  - tuto, chapitre 1/15 (écran 리듬) : 103
maladresses:
  - geste: 29 | j'ai touché ✕ au milieu de l'assistant, exprès | l'appli m'a aidé : elle prévient que les choix seront perdus et propose 계속 ; rien n'était perdu à #30
  - geste: 40 | j'ai touché 닫기 alors que le panneau s'était déjà fermé : je suis tombé sur « ? » (pareil à #66) | aidé à moitié : « 이름표 숨기기 » permet de sortir
  - geste: 64 | j'ai touché trop vite un bouton qui avait bougé, la partie est descendue | pas aidé sur le moment
  - geste: 95 | j'ai pris « 가이드와 함께 내 첫 곡 » en croyant à une leçon : c'est le même assistant | pas aidé, rien ne le dit
fonctions:
  - fonction: ACC-021 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #33 | pourquoi: premier bouton de l'accueil ; un gabber de 2:45 est créé et joue à #36
  - fonction: TUT-070 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #74 | pourquoi: la famille s'ouvre et se ferme en touchant son titre, ▶ fait jouer l'extrait (#11) et un autre ▶ le remplace (#13) ; mais Gabber est dernier de 10 et le ✓ des cartes n'est pas expliqué
  - fonction: TUT-072 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #16 | pourquoi: la carte Gabber s'allonge et montre « 이 스타일을 고르고 계속 »
  - fonction: TUT-079 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #20 | pourquoi: les ambiances s'écoutent avant de choisir (#18, #19) et les accords choisis sont dans le morceau (#33) ; « F♯ 메이저 스케일 · 코드 I – V – vi – IV » reste obscur pour moi
  - fonction: TUT-082 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #26 | pourquoi: 중간 donne un morceau de 2:45 (#34) ; le bouton dit 2 min 40 et la phrase dessous environ 3 minutes
  - fonction: TUT-073 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #79 | pourquoi: « 만들고 듣기 » crée « Gabber 2 » et le joue aussitôt ; il démarre à la mesure 33 sur 216, sans dire pourquoi pas au début
creation: finie | ce que j'ai fait: un gabber de 2:43 (119 mesures) créé par l'assistant après écoute, son de mélodie passé à 후버, deux notes ajoutées, une intro raccourcie et déplacée ; toujours là quand je le rouvre à #111
note-navigation: 4 | meilleur ecran: assistant étape 1 (styles à écouter) | pire ecran: panneau ⋮ d'une partie (autre nom, autre longueur que la ligne touchée) | phrase: « Le morceau, je l'ai eu tout de suite ; c'est pour changer l'intro que je ne savais plus laquelle je touchais. »
abandon: jamais
incidents-banc:
  - geste: 30 | attente: 0 | vu: message d'erreur de la commande dû à mon propre « | head », le geste est passé ; aucun gel du banc
  - geste: - | attente: 0 | vu: plusieurs « Plafond d'images atteint » : je demandais une image trop tôt
  - geste: - | attente: 0 | vu: outils hors human-act.py : lecture de la consigne et de mes captures, ls du dossier du siège et de ses deux dossiers parents, écriture de rapport.md ; gestes parfois envoyés en série, d'où une partie de mes touches à côté (#40, #64, #66)
defauts:
  - geste: 59 | ecran.vu: 59 | cible: icône ⋮ de « A · 인트로 16마디 » | geste.type: touche
    attendu: le panneau de la partie A · 인트로, 16 mesures | obtenu: « 파트 1 · E · 인트로 2 », 8 mesures
    symptome: incompris
    gravite: finition | revu: oui: ecran 61 | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 58 | cible: D · 브레이크 8마디 | geste.type: touche
    attendu: régler la longueur, l'écran dit « 파트를 탭해 길이를 정하세요 » | obtenu: la partie déplie ses morceaux ; la longueur est dans ⋮
    symptome: texte-faux
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 96 | ecran.vu: 96 | cible: icône ✕ de l'assistant ouvert depuis l'accueil par « 가이드와 함께 내 첫 곡 » | geste.type: touche
    attendu: revenir à l'accueil | obtenu: le dernier morceau ouvert s'affiche
    symptome: mauvais-ecran
    gravite: contourne-en-2-gestes | revu: oui: ecran 109 | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 33 | cible: 인트로 2 (mesures 1 à 8) | geste.type: touche
    attendu: le morceau commence par « 인트로 », puis « 인트로 2 » | obtenu: il commence par « 인트로 2 », « 인트로 » vient après
    symptome: incompris
    gravite: finition | revu: oui: ecran 42 | banc?: non | promesse: -
  - geste: 39 | ecran.vu: 39 | cible: 후버 | geste.type: touche
    attendu: comparer plusieurs sons à l'oreille avant de garder | obtenu: le panneau se ferme au premier choix, il faut le rouvrir pour chaque son
    symptome: perdu
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 31 | cible: Charley ouvert 1 Gabber | geste.type: touche
    attendu: un nom de son en coréen | obtenu: « Charley ouvert 1 », « Charley ouvert 2 », en français
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: Gabber Techno · 175 BPM 가장 빠른 로테르담 하드코어 | geste.type: glisse
    attendu: « 가장 빠른 » = le plus rapide de la liste | obtenu: Acidcore, dans la même famille, est à 185 BPM
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 78 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: 필인 (L à P) | geste.type: touche
    attendu: des parties qu'on distingue | obtenu: cinq « 필인 » et deux « 크래시 » sans numéro, alors que les autres en ont un
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 1 | vu: 앱이 작곡하면 너는 듣고 바꿔요 | attendu: 앱이 작곡하면 듣고 바꿔 보세요
  - ecran: 38 | vu: 밝게 · 두꺼운 | attendu: 밝은 · 두꺼운
  - ecran: 48 | vu: 고스트 베이스 | attendu: un mot de tous les jours, en mode 간단
  - ecran: 59 | vu: 벌스 추가 | attendu: un mot qui va au gabber, qui n'a pas de couplet
