code testé : fa5fe232d1037f5317ab0ac5d5f2aff0e24c3a58
joué par : sous-agent neuf

siege: c | profil: t182-Ec | lang: zh-CN | device: phone411 | font: 200 | mode: pro
mission: voix | buts: prise, ecoute, garde
promesse: id=P035 | texte: jamais lu à l'écran | ecran: - | tenue: pas vue | pourquoi: siège clos par le banc à 21 gestes ; j'ai vu le choix « 用键盘弹旋律 » (écran 15) sans l'ouvrir
perdu:
  - geste: #5 | ecran: 6, nouvelle chanson, famille Techno | je voulais: le style gabber | j'ai touché: « Techno 10 种风格 » | attendu: la liste des 10 noms | obtenu: de grandes fiches, une ou deux par écran, Gabber est la dernière ; rien ne disait qu'il était rangé sous Techno | gestes pour m'en sortir: 6 | genre: trop de pas
  - geste: #15 | ecran: 18, voix | je voulais: arrêter et savoir si ma prise était bonne | j'ai touché: « ● » en haut | attendu: « voilà ta prise : garder ou refaire ? » | obtenu: tout s'arrête, aucun mot sur la prise, l'écran montre des réglages pour enregistrer | gestes pour m'en sortir: 2 | genre: perdu
  - geste: #19 | ecran: 22, voix | je voulais: garder, refaire ou changer ma prise en notes | j'ai touché: « 录音 1 · 8.9 秒 » | attendu: les actions de la prise | obtenu: rien | gestes pour m'en sortir: pas sorti (siège clos) | genre: cul-de-sac
ecrans-vus:
  - accueil : 1
  - nouvelle chanson : 2
  - autres façons de commencer, liste des styles : 5
  - choix Simple ou Pro : 12
  - structure (ligne de temps et guide) : 14
  - panneau « 你想录什么？ » : 15
  - voix, pistes audio (décompte, prise, après la prise) : 16
maladresses:   (aucune faite exprès : le siège s'est clos avant ; voici deux touchers malheureux)
  - geste: #19 | toucher le titre de la prise en croyant que c'est un bouton | pas aidé, rien ne bouge
  - geste: #20 | toucher sous le titre, au niveau des numéros de mesure (pas sur l'onde elle-même) | pas aidé, rien ne bouge
fonctions:
  - fonction: SYN-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #13 | pourquoi: ● ouvre aussitôt « 你想录什么？ » avec micro, clavier, pads ; le micro lance décompte puis prise (« 录音中：8.4 秒 ») ; clavier et pads vus mais pas essayés
  - fonction: ACC-007 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #14 | pourquoi: ● puis micro mène à la page voix et enregistre ; vu en Pro seulement, la partie « en Simple » n'est pas jugée
  - fonction: SYN-097 | trouvee: non | gestes: 6 | marche: pas jugé | facile: 0 | faite: - | preuve: #15 | pourquoi: après l'arrêt, aucun choix garder/refaire vu ; la prise est simplement là ; aide de l'appli pas essayée, siège clos avant
  - fonction: SYN-090 | trouvee: non | gestes: 3 | marche: pas jugé | facile: 0 | faite: - | preuve: #19 | pourquoi: cherché seulement sur la prise (titre, dessous, ⋮ de la piste) ; aide pas essayée, siège clos avant
  - fonction: SYN-089 | trouvee: non | gestes: 0 | marche: pas jugé | facile: - | faite: - | preuve: - | pourquoi: pas cherchée, siège clos avant ; le panneau de ● ne parle ni de siffler ni de chanter une mélodie en notes
  - fonction: SYN-095 | trouvee: non | gestes: 0 | marche: pas jugé | facile: - | faite: - | preuve: - | pourquoi: pas cherchée, siège clos avant
creation: en partie | ce que j'ai fait: un morceau gabber à 175 BPM et une prise micro de 8,9 s posée mesure 33 ; jamais changée en notes. Le banc dit « reussie (1 prise(s) sur une piste audio) » ; de mon côté seule « prise » est vue, je n'ai vérifié ni « ecoute » (prise non réécoutée) ni « garde » (aucun Retour fait)
note-navigation: 3 | meilleur ecran: panneau « 你想录什么？ » (15) | pire ecran: voix après l'arrêt (18) | phrase: « Enregistrer, c'est tout de suite clair ; une fois fini, on ne me dit plus rien. »
abandon: ecran 24 | parce que le banc a clos le siège (5 écrans identiques), 21 gestes sur 120 ; pas un choix de ma part
incidents-banc:
  - geste: #21 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » : trois touchers et deux glissés sans effet à la suite ; ma part : j'ai continué sur le même écran malgré l'avertissement après 3
  - geste: #21 | attente: 0 | vu: le texte de l'écran annonce « icône ⋮ [coupé] @ 538,588 », mais l'image finale ne montre aucun ⋮ à cet endroit : mon toucher #21 ne compte donc pas contre l'appli
  - geste: #14 | attente: 0 | vu: plafond d'images atteint (5) : je n'ai vu l'onde de la prise et ses numéros de mesure que sur l'image d'après la fin ; le texte ne les listait pas
  - geste: - | attente: 0 | vu: les écrans n'affichent pas de #N ; numéros recomptés d'après l'ordre des gestes (« attends » non compté), ils tombent juste avec les 21 de mesures.json
  - geste: - | attente: 0 | vu: outils hors human-act.py : lecture des consignes, de mes images, de mesures.json et écriture de ce rapport
defauts:
  - geste: #15 | ecran.vu: 18 | cible: icône ● @ 488,42 | geste.type: touche
    attendu: à l'arrêt, voir ma prise et pouvoir la garder ou la refaire | obtenu: aucun message, la prise est plus bas, hors de l'écran, trouvée après deux glissés
    symptome: perdu | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 22 | cible: texte « 录音 1 · 8.9 秒 » @ 161,823 | geste.type: touche
    attendu: les actions de la prise, ou un mot qui dit où elles sont | obtenu: rien ne bouge ; aucune action visible à côté de la prise (l'onde elle-même n'a pas été touchée)
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #18 | ecran.vu: 21 | cible: bouton (boussole) « 向导  · 底鼓：音色、Pattern、在哪里播放 32 % » ⌃ | geste.type: glisse
    attendu: voir la suite de la carte de la prise, dont le bas est caché derrière le guide (image de l'écran 24) | obtenu: un glissé parti de 308,950, donc de l'onde, ne fait plus défiler ; je ne sais pas si c'est la fin de la page ou l'onde qui retient le doigt
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #12 | ecran.vu: 13 | cible: Minimal (lu sur l'image) | geste.type: touche
    attendu: le nom du style en un seul morceau | obtenu: « Minim / al » coupé en plein mot, à côté de « 128 BPM · 5 分 30 秒 »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #12 | ecran.vu: 14 | cible: dessin « 时间线：49 个段落 · 10 个不同部分，5 条音轨 » [coupé] | geste.type: touche
    attendu: voir mes pistes à l'ouverture du morceau | obtenu: le guide ouvert ne laisse voir qu'une piste sur 5, et les noms sur les blocs (« B · 渐强 ») sont rognés
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #13 | ecran.vu: 15 | cible: bouton (micro) «   麦克风：你的声音、吉他、乐器 » | geste.type: touche
    attendu: deux lignes alignées | obtenu: la première ligne est décalée à droite, la seconde (« 乐器 ») repart plus à gauche
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 14 | vu: Pattern (« 底鼓：音色、Pattern、在哪里播放 ») | attendu: 节奏型
