code testé : 18777196419e37cf09d6ead906f340878c7a661c
joué par : sous-agent neuf

siege: c | profil: t183-Ic | lang: zh-CN | device: phone360 | font: 100 | mode: pro
mission: exports | buts: spotify, club, retrouve
promesse: id=P099 | texte: 文件的制作方式：采样率和位深（48 kHz、24 位几乎总是够用）、导出的部分、开头和结尾的淡入淡出与静音，以及信息（艺术家、封面）。 | ecran: 19 | tenue: non | pourquoi: tous les réglages annoncés sont là, mais « 导出的部分 » ne tient pas le début choisi : 36 à 42 donne un fichier de 1 min 23, la durée des mesures 1 à 42 (écran 88) ; et le fondu de fin est ailleurs, dans « 结尾淡出 » plus haut
perdu:
  - geste: 33-37 | ecran: 37 更多文件, 导出范围 | je voulais: choisir les mesures 65 à 72 | j'ai touché: curseur « 结束 » puis « 开始 » | attendu: 72 puis 65 | obtenu: 65, 70, puis 72 ; début 64 au lieu de 65, et la page a glissé d'environ 80 points sous le doigt | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: 38-39 | ecran: 39 更多文件, 导出范围 | je voulais: sortir seulement 高潮 | j'ai touché: bouton « 一个段落 » | attendu: une liste des parties avec leurs noms | obtenu: « 段落 1 » puis « 段落 2 », une par une, sans nom, sur 36 parties | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 46 | ecran: 46 更多文件, 内容 | je voulais: savoir quelle partie sera la boucle | j'ai touché: bouton « 正在循环的段落 » | attendu: le nom de la partie | obtenu: « 当前段落，播放 8 小节。 », sans nom ; j'ai dû la choisir dans la liste du haut | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 64-70 | ecran: 70 更多文件 | je voulais: remonter de l'export à « 内容 » puis redescendre à « 导出范围 » | j'ai touché: glissés | attendu: tout ce qui sort au même endroit | obtenu: deux endroits éloignés, 5 glissés | gestes pour m'en sortir: 5 | genre: trop de pas
ecrans-vus:
  - accueil : 1
  - 我的项目 : 2
  - 新歌曲 : 3
  - 简单还是专业？ : 4
  - 帮我做一首 (styles) : 5
  - 底特律 techno (détail du style) : 7
  - 结构 : 9
  - 准备好分享了吗？ : 10
  - 更多文件 (onglet 混音) : 12
  - 高级 : 16
  - 最终文件 : 18
  - aide « ? » de 最终文件 : 19
  - menu de partage : 30
  - liste des parties : 51
  - 我的文件 : 57
maladresses:
  - geste: 25 | j'ai annulé l'export en plein milieu | aidé en partie : arrêt immédiat, réglages gardés, mais aucun mot pour dire que c'est annulé
  - geste: 60-61 | j'ai ouvert le partage depuis la liste puis fait retour | aidé : retour à la liste, rien n'est envoyé
  - geste: 47 | j'ai laissé le fondu de 8 s en passant à la boucle | pas aidé : aucun avertissement, je l'ai remis à 无 moi-même
fonctions:
  - fonction: REM-117 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 4 | preuve: #29 | pourquoi: progression, dossier et nom du fichier bien dits ; le bouton est tout en bas d'une longue page
  - fonction: REM-118 | trouvee: seul | gestes: 25 | marche: en partie | facile: 2 | faite: 1 | preuve: #88 | pourquoi: morceau entier (#29) et boucle de 8 mesures (#55) sortent bien ; sélection de mesures : le début choisi semble ignoré, le fichier a la durée comptée depuis la mesure 1 (trois exports), et le bouton dit toujours « morceau entier »
  - fonction: REM-119 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #44 | pourquoi: M4A ou WAV visibles et expliqués ; en WAV, les bits apparaissent
  - fonction: REM-120 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 3 | preuve: #15 | pourquoi: fondu de 8 s et bords faciles à choisir, export fait avec ; le résumé ne les rappelle pas, le fondu reste mis pour la boucle ; son non jugé
  - fonction: REM-125 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #25 | pourquoi: arrêt immédiat, réglages gardés, mais aucun message
  - fonction: REM-126 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #31 | pourquoi: envoyé par WhatsApp, confirmé par le banc ; depuis la liste, le menu annonce 2 fichiers sans dire lesquels
