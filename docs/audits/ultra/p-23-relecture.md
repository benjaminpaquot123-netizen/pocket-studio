# Relecture neuve du lot P-23
relu : 13d8aef359ca2c397a7d113771e9b438dde300e7

Deux relecteurs neufs, en lecture seule, sans lancer de test. Le premier a lu tout le lot sur `842779ab2a`, le second tout le code et la suite sur `3d74b4c315`. Entre `3d74b4c315` et le commit relu, une seule ligne du rapport a changé (les sept rouges nommés, demandés par le second) ; aucun code.

## Constats, tous mineurs
1. V2-233 : la carte portée par le doigt disait encore le nom en français. Corrigé (rouge `e450ec0c6c`, vert `f99a2f2bb9`), relu par le second : rien de déposé ni d'enregistré ne change.
2. V2-236 : le test ne regardait pas la carte de la copie. Complété (`81036b77da`), sans rouge propre, sur une planche de test et non sur le vrai lecteur. `StemSelection.equals` ignore le nom du bout : risque d'un instant déduit du code, pas vu.
3. V2-243 : la zone à toucher des mots « Caler au tempo » est petite, et le lecteur d'écran rencontre deux éléments pour un réglage. Laissé, dit au rapport.
4. V2-235 : la barre partait déjà de la droite. Dit au rapport.
5. C18-remix-54 et C18-remix-143 : chacun prouvé dans un seul des deux cas possibles. Dit au rapport.
6. Ancien, pas du lot : l'arrondi à la mesure de `SongSections.inSongBars` en 3/4. Dit au rapport.
7. La bibliothèque et le choix d'un pad live prennent encore le nom enregistré (fichiers `AppRoot*.kt`, interdits au lot). Dit au rapport, avec la ligne voulue.

## Non vérifié par les relecteurs
L'exécution des tests et les totaux du rapport, le téléphone, le vrai son, la qualité des traductions (seuls l'anglais, l'espagnol et l'arabe ont été lus), l'aspect de la carte portée en arabe.

