code testé : 876f6fa99269dd7d6343d1dce6e4153d649f6f68
joué par : sous-agent neuf
siege: d | profil: t183-Gd | lang: fr | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P064 | texte: « Pack » remplit la page affichée avec les sons d'un style ; « Annuler » la remet comme avant. L'étoile « Défi » lance un défi. | ecran: 26 | tenue: oui | pourquoi: page remplie par Drum & bass (#32), « Annuler » du bandeau remet « Fête » (#33), l'étoile ouvre « Défi 1 · Boum boum » (#28)
perdu:
  - geste: #23 | ecran: 23 Pad Live, page A | je voulais: retrouver mes pads « Fête » après avoir essayé Techno | j'ai touché: « Annuler » (derrière « Plus »), le bandeau « Pads du pack Techno · Annuler » étant déjà parti | attendu: mes pads d'avant | obtenu: le tempo recule d'abord (123, puis 124), sans message ; les pads reviennent au 3e appui (#25), mes réglages de tempo sont perdus | gestes pour m'en sortir: 3 | genre: retour surprenant
ecrans-vus:
  - Pad Live, page A : 1
  - Pad Live, deuxième rangée d'effets (« Plus ») : 8
  - Aide « EFFETS LIVE » : 12
  - Pad Live, page B : 15
  - Liste des styles : 17
  - Panneau Tempo : 21
  - Aide « Pages et packs » : 26
  - Panneau « Défi 1 · Boum boum » : 28
  - Pad Live, page D : 34
  - « Choisir un son » : 35
  - Bibliothèque de sons : 37
  - Réglages du pad : 46
  - « Changer le son » : 48
  - Accueil : 73
maladresses:
  - geste: #30 | j'ai fermé le défi en plein milieu de l'exemple | l'appli m'a aidé : retour propre, plus rien ne joue
  - geste: #73 | j'ai touché ← par erreur, sorti du Pad Live, puis rouvert | l'appli m'a aidé : « Sauvegardé à l'instant », tous mes pads retrouvés (#74)
fonctions:
  - fonction: LIV-077 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #3, #5, #7, #9, #11, #14 | pourquoi: les six tenus sur des boucles qui jouent et qui continuent après ; Montée, Chute et Bégaie sont cachés derrière « Plus » (#8), et des pads s'appellent aussi « Montée » et « Chute » ; effet sur le son pas jugé
  - fonction: LIV-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #2 | pourquoi: le premier toucher allume le pad et lance la boucle
  - fonction: LIV-070 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #20 | pourquoi: « − » et « + » visibles en haut ; toucher le nombre ouvre des tempos tout prêts (#21, #22)
  - fonction: LIV-072 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #15 | pourquoi: les onglets A à D sont clairs, mais sur la page B rien ne dit que la page A joue encore
  - fonction: LIV-074 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #33 | pourquoi: 1 geste quand le bandeau est là ; s'il est parti, « Annuler » défait d'abord autre chose (3 gestes, #23 à #25)
  - fonction: LIV-075 | trouvee: seul | gestes: 9 | marche: oui | facile: 3 | faite: 4 | preuve: #43 | pourquoi: « + » du pad D7 ouvre le choix tout de suite, mais je me suis égaré dans la bibliothèque (« cloche » : aucun son) avant « Poser » ; le Sifflet joue (#44)
creation: finie | ce que j'ai fait: essayé Techno puis Drum & bass, revenu à « Fête », mis le Sifflet à la place de la Sirène (pas de pad vide sur cette page), perf de 13 s enregistrée et réécoutée ; le « son à toi » est un son choisi dans l'appli, pas un son enregistré par moi
note-navigation: 4 | meilleur ecran: Pad Live | pire ecran: « Choisir un son » | phrase: Ça joue tout de suite, mais changer un son m'a changé le pad sans me le dire.
abandon: jamais
incidents-banc:
  - geste: #16 | attente: 0 | vu: pas un incident du banc mais un écart de ma part : #16 et #17 envoyés dans un même message au lieu d'un par un ; joués dans l'ordre
  - geste: #60 | attente: 0 | vu: même écart : #60 et #61 envoyés dans un même message, malgré la consigne ; joués dans l'ordre, mais « Arrêter » (#61) a été touché sans avoir lu #60
  - geste: #1 | attente: 0 | vu: hors human-act.py : lecture du brief et des consignes ; dans mon dossier seulement, ls, lecture de rapport.md (avant et après le jeu), quatre images, notes provisoires après #40, lecture de mesures.json après la fin
defauts:
  - geste: #51 | ecran.vu: 51 | cible: bouton « Poser » | geste.type: touche
    attendu: le pad garde sa façon de jouer (« coup ») quand je change seulement son son | obtenu: le pad A7 passe de « coup » à « boucle » sans le dire, le Sifflet tourne sans fin (#52) ; son volume passe aussi de 70 % (#46) à 100 % (#53) ; sur un pad vide le même Sifflet se pose en « coup » (#43)
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 68 | banc?: non | promesse: -
  - geste: #55 | ecran.vu: 55 | cible: bouton « Coup : il joue une fois » | geste.type: touche
    attendu: le pad s'éteint quand il ne joue plus | obtenu: boucle en cours passée en « Coup » : le son s'arrête mais le pad reste allumé (#55 à #57) jusqu'au prochain toucher
    symptome: texte-faux
    gravite: contourne-en-1-gestes | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: #61 | ecran.vu: 63 | cible: texte « Les pads live de ta prise sont sur la piste audio « Pads live ». » | geste.type: touche
    attendu: voir les onglets et les pads après ma prise | obtenu: le message couvre les onglets A à D, le style, « Défi » et le haut des quatre premiers pads, encore là deux gestes plus tard (image #63)
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #26 | ecran.vu: 26 | cible: aide « Pages et packs » | geste.type: touche
    attendu: le bouton du style porte le signe (▾) annoncé par l'aide | obtenu: le bouton montre des notes sur une pile, pas de ▾
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P064
mots-faux:
  - ecran: 26 | vu: (▾) | attendu: le dessin réel du bouton (notes sur une pile)
  - ecran: 35 | vu: Stabs et hoovers | attendu: un mot simple, comme « Coups de synthé »
