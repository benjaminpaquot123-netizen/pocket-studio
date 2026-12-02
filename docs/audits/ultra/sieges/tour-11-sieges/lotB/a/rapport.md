code testé : dee2a89e7d9c2b11f7625672a74258c97a915a59
joué par : sous-agent neuf
siege: a | profil: t11-Ba-pro-ingenieur-son | lang: es | device: phone | font: 100 | mode: pro
mission: pistes-separees | buts: fichiers, format, duree
promesse: id=P100 | texte: « House-09-reverb-….flac », « House-10-eco-….flac » (Sin los envíos) | ecran: 73 | tenue: oui | pourquoi: reverb et écho sortent en fichiers à part, 10 fichiers
promesse: id=P101 | texte: « En M4A y FLAC, el limitador se queda activo: sin él, los picos se recortarían. Elige WAV para prescindir de él. » | ecran: 51 | tenue: non | pourquoi: FLAC + « Sin limitador (para masterizar) » sélectionné, résumé « FLAC · sin limitador », mais la phrase dessous dit encore le contraire
promesse: id=P099 | texte: « Cómo se fabrica el archivo: frecuencia y bits (...), la parte exportada, los fundidos y silencios al principio y al final, y la información (artista, portada). » | ecran: 52 | tenue: oui | pourquoi: le pli contient Frecuencia, Bits, Rango exportado, Inicio y final (fondus, silences)
promesse: id=P105 | texte: « Mis archivos » + « Compartir » par fichier | ecran: 34 | tenue: oui | pourquoi: chaque fichier a son bouton Compartir
oeil-neuf: q1 | ecran: 73 | image: 73 | oui : Artista, Elegir una portada, MIDI, Crear un archivo por pista, Compartir los 10 archivos se voient touchables
oeil-neuf: q6 | ecran: 73 | image: 73 | oui : liste « Guardado en Música › BenStudio » + bouton « Compartir los 10 archivos », la suite est claire
oeil-neuf: q9 | ecran: 73 | image: 73 | non : un nom de fichier se coupe dans son extension « …144036.f / lac »
hesitations:
  - ecran: 5 | cherchais: un export piste par piste | regarde: la ligne « Más archivos … en Mix », qui disparaît quand on ouvre « detalles »
  - ecran: 16 | cherchais: le choix avec/sans envois annoncé par l'aide « Con o sin los envíos » | regarde: il est caché dans le pli « Archivo final » titré « 48 kHz · 32 bits flotantes »
  - ecran: 34 | cherchais: la durée de chaque fichier pour vérifier qu'elles sont égales | regarde: aucune durée affichée, seulement la taille
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: brief Ba.txt et consignes-testeur.md lus avec cat, journal.txt du siège lu avec head/grep (hors human-act.py)
  - geste: 23 | attente: 1800 | vu: export de 8 WAV très long en temps de banc (environ 30 min)
  - geste: 56 | attente: 5400 | vu: export de 10 FLAC environ 90 min, « Conversión FLAC » figé à 93 % de 2/10 à 10/10
defauts:
  - geste: #49 | ecran.vu: 51 | cible: « Sin limitador (para masterizar) » | geste.type: touche
    attendu: le texte confirme FLAC sans limiteur (ou l'option est refusée) | obtenu: puce sélectionnée et « FLAC · sin limitador », mais dessous « En M4A y FLAC, el limitador se queda activo… Elige WAV »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 51 | banc?: non | promesse: P101
  - geste: #23 | ecran.vu: 32 | cible: « Crear un archivo por pista » | geste.type: touche
    attendu: fichiers nommés comme les pistes (Bajo, Riser, Voz) | obtenu: « House-02-sinte », « House-06-piste5-souffle-montant », « House-07-piste6-voix », préfixes « pisteN- » en français
    symptome: texte-faux | gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: -
  - geste: #43 | ecran.vu: 44 | cible: « Más archivos » | geste.type: touche
    attendu: le format choisi (WAV) reste choisi | obtenu: revenu à « M4A · para compartir », Pista por pista gardé, aucune portée sélectionnée
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 44 | banc?: non | promesse: -
  - geste: #18 | ecran.vu: 20 | cible: « Archivo final » | geste.type: touche
    attendu: le réglage « Sin los envíos » visible près de Pista por pista | obtenu: caché dans le pli titré seulement « 48 kHz · 32 bits flotantes »
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: #5 | ecran.vu: 6 | cible: « detalles » | geste.type: touche
    attendu: la ligne « Más archivos » reste visible | obtenu: elle passe sous le pied fixe, aucun signe de défilement, revient après « ocultar »
    symptome: cache | gravite: finition | revu: oui: ecran 6 | banc?: non | promesse: -
  - geste: #33 | ecran.vu: 35 | cible: « Mis archivos » | geste.type: touche
    attendu: « Los más recientes primero » | obtenu: ordre 05, 06, 07, 08, 02, 03, 04, 01
    symptome: texte-faux | gravite: finition | revu: oui: ecran 36 | banc?: moteur | promesse: -
  - geste: #56 | ecran.vu: 60 | cible: « Crear un archivo por pista » | geste.type: touche
    attendu: la progression avance | obtenu: « Conversión FLAC » reste à 93 % de 2/10 à 10/10
    symptome: lent | gravite: finition | revu: oui: ecran 73 | banc?: temps | promesse: -
mots-faux:
  - ecran: 32 | vu: piste2-piano, piste3-lead | attendu: piano, lead
  - ecran: 32 | vu: souffle-montant | attendu: riser
  - ecran: 32 | vu: voix | attendu: voz
  - ecran: 32 | vu: sinte | attendu: bajo
  - ecran: 4 | vu: Doublure | attendu: un nom espagnol
