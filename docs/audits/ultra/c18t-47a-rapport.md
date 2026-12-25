# Rapport du lot C18T-47A (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Première moitié de la fiche 47, sans `RhythmViewModel.kt`. Branche `eq/c18t-47a`, partie d'`eq/c18t-81` (`5e5765ab3`), tête d'`eq/c18t-50` (`ed0e31191`) fusionnée en `7594862ad`, intégration `9b03ff265` fusionnée en `fd31077ac` (textes et scripts, aucun code de l'appli).
Rouge `aabaa9e64`, vert `ea6d8c917`, puis `5ccf7e07d` après une première relecture.
Choix : `docs/decisions/c18t-47a.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-live-129 | gêne | tenté | C18t47aLiveEffetsTest#afterStopTheFilterIsSaidOpen |
| C18-live-27 | gêne | en partie | C18t47aLiveEffetsTest#anEffectResetUnderTheFingerDoesNotComeBackLocked ; #anEffectHeldOnLeavingDoesNotStickInPadLive (et les mêmes pour Répéter et le filtre) |
| AIL-26 | gêne | tenté | C18t47aLiveFxTest#scrollingATracksPageFromAKillDoesNotLeaveItOn |
| C18-live-62 | gêne | déjà fait | C18t47aLiveTouchesTest#playUnderARingingHitLaunchesTheLoops |
| C18-morceau-24 | gêne | en partie | C18t47aMasterProTest#theProChainChangesEverythingInsideOneStep |
| C18-morceau-27 | gêne | tenté | C18t47aEffectsTest#undoingTheReferenceTakenOutBringsItsSoundBack ; C18t47aMasterProTest#undoingAnotherReferenceBringsTheFirstOnesSoundBack |

Phrases d'acceptation :
- C18-live-129 : « Après ■, TalkBack annonce le filtre tel qu'il est. »
- C18-live-27 : « Un cadenas ne se montre que sur un effet qui sonne ; dans Pad Live, un effet s'arrête quand je lâche. »
- AIL-26 : « Je fais défiler la page d'une piste en partant d'un bouton de coupure : il ne reste pas allumé. »
- C18-live-62 : « ▶ lance mes boucles, même si un coup résonne encore. »
- C18-morceau-24 : « Un seul Annuler enlève toute la chaîne pro. »
- C18-morceau-27 : « J'annule : ma référence revient et je l'entends. »

tests: C18t47aLiveEffetsTest, C18t47aLiveFxTest, C18t47aLiveTouchesTest, C18t47aMasterProTest, C18t47aEffectsTest

fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/live/LiveXy.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterPro.kt, app/src/test/java/com/pocketstudio/app/live/C18t47aLiveEffetsTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t47aLiveFxTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t47aMasterProTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t47aEffectsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t47aLiveTouchesTest.kt, docs/audits/ultra/c18t-47a-rapport.md, docs/audits/ultra/c18t-47a-relecture.md, docs/decisions/c18t-47a.md

mesure avant: sur le code de départ, `*C18t47a*` : 21 tests, 10 rouges (live-129 : 1, live-27 : 6, AIL-26 : 1, morceau-27 : 2). Les deux tests de live-62 et tous les témoins étaient verts.

mesure après: sur `5ccf7e07d`, `*C18t47a*` avec quatre anciennes classes du master : 33 tests, tous verts.

chemin: Live, filtre DJ après ■ | test: C18t47aLiveEffetsTest#afterStopTheFilterIsSaidOpen
chemin: Live, effet tenu avec le verrou, « Tout remettre » sous le doigt | test: C18t47aLiveEffetsTest#anEffectResetUnderTheFingerDoesNotComeBackLocked
chemin: Live, effet tenu, passage dans Pad Live | test: C18t47aLiveEffetsTest#anEffectHeldOnLeavingDoesNotStickInPadLive
chemin: Live, page d'une piste, défilement parti d'une coupure | test: C18t47aLiveFxTest#scrollingATracksPageFromAKillDoesNotLeaveItOn
chemin: Pad Live, ▶ pendant qu'un coup résonne | test: C18t47aLiveTouchesTest#playUnderARingingHitLaunchesTheLoops
chemin: Mix, Master pro, « Mettre la chaîne pro » | test: C18t47aMasterProTest#theProChainChangesEverythingInsideOneStep
chemin: Mix, Master pro, référence retirée puis Annuler | test: C18t47aEffectsTest#undoingTheReferenceTakenOutBringsItsSoundBack

corrige: C18-live-129 | gravité: moyen
corrige: AIL-26 | gravité: moyen
corrige: C18-morceau-27 | gravité: moyen

## Pour le lot 47B (`RhythmViewModel.kt`), mot pour mot
1. C18-morceau-24. Dans la construction de `MasterProController`, après `projectId = { projectId },` :

```kotlin
            asOneStep = { work -> val before = project.value; val depth = session.undoDepth; work(); session.commitQuietEdits(before, depth) },
