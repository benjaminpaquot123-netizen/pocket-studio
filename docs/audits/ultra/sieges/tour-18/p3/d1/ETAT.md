# Tour 18, paquet 3, discussion 1 : état

- Départ figé : `308c62f7447d11ffa23755ca7d52f796996da0ff` ; les commits suivants de la branche n'ajoutent que ce dossier.

## Lot A : fini (2026-12-24)
- Code testé : `e94bf056ac24786b298a32682bf586e706480dd7` (appli et banc du départ figé, seuls des fichiers de sièges en plus).
- Self-test : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Le même a servi aux six sièges.
- Sièges finis : 6 (a à f). Coupés par le banc avant 100 gestes : 0. À rejouer : 0.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Aa | 98 | partielle : pas 3 parties et 2 min ; fichier partagé : oui | en partie | 6 sur 6 |
| Ab | 61 | réussie (toujours en Mode simple) | finie | 6 sur 6 |
| Ac | 110 | partielle : manque le fichier Club (−9,0 LUFS ±1) ; le fichier streaming est à −14,0 LUFS | finie | 6 sur 6 |
| Ad | 75 | partielle : premier son en 3 gestes (visé : 1) | en partie | 6 sur 6 (dont LIV-088, LIV-089, LIV-090 « pas jugé ») |
| Ae | 77 | partielle : une par piste, 2 pour 3 | en partie | 6 sur 6 (dont REM-130 « en partie ») |
| Af | 117, budget épuisé | partielle : manque basse et accords ; rythme fait | en partie | 6 sur 6 |

Total : 538 gestes, 36 fonctions notées sur 36.

### À trancher par le tri (rien n'est tranché ici)
- Ac : la vidéo est restée à 37 % pendant les attentes du banc, puis s'est finie en temps réel ; l'export Club était à 97 % au dernier geste. Durée du banc ou de l'appli, pas vérifié.
- Ac : à 200 %, l'onglet Partager ne défile que dans une bande en haut, hors du pouce gauche.
- Ad : tous les REC essayés du Live étaient hors du pouce d'une main ; aucune performance gardée, d'où les trois « pas jugé ».
- Ae : l'écran montre 3 fichiers de pistes, le banc en compte 2 ; le rapport de mesures (REM-130) n'est jamais apparu en deux essais ; l'écoute dans « File-ku » n'a pas démarré.
- Af : le siège dit avoir vu ses 4 notes de basse écrites dans Acid 303, le banc dit que la basse manque ; les accords n'ont pas été commencés.

### Incidents et écarts à la consigne
- Aucun plantage ni gel. Plafond d'images atteint, écrans lus alors en texte.
- Af : fermé par le banc au budget, sans geste `fin` possible ; le dernier geste n'a pas rendu d'écran.
- Ac (#41 et #42), Ad (#9 et #10) et Ae (#14 et #15) ont chacun envoyé une fois deux gestes sans lire l'écran entre les deux ; ils le disent eux-mêmes. `lotA/incidents-lot.tsv` ne les montre pas : il n'a que son en-tête.
- Ad a écrit puis effacé un brouillon hors de son dossier ; plusieurs sièges ont relu leur journal et `mesures.json` après `fin`.
- Sièges ouverts dans l'ordre a, b, c, puis e, d, f, selon les places libérées ; jamais plus de trois à la fois.
- Captures d'écran et journaux de compilation hors de git ; les `sound-N.txt` y sont.

### Coût
Environ 27 $ depuis l'ouverture, lot A compris. C'est une estimation : `get_session` ne donne pas de montant ; calcul fait sur les jetons des journaux de la discussion et des sous-agents, au tarif public. Sous le seuil de 45 $.

## Lot B : à jouer (a à f)
