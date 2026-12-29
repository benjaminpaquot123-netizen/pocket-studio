relu : 03ec3362a344ea0eabc58af74720049a8e60ddae

# Relecture neuve du lot C18T-79

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. Code lu sur `1982785d4` (le diff depuis `85878be76`), puis la réparation sur `30c3b5ade`, puis le rapport et les décisions sur `7ad7b6eba`. Depuis `30c3b5ade`, seuls des textes de `docs/` ont changé ; depuis `7ad7b6eba`, seulement les lignes du rapport et des décisions qui portent les quatre remarques ci-dessous. Ces derniers textes n'ont pas été relus une seconde fois.

Une autre relecture neuve, avant (sur `76d0c644c`), avait donné 3 graves, 1 gêne et 2 détails. Celle-ci a donné d'abord 1 grave sur `1982785d4` (une partie ajoutée puis enlevée par ↶ : ▶ partait de la dernière partie), réparé avec un test rouge d'abord, puis relu.

Fusion de `eq/c18t-n2` relue ensuite sur `ab803810c`, par le même relecteur : aucune réparation perdue, aucun nouvel appelant qui contourne le lot, 0 bloquant, 0 grave. Un reste d'avant la fusion (réimport à la main d'un morceau d'une seule partie), porté au rapport. Il signalait `:project-model:test` non joué après la fusion : joué depuis, voir le rapport. Les lignes ajoutées au rapport après cette lecture n'ont pas été relues.

## Ce qui tient
- Deux fichiers Kotlin de l'appli touchés, aucun code du thread audio.
- `SongPlaces.kt` : place des parties après insertion, retrait, déplacement, coupe, fill et variation ; bornes gardées.
- Partie qui joue coupée, retirée, rendue par ↶ ; « Boucle », départ de ▶ et départ d'une prise, à ↶ et à ↷.
- Accords essayés : refusés, appliqués, feuille fermée, sauvegarde, projet changé pendant l'essai.
- Rapport : tous les tests cités existent, chiffres conformes aux journaux ; aucun test sauté dans les classes du lot, aucun ancien test changé.

## Constats
Aucun bloquant, aucun grave. Restent, portés au rapport :
- Gêne rare, d'avant le lot : « Jouer depuis… » oublié par le ▶ général après une partie ajoutée puis ↶ ↶.
- Détail : `underWay`, mélodie décalée jusqu'à la partie suivante dans un cas de double coupe.
- Détail : deux tests plus faibles que leur phrase (partie en boucle retirée ; partie ajoutée puis enlevée, seulement à la fin).
- Quatre remarques de texte sur le rapport et les décisions, corrigées.

## Non contrôlé
- Aucun test exécuté par le relecteur : les chiffres viennent des journaux du lot ; le compte des 103 tests n'a pas été vu.
- Le vrai moteur, le téléphone, l'émulateur ; le départ MIDI combiné à des ↶ pendant la lecture.
- La fiche du lot (gravités, phrases d'acceptation, rouges hérités qu'elle nomme) ; le texte de la première lecture critique.
- Dans `followPlaybackAfterHistory`, l'usage d'`emptied` n'est pas confirmé ; l'état rouge de chaque commit intermédiaire non plus.

Verdict : 0 bloquant, 0 grave
