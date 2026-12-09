code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: a | profil: t12-Ba | lang: de | device: phone | font: 100 | mode: pro
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P030 | texte: « Mach mir einen Track Wähle einen Stil: Die App macht den Track, der Guide hilft dir beim Fertigstellen. » / « Hör ihn dir an und mach ihn zu deinem » | ecran: 10 | tenue: oui | pourquoi: Deep House court créé avec Drums, Bass, Kurze Akkorde, Melodie (écran 36), puis je l'ai fait mien (son, notes, parties changés et gardés après retour, écrans 32-33)
promesse: id=P034 | texte: « Melodie Sound ändern » / « Tippe auf einen Sound: Er ersetzt den Sound dieser Spur im ganzen Song. » | ecran: 38 | tenue: oui | pourquoi: en Einfach, un toucher sur le son (Trance-Melodie) le remplace et une note s'entend aussitôt ; il faut d'abord un toucher pour ouvrir la liste (texte exact de la promesse pas vu)
promesse: id=P037 | texte: « Fill am Ende » / « Break danach · 4 Takte » / « Build-up davor · 4 Takte » | ecran: 29 | tenue: oui | pourquoi: appui long sur « A · Intro » ouvre Fill, Break et Build-up ; Break ajouté, plan « Intro → Break → Build-up → Drop → Ende » (écran 30)
hesitations:
  - ecran: 18 | cherchais: les notes de la mélodie | regarde: Teil A · Intro montre « Notenraster: 0 Noten », il a fallu changer de partie (C · Drop) et faire glisser la page pour voir la grille (cachée sous la barre du Guide)
  - ecran: 12 | cherchais: la piste mélodie | regarde: onglets de pistes à faire défiler deux fois, la piste s'appelle « Lead » et son sous-titre « Voix 1 · Voix découpées »
abandon: jamais
incidents-banc:
defauts:
  - geste: 39 | ecran.vu: 38 | cible: texte « Neuer Sound: Trance-Melodie » @ 242,42 | geste.type: touche
    attendu: toucher le bouton de mode « Einfach » en haut pour revenir en Pro | obtenu: rien ne se passe, le bandeau « Neuer Sound … / Abbrechen » recouvre toute la barre du haut (nom du projet, mode, partie, lecture) ; mon toucher suivant a ouvert par erreur le son de « Gegenstimme »
    symptome: cache | gravite: contourne-en-2-gestes | revu: oui: ecran 17 (image, même bandeau sur la barre du haut) | banc?: temps | promesse: -
  - geste: 25 | ecran.vu: 25 | cible: icône (poubelle et traits) «  Leeren » @ 500,378 | geste.type: touche
    attendu: une confirmation ou un message « 8 Noten gelöscht · Rückgängig » | obtenu: les 8 notes de la partie Drop effacées d'un coup, sans question ni message ; seul « Rückgängig » en bas les rend (écran 26)
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 32 | cible: texte « Erledigt: Break von 4 Takten nach A · Intro » @ 242,42 | geste.type: touche
    attendu: en rouvrant le projet par « Weiter », pas d'ancien message | obtenu: le bandeau « Erledigt: Break … / Abbrechen » de l'action faite avant de sortir réapparaît
    symptome: incompris | gravite: finition | revu: non | banc?: temps | promesse: -
  - geste: 18 | ecran.vu: 20 | cible: dessin « Notenraster: 6 Noten » [coupé] @ 321,946 | geste.type: touche
    attendu: voir la grille des notes en ouvrant « Noten » | obtenu: la grille commence juste au-dessus de la barre du Guide, à peine une ligne visible ; il faut faire glisser la page
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 21 | banc?: non | promesse: -
mots-faux:
  - ecran: 4 | vu: Akai MPC60 · 1 Sounds | attendu: 1 Sound
  - ecran: 7 | vu: Sélection House, Voix découpées | attendu: (nom allemand, non traduit du français)
  - ecran: 13 | vu: Lead Voix 1 · Voix découpées | attendu: Vocal 1 · Geschnittene Vocals
  - ecran: 36 | vu: Doublure | attendu: Dopplung
  - ecran: 17 | vu: Abbrechen (pour annuler le changement déjà fait) | attendu: Rückgängig
