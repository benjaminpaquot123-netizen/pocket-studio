# Lot C18T-75 : panneau du son, « Modul. », Acid 303 (rapport)

Branche `eq/c18t-75`, partie de la tête finie de `eq/c18t-48`. Rouge e0247e180, vert ab77bd367 ; après une première relecture neuve : rouge c2e483090, vert 8ca9ad550. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 8 défauts de la fiche. Déjà fait : AIL-48 (`C18t75ArpLengthTest` vert d'emblée : 0,59 se lit « 59 % »). Non pris : aucun.
- C18-rythme-179 se prouve dans `project-model` : `C18t75AcidLengthTest`, 7 tests (3/4, 5/4, une mesure et demie, toutes les mesures).
- Rouge prouvé avant correction : 11 tests sur 23 dans l'appli, 2 sur 4 dans le modèle ; puis 3 sur 4 pour la suite de la relecture (le 4e est un témoin).
- Première relecture neuve (ab77bd367) : 0 bloquant, 0 grave, 1 moyen, réparé : en Mode simple, la vue « Notes » ne montrait pas l'arpège resté allumé, alors que ses touches le jouent.
- Aucun texte ajouté, aucune clé orpheline du lot.
- Choix et retours arrière : `docs/decisions/c18t-75.md`.
- Limites, mineures, non réparées : (1) le dossier de la liste des sons de l'Acid oublié si l'on quitte l'écran et que l'on y revient ; (2) le temps de glisse gardé ne porte pas le nom du projet : même son sur la même piste d'un autre projet, il pourrait revenir (déduit du code) ; (3) sample choisi mais pas encore chargé ou introuvable : « Modul. » est caché alors que le synthé de repli joue.
- Captures regardées en entier, non commitées : Mode simple debout, couché, grandes lettres avec « Sustain » et « Arpège » allumés ; 808 en Pro debout et couché ; « Notes » en Mode simple sur téléphone, couché et tablette.
- Fin de lot : anciens tests des fichiers touchés, 635 tests, 0 rouge, 274 sautés (ab77bd367) ; paquet `synth` et tests du lot, 295 tests, 0 rouge, 5 sautés ; garde transverse côté appli, 757 tests, 0 rouge (61e1921ff) ; `:project-model:test` entier, 1867 tests, 1 rouge, 1 sauté (ab77bd367, modèle inchangé depuis) ; self-test vert (401 verts, 0 rouge, 168 sautés, 61e1921ff).
- Seconde relecture neuve (61e1921ff) : 0 bloquant, 0 grave, 4 mineurs, dans `c18t-75-relecture.md`.
- Rouge restant, hérité : `I18nCatalogTest`, 10 clés orphelines d'autres lots (home, model, record, padlive, ultra1_export, ultra2z5).

tests: *C18t75AcidFolderTest *C18t75GlideTest *C18t75InstrumentPanelTest *C18t75ArpLengthTest *C18t75HiddenPlaySwitchTest *C18t75NotesPlaySwitchTest *C18t75SilentModulationTest
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/instruments/InstrumentPanel.kt app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt app/src/main/java/com/pocketstudio/app/synth/PlayPanel.kt app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt app/src/test/java/com/pocketstudio/app/acid/C18t75AcidFolderTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t75GlideTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t75InstrumentPanelTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t75ArpLengthTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t75HiddenPlaySwitchTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t75NotesPlaySwitchTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t75SilentModulationTest.kt docs/decisions/c18t-75.md project-model/src/main/kotlin/com/pocketstudio/model/Acid.kt project-model/src/main/kotlin/com/pocketstudio/model/WizardAcid.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t75AcidLengthTest.kt docs/audits/ultra/c18t-75-rapport.md

## Chemins

chemin: Instrument, « Instruments réels » depuis une banque | test: C18t75InstrumentPanelTest#realInstrumentsAreShownFromATrackPlayingABank
chemin: Instrument, une seule source allumée, retour aux banques | test: C18t75InstrumentPanelTest#oneSourceIsMarkedAndTheBanksComeBack
chemin: Instrument, autre piste, sa source | test: C18t75InstrumentPanelTest#anotherTracksOwnSourceIsShown
chemin: Instrument, autre piste du même moteur, sa source | test: C18t75InstrumentPanelTest#anotherTrackOnTheSameEngineShowsItsOwnSource
chemin: Instrument, autre piste, famille de son instrument | test: C18t75InstrumentPanelTest#theListShowsTheInstrumentOfTheTrackShown
chemin: Instrument, choisir un instrument garde la liste ouverte | test: C18t75InstrumentPanelTest#choosingAnInstrumentKeepsTheListOpen
chemin: Son 808, glisse éteinte puis rallumée | test: C18t75GlideTest#theGlideTimeComesBackWithTheGlide
chemin: Son 808, glisse, autre piste ou autre son | test: C18t75GlideTest#theTimeNeverGoesToAnotherTrackNorSound
chemin: Acid 303, potard tourné, dossier des sons | test: C18t75AcidFolderTest#turningAnAcidKnobLeavesTheFolderOpen
chemin: Acid 303, potard tourné, place sous le doigt | test: C18t75AcidFolderTest#turningAnAcidKnobLeavesTheKnobsUnderTheFinger
chemin: Clavier, piste jouée par un sample, « Modul. » | test: C18t75SilentModulationTest#aTrackPlayedByASoundFileOffersNoSilentModulation
chemin: Clavier, piste jouée par la 808, « Modul. » | test: C18t75SilentModulationTest#aTrackPlayedByThe808OffersNoSilentModulation
chemin: Clavier, piste jouée par une banque, « Modul. » | test: C18t75SilentModulationTest#aTrackPlayedByABankOffersNoSilentModulation
chemin: Clavier, piste jouée par un vrai instrument, « Modul. » | test: C18t75SilentModulationTest#aTrackPlayedByARealInstrumentOffersNoSilentModulation
chemin: Clavier couché, la 808, « Modul. » | test: C18t75SilentModulationTest#lyingDownThe808OffersNoSilentModulation
chemin: Clavier, couche de synthé muette, « Modul. » | test: C18t75SilentModulationTest#aMutedSynthLayerDoesNot
chemin: Clavier en Mode simple, « Arpège » resté allumé | test: C18t75HiddenPlaySwitchTest#theArpeggiatorOnCanBeTurnedOffInSimple
chemin: Clavier en Mode simple, couché, « Arpège » resté allumé | test: C18t75HiddenPlaySwitchTest#theArpeggiatorOnCanBeTurnedOffInSimpleLyingDown
chemin: Clavier en Mode simple, grandes lettres, « Arpège » resté allumé | test: C18t75HiddenPlaySwitchTest#theArpeggiatorOnCanBeTurnedOffInSimpleWithBigLetters
chemin: Clavier en Mode simple, « Sustain » resté allumé | test: C18t75HiddenPlaySwitchTest#sustainOnCanBeTurnedOffInSimple
chemin: Clavier en Mode simple, un toucher éteint | test: C18t75HiddenPlaySwitchTest#oneTouchTurnsBothOff
chemin: Notes en Mode simple, « Arpège » et « Sustain » restés allumés | test: C18t75NotesPlaySwitchTest#bothGoOffFromTheNotes
chemin: Notes en Mode simple, couché | test: C18t75NotesPlaySwitchTest#bothGoOffFromTheNotesLyingDown
chemin: Notes en Mode simple, tablette | test: C18t75NotesPlaySwitchTest#bothGoOffFromTheNotesOnATablet
chemin: Clavier, durée de note de l'arpège | test: C18t75ArpLengthTest#fiftyNinePercentIsNotCalledFiftyEight

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-rythme-53 | gravité: moyen
corrige: C18-rythme-54 | gravité: moyen
corrige: C18-rythme-179 | gravité: moyen
corrige: C18-rythme-345 | gravité: moyen
corrige: C18-rythme-381 | gravité: moyen
corrige: C18-rythme-426 | gravité: moyen
corrige: C18-rythme-218 | gravité: mineur
corrige: C18-rythme-229 | gravité: mineur
