# C18T-N6 : rapport (pose « Dans le morceau » et restes des lots finis)

Branche `eq/c18t-n6`, partie de la tête finie de `eq/c18t-42` (f99a20b64), qui contient 33 et 46. Fusionnées dedans : 28A (759ed8860), puis N3 (22548eefc). Rien ne manque de `eq/base-c18t` ni de l'intégration `ccr-80af1a1b-mn0wec`. Code : `09b741f6`.
État : six points tentés. Aucun déjà fait, aucun non pris.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-147 | Je touche « Dans le morceau » : l'appli me demande où poser le bout avant de le placer. | tenté, écran de coupe et planche ; le banc fait le geste de plus |
| Reste de 68 | Quand le Remix du Live s'arrête ou change, aucune ancienne case ne reste marquée en lecture. | tenté : la case posée sur une variante devient celle qui joue et qui s'allume |
| Reste moyen de N3 | TalkBack allumé, un téléchargement rate dans l'assistant : le message est lu à voix haute. | tenté, **à vérifier sur téléphone** |
| N3, constats 3 et 4 | « Fill à la fin » n'est plus grisé quand le seul fill resté est celui d'un autre Drop ; un fill dont la 303 a changé reste reconnu. | tenté |
| N3, constat 5 | Fermer la bibliothèque juste quand la phrase arrive ne la fait pas passer pour lue, sans lecture ni écriture sur le fil de l'écran. | tenté |
| N3, constat 6 | TalkBack dit la recherche de l'assistant avec le bon accord. | tenté, 14 langues et français |

