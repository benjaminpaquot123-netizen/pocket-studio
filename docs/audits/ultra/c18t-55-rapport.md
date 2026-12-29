# Lot C18T-55 : audio, partage, pads et mesures du Guide (rapport)

Branche `eq/c18t-55`, base `eq/base-c18t` ddcdae61, partie de `eq/c18t-75` cda66a05, avec `eq/c18t-36` 54c709c7, `eq/c18t-39` 139c323a, `eq/c18t-40` 41b3399d et `eq/c18t-67` d68d5fe8. Rouge c6206823, vert edfc68b4 (Guide) ; rouges 04a6ddf8 et 1e875b24, vert faac7404 (les défauts d'interface) ; vert 56bfafe9 (V1-240, bouton remis sur la ligne du WAV) ; rouge b789961a, vert 9200b299 (Guide, effet posé dans une case libre). Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 11 défauts de la fiche, AIL-11 et les restes de C18T-73 dans `GuideActions.kt`. Déjà faits : aucun.
- Rouge prouvé avant la correction : 9 tests sur 11 côté Guide, puis 1 sur 1 (quatre options du Guide fautives : « grain », « audible », « light », « clear ») ; 21 sur 25 côté appli ; les autres sont des témoins verts.
- Exception à « rouge puis vert » : 56bfafe9 porte son test et sa correction dans le même commit. Le rouge qui l'a demandé est un ancien test, `ShareSheetSnapTest#proLoopAt130…`, rougi par ma première version du bouton.
- Non pris : cocher « Sans limiteur » dans le partage même. `ShareSong.settings` fabrique toujours son fichier avec le limiteur, et il faudrait `ShareSong` et `RhythmViewModel.kt`, hors liste. À la place, le bouton « Sans limiteur › » à côté du WAV ouvre l'export du Mix, déjà réglé.
- Non pris (trouvé par la relecture) : après « Refaire un passage », la nouvelle prise porte l'heure de la prise reprise. `withPassage` (`Takes.kt:157`, hors liste) garde l'ancien nom ; remède probable : y prendre `name = take.name`, en vérifiant `isStill`, qui compare aussi les noms. V1-231 ne tient donc que pour une prise entière refaite.
- Restes ailleurs, hors liste ou non nommés par le tri : des messages « pad N » sans précision (`RhythmViewModel.kt:2374` et `:11412`, `LivePadsCard.kt:145` et `:241`, `WorkshopDock.kt:323`, `StemBoardRouter.kt:294`, `PadPick.kt:53`) ; des durées écrites avec les chiffres du téléphone (`Plurals.kt:19`, `SessionScreen.kt:754`, `TimelineScreen.kt:769`, `PerfShare.kt:341`, `SeparationService.kt:430`, `RemixScreen.kt:1155`).
- Vu en route, hors liste, non touché : `synth/TrackBar.kt:327` a le même défaut que C18-morceau-35 (couleurs muettes pour TalkBack).
- Le document cité par la fiche en 24ba57d03 (RAPPORT-VAGUE-1.md) est introuvable : travail fait d'après les phrases d'acceptation.
- Anciens tests changés, la phrase de V1-213 citée dedans : `LivePadsFullScreenTest#aLongPressChangesTheSoundWithoutPlayingTheLoop` et `#aPadPlaysTouchStopsAllAndAnEmptyPadAsksWhatGoesOnIt`.
- Fusions : c18t-67 a donné 15 conflits (14 fichiers gardés tels que sur la branche, `PlayedMemory.kt` fusionné à trois). Une erreur de ma fusion de c18t-36 avait perdu « Temps %d » dans 13 fichiers `c18t_36.json` ; ces textes ont été repris de 7744fb1d (739ed52f).
- Choix : `docs/decisions/c18t-55.md`.
- Limites : (1) un bouton MIDI retiré par un geste du Guide peut ne pas revenir avec « Ramener » ; (2) les mesures du Guide déjà enregistrées se refont une fois ; (3) une prise renommée sans son heure n'en montre pas.
- Captures regardées en entier : feuille de partage (360 dp à 100 %, 411 dp à 130 %), pistes audio (100 % et 130 %), sampler. Pas regardés : la carte d'export du Mix, les pads du Live, la génération.
- Fin de lot : `:project-model:test` entier sur 9200b299, 1918 tests, 1 rouge, 1 sauté ; tests du lot, partage et gestes du clavier côté appli sur 9200b299, 520 tests, 0 rouge ; garde transverse sur 9200b299, 48 classes de l'appli et 757 tests, 0 rouge, mais sa part « langues » rougit par le seul rouge ci-dessous ; anciens tests ciblés de l'appli sur 6d06a587, 899 tests, 1 rouge (`ShareSheetSnapTest`), réparé en 56bfafe9 et rejoué vert ; self-test vert sur e3281dd4 (401 verts, 0 rouge, 168 sautés).
- Rouge restant : `I18nCatalogTest#noTranslationIsLeftUnused`, 14 clés orphelines : 11 héritées d'autres lots, 3 de celui-ci.
- Clés orphelines du lot (fichiers hors liste, à retirer par le chef) : dans les `rhythm.json` « Pad %d : qu'est-ce que tu mets dessus ? » ; dans les `audio.json` « Enregistrée à %1$d BPM, le morceau est à %2$d BPM : elle ne tombe plus pile sur le temps. » ; dans les `record.json` « Recaler sur le tempo (%d BPM) ».

tests: *C18t55PadNamesTest *C18t55AudioTracksTest *C18t55SamplerButtonsTest *C18t55ShareTest
fichiers: app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt app/src/main/java/com/pocketstudio/app/generate/GenerateScreen.kt app/src/main/java/com/pocketstudio/app/instruments/InstrumentPanel.kt app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt app/src/test/java/com/pocketstudio/app/C18t55PadNamesTest.kt app/src/test/java/com/pocketstudio/app/LivePadsFullScreenTest.kt app/src/test/java/com/pocketstudio/app/audiotracks/C18t55AudioTracksTest.kt app/src/test/java/com/pocketstudio/app/audit/C18t55SamplerButtonsTest.kt app/src/test/java/com/pocketstudio/app/export/C18t55ShareTest.kt docs/decisions/c18t-55.md project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt project-model/src/main/resources/i18n/ar/c18t_55.json project-model/src/main/resources/i18n/de/c18t_36.json project-model/src/main/resources/i18n/de/c18t_55.json project-model/src/main/resources/i18n/en/c18t_36.json project-model/src/main/resources/i18n/en/c18t_55.json project-model/src/main/resources/i18n/es/c18t_36.json project-model/src/main/resources/i18n/es/c18t_55.json project-model/src/main/resources/i18n/hi/c18t_36.json project-model/src/main/resources/i18n/hi/c18t_55.json project-model/src/main/resources/i18n/id/c18t_36.json project-model/src/main/resources/i18n/id/c18t_55.json project-model/src/main/resources/i18n/it/c18t_36.json project-model/src/main/resources/i18n/it/c18t_55.json project-model/src/main/resources/i18n/ja/c18t_36.json project-model/src/main/resources/i18n/ja/c18t_55.json project-model/src/main/resources/i18n/ko/c18t_36.json project-model/src/main/resources/i18n/ko/c18t_55.json project-model/src/main/resources/i18n/nl/c18t_36.json project-model/src/main/resources/i18n/nl/c18t_55.json project-model/src/main/resources/i18n/pl/c18t_36.json project-model/src/main/resources/i18n/pl/c18t_55.json project-model/src/main/resources/i18n/pt-BR/c18t_36.json project-model/src/main/resources/i18n/pt-BR/c18t_55.json project-model/src/main/resources/i18n/tr/c18t_36.json project-model/src/main/resources/i18n/tr/c18t_55.json project-model/src/main/resources/i18n/zh-CN/c18t_36.json project-model/src/main/resources/i18n/zh-CN/c18t_55.json project-model/src/test/kotlin/com/pocketstudio/model/C18t55GuideTest.kt
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_08.json project-model/src/main/resources/i18n/*/c18t_09.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_14.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_20.json project-model/src/main/resources/i18n/*/c18t_36.json project-model/src/main/resources/i18n/*/c18t_39.json project-model/src/main/resources/i18n/*/c18t_48.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Chemins

chemin: Pistes audio, une prise déplacée, « Refaire un passage » | test: C18t55AudioTracksTest#redoingAPassageFollowsAMovedTake
chemin: Pistes audio, une prise enregistrée à un tempo à virgule | test: C18t55AudioTracksTest#theTempoWarningNeverSaysTheSameTempoTwice
chemin: Pistes audio, les couleurs avec TalkBack | test: C18t55AudioTracksTest#everyColourHasAName
chemin: Pistes audio, la liste après une deuxième prise | test: C18t55AudioTracksTest#theListSaysWhichTakeIsNewAndItsTime
chemin: Pistes audio, le nombre de mesures écrit au clavier | test: C18t55AudioTracksTest#aBarIsTypedOnTheKeyboard
chemin: Sampler, les deux boutons dans les 14 langues | test: C18t55SamplerButtonsTest#theSamplerButtonsSayWhereTheSoundComesFrom_everyLanguage
chemin: Partage, format WAV | test: C18t55ShareTest#wavShowsNoLimiterBesideIt
chemin: Partage, écoute « B · sans le master » | test: C18t55ShareTest#listeningWithoutTheMasterIsSaid
chemin: Partage, la durée sur un téléphone en arabe | test: C18t55ShareTest#theShareLengthKeepsTheAppsDigitsOnAnArabicPhone
chemin: Bande de jeu, un pad de Batterie en solo | test: C18t55PadNamesTest#aSoloedPadSaysWhichPad
chemin: Atelier, un morceau posé sur un pad | test: C18t55PadNamesTest#aWorkshopPieceSaysWhichPad
chemin: Instruments, la puce du moteur | test: C18t55PadNamesTest#theEngineChipUsesTheCataloguesName

AIL-11 et C18T-73 sont prouvés dans `:project-model:test`, classe C18t55GuideTest, comme la ligne du Guide pour C18-langues-29.

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-morceau-19 | gravité: moyen
corrige: C18-langues-02 | gravité: moyen
corrige: C18-morceau-35 | gravité: mineur
corrige: C18-morceau-22 | gravité: mineur
corrige: V1-231 | gravité: mineur
corrige: V1-205 | gravité: mineur
corrige: V1-240 | gravité: mineur
corrige: V1-143 | gravité: mineur
corrige: V1-213 | gravité: mineur
corrige: C18-langues-27 | gravité: mineur
corrige: C18-langues-29 | gravité: mineur
