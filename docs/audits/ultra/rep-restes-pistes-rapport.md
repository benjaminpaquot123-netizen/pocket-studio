# Rapport du lot REP-RESTES-PISTES « notes, pistes, automations, écoute seule » (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/rep-restes-pistes`, partie de `416929e213`, une fusion : l'intégration `89f331558c`.

| Point | Défaut | Phrase d'acceptation | État | Preuve |
|---|---|---|---|---|
| 1 | C18-rythme-248 | Changer le son d'une couche écoutée seule : la puce et ce qu'on entend disent la même chose. | tenté | `RepRestesPistesLayerTest#aLayerWhoseSoundChangedLetsGoOfTheListening` |
| 2 | relecture 84, gêne 1 | Une partie du morceau lancée pendant l'écoute seule d'une prise se joue ; rien ne la ramène à la prise. | tenté | `RepRestesPistesAloneTest#aPartOfTheSongLaunchedIsNotPulledBackToTheTake` et `#theSongGoesOnWhenTheTakeIsNoLongerAlone` |
| 2 | relecture 84, gêne 2 | Une autre prise choisie pendant l'écoute seule s'entend tout de suite. | tenté | `RepRestesPistesAloneTest#anotherTakeChosenIsHeardAtItsOwnPlace` |
| 2 | trouvé en route | Morceau vidé pendant l'écoute seule : la boucle reprend normalement ensuite. | tenté | `RepRestesPistesAloneTest#aSongEmptiedMeanwhileIsLeft` |
| 3 | S06 | Une boucle pleine est dite, même après quatre touches jouées trop tôt. | tenté | `RepRestesPistesTakeTest#theFullLoopIsSaidAfterFourKeysTooEarly` |
| 4 | V2-056 | À huit pistes, ma mélodie jouée sur ma propre piste ajoutée (la première piste : laissée, voir plus bas) s'entend aussi dans les autres parties. | tenté | `RepRestesPistesTakeTest#aMelodyTakeOnMyOwnTrackPlaysInTheOtherParts` |
| 5 | V2-066, reste | ✕ d'une version pendant une prise, puis « Annuler ». | laissé, hors liste | ligne plus bas |
| 6 | S23 | Un volume qui suit une courbe me le dit en Mode simple. | laissé, hors liste | ligne plus bas |
| 7 | AIL-13 | Une brique dupliquée garde sa voix ; sinon l'appli le dit. | tenté | `RepRestesPistesSceneTest#aBrickDuplicatedKeepsItsVoice`, `#aBrickDuplicatedWhilePlayingKeepsItsVoiceToo`, `#aVoiceThatFindsNoTrackIsSaid` |
| 8 | RvmAutomationPush vers la ligne 15 | La courbe entendue est celle de la brique que la piste joue. | déjà juste, vert d'emblée, code inchangé | `RepRestesPistesCurveTest#theCurveOfTheBrickTheTrackPlaysStays` |
| 9 | C18-rythme-420 | Après « Annuler » puis « Rétablir », enlever la courbe enlève aussi son filtre. | en partie : projet rouvert laissé | `RepRestesPistesCurveTest#aSweepUndoneThenRedoneStillTakesItsFilterAway` et `#aSweepRemovedThenBroughtBackStillTakesItsFilterAway` |
| 9 | C18-rythme-314 | « Annuler » général : la bannière part avec le tempo. | laissé, hors liste | ligne plus bas |
| 10 | C18-rythme-191 | « Écouter seul » un pad sans coup me le dit. | tenté | `RepRestesPistesAloneTest#aPadWithoutAHitIsNotLoopedInSilence` |
| 10 | C18-rythme-193 | Le casque d'une piste de la chanson dit aussi que la chanson dépasse la boucle. | tenté | `RepRestesPistesStemSoloTest#theHeadphonesSayTheSongRunsPastTheLoop` |
| 10 | C18-rythme-243 | Retirer les solos par la bannière laisse seule la piste écoutée seule. | tenté | `RepRestesPistesAloneTest#theBannerLeavesTheTrackHeardAloneAlone` |
| 10 | C18-rythme-429, 451, 316, 319, 405 | voir plus bas | laissés, hors liste | lignes plus bas |

