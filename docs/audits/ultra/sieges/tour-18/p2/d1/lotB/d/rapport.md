code testé : 286cb39bb3f6c82fce4bef4bcd1594098b5ea126
joué par : sous-agent neuf

```
siege: d | profil: t182-Bd | lang: fr | device: phone | font: 100 | mode: simple
mission: synthe | buts: son, regle, garde
promesse: id=P053 | texte: « Écris-moi une ligne » | ecran: 34 | tenue: oui | pourquoi: trois appuis, trois lignes différentes écrites (écrans 34, 36, 62), cases gardées intactes ; « Écrire une mélodie pour moi » a aussi écrit une piste Mélodie de 32 notes (écrans 66-67), mais 8 mesures au lieu des 4 annoncées ; les deux autres boutons (« Génère-moi… ») pas rencontrés
perdu:
  - geste: 5 | ecran: 5 (Son de : Synthé, Basses) | je voulais: un son acide 303 pour ma ligne | j'ai touché: icône♪ « Son » | attendu: un son acide dans la liste | obtenu: une longue liste de basses sans rien d'acide ; c'est « + Piste » qui avait « Acid 303 » | gestes pour m'en sortir: 5 | genre: introuvable
  - geste: 8 | ecran: 8 (Clavier) | je voulais: remonter aux familles de sons (flèche ← en haut de la liste) | j'ai touché: retour | attendu: la liste des familles | obtenu: tout le panneau s'est fermé | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 23 | ecran: 23 (Acid 303, cases) | je voulais: choisir la case 3 pour la garder | j'ai touché: bouton « Ré# ⌒ » [coupé] | attendu: la case choisie, sa note intacte | obtenu: la note est passée à Mi | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 34 | ecran: 34 (Acid 303, cases) | je voulais: une ligne bien remplie | j'ai touché: bouton (étincelles) « Écris-moi une ligne » | attendu: à « Nombre de notes 80 % », presque toutes les cases remplies | obtenu: 5 cases sur 16, dont mes 3 gardées | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 34 | ecran: 34 (Acid 303, cases) | je voulais: lire la ligne écrite | j'ai touché: rien | attendu: chaque signe expliqué sous les cases | obtenu: « ↑ » et « ↑↑ » pas expliqués ; j'ai deviné « octave » en voyant « Octave +1 » plus bas (écran 40) | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 37 | ecran: 37 (Acid 303) | je voulais: écouter ma nouvelle ligne | j'ai touché: texte « Annuler » (à la place de bouton ▶ « cette partie ») | attendu: la lecture démarre | obtenu: ma ligne a disparu, pas de lecture | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 54 | ecran: 54 à 61 (Acid 303) | je voulais: remonter du réglage du son au bouton « Écris-moi une ligne » | j'ai touché: glissements vers le bas | attendu: un ou deux gestes | obtenu: 4 glissements : le bouton magique, les cases et le son sont sur une très longue page | gestes pour m'en sortir: 4 | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 2
  - Rythme : 3
  - Clavier (piste Synthé) : 4
  - Son de : Synthé (Basses, puis Instruments réels) : 5
  - Ajouter une piste : 9
  - Acid 303 (écriture et longueur) : 10
  - Acid 303 (cases et panneau CASE) : 11
  - Acid 303 (octave et note de base) : 40
  - Acid 303 (son, Classiques) : 44
  - Garder ce son : 48
  - Acid 303 (son, Favoris) : 53
  - Clavier (piste Mélodie) : 66
  - Notes (grille) : 67
maladresses:
  - geste: 49 | parti avec retour au milieu de « Garder ce son » | oui : la fenêtre se ferme, mes réglages (Coupure 43) sont restés
  - geste: 56 | touché une case déjà gardée (La 🔒) | en partie : la note a changé malgré le cadenas (La#), mais « Annuler » l'a remise et l'a dit (« Annulé : les notes »)
fonctions:
  - fonction: RYT-058 | trouvee: seul | gestes: 6 | marche: oui | facile: 3 | faite: 3 | preuve: #34 | pourquoi: cherché d'abord dans « Son », trouvé par « + Piste » ; écrit bien une ligne, mais 80 % n'a donné que 2 notes de plus la première fois et « ↑ » n'est pas expliqué
  - fonction: RYT-064 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #13 | pourquoi: petit piano sous les cases, très clair ; mais retoucher une case déjà remplie change sa note sans prévenir
  - fonction: RYT-065 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #30 | pourquoi: « Note » éteint (« Silence ») puis rallume avec le même Do (#31)
  - fonction: RYT-066 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #17 | pourquoi: « Plus fort » (#14) et « Glisse » sont côte à côte, ⌒ s'affiche ; après l'écriture automatique ma glissade gardée partait vers une case vide
  - fonction: RYT-068 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #22 | pourquoi: cadenas bien visible, 3 cases gardées intactes après 3 écritures ; mais un simple toucher change quand même une case gardée (#56)
  - fonction: RYT-069 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #42 | pourquoi: « Note de base » avec − et +, il faut descendre sous le petit piano ; de Do à Ré, toutes les cases ont suivi (écran 43)
creation: finie | ce que j'ai fait: ligne acide d'une mesure, 5 notes posées à la main, 3 gardées (Ré, Fa qui glisse, La), le reste écrit par l'appli, base montée en Ré, son Squelchy retouché et gardé sous « Acide club », plus une mélodie écrite par l'appli
note-navigation: 3 | meilleur ecran: Acid 303, cases avec le panneau CASE | pire ecran: Acid 303 juste après « Écris-moi une ligne » (message par-dessus ▶) | phrase: « Poser mes notes, c'est du gâteau ; mais je veux écouter et l'appli me retire ma ligne. »
abandon: jamais
incidents-banc:
  - geste: 11 | attente: 0 | vu: faute du testeur : deux commandes envoyées dans le même tour (un glissement et « regarde image ») ; écran resté cohérent, pas refait ensuite
  - geste: 59 | attente: 0 | vu: « Compris » du message « Son gardé dans tes favoris » touché deux fois (écrans 59 et 60) : le banc répond « un autre élément est dessiné par-dessus ce point », alors que l'image montre « Compris » au-dessus ; le message est resté affiché de l'écran 53 à l'écran 65 (non compté comme défaut)
  - geste: 68 | attente: 0 | vu: le banc conclut « mission synthe : partielle (un son sur une seule piste avec des notes (1 piste(s) de synthé jouée(s))) » ; à l'écran j'ai vu les trois buts : son choisi (Squelchy, 46), réglage changé pendant la lecture (Coupure 25 → 43, 47), son gardé sous « Acide club » (53)
  - geste: 68 | attente: 0 | vu: outils hors human-act.py : lecture de la consigne et liste de mon dossier au départ, affichage de mes 5 images, écriture de ce rapport
  - geste: 68 | attente: 0 | vu: numérotation : le banc n'affiche pas de « #N », seulement « écran N » ; ici geste N = le geste qui a donné l'écran N
defauts:
  - geste: 37 | ecran.vu: 36 | cible: texte « Annuler » @ 505,42 | geste.type: touche
    attendu: après « Écris-moi une ligne », toucher ▶ « cette partie » en haut à droite lance l'écoute | obtenu: le message « Nouveau pattern : il remplace l'ancien. » recouvre ▶/■ et son « Annuler » tombe pile dessus : la ligne neuve est retirée, rien ne se lance (image écran 62)
    symptome: cache
    gravite: contourne-en-2-gestes | revu: oui: ecran 63 | banc?: non | promesse: P053
  - geste: 23 | ecran.vu: 22 | cible: bouton « Ré# ⌒ » [coupé] @ 197,316 | geste.type: touche
    attendu: toucher une case remplie la choisit, pour la garder ou l'accentuer, sans changer sa note | obtenu: la note monte d'un demi-ton à chaque fois (Ré# → Mi, Do → Do#), même sur une case gardée par le cadenas (La 🔒 → La# 🔒)
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 26 et ecran 56 | banc?: non | promesse: -
  - geste: 66 | ecran.vu: 66 | cible: texte « Mélodie écrite : 4 mesures dans la tonalité du morceau, dans la partie A. « Annuler » la retire. » | geste.type: touche
    attendu: une mélodie de 4 mesures, comme annoncé avant et après | obtenu: la boucle fait « 8 mes. », des notes sont dessinées jusqu'à la mesure 8 et la partie A est passée de 1 à 8 mesures (« mesure 1/8 »)
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P053
  - geste: 34 | ecran.vu: 34 | cible: curseur [coupé, état « 80 % », à 80 %, poignée @ 441,296] | geste.type: touche
    attendu: « Nombre de notes 80 % » remplit à peu près 80 % des cases | obtenu: 5 cases sur 16 dont mes 3 gardées ; 9 sur 16 aux deux essais suivants
    symptome: incompris
    gravite: finition | revu: oui: ecran 36 et ecran 62 | banc?: non | promesse: P053
  - geste: 36 | ecran.vu: 36 | cible: bouton « Ré ↑↑⌒ » @ 325,700 | geste.type: touche
    attendu: la phrase sous les cases explique tous les signes | obtenu: elle explique la couleur, ⌒ et –, mais ni ↑ ni ↑↑ (« ? » pas ouvert)
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 62 | banc?: non | promesse: -
mots-faux:
  - ecran: 34 | vu: Nouveau pattern : il remplace l'ancien. | attendu: Nouvelle ligne écrite, tes cases gardées n'ont pas bougé.
```
