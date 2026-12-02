code testé : dee2a89e7d9c2b11f7625672a74258c97a915a59
joué par : sous-agent neuf
siege: c | profil: t11-Bc | lang: fr | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Bravo, c'est réussi ! / Réussi | ecran: 34 | tenue: oui | pourquoi: « Bravo, c'est réussi ! » (écrans 34, 112) et « Réussi » (20, 134, 156) après chaque étape juste
promesse: id=P061 | texte: Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. | ecran: 173 | tenue: oui | pourquoi: texte exact affiché à la fin du tuto (« Tuto fini : bravo ! »)
promesse: id=P062 | texte: Montre-moi | ecran: 151 | tenue: oui | pourquoi: l'appli fait le geste (tempo 105 écran 13-15, cases de tom écran 151) puis remet comme avant
promesse: id=t11-Bc-1 | texte: Écoute le Couplet : la batterie et la basse démarrent, la mélodie se tait. | ecran: 104 | tenue: oui | pourquoi: grille de ma partie Couplet (écrans 143-146) : 0 case allumée sur Tom grave/médium/aigu ; « sans toms » jamais écrit, toms cités seulement au Pré-refrain (écran 107)
oeil-neuf: q1 | ecran: 173 | image: 173 | Partager, M4A/WAV, Mes fichiers, ?, Écouter mon morceau, Recommencer, Fermer le tuto, puce « ↓ La suite » et onglets ont l'air touchables, et le sont
oeil-neuf: q6 | ecran: 173 | image: 173 | preuve : « Bravo, ton morceau est fini ! » (+ feuille « C'est prêt » avant) ; ensuite : Écouter mon morceau ou Fermer le tuto
oeil-neuf: q9 | ecran: 173 | image: 173 | rien de coupé sur l'image ; seul le texte dit « Nom du morceau » [coupé] sous l'en-tête
hesitations:
  - ecran: 7 | cherchais: Synthwave | regarde: liste d'environ 36 styles sans recherche, trouvé après 4 défilements
  - ecran: 22 | cherchais: « les deux boutons entourés » | regarde: deviné Mineure puis La
  - ecran: 149 | cherchais: quel pad de tom et quelle mesure | regarde: 3 lignes de toms, aucun contour, j'ai pris Montre-moi
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: code testé dee2a89e7, le brief annonçait 25e225dfd
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read du brief et des consignes, Read de mes images, cat/ls/grep sur rapport.md, cmd-*.txt et journal.txt de mon dossier
defauts:
  - geste: 150 | ecran.vu: 151 | cible:  Montre-moi | geste.type: touche
    attendu: l'appli allume 3 cases à la suite juste avant le dernier temps, comme demandé | obtenu: 4 cases allumées sur Tom médium ; moi avec 3 cases : « Réussi » (écran 156)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 156 | banc?: non | promesse: P062
  - geste: 148 | ecran.vu: 149 | cible:   Y aller | geste.type: touche
    attendu: Y aller montre le pad de tom et l'endroit à toucher | obtenu: 3 lignes de toms, aucun contour, mesure à utiliser floue
    symptome: sans-aide
    gravite: contourne-en-2-gestes | revu: oui: ecran 151 | banc?: non | promesse: -
  - geste: 25 | ecran.vu: 26 | cible: Kit : Perso ▾ | geste.type: touche
    attendu: le kit synthwave affiché, puisque le tuto dit qu'il « est déjà chargé » | obtenu: l'écran montre « Kit : Perso »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: bouton ▶  Écouter mon morceau | geste.type: touche
    attendu: le mot du bouton entier | obtenu: « Écouter mon morceau » coupé (points de suspension)
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: Y aller | geste.type: touche
    attendu: la consigne nomme les deux boutons à toucher | obtenu: « touche les deux boutons entourés » sans dire lesquels (Mineure, La)
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 165 | ecran.vu: 167 | cible: Volume de Accords | geste.type: glisse
    attendu: « Normal » passe à « −1 » comme dit l'étape | obtenu: un glissé donne « −4 », accepté quand même
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 104 | ecran.vu: 105 | cible: Intro | geste.type: touche
    attendu: la puce Intro lisible dans la frise d'énergie | obtenu: coupée au bord gauche (« ntro »)
    symptome: texte-coupe
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 87 | ecran.vu: 88 | cible: Piano roll | geste.type: touche
    attendu: des lignes de notes assez grandes pour le pouce | obtenu: lignes d'environ 9 px, notes fines (ch7)
    symptome: hors-pouce
    gravite: finition | revu: non | banc?: non | promesse: -
