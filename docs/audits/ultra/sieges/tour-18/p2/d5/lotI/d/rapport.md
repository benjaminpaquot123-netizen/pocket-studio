code testé : dc9ee8d62fc28adfe40d756b580724344316135c
joué par : sous-agent neuf

siege: d | profil: t182-Id, 23 ans, cuisine en restaurant, pro venu d'un logiciel sur ordinateur | lang: fr | device: phone | font: 100 | mode: pro
mission: projet-vide | buts: pistes, parties, export
promesse: id=P023 | texte: « Touche une partie pour écouter le morceau à partir d'elle. » | ecran: - | tenue: pas vue | pourquoi: phrase jamais rencontrée telle quelle (Structure, ses aides et Live regardés) ; écran 65 dit « Touche une partie pour régler sa longueur ; ▶ écoute le morceau à partir d'elle. », et là ▶ de C a bien joué depuis C (écran 75)
perdu:
  - geste: #12 | ecran: 13, Structure, Parties (morceau vide) | je voulais: une troisième partie copiée de B | j'ai touché: « + Nouvelle partie (copie de B) » | attendu: C seule, ou au moins un mot sur ce qui entre dans le morceau | obtenu: B et C sont toutes les deux dans le morceau, sans message | gestes pour m'en sortir: 0 (gardé tel quel) | genre: bouton ambigu
  - geste: #17 | ecran: 18, Ligne du temps | je voulais: choisir la partie B en touchant sa brique, comme sur mon ordinateur | j'ai touché: la brique B de « Batterie » (dessin sans texte dans la liste) | attendu: B devient la partie à travailler | obtenu: « « Batterie » ne joue plus dans « B ». » | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #19 | ecran: 20, feuille « Partie 1 · B » | je voulais: choisir B | j'ai touché: le drapeau B de la ligne du temps | attendu: B choisie | obtenu: une longue feuille de réglages ; pareil par la ligne « B · Partie 2 » de la liste (#22) | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #26 | ecran: 27, Structure, BRIQUES | je voulais: l'endroit où choisir, dupliquer ou créer une partie en réserve | j'ai touché: trois glissés vers le bas (#24 à #26) | attendu: la réserve près de la liste des parties | obtenu: tout en bas, sous les réglages du morceau | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: #40 | ecran: 41, Sons, Acid 303 | je voulais: générer une ligne d'acide dans chaque partie | j'ai touché: « Génère-moi un pattern » | attendu: rester en place pour enchaîner la partie suivante | obtenu: la page descend toute seule, il faut remonter à chaque partie | gestes pour m'en sortir: 1 par partie | genre: trop de pas
  - geste: #58 | ecran: 59, Structure, Parties | je voulais: annuler l'ajout d'une partie vide | j'ai touché: « Annuler » | attendu: « Annulé : nouvelle partie » | obtenu: la partie part bien, mais le message dit « Annulé : les accords » ; j'ai rétabli puis annulé pour vérifier | gestes pour m'en sortir: 2 | genre: perdu
ecrans-vus:
  - Choix du départ (nouveau morceau, style, mode) : 2
  - Sons, Batterie : 6
  - Menu « Partie à modifier » : 9
  - Structure, Parties : 12
  - Feuille d'une partie « Partie 2 · C » : 15
  - Structure, Ligne du temps : 17
  - Structure, BRIQUES : 27
  - Ajouter une piste : 35
  - Sons, Acid 303 : 36
  - Menu « Jouer depuis… » : 62
  - Étiquettes d'aide de la ligne du temps : 67
  - Aide « Morceau » : 71
  - Live, Briques : 73
  - Ligne du temps en plein écran : 77
  - Aide « Ligne du temps » : 78
  - Prêt à partager ? : 83
  - Je prépare ton morceau… : 86
  - C'est prêt : 88
maladresses:
  - geste: #17 | j'ai touché la brique B en croyant la choisir, ça a coupé la batterie dans B | aidé : le message dit ce qui s'est passé et propose « Annuler », réparé en 1 geste
  - geste: #83 | j'ai quitté « Prêt à partager ? » en route avec retour | aidé : retour à la ligne du temps, tout est en place, la feuille se rouvre en 1 geste
