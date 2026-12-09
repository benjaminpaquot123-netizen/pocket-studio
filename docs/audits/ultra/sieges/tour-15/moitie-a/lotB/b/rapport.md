code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: b | profil: t15-Bb-ado-indien-niveau1 | lang: hi | device: phone | font: 100 | mode: simple
mission: voix | buts: prise, ecoute, garde
promesse: id=P007 | texte: अपनी आवाज़ या गिटार रिकॉर्ड करो माइक तुम्हारे संगीत के ऊपर, बिल्कुल ताल में रिकॉर्ड करता है। | ecran: 3 | tenue: oui | pourquoi: depuis le morceau Trap, micro choisi, la prise démarre sur la 1re temps après le décompte et se cale sur les mesures (écran 11-16, « टेक 1 · 19.0 सेकंड » de la mesure 1 à 12)
promesse: id=P052 | texte: हेडफ़ोन लगाओ (हो सके तो वायर वाले): वरना म्यूज़िक भी तुम्हारी आवाज़ के साथ रिकॉर्ड हो जाएगा। | ecran: 10 | tenue: oui | pourquoi: l'avis écouteurs est affiché pendant et avant la prise, et la prise se fait bien par-dessus le morceau qui joue
promesse: id=P111 | texte: काउंट-इन: 1… टेक पहली बीट पर शुरू होगा | ecran: 10 | tenue: oui | pourquoi: le décompte d'une mesure est annoncé et la prise part après ; pas vu de « Prêt ? » ni la suite 2-3-4 (le banc n'avance que d'un geste à la fois)
hesitations:
  - ecran: 8 | cherchais: où enregistrer ma voix dans le morceau | regarde: le rond rouge seul en haut (sans mot), trouvé en devinant sur l'image
  - ecran: 13 | cherchais: si ma voix s'enregistrait encore après Retour | regarde: la liste des pistes, rien n'indique la prise en cours sauf le rond du haut ; il a fallu rouvrir « ऑडियो 1 »
  - ecran: 19 | cherchais: laquelle est ma voix | regarde: « वोकल्स » (du style) et « ऑडियो 1 » (la mienne) : j'ai deviné que c'était « ऑडियो 1 »
abandon: jamais
incidents-banc:
defauts:
  - geste: 12 | ecran.vu: 13 | cible: bouton « ऑडियो 1 ट्रैक खोलें » › | geste.type: retour
    attendu: un retour en plein enregistrement dit que la prise continue (ou demande si on arrête) | obtenu: on revient à la liste des pistes sans aucun message ; la prise tourne toujours en cachette (vue à l'écran 14 : « रिकॉर्डिंग: 18.6 s »)
    symptome: sans-aide | gravite: finition | revu: oui: ecran 14 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: texte « गाना चल रहा है: ग्रिड पर टैप करो, ये पार्ट लूप में तुम्हारी उँगलियों के नीचे रहेगा। » | geste.type: touche
    attendu: sur la page « मेरी आवाज़ » un conseil qui parle de la voix | obtenu: le texte dit de toucher une grille qui n'existe pas sur cet écran, et il passe par-dessus l'avis écouteurs (« हेडफ़ोन लगाओ… » [coupé])
    symptome: texte-faux | gravite: finition | revu: oui: ecran 25 | banc?: non | promesse: P052
  - geste: 20 | ecran.vu: 21 | cible: icône (flèches en boucle) « इंट्रो लूप में बार 2/8 » ▾ | geste.type: touche
    attendu: après « रोको » sur « अकेला सुनो », le morceau entier reprend (ou tout s'arrête) | obtenu: le solo s'arrête mais l'intro continue en boucle, le morceau ne reprend pas comme avant
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 28 | cible: bouton « ? » [coupé] @ 440,321 | geste.type: touche
    attendu: l'aide de la piste s'ouvre | obtenu: rien ; le « ? » est à moitié caché sous l'en-tête fixe, il marche seulement après avoir remonté la page (écran 30)
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 30 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: bouton « ऑडियो 1 ट्रैक खोलें » › | geste.type: touche
    attendu: ma piste de voix porte un nom de voix (« मेरी आवाज़ », comme le titre de sa page) | obtenu: elle s'appelle « ऑडियो 1 » juste sous une piste « वोकल्स » qui n'est pas la mienne : un débutant ne sait pas laquelle est sa voix
    symptome: sans-nom | gravite: finition | revu: oui: ecran 23 | banc?: non | promesse: P007
mots-faux:
  - ecran: 10 | vu: टेक | attendu: रिकॉर्डिंग
  - ecran: 9 | vu: काउंट-इन | attendu: गिनती (उल्टी गिनती)
  - ecran: 13 | vu: ट्रैक खोलें | attendu: ट्रैक खोलो (le reste de l'appli tutoie)
