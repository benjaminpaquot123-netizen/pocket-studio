code testé : 1ee86ee954aa642db1ae8474fc2f1d56fa851a89
joué par : sous-agent neuf
siege: b | profil: t181-Fb | lang: pt-BR | device: phone | font: 100 | mode: pro
mission: padlive (banc : partielle, « premier son en 2 gestes (visé : 1) » ; les 3 buts sont atteints : son écran 3, stop écrans 38 et 41, prise écrans 38 et 61) | buts: son, stop, prise
promesse: id=P065 | texte: « Mantenha o dedo num efeito: ele toca enquanto você aperta, depois tudo volta. » (et « Solte: tudo volta ») | ecran: 8 (et 14) | tenue: pas vue | pourquoi: après chaque lâcher rien ne reste allumé et la musique continue (écrans 12, 24, 58, 59, 60), mais le banc ne montre l'écran qu'une fois le doigt levé : « il joue tant que tu appuies » n'a pas pu être constaté
perdu:
  - geste: 25 | ecran: 26 (page Live, plein écran) | je voulais: agrandir les effets pour voir la rangée cachée | j'ai touché: icône (quatre coins) | attendu: les mêmes effets en grand | obtenu: le plein écran s'ouvre sur « Blocos », plus sur « Efeitos » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 37 | ecran: 38 (page Live, prise en cours) | je voulais: un silence dans ma prise, comme le bandeau le conseille | j'ai touché: bouton « ■ Tudo » | attendu: silence, la prise continue | obtenu: tout s'arrête et la prise est finie (« Música escrita: 1 parte, 4 ajustes ») | gestes pour m'en sortir: 7 | genre: retour surprenant
  - geste: 61 | ecran: 62 (Versões da música) | je voulais: réécouter ma prise | j'ai touché: « Versões » (442,114), là où était « Ouvir » à la prise d'avant | attendu: la prise joue | obtenu: la feuille « Versões da música » s'ouvre | gestes pour m'en sortir: 2 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Pad Live : 2
  - Aide EFEITOS LIVE : 8
  - Page Live, Blocos : 13
  - Page Live, Efeitos / Toque : 14
  - Efeitos / Repetir : 16
  - Efeitos / Subida : 18
  - Efeitos / Sustentado : 21
  - Efeitos / Dub : 22
  - Page Live en plein écran : 26
  - Réglages des effets (roue dentée) : 31
  - Prise en cours : 33
  - Bandeau de fin de prise : 38
  - Versões da música : 62
  - Dialogue « Terminar o take? » : 70
  - Dialogue « Cancelar o take? » : 73
maladresses:
  - geste: 61 | j'ai touché « Versões » en croyant toucher « Ouvir » | l'appli m'a aidé : la feuille explique à quoi elle sert et « Fechar » est bien visible
  - geste: 69 | j'ai touché ← en pleine prise | l'appli m'a aidé : « Terminar o take? » avec Ficar / Sair ; « Ficar » et la prise continue (écran 71)
  - geste: 71 | une troisième prise vide a remplacé ma bonne prise | l'appli m'a aidé : « Versões » puis « Trazer de volta » me l'a rendue (« Feito: versão restaurada. A outra fica guardada nas versões. », écran 76)
fonctions:
  - fonction: LIV-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #41 | pourquoi: ■ puis ▶ en haut arrêtent et relancent en un geste chacun (écrans 41 et 42) ; mais la page écrit « Parado » quand seuls les pads jouent
  - fonction: LIV-029 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #45 | pourquoi: Efeitos puis glisser dans le pavé Filtro DJ ; le geste est écrit dans la prise (« 4 ajustes », écran 38, après filtre et roulement seulement) ; sur Pad Live le sens du doigt est mal dit
  - fonction: LIV-031 | trouvee: seul | gestes: 2 | marche: pas jugé | facile: 4 | faite: - | preuve: #59 | pourquoi: les six effets sont dans « Sustentado », clairs et groupés ; Freada (#23, #59) et Saída em eco (#58) tenus, mais l'effet sous le doigt ne se voit pas au banc (famille : son)
  - fonction: LIV-032 | trouvee: seul | gestes: 4 | marche: pas jugé | facile: 3 | faite: - | preuve: #57 | pourquoi: trouvé dans « Sustentado », mais la rangée est coupée ou cachée et ne défile pas ; « Sem graves » tenu sur la bande visible, effet sous le doigt pas visible au banc (famille : son)
  - fonction: LIV-033 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #53 | pourquoi: « Repetir » montre toutes les vitesses, on glisse de l'une à l'autre ; écrit dans la prise (écran 38)
  - fonction: LIV-037 | trouvee: seul | gestes: 4 | marche: en partie | facile: 3 | faite: 3 | preuve: #47 | pourquoi: le curseur monte à 94 % et « Drop » le remet à 0 % ; les boutons « Ruído que sobe / desce » sont sous le bord du panneau, le toucher n'a rien montré
