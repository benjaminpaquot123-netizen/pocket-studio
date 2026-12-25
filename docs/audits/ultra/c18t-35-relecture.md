# Relecture neuve du lot C18T-35

relu : b7f215861ab3ea167db3643bbfb0294ccd375d54
Relu en lisant le code, le rapport et les tests ; aucun test ni compilation lancé. Départ : e4a811c2c.
Sauf mention, les fichiers sont dans `app/src/main/java/com/pocketstudio/app/`.

## Bloquant et grave
Aucun.

## Gêne
Ces trois points existaient avant le lot et sont hors du mot à mot des phrases. Ils sont lus, pas joués.
- `rhythm/RvmTranscribe.kt:112` : la piste demandée est retenue, pas la partie. Geste : lancer « audio vers notes »,
  puis changer de partie pendant l'écoute. Les notes arrivent dans la partie montrée à la fin et y remplacent
  la mélodie de cette piste. « Annuler » la rend.
- `rhythm/RvmTranscribe.kt:94-112` : même travail, en ouvrant un autre morceau pendant l'écoute. Je n'ai trouvé
  aucun arrêt de ce travail à l'ouverture ; le contrôle « la piste est toujours là » semble passer si l'autre
  morceau a une piste du même numéro. Les notes pourraient donc arriver dans l'autre morceau. À prouver par un test.
- `rhythm/RvmPlayed.kt:117-135` : « Garder ce que je viens de jouer » sur une piste gelée écrit les notes sans rien
  dire : aucun contrôle du gel. Elles ne s'entendent qu'après « Dégeler ». La phrase du lot ne parle que de ●.

## Détail
- `rhythm/RvmWriteNoteOff.kt:24` : piste gelée choisie pendant une prise : la fenêtre « Piste gelée » revient à chaque
  touche relâchée.
- `rhythm/RvmPlayed.kt:83` : vraie pédale gardée enfoncée en changeant de piste : le son s'arrête, mais la mémoire
  croit la pédale tenue. Les notes suivantes sont gardées plus longues qu'entendues, jusqu'au relevé.
- `rhythm/RvmAudioScene.kt:18-27` : une prise jouée dans toutes les parties, passée en « Tout le morceau » puis ramenée,
  ne joue plus que dans une partie (déjà vrai avant).
- `record/RecordBar.kt:325` : en grosses lettres, si les mots ne tiennent pas (langue longue, écran étroit), l'ancienne
  grande barre revient et les touches peuvent bouger. Les tests sont en français seulement.
- `C18t35TouchesTest` : la position est fixée à 1 : la barre n'est pas mesurée pendant le vrai décompte.
- `C18t35MoletteTest` appelle directement la fonction de l'appli ; le chemin depuis le clavier MIDI est lu, pas testé.
  La pédale n'a pas de test (le rapport le dit).
- `rhythm/RvmKeepNoteTake.kt:35-36` : prise de coups de batterie seuls : « Garder » ne dit rien. La phrase ne parle
  que d'une mélodie.
- `rhythm/RvmKeepNoteTake.kt:37` : le message court en bas d'écran peut couvrir les onglets un instant.

## Suivi et trouvé juste
- C18-remix-106 : la note tenue par la pédale finit au relevé, dans la mémoire, la case et la prise. Rejouer la même
  note finit l'ancienne sans couper la neuve. Changement de piste, arrêt des sons, clavier débranché : relevés aussi.
- C18-remix-88 : la place vient du vrai calcul de boucle ; une mesure négative est bien repliée.
- C18-remix-87 : « Enlever » rend les notes remplacées et cachées.
- C18-remix-83 : le refus couvre notes, micro, performance et piste gelée.
- C18-remix-100 : les notes viennent sur la piste demandée ; piste supprimée ou gelée : dit, rien ne change.
- C18-remix-41 : les coups rejoués sont comptés. C18-remix-52 : déjà fait, ses tests existent.
- C18-notes-15 : ● refusé et dit, avant de toucher à la prise d'avant.
- C18-notes-16 : la molette bouge le réglage montré et garde son effet.
- C18-morceau-33 : l'aller-retour garde la place dans la partie.
- V1-027 : le moteur donne bien une position négative pendant le décompte.
- V1-097 : « Garder » dit la piste, aussi en Mode simple.
- AIL-27 et AIL-28 : barre sur une ligne à hauteur fixe ; juste à la lecture, en français.
- Périmètre tenu ; ni audio, ni secret, ni nom de chanson. Le texte neuf est traduit dans les 14 langues.
- Commits rouges puis verts présents. Les résultats de tests cités par le rapport n'ont pas été rejoués.

## Relecture neuve pour le paquet 52 (2026-12-25)
La relecture précédente porte sur `563819cc1ddb78b6c9455848fb8e258c3d6d1f66`. Un autre relecteur neuf a lu ce qui a changé depuis, par git seul, sans test.
- Deux fusions d'`eq/c18t-90` (`b1f62bbc8e`, `64f05377cc`), propres, puis le rapport seul. Seul fichier de code touché des deux côtés : `RhythmViewModel.kt`, en des endroits éloignés ; aucun conflit de sens trouvé.
- « fichiers: » couvre les 39 fichiers du lot hors `docs/`. `*AudioScene*` ne visait aucune classe de test : son retrait ne cache rien.
- Détail : `C18t78SuiteArmeeTest.kt:125` appelle `setAudioScene` et n'est visé par aucun filtre du lot.
- Pas vérifié : le code des lots 90, 87 et 85 hors des endroits croisés.
- Tests joués par la discussion du paquet 52 sur cette tête : `C18t35*`, 40 joués, 0 rouge, 0 sauté.

Verdict : 0 bloquant, 0 grave
