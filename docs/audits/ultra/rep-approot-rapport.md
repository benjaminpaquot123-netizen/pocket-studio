# Rapport du lot REP-APPROOT (correcteur)

Branche `eq/rep-approot`, partie de `eq/rep-mots`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Tous les tests ci-dessous sont dans `RepApprootRougesTest`, écrits par REP-ROUGES-APPROOT : rouges avant, verts après.

| Défaut | État | Preuve |
|---|---|---|
| T12-01 | tenté | t12_01_homeDuringAnExportSaysWhatBecomesOfIt |
| T12-40 | tenté | t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem |
| T17-49 | tenté | t17_49_theGreyTimelineSaysAddAPartFirst |
| T17-74 | tenté | t17_74_goToTheSongShowsTheVoiceJustLaid |
| T17-50 | tenté | t17_50_theSeparationCardAtHomeShowsTheRemix |
| T17-66 | tenté, un test ancien hors liste reste rouge | t17_66_theVoicePageOpenedAndLeftAddsNothing ; voir « Ce qui n'est pas vert » |
| T17-75 | tenté | t17_75_myLibraryShowsTheSynthSoundsIKept |
| T17-70 | tenté | t17_70_myProjectsInTwoTouchesOfTheThumb |
| T12-68 | tenté | t12_68_theTakeSaysTheLoopGotLonger |
| T17-25 | tenté | t17_25_stopAndCancelStayPutWhenTheTakeStarts |
| T17-21 | tenté | t17_21_openedOnTheFavouritesOneBackCloses, t17_21_aFolderIWentIntoGoesUpOnBack (vert avant et après) |
| T12-37 | déjà fait | t12_37_goingHomeStopsTheTake, t12_37_leavingTheAppStopsTheTakeOrSaysSo, verts sans toucher à l'appli |
| REV-L1157 | déjà fait | revL1157_theProBarStaysPutFromTabToTab, vert sans toucher à l'appli |
| T12-35 | bloqué | `eq/rep-accueil` n'est pas finie (tête 3964eb35, sans relecture) ; rien n'a été changé pour ce point |

## Ce qui n'est pas vert

- `RepApprootRougesTest#t12_35_aStarOnEverySynthSound` : T12-35, bloqué. Pour la suite : `RhythmViewModel.kt` (interdit) ne sait garder que le son en cours ; garder une autre tuile demande de l'appliquer d'abord, ou une fonction neuve.
- `SimpleModeAuditTest#theVoiceHasItsWayIn`, ligne 56 : exige une piste audio dès l'ouverture de la page voix, le contraire de T17-66. Rouge causé par ce lot. Le fichier n'est pas dans la liste : non touché. Changement attendu : `1` devient `0`, comme `RecordVoiceWaysTest`.
- Hérités, annoncés par la fiche d'ouverture : `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`, `F58HindiSimpleTest`, `I18nCatalogTest.noTranslationIsLeftUnused`.
- Clés orphelines : 4 (56 lignes sur 14 langues), aucune de ce lot, dans `master.json`, `mode.json`, `ultra1z1.json`, `ultra3z5.json`. `I18nCatalogTest` est vert après `purge-orphans.py` (essai annulé).

## Mesuré

- Tests ciblés, `:project-model:test` en entier (1627 tests avec les premiers de l'appli) et tests voisins : seuls les rouges ci-dessus.
- `garde-transverse.sh` : 14 classes, 551 tests, verts ; sa partie langues est rouge sur les seules clés orphelines.
- Captures 360 × 780 dp des écrans touchés regardées en entier, non commitées. Vu et repris : le point rouge de la prise n'était plus en face de son texte.

## Pas vérifié

Rien n'a été vu sur un téléphone ; les textes neufs dans les 14 langues n'ont pas été relus par un natif ; les écrans touchés n'ont pas été regardés en paysage ni à 200 %.

tests: --tests '*RepApproot*' --tests '*L17StructureSwitchTest' --tests '*Tour9TabsWholeTest' --tests '*SeparationProgressLinkTest' --tests '*RecordVoiceWaysTest' --tests '*Barre4ProjectsAtThumbTest' --tests '*PlusSameInBothModesTest' --tests '*F08PlusOpensAtTopTest' --tests '*TakeLoopTest' --tests '*Zone3Round3LogicTest' --tests '*ShelfBrowserTest' --tests '*Restes3SliderFavoriteTest' --tests '*SimpleMelodyTest' --tests '*TakeLoopLineTest' --tests '*C01NothingMovesTest'

fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt, app/src/test/java/com/pocketstudio/app/nav/RecordVoiceWaysTest.kt, app/src/test/java/com/pocketstudio/app/RepApprootRougesTest.kt, project-model/src/main/resources/i18n/*/rep_approot.json, docs/decisions/rep-approot.md, docs/audits/ultra/rep-approot-rapport.md, docs/audits/ultra/rep-approot-relecture.md

chemin: retour à l'accueil pendant un export | test: RepApprootRougesTest#t12_01_homeDuringAnExportSaysWhatBecomesOfIt
chemin: Mix en mode Pro, tranches | test: RepApprootRougesTest#t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem
chemin: Structure, « Ligne du temps » grisée | test: RepApprootRougesTest#t17_49_theGreyTimelineSaysAddAPartFirst
chemin: Structure, Parties, « Aller au morceau » | test: RepApprootRougesTest#t17_74_goToTheSongShowsTheVoiceJustLaid
chemin: Accueil, carte « Séparation… » | test: RepApprootRougesTest#t17_50_theSeparationCardAtHomeShowsTheRemix
chemin: Plus, « Enregistrer ma voix » | test: RepApprootRougesTest#t17_66_theVoicePageOpenedAndLeftAddsNothing
chemin: Plus, « Ma bibliothèque » | test: RepApprootRougesTest#t17_75_myLibraryShowsTheSynthSoundsIKept
chemin: Plus en mode Simple, « Mes projets » | test: RepApprootRougesTest#t17_70_myProjectsInTwoTouchesOfTheThumb
chemin: Clavier, prise en cours | test: RepApprootRougesTest#t12_68_theTakeSaysTheLoopGotLonger
chemin: Pistes audio, décompte et prise | test: RepApprootRougesTest#t17_25_stopAndCancelStayPutWhenTheTakeStarts
chemin: fiche des sons, Retour depuis Favoris | test: RepApprootRougesTest#t17_21_openedOnTheFavouritesOneBackCloses
chemin: fiche des sons, Retour depuis un dossier | test: RepApprootRougesTest#t17_21_aFolderIWentIntoGoesUpOnBack
