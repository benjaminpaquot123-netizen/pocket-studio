# C18T-57A : rapport (micro d'un pad, découpe laissée, restes de AppRoot)

Branche `eq/c18t-57a`, partie de `eq/c18t-43` (d24bfdbd). Fusionnées ici : `eq/c18t-n2` (84295aa8), `eq/c18t-65` (dd1fba25), `eq/c18t-81` (5e5765ab), `eq/c18t-32` (fce71874, dont la fin ne touche que des textes) et l'intégration 9b03ff26. Code `32dc8391`, puis, après la fusion du lot 33 et de la suite des bases, `753530092` (section « Fusion du lot 33 »).
État : treize points tentés, aucun « déjà fait », aucun bloqué. Un point garde une ligne à poser par le lot 57B (C18-live-119).

## Phrases d'acceptation et état
| Point | Phrase | État |
|---|---|---|
| V1-053 | Je touche « Découper » : la découpe de la chanson s'ouvre, sans l'ancien atelier ni son message. | tenté |
| C18-morceau-28 | Quand je ferme la feuille, le micro s'arrête, ou je vois qu'il enregistre et je peux l'arrêter. | tenté : il s'arrête, la prise reste sur son pad |
| C18-morceau-29 | Chaque feuille ne montre que l'enregistrement de son pad. | tenté |
| C18-remix-132 | Je quitte le studio pendant une découpe et j'y reviens : le Remix s'ouvre sur sa page, et « Découper la chanson » ouvre la chanson de mon projet. | tenté |
| C18-live-119 | Quand je quitte Pad Live, la prise s'arrête et je la retrouve, comme avec ●. | tenté côté AppRoot, en partie côté RhythmViewModel (plus bas) |
| AIL-39 | En 3/4, trois temps enregistrés s'affichent « 1 mesure ». | tenté (« 1 mes. » sur le pad) |
| AIL-51 (N2) | Un pad coupé se voit coupé dans la table de mixage du mode simple. | tenté |
| Lot 26 | « 1 temps » choisi sur la page du Live reste un temps après « Tenir » puis « Boucle ». | tenté ; page Structure : appel changé, non testé (ses pads ne se montrent plus) |
| C18-rythme-254 (65) | La feuille des kits marque le kit en place. | tenté |
| V1-150 (66) | En coréen, le nom du pad est en coréen, une seule fois. | tenté pour les deux textes de AppRoot |
| Lot 81 | Une piste gelée qui refuse un instrument ne télécharge rien. | tenté |
| Lot 32 | L'écoute ratée d'une démo se dit dans « Mes projets » ; la file d'attente n'est plus montrée comme une erreur sur la carte du kit du tuto. | tenté |
| Lot 40 | Un appel qui arrête la lecture se dit à l'écran. | tenté, en partie : voir « À savoir » |

## Rouge puis vert
- `0b88e1ed` rouge : 27 tests, 17 rouges, 1 sauté (la méthode `drive` du siège), 9 témoins verts. `b33ce42b` vert : 27 tests, 0 rouge, 1 sauté.
- Après la première relecture (1 grave, remarques 1 et 2) : `f7626baa` rouge, 3 tests rouges sur 11 dans `C18t57aAppRootTest` ; `098e366f` vert, 11 sur 11. Le test de « Mes exports » a changé dans le commit vert (Robolectric ne retire pas la main à la page sous une fenêtre, le test le fait) ; rejoué ainsi sur l'ancien code, il est rouge.
- Tests d'origine repris, avec leurs témoins : `Cherche18MorceauLivePadsTest` (2), `Cherche18RemixChansonAPartTest` (1), `Cherche18LiveQuitterTest` (1), `C18tAilleursLoopLengthTest` (2).

- Trouvé en fusionnant le lot 33 : `14ab99f33` rouge, `6845d5087` vert (`theWorkshopOpenedLaterDoesNotGiveTheOldCutBack`).
- Trouvé par la relecture de la fusion, déjà présent dans e19c8a555 : `527aeba97` rouge (1 sur 4), `753530092` vert (`theProjectsSongAskedOverAnotherSongsCutOpens`).

## Fusion du lot 33 (demandée par le chef : `RemixScreen.kt` partagé)
- `8d143f5ab` : `eq/c18t-33`, tête 169683afecab. 19 fichiers en conflit, et non aucun. 14 sont tranchés comme dans `eq/c18t-82` au moment de la fusion (cette branche a avancé depuis pour deux d'entre eux) ; 5 gardent mon côté (`MidiViewModel.kt`, `PadLiveScreen.kt`, `test_pre_vol.sh`, `controles-rapides.sh`, `EN-COURS.md`).
- Bases avancées depuis, fusionnées aussi : `0a7ffbe75` (`eq/c18t-43`, 4856edaf0), `536c5fb81` (`eq/c18t-n2`, 9b5d195f2), `eb4b6f120` (`eq/c18t-65`, 0c42e6ccb), `ec4096938` (`eq/c18t-81`, dafa43e7d), `18033740c` (`eq/c18t-32`, 1214e70f7). Les trois dernières n'apportent que des textes.
- Tout fichier hors de ma liste vient de ces fusions seules ; aucun n'a reçu de code neuf de ce lot.
- Le lot 33 rend la découpe à « Retour » de l'atelier (`cutAgain`, `cutTicks`). « Découper » demandé d'ailleurs ne les oubliait pas : l'atelier ouvert plus tard rouvrait la vieille découpe. Corrigé.
- La découpe d'une chanson de la bibliothèque ouverte, puis « Découper » la chanson du projet : la page s'affichait, la découpe ne s'ouvrait jamais. Corrigé. Même chemin, non testé : un « Annuler » ou « Rétablir » qui change les découpes du projet pendant que celle d'une autre chanson est ouverte ferme celle-ci et ouvre celle du projet. Le test imite le branchement de `AppRoot` ; le vrai, et le passage d'une chanson de la bibliothèque à une autre, sont lus, pas joués.

## Pour le lot 57B (RhythmViewModel.kt)
Une ligne, en tête de `leaveLiveEndingTake()` (ligne 6906), pour que toute sortie du Live arrête aussi la prise de Pad Live, d'où qu'elle vienne :
```kotlin
        padLive.played.endForCut()
```
`leavePadLive` (AppRoot.kt) la fait déjà pour les quatre sorties de Pad Live ; `endForCut()` appelé deux fois ne fait rien de plus.

## Choix
Dans `docs/decisions/c18t-57a.md`.

## À savoir
- La raison « son pris par un appel ou une autre appli » est privée dans `PlaybackService.kt` : `AppRoot.kt` en garde une copie, `aCallThatStopsTheSongIsSaid` lit la vraie par réflexion et rougit si elles se séparent.
- La carte de l'appel attend que « Mes projets », l'accueil ou un autre message s'en aille. Une prise au micro arrêtée par un appel montre la même phrase (« la lecture s'est arrêtée »).
- Une longueur de boucle en 4/4 s'affiche comme avant. En 6/8, elle se compte en mesures de l'appli.
- Quitter Pad Live n'a pas été essayé sur un téléphone. Le test joue une doublure du moteur et un faux enregistreur : il prouve que la prise est arrêtée et gardée, pas le son.
- La prise finie en quittant Pad Live n'est gardée qu'en mémoire : ouvrir un autre projet sans la poser la perd. C'était déjà ainsi.
- Pads du Live : un enregistrement lancé sur un pad pendant que le précédent se range est refusé sans mot (`LivePadsFullScreen.kt`, vers la ligne 243). Non corrigé.
- Un appel : le test envoie la raison à la main ; la réaction à un vrai appel reste à essayer sur un téléphone.
- La carte de l'appel se tait quand l'appli prend elle-même le son : un fichier écouté dans « Mes exports », reconnu à la fenêtre ouverte par-dessus le studio. « Générer » demande un partage du son qui, d'après le code et la règle d'Android, n'arrête pas la chanson : le filtre `generated` n'est qu'une précaution, et son test force cet état à la main.
- Donc un vrai appel en bannière, ou une autre musique, peut rester muet si une feuille, un menu ou le volet de notifications est ouvert à ce moment, ou en écran partagé. Un appel en plein écran se dit au retour. La phrase du lot 40 n'est donc tenue qu'en partie. Le signal exact demanderait `PlaybackService.kt` et `MyExports.kt`, hors de mes fichiers.
- La carte de l'appel attend « Compris » : elle peut se montrer tard, après « Mes projets », même sur un autre projet.
- Écoute ratée affichée puis téléphone tourné : la fenêtre s'efface, peut-être avant d'être lue.
- Effacer une panne d'écoute dans « Mes projets » marque aussi la bibliothèque comme lue (`dismissMessage`) : un téléchargement raté juste après pourrait s'effacer sans être lu. Cas étroit, déduit du code.
- Pads du Live : un enregistrement lancé hors du plein écran, s'il y survit, ne se verrait pas dans la feuille. Non vérifié.
- Non testés : les sorties de Pad Live par Briques, par la voix et par « Découper » (seul ← l'est) ; l'attente de la carte de l'appel derrière celle de l'Acid. Le test de « Mes exports » n'appuie pas sur l'écoute et imite la fenêtre qui prend la main ; celui de l'appel se joue sans chanson en lecture.
- Un `println` reste dans `C18t57aMutedPadTest` (test seulement).
- Une écoute ratée avant d'ouvrir « Mes projets » est effacée à l'ouverture, elle ne s'y dit plus.
- `AppRoot()` frôle la limite de taille de Java : tout le code neuf est dans des fonctions à part.
- Captures regardées en entier, non commitées : message de l'appel, écoute ratée dans « Mes projets », feuille des kits, bibliothèque et effets en coréen, carte du kit du tuto, table de mixage avec un pad coupé, pads du Live après la fermeture de la feuille. Rien à redire. La feuille d'un autre pad n'a pas été photographiée.
- `anotherPadsSheetDoesNotShowThisPadsRecording` s'arrête avant sa dernière vérification depuis la correction (le micro est déjà arrêté) ; c'est `anotherPadsSheetDoesNotShowATakeStillEnding` qui tient le point.

## Non pris (hors de mes fichiers)
- V1-150 reste ouvert pour : `KitAndPadSheets.kt` 271 et 276, `Console.kt` 551 à 565, `DefaultNames.kt`.
- `PlaybackService.SOUND_TAKEN` à rendre `internal`, pour retirer la copie de `AppRoot.kt`.
- Clés orphelines : aucune de ce lot. Une clé neuve, dans `c18t_57.json` (14 langues), utilisée par `AppRoot.kt`.

## Vérifications sur `32dc8391`
- `:project-model:test` en entier et 157 classes de l'appli (tests du lot, classes de la garde transverse, `CaptureMatrix*`, anciens tests des fichiers touchés), en un passage : 4329 tests, 1 rouge, 443 sautés.
- Le rouge, hérité : `I18nCatalogTest#noTranslationIsLeftUnused`, 14 clés que plus rien n'affiche. Aucune n'est dans `c18t_57.json` ni dans une ligne ôtée par ce lot.
- Garde transverse : ses 48 classes jouées par leur nom dans ce passage, toutes vertes ; le script lui-même n'a pas été relancé.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés (les entrées de sièges, qui ne tournent que pendant un tour).

## Vérifications sur `753530092`, après les fusions
- `:project-model:test` en entier et 410 classes de l'appli, en un passage : 5510 tests, 7 rouges, 586 sautés.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 168 sautés.
- Rouges venus des bases :
  - `I18nCatalogTest#noTranslationIsLeftUnused` : 15 clés, dont une neuve de `c18t_25.json` (phrase des 16 courbes) ; aucune de `c18t_57.json`.
  - `CountWordsTest` (2 méthodes), nommé par la fiche et par le rapport de N2. Cite `CutScreen.kt`, `StemBoardRouter.kt`, `PartSheet.kt` et quatre pluriels polonais et arabes, rien de ce lot. Les deux lignes de `PartSheet.kt` viennent du lot 69.
  - `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` : annoncé par le rapport du lot 69, dont la phrase remplace celle de ce test ; au chef de le retirer ou de le changer.
  - `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons` (cite `RhythmScreen.kt`) et `WhereUsedBadgeTest#eachTileSaysWhereItsPieceServesTheLatestFirst` (« Pad 5 du Live », texte du lot 55) : nommés par la fiche.
- Rouges intermittents, dont l'origine n'est pas prouvée :
  - `C18t07CreationsTest` : `backFromLearnGivesTheHomeScreenBack` rouge par délai dans ce passage, puis la classe verte 4 fois sur 4, rejouée sans cache. `aSongForMyProjectIsStillAskedAfterAKill`, rouge deux fois sur les têtes précédentes, est verte ici. Jamais vus rouges sur e19c8a555, mais avec trop peu d'essais pour conclure.
  - `C18t13RemixSonSurPisteTest#aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo` : rouge dans un passage arrêté en route et 1 fois sur 7 machine chargée ; vert ici. Le test et tout `rhythm/` du code de l'appli sont identiques à e19c8a555 ; il dépend du temps réel (« still the count-in »).
- Moteur : aucun fichier changé depuis e19c8a555, `host-tests.sh` non relancé.

- Rouge vu par le chef sur 0b83f7992 : `scripts/ci/shards.py selftest` réclamait `C18t57aTutoKitQueueTest`. C'est un siège, sa méthode `drive` se saute hors d'un tour de sièges (1 sauté, ses 2 tests jouent) : ajouté à `KNOWN_SKIPS`, daté (procuration du 2026-12-15). L'oubli était de ce lot.

## Tests
tests: *C18t57a*, *LivePadsFullScreenTest, *RemixCutFromCardTest, *CutSurvivesModeSwitchTest, *RetouchOpensCutTest, *C18t43ShellTest, *F01PadLiveBackTest
fichiers: scripts/ci/shards.py, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, project-model/src/main/resources/i18n/, app/src/test/java/com/pocketstudio/app/human/C18t57aTutoKitQueueTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t57aMutedPadTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t57aLeavePadLiveTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57aCutAfterHomeTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57aCutAskedTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t57aLivePadsMicTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t57aLoopLengthTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t57aAppRootTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t57aFrozenInstrumentTest.kt
chemin: Remix, « Découper » demandé depuis la bibliothèque, atelier resté ouvert | test: C18t57aCutAskedTest#theCutAskedOpensOverTheOldWorkshop
chemin: Remix, « Découper » demandé depuis la bibliothèque après « Voir » d'une découpe, atelier rouvert puis « Retour » | test: C18t57aCutAskedTest#theWorkshopOpenedLaterDoesNotGiveTheOldCutBack
chemin: Remix, découpe d'une chanson de la bibliothèque ouverte, « Découper » la chanson du projet | test: C18t57aCutAskedTest#theProjectsSongAskedOverAnotherSongsCutOpens
chemin: Pads du Live en plein écran, feuille d'un pad qui enregistre, fermée | test: C18t57aLivePadsMicTest#theMicrophoneNeverStaysOnUnseen
chemin: Pads du Live en plein écran, feuille d'un autre pad pendant l'enregistrement | test: C18t57aLivePadsMicTest#anotherPadsSheetDoesNotShowATakeStillEnding
chemin: Remix, découpe de la chanson du projet, « Accueil » puis retour | test: C18t57aCutAfterHomeTest#theProjectsCutIsNotStillOpenAfterHome
chemin: Remix, découpe d'une autre chanson, « Accueil » puis retour | test: C18t57aCutAfterHomeTest#anotherSongsCutIsNotStillOpenAfterHome
chemin: Pad Live, prise en cours, bouton ← | test: C18t57aLeavePadLiveTest#leavingPadLiveEndsTheTakeOfWhatIsPlayed
chemin: Pads du Live en plein écran, boucle de trois temps en 3/4 | test: C18t57aLoopLengthTest#threeBeatsAreABarInAWaltz
chemin: Mixage du mode simple, pad coupé | test: C18t57aMutedPadTest#aPadCutIsSaidToBeCut
chemin: Page du Live, réglages d'un pad, longueur « 1 temps » | test: C18t57aAppRootTest#oneBeatChosenOnTheLivePageStaysOneBeat
chemin: Rythme, « Changer le son », feuille des kits | test: C18t57aAppRootTest#theKitsSheetOfChangerLeSonMarksTheKitInUse
chemin: Bibliothèque ouverte pour un pad, en coréen | test: C18t57aAppRootTest#theLibraryNamesThePadOnceInKorean
chemin: Effets d'un pad, en coréen | test: C18t57aAppRootTest#theEffectsNameThePadOnceInKorean
chemin: Instruments réels, piste gelée | test: C18t57aFrozenInstrumentTest#aFrozenTrackThatRefusesDownloadsNothing
chemin: « Mes projets », écoute d'une démo qui échoue | test: C18t57aAppRootTest#aPreviewThatFailsInMyProjectsIsSaid
chemin: Tuto, carte du kit pendant les téléchargements | test: C18t57aTutoKitQueueTest#theQueueIsNotShownAsAnError
chemin: Studio, lecture arrêtée par un appel | test: C18t57aAppRootTest#aCallThatStopsTheSongIsSaid
chemin: Partager, « Mes exports », écoute d'un fichier | test: C18t57aAppRootTest#aFileHeardInMyExportsIsNotACall
chemin: « Générer », écoute d'un son (précaution) | test: C18t57aAppRootTest#aGeneratedSoundHeardIsNotACall
chemin: « Mes projets », ouverts après une écoute ratée ailleurs | test: C18t57aAppRootTest#anOldFailedPreviewIsNotSaidOnOpeningMyProjects
corrige: V1-053 | gravité: moyen
corrige: C18-morceau-28 | gravité: moyen
corrige: C18-morceau-29 | gravité: moyen
corrige: C18-remix-132 | gravité: moyen
corrige: C18-live-119 | gravité: moyen
corrige: V1-150 | gravité: moyen
