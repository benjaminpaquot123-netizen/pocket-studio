code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf

siege: b | profil: t15-Ab | lang: ja | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « よくできました、成功！ » / « 成功 次のステップ » / « よくできました、章クリア！ » | ecran: 11, 12, 18, 44 | tenue: oui | pourquoi: chaque étape réussie affiche « 成功 », chaque chapitre « 章クリア » (sauf ch. 4 et 13, voir défauts)
promesse: id=P061 | texte: « おめでとう、曲が完成！ 全部聴き直して、まだ変えていけるよ。 » | ecran: 183 | tenue: oui | pourquoi: écran final du tuto après le partage, avec « 自分の曲を聴く » et « チュートリアルを閉じる »
promesse: id=P063 | texte: « モードでチュートリアルのレベルも決まります。 » / « シンプル チュートリアル付き » | ecran: 2 | tenue: oui | pourquoi: le choix シンプル a lancé le tuto en « かんたん » (affiché dans chaque en-tête)
hesitations:
  - ecran: 41 | cherchais: quoi faire à l'étape 2 du ch. 3 | regarde: d'abord l'aide de vérification « まだ弱くする打音があります（マス 16）… », la consigne réelle cachée derrière « 続きを読む »
  - ecran: 71 | cherchais: le bouton « 次の小節にコピー » | regarde: il s'appelle seulement « コピー »
  - ecran: 171 | cherchais: pourquoi la consigne dit encore « 「コード」 » alors que je l'ai baissée (−7) | regarde: l'aide n'est passée à « 「メロディ」 » qu'après avoir rouvert « 自分でやる » (écran 174)
abandon: jamais
incidents-banc:
  - geste: 178 | attente: 55 | vu: export M4A bloqué à « 100% » ~55 s avant le choix de l'appli (banc, export non représentatif)
defauts:
  - geste: 41 | ecran.vu: 41 | cible: « まだ弱くする打音があります（マス 16）：それぞれ長押しして「ソフト」。 » | geste.type: lecture
    attendu: la consigne « あなたの番：…長押しして、「ソフト」。 » visible en premier | obtenu: aide de contrôle en tête, consigne repliée sous « 続きを読む »
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 71 | ecran.vu: 71 | cible: « あなたの番：「次の小節にコピー」をタップ：2小節目と3小節目が埋まる。 » | geste.type: lecture
    attendu: un bouton « 次の小節にコピー » | obtenu: bouton « コピー » (même écart ch. 7, écran 97)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 97 | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 58 | cible: « あなたの結果を聴きました。ステップを終えるには、次にお手本を聴いてください。 » | geste.type: touche
    attendu: après l'exemple, message « 章クリア » | obtenu: le vieux texte « écoute l'exemple » reste, seulement « 次へ », pas de fin de chapitre (même chose ch. 8 écran 107, ch. 13 écran 168 sans « 章クリア »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 168 | banc?: non | promesse: P059
  - geste: 171 | ecran.vu: 172 | cible: « 丸で囲んだスライダーを下にドラッグ：「コード」。 » | geste.type: glisse
    attendu: l'aide passe à « メロディ » dès que « コード » est baissée | obtenu: l'aide reste sur « コード » tant qu'on ne rouvre pas le panneau
    symptome: texte-faux | gravite: gene | revu: oui: ecran 174 | banc?: non | promesse: -
  - geste: 23 | ecran.vu: 24 | cible: grille de pas de la kick | geste.type: touche
    attendu: la grille reste en place | obtenu: elle descend d'environ 50 px quand la ligne d'aide apparaît (y 357→406), risque de toucher à côté
    symptome: saut | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 62 | cible: « チャプター 6/15 · ステップ 1/3 · かんたん » | geste.type: regarde image
    attendu: « かんたん » sur une ligne | obtenu: coupé « かん / たん » dans l'en-tête du tuto (revu écrans 74, 79, 93, 155, 183)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 183 | banc?: non | promesse: P063
  - geste: 4 | ecran.vu: 4 | cible: « オープンハ-イハット » | geste.type: regarde
    attendu: « オープンハイハット » | obtenu: mot japonais coupé par un tiret (puis « オープン-ハイハット » écran 5)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 5 | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 13 | cible: « 少し東洋的なマイナースケール » / « 暗くて、少し不気味な音階 » | geste.type: lecture
    attendu: une seule définition par mot | obtenu: deux définitions différentes sur la même carte (idem リフ écrans 89, 166 ; スタブ écran 163)
    symptome: incompris | gravite: finition | revu: oui: ecran 163 | banc?: non | promesse: -
  - geste: 176 | ecran.vu: 176 | cible: « あなたの番：「シェア」をタップ：アプリが音声ファイルを作る。「M4A」… » | geste.type: lecture
    attendu: une consigne courte pour un débutant | obtenu: un paragraphe très long (M4A, WAV, −14, LUFS, ソロ, ミュート) dans la consigne
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 177 | ecran.vu: 177 | cible: champ « 名前 » contenu « マイソング » / « 曲の名前は「マイプロジェクト 1」のままです。 » | geste.type: regarde
    attendu: un seul nom clair pour mon morceau | obtenu: deux noms différents à l'écran, interrupteur pas clair
    symptome: incompris | gravite: finition | revu: oui: ecran 183 | banc?: non | promesse: -
mots-faux:
  - ecran: 15 | vu: « 丸で囲まれている » | attendu: contour en pointillés (ce n'est pas un rond)
  - ecran: 129 | vu: « 「パートイントロを作る」 » | attendu: « パート「イントロ」を作る » (le bouton a des guillemets ; idem ch. 8, 10, 12)
  - ecran: 155 | vu: « 赤い× » | attendu: cohérent avec l'aide « 取り消し線 » (ch. 2) : deux noms pour la même marque

maladresses (2 demandées) :
  - mauvais bouton : « ドリアン » au lieu du mode demandé (écran 15) : pas de message, mais le bon bouton reste entouré en pointillés ; je m'en suis sorti. Case de kick en trop (écran 23) : barrée + « ここに1回多い（取り消し線） », très clair.
  - retour au mauvais moment : écran 12 (rouvre juste le panneau, « よくできました、成功！ ») ; pendant la lecture écran 35 → accueil avec « ■ 停止中 · 曲は保存されています。 », « 続ける » reprend au ch. 3 étape 1. L'appli aide à se rattraper.
fin : tuto entier fait (15/15) en ~183 gestes sur 250.
