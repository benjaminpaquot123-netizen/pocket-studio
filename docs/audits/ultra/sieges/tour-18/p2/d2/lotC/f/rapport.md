code testé : bbd5cf7f7017902196c2c5eea5ebde71aae3ffd2
joué par : sous-agent neuf
siege: f | profil: t182-Cf | lang: de | device: phone360 | font: 100 | mode: pro
mission: pistes-separees | buts: fichiers, format, duree
promesse: id=P095 | texte: « Ein Ziel pro Projekt, dasselbe in Mix und beim Teilen. » | ecran: 20 | tenue: oui | pourquoi: Club choisi dans Mix (#24) était déjà choisi au partage (écran 48) ; Streaming choisi au partage (#74) est passé dans Mix (écran 77). L'arrêt avant écrasement n'est pas prouvé : l'écran 70 dit « leiser als das Ziel », sans dire pourquoi (chiffres du banc)
promesse: id=P096 | texte: « Laut wie im Club (−7,5 LUFS), gemessen an der lautesten Stelle. Dein Stil klingt schon so laut: hier zielen Club und Auto auf dieselbe Lautheit. » | ecran: 66 | tenue: pas vue | pourquoi: pour ce style, la phrase de Club est une autre ; « steigt oder sinkt sanft… ohne den Klang zu zerdrücken » n'apparaît que sous Auto (écran 65)
perdu:
  - geste: 8 | ecran: 8 Mix | je voulais: le volume général et l'effet sur tout le morceau | j'ai touché: rien (défilement) | attendu: la sortie générale près des faders | obtenu: toutes les courbes de toutes les pistes d'abord ; « MASTER-AUSGANG » à l'écran 19 | gestes pour m'en sortir: 11 | genre: trop de pas
  - geste: 31 | ecran: 31 Mix, Pro-Master | je voulais: poser la chaîne de master | j'ai touché: bouton « Pro-Kette einsetzen (Einstellungen in „Effekte“) » @ 270,628 | attendu: un message ou un changement visible | obtenu: écran identique ; il faut remonter pour lire « vorhanden » | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Mix, faders : 8
  - Mix, MASTER-AUSGANG : 19
  - Aide Ziel-Lautheit : 20
  - Mix, Pro-Master : 31
  - Mix, Effekte et Spektrumanalyse : 44
  - Partage : 48
  - Mix, WEITERE DATEIEN : 53
  - Struktur : 59
  - Mix, résultat du fichier : 70
maladresses:
  - geste: 45 | j'ai touché ✕ sur « 4. Stereobreite » : l'effet est parti sans question | aidé : « Rückgängig » (#46) l'a remis
  - geste: 58 | je suis parti dans Struktur pendant la création des fichiers | aidé à moitié : elle a continué, mais rien ne le disait là-bas
fonctions:
  - fonction: MOR-126 | trouvee: seul | gestes: 12 | marche: oui | facile: 3 | faite: 5 | preuve: #21 | pourquoi: −1,0 → −4,0 dB puis annulé (#22) ; 11 défilements pour y arriver
  - fonction: MOR-128 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #39 | pourquoi: liste d'effets avec marche, ordre, retrait et parties ; réglages sous le bas de l'écran ; son non jugé
  - fonction: MOR-129 | trouvee: seul | gestes: 3 | marche: pas jugé | facile: 3 | faite: - | preuve: #43 | pourquoi: s'allume tout en bas des effets, reste vide pendant que le morceau joue (banc?: son) ; spectre d'un son seul pas cherché
  - fonction: MOR-130 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #23 | pourquoi: choix Club repris en tête et au partage ; atteinte de la cible non jugeable (banc?: son)
  - fonction: MOR-131 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #28 | pourquoi: Details (#24) donne LUFS et dBTP ; plafond −0,3 puis retour à −1,0 (#29) ; valeurs du banc non jugées
  - fonction: MOR-136 | trouvee: seul | gestes: 5 | marche: en partie | facile: 4 | faite: 4 | preuve: #35 | pourquoi: A/B et « Gleich laut » marchent et s'expliquent ; importer une référence ouvre le choix de fichier, vide au banc (#36) : changer et retirer non jugés (banc?: fichier)
creation: finie | ce que j'ai fait: un acid techno de 5:06 créé depuis un modèle, cible Club, chaîne de master, 3 WAV par piste (drums, acid-303, riser) et un WAV du morceau entier, tous annoncés « Gespeichert » (écrans 63 et 70). ATTENTION : mesures.json dit « resultat: non, aucun fichier audio exporté ; manque fichiers, format, même durée, une par piste ». Pour les 3 buts le verdict du banc est donc non ; à l'écran j'ai vu les fichiers et le format, jamais la durée de chaque piste
note-navigation: 3 | meilleur ecran: 63 (dit ce qui est enregistré, où, et propose de partager) | pire ecran: 8 à 18 (la sortie générale est trop loin) | phrase: Tout y est et tout s'explique, mais le Mix est un très long rouleau.
abandon: jamais
incidents-banc:
  - geste: 78 | attente: 0 | vu: verdict de fin « aucun fichier audio exporté » alors que les écrans 63 et 70 annoncent 4 WAV enregistrés ; cause non connue de moi
  - geste: 13 et 14 | attente: 0 | vu: erreur du testeur : deux défilements envoyés d'un coup, écran 14 non lu avant le suivant
  - geste: 36 | attente: 0 | vu: aucun fichier proposé pour la référence
  - geste: 44 | attente: 2 | vu: spectre toujours vide, le morceau joue
  - geste: 78 | attente: 0 | vu: outils hors human-act.py : cat de la fiche et des consignes, ls/cat/grep dans mon dossier de siège (dont journal.txt, mesures.json et les textes d'écran, relus après « fin » pour les numéros), Read de 5 images du siège, écriture de rapport.md
defauts:
  - geste: 31 | ecran.vu: 32 | cible: bouton « Pro-Kette einsetzen (Einstellungen in „Effekte“) » @ 270,628 | geste.type: touche
    attendu: l'appli dit que la chaîne est posée | obtenu: aucun message, écran identique ; « vorhanden » se lit plus haut, hors de l'écran
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 33 | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 19 | cible: titre « MASTER-AUSGANG » @ 185,213 | geste.type: glisse
    attendu: la sortie générale à portée depuis les faders | obtenu: 11 défilements à travers toutes les courbes, sans raccourci vu
    symptome: perdu | gravite: contourne-en-11-gestes | revu: non | banc?: non | promesse: -
  - geste: 69 | ecran.vu: 70 | cible: texte « Fertig, aber leiser als das Ziel (−3,1 LU) » @ 242,494 | geste.type: touche
    attendu: pourquoi le fichier est moins fort que Club, et quoi faire | obtenu: l'écart est donné quatre fois, jamais la raison ; le « ? » (écran 71) explique LUFS, pas LU ni l'écart (geste réel : attends 20)
    symptome: sans-aide | gravite: finition | revu: oui: ecran 73 | banc?: son | promesse: P095
  - geste: 73 | ecran.vu: 74 | cible: texte « Lautstärke: −7,5, laut, wie Clubmusik » @ 167,518 | geste.type: touche
    attendu: le volume réel, ou le mot « Ziel » | obtenu: la cible est présentée comme le volume, alors que le fichier venait d'être mesuré à −10,6 (écran 70) et l'écoute à −13,0 (écran 51)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 51 | banc?: son | promesse: P095
  - geste: 74 | ecran.vu: 75 | cible: bouton « Streaming » @ 240,732 | geste.type: touche
    attendu: voir mon choix allumé | obtenu: le texte au-dessus s'allonge et la rangée « Ziel-Lautheit » n'est plus dans l'écran lu ; pas d'image prise
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 43 | ecran.vu: 44 | cible: texte « Bässe  ·  Mitten  ·  Höhen » @ 270,834 | geste.type: touche
    attendu: chaque mot sous sa zone du dessin | obtenu: les trois mots groupés à gauche, on ne sait pas où finit une zone
    symptome: incompris | gravite: finition | revu: oui: ecran 45 | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 59 | cible: onglet (ligne brisée et points) « Struktur » @ 49,1050 | geste.type: touche
    attendu: un signe que la création des fichiers continue | obtenu: aucun ; il faut revenir dans Mix pour voir 31 %
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 49 | vu: « Streaming : » et « Club : » | attendu: « Streaming: » et « Club: » (pas d'espace en allemand)
