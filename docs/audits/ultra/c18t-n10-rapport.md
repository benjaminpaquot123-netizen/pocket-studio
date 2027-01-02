# Lot C18T-N10 : restes des sons, des packs et des prises (rapport)

Branche `eq/c18t-n10`, partie de 0a7341fb3 (`eq/c18t-76a`), avec les têtes finies de `eq/c18t-n4` (a4054bec) et de `eq/c18t-50`. La fiche nomme `ed0e3119` pour cette dernière ; la branche était à 5ed4d320 (ed0e3119 et deux commits de textes) : c'est elle qui est fusionnée. Elle a encore avancé pendant le self-test (tête du paquet 50 et relecture, b942e50a) : fusionnée en 33b47a8d. Quatre conflits, dans `PartSheet.kt`, `PartIntents.kt`, `ProjectCatalog.kt` et `Scenes.kt` : la version de 50 est, octet pour octet, une version déjà dans l'histoire de cette branche ; la nôtre, plus récente, est gardée. Aucun autre fichier de ce lot n'a changé par cette fusion ; le code d'appli qui arrive est celui du Remix (six fichiers). Puis `eq/c18t-n4` a avancé à son tour (74 et N2, e3d959ff) : fusionnée en 90415056 ; un seul conflit, `ProjectCatalog.kt`, réglé de la même façon et pour la même raison. Le code qui en arrive est celui des lots 11, 74 et N2 (pistes audio, prises, pads, accordeur, import d'un morceau). Rouge 4a7b7bd0 et 6b6ca8bb, vert c9e0a1db ; après une première relecture neuve : rouge ebeccf7a, vert 98c581c6 (dernier commit de code du lot ; seules les fusions 33b47a8d et 90415056 le suivent). Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : 1 (emoji coupé), 2 (message du téléchargement raté), 3 (pad illisible), 5 (☆ d'un pack supprimé), 7 (boutons d'arrêt), 8 (prise armée), 9 (durée d'une perf).
- En partie : 4 (hors ligne) et 6 (ancienne prise manquante) ; il leur manque des lignes dans deux fichiers interdits à ce lot, plus bas.
- Déjà faits : aucun, chaque point avait son test rouge.
- Non pris : aucun.
- Clés orphelines de ce lot : aucune.
- Première relecture neuve (c9e0a1db) : 0 bloquant, 1 grave : la liste lue en ligne, puis le mode avion dans la même session, et l'appli restait muette. Réparé (98c581c6), avec le « Tout télécharger » réussi qui laissait la marque hors ligne et une phrase polonaise. Le relecteur voulait aussi que rechoisir le même style garde le message : essayé, puis repris, car `C18tN3TelechargementTest#aFailedDownloadDoesNotFollowMeBackToTheStyles` demande le contraire. Son test, rouge dans ebeccf7a, a donc été retiré dans 98c581c6.
- Le point 1 se prouve aussi dans `project-model` : `C18tN10NomsTest`, 4 tests (renommer, dupliquer et nom libre, .zip importé, témoin) ; 3 sont rouges sur 8633b505. Le point 5 aussi : `C18tN10FavorisTest`.
- Choix et retours arrière : `docs/decisions/c18t-n10.md`.

## Tests anciens remplacés

- `C18tN3TelechargementTest#aFailedDownloadDoesNotFollowMeToTheNextPage` : son dernier contrôle voulait un message vide au retour ; il veut maintenant le message sur sa page. Remplacé par `C18tN10MessageTest`.
- `C18t76aFavorisTest` : ses 200 ☆ venaient d'un pack absent, qui ne compte plus ; elles portent maintenant sur des sons à moi. Complété par `C18tN10FavorisTest`.
- `C18t76aTelechargeTest#theDownloadHasItsOwnNamedStop` : le bouton dit aussi le nom de l'instrument. Complété par `C18tN10InstrumentsTest`.

## Lignes pour 76B (`AppRoot.kt`, fonction `realInstrumentsUi`, vers la ligne 5675)

Les mêmes trois lignes que celles demandées par 76A. Sans elles, le panneau ne dit pas l'absence de réseau.

Dans l'appel de `realItems(...)`, après la ligne `previewing = …,` :

```kotlin
            list = packs.index,
```

Dans l'appel de `RealInstrumentsUi(...)`, après la ligne `is808 = …,` :

```kotlin
        message = packs.message,
        retry = { libraryVm.refreshPacks() },
```

`C18tN10InstrumentsTest` pose lui-même ces trois valeurs : à rejouer sur le vrai `realInstrumentsUi`.

