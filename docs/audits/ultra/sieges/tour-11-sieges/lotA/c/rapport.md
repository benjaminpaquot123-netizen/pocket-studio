code testé : 87ab9bec8f4a7a0b64cb71374b4a683053c1ccc6
joué par : sous-agent neuf
siege: c | profil: t11-Ac | lang: en | device: phone | font: 100 | mode: pro
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P022 | texte: ▶ « the song » / ■ « this part » | ecran: 49 | tenue: oui | pourquoi: lecture et arrêt marchent sur Structure, Mix, Live, Sounds (écrans 45-57, 108-110) ; aucun bouton « ⟳ Boucler » trouvé, seulement « Loop 1 bar » dans le piano roll
promesse: id=P026 | texte: « Hit 3 » Strong/Medium/Soft | ecran: 72 | tenue: non | pourquoi: l'appui long sur un pas marche, mais l'appui long sur une note n'offre pas fort/doux (écran 34) et deux touches ne remettent ni le fader (écran 54) ni le Cutoff (écran 81) à zéro
promesse: id=P028 | texte: « Keyboard » / « Scale » | ecran: 67 | tenue: non | pourquoi: en Pro le clavier est chromatique ; la touche noire C# a été jouée et gardée en note C#4 alors que la gamme est C major
promesse: id=P020 | texte: « Undo » / « Redo » | ecran: 68 | tenue: oui | pourquoi: Undo et Redo ont défait et refait la frappe, le fader et la prise (écrans 15, 16, 55, 68, 82)
oeil-neuf: q1 | ecran: 110 | image: 110 | le piano roll des Chords, onglets de pistes en haut, Guide et transport en bas : on comprend où on est
oeil-neuf: q6 | ecran: 110 | image: 110 | la page a défilé seule pendant la lecture : les notes des accords sont hors de vue, seules les barres de vélocité restent
oeil-neuf: q9 | ecran: 110 | image: 110 | l'onglet « Effects » est coupé à droite et la flèche → n'est pas touchable
hesitations:
  - ecran: 21 | cherchais: piano roll | regarde: l'onglet s'appelle « Notes »
  - ecran: 19 | cherchais: une piste basse | regarde: cachée derrière « + Track »
  - ecran: 46 | cherchais: « ⟳ Boucler » | regarde: introuvable, seulement l'icône grisée « A bar 1/1 »
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: le banc écrit « code testé : 87ab9bec8… » alors que la consigne annonçait 25e225dfd
  - geste: - | attente: 0 | vu: outils hors human-act : none
defauts:
  - geste: #63 | ecran.vu: 67 | cible: bouton @ 62,805 (touche noire C#) | geste.type: touche
    attendu: clavier limité à la gamme, pas de fausse note | obtenu: C#4 écrit dans la piste Chords après « Keep »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 67 | banc?: non | promesse: P028
  - geste: #65 | ecran.vu: 67 | cible: « Keep » (Your take: 2 notes) | geste.type: touche
    attendu: la boucle reste à 1 mesure | obtenu: la boucle passe en silence à 4 mesures (bars 1-4)
    symptome: perdu | gravite: contourne-en-1-gestes | revu: oui: ecran 68 | banc?: non | promesse: -
  - geste: #53 | ecran.vu: 54 | cible: fader de la piste Bass (-21.8 dB) | geste.type: touche
    attendu: deux touches remettent à 0 dB | obtenu: reste à -21.8 ; même chose sur le Cutoff (#81, 2.9 kHz)
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 81 | banc?: non | promesse: P026
  - geste: #34 | ecran.vu: 34 | cible: note C2 du piano roll | geste.type: appui-long
    attendu: plus fort / plus doux | obtenu: menu « Copy the note / Duplicate / Delete the note » seulement
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui: ecran 34 | banc?: non | promesse: P026
  - geste: #20 | ecran.vu: 20 | cible: « Bass The low notes under the drums » | geste.type: touche
    attendu: la nouvelle piste Bass est ouverte | obtenu: la vue reste sur Drums (alors que Chords, elle, s'ouvre)
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #50 | ecran.vu: 50 | cible: fader de la piste Bass (Mix) | geste.type: glisse
    attendu: le fader suit le doigt | obtenu: rien ne bouge tant qu'on ne prend pas la poignée
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 52 | banc?: non | promesse: -
  - geste: #58 | ecran.vu: 59 | cible: « Keyboard » 2 octaves (touches du bas) | geste.type: touche
    attendu: touches entières | obtenu: bas des touches caché par la barre Guide
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #87 | ecran.vu: 88 | cible: onglet « Bass Round » (Sounds) | geste.type: retour
    attendu: retrouver le piano roll | obtenu: liste de sons « Pads / Basses… » ; le piano roll est tout en haut d'une page très longue (5 glissés)
    symptome: perdu | gravite: contourne-en-5-gestes | revu: oui: ecran 105 | banc?: non | promesse: -
  - geste: #17 | ecran.vu: 17 | cible: image → @ 577,187 | geste.type: touche
    attendu: fait défiler les onglets de pistes | obtenu: rien
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #83 | ecran.vu: 83 | cible: icône ↶ « Undo » | geste.type: touche
    attendu: voir ce qui est défait | obtenu: rien de visible ne change, aucun message
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: P020
mots-faux:
  - ecran: 21 | vu: Notes | attendu: Piano roll
