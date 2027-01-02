# REP-TUTO-4 : rapport

Branche `eq/rep-tuto-4`, code testé `83a8d9b0e` (tête de REP-TUTO-3 a3214a542 fusionnée).

| Défaut | État | Preuve |
|---|---|---|
| 1 T17-30 | tenté : à l'arrêt, sur une autre partie, « départ » s'écrit à côté de la mesure | `RepTuto4PlayStripTest#stoppedOnAnotherPartItSaysTheNameIsTheStart` : rouge bfde4ffc, vert e880bdb5 |
| 2 DIALOG-61 | tenté : « Je le fais » dit « Ce geste se fait dans la partie « X ». », la partie choisie ne change pas ; la phrase s'efface quand la bonne partie est montrée | `RepTuto4TutoTest#doItSaysThePartItWorksInAndLeavesTheOneShown` : rouges bfde4ffc et 3aec421c2, verts e880bdb5 et 86556c21c |
| 3 TUTOB-35 | tenté | `RepTuto4PlayStripTest#aPartOutOfTheSongDoesNotReadAsAnother` : rouge bfde4ffc, vert e880bdb5 |
| 4 T12-64 | déjà fait, vert d'emblée | `RepTuto4TutoTest#chapterFiveBringsItsOwnScreenInChinese` |
| 5 TUTOB-48 | non pris, bloqué : `Tour6TutoCellsPanel100Test`, hors liste, exige les pointillés sur la grille d'une mesure à l'étape du kick, donc le contraire de la phrase d'acceptation. Code écrit (bfde4ffc, e880bdb5, 607ccb4e5, 4f9c416fd) puis retiré en 9528a46c0, avec son test | `Tour6TutoCellsPanel100Test` : rouge avec le code (4f9c416fd), vert sans |
| 6 DIALOG-91 | déjà fait, vert d'emblée | `RepTuto4TutoTest#theTempoIsBackAfterItsDemonstration` |
| 7 DIALOG-72 | tenté : les 7 textes trouvés rognés dans le panneau Guide s'écrivent en entier ; d'autres lignes gardent leur limite à une ligne | `RepTuto4GuidePanelTest#japaneseWhole`, `#turkishWhole` : rouge bfde4ffc, vert e880bdb5 |

## Tests
tests: *RepTuto4*, *Tour9TutoDoItLeavesTheGestureTest, *Tour8TutoGesturesDoItTest, *T11N20ChapterFiveTest, *GuideBarWholeTextTest, *Tour7Guide2LookTest, *Tour9PlayStripTest, *T14N7DoItShowsTheBarTest, *Tour6TutoCellsPanel100Test, com.pocketstudio.app.CountWordsTest, *TutoReadabilityBudgetTest, *TutoLot4Test, *Coquille2SeatTest
fichiers: app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto4TutoTest.kt, app/src/test/java/com/pocketstudio/app/guide/RepTuto4GuidePanelTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepTuto4PlayStripTest.kt, docs/decisions/rep-tuto-4.md, docs/audits/ultra/rep-tuto-4-rapport.md, docs/audits/ultra/rep-tuto-4-relecture.md, project-model/src/main/resources/i18n/ar/tuto_rep4.json, project-model/src/main/resources/i18n/de/tuto_rep4.json, project-model/src/main/resources/i18n/en/tuto_rep4.json, project-model/src/main/resources/i18n/es/tuto_rep4.json, project-model/src/main/resources/i18n/hi/tuto_rep4.json, project-model/src/main/resources/i18n/id/tuto_rep4.json, project-model/src/main/resources/i18n/it/tuto_rep4.json, project-model/src/main/resources/i18n/ja/tuto_rep4.json, project-model/src/main/resources/i18n/ko/tuto_rep4.json, project-model/src/main/resources/i18n/nl/tuto_rep4.json, project-model/src/main/resources/i18n/pl/tuto_rep4.json, project-model/src/main/resources/i18n/pt-BR/tuto_rep4.json, project-model/src/main/resources/i18n/tr/tuto_rep4.json, project-model/src/main/resources/i18n/zh-CN/tuto_rep4.json
chemin: Bande du haut, à l'arrêt sur une autre partie | test: RepTuto4PlayStripTest#stoppedOnAnotherPartItSaysTheNameIsTheStart
chemin: Bande du haut, partie absente du morceau | test: RepTuto4PlayStripTest#aPartOutOfTheSongDoesNotReadAsAnother
chemin: Bande du haut à 200 % | test: RepTuto4PlayStripTest#wholeWithBigText
chemin: Bande du haut en arabe à 200 % | test: RepTuto4PlayStripTest#wholeInArabicWithBigText
chemin: Tuto, « Je le fais » sur le geste d'une autre partie | test: RepTuto4TutoTest#doItSaysThePartItWorksInAndLeavesTheOneShown
chemin: Tuto, chapitre 5 en chinois | test: RepTuto4TutoTest#chapterFiveBringsItsOwnScreenInChinese
chemin: Tuto, démonstration du tempo | test: RepTuto4TutoTest#theTempoIsBackAfterItsDemonstration
chemin: Panneau Guide en japonais | test: RepTuto4GuidePanelTest#japaneseWhole
chemin: Panneau Guide en turc | test: RepTuto4GuidePanelTest#turkishWhole

