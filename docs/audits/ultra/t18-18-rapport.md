# Rapport du lot T18-18 (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/t18-18`, partie de `7cf5cbe59d`, avec `eq/t18-16` (`d8ff217d95`) fusionnée (`6e517ac108`).
Rouges `e0edd9bb10`, `db23fba853` ; verts `150a1c5b5f`, `bd36afbe07` ; tests refaits après la relecture : `8a608737c8`.
Choix : `docs/decisions/t18-18.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V2-132 | gêne | tenté | T1818ClavierTest#aMelodyOnTheKeysAskedFromTheNotesShowsTheKeys (et en mode simple, carte repliée, tablette debout, depuis le morceau) |
| V2-135 | gêne | tenté, en partie (voir « Limites dites », 1) | T1818ClavierTest#closingAnotherTracksSoundsGivesMyTrackBack ; #…WithTheGuideOpen ; #aSoundTakenThereGoesOnThatTrackAndMineIsGivenBack ; témoin #theGuidesOwnSoundsKeepItsTrack |
| V2-134 | gêne | déjà fait à 400 x 890 debout ; tenté sur petit téléphone et téléphone couché | T1818NotesPageTest#theGridTakesANoteAtOnce… (7 tailles et modes) |
| V2-027 | gêne | déjà fait à 400 x 890 debout ; tenté sur petit téléphone | T1818NotesPageTest#fromTheSoundsSettingsTheTopIsTwoGesturesAway… ; #theFootSaysOneWayAtATime ; #theFootLeavesTheSettingsTheirRoomLyingDown |
| V2-057 | gêne | tenté | T1818ClavierTest#changingTheScaleOnTheKeysSaysTheNotesStay |
| V2-062 | gêne | tenté | T1818ClavierTest#theRecordQuestionLeadsToTheImportOfNotes (et en mode simple, carte repliée) |
| V1-269, fin | reste | tenté | T1818ClavierTest#aDrumSoundChosenInALivePadsMenuIsSaid |
| Ctrl+Z pendant la découpe | reste | tenté | T1818CutKeysTest#ctrlZInTheCutUndoesTheCutNotTheSong ; témoin #ctrlZElsewhereStillUndoesTheSong |

Phrases d'acceptation :
- V2-132 : « Depuis Notes, j'enregistre « Une mélodie au clavier » : le clavier est à l'écran avant la première mesure. »
- V2-135 : « J'ouvre « Changer le son » d'une autre piste et je ferme : au Clavier, ma piste est toujours choisie. »
- V2-134 : « Je touche « Notes » : je vois assez de grille pour poser une note sans défiler. »
- V2-027 : « Je suis en bas des réglages du son : je reviens en haut de la page en deux gestes au plus. »
- V2-057 : « Je change de gamme au Clavier : un mot dit que les notes déjà posées ne bougent pas. »
- V2-062 : « Je cherche à chanter une mélodie : ● ou l'aide me mène à « Importer des notes ». »

Mesures (dp de grille à l'écran juste après « Notes ») : 334 à 400 x 890 (314 en mode simple), 194 à 360 x 640 (226 en simple), 166 à 890 x 400 et 126 à 640 x 360 couché (0 avant). Remonter en haut : 1 geste debout (12 avant à 360 x 640), 2 couché.

tests: T1818ClavierTest, T1818NotesPageTest, T1818CutKeysTest

fichiers: app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt, app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt (une ligne d'appel), app/src/main/java/com/pocketstudio/app/ui/AppRootRecord.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTrackSheet.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLivePage.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTabMorceau.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootMidi.kt, project-model/src/main/resources/i18n/*/t18_18.json (2 textes, 14 langues)
fichiers: app/src/test/java/com/pocketstudio/app/nav/T1818ClavierTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1818NotesPageTest.kt, app/src/test/java/com/pocketstudio/app/ui/T1818CutKeysTest.kt

chemin: Clavier, Notes, ●, « Une mélodie au clavier » | test: T1818ClavierTest#aMelodyOnTheKeysAskedFromTheNotesShowsTheKeys
chemin: Mon morceau, nom d'une autre piste (ses sons s'ouvrent), fermer | test: T1818ClavierTest#closingAnotherTracksSoundsGivesMyTrackBack
chemin: Clavier, « Notes » | test: T1818NotesPageTest#theGridTakesANoteAtOnce
chemin: Clavier, Notes, réglages du son, « Haut de la page » | test: T1818NotesPageTest#fromTheSoundsSettingsTheTopIsTwoGesturesAwayOnASmallPhone
chemin: Clavier, Gamme, autre gamme | test: T1818ClavierTest#changingTheScaleOnTheKeysSaysTheNotesStay
chemin: ●, « Chanter une mélodie : Importer des notes » | test: T1818ClavierTest#theRecordQuestionLeadsToTheImportOfNotes
chemin: Live, Pads, réglages d'un pad, son d'un pad de batterie | test: T1818ClavierTest#aDrumSoundChosenInALivePadsMenuIsSaid
chemin: Remix, découpe ouverte, Ctrl+Z | test: T1818CutKeysTest#ctrlZInTheCutUndoesTheCutNotTheSong

corrige: V2-132 | gravité: moyen
corrige: V2-134 | gravité: moyen
corrige: V2-027 | gravité: moyen
corrige: V2-057 | gravité: moyen
corrige: V2-062 | gravité: moyen
corrige: V1-269 | gravité: moyen

## Vérifications
Sur le code de `8a608737c8` (le dernier code du lot) :
- `*T1818*` : 27 tests, 0 rouge, 0 sauté.
- Tests anciens des zones touchées (52 motifs, captures d'écran comprises) : 902 tests, 2 rouges déjà là avant le lot (CountWordsTest#aCountedWordGoesThroughThePluralRule, Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts), 2 sautés.
- `:project-model:test` en entier : 2466 tests, 0 rouge, 1 sauté.
- `scripts/bench/garde-transverse.sh` : verte, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés (connus).
- Relecture neuve : `docs/audits/ultra/t18-18-relecture.md`.
- La CI n'a pas été lancée : elle vient avec le paquet.

## Limites dites
1. V2-135, un chemin reste : appui long sur la puce d'une autre piste, puis « Changer le son » (ou sa fiche). L'appui long choisit cette piste avant même le menu, et elle reste choisie à la fermeture. C'est ancien, et cela se voit à l'écran ; mais la phrase n'est pas tenue par là. Ligne voulue, `synth/TrackBar.kt:221` (hors de mes fichiers) : `onLongClick = { menuFor = t }` à la place de `onLongClick = { ui.select(t.id); menuFor = t }`. Non essayée ; « Régler le son » du menu choisit déjà sa piste lui-même (`ui/AppRootTracks.kt:206`). À rejouer avec elle : TrackSheetTest, TrackSheetScreenshotTest, T1816LayersBackTest, T1816ReuseMotifTest. Pour cela, pas de ligne « corrige » pour V2-135.
2. V2-027 : le pied « Haut de la page » est dans la vue Notes ; dans la vue Clavier, c'est le Retour qui remonte, comme avant.
3. V1-269 : si une prise tourne quand on choisit le son, le mot n'est pas vu (la règle de C09 enlève « Fait » pendant une prise).
4. V1-269 : le pad live de Mon morceau est branché pareil, mais cette carte n'est montrée dans aucun mode aujourd'hui ; il n'a donc pas de test.
5. Ctrl+Z : le test ouvre la découpe à la main, sans la vraie page Remix. Le journal ne distingue plus « (clavier) » : c'est la même action que la barre.
6. V2-057 : couché, la phrase n'est pas là, la gamme ne s'y change pas non plus.
7. Rien n'a été essayé sur un vrai téléphone, et un autre projet ouvert pendant que la feuille des sons est là n'a pas été rejoué (lu seulement).
8. V2-134 et V2-027 : pendant le tuto, la page ne descend pas seule à la grille et le pied « Haut de la page » n'est pas là (zone tuto fermée).
9. V2-027 : téléphone couché, pas de pied tant que le clavier flottant est ouvert (il couvrirait les réglages) ; on le ferme, puis on remonte : 2 gestes.
10. V2-135 : fermer « Couches », ou passer par la fiche d'une piste ouverte depuis le Guide, est juste à la lecture, sans test à soi.