## Rouge puis vert
Rouge `dd831ca3` (tests seuls, joués avec l'ancien code) : 15 cas neufs ou remis, 11 rouges. Les 4 verts sont les témoins (`control…`). Modèle : 5 cas, 4 rouges, 1 témoin. Vert : `0258479e` (V1-147, assistant) et `156450e3` (Remix du Live, fills, bibliothèque).
Aucun ancien test n'exigeait un défaut : aucun n'est modifié. `C18t46SongPlaceTest`, retiré par `73291983d`, revient tel quel.

`f7753f93` corrige un défaut de ce lot, vu par `CountWordsTest` avant la relecture : la phrase « N bouts sur la nouvelle piste audio…, à partir de la mesure… », revenue avec V1-147, disait « 1 parts » en anglais et un seul pluriel en polonais. Le compte passe maintenant par `trCount`.

Une première lecture du relecteur sur `f7753f93` a montré un trou dans la phrase 5 : « Ce changement n'a pas pu être gardé », arrivé juste à la fermeture, était effacé sans être vu, et rien sur le disque ne le redit. Test rouge `aChangeNotKeptIsStillSaidAtTheNextOpening` (« lost expected NOT_WRITTEN but was null »), puis vert dans `09b741f6`, seule `troubleRead` change.

## Choix (raison, retour arrière)
- V1-147 : la question propose les parties du morceau, « À sa place dans la chanson », « Là où joue le morceau », et « Au début du morceau » s'il n'y a pas de partie. « Annuler » ne pose rien. Sans aucune place à proposer, la pose reste immédiate. Retour arrière : `0258479e`.
- Banc : après `cut_to_track`, les parcours touchent « À sa place dans la chanson » (`song_place_own`) et vérifient que la question se ferme. Les phrases humaines du carnet disent le même geste.
- Remix du Live : « Variation » garde pour la partie le passage de la brique d'origine. À la première case posée sur la brique de la variante, la partie prend cette case, dans la même étape d'annulation. Un passage lancé pendant une prise depuis une brique d'une autre famille n'est pas touché. Retour arrière : `songHearing`, `LiveRemixCells.kt`.
- Assistant : une zone d'annonce vide, d'un point de haut et sans place prise, attend toujours ; les mots y arrivent. Retour arrière : `silentRegion`, `WizardScreen.kt`.
- Fill : il est à ma partie si une piste (batterie exceptée) continue la mienne, et si sa scène est la même ou celle dont la mienne est une variante : même famille de nom, numéro pas plus petit, au moins une piste encore commune. Retour arrière : `endsOnFill`, `variedFrom`, `PartIntents.kt`.
- Bibliothèque : seule la phrase montrée compte comme lue ; elle est retenue en mémoire tout de suite et écrite sur un fil de travail. Retour arrière : `troubleRead`, `MySoundLibrary.kt`.
- Recherche : « Champ pour chercher un style », pour s'accorder avec « ouvert » et « fermé », comme dans les autres langues.

## Fusions
- Conflits de code résolus en gardant les deux corrections. Le dessin vient du côté 42 et 28A pour `CutScreen.kt`, `CutWave.kt`, `StemBoardRouter.kt`, `WorkshopScreen.kt`, `CutShelf.kt`, `Remix.kt`, `engine_tests.cpp`, `LiveEffects.cpp`, `Mixer.cpp`, `StemPlayer.cpp` ; du côté N3 pour `SoundLibraryViewModel.kt`, `PadLiveScreen.kt`, `ProjectOpening.kt`, `ChordTrack.kt`, `ProjectCatalog.kt`, `SimpleMelody.kt`. Le frein sans clic (C18T-12) est dans le `playTape` gardé. Hors de ma liste, ces fichiers ne changent que par la fusion.
- `I18n.kt` : zones `c18t_01` à `c18t_91`, chacune une seule fois.
- Au retour de V1-147 dans `StemBoardRouter.kt` : `sameBounds` et la boucle de pose de 42 sont gardés avec `placeOf` et `songStep`.

## Relais : 68 et 69 fusionnés (après 308cd904)
- `b6e1b227` (68) puis `96da18e3` (69), sans rebase. Un seul conflit, `PartIntents.kt`, `endsOnFill`. Gardé : la lecture de N3 et N6 (une piste continue la mienne, même scène ou variante), plus stricte que celle de 68. De 69 : tout le reste, dont « Fill 808 » reconnu comme fill.
- Rencontre de 69 et de ce lot : 69 laisse son nom à la première partie rendue différente (« Intro ») et donne le numéro à la scène d'origine (« Intro 2 »). `variedFrom` lisait les numéros dans l'autre sens : le fill de la partie n'était plus reconnu, et l'ancienne case Remix restait jouée. Quatre tests rouges à la fusion (un de 68, un de N3, deux neufs), puis un cinquième trouvé par la relecture (la partie déplacée ensuite). Corrigé dans `variedFrom` : un nom sans numéro, dans une scène créée après l'autre, est aussi une variante. Retour arrière : `keptItsName`.
- Reste (moyen, vu à la relecture, non rejoué) : si la copie prend une case de scène vide placée avant l'original, ou si l'on échange les scènes ensuite, ce lien n'est pas vu : second fill proposé, ou ancienne case Remix encore jouée. Rien ne le distingue de deux Drops séparés sans noter l'origine d'une variante dans le projet, un champ neuf hors de ce lot.
- Reste (mineur, lu) : une brique « Drop » nommée à la main, placée après « Drop 2 » et avec un son identique, passe pour sa variante : un passage de « Drop 2 » lancé exprès sur elle dans une prise est remplacé à sa première case Remix. ↶ le rend.

## À savoir
- Remix du Live : une prise qui jouait exprès le passage d'une autre brique de la même famille, sur une brique sans case, passe aussi à la case neuve : rien ne distingue ce cas de « Variation ». ↶ le rend.
- Le défaut du reste de 68 vient surtout de « Variation » telle que 68 l'écrit, qui n'est pas dans ma base : mon test pose lui-même l'état que 68 laisse.
- Fill : un fill lui-même varié ensuite (numéro plus grand que ma partie) n'est plus reconnu ; l'appli en propose alors un second.
- TalkBack : l'effet réel ne se prouve pas ici. Les tests montrent que la zone existe, a une taille, et que le même élément reçoit les mots.
- Si l'appli est tuée juste après la fermeture de la bibliothèque, avant l'écriture, la phrase peut revenir une fois.
- Traductions neuves relues sans locuteur natif.
- Clés orphelines à cause de ce lot : aucune.
- Case Remix (constat 1 de la relecture) : la correction agit quand la partie reçoit sa première case. Un projet déjà enregistré dans l'état fautif n'est pas réparé : si la variante a déjà sa case, l'ancienne reste jouée et marquée, même en changeant la case. Et un passage de « Drop » lancé exprès sur « Drop 2 » dans une prise est remplacé à cette première case.
- « Fill à la fin » (constat 2) : la parenté se devine au nom et aux sons communs. Le bouton reste grisé à tort si ma partie et l'autre Drop ont en commun un pad, la 303 ou un instrument.

## Vérifications
- Modèle, sur `f7753f93` (rien n'y a changé depuis), `:project-model:test` en entier : 2046 tests, 1 sauté, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` : 10 clés, aucune dans un `c18t_*.json`, dans des fichiers que ce lot ne touche pas.
- Après `f7753f93` : `C18tN6*`, `C18t46*`, `CountWordsTest`, `TrackSendSaysWhereTest` : 75 tests avec 4 captures provisoires, 2 rouges hérités (ci-dessous).
- Parcours du banc, sur `156450e3` : `RemixParcoursVraieAppliTest` 5 verts (les 31 scénarios) et `RemixParcoursTelephoneReferenceTest` 1 vert (les 31 scénarios), 0 sauté. `f7753f93` n'y change qu'une phrase de plusieurs bouts, identique en français.
- Sur `156450e3`, fichiers touchés et voisins : 344 tests, 2 sautés, 0 rouge ; puis tous les tests de l'écran Remix, de l'assistant et des sons : 1230 tests, 447 sautés, 4 rouges connus.
- Rouges hérités, rejoués sur ma tête de départ `7052ecbb`, message identique : `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters`, `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons` (`RhythmScreen.kt`), `CountWordsTest#everyCountHasItsFormsInEveryLanguage`. `CountWordsTest#aCountedWordGoesThroughThePluralRule` : les cinq mêmes phrases qu'au départ, depuis `f7753f93`. `WhereUsedBadgeTest` est vert ici.
- Captures regardées, non commitées : la question « Dans quelle partie ? » en taille normale et à 150 %, l'assistant avec et sans messages. Rien de coupé, rien ne se chevauche.
- Sur `09b741f6` : `C18tN6*`, `C18tN3*`, `*MySound*`, `CountWordsTest` : 190 tests, 137 sautés (captures hors enregistrement), 2 rouges, les deux `CountWordsTest` hérités.
- Garde transverse sur `09b741f6` : 48 classes, 757 tests, verte ; sa part langues est rouge du seul `I18nCatalogTest#noTranslationIsLeftUnused` hérité.
- Self-test du banc sur `09b741f6` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (tous connus de sa liste).
- Après la fusion de 68 et 69, sur `5e4309a7c` : `:project-model:test` en entier, 2140 tests, 1 sauté, 1 rouge hérité (`I18nCatalogTest#noTranslationIsLeftUnused`). Appli, tests des trois lots, de N3 et du Remix du Live : 246 tests, 137 sautés (captures hors enregistrement), 1 rouge annoncé par 68 et 69, `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` (ancien test contredit par la phrase de 428 : au chef de trancher). `C18t69PartSheetTest` joué à part, vert. Garde transverse : 48 classes, 757 tests, verte, part langues rouge du seul `I18nCatalogTest` (11 clés, une de plus : `c18t_25.json`, venue de 69 et annoncée dans son lot). Self-test du banc non rejoué : la fusion ne touche pas au banc.

## Tests
tests: *C18tN6*, *C18t46*, *TrackSendSaysWhereTest, *StemBoardScreenTest, *RemixParcoursVraieAppliTest, *RemixParcoursTelephoneReferenceTest, *ScenariosRemixTest, *LiveRemix*, *Wizard*, *MySound*
fichiers: app/src/benTest/java/com/pocketstudio/bentest/RecetteRobot.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemix.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemixMp3.kt, app/src/main/java/com/pocketstudio/app/library/MySoundLibrary.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/test/java/com/pocketstudio/app/C18tN6SonsTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN6AssistantTest.kt, app/src/test/java/com/pocketstudio/app/live/C18tN6LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t46SongPlaceTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN6PiecesSaidTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN6PartsModelTest.kt, project-model/src/main/resources/i18n/
chemin: Remix, coupe, « Dans le morceau » | test: C18t46SongPlaceTest#theCutAsksWhereInTheSong
chemin: Remix, planche, « Dans le morceau » | test: C18t46SongPlaceTest#theBoardAsksWhereInTheSong
chemin: Remix, « À sa place dans la chanson » | test: C18t46SongPlaceTest#itsOwnPlaceIsOffered
chemin: Remix, plusieurs bouts posés, message | test: C18tN6PiecesSaidTest#theCountAndTheBarAreSaid
chemin: Banc, les 31 scénarios du Remix | test: RemixParcoursVraieAppliTest#the31ScenariosEndGreenInOneRunAndNoTutorialComesBack
chemin: Live, case du Remix sur une variante | test: C18tN6LiveRemixTest#theCellPutOnAVariationIsTheOnePlayed
chemin: Assistant, styles, téléchargement raté | test: C18tN6AssistantTest#aDownloadThatFailsIsSaidOnTheStyles
chemin: Assistant, étapes suivantes, téléchargement raté | test: C18tN6AssistantTest#aDownloadThatFailsIsSaidOnTheNextSteps
chemin: Assistant, morceau impossible à créer | test: C18tN6AssistantTest#aSongThatCannotBeMadeIsSaid
chemin: Assistant, recherche de style | test: C18tN6AssistantTest#theSearchAgreesWithItsState
chemin: Bibliothèque, fermée quand la phrase arrive | test: C18tN6SonsTest#closedJustAsTheWordsComeTheyAreStillToBeSaid
chemin: Bibliothèque, changement non gardé puis fermeture | test: C18tN6SonsTest#aChangeNotKeptIsStillSaidAtTheNextOpening
chemin: Bibliothèque, fermeture sans attendre le disque | test: C18tN6SonsTest#closingTheLibraryNeverWaitsForTheDisk
chemin: Live, case du Remix sur la première partie rendue différente | test: C18tN6LiveRemixTest#theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed
corrige: V1-147 | gravité: moyen
corrige: C18T-68-RESTE | gravité: mineur
corrige: C18T-N3-R1 | gravité: moyen
corrige: C18T-N3-R3 | gravité: mineur
corrige: C18T-N3-R4 | gravité: mineur
corrige: C18T-N3-R5 | gravité: mineur
corrige: C18T-N3-R6 | gravité: mineur

« Fill à la fin » se prouve dans le modèle : `C18tN6PartsModelTest`, 7 tests de `project-model`.
