# C18-MORCEAU-1 : la feuille d'une partie et la ligne du temps

Rôle : CORRECTEUR. Branche `eq/c18-morceau-1`, partie de la tête d'intégration. Détail de chaque défaut (écran, gestes, cause) : `docs/audits/ultra/cherche-18/morceau.md`. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après :** REP-MORCEAU et REP-T17-ANNULER (`TimelineScreen.kt`) ; REP-APPROOT, REP-T17-FEUILLES, REP-T17-REPRISE et REP-T17-RETOUR (`AppRoot.kt`).

Préfixes : APP/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`. Les tests rouges existent déjà (branche `eq/cherche-morceau`) : les rejouer d'abord ; vert d'emblée = « déjà fait ». Les lignes citées sont celles du code figé `3d7ac8d15`.

## Défauts, dans l'ordre
1. **01** (gêne) « Quand j'ajoute une fin ou un fondu, c'est cette partie-là qui baisse, et rien d'autre dans le morceau. » Où : PM/PartIntents.kt, PM/StarterWizard.kt:1251-1267, APP/…/Performance.kt:412,419. Rouge : `Cherche18MorceauPartsModelTest#theEndingOfAStyleSongFadesOutAtTheEnd`, `#aFadeOutFallsOnItsPartWhenTheVolumeCurveCountsBeats`. Les courbes du volume et de la montée comptent parfois en temps : convertir une fois, au même endroit, pour 01 et 02.
2. **02** (gêne) « La montée finit juste avant la partie que j'ai choisie. » Où : PM/PartIntents.kt. Rouge : `Cherche18MorceauPartsModelTest#aBuildUpRisesBeforeItsPartWhenTheCurveCountsBeats`.
3. **03** (gêne) « Sur une partie d'une mesure, le fondu s'entend dans la mesure. » Où : PM/PartIntents.kt. Rouge : `Cherche18MorceauPartsModelTest#aFadeInOnAOneBarPartRises`, `#aFadeOutOnAOneBarPartStartsAtItsLevel`.
4. **04** (gêne) « Quand le morceau a sa fin, l'appli ne m'en ajoute pas une deuxième. » Où : APP/session/PartSheet.kt:221, PM/PartIntents.kt. Rouge : `Cherche18MorceauPartsModelTest#aSecondTouchOnTheEndingAddsNoOther`, `Cherche18MorceauPartSheetTest#aSongWithItsEndingOffersNoOther`.
5. **05** (gêne) « Une partie qui finit déjà par un fill ne m'en propose pas un autre. » Où : APP/session/PartSheet.kt:196,214. Rouge : `Cherche18MorceauPartSheetTest#aSecondTouchOnFillIsNotAnotherFill`, `Cherche18MorceauPartsModelTest#aSecondTouchOnTheFillAddsNoOther`.
6. **07** (gêne) « Les mesures de montée jouent comme la partie qui les précède. » Où : APP/session/PartSheet.kt:139. Rouge : `Cherche18MorceauPartSheetTest#theAddedBarsOfABuildUpSoundLikeThePartBefore`.
7. **09** (gêne) « La feuille d'une partie se comporte pareil depuis la liste et depuis la ligne du temps, et ne dit “Fait” que si c'est fait. » Où : APP/ui/AppRoot.kt:3303. Rouge : `Cherche18MorceauAppSheetTest#theListsSheetNeverSaysDoneWhenNothingChanged`, `#theListsSheetStaysAfterAFill`. Passer `project` à `SessionScreenUi` ; reste de SESSION-SYNTH-3 (`docs/lots/L27.md:12,27`).
8. **10** (gêne) « Pendant que j'enregistre, la feuille me dit que c'est refusé, jamais “Fait”. » Où : APP/session/PartSheet.kt, APP/rhythm/RhythmViewModel.kt. Rouge : `Cherche18MorceauAppSheetTest#theTimelinesSheetNeverSaysDoneWhileRecording`. L'état « ça enregistre » passe par `AppRoot.kt`, sans toucher à `RhythmViewModel.kt`.
9. **30** (gêne) « Je touche vite deux cases : les deux se coupent. » Où : APP/session/TimelineScreen.kt:1457-1476. Rouge : `Cherche18MorceauTimelineTest#twoClipsTouchedFastAreBothCut`.
10. **06** (détail) « Une variation se reconnaît à son nom, même si le nom d'origine est long. » Où : PM/PartIntents.kt:153. Rouge : `Cherche18MorceauPartsModelTest#aVariationOfALongNameHasItsOwnName`.
11. **08** (détail) « Quand le fondu est déjà là, l'appli me dit qu'il est déjà là. » Où : APP/session/PartSheet.kt:165-169. Rouge : `Cherche18MorceauPartSheetTest#aFadeAlreadyThereIsNotSaidToLackACurve`.
12. **32** (détail) « L'aide dit : toucher un drapeau ouvre la feuille de la partie. » Où : APP/session/TimelineScreen.kt:904-920. Rouge : `Cherche18MorceauTimelineTest#theHelpSaysWhatATouchOnAFlagDoes`.

## Fichiers permis
`APP/session/{PartSheet,TimelineScreen,SessionScreen}.kt` ; `APP/ui/AppRoot.kt` (la construction des deux `SessionScreenUi` et la route de la ligne du temps, rien d'autre) ; `PM/PartIntents.kt` ; les tests rouges cités.
Neufs : textes `project-model/src/main/resources/i18n/*/c18_morceau_1.json` (14 langues) si un texte change ; `docs/audits/ultra/c18-morceau-1-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `RhythmViewModel.kt`, `Scenes.kt`, `StarterWizard.kt`, `I18n.kt`, `AppSpaces.kt`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté ni affaibli.

## Tests de fin
`:project-model:test` : PartIntentsTest, SongLanesFollowPartsTest, SongShapeEndingTest, `*I18nCatalogTest`. `:app:testDebugUnitTest` : PartSheetBarsPlusTest, F40SongTest, L28PartSheetEditAllTest, SessionSynthPartSheetTest, SessionSynthTimelineRenameTest, SessionSynthTimelineFitTest, SongArrangementTest, TimelineHitTest, TimelineLaneNamesTest, HelpCoverageTest, CountWordsTest, et Cherche18MorceauAppSheetTest Cherche18MorceauPartSheetTest Cherche18MorceauPartsModelTest Cherche18MorceauTimelineTest en entier (tous verts).
Puis `scripts/bench/garde-transverse.sh`, relecture neuve en dernier commit, `scripts/bench/pre-vol.sh` PRÊT. Un seul message au chef : « fini <sha> » ou « bloqué : … ».