fonctions:
  - fonction: MOR-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #16 | pourquoi: deux onglets côte à côte, « Ligne du temps » et « Parties » ; retour par « Parties » en 1 geste (#21)
  - fonction: MOR-003 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 1 | preuve: #12 | pourquoi: copie et vide (#57) marchent, boutons bien nommés ; mais morceau vide, la copie de B a aussi mis B dans le morceau sans le dire
  - fonction: MOR-018 | trouvee: seul | gestes: 11 | marche: oui | facile: 3 | faite: 4 | preuve: #31 | pourquoi: essayé d'abord la ligne du temps et la liste ; la bonne brique est dans BRIQUES, en bas ; Sons s'ouvre ensuite sur « Partie : C » (#32)
  - fonction: MOR-021 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #29 | pourquoi: trouvée d'abord par la pastille de partie dans Sons (#8-#9), puis « Nouvelle » dans BRIQUES ; le morceau ne bouge pas, mais le message nomme des onglets absents de l'écran
  - fonction: MOR-022 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #28 | pourquoi: « Dupliquer » fait D, « copie de la partie A », hors du morceau et déjà choisie ; il faut descendre tout en bas pour y arriver
  - fonction: MOR-041 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #15 | pourquoi: ⋮ puis « Dupliquer » ; C apparaît deux fois, regroupée en « C 2 mes. », sans message ; bouton coupé au bord bas de la feuille
creation: finie | ce que j'ai fait: quatre parties A, B, C et D (un peu de grosse caisse et une ligne d'acide), D gardée en réserve, morceau final B → C → A, exporté en M4A
note-navigation: 3 | meilleur ecran: Ligne du temps en plein écran (son aide dit tout en huit lignes) | pire ecran: Structure, Parties (la réserve est cachée tout en bas) | phrase: « Tout y est, mais pour ranger mes parties je dois descendre à la cave. »
abandon: jamais
incidents-banc:
  - geste: #10 à #48 | attente: 0 | vu: écart de conduite de ma part : une dizaine de fois, 2 à 4 gestes envoyés d'un coup, donc choisis avant d'avoir lu l'écran précédent (#10-11, #18-19, #20-21, #23-24, #31-32, #33-34, #38-39, #40-41, #42-44, #45-48) ; tous sont tombés où je voulais, mais les notes de cette partie valent un peu moins ; un geste à la fois depuis #49
  - geste: #14 | attente: 0 | vu: une image refusée par le banc (quota d'images)
  - geste: #89 | attente: 0 | vu: outils hors human-act.py : lecture des consignes, de mon rapport et de mes images, un ls de mon dossier, lecture de mon journal.txt (en cours de siège et après fin ; il contient des mesures de mise en page, aucune n'est reprise ici), écriture de rapport.md avec un brouillon dans le dossier temporaire
  - geste: #89 | attente: 0 | vu: verdict du banc : mission partielle, export fait ; manque 6 pistes (il y en a 2) et 8 parties (il y en a 4) ; non forcé, la création n'en demandait que quatre
defauts:
  - geste: #58 | ecran.vu: 59 | cible: icône ↶ « Annuler » | geste.type: touche
    attendu: le message nomme ce que j'annule, l'ajout d'une partie vide | obtenu: la partie est bien retirée, mais le message dit « Annulé : les accords »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 61 | banc?: non | promesse: -
  - geste: #12 | ecran.vu: 13 | cible: « + Nouvelle partie (copie de B) » | geste.type: touche
    attendu: une seule partie ajoutée, ou un message | obtenu: morceau vide au départ, B et C y sont entrées toutes les deux, sans rien dire
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #29 | ecran.vu: 30 | cible: « Partie E : nouvelle et vide. Remplis-la dans Rythme, Acide ou Synthé. » | geste.type: touche
    attendu: les noms des onglets que je vois dans Sons | obtenu: ni « Rythme » ni « Acide » à l'écran, les onglets s'appellent « Batterie » et « Acid 303 »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #26 | ecran.vu: 27 | cible: titre « BRIQUES » | geste.type: glisse
    attendu: choisir, dupliquer ou créer une partie en réserve près de la liste des parties | obtenu: tout en bas de la page, sous les réglages du morceau, rien en haut ne le signale
    symptome: perdu
    gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: #76 | ecran.vu: 77 | cible: « 0:00 / 0:05 » | geste.type: touche
    attendu: la même durée partout pour le même morceau de 3 mesures | obtenu: 0:05 en plein écran, 0:06 dans Parties (écran 65) et dans « Prêt à partager ? » (écran 85)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 79 | banc?: son | promesse: -
mots-faux:
  - ecran: 30 | vu: Rythme | attendu: Batterie
  - ecran: 30 | vu: Acide | attendu: Acid 303
