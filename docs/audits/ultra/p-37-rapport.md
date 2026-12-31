# P-37 : Mix, chaîne pro, référence et ambiances (rapport)

Base : 3b1432462b2bbd74bf842bf8ac5e7a0cc9f03e2f, plus les zones de textes (cherry-pick de ba13e4e6f, commit 11d5f0fd0). Branche : `eq/p-37`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/p-37.md`.

Bilan des 12 : 5 corrigés, 4 déjà faits, 3 non pris (fichiers hors de la fiche).

tests: *P37MasterProTest *P37ChaineProTest *P37CourbesCelluleTest *P37MuetTest
fichiers: app/src/main/java/com/pocketstudio/app/mixer/MasterPro.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationPush.kt app/src/main/java/com/pocketstudio/app/ui/MuteSolo.kt project-model/src/main/resources/i18n/*/p_37.json project-model/src/main/resources/i18n/*/masterpro.json

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/mixer/C18tN8MasterProTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P37MasterProTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepMixSimpleAlignTest.kt, app/src/test/java/com/pocketstudio/app/nav/P37ChaineProTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P37CourbesCelluleTest.kt, app/src/test/java/com/pocketstudio/app/ui/P37MuetTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepMixMuteWordTest.kt

Tests du modèle : aucun neuf ; `:project-model:test` en entier (voir Preuves).
Tests anciens changés, chacun citant sa phrase : `C18tN8MasterProTest#anUnreadableReferenceIsSaidAndTheOneBeforeIsNotHeard` (S-n8-4), `RepMixMuteWordTest` (S-mix-4) ; un commentaire dans `RepMixSimpleAlignTest`.

## Défauts

corrige: S-16-6 | gravité: mineur
corrige: S-n8-3 | gravité: mineur
corrige: S-n8-4 | gravité: mineur
corrige: S-88-6 | gravité: mineur
corrige: S-mix-4 | gravité: mineur

Phrases d'acceptation :

