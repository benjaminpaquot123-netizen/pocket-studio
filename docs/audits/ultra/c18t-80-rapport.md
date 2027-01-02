# Rapport du lot C18T-80 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-80`, commits du lot après `917719d7a` (fusions de 40, 67 et 75 sur la tête finie de 21).
Rouge `d5c5b0eaa`, vert `801b736b3`. Après une première relecture : rouge `c46a03ead`, vert `769dafe74`.
Choix : `docs/decisions/c18t-80.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-27 | grave | tenté | C18t80PrisesTest#aPhrasePlayedAcrossATempoChangeIsKeptWhole ; #aNoteHeldAcrossATempoChangeKeepsItsLength |
| C18-rythme-450 | grave | tenté | C18t80PriseApresCoupeTest#aNotePlayedOverTheFillIsWrittenInTheBarHeard ; #aNotePlayedOverTheAssistantsSongIsWrittenInTheBarHeard ; #aPadHitInAPartThatCarriesOnIsWrittenInTheBarHeard |
| C18-rythme-26 | gêne | tenté | C18t80PrisesTest#aHitRecordedOnAPadWithItsOwnLoopIsHeard ; modèle C18t80KeptHitsTest#keptHitsOnAPadWithItsOwnLoopAreHeard |
| C18-rythme-35 | gêne | tenté | C18t80PrisesTest#aChordOnTheVeryFirstBeatOfALiveTakeIsWritten |
| C18-rythme-87 | gêne | tenté | C18t80PartieTest#aPadsTakeWrittenInThePartHeardShowsIt |
| C18-rythme-234 | gêne | tenté | C18t80CarteDePriseTest#redoLeavesTheVersionPutBackAlone |
| C18-rythme-266 | gêne | tenté | C18t80PlaceTest#aKeysTakeMakesRoomInThePartHeard |
| C18-rythme-268 | gêne | tenté | C18t80ClavierTest#twoKeysOnTheSameNoteOfTheScaleAreBothInTheTake ; #aNoteCutByLeavingTheKeysHoldsNoLaterOne |
| C18-rythme-269 | gêne | tenté | C18t80ClavierTest#aKeyLetGoOnAnotherTrackEndsInWhatIsKept |
| C18-rythme-421 | gêne | tenté | C18t80PriseTrioletTest#theHitInsideATripletIsNotOnlySaid ; #aTakeThatAddsNoHitSaysSo ; #keepingHitsAlreadyThereSaysSoWithoutACard |
| C18-rythme-33 | détail | tenté | C18t80PrisesTest#redoTakesAGhostNoteBackToo |
| C18-rythme-76 | détail | tenté | C18t80PrisesTest#takingOutAnEmptyPartDuringATakeSaysTheRightThing |
| C18-rythme-235 | détail | tenté | C18t80CarteDePriseTest#redoWritesNothingInANewTrack |
| C18-rythme-334 | détail | tenté | C18t80PisteSupprimeeTest#keepingWhatWasPlayedPutsNothingOfADeletedTrackInTheNewOne ; #keepingWhatWasPlayedPutsNothingOfATrackUndoneInTheNewOne |
| S19 | détail | tenté | C18t80PriseSansPartieTest#s19_aTakeWithoutAPartLeavesNoNoteOnceAllIsUndone |

Phrases d'acceptation :
- C18-rythme-27 : « Ce que je viens de jouer se garde, même après un changement de tempo. »
- C18-rythme-450 : « Ce que j'enregistre pendant le morceau s'écrit dans la mesure de la boucle que j'entends, même dans une partie qui reprend au milieu. »
- C18-rythme-26 : « Tout coup joué puis gardé ou enregistré s'entend, même sur un pad à boucle plus courte que le motif. »
- C18-rythme-35 : « Une note jouée sur le premier temps d'une prise Live est dans la prise. »
- C18-rythme-87 : « Après une prise de pads, la partie qui a reçu les coups s'affiche (à la mesure suivante au plus), comme pour les touches. »
- C18-rythme-234 : « Une version remise garde tous ses coups ; la carte d'une prise d'avant n'est plus proposée. »
- C18-rythme-266 : « Quand j'enregistre pendant une partie, c'est cette partie qui gagne la place pour ma phrase, et l'autre ne change pas. »
- C18-rythme-268 : « Toutes les notes que j'entends en jouant sont dans la prise, avec leur vraie durée. »
- C18-rythme-269 : « La note gardée a la durée où j'ai tenu la touche, même si j'ai changé de piste entre-temps. »
- C18-rythme-421 : « Le nombre de coups annoncé par la carte de prise est celui des coups neufs dans la grille ; si la prise n'a rien changé, l'appli le dit. »
- C18-rythme-33 : « « Refaire » enlève toutes les notes de la prise, même celles jouées très doucement. »
- C18-rythme-76 : « Si je supprime une partie vide pendant une prise, le message parle de supprimer une partie, pas de la déplacer. »
- C18-rythme-235 : « Une piste neuve reste vide tant que je n'y joue rien. »
- C18-rythme-334 : « « Garder » ne met jamais dans une piste neuve ce qui a été joué sur une piste supprimée. »
- S19 : « Quand j'annule tout après une prise, il ne reste aucune note. »

tests: C18t80CarteDePriseTest, C18t80ClavierTest, C18t80PartieTest, C18t80PisteSupprimeeTest, C18t80PlaceTest, C18t80PriseApresCoupeTest, C18t80PriseSansPartieTest, C18t80PriseTrioletTest, C18t80PrisesTest
Le test du modèle est dans `C18t80KeptHitsTest` (project-model).

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80CarteDePriseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80ClavierTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PartieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PisteSupprimeeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PlaceTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PriseApresCoupeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PriseSansPartieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PriseTrioletTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t80PrisesTest.kt, docs/audits/ultra/c18t-80-rapport.md, docs/decisions/c18t-80.md, project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt, project-model/src/main/resources/i18n/ar/c18t_80.json, project-model/src/main/resources/i18n/de/c18t_80.json, project-model/src/main/resources/i18n/en/c18t_80.json, project-model/src/main/resources/i18n/es/c18t_80.json, project-model/src/main/resources/i18n/hi/c18t_80.json, project-model/src/main/resources/i18n/id/c18t_80.json, project-model/src/main/resources/i18n/it/c18t_80.json, project-model/src/main/resources/i18n/ja/c18t_80.json, project-model/src/main/resources/i18n/ko/c18t_80.json, project-model/src/main/resources/i18n/nl/c18t_80.json, project-model/src/main/resources/i18n/pl/c18t_80.json, project-model/src/main/resources/i18n/pt-BR/c18t_80.json, project-model/src/main/resources/i18n/tr/c18t_80.json, project-model/src/main/resources/i18n/zh-CN/c18t_80.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t80KeptHitsTest.kt

mesure avant: sur les commits rouges : une note de 4 pas tenue pendant un changement de tempo en dure 256, et une phrase de deux notes n'en garde qu'une ; une note entendue au pas 114 de la mélodie s'écrit au pas 2, un coup entendu au pas 18 au pas 2 ; la place va à la partie montrée (64 pas) et non à la partie entendue (16) ; une touche tenue 1 pas en dure 12 ; un coup annoncé, aucun écrit ; « Refaire » vide le coup 4 d'une version remise.

mesure après: 4 pas, deux notes gardées ; pas 114 et 18 ; 64 pas dans la partie entendue, 16 dans l'autre ; 1 pas ; aucun coup annoncé et l'appli le dit ; coup 4 gardé.

chemin: Garder, tempo changé à l'arrêt | test: C18t80PrisesTest#aPhrasePlayedAcrossATempoChangeIsKeptWhole
chemin: Prise pendant le morceau, partie qui reprend au milieu | test: C18t80PriseApresCoupeTest#aNotePlayedOverTheFillIsWrittenInTheBarHeard
chemin: Prise de pads, pad à boucle propre | test: C18t80PrisesTest#aHitRecordedOnAPadWithItsOwnLoopIsHeard
chemin: Live, premier temps de la prise | test: C18t80PrisesTest#aChordOnTheVeryFirstBeatOfALiveTakeIsWritten
chemin: Prise de pads, partie montrée à la fin | test: C18t80PartieTest#aPadsTakeWrittenInThePartHeardShowsIt
chemin: Versions du morceau, carte de prise ouverte | test: C18t80CarteDePriseTest#redoLeavesTheVersionPutBackAlone
chemin: Prise de touches, place pour la phrase | test: C18t80PlaceTest#aKeysTakeMakesRoomInThePartHeard
chemin: Clavier MIDI, gamme verrouillée | test: C18t80ClavierTest#twoKeysOnTheSameNoteOfTheScaleAreBothInTheTake
chemin: Clavier MIDI, piste changée touche tenue | test: C18t80ClavierTest#aKeyLetGoOnAnotherTrackEndsInWhatIsKept
chemin: Prise de pads sur un triolet | test: C18t80PriseTrioletTest#theHitInsideATripletIsNotOnlySaid
chemin: Refaire, note très douce | test: C18t80PrisesTest#redoTakesAGhostNoteBackToo
chemin: Supprimer une partie pendant une prise | test: C18t80PrisesTest#takingOutAnEmptyPartDuringATakeSaysTheRightThing
chemin: Refaire après une piste supprimée | test: C18t80CarteDePriseTest#redoWritesNothingInANewTrack
chemin: Garder après une piste supprimée | test: C18t80PisteSupprimeeTest#keepingWhatWasPlayedPutsNothingOfADeletedTrackInTheNewOne
chemin: Prise Live dans un morceau plein, tout annuler | test: C18t80PriseSansPartieTest#s19_aTakeWithoutAPartLeavesNoNoteOnceAllIsUndone

corrige: C18-rythme-27 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t80PrisesTest#aPhrasePlayedAcrossATempoChangeIsKeptWhole
corrige: C18-rythme-450 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t80PriseApresCoupeTest#aNotePlayedOverTheFillIsWrittenInTheBarHeard
corrige: C18-rythme-26 | gravité: moyen
corrige: C18-rythme-35 | gravité: moyen
corrige: C18-rythme-87 | gravité: moyen
corrige: C18-rythme-234 | gravité: moyen
corrige: C18-rythme-266 | gravité: moyen
corrige: C18-rythme-268 | gravité: moyen
corrige: C18-rythme-269 | gravité: moyen
corrige: C18-rythme-421 | gravité: moyen
corrige: C18-rythme-33 | gravité: mineur
corrige: C18-rythme-76 | gravité: mineur
corrige: C18-rythme-235 | gravité: mineur
corrige: C18-rythme-334 | gravité: mineur
corrige: S19 | gravité: mineur

## Anciens tests changés
Aucun. `C18t80PlaceTest`, neuf dans ce lot, a reçu une ligne dans le commit vert (voir « Trouvé en route »).

## Déjà faits
- C18-rythme-27, en partie : ce qui a été joué juste après un changement de tempo se gardait déjà (C18T-67, `956ba0342`, `#keptAfterATempoChangeHoldsWhatWasJustPlayed`, vert d'emblée). Le reste du défaut est tenté ici.
- S19, en partie : la prise la plus courte s'annulait déjà tout entière (`#s19_theShortestTakeIsWrittenAndUndone`, vert d'emblée). Reste tenté : le morceau plein.

