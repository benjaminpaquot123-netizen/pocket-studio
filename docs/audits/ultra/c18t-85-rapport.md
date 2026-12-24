# Rapport du lot C18T-85 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-85`, partie de `60fdc7149`.
Rouge `f7356ef28`, vert `2e167c230`, test ajouté `4d267a94f`. L'intégration (`9b03ff265`) est déjà contenue dans la branche.
Choix : `docs/decisions/c18t-85.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-123 | gêne | tenté | C18t85SilenceTest#deletingTheFrozenTrackInTheSongGivesTheNotesBack ; #emptyingTheFrozenTrackInTheSongGivesTheNotesBack |
| C18-rythme-149 | gêne | tenté | C18t85GelTest#aFrozenInstrumentStaysSilentWhenATrackIsAdded ; #aFrozenInstrumentStaysSilentWhenATrackIsDuplicated ; #aFrozenInstrumentStaysSilentWhenATrackIsDeleted |
| C18-rythme-310 | gêne | tenté | C18t85DeuxTravauxTest#theFailureOfAPackIsStillSaidAfterAFreezeEnds ; #theFailureOfAPackIsStillSaidAfterALaterFreeze |
| C18-rythme-327 | gêne | tenté | C18t85PisteGeleeTest#aPassageOnAFrozenSoundIsRefusedInWords |
| C18-rythme-369 | gêne | tenté | C18t85PremierePriseTest#theFirstTakeOfAPartIsHeardWithTheVoiceSoundTheMixerShows |
| C18-rythme-370 | gêne | tenté | C18t85PremierePriseTest#aVoicePlayedAloneIsNotCutWhenTheTempoGoesUp ; #aVoicePlayedAloneComesBackAtOnceWhenTheTempoGoesDown |
| C18-rythme-374 | gêne | tenté | C18t85VolumePriseTest#normaliseLeavesAQuietTakeUnderItsCeiling |
| C18-rythme-378 | gêne | tenté | C18t85CoupeTest#aBarSungAgainAfterNormaliseIsAsLoudAsItsNeighbours ; #aBarSungAgainAnotherDayAfterNormaliseIsAsLoudAsItsNeighbours |
| C18-rythme-438 | gêne | tenté | C18t85RenduFideleTest#theFrozenSoundIsNotTurnedDownByTheGeneralVolume |
| C18-rythme-439 | gêne | tenté | C18t85RenduFideleTest#theFrozenSoundDoesNotHoldTheWholeMixsFilterCurve |
| C18-rythme-440 | gêne | tenté | C18t85RenduFideleTest#capturingAPartOfASongLeavesTheSongsPlace |
| C18-rythme-442 | gêne | tenté | C18t85RenduFideleTest#theGuidePlaysTheDropWithItsOwnEffectWhateverSceneIsShown |
| AIL-17 | gêne | tenté | C18t85PadEnversTest#aLivePadPlayedBackwardsIsKeptAsHeard |
| S16 | gêne | tenté | C18t85DeuxTravauxTest#aSecondFreezeDuringTheFirstSaysWhy ; #aFreezeWithoutTheAudioEngineSaysSo ; #aFreezeWhoseSongWentAwaySaysSo ; #aFreezeWithNoAudioTrackLeftAtItsEndSaysSo |

Phrases d'acceptation :
- C18-rythme-123 : « Pendant le morceau, je supprime ou je vide la piste gelée : l'instrument rejoue aussitôt, dans cette partie comme dans la suivante. »
- C18-rythme-149 : « Un instrument gelé s'entend une seule fois, même quand j'ajoute, je duplique ou je supprime une piste pendant la lecture. »
- C18-rythme-310 : « Un pack qui n'a pas pu être lu le dit, même si une piste se gèle pendant ou après l'import, jusqu'à ce que je l'aie lu ou relancé. »
- C18-rythme-327 : « « Refaire un passage » sur un son gelé est refusé avant d'ouvrir le micro : l'appli dit de dégeler d'abord. »
- C18-rythme-369 : « Dès le premier ▶ après une première prise de voix, je l'entends avec les effets que la table montre, morceau ou pas. »
- C18-rythme-370 : « Quand je change le tempo pendant l'écoute, la voix va jusqu'à sa fin et revient au premier tour où elle tient, comme après ■ ▶. »
- C18-rythme-374 : « Après « Normaliser », le point le plus fort d'une prise, volume du clip compris, ne dépasse pas +3 dB. »
- C18-rythme-378 : « Après « Normaliser », une mesure refaite à la même distance du micro s'entend au niveau des mesures gardées. »
- C18-rythme-438 : « Geler une piste ne change pas son niveau, quel que soit le volume général. »
- C18-rythme-439 : « Une piste gelée ne contient que son propre son : le filtre dessiné sur tout le morceau ne s'entend qu'une fois. »
- C18-rythme-440 : « Ce que je capture sur un pad est ce que l'export de la même boucle donne. »
- C18-rythme-442 : « L'écoute « Sans » / « Avec » du Guide joue chaque partie avec ses propres effets, quelle que soit la partie affichée. »
- AIL-17 : « Je garde dans ma bibliothèque un pad live joué à l'envers : le son gardé est celui que j'entends. »
- S16 : « Je fige une piste : elle est figée, ou l'appli me dit pourquoi non. »

tests: C18t85CoupeTest, C18t85DeuxTravauxTest, C18t85GelTest, C18t85PadEnversTest, C18t85PisteGeleeTest, C18t85PremierePriseTest, C18t85RenduFideleTest, C18t85SilenceTest, C18t85VolumePriseTest

fichiers: app/src/main/java/com/pocketstudio/app/audio/AudioEdits.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioJob.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioTracks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFreeze.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepInLibrary.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixerPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceTake.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPushInsertScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmResample.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTempo.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85CoupeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85DeuxTravauxTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85GelTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85PadEnversTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85PisteGeleeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85PremierePriseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85RenduFideleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85SilenceTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t85VolumePriseTest.kt, project-model/src/main/resources/i18n/ar/c18t_85.json, project-model/src/main/resources/i18n/de/c18t_85.json, project-model/src/main/resources/i18n/en/c18t_85.json, project-model/src/main/resources/i18n/es/c18t_85.json, project-model/src/main/resources/i18n/hi/c18t_85.json, project-model/src/main/resources/i18n/id/c18t_85.json, project-model/src/main/resources/i18n/it/c18t_85.json, project-model/src/main/resources/i18n/ja/c18t_85.json, project-model/src/main/resources/i18n/ko/c18t_85.json, project-model/src/main/resources/i18n/nl/c18t_85.json, project-model/src/main/resources/i18n/pl/c18t_85.json, project-model/src/main/resources/i18n/pt-BR/c18t_85.json, project-model/src/main/resources/i18n/tr/c18t_85.json, project-model/src/main/resources/i18n/zh-CN/c18t_85.json

mesure avant: sur `f7356ef28`, les 14 points échouent à leur test, les témoins sont verts. Le test de 149 y était rouge pour une raison en partie fausse (voir « Trouvé en route ») ; sa version corrigée est rouge sans la réparation (3 échecs) et verte avec.

mesure après: sur `2e167c230`, les 38 tests C18t85 sont verts, puis les 39 avec le test ajouté de 378 ; les anciens tests cités par la fiche et une centaine de classes voisines sont verts ; `:project-model:test` entier : un seul rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, annoncé comme hérité par la fiche et sans aucune phrase de ce lot. Garde transverse verte (48 classes, 757 tests, ce même rouge mis à part).

chemin: Pistes audio, piste gelée supprimée ou vidée pendant le morceau | test: C18t85SilenceTest#deletingTheFrozenTrackInTheSongGivesTheNotesBack
chemin: Sons, « + Piste » pendant que le morceau joue | test: C18t85GelTest#aFrozenInstrumentStaysSilentWhenATrackIsAdded
chemin: Import d'un pack illisible, un gel en même temps | test: C18t85DeuxTravauxTest#theFailureOfAPackIsStillSaidAfterAFreezeEnds
chemin: Pistes audio, « Refaire un passage » sur une piste gelée | test: C18t85PisteGeleeTest#aPassageOnAFrozenSoundIsRefusedInWords
chemin: Pistes audio, première prise de voix puis ▶ | test: C18t85PremierePriseTest#theFirstTakeOfAPartIsHeardWithTheVoiceSoundTheMixerShows
chemin: Tempo changé pendant l'écoute d'une voix | test: C18t85PremierePriseTest#aVoicePlayedAloneIsNotCutWhenTheTempoGoesUp
chemin: Pistes audio, « Normaliser » une prise au volume monté | test: C18t85VolumePriseTest#normaliseLeavesAQuietTakeUnderItsCeiling
chemin: Pistes audio, mesure refaite après « Normaliser » | test: C18t85CoupeTest#aBarSungAgainAfterNormaliseIsAsLoudAsItsNeighbours
chemin: Sons, « Geler la piste » avec le volume général baissé | test: C18t85RenduFideleTest#theFrozenSoundIsNotTurnedDownByTheGeneralVolume
chemin: Sons, « Geler la piste » avec un filtre dessiné sur tout le morceau | test: C18t85RenduFideleTest#theFrozenSoundDoesNotHoldTheWholeMixsFilterCurve
chemin: Capturer la boucle sur un pad | test: C18t85RenduFideleTest#capturingAPartOfASongLeavesTheSongsPlace
chemin: Guide, écoute « Sans » / « Avec » | test: C18t85RenduFideleTest#theGuidePlaysTheDropWithItsOwnEffectWhateverSceneIsShown
chemin: Pad live à l'envers, « Garder dans ma bibliothèque » | test: C18t85PadEnversTest#aLivePadPlayedBackwardsIsKeptAsHeard
chemin: Sons, « Geler la piste » qui n'aboutit pas | test: C18t85DeuxTravauxTest#aSecondFreezeDuringTheFirstSaysWhy

corrige: C18-rythme-123 | gravité: moyen
corrige: C18-rythme-149 | gravité: moyen
corrige: C18-rythme-310 | gravité: moyen
corrige: C18-rythme-327 | gravité: moyen
corrige: C18-rythme-369 | gravité: moyen
corrige: C18-rythme-370 | gravité: moyen
corrige: C18-rythme-374 | gravité: moyen
corrige: C18-rythme-378 | gravité: moyen
corrige: C18-rythme-438 | gravité: moyen
corrige: C18-rythme-439 | gravité: moyen
corrige: C18-rythme-440 | gravité: moyen
corrige: C18-rythme-442 | gravité: moyen
corrige: AIL-17 | gravité: moyen
corrige: S16 | gravité: moyen

## Anciens tests changés
- Aucun test de la branche. Le test rouge de recherche `Cherche18RythmePisteGeleeTest#unfreezingNeverTakesTheRedoneBarAway` (branche de recherche, jamais entré) demandait d'accepter le passage ; il est remplacé par `C18t85PisteGeleeTest#aPassageOnAFrozenSoundIsRefusedInWords` (décision du chef).

