# C18T-35 : rapport (enregistrer, garder, refaire)

Branche `eq/c18t-35`, partie de `dbc33f185`. L'intégration 9b03ff265 et `eq/c18t-base2` 9edabfe11 y sont déjà. Code `b77609e0b`.
État : douze points tentés, deux déjà faits (C18-remix-52 et AIL-28).

## Phrases d'acceptation et état
| N° | Phrase | État |
|---|---|---|
| C18-remix-106 | Une note tenue à la pédale est gardée aussi longue que je l'ai entendue. | tenté |
| C18-remix-52 | Un coup que j'enregistre se réécoute là où je l'ai frappé, même sur un pad à boucle courte. | déjà fait : `C18t35PadBoucleTest`, vert d'emblée |
| C18-remix-88 | Une phrase gardée tombe sur la mesure de la boucle où je l'ai jouée, quelle que soit la longueur de ce qui précède. | tenté |
| C18-remix-87 | « Enlever » ne retire que la phrase gardée : toutes les notes que j'avais avant sont là. | tenté |
| C18-remix-100 | Les notes trouvées arrivent sur la piste où je les ai demandées, même si j'en regarde une autre. | tenté |
| C18-remix-83 | « Refaire » n'efface ma prise que si la nouvelle peut commencer. | tenté |
| C18-notes-15 | ● sur une piste gelée ne change pas ses notes et dit pourquoi. | tenté |
| C18-notes-16 | Une molette associée à un réglage le bouge. | tenté ; pédale : même ligne de code, pas de test à elle |
| V1-027 | Je joue un accord pendant le décompte : il est dans la prise, ou un message dit qu'il n'est pas gardé. | tenté (le message) |
| V1-097 | Je touche « Garder » : un message dit que la mélodie est gardée et sur quelle piste la retrouver. | tenté |
| C18-morceau-33 | J'essaie « Tout le morceau » et je reviens : ma prise commence là où elle commençait. | tenté |
| AIL-27 | Les touches ne bougent pas quand la prise commence en grand texte. | tenté |
| AIL-28 | Les touches se voient au-dessus des onglets en grand texte. | déjà fait : `C18t35TouchesTest#theKeysAreSeenAboveTheTabsInBigText`, vert d'emblée |
| C18-remix-41, le reste | Une prise faite de coups rejoués montre sa partie. | tenté |

## Rouge puis vert
- Un commit « rouge » par sujet, de `a4a44ea28` à `6eb93a32d`, puis les verts `93b64fcdd`, `febe884d4`, `fdad0a39d`, `f4a0a8887`, `d4ec58b93`, `ccfa0ffec`, `b77609e0b`.
- `3d981aac3` : le test d'AIL-27 demandait une taille d'interface de 200 %, que l'appli n'offre pas (130 % au plus). Il la demande maintenant au téléphone, et 115 % et 130 % s'ajoutent. `theKeysStayWhenTheTakeStartsInBothAt130` est venu avec la correction, qui n'allait pas à cette taille au premier jet.
- `C18t35RefaireTest`, micro : la surveillance de la prise survivait au faux moteur du test. Le test lit maintenant les notes, arrête la prise, puis juge ; ce qu'il exige n'a pas changé.

## Choix (détail : `docs/decisions/c18t-35.md`)
- V1-027 : la note du décompte n'est pas gardée ; un message court le dit, une fois par prise.
- C18-notes-16 : la molette bouge le réglage et garde aussi son effet de jeu, que le moteur applique seul.
- AIL-27 : en grand texte, le décompte et la prise tiennent sur une ligne, à la hauteur du bouton d'avant.

## Non pris
- C18-remix-101, 103, 104 et C18-notes-21 : non pris (détail, consigne du 24/12).

## À savoir
- Hors liste, pas corrigé : à la toute première prise en grand texte, un bandeau (« Tu as 4 mesures… », « Compris ») couvre la barre et « Arrêter » jusqu'à ce qu'on le ferme. Vu sur une capture ; il était là avant ce lot ; son code n'a pas été retrouvé.
- Appli et téléphone tous deux à 130 % : le mot « Enregistrement » ne tient plus, il reste le point rouge et « 2 notes ».
- Un texte neuf, dans les 14 langues : « Arrête d'abord l'enregistrement pour refaire ta prise. » Les autres messages reprennent des phrases du catalogue. Clés orphelines à cause de ce lot : aucune.
- Aucun ancien test n'exigeait un de ces défauts : aucun n'est remplacé.
- Captures de la barre regardées à toutes les tailles ; aucune commitée. Rien essayé sur un vrai téléphone, rien écouté.

## Vérifications
- Barre de prise, sur `b77609e0b` : 180 tests, 0 rouge.
- Tous les `C18t35*` et les tests de prise voisins, sur `b77609e0b` : 162 tests, 0 rouge.
- Les autres anciens tests des fichiers touchés, avant la dernière retouche de la barre : 0 rouge au dernier passage de chacun.
- `:project-model:test` entier : 2415 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (17 phrases, aucune de ce lot), annoncé par la fiche.
- `scripts/bench/garde-transverse.sh` : partie appli verte, 48 classes, 757 tests ; partie langues rouge sur ce même test. Le script sort donc en erreur.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.

