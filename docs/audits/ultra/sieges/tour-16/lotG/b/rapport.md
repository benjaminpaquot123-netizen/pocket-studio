code testé : 6c51ae9b16189d9dd79987baff43de30fc2d6547
joué par : sous-agent neuf
siege: b | profil: t16-Gb | lang: es | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
buts atteints : chap1 (écran 22), chap3 (écran 46) ; bravo NON atteint (chapitres 12, 14 et 15 bloqués, voir défauts)
promesse: id=P055 | texte: « Antes de empezar: el kit del reggaeton ya está cargado, con sus ajustes. No tienes nada que ajustar, solo que tocar. » | ecran: 23 | tenue: oui | pourquoi: le kit « Reggaetón » est bien chargé et rien à régler, mais la phrase n'arrive qu'au chapitre 2 (pas « avant de commencer ») et le Mix montre une piste « Acid 303 » (écrans 12, 17, 185)
promesse: id=P059 | texte: « Conseguido Paso siguiente » (écran 17), « ¡Bravo, capítulo terminado! » (écran 22), « Hecho » | ecran: 22 | tenue: oui | pourquoi: vu à chaque chapitre fini (1 à 11), mais jamais le Bravo final : chapitres 12, 14, 15 jamais validés
promesse: id=P063 | texte: « El modo también elige el nivel del tutorial. » / « Con el tutorial Simple » | ecran: 2 | tenue: oui | pourquoi: le mode Simple donne bien le tuto du plus bas niveau, mais il s'appelle ensuite « Fácil » partout (écran 8 et suivants)
hesitations:
  - ecran: 3 | cherchais: Reggaetón dans la liste des styles | regarde: 36 styles sans recherche ni catégorie, 4 glissements pour le trouver (écran 7)
  - ecran: 33 | cherchais: quoi faire, la grille Caja montre des cases punteadas | regarde: la consigne dit « toca Pasar a 2 compases », libellé « Paso 2/2 · 1/2 » (double fraction)
  - ecran: 140 | cherchais: où j'en suis dans les 11 touches « Añadir » à faire dans l'ordre | regarde: aucun compteur ni coche pendant les 11 touches (validé seulement à la fin, écran 150)
abandon: jamais
incidents-banc:
  - geste: 39 | attente: 0 | vu: BrokenPipeError de human-act.py, causé par mon propre « | head » sur la sortie ; le geste a bien été joué
  - geste: 75 | attente: 0 | vu: la consigne du chapitre 6 absente de la sortie texte, visible sur l'image
  - geste: 122 | attente: 0 | vu: première ligne de la consigne (« Escucha el Post-estribillo… ») absente de la sortie texte, visible sur l'image
  - geste: 197 | attente: 60 | vu: export M4A resté à « 100 % » environ 40 s avant la feuille de partage (le banc dit lui-même que la durée d'export n'est pas représentative)
  - geste: - | attente: 0 | vu: outils hors human-act.py : cat du brief et des consignes, ls du dossier du siège, Read des images du siège, grep/sed/head/tail sur la sortie, un fichier temporaire dans le scratchpad (/tmp/claude-0/s/050622108311/scratchpad/o.txt)
