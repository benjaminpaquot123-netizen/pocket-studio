# P-07 : rapport (Guide : conseils et cartes)

Branche `eq/p-07`, base `416929e213` (lot T18-06), puis une fusion de l'intégration (`89f331558c`). Dernier code et dernier test : `b46abf3acd`.
État : huit points tentés, quatre « déjà fait » prouvés. Aucun en partie, aucun bloqué.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-190 | Je garde le tempo depuis le Guide : le message dit « C'est fait : Garder 120 BPM ». | tenté |
| V2-191 | Je touche « Plus tard » : le message dit que la carte est remise à plus tard, sans « C'est fait ». | tenté |
| V2-281 | Je vois d'abord le bouton qui place la piste que le Guide me demande de placer | tenté |
| V2-386 | L’étape des volumes est dite faite : aucune piste n’est « pas à sa place » dessous. | tenté |
| V2-387 | En Simple, chaque mot technique de la carte est expliqué ou remplacé. | tenté |
| V2-390 | L’étape « Ta touche à toi » me dit quoi faire et explique « fill ». | tenté |
| V2-256 | Chaque ligne a son « Modifier », ou l'en-tête ne le promet pas. | tenté (l'en-tête) |
| V2-419 | Je baisse une piste à −50 : le conseil me dit qu'on ne l'entend presque plus. | tenté |
| V1-179 | Je change un son : le Guide coche « Change un son » et passe à la suite. | déjà fait |
| V1-184 | J'ouvre le morceau : la première partie s'appelle « Intro » et « Intro 2 » vient après. | déjà fait |
| V2-384 | Je touche « Sauter » : l’étape est dite sautée, jamais faite. | déjà fait |
| C18-tuto-07 | quand je touche deux fois un choix du Guide, il se fait une fois et l'appli ne dit que ce qui s'est passé. | déjà fait |

Preuves des « déjà fait », vertes d'emblée : V1-179 `P07GuideSaidTest#changingASoundTicksTheStepAndTheNextOneShows` ; V1-184 `P07GuideCardsTest#theFirstPartIsIntroAndTheOtherComesAfterAsIntro2` ; V2-384 `P07GuideSaidTest#aStepSkippedIsSaidSkippedNeverDone` ; C18-tuto-07 `P07GuideSaidTest#aChoiceTouchedTwiceIsMadeAndSaidOnce`.

## Rouge puis vert
Entre parenthèses : les tests du commit ; de `5b879c98dc` à `b46abf3acd`, ces noms sont ajoutés ici et ne sont pas dans le titre du commit.
```
3316f0cdcc rouge: the Guide's cards and tips (P07GuideCardsTest#theVolumesStepIsNotDoneWhileATrackIsStillAway and the class)
73a902a769 rouge: what the Guide answers (P07GuideSaidTest#keepingTheTempoIsSaidWithTheSongsOwnTempo, #plusTardIsSaidPutOffNotDone, P07WhatPlaysIntroTest#rowsWithoutTheirButtonAreNotPromisedOne)
9d061eb6a3 vert: what the Guide answers (P07GuideSaidTest#keepingTheTempoIsSaidWithTheSongsOwnTempo, #plusTardIsSaidPutOffNotDone, P07WhatPlaysIntroTest#rowsWithoutTheirButtonAreNotPromisedOne)
4b23e78207 vert: the Guide's cards and tips (P07GuideCardsTest#theVolumesStepIsNotDoneWhileATrackIsStillAway and the class)
372dda3483 Merge
d035fc637d test: the fake measure follows the fader (V2-386, « L’étape des volumes est dite faite : aucune piste n’est « pas à sa place » dessous. »)
5b879c98dc rouge: P-07 the volumes' step kept after placing, and the review's words (P07GuideCardsTest#keepingTheVolumesEndsTheStepStillOpenAfterPlacing, #aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo, #aDropNoLouderThanTheCalmPartIsSaidSo, P07GuideSaidTest#placingThatLeavesATrackAwayAsksForOneMoreTouch)
15c8ddfd7e vert: P-07 the volumes' step kept after placing, and the review's words (P07GuideCardsTest#keepingTheVolumesEndsTheStepStillOpenAfterPlacing, #aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo, #aDropNoLouderThanTheCalmPartIsSaidSo, P07GuideSaidTest#placingThatLeavesATrackAwayAsksForOneMoreTouch)
4dfffa1086 rouge: P-07 the kick lowered to minus fifty, once measured (P07GuideCardsTest#aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo)
6276fd7d42 vert: P-07 the kick lowered to minus fifty, once measured (P07GuideCardsTest#aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo)
b46abf3acd vert: P-07 the volumes' step kept after placing, within the lot's files (P07GuideCardsTest#keepingTheVolumesEndsTheStepStillOpenAfterPlacing, P07GuideSaidTest#placingThatLeavesATrackAwayAsksForOneMoreTouch)
```

