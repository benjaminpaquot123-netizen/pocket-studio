code testé : 17ed798bb23587106afd1c4e43e84f429898544d
joué par : sous-agent neuf
siege: b | profil: t16-Ib | lang: it | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Bravo, ce l'hai fatta! | ecran: 13 | tenue: oui | pourquoi: j'ai réglé le BPM moi-même et l'appli l'a validé
promesse: id=P058 | texte: Accordi (triadi posate con un tocco) | ecran: 72 | tenue: oui | pourquoi: le mode Accordi pose des triades, Copia donne 144 notes, chapitre fini écran 80
promesse: id=P056 | texte: Già pronto: il kit per la trance (cassa rotonda accordata su La, hi-hat, ride, shaker), volumi ed effetti, OTT leggero sul master. | ecran: 21 | tenue: non | pourquoi: le master affiche « Effetti Nessuno » (écran 194), pas d'OTT ; pas de pad « Ride » (c'est « Piatto »)
hesitations:
  - ecran: 94 | cherchais: le réglage du désaccord (detune) | regarde: le menu « Suono » au lieu de « Regola il suono (filtro, inviluppo…) »
  - ecran: 182 | cherchais: quel curseur baisser pour valider | regarde: Accordi baissé deux fois, consigne inchangée, aucun cercle visible
  - ecran: 79 | cherchais: le bouton « Copia sulle battute successive » | regarde: seul un bouton « Copia » existe
abandon: ecran 221 | parce que l'export reste bloqué à 100 % (3 essais), le dernier pas du chapitre 14 ne se valide pas, pas de Bravo final
incidents-banc:
  - geste: 203 | attente: 60 | vu: export WAV → Condividi bloqué à « 100% · Poi scegli l'app per inviarlo. »
  - geste: 210 | attente: 60 | vu: export M4A → Condividi bloqué à 100 % de nouveau
  - geste: 216 | attente: 150 | vu: « Crea il file del brano » bloqué à « Creazione del suono · 100% » (écrans 218-219)
  - geste: tous | attente: 0 | vu: outil Read utilisé sur les png « regarde image » du dossier du siège ; sorties des gestes copiées dans un fichier du scratchpad (/tmp/claude-0/s/050622108311/scratchpad/r.txt) et filtrées par grep/sed/head
defauts:
  - geste: 216 | ecran.vu: 219 | cible: Creazione del suono · 100% | geste.type: touche
    attendu: fichier créé puis choix de l'app pour partager, pas validé | obtenu: reste à 100 % plus de 150 s, pas non validé, pas de Bravo
    symptome: lent | gravite: mission-impossible | revu: oui: ecran 221 | banc?: fichier | promesse: -
  - geste: 182 | ecran.vu: 185 | cible: Trascina in basso il cursore cerchiato: “Accordi” | geste.type: glisse
    attendu: Accordi baissé = pas réussi | obtenu: consigne inchangée, aucun cercle ; réussi seulement en baissant Melodia (écran 187)
    symptome: texte-faux | gravite: contourne-en-4-gestes | revu: oui: ecran 187 | banc?: non | promesse: -
  - geste: 194 | ecran.vu: 194 | cible: Effetti Nessuno (master) | geste.type: touche
    attendu: OTT leggero sul master, comme promis au chapitre 2 | obtenu: aucun effet sur le master
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P056
  - geste: 62 | ecran.vu: 62 | cible: pompa già messa / Aggiungi Pompa | geste.type: touche
    attendu: textes cohérents | obtenu: pas 1 dit « pompa già messa », pas 2 demande de l'ajouter, Mix « Effetti presenti: 0 su 8 »
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 63 | ecran.vu: 63 | cible: Acid 303 | geste.type: touche
    attendu: seulement les pistes du projet Trance | obtenu: une piste « Acid 303 » inattendue apparaît
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 54 | ecran.vu: 54 | cible: Fatto | geste.type: touche
    attendu: bouton « Capitolo successivo » | obtenu: « Fatto » sans bouton pour continuer, texte resté ancien ; compteur bizarre « Passo 1/2 · 1/2 » écran 55
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: oui: ecran 55 | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 77 | cible: grille Accordi | geste.type: touche
    attendu: la grille reste sous le doigt | obtenu: la grille saute d'environ 100 px après le premier toucher
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 77 | banc?: non | promesse: P058
  - geste: 97 | ecran.vu: 97 | cible: carte du tuto déployée | geste.type: touche
    attendu: voir les réglages Spessore | obtenu: la carte ouverte cache les réglages
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 101 | banc?: non | promesse: -
  - geste: 141 | ecran.vu: 141 | cible: Linea del tempo | geste.type: touche
    attendu: durées des parties comme sur la carte | obtenu: 8 batt. partout (Build-up 4), onglet « Linea del tempo » grisé ; corrigé seulement au pas suivant
    symptome: texte-faux | gravite: finition | revu: oui: ecran 142 | banc?: non | promesse: -
  - geste: 51 | ecran.vu: 51 | cible: è stato ascoltato | geste.type: touche
    attendu: le pas d'écoute se valide après écoute | obtenu: validé tout de suite ; ailleurs « Ora ascolta l'esempio » reste après la coche (écran 107), « Annulla » actif juste après une écoute (écran 7)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 21 | vu: ride | attendu: Piatto (nom du pad)
  - ecran: 79 | vu: Copia sulle battute successive | attendu: Copia
  - ecran: 94 | vu: Regola il suono della traccia | attendu: Regola il suono (filtro, inviluppo…)
  - ecran: 160 | vu: pad del piatto (crash) | attendu: Piatto = ride, pas de crash
notes: erreur 1 (Dorica au lieu de Minore, geste 16) : l'appli entoure Minore en pointillé, bonne aide. Erreur 2 (retour en plein chapitre, geste 27) : sortie du tuto sans confirmation, mais « Continua Pro » ramène au pas exact, bonne reprise. Le tuto « Imparo » est caché sous « ↓ 4 altri » à l'accueil.
