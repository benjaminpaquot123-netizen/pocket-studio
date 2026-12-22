code testé : 25b9225dd56af352bc6095356958546b65c1ca10
joué par : sous-agent neuf

siege: b | profil: t181-Fb | lang: pt-BR | device: phone | font: 100 | mode: pro
mission: padlive | buts: son, stop, prise
promesse: id=P065 | texte: Mantenha o dedo num efeito: ele toca enquanto você aperta, depois tudo volta. / Solte: tudo volta | ecran: 8 et 21 | tenue: pas vue | pourquoi: après avoir lâché (Filtro, Freada, Rewind, Ao contrário, Picador) l'écran est revenu comme avant et les pads jouent toujours, mais le banc ne montre l'écran qu'après le lâcher : je n'ai jamais vu l'effet agir pendant l'appui
perdu:
  - geste: #13 | ecran: 14 Efeitos · Pad Live | je voulais: freinage, rembobiner, à l'envers | j'ai touché: bouton (curseurs) « Efeitos » | attendu: les effets à tenir pendant que je joue | obtenu: une page d'effets fixes et de « Climas prontos » ; le même mot « Efeitos » que « EFEITOS LIVE » juste au-dessus | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #15 | ecran: 16 Pads grandes | je voulais: les autres effets | j'ai touché: bouton (cotillons) « Pads grandes » | attendu: peut-être plus d'effets | obtenu: les mêmes pads en grand, avec seulement Eco, Queda, Gagueira | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #16 | ecran: 17 Pad Live | je voulais: revenir où j'étais, « Mais » ouvert | j'ai touché: bouton ✕ | attendu: « Mais » encore ouvert | obtenu: « Mais » s'est refermé, il faut le rouvrir | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #19 | ecran: 20 Live, Blocos | je voulais: rembobiner, à l'envers, demi-tempo | j'ai touché: bouton (quatre carrés) « Blocos » | attendu: des blocs, je l'ai essayé faute d'autre idée | obtenu: une autre page Live, avec un onglet « Efeitos » qui contient ce que je cherchais ; rien sur Pad Live ne le disait | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #11 | ecran: 12 Pad Live | je voulais: filtrer | j'ai touché: texte « grave ↔ agudo » | attendu: glisser de gauche à droite, comme la flèche | obtenu: le « ? » dit « suba o dedo » (vers le haut) ; j'ai suivi le « ? », je n'ai pas essayé de gauche à droite | gestes pour m'en sortir: 0 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Pad Live : 2
  - Aide « Tocar os efeitos live » : 8
  - Pad Live, « Mais » ouvert : 13
  - Efeitos · Pad Live : 14
  - Pads grandes : 16
  - Live, Blocos : 20
  - Live, Efeitos, Toque : 21
  - Live, Efeitos, Sustentado : 23
maladresses:   (aucune des deux n'était voulue ; « quitter au milieu d'une action » pas fait, siège arrêté avant)
  - geste: #13 | mauvais bouton (« Efeitos »), puis « Fechar » | oui : retour à « Mais » ouvert, la musique continue
  - geste: #17 | toucher dans le vide : j'avais envoyé le geste sans lire l'écran 17, où « Mais » s'était refermé | non : rien ne se passe, rien de cassé
fonctions:
  - fonction: LIV-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: ▶ lance la musique et la ligne 1 (#3) et une phrase l'explique ; ■ arrête tout (#6)
  - fonction: LIV-029 | trouvee: seul | gestes: 1 | marche: pas jugé | facile: 5 | faite: - | preuve: #11 | pourquoi: famille son ; « Filtro » tenu (#10) et glissé vers le haut (#11), puis glissé dans le carré « Filtro DJ » (#21) : rien de visible après le lâcher
  - fonction: LIV-031 | trouvee: seul | gestes: 11 | marche: pas jugé | facile: 3 | faite: - | preuve: #23 | pourquoi: famille son ; 4 effets sur 6 tenus (Freada, Rewind, Ao contrário, Picador), rien de visible après le lâcher ; Meio tempo et Saída em eco pas essayés
  - fonction: LIV-032 | trouvee: non | gestes: 0 | marche: pas jugé | facile: - | faite: - | preuve: #22 | pourquoi: pas utilisée, siège arrêté avant ; « Sem graves / Sem médios / Sem agudos » sont dans le texte de l'écran 23 mais invisibles sur l'image (écran 27)
  - fonction: LIV-033 | trouvee: non | gestes: 0 | marche: pas jugé | facile: - | faite: - | preuve: #22 | pourquoi: pas cherchée, siège arrêté avant ; « Rufo 1/16 » et l'onglet « Repetir » vus, pas touchés
  - fonction: LIV-037 | trouvee: non | gestes: 0 | marche: pas jugé | facile: - | faite: - | preuve: #22 | pourquoi: pas cherchée, siège arrêté avant ; « Subida » vu (pad, effet, onglet), pas touché
creation: non | ce que j'ai fait: ligne 1 lancée, filtre et quatre effets essayés un par un ; ni roulement, ni silence, ni reprise, ni enregistrement
note-navigation: 3 | meilleur ecran: Pad Live (écran 3) | pire ecran: Pad Live, « Mais » ouvert (écran 13) | phrase: Lancer le son est immédiat, mais les effets sont répartis sur deux pages et rien ne dit que la deuxième existe. (note sur 26 gestes seulement)
abandon: ecran 27 | parce que le banc a fermé le siège après 5 écrans identiques, par ma faute (voir incidents-banc), pas par lassitude
incidents-banc:
  - geste: #26 | attente: 0 | vu: « Fin du siège : rien ne change (5 écrans identiques) » après 26 gestes sur 120. Faute du testeur : j'ai envoyé les appuis longs en série au lieu d'un par un, et continué après l'avertissement « Rien ne change à l'écran depuis 3 gestes ». Quatre appuis de plus envoyés après la fermeture n'ont pas été joués. Siège à rejouer pour LIV-032, LIV-033, LIV-037, le but prise et la création.
  - geste: #26 | attente: 0 | vu: verdict du banc : mission partielle, « premier son en 2 gestes (visé : 1) ». De mon côté : son oui (#3), stop oui (■ du haut, #6 ; « Parar tudo » pas essayé), prise non essayée.
  - geste: #1 | attente: 0 | vu: outils hors human-act.py : cat de la fiche et des consignes ; ls des dossiers d3 et lotF (hors de mon siège, noms de fichiers seulement, rien ouvert) ; ls et cat dans mon siège (journal.txt, mesures.json, fin.txt, gestes-human-act.tsv) ; Read pour les images ; grep et sed pour raccourcir les réponses du banc. Le journal m'a montré les noms internes des boutons.
defauts:
  - geste: #22 | ecran.vu: 23 | cible: texte « Sem graves » @ 104,1087 | geste.type: touche
    attendu: voir tous les effets à tenir, ou un signe que la liste continue | obtenu: la troisième rangée (Sem graves, Sem médios, Sem agudos) est cachée : seul un filet de bord dépasse, aucun mot lisible, aucun signe de suite ; défilement pas essayé
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 27 | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 20 | cible: texte « ■ Parado » @ 447,42 | geste.type: touche
    attendu: un état qui dit que ça joue, puisque trois pads tournent | obtenu: « Parado » (arrêté) en haut, à côté du bouton vert ■ qui dit le contraire
    symptome: incompris
    gravite: finition | revu: oui: ecran 27 | banc?: son | promesse: -
mots-faux:
  - ecran: 23 | vu: Rewind | attendu: Rebobinar