defauts:
  - geste: 158 | ecran.vu: 154 | cible: « Te toca: último compás, pad de los timbales: toca 3 casillas seguidas justo antes del último tiempo. » | geste.type: touche
    attendu: un pad « timbales » visible et des cases punteadas à toucher, ou au moins « Lo hago yo » qui le fait | obtenu: aucun pad « timbales » (Llévame ouvre le pad « Rim »), aucune case punteada ; 3 cases essayées (10-12, 13-15, 14-16) jamais validées ; « Lo hago yo » (écrans 174, 176) ne fait rien ; Siguiente bloqué ; seule issue : sauter le chapitre par « Capítulos »
    symptome: bloque | gravite: bloquant | revu: oui, 2 fois (écrans 178 et 206) | banc?: non | promesse: P059
  - geste: 186 | ecran.vu: 185 | cible: « Te toca: en la pestaña “Mix”, baja un poco los faders “Acordes” y “Melodía”. Bajo el fader, “Normal” pasa a “−1”. » | geste.type: glisse
    attendu: « Conseguido » quand les deux faders sont baissés | obtenu: Acordes à −4 et Melodía à −2, rien ne valide ; la bulle dit toujours « Desliza… “Acordes” » ; « Lo hago yo » (écran 192) ne fait rien ; Melodía est caché à droite (il faut « › »)
    symptome: bloque | gravite: bloquant | revu: oui (Muéstramelo écran 190, puis Lo hago yo) | banc?: non | promesse: P059
  - geste: 202 | ecran.vu: 203 | cible: « Te toca: comparte tu tema… “M4A” hace un archivo ligero para tus amigos » | geste.type: touche
    attendu: étape validée puis Bravo final du tuto | obtenu: export M4A fait et partagé (« Está listo », écran 202), mais le chapitre 15 reste « En curso · falta el paso 1 0/1 » (écran 205), aucun Bravo
    symptome: bloque | gravite: grave | revu: oui (liste des chapitres écran 205) | banc?: peut-être (partage simulé) | promesse: P059
  - geste: 12 | ecran.vu: 12 | cible: piste « Acid 303 » dans le Mix | geste.type: regarde
    attendu: seulement les sons du kit reggaeton | obtenu: une piste « Acid 303 » dans un projet Reggaetón (écrans 12, 17, 185), jamais expliquée par le tuto
    symptome: incoherent | gravite: moyen | revu: oui (3 écrans) | banc?: non | promesse: P055
  - geste: 37 | ecran.vu: 37 | cible: grille punteada (Caja, bajo, melodía) | geste.type: touche
    attendu: les cases restent en place pendant que je les touche | obtenu: la grille saute de 70 à 100 px quand la ligne « Quedan N casillas » disparaît ou que le bandeau grandit (écrans 37-40, 48-51, 80-84, 96, 102) ; écran 84 la rangée du bas passe sous le panneau du tuto
    symptome: cache | gravite: moyen | revu: oui (plusieurs chapitres) | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 57 | cible: « toca “Rellenar todo” » | geste.type: touche
    attendu: un bouton « Rellenar todo » visible | obtenu: « Rellenar » caché sous le panneau du tuto, il faut Llévame ; « todo » ne remplit que les cases punteadas
    symptome: cache | gravite: moyen | revu: oui | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 103 | cible: « Te toca: escribe las 4 notas del compás 2. » | geste.type: touche
    attendu: « Conseguido » après les 4 notes | obtenu: la consigne reste la même, seul « Copiar » apparaît ; il faut deviner qu'il faut toucher Copiar pour finir (écran 104)
    symptome: incomprehensible | gravite: moyen | revu: oui (même chose au chapitre 5) | banc?: non | promesse: -
  - geste: 63 | ecran.vu: 63 | cible: « Tu resultado ya se ha escuchado. Ahora escucha el ejemplo para terminar el paso. » | geste.type: regarde
    attendu: le message disparaît une fois l'exemple écouté | obtenu: il reste affiché après l'écoute de l'exemple (écrans 63 et 109)
    symptome: texte-faux | gravite: finition | revu: oui (2 fois) | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 30 | cible: « Escucha la caja con el bombo… » | geste.type: regarde
    attendu: une caja déjà posée à écouter | obtenu: aucune caja encore posée ; grand vide dans le panneau (y 620-770)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 34 | cible: retour (maladresse 2, en pleine étape) | geste.type: retour
    attendu: une confirmation avant de quitter le tuto | obtenu: retour direct à l'accueil « ¿Qué quieres hacer? » sans question ; « Continuar Simple Mi proyecto 1 » reprend bien la même étape (récupérable). Maladresse 1 (onglet Mix, geste 12) : le tuto se replie en « Leer » et Llévame ramène au bon endroit (aide OK)
    symptome: perte | gravite: finition | revu: oui (écran 35) | banc?: non | promesse: -
mots-faux:
  - ecran: 2 | vu: Simple (tutorial Simple) | attendu: Fácil (nom du tuto ensuite)
  - ecran: 116 | vu: reguetón | attendu: Reggaetón (nom du style ailleurs)
  - ecran: 154 | vu: timbales | attendu: Rim (nom du pad)
  - ecran: 138 | vu: la Intro al final | attendu: Fin (nom de la partie dans le plan de l'écran 112)
