code testé : eb427df5b6a8c252325b72b383bf361c16dab83d
joué par : sous-agent neuf

siege: a | profil: t181-Aa | lang: nl | device: phone411 | font: 130 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P020 | texte: phrase du brief, pas rencontrée telle quelle à l'écran ; vu « ↶ Ongedaan maken », « ↷ Opnieuw », « Spoor verwijderen (kan ongedaan worden gemaakt) » | ecran: 34 | tenue: oui | pourquoi: suppression, son puis volume défaits un par un (#33-35), volume revenu à « Normaal » (écran 37), puis tout rétabli (#38-40) ; essayé sur 3 gestes d'affilée, pas plus
perdu:
  - geste: #1 | ecran: 1 accueil | je voulais: que l'appli me fasse un morceau | j'ai touché: « Maak een nummer voor me De app componeert, jij luistert en past aan. » | attendu: elle compose | obtenu: trop haut pour mon pouce, deux fois ; faire défiler ne l'amène pas plus bas | gestes pour m'en sortir: 4 | genre: cul-de-sac
  - geste: #8 | ecran: 8 Mijn nummer | je voulais: baisser l'Acid | j'ai touché: icône (curseurs) de « Acid 303 » | attendu: son volume | obtenu: trop haut pour mon pouce | gestes pour m'en sortir: jamais pour l'Acid | genre: cul-de-sac
  - geste: #11 | ecran: 11 Mix | je voulais: baisser l'Acid en prenant le curseur plus bas, là où mon pouce arrive | j'ai touché: curseur de « Acid 303 » | attendu: le volume descend | obtenu: rien, ni en glissant ni en touchant (#13) ; il faut attraper la poignée, tout en haut | gestes pour m'en sortir: 17 (par une autre piste) | genre: bouton ambigu
  - geste: #16 | ecran: 17 Mijn nummer | je voulais: partir après avoir écouté le kick seul | j'ai touché: « Mijn nummer » | attendu: mon morceau reprend | obtenu: « B in een lus », une boucle que je n'ai pas demandée ; il a fallu arrêter et relancer | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #20 | ecran: 21 Instellingen | je voulais: un réglage pour jouer d'une seule main | j'ai touché: « Instellingen » | attendu: une option de ce genre | obtenu: rien vu dans la partie parcourue (pas jusqu'en bas) | gestes pour m'en sortir: 3 | genre: introuvable
  - geste: #29 | ecran: 30 Geluid van: Synth | je voulais: un autre son de synthé | j'ai touché: « Klank wijzigen » | attendu: des synthés | obtenu: la liste « Bassen » ; les autres familles sont derrière ←, tout en haut | gestes pour m'en sortir: 1 (j'ai pris une basse) | genre: perdu
ecrans-vus:
  - accueil : 1
  - Eenvoudig of Pro? : 6
  - Je demo is klaar : 7
  - Mijn nummer : 8
  - Mix : 10
  - Mix, sons de la batterie : 15
  - Meer : 20
  - Instellingen : 21
  - Klavier : 24
  - réglages de la piste Synth : 28
  - Geluid van: Synth : 30
maladresses:
  - geste: #16 | parti au milieu de l'écoute seule du kick | à moitié : l'écoute seule n'est plus allumée au retour (écran 44), mais la boucle sur B reste
  - geste: #46 | coupé l'Acid 303 par erreur, puis ↶ | oui : le son de la piste est revenu en un geste
fonctions:
  - fonction: ACC-088 | trouvee: seul | gestes: 18 | marche: oui | facile: 1 | faite: 3 | preuve: #28 | pourquoi: le Synth passe de « Normaal » à « −6 » et la hi-hat à « −16 » (#44) ; d'une main je n'ai jamais pu baisser l'Acid ; « −6 » sans unité
  - fonction: ACC-090 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #15 | pourquoi: « Toon zijn klanken » puis ▶ sous Kick, qui devient ■ ; mais la partie B se met en boucle et y reste
  - fonction: ACC-092 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #32 | pourquoi: le bouton prévient qu'on peut annuler, puis « Spoor ‘Pratende bas’ verwijderd. » avec « Annuleren »
  - fonction: ACC-086 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #30 | pourquoi: « Nieuw geluid: Pratende bas » et la piste prend ce nom ; la liste s'ouvre sur les basses pour un synthé
  - fonction: ACC-053 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #40 | pourquoi: volume, son et suppression reviennent, mais aucun message ne dit ce qui est rétabli
  - fonction: ACC-052 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #33 | pourquoi: tout revient ; mais « Ongedaan: de mix » pour une piste supprimée
