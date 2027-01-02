# REP-TUTO-5 : rapport

Branche `eq/rep-tuto-5`, code testé `b37fee555` (têtes de REP-TUTO-4 127228d80 et de REP-BARRES 52eaa8817, et intégration 27794fe57, fusionnées).

| Défaut | État | Preuve |
|---|---|---|
| 1 T12-15 | tenté : sous la grille du tuto, le bouton s'appelle « Copier sur les mesures suivantes », comme la consigne ; la phrase d'état devient « Motif posé ! » | `RepTuto5PanelTest#theGridsCopyButtonBearsTheStepsWords` : rouge 04e01f91d, vert 828fc5c3a |
| 2 T17-77 | tenté : « ↓ n autres » en bas de la liste, et les familles en tête : Trap est à une touche (Hip-hop). Une phrase dit à quoi elles servent | `RepTuto5ChooserTest#theListSaysMoreStylesAreBelow`, `#trapIsOneTouchAway` : rouges 04e01f91d, verts 828fc5c3a |
| 3 T12-63 | déjà fait, vert d'emblée | `RepTuto5PanelTest#theFirstChineseCharacterIsWhole` |
| 4 TUTOA-38 | tranché, rien ne change : le mot entier et la place du titre l'emportent sur la taille égale. « Hoofdstukken » reste donc plus petit que « Kapitel » | `RepTuto5PanelTest#theChaptersLabelIsAWholeWordInEveryLanguage` garde le mot entier ; essai à 96 dp retiré : il rougissait `Tour6TutoPanelFitHeaderTest` |
| 5 TUTOA-59 | déjà fait, vert d'emblée ; le test lit la longueur dans le modèle, pas le compteur affiché | `RepTuto5BuildUpCounterTest#theGridCountsTheBarsTheTextSays` |
| 6 TUTOA-55 | 1re moitié (l'écran suivant tout de suite) déjà faite ; 2e tentée : TalkBack dit « Le tuto montre : … » avec le nom du contrôle entouré | `RepTuto5RingTest#doItOpensTheScreenAtOnce` ; `#theRingSaysWhatItShows` : rouge 04e01f91d, vert 828fc5c3a, noms complétés en 6d668edf8 |
| 7 TUTOB-39 | tenté : la bonne tonalité choisie, la feuille défile jusqu'à « Revenir au tuto » | `RepTuto5KeySheetTest#theWayBackComesIntoSight` : rouge 04e01f91d, vert 828fc5c3a |

## Tests
tests: *RepTuto5*, *.TutoTest, *T11N6OneCopyButtonTest, *RhythmHeadTutoTest, *L29TutoPanelWholeTest, *Tour9L15GridLineTest, *Tour9L14TutoPanelTest, *Tour6TutoPanelFitHeaderTest, com.pocketstudio.app.CountWordsTest, *TutoReadabilityBudgetTest, *TutoLot4Test, *Coquille2SeatTest, *ScreenScanTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto5BuildUpCounterTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto5ChooserTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto5KeySheetTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto5PanelTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto5RingTest.kt, docs/decisions/rep-tuto-5.md, docs/audits/ultra/rep-tuto-5-rapport.md, docs/audits/ultra/rep-tuto-5-relecture.md, project-model/src/main/resources/i18n/ar/tuto_rep5.json, project-model/src/main/resources/i18n/de/tuto_rep5.json, project-model/src/main/resources/i18n/en/tuto_rep5.json, project-model/src/main/resources/i18n/es/tuto_rep5.json, project-model/src/main/resources/i18n/hi/tuto_rep5.json, project-model/src/main/resources/i18n/id/tuto_rep5.json, project-model/src/main/resources/i18n/it/tuto_rep5.json, project-model/src/main/resources/i18n/ja/tuto_rep5.json, project-model/src/main/resources/i18n/ko/tuto_rep5.json, project-model/src/main/resources/i18n/nl/tuto_rep5.json, project-model/src/main/resources/i18n/pl/tuto_rep5.json, project-model/src/main/resources/i18n/pt-BR/tuto_rep5.json, project-model/src/main/resources/i18n/tr/tuto_rep5.json, project-model/src/main/resources/i18n/zh-CN/tuto_rep5.json
chemin: Tuto, bouton de copie sous la grille | test: RepTuto5PanelTest#theGridsCopyButtonBearsTheStepsWords
chemin: Tuto, consigne en chinois | test: RepTuto5PanelTest#theFirstChineseCharacterIsWhole
chemin: Tuto, étiquette « Chapitres » | test: RepTuto5PanelTest#theChaptersLabelIsAWholeWordInEveryLanguage
chemin: « J'apprends », liste des styles | test: RepTuto5ChooserTest#theListSaysMoreStylesAreBelow
chemin: « J'apprends », famille Hip-hop, Trap | test: RepTuto5ChooserTest#trapIsOneTouchAway
chemin: « J'apprends », petit écran à 100, 130 et 200 % | test: RepTuto5ChooserTest#aStyleShowsOnASmallScreen
chemin: « J'apprends », chaque famille | test: RepTuto5ChooserTest#noFamilyIsEmpty
chemin: Deep house, longueur de la montée | test: RepTuto5BuildUpCounterTest#theGridCountsTheBarsTheTextSays
chemin: Anneau du tuto, TalkBack | test: RepTuto5RingTest#theRingSaysWhatItShows
chemin: Anneau du tuto en arabe | test: RepTuto5RingTest#theWordsAreOnTheControlFromTheRightToo
chemin: « Je le fais », écran suivant | test: RepTuto5RingTest#doItOpensTheScreenAtOnce
chemin: Feuille de tonalité | test: RepTuto5KeySheetTest#theWayBackComesIntoSight
chemin: Feuille de tonalité à 130 % | test: RepTuto5KeySheetTest#theWayBackComesIntoSightAt130

Tout sur b37fee555, sauf mention :
- Appli : 719 tests, 139 sautés (tests des sièges et du banc surtout, aucun dans les fichiers du lot), 0 rouge. Dedans : `RepTuto5*`, tous les tests de fin de la fiche, `TutoJourneyPart1Test` (rejeux du tuto), `AccessibilityScanTest` (mixer_export, annoncé rouge, est vert ici), `Bench*`.
- `:project-model:test` entier : 1666 tests, 2 rouges hérités (voir plus bas).
- `garde-transverse.sh` entier : « 14 classes, 551 tests : VERT », mais le script sort en erreur : « ROUGE langues », à cause des seules clés orphelines (`KoreanRegisterTest`, nommé dans ce message, est vert).
- Robot du tuto : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-4.
- Self-test : vert : 391 verts, 0 rouge, 168 sautés.
- Orphelines : après `purge-orphans.py`, `I18nCatalogTest` est vert (13 tests) ; purge annulée.
- Capture regardée, non commitée : « J'apprends » en français.
- Avant, sur 828fc5c3a : `tuto.*`, `learn.*` et d'autres, 1004 tests, 2 rouges hérités (`Tour9L5bTutoWordsTest`).

controle: tuto-sweep | code testé: b37fee555 | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- `F58HindiSimpleTest` : hérité (texte de `rep_coupe.json`).
- `Tour9L5bTutoWordsTest` f088 et f098 : hérités, vus sur 828fc5c3a, non rejoués depuis.
- `I18nCatalogTest.noTranslationIsLeftUnused` : 8 clés orphelines d'autres lots, aucune de `tuto_rep5.json` : `home.json` « ▶ joue tout le morceau ; « ⟳ Boucler »… » ; `master.json` « %s LUFS · TP %s » ; `nav.json` « Pour partager : ⤴ tout en haut à droite… » ; `rep_rvm.json` « L'ancien reste tel quel… » ; `mode.json` « La basse qui couine de l'acid house, case par case » ; `ultra1z1.json` « L'appli sépare une chanson en 4 pistes… » ; `ultra3z5.json` « Pad Live a 4 pages de 16 pads… » ; `partage.json` « Le Mode simple (Réglages) n'en garde que quatre… ».
- T12-15 : dans le piano roll (`PianoRoll.kt`, vers 1948 et 1965, hors liste), le bouton dit encore « Copier ». Au chef de voir.
- TUTOA-55 : quelques étiquettes du registre sont des consignes, pas des noms ; l'anneau peut donc dire « Le tuto montre : Glisse pour poser » (`RhythmScreen.kt:994`, hors liste). La phrase est vérifiée dans l'arbre d'accessibilité, pas entendue avec TalkBack.
- TUTOB-39 : le bouton n'est pas visible à l'ouverture, seulement quand la bonne tonalité est choisie. Le test joue la feuille dans une simple boîte qui défile, pas dans la vraie feuille du bas.
- T17-77 : à 130 % sur un petit écran avec des cours en route, aucun style ne se voit à l'arrivée ; il faut défiler ou toucher une famille.
- Rouge vu puis réglé dans le lot : `ScreenScanTest` (écran `chooser`, 15 contrôles sans explication au lieu de 10) sur 6d668edf8 ; réglé en b37fee555 par la phrase, sans toucher à la liste des tolérances.
- Rien n'a été vu sur un téléphone, aucun siège joué, aucune traduction relue par un locuteur natif.
