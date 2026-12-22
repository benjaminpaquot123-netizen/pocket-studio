# C18-MORCEAU-2 : les pistes audio, la boucle, le micro des pads live

Rôle : CORRECTEUR. Branche `eq/c18-morceau-2`, partie de la tête d'intégration. Détail de chaque défaut (écran, gestes, cause) : `docs/audits/ultra/cherche-18/morceau.md`. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après :** REP-RVM, REP-T17-ANNULER, REP-T17-PARTAGE et REP-T17-PRISES (`RhythmViewModel.kt`) ; REP-APPROOT et REP-MOTS (`AudioTracksScreen.kt`) ; REP-T17-PADLIVE et REP-RESTES-B (`LivePadsCard.kt`, `LivePadsFullScreen.kt`) ; REP-T17-FEUILLES, REP-T17-REPRISE et REP-T17-RETOUR, puis C18-MORCEAU-1 (`AppRoot.kt`).

Préfixes : APP/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`. Les tests rouges existent déjà (branche `eq/cherche-morceau`) : les rejouer d'abord ; vert d'emblée = « déjà fait ». Les lignes citées sont celles du code figé `3d7ac8d15`.

## Défauts, dans l'ordre
1. **18** (grave) « Pendant que je m'enregistre, supprimer la piste me demande d'abord si je jette la prise (ou attend la fin). » Où : APP/audiotracks/AudioTracksScreen.kt:405, APP/rhythm/RhythmViewModel.kt:2063-2064. Rouge : `Cherche18MorceauAudioTest#removingTheTrackWhileItRecordsAsksFirst`. Demander avant, ou griser l'entrée pendant la prise.
2. **28** (gêne) « Quand je ferme la feuille, le micro s'arrête, ou je vois qu'il enregistre et je peux l'arrêter. » Où : APP/session/LivePadsFullScreen.kt:244. Rouge : `Cherche18MorceauLivePadsTest#theMicrophoneNeverStaysOnUnseen`.
3. **29** (gêne) « Chaque feuille ne montre que l'enregistrement de son pad. » Où : APP/session/LivePadsFullScreen.kt:254, APP/session/LivePadsCard.kt:81. Rouge : `Cherche18MorceauLivePadsTest#anotherPadsSheetDoesNotShowThisPadsRecording`. Dire quel pad enregistre, de `AppRoot.kt` à la feuille.
4. **31** (gêne) « La boucle reste sur la partie que j'ai choisie quand j'en retire, copie ou ajoute une autre. » Où : APP/rhythm/RhythmViewModel.kt:4145-4177. Rouge : `Cherche18MorceauSongLoopTest#theLoopStaysOnItsPartWhenAnEarlierOneIsRemoved`, `#theLoopStaysOnItsPartWhenAnEarlierOneIsCopied`. Déplacer une partie garde la règle d'aujourd'hui (voulue).
5. **19** (gêne) « Je déplace ma prise : “Refaire un passage” propose ses mesures à elle. » Où : APP/audiotracks/AudioTracksScreen.kt:718-719. Rouge : `Cherche18MorceauAudioTest#redoingAPassageFollowsAMovedTake`.
6. **20** (gêne) « Je ne peux choisir qu'une mesure où ma prise s'entend ; les autres sont grisées. » Où : APP/audiotracks/AudioTracksScreen.kt:639, APP/rhythm/RhythmViewModel.kt:2142, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt. Rouge : `Cherche18MorceauAudioTest#noStartBarSilencesTheTake`.
7. **21** (gêne) « Je vide la piste : mes autres prises restent à portée de doigt. » Où : APP/audiotracks/AudioTracksScreen.kt:440, APP/rhythm/RhythmViewModel.kt:2238. Rouge : `Cherche18MorceauAudioTest#theOtherTakesStayInReachOfAnEmptiedTrack`.
8. **33** (gêne) « J'essaie “Tout le morceau” et je reviens : ma prise commence là où elle commençait. » Où : APP/rhythm/RhythmViewModel.kt:2161-2163. Rouge : `Cherche18MorceauSongLoopTest#aTakeKeepsItsBarThereAndBack`.
9. **22** (détail) « La phrase montre les deux vrais tempos, avec la virgule quand il le faut. » Où : APP/audiotracks/AudioTracksScreen.kt:571, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt:218. Rouge : `Cherche18MorceauAudioTest#theTempoWarningNeverSaysTheSameTempoTwice`.
10. **35** (détail) « TalkBack dit le nom de chaque couleur. » Où : APP/audiotracks/AudioTracksScreen.kt:461-467. Rouge : `Cherche18MorceauColorsTest#everyColourHasAName`. Dire aussi laquelle est choisie.

## Fichiers permis
`APP/audiotracks/AudioTracksScreen.kt` ; `APP/session/{LivePadsFullScreen,LivePadsCard}.kt` ; `APP/ui/AppRoot.kt` (l'appel des pads live, rien d'autre) ; `APP/rhythm/RhythmViewModel.kt` (pistes audio et `_songLoop`, rien d'autre) ; `PM/AudioTracks.kt` ; les tests rouges cités.
Neufs : textes `project-model/src/main/resources/i18n/*/c18_morceau_2.json` (14 langues) si un texte change ; `docs/audits/ultra/c18-morceau-2-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `TimelineScreen.kt`, `PartSheet.kt`, `AutomationCard.kt`, `TakeVault.kt`, `I18n.kt`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté ni affaibli.

## Tests de fin
`:project-model:test` : TakesTest, TakeNumbersTest, `*I18nCatalogTest`. `:app:testDebugUnitTest` : F19TakePickerTest, Zone4Round3Test, C02ShownTrackTest, C06LandscapeRecordTest, RecordRound2Zone4Test, LivePadsFullScreenTest, PadLivePlayShowsTest, TenFingersStageTest, SongArrangementTest, CountWordsTest, et Cherche18MorceauAudioTest Cherche18MorceauColorsTest Cherche18MorceauLivePadsTest Cherche18MorceauSongLoopTest en entier (tous verts).
Puis `scripts/bench/garde-transverse.sh`, relecture neuve en dernier commit, `scripts/bench/pre-vol.sh` PRÊT. Un seul message au chef : « fini <sha> » ou « bloqué : … ».