tests: RepRestesPistesLayerTest, RepRestesPistesAloneTest, RepRestesPistesTakeTest, RepRestesPistesSceneTest, RepRestesPistesStemSoloTest, RepRestesPistesCurveTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAlone.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTakePick.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixer.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemSolo.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, et c18t_84.json dans 14 langues (deux phrases)

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesAloneTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesBase.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesCurveTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesLayerTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesSceneTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesStemSoloTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesPistesTakeTest.kt, project-model/src/main/resources/i18n/*/c18t_84.json

chemin: Rythme, couche écoutée seule, son de la couche changé | test: RepRestesPistesLayerTest#aLayerWhoseSoundChangedLetsGoOfTheListening
chemin: Prise du morceau écoutée seule, puis une partie lancée | test: RepRestesPistesAloneTest#aPartOfTheSongLaunchedIsNotPulledBackToTheTake
chemin: Prise du morceau écoutée seule, autre prise choisie | test: RepRestesPistesAloneTest#anotherTakeChosenIsHeardAtItsOwnPlace
chemin: Prise du morceau écoutée seule, morceau vidé, puis retour | test: RepRestesPistesAloneTest#aSongEmptiedMeanwhileIsLeft
chemin: Batterie, « Écouter seul » d'un pad vide | test: RepRestesPistesAloneTest#aPadWithoutAHitIsNotLoopedInSilence
chemin: Bannière des solos, piste écoutée seule | test: RepRestesPistesAloneTest#theBannerLeavesTheTrackHeardAloneAlone
chemin: Prise au clavier, boucle pleine | test: RepRestesPistesTakeTest#theFullLoopIsSaidAfterFourKeysTooEarly
chemin: Prise de mélodie à huit pistes, autres parties | test: RepRestesPistesTakeTest#aMelodyTakeOnMyOwnTrackPlaysInTheOtherParts
chemin: Rythme, brique avec une voix dupliquée | test: RepRestesPistesSceneTest#aBrickDuplicatedKeepsItsVoice
chemin: Remix, casque d'une piste de la chanson | test: RepRestesPistesStemSoloTest#theHeadphonesSayTheSongRunsPastTheLoop
chemin: Filtre (balayage), ↶ puis ↷, courbe enlevée | test: RepRestesPistesCurveTest#aSweepUndoneThenRedoneStillTakesItsFilterAway

corrige: C18-rythme-248 | gravité: moyen
corrige: S06 | gravité: moyen
corrige: V2-056 | gravité: moyen
corrige: AIL-13 | gravité: moyen
corrige: C18-rythme-420 | gravité: moyen
corrige: C18-rythme-191 | gravité: mineur
corrige: C18-rythme-193 | gravité: mineur
corrige: C18-rythme-243 | gravité: mineur

## Rouge puis vert
- 1 : `b52f85a0e5` puis `f53acf3a23`. 2, 191, 243 : `687d3a1f51` puis `029792c2a8`. Morceau vidé : `62d784eac4` puis `ff9669abb7`. 3 et 4 : `3cea39fe9c` puis `ebeb33a113`. 7 : `a21508aa1f` puis `69fc208c41`. 193 : `da8f838194` puis `41679488a1`. 9 : `cc6f170dbb` puis `4841d944a8`.
- Les tests `control_…` sont des témoins, verts d'emblée. Point 8 : un premier essai rouge était faux (le faux moteur comptait les points de la partie en attente) ; banc du test corrigé, vert d'emblée.

## Laissé : ce qui demande un fichier hors liste
- **V2-066** : `record/SongVersionsSheet.kt`. ✕ ne devrait pas s'ouvrir pendant une prise (ou « Annuler » agir pendant elle). Pas d'essai.
- **S23** : `mixer/SimpleMix.kt`, dans `StripBody` sous le `MixFader`, et près de `mix_reset` quand une piste au moins est concernée : le texte déjà traduit de `ControlSpot.kt:49`, « Une courbe fait bouger ce réglage pendant la lecture. ». `SimpleTrack` doit apprendre qu'un volume a une courbe (`automation.any { it.target.kind == VOLUME && … }`), à remplir là où il est créé.
- **420, projet rouvert** : le modèle devrait garder l'origine du filtre (un champ de `Insert`).
- **314** : la bannière vit dans `_tempoSet`, `RvmTempoSet.kt`. À y ajouter : l'effacer dès que `project.value.tempoBpm != set.bpm`, appelé après « Annuler » (`RvmHistory.kt`, interdit).
- **429** : `SongVersions.kt` et `Automation.kt` du modèle : `updated + added` puis `.take(MAX_LANES)` fait tomber les courbes de la version. Test qui existe : `Cherche18RythmeModelLongMorceauTest#aVersionTakenBackHasItsFadeWithTheSixteenCurvesTaken`.
- **451** : `RvmTempoSet.kt`, `setSheetTempoBody` : quand `clean` redevient le tempo d'avant la feuille, retirer l'étape au lieu de la remplacer. Test : `Cherche18RythmeFeuilleTempoTest#aTempoTriedThenPutBackLeavesNothingToUndo`.
- **316** : `RvmListenChoice.kt`, `keepLoopChoice` ne doit rien écrire quand `_loopArmedBySelf.value`, en gardant `loopCutOn` à l'extinction. Retirer seulement l'appel de `RvmScenes.kt` casserait, à la lecture, C18-rythme-372. Test : `Cherche18RythmeDrapeauxTest#aLoopThatWentOnByItselfIsNotThereWhenTheProjectIsOpenedAgain`.
- **319** : `RvmListenChoice.kt` (`setSongLoopsBody`), `RvmDrumBars.kt` (`setDrumBarsBody`) et `RvmWholeSong.kt` (`endAloneAfterOnePass`, interdit) : revoir la fin armée. Tests : `Cherche18RythmeDrapeauxTest#startOverChosenDuringTheSinglePassIsHeard`, `Cherche18RythmeUnPassageTest#onePassOfAPartMadeLongerPlaysItWhole`.
- **405** : `RvmPlaySong.kt`, `playSongPartBody` : quand le second toucher remet `queued = -1`, remettre aussi `_playFrom.value` et `playFromChosen` à leur valeur d'avant le premier. Test : `Cherche18RythmeCopieSansSuivreTest#aPartTakenBackIsNoLongerTheStart`.
- Signalé par le lot 86, hors liste aussi : trait de lecture (`AppRoot.kt`, `AutomateSheet.kt`).
- Aucun de ces points n'a été rejoué ni essayé ici : lus seulement, les lignes voulues ci-dessus sont des propositions non testées.

## Vérifications
- `:project-model:test` en entier : 2 460 verts. Un rouge trouvé en route était le mien (« pad » en lettres latines dans la phrase arabe), réparé dans `1f885071d7`.
- Self-test du banc sur `1536652e75` : vert (401 verts, 0 rouge, 168 sautés).
- Garde transverse sur `1536652e75` : verte (48 classes, 757 tests). `shards.py policy` et `selftest` : verts.
- Tests ciblés et anciens tests des fichiers touchés sur la tête fusionnée, avant la réparation ci-dessous (après elle : `*RepRestesPistes*`, `*C18t84*`, `*C18t86*`, `*AloneListen*`, `*Layer*`, verts) : 764 lancés, 204 sautés (sièges), 1 rouge, déjà là au départ : `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt`, rejoué sur `416929e213`, même échec (120 attendu, 114 obtenu). Il attend que la bannière reprenne un tempo changé depuis, ce que la phrase de C18-rythme-314 (lot 86, `42130b9353`) interdit. À recaler par le lot qui tient ce fichier ; hors liste ici.
- Écrans : les deux phrases neuves regardées sur l'écran entier (360 dp) en français, allemand et arabe : rien de coupé, ▶ et les onglets restent libres. Pas de son écouté : seules les commandes envoyées au moteur sont vérifiées.

## Après la première relecture
- Écoute seule d'une prise commencée musique arrêtée, partie du morceau lancée, écoute éteinte : le morceau demandé s'arrêtait. Rouge `cadc00628c`, vert `1536652e75`. Le test couvre la partie en attente de sa mesure, pas le morceau déjà en cours.
- Bloc devenu inutile retiré de `RvmTrackPush.kt` (un son changé passe par l'envoi complet, plus haut).
- V2-056, laissé : quand la mélodie prise est la **première** piste (huit pistes, son choisi à la main, vide partout), la prise s'y écrit mais ne joue pas dans les autres parties. `SimpleMelody.spread` (`project-model`, hors liste) ne connaît que les pistes ajoutées (`p.tracks`) ; il lui faudrait `p.instrumentTracks`, et la même chose à `RvmRecordNotes.kt:24`. Déjà là avant le lot, cas rare. V2-056 n'est donc tenté que pour les pistes ajoutées.
