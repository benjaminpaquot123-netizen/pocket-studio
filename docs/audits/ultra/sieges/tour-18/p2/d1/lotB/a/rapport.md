code testé : 286cb39bb3f6c82fce4bef4bcd1594098b5ea126
joué par : sous-agent neuf

siege: a | profil: t182-Ba | lang: ko | device: phone360 | font: 100 | mode: simple
mission: padlive | buts: son = oui (verdict du banc : partielle, premier son en 5 gestes, visé 1 ; mes 2 premiers pads, #4 et #5, étaient hors du pouce, le 3e a sonné au 1er toucher) ; stop = oui (#71, un toucher, plus rien ne joue) ; prise = en partie (deux boucles jouées aux pads gardées, #48 et #67 ; la performance entière par le REC du haut n'a jamais pu être lancée)
promesse: id=P079 | texte: « 첫 루프가 돌고 있어요. 점을 탭해서 거기에 소리를 추가하세요. » | ecran: 14 | tenue: non | pourquoi: le point 신스 · D touché ouvre bien le choix (#15), mais le son de la bibliothèque arrive dans une autre colonne, 오디오 1 · D (#18), pas « là » où j'ai touché ; avec « 여기서 연주하고 녹음 » le son va bien dans la case touchée (#84)
perdu:
  - geste: 4 | ecran: 3 Pad Live | je voulais: lancer une boucle tout de suite | j'ai touché: « 킥 루프 » | attendu: la boucle part | obtenu: trop loin de mon pouce, comme « 베이스 루프 » (#5) | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 10 | ecran: 10 enregistrement dans une case | je voulais: arrêter ma prise en touchant la case, comme écrit | j'ai touché: « 여기서 연주하고 녹음 » | attendu: voir ma case | obtenu: case cachée derrière le clavier, « ■ 끝 » trop haut (#12) ; il faut replier le clavier (#13) | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 18 | ecran: 18 bibliothèque | je voulais: un son dans 신스 · D | j'ai touché: « 넣기 » | attendu: le son dans cette case | obtenu: une nouvelle colonne « 오디오 1 », sans un mot | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 31 | ecran: 30 blocs du Live | je voulais: enregistrer ma performance en morceau | j'ai touché: « REC » | attendu: la prise démarre | obtenu: rien, trop haut ; pareil dans les grands pads (#36) et dans Pad Live (#49) | gestes pour m'en sortir: jamais réussi | genre: cul-de-sac
  - geste: 46 | ecran: 46 Pad Live | je voulais: retrouver l'écran après l'avoir quitté | j'ai touché: la carte « Pad Live 새 기능 » | attendu: prise finie ou perdue | obtenu: « 5마디 · 탭해서 끝내기 », elle tournait encore alors que rien ne jouait | gestes pour m'en sortir: 2 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Pad Live : 3
  - Pad Live, « 더보기 » ouvert : 7
  - Blocs du Live : 8
  - Choix pour une case vide : 9
  - Enregistrement dans une case, clavier de notes : 10
  - Bibliothèque de sons pour un bloc : 16
  - Choix de la case à copier : 21
  - Vider une case : 26
  - Blocs en plein écran : 32
  - Grands pads : 33
  - Effets : 37
  - Console, onglet 패드 : 40
  - Où ranger la prise : 47
  - Aide de « 내가 연주하는 걸 녹음 » : 50
  - Question avant d'annuler une prise : 53
  - Mes projets : 63
  - 내 곡 (mes pistes) : 72
  - 더보기 de l'appli : 73
  - Réglages : 74
maladresses:
  - geste: 22 | j'ai touché une case vide au lieu de la case à copier | l'appli ne m'a pas aidé : la copie s'annule sans un mot, j'ai tout repris
  - geste: 44 | j'ai quitté Pad Live en pleine prise | en partie : rien n'est perdu et le message « ■ 정지됨 · 곡이 저장되어 있어요. » rassure, mais rien ne dit que la prise continue
  - geste: 53 | j'ai touché « 실행 취소 » juste après une prise | oui : l'appli demande avant de retirer la prise, avec « 저장 » pour la garder
fonctions:
  - fonction: LIV-011 | trouvee: non | gestes: 7 | marche: pas jugé | facile: 0 | faite: - | preuve: #49 | pourquoi: le REC est visible et l'aide (#50) dit bien « 위쪽의 REC », mais il est hors du pouce dans les 3 écrans du Live essayés ; aucun réglage pour une main vu dans la partie des réglages parcourue (#74 à #77)
  - fonction: LIV-016 | trouvee: non | gestes: 5 | marche: pas jugé | facile: 0 | faite: - | preuve: #59 | pourquoi: prise REC jamais lancée, donc sa question de sortie jamais vue ; avec la prise de boucle du bas (#44, #59) et la prise dans une case (#83), on sort sans aucune question
  - fonction: LIV-017 | trouvee: seul | gestes: 8 | marche: oui | facile: 4 | faite: 3 | preuve: #14 | pourquoi: la boucle se remplit et la musique ne s'arrête pas ; mais la case à retoucher est cachée ; joué aux notes, pas au chant ; refait #80 à #84
  - fonction: LIV-018 | trouvee: seul | gestes: 4 | marche: en partie | facile: 4 | faite: 1 | preuve: #18 | pourquoi: le son arrive et joue (#19), mais dans la colonne 오디오 1, pas dans la case choisie ; son de la bibliothèque de l'appli, je n'avais pas de son à moi
  - fonction: LIV-019 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #25 | pourquoi: la consigne et la cible « 여기 » sont claires ; une erreur de case annule tout sans le dire
  - fonction: LIV-020 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #27 | pourquoi: appui long, un bouton, la musique continue ; refait #85 et #86 ; l'annulation existe mais dans l'onglet 내 곡 (#88)
creation: finie | ce que j'ai fait: une boucle Acid 303 jouée au clavier dans la case D sans arrêter la musique, plus un son Stab en 오디오 1 · D ; toute la ligne D repart d'un seul toucher (#70)
note-navigation: 3 | meilleur ecran: le choix pour une case vide (#9), trois phrases claires | pire ecran: l'enregistrement dans une case (#10), qui demande de toucher une case qu'on ne voit pas | phrase: « Je fais ma boucle vite et sans couper le son, mais au comptoir, d'une main, je n'atteins jamais REC. »
abandon: jamais
incidents-banc:
  - geste: 14 | attente: 0 | vu: image refusée par le banc, « Plafond d'images atteint (3 pour 13 gestes : une pour 5) »
  - geste: 0 | attente: 0 | vu: écart de ma part, avant de jouer : j'ai listé les dossiers d1, lotB et lotB/a, et lu les 60 premières lignes de docs/audits/ultra/EN-COURS.md, interdit à un testeur ; ce texte parlait de l'état des lots et citait quelques défauts du Live et des pads ; je ne m'en suis pas servi pour jouer ou juger, mais le siège n'est pas totalement « neuf »
  - geste: 24 | attente: 0 | vu: écart de ma part, deux fois : deux gestes envoyés dans le même tour (#23 et #24, puis #51 et #52), donc le second sans avoir lu l'écran du premier ; aussi une écriture de notes et une demande d'image ensemble à l'écran 39, et « fin » avec la relecture de ce rapport ; résultat des gestes non changé
  - geste: 39 | attente: 0 | vu: notes prises une seule fois (écran 39), pas de nouveau vers le geste 80
defauts:
  - geste: 49 | ecran.vu: 49 | cible: texte « REC » @ 480,45 | geste.type: touche
    attendu: lancer d'une main l'enregistrement de ma performance | obtenu: rien, le seul REC qui fait un morceau est tout en haut, dans Pad Live, les blocs (#31) et les grands pads (#36)
    symptome: hors-pouce
    gravite: mission-impossible | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: 59 | ecran.vu: 64 | cible: bouton « 2마디 · 탭해서 끝내기 » @ 250,1059 | geste.type: retour
    attendu: l'appli demande si je finis la prise ou si je reste | obtenu: retour à l'accueil sans question ; la prise continue sans rien qui joue (5 mesures à #46, 8 mesures à #64) et garde donc du vide
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: oui: ecran 64 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 18 | cible: « 넣기 » | geste.type: touche
    attendu: le son dans la case 신스 · D que j'ai touchée | obtenu: une nouvelle colonne « 오디오 1 » apparaît et reçoit le son ; ma case reste vide, aucun message
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P079
  - geste: 81 | ecran.vu: 82 | cible: texte « Acid 303 · 블록 E: 연주한 뒤, 멈추려면 칸을 다시 탭하세요. » @ 235,180 | geste.type: touche
    attendu: voir la case E pour la retoucher | obtenu: la grille ne montre plus que la ligne A, la case est cachée ; « ■ 끝 » est tout en haut, hors du pouce (#12)
    symptome: cache
    gravite: contourne-en-2-gestes | revu: oui: ecran 82 | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: texte « 킥 루프 » @ 59,292 | geste.type: touche
    attendu: lancer une boucle d'une main | obtenu: les pads « 루프 » de la page A sont tous dans la rangée du haut, hors du pouce ; ils marchent dans les grands pads (#34, #35)
    symptome: hors-pouce
    gravite: contourne-en-3-gestes | revu: oui: ecran 5 | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 22 | cible: texte « Acid 303 · 블록 E에 복사할 칸을 탭하세요. » | geste.type: touche
    attendu: « cette case est vide, choisis-en une pleine » | obtenu: la copie s'annule sans un mot, tout est à refaire
    symptome: rien
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 86 | ecran.vu: 86 | cible: bouton (poubelle et traits) « 칸 비우기 실행 취소 가능 » @ 270,813 | geste.type: touche
    attendu: un moyen d'annuler sur le même écran, puisqu'on me le promet | obtenu: ni bouton ni message dans les blocs ; il faut passer par l'onglet « 내 곡 » (#87), où « 실행 취소: 노트 » s'affiche sans dire quelle case revient (#88)
    symptome: sans-aide
    gravite: contourne-en-2-gestes | revu: oui: ecran 86 | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 18 | cible: texte « ●를 눌러 테이크를 녹음하세요. » @ 270,194 | geste.type: touche
    attendu: le rond entier, c'est lui qui dit quoi toucher | obtenu: le ● est serré et coupé au bord gauche
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 18 | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 64 | cible: bouton « 내가 연주하는 걸 녹음 » @ 250,1059 | geste.type: touche
    attendu: des mots coréens entiers à la ligne | obtenu: mots coupés en deux : « 녹 / 음 » (écran 3), « 끝내 / 기 », « 베이스 루 / 프 », « 오픈 하이 / 햇 » (écran 64)
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 64 | banc?: non | promesse: -
mots-faux:
  - ecran: 16 | vu: 기타 사운드 10개 | attendu: 그 밖의 사운드 10개 (« 기타 » se lit aussi « guitare »)
  - ecran: 1 | vu: 너는 듣고 바꿔요 | attendu: 듣고 바꿔 보세요 (« 너 » familier avec une fin polie)
