code testé : 6c51ae9b16189d9dd79987baff43de30fc2d6547
joué par : sous-agent neuf
siege: a | profil: t16-Ga | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P055 | texte: Avant de commencer : les sons de batterie sont déjà réglés pour ce style. Tout est prêt : tu n'as rien à régler. | ecran: 31 | tenue: oui | pourquoi: le kit était bien « Lo-fi hip-hop » sans rien régler, mais la phrase ne nomme pas le style et n'arrive qu'au chapitre 2
promesse: id=P059 | texte: Bravo, c'est réussi ! | ecran: 20 | tenue: oui | pourquoi: affiché après chaque étape réussie (écrans 20, 99, 120, 141), « Réussi » écran 29, « Fait » écran 30
promesse: id=P061 | texte: (jamais affiché) | ecran: 197 | tenue: pas vue | pourquoi: le chapitre 13 (exporter) ne se valide pas après 3 exports réussis ; « Suivant » mène à « Presque fini ! Il te reste 1 étape »
hesitations:
  - ecran: 5 | cherchais: le bouton « J'apprends » pour revenir au tuto | regarde: caché sous « ↓ 4 autres », il a fallu dérouler l'accueil
  - ecran: 9 | cherchais: le style Lo-fi | regarde: longue liste de styles sans recherche, 5 glissés pour le trouver
  - ecran: 131 | cherchais: comment finir « écoute ton résultat puis l'exemple » (chap 6 et 7) | regarde: l'exemple joué jusqu'au bout ne valide pas l'étape, il faut deviner « Suivant »
abandon: ecran 207 | parce que le dernier chapitre (« Exporte ton morceau ») reste « À toi » après trois exports terminés (M4A Files, M4A WhatsApp, WAV Drive)
incidents-banc:
  - geste: 190 | attente: 15 | vu: écran 191 entièrement vide pendant l'export M4A, la feuille de partage est arrivée 10 s plus tard
  - geste: 0 | attente: 0 | vu: hors human-act.py : lecture du brief et des consignes, ls et cat de rapport.md dans le dossier du siège, outil Read sur les captures screen-*-grille.png du siège
defauts:
  - geste: 195 | ecran.vu: 195 | cible: À toi : partage ton morceau : l'appli en fait un fichier son. « M4A » fait un fichier léger pour tes amis, « WAV » garde la qualité studio. | geste.type: touche
    attendu: après l'export et le partage, l'étape est réussie et le tuto affiche son « Bravo » final | obtenu: trois exports « C'est prêt » (écrans 184, 194, 207) sans effet ; « Suivant » donne « Presque fini ! Il te reste 1 étape »
    symptome: rien | gravite: mission-impossible | revu: oui: ecran 207 | banc?: fichier | promesse: P061
  - geste: 3 | ecran.vu: 4 | cible: ← (liste des styles, après avoir touché « Pro » par erreur) | geste.type: touche
    attendu: revenir au choix « Simple ou Pro ? » | obtenu: ouvre un studio Pro « Mon premier rythme » ; retour à l'accueil puis il faut dérouler pour retrouver « J'apprends »
    symptome: mauvais-ecran | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: 172 | ecran.vu: 173 | cible: Glisse vers le bas le curseur entouré : « Accords ». | geste.type: glisse
    attendu: une fois Accords baissé (−1), la consigne passe à « Mélodie » | obtenu: la consigne reste « Accords » ; Mélodie est hors écran (flèche ›) et aucun curseur n'est entouré
    symptome: texte-faux | gravite: contourne-en-3-gestes | revu: oui: ecran 174 | banc?: non | promesse: -
  - geste: 130 | ecran.vu: 133 | cible: Écoute ta boucle quelques secondes (tout ce que tu as fait), puis l'exemple. | geste.type: touche
    attendu: résultat puis exemple écoutés = étape réussie | obtenu: reste « Écoute maintenant l'exemple pour finir l'étape » même après l'exemple joué en entier (pareil chap 7 étape 2) ; il faut « Suivant »
    symptome: sans-aide | gravite: contourne-en-1-gestes | revu: oui: ecran 138 | banc?: son | promesse: P059
  - geste: 116 | ecran.vu: 117 | cible: À toi : touche les 2 notes en pointillé de la mesure 1. | geste.type: touche
    attendu: voir les notes à toucher | obtenu: le panneau du tuto ouvert cache la grille (chap 5 ; idem chap 4 écrans 107-110 et chap 2 où la consigne est repliée derrière « Lire »)
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 117 | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 28 | cible: Tonalité du morceau : Fa · Mineure | geste.type: touche
    attendu: l'en-tête suit le choix (Majeure, Fa désélectionné) | obtenu: l'en-tête garde « Fa · Mineure » ; et aucun signe que Mineure/Fa étaient les mauvais boutons (écrans 23-26)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 104 | cible: Chapitre 3/13 · Fait | geste.type: touche
    attendu: « Bravo, chapitre fini ! » comme aux chapitres 1, 2, 4 | obtenu: reste « Ton résultat est entendu. Écoute maintenant l'exemple pour finir l'étape. » sous « Fait », sans Bravo (pareil chap 11, écran 167)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 167 | banc?: non | promesse: P059
  - geste: 37 | ecran.vu: 38 | cible: Accords (grille, premier accord touché) | geste.type: touche
    attendu: la grille reste en place | obtenu: la grille saute d'environ 96 px (ligne Boucle/Note qui apparaît) ; au chap 3 (écran 85) elle saute de 48 px et la ligne 2 passe sous le panneau
    symptome: perdu | gravite: finition | revu: oui: ecran 85 | banc?: non | promesse: -
  - geste: 182 | ecran.vu: 184 | cible: Le morceau garde son nom « Mon projet 1 ». | geste.type: touche
    attendu: fichier nommé « Mon projet 1 » et un volume compréhensible | obtenu: fichier « Mon-morceau-20261211-174558.m4a » ; « −13,8 LUFS » annoncé puis « −17,0 LUFS intégrés · crête −2,3 dBTP · Cible : aucune », incompris à 14 ans
    symptome: texte-faux | gravite: finition | revu: oui: ecran 194 | banc?: non | promesse: -
  - geste: 168 | ecran.vu: 169 | cible: Acid 303 | geste.type: touche
    attendu: les pistes du tuto (Batterie, Accords, Basse, Mélodie) | obtenu: une piste « Acid 303 » inconnue en 2e place du mix, Mélodie cachée à droite
    symptome: incompris | gravite: finition | revu: oui: ecran 174 | banc?: non | promesse: -
mots-faux:
  - ecran: 178 | vu: LUFS | attendu: volume
  - ecran: 184 | vu: dBTP | attendu: crête du son