## Rouges constatés
rouge constaté : 9d61279e0bbebb7dba136430d6c42bd5b78f4e45 : rejoué sur 9eb9e020d19f76ea1af7ff4cd627f293584db2e5 : 2 tests, 2 rouge(s), P23SongLoadTest#eightBarsInThreeFourAreEightBarsOfMine : java.lang.AssertionError: the project's bars made for the passage expected:<8> but was:<11>
rouge constaté : cf7653614137e8197681d822850c879b3e2446df : rejoué sur b3ab5823c4c88860ec846e4719d08df4bc9a87d7 : 3 tests, 1 rouge(s), P23WorkshopTest#theSongThatOpensAfterADeletionIsInSight : java.lang.AssertionError: Assert failed: The component with TestTag = 'workshop_song_s14' is not displayed!
rouge constaté : 1f14afdea2237f50591e08dda050f55645be56cc : rejoué sur 990a5bd1a2d21e04a14a380ae2dbfde3efc80998 : 4 tests, 1 rouge(s), P23WorkshopTest#aPieceIsFoundByItsNameInTheHalfSheet : java.lang.AssertionError: no search in « Mes bouts »
rouge constaté : de767049d08b8a862757c899a8c2a8763d3c45fb : rejoué sur c8e5b118a6fad2f6062e4ff06197a78d4253fb5e : 6 tests, 2 rouge(s), P23WorkshopTest#theSheetAndTheSearchSayTheArabicName : java.lang.AssertionError: « Voix · Phrase 1 اسم القطعة »
rouge constaté : 6690448dbcc99ced8de74b7b59eb7cb3d9b3fbb4 : rejoué sur a1a979fc2b71051fe9b29a82fb3526f6464e5bee : 7 tests, 1 rouge(s), P23WorkshopTest#onlyTheCardHeardLightsUp : java.lang.AssertionError: its copy lights up too
rouge constaté : 14b63f974ac2f8093e79ec82d79226b87b18600e : rejoué sur c8dab5942977582164dd65ecd374375faa22f4a2 : 8 tests, 1 rouge(s), P23RemixPageTest#eachOfTheFourSlidersWritesItsValue : java.lang.AssertionError: track 0 writes nothing
rouge constaté : 97d538358224ebc981c651db1c09116df3ebe6a6 : rejoué sur f555fbe7df44456ae0176272e3b8e1b392fd71e8 : 10 tests, 2 rouge(s), P23RemixPageTest#onePercentStaysWholeOnTheRemixPage : java.lang.AssertionError: « تقسيم «أغنية»… 1% · بقيت بضع دقائق »: the sign is before its figure
rouge constaté : 6d3d163d093994da162af8c84da9f07b50c0d09c : rejoué sur a76e9765cf7b98d1319c4967d7f5e42307f4cfe9 : 11 tests, 1 rouge(s), P23RemixPageTest#theWordsOfTheSwitchChangeIt : java.lang.AssertionError: expected:<[true]> but was:<[]>
rouge constaté : c5841f25c6baf6cd86f78bfd533a4d578459c34c : rejoué sur b8602d8c668802f0356e62fc8409b2d189415025 : 12 tests, 1 rouge(s), P23RemixPageTest#cancelDoesNotMoveWhileTheSongIsSeparated : java.lang.AssertionError: « Annuler » moved with Separating(name=Une chanson au nom assez long, progress=0.02, startedAt=null) expected:<636.0> but was:<762.0>
rouge constaté : 47b506db8db2ce21efb27208bcbd6e7c953686c4 : rejoué sur d51b2a55ac0e387df719d04ada3eb28edd2c8527 : 13 tests, 1 rouge(s), P23RemixPageTest#theLiveButtonSaysTheWordOfTheHelp : java.lang.AssertionError: AR: « → Live » is not in the help
rouge constaté : 6ba30ea88e2dfab309ef5550f5ffd9c06e8d889e : rejoué sur feb4a124e4ede2a764d85148f5ac983bafb2a502 : 15 tests, 2 rouge(s), P23SongLoadTest#theStartOfASongWithNoTempoIsRefusedWithWords : java.lang.AssertionError: expected:<Le tempo de cette chanson est inconnu : impossible de choisir la mesure de départ, elle part de son début.> but was:<null>
rouge constaté : 537d44c00f000f83785d1bd75db4828357251ad2 : rejoué sur daa6ecea2d85810646f39be22aaf8bd53b097e06 : 17 tests, 2 rouge(s), P23ImportSheetTest#aTrackWithNotesIsNotCounted : java.lang.AssertionError: « Boys suivra ton tempo (120 BPM), sans changer de hauteur. La fin de Boys sera coupée : elle dure 2:53 de plus que ton morceau. »
rouge constaté : aaf0b02c5641aab6caceb12071d5562b7fdbe772 : rejoué sur 3db02a1428b623d2da5925475f7705e2c17c2dfa : 18 tests, 1 rouge(s), P23SongLoadTest#theSongTakenOutSaysWhereItStaysAndHowItComesBack : java.lang.AssertionError: expected:<« Ma chanson » est retirée du morceau. Elle reste dans Remix ; « Annuler » la remet.> but was:<null>
rouge constaté : f99a2f2bb9b54ab9bf007ef8459bf7958e54c801 : rejoué sur e450ec0c6c4e3b9fa768f5a6d2a99f24219d1d0f : 6 tests, 1 rouge(s), P23WorkshopTest#theCardUnderTheFingerSaysTheArabicName : java.lang.AssertionError: « Voix · Phrase 1 »

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `f455b39889b251502d5be0b02eff262f2e1e5ee2`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **p-23** : lot 74e4d41be2 + relais c8f8a874ed → 19879eebaa
> - Vérifié : diff du code ; aucun fichier commun. `hearPiece` et `isPiece` concordent avec la lecture du routeur de p-48 ; `DefaultNames.kt` n'est touché par aucun autre lot.
> - Mineur (croisement avec p-25) : retirer la chanson devient une étape d'annulation à part (`RvmRemixLoad.kt:164`), mais `undoneWhat` (`RhythmViewModel.kt:3507-3521`) n'a pas de mot pour la chanson Remix. Si elle seule change, ↶ dira « Annulé : la dernière action ». Le retour lui-même n'est pas touché.
> - Mineur (propre au lot) : la liste montre le nom traduit d'un bout, mais `AppRootLibrary.kt:132` et `AppRootPadLivePick.kt:76` posent encore le nom français brut ; en langue étrangère, le nom peut différer entre la liste et le pad. Affichage final du pad non suivi.
> - Non vérifié : compilation, tests, rendu.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Commun aux six**
> - `git show --remerge-diff` est vide partout : chaque relais est exactement la fusion automatique, sans conflit ni retouche à la main.
> - Fichiers de chaque lot comparés entre sa tête et eq/p-23 (hors i18n) : seuls `CountWordsTest.kt` (p-48, p-25) et `CutModel.kt` (p-25) diffèrent. Les deux s'expliquent par l'autre lot ; rien n'est perdu.
> - garde-classes.txt : 68 lignes, aucun doublon, identique de eq/rep-gel à eq/p-23 et à eq/paquet-57.
> - i18n, 14 langues : aucun doublon de clé ajouté par les relais. Je n'ai vu aucune clé retirée encore employée par le code ou attendue par un test.
> - Aucune déclaration publique ou interne de premier niveau en double dans un même paquet Kotlin (4057 fichiers, script maison).
> - Textes cités par les consignes de BenStudio Test : aucun texte ne devient introuvable dans l'appli entre eq/rep-gel et eq/p-23 (contrôle approché de `PaquetsTest`).

Verdict : 0 bloquant, 0 grave
