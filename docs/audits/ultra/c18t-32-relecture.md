relu : 9b337abd73b6a091f8091b9a72d0c8c7894efa92

Relecture neuve du lot C18T-32, branche `eq/c18t-32`. Suite des relectures de 19ebb4cf et de 69981eb3.
Méthode : lecture seulement (code, tests, historique, rapport, traductions). Aucun test, aucune compilation, aucun essai sur téléphone. « Tenu » veut dire : le code lu fait ce que dit la phrase d'acceptation ; l'état officiel reste « tenté ».
Depuis 69981eb3 : trois ajouts, tous de texte : le rapport du lot corrigé (030a7317, +7/−5), cette relecture enregistrée (bb85eb04) et la fusion de l'intégration 2eeb2d65 (fe4a0ab9), qui n'apporte que des notes (docs/DECISIONS.md +2, docs/audits/ultra/EN-COURS.md +12), sans marqueur de conflit et sans rien qui contredise le lot ou son rapport. Aucun code, test ni traduction n'a changé : les constats faits sur 69981eb3 valent pour fe4a0ab9.
Abréviations : VM = library/SoundLibraryViewModel.kt, WS = library/WizardScreen.kt, PS = library/PackStore.kt, AR = ui/AppRoot.kt (sous app/src/main/java/com/pocketstudio/app/).

## Les 13 défauts
1. C18-parcours-11 : tenu. L'assistant est gardé et rendu (VM 210, 1402-1441). Le premier test du parcours accepte aussi l'écran de lancement ; les deux autres sont stricts.
2. C18-fichiers-18 : tenu avec réserves. Un pack demandé pendant un téléchargement attend son tour (VM 495-513) ; voir m1 et m2.
3. C18-fichiers-17 : tenu. Les échecs sont nommés (VM 461-477, 526) ; voir M2 et m3.
4. V1-106 : tenu. Recherche en haut, croix, « Aucun style ne correspond. » (WS 235-250, 425-487) ; Retour réglé (WS 338).
5. V1-033 : tenu. Carte des sons sous les ambiances (WS 1133).
6. C18-moteur-35 : tenu. Casque débranché = l'écoute s'arrête (VM 713-725) ; voir m5.
7. C18-fichiers-16 : tenu. Restes effacés, pack en cours épargné (PS 118-125, 205, 236). Le rapport reconnaît une course étroite dans `refreshPacks` (VM 385).
8. V1-163 : tenu dans l'assistant (WS 343), la bibliothèque (LibraryScreen.kt:166) et Pad Live (AR vers 6158) ; « Mes projets » est hors liste (H1).
9. V1-142 : tenu. La carte choisie est rendue visible (WS 291-297).
10. V1-141 : tenu. Vide réduit, reste assumé (WS 377, 457) ; rendu à l'écran non vérifié.
11. V1-139 : tenu. Packs du style (WS 648 à 765 environ).
12. V1-162 : tenu. Durées tirées de la même source (WS vers 1165, 1192 et 1019, SongGuide.kt:49).
13. V1-181 : tenu dans l'assistant (WS 161, 172). Ailleurs, hors liste : LibraryScreen.kt:323 et 461, MySoundLibrary.kt:122.

## La fusion
Rien de perdu trouvé. Les lignes ajoutées par chaque parent ont été cherchées dans la tête, pour les 4 fichiers du lot et les 5 fichiers cités.
- PadLiveScreen, RecordBar et I18n sont identiques à l'intégration ; SynthScreen est complet.
- RecordBar : 7 lignes du lot absentes ; ce sont d'anciennes versions de lignes que l'intégration a fait évoluer (`SecondSquare`, `SquareWords`).
- AppRoot : une seule différence avec le parent du lot, `launch.choose()` devenu `choose(comeBack = …)`.
- 154 fichiers de traduction : JSON valides, aucune clé perdue. Aucun marqueur de conflit. Compilation non vérifiée.

