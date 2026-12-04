code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae
joué par : sous-agent neuf
siege: c | profil: t14-Ac | lang: en | device: tablet8 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Well done, you did it! / Passed | ecran: 14 | tenue: oui | pourquoi: chaque étape réussie affiche « Well done, you did it! » ou « Passed » (écrans 14, 90, 139, 175, 205)
promesse: id=P061 | texte: Well done, your song is finished! You can listen to it all again and keep changing it. | ecran: 221 | tenue: oui | pourquoi: affiché à la fin du chapitre 14 après l'export
promesse: id=P062 | texte: Show me | ecran: 16 | tenue: oui | pourquoi: « Show me » a mis D Minor tout seul puis l'a remis comme avant
promesse: id=P057 | texte: - | ecran: - | tenue: pas vue | pourquoi: aucun écran ne m'a parlé des vrais sons de batterie du style
oeil-neuf: q1 | ecran: 221 | image: 221 | tout ce qui a un contour se touche (Share, Make the song file, Stop, Restart, Close, onglets) ; « Chapters » sans contour mais touchable, pas d'écart
oeil-neuf: q6 | ecran: 221 | image: 221 | preuve claire (« ✓ Ready to share », nom du fichier, trophée « Well done ») ; suite : Restart ou Close the tutorial
oeil-neuf: q9 | ecran: 221 | image: 221 | rien de coupé ni de superposé sur cet écran
hesitations:
  - ecran: 92 | cherchais: le swing (mon mot GarageBand), pas trouvé sous More | regarde: trouvé seulement via « Take me there »
  - ecran: 207 | cherchais: les faders “Chords” et “Melody” | regarde: tranches sans nom visible, j'ai deviné 4e et 5e
  - ecran: 215 | cherchais: un bouton « export » dans la carte | regarde: seulement « Take me there », j'ai pris Share en bas
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucun outil hors human-act.py (Read seulement sur mes images et ce rapport)
defauts:
  - geste: 208 | ecran.vu: 207 | cible: The mix | geste.type: glisse
    attendu: voir les noms des pistes “Chords” et “Melody” que la carte demande de baisser | obtenu: la console est défilée, les noms sont cachés, faders anonymes
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 97 | ecran.vu: 97 | cible: Take me there | geste.type: touche
    attendu: arriver sur la piste Snare demandée par l'étape | obtenu: ouvre HI-HAT
    symptome: mauvais-ecran | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 186 | ecran.vu: 186 | cible: B · Intro × 1 · 8 bars | geste.type: touche
    attendu: voir l'arrangement que je construis (8 parties ajoutées) | obtenu: une seule ligne visible, la carte prend la moitié basse avec un grand vide
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: Some hits still need to be softer… | geste.type: touche
    attendu: savoir quels coups adoucir | obtenu: la carte ne dit pas lesquels, « Soft » ne valide pas
    symptome: incompris | gravite: contourne-en-6-gestes | revu: oui: ecran 52 | banc?: non | promesse: P059
  - geste: 155 | ecran.vu: 155 | cible: Melody track (electric piano) | geste.type: touche
    attendu: une piste piano électrique | obtenu: la piste créée s'appelle « Melody Strings » (et l'écran 176 reparle de « electric piano phrase »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 176 | banc?: non | promesse: -
  - geste: 218 | ecran.vu: 216 | cible: “Share” also renames the song “My project 1”. | geste.type: touche
    attendu: phrase qui annonce le vrai nouveau nom | obtenu: le projet est renommé « My song » (écran 221) ; la feuille dit aussi « 3 parts » alors que j'en ai 8
    symptome: texte-faux | gravite: finition | revu: oui: ecran 221 | banc?: non | promesse: -
  - geste: 148 | ecran.vu: 148 | cible: Sou→ | geste.type: touche
    attendu: onglet « Sound » lisible sur tablette | obtenu: mot coupé « Sou→ » (aussi écran 153)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 153 | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: Listen to the example | geste.type: touche
    attendu: écouter l'exemple sans rien changer | obtenu: « Kit: Studio » devient « Kit: Custom »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 26 | cible: 1 bar | geste.type: touche
    attendu: voir la grille de pas et les puces de longueur que la carte demande | obtenu: la carte couvre la grille, puces « 1 bar/2/3/4 » coupées (aussi écran 9)
    symptome: cache | gravite: finition | revu: oui: ecran 9 | banc?: non | promesse: -
  - geste: 136 | ecran.vu: 136 | cible: Copy to the next bars | geste.type: touche
    attendu: même mot que le bouton, et le bon nombre de notes | obtenu: le bouton dit « Copy » ; la carte parle de « 3 notes of bar 4 » alors qu'une seule suffisait
    symptome: texte-faux | gravite: finition | revu: oui: ecran 143 | banc?: non | promesse: -
mots-faux:
  - ecran: 155 | vu: electric piano | attendu: Strings
  - ecran: 136 | vu: Copy to the next bars | attendu: Copy
  - ecran: 216 | vu: Volume: −10.0 | attendu: Volume: −10.0 LUFS
