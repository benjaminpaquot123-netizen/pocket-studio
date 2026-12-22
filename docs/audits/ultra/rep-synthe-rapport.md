# REP-SYNTHE : rapport

Branche `eq/rep-synthe`, base `3a76d1ff` (tête finie de `eq/rep-mots`, avec `eq/rep-rvm`), dernier code `3769a7b7`, intégration `f87a7c9d` (paquet 45) fusionnée en `97c3123f`. État : les 12 défauts de la fiche sont pris, 11 « tenté », 1 « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| L-T8 | J'écris une note trop courte sur une longue note pointillée : le pointillé reste. | tenté |
| T17-04 | En touchant une case de la 303, je vois comment mettre un accent, un glissé ou un silence. | tenté |
| T17-33 | J'ouvre Notes sur un téléphone : je vois au moins la moitié d'écran de grille. | tenté, en partie : à taille normale ; petit écran et Taille 130 % non tenus d'après le calcul |
| T17-73 | « Régler le son de la piste ↓ » montre les réglages du son. | tenté |
| T17-58 | Chaque retour change ce que je vois : Notes → Clavier → l'écran d'où je viens. | tenté |
| CMA-34 | La grille et le clavier donnent le même nom à la même note. | tenté |
| SONS-39 | De 1 à 16 mesures en trois touchers au plus. | tenté (deux touchers) |
| MISC-12 | Mode simple, 200 %, 360 dp : « Octave 4 » entier, clavier flottant compris. | tenté |
| T10-Acid | Tablette couchée : l'écran Acid remplit la largeur, sans texte coupé. | déjà fait |
| SONS-45 | En chinois et en hindi, un nom parlant pour la sous-basse. | tenté |
| SONS-31-SUITE | Deux notes réunies : celle qui reste est encore choisie. | tenté |
| ACCORDS-DE | Allemand, 200 % : « Akkord-Pads » entier. | tenté |

## Rouge puis vert
- L-T8 : rouge `b03ed4fe`, vert `37b4ede8`.
- SONS-31-SUITE : rouge `b03ed4fe`, vert `5f518bbd`.
- SONS-39 : rouge `b03ed4fe`, vert `2cfe6b97`.
- CMA-34 : rouge `b03ed4fe` (grille) et `8ca3e26f` (clavier), vert `2cfe6b97` et `e5ad9779`.
- T17-33, T17-73, T17-58, MISC-12 : rouge `8ca3e26f`, vert `e5ad9779`.
- T17-04 : rouge `67d13e49`, vert `393302e2`. Le vert change aussi le test : son `idle()` avance l'horloge de Compose, sans quoi le défilement ne se jouait pas.
- T10-Acid : `RepSyntheAcidTest#theTabletLyingDownIsFilled` vert d'emblée (`67d13e49`).
- SONS-45 : rouge `9b863d3e`, vert `d04c7857`.
- ACCORDS-DE : réglé par `e5ad9779` ; test écrit après, dans `ea6710f4`. Son rouge a été vu à la main sur les sources de `e5ad9779^` (la puce prenait deux lignes) ; il n'a pas de commit rouge à lui.

## Reprise après le paquet 47 (deux rouges de `e5ad9779`)
Les deux tests ont été rejoués rouges avant, verts après ; ni l'un ni l'autre n'est modifié. Vert : `3769a7b7` (`SynthScreen.kt` seul). Zone du tuto : pas touchée par ce lot.
- `ThumbBarBigTextTest#theKeysKeepTheirRoomAboveTheBar` : MISC-12 laissait l'octave passer sous le titre ; à Taille 130 % il manquait 11 dp, et la seconde ligne prenait 28 dp aux touches (91 dp). Le sélecteur se resserre : environ 119 dp de touches, « Octave 3 » entier.
- `Coquille3SeatTest#p1_theZoomChosenAfterNotesStaysWhenTheGridComesBack` : T17-33 descendait la page en sortant « Zoom − + » par le haut ; les touchers du zoom tombaient à côté. La page s'arrête maintenant sur cette rangée d'outils.
- Prix : la grille perd environ 98 dp. La moitié d'écran tient à taille normale (392 × 852 joué ; 360 × 780 calculé). Calculé et non tenu : 360 × 640 (264 dp pour 320), 411 × 914 à 130 % (327 pour 351), 360 × 780 à 130 % (224 pour 300).
- Pas mesuré : à 130 %, un titre plus long qu'en français peut encore renvoyer l'octave dessous.

## À savoir
- Test ancien changé : `Coquille5BackFromNotesTest` (fiche : « à garder »). Mesuré avec l'ancien code : le premier retour ne changeait rien à l'écran, il fermait un dossier de sons caché sous le bord. Le test demande maintenant un retour par étape. Détail : `docs/decisions/rep-synthe.md`.
- La cause de T17-58 est dans `library/SoundShelfBrowser.kt` (hors fiche) ; elle est tenue depuis `SynthScreen.kt` seulement. Un autre écran qui montre cette liste peut garder le retour mort.
- SONS-31-SUITE : la sélection se perd dans `NoteEdits.replace` (hors fiche) ; la grille la retrouve par hauteur et début.
- Vu et laissé (hors fiche) : à 200 %, le nom de l'accord sous le chiffre des pads d'accords est coupé en hauteur (« Do » sous « I »), carte repliée ou non.
- Les noms chinois et hindi de la sous-basse n'ont été relus par aucun locuteur.
- Aucun texte neuf, aucune clé orpheline de ce lot.
- Captures d'écran de référence non refaites (REP-CAPTURES) : synthé, 303, clavier flottant.

