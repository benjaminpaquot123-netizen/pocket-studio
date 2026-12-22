code testé : 1362876e7821f4c16ae244144589d77ba8490e87
joué par : sous-agent neuf
siege: c | profil: t181-Dc | lang: hi | device: phone | font: 100 | mode: pro
mission: padlive | buts: son, stop, prise
promesse: id=P069 | texte: हिट: हर बार छूने पर आवाज़ एक बार बजती है। लूप: एक बार छूने पर ताल में शुरू, दोबारा छूने पर बंद। होल्ड: जब तक उंगली पैड पर है, बजती रहती है। | ecran: 9 | tenue: oui | pourquoi: Coup vérifié (23, 24), Boucle départ et arrêt vérifiés (4, 5, 14, 20, 25) ; Tenir : silence une fois le doigt levé (109), mais le banc ne montre pas le son pendant l'appui
promesse: id=P071 | texte: तैयार: बार पर शुरू होगा | ecran: 113 | tenue: oui | pourquoi: bouton d'enregistrement de Pad Live touché, puis un pad : le compteur « 1 बार » a démarré (114) et la prise s'est posée sur le pad C6 (117) ; je n'ai pas pu mesurer le départ exact à la mesure
perdu:
  - geste: #28 | ecran: 27, Pad Live banque C | je voulais: enregistrer au micro sur un pad vide | j'ai touché: texte « + » @ 205,443 | attendu: un choix micro / bibliothèque / pad de batterie | obtenu: seulement la bibliothèque « साउंड बदलो » | gestes pour m'en sortir: 19 (feuille avec micro trouvée au #47) | genre: introuvable
  - geste: #29 | ecran: 28, साउंड बदलो | je voulais: voir d'autres sources de son | j'ai touché: « बाकी » | attendu: une liste | obtenu: rien, ce n'est qu'un titre | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #34 | ecran: 33, bibliothèque du pad | je voulais: trouver mes pads de batterie | j'ai touché: les onglets de catégories, l'un après l'autre (34 à 39) | attendu: une catégorie « batterie du morceau » | obtenu: des familles de sons, rien de tel | gestes pour m'en sortir: 7 | genre: trop de pas
  - geste: #66 | ecran: 65, page साउंड्स | je voulais: envoyer la conga vers un pad live | j'ai touché: appui long sur Conga | attendu: un choix « vers un pad live » | obtenu: encore « साउंड बदलो » | gestes pour m'en sortir: 21 (son du kit trouvé dans Kicks au #88) | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Pad Live (banque A) : 2
  - Réglages d'un pad (Pad Live) : 6
  - Aide « ? » हिट / लूप / होल्ड : 9
  - Pad Live banque B (House) : 26
  - Pad Live banque C (Trap) : 27
  - Bibliothèque « साउंड बदलो » (depuis Pad Live) : 28
  - Menu « और » de Pad Live : 32
  - Aide « ? » de Pad Live : 41
  - Aide de « और » : 43
  - Page Live complète (cases) : 45
  - Pads en plein écran : 46
  - Feuille « पैड 16: इस पर क्या रखोगे? » : 47
  - Enregistrement au micro : 49
  - Bibliothèque « साउंड बदलो / लाइव पैड 13 के लिए » : 55
  - Page साउंड्स (pads de batterie) : 65
  - Page और : 68
  - Page मदद : 69
  - Panneau d'effets du Live : 71
  - Feuille « यह खाना खाली है। » : 74
  - Feuille d'une case pleine : 82
  - Sons du kit « किट के बाकी साउंड » : 88
  - Réglages d'un pad (page Live) : 91
  - Bandeau de prise « गाना लिखा गया » : 99
  - Mes projets : 106
  - Feuille « तुम्हारी टेक: 2 बार » : 116
maladresses:
  - geste: #29 | touché « बाकी », qui n'est qu'un titre | l'appli ne m'a rien dit
  - geste: #31 | quitté la bibliothèque au milieu d'un choix (refait au #40) | oui : « बंद करो » referme, rien de perdu
  - geste: #55 | ouvert « मेरी लाइब्रेरी » au lieu de « ऐप के साउंड », puis ✕ (#56) | oui : la croix ramène, mais les deux boutons ouvrent le même écran
  - geste: #48 | glissé pendant que la feuille du pad était ouverte | rien ne s'est passé
