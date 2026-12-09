code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: a | profil: t12-Aa-lyceenne-curieuse-niveau0 | lang: fr | device: phone | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P046 | texte: « Complet environ 3 min » / « 2:58 » « 26 passages · 9 parties différentes » | ecran: 6, 12, 25 | tenue: oui | pourquoi: Hip-hop › Trap › « Créer et écouter » : le morceau joue tout de suite, 104 mesures, 2 min 58 s, Intro/Refrain/Couplet.
promesse: id=P039 | texte: « Tout est prêt : aucun solo oublié, aucune piste coupée. » | ecran: 12, 27 | tenue: non | pourquoi: le gros bouton « Partager » est visible d'abord, les vérifications ne se voient qu'après « ↓ La suite » (écran 27) ; la phrase « Tout est fait : ton morceau est prêt à partager. » n'apparaît pas.
promesse: id=P027 | texte: (bouton en haut à droite : « ▶ cette partie ») | ecran: 7 | tenue: non | pourquoi: aucun ⤴ en haut à droite ; le partage est l'onglet « Partager » en bas à droite.
hesitations:
  - ecran: 12 | cherchais: comprendre « Volume : −8,5 », « Streaming / Club / Volume visé » | regarde: des chiffres et mots de pro, je n'ai rien touché
  - ecran: 15 | cherchais: pourquoi le partage reste à 33 % | regarde: « Un partage est déjà en cours : attends qu'il finisse. · 33 % », rien d'autre à toucher
  - ecran: 7 | cherchais: où partager | regarde: onglet « Partager » en bas, trouvé vite
abandon: jamais
incidents-banc:
  - geste: 23 | attente: 215 | vu: export bloqué à « 100 % » environ 3 min 30 avant la fenêtre de partage (encodeur du banc, banc : temps)
defauts:
  - geste: 13 | ecran.vu: 14 | cible: texte « Un partage est déjà en cours : attends qu'il finisse. · 33 % » | geste.type: retour
    attendu: après un retour pendant « Je prépare ton morceau… », le partage continue et la fenêtre d'envoi s'ouvre quand c'est fini (ou je peux revenir à la progression)
    obtenu: la progression reste figée à 33 % pendant plus de 100 s, « Partager » est désactivé, aucun moyen de rouvrir ; en touchant « Arrêter » (la musique), le partage disparaît sans aucun message et « Partager » redevient actif
    symptome: perdu
    gravite: contourne-en-2-gestes | revu: oui: ecran 32 | banc?: temps | promesse: P039
  - geste: 30 | ecran.vu: 31 | cible: bouton « Annuler » @ 475,748 | geste.type: touche
    attendu: « Annuler » arrête la préparation du fichier
    obtenu: la fenêtre se ferme mais le partage n'est pas annulé : « Un partage est déjà en cours : attends qu'il finisse. · 100 % », bloqué encore 60 s, « Partager » désactivé
    symptome: texte-faux
    gravite: contourne-en-2-gestes | revu: non | banc?: temps | promesse: -
  - geste: 6 | ecran.vu: 7 | cible: bouton ▶ « cette partie » @ 535,42 | geste.type: touche
    attendu: un ⤴ tout en haut à droite pour partager, comme promis
    obtenu: en haut à droite il y a « ▶ cette partie » ; le partage est seulement l'onglet du bas
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: P027
  - geste: 11 | ecran.vu: 12 | cible: bouton (trois points reliés) «   Partager » @ 294,791 | geste.type: touche
    attendu: voir les vérifications avant le bouton qui crée le fichier
    obtenu: les vérifications (« Tout est prêt : aucun solo oublié… ») sont cachées sous « ↓ La suite », le bouton Partager passe avant
    symptome: cache
    gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: P039
  - geste: 24 | ecran.vu: 25 | cible: texte « Niveau : moins fort que la cible · Auto (style) » | geste.type: touche
    attendu: un message simple et cohérent sur le volume
    obtenu: avant : « Volume : −8,5, le volume habituel de ton style » ; après : « moins fort que la cible », « Volume · −9,6 » ; chiffres sans sens pour une débutante, et ça se contredit
    symptome: incompris
    gravite: finition | revu: non | banc?: son | promesse: -
