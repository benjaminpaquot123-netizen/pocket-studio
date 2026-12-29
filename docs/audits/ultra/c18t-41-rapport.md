# Rapport du lot C18T-41 (correcteur, 2026-12-25)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-41`, partie de `0350298f`, avec les têtes finies 35 (`20ff69295e`) et 47B (`a9e4f11618`), puis l'intégration `d284995ff0` (fusion `26cea8a4f3`, deux conflits). Choix : `docs/decisions/c18t-41.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-live-18, C18-live-17 | gêne | tenté | C18t41LiveGridTest#aColumnStopAfterStopAllStillStopsEverything ; #scrollingAfterStopAllStillStopsEverything |
| C18-live-72 | gêne | tenté | C18t41LiveCutTest#cutEverythingAlsoCutsTheRiserWhenPadsPlayAlone |
| C18-live-21 | gêne | tenté | C18t41LiveMoveTest#aBrickMovedWhilePlayingStaysLitAtItsNewPlace ; #aBrickMovedWhileWaitingWaitsAtItsNewPlace |
| C18-live-25 | gêne | tenté | C18t41LiveSoloTest#aColumnSilencedByASoloInMixIsShownMuted ; #theSpeakerOfAColumnSilencedByASoloGivesItBack |
| C18-live-12 | gêne | tenté | C18t41LiveResetTest#resetWhileAnEffectWaitsWritesNothing |
| C18-live-100 | gêne | tenté | C18t41LiveRemoveLastTest#theLastBrickTakenOutWhilePlayingLeavesTheNextOneHeard |
| C18-live-132 | gêne | tenté | C18t41LiveScrollTest#twoFingersTheFirstSlidingFirstLaunchesNothing ; #onThePageTwoFingersScrollingLaunchNothing |
| V1-108 | gêne | tenté | C18t41RemovePartTest#removingThePartShownShowsItsNeighbourAndNamesIt ; #removingTheLastPartShowsTheOneBefore ; #removingAPartWhoseBrickPlaysElsewhereKeepsItShown |
| V1-112 | gêne | tenté | C18t41LiveTakeTest#stopAllDuringATakeCutsTheMusicAndTheTakeGoesOn ; #stopAllDuringATakeCutsThePadsAndTheEffectsToo |
| AIL-13 | gêne | en partie | C18t41PartCopyTest#aPartAddedAsACopyKeepsTheVoiceOnce ; C18t41VoiceCopyTest (project-model, donc absente de la ligne « tests ») |
| V1-096 | gêne | bloqué | essai mesuré puis retiré, voir plus bas |
| C18-live-22 | gêne | déjà fait | C18t41LiveRemoveTest |
| C18-morceau-31 | gêne | déjà fait | C18t41SongLoopTest |

Phrases d'acceptation :
- C18-live-18, C18-live-17 : « Quand j'ai tout arrêté, faire défiler la grille n'empêche pas la lecture de s'arrêter. »
- C18-live-72 : « Tout couper » coupe tout, la « Montée » aussi, même sans lecture.
- C18-live-21 : « Une brique déplacée pendant qu'elle joue ou qu'elle attend est allumée, ou marquée en attente, à sa nouvelle place dans le Live. »
- C18-live-25 : « Une colonne que le Mix fait taire se montre coupée, « Solo » compris. »
- C18-live-12 : « Un effet annulé avant de partir ne laisse rien dans ma prise. »
- C18-live-100 : « Quand je supprime la partie vide qui joue, la partie montrée ensuite est celle que j'entends et que je modifie. »
- C18-live-132 : « Quand tous les doigts posés sur la grille ont glissé, ce qui attend est ce qui attendait avant eux ; ce qui est déjà parti reste. »
- V1-108 : « Je supprime une partie : la partie voisine s'affiche, et un message dit laquelle a été retirée. »
- V1-112 : « Pendant une prise, je touche « ■ Tout » : la musique se coupe et l'enregistrement continue, comme le bandeau le conseille. »
- AIL-13 : « Je duplique une brique où j'ai enregistré ma voix : la copie a la voix. »
- V1-096 : « Enregistrement prêt, je touche « Notes » : rien ne part ; il démarre seulement quand je lance une case. »
- C18-morceau-31 : « La boucle reste sur la partie que j'ai choisie quand j'en retire, copie ou ajoute une autre. »