fonctions:
  - fonction: LIV-001 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 3 | preuve: #18, #19, #22 | pourquoi: ■ arrête tout, ▶ relance ; mais ▶ allume aussi la basse que j'avais éteinte
  - fonction: LIV-053 | trouvee: aide | gestes: 21 | marche: oui | facile: 1 | faite: 3 | preuve: #49, #51, #53 | pourquoi: la prise se pose sur le pad et tourne en boucle ; mais elle est cachée sous un appui long d'une autre page, part sans décompte et ne dit pas qu'elle est rangée
  - fonction: LIV-064 | trouvee: aide | gestes: 40 environ, avec les détours | marche: en partie | facile: 1 | faite: 2 | preuve: #88, #89, #94 | pourquoi: trouvé tard, par chance, dans la bibliothèque : Kicks puis « किट के बाकी साउंड », Snare « लगाओ » ; il se pose et joue sur le pad 13, mais rien ne dit si c'est le son de mon pad de batterie, et aucun chemin n'en porte le nom
  - fonction: LIV-065 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 4 | preuve: #7, #8, #16 | pourquoi: लूप / हिट puis longueur, tout au même endroit ; seulement 1 et 2 temps, 1, 2, 4 et 8 mesures : pas de 3 temps pour croiser les rythmes
  - fonction: LIV-067 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #11 | pourquoi: le curseur du Clap passe de 100 à 63 %, mais l'écran n'affiche aucun chiffre
  - fonction: LIV-003 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #78, #95, #97 | pourquoi: case B de la batterie enregistrée, puis arrêtée et relancée seule sans toucher au reste ; une bulle d'aide cache une partie de la case
creation: finie | ce que j'ai fait: trois boucles ensemble, kick 1 mesure, clap 2 temps, Acid 303 4 mesures (#14 à #17), puis une prise de 2 mesures posée sur un pad
note-navigation: 3 | meilleur ecran: Pad Live, où tout sonne et se règle au premier toucher | pire ecran: la bibliothèque « साउंड बदलो », la même pour tout, sans micro ni pad de batterie nommé | phrase: les boucles sont prêtes en deux minutes, mais pour enregistrer au micro ou reprendre ma batterie il faut deviner qu'une autre page existe
abandon: jamais
incidents-banc:
  - geste: #2 | attente: 10 environ | vu: « बजाने को तैयार पैड्स बन रहे हैं… », les pads sont vides avant le pack ; première ouverture
  - geste: #52 | attente: 0 | vu: ma faute de frappe, « touch 0 0 » au lieu de « touche » ; le banc a donné l'écran 52, sans effet visible
  - geste: #56 | attente: 0 | vu: BrokenPipeError de human-act.py, parce que j'ai coupé la sortie avec « head » ; refait au #91 ; sans effet sur l'appli
  - geste: #109 | attente: 0 | vu: pendant un appui long, le banc ne dit pas si le pad « होल्ड » sonne : seul l'après est visible
  - geste: #118 | attente: 0 | vu: outils hors human-act.py : ls et cat du dossier du siège et de la consigne, Read des captures du siège, filtres sed / grep / head / tail sur la sortie, écriture de ce rapport par cat ; aucun fichier hors du siège touché. Avec les filtres, je n'ai pas lu chaque écran en entier.
  - geste: #118 | attente: 0 | vu: verdict de mesures.json à la fin : mission padlive partielle, premier son en 2 gestes (visé : 1) ; de mon côté, son, stop et prise sont atteints (#4, #18, #99)
