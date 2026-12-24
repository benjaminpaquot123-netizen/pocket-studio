code testé : 5f122ea90f82747f333012802c6d3e75de841754
joué par : sous-agent neuf

siege: f | profil: t183-Jf | lang: nl | device: tablet8 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P002 | texte: « Je maakt het hele nummer zelf, stap voor stap: ik leg uit en ik controleer. » | ecran: 1 | tenue: oui | pourquoi: 15 chapitres expliqués et vérifiés ; nuance : au chapitre 10 un seul bouton fabrique chaque partie, et au chapitre 13 (effets) on écoute seulement
promesse: id=P059 | texte: « Gelukt » / « Goed gedaan, hoofdstuk klaar! » | ecran: 15 | tenue: oui | pourquoi: la réussite s'affiche dès que le geste demandé est fait (é15, é20, é147, é160)
promesse: id=P061 | texte: « Goed gedaan, je nummer is klaar! Je kunt alles opnieuw beluisteren en blijven aanpassen. » | ecran: 166 | tenue: oui | pourquoi: affichée après le partage ; « Mijn nummer beluisteren » lance bien le morceau (é167)
perdu:
  - geste: 3 | ecran: 2 « Eenvoudig of Pro? » | je voulais: choisir Eenvoudig | j'ai touché: la grande image Simple au-dessus des cartes | attendu: que l'image choisisse le niveau | obtenu: rien | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 5 | ecran: 4 choix du style | je voulais: trouver Dubstep | j'ai touché: « Bass music » | attendu: voir Dubstep dans la liste | obtenu: trouvé, mais en devinant ce que veut dire « Bass music » | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 11 | ecran: 10 étape du tempo | je voulais: voir le geste | j'ai touché: « Laat zien » | attendu: voir un doigt me montrer quoi toucher | obtenu: la feuille Tempo déjà sur 140, OK grisé, aucune phrase | gestes pour m'en sortir: 2 | genre: perdu
  - geste: 28 | ecran: 27 grille du kick | je voulais: enlever ma case 12 posée par erreur | j'ai touché: le même endroit (397,550) | attendu: la case 12 s'efface | obtenu: la grille avait descendu, j'ai rempli la case 4 | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: 170 | ecran: 169 liste des chapitres, tuto fini | je voulais: revoir le chapitre 1 | j'ai touché: « 1 De snelheid en de kleur van het nummer » | attendu: les étapes du chapitre | obtenu: seul le titre du panneau change | gestes pour m'en sortir: 4 | genre: cul-de-sac
ecrans-vus:
  - Accueil : 1
  - Eenvoudig of Pro? : 2
  - Choix du style : 4
  - Ritme avec panneau du tuto : 6
  - Feuille Tempo : 11
  - Toonsoort van het nummer : 16
  - Panneau « Slag 7 » (force) : 36
  - Mix : 158
  - Delen (Klaar om te delen?) : 162
  - Préparation du fichier : 163
  - Choix de l'appli de partage : 164
  - « Het is klaar » : 165
  - Tutorial van A tot Z (liste des chapitres) : 169
maladresses:
  - geste: 3 | j'ai touché la grande image au lieu de la carte Eenvoudig | pas aidé : aucune réaction, j'ai essayé la carte dessous
  - geste: 27 | j'ai posé un kick dans la mauvaise case (12) | aidé : « 1 slag te veel hier (doorgestreept) » et case barrée, mais la grille descend sous le doigt ; « Ongedaan » répare
  - geste: 176 | j'ai fermé la feuille Tempo au milieu de la démonstration | aidé : « Zo. Ik zet het terug zoals het was… »
fonctions:
  - fonction: ACC-008 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 5 | preuve: #6 | pourquoi: « Ik leer » est clair dès l'accueil ; seule hésitation : Dubstep est rangé sous « Bass music »
  - fonction: TUT-002 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #4 | pourquoi: les cartes expliquent bien Facile et Pro, mais la grande image au-dessus ne réagit pas
  - fonction: TUT-005 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #20 | pourquoi: tempo 140, tonalité E Frygisch puis swing 20 % (é70) réussis et confirmés ; la démonstration du tempo n'explique rien tant que la feuille est ouverte
  - fonction: TUT-007 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #35 | pourquoi: les cases pointillées guident bien et la force se change par appui long (é38) ; la grille descend quand on se trompe
  - fonction: TUT-044 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #7 | pourquoi: gros bouton « Luister naar het voorbeeld » dans l'étape, l'exemple joue tout de suite (son non jugé)
  - fonction: TUT-045 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #40 | pourquoi: au chapitre 3 le doigt montre, remet comme avant et dit « Nu jij… » ; à l'étape du tempo la feuille reste ouverte sans phrase
