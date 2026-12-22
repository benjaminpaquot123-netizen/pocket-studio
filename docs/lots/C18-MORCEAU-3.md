# C18-MORCEAU-3 : les courbes, le mixeur, la chaîne pro

Rôle : CORRECTEUR. Branche `eq/c18-morceau-3`, partie de la tête d'intégration. Détail de chaque défaut (écran, gestes, cause) : `docs/audits/ultra/cherche-18/morceau.md`. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.
**Après :** REP-MIX, REP-T17-MIX, REP-T17-ANNULER, REP-AIDE et REP-APPROOT (`AutomationCard.kt`, `Console.kt`, `MixerScreen.kt`, `SimpleMix.kt`) ; REP-RVM, REP-T17-PARTAGE et REP-T17-PRISES, puis C18-MORCEAU-2 (`RhythmViewModel.kt`).

Préfixes : APP/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`. Les tests rouges existent déjà (branche `eq/cherche-morceau`) : les rejouer d'abord ; vert d'emblée = « déjà fait ». Les lignes citées sont celles du code figé `3d7ac8d15`.

## Défauts, dans l'ordre
1. **11** (gêne) « Je passe de Par partie à Boucle et je reviens : mes dessins sont toujours là. » Où : APP/rhythm/RhythmViewModel.kt:6399-6400. Rouge : `Cherche18MorceauCurvesTest#comparingWithTheLoopKeepsEachPartsDrawing`.
2. **12** (gêne) « Vider enlève le dessin que je vois, et la courbe garde ses réglages. » Où : APP/rhythm/RhythmViewModel.kt:6454. Rouge : `Cherche18MorceauCurvesTest#emptyingASongCurveKeepsItAlongTheSong`, `#emptyingAPartsCurveKeepsTheOtherParts`. Même fonction que T17-40 (REP-T17-ANNULER, l'avis de « Vider ») : garder cet avis.
3. **15** (gêne) « Un seul Annuler enlève le filtre et sa courbe. » Où : APP/rhythm/RhythmViewModel.kt:6434-6435. Rouge : `Cherche18MorceauCurvesTest#oneUndoTakesBackAFilterSweep`.
4. **23** (gêne) « Je déplace un effet : ce sont toujours ses réglages à lui qui restent ouverts. » Où : APP/mixer/EffectsBox.kt:195,310,313. Rouge : `Cherche18MorceauChainTest#theOpenEffectStaysOpenWhenMoved`.
5. **24** (gêne) « Un seul Annuler enlève toute la chaîne pro. » Où : APP/mixer/MasterPro.kt:135-144. Rouge : `Cherche18MorceauEffectsTest#theProChainIsOneUndoStep`. Une seule modification annulable pour 24 et 25.
6. **25** (gêne) « Après “Mettre la chaîne pro”, les quatre étages sont “en place”. » Où : APP/mixer/MasterPro.kt:139. Rouge : `Cherche18MorceauEffectsTest#theProChainWakesAStageThatReadsAbsent`.
7. **27** (gêne) « J'annule : ma référence revient et je l'entends. » Où : APP/mixer/MasterPro.kt:188. Rouge : `Cherche18MorceauEffectsTest#undoingTheReferenceTakenOutBringsItsSoundBack`.
8. **13** (détail) « Je lance le morceau depuis une partie : elle sonne comme quand je l'écoute depuis le début. » Où : PM/Automation.kt:356-378, APP/rhythm/RhythmViewModel.kt:4298. Rouge : `Cherche18MorceauCurvesModelTest#aCurveOverTheWholePartIsLeftAtItsLastPoint` (témoin vert : `#aLoopCurveIsLeftAtItsLastPoint`).
9. **14** (détail) « Quand je change d'outil, ma ligne commencée est oubliée. » Où : APP/mixer/AutomationCard.kt:899. Rouge : `Cherche18MorceauMixTest#aLineLeftHalfwayDoesNotEndAtTheNextTouch`, `#aLineLeftHalfwayIsNotAZonesFirstTouch`.
10. **16** (détail) « Dans Effets du pad, chaque pad porte le nom du son que j'y ai mis. » Où : APP/mixer/Console.kt:126, APP/mixer/MixerScreen.kt. Rouge : `Cherche18MorceauPadNamesTest#thePadsEffectsNameTheSoundOnThePad`. Même feuille que T17-78 (REP-T17-MIX).
11. **17** (détail) « Une piste muette a son vumètre à zéro, en Simple comme en Pro. » Où : APP/mixer/SimpleMix.kt:387. Rouge : `Cherche18MorceauMixTest#aMutedTracksMeterStaysDownInTheSimpleMix`.
12. **26** (détail) « L'ordre que je lis est l'ordre qui joue. » Où : APP/mixer/MasterPro.kt:137-141. Rouge : `Cherche18MorceauEffectsTest#theProChainIsInTheOrderItShows`.
13. **34** (détail) « Un réglage a le même chiffre partout. » Où : APP/mixer/EffectsPanel.kt:97, APP/mixer/EffectsBox.kt:448. Rouge : `Cherche18MorceauSendWordsTest#aSendOfTwentyNineReadsTwentyNine`.
14. **36** (détail) « En 3/4, le texte dit un tiers de mesure, ou ne dit rien. » Où : APP/mixer/AutomationCard.kt:609. Rouge : `Cherche18MorceauWaltzTest#aBeatOfAWaltzIsNotAQuarterOfItsBar`.

## Fichiers permis
`APP/mixer/{AutomationCard,Console,MixerScreen,SimpleMix,EffectsBox,EffectsPanel,MasterPro}.kt` ; `APP/rhythm/RhythmViewModel.kt` (courbes et effets, rien d'autre) ; `PM/Automation.kt` ; les tests rouges cités.
Neufs : textes `project-model/src/main/resources/i18n/*/c18_morceau_3.json` (14 langues) si un texte change ; `docs/audits/ultra/c18-morceau-3-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AudioTracksScreen.kt`, `PartIntents.kt`, `Effects.kt`, `I18n.kt`, le moteur C++. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté ni affaibli.

## Tests de fin
`:project-model:test` : TakesTest, AutomationZoneTest, `*I18nCatalogTest`. `:app:testDebugUnitTest` : T13AutomationDrawTest, CurvesFindTest, Tour9CurveDrawTest, Tour9AutomationFinishTest, WhatPlaysTest, InsertScenesVmTest, Tour9EffectAddTest, FxBrowseTest, L28TutoSendBoxTest, MasterProFreeTargetTest, SimpleModeUnchangedTest, AbSameLevelTest, F35MixTest, L02MixTest, SimpleMixTest, CountWordsTest, et Cherche18MorceauChainTest Cherche18MorceauCurvesModelTest Cherche18MorceauCurvesTest Cherche18MorceauEffectsTest Cherche18MorceauMixTest Cherche18MorceauPadNamesTest Cherche18MorceauSendWordsTest Cherche18MorceauWaltzTest en entier (tous verts).
Puis `scripts/bench/garde-transverse.sh`, relecture neuve en dernier commit, `scripts/bench/pre-vol.sh` PRÊT. Un seul message au chef : « fini <sha> » ou « bloqué : … ».
