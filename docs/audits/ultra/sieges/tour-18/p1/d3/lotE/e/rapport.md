code testé : 4f22d773b4d73a832861e857c5f539427fdaa65e
joué par : sous-agent neuf
siege: e | profil: t181-Ee | lang: zh-CN | device: phone360 | font: 130 | mode: simple
mission: premier-morceau | buts: son (atteint, écran 16), partie (atteint, écran 32), partage (atteint, écran 97)
promesse: id=P030 | texte: pas trouvé à l'écran | ecran: - | tenue: pas vue | pourquoi: je n'ai vu cette phrase ni dans l'assistant, ni dans l'aide, ni dans la visite rapide ; je n'ai pas ouvert « 我要学 »
promesse: id=P032 | texte: pas trouvé à l'écran | ecran: - | tenue: pas vue | pourquoi: aucun bouton « écouter le meilleur passage » vu dans 分享, 我的歌曲 ou le Guide ; je n'ai pas lu le bas de ces pages
perdu:
  - geste: #33 | ecran: 33 我的歌曲 + 向导 | je voulais: changer le son de la mélodie | j'ai touché: « ↗ 旋律的音色 » | attendu: le son d'une mélodie | obtenu: « 音色：Pad », le son des accords ; je n'ai pas de mélodie | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: #35 | ecran: 35 向导 | je voulais: revenir en arrière | j'ai touché: retour | attendu: l'écran d'avant | obtenu: le Guide se replie | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #37 | ecran: 37 向导 | je voulais: lire la suite du Guide | j'ai touché: « ↓ 下面还有 » | attendu: la suite de la carte | obtenu: c'est la page derrière qui défile ; il fallait « ↓ 卡片 » juste à côté | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #38 | ecran: 38 向导 | je voulais: voir le plan de mon morceau | j'ai touché: « ↓ 卡片 » | attendu: le plan tout de suite | obtenu: il est tout en bas, 4 appuis, et ses groupes se referment à chaque retour | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: #45 | ecran: 45 向导, 底鼓 | je voulais: comparer deux sons | j'ai touché: « 单独听 » | attendu: un autre son à comparer | obtenu: le kick seul en boucle ; la carte dit « 换个声音来比较 » mais n'en propose aucun | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #48 | ecran: 48 向导 | je voulais: annuler tout de suite | j'ai touché: « 取消 » du message en haut | attendu: annulé | obtenu: trop loin de mon pouce ; « 撤销 » en bas a marché | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #58 | ecran: 58 混音 + 向导 | je voulais: régler le volume de chaque piste | j'ai touché: « 帮我摆放每条音轨 » | attendu: les curseurs bougent | obtenu: la musique s'arrête, le Guide repart sur 录一段旋律, aucun message, curseurs tous « 正常 » | gestes pour m'en sortir: 16 | genre: perdu
  - geste: #79 | ecran: 79 键盘 | je voulais: enregistrer ma mélodie comme le Guide le demande | j'ai touché: « ● 录下我的旋律 » | attendu: l'enregistrement | obtenu: trop loin de mon pouce ; j'ai laissé tomber | gestes pour m'en sortir: 1 | genre: cul-de-sac
  - geste: #100 | ecran: 100 分享 | je voulais: voir ce que « ↓ 下面还有 » annonce | j'ai touché: glissé vers le haut | attendu: la suite | obtenu: rien ne bouge, deux fois | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: #107 | ecran: 107 更多 | je voulais: revenir à l'accueil | j'ai touché: « 首页 » | attendu: l'accueil | obtenu: trop loin de mon pouce | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - accueil : 1
  - choix simple ou pro : 11
  - assistant 帮我做一首 : 12
  - 我的歌曲 : 32
  - 向导 (Guide) : 33
  - choix du son 音色：Pad : 34
  - plan du Guide 计划 : 42
  - 混音 : 61
  - 键盘 : 78
  - 更多 : 81
  - 帮助 : 82
  - visite rapide 欢迎来到 BenStudio : 87
  - 分享 : 93
  - préparation du fichier : 94
  - choix de l'application d'envoi : 96
  - fichier prêt 好了 : 97
