# P-34 : rapport (Pad Live : prises, partage et pads tenus)

Branche `eq/p-34`, base `dd0573e048` (contient `eq/t18-06` et le paquet 52, `78733ee77a`). Dernier code de l'appli : `d3ea97e3dd`.
État : 23 points : 21 tentés, 1 « déjà fait », 1 en partie (N-02-3 à la réouverture du projet).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-t1801-1 | L'appli est fermée par le téléphone, ou je ferme le projet en pleine prise : ma prise m'attend au retour, et une prise d'un autre projet ne l'efface pas sans me le dire. | tenté |
| S-31-4 | Je passe par « Gros pads » juste après un pack : l'offre « Annuler » m'attend au retour. | tenté |
| S-50-4 | La durée de ma perf est exacte, et je la retrouve après avoir relancé l'appli. | tenté |
| S-91-10 | J'ai posé des pads sur une piste vide : l'offre « Annuler » de Pad Live reste. | tenté |
| S-31-3 | Je touche un second pack pendant que le premier charge : l'offre « Annuler » s'affiche aussi. | tenté |
| S-26-3 | Je change plusieurs fois le mode d'un pad avec « Annuler » : « Boucle » me rend sa vraie longueur, même après avoir relancé l'appli. | tenté |
| S-26-4 | Je quitte une page de pads avant qu'elle soit prête : elle se remplit quand même. | tenté |
| S-50-7 | Je tiens un pad et j'en touche un autre pendant que la lecture démarre : mon coup en attente part. | tenté |
| S-20-4 | Un « Coup » d'un groupe finit au moment où je touche le suivant : il ne rejoue pas. | tenté |
| S-n10-7 | Je ferme le projet pendant une perf ou un défi : l'appli me dit qu'il est arrêté. | tenté |
| S-padlive-11 | J'annule une perf rangée : « rangé dans une brique » s'efface. | déjà fait |
| S-05-2 | L'écriture d'une prise échoue pendant que j'en arme une autre : je ne perds pas la première, ou l'appli me dit qu'elle est perdue. | tenté |
| S-02-2 | Je lance « Refaire la mes. » juste quand la partie change : la reprise va dans la partie que j'entends. | tenté |
| S-05-4 | Je modifie le morceau pendant l'écriture des pistes d'une perf : la phrase de fin s'affiche quand même. | tenté |
| S-21-7 | Un partage est en cours : tous les écrans me le disent avec les mêmes mots. | tenté |
| S-31-5 | Un effet est resté allumé avec TalkBack : le panneau me dit de le toucher encore, pas « Lâche : tout revient ». | tenté |
| N-20-1 | Je joue mes pads live depuis un contrôleur, hors de l'écran Pad Live : un pad coupe les autres de son groupe, comme à l'écran. | tenté |
| N-05-1 | J'ouvre une nouvelle perf pendant que les pistes de l'ancienne s'écrivent : sa feuille ne montre pas l'avancement de l'ancienne. | tenté |
| N-57a-2 | Je quitte Pad Live avec une prise finie puis j'ouvre un autre projet sans la poser : elle n'est pas perdue sans un mot. | tenté |
| S-05-3 | Je change de tempo avant une nouvelle prise : la limite de durée annoncée est la bonne. | tenté |
| S-t1804-3 | À la neuvième prise faite à un autre passage, je lis aussi où elle est allée. | tenté |
| N-02-3 | J'inverse ma voix pendant que je refais une de ses mesures : la mesure refaite est à l'endroit voulu, inversée comme le reste. | en partie |
| S-77-1 | Des pads live sonnent seuls, je touche « Arrêt » sur mon contrôleur : ils s'arrêtent et l'appli le dit. | tenté |

