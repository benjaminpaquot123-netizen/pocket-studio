code testé : 52fb59facfa9a39285ec0bba886d76baa7e02c5b
joué par : sous-agent neuf
siege: c | profil: t12-Ac-moyen-fl-studio-dubstep | lang: en | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « Well done, you did it! » / « Passed » | ecran: 15 | tenue: oui | pourquoi: chaque étape réussie affiche « Well done » ou « Passed Next step » (aussi écrans 92, 227).
promesse: id=P061 | texte: « Almost done! · 2 steps left » | ecran: 228 | tenue: pas vue | pourquoi: écran « Bravo » jamais atteint (budget épuisé sur l'étape percussion à 16 cases, écran 255).
promesse: id=P056 | texte: « Already set… » (kit dubstep, badges FX sur les pads) | ecran: 22 | tenue: oui | pourquoi: texte du chap. 2 en anglais, kit et badges FX visibles sur les pads.
promesse: id=P026 | texte: « Velocity Strong / Medium / Soft » (appui long sur un pas) | ecran: 34 | tenue: oui | pourquoi: l'appui long sur une case ouvre bien la force du coup.
promesse: id=P026 | texte: « Dirt » (potard macro) | ecran: 197 | tenue: non | pourquoi: glisser vers le haut marche (0 → 29 %), mais deux touchers (120 ms puis 80 ms) ne le remettent pas à zéro.
oeil-neuf: q1 | ecran: 246 | image: 246 | les cases pointillées et « Bar 2 · 4 cells → » se voient touchables ; la bannière grise « Rim · 4 more dotted cells here » est à moitié sous le haut du défilement, on ne sait pas si elle se touche.
oeil-neuf: q6 | ecran: 255 | image: 246 | après chaque case touchée, aucun compteur visible « x/16 » ni preuve dans la carte du tuto ; la suite (« Bar 3 → ») se devine seulement.
oeil-neuf: q9 | ecran: 246 | image: 246 | puce « Veloc› » coupée à droite ; la ligne d'aide « Tap a cell… Long press… » passe sous la carte du tuto ; « Rim · 4 more… » coupé en haut.
hesitations:
  - ecran: 1 | cherchais: l'entrée du tuto | regarde: « I'm learning » est sous le pli (« ↓ 4 more »), il faut faire défiler l'accueil.
  - ecran: 89 | cherchais: régler le swing | regarde: un petit glissé ne bouge presque pas le curseur, il faut taper « + » plusieurs fois (1 % par toucher).
  - ecran: 246 | cherchais: un moyen de remplir les cases pointillées des 4 mesures d'un coup | regarde: rien (ni « Copy » ni « Fill » ne cible les pointillés), 16 touchers.
abandon: ecran 255 | parce que budget de gestes épuisé sur l'étape « percussion pad » (4 mesures × 4 cases) ; chap. 4 étape 1 jamais validée.
incidents-banc:
  - geste: 11 | attente: 0 | vu: « Downloading the kit… 0 % » a disparu sans message « fini » (peut-être le temps du banc).
  - geste: 0 | attente: 0 | vu: hors jeu, j'ai lu le brief, les consignes et le dossier du siège par cat/ls, les PNG par l'outil Read, et filtré les sorties de human-act par grep/sed.
defauts:
  - geste: 79 | ecran.vu: 244 | cible: Your turn: on the “Hi-hat” pad, the eighths, silent on 3, with a soft little hit at the end. | geste.type: appui-long
    attendu: mettre la dernière croche en « Soft » valide l'étape | obtenu: jamais validée ; « Show me » montre 60 % et 35 %, le texte ne dit pas quelles forces ; étape sautée
    symptome: incompris | gravite: contourne-en-12-gestes | revu: oui: ecran 244 | banc?: non | promesse: -
  - geste: 228 | ecran.vu: 228 | cible: 2 steps left. Tap one to go there: | geste.type: touche
    attendu: la liste des étapes restantes contient les 3 étapes sautées | obtenu: seulement 2 (ch. 4 « percussion » et ch. 14) ; l'étape hi-hat du ch. 4 manque, mais l'écran 244 dit « This step is not done yet »
    symptome: texte-faux | gravite: contourne-en-3-gestes | revu: oui: ecran 244 | banc?: non | promesse: P061
  - geste: 84 | ecran.vu: 84 | cible: Your turn: on the percussion pad, tap the dotted cells: little offset hits. | geste.type: touche
    attendu: un pad nommé « percussion » | obtenu: le pad s'appelle « Rim » (« Back to the Rim sound ») ; rien ne fait le lien
    symptome: texte-faux | gravite: contourne-en-3-gestes | revu: oui: ecran 251 | banc?: non | promesse: -
  - geste: 195 | ecran.vu: 197 | cible: Dirt | geste.type: touche
    attendu: deux touchers sur le potard le remettent à zéro | obtenu: la valeur reste à 29 % (essayé à 120 ms puis 80 ms)
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 197 | banc?: rythme | promesse: P026
  - geste: 117 | ecran.vu: 117 | cible: FX | geste.type: touche
    attendu: toucher le badge FX sous une piste du Mix ouvre ses effets | obtenu: rien ; il faut toucher le nom de la piste
    symptome: rien | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 36 | cible: Bar 1/2 | geste.type: touche
    attendu: étiquette lisible | obtenu: « Bar 1/2 » coupé, posé sur la ligne d'aide
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 149 | ecran.vu: 149 | cible: Each number: the part's length in bars. | geste.type: touche
    attendu: texte au-dessus de la légende | obtenu: chevauche la rangée de légende (y 763)
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 150 | ecran.vu: 150 | cible: Break | geste.type: touche
    attendu: même description du Break partout | obtenu: ch. 10 dit « the drums stop », ch. 11 garde hi-hats et percussion
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 129 | ecran.vu: 131 | cible: Chapter 7/17 | geste.type: touche
    attendu: la carte repliée du tuto montre « Passed » | obtenu: la réussite n'apparaît qu'en dépliant la carte
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 218 | ecran.vu: 218 | cible: “Share” also renames the song “My project 1” | geste.type: touche
    attendu: le nom cité = celui du champ « My song » | obtenu: l'interrupteur parle de « My project 1 » alors que le morceau s'appelle « My song »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 10 | vu: tonic | attendu: Key (le réglage s'appelle « Key »)
  - ecran: 84 | vu: percussion pad | attendu: Rim
  - ecran: 100 | vu: In time 50 % | attendu: Quantize 50 %
  - ecran: 236 | vu: Steps of part C | attendu: Steps of the Build-up
  - ecran: 232 | vu: reverb send / echo send | attendu: Reverb send / Echo send
  - ecran: 108 | vu: raise Cutoff … by at least 15 | attendu: unité claire (Hz ou %)
