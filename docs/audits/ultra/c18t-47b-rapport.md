# Rapport du lot C18T-47B (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Seconde moitié de la fiche 47. Branche `eq/c18t-47b`, partie de `60fdc7149`, qui contient déjà l'intégration `9b03ff265` : aucune fusion à faire.
Rouge `893ab8279`, vert `76df1f2a9`. Choix : `docs/decisions/c18t-47b.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-live-118 | gêne | en partie | C18t47bLiveBruitTest#theNoiseTouchedWhileADropWaitsIsPlayedOrSaid |
| C18-live-97 | gêne | tenté | C18t47bPadLiveUndoTest#undoingAnOlderChangeKeepsTheReadyPads |
| C18-live-07 | gêne | tenté | C18t47bPadLiveUndoTest#undoingAnEarlierEditKeepsTheStars ; #undoingAnOlderChangeKeepsThePageShown ; #redoingKeepsTheStarsAndThePage |
| V1-113 | gêne | tenté | C18t47bLiveWordsTest#resetAllSaysTheTracksSettingsStay ; #resetAllSaysTheReverbSendStays |
| C18-morceau-11 | gêne | tenté | C18t47bCurvesTest#comparingWithTheLoopKeepsEachPartsDrawing |
| C18-morceau-12 | gêne | tenté | C18t47bCurvesTest#emptyingASongCurveKeepsItAlongTheSong ; #emptyingAPartsCurveKeepsTheOtherParts ; #emptyingTheLoopKeepsThePartsAndOneUndoGivesItBack |
| C18-morceau-15 | gêne | tenté | C18t47bCurvesTest#oneUndoTakesBackAFilterSweep ; C18t47bEffectsTest#undoingAFilterSweepNeverBringsADemonstrationBack |
| C18-morceau-24 | gêne | tenté | C18t47bEffectsTest#theProChainIsOneUndoStep ; #undoingTheProChainNeverBringsADemonstrationBack |
| C18-live-27 | gêne | tenté | C18t47bLiveWordsTest#anEffectTheDropRefusedIsNotLockedWhenLetGo ; #anEffectTheDropRefusedIsNotLockedByTalkBack ; #aSilentEffectIsNeverLocked |
| V1-057 | gêne | tenté | C18t47bLiveWordsTest#leavingWithALockSaysTheEffectsStop ; #leavingWithATracksEffectOnSaysIt ; #leavingWithATrackCutSaysItPlaysAgain ; #leavingWithThe303MovedSaysIt |

Phrases d'acceptation :
- C18-live-118 : « Si le bruit ne peut pas partir à cause du Drop, le bouton ne fait pas semblant : pas de décompte, et on me le dit. »
- C18-live-97 : « « Annuler » défait mon dernier réglage, jamais les pads qui se sont remplis tout seuls. »
- C18-live-07 : « J'annule autre chose : mes étoiles restent gagnées et la page montrée ne bouge pas. »
- V1-113 : « Je touche « Tout remettre » : Égaliseur, Brillant et Espace reviennent aussi à zéro, ou un mot dit qu'ils restent. »
- C18-morceau-11 : « Je passe de Par partie à Boucle et je reviens : mes dessins sont toujours là. »
- C18-morceau-12 : « Vider enlève le dessin que je vois, et la courbe garde ses réglages. »
- C18-morceau-15 : « Un seul Annuler enlève le filtre et sa courbe. »
- C18-morceau-24 : « Un seul Annuler enlève toute la chaîne pro. »
- C18-live-27 : « Un cadenas ne se montre que sur un effet qui sonne ; dans Pad Live, un effet s'arrête quand je lâche. »
- V1-057 : quitter la page relâche tout, et un mot le dit.

tests: C18t47bLiveBruitTest, C18t47bLiveWordsTest, C18t47bCurvesTest, C18t47bEffectsTest, C18t47bPadLiveUndoTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFilterSweep.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmHistory.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveDrop.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveReset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveStarter.kt, app/src/test/java/com/pocketstudio/app/live/C18t47bLiveBruitTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t47bLiveWordsTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t47bCurvesTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t47bEffectsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t47bPadLiveUndoTest.kt, docs/decisions/c18t-47b.md, project-model/src/main/kotlin/com/pocketstudio/model/Automation.kt, project-model/src/main/resources/i18n/ar/c18t_47.json, project-model/src/main/resources/i18n/de/c18t_47.json, project-model/src/main/resources/i18n/en/c18t_47.json, project-model/src/main/resources/i18n/es/c18t_47.json, project-model/src/main/resources/i18n/hi/c18t_47.json, project-model/src/main/resources/i18n/id/c18t_47.json, project-model/src/main/resources/i18n/it/c18t_47.json, project-model/src/main/resources/i18n/ja/c18t_47.json, project-model/src/main/resources/i18n/ko/c18t_47.json, project-model/src/main/resources/i18n/nl/c18t_47.json, project-model/src/main/resources/i18n/pl/c18t_47.json, project-model/src/main/resources/i18n/pt-BR/c18t_47.json, project-model/src/main/resources/i18n/tr/c18t_47.json, project-model/src/main/resources/i18n/zh-CN/c18t_47.json

mesure avant: sur le code de départ, `*C18t47b*` : 26 tests, 18 rouges ; les 8 autres sont des témoins, verts. Après la première relecture, 4 tests de plus, rouges sur `f311d10c0`.

mesure après: sur `20c5ccae4`, 30 tests, tous verts.

chemin: Live, bruit qui monte touché pendant qu'un Drop attend | test: C18t47bLiveBruitTest#theNoiseTouchedWhileADropWaitsIsPlayedOrSaid
chemin: Live, « Tout remettre » avec une piste réglée | test: C18t47bLiveWordsTest#resetAllSaysTheTracksSettingsStay
chemin: Live, page quittée avec un cadenas | test: C18t47bLiveWordsTest#leavingWithALockSaysTheEffectsStop
chemin: Live, effet verrouillé juste avant la barre du Drop | test: C18t47bLiveWordsTest#anEffectTheDropRefusedIsNotLockedWhenLetGo
chemin: Pad Live, Annuler après l'arrivée des pads prêts | test: C18t47bPadLiveUndoTest#undoingAnOlderChangeKeepsTheReadyPads
chemin: Pad Live, Annuler après un défi gagné | test: C18t47bPadLiveUndoTest#undoingAnEarlierEditKeepsTheStars
chemin: Automation, Par partie puis Boucle puis Par partie | test: C18t47bCurvesTest#comparingWithTheLoopKeepsEachPartsDrawing
chemin: Automation, Vider une courbe du morceau | test: C18t47bCurvesTest#emptyingASongCurveKeepsItAlongTheSong
chemin: Automation, Filtre (balayage) puis Annuler | test: C18t47bCurvesTest#oneUndoTakesBackAFilterSweep
chemin: Mix, Master pro, « Mettre la chaîne pro » puis Annuler | test: C18t47bEffectsTest#theProChainIsOneUndoStep

corrige: C18-live-97 | gravité: moyen
corrige: C18-live-07 | gravité: moyen
corrige: V1-113 | gravité: moyen
corrige: C18-morceau-11 | gravité: moyen
corrige: C18-morceau-12 | gravité: moyen
corrige: C18-morceau-15 | gravité: moyen
corrige: C18-morceau-24 | gravité: moyen
corrige: C18-live-27 | gravité: moyen
corrige: V1-057 | gravité: moyen

## C18-live-118, le reste, mot pour mot
Le mot s'affiche, mais le décompte du bouton part encore : il est dans `live/LiveFx.kt`, interdit au lot. Lignes voulues, ni compilées ni essayées :
1. `TapButton` reçoit un paramètre `arms: Boolean = true` (avant `fire`), et son toucher devient :
```kotlin
                if (arms) wait.arm(waitSteps)
