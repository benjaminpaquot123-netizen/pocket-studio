# T18-04 : Annuler, prises et pistes audio (rapport)

Base : 36199937ce83ba0c0be4282c6d70b58988c8b568. Branche : `eq/t18-04`. Code testé : c9e5b76b2b69e6f7fd4bd1515c47b502ac5755f4 (dernier commit de code du lot). Tout est « tenté » (pas encore constaté par un testeur neuf).

tests: *T1804UndoSaysAllTest *T1804TakeUndoAfterDropTest *T1804MelodyEightTracksTest *T1804RetakeElsewhereTest *T1804VersionDroppedTest *T1804RecordInSightTest *T1804MidiSaidTest *T1804PageNamedTest *T1804FullLoopSaidTest *C18t91bFullClipTest *C18t91bLimitsTest
fichiers: app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt app/src/main/java/com/pocketstudio/app/record/SongVersionsSheet.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmImportMidi.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLoadKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmMelodyTrack.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformance.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceTake.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmStemSplit.kt app/src/test/java/com/pocketstudio/app/audiotracks/T1804RecordInSightTest.kt app/src/test/java/com/pocketstudio/app/record/T1804VersionDroppedTest.kt app/src/test/java/com/pocketstudio/app/remix/T1804PageNamedTest.kt app/src/test/java/com/pocketstudio/app/remix/T1804RetakeElsewhereTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bFullClipTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bLimitsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/T1804FullLoopSaidTest.kt app/src/test/java/com/pocketstudio/app/rhythm/T1804MelodyEightTracksTest.kt app/src/test/java/com/pocketstudio/app/rhythm/T1804MidiSaidTest.kt app/src/test/java/com/pocketstudio/app/rhythm/T1804TakeUndoAfterDropTest.kt app/src/test/java/com/pocketstudio/app/rhythm/T1804UndoSaysAllTest.kt project-model/src/main/resources/i18n/ar/remixroute.json project-model/src/main/resources/i18n/ar/remixvoix.json project-model/src/main/resources/i18n/ar/rep_planche.json project-model/src/main/resources/i18n/ar/rep_t17_prises.json project-model/src/main/resources/i18n/ar/t18_04.json project-model/src/main/resources/i18n/de/remixroute.json project-model/src/main/resources/i18n/de/remixvoix.json project-model/src/main/resources/i18n/de/rep_planche.json project-model/src/main/resources/i18n/de/rep_t17_prises.json project-model/src/main/resources/i18n/de/t18_04.json project-model/src/main/resources/i18n/en/remixroute.json project-model/src/main/resources/i18n/en/remixvoix.json project-model/src/main/resources/i18n/en/rep_planche.json project-model/src/main/resources/i18n/en/rep_t17_prises.json project-model/src/main/resources/i18n/en/t18_04.json project-model/src/main/resources/i18n/es/remixroute.json project-model/src/main/resources/i18n/es/remixvoix.json project-model/src/main/resources/i18n/es/rep_planche.json project-model/src/main/resources/i18n/es/rep_t17_prises.json project-model/src/main/resources/i18n/es/t18_04.json project-model/src/main/resources/i18n/hi/remixroute.json project-model/src/main/resources/i18n/hi/remixvoix.json project-model/src/main/resources/i18n/hi/rep_planche.json project-model/src/main/resources/i18n/hi/rep_t17_prises.json project-model/src/main/resources/i18n/hi/t18_04.json project-model/src/main/resources/i18n/id/remixroute.json project-model/src/main/resources/i18n/id/remixvoix.json project-model/src/main/resources/i18n/id/rep_planche.json project-model/src/main/resources/i18n/id/rep_t17_prises.json project-model/src/main/resources/i18n/id/t18_04.json project-model/src/main/resources/i18n/it/remixroute.json project-model/src/main/resources/i18n/it/remixvoix.json project-model/src/main/resources/i18n/it/rep_planche.json project-model/src/main/resources/i18n/it/rep_t17_prises.json project-model/src/main/resources/i18n/it/t18_04.json project-model/src/main/resources/i18n/ja/remixroute.json project-model/src/main/resources/i18n/ja/remixvoix.json project-model/src/main/resources/i18n/ja/rep_planche.json project-model/src/main/resources/i18n/ja/rep_t17_prises.json project-model/src/main/resources/i18n/ja/t18_04.json project-model/src/main/resources/i18n/ko/remixroute.json project-model/src/main/resources/i18n/ko/remixvoix.json project-model/src/main/resources/i18n/ko/rep_planche.json project-model/src/main/resources/i18n/ko/rep_t17_prises.json project-model/src/main/resources/i18n/ko/t18_04.json project-model/src/main/resources/i18n/nl/remixroute.json project-model/src/main/resources/i18n/nl/remixvoix.json project-model/src/main/resources/i18n/nl/rep_planche.json project-model/src/main/resources/i18n/nl/rep_t17_prises.json project-model/src/main/resources/i18n/nl/t18_04.json project-model/src/main/resources/i18n/pl/remixroute.json project-model/src/main/resources/i18n/pl/remixvoix.json project-model/src/main/resources/i18n/pl/rep_planche.json project-model/src/main/resources/i18n/pl/rep_t17_prises.json project-model/src/main/resources/i18n/pl/t18_04.json project-model/src/main/resources/i18n/pt-BR/remixroute.json project-model/src/main/resources/i18n/pt-BR/remixvoix.json project-model/src/main/resources/i18n/pt-BR/rep_planche.json project-model/src/main/resources/i18n/pt-BR/rep_t17_prises.json project-model/src/main/resources/i18n/pt-BR/t18_04.json project-model/src/main/resources/i18n/tr/remixroute.json project-model/src/main/resources/i18n/tr/remixvoix.json project-model/src/main/resources/i18n/tr/rep_planche.json project-model/src/main/resources/i18n/tr/rep_t17_prises.json project-model/src/main/resources/i18n/tr/t18_04.json project-model/src/main/resources/i18n/zh-CN/remixroute.json project-model/src/main/resources/i18n/zh-CN/remixvoix.json project-model/src/main/resources/i18n/zh-CN/rep_planche.json project-model/src/main/resources/i18n/zh-CN/rep_t17_prises.json project-model/src/main/resources/i18n/zh-CN/t18_04.json project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/t18_*.json