tests: C18t41LiveResetTest, C18t41RemovePartTest, C18t41LiveGridTest, C18t41LiveMoveTest, C18t41LiveRemoveLastTest, C18t41LiveRemoveTest, C18t41LiveScrollTest, C18t41LiveSoloTest, C18t41LiveTakeTest, C18t41SongLoopTest, C18t41LiveCutTest, C18t41PartCopyTest

fichiers: app/src/main/java/com/pocketstudio/app/live/LivePress.kt, app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHistoryPlayback.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveGrid.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveLaunch.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveMute.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveReset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSceneFollow.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/test/java/com/pocketstudio/app/C18t41LiveResetTest.kt, app/src/test/java/com/pocketstudio/app/C18t41PartCopyTest.kt, app/src/test/java/com/pocketstudio/app/C18t41RemovePartTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveGridTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveMoveTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveRemoveLastTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveRemoveTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveScrollTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveSoloTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t41LiveTakeTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t41SongLoopTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t41LiveCutTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/resources/i18n/ar/c18t_41.json, project-model/src/main/resources/i18n/de/c18t_41.json, project-model/src/main/resources/i18n/en/c18t_41.json, project-model/src/main/resources/i18n/es/c18t_41.json, project-model/src/main/resources/i18n/hi/c18t_41.json, project-model/src/main/resources/i18n/id/c18t_41.json, project-model/src/main/resources/i18n/it/c18t_41.json, project-model/src/main/resources/i18n/ja/c18t_41.json, project-model/src/main/resources/i18n/ko/c18t_41.json, project-model/src/main/resources/i18n/nl/c18t_41.json, project-model/src/main/resources/i18n/pl/c18t_41.json, project-model/src/main/resources/i18n/pt-BR/c18t_41.json, project-model/src/main/resources/i18n/tr/c18t_41.json, project-model/src/main/resources/i18n/zh-CN/c18t_41.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t41VoiceCopyTest.kt

mesure avant: chaque test nommé dans un commit « rouge: » de la branche était rouge sur ce commit, avant sa correction.

mesure après: sur `b45cba3d4f`, `*C18t41*` tout vert (application et project-model).

chemin: Live, « ■ Tout » puis un arrêt de colonne | test: C18t41LiveGridTest#aColumnStopAfterStopAllStillStopsEverything
chemin: Live, « ■ Tout » puis la grille qui défile | test: C18t41LiveGridTest#scrollingAfterStopAllStillStopsEverything
chemin: Pad Live, « Tout couper » sans lecture | test: C18t41LiveCutTest#cutEverythingAlsoCutsTheRiserWhenPadsPlayAlone
chemin: Live, brique déplacée pendant qu'elle joue | test: C18t41LiveMoveTest#aBrickMovedWhilePlayingStaysLitAtItsNewPlace
chemin: Live, brique déplacée pendant qu'elle attend | test: C18t41LiveMoveTest#aBrickMovedWhileWaitingWaitsAtItsNewPlace
chemin: Live, colonne coupée par un « Solo » du Mix | test: C18t41LiveSoloTest#aColumnSilencedByASoloInMixIsShownMuted
chemin: Live, effet annulé avant de partir, pendant une prise | test: C18t41LiveResetTest#resetWhileAnEffectWaitsWritesNothing
chemin: Live, partie vide supprimée pendant qu'elle joue | test: C18t41LiveRemoveLastTest#theLastBrickTakenOutWhilePlayingLeavesTheNextOneHeard
chemin: Live, grille défilée à deux doigts | test: C18t41LiveScrollTest#onThePageTwoFingersScrollingLaunchNothing
chemin: Morceau, partie montrée retirée | test: C18t41RemovePartTest#removingThePartShownShowsItsNeighbourAndNamesIt
chemin: Morceau, partie retirée dont la brique joue ailleurs | test: C18t41RemovePartTest#removingAPartWhoseBrickPlaysElsewhereKeepsItShown
chemin: Morceau, partie ajoutée en copie d'une brique avec une voix | test: C18t41PartCopyTest#aPartAddedAsACopyKeepsTheVoiceOnce
chemin: Live, « ■ Tout » pendant une prise, pads et effets tenus | test: C18t41LiveTakeTest#stopAllDuringATakeCutsThePadsAndTheEffectsToo
chemin: Live, « ■ Tout » pendant une prise | test: C18t41LiveTakeTest#stopAllDuringATakeCutsTheMusicAndTheTakeGoesOn

corrige: C18-live-17 | gravité: moyen
corrige: C18-live-18 | gravité: moyen
corrige: C18-live-72 | gravité: moyen
corrige: C18-live-21 | gravité: moyen
corrige: C18-live-25 | gravité: moyen
corrige: C18-live-12 | gravité: moyen
corrige: C18-live-100 | gravité: moyen
corrige: C18-live-132 | gravité: moyen
corrige: V1-108 | gravité: moyen
corrige: V1-112 | gravité: moyen

(« moyen » est, sur ces lignes, l'échelle de l'outil pour « gêne ».)

## AIL-13, le reste, mot pour mot
Fait : une partie du morceau ajoutée en copie garde la voix. Pas fait : « Dupliquer » une brique, le geste même de la phrase, car son code est dans `rhythm/RvmScenes.kt`, interdit au lot. Lignes voulues, ni compilées ni essayées :
- l'import `com.pocketstudio.model.copySceneTo` devient `com.pocketstudio.model.copySceneWithVoicesTo` ;
- aux deux appels de ce fichier, `copySceneTo(target)` devient `copySceneWithVoicesTo(target)` ;
- pour que la voix s'entende aussitôt en lecture, dans `duplicateSceneBody`, entre l'édition et `selectScene(target)` :
```kotlin
    pushMixer(); pushAudio()
```
L'envoi de la voix au moteur par `newSongPartBody` n'a pas de test : le moteur n'existe pas dans les tests de l'appli.
Quand les 8 pistes audio sont prises, la copie se fait sans la voix, et rien ne le dit à l'écran.

## Trouvé par une première relecture (sur `e7a561d727`), puis réparé
Trois graves, tous créés par ce lot, chacun avec son test rouge puis vert :
- la voix jouait deux fois dans « Variation », « Break » et « Fin », et une voix muette redevenait audible ;
- des pistes audio se créaient sans demande (énergie d'une partie, « Couplet », parties d'un morceau) ;
- V1-112 : pendant une prise, « ■ Tout » laissait sonner un pad en boucle, la « Montée » ou un effet tenu.
Et une gêne : retirer une des parties d'une brique qui joue ailleurs changeait la brique montrée.
Le commit vert de la voix change l'appel dans `duplicated()` de `C18t41VoiceCopyTest` (`copySceneTo` devient `copySceneWithVoicesTo`) : ce test, neuf dans ce lot, prouve la fonction, pas le bouton « Dupliquer ».
Laissé, jugé faible : C18-live-100, une colonne qui attendait la brique retirée est relancée vers la brique montrée.

## Laissé après la relecture neuve (gênes et détails)
- V1-112, prise seulement armée : « ■ Tout » coupe la musique, la prise reste armée et part à sa ligne, sur du silence. Avant, l'arrêt de la lecture annulait cette prise. Voulu, sans test.
- V1-108 : si une brique jouait seule, hors du morceau, l'écran reste sur la brique retirée. Lu dans le code, pas réparé.
- V1-108 : sans test pour « Suivre » éteint en lecture, ni pour le silence du message pendant une prise.
- C18-live-100, C18-live-21 et C18-live-72 : les tests prouvent l'état et les commandes de l'appli, pas ce que fait le moteur.