creation: en partie | ce que j'ai fait: démo Acid house sans le synthé, hi-hat baissée, une partie C ajoutée et répétée 3 fois (10 maten, 0:19) ; l'Acid est resté trop fort faute d'atteindre son volume
note-navigation: 3 | meilleur ecran: réglages de la piste Synth (28), tout est en bas et clair | pire ecran: Mix (10), les poignées sont trop hautes pour le pouce | phrase: annuler, je lui fais confiance ; mais d'une main, la moitié du haut ne me sert à rien
abandon: jamais
incidents-banc:
  - geste: avant #1 | attente: 45 | vu: le banc démarrait encore, premier « regarde » sans écran, le deuxième bon
  - geste: avant #1 | attente: 0 | vu: outils hors human-act.py : un « ls » de d1 et lotA (hors de mon dossier de siège, noms de fichiers seulement), lecture des consignes et des images de mon siège
  - geste: après fin | attente: 0 | vu: début du journal du banc et mesures.json lus dans mon dossier, pour les numéros #N ; aucun défaut n'en vient
  - geste: #24 et #25 | attente: 0 | vu: deux gestes lancés dans un même appel, l'un après l'autre ; plusieurs réponses lues filtrées (grep), donc pas l'écran entier à chaque geste
defauts:
  - geste: #2 | ecran.vu: 3 | cible: bouton (étincelles) « Maak een nummer voor me De app componeert, jij luistert en past aan. » | geste.type: touche
    attendu: ouvrir le premier choix de l'accueil d'une seule main | obtenu: hors de portée du pouce à deux endroits de la carte ; la page défile vers le haut, jamais vers le bas
    symptome: hors-pouce | gravite: contourne-en-4-gestes | revu: oui: ecran 3 | banc?: non | promesse: -
  - geste: #59 | ecran.vu: 60 | cible: icône (curseurs) @ 538,505 | geste.type: touche
    attendu: ouvrir le volume de l'Acid 303 d'une seule main | obtenu: hors de portée, page déjà tout en haut ; la troisième piste, plus bas, s'atteint ; Drums, encore plus haut, pas essayé
    symptome: hors-pouce | gravite: mission-impossible | revu: oui: ecran 9 | banc?: non | promesse: -
  - geste: #10 | ecran.vu: 11 | cible: curseur [état « Normaal », à 80 %, poignée @ 216,619] @ 216,702 | geste.type: glisse
    attendu: baisser une piste au Mix d'une seule main | obtenu: la poignée est hors de portée, et le bas du rail, lui à portée, ne réagit pas (#11, #13)
    symptome: hors-pouce | gravite: mission-impossible | revu: oui: ecran 13 (poignée du Synth) | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 34 | cible: « Ongedaan: de mix » | geste.type: touche
    attendu: un message qui dit que la piste supprimée est revenue | obtenu: il parle du mix, le même mot que pour un volume ou une piste coupée
    symptome: texte-faux | gravite: finition | revu: oui: ecran 42 | banc?: non | promesse: P020
  - geste: #40 | ecran.vu: 41 | cible: icône ↷ « Opnieuw » @ 198,1154 | geste.type: touche
    attendu: un mot sur ce qui est rétabli, comme pour ↶ | obtenu: aucun message, alors que la piste disparaît
    symptome: incompris | gravite: finition | revu: oui: ecran 43 | banc?: non | promesse: P020
  - geste: #16 | ecran.vu: 17 | cible: icône (flèches en boucle) « B in een lus maat 1/1 » ▾ @ 342,123 | geste.type: touche
    attendu: après l'écoute seule du kick, le morceau reprend comme avant | obtenu: la partie B reste en boucle jusqu'à ce que j'arrête et relance
    symptome: perdu | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #7 | ecran.vu: 8 | cible: bouton « Eenvoudig » @ 408,42 | geste.type: touche
    attendu: lire le mode en entier | obtenu: « Eenvo… » sur l'image, en écriture à 130 %
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 43 | banc?: non | promesse: -
mots-faux:
  - ecran: 34 | vu: Ongedaan: de mix | attendu: Ongedaan: spoor verwijderen
  - ecran: 29 | vu: −6 | attendu: −6 dB, ou un mot comme « Zachter » à côté de « Normaal »
