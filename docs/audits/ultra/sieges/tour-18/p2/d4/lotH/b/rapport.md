code testé : 6bb1ebf3291fbc38179b85f8c67065a6380053c3
joué par : sous-agent neuf
siege: b | profil: t182-Hb | lang: ja | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P066 | texte: « パッドで弾いたものを小節単位で録音し、空いているパッドか Live のブロックに置けます。上の REC は演奏全体を録音して曲にします。 » | ecran: 62 | tenue: oui | pourquoi: prises en mesures entières (écrans 7, 45, 79, 90), posées sur un pad (8, 91) et dans une brique (46, 80), et REC a bien écrit un morceau dans 曲 (68, 72)
promesse: id=P071 | texte: « 準備完了: 小節頭でスタート » | ecran: 3 | tenue: oui | pourquoi: vu sur le bouton d'enregistrement (écrans 3, 43, 77, 88) et la prise compte des mesures entières ; pour un pad qui attend, je n'ai vu qu'un anneau pâle sans texte (67, 94), et je n'ai pas pu mesurer le départ pile sur la mesure
perdu:
  - geste: #15 | ecran: 15 Pad Live | je voulais: voir si on me prévient en sortant pendant l'enregistrement | j'ai touché: retour du téléphone | attendu: une question ou un signe que ça enregistre | obtenu: l'accueil, sans rien ; l'enregistrement continuait en cachette | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #21 | ecran: 21 panneau その他 | je voulais: annuler ma dernière action, donc retrouver la prise jetée | j'ai touché: « 元に戻す » | attendu: la prise jetée revient, ou on me dit ce qui sera annulé | obtenu: rien n'est dit ; c'est ma boucle rangée en B1 qui a disparu (vu écran 23) | gestes pour m'en sortir: 5 (tout réenregistrer) | genre: retour surprenant
  - geste: #48 | ecran: 48 grille ブロック | je voulais: vérifier que ma boucle de 3 mesures tourne | j'ai touché: brique « オーディオ 1 », ligne A | attendu: un compte sur 3 | obtenu: « 小節 1/4 » puis « 3/4 » : le compte est sur 4 | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: #52 | ecran: 52 マイソング | je voulais: mettre ma boucle dans le morceau | j'ai touché: « + A » | attendu: une partie de 3 mesures | obtenu: « A · パート 1 1小節 » | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: #67 | ecran: 67 Pad Live | je voulais: enregistrer ma performance | j'ai touché: « 停止 » | attendu: elle s'ajoute | obtenu: mon 曲 de 3 mesures a été remplacé par 5 mesures sans question avant (vu écran 72) ; « 曲のバージョン（1） » permet de revenir | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #93 | ecran: 93 Pad Live page B | je voulais: jouer ma boucle par-dessus la musique | j'ai touché: pad « マイテイク 1 » | attendu: elle démarre à la mesure | obtenu: anneau pâle, puis tout s'arrête seul et ma boucle n'est jamais partie | gestes pour m'en sortir: 2 | genre: perdu
ecrans-vus:
  - Pad Live, page A : 1
  - Panneau de la prise « どこに置く？ » : 7
  - Pad Live, page B : 9
  - Accueil : 16
  - Panneau « その他 » de Pad Live : 21
  - Question « 録音を元に戻しますか？ » : 34
  - Grille « ブロック » : 47
  - Menu d'une brique « オーディオ 1 · ブロック A » : 50
  - マイソング et 曲 : 52
  - Panneau d'une partie : 56
  - Aide « 演奏を録音 » : 62
  - « パフォーマンス保存 » : 68
  - 曲のバージョン : 73
  - チャレンジ : 101
maladresses:
  - geste: #15 | retour du téléphone en plein enregistrement | pas aidé : aucun avertissement ; mais rien n'est perdu, l'enregistrement continuait à mon retour
  - geste: #100 | touché « チャレンジ » par erreur pendant que mes boucles jouaient | bien : le panneau s'ouvre en bas, ✕ le ferme en 1 geste, mes boucles jouent toujours (écran 102)
fonctions:
  - fonction: LIV-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #1 | pourquoi: le キック répond au premier toucher ; détail : l'étiquette « ショット » est coupée
  - fonction: LIV-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #2 | pourquoi: gros bouton « 演奏を録音 », le compte des mesures se voit ; manque : réécouter la prise avant de choisir où la ranger
  - fonction: LIV-093 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #7 | pourquoi: pad (#7, #90) et brique (#45, #79) marchent et le message dit où elle est ; mais la brique n'a pas de nom dans la grille
  - fonction: LIV-094 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #19 | pourquoi: « 捨てる » jette bien, mais sans question, sans message et sans retour possible
  - fonction: LIV-095 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 1 | preuve: #39 | pourquoi: demande avant d'effacer si je n'ai pas quitté Pad Live (écran 34), mais efface ma boucle rangée sans rien dire si je suis sorti puis revenu
  - fonction: LIV-096 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #46 | pourquoi: その他 puis ブロック, même projet et ma prise y est ; le titre « ブロック » est rogné en haut (image 47)
