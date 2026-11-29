code testé : 40329fc8d7c6ddc78db8f6c20d21ae7312c3146e
joué par : sous-agent neuf
siege: f | profil: t02213-Vf | lang: ko | device: phone411 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=t02213-Vf-1 | texte: de Bienvenue à Bravo sans impasse | ecran: 288 | tenue: non | pourquoi: chap 17 « 공유 » bloque, 3 essais (#271, #274, #287) sans sélecteur d'apps ni étape cochée, Bravo jamais vu
promesse: id=t02213-Vf-2 | texte: tout en coréen, rien en français, rien de coupé | ecran: 271 | tenue: oui | pourquoi: aucun mot français vu ; les [coupé] vus étaient en bord de liste défilante ; mais plusieurs termes faux (voir mots-faux)
promesse: id=t02213-Vf-3 | texte: « Je le fais » fait l'étape sans défaire | ecran: 235 | tenue: non | pourquoi: rien défait, mais « 직접 할게요 » ne va qu'au 드롭 (pas au 드롭 2, #233) et la feuille clap annonce « 코드: 여기서 조절 » sans changer le curseur (#245-249)
promesse: id=t02213-Vf-4 | texte: après l'export, « 공유 » ouvre le partage et coche l'étape | ecran: 273 | tenue: non | pourquoi: le M4A est créé (« ✓ 공유 준비 완료 ») puis retour au mix, aucun partage ouvert, chap 17 reste 0/1
oeil-neuf: q1 | ecran: 288 | image: 288 | but de l'écran clair (export fait, « 공유 » au milieu), mais deux boutons « 공유 » (714 et barre 1155) + « 직접 할게요 » : trois chemins, aucun n'aboutit
oeil-neuf: q6 | ecran: 288 | image: 288 | bouton « 공유 » gris contour alors que « 곡 파일 만들기 » est vert plein : l'action finale paraît secondaire
oeil-neuf: q9 | ecran: 288 | image: 288 | panneau tuto (y 750-1115) cache le bas des réglages d'export ; rien de coupé dans le texte visible
hesitations:
  - ecran: 199, 234 | cherchais: les boutons « + C/D… » ; puis le 드롭 2 pour la cymbale | regarde: panneau tuto replié ; puis sélecteur de partie en haut (352,42)
  - ecran: 277 | cherchais: pourquoi pas de Bravo | regarde: liste des chapitres : « 10 파트 이해하기 4/5 » non coché
abandon: jamais (arrêt sur blocage du partage, budget presque fini : 289 gestes)
incidents-banc:
  - geste: avant #1 | attente: lire consignes | vu: ls/cat du fichier de consignes et du dossier du siège, attente « until [ -f screen-1.png ] »
  - geste: #211-#214 | attente: appui long (roll) | vu: pas d'appui long au banc, tape/glisse ont basculé la note (contourné par « 롤 ») ; « aide » #212 compté comme regarde
  - geste: #271, #274, #287 | attente: sélecteur d'apps Android | vu: rien ; peut-être pas de cible de partage sur le banc, non prouvé
defauts:
  - geste: #271 | ecran.vu: 272-273 | cible: « 공유 » (feuille 공유할 준비 됐나요?) | geste.type: touche
    attendu: le sélecteur d'apps s'ouvre, l'étape 17 se coche, Bravo | obtenu: rendu M4A 0→100 %, retour au mix, étape 0/1 (rejoué #274 après attends 30, et #287 bouton « 공유 » du mix) | symptome: impasse finale | gravite: mission-impossible | revu: oui x3 | banc?: possible | promesse: t02213-Vf-1, t02213-Vf-4
  - geste: #185 | ecran.vu: 185-186 | cible: « 다음 → » au 5/5 du chap 10 (étape de lecture) | geste.type: touche
    attendu: chapitre fini ou avertissement | obtenu: passe au chap 11, chap 10 reste 4/5 en silence ; « 다음 챕터 » du chap 10 renvoie au 11 déjà fait, pas au 17 | symptome: chapitre non fini invisible jusqu'à la liste | gravite: contourne-en-8 (grave) | revu: oui (#277-286) | banc?: non | promesse: t02213-Vf-1
  - geste: #233 | ecran.vu: 234 | cible: « 직접 할게요 » (cymbale au 1er temps de 드롭 et 드롭 2) | geste.type: touche
    attendu: me mener aussi au 드롭 2 | obtenu: seulement 드롭 ; 드롭 2 par le sélecteur du haut | symptome: étape à moitié guidée | gravite: contourne-en-2 | revu: non | banc?: non | promesse: t02213-Vf-3
  - geste: #245 | ecran.vu: 246-249 | cible: curseur « 리버브 센드 » (feuille 패드 5 클랩) | geste.type: glisse
    attendu: après le clap, le curseur passe au 코드 comme l'étiquette « 클랩 ✓ · 코드: 여기서 조절 » | obtenu: il règle encore le clap (36 %) ; fermer et « 직접 할게요 » ouvre « 이펙트 · 코드 » | symptome: étiquette trompeuse | gravite: contourne-en-3 | revu: oui | banc?: non | promesse: t02213-Vf-3
  - geste: #198 | ecran.vu: 199 | cible: « + C · 빌드업 » etc. (chap 12) | geste.type: touche
    attendu: boutons visibles | obtenu: couverts par le panneau déplié | symptome: chevauchement | gravite: contourne-en-1 | revu: non | banc?: non | promesse: t02213-Vf-1
  - geste: #~60 | ecran.vu: 40-100 | cible: grille hi-hat/rim (chap 4) | geste.type: touche
    attendu: la case visée | obtenu: la grille saute d'environ 71 px, des touches tombent à côté | symptome: mise en page instable | gravite: contourne-en-4 (grave) | revu: oui | banc?: non | promesse: t02213-Vf-1
  - geste: #123 | ecran.vu: 123-126 | cible: effets de la piste 베이스 (chap 6, pompe) | geste.type: touche
    attendu: accès direct | obtenu: passer par 믹스 puis le nom de piste | symptome: chemin caché | gravite: contourne-en-3 | revu: non | banc?: non | promesse: t02213-Vf-3
mots-faux:
  - ecran: 17, 38 | vu: 킥: 큰북 ; 북 테두리 | attendu: 킥 ; 림샷
  - ecran: ~105 | vu: 서브 순수 / 기성 분위기 / 더트 | attendu: 퓨어 서브 / 프리셋 / 드라이브(더트 bizarre)
  - ecran: 1, ~252 | vu: 너는 (반말 dans du 해요체) ; 설정 오토메이션 | attendu: 해요체 partout ; 오토메이션 추가
  - ecran: 180, 266 | vu: 맵의 브레이크 ; 피아노는 몇 dB 뒤에 (pistes 코드/멜로디) | attendu: 구성(어레인지먼트) ; 코드·멜로디
  - ecran: 6 | vu: « 예시를 듣지 않고 건너뛰었어요 » alors que l'exemple avait été écouté | attendu: pas de reproche
  - ecran: ~45 | vu: « 707 림 » avec le kit 스튜디오 ; swing 33 % vs MPC 55-80 % confus | attendu: nom du kit réel, explication cohérente
chapitres:
1 | 템포와 키 | compris | gestes: 3-16 | tempo + D 도리안 ok
2 | 킥: 큰북 | compris | gestes: 17-29 | titre mal traduit
3 | 클랩 | compris | gestes: 30-37 | -
4 | 하이햇, 북 테두리, 스윙 | hésité | gestes: 38-102 | grille qui saute, swing confus
5 | 베이스 | compris | gestes: 103-117 | phrase copie/turnaround embrouillée
6 | 저음과 펌핑 | hésité | gestes: 118-128 | effets 베이스 cachés
7 | 피아노 스탭 | compris | gestes: 129-148 | voicings justes
8 | 아르페지오 | compris | gestes: 149-174 | -
9 | 첫 번째 파트 | compris | gestes: 175-178 | -
10 | 파트 이해하기 | hésité | gestes: 179-185, 277-283 | dernier pas sauté sans le savoir
11 | 파트를 만들어 보세요 | compris | gestes: 186-197 | fill du 드롭 2 pas confirmé
12 | 파트를 정리하세요 | hésité | gestes: 198-209 | panneau sur les boutons
13 | 트랜지션 | hésité | gestes: 210-242 | appui long, 드롭 2
14 | 이펙트 | hésité | gestes: 243-260 | étiquette du curseur
15 | 믹스 | compris | gestes: 261-267 | -
16 | 마스터링 | compris | gestes: 268-269 | 클럽 −8 LUFS ok
17 | 곡을 공유하세요 | bloqué | gestes: 270-289 | partage jamais ouvert
bravo: non | geste: - | ecran: 288