maladresses:
  - geste: #46 | touché à côté de « 保留这个声音 », le bouton venait de descendre après « 单独听 » | pas d'aide, mais rien d'abîmé ; le deuxième appui a marché
  - geste: #84 | quitté l'assistant en plein milieu avec retour, après « 我的第一首歌，跟着向导做 » et un appui sur 贝斯音乐 | l'appli m'a aidé : mon Jungle était intact, retour direct à 更多, sans message
fonctions:
  - fonction: TUT-094 | trouvee: aide | gestes: 3 | marche: oui | facile: 2 | faite: 3 | preuve: #82 | pourquoi: dans 更多 › 帮助, « 我的第一首歌，跟着向导做 » ouvre l'assistant ; « 打开我这首歌的向导 » reprend à 38 % (écran 106) ; l'assistant s'intitule 帮我做一首 et ne parle ni du Guide ni du morceau en cours
  - fonction: TUT-095 | trouvee: seul | gestes: 9 | marche: oui | facile: 4 | faite: 2 | preuve: #43 | pourquoi: replier et rouvrir est simple, mais le plan est à 4 appuis et l'en-tête garde 录一段旋律 quand je suis sur une autre étape
  - fonction: TUT-096 | trouvee: seul | gestes: 26 | marche: pas jugé | facile: 1 | faite: - | preuve: #71 | pourquoi: un ▶ apparaît à côté de la proposition après l'analyse et affiche « 无 ▸ 有 · 同样音量 » ; trouvé par chance, et le banc disait « rien ne joue » pendant ce temps
  - fonction: TUT-097 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #47 | pourquoi: message « 已完成 » et 29 → 32 % ; pour les volumes, le premier appui (#58) n'a rien montré, le second (#74) a bougé deux curseurs (−5 et −6)
  - fonction: TUT-098 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #49 | pourquoi: 撤销 en bas remet tout (32 → 29 %, et les curseurs au #75) ; le message « 已撤销：上一步操作 » ne dit pas quoi
  - fonction: TUT-101 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #33 | pourquoi: le vrai réglage s'ouvre (aussi le clavier au #77, avec le bon bouton entouré), mais « 旋律的音色 » ouvre le son du Pad
