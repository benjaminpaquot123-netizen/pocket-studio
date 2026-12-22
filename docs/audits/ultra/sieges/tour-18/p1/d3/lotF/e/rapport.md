code testé : 25b9225dd56af352bc6095356958546b65c1ca10
joué par : sous-agent neuf
siege: e | profil: t181-Fe | lang: fr | device: tablet8 | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: Pad Live NOUVEAU Des pads prêts à jouer, tes sons, des effets live. Ça sonne tout de suite. | ecran: 1 | tenue: oui | pourquoi: le premier pad touché (Klaxon) a sonné, après une courte attente « Préparation des pads prêts à jouer… » ; l'écran dit « effets live », pas « effets de scène »
promesse: id=P064 | texte: Le bouton au nom du style (▾) remplit la page affichée avec les sons d'un autre style. Juste après, « Annuler » apparaît sous les pads quelques secondes et remet la page comme avant. L'étoile « Défi » lance un défi. | ecran: 34 | tenue: oui | pourquoi: Trap a rempli la page (écran 9), Annuler a remis Fête (écran 10), l'étoile a ouvert « Défi 1 · Boum boum » (écran 91)
perdu:
  - geste: #21 | ecran: 22, Changer le son (pad vide) | je voulais: enregistrer ma voix sur un pad | j'ai touché: « + » d'un pad vide | attendu: un choix « Enregistrer (micro) » | obtenu: seulement des sons tout prêts | gestes pour m'en sortir: 20 | genre: introuvable
  - geste: #29 | ecran: 29, Bibliothèque de sons | je voulais: trouver le micro | j'ai touché: la recherche, « micro » | attendu: une piste vers l'enregistrement | obtenu: « Aucun son trouvé : essaie un autre mot… » | gestes pour m'en sortir: 12 | genre: cul-de-sac
  - geste: #47 | ecran: 47, Briques | je voulais: arrêter ma voix qui tournait | j'ai touché: « ■ Tout » | attendu: silence | obtenu: la voix continue | gestes pour m'en sortir: 3 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Pad Live : 2
  - Menu Pack : 8
  - Changer le son : 12
  - Plus (Pad Live) : 16
  - Réglages d'un pad : 17
  - Bibliothèque de sons : 23
  - Aides « ? » : 32
  - Live complet, Briques : 39
  - Pads live (Live complet) : 40
  - Que mettre sur le pad : 41
  - Enregistrement au micro : 42
  - Où mettre la prise : 84
  - Défi : 91
maladresses:
  - geste: #37 | touché à côté, là où un « ? » n'était plus | rien ne s'est passé, sans gravité
  - geste: #46 | quitté la page Pads pendant que ma voix tournait | pas aidé : elle continue, l'écran dit « ■ Arrêté », seul le ■ du haut la coupe
  - geste: #69 | quitté « Changer le son » du pad A10 au milieu, par retour | bien : retour aux pads, Caisse intacte
fonctions:
  - fonction: LIV-051 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: un toucher lance, le pad s'allume, un autre toucher arrête la boucle (#5, #6)
  - fonction: LIV-052 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 2 | preuve: #14 | pourquoi: écouter et Poser sont clairs, mais changer le son d'un pad « coup » le passe en « boucle » sans le dire (#66, #105)
  - fonction: LIV-053 | trouvee: aide | gestes: 27 | marche: oui | facile: 1 | faite: 2 | preuve: #41 | pourquoi: absent de Pad Live, trouvé seulement dans le Live complet (Pads, appui long) ; la voix part en boucle et s'appelle « Micro 15:36:23 »
  - fonction: LIV-055 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #20 | pourquoi: Vider est dans les curseurs du pad ; le pad se vide sans message
  - fonction: LIV-057 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #87 | pourquoi: « Tout couper » arrête la musique et tous les pads d'un coup ; mais ▶ lance aussi des pads que je n'avais pas allumés
  - fonction: LIV-073 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #8 | pourquoi: la page se remplit, un message le dit et Annuler la remet
