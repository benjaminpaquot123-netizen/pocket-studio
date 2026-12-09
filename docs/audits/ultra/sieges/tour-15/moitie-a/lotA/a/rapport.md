code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: a | profil: t15-Aa-lyceenne-curieuse-niveau0 | lang: fr | device: phone | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P046 | texte: « 3:12 » / « 26 passages · 9 parties différentes » (Intro mesure 1/104) | ecran: 13 | tenue: oui | pourquoi: « Fais-moi un morceau » → Phonk → « Créer et écouter » : un morceau de 3:12 joue tout de suite (écran 8), en 3 touches après le style.
promesse: id=P039 | texte: « Tout est prêt : aucun solo oublié, aucune piste coupée. » puis « Ta vidéo est prête. » | ecran: 28 | tenue: oui | pourquoi: les vérifications sont là (sous « ↓ La suite », écran 28) et la vidéo part bien (écran 36) ; mais le partage M4A reste bloqué à 100 % (écrans 22-26 et 39-43) et la phrase « Tout est fait : ton morceau est prêt à partager. » n'est jamais apparue.
promesse: id=P027 | texte: (pas de ⤴ vu) | ecran: 8 | tenue: non | pourquoi: en haut à droite il y a « ▶ cette partie », sur tous les écrans du morceau (8, 13, 28, 37) ; le partage est l'onglet « Partager » en bas à droite, pas un ⤴ en haut.
hesitations:
  - ecran: 6 | cherchais: le bouton pour valider le style Phonk | regarde: « ▶ Créer et écouter » était coupé tout en bas, j'ai dû faire glisser pour le voir
  - ecran: 10 | cherchais: passer direct au refrain avec « Jouer depuis… » | regarde: ça a écrit « Intro Refrain : ensuite » et le son est resté sur la partie A, je n'ai pas compris si ça avait marché
  - ecran: 22 | cherchais: quand mon fichier M4A allait enfin s'ouvrir pour l'envoyer | regarde: « 100 % » pendant plusieurs minutes, rien d'autre ne bouge
abandon: jamais
incidents-banc:
  - geste: 8 | attente: 0 | vu: outils hors human-act : Read sur screen-8-grille.png, puis ls/cat de journal.txt et rapport.md, tous dans le dossier du siège
  - geste: 22 | attente: 370 | vu: export M4A affiché « 100 % » sans fin (banc : compression M4A du banc, durée non représentative)
  - geste: 30 | attente: 380 | vu: la vidéo annonce « Moins d'une minute, en général. » et met ~6 min sur le banc (banc : temps)
defauts:
  - geste: 14 | ecran.vu: 15 | cible: texte « Un partage est déjà en cours : attends qu'il finisse. · 46 % » | geste.type: retour
    attendu: après un retour pendant « Je prépare ton morceau… », soit le partage continue et avance, soit il est annulé clairement
    obtenu: le pourcentage reste figé à 46 % pendant ~2 min (écrans 15-18), « Partager » grisé et aucun bouton Annuler sur cet écran ; en changeant d'onglet et en revenant (écran 20) le message a disparu sans rien dire : ni fichier, ni « annulé »
    symptome: perdu | gravite: contourne-en-3-gestes | revu: non | banc?: temps | promesse: P039
  - geste: 41 | ecran.vu: 42 | cible: bouton « Annuler » @ 475,748 | geste.type: touche
    attendu: « Annuler » arrête la préparation du fichier et je peux recommencer
    obtenu: la fenêtre se ferme mais « Un partage est déjà en cours : attends qu'il finisse. · 100 % » reste, « Partager », la vidéo et le .zip sont grisés (écrans 42-43) ; la première fois (geste 26, écran 27) le même Annuler avait marché
    symptome: incompris | gravite: contourne-en-3-gestes | revu: oui: ecran 27 (différent) | banc?: temps | promesse: P039
  - geste: 21 | ecran.vu: 22 | cible: texte «   100 % » | geste.type: touche
    attendu: à 100 %, le choix de l'appli pour envoyer s'ouvre (« Ensuite, choisis l'appli pour l'envoyer. »)
    obtenu: reste sur « Je prépare ton morceau… 100 % » plus de 6 minutes, deux fois (écrans 22-26 et 39-41) ; aucun signe que la compression avance encore
    symptome: lent | gravite: contourne-en-6-gestes | revu: oui: ecran 39 | banc?: temps | promesse: P039
  - geste: 9 | ecran.vu: 10 | cible: texte « 2 · Refrain » | geste.type: touche
    attendu: « Jouer depuis… » 2 · Refrain : le refrain joue tout de suite
    obtenu: le haut affiche « Intro Refrain : ensuite » et le son reste sur la partie « A » ; « ensuite » n'est expliqué nulle part
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 9 | cible: texte « 2 · Refrain » / « 7 · Couplet » | geste.type: touche
    attendu: un ordre de morceau qui se lit (intro, couplet, refrain…)
    obtenu: la liste enchaîne Intro puis trois « Refrain » de suite, puis deux « Refrain 2 », le premier « Couplet » n'arrive qu'en 7e ; pour moi c'est bizarre
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 6 | ecran.vu: 6 | cible: bouton ▶ «  Créer et écouter » [coupé] @ 322,1276 | geste.type: touche
    attendu: après avoir touché la carte Phonk, le bouton pour créer se voit
    obtenu: le bouton apparaît coupé sous le bord de l'écran, il faut faire glisser pour le trouver
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P046
  - geste: 27 | ecran.vu: 28 | cible: bouton « Auto (style) » [coupé, sélectionné] / bouton « Désactivée » [coupé] | geste.type: touche
    attendu: un titre qui dit à quoi servent « Auto (style) » et « Désactivée »
    obtenu: après « ↓ La suite », ces deux boutons sont coupés en haut, sans aucun titre visible ; je ne sais pas ce que j'active
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 13 | cible: texte « Volume : −7,0, le volume habituel de ton style » | geste.type: touche
    attendu: des mots de tous les jours en mode Simple
    obtenu: « −7,0 » sans unité, et « Streaming » / « Club » / « Volume visé » : je ne sais pas quoi choisir pour une story
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 13 | vu: −7,0 | attendu: −7,0 LUFS (ou « moyen », « fort »)
