code testé : 20d57f7a1c48d3a2ac0525e27827d4172befd5f4
joué par : sous-agent neuf
siege: b | profil: t11-Cb | lang: ja | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « 成功 次のステップ » / « よくできました、成功！ » | ecran: 14 | tenue: oui | pourquoi: chaque étape réussie le dit (écrans 14, 28, 123, 142)
promesse: id=P061 | texte: « おめでとう、曲が完成！ 全部聴き直して、まだ変えていけるよ。 » | ecran: 216 | tenue: oui | pourquoi: vu à la fin du chapitre 16
promesse: id=P055 | texte: « 準備OK：テクノの音（F にチューニングしたキック、ランブル）…「あとで」なら今の音のまま。 » | ecran: 21 | tenue: non | pourquoi: écran 7 propose « テクノ キットをダウンロード（4 MB） », le kit reste « キット：スタジオ » (écran 13, « スタジオキック » écran 146) ; rien ne dit « rien à régler »
promesse: id=P026 | texte: « マスをタップでヒットを追加、指をすべらせてまとめて塗れます。ヒットを長押し：強さとロール（×2〜×8）。 » | ecran: 175 | tenue: oui | pourquoi: appui long sur un pas = 強め/ふつう/ソフト (écran 29) ; la phrase du potard (deux touchers = zéro) pas vue
oeil-neuf: q1 | ecran: 216 | image: 216 | 3 gros boutons du tuto clairs ; « マイファイル » coupé par le panneau, on le devine à peine touchable
oeil-neuf: q6 | ecran: 216 | image: 216 | preuve nette (« ✓ シェアの準備OK », chemin du fichier) ; suite claire (rejouer / refaire / fermer le tuto)
oeil-neuf: q9 | ecran: 216 | image: 216 | coupures au milieu d'un mot : « ま／だ », « クラ／ブ » (nom de fichier) ; bouton « マイファイル » caché à moitié
hesitations:
  - ecran: 98 | cherchais: les notes pointillées de l'accord | regarde: rouleau de piano ouvert loin des notes, 2 glissés pour les trouver
  - ecran: 113 | cherchais: la 2e mesure du riff | regarde: hors écran à droite, seul un liseré à x≈545
  - ecran: 162 | cherchais: « + G · ドロップ 2 » | regarde: les boutons ont glissé de 47 px après l'ajout de la ビルドアップ, mon toucher est tombé dans le vide
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: lecture par cat du brief Cb.txt, de consignes-testeur.md et de rapport.md (hors gestes)
  - geste: 212 | attente: 45 | vu: export WAV bloqué à 20 % ~45 s puis fini (le banc dit la durée non représentative)
defauts:
  - geste: #21 | ecran.vu: 21 | cible: « テクノのキットのカードが出たら、それはこのスタイル本来のドラムの音をダウンロードする。 » | geste.type: touche
    attendu: kit techno déjà là, rien à régler | obtenu: kit « スタジオ » tout le tuto, téléchargement proposé à part
    symptome: incompris | gravite: finition | revu: oui: ecran 146 | banc?: non | promesse: P055
  - geste: #102 | ecran.vu: 102 | cible: piano roll piste « コード » (accord pointillé) | geste.type: touche
    attendu: 2e accord à la hauteur pointillée | obtenu: la grille a sauté ~97 px après la 1re note, accord posé à la mauvaise hauteur
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 120 (saut de 17 px aussi sur la mélodie) | banc?: non | promesse: -
  - geste: #189 | ecran.vu: 193 | cible: courbe « フィルター カットオフ » (パートごと) | geste.type: glisse
    attendu: courbe dessinée là où je glisse | obtenu: le texte jaune disparaît au 1er trait, tout remonte de 64 px, courbe trop basse
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 193 | banc?: non | promesse: -
  - geste: #161 | ecran.vu: 162 | cible: « + G · ドロップ 2 » | geste.type: touche
    attendu: ajout de ドロップ 2 | obtenu: rien (boutons décalés de 47 px par la ligne −/+ de la partie ajoutée)
    symptome: perdu | gravite: contourne-en-1-gestes | revu: oui: ecran 163 | banc?: non | promesse: -
  - geste: #6 | ecran.vu: 6 | cible: « オープンハ-イハット » | geste.type: touche
    attendu: « オープンハイハット » | obtenu: césure avec tiret, n'existe pas en japonais
    symptome: texte-faux | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: -
  - geste: #180 | ecran.vu: 180 | cible: « エフェクト・パッド 5（クラッ／プ） » | geste.type: touche
    attendu: titre entier, texte d'aide lisible | obtenu: « クラップ » coupé en fin de ligne, le texte d'aide dessous passe sous le titre (« 雰囲気をタップして試そう… » coupé en haut)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #204 | ecran.vu: 204 | cible: fader « メロディ » (ミックス) | geste.type: glisse
    attendu: baisser d'environ 2 dB | obtenu: 10 px = rien, 20 px = −4,5 dB ; « メロディ » hors écran à droite sans signe de défilement
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 203 | banc?: non | promesse: -
  - geste: #40 | ecran.vu: 41 | cible: étiquette d'aide de l'onglet « ミックス » | geste.type: touche
    attendu: un nom propre à l'onglet | obtenu: « あなたのトラック », comme les onglets de piste
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #131 | ecran.vu: 131 | cible: « お手本を聴かずにスキップしました。 » | geste.type: touche
    attendu: rien, ou une phrase qui explique | obtenu: ce reproche en tête de presque chaque étape et à côté de « 章クリア »
    symptome: incompris | gravite: finition | revu: oui: ecran 140 | banc?: non | promesse: -
  - geste: #6 | ecran.vu: 6 | cible: onglet « + トラック » | geste.type: touche
    attendu: onglet entier | obtenu: « トラック » coupé à droite sur tous les écrans de piste
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: -
mots-faux:
  - ecran: 89 | vu: F♯（短2度） | attendu: G♭（短2度） (en F フリジアン)
  - ecran: 105 | vu: F♯ メジャー（♭II） | attendu: G♭ メジャー（♭II）
  - ecran: 167 | vu: 「ロール」×3 か ×4：連打。 | attendu: 「ロール」を ×3 か ×4 にして連打にしよう。
  - ecran: 146 | vu: グルーヴ全体が鳴ります。 | attendu: グルーヴ全体が鳴る。 (です／ます mêlé au ton familier du tuto)
  - ecran: 210 | vu: 音量：−8.0、大きめ | attendu: 音量：−8.0 LUFS、大きめ
