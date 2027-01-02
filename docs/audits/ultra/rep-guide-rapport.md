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

`ScreenScanTest`, cas `GuideScreenshotTest.spot` : 38 contrôles sans « ? » au lieu de 27 avant le lot (plafond 30, marge 2). La cause est la correction de T12-20 : la page descend maintenant jusqu'à la partie entourée, et plus de lignes de sections et de parties sont à l'écran. Aucun contrôle n'est nouveau ; leur « ? » manquait déjà et se pose dans `SessionScreen.kt` (hors liste).

Il faut relever un plafond dans `app/src/test/resources/audit/recensement-acceptes.tsv` (hors liste, pas touché) : `GuideScreenshotTest.spot` HELP 30 → 38 (36 suffit avec la marge). Essayé en local à 38, sans le commiter : vert.

La première garde avait aussi trouvé back, panel, plan et review rouges, d'un contrôle chacun : « ↓ Les choix ». Corrigé dans `GuidePanel.kt` : les deux lignes « ↓ » portent leur propre explication (`HelpAbout`), comme « ↓ La suite » de la feuille de partage.

Rejoué sur 997166a4 : garde transverse entière, 13 classes vertes sur 14, « spot » seul rouge ; tests de la fiche et tests du guide voisins verts (136 joués, 4 sautés d'avance, même seul rouge).

À savoir aussi :
- Dans ce morceau, la partie entourée est loin du début (d'après le recensement, vers la fin). Entourer une ligne de section demanderait un repère dans `SessionScreen.kt`.
- Captures de référence pas refaites (la fiche dit de ne pas les commiter) : `guide_spot` montre encore l'ancien endroit entouré, celles du panneau n'ont sans doute pas « ↓ Les choix ». La CI n'en fait qu'un avertissement.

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
