# P-21 : rapport (Guide et fiche de piste)

Branche `eq/p-21`, base `731fa005c24812084d938644a1f0c4355fca087d` (tête finie de P-58), aucune fusion. Dernier code : `36dc1d6f2b10c483f22cad627343e2123b46edd8`.
État : 20 points : 16 tentés (V2-403, doublon, compris), 4 déjà faits (S-41-1, V1-148, V1-180, V2-392), 0 laissé en entier.

tests: P21GuidePanelTest, P21TrackSheetTest, P21SoundBackTest, P21SceneVoiceTest, C18t08GuidePanelTest
controle: tuto-sweep | code testé: c8383a1c8327924b85b9e5367cebfbf77fae25f4 | bloqués: 0 | graves neufs: 0
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/test/java/com/pocketstudio/app/guide/C18t08GuidePanelTest.kt, app/src/test/java/com/pocketstudio/app/guide/P21GuidePanelTest.kt, app/src/test/java/com/pocketstudio/app/guide/P21SoundBackTest.kt, app/src/test/java/com/pocketstudio/app/guide/P21TrackSheetTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P21SceneVoiceTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt, project-model/src/main/resources/i18n/ar/p_21.json, project-model/src/main/resources/i18n/de/p_21.json, project-model/src/main/resources/i18n/en/p_21.json, project-model/src/main/resources/i18n/es/p_21.json, project-model/src/main/resources/i18n/hi/p_21.json, project-model/src/main/resources/i18n/id/p_21.json, project-model/src/main/resources/i18n/it/p_21.json, project-model/src/main/resources/i18n/ja/p_21.json, project-model/src/main/resources/i18n/ko/p_21.json, project-model/src/main/resources/i18n/nl/p_21.json, project-model/src/main/resources/i18n/pl/p_21.json, project-model/src/main/resources/i18n/pt-BR/p_21.json, project-model/src/main/resources/i18n/tr/p_21.json, project-model/src/main/resources/i18n/zh-CN/p_21.json, project-model/src/test/kotlin/com/pocketstudio/model/guide/P21GuideActionsTest.kt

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
| V2-391 | Je change un son ou une partie dans la fiche : le choix apparaît dans son historique. | tenté, avec « Ramener » ; la banque ou le fichier du son ramené est relu s'il avait quitté la mémoire |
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
chemin: Fiche de piste, « Ramener » un son General MIDI dont la banque a quitté la mémoire | test: P21SoundBackTest#theBankOfASoundBroughtBackIsOpenAgain
chemin: Fiche de piste, « Ramener » un son joué au clavier dont le fichier a quitté la mémoire | test: P21SoundBackTest#theFileOfASoundBroughtBackIsReadAgain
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
- `6be92110f8` rouge: the sound Ramener brings back is loaded again once it is back (P21SoundBackTest#theBankOfASoundBroughtBackIsOpenAgain, #theFileOfASoundBroughtBackIsReadAgain)
- `36dc1d6f2b` vert: the sound Ramener brings back is loaded again once it is back (P21SoundBackTest#theBankOfASoundBroughtBackIsOpenAgain, #theFileOfASoundBroughtBackIsReadAgain)

Preuves : `docs/audits/ultra/rouges-constates/<vert>/`. Chaque rouge vient d'un vrai rejeu, le 2027-01-01, dans une copie de travail jetable posée sur le parent exact du vert : 7 rouges sur 8 pour le panneau, 10 sur 13 pour la fiche. Les 4 autres étaient verts d'emblée : `lyingDownInLargeTextTheCardIsRead`, `aSoundUndoneLeavesNoLine`, `aPadPromisesNoCurve`, `theSongGoesOnOnceTheSheetsSoundAloneStops`.
Le troisième couple vient d'une première relecture neuve, qui a trouvé le défaut dans mon propre vert (0 bloquant, 1 grave) : « Ramener » redemandait la banque avant que le son soit revenu, et la piste jouait le synthé. Ses 2 rouges viennent aussi d'un vrai rejeu sur le parent commité (2 rouges sur 2).
Le même vert fait attendre `aSoundChosenFromTheSheetIsInItsHistory` jusqu'au retour écrit (calculé sur un autre fil) : ce test a été rouge une fois sur deux passages avec le nouveau code, le son d'avant encore en place ; vert 5 fois sur 5 depuis (vrais passages, `--rerun`).
Ce vert change aussi la fermeture de `P21SoundBackTest` : 12 s de plus à l'horloge simulée, après les assertions, pour laisser finir le ménage mémoire du moteur.
Dans `aSoundChosenFromTheSheetIsInItsHistory`, une assertion fausse du rouge a été corrigée dans le vert ; le test est rouge pour la bonne raison (« nothing kept of the sound chosen »), avant cette assertion.

## Ancien test changé
`C18t08GuidePanelTest`, petit écran à 200 % : il voulait les trois sorties en vue ; remplacé par la phrase de S-08-1, citée dans son commentaire. Elles sont sous la carte, un défilement plus bas.

## Points laissés, avec la ligne voulue
1. V2-396, « nom exact » : non pris, contraire à F116. Le choix est dans `docs/decisions/p-21.md`.
2. Hors fiche, vu sur les captures, antérieur au lot : en texte à 200 %, la flèche « → » du bloc « À toi » touche le texte. Ligne voulue, `GuidePanel.kt:703` : `Modifier.widthIn(min = 26.dp)` au lieu de `Modifier.width(26.dp)`.
3. Hors fiche, trouvé par la première relecture (par lecture, non joué) : un son qui n'est plus que dans l'historique de la fiche ne compte pas comme utilisé. Son fichier peut donc être effacé au ménage ou manquer dans le .zip, et « Ramener » ne le rendrait pas. Ligne voulue : ajouter les fichiers des sons gardés dans `guide.history` (lignes `SOUND_SET` non ramenées) à `Project.sampleFiles` (`LivePads.kt:191`) et à `everySoundFile` (`ProjectCatalog.kt:598`).
4. Petits restes de la même relecture, laissés : l'historique, plafonné à 48 000 caractères, se remplit plus vite (estimé) ; le compte des parties est refait sur le fil principal à chaque changement du morceau (coût non mesuré) ; en S-08-1, un panneau de moins de 240 dp garde 100 dp à la carte, donc peut dépasser un peu la hauteur demandée sous environ 200 dp (supposé) ; le compte n'est pas testé pour une piste audio ni l'acid.
5. V2-385, vu à la dernière relecture (par lecture, non joué) : après être descendu à la carte puis remonté, une alerte « À corriger » toute neuve ne remplace pas la carte lue ; elle attend que celle-ci soit décidée, mise de côté, ou qu'on en choisisse une autre. Laissé ainsi : la phrase demande que l'étape reste la même.

## Captures regardées en entier (jamais commitées)
Panneau du Guide et fiche de piste, 360 dp, texte à 100 % et 200 %. Seule gêne : la flèche ci-dessus.

## À savoir
- Historique de la fiche : des sons essayés à moins d'une seconde d'écart ne font qu'une ligne (`SOUND_TRIES`) ; au-delà, une ligne par son.
- `TrackSheet.kt` est dans la zone du tuto : le pré-vol réclame un siège de contrôle. Ni ce siège ni le balayage du tuto ne sont joués : la consigne d'ouverture exclut tout siège et ne demande pas le balayage. Ce refus du pré-vol vient donc de ce lot, pas des bases ; proposition : le balayage au paquet. Rien n'a été essayé sur un vrai téléphone. **Mise à jour, paquet 57, 2027-01-02 :** le balayage a été joué sur la branche relayée (ligne « controle: » en tête) ; « aucune fusion » (l. 3) décrit le lot à sa livraison, avant le relais.

## Vérifications de fin
Sur le dernier code, `36dc1d6f2b` :
- `P21*` et les 56 classes d'anciens tests des fichiers touchés : 292 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : verte, 48 classes, 757 tests.
- `scripts/bench/selftest.sh`, sur `7747b2d3a1` (même code, preuves en plus), joué deux fois. **1er passage : rouge**, 400 verts, 1 rouge, `BenchSeparationWaitTest#aStuckStandInGivesTheHandBackWithinTwentySeconds` (21,1 s mesurées pour 20 s au plus). 2e passage, entier, dossier neuf : vert, 401 verts, 0 rouge, 168 sautés. Ce test chronomètre le temps réel du banc sur l'écran Remix, hors du lot ; rejoué seul 3 fois (`--rerun`) : 15,4 s chaque fois. Il est déjà noté instable (`RESTES-REPRISE.md:87`, `docs/lots/ECRANS-RESTES.md:23`), mais je ne l'ai pas vu rouge sur la base de ce lot, et la cause du retard n'est pas trouvée.

Sur le vert d'avant, `0b433f6c54` (seul `TrackSheet.kt` a changé depuis dans l'appli) :
- `P21*`, `P58*`, `P44*`, `P47*`, `P55*`, `P14*` : 194 tests, 1 rouge, `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable`. Rouge aussi sur la base `731fa005c2` rejouée à part ; instable : sur ma tête, rouge 2 fois sur 3 joué seul.
- `P57*` et la seconde moitié des anciens tests des fichiers touchés, comparaisons d'images comprises : 187 tests, 1 rouge, `P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt` (`NoSuchFileException` sur `project.open.json.tmp`). Vu une seule fois : vert 3 fois sur 3 ensuite sur ma tête, et jamais rouge sur la base en 8 rejeux. **Je n'ai donc pas la preuve qu'il existe sur la base.** Cause probable, lue et non prouvée : le test copie le dossier du projet (`P57PadBenchTest.killedAtClose`) pendant que `ProjectStore.kt:118-128` y écrit puis renomme ce fichier ; aucun fichier de P-21 ne passe par là.
- La première moitié des anciens tests : 134 tests, verts.
- `:project-model:test` en entier : 2733 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh`, sur `0b433f6c54` : verte, 48 classes, 757 tests.
- `scripts/bench/selftest.sh`, sur `a494152db7` : vert, 401 verts, 0 rouge, 168 sautés.
- `python3 scripts/ci/shards.py policy` et `selftest` : OK.
- Pré-vol : lancé après la relecture, son résultat est dans le message de fin.
