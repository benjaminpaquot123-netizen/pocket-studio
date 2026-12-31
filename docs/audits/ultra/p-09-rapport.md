# P-09 : kits, pads et sons importés, rapport du correcteur

Branche `eq/p-09`, base `b40b136b6ceac57f4958121385770a71a30a9156` (tête finie de P-06). Dernier code de l'appli : `a59ac966658e7353027c304f48247f4b6b4c8faa`.

État : 16 points de la fiche : 12 tentés, 1 partiel (C18-rythme-313), 3 déjà faits, 0 non pris.

## Phrases d'acceptation et état

| Défaut | Phrase | État |
|---|---|---|
| V2-182 | Je touche « Effacer » : un message dit combien de coups sont partis, avec Annuler. | tenté |
| C18-rythme-231 | L'erreur d'un pad ne s'affiche plus quand je passe sur un autre pad. | tenté |
| C18-rythme-67 | J'ajoute une couche au-dessus d'une couche à 127 : l'appli dit qu'il n'y a plus de place. | tenté |
| C18-rythme-424 | J'importe un son long : le nombre de mesures annoncé est le vrai. | tenté |
| C18-rythme-98 | Un seul ↶ enlève le son et la piste audio créée pour lui. | tenté |
| C18-rythme-313 | Je touche une case pendant « Montre-moi » : la démonstration ne s'entend plus. | partiel : tenu en touchant une case, pas en glissant le doigt |
| C18-rythme-441 | Je capture le morceau : la capture attend que l'instrument soit chargé. | tenté |
| C18-rythme-375 | Je garde un son d'une piste audio : il se rejoue avec le volume et les fondus de la piste. | tenté |
| S-72-1 | Un son nommé « Mr. Oizo » ou « v1.2 » garde son nom entier. | tenté |
| S-88-1 | Un fichier de presque deux minutes, pris en entier, n'est pas dit trop long. | tenté |
| S-91-8 | Je remplace le fichier d'un clip de boucle ou de scène : son volume, ses fondus et sa scène restent. | tenté |
| S-91-12 | Je déplace ou règle un clip pendant qu'un son arrive : mon réglage reste. | tenté |
| S-33-1 | Le téléphone refuse le son à « Écouter » : l'appli me le dit, et passer d'une chanson à l'autre ne relance pas la musique d'une autre appli. | tenté |
| C18-rythme-60 | Une coupe posée pendant la recherche des attaques est gardée. | déjà fait |
| C18-rythme-440 | Une partie capturée sur un pad sonne comme la même partie exportée. | déjà fait |
| S-85-2 | J'importe un son sur une piste gelée : l'instrument d'origine se fait de nouveau entendre. | déjà fait |

