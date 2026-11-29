code testé : 4e580df9f7f2831fc65c677c5e1ab15de81f3e95
joué par : sous-agent neuf
siege: a | profil: t02214-Wa | lang: hi | device: phone360 | font: 130 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02214-Wa-1 | texte: ट्यूटोरियल पूरा: शाबाश! | ecran: 191 | tenue: oui | pourquoi: aucune impasse de « Bienvenue » au Bravo ; au chap. 11 les boutons cachés se sont atteints en glissant
promesse: id=t02214-Wa-2 | texte: गाने की key: कोई नहीं | ecran: 16 | tenue: non | pourquoi: « key », « Dorian », « Phrygian », noms de styles en anglais, plusieurs textes coupés sous la carte
promesse: id=t02214-Wa-3 | texte: Techno 132 BPM | ecran: 3 | tenue: non | pourquoi: BPM, बेस, ऑफ़बीट, कॉर्ड, फ़ेडर, M4A/WAV utilisés sans explication (ou expliqués plus tard)
promesse: id=t02214-Wa-4 | texte: शाबाश, तुम्हारा ट्रैक तैयार है! | ecran: 191 | tenue: oui | pourquoi: chaque étape s'est validée au geste demandé
oeil-neuf: q1 | ecran: 191 | image: 191 | « मेरा गाना सुनो », « ट्यूटोरियल फिर से शुरू करो », « ट्यूटोरियल बंद करो », M4A/WAV et les onglets ; le bouton orange « शेयर करो » est à moitié sous la carte (a l'air coupé, reste touchable)
oeil-neuf: q6 | ecran: 191 | image: 191 | preuve : « शाबाश, तुम्हारा ट्रैक तैयार है! » et avant le résumé « तैयार है » (nom du fichier, 3 min 53 s) ; la suite est claire (écouter ou fermer le tuto)
oeil-neuf: q9 | ecran: 191 | image: 191 | oui : le bouton « शेयर करो » est coupé par la carte ; l'en-tête « इंट्रो बार 1/128 » n'est pas coupé mais faux
hesitations:
  - ecran: 6 | cherchais: quel style est facile pour moi | regarde: la ligne de téléchargement du kit, sans comprendre BPM
  - ecran: 158 | cherchais: les boutons E, F, G, H du chapitre 11 | regarde: le bas de la carte, E/F à moitié cachés, G/H invisibles
  - ecran: 82 | cherchais: la preuve que la copie a marché | regarde: le compteur resté sur « बार 1/8 »
abandon: jamais
incidents-banc:
defauts:
  - geste: 155 | ecran.vu: 158 | cible: + E · ब्रेक [coupé] | geste.type: touche
    attendu: voir tous les boutons de parties E à H | obtenu: E et F à moitié sous la carte, G et H cachés, il faut glisser
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 158 | banc?: non | promesse: t02214-Wa-1
  - geste: 16 | ecran.vu: 16 | cible: गाने की key: कोई नहीं | geste.type: touche
    attendu: tout en hindi | obtenu: « key », « Dorian », « Phrygian » en anglais
    symptome: texte-faux | gravite: finition | revu: oui: ecran 16 | banc?: non | promesse: t02214-Wa-2
  - geste: 6 | ecran.vu: 3 | cible: Techno 132 BPM | geste.type: touche
    attendu: un mot simple pour la vitesse et un style conseillé | obtenu: BPM jamais expliqué, noms de styles en anglais
    symptome: incompris | gravite: finition | revu: oui: ecran 3 | banc?: non | promesse: t02214-Wa-3
  - geste: 68 | ecran.vu: 68 | cible: बेस | geste.type: touche
    attendu: mot expliqué la première fois qu'il sert | obtenu: बेस, ऑफ़बीट (48), कॉर्ड (88), बार utilisés avant explication
    symptome: incompris | gravite: finition | revu: oui: ecran 68 | banc?: non | promesse: t02214-Wa-3
  - geste: 82 | ecran.vu: 82 | cible: कॉपी | geste.type: touche
    attendu: voir que la mesure est copiée | obtenu: aucune preuve, compteur reste « बार 1/8 » (idem 93, 113)
    symptome: incompris | gravite: finition | revu: oui: ecran 84 | banc?: non | promesse: -
  - geste: 168 | ecran.vu: 168 | cible: इंट्रो बार 1/128 | geste.type: touche
    attendu: en-tête de la partie modifiée (F · बिल्ड-अप) | obtenu: reste « इंट्रो » jusqu'au Bravo
    symptome: texte-faux | gravite: finition | revu: oui: ecran 191 | banc?: non | promesse: -
  - geste: 187 | ecran.vu: 187 | cible: मेरा गाना | geste.type: touche
    attendu: champ du nom visible, texte court | obtenu: champ coupé, texte très long avec M4A, WAV, −14, स्ट्रीमिंग, सोलो, म्यूट
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 187 | banc?: non | promesse: t02214-Wa-3
mots-faux:
  - ecran: 16 | vu: key | attendu: mot hindi
  - ecran: 15 | vu: Phrygian | attendu: nom expliqué en hindi
chapitres:
  - 1 | गाने की स्पीड और रंग | compris | gestes: 7-19 | tempo 132 et gamme posés
  - 2 | किक और गड़गड़ाहट | hésité | gestes: 20-37 | une case de trop, enlevée
  - 3 | क्लैप | compris | gestes: 38-47 | avertissement « Suivant » a remplacé la consigne
  - 4 | हाई-हैट्स | compris | gestes: 48-67 | aidé par « मुझे दिखाओ »
  - 5 | बेस | compris | gestes: 68-87 | copie sans preuve visible
  - 6 | स्टैब (एक छोटा कॉर्ड) | compris | gestes: 88-98 | कॉर्ड expliqué tard
  - 7 | रिफ़ | compris | gestes: 99-113 | notes posées sans souci
  - 8 | तुम्हारा पहला पार्ट: ग्रूव | compris | gestes: 114-120 | écoute puis nom
  - 9 | पार्ट्स को समझना | compris | gestes: 121-140 | carte cache les onglets à l'étape 5
  - 10 | अपने पार्ट्स बनाओ | compris | gestes: 141-153 | 7 parties créées
  - 11 | अपने पार्ट्स क्रम में रखो | hésité | gestes: 154-167 | boutons E-H cachés, glisser
  - 12 | ट्रांज़िशन | compris | gestes: 168-175 | coups barrés effacés
  - 13 | इफ़ेक्ट्स | compris | gestes: 176-181 | écoute
  - 14 | मिक्स: वॉल्यूम्स | compris | gestes: 182-185 | faders glissés
  - 15 | अपना गाना शेयर करो | compris | gestes: 186-191 | partage puis Bravo
mots-incompris: BPM (3) ; key (16) ; स्केल/Phrygian (15) ; डॉटेड (24) ; हिट (29) ; वेलोसिटी/ट्रिपलेट/रोल (46) ; ऑफ़बीट (48) ; बेस (68) ; बार (21) ; Plaits (72) ; पैटर्न (81) ; कॉर्ड (88) ; ड्रॉप/बिल्ड-अप (121) ; फ़ेडर/टैब (182) ; M4A/WAV/स्ट्रीमिंग/सोलो/म्यूट (186)
bravo: oui | geste: 191 | ecran: 191
