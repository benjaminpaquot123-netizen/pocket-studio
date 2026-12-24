code testé : b0f115eec75472a1fd74afb7fd573e57f4a5181c
joué par : sous-agent neuf
siege: c | profil: t182-Gc | lang: pl | device: phone411 | font: 100 | mode: simple
mission: voix | buts: prise, ecoute, garde
promesse: id=P052 | texte: « Załóż słuchawki (najlepiej przewodowe): inaczej muzyka nagra się razem z twoim głosem. » | ecran: 14 | tenue: pas vue | pourquoi: je n'ai pas rencontré la phrase du brief ; « Mój głos » en dit une proche, et là, enregistrer par-dessus le morceau a marché (écrans 14 à 17)
perdu:
  - geste: 9 | ecran: 9, Mój utwór | je voulais: trouver où enregistrer ma voix | j'ai touché: rien, trois glissades dans la liste des parties (#9 à #11) | attendu: un bouton micro ou « voix » | obtenu: rien sur la voix, il est dans « Więcej » | gestes pour m'en sortir: 5 | genre: introuvable
  - geste: 19 | ecran: 19, Mój głos | je voulais: mettre la prise sur le refrain | j'ai touché: rang « Przenieś na początek » | attendu: « Gdzie gra » propose le refrain | obtenu: il propose « Część B · Zwrotka », la partie affichée avait suivi la lecture | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: 78 | ecran: 79, Mój głos | je voulais: ajouter ma voix au dernier refrain | j'ai touché: « Zatrzymaj i zachowaj » | attendu: la voix chante dans tous les refrains | obtenu: elle ne chante plus que dans le dernier (vu à l'écran 85) | gestes pour m'en sortir: 13 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Prosty czy Pro? : 2
  - Assistant, styles : 3
  - Mój utwór : 8
  - Więcej : 13
  - Mój głos : 14
  - Enregistrement en cours : 15
  - Liste « Część do edycji » : 21
  - Efekty · Wokal : 37
  - Menu ⋮ de la piste : 42
  - Zmień nazwę : 43
  - Zgłoś błąd : 49
  - Co gra : 58
  - Panneau « Część 14 · G · Refren 2 » : 66
  - Ustawienia : 112
maladresses:
  - geste: 48 | mauvais bouton : « Zgłoś błąd » à la place de « Nagraj mój głos », juste au-dessus | oui, la croix ferme et rien n'est perdu
  - geste: 75 | retour en plein décompte d'enregistrement | en partie : l'enregistrement a continué et rien n'est perdu, mais le menu ne dit pas que le micro tourne
  - geste: 88 | glissé trop haut, parti de l'en-tête « Część: G · Refren 2 » | rien ne bouge, sans gravité
fonctions:
  - fonction: SYN-107 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 5 | preuve: #36 | pourquoi: « Efekty tej ścieżki » se comprend ; « Wielka katedra » a une phrase claire et un réglage « Przestrzeń »
  - fonction: SYN-108 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 5 | preuve: #45 | pourquoi: ⋮ puis « Zmień nazwę », « Głos refren » s'affiche ; couleur vue dans le menu, pas essayée
  - fonction: SYN-115 | trouvee: seul | gestes: 6 | marche: oui | facile: 3 | faite: 3 | preuve: #22 | pourquoi: il faut d'abord changer la partie affichée, et une seule partie se choisit ; mesure « 1 » et début de partie étaient déjà bons, pas touchés
  - fonction: SYN-117 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 3 | preuve: #26 | pourquoi: « raz na część » s'allume au toucher, mais aucun choix n'était allumé avant ; « co N taktów » pas essayé
  - fonction: SYN-118 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #33 | pourquoi: « ▶ Od mojego nagrania » lance le morceau à l'endroit de ma voix
  - fonction: SYN-119 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #31 | pourquoi: trois curseurs avec leur valeur, mais tout en bas de l'écran et « Fade-in » / « Fade-out » en anglais
creation: finie | ce que j'ai fait: voix aux seuls refrains (écran 108), volume 53 % et 58 %, entrée en douceur 1,41 s et 1,37 s, effet « Wielka katedra » ; il a fallu une deuxième piste pour le dernier refrain, où je n'ai pas réglé la sortie en douceur
note-navigation: 3 | meilleur ecran: Co gra (« Kto gra gdzie ») | pire ecran: Mój głos | phrase: Tout est là, mais l'écran est très long, et il ne dit pas dans quels refrains ma voix chante vraiment.
abandon: jamais
incidents-banc:
  - geste: 17 | attente: 0 | vu: image refusée (quota d'une image pour 5 gestes), lu en texte
  - geste: 77 | attente: 0 | vu: mon erreur, pas celle du banc : #77 (attends 12) et #78 (« Zatrzymaj i zachowaj ») envoyés ensemble, écran 78 lu après coup
  - geste: 112 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes (relus après « fin »), lecture des images ; cat, ls, sed et grep dans mon dossier de siège, dont une ligne du journal pendant le jeu (#101) et le journal et mesures.json après « fin » ; écriture de rapport.md
defauts:
  - geste: 78 | ecran.vu: 85 | cible: Zatrzymaj i zachowaj | geste.type: touche
    attendu: la prise faite sur « Część G · Refren 2 » s'ajoute à celle du refrain C | obtenu: « Kto gra gdzie » ne montre plus Głos refren qu'en 14, 15, 16 ; il a disparu de 2, 3, 4 et 8, 9, 10 sans aucun message ; rechoisir « Nagranie 1 » le remet sur C (écran 92) : une seule prise joue par piste, et rien ne le dit
    symptome: perdu
    gravite: contourne-en-13-gestes | revu: non | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 58 | cible: Część C · Refren | geste.type: touche
    attendu: la voix chante dans tous les refrains nommés « C · Refren » | obtenu: elle manque au dernier : la liste l'appelle « C · Refren 8 taktów », mais ses morceaux et son panneau disent « G · Refren 2 » ; « Mój głos » ne prévient pas et ne laisse pas choisir deux parties
    symptome: texte-faux
    gravite: contourne-en-11-gestes | revu: oui: ecran 66 | banc?: non | promesse: -
  - geste: 75 | ecran.vu: 76 | cible: Zatrzymaj i zachowaj | geste.type: retour
    attendu: l'appli demande quoi faire de la prise, ou montre partout qu'elle enregistre | obtenu: menu « Więcej » sans un mot sur l'enregistrement ; de retour dans « Mój głos », il tourne toujours (« Nagrywanie: 2,6 s »)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: Część B · Zwrotka | geste.type: glisse
    attendu: « Gdzie gra » propose toutes les parties, dont le refrain | obtenu: seulement la partie affichée, qui a changé toute seule pendant la lecture ; il faut passer par « Część: … ▾ » en haut
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 62 | banc?: non | promesse: -
  - geste: 25 | ecran.vu: 26 | cible: Gra | geste.type: glisse
    attendu: le choix en cours est allumé | obtenu: aucun des choix (raz na część, co takt, co 2/4/8/16 takty) n'est allumé après avoir choisi la partie C : on ne sait pas ce que fait la prise
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 17 | cible: 2. C · Refren / 3. C · Refren / 4. C · Refren | geste.type: glisse
    attendu: un nom par refrain | obtenu: trois choix de suite au même nom, ce sont les trois morceaux d'un seul refrain ; rien ne les distingue
    symptome: incompris
    gravite: finition | revu: oui: ecran 73 | banc?: non | promesse: -
  - geste: 86 | ecran.vu: 87 | cible: Wskazówka: zmierz raz opóźnienie (Więcej › Opóźnienie), żeby nagrania trafiały równo w rytm. | geste.type: touche
    attendu: une entrée « Opóźnienie » dans « Więcej » | obtenu: il n'y en a pas en mode Prosty ; je n'ai regardé que le haut de « Ustawienia »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 111 | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 14 | cible: Utwór gra: dotknij siatki, a ta część zostanie pod palcami, w pętli. | geste.type: touche
    attendu: un conseil qui parle de cet écran | obtenu: il n'y a pas de grille dans « Mój głos »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 34 | banc?: non | promesse: -
mots-faux:
  - ecran: 15 | vu: na pierwszą ćwierćnutę | attendu: na raz (na pierwsze uderzenie)
  - ecran: 4 | vu: werbel poza ćwierćnutą | attendu: werbel poza głównym uderzeniem
  - ecran: 28 | vu: Fade-in / Fade-out | attendu: Narastanie / Wyciszenie
  - ecran: 37 | vu: Low cut na 120 Hz | attendu: Filtr dolnozaporowy 120 Hz
