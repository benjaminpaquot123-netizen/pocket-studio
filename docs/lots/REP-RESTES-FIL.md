# REP-RESTES-FIL : le fil du morceau, restes moyens et rouges hérités

Rôle : CORRECTEUR. Branche `eq/rep-restes-fil`. Base : tête finie de REP-RESTES-PISTES `3b1432462b2bbd74bf842bf8ac5e7a0cc9f03e2f` ; fusionner en premier C18T-54 `82767c22caa0d9733afdf2710a37ebb233017c3b`.
Détails et lignes proposées (non essayées) : `docs/audits/ultra/rep-restes-pistes-rapport.md`, « Laissé ». Les tests `Cherche18…` : branche `eq/cherche-rythme` (cbe0a812a), copier les seules méthodes citées, jamais de fusion.

## Défauts (un test rouge pour chacun ; vert d'emblée = « déjà fait », test en preuve)
1. **V2-066** : pendant une prise, « Annuler » agit, ou la feuille des versions ne se ferme pas sans rien dire. `record/SongVersionsSheet.kt`.
2. **C18-rythme-314** : après « Annuler », la bannière du tempo ne reste pas sur un tempo qui n'est plus celui du morceau. `RvmTempoSet.kt`, `RvmHistory.kt`.
3. **C18-rythme-451** : un tempo essayé puis remis ne laisse rien à annuler. `RvmTempoSet.kt`. Test `Cherche18RythmeFeuilleTempoTest#aTempoTriedThenPutBackLeavesNothingToUndo`.
4. **C18-rythme-429** : une version reprise garde son fondu, même avec seize courbes prises. `SongVersions.kt`, `Automation.kt` (modèle). Test `Cherche18RythmeModelLongMorceauTest#aVersionTakenBackHasItsFadeWithTheSixteenCurvesTaken`.
5. **C18-rythme-316** : une boucle partie toute seule n'est plus là à la réouverture du projet. `RvmListenChoice.kt` ; ne pas casser C18-rythme-372. Test `Cherche18RythmeDrapeauxTest#aLoopThatWentOnByItselfIsNotThereWhenTheProjectIsOpenedAgain`.
6. **C18-rythme-319** : « Recommencer » choisi pendant le passage unique s'entend ; une partie rallongée se joue en entier. `RvmListenChoice.kt`, `RvmDrumBars.kt`, `RvmWholeSong.kt`. Tests `Cherche18RythmeDrapeauxTest#startOverChosenDuringTheSinglePassIsHeard`, `Cherche18RythmeUnPassageTest#onePassOfAPartMadeLongerPlaysItWhole`.
7. **C18-rythme-405** : une partie reprise n'est plus le départ. `RvmPlaySong.kt`. Test `Cherche18RythmeCopieSansSuivreTest#aPartTakenBackIsNoLongerTheStart`.
8. **V2-056, reste** : une prise de mélodie sur la première piste joue aussi dans les autres parties. `SimpleMelody.kt` (modèle), `RvmRecordNotes.kt`.

## Rouges hérités à remettre au vert (chercher la cause ; aucun test sauté)
9. `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt` : attend 120, obtient 114 ; contredit la phrase de C18-rythme-314 (lot 86, `42130b9353`). Le recaler en citant cette phrase, si c'est bien elle qui prime.
10. `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`.
11. `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts` (peut-être déjà vert avec C18T-54).
12. `I18nCatalogTest#noTranslationIsLeftUnused` : trois clés orphelines de `tuto_house.json` (retirer ces seules clés, 14 langues).
Si la cause est dans un fichier hors liste : la dire dans le rapport avec la ligne voulue, ne pas la contourner dans le test.

## Fichiers permis
A/ = `app/src/main/java/com/pocketstudio/app/`. A/record/SongVersionsSheet.kt ; A/rhythm/ RvmTempoSet, RvmHistory, RvmListenChoice, RvmDrumBars, RvmWholeSong, RvmPlaySong, RvmRecordNotes ; modèle : SongVersions.kt, Automation.kt, SimpleMelody.kt ; les trois tests des points 9 à 11 ; `tuto_house.json` (point 12). Neufs : `RepRestesFil*Test` ; textes dans `c18t_84.json` ; `docs/decisions/rep-restes-fil.md` ; `docs/audits/ultra/rep-restes-fil-{rapport,relecture}.md`.
Interdits : tout autre fichier, d'abord AppRoot.kt, RhythmViewModel.kt, RvmSongParts, SimpleMix.kt, Effects.kt, PadLiveRoute.kt.
Pré-vol : `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep restes-fil`.
