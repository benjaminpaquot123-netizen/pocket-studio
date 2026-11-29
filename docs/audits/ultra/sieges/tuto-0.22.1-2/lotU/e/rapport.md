code testé : 5e6dcaa331f8a71e40bdcd3e30b28598e28fec0f
joué par : sous-agent neuf
siege: e | profil: t02212-Ue | lang: es | device: tablet8 | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=t02212-Ue-1 | texte: « ¡Casi terminado! Te queda 1 paso » | ecran: 270 | tenue: non | pourquoi: chap. 17 « Comparte tu tema » jamais validé (export fait, Compartir touché 3 fois, aide lue) : pas de Bravo final
promesse: id=t02212-Ue-2 | texte: « PASOS: KICK » / « + Nueva parte vacía » | ecran: 24,179 | tenue: non | pourquoi: tout est en espagnol, mais plusieurs libellés coupés (en-tête des pas, aide des pas, « CURVAS », « AJUSTES DE LA CANCIÓN »)
promesse: id=t02212-Ue-3 | texte: « Toca una casilla… (×2 a ×8) » | ecran: 24,101,192 | tenue: non | pourquoi: le panneau du tuto (haut, jusqu'à la moitié de l'écran) cache l'aide des pas, « Grabar »/« CURVAS » dans Mix, notes cibles de l'arpège
promesse: id=t02212-Ue-4 | texte: « Fuerza », « Cuenta atrás », « I 30 / D 30 » | ecran: 24-80 | tenue: non | pourquoi: termes non standards pour une productrice (Velocidad, Precuenta, L/R) ; « Envío de reverb/eco » dans la consigne mais « Envío reverb/eco » à l'écran
oeil-neuf: q1 | ecran: 270 | image: 270 | écran d'export « Listo para compartir » avec le panneau « ¡Casi terminado! » en bas
oeil-neuf: q6 | ecran: 270 | image: 270 | je ne sais pas quoi faire de plus : j'ai touché Compartir, rien ne valide l'étape
oeil-neuf: q9 | ecran: 270 | image: 270 | le titre du projet est passé de « Mi proyecto 1 » à « Mi canción » sans que je le demande
hesitations:
  - ecran: 232 | cherchais: où régler la reverb de « Acordes » | regarde: « Clap ✓ · Acordes: ajústalo aquí » dans la fiche du pad Clap, mais le curseur reste celui du Clap
  - ecran: 219 | cherchais: aller au Drop 2 (pas de bouton « Ir a … ») | regarde: sélecteur de partie en haut
abandon: ecran 270 | parce que l'étape « toca “Compartir” y envía tu tema » ne se valide jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: j'ai fait un ls sur le dossier tuto-0.22.1-2 hors human-act (faute de ma part)
  - geste: ~262 | attente: 50 | vu: export M4A lent (62 % après 20 s), aucune feuille de partage système n'apparaît après « Compartir »
defauts:
  - geste: #~263 | ecran.vu: 265-272 | cible: « Te toca: toca “Compartir” y envía tu tema. » | geste.type: touche
    attendu: Bravo final après Compartir | obtenu: export fait, étape jamais validée, « ¡Casi terminado! »
    symptome: perdu | gravite: mission-impossible | revu: oui: ecran 270 | banc?: fichier | promesse: t02212-Ue-1
  - geste: #20 | ecran.vu: 24 | cible: « Toca una casilla para añadir un golpe… (×2 a ×8). » | geste.type: touche
    attendu: aide et en-tête « PASOS: KICK » lisibles | obtenu: coupés en haut et cachés par le panneau du tuto
    symptome: cache | gravite: finition | revu: oui: ecran 24 | banc?: non | promesse: t02212-Ue-3
  - geste: #80 | ecran.vu: 81-90 | cible: « el compás 4 vuelve a La » | geste.type: touche
    attendu: notes du bajo cohérentes (Do2 partout, compás 4 en La) | obtenu: libellé Do2 puis Do3, notes partent de Re, octave haute hors de vue
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: oui: ecran 90 | banc?: non | promesse: t02212-Ue-4
  - geste: #140 | ecran.vu: 139-148 | cible: « Quedan 10 notas punteadas, más abajo ↓ » | geste.type: glisse
    attendu: notes cibles visibles | obtenu: notes sous le panneau ou hors vue, défilement constant
    symptome: cache | gravite: contourne-en-6-gestes | revu: oui: ecran 148 | banc?: non | promesse: t02212-Ue-3
  - geste: #224 | ecran.vu: 224 | cible: « Lo hago yo » | geste.type: touche
    attendu: l'appli pose le shaker | obtenu: elle ouvre seulement le pad Shaker ; même chose au chap. 14 et 15 (navigation seulement)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 224 | banc?: non | promesse: t02212-Ue-4
  - geste: #232 | ecran.vu: 232 | cible: « Clap ✓ · Acordes: ajústalo aquí » | geste.type: touche
    attendu: régler la reverb des Acordes ici | obtenu: le curseur reste celui du Clap, il faut aller dans Mix > Acordes et défiler
    symptome: incompris | gravite: contourne-en-4-gestes | revu: oui: ecran 236 | banc?: non | promesse: t02212-Ue-4
mots-faux:
  - ecran: 24 | vu: Fuerza | attendu: Velocidad
  - ecran: 170 | vu: Añádelos (las partes) | attendu: Añádelas
  - ecran: 148 | vu: Envío eco / Envío reverb | attendu: Envío de eco / Envío de reverb (comme la consigne)
chapitres:
  - 1 | El tempo y la tonalidad | compris | gestes: 5-18 | message faux « Ejemplo saltado »
  - 2 | El kick: el bombo | compris | gestes: 19-27 | aide des pas cachée par le panneau
  - 3 | El clap | hésité | gestes: 28-33 | le compás 2 n'est pas annoncé
  - 4 | Hi-hats, aro del tambor y swing | hésité | gestes: 35-76 | grille qui saute, glisse Swing raté
  - 5 | El bajo | hésité | gestes: 77-97 | Do2/Do3, compás 4 « vuelve a La » faux
  - 6 | Los graves y el bombeo | compris | gestes: 98-107 | CURVAS/Grabar cachés
  - 7 | Los stabs de piano | compris | gestes: 108-131 | copie redemandée
  - 8 | El arpegio | hésité | gestes: 132-158 | notes hors vue, défilement sans fin
  - 9 | Tu primera parte: el Groove, tu bucle de base | compris | gestes: 159-166 | clair
  - 10 | Entender las partes | compris | gestes: 167-180 | « Añádelos »
  - 11 | Construye tus partes | compris | gestes: 181-192 | l'Intro garde le bucle
  - 12 | Ordena tus partes | hésité | gestes: 193-205 | liste qui bouge, partie H créée par erreur
  - 13 | Las transiciones | compris | gestes: 206-229 | pas de bouton vers Drop 2 ; Lo hago yo ne fait que naviguer
  - 14 | Los efectos | hésité | gestes: 230-247 | « Acordes: ajústalo aquí » trompeur
  - 15 | La mezcla | compris | gestes: 248-253 | simple
  - 16 | El mastering | compris | gestes: 254-257 | simple
  - 17 | Comparte tu tema | bloqué | gestes: 258-272 | étape jamais validée après Compartir
bravo: non | geste: - | ecran: 270
