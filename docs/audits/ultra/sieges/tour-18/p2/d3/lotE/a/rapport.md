code testé : fa5fe232d1037f5317ab0ac5d5f2aff0e24c3a58
joué par : sous-agent neuf

siege: a | profil: t182-Ea | lang: id | device: phone411 | font: 100 | mode: pro
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P040 | texte: « Aplikasi memisahkan lagu menjadi 4 trek (drum, bass, vokal, sisanya). » | ecran: 2 | tenue: oui | pourquoi: la chanson est séparée (écran 6), ses 4 pistes sont là, et une fois retirée du morceau elle m'attend bien dans Suara › Remix (écrans 39, 49, 57) ; la phrase « Il t'attend dans Sons › Remix, quand tu veux » elle-même, je ne l'ai jamais vue écrite
perdu:
  - geste: #12 | ecran: 12 Papan trek | je voulais: régler le volume de chaque piste de la chanson | j'ai touché: « Buka papan trek » | attendu: des curseurs de volume à côté des pistes | obtenu: un écran pour découper, sans aucun volume ; trouvé ensuite dans Mix | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: #32 | ecran: 32 Trek audio | je voulais: retrouver la voix de ma chanson | j'ai touché: « Vokal Mikrofon » | attendu: la voix de la chanson | obtenu: la page pour s'enregistrer au micro | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #38 | ecran: 38 Remix, bas de la carte de la chanson | je voulais: retirer la chanson du morceau | j'ai touché: « Hapus dari lagu » | attendu: le trouver en haut de la carte, près de « Efek » | obtenu: tout en bas, après 5 glissements et un long texte | gestes pour m'en sortir: 5 | genre: trop de pas
ecrans-vus:
  - Remix vide (Pisahkan lagu) : 1
  - Aide « ? » du Remix : 2
  - Model pemisah dulu : 4
  - Téléchargement du modèle : 5
  - Mau diapakan “Ma chanson préférée”? : 6
  - Suara › Remix, carte de la chanson : 7
  - Papan trek : 12
  - Mix (Volume, 4 trek) : 16
  - Efek · Ma chanson préférée : 23
  - Suara › Drum, pads : 26
  - Suara › Trek audio : 32
  - Remix, chanson séparée hors du morceau : 39
  - Mix, fiche de la piste (volume, pan, effets) : 46
maladresses:
  - geste: #32 | j'ai touché « Vokal Mikrofon » en croyant ouvrir la voix de ma chanson | oui : l'onglet « Ma chanson préférée » est resté visible, revenu en 1 geste
  - geste: #41 | j'ai touché « Urungkan » pendant que j'écoutais la chanson que je venais de retirer | en partie : la chanson, ses volumes et son effet reviennent, avec « Dibatalkan: tindakan terakhir », mais l'écoute continue sans bouton Stop visible
fonctions:
  - fonction: REM-010 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #40 | pourquoi: « Dengar » est sur la carte de la chanson séparée, avec le temps qui avance ; détail : l'écoute continue quand la carte change (défaut 1)
  - fonction: REM-023 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #31 | pourquoi: « lagu » joue mon kick, mon pad de voix et la chanson ensemble ; « Putar » de la carte fait partir la chanson aussi (#8)
  - fonction: REM-024 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #23 | pourquoi: « Efek » est juste à côté de « Putar » (2 des 3 gestes ont servi à revenir de Mix) ; « Katedral besar » posé en un geste, avec sa phrase d'explication
  - fonction: REM-030 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #10 | pourquoi: haut-parleur puis casque sur la ligne « Vokal » ; couper affiche une phrase claire (#9), le casque n'en affiche aucune et les haut-parleurs des trois autres pistes restent notés actifs
  - fonction: REM-032 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #18 | pourquoi: d'abord cherché dans « Papan trek », puis trouvé dans Mix ; batterie à 39 %, voix à 97 % ; aucun chiffre à côté de ces curseurs
  - fonction: REM-045 | trouvee: seul | gestes: 6 | marche: en partie | facile: 3 | faite: 3 | preuve: #39 | pourquoi: « Hapus dari lagu » est tout en bas ; la chanson part sans un mot, et une tranche « Remix » avec l'effet reste dans Mix