## Rouge puis vert
```
7af2d75989 rouge: the pads say what was cleared, what failed and what is full (P09KitsTest#clearingAPadSaysHowManyHitsWentWithUndo, #anotherPadLeavesTheErrorBehind, #aLayerAboveOneAt127IsSaidToHaveNoRoom)
5ff0bed33f vert: the pads say what was cleared, what failed and what is full (P09KitsTest#clearingAPadSaysHowManyHitsWentWithUndo, #anotherPadLeavesTheErrorBehind, #aLayerAboveOneAt127IsSaidToHaveNoRoom)
cc8b77ea65 rouge: a sound put on an audio track keeps its place, in one undo step, with true lengths (P09KitsTest#theBarsSaidAreTheLongestLoops, #oneUndoTakesTheSoundAndTheTrackMadeForIt, #aChangeWhileTheSoundArrivesKeepsItsOwnStep, #aFileOfAlmostTwoMinutesIsNotSaidTooLong, #aFileOfAlmostFiveMinutesIsNotSaidTooLongOnATrack, #aFileInPlaceOfALoopKeepsItsSettings, #aSettingMadeWhileTheFileArrivesStays)
e2b1612db9 vert: a sound put on an audio track keeps its place, in one undo step, with true lengths (P09KitsTest#theBarsSaidAreTheLongestLoops, #oneUndoTakesTheSoundAndTheTrackMadeForIt, #aChangeWhileTheSoundArrivesKeepsItsOwnStep, #aFileOfAlmostTwoMinutesIsNotSaidTooLong, #aFileOfAlmostFiveMinutesIsNotSaidTooLongOnATrack, #aFileInPlaceOfALoopKeepsItsSettings, #aSettingMadeWhileTheFileArrivesStays)
aeeefc11c8 rouge: a clip kept in the library has its volume and its fades (P09KitsTest#aKeptClipHasItsVolumeAndItsFades)
3e0f3a2cc2 vert: a clip kept in the library has its volume and its fades (P09KitsTest#aKeptClipHasItsVolumeAndItsFades)
cece41cb24 rouge: the demonstration stops, the capture waits, the reference keeps its name (P09KitsTest#aCellTouchedDuringTheDemonstrationSilencesIt, #theCaptureWaitsForTheInstrument, #aCaptureCancelledWhileItWaitsNeverComes, #aReferenceKeepsItsWholeName)
f2c8b5b8a5 vert: the demonstration stops, the capture waits, the reference keeps its name (P09KitsTest#aCellTouchedDuringTheDemonstrationSilencesIt, #theCaptureWaitsForTheInstrument, #aCaptureCancelledWhileItWaitsNeverComes, #aReferenceKeepsItsWholeName)
e600119317 rouge: a refused sound is said, and the next song keeps the phone's sound (P09EcouteTest#aRefusedSoundIsSaid, #anotherSongKeepsTheSound)
316ceb90df vert: a refused sound is said, and the next song keeps the phone's sound (P09EcouteTest#aRefusedSoundIsSaid, #anotherSongKeepsTheSound)
0b003e8d36 test: the cuts touched during a search stay, and a capture is told what the export is (P09KitsTest)
e4d0e023ab rouge: what changes while a sound arrives or a capture waits is taken in (P09KitsTest#theTempoChangedWhileTheCaptureWaitsGivesItsLength, #aSoundLandingDuringTheDemonstrationLandsInTheProject, #aLongFileInPlaceOfAClipPlayedOnceIsNotSaidTooLongForALoop)
91ec38546b vert: what changes while a sound arrives or a capture waits is taken in (P09KitsTest#theTempoChangedWhileTheCaptureWaitsGivesItsLength, #aSoundLandingDuringTheDemonstrationLandsInTheProject, #aLongFileInPlaceOfAClipPlayedOnceIsNotSaidTooLongForALoop)
a26d155ea6 rouge: no room for a layer is said over the pad sheet (P09KitsTest#noRoomForALayerIsSaidOverThePadSheet)
cc9767a6f9 vert: no room for a layer is said over the pad sheet (P09KitsTest#noRoomForALayerIsSaidOverThePadSheet)
9f0c9095e2 rouge: a demonstration touched does not come back with its next picture (P09KitsTest#theNextPicturesOfADemonstrationTouchedStayAway)
a59ac96665 vert: a demonstration touched does not come back with its next picture (P09KitsTest#theNextPicturesOfADemonstrationTouchedStayAway)
```
- Preuves : `rouges-constates/<sha du vert>/`, une par commit vert (8). Les rouges ont été joués sur le commit rouge lui-même, sauf deux (`e4d0e023ab`, `a26d155ea6`), joués dans l'arbre de travail, avant correction, au contenu exact du commit rouge.
- Les trois derniers couples viennent des relectures et des captures (plus bas).

## Déjà fait (test vert d'emblée)
- C18-rythme-60 : `P09KitsTest#theCutsTouchedDuringTheSearchStayAsLeft`.
- C18-rythme-440 : `P09KitsTest#aCaptureIsToldWhatTheExportIs` (mêmes commandes envoyées au moteur ; pas une écoute).
- S-85-2 : `C18t52FrozenTrackTest#aSoundFileOverTheFrozenSoundGivesTheNotesBack`.

