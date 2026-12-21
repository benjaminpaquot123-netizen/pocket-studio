code testé : 068f89aeb405be1e20327bc7f121befae98f41d3
joué par : sous-agent neuf
siege: c | profil: t17-Jc | lang: fr | device: phone360 | font: 100 | mode: simple
mission: libre | buts: son, trace, partage
promesse: id=t17-Jc-1 | texte: je sais toujours où je suis | ecran: 22 | tenue: non | pourquoi: la piste « Basse » ouvre une fiche intitulée « Son de : Synthé » (vu 2 fois) ; ailleurs les titres et l'onglet allumé m'ont bien situé
promesse: id=t17-Jc-2 | texte: ← me ramène d'où je viens | ecran: 76 | tenue: non | pourquoi: un morceau ouvert depuis « Mes projets » renvoie à l'Accueil (2 fois) ; les ← du plein écran, du Live, des mots et du Remix sont exacts
promesse: id=t17-Jc-3 | texte: je retrouve mon morceau après être parti ailleurs | ecran: 81 | tenue: oui | pourquoi: retrouvé deux fois (écrans 81 et 129), au même endroit de la page, avec ma prise « Ma mélodie »
promesse: id=t17-Jc-4 | texte: chaque bouton touché a fait ce que son nom disait | ecran: 98 | tenue: non | pourquoi: « Ma bibliothèque » ouvre la bibliothèque générale, sans mon son gardé ; « ↓ La suite » dans le Guide fait défiler la liste derrière
promesse: id=t17-Jc-5 | texte: rien n'est perdu sans qu'on me prévienne | ecran: 73 | tenue: non | pourquoi: « Mon premier rythme » est à la corbeille sans que je l'aie jeté ni vu de message ; message du favori effacé caché derrière la fiche ; les deux se récupèrent
perdu:
  - geste: 17 | ecran: 17 Mon morceau, Guide ouvert | je voulais: lire la suite du Guide | j'ai touché: « ↓ La suite » | attendu: l'étape suivante du Guide | obtenu: la liste des pistes derrière défile | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 19 | ecran: 19 fiche Son de : Lead | je voulais: comparer plusieurs sons | j'ai touché: « Mélodie chiptune » | attendu: l'entendre et rester dans la liste | obtenu: la fiche se ferme ; il faut la rouvrir pour chaque essai et pour « Garder ce son » | gestes pour m'en sortir: 1 par essai | genre: trop de pas
  - geste: 21 | ecran: 21 Mon morceau | je voulais: changer le son de la basse (touché un peu par accident) | j'ai touché: ligne de la piste « Basse » | attendu: « Son de : Basse » | obtenu: « Son de : Synthé », je crois m'être trompé de piste | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 29 | ecran: 29 Favoris | je voulais: revenir à mes pistes | j'ai touché: retour du téléphone | attendu: fermer la fiche ouverte directement sur Favoris | obtenu: les catégories de sons, il faut un 2e retour | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 57 | ecran: 57 Mix | je voulais: monter la basse | j'ai touché: curseur « Basse » | attendu: il monte | obtenu: rien ; après le ▶ d'une piste, tous les curseurs étaient descendus d'environ 50 px | gestes pour m'en sortir: 1 | genre: trop de pas
  - geste: 72 | ecran: 72 Mes projets | je voulais: comprendre « Corbeille (1) » | j'ai touché: « ▸ Corbeille (1) gardés 30 jours » | attendu: vide, je n'ai rien jeté | obtenu: « Mon premier rythme, supprimé il y a 2 min » | gestes pour m'en sortir: 1 (Restaurer) | genre: perdu
  - geste: 75 | ecran: 75 Rythme de « Mon premier rythme » | je voulais: revenir à Mes projets | j'ai touché: retour du téléphone | attendu: Mes projets | obtenu: l'Accueil | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 90 | ecran: 90 Bibliothèque de sons | je voulais: toucher la case de recherche | j'ai touché: « Chercher un son (caisse, conga, sirène…) » | attendu: page stable | obtenu: « Nouveaux sons » arrive en haut et tout descend d'environ 260 px pendant que je touche (la case a quand même pris le texte) | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 95 | ecran: 95 Bibliothèque de sons | je voulais: ajouter une cloche | j'ai touché: « Poser » | attendu: un message qui dit ce qui a changé | obtenu: retour au menu Plus sans message ; ma cloche a remplacé le kick | gestes pour m'en sortir: 1 (Annuler, lui, dit « Annulé : la batterie ») | genre: perdu
  - geste: 97 | ecran: 97 Plus | je voulais: retrouver « Mon son 1 » | j'ai touché: « Ma bibliothèque » | attendu: mes sons gardés | obtenu: le même écran que « Bibliothèque de sons » ; la recherche « Mon son » répond « Aucun son trouvé » | gestes pour m'en sortir: 3 | genre: introuvable
  - geste: 103 | ecran: 103 case vide du Live | je voulais: mettre un de mes sons | j'ai touché: « Un son de ma bibliothèque Tes sons gardés, tes prises, tes boucles. » | attendu: mes sons et ma prise | obtenu: « Bibliothèque de sons » générale, rien à moi dans la partie visible | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 119 | ecran: 119 Partager | je voulais: partager sans retaper de nom | j'ai touché: « Partager » grisé | attendu: ça part, l'écran dit que le nom est gardé | obtenu: rien, aucune explication | gestes pour m'en sortir: 2 (estimé : toucher le champ, écrire) | genre: cul-de-sac
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 2
  - Fais-moi un morceau, étape 1 styles : 3
  - étape 2 longueur et ambiance : 7
  - étape 3 Kick : 11
  - dialogue Quitter sans créer : 12
  - Mon morceau (Simple) : 16
  - fiche Son de : Lead : 19
  - fiche Son de : Synthé (piste Basse) : 22
  - catégories de sons : 23
  - dialogue nom du favori : 24
  - Favoris : 25
  - Mode de ce morceau : 33
  - Structure, Ligne du temps (Pro) : 34
  - Ligne du temps plein écran : 35
  - Sons (Pro) : 38
  - Rythme : 41
  - menu Partie à modifier : 47
  - Clavier : 49
  - Mix : 53
  - Partager : 60
  - Je prépare ton morceau : 65
  - choix de l'appli de partage : 67
  - C'est prêt : 68
  - Mes fichiers : 69
  - Mes projets : 72
  - Corbeille : 73
  - menu ⋮ d'un projet : 78
  - Accords du morceau : 83
  - Plus : 89
  - Bibliothèque de sons : 90
  - Ma bibliothèque : 98
  - Live : 102
  - case vide du Live : 103
  - Aide : 108
  - Les mots de la musique : 109
  - étiquettes du « ? » : 115
  - Remix : 124
  - D'abord le modèle de séparation : 125
