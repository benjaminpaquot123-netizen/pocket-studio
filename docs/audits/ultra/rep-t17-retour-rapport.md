# Rapport du lot REP-T17-RETOUR (correcteur)

Branche `eq/rep-t17-retour`, partie de `eq/rep-approot`, `eq/rep-barres` et `eq/rep-rouges-t17-retour`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Sauf mention, les tests ci-dessous sont dans `RepT17RetourRougesTest` : rouges avant, verts après.

| Défaut | État | Preuve |
|---|---|---|
| T17-08 | tenté | t17_08_backFromPadLiveGivesMyProjectsBack, t17_08_theArrowOfPadLiveGivesMyProjectsBack, t17_08_theMusicOfPadLiveStopsOnTheWayToMyProjects ; t17_08_padLiveOpenedFromHomeGivesHomeBack (vert avant et après) |
| T17-09 | tenté | t17_09_backFromAPartOpenedOnTheTimelineGivesTheTimelineBack, t17_09_backFromTheNotesOfABlockGivesTheTimelineBack ; t17_09_notesReopenedByHandCloseBeforeTheTimelineComesBack (vert avant et après) |
| T17-10 | tenté | t17_10_backFromTheSettingOfACurveGivesTheMixBack, t17_10_backFromAVoiceOpenedInTheModeSimpleGivesTheSongBack, t17_10_backFromWhatPlaysGivesTheSongBack, t17_10_backFromThePadOnTheKeyboardGivesTheRythmeBack |
| T17-11 | tenté | t17_11_backFromTheTimelineDuringATakeGivesTheScreenOfTheTakeBack, t17_11_backFromTheTakeOfThePadsGivesTheSongBack, t17_11_backFromTheTakeOfTheKeysGivesTheSongBack |
| T17-12 | tenté | t17_12_backFromTheOtherFilesGivesTheScreenISharedFromBack, t17_12_backFromTheOtherFilesGivesMyProjectsBackInTheModeSimple, t17_12_backFromChangeTheSongGivesTheSendPageBack |
| T17-13 | tenté | t17_13_backClosesTheGuideThenGivesTheHelpPageBack, t17_13_backClosesTheGuideBeforeTheVoicePage |
| T17-14 | tenté | t17_14_backFromMyVoiceOpenedInPlusGivesPlusBack |
| T17-15 | tenté | t17_15_backFromMyVoiceOpenedAtHomeGivesHomeBack |
| T17-16 | tenté | t17_16_closingTheShareSheetGivesMyProjectsBack |
| T17-20 | tenté | t17_20_backFromTheLibraryGivesChangeTheSoundBack |
| T17-59 | tenté | t17_59_continueAfterPadLiveGivesTheLastSongBack |
| T17-79 | tenté | t17_79_backHidesTheLabelsAndKeepsThePage |
| T17-22 | tenté | t17_22_backFromAPageOfPlusKeepsTheHeightOfTheList |
| T17-72 | tenté | t17_72_theSettingsHoldTheDeviceSettingsToo |

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : rouge hérité, 8 clés orphelines (112 lignes sur 14 langues), aucune de ce lot, dans `home`, `master`, `mode`, `nav`, `partage`, `rep_rvm`, `ultra1z1`, `ultra3z5`. Vert après `purge-orphans.py` (essai annulé).
- `Coquille5BackFromNotesTest#backFromTheNotesGoesToTheKeysThenToTheRhythm` : rouge aussi avec `AppRoot.kt`, `AppSpaces.kt` et `SettingsScreen.kt` d'avant ce lot (f87a7c9da) dans le même arbre. Fichier hors liste : non touché.
- `F58HindiSimpleTest` et `AccessibilityScanTest` (mixer_export) : annoncés rouges par la consigne d'ouverture, non rejoués à part.
- Pré-vol joué depuis une copie de l'intégration (`8b9fcd93c`), refus qui ne viennent pas de ce lot : traces du portail, décisions, fichiers hors liste et siège du tuto (`RhythmScreen.kt`), tous portés par les lots précédents pas encore entrés.
- Même pré-vol : `HomeAndPadsTest.kt` est aussi touché par `eq/rep-banc-etiquette`, encore ouvert ; ce fichier est dans la liste de cette fiche. Au chef de choisir qui entre d'abord.

## Mesuré

