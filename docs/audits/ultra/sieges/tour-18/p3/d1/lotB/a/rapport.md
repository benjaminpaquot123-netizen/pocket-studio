code testé : edd52d64f78d0a12bd7f1bca31f5b0cea4dddcd4
joué par : sous-agent neuf

siege: a | profil: t183-Ba | lang: de | device: phone | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde (verdict du banc : partielle, « un son sur une seule piste avec des notes (0 piste(s) de synthé jouée(s)) » ; vu à l'écran : son choisi #68, réglage du 303 changé #87 puis chanson jouée #89, rien gardé sous un nom)
promesse: id=P028 | texte: « Spiel ein paar Noten auf der Tastatur einer Spur: Sie bleibt in der Tonleiter. » | ecran: 7 | tenue: non | pourquoi: le bouton du Guide ouvre le clavier sur « 2 Oktaven » avec toutes les touches noires, la gamme n'est tenue qu'après avoir choisi soi-même « Tonleiter » (écrans 28 à 34) ; enregistrer la mélodie : pas essayé, bouton hors du pouce
perdu:
  - geste: #31 | ecran: 32 Sounds, piste Synth | je voulais: changer le son de la piste | j'ai touché: icône ♪ « Sound » @ 503,186 | attendu: la liste des sons | obtenu: rien, trop haut pour mon pouce | gestes pour m'en sortir: 37 | genre: introuvable
  - geste: #37 | ecran: 38 Guide ouvert sur Mehr | je voulais: lire la suite du Guide | j'ai touché: texte « ↓ Weiter unten » @ 146,996 | attendu: le Guide descend | obtenu: c'est la page derrière qui a défilé, le Guide n'a pas bougé | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #45 | ecran: 46 Struktur | je voulais: trouver où changer le son | j'ai touché: bouton (barres de son) «   Was im Song spielt » @ 294,649 | attendu: la liste des pistes avec leur son | obtenu: une fenêtre qui dit que rien n'agit sur le son | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #70 | ecran: 71 Mein Song | je voulais: remonter de « Bässe » aux autres familles de sons | j'ai touché: retour | attendu: la liste des familles | obtenu: toute la feuille s'est fermée | gestes pour m'en sortir: 2 | genre: retour surprenant
ecrans-vus:
  - Start : 1
  - Meine Projekte : 5
  - Sounds, Drums (pro) : 6
  - Guide ouvert : 7
  - Sounds, clavier du Synth : 8
  - Mix : 44
  - Struktur : 45
  - Hilfe : 49
  - Einstellungen : 51
  - Live, Bausteine : 53
  - Live, Noten : 54
  - Mehr (simple) : 61
  - Tastatur (simple) : 62
  - Rhythmus (simple) : 63
  - Drum-Kit (liste) : 65
  - Mein Song (simple) : 67
  - Sound von: Synth, Bässe : 68
  - Sound ändern, pad 16 : 77
  - Live, Acid 303 : 87
  - Guide, « Ein Low Cut überall » : 103
maladresses:
  - geste: #45 | mauvais bouton : « Was im Song spielt » ouvert en cherchant le son, puis fermé | oui : la fenêtre dit clairement ce qu'elle fait et se ferme en un geste
  - geste: #104 | parti au milieu de la carte « Ein Low Cut überall » avec retour, sans choisir | oui : le Guide se replie, le clavier revient comme avant
fonctions:
  - fonction: SYN-025 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #15 | pourquoi: Bend, Mod. et Sustain sont sous les touches, il faut descendre ; Bend revient à « 0,0 Halbton », Mod. reste à 58 %, Sustain s'allume
  - fonction: SYN-028 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #25 | pourquoi: vitesse, sens, longueur et octaves se règlent ; les octaves sont cachées à droite de la rangée, il faut la faire glisser
  - fonction: SYN-040 | trouvee: non | gestes: 72 | marche: pas jugé | facile: 0 | faite: - | preuve: #93 | pourquoi: jamais vu ce choix ; « ♪ Sound » est hors du pouce droit, essayé deux fois, et la feuille « Sound von » atteinte en mode simple s'ouvre sur « Bässe » sans choix de source
  - fonction: SYN-041 | trouvee: non | gestes: 72 | marche: pas jugé | facile: 0 | faite: - | preuve: #93 | pourquoi: aucun modèle ni potard de Plaits vu, même bouton « ♪ Sound » hors du pouce
  - fonction: SYN-047 | trouvee: seul | gestes: 5 | marche: en partie | facile: 3 | faite: 4 | preuve: #65 | pourquoi: le kit « Drill » est mis sur les 16 pads et l'appli le dit ; la moitié « kit joué sur la piste au clavier » n'a pas été trouvée, donc pas jugée
  - fonction: TUT-111 | trouvee: seul | gestes: 38 | marche: oui | facile: 1 | faite: 4 | preuve: #68 | pourquoi: hors du pouce en pro, trouvé en passant en mode simple : « Mein Song », la piste « Synth », puis « Neuer Sound: Sprechender Bass »
creation: en partie | ce que j'ai fait: notes tenues, tordues et en arpège sur la piste, son « Sprechender Bass », sirène dub sur le pad 16, kit Drill sur les pads ; solo pas enregistré et pas de batterie jouée au clavier
note-navigation: 2 | meilleur ecran: Mein Song (simple) | pire ecran: Sounds, clavier du Synth (pro) | phrase: Tout ce que je cherche est tout en haut, et à une main je n'y arrive pas.
abandon: jamais
incidents-banc:
  - geste: #8 | attente: 0 | vu: « regarde image » refusé une fois pour quota (d'autres images ont été rendues ensuite) ; aucun gel
  - geste: #92 | attente: 0 | vu: outils hors human-act.py : lecture de la fiche, des consignes, de mes captures, de mon rapport, de mon journal.txt et de mesures.json (après « fin »), relecture deux fois (vers les écrans 77 et 91) de mes anciens écrans dans ma propre transcription par un petit script, un ls de mon dossier ; un brouillon du rapport hors de mon dossier (scratchpad)
  - geste: #93 | attente: 0 | vu: écarts à ma consigne : quelques gestes (vers les écrans 76, 91, 94, 96) et « fin » envoyés dans le même message qu'une lecture, jamais deux gestes ensemble ; la sortie d'un « regarde image » coupée avec tail
defauts:
  - geste: #31 | ecran.vu: 32 | cible: icône ♪ « Sound » @ 503,186
    attendu: ouvrir le son de la piste d'une seule main | obtenu: trop loin du pouce, refait au #93 (écran 94) avec le même refus ; aucun autre chemin trouvé en mode pro
    symptome: hors-pouce
    gravite: contourne-en-37-gestes | revu: oui: ecran 94 | banc?: non | promesse: -
  - geste: #7 | ecran.vu: 8 | cible: bouton « ↗ Tastatur öffnen » @ 294,843
    attendu: un clavier qui reste dans la gamme, comme le Guide vient de l'écrire | obtenu: « 2 Oktaven » avec toutes les touches noires ; une touche noire sonne au #9
    symptome: texte-faux
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P028
  - geste: #37 | ecran.vu: 38 | cible: texte « ↓ Weiter unten » @ 146,996
    attendu: le Guide descend | obtenu: la page derrière le Guide défile, le Guide reste en place
    symptome: perdu
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #70 | ecran.vu: 71 | cible: icône ← @ 60,276
    attendu: retour remonte de « Bässe » aux familles de sons, comme la flèche ← affichée | obtenu: retour ferme toute la feuille, et la flèche est trop haut pour mon pouce (flèche pas essayée)
    symptome: perdu
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #2 | ecran.vu: 3 | cible: bouton ✓ « Weiter Pro Mein erster Beat Loop von 1 Takt Gespeichert gerade eben » → @ 294,294
    attendu: reprendre mon morceau d'une main | obtenu: trop loin du pouce, passé par « Meine Projekte »
    symptome: hors-pouce
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
