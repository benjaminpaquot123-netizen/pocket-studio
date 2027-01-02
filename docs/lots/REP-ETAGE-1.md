# REP-ETAGE-1 : le morceau « filtres » du paquet 53b

Rôle : CORRECTEUR. Branche `eq/rep-etage-1`. Base : `eq/paquet-53b` `92f40c1d253b0b5f68ba84673acd8b9bb77e7358`.

## Points de la fiche
1. `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts` : le bouton « Enregistrer » reste sous le doigt quand la musique démarre. `ui/PartHeader.kt`.
2. `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid` : réalignement de `a51409a32b`, vérifié sur la base.
3. `C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks` : reproduire, trouver la cause, réparer à la source.
4. `C18t49AllerVoirTest#seeAfterTheVoiceOnALivePadShowsThatPad` : pareil.
5. `app/screenshots/tour10/roll_360_200_fr.png` : défaut d'affichage ou capture périmée ; rejouer le test laisse l'atelier propre.

## Points ajoutés (fiche corrigée du chef)
6. `CountWordsTest#aCountedWordGoesThroughThePluralRule` : réparer le code, pas le test.
7. `Tour7MixEntryAboveGuideTest#phoneAt100` : reprise de `c2cc6867ec` seule.
8. `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt` : réaligné dans `a51409a32b`.
9. `I18nCatalogTest#noTranslationIsLeftUnused` : à jouer ; vert = « déjà fait ».

## Interdits de la fiche
`app/src/benTest` et recette, zone tuto, `ui/AppSpaces.kt`, `AppRootTuto*.kt`, `AppRootOverlays.kt`, `rhythm/RhythmScreen.kt`, `learn/Spotlight.kt`, `I18n.kt`.

## Ajouts du chef en cours de lot
- Point 1 : `ui/AppRootTracks.kt` (`WithPartHeader`, un paramètre faux par défaut) et `ui/AppRootTabVoice.kt` (son appel), rien d'autre dans ces deux fichiers. À prouver : Cma89 vert, page Rythme inchangée à 200 %.
- Point 6 : textes neufs dans `c18t_02.json`, dans chaque langue ; retrait de 3 anciennes phrases de `c18t_54.json` et d'une de `c18t_91.json`, rien d'autre dans ces deux fichiers, après avoir vérifié que plus aucun code ne les emploie.
