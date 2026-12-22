code testé : c297325cdb47d6d086ac7ec1a1ed394434661601
joué par : sous-agent neuf
siege: c | profil: t181-Hc | lang: pl | device: phone | font: 100 | mode: simple
mission: synthe | buts: son, regle, garde
promesse: id=P028 | texte: « Klawiatura, pady akordów i MIDI grają tylko nuty ze skali: żadnych fałszywych nut. » (seule phrase proche vue ; la phrase exacte de P028 n'a pas été vue) | ecran: 98 | tenue: non | pourquoi: par défaut le clavier joue et enregistre un E en do mineur (#20, écran 26) ; ce n'est vrai qu'après avoir allumé soi-même « Zablokuj skalę » (#98 : E, A, B éteints à l'écran 112)
perdu:
  - geste: 29 | ecran: 29, Klawiatura › Nuty | je voulais: effacer les notes choisies | j'ai touché: rangée « Duplikuj … Wyrównaj do rytmu » (glissée) | attendu: « Usuń » visible dès qu'une note est choisie | obtenu: 5 glissés sur deux rangées ; « Usuń » est tout au bout de la 2e, après « Humanizuj » | gestes pour m'en sortir: 5 | genre: introuvable
  - geste: 73 | ecran: 73, Klawiatura › Nuty | je voulais: entourer d'un cadre les notes des mesures 5 et 6 | j'ai touché: « Siatka nut: 32 nuty » (glissé, « Zaznacz » allumé) | attendu: un cadre | obtenu: la page défile ou rien ; j'ai fini par toucher les notes une à une | gestes pour m'en sortir: 5 | genre: cul-de-sac
  - geste: 86 | ecran: 87, Klawiatura › Nuty (bas de page) | je voulais: régler le son de la piste | j'ai touché: « Ustaw dźwięk ścieżki ↓ » | attendu: des réglages du son | obtenu: seulement « Zmień dźwięk » ; j'ai fini par le volume dans « Miks » (#103) | gestes pour m'en sortir: 17 | genre: cul-de-sac
ecrans-vus:
  - Accueil : 1
  - Prosty czy Pro? : 2
  - Rytm : 3
  - Klawiatura : 4
  - Dźwięk (choix du son) : 5
  - Dźwięk, catégories : 6
  - Klawiatura, vue Skala : 12
  - Aide de l'enregistrement : 15
  - Prise en cours : 17
  - Klawiatura › Nuty : 24
  - Aide générale (étiquettes) : 77
  - Nommer le son : 91
  - Petit clavier flottant : 95
  - Skala i akordy : 98
  - Miks : 103
maladresses:
  - geste: 69 | touché exprès « Wklej takt 9 » alors que la boucle a 8 mesures, puis « Cofnij » (#72) | à moitié : aucun message, la boucle est passée à 9 mesures ; « Cofnij » a tout remis d'un coup (32 notes, collage de nouveau à 9)
  - geste: 91 | quitté par retour au milieu du nom du son | oui : revenu à la liste, rien d'enregistré, rien de perdu
fonctions:
  - fonction: SYN-019 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 4 | preuve: #23 (aller), #111 (retour) | pourquoi: deux boutons côte à côte, clairs ; mais en haut de page, il a fallu remonter 2 fois pour revenir
  - fonction: SYN-067 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #62 (tout voir), #68 (+), #70 (−) | pourquoi: les 8 mesures tiennent d'un coup ; les boutons Zoom sont cachés à droite de la rangée
  - fonction: SYN-069 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #35-37 (4 à 1), #52-53 (1 à 8) | pourquoi: « Pętla − 8 taktów + » est clair ; une mesure par touche, 16 pas essayé
  - fonction: SYN-070 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #40 (Nuta 1/4), #42 (Siatka 1/8) | pourquoi: les notes prennent la longueur choisie ; il faut glisser une rangée coupée au bord, et « Siatka » est tout au bout
  - fonction: SYN-072 | trouvee: seul | gestes: 2 | marche: en partie | facile: 3 | faite: 2 | preuve: #28 (toutes), #48 (mesure), #67 (aucune), #78-79 (une à une), #80 (glissées ensemble) | pourquoi: tout marche sauf le cadre : 4 essais, la page défile ou rien (#73, #74, #75, #101)
  - fonction: SYN-075 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 3 | preuve: #54 (dupliquer), #56 et #59 (copier, coller mesure 4), #84 (coller sur une autre piste) | pourquoi: très rapide, mais on ne choisit pas la mesure où coller ; coller dans une autre partie pas essayé
creation: finie | ce que j'ai fait: une mesure de 4 notes portée à 8 mesures (32 notes) par boucle 8, dupliquer et coller, puis deux notes montées ensemble de F à G aux mesures 5 et 6 ; lecture lancée (#82)
note-navigation: 3 | meilleur ecran: Klawiatura › Nuty avec « Zobacz wszystko » (63) | pire ecran: Klawiatura › Nuty, rangées qui glissent de côté (32) | phrase: « Copier-coller, c'est rapide, mais la moitié des boutons est cachée à droite et je ne sais jamais où ça va coller. »
abandon: jamais (arrêt à 112 gestes, création finie ; le banc écrit « abandon : budget »)
incidents-banc:
  - geste: 75 | attente: 0 | vu: image refusée une fois (plafond d'une pour 5 gestes), écran lu en texte
  - geste: 112 | attente: 0 | vu: « fin » compte 110 gestes, le fichier des gestes en a 112 (dont « attends 1 ») ; mission synthe : reussie d'après le banc (même son sur les deux pistes)
  - geste: 112 | attente: 0 | vu: outils hors human-act.py : cat, ls, tail, head, sed, grep, cut sur la fiche et mon seul dossier de siège ; Read des images ; écriture de rapport.md via un brouillon dans le dossier temporaire
defauts:
  - geste: 20 | ecran.vu: 26 | cible: touche blanche E du clavier (Tonacja C, Molowa) | geste.type: touche
    attendu: clavier toujours dans la gamme, aucune fausse note possible | obtenu: le E est joué, enregistré et gardé tel quel ; « Zablokuj skalę » est éteint au départ, plus bas dans la page
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P028
  - geste: 73 | ecran.vu: 102 | cible: « Dotknij nut albo narysuj ramkę, żeby je zaznaczyć » | geste.type: glisse
    attendu: un cadre qui choisit les notes, « Zaznacz » étant allumé | obtenu: la page défile (#73, #74, #101) ou rien (#75), jamais de cadre ; mon glissé ne reste pas appuyé avant de partir, un appui tenu n'a pas pu être essayé
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 102 | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 59 | cible: bouton « 3 » (takt), puis « Wklej takt 4 » | geste.type: touche
    attendu: toucher la mesure 3 fait coller à la mesure 3 | obtenu: reste « Wklej takt 4 », touche puis appui long ; rien ne dit comment choisir la mesure
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 59 | banc?: non | promesse: -
  - geste: 69 | ecran.vu: 70 | cible: « Wklej takt 9 » | geste.type: touche
    attendu: comme « Duplikuj » (#49) : « Brak miejsca: wydłuż pętlę… », ou un mot qui prévient | obtenu: la boucle passe de 8 à 9 mesures sans un mot ; deux boutons voisins font le contraire l'un de l'autre
    symptome: incompris | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 86 | ecran.vu: 89 | cible: « Ustaw dźwięk ścieżki ↓ » | geste.type: touche
    attendu: des réglages du son | obtenu: une section avec le seul « Zmień dźwięk » ; au-dessus, un second « Ustaw dźwięk ścieżki » qui ne change rien à l'écran (#88)
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 34 | cible: « Usuń » | geste.type: glisse
    attendu: effacer à portée dès qu'une note est choisie | obtenu: dernier bouton d'une rangée qui glisse, hors de l'écran, après « Humanizuj »
    symptome: cache | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: « Melodia trance » | geste.type: touche
    attendu: le même nom partout | obtenu: la liste dit « Melodia trance », la piste et le message « Lead trance » ; les deux à la fois à l'écran 11
    symptome: texte-faux | gravite: finition | revu: oui: ecran 11 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: « Nagraj moją melodię » | geste.type: touche
    attendu: enregistrer sur la piste que je viens de choisir | obtenu: une seconde piste « Moja melodia trance » apparaît sans demander, la première reste vide
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 107 | ecran.vu: 112 | cible: « Dźwięk zachowany w ulubionych: „Mój dźwięk 1”. » | geste.type: touche
    attendu: un message qui ne gêne pas le jeu | obtenu: il couvre la moitié basse des touches du clavier et y était encore 4 gestes plus tard
    symptome: cache | gravite: finition | revu: oui: ecran 112 | banc?: temps | promesse: -
mots-faux:
  - ecran: 8 | vu: Lead trance | attendu: Melodia trance
  - ecran: 17 | vu: Start? | attendu: un simple décompte