## Points laissés, avec la ligne voulue
- **C18-rythme-313, le reste (perte de travail : bloquant pour la dernière relecture)** : pendant « Montre-moi », glisser le doigt sur les cases, « Remplir » sur les cases pointillées et « Vider · Mesure n » n'arrêtent pas la démonstration. Les coups posés sont perdus à sa fin, et « Annuler » ramène alors la démonstration dans le projet. Défaut d'avant le lot. Cause : `RvmDrumPattern.kt:94` (`paintStepBody`, par `editQuietly`, qui ne prévient pas la démonstration), fichier hors de ma liste. Ligne voulue, en première ligne du bloc `if (paintBefore == null) {` : `endTutoDemoShown()`.
  Essayé sans rien commiter, sur `13e4e2d0bd` : un trait sur deux cases pendant une démonstration à 77 BPM (projet à 120), sa fin, puis « Annuler ». Sans la ligne : « expected:<120.0 [1, 2] 120.0> but was:<77.0 [] 77.0> » (tempo montré, coups gardés, tempo après Annuler). Avec la ligne : vert.
  Cette ligne ne suffit que pour un trait commencé sur une case vide à l'écran. « Remplir », « Vider » et le sens du trait se calculent avant, sur les coups montrés par la démonstration (`RhythmScreen.kt:1095` et `:2210`, `:1366-1375`, `:1392-1395`) : il faut aussi y arrêter la démonstration avant le calcul. Lu dans le code, non essayé. Les autres gestes en modification discrète (`editQuietly`) pendant une démonstration ne sont pas contrôlés.
- **À côté de C18-rythme-60** : une coupe trouvée par l'appli, puis enlevée par moi pendant une nouvelle recherche, revient. La phrase de la fiche (« posée ») est tenue. Cause : `RvmSlicer.kt:79`, fichier hors de ma liste. Lu dans le code, pas rejoué. Ligne voulue, pas essayée :
  `_slicer.value = now.copy(markers = Slicer.withPlaced(onsets.filter { it !in s.markers || it in now.markers }, now.placed, maxSlices), busy = false)`
- **À côté de C18-rythme-375** : « Garder » est aussi offert sur une piste gelée. Le moteur y place le fondu de sortie d'après la fin de la chanson (`AudioTracks.cpp:293-297`) ; le son gardé l'a à la fin de son fichier, résonance comprise. Avec un fondu réglé sur une piste gelée, la fin du son gardé n'est donc pas celle entendue. Il manque à l'appli la longueur marquée du son : rien à écrire dans mes fichiers sans elle.

## Textes changés
- Trois clés neuves dans les 14 `p_09.json` : « Coups effacés : %d », « Plus de place au-dessus de la dernière couche : baisse-la pour en ajouter une autre. », « À ce tempo, « %1$s » est trop long pour une boucle (mesures au plus : %2$d) : choisis « Tout le morceau » pour qu'il joue en entier. »
- Une clé retirée des 14 `song.json`, remplacée par la dernière ci-dessus (C18-rythme-424, « le nombre de mesures annoncé est le vrai ») : « À ce tempo, une piste audio boucle au bout de 64 mesures : choisis « Tout le morceau » pour que « %s » joue en entier. »
- Aucun ancien test changé.

