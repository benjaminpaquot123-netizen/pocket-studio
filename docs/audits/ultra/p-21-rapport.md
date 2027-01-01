# P-21 : rapport (Guide et fiche de piste)

Branche `eq/p-21`, base `731fa005c24812084d938644a1f0c4355fca087d` (tête finie de P-58), aucune fusion. Dernier code : `0b433f6c54eb7c680175c3a278ac1fe67c98503f`.
État : 20 points : 16 tentés (V2-403, doublon, compris), 4 déjà faits (S-41-1, V1-148, V1-180, V2-392), 0 laissé en entier.

tests: P21GuidePanelTest, P21TrackSheetTest, P21SceneVoiceTest, C18t08GuidePanelTest
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt

Aussi : `P21GuideActionsTest` dans `project-model` (6 tests) ; textes `p_21.json` des 14 langues. `RvmScenes.kt` et `GuideSheets.kt`, permis, n'ont pas eu à changer.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-318 | J’écoute la comparaison d’un effet : l’ordre joué est celui que la carte annonce. | tenté |
| V2-321 | La barre du Guide nomme la carte affichée, ou dit que c’est la prochaine étape. | tenté |
| V2-385 | Je descends à la carte : l’étape reste la même. | tenté ; rejoué d'abord : la carte lue s'en allait bien à l'analyse suivante |
| V2-407 | Je touche « ↓ La carte » : la carte est à l’écran du premier coup. | tenté |
| V2-366 | La fiche de la piste compte seulement les parties où je l'entends. | tenté, pads compris |
| V2-367 | Je copie la chaîne vers une piste : je lis « Chaîne copiée » sur l'écran où je suis. | tenté |
| V2-369 | Je touche « Écouter seul » sur une couche : les autres boutons ne bougent pas. | tenté |
| V2-391 | Je change un son ou une partie dans la fiche : le choix apparaît dans son historique. | tenté, avec « Ramener » |
| V2-393 | Je touche « → 45 autres » : les parties suivantes arrivent. | tenté |
| V2-396 | Le son de ma piste porte le même nom partout. | tenté : une seule règle, celle de l'onglet. Le « nom exact » voulu par la fiche n'est pas pris : F116 (`docs/decisions/tour-9-L7.md`) dit le contraire |
| V2-404 | La fiche dit qu’aucune courbe ne bouge : elle propose le geste pour en ajouter une. | tenté : « Dessiner la courbe » ; pas pour un pad, qui n'a pas de courbe |
| S-08-1 | Téléphone couché ou petit écran debout, texte à 200 % : je lis la carte du Guide sans fente, et la page au-dessus garde sa place. | tenté pour le petit écran debout ; couché, la carte se lisait déjà (`P21GuidePanelTest#lyingDownInLargeTextTheCardIsRead`, vert d'emblée) |
| S-41-1 | Je duplique une brique qui a une voix : la copie a la voix aussi. | déjà fait, preuve : `P21SceneVoiceTest#theCopyOfAPartHasItsVoiceToo` |
| S-56-5 | Je rouvre le Guide : un message déjà lu ne revient pas. | tenté |
| N-t17petits-1 | Je replie le Guide : sa pastille ne montre pas 100 % tant qu'il reste des cartes à décider, ou elle dit combien. | tenté : 99 % au plus |
| V2-403 | La fiche et « Ce qui joue » donnent le même compte. | doublon de V2-366, tenté ; égalité prouvée par le même test |
| V1-148 | Une carte de conseil s'ouvre : « Plus tard », « Sauter » et « Ne plus proposer » sont visibles sans défiler. | déjà fait, preuve : `C18t08GuidePanelTest#lesTroisSortiesDeLaCarteSontVisibles` ; exception voulue, petit écran en texte à 200 % (S-08-1) |
| V1-180 | En texte 200 %, « 0/6 » reste sur une ligne, séparé du nom. | déjà fait, preuve : `C18t08GuidePanelTest#leCompteDuPlanResteSurUneLigneA200` |
| V2-368 | Je touche « Garder ce son dans mes favoris » : un message le confirme et dit son nom. | tenté : le message existait, mais hors de vue (test rouge d'abord) |
| V2-392 | J’arrête l’écoute de la fiche : le morceau reprend comme avant, ou la fiche dit ce qui joue. | déjà fait, preuve : `P21TrackSheetTest#theSongGoesOnOnceTheSheetsSoundAloneStops` |

corrige: V2-318 | gravité: mineur
corrige: V2-321 | gravité: mineur
corrige: V2-385 | gravité: mineur
corrige: V2-407 | gravité: mineur
corrige: V2-366 | gravité: mineur
corrige: V2-367 | gravité: mineur
corrige: V2-369 | gravité: mineur
corrige: V2-391 | gravité: mineur
corrige: V2-393 | gravité: mineur
corrige: V2-396 | gravité: mineur
corrige: V2-404 | gravité: mineur
corrige: S-08-1 | gravité: mineur
corrige: S-56-5 | gravité: mineur
corrige: N-t17petits-1 | gravité: mineur
corrige: V2-403 | gravité: mineur
corrige: V2-368 | gravité: mineur

## Chemins
chemin: Guide ouvert, comparaison d'un effet | test: P21GuidePanelTest#theOrderPlayedIsTheOneTheCardSays
chemin: Guide ouvert, barre | test: P21GuidePanelTest#theOpenBarNamesTheCardShown
chemin: Guide ouvert, carte lue | test: P21GuidePanelTest#goingDownToTheCardKeepsTheStep
chemin: Guide ouvert, « ↓ La carte » | test: P21GuidePanelTest#theCardIsOnScreenAtTheFirstTouch
chemin: Guide ouvert, petit écran, texte à 200 % | test: P21GuidePanelTest#aSmallScreenInLargeTextKeepsThePageAbove
chemin: Guide fermé puis rouvert, message | test: P21GuidePanelTest#aMessageReadDoesNotComeBack
chemin: Guide replié, pastille | test: P21GuidePanelTest#noHundredPerCentWhileACardWaits
chemin: Fiche de piste, compte des parties | test: P21TrackSheetTest#theSheetCountsThePartsWhereTheTrackIsHeard
chemin: Fiche d'un pad, compte des parties | test: P21TrackSheetTest#aPadIsCountedWhereItHasAHit
chemin: Fiche de piste, copier la chaîne | test: P21TrackSheetTest#theChainCopiedIsSaidOnTheScreenIAmOn
chemin: Fiche de piste, garder le son | test: P21TrackSheetTest#aSoundKeptIsSaidWithItsName
chemin: Fiche de piste, couche écoutée seule | test: P21TrackSheetTest#hearingALayerAloneMovesNoButton
chemin: Fiche de piste, historique d'une partie | test: P21TrackSheetTest#aPartChangedInTheSheetIsInItsHistory
chemin: Fiche de piste, historique d'un son | test: P21TrackSheetTest#aSoundChosenFromTheSheetIsInItsHistory
chemin: Fiche de piste, parties suivantes | test: P21TrackSheetTest#theOtherPartsComeWhenTouched
chemin: Onglet et fiche de piste, nom du son | test: P21TrackSheetTest#theSoundHasTheSameNameOnTheTabAndOnTheSheet
chemin: Fiche de piste, sans courbe | test: P21TrackSheetTest#withNoCurveTheSheetOffersToDrawOne
chemin: Fiche de piste, arrêt de l'écoute seule | test: P21TrackSheetTest#theSongGoesOnOnceTheSheetsSoundAloneStops
chemin: Morceau, dupliquer une brique avec voix | test: P21SceneVoiceTest#theCopyOfAPartHasItsVoiceToo

## Rouge puis vert
- `5590cf5db7` rouge: the Guide's panel keeps its card, names it, shows it at the first touch, says the order heard (P21GuidePanelTest#goingDownToTheCardKeepsTheStep, #theOpenBarNamesTheCardShown, #theCardIsOnScreenAtTheFirstTouch, #theOrderPlayedIsTheOneTheCardSays, #aSmallScreenInLargeTextKeepsThePageAbove, #aMessageReadDoesNotComeBack, #noHundredPerCentWhileACardWaits)
- `0382b32cfb` vert: the Guide's panel keeps its card, names it, shows it at the first touch, says the order heard (P21GuidePanelTest#goingDownToTheCardKeepsTheStep, #theOpenBarNamesTheCardShown, #theCardIsOnScreenAtTheFirstTouch, #theOrderPlayedIsTheOneTheCardSays, #aSmallScreenInLargeTextKeepsThePageAbove, #aMessageReadDoesNotComeBack, #noHundredPerCentWhileACardWaits)
- `fa559dfb4c` rouge: the track sheet counts what is heard, keeps its history, says its messages in view, names one sound (P21TrackSheetTest#theSheetCountsThePartsWhereTheTrackIsHeard, #aPadIsCountedWhereItHasAHit, #theChainCopiedIsSaidOnTheScreenIAmOn, #aSoundKeptIsSaidWithItsName, #hearingALayerAloneMovesNoButton, #aPartChangedInTheSheetIsInItsHistory, #aSoundChosenFromTheSheetIsInItsHistory, #theOtherPartsComeWhenTouched, #theSoundHasTheSameNameOnTheTabAndOnTheSheet, #withNoCurveTheSheetOffersToDrawOne)
- `2f46dc680e` test: a copied part already has its voice (P21SceneVoiceTest)
- `0b433f6c54` vert: the track sheet counts what is heard, keeps its history, says its messages in view, names one sound (P21TrackSheetTest#theSheetCountsThePartsWhereTheTrackIsHeard, #aPadIsCountedWhereItHasAHit, #theChainCopiedIsSaidOnTheScreenIAmOn, #aSoundKeptIsSaidWithItsName, #hearingALayerAloneMovesNoButton, #aPartChangedInTheSheetIsInItsHistory, #aSoundChosenFromTheSheetIsInItsHistory, #theOtherPartsComeWhenTouched, #theSoundHasTheSameNameOnTheTabAndOnTheSheet, #withNoCurveTheSheetOffersToDrawOne)
- `a494152db7` docs: P-21 decisions, each red replayed on its green's parent

Preuves : `docs/audits/ultra/rouges-constates/<vert>/`. Chaque rouge vient d'un vrai rejeu, le 2027-01-01, dans une copie de travail jetable posée sur le parent exact du vert : 7 rouges sur 8 pour le panneau, 10 sur 13 pour la fiche. Les 4 autres étaient verts d'emblée : `lyingDownInLargeTextTheCardIsRead`, `aSoundUndoneLeavesNoLine`, `aPadPromisesNoCurve`, `theSongGoesOnOnceTheSheetsSoundAloneStops`.
Dans `aSoundChosenFromTheSheetIsInItsHistory`, une assertion fausse du rouge a été corrigée dans le vert ; le test est rouge pour la bonne raison (« nothing kept of the sound chosen »), avant cette assertion.

## Ancien test changé
`C18t08GuidePanelTest`, petit écran à 200 % : il voulait les trois sorties en vue ; remplacé par la phrase de S-08-1, citée dans son commentaire. Elles sont sous la carte, un défilement plus bas.

## Points laissés, avec la ligne voulue
1. V2-396, « nom exact » : non pris, contraire à F116. Le choix est dans `docs/decisions/p-21.md`.
2. Hors fiche, vu sur les captures, antérieur au lot : en texte à 200 %, la flèche « → » du bloc « À toi » touche le texte. Ligne voulue, `GuidePanel.kt:703` : `Modifier.widthIn(min = 26.dp)` au lieu de `Modifier.width(26.dp)`.

## Captures regardées en entier (jamais commitées)
Panneau du Guide et fiche de piste, 360 dp, texte à 100 % et 200 %. Seule gêne : la flèche ci-dessus.

## À savoir
- Historique de la fiche : des sons essayés à moins d'une seconde d'écart ne font qu'une ligne (`SOUND_TRIES`) ; au-delà, une ligne par son.
- Le balayage du tuto n'était pas demandé : non joué. Aucun siège de testeur IA. Rien n'a été essayé sur un vrai téléphone.

## Vérifications de fin
- `P21*`, `P58*`, `P44*`, `P47*`, `P55*`, `P14*` : 194 tests, 1 rouge, `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable`. Rouge aussi sur la base `731fa005c2` rejouée à part ; instable : sur ma tête, rouge 2 fois sur 3 joué seul.
- `P57*` et la seconde moitié des anciens tests des fichiers touchés, comparaisons d'images comprises : 187 tests, 1 rouge, `P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt` (`NoSuchFileException` sur `project.open.json.tmp`). Vu une seule fois : vert 3 fois sur 3 ensuite sur ma tête, et jamais rouge sur la base en 8 rejeux. **Je n'ai donc pas la preuve qu'il existe sur la base.** Cause probable, lue et non prouvée : le test copie le dossier du projet (`P57PadBenchTest.killedAtClose`) pendant que `ProjectStore.kt:118-128` y écrit puis renomme ce fichier ; aucun fichier de P-21 ne passe par là.
- La première moitié des anciens tests : 134 tests, verts.
- `:project-model:test` en entier : 2733 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh`, sur `0b433f6c54` : verte, 48 classes, 757 tests.
- `scripts/bench/selftest.sh`, sur `a494152db7` : vert, 401 verts, 0 rouge, 168 sautés.
- `python3 scripts/ci/shards.py policy` et `selftest` : OK.
- Pré-vol : lancé après la relecture, son résultat est dans le message de fin.
