# Lot BOUTONS-V37 : deux boutons clairs dans BenStudio Test

Demande de Benjamin (2026-12-17) : « Je la veux maintenant. Avec les boutons clairs sur uniquement les tests jamais effectués ou recontrôlés uniquement. »

Branche `eq/boutons-v37` (base : `eq/petits-v37` + `ccr-80af1a1b-mn0wec`). Commits : `rouge: boutons v37` (0e5a5d35), `vert: boutons v37` (ab6d01a1), puis ce rapport avec la relecture.

## Ce qui change (vu de Benjamin)
1. Menu : la carte « Ce qui reste » porte deux gros boutons avec leur nombre, « Jamais testés (N) » (`bentest_jamais`) et « À recontrôler (N) » (`bentest_controler`, tag gardé pour check-apk.sh). Un bouton à 0 est grisé. Plus de bouton « Contrôler puis découvrir ».
2. « Jamais testés » = `Retest.jamaisTestes` : les étapes sans aucun feu sur ce téléphone, hors ouverture et hors contrôles. Les verts d'avant (`verts-avant.txt`) sont déjà retirés par `Robot.subset`.
3. « À recontrôler » = `Retest.aRecontroler` : les contrôles de corrections (v15, v16, v19) et les contrôles de recette joués par le robot (`t10_rec_*`) pas encore verts, plus les étapes rouges ou grises de la dernière fois. Orange et vert : dans aucun bouton.
4. « Avec toi » (toujours visible) : Remix (import des MP3), Questions à l'oreille, Écoute au micro. « Autres tests » devient un pli fermé : Tout tester, Scénarios rapides, Tests guidés, Moteur seul, Moteur seul long, Essai éclair, Retester les corrections. « Générer le rapport » ne bouge pas.
5. N = ce qui est joué : `Robot.etapes(TOUT)` construit maintenant la même liste que `Robot.start` (scénarios `TOUS` et recettes du robot). La liste proposée contient donc les scénarios neufs (Remix MP3, tutos) et les `t10_rec_*`, et un retest joue exactement l'ensemble choisi, plus l'ouverture (test `theCountIsWhatIsPlayed`).

## Choix notés
- L'activité passe `rates = 0` : les ratés sont déjà comptés dans « À recontrôler ». « Refaire les ratés » reste affiché si un appelant donne `rates > 0` (défaut de `BenTestScreen`, utilisé par ProgrammeV23Test, qui n'est pas dans ma liste).
- La carte « Recette de la reprise » (bouton « Lancer la recette par le robot » et ses parties) reste telle quelle : c'est la recette de Benjamin, hors de ce lot (Recette.kt interdit, LotHBenTestTest s'en sert).
- Le titre affiche encore « BenStudio Test v35 » : le numéro de version appartient au lot BENTEST-V37.

## Tests remplacés (phrases d'acceptation qui changent un comportement)
- `MenuTest1215Test.everyTestHasItsButtonOnTheFirstScreen` (tout visible, « Autres tests » sans clic) est remplacé par `theTwoButtonsFirstTheOthersFolded`.
- `MenusV19Test.theHomeSaysWhy…` ouvre le pli d'une touche. `whatIsLeftIsCounted…` lit les nombres sur les deux boutons et attend `aRecontroler` au clic (au lieu des trois lignes `bentest_reste_*` et de `controlerPuisDecouvrir`).
- `MenuUniqueTest.oneMenuAtTheEntry` vérifie l'unicité des boutons, pli fermé puis ouvert.

## Vérifications
- Rouge : BoutonsV37Test, 5 sur 5 en échec (fonctions vides). Vert : 5 sur 5.
- Menu*Test : 12 sur 12. Les voisins (ProgrammeV23, LotHBenTest, MoteurSeul, MoteurSeul2, BoutonMicro, RetestCandidats, RetestApresEclair, InAppDriver, V17BenTest) sont verts sans modification.
- `scripts/bench/garde-transverse.sh` : VERT (14 classes, 551 tests).
- Aucun saut connu touché, donc pas de selftest.sh.
- Captures : aucune capture roborazzi du menu dans le dépôt. Une capture jetable (non commitée) a été regardée en entier, pli fermé puis ouvert, sans pastille REC : alignements et formes raccord avec les cartes voisines.

## Ce qui n'est pas vert
- Rien de connu. Non joué : la CI du paquet, et l'essai sur le téléphone.

## Relecture neuve (sous-agent à l'aveugle)
- Résultat : aucun bogue. `Robot.etapes(TOUT)` construit maintenant la même liste que `start`, donc les deux N affichés valent ce que le robot joue. « ouverture » n'est compté nulle part et joue toujours. « ecran_eteint » est compté s'il n'a jamais été joué, et il passe en dernier. Les doublons sont retirés par les ensembles et par `choisir`. Le pli de Compose et les boutons à 0 sont corrects.
- Point retenu, voulu : l'activité donne `rates = 0`, donc le paquet `Scenarios.RATES` n'a plus de bouton dans le vrai menu. Les rouges et gris passent par « À recontrôler ».
- Fenêtre théorique : si `verts-avant.txt` est réécrit entre l'affichage et l'appui, le décompte peut changer. Non traité, c'est négligeable.
- `origin/eq/petits-v37` a bougé, je l'ai refusionnée : elle n'apporte que de la doc et `selftest-sauts-connus.txt`, rien de ce lot.
