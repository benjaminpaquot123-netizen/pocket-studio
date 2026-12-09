code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: Da | profil: t15-Da | lang: zh-CN | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P063 | texte: 模式也决定教程的难度。随时可以用顶部的标签切换模式。 | ecran: 2 | tenue: oui | pourquoi: « 简单 … 配简单教程 », le tuto est bien en niveau simple
promesse: id=P059 | texte: 太棒了，成功了！ / 成功 下一步 | ecran: 23 | tenue: oui | pourquoi: vu à chaque étape réussie (aussi écran 11)
promesse: id=P061 | texte: 太棒了，你的曲子完成了！你可以全部重听，继续修改。 | ecran: 160 | tenue: oui | pourquoi: affiché après l'export du chap. 15, avec « 听我的歌 »
hesitations:
  - ecran: 54 | cherchais: les notes de basse en pointillé à toucher | regarde: le texte ne les situe pas, il a fallu l'image
  - ecran: 149 | cherchais: pourquoi l'étape ne se valide pas après avoir baissé « 和弦 » | regarde: la consigne courte ne parle que de 和弦 ; 旋律 caché à droite derrière ›
abandon: jamais
incidents-banc:
  - geste: 156 | attente: 30 | vu: export bloqué à « 100% » ~30 s avant le menu de partage (banc : export non représentatif)
defauts:
  - geste: #149 | ecran.vu: 149 | cible: 把圈出的推子往下拖：“和弦”。 | geste.type: glisse
    attendu: baisser 和弦 suffit, ou la consigne courte cite aussi 旋律 | obtenu: rien ne se passe ; il faut ouvrir « 阅读 », lire « 和弦”和“旋律” », toucher › et baisser 旋律 hors écran
    symptome: sans-aide | gravite: contourne-en-3-gestes | revu: oui: ecran 152 | banc?: non | promesse: P059
  - geste: #72 | ecran.vu: 72 | cible: 和弦 · 第 1/8 小节 要点的虚线和弦：1 | geste.type: touche
    attendu: toucher l'accord en pointillé | obtenu: une rangée « 循环 − 8 小节 + 音符 » apparaît et pousse la grille ~96 px, le doigt tombe à vide
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 73 | banc?: non | promesse: -
  - geste: #63 | ecran.vu: 63 | cible: 点“复制到后面的小节” | geste.type: touche
    attendu: un bouton de ce nom | obtenu: le bouton s'appelle « 复制 » ; ecran 93 dit « 节奏型 放好了！ » pour une mélodie ; guillemets “” et 「」 mélangés
    symptome: texte-faux | gravite: finition | revu: oui: ecran 93 | banc?: non | promesse: -
  - geste: #145 | ecran.vu: 145 | cible: 效果 (chap. 13) | geste.type: touche
    attendu: une action à faire avant « 本章完成 » | obtenu: 下一步 deux fois suffit : « 太棒了，本章完成！ 未收听，已跳过示例。 » sans rien avoir fait
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: #54 | ecran.vu: 54 | cible: 未收听，已跳过示例。 | geste.type: touche
    attendu: le panneau replié montre la consigne | obtenu: il montre « 未收听，已跳过示例。 » à la place (aussi 70, 104-107)
    symptome: sans-aide | gravite: finition | revu: oui: ecran 104 | banc?: non | promesse: -
  - geste: #65 | ecran.vu: 65 | cible: rouleau de piano | geste.type: touche
    attendu: des rangées touchables | obtenu: rangées d'environ 9 px, le reste caché par le panneau du tuto
    symptome: hors-pouce | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #25 | ecran.vu: 25 | cible: 这里多了 1 下（已划掉） | geste.type: touche
    attendu: message sans bouger la grille | obtenu: la grille descend, rangées 3 et 4 coupées
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #131 | ecran.vu: 131 | cible: − / + ：重复次数。灰色：时长固定（建议或Live）或仅1次。 | geste.type: touche
    attendu: aide lisible et traduite | obtenu: coupée derrière le panneau du tuto, « Live » non traduit ; sections à 8 小节 alors que le plan dit 16/32
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #84 | ecran.vu: 84 | cible: 音轨 + | geste.type: touche
    attendu: bouton entier | obtenu: coupé au bord droit (« +→ »), aussi ecran 141 « 镲片 · 这里还有 1 个虚线格子 » coupé sous l'en-tête
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 141 | banc?: non | promesse: -
  - geste: #140 | ecran.vu: 140 | cible: 成功 | geste.type: touche
    attendu: rester sur 拍手 ou être prévenu | obtenu: la vue passe en silence de 拍手 à 镲片 aux cases vides ; ecran 51 garde « 已听过你的结果。现在听一下示例，完成这一步。 » après la fin du chapitre
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 110 | vu: Rumble | attendu: 轰鸣
  - ecran: 81 | vu: 乐句（乐句）；乐句：一小段反复出现的乐句 | attendu: définition non circulaire
  - ecran: 102 | vu: 短和弦 | attendu: 短促和弦 (même mot partout)
  - ecran: 36 | vu: 还有几下需要变轻 | attendu: 还有 1 下需要变轻
  - ecran: 159 | vu: 我的歌曲-歌曲-…m4a / 名称 « 我的歌曲 » | attendu: 我的项目 1 (nom du projet)
