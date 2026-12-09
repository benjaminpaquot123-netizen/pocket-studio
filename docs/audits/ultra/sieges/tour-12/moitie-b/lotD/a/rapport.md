code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf

siege: a | profil: t12-Da | lang: zh-CN | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P063 | texte: 模式也决定教程的难度 (carte 简单 « 配简单教程 ») | ecran: 2 | tenue: oui | pourquoi: le choix simple donne bien le tuto simple, affiché « · 简单 » à chaque chapitre
promesse: id=P059 | texte: 成功 下一步 | ecran: 12 | tenue: oui | pourquoi: chaque étape réussie s'affiche « 成功 », chapitre fini « 太棒了，本章完成！ »
promesse: id=P061 | texte: 太棒了，你的曲子完成了！你可以全部重听，继续修改。 | ecran: 215 | tenue: oui | pourquoi: après le partage du ch. 15, coupe + texte + « 听我的歌 »
hesitations:
  - ecran: 33 | cherchais: où est la mesure 2 | regarde: raccourci « 第 2 小节 · 2 格 → » coupé sous l'en-tête
  - ecran: 91 | cherchais: comment finir « 写第 4 小节… » | regarde: seul le bandeau dit « 点「复制」»
  - ecran: 191 | cherchais: la case crash « 在高潮里 » | regarde: la vue a sauté seule sur « F · 高潮 2 »
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 600 | vu: premier écran après une dizaine de minutes
  - geste: 209 | attente: 80 | vu: « 正在准备你的歌… 100% » figé avant la liste des applis
defauts:
  - geste: 33 | ecran.vu: 33 | cible: 第 2 小节 · 2 格 → | geste.type: touche
    attendu: raccourci lisible et repère de la mesure en cours | obtenu: raccourci poussé sous « 段落：A » [coupé], rien ne montre la mesure (revu écran 41)
    symptome: cache | gravite: finition | revu: oui: ecran 41 | banc?: non | promesse: -
  - geste: 82 | ecran.vu: 82 | cible: 轮到你了 | geste.type: touche
    attendu: texte entier dans le panneau du tuto | obtenu: premier caractère coupé à gauche (« 轮到你了 », « 第 8/15 章 », « 理解段落 »)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 148 | banc?: non | promesse: -
  - geste: 82 | ecran.vu: 82 | cible: 创建贝斯音轨 | geste.type: touche
    attendu: bouton nommé | obtenu: visible sur l'image, absent de la liste des éléments
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 79 | ecran.vu: 80 | cible: 第 5 章 贝斯 | geste.type: touche
    attendu: écran de la basse | obtenu: la grille du 鼓边 (rythme) restait affichée jusqu'à la création de la piste
    symptome: mauvais-ecran | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 117 | ecran.vu: 117 | cible: + 音轨 | geste.type: touche
    attendu: bouton entier | obtenu: coupé au bord droit
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 117 | banc?: non | promesse: -
  - geste: 90 | ecran.vu: 102 | cible: 写第 2 小节的 8 个音 | geste.type: touche
    attendu: écrire les notes suffit, comme dit l'étape | obtenu: l'étape n'avance qu'avec « 复制 », dit seulement dans le bandeau (aussi écrans 90, 125)
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 125 | banc?: non | promesse: P059
  - geste: 189 | ecran.vu: 191 | cible: 在高潮里 | geste.type: touche
    attendu: case crash cochée, étape réussie | obtenu: la vue saute seule sur « F · 高潮 2 », compteur 2/2 → 1/2 → 2/2, il faut retoucher
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 192 | banc?: non | promesse: P059
  - geste: 206 | ecran.vu: 207 | cible: 把圈出的推子往下拖：“和弦”。 | geste.type: glisse
    attendu: consigne qui passe au « 旋律 » une fois 和弦 baissé (−5) | obtenu: le bandeau redit « 和弦 » jusqu'à la fin du chapitre
    symptome: texte-faux | gravite: finition | revu: oui: ecran 208 | banc?: non | promesse: -
  - geste: 209 | ecran.vu: 213 | cible: 分享 | geste.type: touche
    attendu: liste des applis juste après 100 % | obtenu: 100 % figé environ 80 s sans rien dire
    symptome: lent | gravite: finition | revu: oui: ecran 213 | banc?: temps | promesse: -
mots-faux:
  - ecran: 14 | vu: Blues | attendu: 布鲁斯
  - ecran: 13 | vu: 多利亚 « 柔和，带点爵士味 » puis « 有点忧伤但很柔和 » | attendu: une seule description
  - ecran: 214 | vu: 电平：偏轻 | attendu: cohérent avec « −13.1，与流媒体音乐相当 »
