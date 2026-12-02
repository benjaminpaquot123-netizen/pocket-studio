code testé : 87ab9bec8f4a7a0b64cb71374b4a683053c1ccc6
joué par : sous-agent neuf
siege: d | profil: t11-Ad confirme-producteur-techno | lang: de | device: phone | font: 100 | mode: pro
mission: projet-vide | buts: pistes, parties, export
promesse: id=P004 | texte: Ich fange bei null an Noch keine Noten: Ein Schlagzeug, eine Acid 303 und ein Synthesizer warten auf deine Noten. | ecran: 7 | tenue: oui | pourquoi: projet vide avec Drums, Acid 303 et Synth vides, notes posées à la main
promesse: id=P024 | texte: Tippe auf einen Teil… (double touche sur le bloc Synth F de la Timeline) | ecran: 51 | tenue: oui | pourquoi: deux touches rapides sur le bloc ouvrent l'éditeur du Synth sur « Teil: F »
promesse: id=P037 | texte: Fill am Ende / Break danach · 4 Takte / Build-up davor · 4 Takte | ecran: 33 | tenue: oui | pourquoi: l'appui long sur la partie B propose bien Fill, Break et Build-up (Break et Fill ajoutés)
promesse: id=P099 | texte: Fertige Datei … der exportierte Teil, Ein- und Ausblenden und Stille am Anfang und Ende | ecran: 67 | tenue: oui | pourquoi: le pli « Fertige Datei » contient Exportierter Bereich, Einblenden et Stille (écran 69) ; le Fade-out est juste au-dessus, hors du pli
oeil-neuf: q1 | ecran: 78 | image: 78 | blocs, pastilles de parties, mute/casque, courbes et zoom se touchent ; les pastilles F/G/H (une lettre, très étroites) ne se devinent pas touchables
oeil-neuf: q6 | ecran: 78 | image: 78 | la Timeline montre bien A…H, mais F, G, H sont après « Ende » et sous une courbe de volume master qui tombe : rien ne dit qu'elles seront muettes
oeil-neuf: q9 | ecran: 78 | image: 78 | « C · Break ×4 » coupé en « C · Break ×« , « Lautstärke · Master… » coupé dans la colonne des pistes
hesitations:
  - ecran: 4 | cherchais: la piste Synth promise | regarde: seuls Drums, Acid 303, Vocals, Remix visibles, Synth caché à droite de la rangée de pastilles
  - ecran: 31 | cherchais: la Timeline | regarde: onglet « Timeline » désactivé alors que le texte parle de « Die Zeitleiste »
  - ecran: 52 | cherchais: le fondu final du fichier partagé | regarde: le partage rapide n'en parle pas ; « Fade-out Kurz (3 s) » n'apparaît que dans Mix › Weitere Dateien
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 0 | vu: le banc écrit « code testé : 87ab9bec… » alors que mon brief annonce 25e225dfd
  - geste: 49 | attente: 0 | vu: plafond d'images atteint (10), le reste lu en texte ; aucun outil hors human-act.py (lecture du brief, des consignes et de mon dossier seulement)
defauts:
  - geste: 35 | ecran.vu: 38 | cible: bouton (courbe qui monte) « Build-up davor · 4 Takte » | geste.type: touche
    attendu: une montée de 4 mesures insérée avant B (le morceau passe de 6 à 10 mesures, une partie « Build-up » visible)
    obtenu: « Erledigt: Build-up von 4 Takten vor B » mais aucune partie ajoutée (toujours Takt 2/6) ; seule une courbe « Live: Build-up » apparaît, qui descend sur la seule mesure A
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P037
  - geste: 44 | ecran.vu: 78 | cible: bouton « + Neuer Teil (Kopie von B) » | geste.type: touche
    attendu: la nouvelle partie se place avant l'« Ende », puisque l'appli a dit « ein Ende von 4 Takten, dort stoppt der Song »
    obtenu: F, G, H s'ajoutent après « E · Ende » ; la lecture continue jusqu'à H (écran 76) et la courbe « Lautstärke · Master » descend à zéro dès l'Ende : les parties ajoutées sont sous le fondu final
    symptome: incompris | gravite: contourne-en-6-gestes | revu: oui: ecran 76 | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 42 | cible: bouton (drapeau) « Ende hinzufügen » | geste.type: touche
    attendu: le message « dort stoppt der Song » reste vrai, ou l'Ende reste en dernier
    obtenu: le song exporté dure 26 s (13 mesures, jusqu'à H) et le partage annonce « 7 Teile » alors que 8 parties (A à H) sont sur la Timeline
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: bouton (vagues) « Bass Die tiefen Töne unter den Drums » | geste.type: touche
    attendu: la piste Bass créée s'ouvre pour que j'y pose mes notes
    obtenu: la pastille « Bass Runder » apparaît mais l'éditeur reste sur Acid 303 ; il faut retoucher la pastille
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: onglet « Timeline » [désactivé] | geste.type: touche
    attendu: voir la Timeline d'un projet vide (une partie A existe déjà)
    obtenu: onglet Timeline grisé tant qu'on n'a pas ajouté une partie, alors que le texte dit « Die Zeitleiste bringt deine Teile in Reihenfolge »
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P024
  - geste: 61 | ecran.vu: 62 | cible: bouton « Kurz (3 s) » [sélectionné] | geste.type: touche
    attendu: le partage rapide (écran 52) montre le fondu final qui sera appliqué
    obtenu: le Fade-out de 3 s, choisi d'office, n'est visible que dans Mix › Weitere Dateien, hors du pli « Fertige Datei » qui pourtant annonce « Ausblenden »
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: P099