## À savoir
- Ancien test modifié : `GuideViewModelTest#theEffectsAreListedAndTheBalanceIsMeasuredFirst`. Il est devenu rouge avec V2-386 : son faux mesureur rendait toujours le même niveau, même une fois le volume baissé, donc la piste restait loin de sa place. Le niveau suit maintenant le volume. Aucune assertion n'a changé. Phrase : « L’étape des volumes est dite faite : aucune piste n’est « pas à sa place » dessous. »
- V2-386 : une étape faite par « Placer chaque piste pour moi » se rouvre si une mesure neuve trouve une piste loin de sa place et que le bouton peut encore la rapprocher. Si le volume est au bout, ou gardé à l'oreille, l'étape est faite et le constat disparaît.
- V2-386, après la relecture : si une piste est encore loin, l'appli demande de toucher encore « Placer chaque piste pour moi » au lieu de dire « C'est fait » ; « Ça sonne déjà juste » termine l'étape (ce bouton ne faisait rien, sans message).
- Écart de fichier, réparé : `15c8ddfd7e` changeait une ligne de `GuideActions.kt`, qui n'est pas dans la fiche. `b46abf3acd` rend ce fichier identique à la base et fait la même réparation dans `GuideAnalyzer.kt` et `GuideViewModel.kt`. L'historique garde les deux commits.
- V2-387 : les constats du mix et l'alerte « Le morceau sature ». Le test cherche dB, dBTP, LUFS, mono, stéréo, master, fader, balance, crête et coupe-bas sur tous les styles de l'assistant. « Réverbe » et « écho » ne sont pas dans cette liste.
- V2-256 : aucun bouton ajouté en Simple, c'est voulu.
- V2-419 : seuil à −30 dB, avec au moins 15 dB perdus depuis le volume de départ. Rien pour une piste à zéro ou coupée. Le conseil passe après « Ça sature » et le solo oublié, avant ceux tirés des mesures et des volumes ; un seul conseil se voit à la fois, donc une piste laissée exprès très basse cache les suivants.
- Hors de la lettre de la fiche : les 14 `guide.json`. Le script écrit lui-même l'anglais et le néerlandais ; la clé « Un détail qui ne vient que de toi. », morte depuis V2-390, est retirée partout.
- Textes : `p_07.json`, 14 langues, 24 clés, traductions non relues par des locuteurs.
- Zones de textes : à la demande du chef, le commit commun `ba13e4e6f9` (zones `p_01` à `p_40`, fichiers vides) est repris en `da7ddf2d40`. Il remplace la ligne « p_07 » de ce lot dans `I18n.kt` ; les 14 `p_07.json` de ce lot sont gardés.
- Gravité : le pré-vol n'accepte pas « gêne » ; les lignes « corrige: » disent donc « moyen », comme T18-06.
- Captures regardées, non commitées : cartes « Ta touche à toi », « Gauche, droite, centre » et « Le morceau sature », et « Ce qui joue », en Simple, à 360 dp. Rendues hors de leur page, pas dans l'appli entière ; pas essayé sur un téléphone.

