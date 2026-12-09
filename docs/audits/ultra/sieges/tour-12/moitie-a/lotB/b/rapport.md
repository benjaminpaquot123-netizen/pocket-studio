code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: b | profil: t12-Bb ado-indien-voix-sur-instru | lang: hi | device: phone | font: 100 | mode: simple
mission: voix | buts: prise (oui, écran 14 : « टेक 1 · 8.2 सेकंड ») ; ecoute (oui côté écran, écran 33 : « ऑडियो 1 » allumé « ऑन » dans मिक्स pendant que le morceau joue ; le banc ne dit pas si la voix s'entend, banc?: son) ; garde (oui, écran 17 : après Retour, « ऑडियो 1 ट्रैक खोलें » dans मेरे ट्रैक्स ; écran 27 : टेक 1 et टेक 2 toujours là)
promesse: id=P007 | texte: « माइक: तुम्हारी आवाज़, गिटार, कोई वाद्य » + « तुम्हारा टेक गाने में अपनी जगह बैठता है » | ecran: 10 | tenue: oui | pourquoi: le micro enregistre pendant que le morceau joue (écran 12 « रिकॉर्डिंग: 7.8 s ») et la prise reste dans le morceau ; le « pile en rythme » ne se juge pas ici (banc?: micro)
promesse: id=P052 | texte: « हेडफ़ोन लगाओ (हो सके तो वायर वाले): वरना म्यूज़िक भी तुम्हारी आवाज़ के साथ रिकॉर्ड हो जाएगा। » | ecran: 11 | tenue: oui | pourquoi: le conseil écouteurs s'affiche pendant et avant chaque prise, par-dessus le morceau qui joue
promesse: id=P111 | texte: « काउंट-इन: 2… टेक पहली बीट पर शुरू होगा » / « काउंट-इन: 1 बार » | ecran: 11 | tenue: oui | pourquoi: le décompte s'affiche avant le départ, puis « रिकॉर्डिंग » commence ; réglage « काउंट-इन: 1 बार » visible dès le choix (écran 10)
hesitations:
  - ecran: 9 | cherchais: où enregistrer ma voix | regarde: le rond rouge ● en haut (deviné, aucun mot ; image regardée), il ouvre bien « क्या रिकॉर्ड करना है? »
  - ecran: 13 | cherchais: ma prise après « रोको और रखो » | regarde: elle n'apparaît qu'en faisant défiler (écran 14 « टेक 1 · 8.2 सेकंड »), cachée sous le guide
  - ecran: 18 | cherchais: entendre seulement ma voix | regarde: « अकेला सुनो » sur ऑडियो 1 passe en boucle sur मुखड़ा (बार 1/8), je ne sais pas si ma prise (faite depuis l'intro) est dans cette boucle
abandon: jamais
incidents-banc:
  - geste: 8 | attente: 0 | vu: écran 8 vide (« Son : rien ne joue » seul) après « सुझाए गए चुनावों के साथ अभी बनाओ » ; `attends 5` a rendu l'écran du morceau
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read de ma fiche, Read des 3 images de mon siège et du rapport, Write du rapport (aucun autre)
defauts:
  - geste: 19 | ecran.vu: 19 | cible: icône ↶ « पूर्ववत करो » @ 72,1062 | geste.type: touche
    attendu: maladresse 1 (mauvais bouton) : si « पूर्ववत » efface ma prise, le message le dit clairement (ma voix / टेक 1)
    obtenu: toute ma prise disparaît (écran 20 : plus de टेक, bouton « रिकॉर्ड करो »), le message dit seulement « पूर्ववत: ऑडियो ट्रैक » ; « फिर से करो » la rend (écran 21), donc l'appli aide à s'en sortir si on devine ↷
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 24 | cible: icône ← «  मेरा गाना » (Retour système pendant « रिकॉर्डिंग: 5.4 s ») | geste.type: retour
    attendu: maladresse 2 (retour au mauvais moment) : l'appli prévient qu'un enregistrement est en cours, ou l'arrête et garde la prise
    obtenu: on revient à मेरे ट्रैक्स sans aucun mot ; l'enregistrement continue en cachette (seul le rond rouge en haut a un anneau, image écran 24) ; en rouvrant ऑडियो 1 (écran 25) « रिकॉर्डिंग: 9.2 s » tourne encore ; « रोको और रखो » garde bien la prise (écran 27 टेक 2)
    symptome: cache | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P007
  - geste: 11 | ecran.vu: 11 | cible: texte « गाना चल रहा है: ग्रिड पर टैप करो, ये पार्ट लूप में तुम्हारी उँगलियों के नीचे रहेगा। » | geste.type: touche
    attendu: sur l'écran मेरी आवाज़ (voix), une aide qui parle du micro
    obtenu: la phrase parle d'une grille à toucher alors qu'il n'y a aucune grille sur cet écran (revu écrans 15, 22, 25, 30)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 22 | banc?: non | promesse: -
  - geste: 6 | ecran.vu: 6 | cible: texte « सच में Trap जैसा लगे, इसके लिए: Roland TR-808, Trap, Sélection Trap, Voix : ad-libs rap (6.6 MB)। … » | geste.type: touche
    attendu: noms des packs en hindi (ou neutres)
    obtenu: du français au milieu du hindi : « Sélection Trap », « Voix : ad-libs rap » (revu écran 7)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 7 | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 20 | cible: texte « टिप: एक बार Latency नापो (और › Latency) ताकि तुम्हारे टेक ठीक बीट पर बैठें। » | geste.type: touche
    attendu: mot hindi (लेटेंसी / देरी) ou expliqué
    obtenu: « Latency » laissé en anglais, deux fois, mot inconnu pour un débutant
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 32 | cible: texte « Acid 303 » @ 216,480 | geste.type: touche
    attendu: les mêmes pistes que dans मेरे ट्रैक्स (ड्रम्स, छोटे कॉर्ड्स, मेलोडी, राइज़र, वोकल्स, ऑडियो 1)
    obtenu: le मिक्स montre en plus une piste « Acid 303 » qu'on ne voit nulle part dans मेरे ट्रैक्स (écran 17), dans un morceau Trap : je ne sais pas ce que c'est
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 6 | vu: Sélection Trap | attendu: Trap सिलेक्शन
  - ecran: 6 | vu: Voix : ad-libs rap | attendu: आवाज़ें: रैप ऐड-लिब्स
  - ecran: 20 | vu: Latency | attendu: लेटेंसी (देरी)
