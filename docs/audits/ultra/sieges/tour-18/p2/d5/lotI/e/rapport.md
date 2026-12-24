code testé : dc9ee8d62fc28adfe40d756b580724344316135c
joué par : sous-agent neuf

siege: e | profil: t182-Ie | lang: ja | device: tablet11Land | font: 100 | mode: simple
mission: defi | buts: ouvert oui (#4), tente oui (#7), compris oui (#7) ; verdict du banc : réussie, étoiles : 3
promesse: id=P008 | texte: チャレンジ リズムを聴いて、パッドでまねしよう：星を集めよう。 | ecran: 1 | tenue: oui | pourquoi: j'ai écouté le défi 1, je l'ai refait sur le pad A9 et j'ai eu 3 étoiles (#7)
promesse: id=P068 | texte: アプリがページの「ショット」パッドで短いリズムを鳴らします。聴いてから同じように叩きましょう。正確さに応じて最大 3 つ星がもらえます。 | ecran: 8 | tenue: oui | pourquoi: l'appli joue le rythme puis me laisse la main ; juste = 3 étoiles (#7), trop lent = 0 étoile (#21, #35)
perdu:
  - geste: 3 | ecran: 3, accueil « 何をする？ » | je voulais: revenir à l'accueil que je venais de quitter | j'ai touché: icône ← @ 51,45 | attendu: le même accueil « ようこそ！ » | obtenu: un autre accueil, avec une carte « 続ける シンプル » enregistrée à l'instant alors que je n'avais rien fait | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 14 | ecran: 14, défi 4 | je voulais: ralentir vite en restant appuyé | j'ai touché: icône − (appui long) | attendu: le tempo descend tant que j'appuie | obtenu: un seul pas de 5 (110 → 105) | gestes pour m'en sortir: 0 | genre: trop de pas
  - geste: 21 | ecran: 21, résultat du défi 4 | je voulais: ralentir, puisqu'on me dit « ちょっと遅すぎ。 » | j'ai touché: rien, pas de − ni de + sur ce résultat | attendu: − et + sous la main | obtenu: il faut d'abord toucher « もう一回 » (#22) | gestes pour m'en sortir: 1 | genre: trop de pas
ecrans-vus:
  - accueil « ようこそ！ » : 1
  - Pad Live, pads encore vides : 2
  - accueil « 何をする？ » : 3
  - défi 1 (ドンドン), départ : 4
  - défi, écoute en cours : 5
  - défi, à mon tour : 6
  - défi, résultat réussi : 7
  - aide « ? » du défi : 8
  - défi 2 (ピンポン) : 10
  - défi 4 (裏拍) : 11
  - défi, résultat raté : 21
  - défi 3 (ギャロップ) : 23
  - défi 5 (ロール) : 36
  - Pad Live, défi fermé : 41
maladresses:
  - geste: 2 | j'ai ouvert Pad Live au lieu de la carte des défis | aidé en partie : la flèche ← ramène en un geste à un accueil où la carte des défis est bien visible, mais ce n'est plus le même accueil
  - geste: 41 | j'ai fermé le défi 5 avec ✕ en pleine réécoute, après un seul coup sur 7 | aidé : le son s'arrête, les 3 étoiles du défi 1 sont gardées, et le bouton « チャレンジ » rouvre au défi 2 (#42)
fonctions:
  - fonction: ACC-006 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: la carte « チャレンジ » se voit tout de suite sur l'accueil et ouvre directement le défi 1
  - fonction: LIV-099 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #11 | pourquoi: six boutons numérotés avec leurs étoiles ; j'ai ouvert les niveaux 1 à 5, le nom du niveau ne se lit qu'une fois choisi
  - fonction: LIV-100 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #40 | pourquoi: « 試聴 » lance l'exemple et allume le pad ; « もう一度聴く » le relance même après un coup déjà donné
  - fonction: LIV-101 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #7 | pourquoi: pads à taper nommés, compteur de coups, 3 étoiles au défi 1 ; les défis à plusieurs pads n'ont pas pu être réussis, à cause du banc (rythme)
  - fonction: LIV-102 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #22 | pourquoi: « もう一回 » et « 次のチャレンジ » sont côte à côte sur le résultat ; le suivant ouvre bien le défi 2 (#10)
  - fonction: LIV-103 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #37 | pourquoi: − et + marchent de 80 à 120, mais changent aussi le tempo du morceau sans le dire et manquent sur l'écran de résultat
creation: en partie | ce que j'ai fait: 3 étoiles au défi 1 (facile) ; défi 4 à 105 (2 coups justes sur 5) et défi 2 à 80 (1 sur 4) tentés, 0 étoile : le banc joue trop lentement quand il faut plusieurs pads
note-navigation: 4 | meilleur ecran: résultat du défi (#7) | pire ecran: défi avec − et + (#12) | phrase: Je sais toujours quel pad taper et quoi faire après, mais mon morceau a changé de vitesse sans qu'on me prévienne.
abandon: jamais
incidents-banc:
  - geste: 21 | attente: 0 | vu: environ 1 s d'horloge par geste et `tape` limité à un seul pad : A9, A10, A9, A11, A10 dans le bon ordre, jugés « ちょっと遅すぎ。 » (banc?: rythme)
  - geste: 35 | attente: 0 | vu: même cause au défi 2, pourtant ralenti à 80 : seul le premier coup est compté juste (banc?: rythme)
  - geste: 12 | attente: 0 | vu: la ligne « Son » gardait l'ancienne pulsation après −, jusqu'à l'écoute ou à mon tour ; non jugé (banc?: son)
  - geste: 29 | attente: 0 | vu: écart de ma part à la règle « un geste, puis je lis » : gestes envoyés deux par deux avant lecture (#9-10, #16-17, #18-19, #20-21, #24-25) et quatre « − » d'affilée (#26 à #29) ; écrans lus après coup, aucun effet fâcheux vu ; un geste à la fois depuis #30
  - geste: 1 | attente: 0 | vu: écart de ma part : un `ls` de mon dossier de siège au départ, consignes et rapport lus au `cat`, images de mon siège ouvertes avec l'outil de lecture ; aucun autre dossier, aucun code
defauts:
  - geste: 12 | ecran.vu: 12 | cible: icône − du défi (♩ 120) | geste.type: touche
    attendu: seul le défi ralentit, ou l'appli me dit que le morceau change aussi | obtenu: le tempo du morceau, en haut, passe de 124 à 115 sans un mot, suit chaque − et +, et reste à 85 une fois le défi fermé (#41)
    symptome: incompris
    gravite: finition | revu: oui: ecran 41 | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 21 | cible: texte « もう一回やってみよう！ 5 回中 2 回。 ちょっと遅すぎ。 » | geste.type: touche
    attendu: pouvoir ralentir depuis le résultat raté | obtenu: ni − ni + ici, seulement « ♩ » et sa valeur ; il faut passer par « もう一回 »
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 35 | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 3 | cible: icône ← @ 51,45 | geste.type: touche
    attendu: rien d'enregistré, je n'ai fait qu'entrer et sortir | obtenu: un projet « シンプル » apparaît, « たった今 保存 »
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 42 | ecran.vu: 42 | cible: bouton ■ « 全部止める » | geste.type: touche
    attendu: le mot en entier sur une ligne, comme les boutons voisins | obtenu: coupé en « 全部止め / る », le dernier caractère seul en dessous (vu sur l'image, bouton non touché)
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 21 | banc?: non | promesse: -
mots-faux:
  - ecran: 4 | vu: ぼくの番！ | attendu: 自分の番！ (« ぼく » fait petit garçon, pas adulte)
