code testé : 523b407e25d3c63f1c064346588b7c3432a684e1
joué par : sous-agent neuf
siege: d | profil: t181-Gd | lang: de | device: phone360 | font: 130 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P016 | texte: Dein Song ändert sich nicht: nur die Bildschirme und Wörter ändern sich. Er behält den gewählten Modus. / Eine andere Arbeitsweise ändert nichts an deinen Songs. | ecran: 48 | tenue: oui | pourquoi: passé en Pro (#49) puis revenu en Simple (#62) : noms et piste coupée gardés (#50, #51, #63)
promesse: id=P017 | texte: Du kannst es jederzeit oben mit dem Umschalter ändern. | ecran: 2 | tenue: non | pourquoi: la pastille « Einfach » est bien en haut, mais refusée à mon pouce droit (#45) ; j'ai changé par « Mehr » ; pastille non essayée à deux mains
perdu:
  - geste: #11 | ecran: 11 Mein Song | je voulais: écouter la basse seule | j'ai touché: bouton ▶ (ligne Bass) | attendu: voir quelle piste joue | obtenu: le Guide s'est déplié au même moment et a caché la ligne Bass | gestes pour m'en sortir: 1 | genre: perdu
  - geste: #21 | ecran: 21 Sound von: Gegenstimme | je voulais: comparer plusieurs sons | j'ai touché: Arpeggio | attendu: rester dans la liste pour en essayer un autre | obtenu: la feuille se ferme après un seul choix, tout est à rouvrir (pareil sur la basse, #76) | gestes pour m'en sortir: 1 par son de plus | genre: trop de pas
  - geste: #29 | ecran: 22 et 29 feuille de la piste | je voulais: couper la piste | j'ai touché: le bouton haut-parleur marqué « Sound » | attendu: un mot comme « Stumm » | obtenu: deviné ; à côté il y a aussi « Sound ändern » ; il ne devient « Stumm » qu'une fois coupé | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: #31 | ecran: 31 feuille de la piste | je voulais: arrêter le son | j'ai touché: ■ « Stoppen » | attendu: silence | obtenu: seule l'écoute seule s'arrête, tout le morceau revient en boucle | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: #46 | ecran: 46 Mehr | je voulais: changer de mode | j'ai touché: ⋮ « Mehr » | attendu: voir la case du mode | obtenu: un vide en bas, rien ne dit que la page continue ; Réglages et mode Pro sont plus bas | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: #50 | ecran: 50 Mix (Pro) | je voulais: retrouver mes 4 pistes | j'ai touché: onglet Mix | attendu: les mêmes pistes qu'en Simple | obtenu: deux pistes jamais vues en Simple, « Acid 303 » et « Remix », sans explication | gestes pour m'en sortir: 0 | genre: perdu
  - geste: #58 | ecran: 58 Mehr | je voulais: revenir où j'étais dans Mehr | j'ai touché: retour | attendu: la page à la même hauteur | obtenu: retour tout en haut, il faut redescendre | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: #87 | ecran: 87 à 95 Teilen | je voulais: trouver le bouton pour envoyer le morceau | j'ai touché: glissé vers le haut depuis la zone vide du bas | attendu: la page descend | obtenu: rien, 4 glissés pour rien | gestes pour m'en sortir: 9 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Einfach oder Pro? : 2
  - Choix du style : 3 à 9
  - Mein Song : 10
  - Sound von (sons d'une piste) : 20, 75 à 81
  - Feuille d'une piste (volume, coupé, nom) : 22
  - Mehr : 46
  - Modus dieses Songs (fenêtre) : 48, 61
  - Écrans Pro, dont Mix : 49 à 51
  - Einstellungen : 56
  - Feuille Drums : 66 à 71
  - Teilen : 86
  - Ich bereite deinen Song vor… : 104
  - Meine Dateien : 110
maladresses:
  - geste: #38 | j'ai tapé le nouveau nom puis fait « retour » sans toucher OK | pas aidé : le nom tapé est perdu sans un mot, à refaire (#39 à #43)
  - geste: #70 | j'ai quitté la feuille Drums en laissant le charleston ouvert en écoute seule | pas aidé : rien dans la liste ne le dit
  - geste: #79 | j'ai touché trop vite en me croyant sur la liste des pistes, une catégorie de sons s'est ouverte | aidé : ← et retour m'ont ramené, rien n'a changé
  - geste: #84 | j'ai supprimé la piste « Kleine Perlen » | aidé : message clair, « Rückgängig » en bas la remet avec son nom et coupée (#85)
fonctions:
  - fonction: ACC-078 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 3 | preuve: #49 | pourquoi: marche par « Mehr » dans les deux sens ; pastille du haut et choix « Einfach » des réglages refusés à mon pouce (#45, #57), donc le choix dans les réglages n'a pas été joué
  - fonction: ACC-080 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #46 | pourquoi: trouvée d'un coup, mais rien ne dit que la page continue plus bas
  - fonction: ACC-086 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #21 | pourquoi: toucher le nom, choisir, message clair ; la feuille se ferme à chaque choix
  - fonction: ACC-087 | trouvee: seul | gestes: 1 | marche: en partie | facile: 4 | faite: 3 | preuve: #13 | pourquoi: ▶ marche sur Bass, Stabs et Gegenstimme ; celui de Drums est hors de mon pouce, et l'écoute seule d'un tambour reste active sans être signalée
  - fonction: ACC-089 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #29 | pourquoi: couper, remettre (#114) et recouper (#115) marchent ; la liste dit « stumm » et Teilen prévient ; mais le bouton s'appelle « Sound »
  - fonction: ACC-091 | trouvee: seul | gestes: 6 | marche: en partie | facile: 4 | faite: 3 | preuve: #28 | pourquoi: deux pistes renommées ; champ à toucher avant d'écrire, et Drums n'a pas « Umbenennen »
creation: finie | ce que j'ai fait: morceau Minimal, Bass, Stabs et Gegenstimme écoutées seules (Drums : seulement son charleston ouvert), Gegenstimme passée en Arpeggio, nommée « Kleine Perlen » et coupée, Stabs nommée « Kurze Schläge », basse en Sub-Bass ; fichier M4A créé ; Drums et Bass gardent leur nom
note-navigation: 3 | meilleur ecran: Mein Song | pire ecran: Teilen | phrase: Les pistes, j'ai compris tout de suite ; pour envoyer mon morceau, j'ai cherché le bouton dans une page qui ne bougeait pas.
abandon: jamais
incidents-banc:
  - geste: #104 | attente: 65 | vu: export lent (94 % à #105, 97 % à #107, fini à #108) ; durée non représentative d'après le banc
  - geste: #108 | attente: 0 | vu: but « partage » : le banc dit « fichier partagé : non ». J'ai touché « Teilen » (#104), le fichier M4A est créé et rangé (#110), mais aucun écran pour choisir une application n'est apparu ; je ne sais pas si c'est le banc ou l'appli. Buts « son » et « partie » : vus dès #10
  - geste: #118 | attente: 0 | vu: outils hors human-act.py : au départ, lecture du brief et des consignes, ls/cat du dossier du siège ; puis Read des images et ls du siège, écriture de rapport.md et de deux lignes de notes provisoires dedans ; à la fin, relecture du rapport et du brief
defauts:
  - geste: #87 | ecran.vu: 87 | cible: bouton « ↓ Weiter unten » @ 153,255 | geste.type: glisse
    attendu: la page Teilen remplit l'écran et descend quand je glisse | obtenu: la page est coupée vers y=650, vide jusqu'au Guide ; glisser depuis ce vide ne fait rien (#87, #88, #90, #95), « Weiter unten » est hors du pouce (#89) ; il faut glisser depuis le contenu (#96), et le bouton Teilen n'arrive qu'à #103
    symptome: cache
    gravite: contourne-en-9-gestes | revu: oui: ecran 95 | banc?: non | promesse: -
  - geste: #70 | ecran.vu: 70 | cible: « Offene Hi-Hat », « Allein anhören » (feuille Drums) | geste.type: retour
    attendu: l'écoute seule s'arrête, ou la liste dit qu'un seul tambour joue | obtenu: ▶ partout dans la liste, rien ne le signale ; la feuille rouverte montre « Stoppen » encore allumé
    symptome: perdu
    gravite: contourne-en-3-gestes | revu: oui: ecran 71 | banc?: non | promesse: -
  - geste: #69 | ecran.vu: 69 | cible: icône (curseurs) @ 462,420 (ligne Drums) | geste.type: touche
    attendu: « Umbenennen » comme sur les autres pistes | obtenu: ni « Umbenennen » ni « Spur löschen » dans la feuille Drums, aucune explication
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #45 | ecran.vu: 45 | cible: bouton « Einfach » @ 319,42 | geste.type: touche
    attendu: changer de mode avec la pastille du haut, comme promis | obtenu: trop loin du pouce, une main ; il faut passer par « Mehr », descendre et confirmer
    symptome: hors-pouce
    gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: P017
  - geste: #57 | ecran.vu: 57 | cible: « Einfach: 5 Tabs » (Einstellungen, Modus dieses Songs) | geste.type: touche
    attendu: choisir le mode dans les réglages | obtenu: trop loin du pouce, rien ne se passe ; contourné par « Mehr »
    symptome: hors-pouce
    gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: #65 | ecran.vu: 65 | cible: bouton ▶ @ 387,420 (ligne Drums) | geste.type: touche
    attendu: écouter la batterie seule | obtenu: trop loin du pouce, même avec la liste tout en haut (déjà refusé à #19) ; les curseurs de la même ligne passent
    symptome: hors-pouce
    gravite: finition | revu: oui: ecran 65 | banc?: non | promesse: -
  - geste: #96 | ecran.vu: 96 | cible: texte « 39 Durchgänge · 12 verschiedene Teile » | geste.type: glisse
    attendu: le mot entier | obtenu: « Durchgäng » puis « e » seul à la ligne suivante (colonne trop étroite, texte à 130 %)
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #75 | ecran.vu: 75 | cible: texte « Sound von: Synth » | geste.type: touche
    attendu: « Sound von: Bass », le nom de la piste touchée (comme « Sound von: Gegenstimme » à #20) | obtenu: « Synth », un nom que je n'ai vu nulle part dans la liste
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 77 | banc?: non | promesse: -
  - geste: #108 | ecran.vu: 108 | cible: bouton (trois points reliés) « Teilen » @ 270,620 | geste.type: touche
    attendu: le choix de l'application annoncé, ou « c'est fait » sous mes yeux | obtenu: retour à la même page sans message visible ; « Gespeichert in Musik › BenStudio » est tout en haut de la page, vu seulement en revenant (#117)
    symptome: perdu
    gravite: finition | revu: non | banc?: fichier | promesse: -
  - geste: #34 | ecran.vu: 34 | cible: icône (crayon) « Umbenennen » | geste.type: ecris
    attendu: écrire tout de suite le nouveau nom | obtenu: le champ s'ouvre sans curseur ni clavier, rien ne s'écrit avant de le toucher
    symptome: rien
    gravite: finition | revu: oui: ecran 34 | banc?: clavier | promesse: -
mots-faux:
  - ecran: 21 | vu: Abbrechen (message « Neuer Sound: Arpeggio » ; aussi à 76 et 84) | attendu: Rückgängig
  - ecran: 22 | vu: Sound (bouton haut-parleur qui coupe la piste) | attendu: Stummschalten
  - ecran: 75 | vu: Synth | attendu: Bass