creation: finie | ce que j'ai fait: techno de Detroit neuve, morceau entier en M4A streaming avec fondu de 8 s (#29) et boucle seule de 8 mesures en WAV club (#55), les deux retrouvés dans 我的文件 (#57) ; le banc compte le but club comme manquant (voir incidents-banc)
note-navigation: 3 | meilleur ecran: 准备好分享了吗？ | pire ecran: 更多文件, 导出范围 | phrase: Le morceau entier sort sans souci, mais quand je demande un petit bout, on me rend tout depuis le début.
abandon: jamais
incidents-banc:
  - geste: 8 | attente: 3 | vu: écran presque vide juste après la création du morceau ; complet après « attends 3 »
  - geste: 13-14 | attente: 0 | vu: écart de ma part : deux gestes envoyés dans le même bloc, sans lire la première réponse ; les deux ont répondu normalement
  - geste: 1-2, 9-12, 39-40 | attente: 0 | vu: écart de ma part : une image regardée ou relue dans le même bloc qu'une touche ; en série stricte ensuite
  - geste: 55 | attente: 0 | vu: verdict du banc « partielle (manque : club) » alors que l'appli affiche « 电平：达到目标（俱乐部） » pour la boucle WAV club (écran 75) ; les trois essais suivants, faits exprès sur une sélection, affichent −11,7, −11,7 et −10,2 LUFS
  - geste: 88 | attente: 0 | vu: outils hors human-act.py : Read sur mes propres captures, cat de la fiche, des consignes et de mon rapport, écriture de rapport.md
  - geste: 88 | attente: 0 | vu: le banc prévient que taille et durée d'un export ne sont pas représentatives ; le défaut du début ignoré s'appuie sur les durées affichées, à confirmer sur le fichier lui-même
defauts:
  - geste: 77 | ecran.vu: 88 | cible: bouton « 第 36 到 72 小节 » [sélectionné] | geste.type: touche
    attendu: un fichier qui ne contient que les mesures choisies | obtenu: 66 à 72 donne 2 min 20 (#77), 36 à 72 donne aussi 2 min 20 (#83), 36 à 42 donne 1 min 23 (#88) : à 126 BPM, ce sont les durées de 1 à 72 et de 1 à 42, plus environ 3 s ; seule la fin compte
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 83 et 88 | banc?: fichier | promesse: P099
  - geste: 75 | ecran.vu: 75 | cible: bouton « 生成整首曲子的文件 » | geste.type: touche
    attendu: le bouton dit qu'une partie seulement va sortir, comme « 生成 8 小节的文件 » pour la boucle (#53) | obtenu: il dit « fichier du morceau entier » avec 段落 2 (#39) comme avec une sélection (#75), et le fichier s'appelle aussi « 歌曲 »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 81 | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 39 | cible: bouton « 一个段落 » | geste.type: touche
    attendu: choisir la partie par son nom | obtenu: « 段落 1 », « 段落 2 »… une touche par partie, sans nom ni liste ; 13 touches pour 高潮, alors que la liste du haut les nomme (#51)
    symptome: sans-nom
    gravite: finition | revu: oui: ecran 39 | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 37 | cible: curseur [« 结束 »] | geste.type: glisse
    attendu: tomber sur la mesure voulue | obtenu: 65, 70 puis 72 ; un curseur étroit pour 176 mesures, sans bouton + ou −
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 25 | ecran.vu: 26 | cible: bouton « 取消 » | geste.type: touche
    attendu: un mot qui dit que l'export est annulé | obtenu: la page saute et rien ne le dit
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 47 | ecran.vu: 47 | cible: bouton « 正在循环的段落 » | geste.type: touche
    attendu: être prévenue que la boucle va s'éteindre en fondu | obtenu: le fondu de 8 s du morceau reste choisi pour une boucle de 8 mesures, sans avertissement
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: texte « 当前段落，播放 8 小节。 » | geste.type: touche
    attendu: le nom de la partie qui va sortir | obtenu: « la partie actuelle », sans nom ; ni le résumé ni le fichier ne la nomment (#55)
    symptome: sans-nom
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 59 | cible: icône ▶ (liste 我的文件) | geste.type: touche
    attendu: entendre le fichier | obtenu: « 无法开始试听。 » sur les deux fichiers, sans raison ; le morceau jouait, pas réessayé à l'arrêt
    symptome: incompris
    gravite: finition | revu: non | banc?: son | promesse: -
mots-faux:
  - ecran: 43 | vu: Club | attendu: 俱乐部
  - ecran: 43 | vu: Auto | attendu: 自动
