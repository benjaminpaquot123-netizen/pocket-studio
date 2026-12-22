# REP-AIDE : rapport

Branche `eq/rep-aide`, code `b7d75a9b`, partie de `eq/paquet-43`, intégration `313705d3` fusionnée. États : « tenté », à constater par un testeur neuf.

| Défaut | État | Rouge → vert | Test qui le garde |
|---|---|---|---|
| T12-75 | tenté | 66779327, 452e31af → a7246ee7 | `RepAideHelpLabelsTest` (16 écrans) |
| T17-80 | tenté | 452e31af → a7246ee7 ; f7d6499e → 583cc950 ; afb20542 → 9938ec25 | `RepAideHelpLabelsTest` : un cadre = une étiquette, jamais coupée, aussi à 130 % |
| SEA-59 | tenté | 8763482d → 31ef917c | `RepAideTargetTest#aLoopsTargetNeverSpeaksOfTheWholeSong`, `#theHelpOfALoopSpeaksOfTheLoop` |
| DIALOG-139 | tenté | 8763482d → 31ef917c | `RepAideTargetTest#theHelpWhereOneExportsNamesOnlyTheTargetsOffered` |
| REV-L1193 | tenté ; la partie « Autres fichiers » est déjà faite | 8763482d → 31ef917c | `RepAideGuideOpensTest#theGuidesOpenLineSaysWhereItLeads`, `RepAideWordsTest#theSimpleMixSaysPutEverythingBackToNormal` ; déjà fait : `RepMixOtherFilesTest` |
| L-C1 | tenté | aucun : un commentaire de code seulement | aucun |
| T17-113 | tenté | 8763482d → 31ef917c | `RepAideWordsTest#theGlossaryExplainsTheCutoff` |
| T17-127 | tenté | 8763482d → 31ef917c | `RepAideWordsTest#theRemixHelpNamesTheButtonsAsWritten` |
| LP-11 | déjà fait : vert d'emblée | aucun | `RepAideHelpLabelsTest#liveFrench`, `#liveDutch` |
| L-C4 | tenté | 8763482d → 31ef917c | `RepAideListenCloseTest#closingRightAfterListenLeavesNothingPlaying` |
| L-C11 | tenté | 8763482d → 31ef917c | `RepAideWordsTest#theBrickHelpOnScreenFollowsTheMode` |
| AIDE-MESURE | tenté | 8763482d → 31ef917c | `RepAideTargetTest#theMixPlayingSaysToWaitForTheMeasure`, `#theSharePagePlayingSaysToWaitForTheMeasure` |
| AIDE-CRETE | tenté | 8763482d → 31ef917c | `RepAideTargetTest#thePeakIsWrittenTheSameWayEverywhere` |

En plus : « Tout remettre à normal » tient entier avec une police à 200 % (0d8dc490).

## Contrôles de fin, sur b7d75a9b (le 2026-12-22)

- Tests ciblés de la fiche et pré-vol « textes » : 21 classes jouées, 19 vertes ; les 2 rouges (`I18nCatalogTest`, `Coquille2SeatTest#n2`) sont expliqués plus bas. 1 test sauté, ancien.
- `garde-transverse.sh` : VERT (14 classes, 551 tests) ; sa ligne « langues » est rouge à cause des seules clés orphelines.
- Self-test du banc : vert, 391 verts, 0 rouge, 168 sautés ; juge du chantier : 385 écarts.
- `:project-model:test` entier : joué sur `deda58d3`, pas rejoué depuis (seuls `Spotlight.kt`, son test et des textes de `docs/` ont changé) : 1 627 tests, 2 rouges, expliqués plus bas.

Puis les corrections de REP-MIX (`6c16760c`) et de REP-PARTAGE (`be9db085`) fusionnées sans conflit : `8422d182`. Rejoués dessus : les mêmes tests ciblés et « textes », 21 classes, 131 tests, les 2 mêmes rouges. Pas rejoués dessus : `garde-transverse.sh`, le self-test et `:project-model:test` entier.

## Clés orphelines (3, dans les 14 langues ; non retirées, l'entrée du paquet les purge)

- `master.json` : « %s LUFS · TP %s »
- `ultra1z1.json` : « L'appli sépare une chanson en 4 pistes (batterie, basse, voix, le reste)… »
- `ultra3z5.json` : « Pad Live a 4 pages de 16 pads, A à D : … »

## Ce qui n'est pas vert ou pas mesuré

- `I18nCatalogTest.noTranslationIsLeftUnused` : rouge à cause des trois clés ci-dessus, seul rouge admis par la fiche.
- `F58HindiSimpleTest` : rouge hérité de REP-COUPE, réparé dans `82f8a85c0`.
- `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : rouge hérité (REP-CI-42).
- Placement des étiquettes : 95 ms en médiane, 209 ms pour neuf fois sur dix, 444 ms au pire, sur 35 passes de la JVM de test. Pas mesuré sur un téléphone : ce calcul se fait sur le fil d'affichage, une saccade est possible.
- Écran plein : l'étiquette peut s'éloigner de son bouton, avec un trait. Les tests admettent 120 px au plus, 180 px avec une police à 130 % (tablette comprise) ; le code, lui, n'a pas de borne. À 200 %, rien n'est mesuré.
- Une étiquette peut encore se poser sur le bout de la barre du Guide si aucune autre place n'est proche ; aucun test ne le mesure.
- Un mot plus large que 150 dp serait partagé sur deux lignes, sans tiret (défaut ancien, jamais vu dans les tests).
- Les textes neufs des 14 langues n'ont été relus par aucune personne dont c'est la langue.

## Hors de la liste, à trancher par le chef

- `FrenchWords.kt` l. 34, 37 et 38 : entrées mortes ; `L34WordsTest` l. 91 à 95 vérifie encore les vieux mots.
- `AutomationCard.kt:566` dit encore « Voir le réglage », alors que le Guide dit « Ouvrir l'écran du réglage ».

## Pour le portail
tests: *RepAide*, *RepMix*, *RepPartage*, *HelpLabels*Test, *Tour5AppProof4Test, *BugReportFlowTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt, app/src/main/java/com/pocketstudio/app/learn/LearnLayer.kt, app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt, app/src/main/java/com/pocketstudio/app/help/Glossary.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, ui-components/src/main/java/com/pocketstudio/ui/Help.kt, app/src/test/java/com/pocketstudio/app/human/Tour5AppProof4Test.kt, app/src/test/java/com/pocketstudio/app/**/RepAide*Test.kt, project-model/src/main/resources/i18n/*/rep_aide.json, docs/decisions/rep-aide.md, docs/audits/ultra/rep-aide-rapport.md, docs/audits/ultra/rep-aide-relecture.md
chemin: Structure, étiquettes d'aide | test: RepAideHelpLabelsTest#structureDutch
chemin: Live, étiquettes d'aide | test: RepAideHelpLabelsTest#liveFrench
chemin: Mix, volume visé | test: RepAideTargetTest#theMixPlayingSaysToWaitForTheMeasure
chemin: Partager, volume visé | test: RepAideTargetTest#theSharePagePlayingSaysToWaitForTheMeasure
chemin: Guide, ligne d'ouverture | test: RepAideGuideOpensTest#theGuidesOpenLineSaysWhereItLeads