creation: finie | ce que j'ai fait: chanson séparée et posée, voix en 6 phrases sur les pads 9 à 14, un kick et un pad de voix, batterie baissée et voix montée, effet « Katedral besar », puis chanson et effet retirés (mes pads de voix et mon kick sont gardés)
note-navigation: 4 | meilleur ecran: Suara › Remix, carte de la chanson (écran 7) | pire ecran: le bas de cette même carte (écran 38) | phrase: écouter, couper, mettre un effet, c'est tout de suite ; pour retirer la chanson il faut descendre tout en bas, et il reste des miettes dans Mix.
abandon: jamais
incidents-banc:
  - geste: #10 | attente: 0 | vu: deux images refusées (écrans 10 et 14), plafond d'une image pour 5 gestes
  - geste: #7 | attente: 0 | vu: le texte de l'écran dit « Potong lagu » et « Buka papan trek », l'image du même écran montre « Potong yang aku mau » et pas « Buka papan trek » ; pas compté comme défaut
  - geste: #4 | attente: 0 | vu: écart de ma part à la consigne : plusieurs gestes envoyés d'affilée, sans lire l'écran entre eux (3-4, 27-28, 29 à 31, 33-34, 36-37, 43-44, 47 à 49, 50-51, 52 à 56) ; chaque écran a été lu après coup
  - geste: #1 | attente: 0 | vu: outils utilisés hors human-act.py : lecture des consignes et de ce rapport, ouverture des images du siège (écrans 1, 7, 19, 24, 38, 45), écriture de ce rapport ; relecture de ma propre transcription (textes d'écran déjà reçus) pour vérifier les lignes `cible` et la promesse
defauts:
  - geste: #41 | ecran.vu: 42 | cible: bouton ▶ «  Putar » @ 405,372 | geste.type: touche
    attendu: « Urungkan » pendant l'écoute de la chanson retirée arrête l'écoute, ou laisse un bouton Stop sous les yeux | obtenu: la chanson continue, alors que la carte affiche « Putar » et « 0:00 / 0:40 · awal » et le bas « ▶ lagu » ; le seul « Stop » est 5 glissements plus bas (écran 56) ; sinon lancer puis arrêter « lagu »
    symptome: cache
    gravite: contourne-en-2-gestes | revu: oui: ecran 51 | banc?: non | promesse: -
  - geste: #48 | ecran.vu: 48 | cible: texte « Remix » @ 324,275 | geste.type: touche
    attendu: la chanson retirée du morceau, sa tranche et son effet partent de Mix | obtenu: une tranche vide « Remix » reste, avec l'effet « Katedral besar » dedans (écran 60) ; elle ne part qu'en choisissant « Tanpa efek » (écran 62)
    symptome: incompris
    gravite: contourne-en-4-gestes | revu: oui: ecran 59 | banc?: non | promesse: -
  - geste: #45 | ecran.vu: 45 | cible: icône (étincelles) « 3 » @ 324,778 | geste.type: touche
    attendu: le même nombre d'effets partout | obtenu: Mix affiche « 3 » sous la chanson, sa fiche dit « Efek terpasang: 1 dari 8 » (écran 46)
    symptome: incompris
    gravite: finition | revu: oui: ecran 59 | banc?: non | promesse: -
  - geste: #39 | ecran.vu: 39 | cible: texte « Hapus dari lagu » @ 141,664 | geste.type: touche
    attendu: un mot qui dit que la chanson est retirée et reste gardée dans Remix | obtenu: la carte change sans aucun message ; rien ne dit que « Urungkan » la ramène
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 57 | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 19 | cible: curseur [état « 97% », à 96 %, poignée @ 552,658] @ 308,658 | geste.type: glisse
    attendu: une valeur écrite près du curseur, comme « +0,0 » sous les tranches du même écran | obtenu: l'image ne montre aucun chiffre pour les 4 pistes de la chanson
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 4 | vu: bas | attendu: bass (écrit « bass » partout ailleurs)
