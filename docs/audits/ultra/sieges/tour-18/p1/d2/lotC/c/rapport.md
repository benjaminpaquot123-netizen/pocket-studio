code testé : 8df3d75e44930aacecea47791183da3dff1cbf8f
joué par : sous-agent neuf

siege: c | profil: t181-Cc | lang: pt-BR | device: foldable | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: « Pad Live NOVO Pads prontos para tocar, seus sons, efeitos live. Já sai som na hora. » | ecran: 2 | tenue: oui | pourquoi: les pads sont pleins en arrivant et « Buzina » a joué dès le premier toucher (écran 5)
promesse: id=P073 | texte: « Preparando os pads prontos para tocar… » | ecran: 3 | tenue: oui | pourquoi: après une courte attente, les 16 pads sont pleins, pack Festa (écran 4)
perdu:
  - geste: #13 | ecran: 13, Pad Live | je voulais: lancer la musique du projet, aucun pad allumé | j'ai touché: bouton ▶ @ 638,45 | attendu: la musique seule | obtenu: la musique, plus la ligne 1 de pads que j'avais arrêtée | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: #18 | ecran: 18, Pad Live | je voulais: que l'enregistrement démarre à la mesure | j'ai touché: « Pronto: começa no compasso » (attente de 4 s) | attendu: ça part tout seul | obtenu: rien, il attend un premier pad sans le dire | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #35 | ecran: 35, menu des packs, page B | je voulais: remplir les pads vides autour de ma prise | j'ai touché: « Techno » | attendu: ma prise reste sur B1 | obtenu: B1 devient « Bateria » ; une fois « Cancelar » parti, j'ai cherché ma prise dans les sons, la bibliothèque et la recherche avant de la retrouver par « Mais » puis « Desfazer » | gestes pour m'en sortir: 11 | genre: perdu
  - geste: #61 | ecran: 61, Pad Live | je voulais: enregistrer ce que je joue | j'ai touché: texte « REC » @ 975,45 | attendu: la même chose que « Gravar o que eu toco » | obtenu: un autre enregistreur, qui lance la musique du projet | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: #71 | ecran: 71, Pad Live en cours d'enregistrement | je voulais: sortir au milieu | j'ai touché: icône ← @ 51,45 | attendu: une question, ou l'enregistrement arrêté | obtenu: l'accueil sans un mot ; au retour l'enregistrement tournait encore, à vide | gestes pour m'en sortir: 3 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Pad Live : 3
  - Menu des packs (Festa, Techno, Trap, House, Drum & bass) : 10
  - Panneau « Sua gravação » : 27
  - Pad Live, page B : 30
  - « Trocar o som », pad B7 : 38
  - Biblioteca de sons : 43
  - Pad Live avec le panneau « Mais » ouvert : 47
  - Pads grandes : 50
maladresses:
  - geste: #61 | touché le « REC » du haut au lieu de « Gravar o que eu toco » | pas aidé : la musique part seule, rien n'explique la différence entre les deux
  - geste: #71 | quitté par ← en plein enregistrement (refait en #80) | pas aidé : ni question, ni message, ni signe à l'accueil ; au retour le bouton compte toujours les mesures
fonctions:
  - fonction: ACC-005 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #2 | pourquoi: la carte est claire, mais il faut descendre dans la page pour la voir
  - fonction: LIV-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #4 | pourquoi: ça joue au premier toucher ; la grille se décale quand un message s'affiche
  - fonction: LIV-069 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 1 | preuve: #13 | pourquoi: lance et arrête bien la musique, mais rallume des pads que j'avais arrêtés
  - fonction: LIV-071 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #5 | pourquoi: le ▶ au bout de la ligne lance les pads et devient ■, qui les arrête (#7)
  - fonction: LIV-073 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 1 | preuve: #10 | pourquoi: le pack remplit tout de suite, mais il écrase aussi ma prise sans prévenir (#32, #35)
  - fonction: LIV-076 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #16 | pourquoi: « Parar tudo » coupe musique et pads d'un seul toucher