## Non pris
Les quinze points sont tentés. Restent, hors de la liste de fichiers ou du défaut :
- C18-rythme-268, clavier MIDI débranché : si deux touches ramenées à la même note par la gamme sont tenues au moment où le clavier se débranche (ou envoie « toutes les notes éteintes ») en pleine prise, `MidiViewModel.releaseHeld` (vers 287) n'annonce qu'un seul lâcher. La note compte alors encore une touche : jusqu'à la fin de cette prise, elle dure jusqu'à l'appui suivant ou la fin. Ce reste est neuf, il vient de ce lot (avant, deux touches sur la même note perdaient la première à chaque fois). Correction : autant de lâchers que `keysOn[note]`, dans `MidiViewModel.kt`, fichier interdit à ce lot.
- C18-rythme-268, prise Live, case enregistrée et « Garder » : deux touches ramenées à la même note y comptent encore pour une ; la seconde s'arrête au premier lâcher. Vu à la lecture, d'avant ce lot, non repris ici : la correction est tenue dans la prise de touches (● Clavier) seulement.

## Trouvé en route
- `C18t80PlaceTest` : le test du commit rouge ne lançait pas vraiment la musique. Il la lance maintenant ; rouge sans la correction (retirée exprès), vert avec.
- Première relecture (sur `801b736b3`) : une touche restait comptée quand on quittait la page des touches pendant une prise (faute de ce lot) ; ↶ sur une piste neuve laissait ses notes à « Garder » ; « Garder » ouvrait une carte à zéro coup. Rouge `c46a03ead` (quatre tests : trois rouges, `#aTakeThatAddsNoHitSaysSo` vert d'emblée, il garde la phrase), vert `769dafe74`.
- C18-rythme-26 : la moitié « prise de pads » est aussi C18-remix-52 (lot C18T-35).
- Fusion de C18T-40 : conflit d'import dans `ProjectOpening.kt`, `partSteps` gardé. Le commit de fusion `2fff0f7cd` porte un nom de modèle dans sa dernière ligne ; il était poussé, il n'a pas été réécrit.

## Restes mineurs
- C18-rythme-450 : une cellule lancée à la main garde sa règle d'avant ; si elle joue la même scène que la partie entendue, elle prend le départ de la partie. Vu à la lecture.
- C18-rythme-26 : un coup gardé à l'arrêt sur un pad à boucle propre s'entend, peut-être pas à la même place dans sa boucle quand la partie ne commence pas sur un tour entier. Vu à la lecture, non reproduit.
- C18-rythme-266 : une piste gelée dans la partie entendue ne reçoit pas la place, l'appli le dit.
- C18-rythme-334, 235 : ajouter une piste, y jouer sans enregistrer, puis ↶ et ↷ (ou la supprimer puis Annuler) : la piste revient, « Garder » n'a plus ce qui y a été joué. Neuf, venu de ce lot ; rien d'écrit n'est perdu.
- C18-rythme-334 : si ↶ ou une version remise rend une autre piste au même numéro, l'oubli ne se fait pas. Vu à la lecture, non reproduit.
- C18-rythme-269 : quitter la page des touches une touche tenue, sans enregistrer : la note gardée dure jusqu'à « Garder ». D'avant ce lot.
- C18-rythme-421 : rejouer un coup déjà là, plus fort ou plus doux, change sa force ; l'appli dit que la prise n'a ajouté aucun coup, sans carte. ↶ le défait.
- « Prise trop courte : rien n'a été écrit » peut s'afficher alors que des notes ont été écrites. D'avant ce lot, vu à la lecture.
- Rien écouté sur un téléphone.

## Clés orphelines
Aucune créée.

## Tests joués
- `:project-model:test` en entier et 89 classes anciennes de l'appli qui touchent ces fichiers, plus les neuves : 2 635 tests, 1 rouge hérité (dessous), 139 sautés (sièges et essais hors de ce tour).
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests ; seule la ligne « langues » est rouge, par le même hérité.
- Les tests de l'appli ont tourné à trois exécuteurs côte à côte (réglage de la machine, rien dans le dépôt).

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : 11 traductions sans usage (home 5, model, record, padlive, ultra1_export, ultra1z1, ultra2z5), aucune de ce lot. Rouge hérité annoncé dans les consignes.
- Pré-vol et self-test : lancés après ce rapport ; leur résultat est dans le message de fin.