## Défauts

corrige: V2-021 | gravité: moyen
corrige: V2-082 | gravité: moyen
corrige: V2-056 | gravité: moyen
corrige: V2-067 | gravité: moyen
corrige: V2-066 | gravité: moyen
corrige: V2-063 | gravité: moyen
corrige: V2-071 | gravité: moyen
corrige: V2-050 | gravité: moyen
corrige: V2-123 | gravité: moyen
corrige: C18-rythme-239 | gravité: moyen
corrige: C18-rythme-467 | gravité: moyen
corrige: C18-rythme-S06 | gravité: moyen

La gravité « moyen » est la mienne quand la fiche n'en donnait pas : à reprendre du tri. V2-056 couvre V1-191.

- V2-021 : « Je touche Annuler : le message nomme tout ce qui est défait, tempo et structure compris. »
- V2-082 : « Je supprime une autre version après ma prise : « Annuler » de la prise est encore là et l'annule. » Il rend aussi les versions supprimées ensuite, et le dit.
- V2-056 : « À huit pistes, ma piste « Mélodie » vide choisie, je touche ● : la prise s'écrit dedans, sans refus. » Une piste qui a des notes, même dans une autre partie, n'est jamais touchée.
- V2-067 : « Je fais « Nouvelle prise » à un autre passage : la première joue encore, ou un message dit où la retrouver. » Choix : le message.
- V2-066 : « Je touche ✕ d'une version : un message dit qu'elle est supprimée et propose de l'annuler sur place. »
- V2-063 : « Pendant une prise au micro, « Arrêter et garder » est visible en entier sans défiler, même en grands caractères. »
- V2-071 : « J'ouvre une piste audio vide : « Enregistrer » est visible en entier sans défiler, même en grande police. »
- V2-050 : « En arabe, la poignée gauche est sous la gauche de l'onde ; « Garder la sélection » garde la zone colorée. »
- V2-123 : « J'importe un fichier MIDI : un message dit combien de notes sont entrées et sur quelle piste. »
- C18-rythme-239 et C18-rythme-467 : le message du kit et celui de « couper la voix » nomment la page qui existe dans le mode en cours (Rythme ou Batterie) et les pads à vider.
- C18-rythme-S06 : « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. » Dit après la prise. **En partie** : quatre touches jouées pendant le décompte cachent encore ce message ; la correction est dans un fichier interdit au lot (lignes exactes plus bas).
- Clés orphelines de `rep_planche.json` et `remixroute.json` : retirées dans les 14 langues, avec les trois phrases que mes corrections remplacent (`rep_t17_prises.json`, `remixvoix.json`).

