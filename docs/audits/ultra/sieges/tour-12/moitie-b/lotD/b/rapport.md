code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: b | profil: t12-Db | lang: es | device: phone | font: 130 | mode: simple
mission: remix-voix | buts: separe (oui, écran 8/11), decoupe (oui, écran 38), pose (oui, écran 28 piste « Voz 1 »)
promesse: id=P005 | texte: « Extraer la voz de una canción Elige una canción del teléfono: la app separa la voz, la batería, el bajo y el resto. » | ecran: 3 | tenue: oui | pourquoi: le tablero montre Batería / Bajo / Resto / Voz (écran 11)
promesse: id=P040 | texte: - | ecran: - | tenue: pas vue | pourquoi: le chemin « Sons › Remix » n'apparaît jamais ; le message des frases renvoie à « Sonidos › Batería », absent en mode simple
promesse: id=P120 | texte: « Elige trozos de cada pista y ponlos en tus pads, en el Live o en una pista. » | ecran: 8 | tenue: non | pourquoi: « → Pad » met la voix sur « pad en vivo 1 » (écran 75), pas sur un pad libre ; dans Pad Live le pad 1 reste « + »
hesitations:
  - ecran: 9 | cherchais: choisir la seule voix à couper | regarde: « Cortar la canción » coupe toute la chanson, forme d'onde vide
  - ecran: 13 | cherchais: le bouton « → Pad » | regarde: panneau d'actions minuscule sous la carte flottante, deux glissés pour le trouver
  - ecran: 50 | cherchais: comment faire sonner la chanson sans voix | regarde: « Reproducir » joue le projet, la chanson reste coupée
abandon: jamais
incidents-banc:
  - geste: 1 | attente: >600 | vu: premier « regarde » très lent pendant le démarrage du banc (passé en arrière-plan)
  - outils hors human-act : cat/ls du dossier du siège (consignes, journal), Read des captures du siège, une attente Monitor
defauts:
  - geste: #15 | ecran.vu: 16 | cible: « → Pad » | geste.type: touche
    attendu: la voix va sur un pad libre, avec un retour visible | obtenu: rien de visible ; plus tard, sous le pli : « “Voz 1” ya está en el pad en vivo 1: sin copia. » ; aucun pad Voz dans Ritmo
    symptome: mauvais-ecran | gravite: contourne-en-4 | revu: oui: ecran 75 | banc?: non | promesse: P120
  - geste: #55 | ecran.vu: 56 | cible: « Batería / Bajo / Resto / Voz [Silenciada] » | geste.type: glisse
    attendu: interrupteurs des pistes visibles sur la page Remix | obtenu: cachés ; il faut toucher le titre « CANCIÓN: MA CHANSON PRÉFÉRÉE » puis faire défiler
    symptome: cache | gravite: contourne-en-4 | revu: non | banc?: non | promesse: -
  - geste: #62 | ecran.vu: 63 | cible: « Ritmo » | geste.type: touche
    attendu: la chanson sans voix continue pendant que je joue les pads | obtenu: l'écoute Remix s'arrête en changeant d'onglet ; le pad sonne seul (écran 64)
    symptome: perdu | gravite: contourne-en-4 | revu: non | banc?: son | promesse: -
  - geste: #59 | ecran.vu: 60 | cible: « Reproducir la canción » | geste.type: touche
    attendu: la chanson joue avec batterie, basse et reste activés | obtenu: le projet joue, toutes les parties de la chanson restent coupées
    symptome: incompris | gravite: contourne-en-3 | revu: oui: ecran 41 | banc?: son | promesse: -
  - geste: #37 | ecran.vu: 38 | cible: « 6 frases en los pads 9 a 14. Para tocar en Sonidos › Batería. » | geste.type: touche
    attendu: un chemin qui existe | obtenu: « Sonidos › Batería » n'existe pas en simple (onglets Mi canción/Ritmo/Teclado/Mix/Compartir) ; les frases remplacent Tom medio, Tom agudo, Rim, Cowbell, Platillo, Shaker
    symptome: texte-faux | gravite: contourne-en-2 | revu: non | banc?: non | promesse: P040
  - geste: #14 | ecran.vu: 15 | cible: « → Elegir el pad » | geste.type: glisse
    attendu: la rangée d'actions lisible | obtenu: la carte flottante de la piste couvre « → Pad / → Elegir el pad » ; « → Elegir el pad » touché à moitié : rien (geste 25)
    symptome: cache | gravite: contourne-en-3 | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: #79 | ecran.vu: 81 | cible: « Pad Live » | geste.type: touche
    attendu: la voix sur le pad live 1 comme annoncé | obtenu: autre projet « Live », pad 1 vide « + », bloqué sur « Preparando los pads listos para tocar… » après 10 s
    symptome: lent | gravite: contourne-en-3 | revu: non | banc?: temps | promesse: P120
  - geste: #26 | ecran.vu: 27 | cible: « → Pista » | geste.type: touche
    attendu: un message visible | obtenu: « “Voz 1” está en una nueva pista de audio, en el compás 8. » trouvé sous le pli seulement à l'écran 36
    symptome: cache | gravite: finition | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: #8 | ecran.vu: 9 | cible: « ✂ … » | geste.type: touche
    attendu: étiquette « Un trozo » et « Escuchar el trozo » entiers | obtenu: coupés ; aussi « Tablero de … » et « Ma chanson p… » à l'écran 11
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 11 | banc?: non | promesse: -
  - geste: #7 | ecran.vu: 8 | cible: « Compartir » | geste.type: touche
    attendu: onglets lisibles | obtenu: « Compartir » coupé au bord droit, « Tocar con mi canción » coupé sous les boutons collants
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 38 | vu: Sonidos › Batería | attendu: Ritmo
