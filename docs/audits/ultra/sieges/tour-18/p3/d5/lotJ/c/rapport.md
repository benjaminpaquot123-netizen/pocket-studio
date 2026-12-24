code testé : 5f122ea90f82747f333012802c6d3e75de841754
joué par : sous-agent neuf

siege: c | profil: t183-Jc | lang: zh-CN | device: phoneLand | font: 130 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo (banc : mission réussie, 16 chapitres sur 16, Bravo ; le siège a commencé au chapitre 10, les chapitres 1 à 9 étaient déjà cochés)
promesse: id=P059 | texte: « 太棒了，成功了！ » / « 成功 下一步 » / « 太棒了，本章完成！ » | ecran: 18 | tenue: oui | pourquoi: chaque étape réussie est annoncée tout de suite, même depuis le panneau replié (#13, #18, #60, #82, #89, #111, #144)
perdu:
  - geste: 3 | ecran: 3, tuto chapitre 10 | je voulais: lire la fin de la consigne | j'ai touché: icône « 继续阅读 » ⌄ | attendu: la suite du texte | obtenu: tout le texte disparaît | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: 9 | ecran: 9, structure sous le panneau replié | je voulais: ajouter une partie à la main | j'ai touché: texte « 添加： » | attendu: la liste des parties à ajouter | obtenu: rien, les boutons sont sous le panneau | gestes pour m'en sortir: 4 | genre: cul-de-sac
  - geste: 33 | ecran: 33, tuto chapitre 11 | je voulais: savoir qui fait l'étape | j'ai touché: bouton « 我来做 » | attendu: l'appli fait l'étape | obtenu: le panneau se replie, c'est à moi de faire | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 123 | ecran: 122 à 130, cadre « 曲线 » | je voulais: trouver « 按段落 » | j'ai touché: glissements dans le cadre | attendu: le choix près de la courbe | obtenu: le cadre s'ouvre sur la courbe, le choix est 8 glissements plus haut | gestes pour m'en sortir: 8 | genre: trop de pas
  - geste: 151 | ecran: 151, « 目标响度 » | je voulais: régler le volume final demandé | j'ai touché: bouton « 自动（Techno） · −7.5 LUFS » | attendu: étape réussie, même chiffre que « 俱乐部 » | obtenu: étape non validée, sans explication | gestes pour m'en sortir: 2 | genre: bouton ambigu
ecrans-vus:
  - panneau du tuto (chapitre 10) : 1
  - panneau replié et structure : 9
  - démonstration « 看，我来做… » : 6
  - chapitre 11, ordre des parties : 34
  - durée d'une partie : 63
  - menu ⋮ « 段落 3 · D · 高潮 » : 67
  - chapitre 12, transitions : 76
  - « 第 12 下 » (réglage d'un pas) : 81
  - liste des chapitres : 94
  - chapitre 16, partage : 101
  - « 准备好分享了吗？ » : 103
  - préparation du fichier : 105
  - choix de l'appli d'envoi : 106
  - « 好了 » (fichier prêt) : 107
  - « 快完成了！ » (étapes restantes) : 109
  - effets du pad « 拍手 » : 110
  - chapitre 13, étape de la courbe : 113
  - « 你想让什么动起来？ » : 118
  - courbe du filtre : 122
  - chapitre 14, mixage : 137
  - chapitre 15, volume final : 148
  - fin du tuto : 153
  - mixage sans le tuto : 156
  - structure sans le tuto : 157
  - timeline : 158
  - menu d'un bloc de la timeline : 159
maladresses:
  - geste: 24 | démonstration arrêtée au milieu avec « 停止 » | l'appli m'a aidé : la main m'est rendue tout de suite
  - geste: 54 | « 结束 » ajouté avant « 高潮 2 » | l'appli m'a aidé : « 顺序不对… » dit l'ordre voulu, ↶ répare en un geste
  - geste: 151 | « 自动（Techno） » choisi au lieu de « 俱乐部 » | l'appli ne m'a pas aidé : la consigne reste la même, rien ne dit que c'est le mauvais bouton
fonctions:
  - fonction: TUT-031 | trouvee: seul | gestes: 13 | marche: oui | facile: 3 | faite: 4 | preuve: #13 | pourquoi: un bouton du tuto par partie, avec la liste de ce qui joue et de ce qui manque (7 parties, fini #32) ; mon essai à la main a échoué sous le panneau (#9-#12) ; couper une piste dans une partie marche en 2 gestes dans la timeline, annoncé et annulable (#159-#161)
  - fonction: TUT-033 | trouvee: seul | gestes: 28 | marche: oui | facile: 1 | faite: 2 | preuve: #62 | pourquoi: ordre et durées faits, erreur d'ordre bien expliquée (#54), mais un ou deux glissements par partie dans une bande de 23 px (noté 1 car plus de 15 gestes)
  - fonction: TUT-035 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 4 | preuve: #93 | pourquoi: environ 6 gestes par passage, 17 pour les trois : roulement #82, silence #89 (croix rouges très claires), cymbale #93 ; son non jugé
  - fonction: TUT-062 | trouvee: seul | gestes: 8 | marche: oui | facile: 4 | faite: 2 | preuve: #101 | pourquoi: le chapitre 16 s'ouvre directement, mais la liste repart du chapitre 1 et montre un chapitre et demi : 6 glissements
  - fonction: TUT-045 | trouvee: seul | gestes: 22 | marche: en partie | facile: 1 | faite: 1 | preuve: #114 | pourquoi: le doigt passe sur un titre ou entre deux onglets, sa cible est sous le panneau, je n'ai rien appris ; la main est bien rendue et j'ai refait l'étape seul, avec le texte (#136)
creation: finie | ce que j'ai fait: morceau techno de 7 parties (前奏, 前奏 2, 高潮, 间奏, 渐强段, 高潮 2, 结束), 168 mesures à 132 BPM, environ 5 min 05 (mon calcul ; l'appli affichait 4:51 à 160 mesures), transitions, filtre, mixage et volume final ; exporté à #107 à 4:51, avant ces derniers réglages ; pas écouté en entier
note-navigation: 3 | meilleur ecran: « 快完成了！ » (#109), qui liste les étapes restantes et y mène au bon panneau | pire ecran: le panneau replié du tuto en paysage (#9, #122) | phrase: le tuto sait très bien dire ce qui manque, mais il cache ce qu'il demande de toucher
abandon: jamais
incidents-banc:
  - geste: 50 | attente: 0 | vu: erreur de ma part, deux gestes (#49 et #50) envoyés ensemble sans lire la première réponse ; ensuite, une image a plusieurs fois été demandée ou ouverte dans le même envoi qu'un geste (#95, #115, #124, #139, #152 : geste choisi sur le texte, avant de voir l'image)
  - geste: 106 | attente: 31 | vu: préparation du fichier à partager, 31 s réelles au banc (banc?: temps)
defauts:
  - geste: 114 | ecran.vu: 114 | cible: bouton (œil) «  示范给我看 » | geste.type: touche
    attendu: voir le doigt faire le geste demandé sur le bon bouton | obtenu: il glisse sur le titre « 曲线 » et vers « 录音 », ou se pose entre « 时间线 » et « 段落 » ; la vraie cible est sous le panneau
    symptome: cache
    gravite: contourne-en-22-gestes | revu: oui: ecran 23 (déjà vu à 6) | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: texte « 添加： » | geste.type: touche
    attendu: en paysage, police 130, voir et toucher ce que l'étape demande | obtenu: le panneau replié couvre de y 258 à 480, il reste 23 à 95 px : boutons, curseurs et courbe coupés
    symptome: cache
    gravite: contourne-en-26-gestes | revu: oui: ecran 122 | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 3 | cible: icône « 继续阅读 » ⌄ | geste.type: touche
    attendu: la suite du texte | obtenu: tout le texte de l'étape disparaît, il ne reste que « 继续阅读 » et « 收起 » ; les consignes longues sont aussi coupées par « … » dans le panneau replié (#123, #151)
    symptome: rien
    gravite: finition | revu: oui: ecran 16 | banc?: non | promesse: -
  - geste: 94 | ecran.vu: 94 | cible: icône (liste) « 章节 » | geste.type: touche
    attendu: la liste s'ouvre sur mon chapitre | obtenu: elle s'ouvre au chapitre 1 et montre un chapitre et demi, trois gros boutons prennent le bas de l'écran
    symptome: lent
    gravite: contourne-en-6-gestes | revu: oui: ecran 154 | banc?: non | promesse: -
  - geste: 150 | ecran.vu: 150 | cible: bouton « 俱乐部 · −7.5 LUFS » | geste.type: touche
    attendu: le même chiffre que la consigne, « 俱乐部 »：−8 LUFS | obtenu: le bouton dit −7,5 avant le choix et −8 après (#156)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 152 | banc?: non | promesse: -
  - geste: 141 | ecran.vu: 141 | cible: icône « 把圈出的推子往下拖：“和弦”。 阅读 » ⌃ | geste.type: glisse
    attendu: une fois « 和弦 » baissé, le tuto demande « 旋律 » | obtenu: il demande toujours « 和弦 » jusqu'à ce que « 旋律 » soit baissé aussi (#141 à #143)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 74 | ecran.vu: 74 | cible: icône + | geste.type: touche
    attendu: + ajoute une mesure, comme à #64 | obtenu: après une durée tapée à 48, la ligne passe en « × 6 » et + ajoute 8 mesures, sans le dire
    symptome: incompris
    gravite: finition | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 33 | cible: bouton (doigt qui touche) «   我来做 » | geste.type: touche
    attendu: l'appli fait l'étape, car « 看，我来做… » veut dire cela dans la démonstration | obtenu: le panneau se replie et c'est à moi de faire
    symptome: incompris
    gravite: finition | revu: oui: ecran 83 | banc?: non | promesse: -
mots-faux:
  - ecran: 146 | vu: Rumble, Stab, Riff | attendu: les noms affichés dans l'appli (轰鸣, 和弦, 旋律)
  - ecran: 26 | vu: espace en trop après « 没有 » | attendu: sans espace