creation: finie | ce que j'ai fait: une prise avec filtre, montée à 94 %, silence, Drop et reprise du bloc, roulement 1/4→1/16T, effets tenus (« 3 partes, 11 ajustes »), réécoutée, puis récupérée par « Versões » (18 comp., écran 80)
note-navigation: 3 | meilleur ecran: Efeitos / Repetir (16) | pire ecran: Efeitos / Sustentado (24, 55, 80) | phrase: Les effets se trouvent vite et la prise se récupère bien, mais des boutons sont cachés en bas et le conseil « use ■ » m'a coupé ma prise.
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : au départ `cat` de ma fiche et de la consigne, `ls -la` des dossiers d3/lotG/b, `git status` et `git log -3` (contraires à la consigne ; aucun code de l'appli lu) ; ensuite lecture des captures, de journal.txt et de mesures.json de mon siège, grep dans la fiche et la consigne, sorties filtrées par grep/sed/tail, écriture de rapport.md et d'un fichier temporaire hors du dépôt
  - geste: 0 | attente: 0 | vu: numéros : le geste #N du journal donne l’écran N+1
  - geste: 0 | attente: 0 | vu: limite d'images atteinte deux fois vers les écrans 6-7 et 14-15 ; aucun gel
  - geste: 23 | attente: 0 | vu: l'écran n'est rendu qu'après le lâcher : rien de visible pendant un effet tenu (LIV-031, LIV-032, P065)
  - geste: 24 | attente: 0 | vu: aux gestes 24 et 48 j'ai visé des boutons donnés par le texte mais presque ou pas du tout visibles à l'image ; un humain ne les aurait pas trouvés là
defauts:
  - geste: 37 | ecran.vu: 38 | cible: bouton « ■ Tudo » | geste.type: touche
    attendu: le bandeau dit « para um break, use ■ » : un silence, et la prise continue | obtenu: la musique s'arrête et la prise se termine ; seul le ■ sous une colonne fait le silence sans couper (écran 50)
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 55 | ecran.vu: 56 | cible: texte « Sem graves » | geste.type: glisse
    attendu: voir en entier « Sem graves / Sem médios / Sem agudos », ou y arriver en faisant défiler | obtenu: la rangée est un simple trait (écrans 24, 80), coupée à moitié (55, 72) ou absente (27, 76), et ne défile pas (56, 57, 78, 80)
    symptome: cache
    gravite: contourne-en-2-gestes | revu: oui: ecran 80 | banc?: non | promesse: -
  - geste: 48 | ecran.vu: 49 | cible: « ↗ Ruído que sobe » | geste.type: touche
    attendu: voir les deux boutons de bruit sous le curseur Subida | obtenu: rien à l'image, seul « Drop » est visible ; à l'écran 30 il a fallu glisser depuis « Drop » pour les voir, encore coupés
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 30 | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 13 | cible: texte « ■ Parado » | geste.type: touche
    attendu: l'état dit que ça joue, puisque mes pads 1 et 3 tournent en boucle | obtenu: « ■ Parado » affiché tant que seuls les pads jouent
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 24 | banc?: non | promesse: -
  - geste: 5 | ecran.vu: 8 | cible: texte « grave ↔ agudo » | geste.type: glisse
    attendu: la flèche horizontale dit de glisser de gauche à droite | obtenu: l'aide dit « suba o dedo para ajustar o som » : il faut monter
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 60 | ecran.vu: 61 | cible: texte « Música escrita: 3 partes, 11 ajustes » | geste.type: touche
    attendu: lire toute la phrase | obtenu: on ne voit que « Música escrita: 3 » (puis « Música escrita: 1 » à la prise suivante)
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 25 | ecran.vu: 26 | cible: icône (quatre coins) | geste.type: touche
    attendu: garder « Efeitos » en plein écran | obtenu: on repart sur « Blocos »
    symptome: mauvais-ecran
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 33 | cible: texte « Pads gravados, o M não: para um break, use ■. » | geste.type: touche
    attendu: comprendre ce qui n'est pas enregistré | obtenu: aucun « M » à l'écran, le bouton de coupure est un haut-parleur
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 39 | cible: texte « Seu primeiro loop está tocando. Toque em um ponto para adicionar um som ali. » | geste.type: touche
    attendu: écouter ma prise, sans autre message | obtenu: une bulle parle de mon « premier loop » alors que c'est ma prise qui joue
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 79 | ecran.vu: 80 | cible: texte « comp. 1/18 » | geste.type: glisse
    attendu: après la version récupérée, voir la grille des blocs et le nom de la partie | obtenu: hors plein écran, panneau ouvert, les rangées A à F sont réduites à un filet et la lettre au-dessus de « comp. 1/18 » est coupée
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 21 | vu: Rewind | attendu: Rebobinar
  - ecran: 73 | vu: « Cancelar o take? » puis « a tomada » dans la même fenêtre | attendu: un seul mot, « take » ou « tomada »
  - ecran: 33 | vu: o M | attendu: o alto-falante (o mudo)