- Appli, sur 83a8d9b0e : toutes les classes de `com.pocketstudio.app.tuto` et `com.pocketstudio.app.guide` sauf `TutoJourney*`, `*PlayStrip*`, `CountWordsTest`, `Coquille2SeatTest` : 820 tests, 89 sautés (sauts déjà présents), 2 rouges, dans `Tour9L5bTutoWordsTest` (voir plus bas).
- `:project-model:test` entier, sur 7b82f628 : 2 rouges, `F58HindiSimpleTest` et `I18nCatalogTest.noTranslationIsLeftUnused`. Rejoué sur c2de03f89 après `purge-orphans.py` (changement annulé ensuite) : 1666 tests, 1 sauté, 1 rouge, `F58HindiSimpleTest`. Aucun fichier de `project-model` n'a changé entre c2de03f89 et 83a8d9b0e.
- `garde-transverse.sh` entier, sur 83a8d9b0e : « 14 classes, 551 tests : VERT », mais le script sort en erreur : « ROUGE langues », à cause des clés orphelines.
- Robot du tuto, sur 83a8d9b0e : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-3.
- Parcours : `TutoJourneyPart1Test`, `Part2Test`, `Part3Test` et `TutoJourneyLoadedTest`, avec `Barre5PlayPositionTest`, `PlaySongFromStartTest`, `Tour11BarsWordTest` et `RepTuto4*`, verts sur 6a67f8b8a.
- `RepTuto3GridTest` et `RepTuto4*` rejoués et verts après la dernière fusion de REP-TUTO-3 (un test changé, aucun code de l'appli).
- Captures regardées, non commitées, sur e880bdb5 : bande et panneau du tuto en français (100 % et 200 %), arabe (200 %), allemand (130 %) ; panneau Guide en japonais et en turc.

controle: tuto-sweep | code testé: 83a8d9b0e | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- `F58HindiSimpleTest` : hérité, annoncé par la consigne. `AccessibilityScanTest` mixer_export, annoncé aussi, n'a pas été joué à part.
- Clés orphelines d'autres lots, donc `I18nCatalogTest.noTranslationIsLeftUnused` rouge : `master.json` « %s LUFS · TP %s » ; `mode.json` « La basse qui couine de l'acid house, case par case » ; `ultra1z1.json` « L'appli sépare une chanson en 4 pistes… » ; `ultra3z5.json` « Pad Live a 4 pages de 16 pads, A à D : … ». Aucune de `tuto_rep4.json`.
- `Tour9L5bTutoWordsTest#f088ArabicSoundNamesAreMusicWords` et `#f098TurkishUnderTheSliderReadsRight` : rouges non annoncés. Les mots refusés viennent de REP-TUTO-3 : « الكلاب » dans `ar/tuto_rep3.json` (02ae0274c), « Sürgünün altında » dans les tutos turcs (a6e78be90). Textes hors liste, non touchés.
- Rouge vu puis réglé par REP-TUTO-3, pas par ce lot : `TutoJourneyLoadedTest` et les 25 parcours de `TutoJourneyPart1Test` tombaient à l'étape `ready` (« ticked once done: not in time ») sur 0c9311ce3 : le robot touchait « C'est fait » dans les 500 ms de la garde du double toucher (8627cade7). Corrigé par bb3272e3, fusionné ici.
- Restes de la relecture neuve, lus dans le code et non reproduits, non corrigés : une gêne, `elsewhere` (`TutoController.kt:812`) compare le nom de la partie sans accepter son nom traduit, donc « Je le fais » peut rester muet si la partie porte ce nom traduit ; des détails : la phrase peut rester si l'on retouche « Je le fais » juste après être passé dans la bonne partie, ou se mêler au « Bravo » ; sur la page Live, « départ » peut nommer une partie que le ▶ de cette page ne jouera pas. T12-64 est prouvé par la destination demandée, pas par l'écran affiché. Liste entière : `rep-tuto-4-relecture.md`.
- TUTOB-48 reste à faire (voir le tableau).
- En allemand à 130 %, panneau du tuto déplié, la phrase « Ce geste se fait dans la partie… » s'arrête en route, la suite par « Weiterlesen » (mécanisme existant). La ligne repliée est entière en français et en arabe.
- Commits : le vert e880bdb5 a aussi ajusté un test rouge (morceau de test à parties de 16 mesures au plus). Le vert 4f9c416fd a rendu stable `chapterFiveBringsItsOwnScreenInChinese`, qui dépendait de la vitesse de la machine : il touche « Suivant » une seconde fois.
- Une fusion de l'intégration a demandé de garder les lignes des deux côtés dans `docs/audits/registre-echecs.tsv`.
- Rien n'a été vu sur un téléphone, aucun siège joué, aucune traduction relue par un locuteur natif.
