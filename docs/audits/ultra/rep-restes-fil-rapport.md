# Rapport du lot REP-RESTES-FIL « le fil du morceau, restes moyens et rouges hérités » (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/rep-restes-fil`, partie de `3b1432462b`, fusions : C18T-54 `82767c22ca` (en premier), puis l'intégration `19b1b2f30e`.

| Point | Défaut | Phrase d'acceptation | État | Preuve |
|---|---|---|---|---|
| 1 | V2-066 | Pendant une prise, « Annuler » agit, ou la feuille des versions ne se ferme pas sans rien dire. | tenté | `RepRestesFilVersionsTest#anUndoThatCannotIsSaidInTheSheet` |
| 2 | C18-rythme-314 | Après « Annuler », la bannière du tempo ne reste pas sur un tempo qui n'est plus celui du morceau. | tenté | `RepRestesFilTempoTest#theTempoUndoneTakesItsBannerAway` |
| 3 | C18-rythme-451 | Un tempo essayé puis remis ne laisse rien à annuler. | tenté | `RepRestesFilTempoTest#aTempoTriedThenPutBackLeavesNothingToUndo` |
| 4 | C18-rythme-429 | Une version reprise garde son fondu, même avec seize courbes prises. | tenté | `RepRestesFilVersionTest#aVersionTakenBackHasItsFadeWithTheSixteenCurvesTaken` (modèle) |
| 5 | C18-rythme-316 | Une boucle partie toute seule n'est plus là à la réouverture du projet. | tenté | `RepRestesFilLoopTest#aLoopThatWentOnByItselfIsNotThereWhenTheProjectIsOpenedAgain` |
| 6 | C18-rythme-319 | « Recommencer » choisi pendant le passage unique s'entend ; une partie rallongée se joue en entier. | tenté | `RepRestesFilLoopTest#startOverChosenDuringTheSinglePassIsHeard`, `RepRestesFilOnePassTest#onePassOfAPartMadeLongerPlaysItWhole`, `#onePassOfAPartMadeLongerByItsNotesPlaysItWhole` |
| 7 | C18-rythme-405 | Une partie reprise n'est plus le départ. | tenté | `RepRestesFilStartTest#aPartTakenBackIsNoLongerTheStart` |
| 8 | V2-056, reste | Une prise de mélodie sur la première piste joue aussi dans les autres parties. | tenté | `RepRestesFilTakeTest#aMelodyTakeOnTheFirstTrackPlaysInTheOtherParts` |
| 9 | L22PadLiveTempoTest | rouge hérité | recalé, vert | tempo changé à la main après la boucle, puis « Annuler » du bandeau : l'ancien test attendait 120 ; la phrase de C18-rythme-314 « le bandeau ne peut plus reprendre ce choix » (`c18t-86-rapport.md`) le remplace : 114. Un test neuf garde le retour à 120 quand rien n'a été réglé à la main |
| 10 | C18t20LiveRetourTest | rouge hérité | recalé, vert | les huit pistes audio du test étaient vides ; la phrase de C18-rythme-79 (`c18t-91b-rapport.md`) libère une piste vide : elles ont maintenant un son |
| 11 | Cma89RecordStaysPutTest | rouge hérité | **laissé, toujours rouge** | cause trouvée, hors liste : plus bas |
| 12 | I18nCatalogTest | rouge hérité | déjà fait | vert dès la fusion de C18T-54 (`00cf2efd03`) ; rien touché |

tests: RepRestesFilVersionsTest, RepRestesFilTempoTest, RepRestesFilLoopTest, RepRestesFilOnePassTest, RepRestesFilStartTest, RepRestesFilTakeTest, L22PadLiveTempoTest, C18t20LiveRetourTest

fichiers: app/src/main/java/com/pocketstudio/app/record/SongVersionsSheet.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTempoSet.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHistory.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumBars.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaySong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordNotes.kt, project-model/src/main/kotlin/com/pocketstudio/model/SongVersions.kt, project-model/src/main/kotlin/com/pocketstudio/model/SimpleMelody.kt, app/src/test/java/com/pocketstudio/app/record/RepRestesFilVersionsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesFilLoopTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesFilOnePassTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesFilStartTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesFilTakeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesFilTempoTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepRestesFilMelodyTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepRestesFilVersionTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveRetourTest.kt, app/src/test/java/com/pocketstudio/app/padlive/L22PadLiveTempoTest.kt

