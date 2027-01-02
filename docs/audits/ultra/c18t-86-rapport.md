# C18T-86 : rapport (courbes, effets et fin du morceau)

Branche `eq/c18t-86`, partie de `0350298f`, avec les têtes finies de la 35 (`20ff69295`) et de la 47b (`a9e4f1161`), puis l'intégration `d284995ff`. Code `d1548c0407`.
État : douze points tentés, aucun « déjà fait ». 429 et 451 : non pris (détail, consigne du 24/12).

## Phrases d'acceptation et état
| N° | Phrase | État |
|---|---|---|
| 453 | Une courbe « Sur toute la partie » continue là où elle en était quand la partie est coupée ou finit par un fill. | tenté |
| 454 | Quand j'ajoute un fill à la fin d'une partie, les courbes des autres pistes continuent où elles en étaient. | tenté |
| 427 | Avec une batterie de plus de 8 mesures, les courbes du morceau bougent et s'enregistrent d'un bout à l'autre. | tenté |
| 377 | Un morceau avec une piste gelée finit comme la piste vivante : la dernière note s'éteint d'elle-même. ■ à la main coupe toujours tout de suite. | tenté |
| 106 | « Enregistrer » allumé, un réglage rapide ou du synthé que je bouge s'écrit sur sa courbe, ou l'appli dit qu'il ne s'enregistre pas. | tenté |
| 192 | Les fichiers « sans les envois » additionnés redonnent tout le morceau, d'où que viennent la réverbe et l'écho. | tenté |
| 195 | Un volume enregistré au milieu de la chanson ne change rien avant le geste : le début garde son volume. | tenté |
| 247 | Courbe enlevée, vidée ou privée de son dernier point pendant la lecture : on entend aussitôt la valeur que le bouton affiche. | tenté |
| 297 | Passé en Mode simple, bouger un volume n'écrit plus de courbe ; en Mode Pro, l'enregistrement marche comme avant. | tenté ; soupçon S23 confirmé en lisant, laissé (fichiers interdits) |
| 314 | Tempo changé à la main après « Tempo calé sur … » : le bandeau ne peut plus reprendre ce choix. | tenté |
| 321 | « Annuler » après « Créer le fichier MIDI » ne défait que le dernier geste et rend le niveau visé d'avant ce geste. | tenté |
| 420 | Retirer « Filtre (balayage) » enlève aussi le filtre qu'il avait posé ; un filtre mis ou réglé à la main reste. | tenté |

## Rouge puis vert
- 453, 454, 427 : `8a69e6de55` puis `e7b525abf4`. 377 : `303e3e0be8` puis `5b0222431e`, et `72afb16123` puis `552185d1ed`. 106 : `bd0d0c4169` puis `fac88f5518`. 192 : `33e06b2de2` puis `22055f3747`. 195 : `3c6a99d9ee` puis `4701cc8e2e`. 247 : `72a8f919bb` puis `31f4167c3d`. 297 : `98a5d56723` puis `df8603c1af`. 314 : `f022d3e089` puis `42130b9353`. 321 : `ca3838ac07` puis `ebdc90c450`. 420 : `c3a1dd7dcd` puis `a11866d4a1`.
- Trouvés par la première relecture et corrigés : `aacb2413cf` puis `75a6d11fb1` (195, un geste refait juste après « Annuler » ; 420, un balayage retiré pendant « Montre-moi »). Le vert `75a6d11fb1` a été commité avec un test encore rouge, par erreur de ma part : le test annulait la courbe mais pas le volume. `d1548c0407` recale le test, revu rouge sur l'ancien code puis vert.
- Les tests `control…` sont des témoins, verts d'emblée.
- Vus seulement sur le code corrigé, donc pas des preuves de rouge : `aSendCurveThatStaysClosedMakesNoSilentFile`, `theSpaceMacroFeedsTheEchoAboveHalfOnly`, `aCurveDrawnBeforeHoldsUntilTheGesture`, `theSecondGestureLeavesTheFirstOnesValueUntilItself`, `the303sTakeStillWritesItsKnobsInModeSimple`, `aSweepsFilterTunedByHandStays`, `annulerGivesTheCurveAndItsFilterBackTogether`, `twoSweepsEachTakeTheirOwnFilter`.
- De 192 à 420, les commits ont été découpés après coup : l'arbre final a été testé, pas chaque commit intermédiaire.
- Ancien test qui exigeait le défaut 195 : `BenchEngineTest#aKnobMovedWhileTheSongPlaysWritesOnTheSongsBar` attendait `listOf(1)` ; il attend `listOf(0, 1)`, la mesure 0 gardant le volume d'avant.

## Choix
Détail : `docs/decisions/c18t-86.md`.

## Conflits de la fusion de l'intégration (deux fichiers hors de ma liste, venus de mes bases)
- `remix/StemBoardRouter.kt` : la séparation pad live / autre pad de mes bases, avec la phrase de l'intégration.
- `rhythm/KitAndPadSheets.kt` : le `wholeWords` de mes bases, qui contient déjà la règle de C18T-N9.

