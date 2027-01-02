# P-20 : rapport (Pad Live, pads plein écran, projecteur)
Branche `eq/p-20`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `35e7f1a240eef1addd67b4e72ede3fcab694e114`.
État : 20 points ; 10 réparés (« tentés » tant qu'un testeur neuf ne les a pas vus) ; 4 partiels ; 5 déjà faits avant ce lot, dont aucun code changé ; V1-238 non pris.

tests: P20BigPadsEmptyTest, P20ChallengePanelTest, P20FullPadsTest, P20HelpLabelsTest, P20MixFaderTest, P20TakeBackTest, P20TakeKeptTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt, app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PartyMode.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/test/java/com/pocketstudio/app/P20FullPadsTest.kt, app/src/test/java/com/pocketstudio/app/P20TakeKeptTest.kt, app/src/test/java/com/pocketstudio/app/learn/P20HelpLabelsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P20BigPadsEmptyTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P20ChallengePanelTest.kt, app/src/test/java/com/pocketstudio/app/padlive/P20TakeBackTest.kt, app/src/test/java/com/pocketstudio/app/tuto/P20MixFaderTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/PadChallenge.kt, project-model/src/main/resources/i18n/ar/p_20.json, project-model/src/main/resources/i18n/de/p_20.json, project-model/src/main/resources/i18n/en/p_20.json, project-model/src/main/resources/i18n/es/p_20.json, project-model/src/main/resources/i18n/hi/p_20.json, project-model/src/main/resources/i18n/id/p_20.json, project-model/src/main/resources/i18n/it/p_20.json, project-model/src/main/resources/i18n/ja/p_20.json, project-model/src/main/resources/i18n/ko/p_20.json, project-model/src/main/resources/i18n/nl/p_20.json, project-model/src/main/resources/i18n/pl/p_20.json, project-model/src/main/resources/i18n/pt-BR/p_20.json, project-model/src/main/resources/i18n/tr/p_20.json, project-model/src/main/resources/i18n/zh-CN/p_20.json, project-model/src/test/kotlin/com/pocketstudio/model/P20PaceTest.kt
Textes : trois clés neuves, `p_20.json`, 14 langues. Tests du modèle, à part : `P20PaceTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| R-T1801-prise | « Une prise pas encore posée n'est jamais remplacée par celle d'un autre projet sans que l'appli me le dise. » | déjà fait, preuve : `P20TakeKeptTest#aTakeWaitingInEachOfThreeProjectsIsStillThereInEachOfThem`, vert d'emblée |
| R-n12-padlive | « Je quitte Pad Live pendant que ma boucle se range : au retour, « Annuler » me demande avant de l'effacer. » | tenté |
| C18-live-69 | « Le défi ne me dit « trop vite » que si je joue trop vite. » | tenté |
| V2-260 | « Je ne vois que les messages de ce que je viens de faire. » | tenté |
| V2-273 | « Je ralentis le défi depuis le résultat raté, sans devoir d'abord rejouer » | tenté |
| V2-363 | « Dans « Gros pads », je touche un pad vide : un choix de son s'ouvre, ou un mot explique. » | tenté |
| V1-140 | « En plein écran, je garde le doigt sur un pad : ses réglages s'ouvrent sans jouer le son. » | partiel : un coup encore en attente est repris ; musique arrêtée, le son part encore dès le doigt posé (ligne voulue plus bas) |
| V2-335 | « Je lis pourquoi je ne peux pas réduire : la dernière rangée n'est pas vide. » | tenté |
| V2-171 | « J'ouvre « ? » : chaque étiquette est près de son bouton et ne couvre rien. » | partiel, aucun code changé : près de son bouton, jamais sur une autre étiquette ; un coin de bouton voisin reste couvert, 13 % au plus (`P20HelpLabelsTest`, vert d'emblée) |
| V2-423 | « Je touche « Y aller » : le curseur entouré est visible en entier. » | tenté |
| V2-263 | « « Arrêter » et « Tout arrêter » sont séparés : aucun ne couvre l'autre. » | déjà fait, preuve : `P20HelpLabelsTest`, méthodes `theLivesStopsAreApart…`, vertes d'emblée |
| S-15-2 | « Texte à 200 %, téléphone debout : le panneau du défi s'affiche. » | tenté |
| N-padlive-2 | « Je baisse le tempo pendant un essai du défi : la ligne « Joué à … BPM » reste tant que le défi joue à son tempo. » | tenté |
| V2-207 | « J'affiche les légendes du Live : chacune est au-dessus de son bouton, sans rien couvrir. » | partiel, comme V2-171 |
| V2-353 | « Je touche « ? » : chaque étiquette est à côté du bouton qu'elle nomme. » | partiel, comme V2-171 |
| V1-190 | « Un pad a un nom sur deux lignes : « 4 mesures » se lit en entier dessous. » | déjà fait, preuve : `C18t50PadLiveScreenTest#theFourBarsOfTheRiserAreWhole` |
| V2-274 | « Je lis « Tout couper » en entier en japonais » | déjà fait, preuve : `P20FullPadsTest#cutEverythingIsWhole` et `#cutEverythingIsWholeInLargeLetters`, 15 langues, vertes d'emblée |
| V2-270 | « Je lis la durée entière de la boucle sur chaque pad. » | tenté (coupée à 130 % : ce n'était pas encore fait) |
| V2-349 | « Je touche « ? » et aucune étiquette n'en cache une autre. » | déjà fait, preuve : `HelpLabelsTest#theStructuresLabelsDoNotOverlap` et `P20HelpLabelsTest`, vertes d'emblée |
| V1-238 | « Je lève le doigt de « Roulement » : son étiquette revient à l'état de repos. » | non pris : contraire à `docs/DECISIONS.md` du 2026-12-23, fermé au profit de C18-live-104 |

corrige: R-n12-padlive | gravité: mineur
corrige: C18-live-69 | gravité: mineur
corrige: V2-260 | gravité: mineur
corrige: V2-273 | gravité: mineur
corrige: V2-363 | gravité: mineur
corrige: V2-335 | gravité: mineur
corrige: V2-423 | gravité: mineur
corrige: S-15-2 | gravité: mineur
corrige: N-padlive-2 | gravité: mineur
corrige: V2-270 | gravité: mineur

## Chemins
chemin: Pad Live, « annuler » après un aller-retour | test: P20TakeBackTest#leftWhileTheLoopGoesToItsPadUndoStillAsks
chemin: Pad Live rouvert, messages | test: P20TakeBackTest#aMessageSeenBeforeLeavingIsNotSaidAgainOnTheWayBack
chemin: Pad Live, défi raté, tempo | test: P20ChallengePanelTest#theTempoIsSetFromAMissedResult
chemin: Pad Live, défi en cours, tempo | test: P20ChallengePanelTest#theReasonStaysWhileTheTryPlaysAtItsOwnTempo
chemin: Pad Live, défi, texte à 200 % | test: P20ChallengePanelTest#thePanelIsSeenAt200OnASmallPhone
chemin: Pad Live, « Gros pads », pad vide | test: P20BigPadsEmptyTest#anEmptyBigPadOpensTheChoiceOfASound
chemin: Live, pads plein écran, « Pads − 8 + » | test: P20FullPadsTest#theLastRowInUseSaysWhyThereCannotBeFewerPads
chemin: Live, pads plein écran, appui long | test: P20FullPadsTest#aHitStillWaitingIsTakenBackWhenItsSettingsOpen
chemin: Live, pads plein écran, feuille d'un pad | test: P20FullPadsTest#theChoosersButtonsKeepTheirWords
chemin: Mix simple, « Y aller » du tuto | test: P20MixFaderTest#simple
chemin: Écrans avec « ? », étiquettes | test: P20HelpLabelsTest#live

## Rouge puis vert
- `fab2683897` rouge: the fader ringed by « Y aller » whole over the tutorial (V2-423)
- `4d491be16c` vert: the fader ringed by « Y aller » whole over the tutorial (V2-423)
- `e8d4151d21` rouge: « annuler » still asks when Pad Live was left while the loop went to its pad (R-n12-padlive)
- `00b2fa1834` vert: « annuler » still asks when Pad Live was left while the loop went to its pad (R-n12-padlive)
- `ff6dcd97d9` rouge: a word already read is not said again when Pad Live opens later (V2-260)
- `b9e5621f21` vert: a word already read is not said again when Pad Live opens later (V2-260)
- `dd4f7d2a79` rouge: the challenge's tempo set from a missed result, its line kept during a try (V2-273, N-padlive-2)
- `5817a92aee` vert: the challenge's tempo set from a missed result, its line kept during a try (V2-273, N-padlive-2)
- `9aeee8cacc` rouge: an empty big pad opens the choice of a sound (V2-363)
- `4c1a4a482b` vert: an empty big pad opens the choice of a sound (V2-363)
- `bddef18b2f` rouge: the full screen's pads say why they cannot be fewer, take a waiting hit back, write their length whole (V2-335, V1-140, V2-270)
- `d5960ed245` vert: the full screen's pads say why they cannot be fewer, take a waiting hit back, write their length whole (V2-335, V1-140, V2-270)
- `c56f6d35b0` rouge: a try played too fast is said so, a bounce of the finger in it or not (C18-live-69)
- `e8c69d9dc8` vert: a try played too fast is said so, a bounce of the finger in it or not (C18-live-69)
- `c1464b9436` tests: the take kept, the « ? » labels and the Live's stops, already right (R-T1801-prise, V2-171, V2-207, V2-353, V2-349, V2-263)
- `725d2df140` rouge: the challenge's panel seen at a 200 % text, phone upright (S-15-2)
- `73353d0b0e` vert: the challenge's panel seen at a 200 % text, phone upright (S-15-2)
- `d5afab0dbe` rouge: the stars of a missed result not pushed down by its tempo, the challenge's title whole at 200 % (V2-273, S-15-2)
- `f7e8a7b877` vert: the stars of a missed result not pushed down by its tempo, the challenge's title whole at 200 % (V2-273, S-15-2)
- `04b7789204` rouge: the full screen's pads keep a whole line of their name, their sheet's buttons their words
- `762370d9ef` vert: the full screen's pads keep a whole line of their name, their sheet's buttons their words
- `2309b347a7` docs: red seen for the 10 greens of P-20, and its decisions
- `50b87912e8` rouge: what the fresh reading of P-20 found (C18-live-69, R-n12-padlive, V2-260, V2-335, N-padlive-2)
- `997dc4b268` vert: what the fresh reading of P-20 found (C18-live-69, R-n12-padlive, V2-260, V2-335, N-padlive-2)
- `94f38105d2` docs: red seen for what the fresh reading of P-20 found, its decisions
- `7a2a224191` rouge: a squeezed roll is still said too fast, a try says its own tempo when the range does not explain it (C18-live-69, N-padlive-2)
- `bba7d9fad6` vert: a squeezed roll is still said too fast, a try says its own tempo when the range does not explain it (C18-live-69, N-padlive-2)
- `f0cf3ab1bf` rouge: the try's own tempo is read whole in Arabic (N-padlive-2)
- `31de061ca4` vert: the try's own tempo is read whole in Arabic (N-padlive-2)
- `40ec3fb795` docs: red seen for the last two greens of P-20
- `fa3ab42cb5` rouge: an uneven squeezed roll is said too fast, a bounce taken for a hit is not (C18-live-69)
- `d502a3c92a` vert: an uneven squeezed roll is said too fast, a bounce taken for a hit is not (C18-live-69)
- `32a183c77d` docs: red seen for the last green of P-20
- `af12266f10` rouge: a whole try a little fast at 120 BPM has no bounce in it (C18-live-69)
- `a7b56b62ae` vert: a whole try a little fast at 120 BPM has no bounce in it (C18-live-69)
- `8da7183f95` docs: red seen for the last green of P-20 (a whole try a little fast)
- `c1e9fc7042` rouge: a whole roll a quarter too short is said too fast (C18-live-69)
- `35e7f1a240` vert: a whole roll a quarter too short is said too fast (C18-live-69)
- `bbf1fe8181` docs: red seen for the last green of P-20 (a roll a quarter too short)

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert (16), chacun rejoué sur son parent, la classe entière du test.

## Trouvés en route, réparés aussi
- **Régression de ce lot, réparée** : « − ♩ + » sur un résultat raté poussait les étoiles sous la barre (`HumanPadLivePersonasTest#leo8PlaysBackTheRhythmAndThrowsAParty`, vert sur la base, rouge après `5817a92aee`, vert depuis `f7e8a7b877`).
- 16 pads sur un petit téléphone : le nom d'un pad était tranché en deux au-dessus de sa durée, dès la taille normale.
- Feuille « Pad A3 du Live » : « Régler » et « Garder » n'étaient qu'une icône, sans mot.

- Les trouvailles des relectures neuves (défi, « annuler », carte du Live) : `p-20-relecture.md`.

## Points laissés, avec la ligne voulue
- **V1-140** (`ui/AppRootLivePadsPage.kt` l. 34, `ui/AppRootLivePage.kt` l. 53, `ui/AppRootTabMorceau.kt` l. 174, interdits au lot) : ajouter `cut = rhythmVm::cutLive,` dans chaque `LivePadsActions(...)`. Le reste est prêt et testé (`P20FullPadsTest#aHitHeldForItsSettingsIsSilencedWhenThePageCan`). Le début du coup s'entend quand même : jouer dès le doigt posé est voulu.
- **V2-171, V2-207, V2-353** : pour ne couvrir aucun coin de voisin, il faudrait éloigner l'étiquette de son bouton, contre T12-75 (`docs/decisions/rep-aide.md`, 2026-12-22). Un autre placement a été essayé, sans gain, et retiré.

## À savoir
- C18-live-69, reste d'un choix de seuil (0,80, par simulation) : si seule la fin d'un roulement est serrée, ou si tout le roulement est serré de 20 % environ ou moins, l'essai ressemble à un rebond et l'appli se tait, alors qu'avant le lot elle disait souvent « trop vite ». En échange, un rebond n'est presque plus dit « trop vite » (un seul pad, niveaux 5 et 6, main à 10 ms, simulé : 38 % des cas avant, 2 % maintenant).
- Ligne arabe « cet essai garde son tempo » : raccourcie pour tenir en entier ; les 15 langues sont mesurées à 100 % et 200 %.
- V2-260 : la prise gardée est toujours reproposée à la réouverture (voulu, V2-003).
- V2-363 : aucun « + » n'est dessiné sur un pad vide de « Gros pads » ; il répond au toucher.
- S-15-2 : à 200 %, les pads de Pad Live descendent un peu pour laisser le défi visible ; ils gardent 48 dp au moins.

## Ancien test changé
Aucun : seuls des tests `P20*` neufs sont ajoutés.

## Vérifications de fin
Toutes sur `35e7f1a240` (dernier code) :
- `:project-model:test` entier : vert.
- Grand tour des tests de l'appli autour des fichiers touchés (`P20*` et anciens tests) : 1 928 tests, dont 418 sautés d'eux-mêmes (aucun par ce lot), 2 rouges, tous deux déjà rouges sur la base (ci-dessous).
- `scripts/bench/garde-transverse.sh` : VERT (48 classes).
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés connus.

## Ce qui n'est pas vert
- `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` : rouge aussi sur la base `731fa005c2`, rejoué là-bas ; absent de la liste des rouges connus. Non touché.
- `RepPadliveCoucheTest#aLargeTextCutsNothingNewOnAnotherScreen` : rouge connu de la base (« Acid 303 » en arabe). Non touché.
- Les 4 points partiels et V1-238, non pris.
- Rien n'a été essayé sur un vrai téléphone : « tenté », jusqu'au constat d'un testeur neuf.