V1-112, ce que la preuve couvre : les commandes que l'appli envoie et l'état affiché, pas le son.

## V1-096, bloqué
L'essai laissait passer la ligne de départ tant que rien n'était lancé (ni brique, ni pad, ni ▶). Mesuré sur 39 classes, avant la fusion de l'intégration : 72 tests verts, 95 rouges, presque tous hors de la liste du lot (C18t05, C18t20 à 23, C18t50, C18t80, C18t81, LiveVmTest, LiveFxVmTest, RecordWithoutFear, PadLiveExport…). Ils arment une prise en lecture et enregistrent sans rien lancer. WeekInTheLifeTest et GestureBudgetTest n'ont pas été joués. Il faut trancher : la prise attend un lancement (et ces tests changent), ou elle part à la barre (et la phrase « part au prochain lancement » change). L'essai et ses deux tests ne sont pas dans la branche. Le cœur, dans la branche « Armed » de `tickPerformanceBody` (`RvmPerformance.kt`), juste après `val marked` :
```kotlin
            if (marked && step >= t.start && !launchedOnStart(t)) {
                waitNextLaunchLine(t, step)
                _take.value = ui.copy(start = t.start, stepsLeft = (t.start - step).coerceAtLeast(0))
                return
            }
```
avec `launchedOnStart(t)` = `t.start == 0 || t.launchCount > 0 || performancePadTaps.isNotEmpty() || t.initial.slots.any { it.start == t.start && it.playing >= 0 }`, et `waitNextLaunchLine` qui marque la ligne de lancement suivante (`NativeEngine.markSong`, puis `t.startsAt(nextLaunchStep(step + 1, q))`).

## Textes neufs
Une phrase, « Partie retirée : %s », traduite dans les 14 `c18t_41.json`. Traductions non relues par des locuteurs. Aucun texte retiré, aucune clé orpheline créée.

## Anciens tests changés
Aucun.

## Non pris (détail, consigne du 24/12)
C18-live-114, V1-221.

## Vérifications
- `*C18t41*` et 76 classes voisines (celles qui nomment les fonctions changées) sur `b45cba3d4f` : 444 verts, 1 rouge : `C18t20LivePriseTest#aShorterSoundPutOnALoopPlayingIsInTheTakeAtOnce`, instable nommé dans la fiche ; rejouée seule, sa classe est verte (6 tests).
- `:project-model:test` entier sur `b45cba3d4f` : 2 427 verts, 1 rouge hérité, nommé dans la fiche : `I18nCatalogTest#noTranslationIsLeftUnused` (3 phrases, aucune du lot).
- Garde transverse sur `b45cba3d4f` : ses 48 classes, 730 verts, aucun rouge. Jouées en deux moitiés par un lanceur à moi, pas par `garde-transverse.sh` lui-même.
- Captures regardées en entier, pas commitées, en Pro et au téléphone (411 × 891) seulement : Live avec un « Solo » dans le Mix, Morceau après une partie retirée. Rien à redire. Prises avant les dernières corrections, qui ne changent aucun dessin d'écran.
- Self-test du banc : `scripts/bench/selftest.sh` sur `b45cba3d4f` (dernier commit de code) : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés. Son « juge du chantier » liste 1 286 écarts, sans le rendre rouge ; non triés par ce lot.

## Ce qui n'est pas vert
- V1-096 bloqué ; AIL-13 en partie.
- Un rouge hérité et un test instable, ci-dessus.
- Captures en Simple, en tablette et CaptureMatrix* : pas jouées.
- Rien écouté, rien essayé sur un téléphone.
