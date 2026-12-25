# C18T-26 : pads en direct, jouer juste (rapport)

Base : tête de `eq/c18t-31`, avec les têtes finies de `eq/c18t-21`, `eq/c18t-51`, `eq/c18t-64` et `eq/c18t-75` (fusion eaf28b9f). Branche : `eq/c18t-26`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-26.md`.

tests: *C18t26EcranTest *C18t26FaderTest *C18t26ManetteTest *C18t26MotsTest *C18t26PackTest *C18t26PadsTest *C18t26PretsTest *C18t26TouchesTest
fichiers: app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt app/src/main/java/com/pocketstudio/app/padlive/PadModes.kt app/src/test/java/com/pocketstudio/app/midi/C18t26FaderTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26EcranTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26ManetteTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26MotsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26PackTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26PadsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26PretsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t26TouchesTest.kt app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveStillPadsTest.kt project-model/src/main/kotlin/com/pocketstudio/model/PadLive.kt project-model/src/main/resources/i18n/ar/c18t_26.json project-model/src/main/resources/i18n/de/c18t_26.json project-model/src/main/resources/i18n/en/c18t_26.json project-model/src/main/resources/i18n/es/c18t_26.json project-model/src/main/resources/i18n/hi/c18t_26.json project-model/src/main/resources/i18n/id/c18t_26.json project-model/src/main/resources/i18n/it/c18t_26.json project-model/src/main/resources/i18n/ja/c18t_26.json project-model/src/main/resources/i18n/ko/c18t_26.json project-model/src/main/resources/i18n/nl/c18t_26.json project-model/src/main/resources/i18n/pl/c18t_26.json project-model/src/main/resources/i18n/pt-BR/c18t_26.json project-model/src/main/resources/i18n/tr/c18t_26.json project-model/src/main/resources/i18n/zh-CN/c18t_26.json project-model/src/test/kotlin/com/pocketstudio/model/C18t26NamesTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t26RowTest.kt docs/decisions/c18t-26.md

## Défauts

corrige: C18-live-61 | gravité: moyen
corrige: C18-live-58 | gravité: moyen
corrige: C18-live-63 | gravité: moyen
corrige: C18-live-48 | gravité: moyen
corrige: C18-live-49 | gravité: moyen
corrige: C18-live-98 | gravité: moyen
corrige: C18-live-50 | gravité: moyen
corrige: C18-live-117 | gravité: moyen
corrige: C18-live-33 | gravité: moyen
corrige: C18-live-32 | gravité: moyen
corrige: V1-007 | gravité: moyen
corrige: C18-live-60 | gravité: mineur
corrige: C18-live-64 | gravité: mineur
corrige: C18-notes-19 | gravité: mineur
corrige: V1-181 | gravité: mineur

Phrases d'acceptation :

- C18-live-61 : « Le ▶ d'une rangée ne lance qu'un pad par groupe, le premier, et son ■ s'affiche quand même. » (C18t26TouchesTest#theEngineLaunchesOnePadOfAGroup, C18t26EcranTest#aRowWithAGroupShowsItsStop, et C18t26RowTest dans project-model)
- C18-live-58 : Je reviens à « Boucle » : ma boucle a sa longueur d'avant. (C18t26PadsTest#aLoopTriedAsAHitKeepsItsLength)
- C18-live-63 : « Un coup passé en boucle dure une mesure de mon morceau, à 3 temps aussi. » (C18t26TouchesTest#aHitMadeALoopLastsABarInThreeFour, C18t26PadsTest#aHitGoesThroughHeldToABar, C18t26TouchesTest#aBeatChosenIsKeptThroughHeld, #aBeatChosenIsKeptThroughAHit, #aBeatChosenWhileHeldIsKept, #aHitUndoneBackToHeldStillMakesABar, #aHitUndoneTwiceBackToHeldStillMakesABar)
- C18-live-48 : « Je lâche la touche : le son s'arrête, quelle que soit la page montrée. » (C18t26PadsTest#aMidiPadHeldThroughAPageChangeStopsWhenLetGo, #aMidiPadHeldWhilePadLiveClosesStops)
- C18-live-49 : « Chaque page neuve se remplit, même si je vais vite. » (C18t26PadsTest#aPageOpenedWhileAnotherFillsGetsItsPackToo, #aPageWhosePackFailsIsNotAskedForEver, #aPageLeftAndBackIsNotFilledTwice)
- C18-live-98 : « Quand je charge un pack, aucun pad ne part tout seul. » (C18t26PretsTest#aPackLoadedWhileACoupRingsDoesNotStartItsSound)
- C18-live-50 : « Si un pack ne se charge pas, l'appli me le dit. » (C18t26PadsTest#aPackThatFailsIsSaid, #aFailedPackIsStillSaidOnceTheNextPageIsFilled, C18t26MotsTest#theWordsOfThisLotAreWholeInTheBand)
- C18-live-117 : « Dans un morceau en 3 temps, les boucles d'un pack durent des mesures entières de ce morceau. » (C18t26PackTest#aPacksLoopsLastWholeBarsInThreeBeats)
- C18-live-33 : « Sur Pad Live, ▶ et ■ du contrôleur font la même chose que le bouton de l'écran. » (C18t26ManetteTest#theControllersPlayLaunchesTheFirstLoopToo, #theControllersStopStopsPadsPlayingAlone)
- C18-live-32 : « Sur Pad Live, le ● du contrôleur fait la même chose que celui de l'écran, au début comme à la fin. » (C18t26ManetteTest#theControllersRecordKeepsTheFirstPerf, #theControllersEndStopsEverything)
- V1-007 : (décision du chef) L'aide et la note de ▶ disent ce que ▶ fait : la musique et, sans pad allumé, la première ligne qui a une boucle. (C18t26EcranTest#playSaysTheRowItStarts, #theHelpSaysTheRowPlayStarts, C18t26TouchesTest#playWhileAHitRingsLaunchesTheRow)
- C18-live-60 : « Si je laisse le nom vide, le pad garde son nom entier. » (C18t26PadsTest#aNameWipedLetterByLetterStays, #aNameTypedBeforeIsTheOneKept)
- C18-live-64 : Un pad « Tenir » ne sonne que sous mon doigt, même si je viens de le passer en « Tenir ». (C18t26TouchesTest#aPlayingLoopMadeHeldStops)
- C18-notes-19 : « L'appli entend mon fader, même potards automatiques éteints. » (C18t26FaderTest#aFaderIsLearntWithTheAutomaticKnobsOff)
- V1-181 : « Le nom d'un son n'a qu'une paire de guillemets. » (C18t26NamesTest, dans project-model ; part de PadLive.kt seulement)

## Chemins

chemin: Pad Live, ▶ d'une rangée avec un groupe | test: C18t26TouchesTest#theEngineLaunchesOnePadOfAGroup
chemin: Pad Live, ■ d'une rangée avec un groupe | test: C18t26EcranTest#aRowWithAGroupShowsItsStop
chemin: Pad Live, réglages d'un pad, « Coup » puis « Boucle » | test: C18t26PadsTest#aLoopTriedAsAHitKeepsItsLength
chemin: Pad Live, réglages d'un pad, morceau à 3 temps | test: C18t26TouchesTest#aHitMadeALoopLastsABarInThreeFour
chemin: Pad Live, réglages d'un pad, « Coup », « Tenir », « Boucle » | test: C18t26PadsTest#aHitGoesThroughHeldToABar
chemin: Pad Live, réglages d'un pad, « 1 temps » choisi puis « Tenir » et « Boucle » | test: C18t26TouchesTest#aBeatChosenIsKeptThroughHeld
chemin: Pad Live, réglages d'un pad, « 1 temps » choisi puis « Coup », « Tenir », « Boucle » | test: C18t26TouchesTest#aBeatChosenIsKeptThroughAHit
chemin: Pad Live, réglages d'un pad, « Tenir », « Boucle », « Annuler », « Boucle » | test: C18t26TouchesTest#aHitUndoneBackToHeldStillMakesABar
chemin: Pad Live, ▶ pendant qu'un « Coup » résonne | test: C18t26TouchesTest#playWhileAHitRingsLaunchesTheRow
chemin: Pad Live, un pack échoué puis une page neuve remplie | test: C18t26PadsTest#aFailedPackIsStillSaidOnceTheNextPageIsFilled
chemin: Pad Live, une page quittée puis rouverte pendant son remplissage | test: C18t26PadsTest#aPageLeftAndBackIsNotFilledTwice
chemin: Pad Live, réglages d'un pad qui sonne, « Tenir » | test: C18t26TouchesTest#aPlayingLoopMadeHeldStops
chemin: Pad Live, réglages d'un pad, champ « Nom » vidé | test: C18t26PadsTest#aNameWipedLetterByLetterStays
chemin: Pad Live, réglages d'un pad, champ « Nom » rouvert puis vidé | test: C18t26PadsTest#aNameTypedBeforeIsTheOneKept
chemin: Pad Live, contrôleur, pad tenu, page changée | test: C18t26PadsTest#aMidiPadHeldThroughAPageChangeStopsWhenLetGo
chemin: Pad Live fermé, contrôleur, pad encore tenu | test: C18t26PadsTest#aMidiPadHeldWhilePadLiveClosesStops
chemin: Pad Live, pages neuves ouvertes vite | test: C18t26PadsTest#aPageOpenedWhileAnotherFillsGetsItsPackToo
chemin: Pad Live, page neuve dont le pack échoue | test: C18t26PadsTest#aPageWhosePackFailsIsNotAskedForEver
chemin: Pad Live, un pack chargé pendant qu'un « Coup » résonne | test: C18t26PretsTest#aPackLoadedWhileACoupRingsDoesNotStartItsSound
chemin: Pad Live, un pack qui échoue | test: C18t26PadsTest#aPackThatFailsIsSaid
chemin: Pad Live, pack dans un morceau à 3 temps | test: C18t26PackTest#aPacksLoopsLastWholeBarsInThreeBeats
chemin: Pad Live, ▶ du contrôleur | test: C18t26ManetteTest#theControllersPlayLaunchesTheFirstLoopToo
chemin: Pad Live, ■ du contrôleur | test: C18t26ManetteTest#theControllersStopStopsPadsPlayingAlone
chemin: Pad Live, ● du contrôleur, début | test: C18t26ManetteTest#theControllersRecordKeepsTheFirstPerf
chemin: Pad Live, ● du contrôleur, fin | test: C18t26ManetteTest#theControllersEndStopsEverything
chemin: Pad Live, note sous ▶ | test: C18t26EcranTest#playSaysTheRowItStarts
chemin: Pad Live, « ? » de la barre | test: C18t26EcranTest#theHelpSaysTheRowPlayStarts
chemin: Pad Live, bandeau, note de ▶ et échec d'un pack, chaque langue | test: C18t26MotsTest#theWordsOfThisLotAreWholeInTheBand
chemin: Contrôleur, « Apprendre », potards automatiques éteints | test: C18t26FaderTest#aFaderIsLearntWithTheAutomaticKnobsOff

## Preuves

- Rouge puis vert : 558528c2, puis cdef0579 et 03b7f0c6. Rouge joué avant toute correction : 18 rouges dans l'appli, plus C18t26RowTest. C18t26NamesTest a été rejoué après coup sur 558528c2, dans une copie à part : rouge (noms à guillemets), comme C18t26RowTest.
- Écrits après la correction, donc sans rouge joué : C18t26PadsTest#aNameTypedBeforeIsTheOneKept, #aHitGoesThroughHeldToABar, #aMidiPadHeldWhilePadLiveClosesStops, #aPageWhosePackFailsIsNotAskedForEver et C18t26MotsTest. Ce sont des gardes de la correction, pas des preuves du défaut.
- Tests adaptés après la correction : C18t26PadsTest#aPackThatFailsIsSaid lit `vm.padLive.said.value` ; #aNameWipedLetterByLetterStays ouvre le champ par `nameOpen`, comme l'écran.
- Sur cdef0579 : `:project-model:test` en entier, les C18t26, les `CaptureMatrix*` et 141 anciennes classes qui touchent Pad Live ou les contrôleurs : 5 rouges. Trois hérités (plus bas), deux de ma main : F44PlaySaysWhatTest#theBarHelpExplainsPlay et RepPadliveStateTest#aPadIsRenamedInOneUndoStep, réparés dans 03b7f0c6 sans toucher à ces tests. Les `CaptureMatrix*` étaient vertes ; rejouées sur aff739db, pas sur les deux dernières corrections.
- Sur 03b7f0c6 : `:project-model:test` en entier (1947 tests, 1 rouge hérité) ; dans l'appli, les C18t26, les C18t31, tout le paquet `padlive`, F44PlaySaysWhatTest et les classes d'aide, de mots et de potards automatiques : 677 tests, 0 rouge.
- Corrections de la relecture, chacune rouge puis vert : 88042810 puis aff739db (5 rouges), d360b443 puis 5eb4c70d (2 rouges), 29927f5a puis 0cf629ea (3 rouges).
- Sur aff739db : `:project-model:test` en entier, 1947 tests, 1 rouge hérité (`project-model` n'a pas changé depuis) ; dans l'appli, les C18t26, les C18t31, tout `padlive`, les `CaptureMatrix*`, F44PlaySaysWhatTest et les classes d'aide : 1152 tests, 0 rouge.
- Sur 0cf629ea, dernier code du lot : les C18t26 et tout `padlive`, 656 tests, dont 274 sautés (sièges), 0 rouge.
- Sur 0cf629ea : garde-transverse, 48 classes, 757 tests de l'appli, verte ; sa partie langues est rouge, et le script sort donc en 1, pour le seul I18nCatalogTest ci-dessous.
- Rangée avec un groupe, sur le vrai ClipLauncher, un bloc audio glissé après chaque commande : avec deux ordres, jusqu'à 2 s d'écart entre deux pads ; avec un seul, 0. Le pad laissé fuit au pire de 0,0027 pendant un bloc (environ -51 dB). Programme de mesure non commité.
- Sur 0cf629ea : self-test du banc vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Écrans entiers regardés sur aff739db (repos, rangée d'un groupe qui joue, échec d'un pack) : rien de coupé ni de chevauché. La feuille « ? » de la barre n'a pas été regardée en image, seulement ses mots par test.

## Ancien test retiré

`RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` exigeait le défaut que C18T-31 a réparé (reste 1). Retiré sur consigne du chef. Le remplacent C18t31PadLiveCoucheTest#theLineOfBothTakesStaysStandingUp et #theLineDoesNotFlashWhilePlusFolds, verts sur aff739db. `V26PadLivePlaySoundsTest` n'a pas changé.

## Rouges hérités

- `I18nCatalogTest.noTranslationIsLeftUnused` : 13 clés, dont 11 d'autres lots et 2 devenues orphelines ici (plus bas).
- `Oracles1215Test` R5_p_g2_vide et R5_p_g10_vide : annoncés par les consignes, non rejoués sans ce lot.

## Clés orphelines

Dans `I/*/padlive.json`, hors de mes fichiers, à retirer par le chef :

- « ▶ joue la musique du projet et les pads allumés. Touche un pad pour le lancer. »
- « ▶ : lance la musique du projet et les pads allumés, en rythme. ■ arrête tout. »

`RepPadliveMessageTest.kt:146` cite encore la première phrase, que l'appli ne dit plus : à changer en même temps que la clé (hors de mes fichiers).

## Non pris

- V1-181 dans PartySounds.kt, LiveStarter.kt et WizardScreen.kt : hors liste. Les projets déjà enregistrés gardent leurs noms à guillemets.
- C18-live-117 pour le pack « Fête », fait par la bibliothèque de sons : hors liste.

## Non prouvé, restes

- Aucune écoute ni essai sur téléphone ou contrôleur : tests JVM, moteur remplacé.
- C18-live-61 : dans le pire cas de la mesure, le pad laissé par un groupe s'entend à environ -51 dB pendant un bloc.
- C18-live-58, rare : « Coup », « Tenir », « Boucle », « 1 temps », « Annuler » deux fois, « Boucle » donne 1 temps au lieu d'une mesure.
- À faire par le chef : `AppRoot.kt:3304` et `:3491` règlent la longueur des mêmes pads par `rhythmVm::setLiveBeats`. Il faut `rhythmVm.padLive::setBeats`, sinon, pour un « Coup » déjà passé par « Tenir » puis « Boucle » dans Pad Live, « 1 temps » choisi là puis « Tenir » et « Boucle » redonne une mesure. Une boucle ordinaire n'est pas touchée. Hors de ma liste.
- Le branchement de `setBeats` dans PadLiveRoute.kt est lu, pas testé : les tests appellent `padLive.setBeats`.
- C18-live-58 : la longueur retenue vit le temps de la séance, par pad et par fichier de son ; l'appli relancée, « Boucle » redonne une mesure.
- C18-live-49 : seule la dernière page demandée est retenue ; une page quittée avant son tour se remplit quand on y revient.
