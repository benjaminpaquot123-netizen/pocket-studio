code testé : dc9ee8d62fc28adfe40d756b580724344316135c
joué par : sous-agent neuf

siege: a | profil: t182-Ia | lang: ja | device: phone | font: 100 | mode: simple
mission: remix-voix | buts: separe, decoupe, pose (verdict du banc : partielle, « séparée : oui ; pad « Voix » : non » ; vu à l'écran : voix coupée de 4 à 8 s écran 44, posée sur le pad live 1 écran 46 et sur une piste écrans 47-48, phrase de voix sur le pad 2 qui joue écran 55)
promesse: id=P005 | texte: リミックス トラック分離：ドラム、ベース、ボーカル、その他。 | ecran: 70 | tenue: oui | pourquoi: la chanson choisie est séparée (écran 9) et les quatre pistes ドラム, ベース, 残り, ボーカル sont là avec leur écoute (écran 30)
perdu:
  - geste: 25 | ecran: 35 (マイソング) et 61 (リズム) | je voulais: que mon kick joue avec la chanson | j'ai touché: キック, ステップ 1 | attendu: le kick s'entend sous la chanson ajoutée ensuite | obtenu: la chanson devient la partie B · サビ, mon kick reste dans la partie A qui n'est pas dans le morceau ; リズム s'ouvre encore sur A alors que la barre du haut dit サビ | gestes pour m'en sortir: 2 | genre: perdu
  - geste: 31 | ecran: 31 (Ma chanson préférée をプロジェクトに入れる) | je voulais: mettre la chanson dans mon morceau | j'ai touché: プロジェクトに入れる | attendu: « 曲全体をブロック A から », donc la chanson en A | obtenu: elle arrive en partie B · サビ | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 41 | ecran: 42 (曲をカット) | je voulais: couper un bout de voix et le poser | j'ai touché: 曲をカット | attendu: voir la voix dessinée et où poser le bout | obtenu: pas de dessin du son vu sur l'image, et les boutons pour poser sont plus bas, hors de vue | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 46 | ecran: 47 (曲をカット) | je voulais: mettre mon bout de voix dans le morceau | j'ai touché: 曲へ | attendu: qu'on me demande où | obtenu: posé tout seul à la mesure 3, au milieu du サビ | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 51 | ecran: 52 (マイパーツ) | je voulais: poser la phrase sur le pad 2 | j'ai touché: 2 | attendu: « c'est fait », et un bouton 元に戻す | obtenu: un bouton « キャンセル » alors que c'est déjà posé ; j'ai peur de tout effacer, je n'y touche pas | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 52 | ecran: 53 (Live, ブロック) | je voulais: voir mes pads | j'ai touché: パッドへ行く | attendu: la page des pads | obtenu: la grille ブロック | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - accueil : 1
  - choix シンプル / プロ : 2
  - page Remix : 3
  - dialogue まず分離モデルを : 4
  - téléchargement du modèle : 5
  - chanson séparée : 9
  - confirmation この曲を削除する？ : 12
  - chargement de la chanson : 18
  - séparation en cours : 19
  - マイプロジェクト (liste) : 23
  - 新しい曲 : 24
  - リズム : 25
  - マイソング : 27
  - dialogue プロジェクトに入れる : 31
  - 曲をカット : 42
  - マイパーツ : 49
  - Live ブロック : 53
  - Live パッド : 54
  - menu des parties : 62
  - ミックス : 69
  - page BenStudio 何をする？ : 70
maladresses:
  - geste: 5 | j'annule le téléchargement du modèle juste après l'avoir lancé | oui : message clair, je relance sans rien perdre
  - geste: 11 | je touche la corbeille de la chanson séparée | oui : on me demande, et on m'explique qu'il faudra la séparer à nouveau
  - geste: 22 | je quitte le Remix en pleine séparation | oui : elle continue, et マイソング me montre où elle en est
  - geste: 36 | j'annule l'ajout de la chanson, puis je le rétablis | en partie : tout revient, mais le message parle de « コード »
fonctions:
  - fonction: REM-001 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #3 | pourquoi: la carte de l'accueil parle de retirer la voix d'une chanson, puis un gros bouton 曲を選ぶ
  - fonction: REM-003 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #9 | pourquoi: je choisis la chanson, l'appli prévient des 174 MB en données mobiles, puis sépare ; les quatre pistes sont là écran 30
  - fonction: REM-006 | trouvee: seul | gestes: 1 | marche: en partie | facile: 4 | faite: 3 | preuve: #20 | pourquoi: téléchargement annulé du premier coup (écran 6) ; séparation bien annulée avec « 分離をキャンセルしました。 » (écran 20), mais キャンセル touché pendant le chargement n'annule rien, deux fois sur deux (écrans 19 et 22)
  - fonction: REM-007 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #28 | pourquoi: carte avec pourcentage dans マイソング (écran 27), détail avec temps restant et キャンセル ; rien ne l'indique sur リズム où j'arrive après avoir créé le morceau (écrans 25-26)
  - fonction: REM-012 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #35 | pourquoi: « 自分の曲と一緒に鳴らす » met la chanson entière (20 小節, 0:40) et elle joue ; un détail : annoncée en A, elle arrive en B
  - fonction: ACC-022 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #25 | pourquoi: dossier, 新しい曲, ゼロから始める : morceau vide ouvert, la séparation continue à côté
creation: finie | ce que j'ai fait: séparation lancée, annulée puis relancée, morceau vide commencé pendant ce temps, chanson entière posée dedans, ajout annulé puis rétabli, un bout de voix sur une piste, deux sur des pads, quatre kicks dans le サビ ; le tout joue (écran 68)
note-navigation: 4 | meilleur ecran: page Remix pendant la séparation (28) | pire ecran: Live ブロック ouvert par « パッドへ行く » (53) | phrase: J'ai réussi tout seul et rien ne s'est effacé, mais je cherche encore où l'appli range mes bouts de voix.
abandon: jamais
incidents-banc:
  - geste: 14 | attente: 2 | vu: séparation finie avant que je puisse toucher キャンセル ; j'ai dû supprimer la chanson et recommencer pour juger REM-006
  - geste: 9 | attente: 0 | vu: « regarde image » refusé une fois (plafond de 2 images pour 7 gestes), suite en texte
  - geste: 63 | attente: 0 | vu: écart de conduite du testeur : les quatre kicks (gestes 63 à 66) envoyés ensemble sans lire l'écran entre deux ; de même les paires 43-44 et 55-56, et « regarde image » parfois envoyé avec un geste ; cibles distinctes, toutes atteintes
  - geste: 71 | attente: 0 | vu: hors human-act.py : lecture des consignes et des fichiers de mon siège (start.txt, images, journal.txt après « fin » pour numéroter les gestes), ls de mon dossier, une ligne de notes dans rapport.md, remplacée depuis
defauts:
  - geste: 52 | ecran.vu: 53 | cible: パッドへ行く | geste.type: touche
    attendu: la page パッド avec ma phrase de voix sur le pad 2 | obtenu: le Live s'ouvre sur la grille ブロック ; il faut encore toucher l'onglet パッド
    symptome: mauvais-ecran
    gravite: contourne-en-1-gestes | revu: oui: ecran 60 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: キャンセル | geste.type: touche
    attendu: la séparation s'annule | obtenu: elle démarre (« 分離中… 5 % ») ; キャンセル est maintenant environ 100 px plus bas et mon doigt tombe sur le texte ; un deuxième toucher annule
    symptome: rien
    gravite: contourne-en-1-gestes | revu: oui: ecran 22 | banc?: temps | promesse: -
  - geste: 41 | ecran.vu: 42 | cible: 曲をカット | geste.type: touche
    attendu: voir tout de suite où envoyer le bout coupé, comme le dit le texte de la page | obtenu: パッドへ, 曲へ et Live へ sont sous le bas de l'écran, il faut faire défiler
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 36 | ecran.vu: 37 | cible: 元に戻す | geste.type: touche
    attendu: un message qui dit que l'ajout de la chanson est annulé | obtenu: « 元に戻しました：コード », alors que je n'ai pas touché aux accords ; la chanson est bien retirée
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 52 | ecran.vu: 53 | cible: パッドへ行く | geste.type: touche
    attendu: des titres entiers en haut du Live | obtenu: sur l'image, « ブロック » est coupé en haut et « テイク： » coupé au bord gauche
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 49 | vu: かけら | attendu: パーツ (le mot du titre マイパーツ, pour la même chose)
  - ecran: 31 | vu: ブロック A | attendu: パート A (le mot utilisé dans マイソング et リズム)
  - ecran: 52 | vu: キャンセル | attendu: 元に戻す (le bout est déjà posé)
