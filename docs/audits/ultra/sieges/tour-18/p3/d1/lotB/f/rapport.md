code testé : edd52d64f78d0a12bd7f1bca31f5b0cea4dddcd4
joué par : sous-agent neuf

siege: f | profil: t183-Bf | lang: ko | device: phone | font: 100 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P038 | texte: 파트를 복제해서 바꿔 보세요: 벌스, 후렴. 이름을 붙이면 찾기 쉬워요. | ecran: 62 | tenue: oui | pourquoi: partie copiée en deux gestes (écran 13), rythme changé sans toucher au couplet (écrans 17 et 19), noms « 후렴 » et « 벌스 » donnés par des boutons tout prêts (écrans 25 et 29) ; la phrase elle-même, je ne l'ai lue qu'à la fin, dans le guide
perdu:
  - geste: 38 | ecran: 38 재생 시작 위치… | je voulais: faire tourner le refrain en boucle pendant le réglage | j'ai touché: 3 · 후렴 | attendu: la boucle passe sur le refrain | obtenu: la boucle s'arrête et le morceau joue depuis le refrain | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 33 | ecran: 34 믹스 | je voulais: retrouver mes pistes dans les volumes | j'ai touché: 믹스 | attendu: seulement ce que j'ai mis (la batterie) | obtenu: aussi « Acid 303 » et « 신스 », que je n'ai jamais ajoutés ; je ne savais pas ce que c'était avant de lire le guide (écran 55) | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 48 | ecran: 48 내 곡 | je voulais: voir à quoi ressemble une partie vide | j'ai touché: + 빈 새 파트 | attendu: une partie C sans nom | obtenu: une partie déjà nommée « C · 브리지 », nom que je n'ai pas choisi | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - accueil : 1
  - 간단 또는 프로? : 2
  - 리듬 : 3
  - 편집할 파트 (menu) : 12
  - 내 곡 : 20
  - feuille de la partie (파트 2 · B) : 22
  - nom de la partie : 23
  - 믹스 : 34
  - 재생 시작 위치… (menu) : 38
  - 가이드 : 55
maladresses:
  - geste: 8 | j'ai posé un coup de caisse claire sur la mauvaise case | aidé : retoucher la case l'enlève tout de suite
  - geste: 44 | j'ai touché « 지우기 » en réglant le refrain : toutes les charlestons effacées sans question | aidé : « 실행 취소 » a tout remis en un geste, message « 실행 취소: 드럼 » clair
  - geste: 48 | j'ai ajouté une partie vide puis changé d'avis | aidé : l'annulation l'enlève, mais son message parle d'accords
fonctions:
  - fonction: MOR-045 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #12 | pourquoi: menu « 파트: A » puis « + 새 파트 (A 복사) », copie faite sans quitter le Rythme ; la partie vide n'est proposée que dans 내 곡 (#48), pas dans ce menu
  - fonction: ACC-068 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: le même menu au-dessus des pads change de partie, et le couplet était resté intact
  - fonction: MOR-040 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #31 | pourquoi: « 아래로 » a mis le refrain en 3e place ; mais le bouton est tout en bas d'une longue feuille
  - fonction: RYT-004 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #9 | pourquoi: un toucher pose le coup, un second l'enlève (posé #8, retiré #9)
  - fonction: MOR-087 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #39 | pourquoi: « ▶ 파트 반복 » fait tourner la partie pendant que je bouge les volumes (#40) ; le bandeau dit encore « 루프 중 » une fois arrêté
  - fonction: MOR-088 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #34 | pourquoi: le curseur de la batterie est passé de « 보통 » à « −5 » en un glissé, la valeur s'affiche dessous (son non jugé)
creation: finie | ce que j'ai fait: couplet kick et caisse claire, copié en refrain avec des charlestons en plus, les deux nommés, refrain placé à la fin : « 구성: 벌스 ×2 → 후렴 » (écran 48)
note-navigation: 4 | meilleur ecran: 리듬 | pire ecran: feuille de la partie (écran 22) | phrase: Copier mon couplet et le changer, c'était évident ; pour le nommer ou le déplacer, il faut aller chercher tout en bas d'une longue liste.
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: aucun incident de banc. Outils utilisés hors human-act.py : lecture du brief et des consignes, ls/cat de mon dossier de siège, lecture de mes captures, écriture de ce rapport ; après « fin » : relecture de mon journal, de mes écrans et de ma propre conversation, et une recherche qui a affiché par erreur des extraits de la consigne d'un autre tour (tour-8, aucun rapport de siège)
defauts:
  - geste: 49 | ecran.vu: 50 | cible: icône ↶ « 실행 취소 » @ 72,1062 | geste.type: touche
    attendu: un message qui dit que l'ajout de la partie est annulé | obtenu: la partie disparaît bien, mais le message dit « 실행 취소: 코드 » (accords), alors que je n'ai touché à aucun accord
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 52 | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 36 | cible: icône (flèches en boucle) « 벌스 루프 중 1/1마디 » ▾ @ 230,114 | geste.type: touche
    attendu: après « ■ 정지 », le bandeau ne dit plus que ça tourne | obtenu: plus rien ne joue, mais le bandeau dit toujours « 벌스 루프 중 »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 4 | cible: bouton « 4 » [coupé, état « 비어 있음 »] @ 325,994 | geste.type: touche
    attendu: voir les 16 cases en entier | obtenu: la deuxième rangée de cases est coupée par la barre du bas ; elle reste touchable, il faut défiler pour la voir entière
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 9 | banc?: non | promesse: -
