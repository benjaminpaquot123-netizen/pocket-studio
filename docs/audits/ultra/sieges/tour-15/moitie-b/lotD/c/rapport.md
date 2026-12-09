code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: c | profil: t15-Dc | lang: it | device: phone | font: 100 | mode: pro
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P021 | texte: Registra la mia melodia / Hai 4 battute per suonare la tua melodia | ecran: 54 | tenue: oui | pourquoi: 4 touches sur Do pendant la prise = « La tua take: 4 note », posées sur les noires (image écran 58)
promesse: id=P022 | texte: ▶ questa parte / ▶ il brano | ecran: 80 | tenue: oui | pourquoi: ▶ joue, ■ arrête (écrans 45/46) ; avec A dans la ligne du temps et Loop éteint, « il brano » s'arrête seul à la fin (écran 81)
promesse: id=P058 | texte: Accordi | ecran: 43 | tenue: oui | pourquoi: un toucher sur Do3 pose Do-Mi-Sol, sur La3 pose La-Do-Mi (écrans 43/44) ; « Copia sulle battute seguenti » pas trouvé (écrans 67, 71, 72)
hesitations:
  - ecran: 12 | cherchais: changer de pad dans la grille des pas | regarde: le titre « PASSI: KICK » replie la grille et montre « SUONO DEL PAD »
  - ecran: 29 | cherchais: la piste Basso que je venais d'ajouter | regarde: onglet « Basso rotondo » coupé au bord, la touche ne fait rien
  - ecran: 67 | cherchais: copier l'accord sur les mesures suivantes | regarde: menu appui-long « Copia la nota / Duplica / Elimina la nota » seulement
abandon: jamais
incidents-banc:
defauts:
  - geste: #82 | ecran.vu: 82 | cible: A  ·  trovati nelle tue note  Fa Fa Fa Fa | geste.type: touche
    attendu: les accords écrits dans A : Do (pas 1) et La m (pas 9) | obtenu: « Fa Fa Fa Fa » pour les 4 mesures, aussi sur le bouton « Accordi del brano A Fa Fa Fa Fa » (écran 78)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 83 | banc?: non | promesse: P058
  - geste: #28 | ecran.vu: 28 | cible: Basso | geste.type: touche
    attendu: la nouvelle piste « Basso rotondo » s'ouvre, comme « Accordi (pad) » au geste #41 | obtenu: on reste sur Batteria, la nouvelle piste est un onglet coupé au bord droit
    symptome: mauvais-ecran | gravite: contourne-en-3-gestes | revu: oui: ecran 29 | banc?: non | promesse: -
  - geste: #29 | ecran.vu: 29 | cible: Basso rotondo | geste.type: touche
    attendu: ouvrir la piste Basso | obtenu: rien, il faut glisser la rangée d'onglets puis retoucher (#30, #31)
    symptome: texte-coupe | gravite: contourne-en-2-gestes | revu: oui: ecran 30 | banc?: non | promesse: -
  - geste: #12 | ecran.vu: 12 | cible: PASSI: KICK | geste.type: touche
    attendu: rien, ou le choix du pad | obtenu: la grille des pas disparaît, remplacée par « SUONO DEL PAD » ; retoucher le titre la remet (#16)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 16 | banc?: non | promesse: -
  - geste: #57 | ecran.vu: 57 | cible: Tieni | geste.type: touche
    attendu: la piste Synth reste en boucle d'1 battuta comme avant | obtenu: la prise a passé la piste à « 4 batt. » sans le dire
    symptome: incompris | gravite: finition | revu: oui: ecran 58 | banc?: non | promesse: P021
  - geste: #55 | ecran.vu: 55 | cible: Ferma | geste.type: touche
    attendu: la prise et la lecture s'arrêtent | obtenu: la prise s'arrête mais ■ reste affiché, le transport continue de jouer
    symptome: incompris | gravite: finition | revu: oui: ecran 56 | banc?: temps | promesse: P021
  - geste: #65 | ecran.vu: 65 | cible: Accordi | geste.type: touche
    attendu: le mode « Accordi » et la grille 1/16 restent choisis quand je reviens sur la piste | obtenu: « Accordi » décoché, la grille revenue à 1/8 (écran 60)
    symptome: perdu | gravite: finition | revu: oui: ecran 60 | banc?: non | promesse: P058
  - geste: #67 | ecran.vu: 67 | cible: Copia la nota / Duplica / Elimina la nota | geste.type: appui-long
    attendu: « Copia sulle battute seguenti » pour que les accords suivent | obtenu: absent de ce menu, du Pad accordi (#71) et du menu ⋮ de piste (#72)
    symptome: sans-aide | gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: P058
mots-faux:
