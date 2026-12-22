# Rapport du lot REP-APPROOT (correcteur)

Branche `eq/rep-approot`, partie de `eq/rep-mots`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Sauf mention, les tests ci-dessous sont dans `RepApprootRougesTest`, écrits par REP-ROUGES-APPROOT : rouges avant, verts après.

| Défaut | État | Preuve |
|---|---|---|
| T12-01 | tenté | t12_01_homeDuringAnExportSaysWhatBecomesOfIt |
| T12-40 | tenté | t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem |
| T17-49 | tenté | t17_49_theGreyTimelineSaysAddAPartFirst |
| T17-74 | tenté | t17_74_goToTheSongShowsTheVoiceJustLaid |
| T17-50 | tenté | t17_50_theSeparationCardAtHomeShowsTheRemix |
| T17-66 | tenté, un test ancien hors liste reste rouge | t17_66_theVoicePageOpenedAndLeftAddsNothing ; voir « Ce qui n'est pas vert » |
| T17-75 | tenté | t17_75_myLibraryShowsTheSynthSoundsIKept, et `RepApprootKeptPlaitsTest` (deux mineurs de la relecture, rouges avant, verts après) |
| T17-70 | tenté | t17_70_myProjectsInTwoTouchesOfTheThumb |
| T12-68 | tenté | t12_68_theTakeSaysTheLoopGotLonger |
| T17-25 | tenté | t17_25_stopAndCancelStayPutWhenTheTakeStarts |
| T17-21 | tenté | t17_21_openedOnTheFavouritesOneBackCloses, t17_21_aFolderIWentIntoGoesUpOnBack (vert avant et après) |
| T12-37 | déjà fait | t12_37_goingHomeStopsTheTake, t12_37_leavingTheAppStopsTheTakeOrSaysSo, verts sans toucher à l'appli |
| REV-L1157 | déjà fait | revL1157_theProBarStaysPutFromTabToTab, vert sans toucher à l'appli |
| T12-35 | bloqué | `eq/rep-accueil` n'est pas finie (tête cfbc3d73, toujours sans relecture le 2026-12-22) ; rien n'a été changé pour ce point |

## Ce qui n'est pas vert

- `RepApprootRougesTest#t12_35_aStarOnEverySynthSound` : T12-35, bloqué. Pour la suite : `RhythmViewModel.kt` (interdit) ne sait garder que le son en cours ; garder une autre tuile demande de l'appliquer d'abord, ou une fonction neuve.
- `SimpleModeAuditTest#theVoiceHasItsWayIn`, ligne 56 : exige une piste audio dès l'ouverture de la page voix, le contraire de T17-66. Rouge causé par ce lot. Le fichier n'est pas dans la liste : non touché. Changement attendu : `1` devient `0`, comme `RecordVoiceWaysTest`.
- Hérités, annoncés par la fiche d'ouverture : `F58HindiSimpleTest`, `I18nCatalogTest.noTranslationIsLeftUnused`. `Coquille2SeatTest` est redevenu vert avec REP-CI-42, entré par l'intégration.
- Clés orphelines : 4 (56 lignes sur 14 langues), aucune de ce lot, dans `master.json`, `mode.json`, `ultra1z1.json`, `ultra3z5.json`. `I18nCatalogTest` est vert après `purge-orphans.py` (essai annulé).

## Mesuré

- Après la fusion de l'intégration (3412c571) : 396 tests de l'appli (la liste de la fiche, les lecteurs de `AppRoot`, les tests entrés avec les paquets 42 et 44) et `:project-model:test` en entier (1630 tests) : seuls les 4 rouges ci-dessus.
- `scripts/bench/selftest.sh` avant cette fusion : 391 verts, 0 rouge, 168 sautés ; rejoué après, voir la relecture.
- `garde-transverse.sh` : 14 classes, 551 tests, verts ; sa partie langues est rouge sur les seules clés orphelines.
- Captures 360 × 780 dp des écrans touchés regardées en entier, non commitées. Vu et repris : le point rouge de la prise n'était plus en face de son texte.

## Mineurs de la relecture, laissés tels quels

- T17-75 : poser un son Plaits gardé sur une piste d'un autre moteur fait deux modifications, donc sans doute deux « Annuler » (non testé) ; la question « tes réglages ne sont pas gardés » n'est pas posée dans ce cas.
- T17-66 : sans piste audio, le choix « une partie / tout le morceau » n'est pas montré avant la première prise.
- T17-49 : TalkBack n'annonce plus « désactivé » sur la moitié grisée ; la raison vient au toucher.
- T17-50 : la page Remix de l'accueil pourrait revenir après un sauvetage au premier lancement (soupçonné, non prouvé) ; la notification de séparation touchée pendant Pad Live ouvre le Remix dessous (antérieur au lot).
- T17-21 : si le dossier de départ disparaît pendant la lecture des paquets, Retour remonte d'un cran au lieu de fermer (soupçonné).
- `AppRoot()` est à environ 1 Ko de la limite de 64 Ko d'une méthode compilée : T17-RETOUR, T17-SONS et T17-MIX devront en sortir un morceau avant d'y ajouter.

## Pas vérifié

Rien n'a été vu sur un téléphone ; les textes neufs dans les 14 langues n'ont pas été relus par un natif ; les écrans touchés n'ont pas été regardés en paysage ni à 200 %.

tests: --tests '*RepApproot*' --tests '*L17StructureSwitchTest' --tests '*Tour9TabsWholeTest' --tests '*SeparationProgressLinkTest' --tests '*RecordVoiceWaysTest' --tests '*Barre4ProjectsAtThumbTest' --tests '*PlusSameInBothModesTest' --tests '*F08PlusOpensAtTopTest' --tests '*TakeLoopTest' --tests '*Zone3Round3LogicTest' --tests '*ShelfBrowserTest' --tests '*Restes3SliderFavoriteTest' --tests '*SimpleMelodyTest' --tests '*TakeLoopLineTest' --tests '*C01NothingMovesTest'

fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt, app/src/test/java/com/pocketstudio/app/nav/RecordVoiceWaysTest.kt, app/src/test/java/com/pocketstudio/app/RepApprootRougesTest.kt, app/src/test/java/com/pocketstudio/app/RepApprootKeptPlaitsTest.kt, project-model/src/main/resources/i18n/*/rep_approot.json, docs/decisions/rep-approot.md, docs/audits/ultra/rep-approot-rapport.md, docs/audits/ultra/rep-approot-relecture.md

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
chemin: Plus, « Ma bibliothèque », son Plaits gardé | test: RepApprootKeptPlaitsTest#aKeptPlaitsSoundTakesThePlaceOfTheInstrument