- S-16-6 : « Le master est plein : l'avertissement orange n'apparaît que lorsque je demande la chaîne pro. » (P37MasterProTest#aFullMasterIsOnlySaidOnceTheChainIsAskedFor, #aMasterFilledAgainLaterIsNotSaidByItself)
- S-n8-3 : « Je change de référence : l'appli dit qu'elle la lit, et n'en joue jamais une d'un autre projet. » (P37MasterProTest#theReadingOfAReferenceIsSaid, #anotherProjectsReferenceIsOutWhileThisOnesIsRead ; témoin #aReferenceTakenOutWhileItIsReadIsNoLongerSaidToBeRead)
- S-n8-4 : « Un fichier de référence illisible : le message dit qu'il s'agit de la référence. » (P37MasterProTest#anUnreadableReferenceIsNamedAsTheReference, #theSentenceIsTranslated)
- S-88-6 : « J'annule pendant qu'une cellule d'une autre partie attend : elle garde ses courbes. » Rejoué : la courbe en attente était bien perdue. (P37CourbesCelluleTest#undoingWhileACellWaitsLeavesItsCurves, #aCurveAddedWhileACellWaitsLeavesItsCurves ; une rangée entière garde aussi la courbe du master : #undoingWhileARowWaitsLeavesTheMastersCurveToo)
- S-mix-4 : « Mode Simple, une piste est coupée : le bouton qui la rend dit « Remettre », pas « Activer ». » (P37MuetTest#theButtonThatGivesATrackBackSaysRemettre, #itIsNeverTheWordThatResetsSettings)

## Déjà fait

- S-47a-2 : « Je ferme l'appli juste après avoir changé de référence : elle est encore là à la réouverture. » Vert d'emblée (P37MasterProTest#aReferenceChangedJustBeforeClosingIsThereAtTheNextOpening, #aClosingSaveThatNeverCameLeavesTheReferenceBefore).
- S-16-5 : « Je mets la chaîne pro : un seul « Annuler » la retire. » Vert d'emblée (P37ChaineProTest#oneUndoTakesTheWholeChainOut, #oneUndoTakesItOutWithEffectsMovedAndWoken).
- S-47a-3 : « Ma chanson de référence est abîmée : l'appli me le dit et ne joue pas la précédente à sa place. » (tests en place : C18tN8MasterProTest#anUnreadableReferenceIsSaidAndTheOneBeforeIsNotHeard, #aReferenceGoneNeverPlaysAnotherFile ; rejoués verts)
- N-81-1 : « Un instrument se charge encore quand l'export part, puis j'en change : le fichier joue le vrai instrument. » (test en place : C18t82DuringExportTest#anInstrumentStillBeingReadThenChangedIsInTheFile ; rejoué vert)

## Non pris

- S-60-1 « Je change d'ambiance d'effets ou je touche « Aucun » : l'appli ne me demande confirmation que si j'ai réglé des effets moi-même. » `EffectsPanel.kt` ne contient plus ce code : la question est dans `app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt:112-124`. Et rien dans le projet ne distingue un effet posé par l'assistant d'un effet réglé à la main (décision C18-rythme-390, écrite dans ce fichier). Voulu : une marque enregistrée dans le modèle quand l'assistant pose ses effets (`Channel`, par exemple `fxByAssistant: Boolean = false`, remise à faux par toute retouche), puis dans `QuickFx.kt` : `val effectsSet = current == null && !channel.fxByAssistant && (…)` et `val sendsSet = current == null && !channel.fxByAssistant && channel.sends.any { it > 0f }`.
- S-84-2 « J'essaie une ambiance pendant le chargement : je l'entends, ou l'appli me dit d'attendre. » Le code est dans `app/src/main/java/com/pocketstudio/app/rhythm/RvmAuditionFx.kt:42` (fiche de P-25). Voulu, en `else` de ce `if` : `else if (!_transport.value.playing) _notice.value = tr("Chargement des pistes…")` ; la phrase existe déjà en 14 langues (`RvmTogglePlay.kt:31`).
- N-t17-mots-3 « En chinois, les noms de techno (industrielle, rétro) ne mélangent pas chinois et anglais. » Le nom d'un style est aussi dans les textes du guide et du tuto, et `RepRestesCWordsTest#eachTechnoStyleHasOneNameInChinese` exige partout le même : changer `model.json` seul lui donnerait deux noms. Or la zone tuto est fermée et ces fichiers sont hors de la fiche. Voulu, d'un seul coup : « 工业 techno » → « 工业铁克诺 » et « 复古 techno » → « 复古铁克诺 » dans `project-model/src/main/resources/i18n/zh-CN/model.json` (490, 535, 591), `guide.json` (499, 535) et `tuto_techno.json` (296, 299, 301, 306, 336, 342, 428, 431). « 底特律 techno » a le même mélange. À peser : « Techno » seul reste en lettres latines partout dans le catalogue chinois.

## Chemins

chemin: Mix, master pro, mettre la chaîne sur un master plein | test: P37MasterProTest#aFullMasterIsOnlySaidOnceTheChainIsAskedFor
chemin: Mix, master pro, ouvrir le panneau pendant la lecture de la référence | test: P37MasterProTest#theReadingOfAReferenceIsSaid
chemin: Mix, master pro, projet suivant avec sa propre référence | test: P37MasterProTest#anotherProjectsReferenceIsOutWhileThisOnesIsRead
chemin: Mix, master pro, référence illisible | test: P37MasterProTest#anUnreadableReferenceIsNamedAsTheReference
chemin: Mix, master pro, changer la référence puis fermer | test: P37MasterProTest#aReferenceChangedJustBeforeClosingIsThereAtTheNextOpening
chemin: Mix, master pro, chaîne pro puis Annuler | test: P37ChaineProTest#oneUndoTakesTheWholeChainOut
chemin: Live, cellule en attente puis Annuler | test: P37CourbesCelluleTest#undoingWhileACellWaitsLeavesItsCurves
chemin: Live, rangée en attente puis Annuler | test: P37CourbesCelluleTest#undoingWhileARowWaitsLeavesTheMastersCurveToo
chemin: Mix, mode Simple, piste coupée | test: P37MuetTest#theButtonThatGivesATrackBackSaysRemettre

## À signaler, hors des fichiers du lot

- Clés orphelines : aucune. « Impossible de lire ce morceau. » a quitté `masterpro.json` (14 langues) ; « Activer » sert encore (`LiveFx.kt`, `LiveXy.kt`).
- Fenêtre d'environ 30 ms, d'avant ce lot : le moteur a lancé la case, l'écran la croit encore en attente ; un « Annuler » à cet instant remet en lecture les courbes de l'ancienne partie. Piste : appeler `drainLaunches()` en tête de `pushAutomation` (chemin très appelé, à mesurer) ; non rejoué, vu à la lecture.

## Preuves

- Rouge puis vert : f7ddbe59a2 (master et référence) → 8d097d26fb (le code), nommé par bb47e4e700 ; c5728d9373 (courbes d'une cellule) → 13414ffba5 ; d14439e888 (Remettre) → 8d097d26fb ; d3d54ec1f9 (rangée, avertissement une fois par demande) → 229696594c. Avant les corrections : 14 tests P37, 7 rouges ; puis 16, 2 rouges ; à la fin 16 verts. `#theSentenceIsTranslated` a été resserré ensuite (comparé au catalogue) : il n'est pas une preuve rouge puis vert.
- Tests anciens des fichiers touchés : rejoués verts ; seul rouge, l'hérité `ArchitectureRulesTest#oneSoundBrowser`.
- `scripts/bench/garde-transverse.sh`, rejoué en entier sur 229696594c : VERT (48 classes, 757 tests).
- `:project-model:test` en entier sur bb47e4e700 (rien changé au modèle depuis) : 2460 tests, 0 rouge, 1 sauté.
- `scripts/bench/selftest.sh` sur 229696594c : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés).
- Captures regardées : l'avertissement orange sous son bouton, « Remettre » entier dans le Mix Simple.
