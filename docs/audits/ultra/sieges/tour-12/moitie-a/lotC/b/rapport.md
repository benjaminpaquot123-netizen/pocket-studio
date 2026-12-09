code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: b | profil: t12-Cb producteur-anglophone-pro-stems | lang: en | device: phone | font: 100 | mode: pro
mission: pistes-separees | buts: fichiers, format, duree
promesse: id=P100 | texte: « With the sends, each track keeps its reverb and echo. Without, they are in separate files: you set them yourself in the other software. » / « Every track has the same length and starts at the beginning: laid out in another program, they give back the mix. » | ecran: 18, 17, 72 | tenue: oui | pourquoi: export « with the sends » (défaut) : 8 WAV de même taille (69.8 MB) donc même longueur depuis le début ; le contenu sonore (réverbe dans chaque piste) n'est pas vérifiable au banc, variante « without the sends » non exportée
promesse: id=P101 | texte: « In M4A and FLAC the limiter stays on: without it the peaks would be clipped. Choose WAV to do without it. » | ecran: 11, 23 | tenue: oui | pourquoi: en WAV le texte devient « Without the master output's effects or limiter… » et le format passe seul à « 32-bit float » ; la phrase exacte « En WAV, fichier 32 bits flottants : rien n'est écrêté » n'a pas été vue telle quelle
promesse: id=P099 | texte: « How the file is made: rate and bits (48 kHz, 24 bits is almost always enough), the part exported, the fades and silences at the start and end, and the info (artist, cover). » | ecran: 15, 78-79 | tenue: oui | pourquoi: en export d'un seul fichier, « Final file » a bien taux, bits, plage, « Start and end » (fade-in, cut the silences, end silence) et infos ; en piste par piste les fondus/silences n'y sont pas (logique pour des stems, mais l'aide ne le dit pas)
hesitations:
  - ecran: 5 | cherchais: l'export piste par piste depuis « Ready to share? » | regarde: « More files Track by track, MIDI, FLAC… in Mix » ; le « ? » à côté explique les formats, pas ce bouton
  - ecran: 10 | cherchais: l'option stems dans « More files » | regarde: cachée sous « Advanced Track by track · FLAC · 48 kHz · 256 kb/s », trouvée en dépliant
  - ecran: 31 | cherchais: si mon export tournait encore après le retour | regarde: l'accueil ne montrait rien ; revenu par « Keep going », la barre « Drums (1/8) · 13% » était là
abandon: jamais
incidents-banc:
  - geste: 29-69 | attente: ~2400 | vu: l'export des 8 pistes avance au rythme du temps réel du banc (~40 gestes « attends » pour 3:09 de morceau) ; banc?: temps
defauts:
  - geste: 30 | ecran.vu: 30 | cible: Un petit message s'affiche quelques secondes en bas de l'écran : « ■ Stopped · Your song is saved. » | geste.type: retour
    attendu: pendant un export, retour demande confirmation ou dit « export continues in the background » | obtenu: retour à l'accueil sans rien, message « Stopped » qui laisse croire que l'export est arrêté ; l'export continuait en fait (vu au retour, écran 31)
    symptome: incompris
    gravite: finition | revu: oui: ecran 31 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: texte « Doublure (5/8) · 52% » | geste.type: touche
    attendu: un nom de piste anglais (« Double » / « Layer ») | obtenu: mot français dans l'appli en anglais, repris dans le nom de fichier House-05-doublure-….wav (écran 70)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: texte « One file per track (drums, acid, synth, remix) to reuse elsewhere. Empty or muted tracks are skipped. Over the whole song. » | geste.type: glisse
    attendu: les pistes de ce morceau House (Drums, Bass, Stabs, Lead…) ou une liste générique neutre | obtenu: « acid, synth, remix » ne correspond pas aux pistes du projet
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 74 | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 23 | cible: bouton « Advanced Track by track · FLAC · 48 kHz · 32-bit float » ⌃ | geste.type: touche
    attendu: le résumé dit ce qui est choisi (WAV, piste par piste) | obtenu: le résumé affiche « FLAC » alors que WAV est sélectionné et FLAC non coché ; on croit exporter en FLAC
    symptome: incompris
    gravite: finition | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: 71 | ecran.vu: 72 | cible: texte « Sounds are in Music › BenStudio, videos in Movies › BenStudio, .zip files in Documents › BenStudio, on this device. Newest first. » | geste.type: touche
    attendu: le plus récent en haut, heures cohérentes avec les noms | obtenu: House-01 (161750, le plus ancien) en haut ; toutes les lignes disent « 4:20 PM » alors que les noms vont de 16:17 à 16:20
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 74 | ecran.vu: 75 | cible: bouton « Advanced Track by track · FLAC · 48 kHz · 24 bits » ⌃ | geste.type: touche
    attendu: les réglages Bits restent ceux que j'ai vus (32-bit float) ou un mot dit qu'ils changent | obtenu: en décochant « Track by track », les bits passent en silence de 32-bit float à 24 bits
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: P101
  - geste: 14 | ecran.vu: 27 | cible: texte « Range exported » | geste.type: glisse
    attendu: en piste par piste, l'aide de « Final file » colle à ce qui est proposé | obtenu: l'aide (écran 15) promet « the fades and silences at the start and end », absents en piste par piste (le Fade-out disparaît aussi), sans explication
    symptome: sans-aide
    gravite: finition | revu: oui: ecran 79 | banc?: non | promesse: P099
mots-faux:
  - ecran: 46 | vu: Doublure | attendu: Layer / Double
  - ecran: 22 | vu: drums, acid, synth, remix | attendu: drums, bass, synth…