## Non pris (hors liste), à donner à un autre lot
- **S23**, « Un volume qui suit une courbe me le dit en mode simple, et « Tout à zéro » aussi » : confirmé en lisant, pas joué. Sous le volume, dans `mixer/SimpleMix.kt` (`StripBody`, après le `MixFader` de la ligne 429), et près de `mix_reset` (ligne 252) dès qu'une piste au moins est concernée, le texte déjà traduit de `ControlSpot.kt:49`, mot pour mot : « Une courbe fait bouger ce réglage pendant la lecture. ». `SimpleTrack` ne sait pas aujourd'hui qu'un volume a une courbe : il lui faut un champ, rempli dans `simpleTracks`. Le bouton s'appelle à présent « ↺ Tout remettre à normal ».
- Trait de lecture d'une courbe dans une partie coupée : `AppRoot.kt:4252` et `AutomateSheet.kt:56` comptent encore depuis le début de la partie (lus par `AutomationCard.kt:521` et `EffectsBox.kt:126`). Le son est juste, le trait peut être décalé.
- `StemExports.kt:200` (`hasLiveNoises`) et `Project.automationBefore` (`Automation.kt`) supposent encore qu'une boucle de la longueur de la partie part de 0.

## À savoir
- Lecture lancée directement sur la partie du fill : le moteur ne connaît pas la boucle d'avant, la courbe part de son début.
- 195 : la mesure du geste prend la valeur dès son début (une case par mesure pour la courbe créée par le geste). Geste annulé puis refait dans le même demi-temps, sur une courbe qui avait déjà un point à cette mesure : il est pris pour la suite de l'ancien, sans point d'avant (mineur, laissé).
- 377 : le rendu d'une piste gelée ne garde qu'une seconde de queue (`RvmFreeze.kt`) : un son plus long s'arrête là. Un enregistrement ordinaire à qui il reste 1,25 s ou moins sonne aussi jusqu'au bout.
- 192 : prouvé par la liste des fichiers sortis, pas par une somme du son réel.
- 314 : tempo repris par l'« Annuler » général, le bandeau reste et son bouton le ferme sans rien faire (déjà là avant).
- 420 : après avoir rouvert le projet, ou annulé puis refait un balayage, l'appli ne sait plus que le filtre vient de lui : il reste.
- Aucune capture faite, rien essayé sur un vrai téléphone. Clés orphelines à cause de ce lot : aucune.

## Vérifications
- Moteur, `./scripts/host-tests.sh` en entier sur `85c52a0596` : tout vert. Aucun fichier du moteur n'a changé depuis. Le point 377 est prouvé là (`c18t86_aFrozenTrackRingsOnAfterTheSongLikeTheTrack`, `c18t86_theSongsEndLetsAFrozenTrackRingLive`, témoin `c18t86_control_stopByHandCutsAFrozenTrackAtOnce`), comme la part moteur de 453, 454 et 427.
- `:project-model:test` en entier sur `85c52a0596` : 2422 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (3 traductions orphelines, aucune de ce lot).
- `scripts/bench/garde-transverse.sh` sur `d1548c0407` : partie appli verte, 48 classes, 757 tests ; partie langues rouge sur ce seul même test.
- `scripts/bench/selftest.sh` sur `d1548c0407` : 401 verts, 0 rouge, 168 sautés.
- Tests ciblés de l'appli sur `d1548c0407` : 146 tests, 1 rouge, `CountWordsTest#everyCountHasItsFormsInEveryLanguage` (cité dans la fiche comme hérité ; pas rejoué sur la base).
- `python3 scripts/ci/shards.py policy` : OK.

