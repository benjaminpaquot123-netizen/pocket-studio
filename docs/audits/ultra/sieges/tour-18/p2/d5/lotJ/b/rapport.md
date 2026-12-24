code testé : baf3a4b2a47cd953bb72cf311787ff072d2fb9fb
joué par : sous-agent neuf

siege: b | profil: t182-Jb | lang: zh-CN | device: phone411 | font: 130 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P061 | texte: 太棒了，你的曲子完成了！你可以全部重听，继续修改。 | ecran: 64 | tenue: oui | pourquoi: « 听我的歌 » relance le morceau depuis le début (écran 66) ; après le bravo, placement gauche-droite, coupure de piste et ambiance se changent encore (écrans 78 à 91)
perdu:
  - geste: 23 | ecran: 23, courbe de filtre | je voulais: passer à la suite après deux « réussi » | j'ai touché: « 下一步 » | attendu: l'étape suivante | obtenu: « 这一步还没完成。再点一次“下一步”就跳过它 » ; l'écho réglé avant était revenu à 0 % | gestes pour m'en sortir: 6 | genre: perdu
  - geste: 59 | ecran: 59, table de mixage, bloc export | je voulais: annuler l'export et choisir encore | j'ai touché: l'annulation de l'export en cours | attendu: revenir à la feuille de partage d'où je venais | obtenu: le bloc export de la table de mixage, sans message « annulé » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 45 | ecran: 45, panneau des sons de la batterie | je voulais: placer un son à gauche ou à droite | j'ai touché: « 显示它的声音 » | attendu: volume et place de chaque son | obtenu: les volumes seulement ; la place est dans la feuille de la piste, trouvée par le Guide (écrans 70 à 81) | gestes pour m'en sortir: 12 | genre: introuvable
ecrans-vus:
  - feuille d'effets d'une piste : 1
  - table de mixage : 3
  - effets des pads : 5
  - courbes : 20
  - réglages avancés du volume de sortie : 50
  - feuille de partage : 56
  - export en cours : 58
  - choix de l'appli de partage : 62
  - fin du cours (bravo) : 64
  - aide « ? » du volume : 67
  - Guide : 70
  - feuille de piste, volume et place : 81
maladresses:
  - geste: 59 | j'ai annulé l'export en plein milieu | en partie : rien de cassé et le choix WAV retenu, mais renvoyé ailleurs sans un mot
  - geste: 83 | j'ai coupé les accords en visant « 独奏 », puis fermé la feuille | aidé : haut-parleur barré bien visible dans la table de mixage, réparé en un geste
  - geste: 89 | j'ai remplacé mon travail par une ambiance | en partie : question posée avant, mais incomplète ; « 撤销 » ramène la courbe en un geste (écran 91)
fonctions:
  - fonction: TUT-037 | trouvee: seul | gestes: 30 | marche: en partie | facile: 3 | faite: 3 | preuve: #25 | pourquoi: réverbe, écho et courbe se font seuls, mais choisir l'ambiance demandée efface l'écho puis la courbe
  - fonction: TUT-039 | trouvee: aide | gestes: 21 | marche: oui | facile: 3 | faite: 4 | preuve: #82 | pourquoi: volumes et graves au centre trouvés seul ; gauche-droite absente de l'étape de mixage du cours, trouvée par le Guide
  - fonction: TUT-041 | trouvee: seul | gestes: 6 | marche: oui | facile: 5 | faite: 4 | preuve: #48 | pourquoi: cible −8.5 LUFS choisie d'un geste, mesure affichée puis relue sur le fichier
  - fonction: TUT-042 | trouvee: seul | gestes: 11 | marche: oui | facile: 4 | faite: 4 | preuve: #63 | pourquoi: M4A ou WAV expliqués, WAV enregistré et proposé au partage ; rien n'est réellement parti
  - fonction: TUT-049 | trouvee: seul | gestes: 1 | marche: en partie | facile: 4 | faite: 3 | preuve: #32 | pourquoi: la suite est proposée à chaque réussite, sauf quand une étape dite réussie redevient « pas finie » (écran 23)
