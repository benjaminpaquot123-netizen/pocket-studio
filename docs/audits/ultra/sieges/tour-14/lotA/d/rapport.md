code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae
joué par : sous-agent neuf
siege: d | profil: t14-Ad | lang: es | device: phone | font: 130 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: ¡Bravo, lo has conseguido! / Conseguido | ecran: 11 | tenue: non | pourquoi: dit « Conseguido » sur une étape fausse (#32, #67) et garde le Bravo après Deshacer (#105), mais refuse un ch11 fait comme écrit (#202, #224)
promesse: id=P061 | texte: ¡Casi terminado! Te queda 1 paso. | ecran: 243 | tenue: pas vue | pourquoi: le Bravo final n'est jamais venu, l'étape « automatiza el Corte » (ch11) ne se valide pas
promesse: id=P063 | texte: El modo también elige el nivel del tutorial. / Con el tutorial Simple | ecran: 4 | tenue: oui | pourquoi: le choix Pro a bien donné le tuto Pro
promesse: id=P020 | texte: (phrase non vue ; boutons ↶ Deshacer ↷ Rehacer) | ecran: 26 | tenue: pas vue | pourquoi: la phrase promise n'est jamais apparue ; Deshacer/Rehacer marchent (écrans 26, 27, 105, 106)
oeil-neuf: q1 | ecran: 247 | image: 247 | Grabar, Automatizar un ajuste, Lo que suena, Vaciar, poubelle, Capítulos, ⌃, Leer se voient ; la zone où dessiner (« dibújala abajo ») est cachée sous la fiche du tuto
oeil-neuf: q6 | ecran: 247 | image: 247 | après ma courbe (écran 224) aucune preuve : la fiche reste « Paso 2/2 » et l'en-tête redit « Curva nueva: dibújala abajo »
oeil-neuf: q9 | ecran: 247 | image: 247 | « Abre (brillante) o… » coupé par la fiche du tuto ; consigne tronquée « en el … » derrière « Leer »
hesitations:
  - ecran: 33 | cherchais: quelles cases de hi-hat doivent être fortes | regarde: la consigne « fantasmas suaves » ne le dit pas
  - ecran: 204 | cherchais: pourquoi l'envoi reverb d'Acordes à 32 % ne valide pas | regarde: Muéstramelo (#209) règle en fait la Caja, pas Acordes
abandon: jamais
incidents-banc:
  - geste: 38-48 | attente: 0 | vu: erreur du testeur : une boucle shell a joué 11 touches d'affilée
  - geste: 1-158 | attente: 0 | vu: erreur du testeur : tubes head/grep/sed et cd autour de human-act (tracebacks BrokenPipe), quelques appels lancés en parallèle
defauts:
  - geste: 202 | ecran.vu: 204 | cible: Te toca: en Mix, sube “Envío de reverb” en la pista “Acordes”. | geste.type: glisse
    attendu: Envío reverb d'Acordes monté (32 %, « Acordes ✓ ») = étape réussie | obtenu: rien ; seule la Caja (#213) valide, la consigne dit Acordes
    symptome: texte-faux | gravite: contourne-en-9-gestes | revu: oui: ecran 208 | banc?: non | promesse: P059
  - geste: 224 | ecran.vu: 247 | cible: Te toca: automatiza el “Corte” del filtro de la pista “Acordes” en el Break: una curva que sube del principio al final, el piano se abre. | geste.type: glisse
    attendu: courbe Filtro Corte d'Acordes montante dessinée sur le Break = Conseguido | obtenu: rien ; Muéstramelo (#245) ne montre rien et remet tout ; Bravo final bloqué (« Te queda 1 paso »)
    symptome: rien | gravite: mission-impossible | revu: non | banc?: non | promesse: P061
  - geste: 32 | ecran.vu: 32 | cible: case du clap (appui-long) | geste.type: appui-long
    attendu: fiche de force « Medio » | obtenu: case posée à 100 % sans fiche, et le tuto valide quand même
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 67 | ecran.vu: 67 | cible: Conseguido | geste.type: touche
    attendu: refus tant qu'une case est Suave au lieu de Fuerte | obtenu: « Conseguido »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 105 | ecran.vu: 105 | cible: ↶ Deshacer | geste.type: touche
    attendu: l'étape défaite repasse à « Te toca » | obtenu: Bravo et « Paso siguiente » restent affichés
    symptome: texte-faux | gravite: finition | revu: oui: ecran 106 | banc?: non | promesse: P020
  - geste: 36 | ecran.vu: 36 | cible: Muéstramelo | geste.type: touche
    attendu: hi-hats avec « fantasmas suaves » comme dit la consigne | obtenu: tout posé à 100 %
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 65 | ecran.vu: 65 | cible: ✕ (fiche Golpe) | geste.type: touche
    attendu: fermer la fiche | obtenu: la fiche se ferme seule avant, la touche tombe sur « ? »
    symptome: perdu | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 126 | ecran.vu: 126 | cible: puce « A tie› » [coupé] | geste.type: touche
    attendu: grille immobile sous le doigt | obtenu: après la 1re action la grille descend (41 px aux #188, #192)
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 192 | banc?: non | promesse: -
  - geste: 137 | ecran.vu: 137 | cible: ¡Bravo, capítulo terminado! | geste.type: touche
    attendu: bannière entière | obtenu: bannière coupée, en-tête caché (police 130 %)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 8 | ecran.vu: 8 | cible: + Pista [coupé] | geste.type: touche
    attendu: onglet lisible | obtenu: « + Pista » coupé à 130 %
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 200 | vu: Envío de reverb | attendu: Envío reverb
  - ecran: 146 | vu: Envío de eco | attendu: Envío eco
  - ecran: 53 | vu: Copiar en los compases siguientes | attendu: Copiar
  - ecran: 89 | vu: B♭ | attendu: Si♭ (écrit à l'écran 180)
  - ecran: 112 | vu: kick | attendu: Bombo
  - ecran: 119 | vu: Volver a Fácil | attendu: Simple
  - ecran: 159 | vu: Añádelos | attendu: Añádelas (partes)
  - ecran: 163 | vu: el piano | attendu: Acordes
  - ecran: 182 | vu: toms 909 | attendu: Tom medio
  - ecran: 68 | vu: pad de percusión | attendu: Rim
  - ecran: 215 | vu: “Corte” del filtro | attendu: Filtro (barrido) / Filtro Corte
