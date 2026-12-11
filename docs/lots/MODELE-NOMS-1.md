# Lot MODELE-NOMS-1 (correcteur, branche eq/lot-modele-noms-1)

| Défaut | État | Preuve / cause |
|---|---|---|
| DIALOG-24 | fait | `ModeleNoms1Test.aTrackKeepsItsNameFromSimpleToPro` ; `DefaultNames.shown` passe par `I18n.named` (le nom du Mode pro, quel que soit le mode). |
| DIALOG-25 (analyse) | fait | `ModeleNoms1Test.theSameSongShowsTheSamePercentInBothModes` ; le Mode simple compte le % sur tout le parcours (`GuideReport.percent`). GuideViewModel lit `r.percent` : rien à y changer. |
| CMA-62 | bloqué `engine/src/main/java/com/pocketstudio/engine/NativeEngine.kt:861` | Modèle et moteur faits (`ModeleNoms1Test.aCurveKeepsItsEightBars`, host `modelenoms1_curve_over_eight_bars` ; `AutomationLane.STEPS` et `Automation::kSteps` = 128, tableaux fixes, rien d'alloué dans le callback ; `loopSteps` tient sur 8 bits). Reste : `setAutomationMode` coupe `loopSteps.coerceIn(0, 64)` côté appli (hors liste) ; passer à `AutomationLane.STEPS`. Commentaires « 64 » périmés : `AutomationCard.kt:144`, `Engine.cpp:1439`. |
| DIALOG-126 (reste) | bloqué | `DrumArrangement.withFillsAndCrashes` (DrumArrangement.kt:170) coupe une partie autour des mesures de fill/crash (scènes batterie d'une mesure) : plusieurs lignes « Refrain ». Une seule ligne demande de regrouper les morceaux consécutifs à l'affichage (SessionScreen.kt:417, app interdit) ou des scènes batterie de plusieurs mesures (Scenes.kt:229, GuideSong.kt:228, WizardMix.kt:645 et 844, hors liste). |
| SONS-01 | bloqué | Changer le texte de acidcore.json:128 (Fa♯/Do♯) casse la clé des traductions : `i18n/<14 langues>/tuto_techno.json:85` (clé = texte français ; l'anglais dit aussi F♯/C♯), fichiers hors liste. Autre voie : AcidScreen.kt:87 (app, interdit par la fiche). |

Note : `Engine.cpp:1439` garde un commentaire « 64 steps » (fichier hors liste, sans effet).