## Lignes pour `ProjectsViewModel.kt` (fonction `repaired`, vers la ligne 497)

Le morceau ouvert dit déjà la bonne phrase. Pour les autres morceaux revenus de leur copie, l'avis parle encore de sons à rechoisir. Remplacer le calcul de `back` par :

```kotlin
        val takesOnly = HashMap<String, Int>()
        val back = listed.filter { it.unreadable && it.id != open }.mapNotNull { info -> catalog.repairFromCopy(info.id) { n -> takesOnly[info.id] = n }?.let { info.id to it } }
```

et les deux lignes `val lost` et `RepairedSongs.keep` par :

```kotlin
        val lost = back.count { (id, song) -> song.second > 0 && id !in takesOnly }
        val takes = takesOnly.values.sum()
        RepairedSongs.keep(getApplication(), (names + listOfNotNull(
            if (lost > 0) com.pocketstudio.app.rhythm.ProjectOpening.restoredNotice(lost) else null,
            if (takes > 0) com.pocketstudio.app.rhythm.ProjectOpening.takesGoneNotice(takes) else null,
        )).joinToString(" "), back.first().first)
```

Ces lignes n'ont pas été compilées dans ce fichier.

## Limites

1. Mineur, 1 : `SoundPacks.kt:95` et `:97` coupent encore avec `take(40)` ; hors liste, donc `PackStore.installed()` retire la moitié d'emoji qui reste. Un emoji composé (famille, drapeau) peut y perdre une partie. Ligne voulue aux deux endroits : `takeWhole(40)` au lieu de `take(40)`. D'autres noms coupés par un simple `take`, hors liste et non rejoués (relevé sur 90415056 ; `PadSamples.kt`, `Slicer.kt` et `Project.kt` sont réglés par le lot 74) : `LivePads.kt:56` (un son de pad peut maintenant faire 60 lettres, il y est recoupé à 40), `MySounds.kt:42`, `:129` et `:131`, `Remix.kt:288`, `MultiInstruments.kt:42` et `:110`, `AutoTempo.kt:11`, `CutShelf.kt:420`, `Layers.kt:96` et `:229`, `Scenes.kt:108`, `PartIntents.kt:168` et `:795`, `StemBoardRouter.kt:325`, `:339` et `:739`, `LiveRemixCells.kt:274`, `RhythmViewModel.kt:572`, `:12246` et `:12257`, `ProjectsViewModel.kt:600`, `ShareSong.kt:85`, `ShareSheet.kt:1227`, `LibraryScreen.kt:415`.
2. Mineur, 2, d'avant ce lot : un nouveau téléchargement lancé sur une autre page efface le message d'échec de la première.
3. Mineur, 4 : l'absence de réseau se dit à l'ouverture du panneau ou à « Réessayer » ; si le réseau tombe pendant que le panneau reste ouvert, elle ne se dit qu'au téléchargement raté.
4. Mineur, 5 : à 5000 ☆ gardées en tout, une ☆ de plus est refusée sans phrase. Chaque ☆ touchée regarde si les packs sont là, sur le fil de l'écran (durée non mesurée).
5. Mineur, 3 : un pad non lu faute de mémoire est dit illisible lui aussi.
6. Moyen, 9, d'avant ce lot : réparée, la durée dite par « Annuler » (le reste noté par la relecture de 50) ne compte que les parties de cette perf. Le bandeau « Perf gardée · m:ss » (`PadLiveScreen.kt:1501`, nourri par `PadLiveRoute.kt:126`) montre, lui, la durée du morceau entier, comme l'écrit le commentaire de `PadLiveScreen.kt:132` : après un morceau de 3 min, une perf de 7 s y affiche environ 3:07. Fichiers hors liste, pas touchés : au chef de dire si c'est voulu.
7. Mineur, 4 : après une liste lue hors ligne, un pack qui arrive enlève la marque hors ligne de la vieille copie ; les packs parus depuis n'apparaissent alors qu'au redémarrage de l'appli. Et « Réessayer » ne montre aucun signe de travail pendant l'attente du réseau quand la liste est déjà en vue.
8. Mineur, 2 : un téléchargement lancé sur une page et qui rate une fois la suivante affichée se dit sur cette suivante.
9. Mineur, 6 : si un son joué et une ancienne prise manquent ensemble, seul l'avis des sons est dit.
10. Mineur, 5 : une ☆ sur un son disparu d'un pack toujours installé compte encore dans les 200.
11. Mineur, 7 : le nom de l'instrument suit « : » avec l'espace à la française dans toutes les langues.
12. Mineur, 8 : l'arrêt demandé par la notification ou le casque dit aussi la phrase, sans test à lui.
13. Mineur : les textes comptés de ce lot en polonais et en arabe évitent l'accord (« … : %d. »), leurs formes de pluriel étant dans `plurals.json`, hors liste.

