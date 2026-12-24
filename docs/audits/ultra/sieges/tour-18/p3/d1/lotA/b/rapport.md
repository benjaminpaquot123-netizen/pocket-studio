code testé : e94bf056ac24786b298a32682bf586e706480dd7
joué par : sous-agent neuf
siege: b | profil: t183-Ab | lang: fr | device: phone | font: 130 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P020 | texte: « ↶ ↷ Annuler et rétablir : on peut toujours revenir en arrière. » / « Une erreur ? ↶ répare tout, autant de fois que tu veux. » | ecran: 30 | tenue: oui | pourquoi: 4 Annuler de suite ont tout défait (piste, 2 sons, volume), 4 Rétablir ont tout remis (Stabs −10, Voix robot coché, Voix supprimée) ; je n'ai pas croisé la phrase elle-même à l'écran
perdu:
  - geste: 8 | ecran: 8 Mon morceau | je voulais: baisser le Lead | j'ai touché: icône (curseurs) @ 510,626 | attendu: le volume de la piste | obtenu: trop loin de mon pouce gauche, rien | gestes pour m'en sortir: 2 | genre: cul-de-sac
  - geste: 15 | ecran: 15 Mix | je voulais: arrêter le kick seul et retrouver mon morceau | j'ai touché: bouton ■ [sélectionné] @ 210,633 | attendu: retour au morceau, dans l'Intro où j'étais | obtenu: toutes les pistes reviennent, mais « Couplet en boucle » reste, et il a tourné jusqu'à ce que j'arrête et relance | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: 18 | ecran: 18 Son de : Lead | je voulais: quitter la famille Basses pour voir les autres | j'ai touché: icône ← @ 60,282 | attendu: la liste des familles | obtenu: trop haut pour mon pouce, rien | gestes pour m'en sortir: 1 | genre: cul-de-sac
  - geste: 19 | ecran: 20 Son de : Lead | je voulais: un son au hasard | j'ai touché: bouton (dé) « Au hasard » | attendu: savoir quel son est tombé | obtenu: la famille change (Mélodies), aucune ligne cochée | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 22 | ecran: 23 Son de : Voix | je voulais: supprimer la piste Voix | j'ai touché: bouton « Voix Changer le son » (appui long) | attendu: un menu avec Supprimer | obtenu: le choix du son, comme un appui court | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 26 | ecran: 27 Mon morceau | je voulais: faire revenir la piste Voix | j'ai touché: icône ↶ « Annuler » | attendu: « Annulé : piste supprimée » | obtenu: « Annulé : la structure du morceau », j'ai dû regarder la liste pour être sûr | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 33 | ecran: 34 Mix | je voulais: savoir ce que Rétablir remet | j'ai touché: icône ↷ « Rétablir » | attendu: un message, comme avec Annuler | obtenu: rien d'écrit, et rien ne bouge dans le Mix | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 47 | ecran: 48 Mon morceau | je voulais: retirer Acid 303, vue dans le Mix | j'ai touché: la liste « MES PISTES » (glissée) | attendu: toutes les pistes du Mix | obtenu: Batterie, Stabs, Lead seulement ; pas d'Acid 303 | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 51 | ecran: 52 Mix | je voulais: baisser la batterie | j'ai touché: curseur Batterie @ 84,380 | attendu: le curseur descend | obtenu: « La suite » avait remonté les poignées hors de mon pouce ; j'ai dû redescendre la page | gestes pour m'en sortir: 2 | genre: trop de pas
ecrans-vus:
  - Accueil : 1
  - Simple ou Pro ? : 3
  - Fais-moi un morceau (choix du style) : 4
  - Mon morceau (Mes pistes) : 7
  - Mix : 10
  - Mix, sons de la batterie ouverts : 12
  - Son de : (choix du son) : 18
  - Panneau d'une piste (volume, renommer, supprimer) : 25
  - Mon morceau (Le morceau) : 48
maladresses:
  - geste: 22 | appui long sur Voix en croyant supprimer | pas d'explication, mais Retour du téléphone sort sans rien changer
  - geste: 42 | « Renommer » touché à la place de « Supprimer », puis Retour en plein milieu | oui : panneau fermé, nom intact, ↷ Rétablir toujours là