chemin: Versions du morceau, ✕ pendant une prise puis « Annuler » | test: RepRestesFilVersionsTest#anUndoThatCannotIsSaidInTheSheet
chemin: Tempo d'une boucle, « Annuler » | test: RepRestesFilTempoTest#theTempoUndoneTakesItsBannerAway
chemin: Feuille du tempo, essayé puis remis | test: RepRestesFilTempoTest#aTempoTriedThenPutBackLeavesNothingToUndo
chemin: Projet rouvert après une boucle partie toute seule | test: RepRestesFilLoopTest#aLoopThatWentOnByItselfIsNotThereWhenTheProjectIsOpenedAgain
chemin: Passage unique, « Recommencer » | test: RepRestesFilLoopTest#startOverChosenDuringTheSinglePassIsHeard
chemin: Passage unique, partie rallongée | test: RepRestesFilOnePassTest#onePassOfAPartMadeLongerPlaysItWhole
chemin: Morceau, partie demandée puis reprise | test: RepRestesFilStartTest#aPartTakenBackIsNoLongerTheStart
chemin: Prise de mélodie sur la première piste, autres parties | test: RepRestesFilTakeTest#aMelodyTakeOnTheFirstTrackPlaysInTheOtherParts

corrige: V2-066 | gravité: moyen
corrige: C18-rythme-314 | gravité: moyen
corrige: C18-rythme-451 | gravité: moyen
corrige: C18-rythme-429 | gravité: moyen
corrige: C18-rythme-316 | gravité: moyen
corrige: C18-rythme-319 | gravité: moyen
corrige: C18-rythme-405 | gravité: moyen
corrige: V2-056 | gravité: moyen

## Rouge puis vert
- 429 : `40fb31249e` puis `447e29290c`.
- V2-056 : `09a3980ae4` puis `149ac8554b`.
- 451 et 314 : `0743a3d651` puis `2884586d94` et `2362afc08b` (une seule voie d'annulation).
- 316 et 319 : `c1a78d1342` puis `fde1889aa1`.
- 319, après une première relecture (longueur donnée par les notes, « Arrêter » remis pendant une prise, choix fait juste après la fin) : `fde246169f` puis `de4b9ca7b7`.
- 319, après la deuxième relecture (« Annuler » le choix d'une partie pendant que l'autre joue) : `84c9b1ad31` puis `8a414c1072`.
- 405 : `8b52a8d951` puis `b665d9b1d3`.
- V2-066 : `beab9049eb` puis `d4276e3766`.
- Points 9 et 10 : `98064b69c8`.

## Laissé
- **Point 11, `Cma89RecordStaysPutTest`** : ▶ sur une partie allume sa boucle (`RvmTogglePlay.kt:122`), donc `app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt:134-136` ajoute sa ligne « En boucle (⟳ Boucler)… » : l'en-tête grandit de 36 px et REC descend d'autant sous le doigt. Ligne voulue, non essayée : garder toujours la place de cette ligne (le même texte, invisible quand `ui.note` est vide). Une note sur deux lignes ferait encore bouger la page.
- **429, limite** : à seize courbes, ramener une version retire la dernière dessinée des autres courbes, sans le dire. ↶ la rend ; ramener l'autre version ne rend que sa part de morceau. Laissé : il faut plus de seize courbes en tout, et le dire demande une phrase neuve en 14 langues et un choix de design.
- **V2-066, limite** : la phrase de la feuille conseille ↶, qui ne fait rien tant que la prise tourne ; il marche dès qu'elle est finie. Laissé : phrase déjà traduite, réutilisée.
- **Rouges hérités, hors de la fiche** : `ArchitectureRulesTest#oneSoundBrowser` et `CountWordsTest#aCountedWordGoesThroughThePluralRule` (phrases comptées de `RvmNotes.kt:51`, `RvmNoteTakes.kt:114`, `RvmAcidPages.kt:29,38,39`). Aucun ne nomme un fichier du lot.

## Vérifications (sur le dernier code, `8a414c1072`)
- Tests neufs et 184 classes voisines (tempo, boucle, écoute, morceau, Live, lots 80 à 99) : verts. `:project-model:test` en entier : vert sur `b6da5d8b73` (modèle inchangé depuis).
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests. `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés connus.
- Avant la fusion de l'intégration seulement : les 94 anciennes classes qui touchent au code changé ; un seul rouge, `oneSoundBrowser`, hérité.
- Feuille des versions avec la phrase neuve, regardée à 360 dp en français, allemand et arabe : rien de coupé (l'arabe sans l'écran en miroir). Rien écouté, rien essayé sur un téléphone.
- Pas verts : `Cma89RecordStaysPutTest`, `ArchitectureRulesTest#oneSoundBrowser`, `CountWordsTest`.
- Pré-vol depuis un atelier posé sur l'intégration (`1ea3e8fe25`) : se fusionne sans conflit, mais RECALÉ sur deux lignes, « fichiers hors de la liste » et « touche engine/ ». Les deux viennent des lots de base empilés (REP-RESTES-PISTES, C18T-54), pas encore dans l'intégration : les commits propres à ce lot ne touchent que la liste « fichiers: » et ses deux textes, et rien dans `engine/`.