## Captures

- Regardées en entier, non commitées : panneau « Instruments réels » hors ligne avec la liste déjà lue, et deux téléchargements en cours (400 dp, français, taille normale). Le nom ajouté au bouton d'arrêt s'entend, il ne change pas l'image. Pas regardés pour ce lot : les autres langues, les grandes lettres, les phrases neuves du Live et de l'ouverture sur leur écran.

## Fin de lot

- Sur 98c581c6, puis de nouveau, à l'identique, sur les fusions 33b47a8d et 90415056 : garde transverse, 48 classes, 757 tests, 0 rouge, 27 sautés ; sa partie « langues » n'a que le rouge hérité ci-dessous.
- Sur 98c581c6 : tests du lot et voisins (`CaptureMatrix*`, `C18tN*`, `C18t76a*`, `C18t50*`, `C18t34*`, `C18t20*`, packs, assistant, instruments), 84 classes, 779 tests, 0 rouge, 1 sauté. Sur 33b47a8d, avec les tests Remix arrivés par la fusion : 105 classes, 855 tests, 0 rouge, 1 sauté. Sur 90415056, avec les tests arrivés de N4 : 115 classes, 906 tests, 0 rouge, 1 sauté.
- Sur 98c581c6, puis de nouveau, à l'identique, sur 33b47a8d : `:project-model:test` entier, 2180 tests, 2 rouges, tous deux déjà rouges sur 8633b505, avant le premier commit de ce lot : `I18nCatalogTest#noTranslationIsLeftUnused` et `C18tN3PartsModelTest#theFillOfAPartThatPlaysTheSameSceneIsNotTheOneOfItsNeighbour`. Sur 90415056 : 2245 tests, les deux mêmes rouges, aucun autre, 1 sauté.
- Instable : `C18t20LivePriseTest#aLongerSoundPutOnALoopPlayingComesWhenItIsHeard`, rouge une fois sur c9e0a1db dans un passage chargé, vert rejoué seul et vert dans les deux passages suivants. Cause non prouvée.
- Self-test : vert sur 98c581c6 (401 verts, 0 rouge, 168 sautés) ; vert sur 33b47a8d : 401 verts, 0 rouge, 168 sautés. Le juge du chantier compte 488 écarts avant la fusion et 538 après : la hausse arrive avec la tête de 50. Sur 90415056, dernier commit de code : 401 verts, 0 rouge, 168 sautés (chantier : 549 écarts).

tests: *C18tN10InstrumentsTest *C18tN10FavorisTest *C18tN10MessageTest *C18tN10NomsTest *C18tN10DureePerfTest *C18tN10PadManquantTest *C18tN10PriseArmeeTest *C18tN10CopieTest *C18tN3TelechargementTest *C18t76aFavorisTest *C18t76aTelechargeTest
fichiers: app/src/main/java/com/pocketstudio/app/instruments/RealInstruments.kt app/src/main/java/com/pocketstudio/app/library/PackStore.kt app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt app/src/test/java/com/pocketstudio/app/instruments/C18t76aTelechargeTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18tN10InstrumentsTest.kt app/src/test/java/com/pocketstudio/app/library/C18t76aFavorisTest.kt app/src/test/java/com/pocketstudio/app/library/C18tN10FavorisTest.kt app/src/test/java/com/pocketstudio/app/library/C18tN10MessageTest.kt app/src/test/java/com/pocketstudio/app/library/C18tN10NomsTest.kt app/src/test/java/com/pocketstudio/app/library/C18tN3TelechargementTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18tN10DureePerfTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18tN10PadManquantTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18tN10PriseArmeeTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18tN10CopieTest.kt project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt project-model/src/main/kotlin/com/pocketstudio/model/SoundMarks.kt project-model/src/main/resources/i18n/ar/c18t_76.json project-model/src/main/resources/i18n/de/c18t_76.json project-model/src/main/resources/i18n/en/c18t_76.json project-model/src/main/resources/i18n/es/c18t_76.json project-model/src/main/resources/i18n/hi/c18t_76.json project-model/src/main/resources/i18n/id/c18t_76.json project-model/src/main/resources/i18n/it/c18t_76.json project-model/src/main/resources/i18n/ja/c18t_76.json project-model/src/main/resources/i18n/ko/c18t_76.json project-model/src/main/resources/i18n/nl/c18t_76.json project-model/src/main/resources/i18n/pl/c18t_76.json project-model/src/main/resources/i18n/pt-BR/c18t_76.json project-model/src/main/resources/i18n/tr/c18t_76.json project-model/src/main/resources/i18n/zh-CN/c18t_76.json project-model/src/test/kotlin/com/pocketstudio/model/C18tN10FavorisTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18tN10NomsTest.kt docs/decisions/c18t-n10.md

