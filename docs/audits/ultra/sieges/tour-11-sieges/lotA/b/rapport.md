code testé : 87ab9bec8f4a7a0b64cb71374b4a683053c1ccc6
joué par : sous-agent neuf
siege: b | profil: t11-Ab debutant-motive-house-40 | lang: nl | device: phone | font: 130 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P030 | texte: Maak een nummer voor me — De app componeert, jij luistert en past aan. | ecran: 6 | tenue: oui | pourquoi: un toucher sur « Maken en luisteren » donne un morceau complet (Drums, Bas, Piano, Melodie, Doublure…) qui joue tout de suite
promesse: id=P034 | texte: Tik op een geluid: het vervangt het geluid van dit spoor in het hele nummer. | ecran: 8 | tenue: oui | pourquoi: Melodie → « Bel » en un toucher, la feuille se ferme, « Nieuw geluid: Bel » + Annuleren, le morceau continue
promesse: id=P020 | texte: ↶ Ongedaan maken / ↷ Opnieuw | ecran: 38 | tenue: oui | pourquoi: note ajoutée, déplacement et énergie annulés pas à pas puis rétablis (écrans 19-20, 37-40)
promesse: id=P038 | texte: Dupliceren / Hernoemen | ecran: 32 | tenue: oui | pourquoi: dupliquer + « Alleen deze » donne « O · Groove 2 », renommé « Refrein » en 2 gestes ; mais le premier « Dupliceren » ne fait qu'une 2e lecture de B (voir défaut)
oeil-neuf: q1 | ecran: 47 | image: 47 | tout ce qui a l'air touchable l'est ; la grille vide de « E · Intro 2 » ne dit pas qu'on peut y dessiner
oeil-neuf: q6 | ecran: 47 | image: 47 | après lecture, la preuve est le compteur « maat 1/104 » ; rien ne dit que la grille montrée est celle de la partie en cours de lecture
oeil-neuf: q9 | ecran: 47 | image: 47 | « Eenvo… » coupé en haut, « Mijn nummer » de l'onglet passe sous la barre du bas, « Akkoorden / Bas als schaduw › » coupé à droite
hesitations:
  - ecran: 9 | cherchais: où changer les notes de la mélodie | regarde: Klavier montre d'abord un clavier ; la grille n'apparaît qu'après « Noten » et en faisant défiler
  - ecran: 13 | cherchais: les notes de la mélodie dans la partie | regarde: grille vide dans « G · Opbouw 2 » (et Groove/Refrein) : la mélodie n'existe que dans les Drop, rien ne le dit
  - ecran: 27 | cherchais: ma copie de partie | regarde: après « Dupliceren », deux lignes « B · Groove » identiques, il faut comprendre « Alleen deze »
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: le banc écrit « code testé : 87ab9bec… » alors que la consigne annonce 25e225dfd
  - geste: 0 | attente: 0 | vu: outils hors human-act : lecture du brief et des consignes (demandées), Read des png du siège, lecture de journal.txt du siège pour numéroter les gestes
defauts:
  - geste: 5 | ecran.vu: 6 | cible: bouton « Eenvoudig » @ 380,42 | geste.type: touche
    attendu: le nom du mode lisible en entier à 130 % | obtenu: la puce affiche « Eenvo… »
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 47 | banc?: non | promesse: -
  - geste: 5 | ecran.vu: 6 | cible: onglet (lignes et note) « Mijn nummer » [sélectionné] @ 54,1158 | geste.type: touche
    attendu: étiquette d'onglet entière | obtenu: « Mijn / nummer » sur deux lignes, la 2e passe sous la barre du bas
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 47 | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: bouton (boussole) « Gids  · Neem een melodie op 19 % » ⌄ [état « open »] @ 294,490 | geste.type: touche
    attendu: la liste de mes pistes reste visible après le changement de son | obtenu: le Gids s'ouvre en grand et cache Bas, Piano, Melodie ; il me dit d'enregistrer une mélodie alors que le morceau en a déjà une
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 25 | ecran.vu: 26 | cible: icône (deux feuilles) « Dupliceren » @ 314,1014 | geste.type: touche
    attendu: une copie de la partie que je peux changer (promesse « duplique ta partie et change-la ») | obtenu: deux lignes « B · Groove » liées (« 2 keer gespeeld ») ; il faut encore choisir « Alleen deze » pour avoir une vraie copie
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 28 | banc?: non | promesse: P038
  - geste: 22 | ecran.vu: 23 | cible: texte « G · Opbouw 2 × 1  ·  4 maten » @ 330,863 | geste.type: glisse
    attendu: −, + et ⋮ sur la même ligne que le nom, comme les autres parties | obtenu: le nom prend toute la largeur, les boutons tombent sous la ligne
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 23 | cible: texte « A · Intro 1 maat  ·  mix » @ 222,519 | geste.type: glisse
    attendu: un ordre de parties lisible (Intro d'abord) | obtenu: « E · Intro 2 » en tête, puis « A · Intro » deux fois (7 maten, puis 1 maat · mix), + et − grisés sans explication
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 32 | cible: bouton (boussole) « Gids  · De kick (de ‘boem’) 23 % » ⌃ [état « ingeklapt »] @ 294,988 | geste.type: touche
    attendu: le pourcentage du Gids ne recule pas quand je renomme une partie | obtenu: 27 % avant le renommage, 23 % après
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 43 | cible: texte « P · Refrein + » @ 228,1178 | geste.type: touche
    attendu: « 4 · alles erin » change l'énergie de ma partie Refrein | obtenu: une partie cachée « P · Refrein + » apparaît dans la liste « Deel om te bewerken », alors que la structure ne montre que « O · Refrein … mix »
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 10 | cible: icône « Deel: G · Opbouw 2 » ▾ @ 167,283 | geste.type: glisse
    attendu: rester sur la partie que je regarde pour changer ses notes | obtenu: pendant la lecture, l'éditeur passe tout seul de F à G (grille vide), il faut arrêter le morceau
    symptome: perdu | gravite: contourne-en-3-gestes | revu: oui: ecran 16 | banc?: non | promesse: -
mots-faux:
  - ecran: 6 | vu: Doublure | attendu: Verdubbeling (ou Tweede stem)
  - ecran: 22 | vu: Lage val | attendu: Bass drop (ou Lage klap)
