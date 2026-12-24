code testé : b0f115eec75472a1fd74afb7fd573e57f4a5181c
joué par : sous-agent neuf
siege: f | profil: t182-Gf | lang: zh-CN | device: foldable | font: 100 | mode: pro
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P094 | texte: 不在任何段落中播放：点一个字母或“全部”。 (et « 这个音色最多 8 个效果：删掉一个才能添加新的。 », « 效果可以只在某些段落播放：点它们的字母。 ») | ecran: 57 (limite de huit : 36 ; choix des parties : 20) | tenue: oui | pourquoi: huit effets puis tous les boutons d'ajout grisés, un effet réglé sur C seule, et le message « dans aucune partie » apparu après avoir enlevé J du morceau ; éteindre la dernière lettre à la main ne mène pas à ce message, l'effet repasse sur 全部
perdu:
  - geste: #8 | ecran: 9 (我的歌曲) | je voulais: voir ma chanson après avoir changé le son du Lead | j'ai touché: « 未来感短音色 » | attendu: retour à la chanson | obtenu: le panneau 向导 s'est déplié tout seul et couvre la chanson et les pistes | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #10 | ecran: 11 (fiche du Lead, mode simple) | je voulais: trouver les effets de la piste | j'ai touché: icône curseurs de Lead | attendu: des effets | obtenu: volume, écoute seule, son, renommer, supprimer ; rien sur les effets | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: #14 | ecran: 14 et 15 (混音, mode simple) | je voulais: ouvrir les effets du Lead | j'ai touché: texte « Lead » | attendu: la fiche de la piste | obtenu: rien ; aucun mot ne dit que les effets sont en mode 专业 | gestes pour m'en sortir: 3 | genre: introuvable
  - geste: #20 | ecran: 21 (effets du Lead) | je voulais: éteindre C | j'ai touché: bouton « C · 高潮 » | attendu: l'effet ne joue plus nulle part | obtenu: il joue partout (全部), sans un mot | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #33 | ecran: 34 (effets du Lead) | je voulais: ajouter la distorsion à la suite | j'ai touché: bouton + « 失真 » | attendu: en dernier | obtenu: placée en n° 3, l'écran a sauté vers le haut | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #63 | ecran: 64 (音色 › 音符) | je voulais: voir les notes | j'ai touché: bouton « 音符 » | attendu: la grille | obtenu: cinq rangées de boutons, la grille n'est qu'un filet en bas ; il faut faire défiler | gestes pour m'en sortir: 1 | genre: trop de pas
ecrans-vus:
  - accueil : 1
  - 简单还是专业？ : 2
  - assistant, styles : 3
  - assistant, étape 2 : 6
  - 我的歌曲 : 7
  - 更换音色 (Lead) : 8
  - 向导 déplié : 9
  - fiche du Lead, mode simple : 11
  - 混音, mode simple : 13
  - 此歌曲的模式 : 16
  - 混音, mode pro : 17
  - fiche du Lead et ses effets : 18
  - liste 添加效果 : 29
  - 结构 › 时间线 : 48
  - 结构 › 段落 : 49
  - menu d'une partie (J · 结束) : 53
  - 音色 › 鼓 : 60
  - 音色 › Lead › 键盘 : 61
  - choix 要编辑的段落 : 62
  - 音色 › Lead › 音符 : 64
maladresses:
  - geste: #46 | retour du téléphone en plein réglage des effets | l'appli m'a aidé : la fiche se ferme, tout est gardé (8 effets affichés sur Lead)
  - geste: #66 | touché « 清除 » par mégarde dans la grille : les 49 notes effacées d'un coup, sans question | l'appli m'a aidé : message « 已删除音符：49 » avec 撤销, les 49 notes reviennent en un geste
