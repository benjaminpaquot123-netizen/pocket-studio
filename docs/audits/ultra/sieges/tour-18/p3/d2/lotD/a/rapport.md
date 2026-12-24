code testé : cc3d34cc0a64e1da36286df35969be27f5cab745
joué par : sous-agent neuf
siege: a | profil: t183-Da | lang: ja | device: phone | font: 100 | mode: pro
mission: padlive | buts: son, stop, prise (vus tous les trois : son #3, stop #39 et #76, prise #69 à #75 ; verdict du banc : partielle, « premier son en 2 gestes (visé : 1) »)
promesse: id=P069 | texte: ショット：タッチするたびに 1 回鳴ります。ループ：1 回タッチでリズムに合わせて始まり、もう 1 回で止まります。ホールド：指がパッドに触れている間だけ鳴ります。 | ecran: 5 | tenue: oui | pourquoi: coup joué une fois au toucher (#3), tenir : plus rien après avoir levé le doigt (#26), boucle lancée puis arrêtée au second toucher (#27, #28)
perdu:
  - geste: #8 | ecran: 8 réglages d'un pad, 音を変更 | je voulais: enregistrer un rire au micro sur un pad | j'ai touché: 音を変更 | attendu: micro, fichier ou bibliothèque | obtenu: seulement les sons de l'appli | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: #9 | ecran: 9 Pad Live | je voulais: revenir aux réglages du pad | j'ai touché: 閉じる | attendu: les réglages du pad | obtenu: la page des pads, réglages fermés | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #15 | ecran: 15 音を選ぶ (pad vide) | je voulais: micro ou fichier sur un pad vide | j'ai touché: « + » | attendu: un choix de source | obtenu: la bibliothèque seule ; le micro n'a été trouvé qu'à l'écran 51 (その他, ブロック, パッド, appui long) | gestes pour m'en sortir: environ 36, avec d'autres essais au milieu | genre: introuvable
  - geste: #50 | ecran: 50 パッド plein écran | je voulais: plus ou moins de pads | j'ai touché: icône + [désactivé] @ 537,135 | attendu: un changement ou une raison | obtenu: rien ; « − » ne s'allume qu'une fois la dernière rangée vidée (#107) | gestes pour m'en sortir: 12 | genre: cul-de-sac
  - geste: #57 | ecran: 57 ブロック, petit panneau パッド | je voulais: passer le rire en un coup | j'ai touché: 設定 | attendu: les réglages du pad | obtenu: un autre écran, avec le panneau déjà descendu : les choix ループ / 1回 étaient plus haut | gestes pour m'en sortir: 2 | genre: bouton ambigu
ecrans-vus:
  - accueil : 1
  - Pad Live : 2
  - réglages d'un pad (Pad Live) : 4
  - 音を変更 : 8
  - その他 (menu de Pad Live) : 10
  - 大きいパッド : 11
  - 音を選ぶ : 15
  - サウンドライブラリ : 18
  - feuille de fin de 演奏を録音 : 37
  - ブロック (Live complet) : 48
  - パッド plein écran : 49
  - feuille « 何をのせる？ » : 51
  - petit panneau パッド : 57
  - マイライブラリ : 65
  - ライブエフェクト à côté des pads : 67
  - 文章から音を作る (生成) : 87
  - aide par étiquettes de Live : 94
maladresses:
  - geste: #44 | quitté les réglages avec retour en plein milieu du nom, sans valider | l'appli m'a aidé : le nom ジングル est resté
  - geste: #96 | touché エフェクト au lieu de パッド | l'appli m'a aidé : rien de perdu, パッド juste à côté corrige en un geste
fonctions:
  - fonction: LIV-053 | trouvee: aide | gestes: 40 | marche: oui | facile: 1 | faite: 1 | preuve: #54 | pourquoi: la voix est bien sur le pad et rejoue, mais le micro n'est pas dans Pad Live, seulement par appui long dans un autre écran ; l'enregistrement part sans décompte, remplace le son sans prévenir et se met en boucle
  - fonction: LIV-054 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #63 | pourquoi: appui long puis 残す, message clair, son retrouvé dans マイライブラリ (écran 65) ; il faut connaître l'appui long, et le message est rangé sous « ループ » pour un rire en un coup
  - fonction: LIV-056 | trouvee: seul | gestes: 16 | marche: oui | facile: 1 | faite: 1 | preuve: #108 | pourquoi: 16 à 12 puis retour à 16 (#109), mais « − » reste gris tant que la dernière rangée n'est pas entièrement vide et rien ne le dit ; j'ai dû vider 4 pads
  - fonction: LIV-059 | trouvee: aide | gestes: 11 | marche: oui | facile: 3 | faite: 3 | preuve: #74 | pourquoi: tempo 124 à 125, prise écrite dans le morceau et rejouée, effets ouverts sous les pads ; mais effets ouverts, les pads perdent leur nom pendant la prise et un message en cache la moitié ; écran atteint après l'aide de その他 (écran 46)
  - fonction: LIV-062 | trouvee: seul | gestes: 4 | marche: pas jugé | facile: 2 | faite: - | preuve: #86 | pourquoi: デバイスから ouvre bien le sélecteur, mais le banc n'y propose aucun fichier son ; bouton rangé en haut d'un panneau qui s'ouvre déjà descendu, découvert par hasard à l'écran 58, absent de la feuille « 何をのせる？ »
  - fonction: LIV-063 | trouvee: seul | gestes: 2 | marche: pas jugé | facile: 3 | faite: - | preuve: #87 | pourquoi: 生成 (une phrase écrite vers une boucle) demande d'abord un modèle de 858 Mo, resté à 0 % après 60 s ; ni phrase écrite, ni boucle, ni pose sur un pad vues (la prise jouée posée sur D7, #38, est une autre fonction)
creation: en partie | ce que j'ai fait: un jingle à moi (prise de 2 mesures sur D7, nommée ジングル), un rire au micro en un coup sur le pad 7 et gardé dans ma bibliothèque, une prise avec rire, klaxon et un effet ; le fichier du téléphone manque (banc)
note-navigation: 2 | meilleur ecran: feuille « 何をのせる？ » (écran 51) | pire ecran: パッド plein écran avec effets ouverts pendant une prise (écran 69) | phrase: Tout ce que je cherchais existe, mais caché dans un deuxième écran de pads dont le premier ne parle presque pas.
abandon: jamais
incidents-banc:
  - geste: #6 et #7 | attente: 0 | vu: ma faute : deux gestes envoyés dans un même message, contre la consigne d'un seul ; aucun effet visible
  - geste: fin (après #109) | attente: 0 | vu: ma faute encore : « fin » et la lecture de mon rapport.md envoyés dans un même message ; plus aucun geste ensuite
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read (fiche, consignes, mon rapport.md, mes images screen-2, 49, 57 et 69) et Write (mon rapport.md)
  - geste: #86 | attente: 0 | vu: sélecteur de fichiers ouvert, aucun fichier son proposé sur ce banc
  - geste: #89 | attente: 60 | vu: téléchargement du modèle resté à 0 % ; le banc n'a peut-être pas le réseau, non vérifié
defauts:
  - geste: #98 | ecran.vu: 98 | cible: icône − [désactivé] @ 431,135 | geste.type: touche
    attendu: moins de pads, ou la raison du gris | obtenu: rien, sans explication (déjà pour « + » au #50) ; « − » ne s'allume qu'au #107, quand les 4 pads de la dernière rangée sont vides
    symptome: sans-aide
    gravite: contourne-en-12-gestes | revu: oui: ecran 98 | banc?: non | promesse: -
  - geste: #15 | ecran.vu: 15 | cible: « + » (pad vide de la page D) | geste.type: touche
    attendu: pouvoir enregistrer au micro ou prendre un fichier depuis Pad Live | obtenu: la bibliothèque seule, comme dans 音を変更 (écran 8) ; micro et fichier n'existent que dans l'autre écran de pads
    symptome: perdu
    gravite: contourne-en-4-gestes | revu: oui: ecran 15 | banc?: non | promesse: -
  - geste: #69 | ecran.vu: 69 | cible: icône ♪ @ 345,397 | geste.type: touche
    attendu: lire le nom des pads pendant ma prise | obtenu: effets ouverts et REC lancé, les 16 pads n'ont plus de nom, seulement une note ♪ ; j'ai joué de mémoire ; pareil après la prise tant que les effets restent ouverts (écrans 74 à 76)
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 74 | banc?: non | promesse: -
  - geste: #69 | ecran.vu: 69 | cible: texte « 「マイク 05:57:09」はマイライブラリ（ループ）にあります。「音を変更」から、どのプロジェクトでも使えます。 » @ 294,328 | geste.type: touche
    attendu: un message qui laisse les pads libres et s'en va seul | obtenu: il cache les 8 pads du haut pendant la prise ; celui de la prise (écran 74) se pose au même endroit et est encore là à l'écran 92, après une attente de 60 s
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 74 | banc?: non | promesse: -
  - geste: #55 | ecran.vu: 55 | cible: texte « マイク 05:57:09 » | geste.type: touche
    attendu: mon rire joue une fois, comme la sirène qu'il remplace | obtenu: il tourne en boucle ; il faut aller dans 設定, remonter le panneau et choisir 1回
    symptome: incompris
    gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: #92 | ecran.vu: 92 | cible: bouton « キャンセル » @ 294,680 | geste.type: touche
    attendu: le téléchargement s'arrête et le bouton モデルをダウンロード revient | obtenu: rien, toujours ダウンロード中… 0 %, deux fois (#90 puis #92, avec 5 s d'attente entre les deux)
    symptome: rien
    gravite: contourne-en-1-gestes | revu: oui: ecran 92 | banc?: gel | promesse: -
  - geste: #84 | ecran.vu: 84 | cible: bouton (curseurs) «  設定 » @ 110,1212 | geste.type: touche
    attendu: les réglages du pad depuis le haut | obtenu: on change d'écran et le panneau s'ouvre déjà descendu : le nom du pad, デバイスから et 生成 sont cachés au-dessus, sans signe
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 84 | banc?: non | promesse: -
  - geste: #2 | ecran.vu: 2 | cible: ショット (étiquette sous les pads) | geste.type: touche
    attendu: lire le mode du pad en entier | obtenu: « ショ… » sur presque tous les pads ; 全部止める coupé en plein mot (« 全部止め/る »), pareil à l'écran 69
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 2 | banc?: non | promesse: -
  - geste: #49 | ecran.vu: 49 | cible: texte « 1小節 » @ 81,665 | geste.type: touche
    attendu: lire la durée sous le nom du pad | obtenu: sur l'image, deuxième ligne rognée sur plusieurs pads (キックのループ, Acid 303, ベース, 掛け声, オープンハイハット, ビルドアップ), alors que la moitié haute de l'écran est vide
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #9 | ecran.vu: 9 | cible: 閉じる | geste.type: touche
    attendu: revenir aux réglages du pad | obtenu: retour direct aux pads, les réglages sont fermés aussi
    symptome: mauvais-ecran
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 74 | vu: 「Pads live」 | attendu: 「ライブパッド」 (nom que porte cette piste à l'écran 84)
