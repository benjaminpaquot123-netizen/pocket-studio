# Rapport du lot C18T-81 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-81`, partie d'`eq/c18t-78` (`143d92790`), têtes de 26, 27, 34, 37, 53 et 72 fusionnées.
Rouges `6e5fac7a`, `c986227f`, `86861ad1`, `3a8d13ad`, vert `dab2f9f0`. Après la première relecture : rouge `171fef41`, vert `9ef701a7`. Intégration `2eeb2d65` fusionnée en `55c01105` (textes seulement).
Choix : `docs/decisions/c18t-81.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-220 | grave | tenté | C18t81PistesSepareesTest#theVoicesFileHasItsSoundWhenAnotherTakeIsChosenMeanwhile |
| C18-rythme-465 | grave | tenté | C18t81PendantLeRenduTest#theTracksFileHasItsInstrumentWhenAnotherIsChosenMeanwhile |
| C18-rythme-46 | gêne | tenté | C18t81AudioTest#aMidiFileOnAFrozenTrackIsRefusedLikeTheOtherTools |
| C18-rythme-49 | gêne | tenté | C18t81AudioTest#notesFromAudioOnAFrozenTrackAreRefusedAtOnce |
| C18-rythme-221 | gêne | tenté | C18t81PistesSepareesTest#aCancelledExportLeavesNothingInMyFiles |
| C18-rythme-284 | gêne | tenté | C18t81RaisonTest#aTakeThatLosesItsPadsAndASettingSaysBoth ; #theLossOfASettingIsNotReplacedByThePadsBeingKept |
| C18-rythme-464 | gêne | tenté | C18t81VolumeViseTest#aSongAimedAtStreamingDoesNotStartWithTheGainOfAuto |
| C18-rythme-466 | gêne | tenté | C18t81PendantLeRenduTest#aNewTrackIsNotFrozenInPlaceOfTheDeletedOne |
| C18-rythme-84 | détail | tenté | C18t81ExportTest#theMidiFileOfASongNamedMorceauSaysItOnce |
| C18-rythme-226 | détail | tenté | C18t81AccordsEssayesTest#aSoundWhoseTrackIsGoneIsNotPlacedOnAnotherTrack ; #aSoundForTheKeysWhoseTrackIsGoneIsNotPutOnAnotherTrack |
| C18-rythme-298 | détail | tenté | C18t81ModesTest#aNewSoundOnAFrozenTrackIsRefusedAndSaid ; #everyWayToANewSoundIsRefusedOnAFrozenTrack |
| C18-rythme-42 | détail | tenté | C18t81AudioTest#aTakeCancelledWhileTheMicrophoneOpensClosesIt |
| C18-rythme-216 | détail | déjà fait | C18t81CalculTest#aRedoneBarIsNeverLostWhenTheTrackIsEmptied |
| C18-rythme-223 | détail | tenté | C18t81FermeTest#aTakeUndoneStaysUndoneAfterAFullPhone |
| C18-rythme-468 | détail | tenté | C18t81PriseGardeeTest#aFullTakeWithNothingOnItIsNotSaidKept |

Phrases d'acceptation :
- C18-rythme-220 : « Je change de prise pendant que mes fichiers se font : le fichier de la voix a bien la voix du moment où j'ai lancé l'export. »
- C18-rythme-465 : « Quand je change un instrument pendant l'export, chaque fichier garde le son que la piste avait au départ. »
- C18-rythme-46 : « Première piste gelée, j'importe un MIDI : l'appli refuse, dit de dégeler, et mes notes n'ont pas changé. »
- C18-rythme-49 : « Piste gelée, « Notes depuis le son » : l'appli refuse avant d'ouvrir le micro ou de lire le fichier, et dit de dégeler. »
- C18-rythme-221 : « J'annule l'export « Piste par piste » : rien n'en reste dans « Mes fichiers » ni dans Musique. »
- C18-rythme-284 : « Fin de prise : tout ce qui n'a pas été gardé est dit dans le même avis, qui reste jusqu'à ce que je le ferme. »
- C18-rythme-464 : « Quand je choisis « Streaming », le morceau démarre au volume de « Streaming », jamais à celui d'« Auto ». »
- C18-rythme-466 : « Quand je supprime une piste pendant son gel, la piste que j'ajoute ensuite est vide et n'est pas gelée. »
- C18-rythme-84 : « Le fichier MIDI d'un morceau nommé « Mon morceau » ne dit « morceau » qu'une fois. »
- C18-rythme-226 : « Je supprime la piste qui attendait un son, puis j'en crée une : ma piste neuve reste vide. »
- C18-rythme-298 : « Changer le son d'une piste gelée est refusé : l'appli dit de la dégeler d'abord, et n'annonce pas de nouveau son. »
- C18-rythme-42 : « J'annule une prise et j'en relance une aussitôt : après l'arrêt, plus aucun micro ne reste ouvert. »
- C18-rythme-216 : « Je vide la piste pendant « Écriture de la prise… » : le passage que je viens de chanter est gardé. »
- C18-rythme-223 : « J'annule une prise : elle ne revient pas toute seule à la réouverture, même si le téléphone était plein quand je l'ai faite. »
- C18-rythme-468 : « Quand une prise s'arrête toute seule, l'appli ne dit « gardée » que si la prise est vraiment là. »

tests: C18t81AccordsEssayesTest, C18t81AudioTest, C18t81CalculTest, C18t81ExportTest, C18t81FermeTest, C18t81ModesTest, C18t81PendantLeRenduTest, C18t81PistesSepareesTest, C18t81PriseGardeeTest, C18t81RaisonTest, C18t81VolumeViseTest

fichiers: app/src/main/java/com/pocketstudio/app/export/WavExporter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81AccordsEssayesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81AudioTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81CalculTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81ExportTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81FermeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81ModesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81PendantLeRenduTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81PistesSepareesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81PriseGardeeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81RaisonTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t81VolumeViseTest.kt, docs/audits/ultra/c18t-81-rapport.md, docs/audits/ultra/c18t-81-relecture.md, docs/decisions/c18t-81.md, project-model/src/main/resources/i18n/ar/c18t_81.json, project-model/src/main/resources/i18n/de/c18t_81.json, project-model/src/main/resources/i18n/en/c18t_81.json, project-model/src/main/resources/i18n/es/c18t_81.json, project-model/src/main/resources/i18n/hi/c18t_81.json, project-model/src/main/resources/i18n/id/c18t_81.json, project-model/src/main/resources/i18n/it/c18t_81.json, project-model/src/main/resources/i18n/ja/c18t_81.json, project-model/src/main/resources/i18n/ko/c18t_81.json, project-model/src/main/resources/i18n/nl/c18t_81.json, project-model/src/main/resources/i18n/pl/c18t_81.json, project-model/src/main/resources/i18n/pt-BR/c18t_81.json, project-model/src/main/resources/i18n/tr/c18t_81.json, project-model/src/main/resources/i18n/zh-CN/c18t_81.json

mesure avant: sur les commits rouges, 14 des 15 points échouent à leur test ; les témoins de chaque classe sont verts.

mesure après: sur `9ef701a7`, `*C18t81*` : 31 tests, tous verts.

chemin: Exporter, « Piste par piste », prise changée pendant l'export | test: C18t81PistesSepareesTest#theVoicesFileHasItsSoundWhenAnotherTakeIsChosenMeanwhile
chemin: Exporter, « Piste par piste », instrument changé pendant l'export | test: C18t81PendantLeRenduTest#theTracksFileHasItsInstrumentWhenAnotherIsChosenMeanwhile
chemin: Clavier, import d'un fichier MIDI sur une piste gelée | test: C18t81AudioTest#aMidiFileOnAFrozenTrackIsRefusedLikeTheOtherTools
chemin: Clavier, « Notes depuis le son » sur une piste gelée | test: C18t81AudioTest#notesFromAudioOnAFrozenTrackAreRefusedAtOnce
chemin: Exporter, « Piste par piste » annulé | test: C18t81PistesSepareesTest#aCancelledExportLeavesNothingInMyFiles
chemin: Pad Live, fin d'une prise | test: C18t81RaisonTest#aTakeThatLosesItsPadsAndASettingSaysBoth
chemin: Mix, cible de volume puis ▶ | test: C18t81VolumeViseTest#aSongAimedAtStreamingDoesNotStartWithTheGainOfAuto
chemin: Menu d'une piste, « Geler la piste » | test: C18t81PendantLeRenduTest#aNewTrackIsNotFrozenInPlaceOfTheDeletedOne
chemin: Exporter, fichier MIDI | test: C18t81ExportTest#theMidiFileOfASongNamedMorceauSaysItOnce
chemin: Pistes audio, son importé sur une piste supprimée | test: C18t81AccordsEssayesTest#aSoundWhoseTrackIsGoneIsNotPlacedOnAnotherTrack
chemin: Clavier, choix du son sur une piste gelée | test: C18t81ModesTest#aNewSoundOnAFrozenTrackIsRefusedAndSaid
chemin: Pistes audio, prise annulée puis relancée | test: C18t81AudioTest#aTakeCancelledWhileTheMicrophoneOpensClosesIt
chemin: Pistes audio, prise annulée sur un téléphone plein | test: C18t81FermeTest#aTakeUndoneStaysUndoneAfterAFullPhone
chemin: Pistes audio, prise à sa durée maximale | test: C18t81PriseGardeeTest#aFullTakeWithNothingOnItIsNotSaidKept

corrige: C18-rythme-220 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t81PistesSepareesTest#theVoicesFileHasItsSoundWhenAnotherTakeIsChosenMeanwhile
corrige: C18-rythme-465 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t81PendantLeRenduTest#theTracksFileHasItsInstrumentWhenAnotherIsChosenMeanwhile
corrige: C18-rythme-46 | gravité: moyen
corrige: C18-rythme-49 | gravité: moyen
corrige: C18-rythme-221 | gravité: moyen
corrige: C18-rythme-284 | gravité: moyen
corrige: C18-rythme-464 | gravité: moyen
corrige: C18-rythme-466 | gravité: moyen
corrige: C18-rythme-84 | gravité: mineur
corrige: C18-rythme-226 | gravité: mineur
corrige: C18-rythme-298 | gravité: mineur
corrige: C18-rythme-42 | gravité: mineur
corrige: C18-rythme-223 | gravité: mineur
corrige: C18-rythme-468 | gravité: mineur

## Anciens tests changés
Aucun.

## Déjà faits
- C18-rythme-216 : vert dès le premier passage, sans toucher au code ; son test reste comme garde.

## Non pris
Aucun.

## Trouvé en route
- Première relecture (sur `dab2f9f0`, 0 bloquant, 0 grave) : un son en route vers le clavier d'une piste d'instrument supprimée se posait encore sur la piste neuve de même numéro (reste de 226). Prouvé rouge, puis réparé.
- Au même passage, sans test rouge : une erreur qui n'est pas une `Exception` (mémoire pleine) ne laisse plus de copies d'un export inachevé (221) ; sur une piste gelée, le refus passe avant la question « son non gardé » des favoris (298).
- Le son importé d'un fichier vise maintenant la piste choisie au moment du geste, plus celle choisie à la fin de la lecture. Vu à la lecture, sans test à lui.
- Régler une couche déjà posée d'une piste gelée reste permis : l'ancien test `LayersVmTest#aFrozenTrackRendersItsLayers` l'exige. En ajouter, en retirer ou en changer le son est refusé.
- `C18t81FermeTest#aTakeUndoneStaysUndoneAfterAFullPhone` (223) a été corrigé avec la réparation (son attente figeait l'écran) ; rejoué ainsi sur l'ancien code : rouge, son témoin vert.

## Restes mineurs
Vus aux deux relectures, non reproduits, non réparés :
- Gêne, d'avant ce lot, bord de 465 : un instrument encore en chargement au départ de l'export, puis changé, est jeté à son arrivée ; ce fichier sort alors avec le son de secours, sans avis. Remède proposé : regarder aussi le projet de l'export dans `loadMultiBanks` (RVM:3572).
- Gêne, neuve : l'ancien instrument compte dans le plafond de mémoire jusqu'à la fin de l'export. Près du plafond, un gros instrument choisi pendant l'export est refusé avec un avis, et n'est pas rechargé tout seul à la fin. Remède proposé : rappeler `loadMultiBanks` à la fin d'`afterRender`.
- Choisir un instrument non installé pour une piste gelée est refusé, mais l'écran lance quand même son téléchargement (`AppRoot.kt:5500`, hors de mes fichiers).
- Première piste supprimée, son demandé pour elle, puis une piste ajoutée avant l'arrivée du son : la piste neuve prend le même numéro et reçoit le son (reste de 226, fenêtre très courte).
- Supprimer une piste, en ajouter une au même numéro, puis annuler deux fois : un son en route vers la première est refusé (« supprimée entre-temps »). Il faut refaire le geste, rien n'est perdu (`TrackLives.moved`).
- Changer l'instrument d'une piste pendant l'attente des sons de son gel peut fermer l'ancien : le gel pourrait sortir avec le son de remplacement. D'avant ce lot.
- Une cible de volume libre changée ne repart pas d'un gain neuf : le morceau part décalé, puis se cale. D'avant ce lot.
- Une banque de sons remplacée pendant l'export reste en mémoire jusqu'au prochain changement de son (`releaseUnusedFonts`). D'avant ce lot.
- Quand une perte est déjà à l'écran, la phrase qui dit sur quelle piste sont les pads live n'est pas ajoutée.
- `foldSubIntoBass`, qu'aucun écran n'appelle, n'a ni le refus « piste gelée » ni la marque de piste supprimée.

## Clés orphelines
Aucune créée. Une clé neuve, dans les 14 `c18t_81.json` : « Piste gelée : « Dégeler » pour changer son son. »

## Tests joués
- `*C18t81*` sur `9ef701a7` : 31 tests, tous verts.
- 267 classes de `:app` qui touchent `RhythmViewModel` ou `WavExporter`, sur `9ef701a7` : 1 149 tests, 1 rouge hérité, 3 sautés.
- `:project-model:test` en entier sur `9ef701a7` : 2 077 tests, 1 rouge hérité, 1 sauté.
- Garde transverse : 48 classes, 757 tests, aucun rouge ; sortie en erreur pour le seul rouge hérité des langues.
- Self-test du banc : vert, 401 verts, 0 rouge, 168 sautés.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité, 13 clés d'autres lots, aucune de celui-ci. La garde transverse sort donc en erreur.
- `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` : hérité.
- `C18t81ModesTest#everyWayToANewSoundIsRefusedOnAFrozenTrack` a été écrit après la réparation : il n'a jamais été vu rouge.
- Rien n'a été écouté ni essayé sur un téléphone : le moteur de ces tests est simulé.
