code testé : 25b9225dd56af352bc6095356958546b65c1ca10
joué par : sous-agent neuf
siege: c | profil: t181-Fc | lang: fr | device: phone411 | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P036 | texte: « Générer une ligne Acid 303 : une ligne 303, en un toucher. » | ecran: 6 | tenue: pas vue | pourquoi: cette phrase n'est apparue sur aucun écran (cherchée dans Acid 303, + Piste, Guide, « ? », Plus, Aide, Structure) ; la chose existe sous un autre nom, « Génère-moi un pattern », et marche en un toucher (écrans 6, 10, 12)
promesse: id=P053 | texte: « Génère-moi un pattern » / « Écrire une mélodie pour moi » | ecran: 6 et 58 | tenue: oui | pourquoi: les deux boutons vus écrivent en un toucher et « Annuler » rend l'état d'avant ; réserves : la mélodie fait 8 mesures au lieu de 4 et revient identique la 2e fois ; « Écris-moi une ligne » et « Génère-moi une ligne » pas vus
perdu:
  - geste: 9 | ecran: 10, Sons / Acid 303 | je voulais: faire écrire une autre ligne pour comparer | j'ai touché: bouton « Génère-moi un pattern » | attendu: rester devant le bouton pour en redemander une | obtenu: la page glisse seule, le bouton sort de l'écran | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 17 | ecran: 18, Sons / Acid 303 | je voulais: modifier un pas | j'ai touché: une case « – » de la mesure 2 | attendu: voir la note arriver ou un choix s'ouvrir | obtenu: rien de visible, la vue passe à la mesure 1 ; le réglage « PAS 21 » est plus bas, hors écran | gestes pour m'en sortir: 1 | genre: perdu
  - geste: 27 | ecran: 28, Sons / Acid 303, SON | je voulais: baisser le brillant de « Carré saturé » | j'ai touché: curseur « Coupure » | attendu: seul le bouton tourne | obtenu: la liste repasse de « Sales » à « Classiques » et les boutons descendent sous le doigt | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 42 | ecran: 43, Sons / Acid 303 | je voulais: ajouter une ligne acide par « + Piste » | j'ai touché: « Acid 303 La basse qui couine de l'acid house, case par case » | attendu: une piste neuve, ou « tu l'as déjà » | obtenu: la page Acid que j'avais déjà, sans un mot | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 50 | ecran: 51 à 55, Synthé / Notes | je voulais: trouver « Écris-moi une ligne » | j'ai touché: bouton « Notes » puis défilement | attendu: le bouton magique avec les notes | obtenu: introuvable là ; ce qui s'en approche est « Écrire une mélodie pour moi », dans « + Piste » | gestes pour m'en sortir: 7 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Sons / Batterie : 2
  - Sons / Acid 303 (cases, réglage du pas, SON, boutons) : 3 à 41, 43 à 46, 70, 73 à 76, 86
  - Nom du son (garder) : 33 à 37
  - Ajouter une piste : 42, 45, 57, 77
  - Guide : 47, 48
  - Synthé / Clavier : 50
  - Synthé et Mélodie / Notes : 51 à 56, 58 à 62, 64, 68, 69, 78 à 80, 85
  - Étiquettes du « ? » : 63, 81 à 84
  - Plus : 65
  - Aide : 66
  - Structure / Parties : 67
  - Renommer le son : 71, 72
maladresses:
  - geste: 38 | touché « Au hasard » par erreur juste après avoir gardé mon son : le son est remplacé | aidé : « Annuler » rend « Acide du chef » en 1 geste (écran 40)
  - geste: 72 | quitté « Renommer le son » en plein milieu avec le retour du téléphone | aidé : la fenêtre se ferme, l'ancien nom et tous les réglages sont intacts (écran 73)
