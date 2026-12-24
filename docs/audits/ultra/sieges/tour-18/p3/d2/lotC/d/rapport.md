code testé : 682634913db092677326a351e63463cd7faa0a80
joué par : sous-agent neuf

(le geste #N donne l'écran N+1)

siege: d | profil: t183-Cd | lang: fr | device: phone360 | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P113 | texte: « Aucun contrôleur branché. Branche ton clavier en USB : il est reconnu tout seul. » | ecran: 17 | tenue: pas vue | pourquoi: aucun clavier ne peut être branché sur le banc ; la phrase « il se connecte tout seul […] ou cherche-le en Bluetooth » n'a pas été rencontrée, et la page dit au-dessus « Cet appareil ne gère pas le MIDI. »
perdu:
  - geste: #2 | ecran: 1-4 Accueil | je voulais: ouvrir mon fichier d'ordinateur | j'ai touché: rien qui en parle, j'ai fait défiler la liste | attendu: une entrée « importer un fichier MIDI » | obtenu: aucune | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #8 | ecran: 9 menu ⋮ de la piste | je voulais: importer des notes dans la piste | j'ai touché: ⋮ de la piste Synthé | attendu: « Importer » | obtenu: rien sur l'import, ni ensuite dans la barre d'outils des notes (écran 11) | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: #75 | ecran: 76 Sons, Synthé, Notes | je voulais: remonter la page | j'ai touché: « Un fichier MIDI (.mid) » (vu, pas touché) | attendu: le voir quand j'étais dans les notes | obtenu: l'import existe aussi ici, sous la grille et son texte d'aide, trop bas pour que je l'aie vu ; je suis passé par Plus | gestes pour m'en sortir: 0 | genre: introuvable
  - geste: #16 | ecran: 17 Clavier MIDI | je voulais: savoir ce qui a été importé | j'ai touché: « Importer des notes / Un fichier MIDI (.mid) » | attendu: un message avec le nombre de notes et la piste | obtenu: aucun message, seul Annuler s'active ; notes retrouvées à l'écran 30 | gestes pour m'en sortir: 2 | genre: perdu
  - geste: #38 | ecran: 39 Synthé, Notes | je voulais: revenir au clavier | j'ai touché: rien, deux glissés d'abord | attendu: le bouton « Clavier » sous les yeux | obtenu: il est au-dessus de l'écran, la page des notes s'ouvre déjà descendue | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: #30 | ecran: 31 Synthé, Notes | je voulais: voir toutes mes notes | j'ai touché: « Tout voir » | attendu: les 6 notes à l'écran | obtenu: 2 sur 6 visibles (image 32), les autres sous la barre du bas ; la grille tient entière après un glissé (vu écrans 33 et 80) | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #58 | ecran: 59 réglages du son | je voulais: garder mon son et continuer | j'ai touché: la validation du nom « Basse service » | attendu: rester au même endroit | obtenu: page descendue jusqu'à Volume et Effets | gestes pour m'en sortir: 5 (écrans 68 à 76, avec un détour par le menu) | genre: retour surprenant
  - geste: #65 | ecran: 66 réglages du son | je voulais: revenir à l'onglet Clavier | j'ai touché: bouton (touches de piano) « Clavier » | attendu: la vue Clavier de la piste | obtenu: un petit clavier flottant, bien visible mais pas la vue du même nom | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Sons, Batterie : 5
  - Sons, Synthé, Clavier : 7
  - Sons, Synthé, Notes : 8
  - Menu ⋮ de la piste : 9
  - Plus : 12
  - Clavier MIDI : 14
  - Bulle « ? » du MIDI : 15
  - Panneau Son (Basses) : 41
  - Enregistrement de la mélodie : 43
  - Mix : 47
  - Garder / Remettre en rythme / Refaire : 48
  - Réglages du son : 53
  - Garder ce son (nom) : 56
  - Petit clavier flottant : 66
  - Fiche de la piste : 70
maladresses:
  - geste: #35 | note posée par erreur dans la grille | aidé : Annuler l'enlève et dit « Annulé : les notes » (écran 37)
  - geste: #46 | parti dans Mix en plein enregistrement | aidé : l'enregistrement continue et un bandeau avec Arrêter reste affiché (écran 47)
fonctions:
  - fonction: ACC-085 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 3 | preuve: #13 | pourquoi: la page s'ouvre par Plus, « Clavier MIDI », en bas de la liste ; elle dit que l'appareil ne gère pas le MIDI puis qu'un clavier USB est reconnu tout seul
  - fonction: SYN-091 | trouvee: seul | gestes: 9 | marche: oui | facile: 3 | faite: 3 | preuve: #16 | pourquoi: les notes arrivent (6), mais aucun message ne dit combien ni sur quelle piste ; cherché d'abord dans le menu de la piste et la barre des notes
  - fonction: SYN-128 | trouvee: seul | gestes: 6 | marche: pas jugé | facile: 4 | faite: - | preuve: #28 | pourquoi: interrupteur et « Voir et changer les potards » grisés, le banc est un appareil sans MIDI (moteur) ; la liste des 8 potards se lit, aucun réglage changé
  - fonction: SYN-019 | trouvee: seul | gestes: 3 | marche: oui | facile: 3 | faite: 3 | preuve: #39 | pourquoi: aller aux notes prend 1 geste, revenir en prend 3 car le bouton « Clavier » est sorti de l'écran
  - fonction: SYN-056 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #34 | pourquoi: note glissée de Do2 à La1 (#33), note touchée enlevée, 6 puis 5 notes (#34) ; cases très fines en « Tout voir », une note posée à côté
  - fonction: SYN-093 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #47 | pourquoi: « Enregistrer ma mélodie », trois notes, Arrêter, Garder : tout est dit ; la boucle passe seule de 1 à 4 mesures, c'est annoncé
creation: finie | ce que j'ai fait: notes importées, une déplacée et une supprimée, réponse de trois notes jouée au clavier par-dessus (23 notes, écran 51), son « Basse service » réglé et gardé
note-navigation: 3 | meilleur ecran: l'enregistrement de la mélodie (43 à 49) | pire ecran: Clavier MIDI (14 à 29) | phrase: Jouer et retoucher va vite, mais importer se cache et ne me dit pas ce qu'il a fait.
abandon: jamais
incidents-banc:
  - geste: #80 | attente: 0 | vu: verdict du banc « mission synthe : partielle (un son sur une seule piste avec des notes) » ; de mon côté j'ai vu le son choisi (42), la Coupure réglée de 265 Hz à 1,8 kHz (54) et « Son gardé dans tes favoris : « Basse service ». » (59)
  - geste: #19 | attente: 0 | vu: images refusées par le plafond aux écrans 20, 25, 31 et 34
  - geste: #79 | attente: 0 | vu: hors human-act.py : un `ls` de mon seul dossier de siège, inutile ; lectures d'images, de mesures.json, du journal des gestes et de la consigne
  - geste: #79 | attente: 0 | vu: consigne « un appel par message » non tenue : deux fois au début (écrans 1 et 7), une fois à l'écran 80 (image et `ls`), une fois après `fin` (quatre lectures) ; jamais deux gestes ensemble, aucun mélange de siège
defauts:
  - geste: #63 | ecran.vu: 64 | cible: « Importer des notes / Un fichier MIDI (.mid) » | geste.type: touche
    attendu: un message disant combien de notes sont entrées et sur quelle piste | obtenu: rien, seul Annuler s'active ; bien plus tard je trouve une piste « Canal 2 Synthé » de 24 notes que je n'ai pas créée (écrans 78-79), sans doute cet import ; mes 23 notes sont intactes
    symptome: incompris
    gravite: contourne-en-2-gestes | revu: oui: ecran 17 | banc?: non | promesse: -
  - geste: #13 | ecran.vu: 17 | cible: « Cet appareil ne gère pas le MIDI. » | geste.type: touche
    attendu: une seule consigne claire | obtenu: plus bas, « Branche ton clavier en USB : il est reconnu tout seul. », l'inverse
    symptome: incompris
    gravite: finition | revu: oui: ecran 27 | banc?: moteur | promesse: P113
  - geste: #27 | ecran.vu: 28 | cible: « Voir et changer les potards » | geste.type: touche
    attendu: la liste s'ouvre, ou une phrase dit pourquoi c'est impossible | obtenu: rien, l'interrupteur juste à côté non plus (#28) ; la raison n'est écrite qu'en haut de la page
    symptome: rien
    gravite: finition | revu: oui: ecran 29 | banc?: moteur | promesse: -
  - geste: #38 | ecran.vu: 39 | cible: bouton « Clavier » de la piste Synthé | geste.type: glisse
    attendu: passer des notes au clavier d'un geste | obtenu: le bouton est hors de l'écran, il faut remonter la page deux fois
    symptome: cache
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #6 | ecran.vu: 7 | cible: touches du piano, vue Clavier du Synthé | geste.type: touche
    attendu: les touches entières | obtenu: elles passent sous la bande du bas, seul leur haut se voit (image 7) ; elles restent jouables
    symptome: cache
    gravite: finition | revu: oui: ecran 43 | banc?: non | promesse: -
  - geste: #58 | ecran.vu: 59 | cible: « Son gardé dans tes favoris : « Basse service ». » | geste.type: touche
    attendu: rester à l'endroit où je réglais | obtenu: la page a sauté plus bas, à Volume et Effets
    symptome: perdu
    gravite: finition | revu: non | banc?: non | promesse: -