## Résultats
- Sur `97c3123f` (le code de l'appli de `3769a7b7` plus l'intégration) : 101 tests ciblés, 100 verts, dont les deux classes de la reprise ; 1 rouge hérité, `Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200` (titre coréen, venu de REP-ASSISTANT par le paquet 45, réparé par `eq/rep-acid-coreen` `836b6fc4`, pas encore dans l'intégration). `garde-transverse.sh` VERT (14 classes, 551 tests ; ligne « langues » rouge pour la seule clé héritée de `mode.json`). Self-test et `:project-model:test` entier pas rejoués : ce lot n'y a rien changé depuis.
- Sur `1833c261` (intégration fusionnée) : 111 tests ciblés de l'appli verts, dont `Coquille2SeatTest` ; `:project-model:test` entier : 1631 tests, 2 rouges hérités, `F58HindiSimpleTest` et `I18nCatalogTest.noTranslationIsLeftUnused` (clé « La basse qui couine de l'acid house, case par case » de `mode.json`, laissée par REP-MOTS ; `purge-orphans.py` ne trouve qu'elle).
- Sur `ea6710f4`, avant cette dernière fusion et pas rejoués après : `garde-transverse.sh` VERT (14 classes, 551 tests ; sa ligne « langues » est rouge pour la même clé) ; `selftest.sh` vert (391 verts, 0 rouge, 168 sautés).

## Tests
tests: *ThumbBarBigText*, *Coquille3SeatTest, *RepSynthe*, *RepRvm*, *Tour6TutoSoundButtonInSight*, *Tour9TutoKnobsInSight130Test, *Synth6BackTest, *Coquille5BackFromNotesTest, *TutoRestesRollRefocusTest, *NotationTest, *F17ScaleKeyTest, *AideSynth1RollLabelsTest, *Restes2AcidKeyNamesTest, *Synth6OctaveTest, *Tour11SAcidHeaderTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt, app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt, app/src/main/java/com/pocketstudio/app/synth/ScaleKeys.kt, app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/test/java/com/pocketstudio/app/acid/RepSyntheAcidTest.kt, app/src/test/java/com/pocketstudio/app/coquille/Coquille5BackFromNotesTest.kt, app/src/test/java/com/pocketstudio/app/synth/RepSyntheRollTest.kt, app/src/test/java/com/pocketstudio/app/synth/RepSyntheScreenTest.kt, project-model/src/main/resources/i18n/hi/synth.json, project-model/src/main/resources/i18n/zh-CN/synth.json, project-model/src/test/kotlin/com/pocketstudio/model/RepSyntheSubTest.kt, docs/decisions/rep-synthe.md, docs/audits/ultra/rep-synthe-rapport.md, docs/audits/ultra/rep-synthe-relecture.md
chemin: Notes, note courte sur un pointillé | test: RepSyntheRollTest#aShortNoteOnALongDottedOneKeepsTheDots
chemin: Notes, pointillés et règle de l'étape | test: RepSyntheRollTest#theDotsFollowTheStepsOwnRule
chemin: Notes, note réunie après un déplacement | test: RepSyntheRollTest#theNoteLeftByAMoveIsStillChosen
chemin: Notes, note réunie par la barre de sélection | test: RepSyntheRollTest#theNoteLeftByTheSelectionsToolIsStillChosen
chemin: Notes, note réunie en calant sur la grille | test: RepSyntheRollTest#theNoteLeftByPuttingInTimeIsStillChosen
chemin: Notes, nombre de mesures, téléphone | test: RepSyntheRollTest#sixteenBarsInTwoTouchesOnAPhone
chemin: Notes, nombre de mesures, tablette | test: RepSyntheRollTest#sixteenBarsInTwoTouchesOnATablet
chemin: Notes, nom des notes | test: RepSyntheRollTest#theRollsNotesAreNamedInTheirKey
chemin: Synthé, clavier, nom des touches | test: RepSyntheScreenTest#theKeysAreNamedInTheirKey
chemin: Synthé, ouvrir Notes | test: RepSyntheScreenTest#notesShowHalfAScreenOfGrid
chemin: Synthé, zoom après « Notes » | test: Coquille3SeatTest#p1_theZoomChosenAfterNotesStaysWhenTheGridComesBack
chemin: Synthé, touches à Taille 130 % | test: ThumbBarBigTextTest#theKeysKeepTheirRoomAboveTheBar
chemin: Synthé, Régler le son de la piste | test: RepSyntheScreenTest#theSoundButtonShowsTheSettings
chemin: Synthé, retour | test: RepSyntheScreenTest#eachBackChangesWhatIsShown
chemin: Synthé, octave à 200 % | test: RepSyntheScreenTest#theOctaveIsWholeOnTheCard
chemin: Clavier flottant, octave à 200 % | test: RepSyntheScreenTest#theOctaveIsWholeOnTheFloatingKeyboard
chemin: Synthé, pads d'accords en allemand à 200 % | test: RepSyntheScreenTest#theChordPadsWordIsWholeInGerman
chemin: Acid 303, case touchée | test: RepSyntheAcidTest#aStepTouchedShowsItsMarks
chemin: Acid 303, case touchée, Mode simple | test: RepSyntheAcidTest#aStepTouchedShowsItsMarksInTheModeSimple
chemin: Acid 303, grille pendant le tuto | test: RepSyntheAcidTest#theTutorialsGridDoesNotMove
chemin: Acid 303, tablette couchée | test: RepSyntheAcidTest#theTabletLyingDownIsFilled
