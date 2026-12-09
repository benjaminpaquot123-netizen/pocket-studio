code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: a | profil: t15-Ca | lang: ko | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: 바로 드럼 앤 베이스처럼 울리도록 준비됐어요: “Drum & bass” 킷, 몇몇 패드에 이펙트(“FX”), “드럼”에 컴프레서, 새츄레이션, 클리퍼, 왼쪽이나 오른쪽 패드(“L 30”, “R 45”). | ecran: 24 | tenue: oui | pourquoi: kit « 킷: Drum & bass » affiché, badges FX sur 킥, 스네어, 림, pads L/R visibles ; compresseur/saturation de la piste non vérifiés (pas allé dans Mix)
promesse: id=P059 | texte: 성공 다음 단계 / 잘했어요, 성공이에요! / 잘했어요, 챕터 완료! | ecran: 13 | tenue: oui | pourquoi: chaque étape réussie est saluée (tempo 174 écran 13, clé F mineur écran 22, kick écran 29, chapitres écrans 23 et 31)
promesse: id=P062 | texte: 보여 주세요 | ecran: 16 | tenue: oui | pourquoi: l'appli ouvre la feuille « 곡의 키 » et choisit elle-même 마이너 + F, puis « 됐어요. 원래대로 돌려놓는 중… » remet tout et me laisse « 직접 해볼게요 »
hesitations:
  - ecran: 28 | cherchais: pourquoi l'étape kick ne valide pas alors que les 2 cases pointillées sont remplies | regarde: compteur « 1/2 » puis bouton « 2마디로 바꾸기 », le texte ne dit pas qu'il faut passer à 2 mesures
  - ecran: 34 | cherchais: comment poser une ghost note à 35 % comme le dit la consigne | regarde: un toucher pose 100 % ; l'appli ne l'explique qu'à la fin (écran 44, appui long puis « 부드럽게 »)
  - ecran: 53 | cherchais: la croix pour fermer la fenêtre « 히트 8 » | regarde: la fenêtre s'est décalée vers la droite par rapport à « 히트 3 », la croix n'est plus au même endroit
abandon: ecran 53 | parce que le banc a fini le siège tout seul (« rien ne change, 5 écrans identiques ») pendant que je cherchais à fermer la fenêtre « 히트 8 »
incidents-banc:
  - geste: 53 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » ; siège arrêté au geste ~53 sur 250, chapitre 3 en cours (mes touches sur l'ancienne position de la croix et du bouton 부드럽게 ne changeaient rien) ; impossible de savoir si le toucher sur ✕ @ 534,460 a marché
  - geste: 49 | attente: 0 | vu: j'ai enchaîné plusieurs gestes dans une même commande Bash (boucle) pour gagner du temps ; aucun autre outil que human-act.py utilisé sur le dépôt (Read seulement sur mes captures du dossier du siège)
defauts:
  - geste: 29 | ecran.vu: 28 | cible: bouton ⊕ «   2마디로 바꾸기 » @ 294,813 | geste.type: touche
    attendu: la consigne dit qu'il faut aussi passer en 2 mesures, ou l'étape se valide après les 2 cases pointillées | obtenu: les 2 cases remplies, rien ne se passe, seul « 1/2 » dans l'en-tête ; j'ai deviné le bouton
    symptome: sans-aide | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 34 | cible: texte « 직접 해 보세요: “스네어” 패드에서 2마디의 점선 칸을 탭하세요. 2박과 4박, 그 주변의 고스트 노트(o, 35% 정도)… » [coupé] | geste.type: touche
    attendu: savoir dès la consigne comment faire une ghost note à 35 % (ou case pointillée qui pose directement une note douce) | obtenu: le toucher pose « 세기 100 % » ; l'explication (appui long + 부드럽게) n'arrive qu'après avoir tout rempli (écran 44), soit 3 gestes de plus par note
    symptome: sans-aide | gravite: contourne-en-15-gestes | revu: non | banc?: non | promesse: -
  - geste: 48 | ecran.vu: 53 | cible: icône ✕ @ 534,460 / texte « 히트 8 » @ 273,460 | geste.type: appui-long
    attendu: la fenêtre de réglage d'une frappe s'ouvre au même endroit à chaque fois, entière dans l'écran | obtenu: pour « 히트 8 » la fenêtre est décalée de ~30 px vers la droite (bord droit hors de l'écran, croix déplacée) alors que « 히트 3 » était bien placée ; mes touches sur la croix tombent à côté
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 11 | cible: bouton « 140 » @ 355,678 | geste.type: touche
    attendu: (maladresse volontaire : mauvais tempo) le tuto me dit que 140 n'est pas 174 | obtenu: la feuille se ferme, la carte du tuto se replie sur la consigne, aucun mot sur l'erreur ; je m'en sors en rouvrant le BPM (1 geste de plus) — aide correcte mais muette
    symptome: sans-aide | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 8 | cible: bouton ▶ «  예시 듣기 » @ 294,894 | geste.type: touche
    attendu: écouter l'exemple ne touche pas à mon projet | obtenu: après l'écoute, « 실행 취소 » devient actif et le pad « 스튜디오 킥 FX » devient « 킥 FX » : on dirait que l'écoute a modifié le projet
    symptome: incompris | gravite: finition | revu: non | banc?: son | promesse: -
  - geste: 7 | ecran.vu: 7 | cible: bouton « 120  BPM » @ 73,114 | geste.type: touche
    attendu: en choisissant « Drum & bass 174 BPM », le projet démarre à 174 | obtenu: le projet est à 120 ; le tuto l'explique (« 새 곡은 120 BPM에서 시작해요 ») et en fait un exercice, donc acceptable, mais surprenant après avoir lu « 174 BPM » sur le bouton du style
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 26 | vu: two-step | attendu: 투스텝
  - ecran: 14 | vu: 직접 할게요 (bouton) / 직접 해볼게요 (écran 19) | attendu: le même libellé partout
