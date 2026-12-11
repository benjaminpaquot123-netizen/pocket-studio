code testé : 17ed798bb23587106afd1c4e43e84f429898544d
joué par : sous-agent neuf
siege: c | profil: t16-Ic confirmee-coreenne-tuto-pro | lang: ko | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: 바로 드럼 앤 베이스처럼 울리도록 준비됐어요: “Drum & bass” 킷, 몇몇 패드에 이펙트(“FX”), “드럼”에 컴프레서, 새츄레이션, 클리퍼, 왼쪽이나 오른쪽 패드(“L 30”, “R 45”). | ecran: 33 | tenue: oui | pourquoi: kit « 킷: Drum & bass », badges FX sur 킥, 스네어, 림 et pads L/R visibles dès l'écran 15/20 (compresseur du bus non vérifié)
promesse: id=P059 | texte: 성공 다음 단계 / 성공! 곡의 색깔을 골랐어요. / 잘했어요, 챕터 완료! | ecran: 22 | tenue: oui | pourquoi: dès 174 BPM réglé puis F mineur (écran 31), le tuto valide l'étape et le chapitre
promesse: id=P062 | texte: 보여 주세요 | ecran: 26 | tenue: oui | pourquoi: l'appli ouvre la feuille de tonalité et règle seule 마이너 puis F ; ensuite elle remet « 없음 » sans le dire (voir défaut)
hesitations:
  - ecran: 28 | cherchais: si « 보여 주세요 » avait fait l'étape à ma place | regarde: la carte redemande « 직접 해볼게요 », pas de 성공 ; en rouvrant, la tonalité est revenue à « 없음 »
  - ecran: 40 | cherchais: comment finir l'étape après la mesure 1 du kick | regarde: seul un petit « 2마디 · 2칸 → » indique d'aller à la mesure 2 ; la carte repliée dit « 예시를 듣지 않고 건너뛰었어요 » au lieu de la consigne
  - ecran: 51 | cherchais: comment poser les ghost notes à 35 % demandées | regarde: les cases pointillées posent tout à 100 % ; la façon (appui long, « 부드럽게 ») n'est dite qu'après, écran 57
abandon: ecran 67 | parce que le panneau « 히트 8 » ne se ferme plus (✕ touché deux fois, écran identique) et le banc a clos le siège (5 écrans identiques) ; chap3 et bravo non atteints
incidents-banc:
  - geste: 68 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » ; le siège refuse ensuite tout geste (retour compris), impossible de changer d'écran pour confirmer
defauts:
  - geste: 67 | ecran.vu: 67 | cible: icône ✕ @ 534,209 | geste.type: touche
    attendu: le panneau « 히트 8 » (벨로시티/롤) se ferme comme celui de « 히트 3 » (✕ @ 503,209, écran 61) | obtenu: rien ne change, panneau toujours ouvert après deux touches ; le banc clôt le siège
    symptome: rien | gravite: mission-impossible | revu: non | banc?: gel | promesse: -
  - geste: 6 | ecran.vu: 6 | cible: icône ← @ 60,48 (liste des styles « 스타일을 고르세요 ») | geste.type: retour
    attendu: revenir au choix « 간단 또는 프로? » après avoir touché 간단 par erreur | obtenu: atterrit dans le studio d'un autre projet (« 내 첫 비트 ») en mode 간단 ; il faut le badge mode puis l'accueil puis « 4개 더 », défiler, 배울래요 à nouveau
    symptome: mauvais-ecran | gravite: contourne-en-6-gestes | revu: non | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 20 | cible: bouton « 140 » @ 355,678 | geste.type: touche
    attendu: le tuto signale que 140 n'est pas 174 (maladresse volontaire) | obtenu: la feuille se ferme, la carte se replie sur la consigne, aucun mot sur l'erreur ; il faut deviner de rouvrir « 140 BPM »
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P059
  - geste: 29 | ecran.vu: 29 | cible: icône (doigt qui touche) «  직접 해볼게요 » @ 472,978 | geste.type: touche
    attendu: après « 보여 주세요 », savoir si la démo est gardée ou annulée | obtenu: F 마이너 réglé par la démo puis remis à « 곡의 키: 없음 » sans aucun message ; on croit que c'est fait
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: P062
  - geste: 51 | ecran.vu: 57 | cible: texte « 직접 해 보세요: “스네어” 패드에서 2마디의 점선 칸을 탭하세요. 2박과 4박, 그 주변의 고스트 노트(o, 35% 정도)… » | geste.type: touche
    attendu: les cases pointillées des ghost notes se posent vers 35 %, ou la consigne dit d'emblée comment | obtenu: tout à « 세기 100 % » ; seulement après les 9 cases, nouvelle consigne d'appui long + « 부드럽게 », qui donne 20 % (pas 35 %)
    symptome: incompris | gravite: contourne-en-10-gestes | revu: non | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 38 | cible: icône « 예시를 듣지 않고 건너뛰었어요. 읽기 » ⌃ @ 294,977 | geste.type: touche
    attendu: la carte repliée montre la consigne de l'étape (cases 1 et 11 du kick) | obtenu: elle ne montre que le reproche « vous avez sauté l'exemple »
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 16 | cible: bouton ▶ «  예시 듣기 » @ 294,894 | geste.type: touche
    attendu: écouter l'exemple ne change pas mon projet | obtenu: « 실행 취소 » devient actif et le pad « 스튜디오 킥 » devient « 킥 »
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 13 | cible: texte « 스타일을 고르세요 » | geste.type: touche
    attendu: la liste des styles rappelle le niveau choisi (간단 ou 프로) | obtenu: écrans 5 et 13 identiques, rien ne dit quel tuto va partir
    symptome: sans-aide | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: -
mots-faux:
  - ecran: 37 | vu: two-step | attendu: 투스텝
  - ecran: 35 | vu: 계속 프로 내 프로젝트 1 1마디 루프 | attendu: mention du tuto en cours (2/17장 킥)