creation: finie | ce que j'ai fait: mon premier morceau dubstep, les 15 chapitres en Facile, 3:12, partagé en M4A
note-navigation: 4 | meilleur ecran: mise en ordre des parties (é134-141), la ligne « Nog: … » dit toujours ce qui reste | pire ecran: feuille Tempo pendant « Laat zien » (é11) | phrase: C'est bien rangé et on me félicite à chaque pas, je suis allé au bout sans rien y connaître.
abandon: jamais
incidents-banc:
  - geste: 34 | attente: 0 | vu: pas un incident du banc, écart de méthode de ma part : les gestes 33 et 34 sont partis ensemble, sans lire la réponse entre les deux ; sans effet visible
  - geste: 176 | attente: 0 | vu: pas un incident du banc, écart de méthode de ma part : la fermeture de la feuille Tempo est partie en même temps que la lecture de l'image 175 ; quelques notes sont aussi parties en même temps qu'un geste
  - geste: 183 | attente: 0 | vu: outils hors human-act.py : lecture du brief, des consignes et des images de mon siège, écriture et relecture de mon rapport.md ; aucun blocage du banc
defauts:
  - geste: 11 | ecran.vu: 11 | cible: bouton (œil) « Laat zien » | geste.type: touche
    attendu: la démonstration me montre où toucher et dit que c'est une démonstration | obtenu: la feuille Tempo s'ouvre déjà sur 140, OK grisé, sans phrase ni doigt ; toujours ouverte après 3 s d'attente ; fermée, le tempo revient à 120
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 175 | banc?: non | promesse: P002
  - geste: 28 | ecran.vu: 28 | cible: « 1 slag te veel hier (doorgestreept) » | geste.type: touche
    attendu: retoucher le même endroit efface la case posée par erreur | obtenu: la phrase apparue fait descendre la grille de 48 px, le doigt tombe sur une autre case (« 2 slagen te veel hier »)
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 184 (la grille descend encore de 48 px ; second toucher non refait) | banc?: non | promesse: -
  - geste: 170 | ecran.vu: 170 | cible: bouton « 1 De snelheid en de kleur van het nummer » (rond coché) | geste.type: touche
    attendu: une fois le tuto fini, toucher un chapitre le rouvre pour le revoir | obtenu: seul le titre change, le panneau reste sur « Tutorial klaar: goed gedaan! », sans étape ni explication ; il a fallu recommencer un morceau vide pour revoir l'étape
    symptome: rien | gravite: contourne-en-4-gestes | revu: oui: ecran 172 (chapitre 2, même résultat) | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 3 | cible: grande image au-dessus de la carte « Eenvoudig » | geste.type: touche
    attendu: l'image choisit le niveau, comme la carte | obtenu: aucune réaction
    symptome: rien | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 129 | ecran.vu: 129 | cible: « Hi-hat, Rim, Akkoorden, Melodie » | geste.type: touche
    attendu: une Break sans batterie, comme annoncé à l'écran 114 (« de drums stoppen ») | obtenu: la Break fabriquée contient encore Hi-hat et Rim
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 158 | ecran.vu: 158 | cible: texte « Acid 303 » | geste.type: touche
    attendu: au mixage, seulement les pistes que j'ai faites | obtenu: une piste « Acid 303 » que je n'ai jamais créée et que rien n'explique
    symptome: incompris | gravite: finition | revu: oui: ecran 160 | banc?: non | promesse: -
  - geste: 89 | ecran.vu: 89 | cible: bouton « Kopiëren » | geste.type: touche
    attendu: le bouton porte le nom cité par la consigne, ‘Kopiëren naar de volgende maten’ | obtenu: il s'appelle « Kopiëren »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 98 | banc?: non | promesse: -
  - geste: 87 | ecran.vu: 87 | cible: « Spoor Akkoorden maken » | geste.type: touche
    attendu: une fois la piste créée, la consigne passe à la suite | obtenu: elle demande encore de toucher le bouton déjà utilisé ; de même à l'écran 159, « Akkoorden » reste demandé alors qu'il est déjà baissé
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 56 | vu: percussiepad (consigne) alors que la grille dit « Rim » | attendu: le même mot aux deux endroits
  - ecran: 86 | vu: « pad » pour le son tenu, alors que « pad » désigne aussi le carré à toucher (é145, é178) | attendu: deux mots différents