fonctions:
  - fonction: ACC-088 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #10 | pourquoi: curseur du Mix, −10 affiché ; aussi dans le panneau de la piste (#38), mais son icône est hors de mon pouce pour les pistes du haut
  - fonction: ACC-090 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #14 | pourquoi: ▶ sous Kick studio ; un message clair dit qu'il passe au Couplet car l'Intro n'a pas ce son ; après ■ le Couplet reste en boucle
  - fonction: ACC-092 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 5 | preuve: #25 | pourquoi: panneau de la piste, « Supprimer la piste (Annuler possible) », puis « Piste « Voix » supprimée. » avec Annuler ; refait avec Souffle montant (#39)
  - fonction: ACC-086 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #21 | pourquoi: écrit sur chaque piste, « Nouveau son : Voix robot » ; mais « Au hasard » ne dit pas quel son est tombé et le haut de la liste est hors de mon pouce
  - fonction: ACC-053 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #32 | pourquoi: apparaît à côté d'Annuler et remet tout, mais ne dit jamais ce qu'il a remis
  - fonction: ACC-052 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #26 | pourquoi: toujours sous le pouce, 4 retours de suite ; mais « la structure du morceau » pour une piste supprimée, c'est obscur
creation: finie | ce que j'ai fait: une Trap allégée pour chanter : Voix et Souffle montant supprimés, Stabs à −10, Batterie à −5, Lead en Voix robot
note-navigation: 4 | meilleur ecran: le panneau d'une piste (tout y est, en bas) | pire ecran: le choix du son (haut hors du pouce, hasard muet) | phrase: J'ai tout trouvé sans lire le Guide, mais d'une seule main la moitié du haut ne sert à rien.
abandon: jamais
incidents-banc:
  - geste: 14 | attente: 0 | vu: une image refusée (plafond d'une pour 5 gestes), lu en texte
  - geste: 62 | attente: 0 | vu: hors human-act.py : lecture du brief et des consignes, des images de mon siège, et après « fin » de mon journal (numéros de gestes) ; notes et rapport écrits dans mon dossier
defauts:
  - geste: 8 | ecran.vu: 8 | cible: icône (curseurs) @ 510,626 | geste.type: touche
    attendu: ouvrir le volume du Lead, téléphone tenu de la main gauche | obtenu: hors du pouce ; seules les pistes du bas de la liste (y 747 et 868) s'ouvrent ; même refus pour ▶ du Lead (#45)
    symptome: hors-pouce | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 18 | cible: icône ← @ 60,282 | geste.type: touche
    attendu: revenir aux familles de sons | obtenu: la flèche, « Fermer » et les premières lignes de sons sont en haut, hors du pouce ; « Mélodie chiptune » refusé aussi (#20)
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: bouton (dé) « Au hasard » @ 156,842 | geste.type: touche
    attendu: le son tiré est coché ou nommé | obtenu: aucune ligne cochée, aucun nom, impossible de savoir quel son j'ai
    symptome: incompris | gravite: finition | revu: oui: ecran 58 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 27 | cible: Un petit message s'affiche quelques secondes en bas de l'écran : « Annulé : la structure du morceau ». | geste.type: touche
    attendu: le message parle de la piste Voix qui revient | obtenu: « la structure du morceau », alors que j'avais supprimé une piste
    symptome: incompris | gravite: finition | revu: oui: ecran 41 | banc?: non | promesse: P020
  - geste: 33 | ecran.vu: 34 | cible: icône ↷ « Rétablir » @ 168,1061 | geste.type: touche
    attendu: un message « Rétabli : … », comme pour Annuler | obtenu: aucun message ; depuis le Mix, le son remis ne se voit nulle part
    symptome: rien | gravite: finition | revu: oui: ecran 45 | banc?: non | promesse: P020
  - geste: 47 | ecran.vu: 48 | cible: bouton « Lead Changer le son » › @ 219,377 | geste.type: glisse
    attendu: « MES PISTES » montre toutes les pistes du Mix | obtenu: Acid 303 est dans le Mix (curseur, ▶) mais pas dans « MES PISTES », donc pas de Supprimer pour elle dans cette liste ; je n'ai pas cherché à la supprimer depuis le Mix
    symptome: perdu | gravite: finition | revu: oui: ecran 49 | banc?: non | promesse: -
mots-faux:
  - ecran: 27 | vu: la structure du morceau | attendu: la piste supprimée
  - ecran: 40 | vu: Plan : Intro → Refrain → Couplet → Refrain 3 → Couplet → Pont → Refrain → Fin | attendu: des refrains numérotés dans l'ordre (« Refrain 3 » arrive en deuxième)