## En partie
- C18-rythme-327 : quand l'appli n'a pas encore la permission du micro, `AppRoot.kt` (interdit à ce lot) la demande avant que le refus soit dit ; le micro, lui, ne s'ouvre jamais. Ligne voulue dans `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`, `punch = { id, from, to ->`, comme première condition (`refusedPassage` est déjà `internal` ; importer `com.pocketstudio.app.rhythm.refusedPassage`) :
  `if (rhythmVm.refusedPassage(id)) { /* said on screen */ } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {`

## Non pris (détail, consigne du 24/12)
- C18-rythme-375, C18-rythme-396, C18-rythme-441.

## Trouvé en route
- 149 : quand les écrans suivent la chanson (réglage d'usine), ajouter, dupliquer ou supprimer une piste met la partie en boucle (`loopOnEdit`, par `editedShownScene` dans `Scenes.kt`, qui compare la liste des pistes). Le moteur lâche alors le son gelé (`leaveSongNow`) et l'instrument joue ses notes : une seule fois, donc juste. Le doublon n'arrive que si le morceau continue. Le test dit maintenant laquelle des deux situations il joue, et un témoin garde l'autre.
- Pour le chef : une piste vide ajoutée n'est pas une retouche de la partie ; la mettre en boucle pour cela est discutable. Fichier hors de ce lot, rien changé.

## Restes mineurs
- 378 : une voix coupée, retournée ou recalée sur le tempo après « Normaliser » perd la mesure exacte de sa montée ; l'appli la devine alors à l'oreille, et seulement si le point le plus fort est resté dans la voix. Sinon la mesure refaite entre au niveau du micro, comme avant ce lot.
- 378, après une réouverture : une première prise dont le volume a été réglé d'office par son point le plus fort peut ressembler à une voix normalisée ; un passage refait plus doux est alors remonté au niveau de l'ancien, jamais au-delà de +3 dB.
- 374 : monter le volume du clip après « Normaliser » peut de nouveau dépasser +3 dB ; la phrase ne parle que du moment de « Normaliser ».
- 310 : un son de pad importé après un pack illisible (`sampleJob`, `RvmSampleJob.kt`, interdit à ce lot) efface encore l'échec non lu ; d'avant ce lot. Remède : y garder l'échec comme `audioJob` le fait avec `audioFailure`.
- D'avant ce lot, `putClip` (`RvmPlaceOnTrack.kt`, interdit) : importer un fichier sur une piste gelée garde `frozenFrom` ; l'instrument reste muet dans le morceau et « Dégeler » enlève le son importé. À trier.
- `normalizeAudioBody` (`RvmAudioEdit.kt`, interdit) n'a plus d'appelant : à supprimer.
- 440 : son test vérifie que la capture quitte le morceau comme l'export, pas l'égalité des deux sons.
- 438 et 439 : une piste gelée avant ce lot garde son ancien rendu ; la dégeler puis la regeler la répare.
- Rien n'a été écouté sur un vrai téléphone : tout est prouvé par les tests, avec le moteur du banc ou un moteur factice.
