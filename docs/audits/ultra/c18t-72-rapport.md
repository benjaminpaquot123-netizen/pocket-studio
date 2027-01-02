# Rapport du lot C18T-72 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-72`, commits du lot après `f1a4dcbd2`.
Rouges : `20e12b740`, puis après la relecture `d0a8026dc`. Verts : `394b9fa92`, `ce095b016`, puis `8fc8e34ac`.
Choix : `docs/decisions/c18t-72.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-94 | grave | tenté | C18t72KitSoundTest#aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade |
| C18-rythme-210 | gêne | tenté | C18t72StemFilesTest#aVoiceOfAnotherSceneMakesNoSilentFile ; #aVoiceOfASceneTheSongNeverPlaysMakesNoSilentFile ; #aVoiceOfTheSongMakesNoSilentFileInASceneExport |
| C18-rythme-228 | gêne | tenté | C18t72StemFilesTest#aFrozenTrackFullOfNotesIsNotSaidEmpty ; #theFirstTrackFrozenIsNotSaidEmpty |
| C18-rythme-462 | gêne | tenté | C18t72DemoFittedTest#aDemoListenedToKeepsThePadFittedInTheNextExport ; #aDemosFittedPadNeverGetsTheProjectsSound |
| C18-rythme-48 | détail | tenté | C18t72StemFilesTest#aFrozenTracksStemHasItsPlainName ; #aFrozenTrackAndAnotherOfItsNameHaveTwoFiles |
| C18-rythme-93 | détail | tenté | C18t72StemFilesTest#aNameWithADotAndNoExtensionIsKeptWhole |
| C18-rythme-211 | détail | tenté | C18t72StemFilesTest#aRiserOfAnotherSceneMakesNoSilentFile ; #aRiserOfASceneTheSongNeverPlaysMakesNoSilentFile ; #aRiserAfterTheLoopsEndMakesNoSilentFile ; #aSongCurveRiserIsHeardWithoutASong ; #aPartThatCarriesOnHearsTheRiserOfItsOwnBars |
| C18-rythme-222 | détail | tenté | C18t72StemFilesTest#theFileSaysTheTracksNameInHindi ; #aLongHindiNameIsNotCutInsideALetter ; #anEmojiLeavesNoInvisibleSignInTheFilesName |

Phrases d'acceptation :
- C18-rythme-94 : « Quand le kit est prêt, tous ses pads s'entendent, même si j'ai posé un autre son pendant sa préparation. »
- C18-rythme-210 : « « Piste par piste » ne fait un fichier que pour les pistes qu'on entend ; les autres sont nommées « (vide) ». »
- C18-rythme-228 : « J'exporte piste par piste avec une piste gelée : on ne me dit jamais qu'elle est vide. »
- C18-rythme-462 : « Après avoir écouté une démo, mon export garde ma boucle calée au tempo. »
- C18-rythme-48 : « J'exporte piste par piste avec une piste gelée : son fichier porte le nom de la piste, sans « -2 ». »
- C18-rythme-93 : « Un son nommé « v1.2 kick » garde son nom entier ; « Kick lourd.wav » perd seulement « .wav ». »
- C18-rythme-211 : « Le fichier « effets-live » n'existe que si la scène ou le morceau exporté fait entendre un de ces effets. »
- C18-rythme-222 : « Une piste nommée « हिंदी » donne un fichier qui porte ce nom, entier. »

tests: C18t72DemoFittedTest, C18t72KitSoundTest, C18t72StemFilesTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt, app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t72DemoFittedTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t72KitSoundTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t72StemFilesTest.kt, docs/decisions/c18t-72.md

mesure avant: sur `20e12b740`, 23 tests du lot, 15 rouges ; sur `d0a8026dc`, 3 rouges de plus (un riser entendu sans fichier, deux cas ; le signe invisible d'un emoji).

mesure après: sur `8fc8e34ac`, 30 tests du lot, 0 rouge.

chemin: Tuto, kit en préparation, autre son posé | test: C18t72KitSoundTest#aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade
chemin: Piste par piste, voix d'une autre scène | test: C18t72StemFilesTest#aVoiceOfAnotherSceneMakesNoSilentFile
chemin: Piste par piste, piste gelée | test: C18t72StemFilesTest#aFrozenTrackFullOfNotesIsNotSaidEmpty
chemin: Export après l'écoute d'une démo | test: C18t72DemoFittedTest#aDemoListenedToKeepsThePadFittedInTheNextExport
chemin: Piste par piste, nom d'une piste gelée | test: C18t72StemFilesTest#aFrozenTracksStemHasItsPlainName
chemin: Son importé au nom à point | test: C18t72StemFilesTest#aNameWithADotAndNoExtensionIsKeptWhole
chemin: Piste par piste, riser d'une autre scène | test: C18t72StemFilesTest#aRiserOfAnotherSceneMakesNoSilentFile
chemin: Piste par piste, nom en hindi | test: C18t72StemFilesTest#theFileSaysTheTracksNameInHindi

corrige: C18-rythme-94 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t72KitSoundTest#aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade
corrige: C18-rythme-210 | gravité: moyen
corrige: C18-rythme-228 | gravité: moyen
corrige: C18-rythme-462 | gravité: moyen
corrige: C18-rythme-48 | gravité: mineur
corrige: C18-rythme-93 | gravité: mineur
corrige: C18-rythme-211 | gravité: mineur
corrige: C18-rythme-222 | gravité: mineur

## Anciens tests changés
Aucun.

## Déjà faits
Aucun.

## Non pris
Les huit défauts sont tentés dans les deux fichiers permis. Même faute que C18-rythme-93, hors de la liste de fichiers :
- `RhythmViewModel.kt`, ligne 1935 (tenu par le lot 80) : le nom du morceau de référence est encore coupé au dernier point. Correction proposée : appeler `PadSamples.nameFrom`.
- `remix/RemixViewModel.kt`, ligne 85 : pareil, même correction.

## Trouvé en route
- Première relecture (deux graves, dans ma correction de C18-rythme-211) : un riser entendu perdait son fichier, sans morceau avec une courbe « Morceau », ou dans une partie qui continue la batterie de la précédente. Rouge `d0a8026dc`, vert `8fc8e34ac`.

## Restes mineurs
- C18-rythme-94 : prouvé avec le kit du tuto ; les kits des packs et du Live passent par le même code mais n'ont pas de test à eux.
- C18-rythme-94 : un son préparé et jamais posé reste en mémoire au moins 10 minutes (23 Mo au plus chacun), jusqu'au ménage suivant.
- C18-rythme-210 : une prise au volume zéro, ou qui commence après la fin de la boucle, fait encore un fichier muet (déjà ainsi avant le lot).
- C18-rythme-211 : sans morceau, un riser dessiné après la fin de ce qu'on exporte fait encore un fichier muet. Choix voulu : un fichier de trop plutôt qu'un effet perdu.
- C18-rythme-211 : une boucle de batterie de plus de 128 pas et une partie qui prend la batterie d'une autre scène sont jugées à la lecture, sans test.
- C18-rythme-222 : un emoji « touche » (1️⃣) laisse un signe dans le nom ; les liants invisibles de certains noms indiens deviennent un tiret.
- C18-rythme-93 : les fins .mp2, .m4r, .ac3 et .au n'ont pas de test à elles.
- Rien écouté sur un téléphone.

## Clés orphelines
Aucune créée.

## Tests joués
Sur `8fc8e34ac`, dernier code du lot, sauf mention contraire.
- `*C18t72*` : 30 tests, 0 rouge ; avec les anciens tests des mêmes fonctions et ceux du lot C18T-21 : 159 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 2 rouges hérités (un dans les langues, un dans l'appli).
- `scripts/bench/selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés.
- Sur `ce095b016` seulement : `:project-model:test` entier et onze classes voisines de l'appli, 1857 tests, 1 rouge hérité. Aucun fichier du modèle n'est changé par le lot.

## Ce qui n'est pas vert
- `I18nCatalogTest.noTranslationIsLeftUnused` : 9 clés orphelines, aucune de ce lot (hérité).
- `Tour8KeyboardBigFontTest#phone360At200` (hérité).
- Les restes mineurs ci-dessus.
