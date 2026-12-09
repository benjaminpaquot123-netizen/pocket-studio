code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: b | profil: t12-Ab | lang: ja | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1 (écran 20), chap3 (écran 44), bravo (écran 171) : les 3 atteints
promesse: id=P059 | texte: 成功 次のステップ / できました！曲の色が決まりました。 / よくできました、成功！ | ecran: 14 | tenue: oui | pourquoi: chaque étape réussie affiche « 成功 » et un message de réussite (écrans 14, 19, 73, 120).
promesse: id=P061 | texte: おめでとう、曲が完成！ 全部聴き直して、まだ変えていけるよ。 | ecran: 171 | tenue: oui | pourquoi: le message final dit bien « morceau fini, tu peux tout réécouter et continuer à le changer », avec un trophée et le bouton 自分の曲を聴く.
promesse: id=P063 | texte: モードでチュートリアルのレベルも決まります。 / シンプル チュートリアル付き | ecran: 2 | tenue: oui | pourquoi: le mode Simple lance le tuto « かんたん », affiché sur chaque en-tête de chapitre ; le texte parle d'un « 上のバッジ » qu'on ne voit pas sur cet écran.
hesitations:
  - ecran: 63 | cherchais: la consigne de l'étape après avoir sauté l'exemple avec 次へ | regarde: la carte repliée n'affiche que « お手本を聴かずにスキップしました。 », il faut toucher 読む pour lire quoi faire (revu écrans 93 et 115).
  - ecran: 74 | cherchais: les notes en pointillé indiquées par « 点線のノートがあと 2 個、もっと上 ↑ ここをタップ » | regarde: toucher l'indice ne fait pas défiler, j'ai dû passer par 自分でやる.
  - ecran: 161 | cherchais: le curseur entouré dont parle la consigne | regarde: après avoir baissé « コード » la consigne dit encore « コード » ; le curseur « メロディ » restant est caché à droite, derrière la flèche ›.
abandon: jamais
incidents-banc:
  - geste: 166 | attente: 40 | vu: l'export M4A reste à « 100% » environ 40 s avant la feuille de partage ; le banc précise que la durée d'export n'est pas représentative.
  - geste: 96 | attente: 0 | vu: la vue texte liste parfois certaines lignes en double (écrans 96-97, 109, 161), et les notes en pointillé du piano roll n'y apparaissent pas (seulement sur l'image).
  - geste: 1 | attente: 0 | vu: aucun outil hors human-act.py, sauf Read des captures du siège et du fichier de consignes.
defauts:
  - geste: 63 | ecran.vu: 63 | cible: お手本を聴かずにスキップしました。 読む | geste.type: touche
    attendu: la carte repliée du tuto montre la consigne de l'étape (あなたの番：…) | obtenu: seulement « tu as sauté l'exemple », la consigne est cachée derrière 読む
    symptome: sans-aide | gravite: contourne-en-1-gestes | revu: oui: ecran 93 | banc?: non | promesse: -
  - geste: 60 | ecran.vu: 60 | cible: あなたの結果を聴きました。ステップを終えるには、次にお手本を聴いてください。 | geste.type: touche
    attendu: après les deux écoutes : message de réussite et bouton « 次の章 » | obtenu: l'étape est cochée mais le vieux message « écoute l'exemple » reste ; chapitre 完了 sans bouton 次の章, seulement 次へ
    symptome: texte-faux | gravite: finition | revu: oui: ecran 158 | banc?: non | promesse: P059
  - geste: 161 | ecran.vu: 161 | cible: 丸で囲んだスライダーを下にドラッグ：「コード」。 | geste.type: glisse
    attendu: une fois « コード » baissé, la consigne passe à « メロディ » et montre où il est | obtenu: elle dit toujours « コード » ; aucun cercle visible ; le curseur « メロディ » est hors écran à droite
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 162 | banc?: non | promesse: -
  - geste: 74 | ecran.vu: 74 | cible: 点線のノートがあと 2 個、もっと上 ↑ ここをタップ | geste.type: touche
    attendu: toucher l'indice fait défiler le piano roll jusqu'aux notes en pointillé | obtenu: rien ne bouge ; il faut passer par 自分でやる
    symptome: rien | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 72 | ecran.vu: 72 | cible: 「次の小節にコピー」をタップ | geste.type: touche
    attendu: un bouton nommé « 次の小節にコピー » | obtenu: le bouton s'appelle seulement « コピー »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 84 | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: 例を聴く | geste.type: touche
    attendu: écouter l'exemple sans rien changer au projet | obtenu: le pad « スタジオキック » est renommé « キック » et 元に戻す s'allume
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 63 | ecran.vu: 63 | cible: チャプター 5/15 · ステップ 2/4 · 2/2 · かんたん | geste.type: touche
    attendu: l'en-tête du chapitre tient proprement | obtenu: « かん / たん » est coupé sur deux lignes (revu sur l'en-tête final « チュートリアル完了：おめでとう！ · かん/たん »)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 171 | banc?: non | promesse: -
  - geste: 87 | ecran.vu: 87 | cible: piano roll des accords (note du haut) | geste.type: touche
    attendu: toutes les notes de l'accord visibles | obtenu: la note du haut est à moitié coupée en haut du piano roll ; même chose écran 151, l'étiquette « シンバル · ここに点線のマスがあと1個 » est cachée en haut
    symptome: cache | gravite: finition | revu: oui: ecran 151 | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 17 | cible: マイナー | geste.type: touche
    attendu: (bourde volontaire : mauvais bouton au lieu de フリジアン) un petit signe que ce n'est pas le choix demandé | obtenu: rien ne le dit, mais le bon bouton a un contour en pointillé et la correction est facile (écrans 18-19) ; retour au mauvais moment (écran 20) : revenu au tuto proprement, rien perdu
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 11 | cible: テンポ (champ à 3 chiffres) | geste.type: ecris
    attendu: un avertissement quand je tape 4 chiffres | obtenu: le champ s'arrête à « 133 » sans rien dire ; corrigé avec ⌫ ; et le tempo choisi (132) ne s'applique pas tout de suite, le projet part à 120 (expliqué plus tard à l'étape 2)
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 121 | vu: 「パートイントロ 2を作る」をタップ | attendu: 「パート「イントロ 2」を作る」をタップ (le nom de la partie est collé au mot パート, sans guillemets ; pareil à 123, 125, 127, 129, 131, 144, 150)
  - ecran: 41 | vu: まだ弱くする打音があります（マス 16） en début de consigne | attendu: la consigne d'abord (あなたの番：…), puis le reste à faire
  - ecran: 153 | vu: スタブ défini deux fois de deux façons (一撃のように弾く、短く乾いたコード / とても短いコード。パンチのような音。) | attendu: une seule définition
  - ecran: 2 | vu: 上のバッジ | attendu: un badge visible, ou retirer ce renvoi
  - ecran: 165 | vu: 曲の名前は「マイプロジェクト 1」のままです。 (interrupteur coupé) alors que le champ 名前 dit « マイソング » | attendu: un seul nom clair pour le morceau
