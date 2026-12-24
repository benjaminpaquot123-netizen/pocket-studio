code testé : c99446f121a220bd7eb6e9a221b8305b4e335976
joué par : sous-agent neuf

siege: f | profil: t182-Af | lang: it | device: phone360 | font: 100 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P102 | texte: « Alza il cursore di ciò che deve sentirsi, abbassa ciò che disturba. Sotto “Uscita”, una parola giudica il volume finale » | ecran: 29 | tenue: non | pourquoi: chaque réglage du Mix simple a bien un nom, mais aucune unité : « +2 », « −18 », « Normale » ; l'aide « ? » n'en parle pas, et « Uscita » n'affiche aucun chiffre, seulement « Bene » (aucun réglage d'effet rencontré en Semplice)
perdu:
  - geste: #9 | ecran: 10 Mix | je voulais: trouver la mélodie de mon morceau | j'ai touché: bouton « ↓ Più in basso » | attendu: une piste qui s'appelle « Melodia » | obtenu: Batteria, Acid 303, Basso, Pad, Riser, Sub drop, Uscita ; rien ne dit laquelle est la mélodie, ni qu'il n'y en a pas | gestes pour m'en sortir: 40 | genre: introuvable
  - geste: #11 | ecran: 12 Mix | je voulais: entendre l'Acid 303 seul, en croyant que c'était la mélodie | j'ai touché: bouton ▶ @ 239,618 | attendu: sa petite barre verte bouge | obtenu: barre vide en Build-up 2 et en Drop 2, et aucun message du genre « questa traccia è vuota » | gestes pour m'en sortir: 8 | genre: cul-de-sac
  - geste: #12 | ecran: 13 Mix | je voulais: arrêter l'écoute seule et revenir au morceau | j'ai touché: bouton ■ @ 239,618 | attendu: le morceau continue comme avant | obtenu: la partie reste « in loop », alors que le bouton du Mix dit encore « ▶ Parte in loop » ; j'ai dû rechoisir une partie dans la liste | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #25 | ecran: 26 Mix | je voulais: remettre une seule piste au volume normal | j'ai touché: texte « +3 » | attendu: revenir à « Normale » | obtenu: rien ; il faut toucher deux fois la poignée, et rien de ce que j'ai lu à l'écran ne le dit | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: #53 | ecran: 55 Mix | je voulais: que l'appli me dise que ma mélodie est noyée | j'ai touché: curseur « Melodia » descendu à « −18 » | attendu: un conseil pour la remonter | obtenu: « Nessun consiglio per ora: fidati delle orecchie. » | gestes pour m'en sortir: 10 | genre: perdu
  - geste: #58 | ecran: 59 Mix | je voulais: voir si un conseil était arrivé | j'ai touché: rien (attente) | attendu: le conseil visible | obtenu: il était passé sous le bord de l'écran, seul « ↓ Più in basso » le laissait deviner | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: #74 | ecran: 75 Mix | je voulais: faire défiler les pistes vers Uscita | j'ai touché: glissé depuis le bord droit (480,500), deux fois | attendu: les pistes défilent | obtenu: rien ne bouge, il a fallu la flèche › | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Semplice o Pro? : 2
  - Fammi un brano, choix du style : 3
  - Il mio brano : 7
  - Mix semplice : 8
  - Suona da… (liste des parties) : 14
  - Sons de la batterie dans le Mix : 21
  - Aide « Il Mix semplice » : 29
  - Aide « Parte in loop » : 31
  - Tastiera : 47
  - Aggiungi una traccia : 49
  - Panneau de la piste Melodia : 82
maladresses:
  - geste: #56 | j'ai enchaîné deux glissés sans regarder que les pistes n'avaient défilé qu'à moitié : j'ai monté Pad puis Acid 303 à la place de Basso et Batteria | aidé en partie : « “Pad” copre gli altri » a rattrapé le Pad, rien pour l'Acid 303 ; « Riporta tutto alla normalità » a remis les deux
  - geste: #82 | j'ai touché « Elimina la traccia » au lieu de fermer | bien aidé : « Traccia “Melodia” eliminata. » avec « Annulla », la piste est revenue avec son volume +2
  - geste: #31 | j'ai visé à côté de « Capito » dans une aide | pas aidé, mais rien de perdu : l'aide est restée ouverte
