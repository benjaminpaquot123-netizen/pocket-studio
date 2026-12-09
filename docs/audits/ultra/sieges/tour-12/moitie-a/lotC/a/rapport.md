code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: a | profil: t12-Ca confirme-coreen-tuto-pro | lang: ko | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1 (oui, écran 25), chap3 (non : siège fermé par le banc à l'écran 56, au milieu du 3e chapitre « 스네어 »), bravo (non, pas atteint)
promesse: id=P056 | texte: « 바로 드럼 앤 베이스처럼 울리도록 준비됐어요: “Drum & bass” 킷, 몇몇 패드에 이펙트(“FX”), “드럼”에 컴프레서, 새츄레이션, 클리퍼, 왼쪽이나 오른쪽 패드(“L 30”, “R 45”)… » | ecran: 26 | tenue: oui | pourquoi: kit « 킷: Drum & bass » chargé, badges FX sur 킥/스네어/림, badges L/R sur plusieurs pads dès l'écran 7 (compresseur du bus non vérifié)
promesse: id=P059 | texte: « 잘했어요, 성공이에요! » / « 잘했어요, 챕터 완료! » | ecran: 11 | tenue: oui | pourquoi: dit dès que le tempo passe à 174 (même réglé par le bouton BPM du haut, hors « 직접 할게요 »), aussi écrans 24, 25, 32, 36
promesse: id=P062 | texte: « 보여 주세요 » | ecran: 14 | tenue: oui | pourquoi: la feuille « 곡의 키 » s'ouvre et l'appli choisit seule 마이너 + F, puis « 됐어요. 원래대로 돌려놓는 중… » et me laisse refaire (écran 16-17)
hesitations:
  - ecran: 2 | cherchais: le tuto (« 배울래요 ») | regarde: caché sous « ↓ 4개 더 » puis il faut encore faire défiler (écran 3) pour le trouver
  - ecran: 31 | cherchais: quoi faire après les 2 cases pointillées du kick (plus rien à taper, pas de message) | regarde: « 1/2 » dans l'en-tête ; j'ai deviné qu'il fallait « 2마디로 바꾸기 »
  - ecran: 47 | cherchais: comment faire les ghost notes à 35 % (les cases pointillées posent toutes à 100 %) | regarde: le texte d'aide n'arrive qu'après toutes les cases ; consigne de départ coupée (« 계속 읽기 »)
abandon: ecran 56 | parce que le banc a fermé le siège (5 écrans identiques) : mes touches pour fermer la bulle « 히트 8 » visaient l'ancienne place du ✕ (503,397) alors qu'elle est à 534,397 sur cette bulle ; faute de ma part, pas de l'appli
incidents-banc:
  - geste: 56 | attente: 0 | vu: siège fermé « rien ne change (5 écrans identiques) » après une série de gestes enchaînés à l'aveugle (ma faute) ; chap3 et bravo non joués pour cette raison
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read des 2 captures de mon siège (écrans 17 et 32), boucles bash/grep/cat sur la sortie de human-act.py, un fichier temporaire last.txt dans mon dossier de siège (effacé), ls/tail de mon dossier de siège (journal.txt) pour retrouver les numéros de geste
defauts:
  - geste: 20 | ecran.vu: 21 | cible: texte « 직접 해 보세요: 키를 F 마이너로 맞추세요. … » | geste.type: touche
    attendu: maladresse volontaire : je ferme la feuille avec F 메이저 au lieu de F 마이너 ; le tuto devrait dire « pas encore : c'est 마이너 qu'il faut »
    obtenu: aucun message, la carte répète la même consigne comme si rien n'avait été fait ; il faut deviner son erreur
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: texte « 곡의 키: F · 메이저 » | geste.type: touche
    attendu: en rouvrant la feuille, les boutons « 메이저 » et « F » sont marqués comme choisis (comme le dit l'en-tête)
    obtenu: en-tête « 곡의 키: F · 메이저 » mais aucun bouton sélectionné ; après « 마이너 » (écran 23) l'en-tête reste « F · 메이저 » et F n'est pas marqué
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 29 | ecran.vu: 31 | cible: texte « 킥 2/17장 · 3/4단계 · 1/2 · 프로 » | geste.type: touche
    attendu: les 2 cases pointillées posées, le tuto dit la suite (passer à 2 mesures)
    obtenu: plus de compteur de cases, aucun message ; il faut deviner que « 2마디로 바꾸기 » est la 2e moitié de l'étape
    symptome: sans-aide
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P059
  - geste: 33 | ecran.vu: 34 | cible: texte « 곡에 이 단계에서 필요한 것이 이미 있었어요: 건드릴 것이 없어요. » | geste.type: touche
    attendu: après mon retour en arrière puis « 다음 단계 », l'étape que je viens de réussir est marquée « réussie / déjà faite par toi »
    obtenu: le tuto dit que le morceau « avait déjà » ce qu'il fallait et qu'il n'y a rien à toucher, alors que c'est moi qui ai posé les kicks : phrase fausse
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 37 | ecran.vu: 47 | cible: texte « 아직 부드럽게 할 타격이 있어요(칸 1마디: 8, 10; 2마디: 3, 8, 15): 각각 길게 누른 뒤 “부드럽게”. » | geste.type: touche
    attendu: les cases pointillées des ghost notes (« o, 35% ») se posent déjà douces, ou la consigne le dit avant que je tape
    obtenu: toutes posées à 100 %, puis 5 notes à adoucir une par une (appui long + « 부드럽게 » + fermer = 15 gestes) ; la consigne de départ est coupée (« 계속 읽기 »)
    symptome: incompris
    gravite: contourne-en-15-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 28 | vu: two-step | attendu: 투스텝
