# Tour 13 : lot MIX-EXPORT (rapport)

Branche : `eq/mix-export`, depuis `origin/ccr-80af1a1b-mn0wec` (fusionnée de nouveau à 44b34781).

## Corrigés (tentés, rouge puis vert)

corrige: P-G1 | gravité: grave | rejeu impossible : le siège COMPO PRO du tour 12 composait un morceau entier hors des sièges rejouables du banc (aucun start.txt ni journal de gestes) ; le geste est rejoué par T13AutomationDrawTest (glissé et ligne en deux touches depuis le bord de l'échelle). Tenté ; cause supposée : la première touche tombait sur l'échelle « 100 % / 0 % » à gauche de la courbe.
corrige: S-G4 | gravité: grave | rejeu impossible : le siège Ad du tour 12 n'est pas gardé dans le dépôt (aucun start.txt ni journal sous docs/audits/ultra/sieges/) ; le geste est rejoué par T13MixFaderScrollTest (police 130 %, glissé qui tombe sous le plafond ou sur le vumètre). Tenté ; cause supposée : la zone de prise du plafond (32 dp) débordait sur le fader ; ramenée à 20 × 21 dp dans `Console.kt` (capDrag).
- S-g11 (gêne) : preuve T13MixFaderScrollTest (le badge FX d'une piste ouvre ses effets, `Console.kt`)
- S-g1 (gêne) : preuve T13AutomationDrawTest
- P-g11 (gêne) : preuve T13AutomationCountTest
- P-g14 (gêne) : preuve T13MyFilesSizeTest
- S-g19 (gêne) : preuve T13StemNamesTest
- P-g16 (gêne) : preuve T13StemNamesTest
- S-g20 (gêne) : preuve T13StemBitsTest


## Demandes (hors de ma liste de fichiers)

- S-g21 : le projet du tuto n'a pas de style ; la puce affiche −9 alors que drill.json dit −8,5 (à régler côté tuto / AppRoot).
- P-g13 : `RhythmViewModel.kt` (vers 11532) et `ShareSheet.kt` prennent `p.name`, pas le nom tapé.
- P-g15 : `ShareSheet.kt:785`, `SimpleTargetPicker` filtre « Désactivée » (`.filter { it != OFF || it == pick.choice }`) ; les sélecteurs Pro (MasterLoudness, panneau Mix) la montrent toujours.
- P-g18 : l'interface des inserts est dans `EffectsBox.kt` et `Console.kt` (EffectsPanel.kt n'en a pas).

## Laissé de côté

- P-g17 (export arrêté à 62 %) : pas prouvé. La barre vient du rendu natif (`RhythmViewModel`, hors liste) ; pour un mix WAV, toute la barre est le rendu, et StallWatch annule un rendu vraiment figé. Probable lenteur du processeur du banc : à mesurer sur le téléphone.

## Notes

- `EightAudioTracksTest.kt:110` : vérifie le nom exact du fichier de la 7e piste audio (« audio-7 »), au lieu de l'ancien mot technique (S-g19).
- `Console.kt` ajouté à ma liste par le chef (message du 2026-12-03) pour S-G4 et S-g11.
- Suites de la relecture : un avertissement « Le son risque de saturer » s'affiche quand 16 ou 24 bits sont choisis sans limiteur (T13StemBitsTest#sg20_fewerBitsWithoutALimiterWarnOfClipping) ; le badge « Ce qui bouge » d'une piste ne compte plus une courbe vide (T13AutomationCountTest) ; les courbes restent de gauche à droite en arabe aussi (enveloppe `LeftToRight` déjà là, pas un défaut : T13AutomationDrawTest#pG1_aTouchInTheCurvesMiddleSetsItsMiddleCellRightToLeft) ; le nom de fichier des pistes en minuscules (`lowercase()` de Kotlin, indépendant de la langue) : pas un défaut.
- Recensement : le résumé replié « 48 kHz · 24 bits » de « Fichier final » est à 3,63:1 (CONTRAST), style existant, non touché ; les captures du lot sont hors recensement (classe `T13MixExportShots`).
- Captures (360 dp, 100 % et 130 %, regardées en entier) : `app/screenshots/t13_stems_file*.png`, `t13_automation*.png`, `t13_my_files*.png`.

tests: com.pocketstudio.app.mixer.T13MixFaderScrollTest com.pocketstudio.app.mixer.T13AutomationDrawTest com.pocketstudio.app.mixer.T13AutomationCountTest com.pocketstudio.app.export.T13MyFilesSizeTest com.pocketstudio.app.rhythm.T13StemNamesTest com.pocketstudio.app.export.T13StemBitsTest com.pocketstudio.app.rhythm.EightAudioTracksTest

## Chemins

chemin: Mix › Courbes, ligne sur une courbe du morceau | test: T13AutomationDrawTest#pG1_aLineSlidOverASongCurveDrawsTheRamp
chemin: Mix › Courbes, ligne en deux touches | test: T13AutomationDrawTest#pG1_aLineByTwoTouchesOnASongCurveDrawsTheRamp
chemin: Mix › Courbes, trait depuis le bord de l'échelle | test: T13AutomationDrawTest#pG1_aLineStartedOnTheScaleEdgeDrawsTheRamp
chemin: Mix › Courbes, trait penché sur une partie | test: T13AutomationDrawTest#sG1_aSlantedStrokeUpAPartCurveDrawsAndThePageStaysPut
chemin: Mix › Courbes, trait rapide et raide | test: T13AutomationDrawTest#sG1_aQuickSteepStrokeDrawsAndThePageStaysPut
chemin: Mix › Courbes, trait depuis le bord (Simple) | test: T13AutomationDrawTest#sG1_aStrokeFromTheScaleEdgeDrawsAndThePageStaysPut
chemin: Mix, compteur des courbes qui bougent | test: T13AutomationCountTest#oneCurveDrawnAndOneLeftEmptyCountsOne
chemin: Mix, aucune courbe dessinée | test: T13AutomationCountTest#onlyEmptyLanesCountNothing
chemin: Partager › Mes fichiers, taille | test: T13MyFilesSizeTest#pg14_aWavOf69MbReads69MbNot1Kb
chemin: Exporter › Pistes séparées, noms des fichiers | test: T13StemNamesTest#sg19_eachTrackFileIsNamedAfterItsTrackWithItsAccents
chemin: Exporter › Pistes séparées, deux pistes du même nom | test: T13StemNamesTest#pg16_twoTracksOfOneNameStillGiveTwoFiles
chemin: Exporter › Pistes séparées › Fichier final, Bits | test: T13StemBitsTest#sg20_twentyFourBitsChosenStaysShownAndKeptForStems
chemin: Mix › Pro, glisser la page sous un plafond (130 %) | test: T13MixFaderScrollTest#sG4_aSlideLandingJustUnderTheCapScrollsAndMovesNoFader
chemin: Mix › Pro, glisser la page sur le vumètre (130 %) | test: T13MixFaderScrollTest#sG4_aSlideLandingOnTheMeterAtTheCapsHeightScrollsAndMovesNoFader
chemin: Mix › Pro, glisser le plafond | test: T13MixFaderScrollTest#sG4_aSlideFromTheCapStillMovesTheFader
chemin: Mix, toucher FX d'une piste | test: T13MixFaderScrollTest#sg11_aTouchOnAStripsEffectsBadgeOpensItsEffects
chemin: Exporter › Pistes séparées › Fichier final, 24 bits sans limiteur | test: T13StemBitsTest#sg20_fewerBitsWithoutALimiterWarnOfClipping
chemin: Mix, piste avec une courbe vide | test: T13AutomationCountTest#aStripWithOnlyAnEmptyLaneShowsNoMovingBadge
chemin: Mix › Courbes, touche au milieu (arabe) | test: T13AutomationDrawTest#pG1_aTouchInTheCurvesMiddleSetsItsMiddleCellRightToLeft