## Rouge puis vert (nombre de tests rouges avant)
```
71020474a6 rouge: the played take outlives the app and its project, and what ends with a project is said
d8f7f7aa77 vert: the played take outlives the app and its project, and what ends with a project is said
2b0899eb92 rouge: the « Annuler » of a pack waits while it is hidden, and a perf is found again with its own length
94ef862f6b vert: the « Annuler » of a pack waits while it is hidden, and a perf is found again with its own length
5bc24b436f rouge: a pad keeps its length, every page left is filled, and no hit comes back or is taken back
d13ec87159 vert: a pad keeps its length, every page left is filled, and no hit comes back or is taken back
37510fe506 rouge: pads live, partage de perf dit au bon moment, effet tenu avec TalkBack, pads et arrêt d'un contrôleur
d794fde6a5 vert: pads live, partage de perf dit au bon moment, effet tenu avec TalkBack, pads et arrêt d'un contrôleur
e22945870f rouge: P-34 a bar sung again follows the part heard and the voice reversed
4fd4359ef0 vert: P-34 a bar sung again follows the part heard and the voice reversed
```
- `P34PlayedTakeTest` 17 tests, 14 rouges avant ; `P34PadLiveUndoTest` 9, 7 ; `P34PadsTest` 9, 8 ; `P34PerfShareTest`, `P34HeldFxTest` et `P34ControllerTest` 13, 9 vrais rouges (un dixième venait d'un test mal nettoyé) ; `P34MicroTakesTest` 6, 4. Les verts d'emblée sont des témoins, sauf S-padlive-11.
- Changé dans un commit vert : le nettoyage de `P34ControllerTest` et la mesure de largeur de `P34HeldFxTest`.

## Déjà fait
- S-padlive-11 : `P34PlayedTakeTest#theWordOfTheBrickGoesWhenItIsUndoneOnAnotherScreen` est vert sur la base ; l'ancien `RepT17PrisesBrickTest#undoingTheBrickTakesItsWordAway` le montrait déjà.

## Points laissés, avec la ligne voulue
- **N-02-3, en partie** : à l'écran, c'est fait. Si l'appli se ferme avant que la mesure refaite soit cousue, l'ouverture suivante la coud encore à l'endroit, au mauvais endroit (`ProjectOpening.kt`, `withWaitingPassage`, interdit). Lignes voulues, `reversedSince` de `RvmPlaceTake.kt` étant sortie de `RhythmViewModel` pour recevoir les deux sons lus :
  ```kotlin
  val now = FloatWav.read(File(samples, voice.file))
  val sung = punch.clip.file.takeIf { it != voice.file }?.let { File(samples, it) }?.takeIf { it.isFile }?.let(FloatWav::read)
  val part = FloatWav.read(File(samples, take.file))
  val passage = (if (sung != null && reversedSince(now, sung))
      AudioEdits.passage(AudioEdits.reverse(now), punch, part, take.start, take.bpm)?.let { AudioEdits.Passage(AudioEdits.reverse(it.pcm), leadSeconds = 0.0) }
  else AudioEdits.passage(now, punch, part, take.start, take.bpm)) ?: return withKeptTake(take)
  ```
- **S-31-5, plus sûr** : `HeldFx.kt` reconnaît TalkBack à la position 0,25. Le dire en clair demande `PadLiveScreen.kt`, `HeldEffect` (interdit) : passer `spoken = true` avec l'appel `trackNow?.invoke(middle ?: androidx.compose.ui.geometry.Offset.Zero, 0.25f)`.
- **S-05-2, côté micro** : `RvmRecordAudio.kt` n'avait rien à changer ; `TakeVault` écrit hors de l'écran et dit déjà un échec.
- Limites voulues : `docs/decisions/p-34.md`.

## Anciens tests et textes changés
- `C18t26PadsTest#aPageLeftAndBackIsNotFilledTwice` : remplacé par S-26-4, « Je quitte une page de pads avant qu'elle soit prête : elle se remplit quand même. »
- `L19PerfShareCancelTest` : remplacé par S-21-7, « Un partage est en cours : tous les écrans me le disent avec les mêmes mots. »
- Retirée des 14 `mixer.json` : « Un export est déjà en cours : attends qu'il finisse. », qui ne sert plus. Aucune clé orpheline. Sept phrases neuves dans les 14 `p_34.json`.

## Vérifications
- Sur `d3ea97e3dd` (dernier code du lot) : `padlive.*`, `*P34*`, `*T1801*`, `*T1804*`, `*Tour11PadLiveVerdicts*` : 868 tests, 2 rouges, tous deux hérités et nommés par la fiche du chef (`C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`, `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt`). Garde transverse : VERT (48 classes, 757 tests). Self-test : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés, les sièges).
- Sur `4fd4359ef0`, pas rejoués depuis : `midi.*`, `*C18t02*`, `*C18t77*`, `*L19*`, `*Video*`, les six `CaptureMatrix*` (passage de 1457 tests, les 2 mêmes rouges) ; `P34MicroTakesTest` et ses voisins (249 tests, 0 rouge) ; `:project-model:test` en entier, vert. Depuis, seuls `PlayedTake.kt`, `PadLiveController.kt` et deux tests du lot ont changé.
- Après `d3ea97e3dd`, seul `P34PlayedTakeTest` a changé (deux tests ne prouvaient plus rien, la lecture n'y commençait pas) : rouges sans leurs corrections, retirées exprès, puis `*P34*`, `*PadLiveTakeTest*`, `*T1801*` : 82 tests, 0 rouge.
- Captures regardées en entier, non commitées : Pad Live avec le filtre puis le roulement laissés allumés (français, anglais, arabe), et le filtre sous un doigt, à 360 dp. Phrases entières.
- Pas vérifié : le son à l'oreille et un vrai TalkBack sur un téléphone.

## Corrigé après la première relecture
- La perf fermée au ✕ ne revient plus à la réouverture de son projet. Rouge puis vert : `P34PadLiveUndoTest#aPerfClosedInItsProjectOpenedAgainDoesNotComeBack`.
- Le projet fermé est nommé dans la langue de l'appli. Rouge puis vert : `P34PlayedTakeTest#theProjectClosedIsNamedInMyLanguage`.
- Téléphone plein, projet refermé aussitôt : la prise n'est plus perdue. Rouge puis vert : `P34PlayedTakeTest#aTakeNotWrittenIsNotLostWhenItsProjectIsClosedAgainAtOnce`.
- Une prise jetée pendant que son projet s'ouvre ne revient plus. Rouge puis vert : `P34PlayedTakeTest#aTakeThrownAwayAsItsProjectOpensDoesNotComeBack`.
- La perf, les longueurs et les prises n'écrivent plus en même temps dans `take/`. **Sans test rouge** : course trouvée à la lecture, jamais reproduite.
- Course trouvée par un passage rouge (`PadLiveTakeTest#cutEverythingEndsTheTakeLikeItsButton`) : la réponse du disque pouvait tomber en pleine ouverture. Mesuré par une sonde non commitée : 1 ouverture sur 400 avant, 0 sur 400 après. Pas de test gardé : la course est trop rare pour rougir à coup sûr.
- `P34PlayedTakeTest#aTakeNotWrittenWhileAnotherIsArmedIsNotLost` était instable, par sa faute : il supposait que l'échec d'écriture arrive après le geste (faux 25 fois sur 400). Le test accepte maintenant les deux ordres ; l'appli n'a pas changé sur ce point.
- **Laissé** : la phrase de l'effet laissé allumé se reconnaît à la position exacte donnée au lecteur d'écran (`SPOKEN_ACROSS`). Un doigt posé pile là la lit jusqu'à son premier mouvement. Le régler demande `PadLiveScreen.kt`, interdit à ce lot.
- **Laissé**, trouvé à la lecture : si un autre projet se ferme pendant que les prises de celui-ci sont relues (fermeture de plus de 10 s), une prise peut n'apparaître qu'à l'ouverture suivante. Son fichier reste ; rien n'est perdu.

## Vu en passant, hors du lot
- Sur un téléphone haut, le tempo du bas (« − 124 BPM + ») se dessine par-dessus le panneau d'un effet tenu, avec un doigt comme avec TalkBack ; ce lot n'y a pas touché. `PadLiveScreen.kt` (interdit), ligne 432, voulu : `if (reach && held.kind == null) PadLiveReachTempo(ui, actions) else if (reach) Spacer(Modifier.height(NOTES_ROOM - 8.dp))`.

## Pour le portail
tests: *P34*
fichiers: app/src/main/java/com/pocketstudio/app/export/video/VideoExport.kt, app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt, app/src/main/java/com/pocketstudio/app/padlive/HeldFx.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt, app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLivePads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordAudio.kt, app/src/test/java/com/pocketstudio/app/P34PlayedTakeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t26PadsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/L19PerfShareCancelTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P34ControllerTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P34HeldFxTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P34PadLiveUndoTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P34PadsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P34PerfShareTest.kt, app/src/test/java/com/pocketstudio/app/remix/P34MicroTakesTest.kt, project-model/src/main/resources/i18n/, docs/decisions/p-34.md
chemin: Pad Live, appli tuée puis rouverte | test: P34PlayedTakeTest#theTakeWaitsAfterThePhoneClosedTheApp
chemin: Pad Live, Gros pads et retour | test: P34PadLiveUndoTest#theOfferOfAPackWaitsWhileBigPadsAreShown
chemin: Pad Live, feuille de la perf après relance | test: P34PadLiveUndoTest#thePerfIsFoundAgainAfterTheAppWasStartedAgain
chemin: Pad Live, pads posés sur une piste vide | test: P34PadLiveUndoTest#thePadsPutOnAnEmptyTrackKeepTheOfferOfAPack
chemin: Pad Live, liste des packs | test: P34PadLiveUndoTest#aSecondPackTouchedMeanwhileKeepsTheOffer
chemin: Pad Live, réglages d'un pad | test: P34PadsTest#aHitKeepsItsLengthAfterTheAppWasStartedAgain
chemin: Pad Live, pages de pads | test: P34PadsTest#everyPageLeftBeforeItIsReadyIsFilled
chemin: Pad Live, deux doigts au départ | test: P34PadsTest#aSecondFingerDoesNotTakeBackTheHitThatWaits
chemin: Pad Live, coups d'un même groupe | test: P34PadsTest#aHitOverAsTheNextOfItsGroupIsTouchedIsNotHeardAgain
chemin: Projet fermé pendant un défi | test: P34PlayedTakeTest#aChallengeEndedByTheProjectClosingIsSaid
chemin: Perf rangée puis annulée sur un autre écran | test: P34PlayedTakeTest#theWordOfTheBrickGoesWhenItIsUndoneOnAnotherScreen
chemin: Pad Live, prise non écrite pendant une autre | test: P34PlayedTakeTest#aTakeNotWrittenWhileAnotherIsArmedIsNotLost
chemin: Remix, « Refaire la mes. » au changement de partie | test: P34MicroTakesTest#aBarSungAgainAsThePartChangesGoesWithThePartHeard
chemin: Feuille de la perf, pistes écrites | test: P34PerfShareTest#theEndIsSaidWhenTheSongChangedMeanwhile
chemin: Perf et vidéo pendant un partage | test: P34PerfShareTest#aShareUnderWayIsSaidTheSameEverywhere
chemin: Pad Live, panneau d'un effet tenu | test: P34HeldFxTest#theFilterLeftOnWithAScreenReaderSaysToTouchAgain
chemin: Contrôleur, pad live | test: P34ControllerTest#aPadOfAControllerCutsTheOthersOfItsGroup
chemin: Feuille d'une nouvelle perf | test: P34PerfShareTest#theSheetOfANewPerfDoesNotShowTheWritingOfTheOld
chemin: Autre projet ouvert, prise non posée | test: P34PlayedTakeTest#aTakeLeftWaitingInTheProjectClosedIsSaid
chemin: Pad Live, limite de la prise | test: P34PlayedTakeTest#theLimitSaidAfterATempoChangeIsTheRealOne
chemin: Remix, neuvième prise | test: P34MicroTakesTest#theNinthTakeMadeElsewhereSaysWhereTheOneBeforeWent
chemin: Remix, voix inversée pendant la reprise | test: P34MicroTakesTest#aBarSungAgainWhileTheVoiceIsReversedIsReversedWithIt
chemin: Contrôleur, bouton « Arrêt » | test: P34ControllerTest#theStopOfPadsSoundingAloneIsSaid
chemin: Projet fermé en pleine prise | test: P34PlayedTakeTest#theTakeBeingRecordedWaitsWhenItsProjectIsClosed
chemin: Prise d'un autre projet | test: P34PlayedTakeTest#theTakeOfAnotherProjectDoesNotWipeTheFirst
chemin: Projet fermé pendant une perf | test: P34PlayedTakeTest#aPerfEndedByTheProjectClosingIsSaid
chemin: Réglages d'un pad, « Annuler » répété | test: P34PadsTest#aHitUndoneTakesTheLengthItHadThen
chemin: Roulement laissé allumé avec TalkBack | test: P34HeldFxTest#theRollLeftOnWithAScreenReaderSaysToTouchAgain
chemin: Panneau d'un effet, 14 langues | test: P34HeldFxTest#theWordsAreWholeInEveryLanguage
chemin: Remix, voix normalisée puis inversée | test: P34MicroTakesTest#aBarSungAgainWhileTheVoiceIsNormalisedThenReversedIsReversedWithIt
corrige: S-t1801-1 | gravité: moyen
corrige: S-31-4 | gravité: mineur
corrige: S-50-4 | gravité: mineur
corrige: S-91-10 | gravité: mineur
corrige: S-31-3 | gravité: mineur
corrige: S-26-3 | gravité: mineur
corrige: S-26-4 | gravité: mineur
corrige: S-50-7 | gravité: mineur
corrige: S-20-4 | gravité: mineur
corrige: S-n10-7 | gravité: mineur
corrige: S-05-2 | gravité: moyen
corrige: S-02-2 | gravité: mineur
corrige: S-05-4 | gravité: mineur
corrige: S-21-7 | gravité: mineur
corrige: S-31-5 | gravité: mineur
corrige: N-20-1 | gravité: mineur
corrige: N-05-1 | gravité: mineur
corrige: N-57a-2 | gravité: moyen
corrige: S-05-3 | gravité: mineur
corrige: S-t1804-3 | gravité: mineur
corrige: S-77-1 | gravité: mineur

« corrige: » est le mot que lit le portail : ces points sont tentés, un testeur neuf doit les constater. Gravités : la fiche dit « petit défaut » ; « moyen » pour les trois prises perdues.
chemin: Projet rouvert, perf fermée au ✕ | test: P34PadLiveUndoTest#aPerfClosedInItsProjectOpenedAgainDoesNotComeBack
chemin: Projet refermé aussitôt, téléphone plein | test: P34PlayedTakeTest#aTakeNotWrittenIsNotLostWhenItsProjectIsClosedAgainAtOnce
chemin: Projet rouvert, prise jetée aussitôt | test: P34PlayedTakeTest#aTakeThrownAwayAsItsProjectOpensDoesNotComeBack
chemin: Projet fermé, son nom en anglais | test: P34PlayedTakeTest#theProjectClosedIsNamedInMyLanguage
