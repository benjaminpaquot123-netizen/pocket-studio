# Lot C18T-76B : instruments, recherche de sons, noms traduits, la part d'AppRoot (rapport)

Branche `eq/c18t-76b`, partie de 5b1bf5b1, avec la tête finie de `eq/c18t-n10` (6ff41947, fusion fd464cab). Deux conflits : `SongImportSheet.kt`, réglé en gardant le fichier du départ, et `C18tN4ImportTempoTest.kt`, où les tests des deux côtés restent.

- Tentés : 1 (instruments sans réseau et téléchargement raté : 167, 182), 2 (la recherche reste ouverte : 380), 4 (noms traduits : V1-150), 5 (anciennes prises : 150), 6 (réglages que le modèle n'écoute pas : 344).
- Déjà fait : 3 (AIL-51, un pad coupé est dit coupé dans le mélange simple). Les deux tests, copiés depuis e0d85794, étaient verts avant toute correction : `C18tAilleursMutedPadTest#aPadCutIsSaidToBeCut` et son témoin.
- Non pris (détail, consigne du 24/12) : 132, 154, 184, 422.
- Clés orphelines de ce lot : aucune. Aucun texte neuf, aucun catalogue touché.
- Choix et retours arrière : `docs/decisions/c18t-76b.md`.

## Phrases d'acceptation

| Point | Phrase | Test |
|---|---|---|
| 167 | Un vrai instrument qui ne se télécharge pas le dit sur l'écran où je l'ai lancé, avec la raison. | `C18t76bInstrumentsTest#aDownloadThatFailsIsSaidHere` |
| 182 | Sans réseau, les vrais instruments disent qu'il faut une connexion et proposent « Réessayer ». | `C18t76bInstrumentsTest#withoutNetworkItSaysSoAndReadsAgain` |
| 380 | J'essaie un résultat de recherche dans « Sons prêts à jouer » : la recherche et ses résultats restent ouverts. | `C18t76bSearchStaysTest` |
| V1-150 | En anglais, un son de la bibliothèque posé sur un pad porte son nom traduit ; un fichier à moi garde le sien. | `C18t76bLibraryNamesTest` |
| 150 | Un morceau revenu de sa copie auquel il ne manque que d'anciennes prises parle de prises, pas de sons à rechoisir. | `C18t76bRepairedTakesTest` |
| 344 | Sur un modèle qui n'écoute pas « Déclin » ou « Couleur », les gros boutons et les pages MIDI ne me les proposent pas. | `C18t76bLearnTargetsTest` (liste MIDI, ce lot) ; `C18tN8KnobPagesTest` (gros boutons, lot N8) |

Aucun test ancien n'est remplacé. Commit rouge : 013bc265. Les tests des noms et de la liste MIDI, retouchés après ce commit, ont été rejoués dans leur forme finale sur l'ancien `AppRoot.kt` : 6 rouges. Commit vert : 332d97e8.

Une première relecture neuve de 332d97e8 (0 bloquant, 0 grave) a trouvé deux trous dans la correction de 380, réparés ensuite (rouge 0d2f517f, vert e7ee7f38) : un curseur du synthé bougé après un essai fermait la recherche sous le doigt, et une autre piste jouant le même son montrait encore la recherche de la première (ce second trou reste en partie ouvert : limite 9).

## Limites

1. La coche de la liste des sons se retrouve par le nom (d'avant ce lot) : deux sons de l'appli du même nom peuvent se confondre, par exemple un tom du kit et son jumeau de la bibliothèque.
2. Un son posé avant ce lot garde son nom français ; un son posé ne change pas de nom si je change la langue ensuite.
3. Les tests du panneau des instruments jouent le vrai `realInstrumentsUi`, sans l'écran complet autour. Aucun essai sur téléphone.
4. `AppRoot()` pèse 64 277 octets sur 65 535 : la place reste comptée.

5. L'assistant de la bibliothèque enregistre encore le nom français sans le marquer comme nom de l'appli (`library/SoundLibraryViewModel.kt:1720`, hors liste) : en anglais, un son posé par ce chemin peut montrer « Kick analogique ». Déjà noté dans `c18t-n9-rapport.md`. V1-150 reste donc en partie ouvert par ce chemin. Ligne à écrire là : passer ce nom par `com.pocketstudio.model.DefaultNames.ofLibrary`, pour un son de l'appli seulement (pas un fichier à moi).
6. Le message d'échec (`packs.message`) est commun à toute la bibliothèque : l'échec d'un autre pack, ou d'avant, peut s'afficher dans les vrais instruments.
7. Ancien : un fichier à moi du même nom français qu'un son de l'appli coche le son de l'appli dans la liste (même cause que la limite 1).
8. `C18tAilleursMutedPadTest` prouve que les mots du pad coupé changent, pas qu'ils disent « coupé » mot pour mot.
9. En partie : après un essai et un curseur bougé (dans un ordre ou dans l'autre), passer à une autre piste peut laisser ouverte la recherche de la première, surtout si l'autre piste a un son réglé à la main. Cause : `steadyFamily` recopie les sons sans dire de quelle piste ils sont. Lu dans le code par la seconde relecture, pas rejoué. Réparation dans `synth/SynthScreen.kt`, interdit à ce lot, dans `steadyFamily` : remplacer `rename = ui.rename,` par `rename = ui.rename, owner = ui.owner,` ; et `remember(ui.family)` par `remember(ui.family, ui.owner)`, sinon l'autre piste s'ouvre sur la famille de la première (défaut ancien). Avec un test « curseur puis autre piste » qui vérifie aussi la famille ouverte.
10. Sur un son réglé à la main, « Annuler » après un essai, ou « Au hasard », laisse la recherche ouverte.

## Contrôles

- Tests ciblés verts, dont les sept « à garder verts » de la fiche C18T-76.
- Garde transverse : 48 classes d'appli, 757 tests, vert. Sa partie « langues » est rouge par le seul `I18nCatalogTest#noTranslationIsLeftUnused` (17 phrases inutilisées), hérité et annoncé par la fiche ; ce lot ne change ni catalogue ni `project-model`. `KoreanRegisterTest` est vert.
- Les marques des sons (`SoundMarksTest`, `:project-model:test`) : 3 tests verts.
- Self-test du banc sur acfb085b (le code final) : 401 verts, 0 rouge, 168 sautés, sans quarantaine.
- Captures regardées en entier, pas commitées : panneau sans réseau, panneau après un échec, recherche après un essai.
- Rouge venu de la base : `C18tN4ImportTempoTest`, 4 tests sur 10 (`aPartMadeTooLongIsNotSaidAsLongAsTheSong`, `aPartMadeTooShortIsNotSaidAsLongAsTheSong`, `aLongSongInBricksIsCountedAsTheBricksMade`, `theBricksOfALongSongTooFarAreCountedWhole`). Rejoués sur le départ 5b1bf5b1 avec le même fichier de test : les quatre mêmes rouges. Le quatrième test arrive avec N10 (78b22360), dont la tête seule est verte (9 sur 9) ; la base mesure maintenant une chanson trop loin du tempo à sa vraie vitesse (`heardStretchFor`, d91feb60) et ces tests attendent l'ancienne durée ou l'ancien compte. À trancher par le lot du remix ; rien de touché ici.
- Le message de la fusion fd464cab dit que la durée calculée du départ sert les cas des deux côtés : c'est inexact, à cause de ces quatre rouges. Le chef doit s'attendre à les voir dans la CI du paquet.
- Après la retouche e7ee7f38 : garde transverse rejouée entière (même résultat), 107 tests ciblés et 125 tests des écrans qui montrent ces sons, tous verts.
- Les six matrices de captures (`CaptureMatrix*`) : vertes sur 332d97e8, pas rejouées après la retouche (elle ne change que l'ouverture de la recherche). Les tests de `projects`, de `ScreenshotTest#realInstruments`, de `FinalAuditDataTest` et des favoris : verts.

tests: *C18t76bInstrumentsTest *C18t76bSearchStaysTest *C18t76bLibraryNamesTest *C18t76bRepairedTakesTest *C18t76bLearnTargetsTest *C18tAilleursMutedPadTest *C18tN10InstrumentsTest *C18tN8KnobPagesTest *SoundBrowserCurrentTest
fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt app/src/test/java/com/pocketstudio/app/instruments/C18t76bInstrumentsTest.kt app/src/test/java/com/pocketstudio/app/midi/C18t76bLearnTargetsTest.kt app/src/test/java/com/pocketstudio/app/mixer/C18tAilleursMutedPadTest.kt app/src/test/java/com/pocketstudio/app/projects/C18t76bRepairedTakesTest.kt app/src/test/java/com/pocketstudio/app/sounds/C18t76bSearchStaysTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t76bLibraryNamesTest.kt

chemin: Instruments réels, sans réseau | test: C18t76bInstrumentsTest#withoutNetworkItSaysSoAndReadsAgain
chemin: Instruments réels, téléchargement raté | test: C18t76bInstrumentsTest#aDownloadThatFailsIsSaidHere
chemin: Instruments réels, en ligne (témoin) | test: C18t76bInstrumentsTest#control_onlineNothingIsSaid
chemin: Sons prêts à jouer, un résultat essayé | test: C18t76bSearchStaysTest#aResultTriedLeavesTheSearchOpen
chemin: Sons prêts à jouer, un deuxième résultat | test: C18t76bSearchStaysTest#theSecondResultLeavesItOpenToo
chemin: Sons prêts à jouer, un favori essayé | test: C18t76bSearchStaysTest#aKeptSoundTriedLeavesTheSearchOpen
chemin: Sons prêts à jouer, son changé ailleurs | test: C18t76bSearchStaysTest#aSoundChangedElsewhereStillOpensItsFamily
chemin: Sons prêts à jouer, un curseur bougé après un essai | test: C18t76bSearchStaysTest#aSliderMovedAfterAResultLeavesTheSearchOpen
chemin: Sons prêts à jouer, une autre piste au même son | test: C18t76bSearchStaysTest#anotherTrackPlayingTheSameSoundOpensItsFamily
chemin: Bibliothèque, son posé sur un pad, en anglais | test: C18t76bLibraryNamesTest#aSoundOfTheSheetWearsItsTranslatedName
chemin: Bibliothèque, couche ajoutée, en anglais | test: C18t76bLibraryNamesTest#aLayerWearsItsTranslatedName
chemin: Guide, feuille du pad, en anglais | test: C18t76bLibraryNamesTest#aSoundOfTheGuidesSheetWearsItsTranslatedName
chemin: Pad Live, son choisi et sa coche, en anglais | test: C18t76bLibraryNamesTest#aSoundOfTheAppOnALivePadWearsItsTranslatedNameAndIsTickedInTheList
chemin: Bibliothèque, un fichier à moi (témoin) | test: C18t76bLibraryNamesTest#control_aFileOfMineKeepsItsName
chemin: Projets, seules d'anciennes prises manquent | test: C18t76bRepairedTakesTest#onlyAnOldTakeMissingIsSaidAsATake
chemin: Projets, un son manque dans l'un, des prises dans l'autre | test: C18t76bRepairedTakesTest#aSongWithoutItsSoundAndAnotherWithoutItsOldTakes
chemin: MIDI, apprendre un bouton, modèle sourd à un réglage | test: C18t76bLearnTargetsTest#theKnobsTheModelDoesNotHearAreNotOffered
chemin: MIDI, apprendre un bouton, autre piste choisie | test: C18t76bLearnTargetsTest#theTrackShownDecides
chemin: Mélange simple, pad coupé (déjà fait) | test: C18tAilleursMutedPadTest#aPadCutIsSaidToBeCut

« gêne » du tri = moyen. AIL-51, déjà fait, n'y est pas.

corrige: C18-rythme-167 | gravité: moyen
corrige: C18-rythme-182 | gravité: moyen
corrige: C18-rythme-380 | gravité: moyen
corrige: V1-150 | gravité: moyen
corrige: C18-rythme-150 | gravité: moyen
corrige: C18-rythme-344 | gravité: moyen
