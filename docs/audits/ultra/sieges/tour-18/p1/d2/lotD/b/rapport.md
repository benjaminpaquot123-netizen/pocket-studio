code testé : 1362876e7821f4c16ae244144589d77ba8490e87
joué par : sous-agent neuf
siege: b | profil: t181-Db | lang: ja | device: phone | font: 100 | mode: pro (simple jusqu'à #99, passé en pro à #100)
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P024 | texte: 構成：タイムライン上の曲のパート。ブロックをダブルタップで開きます。 | ecran: 114 | tenue: oui | pourquoi: onglet 構成 (mode pro), deux touches sur un bloc « E · イントロ 2 » de la piste パッド (#102) ouvrent la grille de notes ; le titre affichait « パート：A · イントロ » car la lecture passait d'E à A à ce moment-là (cause supposée, pas rejouée)
perdu:
  - geste: #1 | ecran: 1 accueil | je voulais: faire un morceau avec l'assistant | j'ai touché: « 曲を作って » | attendu: le choix du style | obtenu: trop loin de mon pouce gauche, 3 essais (#1, #2, #4) | gestes pour m'en sortir: 16 | genre: introuvable
  - geste: #10 | ecran: 10 その他 | je voulais: revenir au choix « 曲を作って » | j'ai touché: « マイプロジェクト » | attendu: la liste des morceaux | obtenu: trop loin du pouce ; ヘルプ (#11) n'y mène pas non plus | gestes pour m'en sortir: 7 | genre: introuvable
  - geste: #24 | ecran: 24 マイソング | je voulais: voir les parties de mon morceau | j'ai touché: glissé vers le haut, encore et encore | attendu: les parties en haut de « マイソング » | obtenu: elles sont sous toutes les pistes, 7 glissés (#24 à #30) | gestes pour m'en sortir: 7 | genre: trop de pas
  - geste: #44 | ecran: 45 feuille « パート 18 » | je voulais: calmer cette répétition-là seulement | j'ai touché: « 2 · ＋ベース » | attendu: un seul passage change | obtenu: les autres passages aussi, vu en ouvrant « パート 17 » (écran 48) | gestes pour m'en sortir: 4 | genre: retour surprenant
  - geste: #87 | ecran: 87 鍵盤 | je voulais: changer les notes | j'ai touché: « ノート » | attendu: la grille de notes | obtenu: trop loin du pouce ; « コード » (#88) ne change pas les notes, « 曲のコード » non plus faute d'atteindre 適用 (#94) | gestes pour m'en sortir: 17 | genre: introuvable
ecrans-vus:
  - accueil de bienvenue : 1
  - « シンプル？プロ？ » : 7
  - リズム : 8
  - マイソング : 9
  - その他 (simple) : 10
  - ヘルプ (simple) : 12
  - accueil « 何をする？ » : 15
  - « 新しい曲 » : 17
  - choix du style : 18
  - feuille d'une partie « パート 17 · C · ドロップ » : 37
  - confirmation « パートを曲から外す » : 54
  - 鍵盤 : 63
  - « 音の元：リード » : 66
  - « 曲のコード » : 93
  - liste des accords d'une mesure : 96
  - « この曲のモード » : 100
  - その他 (pro) : 101
  - 構成 › タイムライン : 102
  - サウンド › ノート : 103
  - ヘルプ (pro) et 用語集 : 107
  - visite « クイックツアー » : 112
maladresses:
  - geste: #54 | j'ai fait retour au lieu de confirmer le retrait d'une partie | l'appli m'a aidé : rien de perdu, la partie était toujours là
  - geste: #80 | j'ai touché « 4 · 全開 » en visant « 1 · パッド » (la feuille avait changé de hauteur) | l'appli m'a aidé : le message dit « エネルギーを 4 に », je corrige en une touche (#81)
  - geste: #67 | retour pour fermer une feuille déjà fermée | l'appli ne m'a rien fait perdre : la page est juste remontée en haut
  - geste: #97 | glissé vers le bas pour faire défiler « 曲のコード », la feuille s'est fermée | pas aidé : l'essai d'accords est perdu sans un mot
fonctions:
  - fonction: MOR-006 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 5 | preuve: #60 | pourquoi: « + » passe A · イントロ de ×1 à ×2 (99 mesures), « − » revient à ×1 (91, #61) ; ce réglage n'existe pas sur les groupes en morceaux
  - fonction: MOR-007 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #34 | pourquoi: « − » enlève une mesure en 1 geste ; écrire 4 puis OK marche aussi (#40, #84), mais le nombre affiché ne se touche pas et la case perd le curseur après ✕
  - fonction: MOR-008 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #31 | pourquoi: ▶ joue le groupe, ⌄ montre les 5 bouts (#32) ; le sous-titre « ほかのパートのトラックのミックス » est obscur
  - fonction: MOR-030 | trouvee: seul | gestes: 2 | marche: en partie | facile: 2 | faite: 1 | preuve: #44 | pourquoi: le bouton « 7 個すべて » est hors de mon pouce gauche (#45), jamais essayé donc ; mais l'énergie change déjà plusieurs passages d'un coup sans le dire
  - fonction: MOR-041 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #42 | pourquoi: « 複製 » ajoute la partie juste après, 98 mesures ; je n'ai vu aucun message de confirmation
  - fonction: MOR-043 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 5 | preuve: #58 | pourquoi: « 外す » demande une confirmation puis retire la partie (91 mesures) ; refait à #75
creation: finie | ce que j'ai fait: morceau afro house passé de 96 à 87 mesures : drop raccourci et répété autrement, ドロップ 3 et un bout du ブレイク retirés, ブレイク à 4 mesures et énergie 1, son リード → ベル, une note ajoutée au パッド ; verdict du banc : « reussie » (son, mélodie et structure changés)
note-navigation: 3 | meilleur ecran: マイソング, la liste des parties avec ▶ ⌄ − + | pire ecran: l'accueil de bienvenue tenu de la main gauche | phrase: raccourcir mon morceau est simple, mais les boutons qui comptent sont trop haut pour mon pouce gauche
abandon: jamais
incidents-banc:
  - geste: #1 | attente: 0 | vu: aucun écran manquant, aucun gel. Outils hors human-act.py : au départ `cat`/`ls` des consignes, du dossier d2 et des .txt/.md de mon siège ; Read des images grille de mon siège ; `sed`/`grep`/`tail` pour abréger les réponses et relire journal.txt (numéros des gestes) ; `wc` sur images.txt ; notes.md et rapport.md écrits dans le dossier du siège
  - geste: #13 | attente: 0 | vu: plusieurs commandes du banc envoyées à la suite sans relire l'écran entre deux (dont #4, #13, #23, #77 à #84) : l'échec d'écriture de #78 et la maladresse #80 en viennent en partie
defauts:
  - geste: #1 | ecran.vu: 1 | cible: « 曲を作って » | geste.type: touche
    attendu: ouvrir l'assistant depuis l'accueil, d'une main | obtenu: carte trop haute pour le pouce gauche, elle ne descend pas (#3) ; il faut passer par ゼロから始める puis revenir par « 新しい曲 »
    symptome: hors-pouce | gravite: contourne-en-16-gestes | revu: oui: ecran 5 | banc?: non | promesse: -
  - geste: #87 | ecran.vu: 87 | cible: « ノート » | geste.type: touche
    attendu: ouvrir les notes de la piste en mode simple | obtenu: trop haut pour le pouce gauche, comme « メロディを録音 » à côté ; je n'ai atteint les notes qu'en passant en mode pro
    symptome: hors-pouce | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: #94 | ecran.vu: 94 | cible: « 曲全体に適用 » | geste.type: touche
    attendu: garder les accords que j'écoute | obtenu: bouton en haut de la feuille, trop loin du pouce gauche ; les accords essayés sont perdus quand la feuille se ferme (#97)
    symptome: hors-pouce | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: #45 | ecran.vu: 45 | cible: « 7 個すべて » | geste.type: touche
    attendu: choisir entre ce passage et tous les passages | obtenu: « このパートだけ » et « 7 個すべて » sont en haut de la feuille, trop loin du pouce gauche
    symptome: hors-pouce | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #44 | ecran.vu: 45 | cible: « 2 · ＋ベース » | geste.type: touche
    attendu: l'énergie change pour cette partie, ou l'appli dit que toutes changent | obtenu: « 完了：C · ドロップ のエネルギーを 2 に » ; « パート 17 », à 3 avant (écran 42) et dont je n'ai pas touché l'énergie, est aussi à 2 (écran 48) ; 元に戻す répond « 元に戻しました：曲の構成 »
    symptome: incompris | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: #78 | ecran.vu: 79 | cible: champ « 小節 » | geste.type: ecris
    attendu: après ✕, écrire le nouveau nombre tout de suite | obtenu: la case est vide mais sans curseur, rien ne s'écrit ; il faut la toucher d'abord (#82)
    symptome: rien | gravite: finition | revu: non | banc?: clavier | promesse: -
  - geste: #35 | ecran.vu: 35 | cible: « 5 小節 » | geste.type: touche
    attendu: écrire la longueur ici, entre − et + | obtenu: rien ; il faut toucher le nom de la partie pour trouver la case
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #113 | ecran.vu: 114 | cible: « シンプルモード（設定）では4つだけ：マイソング、リズム、鍵盤、シェア。 » | geste.type: touche
    attendu: la visite dit les vrais onglets du mode simple | obtenu: il y en a 5, avec ミックス (écran 87), et « この曲のモード » dit « 5つのタブ » (écran 100)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 100 | banc?: non | promesse: -
  - geste: #112 | ecran.vu: 113 | cible: « ↶ ↷ 取り消しとやり直し：いつでも元に戻せます。 » | geste.type: touche
    attendu: ↶ ↷ dans la barre du haut, comme le dit la page « 上のバー » | obtenu: ils sont en bas de l'écran (écran 102)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 111 | banc?: non | promesse: -
  - geste: #62 | ecran.vu: 63 | cible: « パッド Nappe 1 · Sélection House » | geste.type: touche
    attendu: des noms de sons en japonais | obtenu: du français, aussi sur « ベース 808 1 · Sélection House »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 87 | banc?: non | promesse: -
mots-faux:
  - ecran: 63 | vu: Nappe 1 · Sélection House | attendu: パッド 1 · ハウスセレクション
  - ecran: 63 | vu: 808 1 · Sélection House | attendu: 808 1 · ハウスセレクション
  - ecran: 69 | vu: ほかのパートのトラックのミックス | attendu: une phrase simple qui dit ce que joue ce bout
