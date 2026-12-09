# Tour 12, moitié B (lots D à F) : rapport brut

Code testé : 3c6abd3a5 (fx-int). Chaque siège est joué par un sous-agent neuf. Aucun tri et aucune correction ici : ce rapport ne fait que regrouper les `rapport.md` de chaque siège.
Selftest : D est vert au 1er essai ; E et F sont verts au 2e essai. Pour E, le 1er essai a vu son tampon refusé parce que le code a changé pendant le passage. Pour F, la boucle a été coupée par la limite de temps du shell, puis relancée.
Sortie de siège (`apres`) : 0 fichier hors des sièges pour D, E et F.

## Vue d'ensemble

| Siège | Langue | Profil (niveau) | Mode | Mission | Buts (siège) | seat-metrics | Graves / moyens |
|---|---|---|---|---|---|---|---|
| Da | zh-CN | curieux | simple | tuto-facile | 3/3 | réussie | 0 / 2 |
| Db | es (police 130) | enlève la voix et rejoue | simple | remix-voix | 3/3 | réussie | 3 / 4 |
| Dc | it | confirmé | pro | boucle-imposee | 3/3 | partielle | 0 / 5 |
| Ea | nl | part d'un projet vide | simple | projet-vide | 3/3 | réussie | 0 / 1 |
| Eb | pl (tablette 8) | confirmé | pro | exports | 3/3 | réussie | 0 / 1 |
| Ec | tr | joue en direct | simple | padlive | 3/3 | partielle | 0 / 0 |
| Fa | id | pro | pro | defi | 3/3 | réussie | 0 / 1 |
| Fb | fr | producteur pro | pro | tuto-pro | 2/3 (budget épuisé au chap. 14/17) | partielle | 0 / 3 |

Total : 23 buts atteints sur 24 selon les sièges. Le banc juge 3 missions « partielles » : Dc, Ec et Fb. 3 défauts graves, 17 moyens.

## Défauts graves et moyens, siège par siège (phrase d'acceptation vue de l'utilisateur)

### Da (zh-CN, simple, tuto-facile)
Moyens :
- À l'étape « mesure 2 », je peux avancer sans devoir passer par « 复制 ».
- À l'étape du crash, la vue reste sur la partie demandée et ne saute pas à « F · 高潮 2 ».

Finitions :
- Le raccourci « 第 2 小节 » est coupé sous l'en-tête.
- Dans le panneau du tuto, le premier caractère est coupé.
- Le bouton « 创建贝斯音轨 » n'a pas de nom.
- Au chapitre 5, l'écran affiché n'est pas le bon.
- « + 音轨 » est coupé.
- L'indice du fader reste bloqué sur « 和弦 ».
- Le partage reste figé à 100 % pendant 80 s.

Mots faux :
- « Blues » au lieu de 布鲁斯.
- La description de 多利亚 apparaît deux fois.
- « 电平：偏轻 » ne colle pas avec −13.1.

### Db (es, police 130, simple, remix-voix)
Graves (contourne en 4 gestes) :
- Quand je touche « → Pad », un retour me dit où la voix est partie, et le pad apparaît dans Pad Live au lieu de rester « + » (P120 non tenue).
- Les interrupteurs des pistes séparées se voient sans chercher.
- « Reproducir la canción » joue la chanson avec les pistes séparées telles que je les ai réglées.

Moyens :
- Changer d'onglet n'arrête pas la lecture du Remix.
- La carte flottante ne cache pas les actions.
- Pad Live ne reste pas bloqué sur « Preparando… ».
- Le message « → Pista » se voit sans faire défiler.

Texte faux : « Sonidos › Batería » n'existe pas en mode simple ; le bon chemin est « Ritmo ».

Textes coupés : « Compartir », « Un trozo ».

### Dc (it, pro, boucle-imposee)
Moyens :
- « Accordi del brano » montre Do/Lam, pas Fa.
- Enregistrer ne passe pas la boucle à 4 mesures sans le dire.
- « Ferma » arrête à la fois l'enregistrement et la lecture.
- La nouvelle piste Basso est sélectionnée dès sa création.
- La grille n'est pas cachée sous la barre « Guida ».