creation: en partie | ce que j'ai fait: un Jungle de 2 min 20 avec l'assistant, son du Pad passé aux cordes (弦乐), volumes posés avec le Guide, fichier M4A partagé ; ma propre mélodie n'est pas enregistrée
note-navigation: 3 | meilleur ecran: 分享 (nom, format, un gros bouton) | pire ecran: 向导 sur 混音 (l'appui ne dit rien et la carte change) | phrase: j'ai été tenu par la main jusqu'au bout, mais le Guide me perd dès que je sors de son étape.
abandon: jamais
incidents-banc:
  - geste: #71 | attente: 0 | vu: le ▶ de comparaison passe en ■ et affiche 无 ▸ 有, mais le banc écrit « rien ne joue » (écrans 72 à 74) : je ne peux pas juger la comparaison à l'oreille
  - geste: hors gestes | attente: 0 | vu: outils utilisés en dehors de human-act.py : lecture de la fiche et des consignes ; dans mon dossier de siège, `ls`, `cat`/`sed`/`head` de rapport.md, écriture de rapport.md, lecture des images ; et, vers l'écran 50, un `cat journal.txt` (fin du fichier) qui montrait des mesures du banc qu'une personne ne voit pas : aucun défaut ci-dessous ne s'appuie dessus
defauts:
  - geste: #58 | ecran.vu: 59 | cible: bouton « 帮我摆放每条音轨 » | geste.type: touche
    attendu: les volumes se règlent, ou un message dit d'attendre | obtenu: la musique s'arrête, le Guide passe à 录一段旋律, aucun message, curseurs inchangés (61) ; « 向导正在听每条音轨… » ne se lit qu'en revenant sur la carte (69) ; le second appui, au #74, a marché
    symptome: sans-aide | gravite: contourne-en-16-gestes | revu: non | banc?: temps | promesse: -
  - geste: #79 | ecran.vu: 80 | cible: bouton ● «  录下我的旋律 » | geste.type: touche
    attendu: pouvoir lancer l'enregistrement d'une main, c'est l'étape que le Guide demande | obtenu: trop loin du pouce gauche, un seul essai ; étape laissée de côté, elle n'était pas dans mes buts
    symptome: hors-pouce | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #100 | ecran.vu: 101 | cible: bouton « ↓ 下面还有 » | geste.type: glisse
    attendu: la page 分享 descend et montre la suite annoncée | obtenu: rien ne bouge en glissant depuis le bas de la page, deux fois ; le bouton lui-même est en haut, hors de mon pouce, pas essayé
    symptome: rien | gravite: finition | revu: oui: ecran 102 | banc?: non | promesse: -
  - geste: #88 | ecran.vu: 89 | cible: texte « 顶部的 ⋮：你的项目、Live、Remix、设置和帮助。 » | geste.type: touche
    attendu: ⋮ en haut, avec Live et Remix dedans | obtenu: ⋮ 更多 est en bas de l'écran et son menu ne montre ni Live ni Remix ; la liste des onglets oublie aussi 混音
    symptome: texte-faux | gravite: finition | revu: oui: ecran 104 | banc?: non | promesse: -
  - geste: #87 | ecran.vu: 88 | cible: texte « ↶ ↷ 撤销和重做：随时都能回退。 » | geste.type: touche
    attendu: annuler et refaire dans la barre du haut, comme le titre « 顶部栏 » le dit | obtenu: ils sont en bas de l'écran
    symptome: texte-faux | gravite: finition | revu: oui: ecran 92 | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 34 | cible: bouton « ↗ 旋律的音色 » | geste.type: touche
    attendu: le son de la mélodie | obtenu: « 音色：Pad », le son des accords, dans un morceau sans piste de mélodie
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #37 | ecran.vu: 38 | cible: texte « ↓ 下面还有 » | geste.type: touche
    attendu: la suite de la carte du Guide | obtenu: la page derrière défile ; rien ne distingue ce bouton de « ↓ 卡片 »
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #45 | ecran.vu: 46 | cible: texte « 换个声音来比较 » | geste.type: touche
    attendu: un autre son à essayer dans la carte | obtenu: aucun autre son proposé, seulement 保留这个声音
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 20 | cible: bouton « 中 约 2 分 20 秒 » | geste.type: touche
    attendu: une seule durée | obtenu: la phrase dessous dit « 一首约 3 分钟的曲子 » ; le morceau fait 2 min 20
    symptome: texte-faux | gravite: finition | revu: oui: ecran 31 | banc?: non | promesse: -
  - geste: #17 | ecran.vu: 18 | cible: texte « Sélection Drum & bass, Jungle（20.4 MB） » | geste.type: touche
    attendu: tout en chinois | obtenu: « Sélection » est resté en français
    symptome: texte-faux | gravite: finition | revu: oui: ecran 21 | banc?: non | promesse: -
mots-faux:
  - ecran: 18 | vu: Sélection Drum & bass, Jungle | attendu: un mot chinois à la place de « Sélection »
  - ecran: 22 | vu: 底鼓（底鼓） | attendu: 底鼓, une seule fois
  - ecran: 27 | vu: 叮叮镲（叮叮镲） | attendu: 叮叮镲, une seule fois
  - ecran: 84 | vu: 鼓 & 贝斯 | attendu: Drum & bass, comme le nom de la carte juste au-dessus
