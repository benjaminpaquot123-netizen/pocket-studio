code testé : fa5fe232d1037f5317ab0ac5d5f2aff0e24c3a58
joué par : sous-agent neuf

siege: d | profil: t182-Ed | lang: fr | device: phone | font: 100 | mode: pro
mission: exports | buts: spotify (banc : manqué, crête −0,4 dBTP pour −1 au plus ; niveau −14,1 LUFS bon), club (non cité comme manquant par le banc), retrouve (non cité comme manquant ; les deux fichiers vus dans « Mes fichiers » #57)
promesse: id=P099 | texte: Comment le fichier est fabriqué : fréquence et bits (48 kHz, 24 bits suffit presque toujours), la partie exportée, les fondus et silences au début et à la fin, et les infos (artiste, pochette). | ecran: 18 | tenue: non | pourquoi: tous les réglages annoncés sont là (#20-23), mais « Silence de fin 2 s » n'a rien changé au fichier : 10 s et 2899,2 Ko avec (#88) comme sans (#97) ; fondu de début et « Couper les silences » vus, pas essayés
perdu:
  - geste: 9 | ecran: 9 Partager (« Prêt à partager ? ») | je voulais: régler le fondu et sortir la boucle | j'ai touché: icône (trois points reliés) « Partager » | attendu: tous les choix du fichier, ou un renvoi qui les nomme | obtenu: volume et format seulement ; le renvoi « Enregistrer autrement Piste par piste, MIDI, FLAC… dans Mix » ne parle ni de boucle ni de fondu | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: 48 | ecran: 48 Mix, Enregistrer autrement | je voulais: savoir quelle partie sort en boucle | j'ai touché: bouton « La partie en boucle » | attendu: le nom de la partie (« Drop 2 ») | obtenu: « La partie en cours, jouée sur 8 mesures. », sans nom ; j'ai allumé Boucler pour être sûr | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 35 | ecran: 35 Mix, fichier créé | je voulais: partager le fichier tout juste fini | j'ai touché: rien, le bouton « Partager » n'y était pas | attendu: « Partager » sous le fichier | obtenu: « Le morceau a changé depuis cet export… » alors que je n'avais touché qu'à Boucler | gestes pour m'en sortir: 2 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Nouveau morceau : 2
  - Autres façons de commencer, liste des styles : 3-6
  - Simple ou Pro ? : 7
  - Structure / Ligne du temps : 8
  - Feuille Partager « Prêt à partager ? » : 9
  - Mix, Enregistrer autrement : 12
  - Avancé : 16
  - Aide « ? » de Fichier final : 18
  - Fichier final ouvert : 20
  - Export en cours : 27
  - Partage du téléphone : 39
  - Mes fichiers : 57
maladresses:
  - geste: 28 | j'annule l'export en plein milieu | aidé à moitié : arrêt net et réglages gardés, mais aucun mot « annulé »
  - geste: 31 | je quitte Mix pour Structure pendant l'export | aidé à moitié : l'export continue et rien n'est perdu, mais rien ne le montre dans Structure
  - geste: 50 | je laisse le fondu long de 8 s réglé pour le morceau en passant à une boucle d'environ 11 s | pas aidé : aucun avertissement, je l'ai vu seul et remis sur Aucun (#51)
fonctions:
  - fonction: REM-117 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #35 | pourquoi: bouton clair, avancement affiché, nom et dossier du fichier donnés à la fin
  - fonction: REM-118 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 3 | preuve: #54 | pourquoi: morceau entier et boucle de 8 puis 4 mesures sortis ; la partie en boucle n'est pas nommée ; « Une partie » et « Une sélection » réglées à l'écran (#20-23) mais pas exportées
  - fonction: REM-119 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #45 | pourquoi: M4A et WAV côte à côte avec une phrase simple ; les deux ont donné un fichier
  - fonction: REM-120 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 3 | preuve: #97 | pourquoi: fondu long choisi et fichier créé (résultat non écoutable ici) ; « Silence de fin 2 s » sans aucun effet sur la durée ni la taille ; fondu de début et « Couper les silences » pas essayés
  - fonction: REM-125 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #28 | pourquoi: arrêt immédiat, réglages gardés, pas de fichier de plus dans « Mes fichiers » (#57) ; l'appli ne dit pas que c'est annulé
  - fonction: REM-126 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #40 | pourquoi: les deux fichiers partent vers Drive (#40, #56) ; mais allumer ou éteindre Boucler fait disparaître le bouton
creation: finie | ce que j'ai fait: morceau jump up entier en M4A streaming avec fondu long de 8 s, et boucle seule du Drop 2, 8 mesures, en WAV club ; les deux créés et partagés
note-navigation: 4 | meilleur ecran: Mix, « Enregistrer autrement » (tout sur une page, bouton qui dit « Créer le fichier de 8 mesures ») | pire ecran: la feuille « Partager » (ne dit pas où sont la boucle et le fondu) | phrase: Je sors mes deux fichiers vite, mais l'appli me dit que mon morceau a changé alors que non.
abandon: jamais
incidents-banc:
  - geste: 10 | attente: 0 | vu: glissement sans effet, parti de la zone fixe du bas ; faute du testeur, pas du banc
  - geste: 10 | attente: 0 | vu: faute du testeur : deux commandes dans le même message (un glissement puis une image) ; l'image n'a rien changé à la partie
  - geste: 97 | attente: 0 | vu: faute du testeur : « fin » et la relecture de rapport.md dans le même message ; sans effet, la partie était finie
  - geste: 78 | attente: 0 | vu: j'ai d'abord cru la taille identique sans avoir noté celle du premier fichier ; comparaison refaite proprement sur 4 mesures (#88 et #97), seule preuve retenue
defauts:
  - geste: 66 | ecran.vu: 66 | cible: bouton (flèches en boucle) [état « désactivé »] | geste.type: touche
    attendu: Boucler ne règle que l'écoute : le fichier reste à jour et « Partager » reste là | obtenu: « Le morceau a changé depuis cet export : exporte à nouveau pour envoyer la nouvelle version. » et « Partager » disparaît ; remettre Boucler comme avant fait tout revenir (#37)
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: oui: ecran 35 | banc?: non | promesse: -
  - geste: 92 | ecran.vu: 97 | cible: bouton « Silence de fin 2 s » | geste.type: touche
    attendu: 2 s de plus à la fin, ou une phrase qui dit pourquoi il n'y en a pas | obtenu: même durée (10 s) et même taille (2899,2 Ko) avec (#88) et sans (#97) ; peut-être que la queue de son compte déjà comme silence, l'écran n'en dit rien
    symptome: rien | gravite: finition | revu: oui: ecran 76 (boucle de 8 mesures, 15 s avec comme sans) | banc?: son | promesse: P099
  - geste: 28 | ecran.vu: 28 | cible: bouton « Annuler » | geste.type: touche
    attendu: un mot « Export annulé » | obtenu: l'avancement disparaît sans rien dire ; la 2e fois, l'ancienne ligne « Sauvegardé dans … » reste sous le bouton et laisse croire que l'export annulé est sauvé (#69)
    symptome: incompris | gravite: finition | revu: oui: ecran 68 | banc?: non | promesse: -
  - geste: 53 | ecran.vu: 54 | cible: bouton « Créer le fichier de 8 mesures » | geste.type: touche
    attendu: environ 11 s (8 mesures à 174 BPM), prêt à tourner en boucle | obtenu: « Durée : 15 s » ; pour 4 mesures (environ 5,5 s) : 10 s ; donc 4 s et plus après la boucle, sans explication
    symptome: incompris | gravite: finition | revu: oui: ecran 86 | banc?: son | promesse: -
  - geste: 59 | ecran.vu: 59 | cible: ▶ de la boucle dans « Mes fichiers » | geste.type: touche
    attendu: entendre le fichier | obtenu: « L'écoute n'a pas pu démarrer. », pareil pour le M4A (#60) et musique arrêtée (#63-64)
    symptome: rien | gravite: finition | revu: oui: ecran 64 | banc?: son | promesse: -
  - geste: 50 | ecran.vu: 50 | cible: bouton « Long (8 s) » [sélectionné] | geste.type: touche
    attendu: un avertissement, ou le fondu remis à Aucun, quand on passe à la boucle | obtenu: le fondu de 8 s reste choisi pour une boucle d'environ 11 s, sans un mot
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 48 | vu: La partie en cours | attendu: le nom de la partie (« Drop 2 »)
  - ecran: 21 | vu: Partie 1 | attendu: le nom donné ailleurs (« Drop », « Montée »…)
