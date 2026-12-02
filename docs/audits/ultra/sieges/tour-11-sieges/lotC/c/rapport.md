code testé : 20d57f7a1c48d3a2ac0525e27827d4172befd5f4
joué par : sous-agent neuf
siege: c | profil: t11-Cc | lang: it | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo (atteints tous les trois : chap1 écran 26, chap3 écran 96, Bravo final écran 166, 166 gestes)
promesse: id=P059 | texte: « Bravo, ce l'hai fatta! » / « Riuscito » / « Fatto » | ecran: 15 | tenue: oui | pourquoi: chaque pas réussi affiche Bravo puis Riuscito, l'en-tête passe à « Fatto » (15, 33, 111)
promesse: id=P061 | texte: « Bravo, il tuo brano è finito! Puoi riascoltarlo tutto e continuare a cambiarlo. » | ecran: 166 | tenue: oui | pourquoi: après l'export du chap. 13, trophée + « Tutorial finito: bravo! »
promesse: id=P062 | texte: « Mostrami » → « Fatto! Il colore del brano è scelto. » | ecran: 17 | tenue: oui | pourquoi: l'appli a fait le geste seule (Do puis Fa Maggiore), puis « Ecco. Rimetto com'era… » a tout remis (voulu)
promesse: id=P020 | texte: (phrase « ↶ ↷ Annulla e ripristina… » jamais affichée) | ecran: 52 | tenue: oui | pourquoi: Annulla a retiré le dernier coup de rullante et rouvert le pas, Ripristina l'a remis avec son Bravo (52-53) ; le texte de la promesse n'est pas vu
oeil-neuf: q1 | ecran: 166 | image: 166 | tout ce qui semble touchable l'est (3 gros boutons, Capitoli, ⌄, onglets) ; le formulaire d'export grisé derrière le panneau reste touchable sans en avoir l'air
oeil-neuf: q6 | ecran: 166 | image: 166 | preuve claire : trophée + « Bravo, il tuo brano è finito! » ; suite proposée : Ascolta il mio brano / Ricomincia / Chiudi il tutorial
oeil-neuf: q9 | ecran: 166 | image: 166 | rien de coupé dans le panneau ; « Pronto a condividere? » est à moitié caché sous la barre du haut
hesitations:
  - ecran: 3 | cherchais: le style lo-fi | regarde: une quarantaine de styles sans recherche, lo-fi trouvé après 4 défilements (écrans 3-7)
  - ecran: 101 | cherchais: une preuve que la 1re note de basse est posée | regarde: aucun compteur « 1/3 », seule la couleur de la note change
  - ecran: 152 | cherchais: la cassa à effacer (consigne « cassa e rullante ») | regarde: seule la piste Rullante est montrée, et la retirer suffit à finir le chapitre
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: brief et consignes lus avec cat (Read), comme le demandait l'appelant ; aucun gel, chaque réponse disait « Siège lotC/c »
defauts:
  - geste: 9 | ecran.vu: 10 | cible: « Scarica il kit Lo-fi hip-hop (3 MB) » | geste.type: touche
    attendu: voir le téléchargement aller jusqu'au bout | obtenu: 0 %, le pas est coché et l'état disparaît au pas suivant ; fin jamais confirmée
    symptome: incompris | gravite: finition | revu: non | banc?: fichier | promesse: -
  - geste: 60 | ecran.vu: 70 | cible: « Tocca a te » (hi-hat, chap. 3) / « Lo faccio io » | geste.type: touche
    attendu: un pas Facile court, ou un raccourci | obtenu: 22 cases hi-hat à toucher une à une ; « Lo faccio io » ouvre seulement l'outil ; ~60 gestes pour le chap. 3
    symptome: lent | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 40 | ecran.vu: 41 | cible: en-tête « Capitolo 3/13 · Passo 1/6 · Facile » | geste.type: touche
    attendu: le numéro de pas suit la consigne | obtenu: reste « Passo 1/6 » alors que la consigne passe aux cases de cassa ; même chose écran 107 (« Passo 1/3 » après la piste Melodia)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 107 | banc?: non | promesse: P059
  - geste: 95 | ecran.vu: 96 | cible: « Capitolo 3/13 · Fatto · Facile » | geste.type: touche
    attendu: « Bravo, capitolo finito! » comme aux chap. 1, 2, 4, 5 | obtenu: en-tête « Fatto » sans message de fin ; idem chap. 7 (écran 132) et 11 (156)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 132 | banc?: non | promesse: P059
  - geste: 28 | ecran.vu: 31 | cible: curseur swing (chap. 2) | geste.type: glisse
    attendu: atteindre la valeur demandée en glissant | obtenu: glissement 135→240 = 27 %, petit glissement ignoré ; atteint 33 % avec « + » touché 5 fois
    symptome: incompris | gravite: contourne-en-6-gestes | revu: non | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: « A tempo 50% » | geste.type: touche
    attendu: puce lisible en entier | obtenu: coupée au bord droit ; « + Traccia » aussi coupé (écran 100)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 100 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 21 | cible: « Mostrami » | geste.type: touche
    attendu: après la démonstration, retrouver le panneau du tuto ouvert | obtenu: le travail montré est défait et le panneau revient replié : un geste de plus pour le rouvrir
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: P062
  - geste: 157 | ecran.vu: 158 | cible: « Tocca a te: alza ciò che deve sentirsi, abbassa ciò che disturba. » | geste.type: touche
    attendu: une seule consigne | obtenu: bandeau du Mix (« alza… ») au-dessus et tuto « abbassa Accordi e Melodia » en bas, deux consignes à la fois
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 164 | ecran.vu: 165 | cible: « Il mio brano Salvato » | geste.type: touche
    attendu: le projet garde son nom « Il mio progetto 1 » | obtenu: après l'export, le titre du projet devient « Il mio brano » (nom du fichier)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 166 | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: « 120 Tempo » | geste.type: touche
    attendu: un tempo lo-fi (vers 84) pour un projet créé depuis le style lo-fi | obtenu: 120 ; c'est le tuto qui le fait régler à la main (écran 15)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 1 | vu: Benvenuto! | attendu: Benvenuta! (ou neutre)
  - ecran: 123 | vu: Aggiungili in ordine | attendu: Aggiungile in ordine (le parti)
  - ecran: 162 | vu: Pronto a condividere? | attendu: Pronta (ou neutre)