## Chemins

chemin: Partout, ↶ après un tempo et une structure changés d'un même pas | test: T1804UndoSaysAllTest#theTempoAndTheStructureAreBothNamed
chemin: Live, prise, puis ✕ d'une autre version, puis « Annuler » de la prise | test: T1804TakeUndoAfterDropTest#annulerStillTakesTheTakeBackOnceAnotherVersionIsDropped
chemin: Clavier, huit pistes, « Mélodie » vide choisie, ● | test: T1804MelodyEightTracksTest#theTakeGoesOnMyEmptyMelody
chemin: Pistes audio, « Nouvelle prise » dans une autre partie | test: T1804RetakeElsewhereTest#aRetakeInAnotherPartSaysWhereTheFirstOneIs
chemin: Versions du morceau, ✕ puis « Annuler » | test: T1804VersionDroppedTest#aVersionDroppedIsSaidAndComesBackOnTheSpot
chemin: Pistes audio, prise en cours, grands caractères | test: T1804RecordInSightTest#stopAndKeepIsWholeInBigLetters
chemin: Pistes audio, piste vide, grands caractères | test: T1804RecordInSightTest#recordIsWholeOnAnEmptyTrackInBigLetters
chemin: Pistes audio en arabe, rogner la prise | test: T1804RecordInSightTest#theLeftHandleTrimsTheLeftOfTheWaveInArabic
chemin: Projet, importer un fichier MIDI | test: T1804MidiSaidTest#theNotesAndTheirTrackAreSaid
chemin: Mode complet, charger un kit, pads pris | test: T1804PageNamedTest#aKitNamesBatterieInTheFullMode
chemin: Remix, couper la voix, pads pris | test: T1804PageNamedTest#cuttingTheVoiceNamesThePadsToEmpty
chemin: Clavier, prise dans une boucle pleine | test: T1804FullLoopSaidTest#aTakeThatWroteNothingSaysTheLoopIsFull

## Anciens tests changés

- `C18t91bFullClipTest#aNotePlayedInAFullLoopDropsNoOther` attendait le silence ; il attend la phrase de la boucle pleine. Remplacé par : « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. »
- `C18t91bLimitsTest#control_aShortMidiFileArrivesWholeWithoutAWord` attendait le silence ; devenu `control_aShortMidiFileArrivesWholeAndIsCounted`. Remplacé par : « J'importe un fichier MIDI : un message dit combien de notes sont entrées et sur quelle piste. »

## Vérifications