fonctions:
  - fonction: MOR-104 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 4 | preuve: #38 | pourquoi: 公共混响 20 → 39 % puis 0 %, sous les effets de la même fiche ; il faut descendre tout en bas, et ce réglage n'a pas de choix de parties
  - fonction: MOR-105 | trouvee: seul | gestes: 11 | marche: oui | facile: 3 | faite: 3 | preuve: #30 | pourquoi: 8 gestes pour trouver la fiche (rien ne la signale en mode simple), puis 3 ; l'effet neuf ne se met pas toujours à la suite comme le texte le dit
  - fonction: MOR-106 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #31 | pourquoi: les curseurs s'ouvrent avec l'effet, 大小 60 → 84 %
  - fonction: MOR-107 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 3 | preuve: #25 | pourquoi: ⏻ écrit « 关 » et rallume (#43) ; ✕ retire (#26, #71) mais sans message ni 撤销 dans la fiche
  - fonction: MOR-108 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #27 | pourquoi: ⌄ échange l'écho et l'égaliseur, les lettres suivent
  - fonction: MOR-110 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 2 | preuve: #19 | pourquoi: une lettre et c'est fait, mais éteindre la dernière remet l'effet partout, et il faut faire défiler les lettres pour chaque effet et chaque refrain
creation: en partie | ce que j'ai fait: une House dont le Lead a écho, chorus et réverbe sur les trois refrains (C, H, I), distorsion, phaser et élargisseur sur C seulement ; réverbe commune à 0, couplet B doublé, fin J enlevée, une note ajoutée ; restent partout 饱和, 参量均衡器 et 公共回声 15 %, donc le couplet n'est pas tout à fait sec
note-navigation: 4 | meilleur ecran: fiche du Lead et ses effets (18) | pire ecran: 混音 en mode simple (14) | phrase: une fois en 专业 tout est au même endroit, mais en 简单 rien ne me dit où sont les effets
abandon: jamais
incidents-banc:
  - geste: aucun | attente: 0 | vu: aucun incident du banc ; à noter : une fois ou deux un geste et un « regarde image », et une fois deux gestes (#58 et #59), sont partis dans le même envoi, donc #59 joué sans avoir lu l'écran 59 avant ; après « fin », journal, mesures et images des écrans 9, 64 et 82 relus dans le dossier du siège
defauts:
  - geste: #20 | ecran.vu: 21 | cible: bouton « C · 高潮 » [sélectionné] | geste.type: touche
    attendu: éteindre la seule partie choisie laisse l'effet sans partie, avec le message prévu | obtenu: 全部 se rallume, l'effet joue partout, sans message
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 71 | banc?: non | promesse: P094
  - geste: #26 | ecran.vu: 27 | cible: icône ✕ (de « 2. 软削波器 ») | geste.type: touche
    attendu: un message avec 撤销, comme pour les notes effacées (écran 67) | obtenu: l'effet et ses réglages disparaissent sans message ni 撤销 dans la fiche (le ↶ du haut, caché par la fiche, n'a pas été essayé)
    symptome: rien
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 34 | cible: bouton + « 失真 » | geste.type: touche
    attendu: « 它们会按顺序依次添加 » : l'effet se met à la suite | obtenu: rangé en n° 3 (et 相位器 en n° 2 sur 8 au rejeu), sans explication, l'écran saute
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 82 | banc?: non | promesse: -
  - geste: #81 | ecran.vu: 82 | cible: bouton « 3. 失真 » | geste.type: touche
    attendu: chaque ligne 播放于 garde son propre défilement et montre ses parties allumées | obtenu: après un ajout ou un retrait, le défilement reste à la place d'un autre effet : la ligne de 失真 commence à D et ne montre aucune lettre allumée, comme s'il ne jouait nulle part, alors que C l'est
    symptome: cache
    gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: P094
  - geste: #14 | ecran.vu: 15 | cible: texte « Lead » | geste.type: touche
    attendu: en mode simple, les effets de la piste ou un mot qui envoie vers 专业 | obtenu: rien ; ni la fiche de la piste (écran 11) ni 混音 (écrans 13 à 15) ne parlent des effets
    symptome: sans-aide
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: #8 | ecran.vu: 9 | cible: bouton « 未来感短音色 » | geste.type: touche
    attendu: revoir la chanson et la piste changée | obtenu: le 向导 se déplie seul et couvre la chanson et les pistes
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