creation: finie | ce que j'ai fait: joué boucles, laser, effets et gros carrés, une prise de 8 mesures rangée sur le pad B1 (rejouée à la fin, écran 88) et une performance par le REC du haut. Verdict du banc : « partielle », premier son en 3 gestes (visé : 1) ; de mon côté, les trois buts ont été atteints : son #4, stop #16, prise #27
note-navigation: 3 | meilleur ecran: Pads grandes (50) | pire ecran: Pad Live page B après un pack (36) | phrase: On joue tout de suite et on s'amuse, mais j'ai cru ma prise perdue, et l'enregistrement a continué sans me le dire.
abandon: jamais
incidents-banc:
  - geste: #18 | attente: 0 | vu: aucun gel ; images refusées par la limite d'une pour cinq gestes (écrans 5, 13, 16, 17, 18 notamment)
  - geste: #52 | attente: 0 | vu: 4 frappes rapides sur Caixa, 3 jouées ; refait en #58 : 4 sur 4, donc pas compté comme défaut
  - geste: #89 | attente: 0 | vu: outils hors human-act.py : cat et ls (consignes, dossiers d2, lotC et lotC/c), grep sur les réponses du banc, Read pour voir les images du siège, cat, head et grep sur mesures.json, journal.txt, images.txt et gestes-human-act.tsv de mon siège après « fin », cat vers rapport.md ; ni code ni git
defauts:
  - geste: #35 | ecran.vu: 36 | cible: « Techno » (menu des packs, page B avec « Minha gravação 1 » en B1) | geste.type: touche
    attendu: le pack remplit les pads vides, ou l'appli demande avant de remplacer ma prise | obtenu: ma prise est remplacée par « Bateria » sans avertissement, alors que B7 et B8 restent vides ; « Cancelar » disparaît après quelques secondes, puis il faut trouver « Mais » > « Desfazer »
    symptome: perdu | gravite: contourne-en-11-gestes | revu: oui: ecran 36 | banc?: non | promesse: -
  - geste: #71 | ecran.vu: 73 | cible: icône ← @ 51,45 pendant « 2 compassos · toque para terminar » | geste.type: touche
    attendu: l'enregistrement s'arrête, ou l'appli me demande quoi en faire | obtenu: les pads se taisent mais l'enregistrement continue à l'accueil sans aucun signe ; au retour il a ajouté des mesures vides (4, puis 6 la deuxième fois)
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 83 | banc?: non | promesse: -
  - geste: #13 | ecran.vu: 14 | cible: bouton ▶ @ 638,45 | geste.type: touche
    attendu: la musique du projet et les pads allumés, comme le dit le message ; aucun ne l'était | obtenu: la ligne 1, déjà arrêtée, repart avec la musique ; pareil depuis « Pads grandes »
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: #63 | ecran.vu: 64 | cible: « Fim » (REC du haut) | geste.type: touche
    attendu: voir ma performance enregistrée, avec « Ouvir » et « Compartilhar » | obtenu: le message « Os pads live do seu take estão na faixa de áudio “Pads live”. » recouvre la barre « Performance salva » et les noms de la dernière ligne de pads, jusqu'à « Entendi »
    symptome: cache | gravite: contourne-en-1-geste | revu: non | banc?: non | promesse: -
  - geste: #17 | ecran.vu: 19 | cible: « Pronto: começa no compasso » | geste.type: touche
    attendu: le départ à la mesure, ou une phrase qui dit de toucher un pad | obtenu: rien ne se passe tant qu'on ne touche pas un pad, et ce n'est pas écrit
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #61 | ecran.vu: 62 | cible: texte « REC » @ 975,45 | geste.type: touche
    attendu: savoir en quoi ce « REC » diffère de « Gravar o que eu toco » | obtenu: deux enregistreurs sur le même écran, sans explication en touchant ; celui du haut lance aussi la musique du projet
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #10 | ecran.vu: 11 | cible: bouton @ 132,274 (pad A1) | geste.type: touche
    attendu: les pads restent à leur place sous le doigt | obtenu: à chaque message la grille rétrécit et se décale (A1 passe à 174,263, le ▶ de ligne de 997 à 941), puis revient quand il part
    symptome: incompris | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
mots-faux:
  - ecran: 11 | vu: Cancelar (avec ↶) | attendu: Desfazer (mot déjà employé dans « Mais », écran 47)
  - ecran: 38 | vu: Trocar o som (sur un pad vide) | attendu: Escolher um som
  - ecran: 38 | vu: o pad B7 | attendu: Pad B7
  - ecran: 27 | vu: Descartar o take | attendu: Descartar a gravação
