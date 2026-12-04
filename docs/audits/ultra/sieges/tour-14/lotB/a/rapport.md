code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae
joué par : sous-agent neuf
siege: a | profil: t14-Ba | lang: de | device: tablet11Land | font: 100 | mode: pro
mission: tuto-pro | buts: chap1, chap3, bravo
promesse: id=P059 | texte: Bravo, geschafft! | ecran: 15 | tenue: oui | pourquoi: chaque étape réussie est confirmée (mais voir défaut #115 : validée aussi quand elle ne l'est pas)
promesse: id=P061 | texte: Bravo, dein Track ist fertig! Du kannst alles nochmal anhören und weiter ändern. | ecran: 156 | tenue: oui | pourquoi: affiché après l'export WAV, avec « Meinen Song anhören »
promesse: id=P099 | texte: Wie die Datei gemacht wird: … der exportierte Teil, Ein- und Ausblenden und Stille am Anfang und Ende, und die Infos (Künstler, Cover). | ecran: 160 | tenue: oui | pourquoi: aide « ? » de « Fertige Datei », mot pour mot
promesse: id=P100 | texte: Mit oder ohne Sends: Hall und Echo bleiben auf jeder Spur oder kommen extra. / Zusammengelegt ergeben die Spuren wieder den Mix. | ecran: 163 | tenue: oui | pourquoi: le texte est là (aide écran 158 et sous l'option écran 163) ; le choix « Sends » lui-même introuvable (défaut #163)
oeil-neuf: q1 | ecran: 171 | image: 171 | faders, haut-parleur/casque, « Eine Datei pro Spur erstellen », « Die 4 Dateien teilen », ligne MIDI et 3 boutons du tuto se voient touchables ; la liste des noms de fichiers ressemble à du texte simple, c'en est
oeil-neuf: q6 | ecran: 171 | image: 171 | après le partage des pistes vers Drive : aucune fenêtre « Fertig » (le WAV en avait une) ; seule preuve la liste « Gespeichert in Musik › BenStudio » ; suite : « Tutorial schließen »
oeil-neuf: q9 | ecran: 171 | image: 171 | la puce « Mit den Effekten des Master-Ausgangs » est coupée par le haut du panneau défilant ; rien ne se chevauche
hesitations:
  - ecran: 1 | cherchais: le tuto Phonk Pro | regarde: la carte était cachée sous « ↓ 3 weitere »
  - ecran: 133 | cherchais: l'effet « Clipper » demandé | regarde: seul « Soft Clipper » existe, et le pli « Effekte Keiner » restait fermé sous le panneau du tuto
  - ecran: 162 | cherchais: les options des pistes séparées | regarde: après « Spur für Spur » la page a défilé, les options sont passées hors vue en haut
abandon: jamais
incidents-banc:
defauts:
  - geste: 115 | ecran.vu: 115 | cible: Geschafft Nächster Schritt | geste.type: touche
    attendu: l'étape ne se valide qu'avec le roll ×4 « ↗ Steigend » demandé | obtenu: « Geschafft » alors que « Steigend » n'était pas choisi (la fenêtre s'est fermée sur ×4)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P059
  - geste: 164 | ecran.vu: 169 | cible: Gespeichert in Musik › BenStudio: Night-Drift-01-drums-20261204-151546.wav, Night-Drift-02-808-20261204-151549.wav, Night-Drift-03-melodie-20261204-151550.wav, Night-Drift-04-akkorde-20261204-151552.wav | geste.type: touche
    attendu: une piste par tranche du mix (6 : Drums, Acid 303, 808, Melodie, Akkorde, Remix) ou un mot sur les pistes omises | obtenu: 4 fichiers, Acid 303 et Remix absents sans explication ; horodatage différent pour chaque fichier d'un même export
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 163 | ecran.vu: 163 | cible: bouton « Mit den Effekten des Master-Ausgangs » | geste.type: glisse
    attendu: un choix « mit/ohne Sends » comme le dit l'aide « Spur für Spur » | obtenu: seul le choix des effets du Master-Ausgang ; aucun réglage Sends visible
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P100
  - geste: 133 | ecran.vu: 133 | cible: bouton « Effekte Keiner » | geste.type: touche
    attendu: « Bring mich hin » ouvre l'endroit où ajouter le Clipper | obtenu: le pli des effets reste fermé et caché sous le panneau du tuto ; déplier + 2 glissés
    symptome: cache | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 21 | cible: bouton « Kick FX » @ 243,274 | geste.type: touche
    attendu: le pad « Studio-Kick » nommé par la consigne | obtenu: le pad s'appelle « Kick FX »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 50 | ecran.vu: 50 | cible: texte « C2 » @ 198,666 | geste.type: touche
    attendu: la consigne parle de F2 et C3, la grille devrait les montrer | obtenu: le piano roll étiquette C2, octaves à deviner
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 27 | cible: bouton « Alle Pads » [coupé] | geste.type: touche
    attendu: « STEPS… », « ? » et « Alle Pads » entiers | obtenu: coupés par le haut (écrans 21 à 49 et 113 à 121)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 113 | banc?: non | promesse: -
  - geste: 78 | ecran.vu: 78 | cible: bouton « Kopieren » @ 1804,354 | geste.type: touche
    attendu: le bouton « Auf die nächsten Takte kopieren » de la consigne | obtenu: le bouton s'appelle seulement « Kopieren »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 91 | ecran.vu: 91 | cible: Beispiel übersprungen, ohne es anzuhören. | geste.type: touche
    attendu: un seul message cohérent | obtenu: « Bravo, geschafft! » et « Beispiel übersprungen, ohne es anzuhören. » en même temps (aussi écran 93)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 93 | banc?: non | promesse: P059
  - geste: 99 | ecran.vu: 99 | cible: 8 Takte | geste.type: touche
    attendu: brique Pre-Chorus de 2 Takte comme dit la consigne | obtenu: la brique affiche « 8 Takte »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 30 | vu: die (Roll) | attendu: der Roll
  - ecran: 59 | vu: Distortion | attendu: Verzerrung
  - ecran: 133 | vu: Clipper (consigne) | attendu: Soft Clipper
  - ecran: 140 | vu: Auto (Stil) (consigne) | attendu: Auto (Phonk)
  - ecran: 117 | vu: Ganzer Schlag auf ×2 (1/32-Roll) | attendu: ×4 (texte non mis à jour)
  - ecran: 17 | vu: G♭ (consigne) | attendu: F♯ (seul nom dans la grille)
  - ecran: 57 | vu: G♭ in Takt 3 | attendu: boucle de 2 Takte seulement
