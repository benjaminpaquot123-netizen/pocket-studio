relu : b76a7611

# Relecture neuve : lot TUTO-9-V37 (`git diff b40665c46..b76a7611`)

## Le changement de `markDone` (`app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt:389-390`)

- La nouvelle condition `(id == cardId && id == SHARE_READY) ? it.done : it.settled` ne joue que pour la carte `share.ready` appelée elle-même. Les cartes compagnes (`start.ready`, `share.remix`) et tout autre `cardId` gardent `it.settled` : rien ne change pour elles (une compagne SKIPPED reste SKIPPED, une compagne LATER reste LATER).
- Carte `share.ready` déjà DONE ou DONE_ELSEWHERE : `it.done` est vrai, la carte n'est pas réécrite : sa date et son option restent les premières (`GuideState.withStatus` n'est pas appelé).
- Carte `share.ready` LATER : elle était déjà cochée avant le lot (LATER n'est pas `settled`, et la clause LATER ne vise que `id != cardId`). Comportement inchangé.
- Appelants : `ShareSongUi.kt:74` et `RhythmViewModel.kt:11813` (`TutoChecks.SHARED_CARD` = `"share.ready"`) ; tous deux sont des partages réels, le changement y est voulu. `AppRoot.kt:2546` (`READY`) et `TutoController.kt:413` ne passent pas par la nouvelle branche.
- Verdict sur le code : correct, aucune carte suivante ni autre carte n'est recochée à tort.

## Constats

1. **moyen** : `T16ShareReadySkippedTest#aCardAlreadyDoneKeepsItsFirstTick` (`app/src/test/java/com/pocketstudio/app/guide/T16ShareReadySkippedTest.kt:58-66`) ne vérifie que le statut DONE, qui était déjà DONE avant l'appel : il passerait même si `markDone` réécrivait la date (1L) ou l'option. La phrase « une carte déjà cochée garde sa première date » (`docs/decisions/tour-9-tuto9-v37.md`) n'est donc pas prouvée par le test ; il faudrait aussi affirmer `cards["share.ready"].at == 1L` et l'option `"keep"`.
2. **mineur** : `docs/decisions/tour-9-tuto9-v37.md`, 1re ligne : « seule une carte « Plus tard » (LATER) reste à part » est inexact pour `share.ready` elle-même : une `share.ready` LATER est cochée par le partage (comportement d'avant, inchangé). La règle LATER ne vaut que pour les compagnes. Même imprécision dans le commentaire `GuideViewModel.kt:388`.
3. **mineur** : aucun test ne fige que les compagnes SKIPPED/LATER (`start.ready`, `share.remix`) ne bougent pas au partage d'une `share.ready` SKIPPED ; le code est juste, mais rien ne protège ce bord.
4. **mineur** : `T16ShareReadySkippedTest.await` attend jusqu'à 60 s d'horloge murale avec `Thread.sleep` : pas instable, mais lent en cas d'échec.

## Hygiène des tests

- `TutoTestHooks.kitOffer` est remis à `true` dans `@After` dans les trois classes tuto qui le mettent à `false` (`T16DubstepCurveAbovePanelTest.kt:46-49`, `T16MelodyDottedOnTabletTest.kt:41-43`, `T16MelodyStripInViewTest.kt:43-45`, avec `TutoHints.reset()` pour la dernière). La langue passe par `h.start(lang = …)` et `h.finish()` ferme le harnais. Pas de fuite d'état global vue.
- Le test du défaut 4 affirme bien la phrase d'acceptation (SKIPPED avant, DONE après le partage), avec un rouge 67ba828a avant le vert 57f8d87d.

## Honnêteté du rapport (`docs/audits/ultra/tour-9-tuto9-v37-rapport.md`)

- Défaut 4 noté « corrigé (tenté) » : conforme à la méthode (pas de testeur neuf).
- T16-05 et T16-07 : les parties « Je le fais » (F033) et « s'enlève d'un toucher » (`PianoRoll.kt` hors liste) sont bien dites « bloqué », pas « corrigé ». Le faux rouge 9c430c46 est avoué et le diff final ne garde aucun changement dans `Console.kt` ni `SimpleMix.kt`. Rapport honnête.

Verdict : 0 bloquant, 0 grave
