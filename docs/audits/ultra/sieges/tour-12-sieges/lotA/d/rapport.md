code testé : 52fb59facfa9a39285ec0bba886d76baa7e02c5b
joué par : sous-agent neuf
siege: d | profil: t12-Ad | lang: fr | device: phone | font: 130 | mode: pro
mission: tuto-pro | buts: chap1 chap3 bravo
promesse: id=P059 | texte: « Bravo, c'est réussi ! » | ecran: 16 | tenue: oui | pourquoi: tempo 138 réglé, le tuto valide l'étape tout de suite (aussi « Réussi » #159, « Fait » #21)
promesse: id=P061 | texte: « Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. » | ecran: 212 | tenue: oui | pourquoi: affiché après l'export WAV partagé, chapitre 14/14, « Tuto fini : bravo ! »
promesse: id=P058 | texte: « Accords en pointillé à toucher » puis « Copier sur les mesures suivantes » | ecran: 93 | tenue: oui | pourquoi: un toucher pose la triade (compteur 6→5) ; « Copier sur les mesures suivantes » (#101) finit le chapitre
promesse: id=P020 | texte: - | ecran: 194 | tenue: pas vue | pourquoi: ↶/↷ marchent (#31-32 kick, #194 fader Basse rendu), mais la phrase de la promesse n'est jamais apparue
oeil-neuf: q1 | ecran: 212 | image: 212 | touchables nets (Écouter mon morceau, Recommencer, Fermer, Chapitres, ⌄) ; le « ? » de la ligne LUFS est à moitié sous la carte du tuto
oeil-neuf: q6 | ecran: 212 | image: 212 | preuve : « Sauvegardé dans Musique › BenStudio : …wav » + « ✓ Prêt à partager » ; suite : « Écouter mon morceau » ou « Fermer le tuto »
oeil-neuf: q9 | ecran: 212 | image: 212 | « −8,0 LUFS intégrés · crête −4,0 dBTP » coupé par le haut de la carte tuto ; nom du fichier cassé en « .w / av »
hesitations:
  - ecran: 127 | cherchais: écouter l'Intro (« Écoute l'Intro : la batterie seule ») | regarde: tuile « Intro 16 » (rien ne joue), puis ▶ cette partie (joue le Groove)
  - ecran: 187 | cherchais: la zone où dessiner la courbe (« dessine-la ci-dessous ») | regarde: sous la carte du tuto, 2 glissés pour la trouver
  - ecran: 192 | cherchais: les faders du Mix (étape « baisse le curseur Accords ») | regarde: haut de l'écran, ils étaient remontés hors vue
abandon: jamais
incidents-banc:
defauts:
  - geste: #193 | ecran.vu: 193 | cible: curseur [état « −∞ dB », à 0 %, poignée @ 324,474] | geste.type: glisse
    attendu: glisser sur le Mix pour faire défiler et retrouver les faders | obtenu: le fader « Basse » tombe à −∞ dB sans que je le vise (réparé par ↶)
    symptome: perdu | gravite: contourne-en-1-gestes | revu: oui: ecran 194 | banc?: non | promesse: -
  - geste: #190 | ecran.vu: 190 | cible: « Dessine au doigt ; deux touches rapides effacent un point. » | geste.type: glisse
    attendu: une courbe qui monte de gauche à droite | obtenu: la zone de dessin était sous la carte du tuto ; mon trait fait défiler la page en même temps, courbe tordue (chute puis remontée), refaite
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui: ecran 191 | banc?: non | promesse: -
  - geste: #93 | ecran.vu: 93 | cible: « Accords en pointillé à toucher : 6 » | geste.type: touche
    attendu: l'accord se pose, la grille reste en place | obtenu: une rangée de puces (Accords / Basse en fantôme / En rythme) apparaît et pousse la grille ~120 px vers le bas : la case suivante n'est plus sous le doigt
    symptome: hors-pouce | gravite: finition | revu: oui: ecran 94 | banc?: non | promesse: P058
  - geste: #20 | ecran.vu: 17 | cible: « règle la tonalité sur La mineur, grille i–VI–III–VII (La m, Fa, Do, Sol), un accord par mesure » | geste.type: touche
    attendu: poser la grille d'accords annoncée | obtenu: la fiche ne règle que la tonalité et l'étape est « Réussi » sans aucun accord ; la grille vient au chapitre 4
    symptome: texte-faux | gravite: finition | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: #25 | ecran.vu: 25 | cible: « Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera. » | geste.type: touche
    attendu: le message + la consigne de l'étape suivante (clap) | obtenu: la consigne et le nom de la rangée « Clap » sont remplacés par le message, le reste derrière « Lire la suite »
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #116 | ecran.vu: 116 | cible: bouton « Mélodie Synthé » ⋮ | geste.type: glisse
    attendu: le son « Lead trance » reste nommé pareil après « Épaisseur » 30→44 % | obtenu: la puce passe de « Mélodie Lead trance » à « Mélodie Synthé »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 118 | banc?: non | promesse: -
  - geste: #177 | ecran.vu: 177 | cible: texte « Acid 303 » | geste.type: touche
    attendu: les pistes créées dans le tuto (Batterie, Basse, Accords, Mélodie) | obtenu: une piste « Acid 303 » en plus, jamais créée ni expliquée ; en Sons la basse s'appelle « Basse roulante »
    symptome: incompris | gravite: finition | revu: oui: ecran 184 | banc?: non | promesse: -
  - geste: #140 | ecran.vu: 154 | cible: « À toi : crée la Montée, 8 mesures sans kick » | geste.type: touche
    attendu: une Montée de 8 mesures | obtenu: « D · Montée × 1 · 4 mes. » ; les 8 mesures n'arrivent qu'au chapitre 9 (« Donner les durées conseillées »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 161 | banc?: non | promesse: -
  - geste: #54 | ecran.vu: 54 | cible: étape ride (chapitre 2) | geste.type: touche
    attendu: une rangée nommée « Ride » comme dit la consigne | obtenu: aucun pad « Ride » dans la liste, la rangée de l'étape n'a pas de nom
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #100 | ecran.vu: 100 | cible: « Copier » et « Copier sur les mesures suivantes » | geste.type: touche
    attendu: un seul bouton pour copier les accords | obtenu: deux boutons côte à côte qui font la même chose (q2)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P058
mots-faux:
