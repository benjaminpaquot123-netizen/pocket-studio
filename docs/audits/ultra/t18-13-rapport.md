# Rapport du lot T18-13 (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/t18-13`, partie de `dd0573e0486699721a60c29436e915b310329999`, avec `eq/c18t-57b` fusionnée en `a90c3a62e9`.
Rouges `0e60e6d736`, `b38883ed56`, `2cd4ce921a`, `02da614a3e`, `0d3d5398e3` ; verts `4a7a118365`, `591c1fedbd`, `dbccf9ffd2`, `531f4c40ae`, `ae406dd549`. Intégration `97cfe88255` fusionnée en `43f875a16c`, sans conflit.
Choix : `docs/decisions/t18-13.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V2-093 | gêne | tenté | T1813PadLivePathsTest#aChallengeSlowedThenClosedLeavesTheSongItsTempo |
| V1-049 | gêne | déjà fait (vert avant toute réparation) | T1813PadLivePathsTest#theSongPlaysOnThroughChangerLeSon |
| V2-144 | gêne | tenté | T1813PadKeepsHitTest#anotherSoundOnAHitAt70StaysAHitAt70 |
| V2-022 | gêne | déjà fait (vert avant toute réparation) | T1813LivePadsPathsTest#theAppsSoundsStayOpenWhileThePadsAreMadeReady |
| V2-091 | gêne | tenté | T1813PadLivePathsTest#backFromChangerLeSonTheSamePadsSettingsAreOpen ; #aSoundPlacedByChangerLeSonShowsTheSamePadsSettings |
| V2-047 | gêne | tenté | T1813LivePadsPathsTest#theLiveFoundAgainShowsNoOldPadsPanel ; #theLiveLeftByBackShowsNoOldPadsPanelEither |
| V2-118 | gêne | tenté | T1813SpacePadTest#unlockedTheSpacePadGivesTheReturnsBack |
| V2-117 | gêne | tenté | T1813SpacePadTest#theSpacePadSaysWhatItActsOn |
| V2-382 (reste de P-02) | gêne | laissé | voir « Laissé » |

Phrases d'acceptation :
- V2-093 : « Je ralentis un défi puis je le ferme : mon morceau a gardé son tempo. »
- V1-049 : « Le morceau joue, j'ouvre « Changer le son » d'un pad de Pad Live puis je reviens : le morceau joue toujours. »
- V2-144 : « Je pose un autre son sur un pad en « Coup » à 70 % : il reste en « Coup » à 70 %, ou un mot dit ce qui change. »
- V2-022 : « Je touche « Sons de l'appli » pendant la préparation : la liste des sons reste ouverte. »
- V2-091 : « Je reviens de « Changer le son » : je retrouve les réglages du même pad. »
- V2-047 : « Je touche « Aller aux pads » : la grille s'affiche, aucun ancien panneau ne la couvre. »
- V2-118 : « Cadenas ouvert, je lève le doigt du pavé « Espace » : réverbe et écho reviennent comme avant. »
- V2-117 : « Une piste choisie, je touche « Espace » : le pavé dit s'il agit sur la piste ou sur tout le morceau, et je le vois. »

chemin: Pad Live, défi ralenti puis fermé | test: T1813PadLivePathsTest#aChallengeSlowedThenClosedLeavesTheSongItsTempo
chemin: Pad Live, « Changer le son » pendant que le morceau joue | test: T1813PadLivePathsTest#theSongPlaysOnThroughChangerLeSon
chemin: Pad Live, retour de « Changer le son » | test: T1813PadLivePathsTest#backFromChangerLeSonTheSamePadsSettingsAreOpen
chemin: Pad Live, pad en « Coup », autre son | test: T1813PadKeepsHitTest#anotherSoundOnAHitAt70StaysAHitAt70
chemin: Live, pads en plein écran, « Sons de l'appli » | test: T1813LivePadsPathsTest#theAppsSoundsStayOpenWhileThePadsAreMadeReady
chemin: Live, quitté puis retrouvé | test: T1813LivePadsPathsTest#theLiveFoundAgainShowsNoOldPadsPanel
chemin: Live, effets, pavé « Espace » du morceau | test: T1813SpacePadTest#unlockedTheSpacePadGivesTheReturnsBack
chemin: Live, effets, pavé « Espace » d'une piste | test: T1813SpacePadTest#theSpacePadSaysWhatItActsOn

corrige: V2-093 | gravité: moyen
corrige: V2-144 | gravité: moyen
corrige: V2-091 | gravité: moyen
corrige: V2-047 | gravité: moyen
corrige: V2-118 | gravité: moyen
corrige: V2-117 | gravité: moyen

tests: *T1813PadLivePathsTest, *T1813PadKeepsHitTest, *T1813LivePadsPathsTest, *T1813SpacePadTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PadModes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSampleJob.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLiveOpen.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLive.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLivePage.kt, app/src/test/java/com/pocketstudio/app/T1813LivePadsPathsTest.kt, app/src/test/java/com/pocketstudio/app/T1813PadKeepsHitTest.kt, app/src/test/java/com/pocketstudio/app/T1813PadLivePathsTest.kt, app/src/test/java/com/pocketstudio/app/T1813SpacePadTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt, docs/decisions/t18-13.md, docs/audits/ultra/t18-13-rapport.md

## Vérifications (sur `43f875a16c`)
- `--tests '*T1813*'` : 13 verts sur 13.
- 286 classes liées aux fichiers touchés, dont `garde-classes.txt` et les six CaptureMatrix* : 5 194 tests, 1 rouge, hérité : L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt. Les 2 784 « sautés » sont surtout des cas à la demande (sièges, « vraie appli »).
- Les six CaptureMatrix* : 470 tests, 0 rouge.
- `:project-model:test` : 520 classes, 2 468 tests, 0 rouge, 1 sauté.
- `garde-transverse.sh` : 48 classes, 757 tests, VERT.
- `selftest.sh` : 401 verts, 0 rouge, 168 sautés. Coupé une fois par le lot lui-même, repris au même endroit sur le même commit.
- Captures regardées en entier (non commitées) : effets du Live, pavé « Espace » du morceau et d'une piste, en 400 × 890, 360 × 640, 360 × 740 à 130 % et couché 890 × 400. La portée se lit sans défiler partout. Pad Live : aucun élément dessiné n'a changé, pas de capture à part regardée à l'œil.

## Laissé
- V2-382 (reste de P-02, « tout remettre » d'une piste du Live) : dans `LiveFx.kt`, l'appel `MacroKnobs(c.channel, channel.macros, actions.fx, size = 56.dp)` doit recevoir ce que demande P-02, mot pour mot : « lui passer les mêmes `defaults` que `QuickFx.kt` ». Impossible ici : à la tête de l'intégration fusionnée, `MacroKnobs` (`mixer/QuickFx.kt`) n'a pas encore de paramètre `defaults`, et ce fichier n'est pas à ce lot. À faire une fois P-02 entré : une ligne.

## Limites
- Appli arrêtée par le téléphone pendant un défi ralenti : le morceau garde le tempo ralenti, le tempo d'avant n'étant gardé qu'en mémoire.
- Une modification faite pendant le défi ralenti, puis « Annuler » après la fermeture : l'étape retrouvée peut porter le tempo ralenti.
- Le ralenti du défi et un − / + du tempo général touché pendant le défi ne se séparent pas : le tempo choisi au général est gardé tel quel (113, défi à 103, général − : le morceau reste à 102).
- Une boucle de l'atelier posée sur un pad en « Coup » devient un « Coup », sans un mot : c'est la première moitié de la phrase V2-144. Ce chemin-là n'a pas de test dans ce lot.
- En gros caractères (130 %) sur 360 × 740, la ligne de portée descend le pavé « Espace » d'une ligne : il faut défiler pour le toucher en entier.
- Pavé « Espace » du morceau, cadenas ouvert : « Lâche : tout revient » remplace « Deux touchers : comme au mix », alors que ce geste marche encore. Un réglage posé cadenas fermé reste après l'avoir rouvert.
- Changer de projet pendant un défi ralenti : non testé par ce lot ; aucun geste trouvé qui y mène sans passer par ←, qui rend le tempo. Si un autre chemin existait, le tempo ralenti serait enregistré avec le projet quitté.
- V2-047, passage Morceau → Live : le panneau n'est pas vidé, exprès (une pièce posée depuis le morceau s'en sert pour amener la page des pads, qui le referme aussitôt et laisse le pad choisi). La relecture y voyait un reste possible. À la lecture, aucun geste n'y mène : dans Morceau, la carte des pads ne se dessine que si `!arrangeOnly && !simple`, et le seul appel de `SessionScreen` (`AppRootTabMorceau.kt`) passe toujours l'un ou l'autre.
- V2-091 : non vérifié si la feuille de réglages rouverte couvre, le temps qu'il s'affiche, le message qui dit sur quel pad le son est posé.

Pré-vol : la fiche dit `pre-vol.sh 18 t18-13`, qui cherche une branche `eq/18-t18-13` ; l'appel qui trouve ce lot est `pre-vol.sh t18 13`. Joué depuis la tête de l'intégration (`d232e691d7`), il dit RECALÉ à cause des bases fusionnées seulement : `CutScreen.kt` partagé avec T18-11, `engine/` sans mesure, et 1 436 fichiers hors liste, dont aucun n'est touché par un commit de ce lot (comparé commit par commit). Fusion avec l'intégration sans conflit.

## Textes
Aucun texte neuf : « Tout le morceau », « Piste : %s » et « Lâche : tout revient » étaient déjà dans les 14 langues. Les `t18_13.json` posés d'avance restent vides.