- Rouge d'abord : 39 tests `T1804*`, 20 rouges avant correction ; aucun point n'était déjà fait. Après : 39 verts. Puis trois tests de plus, rouges puis verts, pour deux gênes trouvées par la première relecture neuve : l'« Annuler » d'une version supprimée en bas d'une longue liste (V2-066), et « Enregistrer » d'une piste vide ajoutée sous une piste pleine (V2-071). La deuxième relecture neuve a trouvé un grave causé par cette correction : « Arrêter et garder » sortait de l'écran quand la prise crée elle-même sa piste (V2-063) ; et deux gênes : « Annuler » d'une version sans effet pendant une prise au micro (V2-066), swing, mesure et automation non nommés (V2-021). Cinq tests de plus, dont quatre rouges d'abord, tous verts : 47 tests `T1804*`.
- 77 classes voisines (791 tests) : un rouge neuf, causé par ce lot, `C18t02PisteAudioTest#theTakeKeptIsInSight` (la prise gardée n'était plus amenée à l'écran). Corrigé ; les 11 classes qui montrent cet écran ont été rejouées (241 tests, verts), les 66 autres non.
- `:project-model:test` entier : 2448 tests, un seul rouge, `I18nCatalogTest#noTranslationIsLeftUnused`. Après le retrait de la dernière clé, il ne nomme plus que les 3 clés héritées de `tuto_house.json` (hors liste).
- Garde transverse : 48 classes, 757 tests, verts ; sa partie « langues » est rouge pour ce même test hérité. Rejouée entière sur le dernier commit de code.
- Sur le dernier commit de code aussi : les 47 `T1804*` et dix classes voisines (124 tests), verts ; `*I18n*` du project-model (14 tests), même seul rouge hérité.
- Captures regardées en entier : pistes audio en prise (taille normale), piste vide, aucune piste, version supprimée. La capture en grands caractères de la prise n'a pas été redessinée par ces classes : ce cas n'est tenu que par son test. Les images de `app/screenshots` sont à refaire par la CI pour les pistes audio (aucune commitée).
- Self-test complet du banc, sur le dernier commit de code : vert, 401 verts, 0 rouge, 168 sautés.
- Fusion en mémoire avec l'intégration : sans conflit.

## Trouvé en route, non réparé

- C18-rythme-S06, reste (gêne) : `takeDrops` garde quatre refus au plus ; quatre touches jouées pendant le décompte cachent donc la boucle pleine. Lignes voulues, mot pour mot, dans `RvmRecordNotes.kt` (interdit au lot), fonction `takeDropped`, à la place de `if (takeDrops.size < 4) takeDrops += why()` :
  `val said = why()`
  `if (takeDrops.size < 4 || ("clip full" in said && takeDrops.none { "clip full" in it })) takeDrops += said`
  Test à écrire avec : quatre touches au décompte, puis une note dans la boucle pleine ; la phrase est dite.
- Détail : une prise écrite dans la piste « Mélodie » à huit pistes laisse la tranche coupée si elle l'était, et ne règle pas `followChords` comme une piste neuve.
- Détail : à la neuvième prise faite à un autre passage, seul le message des huit prises gardées s'affiche.
- Détail : « Annulé : … » ne nomme pas le remix, les pads et réglages du Live ni les versions quand un autre changement est nommé (comme avant).
- Détail : à huit pistes, une « Mélodie » vide qui est la toute première piste, sans son choisi à la main, est encore refusée (rien n'est écrit, jamais sur le riff).
- Détail : si Android ferme l'appli pendant que « Version supprimée. » est affichée, « Annuler » répond au retour que d'autres changements ont suivi.
- Détail : fichier MIDI, deux coups de batterie tombés sur le même pas comptent pour une note.
- Gêne (cas étroit, V2-066) : ✕ d'une version pendant une prise, puis « Annuler » seulement après la fin de cette prise : l'appli répond que d'autres changements ont suivi et renvoie à ↶, qui défait alors aussi la prise si elle est au Live ou au clavier.
- Détail : ↶ qui ramène une piste audio vide supprimée fait aussi défiler la page jusqu'à elle.

## Paquet 53 (écrit après coup par la discussion du paquet, 2026-12-29)
La ligne « fichiers: » nomme aussi les zones de textes T18 (`0e2774a85d`, « zones: t18 text zones 01 to 18 » : `I18n.kt` et les fichiers `t18_NN.json`), que cette branche apporte et que la liste taisait. Aucun code changé.
