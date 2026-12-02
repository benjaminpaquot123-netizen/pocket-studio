code testé : b1f4e02787d0410ba90a6997c780865857c8fa23
joué par : sous-agent neuf
siege: a | profil: t12-Ba | lang: fr | device: phone | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « Bravo, c'est réussi ! » / « Réussi Étape suivante » / « Chapitre 15/16 · Fait » | ecran: 17 | tenue: oui | pourquoi: chaque étape réussie est saluée (écrans 17, 131, 198), sauf une étape où le bon geste n'était pas celui annoncé (fiche #151)
promesse: id=P061 | texte: « Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer. » | ecran: 209 | tenue: oui | pourquoi: affiché après l'export WAV, avec « Écouter mon morceau » et « Recommencer le tuto »
promesse: id=P099 | texte: « Comment le fichier est fabriqué : fréquence et bits (48 kHz, 24 bits suffit presque toujours), la partie exportée, les fondus et silences au début et à la fin, et les infos (artiste, pochette). » | ecran: 214 | tenue: oui | pourquoi: le volet « Fichier final » contient bien fréquence, bits, plage, fondus, silences, artiste, pochette (écrans 216-218)
promesse: id=P100 | texte: « Avec les envois, chaque piste garde sa réverbe et son écho. Sans, ils sont dans des fichiers à part » / « remises ensemble, les pistes redonnent le mix » | ecran: 225 | tenue: oui | pourquoi: avec « Sans les envois », 6 fichiers dont « reverbe » et « echo » à part (écran 237) ; le contenu sonore n'est pas jugé
oeil-neuf: q1 | ecran: 242 | image: 242 | faders, haut-parleur/casque, « › » orange, « Voir les courbes », « Ce qui joue » touchables comme ils en ont l'air ; « Recommencer le tuto » en texte gris sous les cartes ne ressemble pas à un bouton
oeil-neuf: q6 | ecran: 242 | image: 242 | baisse d'Accords visible (−9,2) ; le partage des 6 pistes juste avant ne laisse aucune trace sur cet écran, il faut revenir à l'export
oeil-neuf: q9 | ecran: 242 | image: 242 | colonne « Mélodie » coupée au bord droit (le « › » le signale) ; une carte orange est coupée sous « Courbes et effets », derrière « Recommencer le tuto »
hesitations:
  - ecran: 1 | cherchais: le tuto | regarde: la tuile « J'apprends » est sous le pli de l'accueil, il faut faire défiler
  - ecran: 168 | cherchais: l'envoi réverbe de la caisse claire | regarde: « Effets du pad », Pad 3, puis deux défilements ; « Y aller » n'y menait pas
  - ecran: 223 | cherchais: le réglage Bits pour les pistes séparées | regarde: la ligne « Bits » a disparu et le résumé est passé seul à « 32 bits flottants »
abandon: jamais
incidents-banc:
  - geste: 229 | attente: 3000 | vu: l'export piste par piste a pris 8 « attends » (de 3 % à fini, écran 237) ; aucun outil utilisé hors human-act.py et la lecture des images de « regarde image »
defauts:
  - geste: 151 | ecran.vu: 153 | cible: À toi : dans la partie « Pré-refrain », dernière mesure, pad « Charley » : appui long sur le dernier coup, puis « Roulement » ×4 | geste.type: touche
    attendu: ×4 sur le dernier coup posé valide l'étape | obtenu: rien ne valide ; seul « Montre-moi » révèle qu'il fallait la dernière case de la mesure, vide
    symptome: incompris
    gravite: contourne-en-6-gestes | revu: oui: ecran 160 | banc?: non | promesse: P059
  - geste: 169 | ecran.vu: 172 | cible: Envoi réverbe | geste.type: touche
    attendu: « Y aller » mène à l'envoi réverbe de la caisse claire | obtenu: il faut ouvrir « Effets du pad », choisir Pad 3 et défiler deux fois
    symptome: sans-aide
    gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 24 | cible: Exemple passé sans l'écouter. | geste.type: touche
    attendu: la consigne de l'étape visible sur la carte | obtenu: la vraie consigne est cachée derrière « Lire la suite »
    symptome: cache
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 64 | ecran.vu: 64 | cible: grille du pad « Rim FX » (la ligne d'aide change au-dessus) | geste.type: touche
    attendu: la grille reste en place entre deux touches | obtenu: elle saute d'environ 50 px, la touche suivante pose une note sur la mauvaise case
    symptome: perdu
    gravite: contourne-en-1-gestes | revu: oui: ecran 65 | banc?: non | promesse: -
  - geste: 229 | ecran.vu: 237 | cible: Mon-morceau-02-synthe-…wav, Mon-morceau-03-piste2-accords-…wav, Mon-morceau-04-piste3-m-lodie-…wav | geste.type: touche
    attendu: un fichier nommé comme chaque piste du Mix (Batterie, Acid 303, 808, Accords, Mélodie, Remix) | obtenu: 4 fichiers d'instruments seulement, noms « synthe », « piste2-accords », « piste3-m-lodie »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: fichier | promesse: P100
  - geste: 223 | ecran.vu: 223 | cible: Fichier final 48 kHz · 32 bits flottants | geste.type: touche
    attendu: choisir les bits des pistes séparées, ou un mot qui dit pourquoi ils changent | obtenu: 24 bits passe seul à 32 bits flottants, la ligne « Bits » disparaît
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: P099
  - geste: 197 | ecran.vu: 197 | cible: il vise le volume des morceaux de drill (environ −8,5 LUFS). | geste.type: touche
    attendu: le même chiffre que le bouton | obtenu: le bouton dit « Auto (style) · −9 LUFS »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 30 | cible: Kick FX | geste.type: touche
    attendu: le pad nommé comme dans le tuto (« Kick studio ») | obtenu: le pad s'appelle « Kick FX » (pareil « Rim » / « Rim FX »)
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 185 | ecran.vu: 188 | cible: Sur toute la partie · 4 mes. | geste.type: touche
    attendu: la longueur de l'Intro (8 mesures) | obtenu: 4 mesures annoncées et dessinées sur la courbe
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 134 | ecran.vu: 135 | cible: sans kick ni 808 | geste.type: touche
    attendu: le Pré-refrain sans Kick ni 808 | obtenu: le résultat retire « Kick, 808, Accords »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 237 | vu: m-lodie | attendu: melodie
  - ecran: 90 | vu: Copier | attendu: Copier sur les mesures suivantes (mot du tuto)