fonctions:
  - fonction: MOR-088 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #19 | pourquoi: onglet Mix, grand curseur facile à attraper même avec de gros doigts ; « +3 » n'a pas d'unité
  - fonction: MOR-089 | trouvee: seul | gestes: 2 | marche: en partie | facile: 3 | faite: 3 | preuve: #68 | pourquoi: deux touches sur la poignée remettent la piste à « Normale » (#26), mais je l'ai trouvé en essayant ; « Riporta tutto alla normalità » laisse Uscita à +5 (#63, refait #68)
  - fonction: MOR-091 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #15 | pourquoi: ▶ et haut-parleur sous chaque piste, coupure #16, l'état se voit (« Attiva » en jaune) ; une piste vide s'écoute sans un mot, et la boucle reste après l'arrêt
  - fonction: MOR-093 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #21 | pourquoi: « Mostra i suoi suoni » ouvre Kick, Rullante, Hi-hat, chacun avec curseur et ▶ (écoute seule #22)
  - fonction: MOR-094 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #38 | pourquoi: « Uscita » tout au bout à droite ; le curseur bouge mais aucun chiffre ne s'affiche, seulement « Bene » (le verdict lui-même peut venir du banc)
  - fonction: MOR-095 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #60 | pourquoi: « “Pad” copre gli altri » + « Abbassalo un po' » fait passer Pad de +4 à +1 ; seulement après avoir trop monté le Pad, et le conseil était sous le bord de l'écran
creation: finie | ce que j'ai fait: morceau jungle créé par l'appli ; pas de mélodie trouvée, donc ajoutée avec « Scrivi una melodia per me » (partie Drop 2 seulement), puis Melodia à +2, Pad à −2, Uscita à Normale ; je n'ai pas réécouté le morceau entier ; verdict du banc : mission simple réussie, toujours en Mode simple
note-navigation: 4 | meilleur ecran: Aggiungi una traccia | pire ecran: Mix, quand les pistes sont coupées à droite et le conseil caché en bas | phrase: I cursori sono grandi e si capiscono, ma ho perso tempo dietro a una traccia che non suona.
abandon: jamais
incidents-banc:
  - geste: #90 | attente: 0 | vu: aucun gel. Outils hors human-act.py : consignes et dossiers du tour listés au départ (cat, ls), start.txt lu, images ouvertes avec Read, rapport écrit et journal relu ; souvent plusieurs gestes enchaînés dans une même commande et sorties filtrées par grep, au lieu d'une commande à la fois ; 90 gestes sur 120
  - geste: #88 | attente: 0 | vu: pendant l'écoute seule de l'Acid 303, les vumètres de Basso et Pad restent pleins : vumètres sans doute simulés, non jugés
defauts:
  - geste: #63 | ecran.vu: 64 | cible: bouton « ↺ Riporta tutto alla normalità » @ 191,273 | geste.type: touche
    attendu: tous les volumes reviennent au départ, Uscita comprise (−1 à l'ouverture), puisque le bouton dit « tutto » et l'aide « rimette i volumi di partenza » | obtenu: « Volumi riportati all'inizio. », mais Uscita reste à +5 ; il faut toucher deux fois sa poignée, ce qui donne « Normale » et non le −1 du départ
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 69 | banc?: non | promesse: -
  - geste: #11 | ecran.vu: 12 | cible: bouton ▶ « Acid 303 » @ 239,618 | geste.type: touche
    attendu: une piste montrée dans le Mix joue quelque chose, ou l'appli dit qu'elle est vide | obtenu: Acid 303 a un curseur et un ▶ dans le Mix, mais n'est ni dans « Le mie tracce » (écran 43) ni dans les pistes de Tastiera (écrans 47 et 48) ; son vumètre reste vide en écoute seule (Build-up 2, Drop 2) ; le débutant règle une piste qui semble muette, sans explication
    symptome: incompris | gravite: finition | revu: oui: ecran 89 | banc?: moteur | promesse: -
  - geste: #19 | ecran.vu: 20 | cible: texte « +3 » @ 214,568 | geste.type: glisse
    attendu: un volume avec son unité | obtenu: « +3 », « −4 », « −18 » sans unité, pareil dans le panneau de la piste (« Volume » « +2 », écran 82) ; Uscita n'affiche aucun chiffre
    symptome: incompris | gravite: finition | revu: oui: ecran 82 | banc?: non | promesse: P102
