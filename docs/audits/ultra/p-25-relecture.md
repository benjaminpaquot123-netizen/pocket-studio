# P-25 : relecture neuve
relu : 0479c5c6d4ed5884be15eeca273ff3d5e6c4fe6c

Trois relectures, chacune par un lecteur neuf qui n'avait pas écrit le lot, sans rien lancer.
- Première, jusqu'à `77a18b9295` : tout le lot.
- Deuxième, de `b8fb00178c` à `2d539050df91049171151590476b8c947e9e194e` : le code de l'appli, les 14 langues, les tests P25, le rapport, les décisions, les interdits, et cinq preuves ouvertes sur treize.
- Troisième, de `2d539050df` à `9ff4f43c76c5daaf7c87054b6863eb05fa2088ba` : les corrections faites après la deuxième. Depuis, seul le rapport a changé (résultats du self-test et de la garde, liste des fichiers de test) ; ce dernier texte n'a pas été relu par un autre lecteur.
- Pas lu : huit preuves de rouges (rejouées par le correcteur), les `remixvoix.json` hors anglais et polonais, le moteur (le lot n'y touche pas). Aucune capture regardée par les lecteurs.

## Trouvailles
1. Première, mineure : un geste demandait deux ↶ quand le morceau passait à la partie suivante. Corrigée par `27fc3eaf70`, rouge `d08e7a4890`.
2. Première, mineure : une note de prise posée à la place d'une note dessinée restait après « Refaire ». Corrigée par `5a0f1399eb`, rouge `313aad95f6`.
3. Deuxième, **moyenne** : un toucher très bref du pavé XY demandait deux ↶. Corrigée par `fabceaa937`, rouge `61da78dd54` ; relue par la troisième, rien à redire.
4. Deuxième, mineure : une note dessinée, exactement pareille à une note effacée de la prise, redevient « de la prise » après ↶ puis ↷. Laissée, rapport, point 12.
5. Deuxième, mineure : l'icône des courbes portait le même nom technique que le bouton de la fiche de piste. Corrigée dans `f0ea143939`.
6. Deuxième, mineure : « volume » en hindi se disait comme « son ». Corrigée dans `a8c00fa9b8`.
7. Deuxième, mineure : le rapport comptait M-06-4 et R-56-lufs comme corrigés ; ils sont « partiels ». Corrigé.
8. Deuxième, mineure : des tests plus étroits que leur phrase. Laissés, rapport, point 11.
9. Deuxième, supposée : une modification hors du fil principal à l'ouverture de « Découper ». Écartée par lecture (`CutScreen.kt` l. 484, `LaunchedEffect`).
10. Deuxième, supposée et non mesurée : le coût de la comparaison des notes, deux à deux. Laissée, rapport, point 13.
11. Troisième, mineure : la garde transverse datait d'avant les dernières corrections. Rejouée en entier sur `9ff4f43c76` : 48 classes vertes.
12. Troisième, mineure : les 1 514 anciens tests n'ont pas tous été rejoués depuis la correction du pavé. Dit dans le rapport.
13. Troisième, mineure : le test du pavé ne joue qu'un toucher. Laissé, rapport, point 11.

## Rouges constatés
Rejoués par le correcteur, chacun sur le parent de son vert.
rouge constaté : 6bfad399b883adadfce241917dadffbbcfb62fda : rejoué sur 863d517332d5079fd0db7e1e4c1557010dc9e465 : P25CourbesPisteTest#theCurveIconOpensTheTracksCurves rouge, java.lang.AssertionError: expected:<[0]> but was:<[]>
rouge constaté : 0948164c10653f6ef18195848d0e0929745adbf9 : rejoué sur 6bfad399b883adadfce241917dadffbbcfb62fda : P25PartieNommeeTest#thePartToExportIsChosenByItsName rouge, java.lang.AssertionError: « Intro » is not offered
rouge constaté : 16d311851b6d5027a096ed6619b43729b9e9c55f : rejoué sur 0948164c10653f6ef18195848d0e0929745adbf9 : P25NotesTrouveesTest#theNotesFoundAreCountedByThePluralRule rouge, java.lang.AssertionError: expected:<[]> but was:<[La basse de %1\$s sur l'Acid 303 : %2\$d notes., La voix de %1\$s en %2\$d notes sur une piste à elle : change
rouge constaté : 6e06f7893cd4d84583e671fcb6fbb4a2a6672441 : rejoué sur 16d311851b6d5027a096ed6619b43729b9e9c55f : P25SonManquantTest#aProjectWithoutOneOfItsSoundsSaysSo rouge, java.lang.AssertionError: expected:<Un son manque : il n'est plus sur le téléphone. Choisis-le à nouveau.> but was:<null>
rouge constaté : ed3b24068d4ac7b62cf7588f78032ac0b9640bc5 : rejoué sur 6e06f7893cd4d84583e671fcb6fbb4a2a6672441 : P25DepartAvantDropTest#aStartBeforeTheDropIsSaid rouge, java.lang.AssertionError: « » does not say bar 6
rouge constaté : 13b55e5c028c6afbac7632a1014b9cb78a7cc565 : rejoué sur ed3b24068d4ac7b62cf7588f78032ac0b9640bc5 : P25PisteGeleeTest#theFrozenTrackIsSaidOnceInATake rouge, java.lang.AssertionError: the second key expected null, but was:<Piste gelée : « Dégeler » pour modifier ses notes.>
rouge constaté : d6c6a7b965f2c8208c1e710f2dee719cbcacb65f : rejoué sur 13b55e5c028c6afbac7632a1014b9cb78a7cc565 : P25MessageMorceauTest#playingTheWholeSongTakesTheMessageAway rouge, java.lang.AssertionError: expected null, but was:<Écoute tout le morceau pour enregistrer sur la ligne du morceau.>
rouge constaté : 47148837cca40c5c145d535e624fc1117fe68083 : rejoué sur d6c6a7b965f2c8208c1e710f2dee719cbcacb65f : P25AnnulerDitTest#undoNamesTheVolumeTheLayersTheRhythm rouge, java.lang.AssertionError: expected:<[le volume, les couches, le rythme]> but was:<[le mixage, le son, la batterie]>
rouge constaté : c64a146fb94d6c092413734df024edc7747c6445 : rejoué sur 7c0f2a3dc456a39444c949c91b43743d156d004e : P25GesteCourtTest#aVeryShortMoveIsUndoneInOneTouch rouge, java.lang.AssertionError: one touch of ↶ expected:<(0.0, 0)> but was:<(0.4, 1)>
rouge constaté : 28b7fb6d84b968377d0808ce9aa6a5a2221777db : rejoué sur 45b013ccd1f0e8622d47a38d1fa1d251ed7148c9 : P25VolumeGeneralTest#theVolumeShowsLyingDown rouge, java.lang.AssertionError: lying: the general volume is not whole on the screen
rouge constaté : 4ff2fcd72ee141c5e7d735d9bbf3f8bae9a71f3b : rejoué sur 28b7fb6d84b968377d0808ce9aa6a5a2221777db : P25VolumeAnnonceTest#theClubVolumeSaysItIsTheLoudestPassages rouge, java.lang.AssertionError: Volume visé : −8,0, fort, comme la musique de club
rouge constaté : 27fc3eaf7013363df84f8fbe147211abfa7339a6 : rejoué sur d08e7a48900e8f731539d4fede2a0f018c81c9a4 : P25GesteCourtTest#aGestureIsUndoneInOneTouchOnceTheSongWentOnToItsNextPart rouge, java.lang.AssertionError: one touch of ↶ expected:<(0.0, 0)> but was:<(0.4, 1)>
rouge constaté : 5a0f1399ebd6753a83252e7198a64bb9763a579a : rejoué sur 313aad95f6d34748f62bb25fce641cc17a26ee95 : P25PriseTest#aTakesNoteBroughtWhereADrawnOneWasGoesWithTheTake rouge, java.lang.AssertionError: expected:<[Note(start=223, length=17, pitch=60, velocity=0.8, played=null)]> but was:<[Note(start=127, length=17, pitch=60, velocity=0
rouge constaté : fabceaa937486ecf79d38d207990e036cdb0a726 : rejoué sur 61da78dd54d74f1b6bb7dba8d86a41ea7ce5694c : P25GesteCourtTest#aVeryShortTouchOfTheXyPadIsUndoneInOneTouch rouge, java.lang.AssertionError: one touch of ↶ expected:<0> but was:<1>

Deux verts n'ont pas de preuve sur leur parent, et aucune ligne ici : `983ae6a41445c4b944d5a661d6b21422a02707dc` (C18-remix-103, M-06-4) et `45b013ccd1f0e8622d47a38d1fa1d251ed7148c9` (C18-remix-66). Leurs parents ne compilent pas seuls : `c64a146fb9` appelle `followTake`, livré seulement dans `45b013ccd1`. Leurs tests ont été joués à la place sur `d9519547e7`, qui compile et ne contient aucune des deux corrections : ils y échouent (« nothing said » ; « expected:<2> but was:<0> » ; « expected:<[Note(start=192, length=17…)]> but was:<[]> »).

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `92c2d079ade9d2f4e54e87cd8c984a7051eb1b3d`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **p-25** : lot 1e14988976 + relais 41eb997c1a → c8f8a874ed
> - Vérifié : diff entier. Intégration déjà fusionnée (b8fb00178c), rien de perdu dans garde-classes.txt. `CountWordsTest.kt` réunit les retraits de p-48 et de p-25 sans reste ni doublon.
> - `curveMemory.seen` et `followTake` : appelants cohérents. Les attentes de `C04UndoSaysWhatTest` et `T1804UndoSaysAllTest` ne semblent pas contredire le nouveau `undoneWhat` (par lecture).
> - Constats : aucun.
> - Non vérifié : compilation, tests, enregistrement d'automation en lecture.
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