## Chemins

chemin: Assistant, lignes et boucle au nom coupé | test: C18tN10NomsTest#theLinesAndTheLoop
chemin: Assistant, voix au nom coupé | test: C18tN10NomsTest#theVoice
chemin: Assistant, téléchargement raté, Suivant puis Retour | test: C18tN10MessageTest#theFailureIsStillOnItsPageWhenIComeBack
chemin: Assistant, échec sur la deuxième page | test: C18tN10MessageTest#aFailureOfTheSecondPageIsSaidThere
chemin: Assistant, un autre style (témoin) | test: C18tN10MessageTest#control_anotherStyleDoesNotSayIt
chemin: Sons, « Tout télécharger » réussi après une liste hors ligne | test: C18tN10MessageTest#aDownloadOfEverythingThatWorksIsNoLongerOffline
chemin: Ouverture après un arrêt brutal, un pad illisible | test: C18tN10PadManquantTest#aPadThatCannotBeReadIsSaidMissing
chemin: Ouverture après un arrêt brutal, deux pads lus (témoin) | test: C18tN10PadManquantTest#control_bothPadsThereNothingIsSaidMissing
chemin: Instruments réels, hors ligne, liste gardée sur le téléphone (panneau seul) | test: C18tN10InstrumentsTest#offlineIsSaidEvenWithTheListReadBefore
chemin: Instruments réels, réseau coupé après une liste lue en ligne (panneau seul) | test: C18tN10InstrumentsTest#offlineIsSaidWhenTheNetworkWentAwaySinceTheList
chemin: Instruments réels, en ligne (témoin) | test: C18tN10InstrumentsTest#control_onlineNothingIsSaid
chemin: Instruments réels, deux boutons d'arrêt | test: C18tN10InstrumentsTest#eachStopNamesItsInstrument
chemin: Sons, ☆ d'un pack supprimé puis réinstallé | test: C18tN10FavorisTest#theStarsOfADeletedPackLeaveTheirRoomAndComeBack
chemin: Sons, liste pleine, pack présent (témoin) | test: C18tN10FavorisTest#control_thePackThereTheListIsFull
chemin: Ouverture, morceau repris de sa copie, une ancienne prise manque | test: C18tN10CopieTest#onlyAnOldTakeMissingIsSaidAsATake
chemin: Ouverture, morceau repris de sa copie, deux anciennes prises manquent | test: C18tN10CopieTest#twoOldTakesMissing
chemin: Ouverture, le son joué manque (témoin) | test: C18tN10CopieTest#control_theSoundPlayingMissingIsSaidAsBefore
chemin: Live, défi écouté avec une prise armée | test: C18tN10PriseArmeeTest#aChallengeHeardSaysTheArmedTakeIsOff
chemin: Live, « Tout couper » avec une prise armée | test: C18tN10PriseArmeeTest#everythingCutSaysTheArmedTakeIsOff
chemin: Live, prise désarmée par moi (témoin) | test: C18tN10PriseArmeeTest#control_myOwnTouchSaysNothing
chemin: Live, durée d'une perf après une autre | test: C18tN10DureePerfTest#aPerfAfterAnotherIsRightToTheSecond
chemin: Live, durée d'une perf seule (témoin) | test: C18tN10DureePerfTest#control_aPerfAlone

corrige: C18-rythme-182 | gravité: moyen
corrige: C18-rythme-433 | gravité: moyen
corrige: C18-rythme-150 | gravité: mineur
corrige: C18T-N10-EMOJI | gravité: mineur
corrige: C18T-N10-MESSAGE | gravité: mineur
corrige: C18T-N10-PAD-ILLISIBLE | gravité: mineur
corrige: C18T-N10-ARRET-NOMME | gravité: mineur
corrige: C18T-N10-PRISE-ARMEE | gravité: mineur
corrige: C18T-N10-DUREE-PERF | gravité: mineur
