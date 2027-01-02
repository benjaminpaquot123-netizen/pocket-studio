# REP-DEMO : « Montre-moi » et sept petits restes, rapport du correcteur

Branche `eq/rep-demo`, partie de `0558db13d975bbc9e3ae7fd577625a0101c3f3b6` (tête finie de P-09), base fusionnée `69d0eca9f8` (T18-14 `ab2dff43c9`, puis `2e672929e`, sans conflit). Dernier code de l'appli : `a4846c31b3567231b7ed7c2d795597cd268566ea`.

État : 8 points de la fiche : 7 tentés, 1 partiel (V2-135), 0 déjà fait, 0 non pris.

## Phrases d'acceptation et état

| Défaut | Phrase | État |
|---|---|---|
| C18-rythme-313 | Pendant « Montre-moi », je glisse le doigt sur les cases, je touche « Remplir » ou « Vider · Mesure n » : la démonstration s'arrête, mes coups restent, et « Annuler » rend mon projet d'avant mon geste, jamais la démonstration. | tenté |
| Coupes (point 2) | Une coupe que j'enlève pendant une nouvelle recherche ne revient pas. | tenté |
| V1-104, reste | Dans le choix d'un son pour un pad du Live, Retour remonte du dossier à la liste des dossiers. | tenté |
| V2-070, reste | « Pour le pad … » se lit en sous-titre, en couleur, comme dans la bibliothèque. | tenté |
| V2-142, reste | « Favoris dans d'autres familles : … » y est dit aussi. | tenté |
| Bibliothèque repliée (point 6) | Un seul Retour me fait sortir ; aucun Retour ne reste sans effet visible. | tenté |
| Mots comptés (point 7) | Les deux mots comptés de la feuille d'une partie passent par `trCount` ; leurs deux entrées sortent de `never1`. | tenté |
| V2-135, reste | Appui long sur une autre piste, « Changer le son », je ferme : ma piste est toujours choisie. | partiel : l'appui long ne choisit plus la piste, « Changer le son » la choisit encore |

## Rouge puis vert
```
d2d5b591ce rouge: a gesture on the drum grid ends the demonstration first (C18-rythme-313, RepDemoTraitTest#aStrokeFromAnEmptyCellPaints)
c790d4e60e vert: a gesture on the drum grid ends the demonstration first (C18-rythme-313, RepDemoTraitTest#aStrokeFromAnEmptyCellPaints)
f834ce6ac1 rouge: a cut taken away during a new search stays away (RepDemoCoupesTest#aCutTakenAwayDuringTheSearchStaysAway)
6d92eb0146 vert: a cut taken away during a new search stays away (RepDemoCoupesTest#aCutTakenAwayDuringTheSearchStaysAway)
db1f996cb9 rouge: back goes up from a folder to the folders in a pad's choice of a sound (V1-104, RepDemoPadPickTest#backGoesUpFromTheFolderToTheFolders)
f5be74df7b rouge: back goes up from a folder to the folders in a pad's choice of a sound (V1-104, RepDemoPadPickTest#backGoesUpFromTheFolderToTheFolders)
9ce9a8aa63 vert: back goes up from a folder to the folders in a pad's choice of a sound (V1-104, RepDemoPadPickTest#backGoesUpFromTheFolderToTheFolders)
868e22b2d0 rouge: « Pour le pad … » reads as a coloured subtitle in a pad's choice of a sound (V2-070, RepDemoPadPickTest#thePadAimedAtIsAColouredSubtitle)
3180277ae9 vert: « Pour le pad … » reads as a coloured subtitle in a pad's choice of a sound (V2-070, RepDemoPadPickTest#thePadAimedAtIsAColouredSubtitle)
3d7e4378f7 rouge: a pad's choice of a sound tells the favourites of other families (V2-142, RepDemoPadPickTest#favouritesOfOtherFamiliesAreTold)
ec98973734 rouge: a pad's choice of a sound tells the favourites of other families (V2-142, RepDemoPadPickTest#favouritesOfOtherFamiliesAreTold)
6cd666fb04 vert: a pad's choice of a sound tells the favourites of other families (V2-142, RepDemoPadPickTest#favouritesOfOtherFamiliesAreTold)
2f7dd871ed rouge: one back leaves the library when its sounds' card is folded (RepDemoRepliTest#oneBackLeavesWithASearchUnderTheFold)
d28f85f78b vert: one back leaves the library when its sounds' card is folded (RepDemoRepliTest#oneBackLeavesWithASearchUnderTheFold)
3b26f91332 rouge: the two counted words of a part's energy follow the plural rule (CountWordsTest#aCountedWordGoesThroughThePluralRule)
0a50519b30 vert: the two counted words of a part's energy follow the plural rule (CountWordsTest#aCountedWordGoesThroughThePluralRule)
058701715d rouge: a long press on another track leaves mine chosen (V2-135, RepDemoTrackBarTest#aLongPressOnAnotherTrackLeavesMineChosen)
ec02eb9113 vert: a long press on another track leaves mine chosen (V2-135, RepDemoTrackBarTest#aLongPressOnAnotherTrackLeavesMineChosen)
1c54598a65 rouge: C18-rythme-313, le doigt garde sa page et son trait (RepDemoTraitTest#aStrokeOnTheSecondBarKeepsItsPage)
f017dc977b vert: C18-rythme-313, le doigt garde sa page et son trait (RepDemoTraitTest#aStrokeOnTheSecondBarKeepsItsPage)
d1a4c8cca8 rouge: C18-rythme-313, la première image sous le doigt et la case touchée (RepDemoTraitTest#aStrokeGoesOnOverTheFirstPicture)
a4846c31b3 vert: C18-rythme-313, la première image sous le doigt et la case touchée (RepDemoTraitTest#aStrokeGoesOnOverTheFirstPicture)
```
- Preuves : `rouges-constates/<sha du vert>/`, une par commit vert (10). Les rouges ont été joués dans l'arbre de travail, avant correction, au contenu exact du commit rouge, commité juste après.
- `db1f996cb9` et `3d7e4378f7` : premières versions de deux rouges au montage faux, remplacées par un second commit rouge du même sujet.
- Les deux derniers couples viennent des relectures (plus bas).