## Vérifications
- Sur le dernier code du lot : `*P09*`, les 20 anciennes familles des fichiers touchés et `CountWordsTest` : 552 tests, 3 rouges, aucun dû au lot :
  - les deux de `CountWordsTest`, plus bas ;
  - `C18t49ApresAnnulerTest#aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload`, dans la liste des instables (« leaves the app's work running to the test after it ») : vert au tour d'avant et vert rejoué seul.
- Tests du tuto qui jouent « Montre-moi », sur le dernier code : 267 tests avec `*P09*`, 0 rouge.
- Garde transverse, sur `9c783aba81` : 48 classes, 757 tests, verte.
- Self-test du banc, sur `9c783aba81` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (tous connus de la liste du banc).
- `:project-model:test` en entier, sur `0b003e8d36` : 2595 tests, 0 rouge. Rien de `project-model` n'a changé depuis.
- `CountWordsTest` : 2 rouges. `aCountedWordGoesThroughThePluralRule` est dans la liste des rouges connus. `everyCountHasItsFormsInEveryLanguage` n'y est pas : « Tes changements valent pour les %1$d passages de %2$s. » n'a pas ses formes en polonais ni en arabe dans `plurals.json` (interdit au lot). Le lot n'a touché ni ce fichier ni ce texte ; le test n'a pas été rejoué sur la base.
- Captures regardées, non commitées, en Pro, 392 × 852 dp, texte à 100 et 200 % : page Sons avant et après « Effacer » (2 cases allumées, « Coups effacés : 2 » avec Annuler), avis du son trop long, avis de la couche refusée, feuille du pad avec ses couches. À 200 %, l'avis du son trop long dépasse la hauteur de sa carte : la fin est coupée à l'image (carte existante, l'ancien texte était de longueur voisine).
- Pas de capture : le mode simple (ma capture n'a pas atteint la grille des pads) et les messages courts par-dessus les fenêtres (Android les dessine, pas l'appli ; leur texte est vérifié par les tests).

## Corrigé après la première relecture
Première relecture sur `0b003e8d36` : 0 bloquant, 0 grave.
- `91ec38546b` : tempo changé pendant que la capture attend ; son qui arrive pendant « Montre-moi » ; fichier long mis à la place d'un clip joué une fois.
- Même commit, sans test à lui : la piste vide où une prise s'enregistre n'est plus prise pour un son qui arrive.
- Vu sur les captures, `cc9767a6f9` : l'avis de la couche refusée était caché derrière la feuille du pad ; il se dit aussi par-dessus.

## Corrigé après la deuxième relecture
Deuxième relecture sur `9163811e0f` : 0 bloquant, 1 grave, 6 mineurs.
- Grave (C18-rythme-313), `a59ac96665` : « Montre-moi » montre plusieurs images. La démonstration se taisait à la case touchée, puis revenait avec l'image suivante. Elle reste maintenant partie jusqu'à sa fin ; la démonstration suivante se voit et s'entend. Ses notes jouées une à une se taisent aussi (lu dans le code, sans test).
- Les mineurs sont dits ci-dessous.

## Trouvé par la troisième relecture
Troisième relecture sur `13e4e2d0bd` : 0 bloquant, 1 grave, 2 mineurs. Le grave est le reste de C18-rythme-313, dans « Points laissés ». Les mineurs sont dits ci-dessous. Aucun code changé.

## Quatrième relecture
Sur `7bc5f5a9b8`. Apporté par le lot : 0 bloquant, 0 grave, 1 mineur supposé. D'avant le lot, hors de ses fichiers, déjà déclaré : 1 bloquant (le reste de C18-rythme-313), 2 mineurs. Autres : 2 mineurs, sur ce rapport et sur C18-rythme-231, dits dans « Points laissés » et ci-dessous. Aucun code changé.

## À savoir
- S-91-12 : « Boucle N mesures » et « Décaler la prise », réglés pendant que le fichier arrive, ne restent pas : ils décrivent l'ancien son. Tout le reste reste.
- C18-rythme-441 : la capture attend l'instrument 15 s au plus (`awaitSoundsLoaded`). Au-delà, elle part sans lui.
- C18-rythme-375 : les fondus sont écrits à la vitesse de la chanson. Un son qui suit le tempo, reposé à un autre tempo que le sien, a ses fondus étirés avec lui.
- Un son demandé avant « Montre-moi » et qui arrive pendant arrête la démonstration pour de bon ; rien n'est perdu.
- Une démonstration de la 303 touchée écrit quand même sa ligne à sa fin et coche l'étape (`TutoController.kt`, interdit au lot ; d'avant le lot) ; un « Annuler » l'enlève.
- C18-rythme-231 : l'erreur déjà affichée part quand je change de pad. Un import qui échoue après le changement de pad affiche son erreur sur le nouveau pad (lu dans le code, non rejoué).
- C18-rythme-313 : `endTutoDemoShown` recharge maintenant l'instrument et le moteur. Le relecteur suppose qu'une modification venue d'un autre fil pourrait l'appeler ; aucun appelant de ce genre n'a été cherché.
- C18-rythme-98 : le test de ↶ ne couvre que la piste neuve.
- Une capture demandée pendant « Montre-moi » prend la démonstration : défaut d'avant le lot, lu dans le code, non corrigé.
- Quand on touche une case pendant « Montre-moi », le panneau du tuto dit encore la démonstration en cours jusqu'à sa fin (`TutoController.kt`, interdit au lot).
- Changer de pad efface aussi l'erreur d'un kit ou d'un pack ; « Coups effacés » compte les coups cachés d'une boucle raccourcie ; un fichier de 120,000 s pile reste dit coupé (`docs/decisions/p-09.md`).
- Non contrôlé : le refus du son à l'écoute d'une piste séparée (« Écouter » a été compris comme celui des chansons), un vrai fichier long, une vraie autre appli qui joue, un vrai appel, l'écoute du son gardé, la finesse des 13 traductions.

## Pour le portail
tests: *P09*
fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmGuide.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmImportAudio.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepInLibrary.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadLayers.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSamples.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmResample.kt, app/src/test/java/com/pocketstudio/app/remix/P09EcouteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P09KitsTest.kt, project-model/src/main/resources/i18n/ar/p_09.json, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/de/p_09.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/en/p_09.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/es/p_09.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/hi/p_09.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/id/p_09.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/it/p_09.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/ja/p_09.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/p_09.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/nl/p_09.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pl/p_09.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pt-BR/p_09.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/tr/p_09.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/zh-CN/p_09.json, project-model/src/main/resources/i18n/zh-CN/song.json
chemin: Sons, « Effacer » | test: P09KitsTest#clearingAPadSaysHowManyHitsWentWithUndo
chemin: Sons, erreur d'un pad puis autre pad | test: P09KitsTest#anotherPadLeavesTheErrorBehind
chemin: Feuille du pad, « Couches » | test: P09KitsTest#aLayerAboveOneAt127IsSaidToHaveNoRoom
chemin: Feuille du pad, couche refusée | test: P09KitsTest#noRoomForALayerIsSaidOverThePadSheet
chemin: Piste audio, son long | test: P09KitsTest#theBarsSaidAreTheLongestLoops
chemin: Son posé sur une piste neuve, ↶ | test: P09KitsTest#oneUndoTakesTheSoundAndTheTrackMadeForIt
chemin: « Montre-moi », case touchée | test: P09KitsTest#aCellTouchedDuringTheDemonstrationSilencesIt
chemin: « Montre-moi », images suivantes | test: P09KitsTest#theNextPicturesOfADemonstrationTouchedStayAway
chemin: Capturer le morceau sur un pad | test: P09KitsTest#theCaptureWaitsForTheInstrument
chemin: Piste audio, « Garder dans ma bibliothèque » | test: P09KitsTest#aKeptClipHasItsVolumeAndItsFades
chemin: Guide, morceau de référence | test: P09KitsTest#aReferenceKeepsItsWholeName
chemin: Pad, fichier de presque deux minutes | test: P09KitsTest#aFileOfAlmostTwoMinutesIsNotSaidTooLong
chemin: Piste audio, fichier remplacé | test: P09KitsTest#aFileInPlaceOfALoopKeepsItsSettings
chemin: Piste audio, réglage pendant l'arrivée | test: P09KitsTest#aSettingMadeWhileTheFileArrivesStays
chemin: Remix, « Écouter » refusé | test: P09EcouteTest#aRefusedSoundIsSaid
chemin: Remix, d'une chanson à l'autre | test: P09EcouteTest#anotherSongKeepsTheSound
chemin: Découpe, coupe posée pendant la recherche | test: P09KitsTest#theCutsTouchedDuringTheSearchStayAsLeft
chemin: Capture et export de la même partie | test: P09KitsTest#aCaptureIsToldWhatTheExportIs
chemin: Piste gelée, son importé | test: C18t52FrozenTrackTest#aSoundFileOverTheFrozenSoundGivesTheNotesBack
corrige: V2-182 | gravité: mineur
corrige: C18-rythme-231 | gravité: mineur
corrige: C18-rythme-67 | gravité: mineur
corrige: C18-rythme-424 | gravité: mineur
corrige: C18-rythme-98 | gravité: mineur
corrige: C18-rythme-441 | gravité: mineur
corrige: C18-rythme-375 | gravité: mineur
corrige: S-72-1 | gravité: mineur
corrige: S-88-1 | gravité: mineur
corrige: S-91-8 | gravité: mineur
corrige: S-91-12 | gravité: mineur
corrige: S-33-1 | gravité: mineur
ne corrige pas: C18-rythme-313 : tenu en touchant une case, pas en glissant le doigt ; il manque une ligne dans RvmDrumPattern.kt et l'arrêt de la démonstration avant le calcul dans RhythmScreen.kt, hors du lot

« corrige: » est le mot que lit le portail : ces points sont tentés, un testeur neuf doit les constater.
