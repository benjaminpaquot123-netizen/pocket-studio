# Paquet 41 (P1 des réparations) : pré-vol vert, CI complète à suivre

Branche `eq/paquet-41`, partie de l'intégration `6707700b`. Tête jouée au pré-vol : `3d504372`. Ajouté ensuite : l'intégration `6db0b60ed` (4 commits, `docs/` seulement) et ce rapport.

## Lots entrés, dans l'ordre

| Lot | Sha du lot | Commit de fusion |
|---|---|---|
| REP-TEXTES-0 | `724e39868` | `182b83f461f45820077725fe6eaf55f8f2bead79` |
| REP-T17-TEXTES-0 | `9ab63eed9` | `53aad73c47334735344dc3a5c8bd2bd945b5c523` |
| REP-PLANCHE | `e958204fa` | `3d504372cf7624b77ec83a734c175cef0441a26f` |

Aucun conflit, aucun raccord écrit à la main. `purge-orphans.py` : 0 texte retiré.

## Pré-vol du paquet (sur `3d504372`)

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | vert, 409 classes, 1 627 tests, 2 sautés |
| classes de `garde-classes.txt`, plus les 6 classes touchées par REP-PLANCHE et `AppTextsTest` | vert, 45 classes, 272 tests, 13 sautés |

Aucun saut n'a été ajouté par l'assemblage du paquet. Pas rejoué après la fusion de l'intégration : elle ne change que `docs/`.

## Pré-vol de fusion par lot (`pre-vol.sh`, `PS_JUGE_BOOST=1`) : trois RECALÉ, fusionnés quand même

- REP-TEXTES-0 : `StemBoardScreen.kt` est aussi dans REP-PLANCHE. Les deux lots sont dans ce paquet et le second est bâti sur le premier.
- REP-T17-TEXTES-0, rejoué après l'entrée de REP-TEXTES-0 : refuse encore, pour des fichiers « hors liste » qui sont ceux de REP-TEXTES-0. Faux refus : la branche a deux ancêtres communs avec la tête (`9453c95b` et `724e39868`) et `pre-vol.sh:257` (`git merge-base`) retient celui d'avant REP-TEXTES-0. Comparé à la tête, le lot n'apporte que ses `rep_t17_*`, `I18n.kt` et des docs. Défaut du banc, non réparé ici.
- REP-PLANCHE : `PROGRESS.md` et `EN-COURS.md` changés après la relecture (fusions de l'intégration, docs seulement), et fichiers « hors liste » venus de REP-TEXTES-0 qu'elle porte.

## Ce qui n'est pas vert, ce qui reste

- **Base** : la dernière CI de l'intégration (1228, `6f2db7e99`) est rouge sur `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` (ligne 272), instable déjà noté dans `INSTABLES.md`, confié à REP-TESTS. Il peut rougir la CI de ce paquet. `etendue.py preuve` n'a pas pu lire GitHub d'ici (404).
- **Siège de contrôle du tuto** : pas joué, reporté par le mode boost (`EN-COURS.md`, 2026-12-22 au 2026-12-23 23:59). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Garde d'intégration** : les trois fusions ci-dessus sont faites à la main. Après l'avance rapide, `garde-integration.sh` devrait les refuser à la poussée suivante (comme pour les paquets 39 et 40, CI 1215) tant que leurs trois sha complets ne sont pas dans ses `pardons`, avec une ligne dans `ERREURS-PASSEES.md` et une dans `DECISIONS.md`.
- Prévus dans P1 mais absents de ce paquet, selon la fiche : REP-T17-REPRISE et REP-BANC-SIEGES.
- REP-PLANCHE laisse hors de sa fiche : `settings/GuideDialog.kt:82` écrit « Sons › Batterie » sans regarder le mode ; le second appui sur « → Pad » n'a pas de test à lui (détail : `rep-planche-rapport.md`).