## Points laissés, avec la ligne voulue
- **V2-135, le reste** : « Changer le son » et « Régler le son » choisissent encore la piste touchée. Cause : `AppRootTracks.kt:213-214` et `AppRootTrackSheet.kt:39`, interdits au lot. Enlever `rhythmVm.selectTrack(id)` ne suffit pas : `trackSoundBrowser` (`AppRootSounds.kt:98-102`) pose le son sur la piste choisie. Voulu, pas essayé : retenir la piste d'avant à l'ouverture, garder `selectTrack(id)`, et à la fermeture (`AppRootTrackSheet.kt:50-51`) `rhythmVm.selectTrack(avant)`.
- **Autres gestes en `editQuietly`, donc sans arrêt de « Montre-moi »**, hors de ma liste (relevé par recherche, aucun joué ; plusieurs ne sont sans doute pas atteignables pendant une démonstration) : PadLiveController.kt:275, Challenge.kt:342, RvmPerformance.kt:190, RvmListenChoice.kt:26 et 49, RvmLiveLaunch.kt:32 et 170, RvmStartLiveRecording.kt:28, RvmTempo.kt:25, RvmTempoSet.kt:82 et 85, RvmLiveGrid.kt:40, RvmTakePick.kt:74, RvmRecordPad.kt:38, RvmRemixLoad.kt:131, RvmHistory.kt:15 et 18, RvmSongParts.kt:340, RvmWriteNoteOff.kt:55, RvmWriteLiveNote.kt:30, RvmRecordNotes.kt:28, RvmLiveFx.kt:255, RvmStemBoard.kt:210, RvmNoteTakes.kt:391, 425 et 440, RvmEditNotes.kt:34, RhythmViewModel.kt:2849 et 2854, GuideViewModel.kt:218, 408, 450, 455, 463 et 486, CutScreen.kt:282. Ligne voulue pour chacun : `endTutoDemoShown()` avant de lire le projet, comme dans `paintStepBody`.
- **À côté du point 2** (d'avant le lot) : la coupe enlevée revient si je bouge encore la sensibilité, car la recherche suivante ne sait plus qu'elle a été enlevée. Voulu, pas essayé : une liste des coupes enlevées dans `SlicerUi`, comme `placed`.

## Textes changés
- Deux clés neuves dans les 14 `c18t_12.json` : le singulier de « l'énergie %d demande … variantes à elle… » et de sa voisine (« … et la seule partie est prise. Vide-la pour continuer. ») ; formes polonaises et arabes dans `plurals.json`.
- Ancien test changé : `CountWordsTest`, deux entrées retirées de `never1` (demandé par la fiche).

## Vérifications
Sur le dernier code, `a4846c31b3` :
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests, 15 min.
- Anciens tests des fichiers touchés, première part (36 classes, dont ceux du tuto qui jouent « Montre-moi », la grille, les parties, `CountWordsTest`, `ArchitectureRulesTest`) : 171 tests, 0 échec, 6 qui se sautent d'eux-mêmes (déjà ainsi avant le lot).
- `*RepDemo*`, le reste des anciens tests (22 classes, dont `P09KitsTest`, `P09EcouteTest`, `T1816LayersBackTest`), `ScreenshotTest` et `NavScreenshotTest` : 371 tests, 0 échec, 0 sauté.
- `scripts/bench/selftest.sh` : lancé sur le commit de ce rapport ; son résultat est écrit dans la relecture, `rep-demo-relecture.md`.

Sur `ec02eb9113` (rien changé depuis dans ces parties) :
- `:project-model:test` en entier : BUILD SUCCESSFUL (nombre de tests non relevé).
- Les six matrices de captures : 470 tests, 0 échec.

Rien n'a été essayé sur un vrai téléphone ; la CI n'est pas lancée par cette équipe.

- Captures regardées en entier, non commitées : choix d'un son d'un pad du Live, 360 dp, Simple et Pro, texte à 100 et 130 %. Le reste du lot ne change rien à voir : pas de capture.

## Corrigé après la première relecture
Première relecture sur `ec02eb9113` : 0 bloquant, 0 grave, 1 moyen, 4 mineurs.
- Moyen, né du lot (C18-rythme-313), `f017dc977b` : la démonstration arrêtée par mon doigt faisait sauter la grille à la page de la première case demandée, et le trait était coupé. La page reste maintenant celle de mon geste, dans les deux grilles.
- Même commit : un trait commencé sur une démonstration d'une autre longueur de boucle était coupé aussi ; « Vider · Mesure n » était grisé quand la démonstration laissait la mesure vide.
- Les autres mineurs : le reste du point 2, ci-dessus ; les deux derniers, ci-dessous.

## Corrigé après la deuxième relecture
Deuxième relecture sur `f017dc977b` : 0 bloquant, 0 grave, 2 moyens, 3 mineurs. Réglés par `a4846c31b3` :
- Moyen, d'avant le lot : « Montre-moi » attend un instant avant sa première image. Si elle arrivait pendant un trait, les cases peintes ensuite étaient perdues et la démonstration entrait dans « Annuler ». Le trait reprend maintenant sur mon projet.
- Moyen, d'avant le lot : une case simplement touchée pendant la démonstration faisait sauter la grille à une autre mesure. Corrigé aussi pour « Remplir » sans cases pointillées, « Décalage » et « Effacer » (ces trois-là sans test à eux).

## Dit par la dernière relecture, laissé
- Mineur, neuf : un toucher qui ne change rien au projet (appui long sur un coup allumé, choix d'un coup pour le Pan ou la Hauteur, « Force » sur une case vide) laisse la démonstration continuer, mais la grille reste sur la mesure touchée. Rien n'est perdu.
- Mineur : la démonstration montre deux mesures, mon projet n'en a qu'une, et je trace sur la deuxième : le trait ne pose rien, sans un mot. Cette mesure n'existe pas dans mon projet.

## À savoir
- Un trait déjà fini avant la première image de « Montre-moi » n'empêche pas la démonstration de se jouer ensuite : rien n'est perdu, mais la grille ne la suit plus de page en page. Ligne voulue, pas essayée, dans `RvmGuide.kt` ou `TutoController.kt` : retenir que la démonstration est quittée même sans image montrée.
- « Annuler » ou « Rétablir » touché pendant la démonstration peut encore changer la mesure montrée.
- « Vider · Mesure n » reste allumé pendant la démonstration, même si ma mesure est vide : il ne fait alors rien.
- L'arrêt de la démonstration par mon geste s'oublie si l'écran est recréé (rotation) ; un geste sur un autre pad que celui de l'étape peut empêcher la grille de se placer sur la première case demandée. La ligne du tuto au-dessus de la grille dit toujours où aller. Lu dans le code, non joué.
- Quand un geste arrête « Montre-moi », le panneau du tuto dit encore la démonstration en cours jusqu'à sa fin (`TutoController.kt`, interdit).
- « Tous les pads », deux doigts sur deux lignes pendant une démonstration : le second trait suit le sens lu à l'écran.
- Point 2 : deux attaques à moins de 0,2 % de la longueur du son comptent pour la même coupe ; sur un son très court, la voisine peut donc donner l'impression que la coupe revient (rare, non joué). Le test porte sur la règle (`cutsAfterSearch`), pas sur la recherche lancée par l'écran.
- Point 6 : quand le Guide ouvre toutes les cartes, un repli fait à la main n'est pas connu de l'écran (interne à `ui-components`).
- Point 8 : Renommer, Couleur, Vider, Dégeler et Supprimer agissent sur la piste touchée à la lecture ; les tests ne les jouent pas.
- Mes deux commits de fusion (`09bd8624b7`, `69d0eca9f8`), déjà poussés, portent une ligne Co-Authored-By avec un nom de modèle ; pas d'amend permis, donc laissés.

## Pour le portail
tests: *RepDemo*, CountWordsTest
fichiers: app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumPattern.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSlicer.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLivePick.kt, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt, app/src/test/java/com/pocketstudio/app/library/RepDemoRepliTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepDemoPadPickTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepDemoCoupesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepDemoTraitTest.kt, app/src/test/java/com/pocketstudio/app/synth/RepDemoTrackBarTest.kt, project-model/src/main/resources/i18n/ar/c18t_12.json, project-model/src/main/resources/i18n/ar/plurals.json, project-model/src/main/resources/i18n/de/c18t_12.json, project-model/src/main/resources/i18n/en/c18t_12.json, project-model/src/main/resources/i18n/es/c18t_12.json, project-model/src/main/resources/i18n/hi/c18t_12.json, project-model/src/main/resources/i18n/id/c18t_12.json, project-model/src/main/resources/i18n/it/c18t_12.json, project-model/src/main/resources/i18n/ja/c18t_12.json, project-model/src/main/resources/i18n/ko/c18t_12.json, project-model/src/main/resources/i18n/nl/c18t_12.json, project-model/src/main/resources/i18n/pl/c18t_12.json, project-model/src/main/resources/i18n/pl/plurals.json, project-model/src/main/resources/i18n/pt-BR/c18t_12.json, project-model/src/main/resources/i18n/tr/c18t_12.json, project-model/src/main/resources/i18n/zh-CN/c18t_12.json
chemin: Sons, « Montre-moi », trait sur les cases | test: RepDemoTraitTest#aStrokeFromAnEmptyCellPaints
chemin: Sons, « Montre-moi », trait sur la mesure 2 | test: RepDemoTraitTest#aStrokeOnTheSecondBarKeepsItsPage
chemin: Sons, « Montre-moi », première image pendant un trait | test: RepDemoTraitTest#aStrokeGoesOnOverTheFirstPicture
chemin: Sons, « Montre-moi », case touchée sur la mesure 2 | test: RepDemoTraitTest#aCellTouchedOnTheSecondBarKeepsItsPage
chemin: Sons, « Montre-moi », « Remplir » | test: RepDemoTraitTest#aFillPlacesTheDottedCells
chemin: Sons, « Montre-moi », « Vider · Mesure n » | test: RepDemoTraitTest#aClearEmptiesTheBar
chemin: Sons, « Tous les pads », « Montre-moi », trait | test: RepDemoTraitTest#aStrokeOnARowFromAnEmptyCellPaints
chemin: Découpe, coupe enlevée pendant la recherche | test: RepDemoCoupesTest#aCutTakenAwayDuringTheSearchStaysAway
chemin: Pad Live, choix d'un son, Retour | test: RepDemoPadPickTest#backGoesUpFromTheFolderToTheFolders
chemin: Pad Live, choix d'un son, sous-titre | test: RepDemoPadPickTest#thePadAimedAtIsAColouredSubtitle
chemin: Pad Live, choix d'un son, favoris d'ailleurs | test: RepDemoPadPickTest#favouritesOfOtherFamiliesAreTold
chemin: Bibliothèque, « Sons » repliée, Retour | test: RepDemoRepliTest#oneBackLeavesWithASearchUnderTheFold
chemin: Feuille d'une partie, mots comptés | test: CountWordsTest#aCountedWordGoesThroughThePluralRule
chemin: Barre des pistes, appui long | test: RepDemoTrackBarTest#aLongPressOnAnotherTrackLeavesMineChosen
corrige: C18-rythme-313 | gravité: bloquant | rejeu impossible : aucun rejeu du banc écrit dans ce lot, preuve par tests Compose rouges puis verts (RepDemo*, rouges-constates/)
corrige: V1-104 | gravité: moyen
corrige: V2-070 | gravité: moyen
corrige: V2-142 | gravité: moyen
ne corrige pas: V2-135 : partiel, « Changer le son » choisit encore la piste (AppRootTracks.kt, interdit)
controle: tuto-sweep-demo | code testé: 1c112116f3744920a20b3bd046571f0e4685a475 | bloqués: 0 | graves neufs: 0
