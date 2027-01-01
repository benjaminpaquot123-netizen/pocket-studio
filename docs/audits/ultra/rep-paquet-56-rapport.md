# REP-PAQUET-56 : rapport (les 7 tests rouges de la CI 1254)

Branche `eq/rep-paquet-56`, base `9810d88b9babcafc4724f70c5b37ee6362ed71b5` (tête de `eq/paquet-56`), aucune fusion. Dernier code : `5543d7638bfe8854c9e6b438767543fb8f3caf46` ; `54292f360a367adec7cb3d734a42641a8b943bee` n'y change qu'un commentaire.
État : 4 points tentés, les 7 tests verts. Un défaut plus ancien, trouvé en route au point 1, est **bloqué** (fichier interdit au lot).

tests: RepPaquet56BoardTest, RepPaquet56CutTest, C18t85GelTest, C18t89LimitsTest, CutShelfWiredTest, ShelfUndoTest, BoutStaysUntilPlacedTest, HumanRemixJourneyTest, P35EmptyTrackTest, P41SonsGardesTest, P49BoardTest, P49CutModelTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/test/java/com/pocketstudio/app/human/HumanRemixJourneyTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepPaquet56BoardTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepPaquet56CutTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85GelTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t89LimitsTest.kt

## Phrases d'acceptation et état
| Point | Phrase | État |
|---|---|---|
| 1, P-35 (S-85-1) | Quand la partie boucle, l'instrument reprend la main sur son son gelé ; une piste vide ajoutée ne fait toujours pas boucler la partie. | test remplacé. La phrase n'est vraie qu'une fois les notes renvoyées (ici par l'ajout d'une piste) : voir « Bloqué » |
| 2, P-41 (S-21-5) | Un son Plaits ou 303 remplacé peut être ramené, « Annuler » n'est pas proposé pour un autre son, et « gardé » ne se dit qu'une fois le son écrit. | test remplacé (il attend l'écriture) ; l'appli faisait déjà bien |
| 3, P-49 (S-coupe-2) | Un bout envoyé est à l'atelier une seule fois et y reste tant qu'il n'est pas posé, même refusé deux fois ; un envoi refusé depuis une piste seulement regardée n'y met rien. | appli corrigée, tenté |
| 4, P-49 (S-46-5) | Un message s'affiche sur la planche : je peux encore toucher toutes les actions de la carte. | appli corrigée (« Retour » était couvert), et le parcours glisse la page comme un doigt ; tenté |

corrige: S-coupe-2 | gravité: mineur
corrige: S-46-5 | gravité: mineur

## Bloqué (point 1, défaut plus ancien que P-35)
Le morceau joue, un instrument est gelé, je touche un seul temps de batterie : la partie boucle, mais personne ne renvoie ses notes à l'instrument gelé. Il se tait (déduit du code et des commandes envoyées au moteur, pas écouté). Le même code est sur `b83ea458be` : P-35 ne l'a pas créé, son test passait parce qu'ajouter une piste renvoie toutes les notes.
Cause : `endSongFollow()`, `app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt`, lignes 64 à 75, hors de ma liste. Lignes voulues :
```
--- a/app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt
+++ b/app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt
@@ -1,6 +1,7 @@
+import com.pocketstudio.model.track
@@ -72,6 +73,7 @@ internal fun RhythmViewModel.endSongFollow() {
+    com.pocketstudio.model.Freeze.frozenIds(project.value).forEach { pushNotes(project.value.track(it).notes, it) }
```
Essayé ici sans être commité : un test du temps touché seul est rouge sans ces lignes, vert avec.

## Anciens tests changés
1. `C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops`. Ancien geste : `{ it.addTrack() }` ; nouveau : `{ it.toggleHit(1, 4); it.addTrack() }`. Phrase qui le remplace (`docs/decisions/p-35.md`, l. 9) : « Une piste vide ne compte plus dans la longueur suivie par la chanson (S-85-1), tant que la partie montrée est celle qu'on entend ». Le nombre attendu (2) ne change pas.
2. `C18t89LimitsTest#aPlaitsOrA303SoundReplacedCanBeBroughtBack` et `#undoIsNotOfferedWithTheSameWordsSaidOfAnotherSound`. Ancien : `assertTrue(vm.favoritesBackWith(vm.notice.value))` tout de suite ; nouveau : la même vérification, attendue. Phrase (S-21-5) : « Je garde un son et l'écriture rate : je ne lis pas « gardé » d'abord. » Rien n'est retiré ; après l'écriture du son 303, trois vérifications de plus. Ces deux tests ne vérifient pas eux-mêmes que « gardé » attend l'écriture : `P41SonsGardesTest` le fait.
3. `HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly`. Le message « … est sur le pad live 1 » est la réponse normale de l'action d'avant, pas un texte fautif : il couvrait « Découper ». Le parcours glisse donc la page jusqu'à dégager le bouton, comme le veut S-46-5, puis vérifie en plus que la planche se ferme.

Les trois tests du point 3 n'ont pas changé.

## Chemins
chemin: Découpe, envoi refusé deux fois depuis la piste ouverte | test: RepPaquet56CutTest#refusedTwiceOnTheTrackOpenedItIsThereOnce
chemin: Découpe, retour sur la piste ouverte | test: RepPaquet56CutTest#backOnTheTrackOpenedItIsStillThereOnce
chemin: Découpe, envoi refusé depuis une piste regardée | test: RepPaquet56CutTest#refusedFromATrackOnlyLookedAtPutsNothingThere
chemin: Découpe, piste quittée avant d'avoir ses barres | test: RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing
chemin: Découpe, barres bougées sur une piste regardée | test: RepPaquet56CutTest#barsMovedOnTheTrackLookedAtMakeItItsOwn
chemin: Planche en Pro, « Retour » sous un message | test: RepPaquet56BoardTest#backStaysClearOfAMessageInPro
chemin: Planche en Pro, message avec « Voir » | test: RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeInPro
chemin: Planche en Pro à 200 %, message avec « Voir » | test: RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeInProLargestText
chemin: Planche courte à 200 %, message avec « Voir » | test: RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeOnAShortPageLargestText
chemin: Planche en Pro à 200 %, message lisible | test: RepPaquet56BoardTest#theMessageIsReadInProLargestText
chemin: Remix, voix mise sur un pad puis découpée, au doigt | test: HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly
chemin: Rythme, son gelé, la partie boucle | test: C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops
chemin: Sons gardés, son 303 remplacé puis ramené | test: C18t89LimitsTest#aPlaitsOrA303SoundReplacedCanBeBroughtBack

## Rouge puis vert
- `14bb8cd75ee6f835f3dde54f304f22768520c392` rouge: REP-PAQUET-56 a piece refused stays once in the workshop, on the track opened (RepPaquet56CutTest#refusedTwiceOnTheTrackOpenedItIsThereOnce, #backOnTheTrackOpenedItIsStillThereOnce)
- `baf052ff88c05970e998968d59088893200c42ca` vert: REP-PAQUET-56 a piece refused stays once in the workshop, on the track opened (RepPaquet56CutTest#refusedTwiceOnTheTrackOpenedItIsThereOnce, #backOnTheTrackOpenedItIsStillThereOnce)
- `9a819fc912320443be19fbf946ac708316e9b1f7` rouge: REP-PAQUET-56 a message on the board never lies over « Retour » (RepPaquet56BoardTest#backStaysClearOfAMessageInPro, #backStaysClearOfAMessageInProLargeText)
- `68843fdc16bd70689776aa915dc76cc9b6591b24` vert: REP-PAQUET-56 a message on the board never lies over « Retour » (RepPaquet56BoardTest#backStaysClearOfAMessageInPro, #backStaysClearOfAMessageInProLargeText)
- `43437234810ec57fc434b146284e93242a8ce31a` test: REP-PAQUET-56 « gardé » is waited for, said once the sound is written (S-21-5)
- `c5783bda3b824e8f766e8a4a2b45d587cf67ed22` test: REP-PAQUET-56 the part loops on a beat touched, no longer on an empty track (S-85-1)
- `33ce4ad365231d7a77d4b81b2c717ac2641895a9` rouge: REP-PAQUET-56 a track left before its bars were placed is still the one worked on (RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing)
- `059f90ec5fa1f9f35aad189374c9492d11fbf3d5` rouge: REP-PAQUET-56 a track left before its bars were placed is still the one worked on (RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing)
- `6d4e8d4654f24d36cec74e4f7c96a50b2b336c10` vert: REP-PAQUET-56 a track left before its bars were placed is still the one worked on (RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing)
- `06dcac0aa18d610c9834f01ec08abd677030b7f8` test: REP-PAQUET-56 the return to the track left before its bars, back in the test (red until the next commit)
- `4b4369cd6a612a69c92c6bb909f11212793c5d17` vert: REP-PAQUET-56 a track left before its bars were placed is still the one worked on (RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing)
- `6ce98e9b37a7ec9ac52df904b6460a727d2f1f80` rouge: REP-PAQUET-56 at the largest text a message of the board is still read, clear of its header (RepPaquet56BoardTest#theMessageIsReadInProLargestText)
- `2dabcff74881aff31b3e0b1ec215059639c75dc3` test: REP-PAQUET-56 the largest text case has its « Voir » too: it was green without (red until the next commit)
- `b569d05f7580274f95e81dd795f18dd0696d1335` vert: REP-PAQUET-56 at the largest text a message of the board is still read, clear of its header (RepPaquet56BoardTest#theMessageIsReadInProLargestText)
- `eb42e2e1c43dd789911b6e2230ba5f24d4514a1c` rouge: REP-PAQUET-56 every action of the board's card stays in reach under a message with « Voir » (RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeInProLargeText, #everyActionIsReachableUnderAMessageWithSeeInProLargestText, #everyActionIsReachableUnderAMessageWithNoStretchInProLargestText)
- `33aa036e1dec679263303c176f0365f8fc60c0af` test: REP-PAQUET-56 under a message with « Voir », on the shortest pages too, each action clears it and a line stays whole (red until the next commit)
- `5543d7638bfe8854c9e6b438767543fb8f3caf46` vert: REP-PAQUET-56 every action of the board's card stays in reach under a message with « Voir » (RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeInProLargeText, #everyActionIsReachableUnderAMessageWithSeeInProLargestText, #everyActionIsReachableUnderAMessageWithNoStretchInProLargestText)

Preuves : `docs/audits/ultra/rouges-constates/<sha du vert>/`. Les 7 tests ont d'abord été rejoués sur la base : 7 rouges sur 7.
- Trois couples ne suivent pas l'ordre simple. Le premier test de `33ce4ad36` demandait trop : réécrit dans `059f90ec5`. Le test du rouge `6ce98e9b3` était en fait **vert** à ce commit ; c'est `2dabcff74` (un commit de test) qui le rend rouge, et c'est sur lui que la preuve est faite. Le rouge `eb42e2e1c` était rouge (4 sur 8), puis `33aa036e1` a précisé son critère (7 rouges sur 10) : la preuve est faite sur ce dernier.
- Deux corrections réparent ma première version de la planche (`68843fdc1`) : `b569d05f7` (message illisible à 200 %, vu par `RepPlancheBoardTest`) et `5543d7638` (actions couvertes par un message avec « Voir », vu par la première relecture).

## Captures regardées en entier (jamais commitées)
Planche avec un message, à deux positions de la page chaque fois : Pro 411 × 256 à 100 % (avec et sans « Voir »), 360 × 256 à 130 et 200 %, 360 × 456, 360 × 480 à 200 %, 411 × 640. « Retour » et les actions dégagés, une ligne entière lisible. Les captures en Pro datent d'avant le dernier réglage de taille, qui ne change que le 200 %.

## À savoir
- Planche : jusqu'à « OK », le message peut couvrir le titre, « Tout voir » et « Aimant » (comme depuis P-49), jamais « Retour ».
- Page très courte (Pro avec le Guide ouvert ; d'après le calcul, aussi 480 dp à 200 %) : pendant qu'on fait glisser, le message peut passer un moment sur « Sur un pad » ; on continue de glisser et il se dégage. Une ligne se lit à la fois, « ↓ La suite » pour le reste.
- À 200 % en Pro, la page ne montre qu'environ 42 dp : « Découper » n'y tient pas en entier, même sans message. Limite déjà là avant le lot.
- Découpe, mineurs laissés : ↶ ne remet pas à jour « piste regardée » (après ↶ vers la piste ouverte, un envoi refusé peut ne rien garder à l'atelier) ; une piste atteinte en mode « Phrases » compte comme regardée ; fermer puis rouvrir la découpe sur la basse la compte comme ouverte.
- Planche, non essayé : écriture de droite à gauche ; « Voir » dans une langue longue à 200 %.

## Vérifications de fin
- Les 7 tests : trois passages verts de suite sur `bcb8e3c37`.
- Sur `bcb8e3c37`, les classes `P35*`, `P41*`, `P49*` et les anciens tests des écrans touchés : 878 tests, 1 rouge (ci-dessous), 275 sautés (137 dans `CutScreenshotTest` et 137 dans `StemBoardScreenshotTest`, hérités de leur classe mère, et `drive`, l'entrée d'un siège).
- Sur `54292f360` (commentaire seul) : planche, place et parcours rejoués, verts.
- Ce rouge est `P35StemTempoTest#nothingElseChanges` (« expected:<1> but was:<0> »), instable connu, sans lien avec le lot : rejoué seul, il échoue 2 fois sur 3 sur ma tête et 1 fois sur 3 sur la base `9810d88b9`, avec `StemStore.kt` et le test identiques. Cause lue dans le code : le test attend le mot « analysis » dans `stems.json`, mais `touch()` l'y écrit déjà (version 1) ; il compte donc parfois l'analyse avant qu'elle ait tourné. Ligne voulue (test de P-35, laissé) : attendre `"\"analysis\":2"` au lieu de `"analysis"`.
- `:project-model:test` : non joué, le lot n'y touche pas.
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` sur `54292f360` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; le juge du chantier compte 289 écarts, aucun ne nomme un commit de cette branche.
- Pré-vol : lancé après la relecture, son résultat est dans le message de fin.
