code testé : dee2a89e7d9c2b11f7625672a74258c97a915a59
joué par : sous-agent neuf
siege: b | profil: t11-Bb debutant-motive-tablette | lang: fr | device: tablet8 | font: 100 | mode: simple
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P030 | texte: MES PISTES · Batterie · Basse · Piano · Mélodie · Souffle montant | ecran: 7 | tenue: oui | pourquoi: le morceau Pop créé a rythme, basse, accords et mélodie écrits et joue tout de suite
promesse: id=P034 | texte: Touche un son : il remplace celui de cette piste dans tout le morceau. | ecran: 9 | tenue: oui | pourquoi: un toucher sur « Cloche » change le son de Mélodie, toast « Nouveau son : Cloche »
promesse: id=P038 | texte: Fait : énergie 1 sur S · Couplet doux | ecran: 41 | tenue: oui | pourquoi: Dupliquer + « Celle-ci seulement » + Renommer + Énergie marchent, la partie « S · Couplet doux × 1 · 8 mes. » reste visible
promesse: id=t11-Bb-1 | texte: Sortie | ecran: 46 | tenue: non | pourquoi: sur tablette la tranche « Sortie » du Mix est coupée sous le bouton ›, la grille des notes n'a qu'environ 100 px, la puce « Souffle mon » est coupée
oeil-neuf: q1 | ecran: 50 | image: 50 | les +/− des lignes « C · Refrain 1 mes. » ont l'air touchables mais sont grisés sans explication ; le reste correspond
oeil-neuf: q6 | ecran: 50 | image: 50 | « ✓ Sauvegardé » prouve l'action, mais la partie « S · Couplet doux » n'est plus à l'écran (liste défilée) et rien ne dit où aller ensuite
oeil-neuf: q9 | ecran: 50 | image: 50 | la première ligne de la liste est coupée sous la barre du haut (« × 1 · 4 mes. » tronqué), la dernière « I · Refrain 3 » coupée par le Guide
hesitations:
  - ecran: 12 | cherchais: comment changer les notes de la piste Mélodie | regarde: « Enregistrer ma mélodie » a créé une nouvelle piste « Ma mélodie Cloche » au lieu de modifier Mélodie
  - ecran: 31 | cherchais: une preuve que « Dupliquer » a marché | regarde: une ligne « B · Couplet » identique, sans message, puis un choix « jouée 3 fois » à deviner
  - ecran: 29 | cherchais: où est mon refrain | regarde: des morceaux de refrain de 1, 6, 1, 7 et 1 mesures
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: outils hors human-act : ls du dossier du tour, cat du brief et des consignes (lecture des consignes), sortie coupée par head (BrokenPipe sans effet)
defauts:
  - geste: 46 | ecran.vu: 46 | cible: Sortie | geste.type: touche
    attendu: sur tablette toutes les tranches du Mix tiennent à l'écran | obtenu: la tranche « Sortie » est coupée à droite sous un bouton › orange, et ~300 px restent vides sous les tranches
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t11-Bb-1
  - geste: 19 | ecran.vu: 20 | cible: Notes | geste.type: touche
    attendu: la grille des notes occupe la tablette | obtenu: la grille n'a qu'environ 100 px au-dessus du Guide, les rangées La♯/La/Sol♯ sont cachées, il faut défiler
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 27 | banc?: non | promesse: t11-Bb-1
  - geste: 11 | ecran.vu: 11 | cible: Acid 303 Boucle acide | geste.type: touche
    attendu: les pistes du Clavier sont celles de MES PISTES | obtenu: une 7e piste « Acid 303 » apparaît dans le Clavier mais ni dans MES PISTES ni dans le Mix ; touchée, elle ouvre une ligne acide vide
    symptome: incompris | gravite: finition | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 18 | cible: Enregistrer ma mélodie | geste.type: touche
    attendu: modifier la mélodie de la piste Mélodie | obtenu: une nouvelle piste « Ma mélodie Cloche » est créée, la Mélodie reste la même
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: Dupliquer | geste.type: touche
    attendu: une copie nommée et un message | obtenu: une ligne « B · Couplet » identique sans message ; il faut ensuite choisir « Celle-ci seulement » pour avoir « S · Couplet 2 » (lettre S inattendue)
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: P038
  - geste: 29 | ecran.vu: 29 | cible: C · Refrain 1 mes. | geste.type: glisse
    attendu: un refrain = une ligne | obtenu: refrains éclatés en lignes de 1, 6, 1, 7 et 1 mesures, leurs + et − grisés alors que le menu propose « Longueur + »
    symptome: incompris | gravite: finition | revu: oui: ecran 50 | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: Nouveau son : Cloche | geste.type: touche
    attendu: voir mon morceau après le choix du son | obtenu: le Guide s'ouvre tout seul en grand et couvre l'écran ; le toast cache la ligne Basse
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: t11-Bb-1
  - geste: 11 | ecran.vu: 11 | cible: Ici, La mineur | geste.type: touche
    attendu: les notes de La mineur jouables | obtenu: Do, Ré, Fa et Sol sont grisés « Hors de la gamme du morceau » alors que Do est dans La mineur
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 22 | cible: Sol | geste.type: touche
    attendu: une note posée ou un message | obtenu: rien ne se pose sur la rangée Sol, aucun message
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 41 | cible: ■ cette partie | geste.type: touche
    attendu: un seul bouton lecture/arrêt | obtenu: « ■ cette partie » en haut et « ▶ le morceau » en bas avec des états différents, plus « ■ Arrêter » dans le Mix
    symptome: incompris | gravite: finition | revu: oui: ecran 46 | banc?: non | promesse: -
