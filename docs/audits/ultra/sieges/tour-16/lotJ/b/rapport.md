code testé : 9251c88da385378d320b19c53ae9a4a05743762f
joué par : sous-agent neuf
siege: b | profil: t16-Jb | lang: hi | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P056 | texte: तुम्हारे लिए पहले से तैयार: इस स्टाइल के लिए सेट किए ड्रम साउंड। तुम जो भी ट्रैक बनाओगे वो अपने सुझाए साउंड के साथ आएगा। | ecran: 26 | tenue: oui | pourquoi: kit Trap déjà chargé, badge FX sur plusieurs pads (« स्टूडियो Kick FX », « 808 FX »), mais le texte ne nomme pas le badge FX
promesse: id=P059 | texte: शाबाश, हो गया! | ecran: 14 | tenue: oui | pourquoi: s'affiche à chaque étape réussie ; « शाबाश, अध्याय पूरा! » en fin de chapitre (écrans 25, 42)
promesse: id=P060 | texte: लगभग हो गया! · 1 स्टेप बाकी है | ecran: 230 | tenue: pas vue | pourquoi: écran de fin du tuto atteint sans Bravo ni bouton « मेरा गाना सुनो » (seulement « रोको »), car l'étape export ne se valide pas ; le bouton « मेरा गाना सुनो » existe en fin de chapitre (137, 160, 213)
hesitations:
  - ecran: 3 | cherchais: le bouton pour lancer le tuto | regarde: « मैं सीख रहा हूँ » caché sous le pli, il faut « ↓ 4 और » puis faire défiler
  - ecran: 8 | cherchais: le style Trap 140 BPM | regarde: longue liste de styles sans recherche, 3 défilements
  - ecran: 114 | cherchais: les notes pointillées du 808 (F2) dans le piano roll | regarde: la grille montre B♭1..C1, aucune note pointillée visible ni annoncée
abandon: jamais
incidents-banc:
  - geste: 223 | attente: 65 | vu: export « शेयर करो » bloqué à 100 % (« तुम्हारा गाना तैयार कर रहा हूँ… »), annulé
  - geste: 226 | attente: 25 | vu: « गाने की फ़ाइल बनाओ » bloqué à 100 %
  - geste: 234 | attente: 60 | vu: nouvel export « शेयर करो » bloqué à 100 % alors que l'écran 231 dit le fichier .m4a déjà sauvé ; étape 16 jamais validée, Bravo hors d'atteinte
defauts:
  - geste: 98 | ecran.vu: 95 | cible: रोल लगाना है, बार 2, खाने 15, 16 … “रोल” | geste.type: appui-long
    attendu: l'étape se valide quand les cases 15 et 16 ont le rôle ×2↗ | obtenu: grille et fenêtre montrent ×2 + ↗ sur 15 et 16, l'étape reste non faite, « मुझे दिखाओ » n'aide pas ; sauté par « अगला »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 98 | banc?: non | promesse: -
  - geste: 122 | ecran.vu: 114 | cible: 808 · बार 1/8 → 7 डॉटेड नोट्स दबाने बाकी हैं | geste.type: touche
    attendu: le guide amène aux notes pointillées F2 ou « मैं करूँगा » les pose | obtenu: le bouton guide ne fait rien, la flèche dit « और नीचे ↓ » mais glisser fait défiler toute la page, « मैं करूँगा » pose 0 note ; étape sautée
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 118 | banc?: non | promesse: -
  - geste: 144 | ecran.vu: 141 | cible: मेलोडी डॉटेड नोट्स (piano roll, chapitre 7) | geste.type: glisse
    attendu: trouver les notes pointillées de la mélodie | obtenu: grille sur G6..F5, l'indice dit « और ऊपर ↑ » alors qu'il faut descendre, notes pointillées introuvables ; étape sautée
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 143 | banc?: non | promesse: -
  - geste: 126 | ecran.vu: 126 | cible: मैं करूँगा (chapitre 5, étape « Pump ») | geste.type: touche
    attendu: la feuille d'effets s'ouvre sur Pump | obtenu: « क्रंची » sélectionné, et « लगे इफ़ेक्ट्स: 0 / 8 » alors que क्रंची est montré coché
    symptome: texte-faux | gravite: contourne-en-N-gestes | revu: non | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 103 | cible: शाबाश, हो गया! | geste.type: touche
    attendu: un seul message clair | obtenu: « शाबाश, हो गया! » affiché en même temps que « चरण बिना किए छोड़ा गया… » ; l'avis de saut cache aussi la consigne suivante derrière « आगे पढ़ो »
    symptome: incompris | gravite: finition | revu: oui: ecran 127 | banc?: non | promesse: P059
  - geste: 23 | ecran.vu: 23 | cible: गाने की key: F · मेजर | geste.type: touche
    attendu: après « माइनर », l'en-tête dit F मइनर | obtenu: l'en-tête reste « F · मेजर » et F se désélectionne sans rien dire ; en plus, le choix majeur (erreur volontaire, 19) n'a reçu aucun indice
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 159 | ecran.vu: 159 | cible: उसका “16 बार” का अंतरा यहाँ 32 बार का है | geste.type: touche
    attendu: même longueur partout | obtenu: le schéma et l'écran 180 disent « अंतरा 30 », le texte dit 32
    symptome: texte-faux | gravite: finition | revu: oui: ecran 180 | banc?: non | promesse: -
  - geste: 168 | ecran.vu: 168 | cible: boutons de parties C, D (chapitre 11) | geste.type: touche
    attendu: voir les parties à toucher | obtenu: cachées sous la carte du tuto dépliée (comme la 2e rangée de la grille à l'écran 85) ; le « शाबाश, हो गया! » n'apparaît qu'en redépliant (179)
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 85 | banc?: non | promesse: -
  - geste: 230 | ecran.vu: 230 | cible: 1 स्टेप बाकी है। वहाँ जाने के लिए उसे दबाओ: | geste.type: touche
    attendu: la fin compte toutes les étapes sautées (rôle ch4, 808 ch5, mélodie ch7) | obtenu: dit 1 seule étape restante (export) ; et l'export (fichier pourtant sauvé, écran 231) ne valide jamais l'étape
    symptome: texte-faux | gravite: mission-impossible | revu: oui: ecran 235 | banc?: fichier | promesse: P060
  - geste: 133 | ecran.vu: 133 | cible: Acid 303 | geste.type: touche
    attendu: seulement les pistes du projet Trap | obtenu: une piste « Acid 303 » inexpliquée dans la table de mixage (revue 206) ; faders sans nom quand on fait défiler (205)
    symptome: incompris | gravite: finition | revu: oui: ecran 206 | banc?: non | promesse: -
mots-faux:
  - ecran: 27 | vu: ये लो | attendu: लो-एंड
  - ecran: 52 | vu: चोट | attendu: हिट
  - ecran: 152 | vu: Outro | attendu: आउट्रो
  - ecran: 216 | vu: आपका | attendu: तुम्हारा
