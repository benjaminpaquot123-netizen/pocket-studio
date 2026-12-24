code testé : cc3d34cc0a64e1da36286df35969be27f5cab745
joué par : sous-agent neuf

siege: d | profil: t183-Dd | lang: ja | device: phone360 | font: 200 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P093 | texte: 設定のカーブを指で描こう（または2回タップで直線）。曲の間、自動で動きます。 | ecran: 66 | tenue: oui | pourquoi: première phrase seulement : la ligne se dessine au doigt (#68) ; « lance la lecture et bouge un réglage » et « 1 réglage bouge tout seul » pas vues ; curseur bougé pendant la boucle (#106) : aucun message d'enregistrement
perdu:
  - geste: 31 | ecran: 31 ミックス, courbe | je voulais: retoucher les mesures 14〜38 pendant l'écoute | j'ai touché: rien, la vue a bougé seule | attendu: la vue reste où je l'ai mise | obtenu: elle passe à 26〜50 | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 91 | ecran: 92 ミックス, courbe | je voulais: aller aux mesures 51〜100 pendant la lecture | j'ai touché: icône → @ 377,393 | attendu: 51〜100 小節 | obtenu: retour à 1〜50 小節 | gestes pour m'en sortir: 3 (arrêter puis → deux fois) | genre: retour surprenant
  - geste: 45 | ecran: 45 ミックス, courbe | je voulais: aller de la courbe au réglage du son | j'ai touché: texte « カットオフ » | attendu: la page du réglage | obtenu: rien, ni au toucher (#44) ni à l'appui long (#45) | gestes pour m'en sortir: 15 environ, par サウンド | genre: introuvable
  - geste: 56 | ecran: 56 à 58 サウンド | je voulais: les réglages du son de リード | j'ai touché: longue page du clavier, puis la pastille « リード » ⋮ | attendu: les réglages sur la page | obtenu: ils sont derrière ⋮ « 音を調整（フィルター、エンベロープ…） » | gestes pour m'en sortir: 3 | genre: trop de pas
ecrans-vus:
  - accueil : 1
  - 新しい曲 : 2
  - choix シンプル/プロ : 3
  - 構成 : 4
  - ミックス, courbe カットオフ : 7
  - aide « ? » : 39
  - サウンド : 50
  - feuille ♪ 音 : 54
  - 音の設定 de リード : 59
  - feuille オートメーション : 66
  - この音を残す : 79
  - ミックス, tranches : 84
  - fiche de la piste リード : 85
  - リード で動くもの : 86
maladresses:
  - geste: 46 | j'ai vidé toute la courbe avec 空にする | aidé : « カーブを消しました。 元に戻す », tout revient (#47) ; mais la portée était passée seule de 曲 à ループ
  - geste: 48 | j'ai supprimé la courbe à la poubelle | aidé : « カーブを外しました。 元に戻す », tout revient (#49) ; mais la courbe suivante se glisse sous le même doigt
  - geste: 80 | j'ai quitté この音を残す au milieu avec retour | aidé : retour à la liste des sons, rien de gardé ni de perdu
fonctions:
  - fonction: MOR-117 | trouvee: seul | gestes: 9 | marche: oui | facile: 4 | faite: 3 | preuve: #22 | pourquoi: la zone 範囲 se règle sans toucher au reste ; スムーズ lisse (image #28) toute la courbe sans rien dire, et l'aide de 範囲 chasse la courbe de l'écran
  - fonction: MOR-119 | trouvee: seul | gestes: 7 | marche: en partie | facile: 3 | faite: 1 | preuve: #38 | pourquoi: vider et supprimer marchent avec 元に戻す ; le double toucher sur un point efface son voisin de gauche, et aucun texte vu n'annonce ce geste
  - fonction: MOR-121 | trouvee: seul | gestes: 6 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: ループ / パートごと / 曲 et 1小節 / 1拍 sont clairs, la phrase d'explication suit le choix (#42)
  - fonction: MOR-123 | trouvee: seul | gestes: 8 | marche: en partie | facile: 3 | faite: 2 | preuve: #92 | pourquoi: loupe et flèches marchent à l'arrêt ; en lecture la vue revient seule ; 編集 mène à la courbe (#90) mais aucun chemin vu de la courbe vers le réglage du son
  - fonction: MOR-125 | trouvee: seul | gestes: 11 | marche: oui | facile: 4 | faite: 4 | preuve: #68 | pourquoi: appui long sur « 厚み（デチューン） » puis オートメーション, courbe tracée ; rien sur le nom n'annonce l'appui long
  - fonction: TUT-111 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #55 | pourquoi: ♪ 音, un toucher, « 新しいサウンド：フューチャー・プラック 元に戻す »
creation: finie | ce que j'ai fait: filtre de リード tracé sur les 100 mesures (monte de 1 à 50 en #17, redescend de 51 à 100, image #96), corrigé par une zone et lissé ; dernier lissage (#97) sans message et pas revu en image
note-navigation: 3 | meilleur ecran: リード で動くもの (#86-89) | pire ecran: 音の設定 (#61) | phrase: dessiner une courbe est simple, mais en lecture la vue m'échappe et les réglages du son tiennent dans une fente
abandon: jamais
incidents-banc:
  - geste: 105 | attente: 0 | vu: faute du testeur : deux gestes envoyés dans un même message ; le second, parti sans lecture de l'écran 104, a raté le curseur ; refait en #106
  - geste: 4 | attente: 0 | vu: faute du testeur : deux fois au début, image demandée et ouverte dans un même message ; sans effet sur l'appli
  - geste: 106 | attente: 0 | vu: verdict du banc : mission partielle, « un son sur une seule piste avec des notes (4 piste(s) de synthé jouée(s)) » ; à l'écran j'ai vu son choisi (#55), réglage changé (#74, #106) et son gardé (#83)
  - geste: 106 | attente: 0 | vu: hors human-act.py : lecture des images, de mesures.json et de rapport.md de mon siège, écriture de ce rapport et d'une copie de ses deux premières lignes (retirée)
defauts:
  - geste: 37 | ecran.vu: 38 | cible: point de la courbe カットオフ (x=468) | geste.type: touche
    attendu: le double toucher efface le point touché | obtenu: le point voisin de gauche (x=453) disparaît et le point visé reste ; pareil en #30 (visé x=423, effacé x=409)
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 38 | banc?: non | promesse: -
  - geste: 91 | ecran.vu: 92 | cible: icône → @ 377,393 | geste.type: touche
    attendu: la vue de la courbe reste où je la mets pendant la lecture | obtenu: elle suit le morceau et revient seule en arrière ; il faut arrêter pour travailler plus loin
    symptome: perdu
    gravite: contourne-en-3-gestes | revu: oui: ecran 92 | banc?: non | promesse: -
  - geste: 60 | ecran.vu: 61 | cible: bouton (touches de piano) « 鍵盤 » @ 440,721 | geste.type: glisse
    attendu: voir plusieurs réglages du son à la fois | obtenu: à la police 200, environ 150 px sur 1170 pour les réglages, un seul curseur visible à la fois
    symptome: cache
    gravite: finition | revu: oui: ecran 103 | banc?: non | promesse: -
  - geste: 45 | ecran.vu: 45 | cible: texte « カットオフ » | geste.type: appui-long
    attendu: aller de la courbe au réglage qu'elle bouge | obtenu: rien, au toucher comme à l'appui long
    symptome: rien
    gravite: finition | revu: oui: ecran 45 | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 28 | cible: texte « スムーズ » | geste.type: touche
    attendu: savoir ce qui a été lissé | obtenu: aucun message, toute la courbe est lissée
    symptome: incompris
    gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 7 | cible: texte « 小節 » et texte « パート » | geste.type: touche
    attendu: numéros de mesure et nom パート entiers | obtenu: bas des numéros coupé, « パー » au lieu de « パート », parties réduites à des traits
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 96 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: 空にする | geste.type: touche
    attendu: la courbe se vide et reste sur 曲 | obtenu: la portée passe sans rien dire de 曲 à ループ
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 71 | ecran.vu: 71 | cible: potard « 22% » de la feuille オートメーション | geste.type: glisse
    attendu: le potard tourne | obtenu: la feuille défile, valeur toujours 22%
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 106 | ecran.vu: 106 | cible: bouton « リード マイサウンド 1 » ⋮ | geste.type: glisse
    attendu: la piste garde le nom de mon son, avec un signe « modifié » | obtenu: après un seul réglage elle redevient « フューチャー・プラック », mon nom disparaît sans explication
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 89 | vu: « Live ページから書き込み。 » pour la courbe カットオフ | attendu: rien, ou « ミックス » : je l'ai redessinée dans ミックス (elle existait déjà, son origine première m'est inconnue)
  - ecran: 7 | vu: コード a « フィルター カットオフ » et « カットオフ » | attendu: deux noms qui disent la différence
