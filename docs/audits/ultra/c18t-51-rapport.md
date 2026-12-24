# C18T-51 : menus des cases du Live, douze défauts

État : tenté (douze sur douze : les onze de la fiche et AIL-50), à constater par un testeur neuf. Déjà faits : aucun. Non pris : aucun. Clé orpheline : la seule demandée est retirée.

tests: --tests '*C18t51*' --tests '*C18t38*' --tests '*LiveScreenTest' --tests '*LiveDockTest'

fichiers: app/src/main/java/com/pocketstudio/app/live/LiveCellMenu.kt, app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/live/LiveNotes.kt, app/src/main/java/com/pocketstudio/app/live/LiveRemixCellMenu.kt, app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/test/java/com/pocketstudio/app/audit/C18t51BarsTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51CaseTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51NotesTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51PanelTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51PassageTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51ScrimTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51TitleTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t51WholeSongTest.kt, docs/decisions/c18t-51.md, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/zh-CN/song.json, docs/audits/ultra/c18t-51-rapport.md, docs/audits/ultra/c18t-51-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_08.json project-model/src/main/resources/i18n/*/c18t_09.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_14.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_20.json project-model/src/main/resources/i18n/*/c18t_38.json project-model/src/main/resources/i18n/*/c18t_39.json project-model/src/main/resources/i18n/*/c18t_48.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Défauts

- C18-live-43 : Téléphone couché, chaque choix du menu se voit en entier et se touche.
corrige: C18-live-43 | gravité: mineur
chemin: Live, menu d'une case vide, téléphone couché | test: C18t51CaseTest#theEmptyCellMenuFitsLyingDown
chemin: Live, menu d'une case vide, téléphone debout | test: C18t51CaseTest#theEmptyCellMenuFitsStanding

- C18-langues-11 : En allemand à 360 dp, je lis la consigne de copie en entier.
corrige: C18-langues-11 | gravité: mineur
chemin: Live, copie en cours, allemand | test: C18t51BarsTest#copyingACellSaysWhereToPutIt

- C18-langues-10 : Je lis la phrase jusqu'à « pour arrêter », en allemand et en français à 130 %.
corrige: C18-langues-10 | gravité: mineur
chemin: Live, case qui enregistre, allemand | test: C18t51BarsTest#recordingACellSaysHowToStop_german
chemin: Live, case qui enregistre, français à 130 % | test: C18t51BarsTest#recordingACellSaysHowToStop_frenchLargeText

- C18-live-38 : La mesure écrite est celle que j'ai choisie, en 3 temps aussi.
corrige: C18-live-38 | gravité: mineur
chemin: Live, menu d'une case de la chanson, 3 temps | test: C18t51PassageTest#aPassageInThreeFourSaysTheBarItStartsAt
chemin: Live, menu d'une case de la chanson | test: C18t51PassageTest#aPassageCutOnTheSampleSaysItsBar

- C18-live-39 : Je change la piste du passage : sa longueur ne bouge pas.
corrige: C18-live-39 | gravité: mineur
chemin: Live, menu d'une case de la chanson | test: C18t51PassageTest#anotherStemKeepsTheLengthOfThePassage

- C18-live-42 : La brique porte le nom du passage qu'elle joue, et plus aucun nom quand il s'en va ; le nom que j'ai écrit moi-même ne bouge pas.
corrige: C18-live-42 | gravité: mineur
chemin: Live, un autre passage dans la case | test: C18t51CaseTest#anotherPassageRenamesTheBrick
chemin: Live, le passage s'en va | test: C18t51CaseTest#noPassageNameStaysOnTheEmptyBrick
chemin: Live, un passage après toute la chanson | test: C18t51CaseTest#aPassageAfterTheWholeSongNamesTheBrick
chemin: Live, brique avec des notes | test: C18t51CaseTest#aBrickWithNotesFollowsItsPassageToo
chemin: Live, nom écrit à la main | test: C18t51CaseTest#theNameWrittenByHandStays

- V1-043 : J'ouvre la Montée : tous les boutons de bruit sont visibles sous le curseur, pas seulement « Drop ».
corrige: V1-043 | gravité: mineur
chemin: Live, Effets, Montée | test: C18t51PanelTest#theNoiseButtonsAreAllSeen
chemin: Live avec un morceau, Effets, Montée | test: C18t51PanelTest#theNoiseButtonsAreAllSeenWithASong
chemin: Live, Effets, Montée, petit téléphone | test: C18t51PanelTest#theNoiseButtonsAreAllSeenOnASmallPhone
chemin: Live, Effets, Montée, grand téléphone | test: C18t51PanelTest#theNoiseButtonsAreAllSeenOnATallPhone