defauts:
  - geste: #22 | ecran.vu: 22 | cible: bouton ▶ @ 246,45 | geste.type: touche
    attendu: ▶ relance le morceau et seulement les pads que j'avais allumés | obtenu: la basse du pad 4 part aussi, alors que je ne l'avais jamais lancée (19), puis encore après l'avoir éteinte (20 à 22)
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 22 | banc?: non | promesse: -
  - geste: #28 | ecran.vu: 28 | cible: texte « + » @ 205,443 | geste.type: touche
    attendu: un pad vide de Pad Live propose aussi le micro, comme la feuille des pads de la page Live | obtenu: seulement la bibliothèque, au toucher comme à l'appui long ; le micro n'est que dans la feuille d'un pad de la page Live
    symptome: perdu
    gravite: contourne-en-19-gestes | revu: oui: ecran 33 | banc?: non | promesse: -
  - geste: #66 | ecran.vu: 66 | cible: pad « Conga » de la page साउंड्स | geste.type: appui-long
    attendu: un moyen nommé de mettre ce pad de batterie sur un pad live | obtenu: « साउंड बदलो » ; ni la page, ni मदद, ni la feuille du pad live n'en parlent ; les sons du kit sont rangés dans Kicks
    symptome: sans-aide
    gravite: contourne-en-22-gestes | revu: oui: ecran 69 | banc?: non | promesse: -
  - geste: #58 | ecran.vu: 58 | cible: bouton (barres de son) « ऐप के साउंड » @ 294,1182 | geste.type: touche
    attendu: « मेरी लाइब्रेरी » et « ऐप के साउंड » ouvrent deux listes différentes | obtenu: exactement le même écran (55 et 58)
    symptome: incompris
    gravite: finition | revu: oui: ecran 58 | banc?: non | promesse: -
  - geste: #47 | ecran.vu: 47 | cible: pad 16 de la page des pads en plein écran | geste.type: appui-long
    attendu: l'appui long ouvre la feuille du pad sans le jouer | obtenu: le son part aussi ; devant un public, il s'entend
    symptome: incompris
    gravite: finition | revu: oui: ecran 54 | banc?: non | promesse: -
  - geste: #49 | ecran.vu: 49 | cible: bouton (micro) « रिकॉर्ड करो » @ 478,1182 | geste.type: touche
    attendu: un décompte ou un départ à la mesure, comme « तैयार: बार पर शुरू होगा » de Pad Live | obtenu: l'enregistrement part aussitôt, pendant que la musique joue, et rien ne confirme la prise à la fin
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #11 | ecran.vu: 12 | cible: curseur « आवाज़ » des réglages du pad Clap | geste.type: glisse
    attendu: la valeur du volume s'affiche, comme pour अटैक et रिलीज़ | obtenu: aucun chiffre, ni ici ni dans les réglages de la page Live
    symptome: sans-nom
    gravite: finition | revu: oui: ecran 91 | banc?: non | promesse: -
  - geste: #53 | ecran.vu: 53 | cible: texte « Acid 303 लूप » @ 366,635 | geste.type: touche
    attendu: la longueur de chaque boucle se lit sous son nom | obtenu: quand le nom prend deux lignes (Acid 303 लूप, माइक 15:28:43), « 4 बार » est rogné
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #77 | ecran.vu: 91 | cible: texte « तुम्हारा पहला लूप चल रहा है। वहाँ आवाज़ जोड़ने के लिए किसी बिंदु पर टैप करो। » @ 333,456 | geste.type: touche
    attendu: la bulle ne couvre pas les cases ou s'en va vite | obtenu: elle cache le bas de la case B que je lance et la ligne C, du #77 au #98 au moins, sans croix visible
    symptome: cache
    gravite: finition | revu: oui: ecran 98 | banc?: non | promesse: -
  - geste: #99 | ecran.vu: 99 | cible: texte « तुम्हारे टेक के लाइव पैड ऑडियो ट्रैक “Pads live” पर हैं। » @ 260,993 | geste.type: touche
    attendu: le message donne le nom de piste que je vois | obtenu: il dit « Pads live », la piste s'appelle « लाइव पैड्स »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 100 | banc?: non | promesse: -
mots-faux:
  - ecran: 99 | vu: Pads live | attendu: लाइव पैड्स
  - ecran: 28 | vu: Stabs और hoovers | attendu: un nom en hindi, comme « पर्कशन » ou « हॉर्न » à côté
  - ecran: 86 | vu: Closed hi-hats | attendu: un nom en hindi