- Sur `6eba43c71` : 285 tests de l'appli (liste de la fiche et voisins du retour, du Guide, de Plus et de Pad Live), 0 rouge ; garde transverse : 551 tests de l'appli, 0 rouge, le rouge « langues » ci-dessus à part.
- Self-test final : voir la relecture.
- `AppRoot()` : 63 357 octets sur 65 535 (64 479 en arrivant).
- Captures de Réglages « Son », Latence, Plus et Ma voix regardées en entier avant les dernières corrections, qui ne changent pas le dessin ; non commitées.
- Aucun texte neuf à traduire : aucun catalogue `rep_t17_retour.json` rempli par ce lot, `:project-model:test` entier non joué.

## Anciens tests réécrits

- `HomeAndPadsTest#backGoesFromTheProjectHomeThenOut` : Ma voix ouverte de Plus rend Plus (T17-14).
- `SimpleModeAuditTest#theVoiceHasItsWayIn` : 0 piste à l'ouverture de la page voix au lieu de 1 (T17-66, reste de REP-APPROOT) ; « ← » dit « Plus » et y ramène, au lieu de Mon morceau (T17-14).

## Mineurs des relectures, laissés tels quels

- « Retour au morceau » reste écrit sur « ← » aussi quand il rend le Mix, le Rythme, le Synthé, Envoyer ou la Timeline.
- Un écran déjà dans la liste la coupe là : Mix, Acide, Partager, « Autres fichiers », puis retour depuis le Mix donne l'accueil.
- Les puces de Sons n'empilent rien (voulu, comme la barre du bas) : après un lien, une puce, puis un autre écran, le retour rend l'écran du lien.
- Mode simple, ⋮, Ma voix, ⋮ : un retour de trop, sans boucle.
- Mode simple, onglet Mix, partage par le Guide puis « Autres fichiers » : retour à l'accueil, le projet reste en Pro.
- Live, Pads, « Générer » : le retour rend l'écran d'où le Live a été ouvert.
- Les déplacements du tuto n'empilent pas tous leur écran.
- « Continuer » touché avant la fin de l'enregistrement ou de la lecture de la liste reprend Pad Live.
- Pad Live ouvert de Mes projets, si l'enregistrement échoue : la provenance notée peut rester (rare).
- Hauteur de la liste Plus perdue à la rotation.
- Les liens Live « Générer », « ajouter une voix » et « voir le morceau » n'ont pas de test à eux.

## Pas vérifié

- Rien sur un vrai téléphone : geste de retour du système, rotation réelle, tablette, appli tuée avec une liste non vide.
- « Vidéo » depuis la feuille de partage de Mes projets.

tests: --tests '*RepT17Retour*' --tests '*SimpleModeAuditTest' --tests '*HomeAndPadsTest' --tests '*OpenOnPadsTest' --tests '*C04ContinueKeepsTabTest' --tests '*F08PlusOpensAtTopTest' --tests '*NavigationMapTest' --tests '*NavigationMapProTest' --tests '*GuidePanelTest' --tests '*F01PadLiveBackTest' --tests '*HumanPadLivePersonasTest' --tests '*Zone3Round3LogicTest' --tests '*Synth6BackTest' --tests '*C07CoquilleBackTest' --tests '*BackClosesSheetFirstTest'

fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt, app/src/test/java/com/pocketstudio/app/nav/HomeAndPadsTest.kt, app/src/test/java/com/pocketstudio/app/nav/SimpleModeAuditTest.kt, app/src/test/java/com/pocketstudio/app/RepT17RetourRougesTest.kt, app/src/test/java/com/pocketstudio/app/RepT17RetourScreensTest.kt, docs/decisions/rep-t17-retour.md

