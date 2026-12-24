code testé : bbd5cf7f7017902196c2c5eea5ebde71aae3ffd2
joué par : sous-agent neuf

siege: a | profil: t182-Ca | lang: nl | device: foldable | font: 100 | mode: pro
mission: premier-morceau | buts: son, partie, partage
promesse: id=P021 | texte: ● Enregistrer : ce que tu joues (clavier, pads, clavier MIDI) s'écrit en rythme. (vu : « Een melodie op de toetsen », puis « Notenraster: 5 noten ») | ecran: 31 | tenue: oui | pourquoi: ma mélodie au clavier est écrite et posée sur la grille ; je l'avais calée avec « In de maat zetten » à 100 % (#27) ; 5 notes écrites pour 6 touches jouées, la première pendant le décompte
promesse: id=P111 | texte: Klaar? 2 · De opname begint na het aftellen. | ecran: 20 | tenue: oui | pourquoi: le décompte s'affiche avant le départ ; le son des clics n'est pas jugé
perdu:
  - geste: #15 | ecran: 16 Klanken/Drums | je voulais: savoir ce qu'est le chronomètre à côté de « Mijn pads opnemen » | j'ai touché: icône chronomètre | attendu: un mot qui l'explique | obtenu: le chiffre passe à 2, 0, puis 1, sans mot ; compris seulement au dialogue d'enregistrement (« Aftellen: 1 maat ») | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: #36 | ecran: 37 Klanken/Noten | je voulais: revoir ma mélodie | j'ai touché: Klanken | attendu: la grille là où je l'avais laissée | obtenu: la grille était remontée, ma mélodie presque hors de vue | gestes pour m'en sortir: 0 (laissé ainsi) | genre: retour surprenant
  - geste: #48 | ecran: 49 feuille Tempo | je voulais: revenir au tempo du son principal | j'ai touché: 120 BPM | attendu: un bouton « tempo du son » | obtenu: rien de tel, ni ici, ni après ½, ni dans « ? », ni dans le Live | gestes pour m'en sortir: 5 | genre: introuvable
  - geste: #58 | ecran: 59 Live-pads | je voulais: régler le pad Kick-loop | j'ai touché: Kick-loop | attendu: ses réglages | obtenu: rien, le message « ‘Kick-loop’ staat in je bibliotheek… » couvre la première rangée ; il faut d'abord « Begrepen » | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: #73 | ecran: 74 Structuur | je voulais: annuler le tempo calé | j'ai touché: ↶ Ongedaan | attendu: savoir ce qui est annulé | obtenu: « Ongedaan: de laatste actie », sans dire laquelle ; rien ne change à l'écran ; plus tard mes 16 pads Live avaient disparu puis se sont remplis de nouveau seuls (#91, #92) | gestes pour m'en sortir: 1 | genre: retour surprenant
ecrans-vus:
  - Start (Wat wil je doen?) : 1
  - Nieuw nummer : 2
  - Eenvoudig of Pro? : 3
  - Klanken, Drums : 4
  - Tempo : 5
  - Wat wil je opnemen? : 19
  - Opname, Klaar? : 20
  - Na de opname (Houden, In de maat zetten, Overdoen) : 27
  - Noten : 30
  - Meer : 32
  - Instellingen : 33
  - Remix : 38
  - Audiosporen : 39
  - Kies een nummer (model downloaden) : 43
  - Gesplitst nummer : 45
  - Met mijn nummer spelen : 46
  - Structuur : 48
  - Hulp bij het tempo (?) : 51
  - Live, Blokken : 55
  - Live-pads : 56
  - Pad 1: wat zet je erop? : 57
  - Pad instellen : 62
  - Klank wijzigen (bibliotheek) : 68
  - Klaar om te delen? : 78
  - Het is klaar : 81
  - Hulp : 86
  - Stemapparaat : 88
maladresses:
  - geste: #63 | feuille Tempo ouverte, touche retour du téléphone sans rien choisir | aidé : je retombe exactement où j'étais, tempo intact
  - geste: #68 | parti par ✕ au milieu du choix d'un son pour le pad 3 | aidé : le pad 3 garde son « Acid 303-loop »
  - geste: #87 | mauvaise porte : ouvert l'accordeur en cherchant le tempo | pas d'aide particulière ; les onglets restent sous la main
  - geste: #89 | ouvert ● puis Annuleren | aidé : aucun enregistrement lancé, rien de perdu
fonctions:
  - fonction: SYN-092 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: ● demande « Wat wil je opnemen? » avec micro, mélodie, pads ; seule la mélodie a été enregistrée ; pas de 303 dans la liste
  - fonction: ACC-059 | trouvee: seul | gestes: 2 | marche: pas jugé | facile: 5 | faite: - | preuve: #8 | pourquoi: « Tik in de maat » change bien le tempo (85 après des touches séparées), mais la justesse ne se juge pas : le banc ne tape pas à la vitesse demandée
  - fonction: ACC-060 | trouvee: non | gestes: 11 | marche: en partie | facile: 0 | faite: 3 | preuve: #9 | pourquoi: ×2 (85→170) et ½ (170→85) trouvés tout de suite et justes ; le retour au tempo du son principal n'a pas été trouvé, même avec l'aide (#50, #85)
  - fonction: ACC-062 | trouvee: seul | gestes: 27 | marche: en partie | facile: 1 | faite: 1 | preuve: #74 | pourquoi: 27 gestes entre le calage (#47) et l'annulation, recherche d'ACC-060 comprise, alors que le message annonçait « Ongedaan maken » ; avant le calage on peut garder son tempo (écran 46) ; après, « Ongedaan » ramène bien 108, mais retire aussi la chanson de la structure ; pas de refus du seul tempo trouvé
  - fonction: ACC-057 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: 1, 0, 8, OK : 108 BPM ; OK reste éteint tant que la valeur ne va pas
  - fonction: ACC-104 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 4 | preuve: #33 | pourquoi: volume 50→69 % et « Metronoom tijdens opnames » éteint puis rallumé (#34, #35) ; pas vu de bouton pour l'entendre ou le couper hors enregistrement ; effet au son non jugé
  - fonction: ACC-103 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 4 | preuve: #83 | pourquoi: Geen, 1 maat, 2 maten dans Instellingen ; « 2 maten » repris dans le dialogue de ● (écran 89) ; décompte vu avec 1 maat ; la prise à 2 mesures n'a pas été jouée
creation: finie | ce que j'ai fait: (verdict du banc : mission partielle, fichier partagé oui, morceau d'au moins 3 parties et 2 min non ; ma création demandée, tempo et petite mélodie, est faite) tempo tapé puis écrit à 108, petite mélodie de 5 notes calée sur la grille, chanson séparée ajoutée (projet passé à 120), deux parties (Refrein, Deel 1), M4A partagé
note-navigation: 4 | meilleur ecran: Wat wil je opnemen? | pire ecran: Live-pads | phrase: Tout est à sa place et va vite, mais « Ongedaan » ne dit pas ce qu'il reprend, et les pads se remplissent pendant que je choisis.
abandon: jamais
incidents-banc:
  - geste: #5 | attente: 0 | vu: `tape` 8 fois à 556 ms donne 300 BPM (environ 108 attendus) ; pareil à 700 ms (#6) ; cause probable le rythme du banc, non prouvée
  - geste: #40 | attente: 0 | vu: le sélecteur de fichiers s'ouvre sans fichier audio à choisir ; import d'un son non joué
  - geste: #87 | attente: 0 | vu: « De microfoon kon niet worden geopend » dans l'accordeur ; micro du banc ou permission, non établi
  - geste: #7 | attente: 0 | vu: écart du testeur : #7 et #8 envoyés dans un même message, écran 8 lu après coup ; de même un `regarde` (#72) envoyé avec #71. Hors human-act.py : lecture du journal du siège et écriture du rapport (cat, grep, sed, tail)
defauts:
  - geste: #74 | ecran.vu: 75 | cible: icône ↶ « Ongedaan » | geste.type: touche
    attendu: d'après « Ongedaan: het tempo », seul le tempo revient à 108 | obtenu: le tempo revient à 108 et la chanson de 20 mesures quitte la structure (plus aucune partie) ; le message ne parle que du tempo ; « Opnieuw » ramène les deux
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: oui: ecran 76 | banc?: non | promesse: -
  - geste: #57 | ecran.vu: 58 | cible: bouton (barres de son) « Geluiden van de app » | geste.type: touche
    attendu: la liste des sons pour le pad 1 vide | obtenu: retour à la page des pads, remplie seule de 16 pads ; mon choix est perdu. Rejoué une fois les pads prêts : la liste s'ouvre bien (écran 95) ; le cas « pendant la préparation » n'a pas été rejoué
    symptome: mauvais-ecran
    gravite: contourne-en-3-gestes | revu: non | banc?: temps | promesse: -