Finitions :
- « + Traccia » est coupé.
- L'état du mode Accordi n'est pas le même d'une piste à l'autre.

P022 non tenue : une timeline vide tourne en boucle sans fin malgré « Alla fine: fermati ».

### Ea (nl, simple, projet-vide)
Moyen (vu deux fois) :
- Si je choisis la piste « Synth » puis touche « Mijn melodie opnemen », l'enregistrement se fait sur Synth et non sur une autre piste.

Finitions :
- « Wie speelt waar » cite Synth alors que cette piste est vide.
- Les étiquettes d'aide sont décalées, et deux sortent de l'écran.
- Trois pistes portent le même nom, « Melodie ».
- Le nom proposé à l'export (« Mijn nummer ») n'est pas celui du projet.
- La grille de rythme est à moitié cachée sous « Gids ».

### Eb (pl, tablette 8, pro, exports)
Moyen :
- Vider le nom avec ✕ ne coche pas tout seul l'interrupteur « renommer le projet ».

Finitions :
- Dans la fenêtre de partage, Klub n'a ni chiffre LUFS ni explication.
- Le pic s'affiche « szczyt — dBTP », avec un tiret à la place du chiffre.
- Le nom de fichier n'indique « streaming » que pour Klub, pas pour Streaming.
- Après un export, « Cofnij » devient actif.

Mot faux : une espace avant les deux-points (« Streaming : »).

### Ec (tr, simple, padlive)
Aucun défaut moyen ni grave.

Finitions :
- Le message renvoie à « Daha fazla », alors que le bouton s'appelle « Diğer ».
- « Pads live » n'est pas traduit.
- La carte Pad Live est coupée en bas de l'accueil ; toucher sa partie visible ne fait rien.

### Fa (id, pro, defi)
Moyen :
- Avec « Lainnya » ouvert, un pack chargé et le défi en cours, les pads gardent une taille lisible et tapable ; aujourd'hui ce sont des pastilles d'environ 30 px dont on ne lit plus le nom.

Finitions :
- Les noms de pads sont coupés pendant le défi.
- Le bouton « Paket » est une icône sans nom.
- Après « Paket », les pads A7 et A8 restent vides.

### Fb (fr, pro, tuto-pro)
Moyens :
- Le lien « Mesure 2 · 7 cases → » reste visible après la dernière case de la mesure 1.
- « Fais pareil sur la tranche du pad Caisse » mène à une tranche qu'on trouve dans Mix.
- La grille de la courbe de la Montée n'est pas cachée par le panneau du tuto, et l'étape se valide.

Finitions :
- « Pompe » est annoncé sur la Basse alors qu'il n'y est pas.
- Le tuto annonce un « Supersaw », mais la piste créée est « Mélodie Pluck ».
- « Des cases 10 » est au pluriel pour une seule case.
- Le chapitre 4 finit sans « Bravo ».
- Le bouton « Accords » est annoncé mais n'existe pas.
- La consigne « Doux » arrive trop tard.
- Les pistes Acid 303 et Remix ne sont jamais expliquées.

Mots faux :
- « ride » au lieu de « Cymbale ».
- « les charleys » au lieu de « le charley ».
- « Coupure d'au moins 15 » : l'unité manque.

P061 non vue : le budget de gestes a été épuisé avant la fin du tuto.

## Incidents du banc
- Da, Db et Dc : le premier « regarde » a attendu plus de 600 s.
- Da : le partage est resté figé à 100 % pendant 80 s (à confirmer : banc ou appli).
- Db : le siège a utilisé des outils en dehors de human-act.
- Selftest E : le tampon du 1er essai a été refusé (code changé pendant le passage).
- Selftest F : la boucle a été coupée par la limite de temps du shell, puis relancée.
- Ea : au moment du rapport, `mesures.json` n'était pas encore écrit. Le siège a donc noté ses buts lui-même ; seat-metrics les a ensuite mesurés.
- Écarts entre le siège et le banc : Ec dit 3/3, seat-metrics dit « partielle » ; Dc dit 3/3, seat-metrics dit « partielle ».