fonctions:
  - fonction: SYN-004 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 3 | preuve: #2 | pourquoi: l'onglet Acid 303 est déjà dans le morceau, trouvé tout de suite ; par « + Piste » (#42, #45) rien ne s'ajoute et rien ne l'explique
  - fonction: RYT-058 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #5 | pourquoi: ligne écrite en un toucher (aussi #9, #11), mais elle remplace l'ancienne sans le dire et on ne peut pas comparer plusieurs lignes, seulement « Annuler »
  - fonction: RYT-059 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #7 | pourquoi: densité (#4) et longueur (#7) sont à côté du bouton ; la densité est en %, jamais en nombre de notes : 63 % a donné 5 notes puis 3 dans la mesure 1
  - fonction: RYT-061 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #14 | pourquoi: mesure 1/2 (#13) et « Suivre » (#16) clairs, copie exacte ; mais la copie écrase la mesure 2 sans message, et la flèche change de sens avec la lecture quand « Suivre » est allumé
  - fonction: RYT-070 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 2 | preuve: #27 | pourquoi: les neuf boutons sont lisibles et tournent, mais le premier tour après un son tout prêt fait sauter la page et perdre le nom du son de départ
  - fonction: RYT-074 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #25 | pourquoi: familles Classiques / Sales / Doux claires une fois la flèche ← comprise ; « Carré saturé » pris en un toucher
