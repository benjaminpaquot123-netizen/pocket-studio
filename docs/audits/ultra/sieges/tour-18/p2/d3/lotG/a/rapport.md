code testé : 123ca8181b8818f751e5a2fa1a69a8cd40c3455d
joué par : sous-agent neuf

siege: a | profil: t182-Ec | lang: zh-CN | device: phone411 | font: 200 | mode: simple (à la fin ; pro jusqu'à l'écran 87)
mission: voix | buts: prise, ecoute, garde
promesse: id=P035 | texte: « 录下我的旋律 » (bouton du clavier ; la phrase entière de la promesse n'a pas été vue à l'écran) | ecran: 41 | tenue: oui | pourquoi: les touches hors gamme sont grisées (« 不在歌曲的音阶内 ») et ne donnent aucune note ; celles de la gamme donnent une note (#40, #42)
perdu:
  - geste: 10 | ecran: 2 à 10, nouvelle chanson | je voulais: le style Gabber | j'ai touché: 其他开始方式, puis Techno | attendu: Gabber visible parmi les styles | obtenu: dernière carte de Techno, environ 5 glissades en police 200 % | gestes pour m'en sortir: 7 | genre: trop de pas
  - geste: 16 | ecran: 15, prise de voix en cours | je voulais: arrêter ma prise | j'ai touché: une glissade vers le bas | attendu: le bouton d'arrêt sous les yeux | obtenu: « 停止并保留 » est hors de l'écran | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 20 | ecran: 18, prise gardée | je voulais: ouvrir ma prise pour la changer en notes | j'ai touché: 录音 1 · 11.4 秒 | attendu: ses réglages | obtenu: rien ne change ; les réglages sont plus bas, hors de vue | gestes pour m'en sortir: 4 | genre: bouton ambigu
  - geste: 39 | ecran: 38, enregistrement au clavier | je voulais: jouer mon air | j'ai touché: une glissade vers le bas | attendu: les touches visibles quand la prise démarre | obtenu: la prise tourne déjà et les touches sont hors de l'écran | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 53 | ecran: 53, fin de prise au clavier | je voulais: savoir où est ma mélodie | j'ai touché: 保留 | attendu: un mot qui dit où elle est rangée | obtenu: le panneau se ferme sans message ; je la retrouve dans 音符 (#60) | gestes pour m'en sortir: 7 | genre: perdu
  - geste: 57 | ecran: 57, clavier | je voulais: garder ce que je venais de jouer sans enregistrer | j'ai touché: l'horloge avec une flèche | attendu: un bouton écrit | obtenu: une icône sans mot, devinée ; elle marche | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 70 | ecran: 70, 帮助 | je voulais: chercher « siffler » ou « changer en notes » | j'ai touché: 帮助 快速导览、向导、术语表 | attendu: une recherche ou une liste de ce que l'appli sait faire | obtenu: pas de recherche, aucun mot sur le sujet dans cette page | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 115 | ecran: 115, 我的声音 | je voulais: changer mon enregistrement en notes | j'ai touché: les rangées coupées à droite de ma prise | attendu: un bouton « en notes » | obtenu: rien ; cherché en Pro puis en Simple | gestes pour m'en sortir: 0 | genre: introuvable
ecrans-vus:
  - accueil : 1
  - nouvelle chanson (styles) : 2
  - choix Simple ou Pro à la création : 11
  - 结构 (structure) : 12
  - 你想录什么？ : 13
  - prise de voix en cours : 14
  - 音频轨 (prise gardée) : 17
  - menu ⋮ de la piste voix : 21
  - éditeur de la prise : 24
  - prise au clavier en cours : 38
  - fin de prise (保留 / 对齐节奏 / 重来) : 45
  - 音符 (grille des notes) : 60
  - 添加音轨 : 64
  - 更多 : 69
  - 帮助 : 70
  - clavier du Lead : 79
  - aide 用琴键录音 : 80
  - réglages du son de la piste (乐器) : 83
  - 生成 : 86
  - 调音器 : 87
  - 此歌曲的模式 : 88
  - 键盘 en Simple : 90
  - 更多 en Simple : 91
  - 我的声音 en Simple : 92
  - aide 音频轨 : 94
  - 向导 ouvert : 97
  - 我的歌曲 en Simple : 108
maladresses:
  - geste: 21 | j'ai ouvert le menu ⋮ de la voix par erreur (renommer, couleur, vider, supprimer), puis Retour | l'appli m'a aidé : je suis revenu au même endroit, rien de perdu
  - geste: 51 | j'ai quitté le clavier pour 结构 au milieu d'une prise | l'appli m'a aidé : le panneau d'enregistrement m'a suivi et les 3 notes étaient intactes
fonctions:
  - fonction: SYN-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #13 | pourquoi: ● en haut ouvre « 你想录什么？ » avec micro, clavier et pads ; micro et clavier lancés, pads non essayés
  - fonction: SYN-089 | trouvee: non | gestes: 45 | marche: pas jugé | facile: 0 | faite: - | preuve: #104 | pourquoi: rien pour siffler ou chanter en notes dans ●, le clavier, 音符, 添加音轨, 生成, ni dans l'aide ouverte ; compte de gestes approché, commun avec SYN-090
  - fonction: SYN-090 | trouvee: non | gestes: 45 | marche: pas jugé | facile: 0 | faite: - | preuve: #115 | pourquoi: l'éditeur de la prise offre couper, volume, inverser, bibliothèque et position, jamais « en notes » ; compte approché, commun avec SYN-089
  - fonction: SYN-095 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #58 | pourquoi: 2 notes jouées sans enregistrer retrouvées par l'horloge ; ↶ pendant la prise passe de 2 à 1 note (#44) ; deux icônes sans mot, loin des touches en police 200 %
  - fonction: SYN-097 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #46 | pourquoi: 重来 relance le décompte et 保留 garde (#53), mais rien ne dit où la prise est rangée
  - fonction: ACC-007 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #92 | pourquoi: carte de l'accueil, sous « 还有 6 个 » (#77), et 更多 › 录下我的声音 en Simple (#92) ; les deux ouvrent la bonne page, le bouton ● 新录音 est plus bas ; pas de nouvelle prise lancée de là
creation: en partie | ce que j'ai fait: un morceau Gabber avec une prise de voix de 11,4 s et une petite mélodie jouée au clavier ; mon air sifflé n'est jamais devenu des notes
note-navigation: 3 | meilleur ecran: 你想录什么？ (13) | pire ecran: l'éditeur de la prise (24) | phrase: Enregistrer est très simple, mais je n'ai trouvé nulle part comment changer ce que je siffle en mélodie.
abandon: jamais
incidents-banc:
  - geste: 15 | attente: 6 | vu: faute de ma part : deux commandes dans un même message (attends 6, puis regarde image), contre la consigne
  - geste: 100 | attente: 0 | vu: faute de ma part, une seconde fois : deux gestes dans un même message (écrans 100 et 101), le second décidé sans avoir lu l'écran 100
  - geste: 87 | attente: 0 | vu: l'accordeur dit « 无法打开麦克风（权限问题，或有录音正在进行）。 » alors que la prise de voix a marché (#14) ; encore affiché à l'écran 89 ; sans doute le micro du banc, pas classé en défaut
  - geste: 115 | attente: 0 | vu: outils utilisés hors human-act.py : Read pour les 3 images du siège (écrans 15, 22, 57) ; cat de la consigne et de ce rapport ; écriture de ce rapport au shell
  - geste: 115 | attente: 0 | vu: mesure du banc : mission voix réussie, 1 prise sur une piste audio. Vu de mon côté : prise #17, lecture du morceau depuis la prise #28-29 (son non jugé), piste 人声 encore là après Retour vers l'accueil #109
defauts:
  - geste: 70 | ecran.vu: 71 | cible: bouton (? dans un rond) « 帮助 快速导览、向导、术语表 » | geste.type: touche
    attendu: pouvoir chercher dans l'aide comment changer un air sifflé ou un enregistrement en notes | obtenu: ni recherche ni mention dans la page d'aide, les « ? » du clavier (#80) et de la voix (#94) ; visite rapide, glossaire et suite du guide non ouverts ; l'appli ne promet cette fonction sur aucun écran vu
    symptome: sans-aide
    gravite: mission-impossible | revu: oui: ecran 115 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 15 | cible: 停止并保留 | geste.type: glisse
    attendu: le bouton d'arrêt visible dès que la prise de voix commence | obtenu: en police 200 %, il est sous le bas de l'écran, il faut glisser pendant qu'on chante
    symptome: hors-pouce
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 39 | ecran.vu: 38 | cible: 用键盘弹旋律 | geste.type: glisse
    attendu: les touches visibles quand l'enregistrement au clavier démarre | obtenu: en police 200 %, la prise tourne et les touches sont hors de l'écran
    symptome: hors-pouce
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 53 | ecran.vu: 53 | cible: 保留 | geste.type: touche
    attendu: un message qui dit où ma mélodie est gardée | obtenu: le panneau se ferme sans rien dire
    symptome: incompris
    gravite: finition | revu: oui: ecran 59 | banc?: non | promesse: -