maladresses:
  - geste: 11 | je quitte l'assistant en route avec ✕ | aidé : « Quitter sans créer le morceau ? », puis Continuer me remet au même endroit
  - geste: 25 | je touche le ✕ de mon favori en croyant fermer | aidé trop tard : effacé sans question, message et Annuler visibles seulement après Fermer
  - geste: 52 | je change d'onglet en plein enregistrement | aidé : le bandeau de la prise me suit, 5 notes gardées
  - geste: 61 | j'écris sans avoir touché le champ | rien ne s'écrit, je retouche le champ
  - geste: 78 | je supprime mon morceau | très bien aidé : « est dans la corbeille (30 jours) », Annuler juste à côté
note-navigation: 3 | meilleur ecran: Les mots de la musique (109) | pire ecran: Ma bibliothèque (98) | phrase: je m'y retrouve presque toujours et je peux tout annuler, mais mes sons gardés ne sont pas là où l'appli me dit de les chercher
abandon: jamais
incidents-banc:
  - geste: 4 | attente: 0 | vu: aucun gel ; une demande d'image refusée ici et une autre à l'écran 71 (plafond d'images), consigne normale
  - geste: 132 | attente: 0 | vu: hors human-act.py, j'ai utilisé ls, tail, grep et wc dans mon seul dossier (quelques lignes internes de journal.txt aperçues, non exploitées), un appel --help refusé (mauvais dossier), un petit python pour écrire ce rapport ; quelques gestes joués par deux dans une même commande (114, 117, 122, 126, 132), avec l'affichage du premier raccourci
defauts:
  - geste: 97 | ecran.vu: 98 | cible: bouton ★ « Ma bibliothèque » | geste.type: touche
    attendu: mes sons gardés, dont « Mon son 1 » | obtenu: même contenu que « Bibliothèque de sons » sous un autre titre ; « Mon son » donne « Aucun son trouvé » (page non descendue jusqu'en bas) ; même déception depuis le Live
    symptome: incompris
    gravite: contourne-en-3-gestes | revu: oui: ecran 104 | banc?: non | promesse: t17-Jc-4
  - geste: 75 | ecran.vu: 76 | cible: retour du téléphone, morceau ouvert depuis « Mes projets » | geste.type: retour
    attendu: revenir à Mes projets | obtenu: l'Accueil
    symptome: mauvais-ecran
    gravite: contourne-en-1-gestes | revu: oui: ecran 123 | banc?: non | promesse: t17-Jc-2
  - geste: 25 | ecran.vu: 26 | cible: ✕ du favori « Mon son 1 » | geste.type: touche
    attendu: une question ou un message visible | obtenu: effacé aussitôt ; « Favori « Mon son 1 » supprimé. Annuler » caché derrière la fiche, vu seulement après Fermer
    symptome: cache
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: t17-Jc-5
  - geste: 21 | ecran.vu: 22 | cible: « Basse Changer le son » | geste.type: touche
    attendu: « Son de : Basse » | obtenu: « Son de : Synthé »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 29 | banc?: non | promesse: t17-Jc-1
  - geste: 86 | ecran.vu: 87 | cible: texte « Acid 303 » (Mix) | geste.type: touche
    attendu: dans le Mix, les mêmes pistes que dans Mes pistes | obtenu: une piste jamais demandée, absente de Mes pistes (écrans 81 et 82), « vide » dans les 5 parties du Live (écran 102), avec un ▶ et un curseur qui ne servent à rien
    symptome: incompris
    gravite: finition | revu: oui: ecran 102 | banc?: non | promesse: -
  - geste: 114 | ecran.vu: 115 | cible: bouton « ? » en haut | geste.type: touche
    attendu: une étiquette contre chaque bouton encadré | obtenu: Arrêter et l'onglet Partager encadrés sans étiquette visible ; à l'écran 118 « Jouer, enregistrer » (le Clavier) est posé au-dessus de Mix et Partager ; « Mes projets » est sous Tempo
    symptome: cache
    gravite: finition | revu: oui: ecran 118 | banc?: non | promesse: -
  - geste: 119 | ecran.vu: 120 | cible: bouton (trois points reliés) «   Partager » [désactivé] | geste.type: touche
    attendu: partager avec le nom gardé, ou savoir pourquoi c'est grisé | obtenu: rien, alors que l'écran dit « Le morceau garde son nom « Mon premier son ». »
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: oui: ecran 71 (grisé, même phrase ; touché une seule fois) | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: bouton « Mélodie chiptune » | geste.type: touche
    attendu: écouter plusieurs sons de suite puis « Garder ce son » | obtenu: la fiche se ferme à chaque choix
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 131 | banc?: non | promesse: -
  - geste: 72 | ecran.vu: 73 | cible: texte « ▸ Corbeille (1) gardés 30 jours » | geste.type: touche
    attendu: corbeille vide | obtenu: « Mon premier rythme » supprimé sans que je l'aie demandé ni vu d'annonce (c'est un petit rythme de départ que je n'avais jamais ouvert) ; Restaurer marche
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: t17-Jc-5
  - geste: 17 | ecran.vu: 18 | cible: « ↓ La suite » (dans le cadre du Guide) | geste.type: touche
    attendu: la suite du Guide | obtenu: la liste des pistes derrière défile
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: t17-Jc-4
mots-faux:
  - ecran: 20 | vu: Nouveau son : Lead chiptune | attendu: Mélodie chiptune (nom du bouton)
  - ecran: 81 | vu: Lead | attendu: Mélodie (le mot du glossaire, écran 111)
  - ecran: 47 | vu: F Crash, G Fill | attendu: des mots français simples
  - ecran: 11 | vu: Joue dans Couplet et Refrain | attendu: Refrain seul (morceau court sans couplet)
  - ecran: 83 | vu: vi–IV–I–V | attendu: les noms d'accords seuls pour un débutant
