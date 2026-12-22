# Lot REP-GUIDE : rapport

Branche : `eq/rep-guide`, partie de `eq/rep-textes-0`. Fiche : `docs/lots/REP-GUIDE.md`. Décisions : `docs/decisions/rep-guide.md`.

## Défauts

| Défaut | État | Preuve |
|---|---|---|
| REV-L1032 (langue du guide du morceau ouvert) | tenté | rouge 33c66150, vert 0b1cb119 |
| TUTOA-48 (« Aucun effet » à côté de « Petite pièce ») | tenté | rouge 5d6899e9, vert a4012045 |
| T12-20 (la partie à toucher, en arabe, Mode simple) | tenté | rouge 5d6899e9, vert a4012045 (voir la note) |
| REV-L1037 (« C'est fait » puis « Annuler ») | déjà fait | vert d'emblée : `RepGuideScreenTest#undoBesideItIsDoneTakesTheTickOff` |
| REV-L1042 (3e option, fiche de la piste, couches) | tenté | rouge 5d6899e9, vert a4012045 |
| T12-21 (ancien bandeau « Fait », allemand) | déjà fait | vert d'emblée : les deux tests `RepGuideScreenTest#inGerman…` |

corrige: TUTOA-48 | gravité: moyen
corrige: T12-20 | gravité: moyen
corrige: REV-L1032 | gravité: moyen
corrige: REV-L1042 | gravité: mineur

Note T12-20 : au commit rouge, le test cherchait la toute première partie, qui est repliée dans sa section et n'a pas de ligne à elle : il serait resté rouge après la correction. Il cherche maintenant ce que le guide entoure vraiment. Rejoué avec l'ancien `GuideNav.kt`, il est toujours rouge (« touche une partie » entoure « song_add », pas une partie), et vert avec le nouveau.

Après une première relecture neuve (8da391f5) : les noms des macros sont écrits en toutes lettres (le contrôle des textes les lit), la ligne dit « La carte » quand la carte n'a aucun choix, trois traductions reprennent les mots du reste de l'appli (pt-BR, id, hi).

## Ce qui reste

- REV-L1032 : un morceau enregistré par une version plus ancienne ne contient que son texte ; il garde sa langue.
- T12-20 : si toutes les parties d'un morceau sont repliées dans des sections, aucune n'a de repère à entourer, et le guide entoure « Ajouter » comme avant. Il faudrait un repère sur la ligne de section (`session/SessionScreen.kt`, hors liste).
- REV-L1042 : à l'ouverture d'une carte (360 × 780), les choix sont encore sous le pli ; « ↓ Les choix » le dit, le premier apparaît au premier toucher, la 3e option au deuxième, la fiche de la piste au troisième.
- Hors de la phrase TUTOA-48, état d'avant ce lot : une piste sans effet dont seuls les envois sont montés dit « Aucun effet : le son passe tel quel. », puis « Envois : réverbe 20 %… ». Aucun préréglage n'est dans ce cas, mais un réglage à la main ou l'assistant peut le créer.

## Ce qui n'est pas vert : bloqué sur un fichier hors liste

`scripts/bench/garde-transverse.sh` (0b7284fe) : 13 classes vertes sur 14, `ScreenScanTest` rouge sur 5 écrans du Guide. Ces rouges viennent du lot : avec `GuideNav.kt` et `GuidePanel.kt` d'avant, les cas `GuideScreenshotTest` passent (la marge de 2 du test était déjà prise sur back, panel, plan et review).

- back, panel, plan, review : +1 contrôle sans « ? », « ↓ Les choix » à côté de « ↓ La suite » (elle non plus sans « ? »).
- spot : 38 au lieu de 27. La page descend maintenant jusqu'à la partie entourée (dans ce morceau, vers la fin) ; plus de lignes de sections et de parties sont à l'écran, aucun contrôle n'est nouveau.

Il faut relever cinq plafonds HELP dans `app/src/test/resources/audit/recensement-acceptes.tsv` (hors liste, pas touché) : `GuideScreenshotTest.back` 35 → 36, `.panel` 36 → 37, `.plan` 41 → 42, `.review` 41 → 42, `.spot` 30 → 38. Essayé en local sans le commiter : tous les cas `GuideScreenshotTest` du recensement sont verts.

## Tests

tests: com.pocketstudio.app.library.RepGuideSongLanguageTest com.pocketstudio.app.guide.RepGuideMacrosSheetTest com.pocketstudio.app.nav.RepGuideScreenTest com.pocketstudio.app.library.SongGuideRestoreTest com.pocketstudio.app.library.SongGuideTest com.pocketstudio.app.library.RtlPunctuationTest com.pocketstudio.app.nav.GuideJourneyTest com.pocketstudio.app.session.Tour9DoneBarGoesTest

fichiers: app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt, app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt, app/src/main/java/com/pocketstudio/app/library/SongGuide.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideSheets.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideState.kt, project-model/src/main/resources/i18n/, app/src/test/java/com/pocketstudio/app/library/RepGuideSongLanguageTest.kt, app/src/test/java/com/pocketstudio/app/guide/RepGuideMacrosSheetTest.kt, app/src/test/java/com/pocketstudio/app/nav/RepGuideScreenTest.kt

chemin: Réglages, langue changée, guide du morceau ouvert | test: RepGuideSongLanguageTest#theOpenSongsGuideFollowsTheLanguage
chemin: Guide, fiche de la piste, chaîne de macros | test: RepGuideMacrosSheetTest#aChainOfMacrosOnlyIsNotCalledNoEffect
chemin: Guide, fiche de la piste, piste sans rien | test: RepGuideMacrosSheetTest#aTrackWithNothingStillSaysNoEffect
chemin: Guide, « touche une partie », arabe, Mode simple, téléphone | test: RepGuideScreenTest#inArabicThePartToTouchIsOnScreenAndLit
chemin: Guide, « touche une partie », petit téléphone | test: RepGuideScreenTest#onASmallPhoneToo
chemin: Guide, « C'est fait » puis « Annuler » | test: RepGuideScreenTest#undoBesideItIsDoneTakesTheTickOff
chemin: Guide, téléphone debout, 3e option et fiche de la piste | test: RepGuideScreenTest#theThirdOptionAndTheTracksSheetAreFound
chemin: Guide, téléphone debout, « Voir les couches » | test: RepGuideScreenTest#theLayersAreFound
chemin: Guide, « ↓ La suite » et « ↓ Les choix » côte à côte | test: RepGuideScreenTest#thePagesRestAndTheCardsChoicesHaveEachTheirLine
chemin: Guide, « Continuer » en allemand | test: RepGuideScreenTest#inGermanTheOldDoneMessageDoesNotComeBackAfterWeiter
chemin: Guide, « Plus tard » puis la carte suivante, en allemand | test: RepGuideScreenTest#inGermanACardPutOffThenTheNextOneLeavesNoOldMessage
chemin: Guide, 3e option et fiche de la piste, appli complète | test: RepGuideScreenTest#theThirdOptionAndTheTracksSheetAreFoundInTheFullApp
chemin: Guide d'un morceau créé dans une autre langue | test: RepGuideSongLanguageTest#aSongMadeInAnotherLanguageReadsInFrenchToo
chemin: Guide d'un morceau d'une version plus ancienne | test: RepGuideSongLanguageTest#anOlderSongKeepsItsText