## M1, Retour pendant la recherche d'un style : réglé
WS 338 ajoute un Retour actif seulement quand la recherche est ouverte à l'étape des styles. Inscrit après celui d'AppRoot (AR 1061), il passe devant ; recherche fermée, le Retour redevient celui de l'assistant.
Le test `theBackGestureClosesTheSearchOnly` prouve le correctif et contrôle aussi le deuxième Retour. Limite : il joue l'écran de l'assistant avec un témoin, pas AppRoot.

## M3, pack promis puis file arrêtée : réglé
VM 457 garde le nom des packs promis ; VM 474-477 dit « Pas téléchargé : X. » quand la file est arrêtée. Le pack ne part pas : choix écrit dans la note de décisions.
« Arrêter » touché pendant le dernier pack est couvert : `PackQueue.run` (PackCatalog.kt:126) rend alors « annulé », même si ce pack vient de finir.
Le test `aPackPromisedItsTurnIsNamedWhenTheQueueIsStopped` vise bien ce cas : la phrase n'existait pas avant. Reste m4.
Nom brut et virgule fixe : réglés (VM 455, 463). Traductions de la phrase : 14 langues, un `%s` chacune ; le japonais n'a pas de point final (détail). Aucune régression trouvée.

## Trouvailles restantes
Bloquant : aucun. Grave : aucun.
Moyen :
- M2 (non corrigé, dit comme tel dans le rapport) : VM 554-563 et 1356-1362, WS 343. Un pack échoue, l'utilisateur continue : le message (jusqu'à 140 dp) reste sur toutes les pages de l'assistant et revient à la réouverture, jusqu'à un nouveau téléchargement ou un passage par la bibliothèque. « Pas téléchargé » suit le même chemin. Gêne en paysage ou en grand texte non mesurée.
Mineur :
- m1 : VM 458, 561. « Dans la file d'attente : X » peut rester affiché alors que X se télécharge ou est arrivé.
- m2 : WS 656. Choisir un style pendant « Tout télécharger » affiche un message d'attente que personne n'a demandé.
- m3 : VM 505-513. Un pack repris avec succès peut encore être nommé en échec si un autre téléchargement tournait à la reprise.
- m4 : VM 457. Mise à jour d'un pack déjà installé, demandée pendant la file : écartée sans être nommée.
- m5 : VM 681. Casque débranché pendant la toute première préparation d'une écoute : l'extrait part sur le haut-parleur.
- m6 : accessibilité. La croix « Effacer » ferme aussi la recherche (WS 440) ; messages non annoncés (WS 362, 485) ; la loupe ne dit pas son état (WS vers 246).

## Le rapport `docs/audits/ultra/c18t-32-rapport.md`
Exact pour tout ce que la lecture permet de contrôler ; plus d'embellissement trouvé. Les remarques précédentes sont toutes prises : M2 est classé moyen et non corrigé, en tête de « Laissé » ; « deux de ses trois points moyens », le troisième reste ; m3, la loupe et la carte du kit du tuto (H2) sont ajoutés.
Contrôlés : bases et sha, 26 tests cités tous présents, paires rouge puis vert conformes à l'historique, clé orpheline, hors-liste V1-181. Il dit « tenté », signale le rouge inexpliqué `Coquille2SeatTest#a6…`, la faiblesse du test en très grand texte et l'absence d'essai sur téléphone.
Non vérifié : les chiffres d'exécution (1030 tests, 48 sautés, 1 rouge ; 1776, 1 rouge ; 401/0/168 ; trois rejeux verts), les gravités des 13 défauts telles que le rapport les donne (ligne de tri non trouvée dans `docs`), et que chaque test a été rouge en vrai.

## Hors liste
- H1 : AR 1222. Dans « Mes projets », une démo dont l'écoute rate semble ne rien dire. AR 5504 (vrais instruments) : non vérifié jusqu'au bout.
- H2 : AR 3101. La carte du kit du tuto peut montrer comme une erreur le message « Dans la file d'attente » ; non rejoué.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de fe4a0ab9a9 à 9b337abd73. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-32-rapport.md`).

Verdict : 0 bloquant, 0 grave
