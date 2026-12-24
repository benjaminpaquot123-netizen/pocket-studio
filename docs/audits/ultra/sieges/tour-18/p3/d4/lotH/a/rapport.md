code testé : b8d3ae861cec4bf6b6d4f1b8e041ebf28e0a4b55
joué par : sous-agent neuf
siege: a | profil: t183-Ha | lang: ja | device: phoneLand | font: 100 | mode: pro
mission: projet-vide | buts: pistes (non : 2 sur 6), parties (non : 3 sur 8), export (oui) ; verdict du banc : partielle
promesse: id=P016 | texte: 曲は変わりません。変わるのは画面と言葉だけ。選んだモードを覚えます。 | ecran: 73 | tenue: oui | pourquoi: passé en シンプル puis revenu en プロ, les 3 parties, leurs noms et la durée n'ont pas bougé (é.75, 84, 85) ; le mode gardé après fermeture de l'appli n'a pas été essayé
perdu:
  - geste: #3 | ecran: 3 nouvelle chanson | je voulais: partir d'une chanson vide | j'ai touché: ゼロから始める (carte coupée en bas) | attendu: la carte s'ouvre | obtenu: rien, écran identique | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #27 | ecran: 27 構成 | je voulais: voir la ligne du temps | j'ai touché: タイムライン | attendu: ma partie A, déjà remplie, sur la ligne du temps | obtenu: message まず曲にパートを追加してください, je reste sur la liste | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #32 | ecran: 32 構成, liste des parties | je voulais: renommer une partie | j'ai touché: ⋮ de la partie | attendu: 名前を変更 dans ce menu | obtenu: pas de renommage dans ce que j'ai fait défiler ; il est dans le sélecteur du haut | gestes pour m'en sortir: 2 | genre: introuvable
ecrans-vus:
  - accueil : 1
  - nouvelle chanson : 2
  - choix du style : 6
  - choix シンプル / プロ : 8
  - サウンド, batterie : 9
  - menu 編集するパート : 16
  - nom de la partie : 17
  - サウンド, synthé (clavier) : 20
  - ajout de piste : 21
  - Acid 303 : 22
  - サウンド, voix : 25
  - サウンド, リミックス : 26
  - 構成, liste des parties : 27
  - 構成, ligne du temps : 36
  - ミックス : 70
  - Live : 71
  - その他 : 72
  - mode de la chanson : 73
  - マイソング (mode シンプル) : 75
  - リズム (mode シンプル) : 76
  - 鍵盤 (mode シンプル) : 79
  - partage : 90
  - bilan d'export : 94
maladresses:
  - geste: #41 et #42 | j'ai choisi le mauvais nom (エンディング) puis キャンセル | l'appli m'a aidé : rien n'a été gardé, la partie C est restée comme avant
  - geste: #3 | j'ai touché une carte à moitié cachée en bas de l'écran | l'appli ne m'a pas aidé : aucun effet, aucun message
fonctions:
  - fonction: ACC-068 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #58 | pourquoi: le sélecteur du haut change la partie au-dessus du Rythme (é.59, 78) et du 303 (é.49), et la partie choisie reste en passant au clavier (é.79)
  - fonction: ACC-069 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #68 | pourquoi: partie D vide ajoutée puis supprimée, A, B et C renommées, tout dans le même menu ; 削除 est coupé en bas du menu et supprime sans un mot ; cherché d'abord le renommage dans ⋮
  - fonction: ACC-074 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #70 | pourquoi: les 5 onglets s'ouvrent en un toucher, mais couché le nom des onglets ne se lit pas, il faut deviner l'icône (é.65, 96)
  - fonction: ACC-077 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 4 | preuve: #61 | pourquoi: une pastille = un toucher vers batterie, 303, voix et Remix ; la pastille 303 n'existait pas avant de l'ajouter par + トラック
  - fonction: ACC-049 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #14 | pourquoi: このパート fait tourner la partie affichée, le bouton ループ passe de la partie au morceau et retour (é.82, 83) ; mais un second bouton ループ, sur la ligne du temps, fait autre chose sous le même mot
  - fonction: MOR-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 3 | faite: 4 | preuve: #95 | pourquoi: aller et retour en un toucher (é.36-37, 96, 101) ; refusé au premier essai tant qu'aucune partie n'est ajoutée à la chanson (é.28)
creation: finie | ce que j'ai fait: morceau acidcore à 185 BPM, 3 parties nommées イントロ, ビルドアップ, ドロップ (intro doublée), batterie différente en B et C, motif Acid 303 dans les trois, exporté en M4A
note-navigation: 4 | meilleur ecran: ligne du temps (96), on voit les trois parties et les deux pistes d'un coup | pire ecran: サウンド batterie avec la barre de partie (54), la grille sort de l'écran | phrase: Je sais toujours dans quelle partie je suis, mais couché il reste trop peu de place pour travailler.
abandon: jamais
incidents-banc:
  - geste: #3 | attente: 0 | vu: erreur du testeur, deux appels dans un même message après ce geste (image refusée par le plafond, et lecture d'un fichier absent)
  - geste: #99 et #100 | attente: 0 | vu: erreur du testeur, deux gestes envoyés dans un même message (ループ 1 éteint, puis パート) ; le second a été joué sans avoir lu l'écran 100
  - geste: #87 | attente: 0 | vu: le haut dit ビルドアップ 小節 2/3 alors que la liste dit encore A · イントロ 再生中 ; vu une seule fois, peut-être un décalage de la capture, donc pas de carte
  - geste: #101 | attente: 0 | vu: outils hors human-act.py : ls du dossier du siège au début, lecture de 3 images d'écran, écriture des notes ; après fin, lecture de journal.txt et mesures.json pour les numéros de gestes
defauts:
  - geste: #3 | ecran.vu: 3 | cible: ゼロから始める | geste.type: touche
    attendu: toucher la partie visible de la carte ouvre la chanson vide | obtenu: rien ne se passe, il faut d'abord faire défiler
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #64 | ecran.vu: 65 | cible: onglets 構成, サウンド, ミックス, Live, その他 | geste.type: glisse
    attendu: lire le nom des onglets de gauche, téléphone couché | obtenu: seules les icônes se voient, les noms sont réduits à un point
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 96 | banc?: non | promesse: -
  - geste: #53 | ecran.vu: 54 | cible: ステップ：全パッド · ビルドアップ | geste.type: touche
    attendu: voir la grille des pas en ouvrant la batterie | obtenu: la barre de partie prend la place, la grille est hors de l'écran, il faut faire défiler
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #9 | ecran.vu: 10 | cible: キック, ステップ 1 (grille 全パッド) | geste.type: touche
    attendu: des cases qu'un pouce vise sans crainte | obtenu: cases très serrées, environ 23 points d'une à l'autre sur un écran de 1200 ; aucune case ratée, mais il faut viser
    symptome: hors-pouce
    gravite: finition | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: #96 | ecran.vu: 97 | cible: ループ (ligne du temps) et ループ (en haut) | geste.type: touche
    attendu: un seul bouton ループ, ou deux noms différents | obtenu: deux boutons du même nom sur le même écran, celui du haut reste オフ quand l'autre devient ループ 1, et rien ne dit ce que veut dire 1
    symptome: incompris
    gravite: finition | revu: oui: ecran 98 | banc?: non | promesse: -