## Tests
tests: *C18t35*, *C18t23*, *C18t80*, *C18tN3Decompte*, *C18t10Decompte*, *RepBarrePrise*, *RepT17MixBarHeight*, *RecordScreenshot*, *TakeOnTheEngineClock*, *C01*, *F18MelodyTake*, *Tour8KeyboardBigFont*, *RepT17MixKeep*, *Tour6RecordStopStays*, *SonsKeyboardTake*, *T17StopKeepsPlayed*, *RecordWithoutFear*, *NotesLot*, *SongRecord*, *MutedPartEdit*, *C18t73MidiKnob*, *RepRvmTake*, *C18t77LearnLeft*, *RepT17PrisesKeep*, *RecordZone4*

fichiers: app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioScene.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepNoteTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMidiControl.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayed.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmToggleRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTranscribe.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteNoteOff.kt, project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt, project-model/src/main/resources/i18n/ar/c18t_35.json, project-model/src/main/resources/i18n/de/c18t_35.json, project-model/src/main/resources/i18n/en/c18t_35.json, project-model/src/main/resources/i18n/es/c18t_35.json, project-model/src/main/resources/i18n/hi/c18t_35.json, project-model/src/main/resources/i18n/id/c18t_35.json, project-model/src/main/resources/i18n/it/c18t_35.json, project-model/src/main/resources/i18n/ja/c18t_35.json, project-model/src/main/resources/i18n/ko/c18t_35.json, project-model/src/main/resources/i18n/nl/c18t_35.json, project-model/src/main/resources/i18n/pl/c18t_35.json, project-model/src/main/resources/i18n/pt-BR/c18t_35.json, project-model/src/main/resources/i18n/tr/c18t_35.json, project-model/src/main/resources/i18n/zh-CN/c18t_35.json, app/src/test/java/com/pocketstudio/app/midi/C18t35*.kt, app/src/test/java/com/pocketstudio/app/nav/C18t35*.kt, app/src/test/java/com/pocketstudio/app/record/C18t35*.kt, app/src/test/java/com/pocketstudio/app/remix/C18t35*.kt, app/src/test/java/com/pocketstudio/app/synth/C18t35*.kt

chemin: Notes, ● du Live avec la pédale | test: C18t35CaseEnregistreeTest#aNoteHeldByThePedalIsHeldInTheCell
chemin: Notes, pédale puis « Garder ce que je viens de jouer » | test: C18t35CaseEnregistreeTest#aNoteHeldByThePedalIsHeldInWhatIsKeptAfterwards
chemin: Rythme, prise sur un pad à boucle courte | test: C18t35PadBoucleTest#aHitRecordedOnThePadsSecondRoundIsWrittenWhereItWasStruck
chemin: Notes, « Garder » après une intro | test: C18t35MemoirePartieTest#afterAnIntroOfTwoBarsTheNoteKeptIsInTheFirstBar
chemin: Notes, « Garder » puis « Enlever » | test: C18t35EnleverGardeTest#takingAwayAPhraseOnTheSameKeyLeavesTheNoteThatWasThere
chemin: Notes, « Garder » une longue phrase puis « Enlever » | test: C18t35EnleverGardeTest#takingAwayALongPhraseLeavesTheNotesKeptPastTheLoop
chemin: Notes, chanter une mélodie puis changer de piste | test: C18t35NotesImporteesTest#theNotesGoOnTheTrackTheyWereAskedForEvenIfAnotherIsShownMeanwhile
chemin: Notes, « Refaire » pendant une prise au micro | test: C18t35RefaireTest#redoWhileTheMicrophoneRecordsNeverErasesTheMelody
chemin: Notes, ● sur une piste gelée | test: C18t35PisteGeleeTest#aTakeLeavesAFrozenTracksNotes
chemin: Clavier MIDI, molette associée à un réglage | test: C18t35MoletteTest#theModWheelLinkedToASettingMovesIt
chemin: Notes, accord pendant le décompte | test: C18t35PriseDiteTest#aChordPlayedInTheCountInIsSaidNotKept
chemin: Rythme, coup pendant le décompte | test: C18t35PriseDiteTest#aHitPlayedInTheCountInIsSaidNotKept
chemin: Notes, carte de prise, « Garder » | test: C18t35PriseDiteTest#keepSaysTheTrackOfTheMelody
chemin: Rythme, prise de coups rejoués | test: C18t35PriseDiteTest#aTakeOfHitsPlayedAgainShowsItsPart
chemin: Prise de son, « Tout le morceau » et retour | test: C18t35PriseSonTest#aTakeKeepsItsBarThereAndBack
chemin: Notes, ● en grand texte | test: C18t35TouchesTest#theKeysStayWhenTheTakeStartsInBigText

(« moyen » ci-dessous = « gêne » dans la fiche.)

corrige: C18-remix-106 | gravité: moyen
corrige: C18-remix-88 | gravité: moyen
corrige: C18-remix-87 | gravité: moyen
corrige: C18-remix-100 | gravité: moyen
corrige: C18-remix-83 | gravité: moyen
corrige: C18-notes-15 | gravité: moyen
corrige: C18-notes-16 | gravité: moyen
corrige: V1-027 | gravité: moyen
corrige: V1-097 | gravité: moyen
corrige: C18-morceau-33 | gravité: moyen
corrige: AIL-27 | gravité: moyen
corrige: C18-remix-41 | gravité: moyen