- C18-live-115 : Avec TalkBack, le fond du menu dit « Fermer », case vide ou pleine.
corrige: C18-live-115 | gravité: mineur
chemin: Live, menu d'une case pleine | test: C18t51ScrimTest#theFullCellMenusScrimIsSaid
chemin: Live, menu d'une case vide | test: C18t51ScrimTest#theEmptyCellMenusScrimIsSaid

- C18-live-116 : Ce que je choisis en dernier reste : la case joue toute la chanson.
corrige: C18-live-116 | gravité: mineur
chemin: Live, « Toute la chanson ici » pendant une coupe | test: C18t51WholeSongTest#theWholeSongAskedDuringACutStays

- C18-live-31 : Je retrouve mon clavier comme je l'ai laissé.
corrige: C18-live-31 | gravité: mineur
chemin: Live, Notes, un autre onglet, Notes | test: C18t51NotesTest#theKeyboardChosenStaysAfterAnotherTab

- V1-234 : J'ouvre les réglages d'un effet : au moins quatre rangées sont visibles d'un coup.
corrige: V1-234 | gravité: mineur
chemin: Live, Effets, réglages | test: C18t51PanelTest#theSettingsShowFourRows
chemin: Live avec un morceau, Effets, réglages | test: C18t51PanelTest#theSettingsShowFourRowsWithASong
chemin: Live, Effets, réglages, petit téléphone | test: C18t51PanelTest#theSettingsShowFourRowsOnASmallPhone
chemin: Live, Effets, réglages, grand téléphone | test: C18t51PanelTest#theSettingsShowFourRowsOnATallPhone
chemin: Live, Effets, fermer les réglages | test: C18t51PanelTest#theSettingsCloseByTheirButton

- AIL-50 : En allemand, le titre des effets se lit en entier.
corrige: AIL-50 | gravité: mineur
chemin: Live, Effets, allemand | test: C18t51TitleTest#theEffectsTitleIsWholeInGerman

- Clé orpheline « Basse arrêtée : relance-la depuis la colonne Acide. » (reste de C18T-38) : retirée des 14 `song.json`.

## Test ancien remplacé

Aucun.

## Ce qui n'est pas vert

- I18nCatalogTest#noTranslationIsLeftUnused : 10 clés orphelines d'autres lots (5 dans `home.json`, 1 dans chacun de
  `model.json`, `record.json`, `padlive.json`, `ultra1_export.json`, `ultra2z5.json`). C'est le seul rouge des 1873
  tests de `:project-model:test` et de la garde transverse (48 classes, 754 tests de l'appli, 0 rouge).
- Self-test du banc sur `0e3eb6dfe` : vert, 391 verts, 0 rouge, 0 en quarantaine, 168 sauts connus. La garde transverse a tourné sur
  `fd2eb19b1` : depuis, seuls deux tests `C18t51*` et les textes ont changé, rejoués verts.
- Non lancés ici : la CI, et `CaptureMatrix` (Pad Live non touché).
- Preuve rouge : 30 tests, 23 rouges avant la correction, 7 témoins verts. Le test de C18-live-116, trop indulgent au
  départ, a été refait : il rougit quand la coupe abandonnée a le droit d'arriver.

## Limites et points voisins, hors du lot

- Enlever la chanson du projet laisse le nom du passage sur sa brique (ancien). Proposition, dans `RhythmViewModel.kt`
  (interdit ici) : `clearRemix` rend leur nom aux briques comme `clear` le fait dans `LiveRemixCells.kt`.
- Une brique qui a pris le nom de la chanson, puis reçu des notes, garde ce nom quand on y met un passage.
- Un passage coupé en 4 temps, rouvert dans un projet passé en 3 temps, se relit en mesures de 3.
- Une coupe abandonnée tard laisse un fichier son, que le ménage habituel enlève.
- Réglages d'un effet : toucher le titre juste au-dessus d'une pastille la choisit (le doigt garde 48 dp).
- Le clavier gardé est prouvé au changement d'onglet ; la rotation n'a pas de test.
- Le menu couché est vérifié à 47,5 dp visibles par choix, pour l'arrondi.
- Anciens, vus sur les captures : « REC » coupé dans une petite case qui enregistre, panneau ouvert ; le chevron de
  défilement des réglages est un peu plus haut que le centre des pastilles (`fadingHorizontalScroll`).
- Décisions : `docs/decisions/c18t-51.md`.