creation: finie | ce que j'ai fait: pack Fête, ma voix sur A16, trois sons drôles sur A9 à A11 (Zap électrique, Sifflet, Triple laser), plus une sirène sur B8, un klaxon sur A12 et une prise de 4 mesures sur B7
note-navigation: 3 | meilleur ecran: Pad Live (tout se joue au premier toucher) | pire ecran: Live complet, Briques (dit « Arrêté » alors que ça joue) | phrase: Le pack et les sons, c'est un jeu d'enfant ; pour ma voix, j'ai dû fouiller toute la maison.
abandon: jamais
incidents-banc:
  - geste: #0 | attente: 0 | vu: verdict du banc à la fin : « mission padlive : partielle (premier son en 2 gestes (visé : 1)) » ; de mon côté : son au premier pad touché (#4), tout s'arrête (#85, #87), prise enregistrée (#83, #84)
  - geste: #2 | attente: 13 | vu: « Préparation des pads prêts à jouer… » (deux attentes, #2 et #3), puis les pads sont prêts
  - geste: #13 | attente: 0 | vu: l'écoute de Sirène de police dans la liste a donné « rien ne joue » ; pas refait, pas compté
  - geste: #28 | attente: 0 | vu: erreur BrokenPipe causée par mon « head », le geste est bien passé
  - geste: #55 | attente: 0 | vu: après ✕ dans le champ du nom, « ecris » n'a rien écrit (0/24) ; bon après avoir touché le champ (#58, #59) ; clavier du banc possible
  - geste: #0 | attente: 0 | vu: outils hors human-act.py : Bash (cat de la fiche et des consignes ; ls -la de d3, lotF et lotF/e, fait avant d'avoir lu l'interdit ; dans mon siège : cat, ls, tail, grep et sed sur rapport.md, notes.md, journal.txt et les cmd-*.txt, écriture de notes.md et rapport.md), Read (captures de mon siège) ; #5 et #6 envoyés dans une seule commande
defauts:
  - geste: #21 | ecran.vu: 22 | cible: « + » d'un pad vide de Pad Live | geste.type: appui-long
    attendu: pouvoir enregistrer ma voix sur ce pad | obtenu: seulement des sons tout prêts ; ni Plus, ni les curseurs, ni la bibliothèque, ni les aides lues ne parlent du micro ; il est dans Plus, Briques, Pads, appui long
    symptome: sans-aide | gravite: contourne-en-27-gestes | revu: non | banc?: non | promesse: P006
  - geste: #105 | ecran.vu: 106 | cible: « Poser » de « Klaxon dancehall » (pad A12, « coup » à l'écran 102) | geste.type: touche
    attendu: le nouveau son garde le réglage « coup » du pad | obtenu: le pad passe en « boucle » sans le dire et le son tourne sans fin ; pareil sur A9, A10 et A11 (écrans 94, 97, 100)
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 106 | banc?: non | promesse: -
  - geste: #47 | ecran.vu: 48 | cible: « ■ Tout » (Live complet, Briques) | geste.type: touche
    attendu: tout s'arrête | obtenu: ma voix continue en boucle ; seul le ■ du haut la coupe (#49)
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: #46 | ecran.vu: 47 | cible: « ■ Arrêté » (Live complet, Briques) | geste.type: touche
    attendu: l'écran dit que quelque chose joue | obtenu: « ■ Arrêté » affiché pendant que le pad 16 tourne et que le ■ du haut est vert
    symptome: texte-faux | gravite: finition | revu: oui: ecran 48 | banc?: non | promesse: -
  - geste: #26 | ecran.vu: 27 | cible: onglet « Voix » (Bibliothèque de sons) | geste.type: touche
    attendu: des voix, ou un mot disant qu'il n'y en a pas | obtenu: l'onglet se sélectionne, la liste ne change pas et rien n'est dit ; pareil pour « Bruitages »
    symptome: rien | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: #44 | ecran.vu: 45 | cible: pad 16 « Micro 15:36:23 » | geste.type: touche
    attendu: ma voix joue une fois | obtenu: elle tourne en boucle sans fin, rien ne l'annonce ; il faut trouver « Coup » dans les réglages du pad
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: micro | promesse: -
  - geste: #86 | ecran.vu: 87 | cible: ▶ (haut de Pad Live) | geste.type: touche
    attendu: « ▶ joue la musique du projet et les pads allumés » : aucun pad n'était allumé, donc la musique seule | obtenu: les pads 1, 3 et 4 se lancent en boucle et le Clap joue une fois
    symptome: incompris | gravite: finition | revu: oui: ecran 89 | banc?: non | promesse: -
  - geste: #41 | ecran.vu: 42 | cible: « Tout couper » (page Pads live, en haut à droite) | geste.type: touche
    attendu: le nom entier du bouton | obtenu: « Tout … » (vu sur l'image 42)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 30 | vu: 1 sons · 7 Mo | attendu: 1 son · 7 Mo
  - ecran: 64 | vu: le pad live 9 | attendu: le pad A9
  - ecran: 12 | vu: Changer le son (pad vide) | attendu: Choisir un son
  - ecran: 44 | vu: Micro 15:36:23 | attendu: Ma voix 1
