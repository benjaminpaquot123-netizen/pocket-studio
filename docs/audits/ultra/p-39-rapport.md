# P-39 : rapport (Live : noms, cases et lancement)

Branche `eq/p-39`, base `416929e213` (tête de `eq/t18-06`), puis fusion de l'intégration, sans conflit. Fiche : `docs/audits/ultra/petites/P-39.md` (`9e66c6ab49`).
État : douze points. Cinq tentés en entier ; quatre « en partie » (S-n6-2, S-26-1, S-80-6, N-restesa-1) ; trois « déjà fait », prouvés par un test. Aucun bloqué.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-51-2 | Une brique de la chanson reçoit mes notes : son nom dit ce qu'elle joue. | tenté |
| S-n6-2 | J'ai lancé exprès le passage d'une autre brique pendant ma prise : la nouvelle case Remix ne le remplace pas. | en partie : tant que l'appli reste ouverte et qu'aucune ancienne version n'est remise |
| S-26-1 | Le nom d'un cri s'affiche sans guillemets en trop, aussi dans mes anciens morceaux. | en partie : les noms sont bons, trois phrases hors de mes fichiers doublent encore |
| S-41-4 | Une prise est armée et je touche « ■ Tout » : elle est annulée, elle ne part pas ensuite sur du silence. | tenté |
| S-47b-1 | J'applique un mixage de style : le conseil sur « Tout remettre » ne se répète pas pour rien. | tenté |
| S-80-6 | Je quitte la page des touches une touche tenue : la note gardée s'arrête là. | en partie : Live › Notes déjà bon, onglet Clavier hors de mes fichiers |
| S-rvm-1 | Un son se prépare déjà et Pad Live échoue à préparer les siens : je lis pourquoi. | tenté |
| C18-rythme-277 | Un son envoyé « → Live » sur une grille pleine : un seul ↶ l'enlève et rend la grille d'avant. | tenté |
| N-restesa-1 | En hindi, les textes et le tuto écrivent « Snare » comme sur le pad (le mode Simple garde son mot). | en partie : textes tentés, tuto non pris (zone fermée) |
| S-68-1 | Je pose un passage de chanson dans la case d'une variation : je l'entends dans cette partie. | déjà fait, prouvé |
| S-n6-3 | Un projet gardé avec l'ancienne case Remix jouée par sa variante est réparé quand je change la case. | déjà fait, prouvé |
| N-81-2 | Un gros instrument choisi pendant l'export et refusé faute de place se charge tout seul à la fin. | déjà fait, prouvé |

## Rouge puis vert
```
641490eafa rouge: Live, noms, prise armee, conseil, pads prets et un seul retour (P39LiveTest)
2f8512de08 rouge: le passage lance dans une prise reste sous la nouvelle case (P39LiveRemixTest#thePassageLaunchedInTheTakeStaysUnderTheNewCell)
cc9d436435 rouge: la caisse claire s'ecrit Snare en hindi (P39NamesTest#theSnareIsWrittenSnareInHindi)
34a065f591 rouge: l'echec des pads prets se lit une fois l'autre son pret (P39LiveTest#theReadyPadsFailureIsSaidWhileAnotherSoundLoads)
c8650ddb3d vert: Live, noms, prise armee, conseil, pads prets et un seul retour (P39LiveTest)
6322724759 vert: l'echec des pads prets se lit une fois l'autre son pret (P39LiveTest#theReadyPadsFailureIsSaidWhileAnotherSoundLoads)
51bd361cc4 vert: le passage lance dans une prise reste sous la nouvelle case (P39LiveRemixTest#thePassageLaunchedInTheTakeStaysUnderTheNewCell)
8465699712 vert: la caisse claire s'ecrit Snare en hindi (P39NamesTest#theSnareIsWrittenSnareInHindi)
d9fa239aba rouge: P-39, a take put after the song once a new version is undone (P39LiveRemixTest#thePassageLaunchedInTheTakeStaysOnceANewVersionIsUndone)
1324204074 vert: P-39, a take put after the song once a new version is undone (P39LiveRemixTest#thePassageLaunchedInTheTakeStaysOnceANewVersionIsUndone)
```
Verts d'emblée (« déjà fait » ou voisins gardés) : `05e72b9933`.

