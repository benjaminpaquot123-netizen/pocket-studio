# Rapport du lot C18T-05 (correcteur) : la prise gardée et ses fichiers

Branche `eq/c18t-05`, partie de `eq/base-c18t` `ddcdae611`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge avant : 22 tests d'appli, 19 rouges et 3 témoins verts ; 4 tests du modèle, 3 rouges et 1 témoin vert. Aucun défaut « déjà fait ».

tests: C18t05TakeTest C18t05PerfTest C18t05ArmedWordsTest C18t05CoupsTest C18t05FullPhoneSheetTest

fichiers: app/src/main/java/com/pocketstudio/app/audio/PadBounce.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt app/src/test/java/com/pocketstudio/app/C18t05CoupsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t05ArmedWordsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t05FullPhoneSheetTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t05PerfTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t05TakeTest.kt docs/audits/ultra/c18t-05-rapport.md docs/audits/ultra/c18t-05-relecture.md docs/decisions/c18t-05.md project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t05TakeRecordTest.kt project-model/src/main/resources/i18n/*/c18t_05.json
(Les autres zones de textes, vides, et `I18n.kt` venaient du commit de déclaration des zones ; l'intégration les tient déjà, le lot n'écrit que `c18t_05.json`.)

corrige: C18-live-75 | gravité: grave | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-77 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-78 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-76 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: V1-098 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-81 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-88 | gravité: moyen | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-85 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: V1-229 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-84 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-86 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-121 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-83 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)
corrige: C18-live-82 | gravité: mineur | rejeu impossible : aucun rejeu du banc joué dans ce lot, preuve par test Robolectric rouge puis vert (lignes « chemin: »)

chemin: Pad Live, feuille « Ta prise », téléphone plein (pad) | test: C18t05TakeTest#aFullPhoneDoesNotLoseTheTake
chemin: Pad Live, feuille « Ta prise », téléphone plein (brique) | test: C18t05TakeTest#aFullPhoneDoesNotLoseTheTakePutInABrick
chemin: Pad Live, feuille « Ta prise », le mot écrit dedans | test: C18t05FullPhoneSheetTest#aFullPhoneIsSaidInTheSheetOfTheTake
chemin: Pad Live, prise, tempo changé | test: C18t05TakeTest#aTempoChangedDuringTheTakeDoesNotMiscountIt
chemin: Pad Live, prise, tempo changé au milieu | test: C18t05TakeTest#aTempoChangedHalfwayStillGivesFourBars
chemin: Pad Live, prise, tempo monté | test: C18t05TakeTest#aFasterTempoEndsTheTakeAtItsLastBar
chemin: Pad Live, prise arrêtée par la minute pleine | test: C18t05TakeTest#aTakeEndedByTheFullMinuteKeepsWholeBarsOnly
chemin: Pad Live, prise à 5 temps sur un pad | test: C18t05TakeTest#aLongTakeInFiveKeepsAllItsBars
chemin: Pad Live, prise, limite annoncée | test: C18t05TakeTest#theLimitIsSaidBeforeTheTakeStops
chemin: Pad Live, prise à 5 temps, limite annoncée | test: C18t05TakeTest#theLimitSaidInFiveIsWhatAPadHolds
chemin: Pad Live, deux prises dans des briques | test: C18t05TakeTest#twoTakesInBricksHaveTwoNames
chemin: Pad Live, bouton de la prise armé | test: C18t05ArmedWordsTest#armedItSaysToTouchAPad
chemin: Partager ma perf, pistes séparées, son manquant | test: C18t05PerfTest#theMissingPadIsSaidAndTheOthersAreReady
chemin: Partager ma perf, le pad manquant nommé | test: C18t05PerfTest#aPadWithoutItsSoundIsNamed
chemin: Partager ma perf, coup retapé | test: C18t05CoupsTest#aLongHitTappedAgainStartsOverInTheTake
chemin: Partager ma perf, piste supprimée | test: C18t05PerfTest#aTakeWhoseTrackIsGoneIsNotSharedOnceAnotherSoundTakesItsNumber
chemin: Partager ma perf, son remplacé | test: C18t05PerfTest#aTakeWhoseSoundWasReplacedIsNotShared
chemin: Partager ma perf, nom de fichier en hindi | test: C18t05PerfTest#aHindiNameStaysWholeInTheFileName
chemin: Partager ma perf, nom long | test: C18t05PerfTest#aLongNameIsNeverCutInsideALetter
chemin: Partager ma perf, gauche et droite | test: C18t05PerfTest#theStemsKeepTheSideOfTheStrip
chemin: Partager ma perf, nouvelle perf | test: C18t05PerfTest#aNewPerfDoesNotShowTheFilesOfTheOld
chemin: Partager ma perf, téléphone plein | test: C18t05PerfTest#aFullPhoneIsSaidInWords
chemin: Pad Live, feuille « Ta prise », huit pistes audio prises | test: C18t05TakeTest#noTrackLeftIsSaidAsItIs
chemin: Pad Live, prise armée puis tempo monté | test: C18t05TakeTest#aTempoRaisedWhileArmedEndsTheTakeAtItsLastBar
chemin: Pad Live, prise armée puis tempo baissé | test: C18t05TakeTest#theLimitIsSaidWhenTheTempoIsLoweredWhileArmed

Test du modèle, à part : `C18t05TakeRecordTest` (sons gardés avec la prise, prise oubliée avec sa piste).

## Non pris

Les 14 défauts sont tentés. Restent, hors des fichiers permis :
- C18-live-78, dans une brique seulement (défaut ancien, gêne, à ouvrir à part) : une brique ne boucle que sur 1, 2, 4, 8, 16… mesures (`RhythmViewModel.kt` `placeInCell`, `LiveCells.kt` `loopBars`). 3 mesures y tournent sur 4 et 15 sur 16, avec un silence ; 5 y tournent sur 4 et 9 à 11 sur 8 : la fin ne s'entend pas. Vu dans le code, pas à l'écoute. Sur un pad, la boucle est sans trou.
- Détail : si une autre prise est armée dans l'instant où l'écriture échoue, la première est perdue ; l'appli dit « Le fichier n'a pas pu être créé. »

## Clés orphelines

« Prêt : ça part à la mesure » dans `padlive.json` (14 langues), hors liste : à retirer par le chef. Elle fait grandir d'une ligne le rouge hérité `I18nCatalogTest.noTranslationIsLeftUnused`.

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : rouge hérité, plus la clé ci-dessus.
- `Tour8KeyboardBigFontTest#phone360At200` : rouge hérité (lot C18T-10).
- `garde-transverse.sh`, au code final : ces deux rouges seulement. `:project-model:test` en entier : 1708 tests, le premier rouge ci-dessus seulement.
- Première relecture (ae39d423a) : 1 grave et 2 gênes, corrigés ensuite, chacun par un test rouge puis vert ; relecture finale par un autre relecteur.
- Détails connus, laissés : l'annonce peut dire une mesure de moins entre 59,1 et 59,9 BPM ; elle n'est dite qu'une fois, même si le tempo change après ; `aFullPhoneIsSaidInWords` ne prouve que la phrase générale, pas « L'appareil est plein ».
- Capture regardée en entier : feuille « Ta prise » avec le mot du téléphone plein.
- Self-test du banc : vert (391 verts, 0 rouge, 168 sautés).
