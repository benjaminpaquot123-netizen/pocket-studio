code testé : 1ee86ee954aa642db1ae8474fc2f1d56fa851a89
joué par : sous-agent neuf
siege: a | profil: t181-Eb | lang: fr | device: phone360 | font: 200 | mode: pro
mission: premier-morceau | buts: son, partie, partage
promesse: id=P020 | texte: « ↶ ↷ Annuler et rétablir : on peut toujours revenir en arrière. » / « Une erreur ? ↶ répare tout, autant de fois que tu veux. » (texte du brief ; phrase non rencontrée à l'écran) | ecran: 37 | tenue: non | pourquoi: la fonction marche (deux ↶ de suite #81 #82, un ↷ #35), mais à cette taille de texte ↶ et ↷ ne se voient pas (images 31, 37, 77, 83) : je n'ai pu les toucher que grâce au texte du banc
promesse: id=P010 | texte: « Mes projets : ouvrir un autre morceau, le copier ou le renommer. » (texte du brief ; à l'écran 38 : « Mes projets Ouvrir, créer, dupliquer, partager un morceau ») | ecran: 42 | tenue: oui | pourquoi: ouvert (#29, #48), copié (#5, #9) et renommé (#65 à #68), même si la copie ne se signale pas
perdu:
  - geste: #5 | ecran: 5, menu ⋮ de Mes projets | je voulais: copier mon morceau | j'ai touché: texte « Dupliquer » @ 312,718 | attendu: voir la copie, ou un mot « copié » | obtenu: écran inchangé, aucun mot ; j'ai recommencé et fait deux copies sans le savoir, rangées au-dessus, hors de vue | gestes pour m'en sortir: 5 | genre: perdu
  - geste: #15 | ecran: 15, Mes projets | je voulais: trouver la corbeille | j'ai touché: rien, j'ai fait défiler ; ligne « ▸ Corbeille (1) gardés 30 jours » @ 69,1086 | attendu: lire « Corbeille » | obtenu: on lit « ▾ ga » ; seul « Vider la corbeille », à côté, m'a mis sur la voie | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: #18 | ecran: 18, corbeille ouverte | je voulais: récupérer le morceau jeté | j'ai touché: texte « Restaurer » @ 339,1063 | attendu: un mot « restauré », ou le voir revenir | obtenu: aucun mot, la liste montre un autre morceau ; il a fallu remonter pour le trouver | gestes pour m'en sortir: 2 | genre: perdu
  - geste: #23 | ecran: 23, message de suppression | je voulais: descendre à la corbeille | j'ai touché: « Mon premier rythme (copie 2) » est dans la corbeille (30 jours). | attendu: la liste défile | obtenu: rien ne bouge, le message prend toute la place de la liste ; il faut faire OK | gestes pour m'en sortir: 1 | genre: cul-de-sac
  - geste: #37 | ecran: 37, Sons | je voulais: retrouver le morceau d'avant mes bêtises | j'ai touché: onglet ⋮ « Plus » @ 491,1050 | attendu: une ligne « version d'avant » | obtenu: rien de tel dans tout Plus ; c'était dans Mes projets, sous le ⋮ du morceau | gestes pour m'en sortir: 5 | genre: introuvable
  - geste: #44 | ecran: 44, Mes projets | je voulais: ouvrir la copie d'avant | j'ai touché: texte « Copie faite : « Mon premier rythme ( (avant la séance) ». Touche-la pour l'ouvrir. » @ 270,987 | attendu: la copie s'ouvre | obtenu: la phrase disparaît, rien ne s'ouvre, et la seule carte en vue est le morceau abîmé | gestes pour m'en sortir: 4 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Sons : 2
  - Mes projets : 3
  - menu ⋮ d'un morceau : 5
  - message « est dans la corbeille » : 14
  - corbeille ouverte : 18
  - Supprimer définitivement ? : 27
  - Structure, Parties : 31
  - Plus : 38
  - Vider la corbeille ? : 56
  - Renommer : 66
  - Nouveau morceau : 70
  - Simple ou Pro ? : 71
  - Guide ouvert : 75
  - Prêt à partager ? : 87
  - Je prépare ton morceau… : 89
  - choix de l'appli d'envoi : 93
  - C'est prêt : 95
maladresses:
  - geste: #55 | j'ai touché « Vider la corbeille » trop vite, puis « Annuler » | aidé : la question prévient « Impossible de revenir en arrière », et rien n'a été effacé
  - geste: #60 | j'ai visé ⋮ trop bas et ouvert le morceau à la place | pas d'aide, mais rien de perdu : retour par « Morceaux »
  - geste: #71 | parti au milieu d'un nouveau morceau (← sur « Simple ou Pro ? ») | aidé : retour aux styles, aucun morceau fantôme dans la liste ensuite
fonctions:
  - fonction: ACC-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #1 | pourquoi: la grande carte « Continuer » de l'accueil rouvre le morceau tout de suite
  - fonction: ACC-045 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 3 | preuve: #18 | pourquoi: le morceau revient, mais le mot « Corbeille » est illisible et rien ne dit « restauré »
  - fonction: ACC-046 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #58 | pourquoi: un seul morceau (#26 #27) puis toute la corbeille (#57 #58), avec une question claire ; dans la corbeille le nom est coupé « Mon pr… »
  - fonction: ACC-042 | trouvee: seul | gestes: 7 | marche: oui | facile: 3 | faite: 2 | preuve: #43 | pourquoi: la version d'avant revient bien (1 partie au lieu de 2), mais avec un nom abîmé et une phrase « Touche-la pour l'ouvrir » qui n'ouvre rien
  - fonction: ACC-034 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #29 | pourquoi: « Morceaux » ouvre la liste (#2), une touche ouvre le morceau ; la liste ne montre qu'une carte à la fois
  - fonction: ACC-002 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 5 | preuve: #73 | pourquoi: un style, Pro, et un morceau Pop complet joue tout seul
creation: finie | ce que j'ai fait: un morceau jeté puis récupéré, un morceau abîmé remis comme avant et renommé « Récupéré », corbeille vidée, puis un morceau Pop neuf au couplet doublé, partagé
note-navigation: 3 | meilleur ecran: Supprimer définitivement ? | pire ecran: Mes projets | phrase: tout se récupère, mais l'appli fait les choses dans mon dos et je n'y vois qu'un morceau à la fois
abandon: jamais
incidents-banc:
  - geste: #1 | attente: 0 | vu: corbeille vide et un seul morceau au départ : j'ai fabriqué moi-même le morceau jeté et le morceau abîmé
  - geste: #88 | attente: 30 | vu: fabrication du partage restée vers 92 à 95 % quelques secondes, puis finie ; durée du banc, pas un défaut
  - geste: #102 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes, un git status et un ls du dossier lotG avant de jouer, lecture des images du siège, et de journal.txt (5 dernières lignes pendant l'export #92, puis les numéros de gestes après la fin), écriture de ce rapport ; aucun code lu
  - geste: #63 | attente: 0 | vu: ma faute, pas l'appli : j'ai visé « Renommer » à la place qu'il avait dans un menu plus long, le menu s'est fermé
defauts:
  - geste: #34 | ecran.vu: 37 | cible: icône ↶ « Annuler » @ 187,939 | geste.type: touche
    attendu: voir ↶, ↷ et Partager dans la barre du bas | obtenu: une fente vide entre « Morceaux » et ▶, et rien à droite de « Tempo » ; toucher la fente annule bien, mais personne ne peut le deviner ; glisser la barre ne les montre pas non plus (#83)
    symptome: cache | gravite: mission-impossible | revu: oui: ecran 83 | banc?: non | promesse: P020
  - geste: #16 | ecran.vu: 17 | cible: texte « ▾ Corbeille (1) gardés 30 jours » @ 69,1086 | geste.type: touche
    attendu: lire « Corbeille (1) » | obtenu: on lit seulement « ▾ » et « ga », écrasés par « Vider la corbeille »
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: #44 | ecran.vu: 44 | cible: texte « Copie faite : « Mon premier rythme ( (avant la séance) ». Touche-la pour l'ouvrir. » @ 270,987 | geste.type: touche
    attendu: la copie d'avant s'ouvre | obtenu: la phrase s'efface, rien ne s'ouvre ; la copie est au-dessus, hors de vue, et la carte visible dessous est le morceau abîmé
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 101 | banc?: non | promesse: -
  - geste: #5 | ecran.vu: 6 | cible: texte « Dupliquer » @ 312,718 | geste.type: touche
    attendu: voir la copie ou un message | obtenu: rien ne change à l'écran ; la copie est rangée au-dessus, hors de vue ; on recommence et on en fait deux
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 10 | banc?: non | promesse: P010
  - geste: #43 | ecran.vu: 44 | cible: texte « Copie faite : « Mon premier rythme ( (avant la séance) ». Touche-la pour l'ouvrir. » @ 270,987 | geste.type: touche
    attendu: « Mon premier rythme (copie) (avant la séance) », ou un nom raccourci proprement | obtenu: « Mon premier rythme ( (avant la séance) », avec une parenthèse orpheline, dans la phrase, la liste et le haut du morceau
    symptome: texte-faux | gravite: finition | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: #25 | ecran.vu: 27 | cible: texte « Mon premier rythme (copie 2) » @ 134,1010 | geste.type: glisse
    attendu: lire quel morceau je restaure ou j'efface pour de bon | obtenu: « Mon pr… » : l'original et ses copies se ressemblent tous ; le nom entier ne vient que dans la question
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: #18 | ecran.vu: 19 | cible: texte « Restaurer » @ 339,1063 | geste.type: touche
    attendu: un mot « restauré », comme il y en a un quand on supprime | obtenu: aucun mot, et le morceau revenu est hors de vue, en haut de la liste
    symptome: perdu | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #94 | ecran.vu: 95 | cible: texte « −10,6 LUFS intégrés · crête −1,9 dBTP » @ 270,525 | geste.type: touche
    attendu: « C'est prêt » en mots de tous les jours | obtenu: « LUFS intégrés », « dBTP », « LU » sans explication ; je ne sais pas si c'est bien ou mal (je juge les mots, pas les chiffres)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 44 | vu: Mon premier rythme ( (avant la séance) | attendu: Mon premier rythme (avant la séance)