creation: finie | ce que j'ai fait: trap fini avec le cours pro (effets, courbe, volumes, volume de sortie), exporté en WAV de 3 min 26 s, puis accords placés à droite 34 % ; ce placement vient après l'export, il n'est pas dans le fichier
note-navigation: 4 | meilleur ecran: feuille de partage (56) | pire ecran: feuille d'effets de la mélodie pendant l'étape des ambiances (18 à 30) | phrase: J'avance vite et le cours me tient bien, mais il me fait perdre un réglage qu'il venait de me demander.
abandon: jamais
incidents-banc:
  - geste: 85 et 86 | attente: 0 | vu: ma faute, pas le banc : deux gestes envoyés dans la même réponse ; le geste 86 (ouvrir la mélodie) a été choisi sans avoir lu l'écran 85 ; aucun constat ne repose dessus
  - geste: 3 | attente: 0 | vu: ma faute : image demandée et ouverte dans la même réponse, sans geste enchaîné
  - geste: - | attente: 0 | vu: outils hors human-act.py : lecture de la fiche et de la consigne, lecture de 4 images de mon siège (écrans 1, 3, 22, 35), écriture de ce rapport
  - geste: - | attente: 0 | vu: le banc n'affiche pas de « #N » ; ici le numéro de geste est celui de l'écran que ce geste a produit
defauts:
  - geste: 18 | ecran.vu: 18 | cible: bouton « 脆 » | geste.type: touche
    attendu: l'ambiance s'ajoute, ou l'appli prévient qu'elle retire l'écho que le cours vient de faire régler | obtenu: l'écho de la mélodie revient à 0 % sans avertissement, sous un message de réussite ; puis « 这一步还没完成 » (écran 23)
    symptome: perdu
    gravite: contourne-en-6-gestes | revu: oui: ecran 29 (écho remis à 0 % une 2e fois, après la question) | banc?: non | promesse: -
  - geste: 89 | ecran.vu: 89 | cible: texte « 这个氛围会替换你在这条音轨上设置的效果。 » | geste.type: touche
    attendu: la question nomme tout ce qui part : effets, écho et courbe dessinée | obtenu: elle ne parle que des effets ; l'écho et la courbe de filtre partent aussi (écran 90) ; « 撤销 » rend la courbe
    symptome: perdu
    gravite: contourne-en-1-gestes | revu: oui: ecran 37 (même perte de courbe la première fois, vue après coup) | banc?: non | promesse: -
  - geste: 45 | ecran.vu: 45 | cible: bouton « 显示它的声音 » | geste.type: touche
    attendu: l'étape de mixage du cours pro montre où placer un son à gauche ou à droite | obtenu: elle n'enseigne que les volumes ; le réglage « 声像 » est en haut de la feuille de piste, trouvé par le Guide
    symptome: incompris
    gravite: contourne-en-12-gestes | revu: non | banc?: non | promesse: -
  - geste: 59 | ecran.vu: 59 | cible: annulation de l'export en cours | geste.type: touche
    attendu: retour à la feuille de partage, avec un mot « annulé » | obtenu: bloc export de la table de mixage, sans message
    symptome: mauvais-ecran
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 26 | cible: bouton « 用于：贝斯 » | geste.type: touche
    attendu: « 用于：旋律 », comme à l'écran 16, puisque je suis sur la mélodie | obtenu: « 用于：贝斯 » sur la piste de mélodie
    symptome: texte-faux
    gravite: finition | revu: non (écran 87 : « 用于：旋律 » de nouveau) | banc?: non | promesse: -
  - geste: 76 | ecran.vu: 76 | cible: bouton « 保留这些位置 » | geste.type: touche
    attendu: le Guide dit « 待摆放的音轨：和弦 », donc il pousse à placer les accords | obtenu: il invite à toucher « garder ces positions » ; le bouton utile, « 帮我摆放 », est plus bas, et le message de fin ne dit ni quelle piste ni de combien
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 48 | vu: 自动（Trap） sur le bouton, 自动（按风格） dans le cours et le résultat | attendu: le même nom partout
  - ecran: 45 | vu: 显示它的声音 (titre du panneau) | attendu: un nom de panneau, pas l'ordre du bouton