creation: finie | ce que j'ai fait: rythme joué au キック et à la スネア, boucle de 3 mesures rangée dans une brique du Live, puis retrouvée dans 曲 et allongée à la main de 1 à 3 mesures (écran 59)
note-navigation: 3 | meilleur ecran: panneau de la prise « どこに置く？ » | pire ecran: panneau « その他 » de Pad Live, à cause de « 元に戻す » | phrase: enregistrer et ranger, c'est très facile, mais moi qui ai peur de tout effacer, j'ai perdu deux boucles avec le bouton censé me rassurer.
abandon: jamais
incidents-banc:
  - geste: #102 | attente: 0 | vu: aucun gel ; verdict du banc à la fin : « mission padlive : reussie (premier son en 1 geste(s)) », d'accord avec mes trois buts (son #1, stop #12, prise #63 à #67)
  - geste: #42 | attente: 0 | vu: faute de méthode de ma part : #42 et #43 envoyés d'un coup, sans lire l'écran entre les deux ; trois autres fois, la lecture ou l'écriture de mon rapport.md est partie en même temps qu'un geste
  - geste: #2 | attente: 0 | vu: outils hors human-act.py : ls et cat du dossier du siège avant le premier geste, cat du brief et des consignes, cat >> puis lecture et écriture de rapport.md, lecture de 5 images d'écran (1, 7, 23, 47, 70)
  - geste: #2 | attente: 0 | vu: j'ai lu une fois journal.txt pour comprendre les numéros ; il montre des noms cachés qu'une personne ne voit pas, dont celui d'un bouton d'annulation d'un autre écran : la note « facile » de LIV-095 est à prendre avec prudence
defauts:
  - geste: #39 | ecran.vu: 41 | cible: « 元に戻す » | geste.type: touche
    attendu: après être sorti et revenu dans Pad Live, la même question qu'à l'écran 34 (« 録音を元に戻しますか？ ») avant d'effacer ma boucle | obtenu: aucune question, aucun message, la page saute de B à A et マイテイク 1 a disparu du pad B8 ; « 元に戻す » est ensuite grisé et je n'ai pas vu de bouton pour rétablir
    symptome: perdu | gravite: contourne-en-5-gestes | revu: oui: ecran 23 | banc?: non | promesse: -
  - geste: #52 | ecran.vu: 53 | cible: bouton « + A » | geste.type: touche
    attendu: ma boucle de 3 小節 entre entière dans 曲 | obtenu: partie « A · パート 1 1小節 » ; à la lecture le morceau s'arrête après 1 mesure (écran 55), il faut allonger à la main
    symptome: incompris | gravite: contourne-en-4-gestes | revu: oui: ecran 85 | banc?: non | promesse: -
  - geste: #91 | ecran.vu: 95 | cible: bouton ▶ @ 245,45 | geste.type: touche
    attendu: mes boucles de pads tournent jusqu'à ce que je les arrête | obtenu: lancées avec ▶, elles s'arrêtent toutes seules peu après, sans message (mon 曲 dure 4 小節), même le pad qui attendait son tour ; lancées par leur pad, elles tournent toujours (écran 103)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 98 | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 20 | cible: « 捨てる » | geste.type: touche
    attendu: une question, ou un message avec un moyen de reprendre la prise | obtenu: la prise disparaît sans un mot, et « 元に戻す » ne la rend pas (il vise la dernière boucle rangée)
    symptome: perdu | gravite: contourne-en-4-gestes | revu: oui: ecran 33 | banc?: non | promesse: -
  - geste: #69 | ecran.vu: 70 | cible: « 曲を書き込みました：1 パート、0 個の設定 » | geste.type: touche
    attendu: voir tout de suite « キャンセル / 試聴 / バージョン » | obtenu: la boîte « テイクのライブパッドは… » les recouvre jusqu'à OK (image 70)
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #67 | ecran.vu: 68 | cible: « テイクのライブパッドはオーディオトラック「Pads live」に入っています。 » | geste.type: touche
    attendu: le nom de la piste tel qu'il est affiché, « ライブパッド » | obtenu: « Pads live », un nom que je ne trouve pas à l'écran
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #48 | ecran.vu: 49 | cible: « A ループ中 小節 1/4 » | geste.type: touche
    attendu: un compte sur 3, ma prise fait « 3 小節 » | obtenu: compte sur 4 (« 3/4 » plus tard) ; je ne sais pas ce qui boucle vraiment, l'oreille n'a pas été jugée
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #30 | ecran.vu: 31 | cible: « キック » | geste.type: touche
    attendu: les pads restent en place pendant que je joue | obtenu: ils changent de taille quand le message part (キック passe de y 435 à y 488)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #60 | ecran.vu: 61 | cible: « テイクは Live のブロックにあります（その他 › ブロック）。 » | geste.type: touche
    attendu: pas de message quand je n'ai rien fait de neuf | obtenu: le vieux message revient en rouvrant Pad Live, comme si une prise venait d'être rangée
    symptome: incompris | gravite: finition | revu: oui: ecran 87 | banc?: non | promesse: -
  - geste: #1 | ecran.vu: 1 | cible: « ショット » | geste.type: touche
    attendu: le mot entier sur chaque pad | obtenu: « ショ… » sur presque tous les pads à un coup (images 1, 7, 23)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 23 | banc?: non | promesse: -
mots-faux:
  - ecran: 68 | vu: Pads live | attendu: ライブパッド