## Ce qui n'est pas pris, et la ligne voulue
- **S-n6-2, après une fermeture de l'appli** (ou si des briques sont déplacées ou renommées) : le passage lancé exprès n'est plus reconnu, la nouvelle case le remplace, comme avant ; ↶ le rend. Il faudrait un champ de projet qui note de quelle partie vient une variation, écrit par la prise : hors de mes fichiers (voisin : `docs/decisions/c18t-n12.md:8`).
- **S-26-1, guillemets doublés dans des phrases** : `RvmPlaceOnPad.kt:19`, `RhythmScreen.kt:1848-1849`, `RvmStemToPad.kt:102-103`. Ligne voulue : passer le nom par `com.pocketstudio.app.library.bareName(…)`, comme `WizardScreen.kt:165`. Les noms de `LiveStarter.PADS` et de `PartySounds` gardent leurs guillemets : `docs/decisions/c18t-26.md:16` (« `Hit.name` les garde : c'est lui que `DefaultNames` reconnaît ») et `C18tN3QuotesTest` l'exigent. Donc aucun changement de code pour ce point.
- **S-80-6, onglet Clavier** : `AppRoot.kt:4030` appelle `synthAllOff` en quittant la page ; `synthAllOffBody` (`RvmKeyboard.kt:31`) oublie les touches tenues sans écrire leur fin pour le Live. Ligne voulue, avant `keysDown.clear()` : `keysDown.held().forEach { (note, id) -> played.noteOff(id, note, playedClock()) }`, avec un `held()` neuf dans `HeldKeys.kt`. Lu dans le code, pas prouvé par un test rouge.
- **N-restesa-1, tuto** (zone fermée), « स्नेयर » → « Snare » : `hi/tuto.json:30` et 167, `hi/tuto_autres.json:227`, `hi/tuto_bass.json:18`, 223 et 524, `hi/tuto_house.json:628`, `hi/tuto_techno.json:189` et 315. `hi/mots_simples.json:4-5` sont voulus.

## À savoir
- S-51-2 : une brique avec des notes et sans nom reste sans nom, comme avant.
- S-47b-1 : le conseil est encore dit une fois après un mixage de style ; il ne se répète plus tant que les réglages n'ont pas bougé. Rien ne dit si un envoi vient du style ou de la main.
- S-rvm-1 : le message vient quand l'autre son a fini, pas pendant : les deux partagent la même ligne.
- S-n6-2, limite : l'appli retient un couple de briques, pas une partie. Si le morceau a déjà une partie « Variation » faite des deux mêmes briques, et qu'une prise à la suite relance exprès ce passage, cette ancienne partie garde aussi l'ancien passage quand la case change.
- S-n6-2, autres limites (lues dans le code, pas jouées) : une ancienne version remise par « Versions du morceau » oublie aussi le passage lancé, même sans fermer l'appli (`restoreVersion` ne remet pas `liveTake`) ; et des briques de même nom, ou sans nom, déplacées entre elles peuvent être prises l'une pour l'autre.
- S-41-4, ordre inverse : « ■ Tout », puis ● avant la ligne d'arrêt : la prise est aussi annulée, sans message ; le bouton revient au repos. Avant, elle continuait sur du silence. Aucun test ne joue cet ordre.
- S-41-4, cas théorique (lu, pas joué) : « ■ Fin » touché dans le très court instant où la prise commence et où « ■ Tout » arrive sur la même ligne : la prise peut encore être écrite.
- « corrige: » de S-n6-2 et de N-restesa-1 : en partie seulement (tableau ci-dessus).
- S-41-4 : une prise qui a déjà de la musique continue après « ■ Tout » (V1-112, inchangé).
- Anciens tests changés, tous deux du lot F60 et dans `project-model` : `F60HindiWizardWordsTest` et `F60bTextsTest#theSnareStepTitleHasItsOwnKeyInEveryLanguage` exigeaient « स्नेयर » ou aucune lettre latine dans l'assistant. Phrase qui les remplace : « En hindi, les textes et le tuto écrivent « Snare » comme sur le pad (le mode Simple garde son mot). » Seul ce mot est permis en plus. Je ne les ai vus rouges qu'à la passe entière de `:project-model:test`, après mon vert.
- Hindi : textes non relus par un locuteur.
- Aucun texte neuf, donc pas de `p_39.json`. Gravité : la fiche dit « gêne », les lignes « corrige: » disent « moyen », comme T18-06. Aucune capture regardée : aucun écran n'a changé de dessin. Pas essayé sur un téléphone.

## Vérifications
- `:project-model:test` en entier : 2463 tests, 0 rouge.
- `garde-transverse.sh` : verte, 48 classes, 757 tests (rejouée sur le code final).
- `P39*` et 64 anciennes classes de test des fichiers touchés : 582 tests, 1 rouge hérité (`L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt`, dans la liste du chef).
- Après la correction de la prise à la suite : `P39*` et les tests voisins des cases Remix et des prises, 175 tests, 0 rouge. Les 64 anciennes classes et `:project-model:test` datent d'avant cette correction, qui ne touche que `LiveRemixCells.kt`.
- `selftest.sh` : vert sur `37f5a60475` (code final) : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous connus du banc.

## Tests
tests: *P39*
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveLaunch.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveReset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveStarter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLive.kt, project-model/src/main/resources/i18n/hi/f60b.json, project-model/src/main/resources/i18n/hi/model.json, project-model/src/main/resources/i18n/hi/ultra3z5.json, app/src/test/java/com/pocketstudio/app/live/P39LiveNotesTest.kt, app/src/test/java/com/pocketstudio/app/live/P39LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/live/P39LiveTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P39DuringExportTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P39NamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60HindiWizardWordsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60bTextsTest.kt
chemin: Live, une brique de la chanson reçoit mes notes | test: P39LiveTest#aBrickOfTheSongGivenNotesTakesTheNameOfItsPassage
chemin: Live, une brique nommée à la main reçoit mes notes | test: P39LiveTest#controlANameWrittenByHandStaysOnABrickWithNotes
chemin: Live, prise finie, nouvelle case Remix | test: P39LiveRemixTest#thePassageLaunchedInTheTakeStaysUnderTheNewCell
chemin: Live, prise finie, partie retouchée, nouvelle case Remix | test: P39LiveRemixTest#thePassageLaunchedInTheTakeStaysOnceItsPartIsEdited
chemin: Live, prise armée, « ■ Tout » | test: P39LiveTest#stopAllCancelsAnArmedTake
chemin: Live, prise qui part sur la ligne de l'arrêt, « ■ Tout » | test: P39LiveTest#stopAllCancelsATakeThatStartsOnTheLineOfTheStop
chemin: Live, prise en cours, « ■ Tout » | test: P39LiveTest#controlATakeOnItsWayGoesOnAfterStopAll
chemin: Live, « Tout remettre » deux fois | test: P39LiveTest#theAdviceIsNotSaidTwiceForTheSameSettings
chemin: Live, « Tout remettre » après un mixage de style | test: P39LiveTest#aStylesMixGivesTheAdviceOnce
chemin: Live, « Tout remettre », égaliseur neutre | test: P39LiveTest#aFlatEqualiserGivesNoAdvice
chemin: Pad Live, les pads prêts échouent pendant un autre son | test: P39LiveTest#theReadyPadsFailureIsSaidWhileAnotherSoundLoads
chemin: « → Live », grille pleine, un ↶ | test: P39LiveTest#oneUndoTakesTheSoundAndTheBiggerGridBack
chemin: « → Live », grille pleine, le son échoue | test: P39LiveTest#aSoundThatFailsLeavesTheGridAlone
chemin: Live › Notes, touche tenue en quittant | test: P39LiveNotesTest#aKeyHeldAsLiveNotesIsLeftEndsInWhatIsKept
chemin: Live, nouvelle version annulée, prise à la suite, nouvelle case Remix | test: P39LiveRemixTest#thePassageLaunchedInTheTakeStaysOnceANewVersionIsUndone
chemin: Live, passage dans la case d'une variation | test: P39LiveRemixTest#aPassagePutInAVariationsCellIsHeardInItsPart
chemin: Live, passage dans la variation d'une prise | test: P39LiveRemixTest#aPassagePutInTheVariationOfATakesPartIsHeard
chemin: Live, ancien projet, case Remix changée | test: P39LiveRemixTest#aProjectKeptWithTheOldCellIsRepairedWhenTheCellChanges
chemin: Export, gros instrument choisi pendant | test: P39DuringExportTest#aBigInstrumentRefusedDuringTheExportLoadsAtItsEnd
corrige: S-51-2 | gravité: moyen
corrige: S-n6-2 | gravité: moyen
corrige: S-41-4 | gravité: moyen
corrige: S-47b-1 | gravité: moyen
corrige: S-rvm-1 | gravité: moyen
corrige: C18-rythme-277 | gravité: moyen
corrige: N-restesa-1 | gravité: moyen
