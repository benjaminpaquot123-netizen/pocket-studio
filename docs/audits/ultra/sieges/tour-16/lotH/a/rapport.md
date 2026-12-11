code testé : 08c36f0c294516bb044b349b237c23a99fd04b5c
joué par : sous-agent neuf
siege: a | profil: t16-Ha | lang: de | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P055 | texte: Bevor es losgeht: Das Kit ist das von House, die Sounds der Drum-Machine 909 und das Pad „Rim“ der 707. … Alles ist bereit: Du musst nichts einstellen. | ecran: 26 | tenue: non | pourquoi: le texte est là, mais au chapitre 1 (écran 11) l'appli m'avait demandé « Kit House laden (2 MB) » / « Später » : j'ai dû régler le kit moi-même
promesse: id=P059 | texte: Geschafft Nächster Schritt / Bravo, Kapitel geschafft! | ecran: 20 | tenue: oui | pourquoi: chaque pas et chaque chapitre (1, 2, 3, 5…12) se termine par « Geschafft » ou « Bravo, Kapitel geschafft! » (sauf fin du chapitre 4, voir défauts)
promesse: id=P060 | texte: Meinen Song anhören | ecran: 123 | tenue: pas vue | pourquoi: vu à chaque fin de chapitre (écrans 123, 173, 184, 207), mais la fin du tuto (chapitre 15) n'est pas atteinte dans le budget (arrêt au chapitre 12/15, écran 220)
hesitations:
  - ecran: 27 | cherchais: comment passer à 2 mesures | regarde: la grille dit « Studio-Kick · Noch 4 gestrichelte Kästchen hier » alors que le tuto dit « Tippe auf „Auf 2 Takte umstellen“ » : deux consignes en même temps
  - ecran: 112 | cherchais: comment écrire la mesure 4 de la basse | regarde: « Schreib Takt 4 » alors que seule la mesure 1 existe ; rien ne dit de toucher « Kopieren »
  - ecran: 134 | cherchais: la note la plus grave de l'accord à toucher | regarde: dans la mesure 3, les accords en pointillé ne montrent que la note du haut
abandon: jamais (budget épuisé au chapitre 12/15, but « bravo » de fin de tuto pas atteint)
incidents-banc:
  - geste: 18 | attente: 0 | vu: pas un défaut du banc : mon propre « | head » a coupé la sortie (BrokenPipe), le geste a bien été joué
  - geste: 0 | attente: 0 | vu: outils hors human-act.py : cat (brief et consignes, comme demandé), Read sur les images rendues par « regarde image », grep pour filtrer les sorties
defauts:
  - geste: 112 | ecran.vu: 112 | cible: Du bist dran: Schreib Takt 4: D wie Takt 3, dann E und G, um zu A zurückzukehren. | geste.type: touche
    attendu: la consigne dit de toucher « Kopieren » pour créer les mesures 2 à 4 (et une 2e fois), « Zeig's mir » montre la mesure 4 | obtenu: seule la mesure 1 existe, « Zeig's mir » rejoue la mesure 1, après les notes de la mesure 4 le pas ne se valide pas ; il faut un 2e « Kopieren » trouvé au hasard
    symptome: sans-aide | gravite: contourne-en-6-gestes | revu: oui: ecran 133 | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 11 | cible: Kit House laden (2 MB) | geste.type: touche
    attendu: le kit House est déjà prêt (« Du musst nichts einstellen ») | obtenu: au chapitre 1 l'appli demande de charger le kit (ou « Später »), sans confirmation après chargement
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P055
  - geste: 5 | ecran.vu: 5 | cible: Tutorial Trance (Einfach) | geste.type: retour
    attendu: après un mauvais style (Trance au lieu de House), « retour » ramène au choix du style | obtenu: retour à l'accueil, 5 gestes pour revenir au choix du style (l'explication de l'écran 9 est claire)
    symptome: perdu | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 11 | cible: Tutorial Trance | geste.type: touche
    attendu: après avoir choisi House, aucun message sur Trance | obtenu: un message parle encore du tuto Trance juste après le choix de House
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 101 | ecran.vu: 101 | cible: Hör dir jetzt das Beispiel an, um den Schritt abzuschließen | geste.type: touche
    attendu: une fois « Erledigt », la consigne disparaît et un écran « Bravo, Kapitel geschafft! » ferme le chapitre 4 | obtenu: la vieille consigne reste affichée, et « Weiter » saute au chapitre 5 sans écran Bravo
    symptome: texte-faux | gravite: finition | revu: oui: ecran 171 | banc?: non | promesse: P059
  - geste: 147 | ecran.vu: 147 | cible: Tippe auf „Melodie-Spur erstellen“ | geste.type: touche
    attendu: la consigne passe au pas suivant quand la piste est créée | obtenu: la consigne demande encore de créer la piste déjà créée
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 138 | ecran.vu: 138 | cible: Hier tippen | geste.type: touche
    attendu: un bouton nommé et visible pour aller à la mesure 4 | obtenu: le bouton « Hier tippen » ne se voit que sur l'image, absent de la liste lue de l'écran ; je l'ai trouvé par hasard
    symptome: sans-nom | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 217 | ecran.vu: 217 | cible: Becken im Drop · 1/2 | geste.type: touche
    attendu: le compteur monte (2/2) puis le pas se valide | obtenu: le compteur repasse de « 2/2 » à « 1/2 » et demande le Drop 2, sans dire pourquoi
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 61 | ecran.vu: 61 | cible: Hi-Hat | geste.type: touche
    attendu: un moyen rapide (copier, glisser) pour poser les hi-hats | obtenu: 24 touches une à une (écrans 61 à 86), long et lassant pour un débutant
    symptome: lent | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 106 | ecran.vu: 106 | cible: A♯3 / H2 | geste.type: touche
    attendu: noms de notes d'une seule façon (allemand H/B partout, ou anglais partout) | obtenu: « A♯3 » et « H2 » mélangés, alors qu'ailleurs on lit B et E♭ ; la piste « Akkorde Hoover » s'appelle aussi autrement que le chapitre « Das Piano »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 131 | banc?: non | promesse: -
mots-faux:
  - ecran: 26 | vu: Das Kit ist das von House | attendu: Das Kit ist das House-Kit
  - ecran: 40 | vu: Loop von 2 Takte | attendu: Loop von 2 Takten
  - ecran: 55 | vu: eins zwischen jeder Kick | attendu: eins zwischen zwei Kicks
  - ecran: 99 | vu: Dein Ergebnis ist gehört | attendu: Du hast dein Ergebnis gehört
  - ecran: 21 | vu: sanft und etwas jazzig / etwas traurig, aber sanft | attendu: une seule description de Dorisch
  - ecran: 117 | vu: zur… | attendu: texte du panneau du tuto entier, pas coupé