## Tests
tests: C18t86BandeauxTest, C18t86CourbeFiltreTest, C18t86EnvoisCouchesTest, C18t86EnvoisTest, C18t86GesteLongueBoucleTest, C18t86GestePartieCoupeeTest, C18t86GesteTest, C18t86MidiAnnulerTest, C18t86ModesTest, C18t86MoteurTest, C18t86ReglagesTest, BenchEngineTest, LiveAuditFixesTest, LiveTakeUndoTest, StemNullTest, AuditFideliteTmpTest, RepT17AnnulerRougesTest, AutoTempoJourneyTest, Tour5AppProofTest, AcidLanesTest, C18t23RefaireCourbesTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExportMidi.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFilterSweep.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMacros.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaits.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmReturnStems.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthSound.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTempoSet.kt, app/src/test/java/com/pocketstudio/app/human/BenchEngineTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86BandeauxTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86CourbeFiltreTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86EnvoisCouchesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86EnvoisTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86GesteLongueBoucleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86GestePartieCoupeeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86GesteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86MidiAnnulerTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86ModesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86MoteurTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t86ReglagesTest.kt, engine/host-tests/c18t_86_tests.inc, engine/host-tests/engine_tests.cpp, engine/src/main/cpp/core/AudioTracks.cpp, engine/src/main/cpp/core/AudioTracks.h, engine/src/main/cpp/core/Engine.cpp, engine/src/main/cpp/core/Engine.h, engine/src/main/cpp/core/OfflineRenderer.cpp, project-model/src/main/resources/i18n/ar/c18t_86.json, project-model/src/main/resources/i18n/de/c18t_86.json, project-model/src/main/resources/i18n/en/c18t_86.json, project-model/src/main/resources/i18n/es/c18t_86.json, project-model/src/main/resources/i18n/hi/c18t_86.json, project-model/src/main/resources/i18n/id/c18t_86.json, project-model/src/main/resources/i18n/it/c18t_86.json, project-model/src/main/resources/i18n/ja/c18t_86.json, project-model/src/main/resources/i18n/ko/c18t_86.json, project-model/src/main/resources/i18n/nl/c18t_86.json, project-model/src/main/resources/i18n/pl/c18t_86.json, project-model/src/main/resources/i18n/pt-BR/c18t_86.json, project-model/src/main/resources/i18n/tr/c18t_86.json, project-model/src/main/resources/i18n/zh-CN/c18t_86.json
chemin: Mix, courbe « Sur toute la partie », partie coupée | test: C18t86GestePartieCoupeeTest#aCurveOfThePartsLengthIsWrittenWhereTheCutPartIsHeard
chemin: Mix, courbes des autres pistes pendant un fill | test: C18t86GestePartieCoupeeTest#aCurveOfTheDrumsLoopIsWrittenWhereTheTrackIsDuringTheFill
chemin: Mix, courbe du morceau, batterie de 16 mesures | test: C18t86GesteLongueBoucleTest#aGesturePastTheEighthBarIsWrittenToo
chemin: Mix, réglage rapide pendant « Enregistrer » | test: C18t86ReglagesTest#aQuickKnobTurnedIsRecorded
chemin: Synthé, réglage pendant « Enregistrer » | test: C18t86ReglagesTest#aSynthKnobTurnedIsRecorded
chemin: Synthé, modèle choisi pendant « Enregistrer » | test: C18t86ReglagesTest#aPlaitsModelChosenIsSaidNotToBeRecorded
chemin: Exporter, « Sans les envois », courbe d'envoi | test: C18t86EnvoisTest#theReverbOfASendCurveHasItsFile
chemin: Exporter, « Sans les envois », couche d'un pad | test: C18t86EnvoisCouchesTest#theReverbOfALayerHasItsFile
chemin: Mix, volume enregistré au milieu du morceau | test: C18t86GesteTest#theBarBeforeTheGestureKeepsItsVolume
chemin: Mix, volume refait juste après « Annuler » | test: C18t86GesteTest#aGestureRightAfterOneUndoneKeepsTheStartToo
chemin: Mix, courbe retirée pendant la lecture | test: C18t86MoteurTest#a303KnobComesBackWhenItsCurveIsRemoved
chemin: Mix, dernier point d'une courbe effacé | test: C18t86MoteurTest#aVolumeComesBackWhenTheLastPointOfItsCurveIsErased
chemin: Mix en Mode simple, volume, « Enregistrer » laissé allumé | test: C18t86ModesTest#theModeSimpleDoesNotRecordCurvesItCannotShow
chemin: Bandeau « Tempo calé sur … » | test: C18t86BandeauxTest#aTempoChosenSinceIsNotTakenAwayByTheBanner
chemin: Exporter, « Créer le fichier MIDI » puis « Annuler » | test: C18t86MidiAnnulerTest#undoAfterAMidiFileUndoesTheLastGestureOnly
chemin: Mix, « Filtre (balayage) » retiré | test: C18t86CourbeFiltreTest#theSweepRemovedTakesItsFilterAway
chemin: Mix, balayage retiré pendant « Montre-moi » | test: C18t86CourbeFiltreTest#aSweepRemovedDuringADemoNeverLeavesThePictureInAnnuler
corrige: C18-rythme-453 | gravité: moyen
corrige: C18-rythme-454 | gravité: moyen
corrige: C18-rythme-427 | gravité: moyen
corrige: C18-rythme-377 | gravité: moyen
corrige: C18-rythme-106 | gravité: moyen
corrige: C18-rythme-192 | gravité: moyen
corrige: C18-rythme-195 | gravité: moyen
corrige: C18-rythme-247 | gravité: moyen
corrige: C18-rythme-297 | gravité: moyen
corrige: C18-rythme-314 | gravité: moyen
corrige: C18-rythme-321 | gravité: moyen
corrige: C18-rythme-420 | gravité: moyen

## Mesure du moteur (faite après coup, 2026-12-29, par la discussion du paquet 53)
Le lot n'avait pas mesuré avant de changer `engine/`. La mesure est faite après coup, mais bien sur le moteur d'avant le lot (`a72f2c9eab`), avec les tests du commit rouge `303e3e0be8`, lancés par leur nom exact : six tests rouges, les cinq témoins `control…` verts.
mesure avant: 377, niveau de 50 à 300 ms après la fin du morceau : piste vivante 0,1886, piste gelée 0,0000 ; 453 et 454, mesures 1 à 4 : 0,116 0,114 0,108 0,108 (attendu sous 0,001 à la 4e), témoins 0,000 ; 427, mesures 6 et 13 : boucle de 8 mesures 0,0965 puis 0,0000, boucle de 16 mesures 0,0965 puis 0,0954