## Vérifications
Tout est joué sur `b46abf3acd`, sauf mention contraire ; seuls des textes de `docs/` ont changé depuis.
- `:project-model:test` en entier : 0 rouge.
- `garde-transverse.sh` : verte, 48 classes, 757 tests.
- `*P07*` et anciens tests du Guide, des conseils de mix et de « Ce qui joue » (appli) : 420 tests, 76 sautés, 1 rouge : `Tour7MixEntryAboveGuideTest#phoneAt100`. Ce rouge existait avant le lot : même échec, même ligne, sur la base `416929e213`. Pas touché.
- `selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous connus du banc.

## Tests
tests: *P07*
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt, app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt, app/src/test/java/com/pocketstudio/app/guide/P07GuideSaidTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P07WhatPlaysIntroTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/MixTips.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/guides/acid_house.json, project-model/src/main/resources/guides/acid_techno.json, project-model/src/main/resources/guides/acidcore.json, project-model/src/main/resources/guides/afro_house.json, project-model/src/main/resources/guides/afrobeats.json, project-model/src/main/resources/guides/alerts.json, project-model/src/main/resources/guides/amapiano.json, project-model/src/main/resources/guides/boom_bap.json, project-model/src/main/resources/guides/deep_house.json, project-model/src/main/resources/guides/detroit.json, project-model/src/main/resources/guides/disco.json, project-model/src/main/resources/guides/dnb.json, project-model/src/main/resources/guides/drill.json, project-model/src/main/resources/guides/dubstep.json, project-model/src/main/resources/guides/gabber.json, project-model/src/main/resources/guides/generic.json, project-model/src/main/resources/guides/grime.json, project-model/src/main/resources/guides/hard_techno.json, project-model/src/main/resources/guides/house.json, project-model/src/main/resources/guides/industrial_techno.json, project-model/src/main/resources/guides/jersey_club.json, project-model/src/main/resources/guides/jump_up.json, project-model/src/main/resources/guides/jungle.json, project-model/src/main/resources/guides/liquid_dnb.json, project-model/src/main/resources/guides/lofi.json, project-model/src/main/resources/guides/minimal.json, project-model/src/main/resources/guides/neurofunk.json, project-model/src/main/resources/guides/phonk.json, project-model/src/main/resources/guides/pop.json, project-model/src/main/resources/guides/reggaeton.json, project-model/src/main/resources/guides/retro_techno.json, project-model/src/main/resources/guides/riddim.json, project-model/src/main/resources/guides/speed_garage.json, project-model/src/main/resources/guides/synthwave.json, project-model/src/main/resources/guides/tech_house.json, project-model/src/main/resources/guides/techno.json, project-model/src/main/resources/guides/trance.json, project-model/src/main/resources/guides/trap.json, project-model/src/main/resources/guides/uk_garage.json, project-model/src/main/resources/i18n/ar/guide.json, project-model/src/main/resources/i18n/ar/p_07.json, project-model/src/main/resources/i18n/de/guide.json, project-model/src/main/resources/i18n/de/p_07.json, project-model/src/main/resources/i18n/en/guide.json, project-model/src/main/resources/i18n/en/p_07.json, project-model/src/main/resources/i18n/es/guide.json, project-model/src/main/resources/i18n/es/p_07.json, project-model/src/main/resources/i18n/hi/guide.json, project-model/src/main/resources/i18n/hi/p_07.json, project-model/src/main/resources/i18n/id/guide.json, project-model/src/main/resources/i18n/id/p_07.json, project-model/src/main/resources/i18n/it/guide.json, project-model/src/main/resources/i18n/it/p_07.json, project-model/src/main/resources/i18n/ja/guide.json, project-model/src/main/resources/i18n/ja/p_07.json, project-model/src/main/resources/i18n/ko/guide.json, project-model/src/main/resources/i18n/ko/p_07.json, project-model/src/main/resources/i18n/nl/guide.json, project-model/src/main/resources/i18n/nl/p_07.json, project-model/src/main/resources/i18n/pl/guide.json, project-model/src/main/resources/i18n/pl/p_07.json, project-model/src/main/resources/i18n/pt-BR/guide.json, project-model/src/main/resources/i18n/pt-BR/p_07.json, project-model/src/main/resources/i18n/tr/guide.json, project-model/src/main/resources/i18n/tr/p_07.json, project-model/src/main/resources/i18n/zh-CN/guide.json, project-model/src/main/resources/i18n/zh-CN/p_07.json, project-model/src/test/kotlin/com/pocketstudio/model/guide/P07GuideCardsTest.kt, scripts/guides/make_guides.py, app/src/test/java/com/pocketstudio/app/guide/GuideViewModelTest.kt, docs/decisions/p-07.md, docs/audits/ultra/p-07-rapport.md, docs/audits/ultra/p-07-relecture.md
chemin: Guide, « Garder {bpm} BPM » | test: P07GuideSaidTest#keepingTheTempoIsSaidWithTheSongsOwnTempo
chemin: Guide, « Plus tard » | test: P07GuideSaidTest#plusTardIsSaidPutOffNotDone
chemin: Guide, « Sauter » | test: P07GuideSaidTest#aStepSkippedIsSaidSkippedNeverDone
chemin: Guide, « Change un son » | test: P07GuideSaidTest#changingASoundTicksTheStepAndTheNextOneShows
chemin: Guide, un choix touché deux fois | test: P07GuideSaidTest#aChoiceTouchedTwiceIsMadeAndSaidOnce
chemin: Guide, « Gauche, droite, centre » | test: P07GuideCardsTest#placingComesBeforeKeepingThePlaces
chemin: Guide, volumes placés pour moi, une piste encore loin | test: P07GuideCardsTest#theVolumesStepIsNotDoneWhileATrackIsStillAway
chemin: Guide, « Placer chaque piste pour moi », une piste encore loin : le message | test: P07GuideSaidTest#placingThatLeavesATrackAwayAsksForOneMoreTouch
chemin: Guide, « Ça sonne déjà juste » après « Placer » | test: P07GuideCardsTest#keepingTheVolumesEndsTheStepStillOpenAfterPlacing
chemin: Guide en Simple, Drop pas plus fort que le Break | test: P07GuideCardsTest#aDropNoLouderThanTheCalmPartIsSaidSo
chemin: Mix en Simple, piste ou kick à −50, morceau mesuré | test: P07GuideCardsTest#aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo
chemin: Guide, volumes gardés à l'oreille | test: P07GuideCardsTest#keepingTheVolumesLeavesNoTrackOutOfPlaceUnderTheStep
chemin: Guide, volume déjà au bout | test: P07GuideCardsTest#aTrackTheFaderCannotBringBackDoesNotHoldTheStep
chemin: Guide en Simple, constats du mix | test: P07GuideCardsTest#aSimpleCardsFactsHaveNoTechnicalWord
chemin: Guide, « Ta touche à toi » | test: P07GuideCardsTest#myOwnTouchSaysWhatToDoAndWhatAFillIs
chemin: Mix en Simple, piste à −50 | test: P07GuideCardsTest#aTrackLoweredToMinusFiftyIsSaidNearlySilent
chemin: Mix en Simple, piste à zéro ou coupée | test: P07GuideCardsTest#aTrackPutToZeroOrMutedOnPurposeIsNoTip
chemin: Mon morceau, première partie rendue unique | test: P07GuideCardsTest#theFirstPartIsIntroAndTheOtherComesAfterAsIntro2
chemin: « Ce qui joue » en Simple | test: P07WhatPlaysIntroTest#rowsWithoutTheirButtonAreNotPromisedOne
chemin: « Ce qui joue », toutes les lignes ont leur bouton | test: P07WhatPlaysIntroTest#everyRowWithItsButtonKeepsThePromise
corrige: V2-190 | gravité: moyen
corrige: V2-191 | gravité: moyen
corrige: V2-281 | gravité: moyen
corrige: V2-386 | gravité: moyen
corrige: V2-387 | gravité: moyen
corrige: V2-390 | gravité: moyen
corrige: V2-256 | gravité: moyen
corrige: V2-419 | gravité: moyen
