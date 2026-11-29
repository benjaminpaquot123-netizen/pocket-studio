code testé : 4e580df9f7f2831fc65c677c5e1ab15de81f3e95
joué par : sous-agent neuf
siege: d | profil: t02214-Wd | lang: zh-CN | device: telephone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=Wd-1 | texte: 太棒了，你的曲子完成了！你可以全部重听，继续修改。 | ecran: 234 | tenue: oui | pourquoi: aucune impasse, 16 chapitres finis, trois détours contournés (écrans 98-100, 191-192, 209-211)
promesse: id=Wd-2 | texte: Pattern 放好了！ / Riff / Lead / Stab / Rumble / Pad | ecran: 223 | tenue: non | pourquoi: mots anglais laissés dans les consignes chinoises, et deux consignes coupées « … 继续阅读 » (écrans 37, 101, 136)
promesse: id=Wd-3 | texte: 把“和弦”音轨的推子拉低约 2 dB | ecran: 217 | tenue: non | pourquoi: BPM, 推子, dB, 混响, 小节, 和弦, 截止, 共振, 限制器 utilisés sans explication ; seuls 律动 et LUFS sont expliqués
promesse: id=Wd-4 | texte: 分享我的歌 · 我的歌曲-歌曲-俱乐部-20261129-162127.m4a | ecran: 232 | tenue: oui | pourquoi: « 分享 » (#231) ouvre WhatsApp/Messages/Gmail/Drive/Files, l'étape se coche (écran 234 « 教程完成 »)
oeil-neuf: q1 | ecran: 234 | image: 234 | 听我的歌, 重新开始教程, 关闭教程, 分享 (deux fois : bouton au milieu et icône en bas), 章节, ⌄, onglets du bas
oeil-neuf: q6 | ecran: 234 | image: 234 | preuve : « 已保存到 音乐 › BenStudio… » et « ✓ 可以分享了 » ; suite : 听我的歌 ou 关闭教程
oeil-neuf: q9 | ecran: 234 | image: 234 | le bouton vert « 生成整首曲子的文件 » est coupé en haut, sous la barre BPM
chapitres:
  - 1 | 速度和调性 | hésité | gestes: 4-23 | BPM jamais expliqué ; « 下一步 » touché à #8 sans l'étape, l'appli prévient et propose de passer
  - 2 | 底鼓和轰鸣 | compris | gestes: 24-36 | rumble et four-on-the-floor en anglais
  - 3 | 拍手 | hésité | gestes: 37-41 | consigne coupée, 幽灵音 et 小节 sans explication
  - 4 | 踩镲和打击乐 | compris | gestes: 42-76 | 十六分音符 non expliqué
  - 5 | 贝斯 | compris | gestes: 77-95 | copies #89 (« 还有 2 个虚线音符要点 ») et #92 (« 所有虚线音符都放好了 »)
  - 6 | 短促和弦（和弦） | hésité | gestes: 96-119 | rouleau de piano introuvable, 3 glissés ; copie #112 et #119
  - 7 | 重复乐句 | hésité | gestes: 120-139 | il faut faire défiler pour la mesure 2, rien ne le dit
  - 8 | 你的第一段：律动 | compris | gestes: 140-146 | 律动 bien expliqué
  - 9 | 理解段落 | compris | gestes: 147-159 | écoutes claires
  - 10 | 搭建你的段落 | compris | gestes: 160-173 | 7 boutons
  - 11 | 排列你的段落 | compris | gestes: 174-184 | grand vide dans le panneau à l'écran 184
  - 12 | 过渡 | hésité | gestes: 185-199 | replier le panneau montre la piste 贝斯 au lieu de la grille
  - 13 | 效果 | hésité | gestes: 200-215 | 按段落 referme l'éditeur de courbe ; piste « Acid 303 » apparue seule
  - 14 | 混音 | compris | gestes: 216-224 | 推子 et dB sans explication ; -6.5 au lieu de « 约 2 dB » accepté
  - 15 | 母带处理 | compris | gestes: 225-227 | LUFS expliqué, 限制器 et 起音 non
  - 16 | 分享你的曲子 | compris | gestes: 228-234 | partage ouvert du premier coup
mots-incompris: BPM (4) ; 小节 (37) ; 幽灵音 (37) ; 十六分音符 (42) ; 抽吸 (80) ; 钢琴卷帘 (80) ; 小二度 (85) ; 和弦 (96) ; 截止 (136) ; 共振 (136) ; 混响发送 (200) ; 自动化 (205) ; 推子 (216) ; dB (216) ; 限制器 (225) ; 分轨 (228)
hesitations:
  - ecran: 98 | cherchais: le rouleau de piano des accords | regarde: panneau de son, 3 glissés avant de le retrouver
abandon: jamais
incidents-banc:
  - geste: 12 | attente: 0 | vu: BrokenPipe de mon filtre (head), geste joué ; sortie filtrée par grep/sed/head, dossier lu par cat/ls ; aussi écrans 4-5 : « 下载 Techno 鼓组（4 MB） » annoncé mais absent de l image
defauts:
  - geste: #4 | ecran.vu: 4 | cible: 速度和调性 · 132 BPM | geste.type: touche
    attendu: BPM expliqué avant usage | obtenu: BPM, puis 小节, 和弦, 推子, dB… jamais expliqués dans tout le tuto
    symptome: sans-aide | gravite: finition | revu: oui: ecran 217 | banc?: non | promesse: Wd-3
  - geste: #80 | ecran.vu: 80 | cible: Pattern 放好了！ | geste.type: touche
    attendu: tout en chinois | obtenu: Pattern, rumble, Riff, Lead, Stab, Pluck, Pad, Remix, Morph en anglais dans les consignes
    symptome: texte-faux | gravite: finition | revu: oui: ecran 223 | banc?: non | promesse: Wd-2
  - geste: #37 | ecran.vu: 37 | cible: 轮到你：… 继续阅读 | geste.type: touche
    attendu: consigne lisible en entier | obtenu: consigne coupée « … », il faut toucher 继续阅读 (aussi #101, #136)
    symptome: texte-coupe | gravite: contourne-en-1-gestes | revu: oui: ecran 136 | banc?: non | promesse: Wd-2
  - geste: #98 | ecran.vu: 98 | cible: 短促和弦 · 钢琴卷帘 | geste.type: glisse
    attendu: le rouleau de piano s'ouvre pour poser les notes | obtenu: panneau de son affiché, 3 glissés pour trouver la grille
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui: ecran 100 | banc?: non | promesse: -
  - geste: #127 | ecran.vu: 127 | cible: 第 2 小节 | geste.type: glisse
    attendu: la mesure 2 visible ou un mot pour faire défiler | obtenu: note au bord, glisser à gauche sans indication
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 131 | banc?: non | promesse: -
  - geste: #191 | ecran.vu: 191 | cible: ⌄ (replier le panneau du tuto) | geste.type: touche
    attendu: la grille de batterie pour les croix rouges | obtenu: panneau de son de la piste 贝斯
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 192 | banc?: non | promesse: Wd-1
  - geste: #209 | ecran.vu: 209 | cible: 按段落 | geste.type: touche
    attendu: l'éditeur de courbe reste ouvert | obtenu: l'éditeur se ferme, il faut 我来做 et 2 glissés de plus
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 212 | banc?: non | promesse: Wd-1
mots-faux:
  - ecran: 80 | vu: Pattern | attendu: 模式/样式
  - ecran: 223 | vu: Stab / Rumble | attendu: 短促和弦 / 轰鸣
bravo: oui | geste: 234 | ecran: 234