creation: finie | ce que j'ai fait: 3 lignes écrites par l'appli, gardé la 2e (2 mesures), recopié la mesure 1 sur la 2, mis un Sol accentué au pas 21, son « Carré saturé » retouché (Coupure 48, Env. 79, Volume 35) et gardé sous « Acide du chef » ; tout était encore là à l'écran 86
note-navigation: 3 | meilleur ecran: Acid 303, le haut (densité, « Génère-moi un pattern », longueur) | pire ecran: le « ? » du haut (étiquettes mal placées, bouton de sortie caché par un message) | phrase: Tout se rattrape avec « Annuler », ça me rassure ; mais la page bouge toute seule sous mon doigt et l'appli ne dit pas toujours ce qu'elle vient de remplacer.
abandon: jamais
incidents-banc:
  - geste: 85 | attente: 0 | vu: verdict du banc à la fin : mission synthe « non (aucune piste de synthé avec des notes) ». Ce que j'ai vu : les 3 buts faits sur le 303 (son choisi #25, réglages changés #29-31, son gardé #37). La seule piste de synthé avec des notes était la mélodie écrite par l'appli, que j'ai moi-même annulée (#78, #79).
  - geste: 34 | attente: 0 | vu: « ecris » n'a rien écrit, champ sans curseur ; il faut toucher le champ d'abord. Pareil dans « Renommer le son » (#71), où je n'ai pas insisté : aucun nouveau nom n'a donc été écrit avant de quitter.
  - geste: 72 | attente: 0 | vu: trace « BrokenPipeError » causée par mon « head » derrière la commande, pas par l'appli ni par le banc ; le geste a bien été joué
  - geste: 0 | attente: 0 | vu: numéros : « geste » = le #N de la ligne « > » du journal ; l'écran obtenu porte le numéro N+1. Aucun gel.
  - geste: 0 | attente: 0 | vu: écarts de conduite : plusieurs fois 2 ou 3 commandes envoyées dans une même réponse (jouées dans l'ordre), donc sans avoir lu l'écran entre deux ; sorties souvent filtrées avec grep ; 2 images refusées par le plafond (écrans 19 et 30) ; images 61, 62 et 63 prises à un geste d'écart
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : cat, head, ls, grep sur la consigne, le brief et ETAT.md (résultats du lot E vus au début) ; grep, tail et cat sur journal.txt et mesures.json de mon siège ; lecture des images ; un petit bout de Python pour écrire ce rapport. Aucun code de l'appli lu.
defauts:
  - geste: 27 | ecran.vu: 28 | cible: texte « Coupure » | geste.type: glisse
    attendu: le bouton tourne, le reste ne bouge pas | obtenu: la liste des sons repasse de « Sales » (Carré saturé) à « Classiques », tous les boutons descendent d'environ 99 points sous le doigt, le nom du son de départ disparaît ; pareil avec « Env. »
    symptome: perdu | gravite: finition | revu: oui: ecran 30 | banc?: non | promesse: -
  - geste: 78 | ecran.vu: 79 | cible: texte « Mélodie écrite : 4 mesures dans la tonalité du morceau, dans la partie A. « Annuler » la retire. » | geste.type: touche
    attendu: le message part quand j'ai annulé la mélodie | obtenu: il reste affiché alors que la mélodie est retirée ; le suivre et toucher encore « Annuler » défait une autre action (ici, la première mélodie)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 80 | banc?: non | promesse: P053
  - geste: 57 | ecran.vu: 62 | cible: bouton (étincelles) «   Écrire une mélodie pour moi » | geste.type: touche
    attendu: 4 mesures, comme annoncé avant et après | obtenu: 8 mesures remplies, « Boucle 8 mes. », et la partie passe de 2 à 8 mesures
    symptome: texte-faux | gravite: finition | revu: oui: ecran 78 | banc?: non | promesse: P053
  - geste: 77 | ecran.vu: 78 | cible: bouton (étincelles) «   Écrire une mélodie pour moi » | geste.type: touche
    attendu: une autre mélodie, pour choisir celle qui me plaît | obtenu: une piste « Mélodie 2 » avec, à l'image, le même dessin de 32 notes que la première, sans rien en dire
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P053
  - geste: 81 | ecran.vu: 83 | cible: bouton « Masquer les étiquettes » | geste.type: touche
    attendu: les étiquettes s'en vont | obtenu: rien : le message « Mélodie écrite… » est posé sur le bouton ; il faut d'abord toucher « Compris »
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 63 | cible: texte « Volumes » | geste.type: touche
    attendu: chaque étiquette au-dessus de son onglet | obtenu: « Tes pistes » est au-dessus de Mix, « Volumes » au-dessus de Live, « Jouer en direct » plus haut, vers Partager ; aucune étiquette visible au-dessus de Plus
    symptome: incompris | gravite: finition | revu: oui: ecran 81 | banc?: non | promesse: -
  - geste: 42 | ecran.vu: 43 | cible: « Acid 303 La basse qui couine de l'acid house, case par case » | geste.type: touche
    attendu: une piste ajoutée, ou un mot disant qu'elle existe déjà | obtenu: retour sur la page Acid 303 déjà là, aucun message
    symptome: rien | gravite: finition | revu: oui: ecran 46 | banc?: non | promesse: -
  - geste: 5 | ecran.vu: 6 | cible: bouton « Génère-moi un pattern » | geste.type: touche
    attendu: le bouton reste sous le doigt pour essayer une autre ligne | obtenu: la page glisse seule : bouton à moitié coupé, puis tout à fait hors écran la fois suivante
    symptome: perdu | gravite: contourne-en-1-gestes | revu: oui: ecran 10 | banc?: non | promesse: P053
  - geste: 17 | ecran.vu: 18 | cible: texte « Touche un pas pour le modifier. » | geste.type: touche
    attendu: voir ce que mon toucher a changé | obtenu: la vue saute à la mesure 1 et le réglage du pas est sous le bas de l'écran ; la note avait pourtant été posée
    symptome: perdu | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 14 | ecran.vu: 15 | cible: texte « Copier → 2 » | geste.type: touche
    attendu: un mot du genre « mesure 1 copiée, Annuler la rend », car la mesure 2 avait des notes | obtenu: mesure 2 écrasée sans message ; il faut aller la voir pour le savoir
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 24 | vu: « Chercher un son (caisse, conga, sirène…) » dans les sons du 303 | attendu: des exemples de sons acides
  - ecran: 23 | vu: « Enregistrer les boutons », « Garder ce son » et « Enregistrer » tout proches | attendu: des noms qui disent lequel garde le son et lequel enregistre les mouvements
  - ecran: 58 | vu: « dans la tonalité du morceau » alors que l'écran propose Mi majeure / Do♯ mineure et que ma ligne acide est en « BASE DO » | attendu: que l'appli dise quelle tonalité elle a prise