```
2. Dans `BuildPage`, l'appel de `TapButton` du bruit devient :
```kotlin
            clock, bar, m, height, arms = !ui.fx.dropArmed,
```

## Textes neufs
Trois phrases, traduites dans les 14 `c18t_47.json`. Traductions non relues par des locuteurs. Aucun texte retiré du code, donc aucune clé orpheline créée par ce lot.

## Anciens tests changés
Aucun.

## Déjà faits
Aucun point de ce lot : tous étaient rouges au départ. (live-129, live-62 et morceau-27 : lot 47A.)

## Non pris (détail, consigne du 24/12)
C18-live-10, C18-live-130, C18-live-23.

## Première relecture (sur `f7c6abc65`) : 1 grave, réparé
- Grave : quitter le Live avec une piste coupée (M) ou la 303 déplacée ne disait rien. Rouge `f311d10c0`, vert `03c2f259a`. Le mot est maintenant : « Tu as quitté le Live : effets, cadenas, pistes coupées et réglages de la 303 sont remis comme avant. »
- Mineur réparé : pendant « Montre-moi », Annuler après le filtre ou la chaîne pro ramenait l'image de démonstration.
- Mineur laissé : le mot de « Tout remettre » (V1-113) sort aussi quand l'envoi vient du mixage automatique d'un style, ou quand l'égaliseur est posé mais neutre. Il reste vrai, mais peut se répéter.
- Mineur laissé : les tests du filtre et de la chaîne pro appellent le ViewModel, pas le bouton à l'écran.

## Vérifications
- Tests larges (Live, Pad Live, courbes, Annuler, master, CaptureMatrix*) sur `76df1f2a9` : 1 089 tests, aucun rouge. Pas rejoués en entier depuis ; sur le contenu de `03c2f259a` : tout le dossier `live`, `*C18t47*`, `*MasterPro*`, 616 tests, 2 rouges, hérités (ci-dessous).
- Garde transverse sur `03c2f259a` : VERT ; sortie en erreur pour le seul rouge des langues.
- Self-test du banc sur `03c2f259a` : vert (401 verts, 0 rouge, 168 sautés par le banc lui-même). Seul un mot hindi a changé depuis dans l'appli (`20c5ccae4`) ; ni garde ni self-test rejoués pour lui.
- `:project-model:test` en entier sur `20c5ccae4` : 2 395 tests, 1 rouge, hérité. Sur `03c2f259a`, `F58HindiSimpleTest` était rouge par la faute de ce lot (un mot du texte neuf) : réparé.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : dans la liste des rouges hérités de la fiche. 17 clés, aucune de `c18t_47.json` ; le lot n'a retiré aucun texte du code. Pas rejoué sur le commit de départ.
- `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` et `C18tN6LiveRemixTest#theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed` : classes nommées dans la liste héritée de la fiche. Pas rejoués sur le commit de départ.
- Rien n'a été écouté ni essayé sur un téléphone.
