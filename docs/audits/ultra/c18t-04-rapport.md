# C18T-04 : rapport

Clavier du synthé et touches. Branche `eq/c18t-04`, partie de `eq/paquet-47` ad557a3e0 ; code final 91ebb4072 ; intégration 27794fe57 déjà contenue. États : « tenté », à constater par un testeur neuf.

| Défaut | Gravité de la fiche | État | Rouge → vert | Test qui le garde |
|---|---|---|---|---|
| C18-live-26 | grave | tenté | 07e85f665 → fb1d51d29 | `C18t04LiveKeysTest#theScaleKeysFollowTheTrackChosen`, `#thePianoKeysFollowTheTrackChosen` |
| C18-notes-01 | gêne | tenté | 07e85f665 → fb1d51d29 | `C18t04SynthScreenTest#thePianoKeysPlayChordsOnceTurnedOn`, `#theScaleKeysPlayChordsOnceTurnedOn` |
| V1-081 | gêne | tenté | 07e85f665 → fb1d51d29 | `C18t04SynthScreenTest#theFloatingKeyboardFoldedByHandStaysFolded` |
| V1-061 | gêne | tenté | 07e85f665 → fb1d51d29 | `C18t04SynthScreenTest#theKeysStayInSightWithTheScaleOpen`, `#…OnASmallPhone`, `#lyingDownTheScaleDoesNotSqueezeTheKeys`, `C18t04SynthScreenTest#theKeysStayInSightWithTheScaleOpenInBigLetters` (vert d'emblée) |
| C18-live-109 | détail | tenté | 07e85f665 → fb1d51d29 | `C18t04LiveKeysTest#theKeysNumbersAreReadable` |
| V1-151 | détail | tenté | 07e85f665 → fb1d51d29 ; feb6ca60e → 6de6b154d | `C18t04LiveKeysTest#thePianoOfASmallPhoneHasWideKeys`, `#…InBigLetters`, `#theNamesShowUnderTheBlackKeys`, `#…InBigLetters` |
| V1-176 | détail | tenté, sauf téléphone couché (voir « À savoir ») | 07e85f665 → fb1d51d29 ; 36631ae5f → 91ebb4072 | `C18t04SynthScreenTest#theGridLeadsToTheHarmonyInOneTouch`, `#…OnASmallPhone`, `#…OnATabletLyingDown` |
| C18-langues-22 | détail | tenté | 07e85f665 → fb1d51d29 | `C18t04PlayWordsTest#modulationIsWholeInBigLetters`, `#modulationIsWholeInBigLetters_otherLanguages` |
| V1-171 | détail | tenté | 07e85f665 → fb1d51d29 ; f145a5167 puis 6de6b154d | `C18t04TrackArrowTest#theArrowShowsTheNextTracks`, `Lot6UiTrackBarMoreTest` |

Déjà faits : aucun. Témoins, verts dès le début : `theKeysNamesAreReadable`, `aTabletKeepsTwoOctaves`, `modulationIsWholeAtTheNormalSize`.

## Ce qui a changé en route

- La flèche des pistes (V1-171) a eu deux versions refusées par la garde transverse : 14 dp de large (3 rouges), puis 24 dp par-dessus la rangée (f145a5167, 18 rouges de `LanguagesScanTest` : elle couvrait le nom d'une piste). La version livrée tient à côté de la rangée ; ces rouges-là n'ont pas eu de commit « rouge » à part, la garde les montre.
- V1-151 : le premier vert laissait les touches noires cacher « Do » dans le panneau du Live. Vu sur la capture, pas par les tests ; tests rouges ajoutés (feb6ca60e), puis corrigé.
- Ancien test changé : `Lot6UiTrackBarMoreTest` disait « the sign takes no touch » ; il attend maintenant une flèche qui se touche, la phrase remplaçante est citée dedans.

- V1-176 : première relecture neuve (sur a1abb5386, 0 bloquant, 0 grave, 1 moyen) : le bouton manquait sur une tablette couchée ; test rouge 36631ae5f, puis corrigé. Cas « grandes lettres » de V1-061 ajouté au passage, vert d'emblée.
- fb1d51d29 retouche deux tests du commit rouge, sans affaiblir la vérification : « pt » devient « pt-BR » (`C18t04PlayWordsTest`), « Tonique » devient « Progression » (`C18t04SynthScreenTest`, V1-176 : « Tonique » n'existe pas quand la gamme est libre).

## Contrôles de fin, sur 91ebb4072

- `*C18t04*` : 23 tests, 0 rouge.
- Anciens tests des fichiers touchés, avec `*C18t04*` : 442 tests, 0 rouge.
- `garde-transverse.sh` entière : VERT, 48 classes, 754 tests, 0 rouge.
- Self-test du banc, rejoué sur 91ebb4072 (après la seconde relecture, qui le dit encore non rejoué) : vert, 391 verts, 0 rouge, 168 sautés ; juge du chantier : 934 écarts en tout, dont 3 de ce lot (titres des commits f145a5167, feb6ca60e et 6de6b154d, dont le « rouge » et le « vert » ne disent pas le même sujet mot pour mot ; historique non réécrit).
- `:project-model:test` : pas joué, aucun texte écrit (`c18t_04.json` vides) ; aucune clé orpheline ajoutée.
- Captures regardées en entier, pas commitées : grille, carte « Gamme et accords » debout et couché, rangée des pistes en Simple et en Pro, touches et piano du Live en 360 dp.

## À savoir

- Non pris, hors de la liste de fichiers : `app/src/main/java/com/pocketstudio/app/synth/ChordPads.kt` l. 91, `pointerInput(pad)` garde ses anciennes fonctions comme C18-live-26. Fragilité du code, aucun symptôme trouvé : ces fonctions lisent la piste au moment du toucher.
- V1-176 : pas de bouton sur un téléphone couché, où la page est trop courte (choix écrit dans les décisions).
- V1-176 : la limite est la hauteur de la page (440 dp), pas le modèle d'appareil : une petite tablette couchée pourrait ne pas avoir le bouton ; hauteur réelle non mesurée, à regarder.
- V1-081 : le test fait défiler la page au lieu de lancer une vraie lecture ; à constater avec une vraie lecture.
- V1-171 : le sens de la flèche dans une langue de droite à gauche est lu dans le code, sans test.
- Les captures de référence (`app/screenshots/`) des écrans touchés vont différer : aucune n'est commitée ici.
- Prix assumé de V1-151 : une seule octave au Live sous 540 dp de large, « − / + » change d'octave.
- `I18n.kt` et les fichiers de zones viennent du seul commit de zones de C18T-01 (c95dcff18), pris par cherry-pick.

corrige: C18-live-26 | gravité: grave | rejeu impossible : aucun rejeu joué dans ce lot, preuve par test Compose rouge (07e85f665) puis vert (fb1d51d29)
corrige: C18-notes-01 | gravité: moyen
corrige: V1-081 | gravité: moyen
corrige: V1-061 | gravité: moyen
corrige: C18-live-109 | gravité: mineur
corrige: V1-151 | gravité: mineur
corrige: V1-176 | gravité: mineur
corrige: C18-langues-22 | gravité: mineur
corrige: V1-171 | gravité: mineur

chemin: Live, touches de la gamme après un changement de piste | test: C18t04LiveKeysTest#theScaleKeysFollowTheTrackChosen
chemin: Live, piano après un changement de piste | test: C18t04LiveKeysTest#thePianoKeysFollowTheTrackChosen
chemin: Synthé, piano avec « Accords » allumé puis éteint | test: C18t04SynthScreenTest#thePianoKeysPlayChordsOnceTurnedOn
chemin: Synthé, touches de la gamme avec « Accords » allumé puis éteint | test: C18t04SynthScreenTest#theScaleKeysPlayChordsOnceTurnedOn
chemin: Synthé, clavier flottant replié à la main | test: C18t04SynthScreenTest#theFloatingKeyboardFoldedByHandStaysFolded
chemin: Synthé, choix de la gamme ouvert, téléphone debout | test: C18t04SynthScreenTest#theKeysStayInSightWithTheScaleOpen
chemin: Synthé, choix de la gamme ouvert, téléphone couché | test: C18t04SynthScreenTest#lyingDownTheScaleDoesNotSqueezeTheKeys
chemin: Live, numéros des touches de la gamme | test: C18t04LiveKeysTest#theKeysNumbersAreReadable
chemin: Live, piano sur un petit téléphone | test: C18t04LiveKeysTest#thePianoOfASmallPhoneHasWideKeys
chemin: Live, noms sous les touches noires | test: C18t04LiveKeysTest#theNamesShowUnderTheBlackKeys
chemin: Live, noms sous les touches noires en grandes lettres | test: C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters
chemin: Synthé, de la grille à « Gamme et accords » | test: C18t04SynthScreenTest#theGridLeadsToTheHarmonyInOneTouch
chemin: Synthé, de la grille à « Gamme et accords », tablette couchée | test: C18t04SynthScreenTest#theGridLeadsToTheHarmonyInOneTouchOnATabletLyingDown
chemin: Synthé, « Modul. » en grandes lettres | test: C18t04PlayWordsTest#modulationIsWholeInBigLetters
chemin: Rangée des pistes, flèche du bout | test: C18t04TrackArrowTest#theArrowShowsTheNextTracks

tests: *C18t04*, *Lot6UiTrackBarMoreTest, *LanguagesScanTest, *AccessibilityScanTest, *L17ShellScanTest, *Barre5UndoKeepsPlaceTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveNotes.kt, app/src/main/java/com/pocketstudio/app/synth/PlayPanel.kt, app/src/main/java/com/pocketstudio/app/synth/ScaleKeys.kt, app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/test/java/com/pocketstudio/app/audit/C18t04PlayWordsTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t04LiveKeysTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18t04SynthScreenTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18t04TrackArrowTest.kt, app/src/test/java/com/pocketstudio/app/synth/Lot6UiTrackBarMoreTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/