```

Essayée ici puis retirée : le test d'origine `Cherche18MorceauEffectsTest#theProChainIsOneUndoStep` (branche de recherche, à copier seul) demande 5 Annuler sans elle, 1 avec elle ; anciens tests du master verts.

2. C18-live-27, le reste. Verrou allumé, Drop en attente, effet appuyé dans le dernier demi-temps avant sa barre et lâché juste après : l'appui est refusé, mais le cadenas se pose sur un effet muet. Pareil par le geste TalkBack. Trouvé à la relecture, sans test rouge à ce jour. Dans `setLiveLock`, juste après `settleDropIfPassed()` et `val locks = …` :

```kotlin
        val pair = if (param == AutoTarget.LIVE_FILTER || param == AutoTarget.LIVE_RESONANCE) listOf(AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE) else listOf(param)
        if (locked && pair.all { (livePerf[it] ?: AutoTarget.liveRest(it)) == AutoTarget.liveRest(it) }) return
```

Essayée ici puis retirée : 95 tests du Live et du verrou verts avec elle. Le cas du Drop lui-même reste à prouver, rouge puis vert, par 47B.

## Anciens tests changés
Aucun.

## Déjà faits
- C18-live-62 : vert dès le premier passage, sans toucher au code ; ses tests restent comme garde. ▶ sans pad allumé garde la règle V26-17.

## Non pris
Les autres points de la fiche 47 (118, 97, 07, V1-113, 11, 12, 15, 10, 130, 23) : lot 47B.

## Restes mineurs
Vus à la lecture, non réparés :
- Un défilement parti d'un bouton déjà verrouillé le déverrouille. D'avant ce lot.
- La copie d'un projet nomme le fichier de référence de l'original : elle l'entend maintenant (avant, jamais), mais le perd si l'original change ou retire sa référence puis se ferme. Le nom reste alors affiché sans son.
- Chaque référence importée garde son fichier jusqu'à la fermeture du projet (environ 34 Mo pour 90 secondes en stéréo). Si l'appli est tuée, le ménage attend la prochaine fermeture de ce projet après un passage par le master pro. Supprimer un projet n'efface pas sa référence (déjà vrai avant).
- Le ménage des fichiers à la fermeture se fait sur le fil principal ; il est court.
- Une référence lue trop tard (« Retirer » ou « Annuler » pendant la lecture) n'est plus installée. Réparé en `5ccf7e07d` à la lecture, sans test : un test est possible sur le modèle d'`AbSameLevelTest#theReferenceLeavesTheEngineWithItsProject`, il n'est pas écrit.
- Le ménage des références passe avant la sauvegarde de fermeture. Si cette sauvegarde échoue juste après un changement de référence, le projet sur le disque nomme encore l'ancienne, dont le fichier est effacé : le nom s'affiche sans son. Neuf, fenêtre étroite.
- Un projet illisible ouvert vierge sous le même identifiant, puis fermé après un passage par le Mix, perd ses fichiers de référence. Neuf, très rare. Piste pour ces deux cas : ne faire le ménage qu'après une sauvegarde réussie.
- Quitter le projet pendant l'import d'une référence peut laisser un fichier que personne ne nomme, jusqu'à une prochaine fermeture. Neuf.
- Un fichier de référence abîmé laisse le moteur jouer la précédente sous son nom. D'avant ce lot.
- Verrou allumé, un doigt qui glisse hors du bouton avant de se lever ne verrouille plus l'effet : c'est voulu (voir les décisions), sans test propre.

## Clés orphelines
Aucune ; aucun texte ajouté, les `c18t_47.json` existants ne sont pas modifiés.

## Tests joués
- `*C18t47a*` et 23 familles d'anciennes classes des fichiers touchés, sur `ea6d8c917` : 455 tests, 0 rouge, 137 sautés (tous dans `MasterProScreenshotTest`).
- Garde transverse, sur `fd31077ac` : 48 classes, 757 tests, aucun rouge ; sortie en erreur pour le seul rouge hérité des langues.
- Les six classes CaptureMatrix, sur `fd31077ac` : 471 tests, tous verts.
- Depuis, `5ccf7e07d` ne change qu'une condition de `MasterPro.kt` et une assertion de test ; seuls les 33 tests ci-dessus ont été rejoués.
- Self-test du banc : vert sur `5ccf7e07d` (401 verts, 0 rouge, 168 sautés par le banc lui-même).

## Ce qui n'est pas vert
- C18-morceau-24 et la fin de C18-live-27 attendent 47B : dans l'appli d'aujourd'hui, la chaîne pro demande encore plusieurs Annuler.
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité, 14 clés d'autres lots (13 dans le lot 81, une de plus avec la fusion du lot 50), aucune de celui-ci. La garde transverse sort donc en erreur.
- `C18t47aMasterProTest#theProChainChangesEverythingInsideOneStep` a été écrit avec la réparation : il n'a jamais été vu rouge.
- Rien n'a été écouté ni essayé sur un téléphone : le moteur de ces tests est simulé, et le retour du son après Annuler est prouvé par le fichier, pas par l'oreille.