chemin: Mes projets, Pad Live, retour du téléphone | test: RepT17RetourRougesTest#t17_08_backFromPadLiveGivesMyProjectsBack
chemin: Mes projets, Pad Live, « ← » | test: RepT17RetourRougesTest#t17_08_theArrowOfPadLiveGivesMyProjectsBack
chemin: Mes projets, Pad Live, musique arrêtée au retour | test: RepT17RetourRougesTest#t17_08_theMusicOfPadLiveStopsOnTheWayToMyProjects
chemin: Accueil, Pad Live, retour | test: RepT17RetourRougesTest#t17_08_padLiveOpenedFromHomeGivesHomeBack
chemin: Timeline, double toucher sur un bloc de batterie, retour | test: RepT17RetourRougesTest#t17_09_backFromAPartOpenedOnTheTimelineGivesTheTimelineBack
chemin: Timeline, double toucher sur un bloc de mélodie, retour depuis les notes | test: RepT17RetourRougesTest#t17_09_backFromTheNotesOfABlockGivesTheTimelineBack
chemin: Timeline, bloc de mélodie, notes rouvertes à la main, retour | test: RepT17RetourRougesTest#t17_09_notesReopenedByHandCloseBeforeTheTimelineComesBack
chemin: Mix, courbe, « Voir le potard », retour | test: RepT17RetourRougesTest#t17_10_backFromTheSettingOfACurveGivesTheMixBack
chemin: Mode simple, Mon morceau, voix, retour | test: RepT17RetourRougesTest#t17_10_backFromAVoiceOpenedInTheModeSimpleGivesTheSongBack
chemin: Mon morceau, « Ce qui joue », « Modifier », retour | test: RepT17RetourRougesTest#t17_10_backFromWhatPlaysGivesTheSongBack
chemin: Rythme, « Jouer ce pad au clavier », retour | test: RepT17RetourRougesTest#t17_10_backFromThePadOnTheKeyboardGivesTheRythmeBack
chemin: Prise en cours, Timeline, retour | test: RepT17RetourRougesTest#t17_11_backFromTheTimelineDuringATakeGivesTheScreenOfTheTakeBack
chemin: Mon morceau, « ● », Pads, retour | test: RepT17RetourRougesTest#t17_11_backFromTheTakeOfThePadsGivesTheSongBack
chemin: Mon morceau, « ● », Clavier, retour | test: RepT17RetourRougesTest#t17_11_backFromTheTakeOfTheKeysGivesTheSongBack
chemin: Partager, « Autres fichiers », retour | test: RepT17RetourRougesTest#t17_12_backFromTheOtherFilesGivesTheScreenISharedFromBack
chemin: Mode simple, Mes projets, Partager, « Autres fichiers », retour | test: RepT17RetourRougesTest#t17_12_backFromTheOtherFilesGivesMyProjectsBackInTheModeSimple
chemin: Envoyer, « Modifier le morceau », retour | test: RepT17RetourRougesTest#t17_12_backFromChangeTheSongGivesTheSendPageBack
chemin: Plus, Aide, Guide, retour | test: RepT17RetourRougesTest#t17_13_backClosesTheGuideThenGivesTheHelpPageBack
chemin: Page voix, Guide ouvert, retour | test: RepT17RetourRougesTest#t17_13_backClosesTheGuideBeforeTheVoicePage
chemin: Plus, « Ma voix », retour | test: RepT17RetourRougesTest#t17_14_backFromMyVoiceOpenedInPlusGivesPlusBack
chemin: Accueil, « Enregistrer ma voix », retour | test: RepT17RetourRougesTest#t17_15_backFromMyVoiceOpenedAtHomeGivesHomeBack
chemin: Mes projets, Partager, fermer | test: RepT17RetourRougesTest#t17_16_closingTheShareSheetGivesMyProjectsBack
chemin: « Changer le son » d'un pad, bibliothèque, retour | test: RepT17RetourRougesTest#t17_20_backFromTheLibraryGivesChangeTheSoundBack
chemin: Accueil après Pad Live, « Continuer » | test: RepT17RetourRougesTest#t17_59_continueAfterPadLiveGivesTheLastSongBack
chemin: Plus, étiquettes affichées, retour | test: RepT17RetourRougesTest#t17_79_backHidesTheLabelsAndKeepsThePage
chemin: Plus, Latence, retour, hauteur de la liste | test: RepT17RetourRougesTest#t17_22_backFromAPageOfPlusKeepsTheHeightOfTheList
chemin: Réglages, carte « Son » | test: RepT17RetourRougesTest#t17_72_theSettingsHoldTheDeviceSettingsToo
chemin: Pro, trois onglets, pages de Plus et quatre pages de Réglages, retour | test: RepT17RetourScreensTest#everyScreenOfTheProGivesBackWhereItWasOpened
chemin: Mode simple, quatre onglets, pages de Plus et de Réglages, Ma voix et Remix, retour | test: RepT17RetourScreensTest#everyScreenOfTheModeSimpleGivesBackWhereItWasOpened
