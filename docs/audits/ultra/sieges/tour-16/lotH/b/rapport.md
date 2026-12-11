code testé : 08c36f0c294516bb044b349b237c23a99fd04b5c
joué par : sous-agent neuf
siege: b | profil: t16-Hb | lang: ja | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P063 | texte: モードでチュートリアルのレベルも決まります。 / シンプルチュートリアル付き | ecran: 4 | tenue: oui | pourquoi: le choix Simple/Pro annonce bien le niveau du tuto ; mais en Pro on n'obtient que le tuto Pro, le Facile oblige à repasser toute l'appli en Simple
promesse: id=P059 | texte: 成功 次のステップ / よくできました、成功！ | ecran: 22 | tenue: oui | pourquoi: chaque geste réussi affiche « 成功 », chaque fin de chapitre « よくできました、章クリア！ »
promesse: id=P061 | texte: (non affiché) | ecran: 188 | tenue: pas vue | pourquoi: la dernière étape « 曲をシェアしよう » n'est jamais validée après trois partages, le tuto reste sur « もう少しで完成！ »
hesitations:
  - ecran: 11 | cherchais: le tuto Facile en restant en mode Pro | regarde: liste des chapitres Pro, puis « シンプルに戻る » qui bascule toute l'appli en Simple
  - ecran: 97 | cherchais: quoi faire après les 5 notes de la mesure 2 (la carte disait encore « 2小節目の5音を書こう ») | regarde: la petite aide « 「コピー」で続きも埋まるよ » sous la grille
  - ecran: 141 | cherchais: quelles cases sont « タムのパッドの最後の拍の直前の3マス » (aucune case en pointillé, contrairement aux autres chapitres) | regarde: les numéros de temps 1-4 de la grille, j'ai deviné les cases 10-11-12
abandon: ecran 188 | parce que l'étape finale « 曲をシェアしよう » reste « あなたの番 » après trois partages (M4A Files, M4A WhatsApp, WAV Gmail) : impossible d'atteindre le bravo
incidents-banc:
  - geste: 163-166 | attente: 40 | vu: export M4A bloqué à « 100% » environ 40 s avant la liste des applis (le banc dit export non représentatif)
  - geste: 181-185 | attente: 150 | vu: export WAV à « 100% » plus de 2 min avant la liste des applis
  - geste: 33 | attente: 0 | vu: mon propre tube vers head a cassé la sortie (BrokenPipe), le geste est quand même passé ; outils utilisés hors human-act.py : Bash (sed, grep, head, tail, cat sur un fichier de sortie dans mon brouillon) et l'outil Read sur les screen-N-grille.png produits par « regarde image »
defauts:
  - geste: 186 | ecran.vu: 187 | cible: あなたの番：曲をシェアしよう。アプリがオーディオファイルにするよ。 | geste.type: touche
    attendu: après un partage réussi (« 準備できました »), l'étape se valide et le tuto affiche son bravo final | obtenu: l'étape reste « あなたの番 », « 次へ » mène à « もう少しで完成！ 残り 1 ステップ » qui renvoie à la même étape ; trois essais (M4A/WAV, 3 applis)
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 188 | banc?: fichier | promesse: P061
  - geste: 12 | ecran.vu: 13 | cible: シンプルに戻る | geste.type: touche
    attendu: en mode Pro, pouvoir suivre le tuto Facile (ou choisir son niveau dans le tuto) | obtenu: seule voie : « シンプルに戻る », qui fait passer toute l'appli en mode Simple
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: oui: ecran 13 | banc?: non | promesse: P063
  - geste: 98 | ecran.vu: 97 | cible: あなたの番：2小節目の5音を書こう。 | geste.type: touche
    attendu: une fois les 5 notes posées, la carte dit l'étape suivante (copier) | obtenu: la carte garde la même consigne, seule une petite aide sous la grille parle de « コピー »
    symptome: sans-aide
    gravite: contourne-en-2-gestes | revu: oui: ecran 99 | banc?: non | promesse: -
  - geste: 91 | ecran.vu: 92 | cible: (grille du piano, mesure 2) | geste.type: touche
    attendu: lignes de notes aussi grandes qu'en mesure 1 (environ 30 px) | obtenu: la grille dézoome d'un coup, lignes d'environ 8 px, notes en pointillé minuscules à viser
    symptome: hors-pouce
    gravite: finition | revu: oui: ecran 92 | banc?: non | promesse: -
  - geste: 126 | ecran.vu: 127 | cible: あと：…、サビ、エンディング。 | geste.type: touche
    attendu: la liste restante reprend la consigne « 最後にイントロ » | obtenu: la liste finit par « エンディング », partie qui n'existe pas dans « 追加 » ; c'est bien « イントロ » qui valide
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 137 | banc?: non | promesse: -
  - geste: 156 | ecran.vu: 157 | cible: 丸で囲んだスライダーを下にドラッグ：「コード」。 | geste.type: glisse
    attendu: après « コード » à −1, la consigne passe à « メロディ » et montre le curseur entouré | obtenu: la consigne reste sur « コード », aucun cercle visible, « メロディ » est caché à droite (bouton ›)
    symptome: sans-aide
    gravite: contourne-en-2-gestes | revu: oui: ecran 159 | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 58 | cible: ステップを終えるには、次にお手本を聴いてください | geste.type: touche
    attendu: chapitre fini = « 章クリア » sans consigne périmée | obtenu: « 完了 » mais la vieille consigne reste (même chose écran 160 : « 丸で囲んだスライダー… » sous « 章クリア »)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 160 | banc?: non | promesse: P059
  - geste: 10 | ecran.vu: 11 | cible: チャプター (liste) | geste.type: touche
    attendu: tuto neuf = chapitres à 0 | obtenu: chapitres 4 à 9 déjà notés partiellement faits (1/5, 1/3, 1/4, 1/3, 1/2, 5/6)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 63 | cible: チャプター 5/15 · ステップ 1/3 · かんたん | geste.type: touche
    attendu: en-tête sur une ligne, nombre d'étapes juste | obtenu: « かんたん » coupé en « かん / たん » sur deux lignes (écrans 63, 78, 86, 141) ; chapitres 5 et 6 passent de « ステップ 2/3 » à « 完了 »
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 141 | banc?: non | promesse: -
  - geste: 166 | ecran.vu: 167 | cible: 統合 −17.5 LUFS | geste.type: touche
    attendu: même volume qu'annoncé avant l'export (« 音量：−13.7、ストリーミング音楽並み ») | obtenu: le fichier fini annonce −17.5 LUFS
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 178 | banc?: son | promesse: -
mots-faux:
  - ecran: 10 | vu: シンセウェーブ | attendu: シンセウェイヴ (nom du style dans la liste et le kit)
  - ecran: 56 | vu: お手本 | attendu: 例 (même chose que le bouton « 例を聴く »)
  - ecran: 13 | vu: かんたん | attendu: シンプル (nom du tuto à l'écran 4 : « シンプルチュートリアル »)
