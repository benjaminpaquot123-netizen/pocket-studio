# Paquet 44 (réparations) : entré ; REP-TESTS ajoutée ensuite, pré-vol VERT sur `53bd7beac`, à faire entrer

Branche `eq/paquet-44`, partie de l'intégration après le paquet 41. Elle porte l'intégration `7e0296c61` (paquet 42) et REP-CI-42. Elle passe **avant** le paquet 43 (chef, 10:39Z) : aucun de ses lots n'est ici.

## Lots entrés, dans l'ordre, tous par le portail (`PS_JUGE_BOOST=1`)

| Lot | Sha du lot | Commit de fusion | Traces |
|---|---|---|---|
| REP-RVM | `90fd0841608759b9052db6347134a5342b962a57` | `1f9c87b917670145a547fb9a2e52f5bccefaba6d` | `7fe5eda63`, `portail/2026-12-22-rep-rvm` |
| REP-PADLIVE (première version) | `1afc96a0b2bdf75516228e2a5d036ac84e2c5774` | `08135d02012a434ebb5752a0d8503c4703de6ad4` | `77b56eea7`, `portail/2026-12-22-rep-padlive` |
| REP-ECOUTE | `fb8b254383d7a0b1d736c1de53733ac6431d4dc1` | `342224c2cad561e6ac86c78433dc4e9f624ec260` | `835ee74f0`, `portail/2026-12-22-rep-ecoute` |
| REP-PADLIVE (réparée) | `50591ca083b55ecc32a741aa6eed8c1b0423bf06` | `56ffc8ae20c28c1f58f9dfdea76b370ae7279ee8` | `548f7ddf9`, `portail/2026-12-22-rep-padlive-2` |

Shas vérifiés sur le dépôt distant. Les lots du paquet sont tous passés par le portail ; seule REP-CI-42 est entrée à la main (plus bas). À chaque passe : self-test vert, 13 rejeux tenus sur 13, tests des lots verts.

- REP-ECOUTE : une première version (`90ba268c`) rendait `test_live_bench_report.py` rouge au portail ; réparée par son équipe avant l'entrée.
- REP-PADLIVE : le premier pré-vol (`de924bb28`) était rouge sur `HumanPadLivePersonasTest#karimDjLaunchesRowsHoldsTheFilterAndLooksForTheShare`. Prouvé venu du lot : rouge avec PADLIVE seul, vert avec RVM seul et sur l'intégration. Réparé par son équipe ; vert ici.

## Fusion à la main (pardon à écrire par le chef à l'entrée)

- REP-CI-42, `b3738bf816f8c62c9b86065db6cbb69e48552847` → `04c184fdc19adca9e814bfee4e80b122a8f58841`, demandée par le chef, sans conflit. Elle répare les 18 rouges hérités du paquet 42 (`GuideNav.kt`, `Coquille2SeatTest.kt`). Elle n'a donc pas passé le portail dans ce paquet.

## Fusions de l'intégration

- `de924bb28`, `80ce45b1d` (paquet 42) et `8ac1c013e` (docs, `CLAUDE.md`, `garde-classes.txt`). Un seul conflit, `docs/audits/registre-echecs.tsv` dans `80ce45b1d` : les lignes des deux côtés sont gardées.
- Avant `80ce45b1d`, `pre-vol.sh` recalait PADLIVE parce que la branche portait le paquet 42, absent d'ici. Après : PRÊT, sans dérogation.

`purge-orphans.py` : 0 ligne à retirer. Ajoutées à `garde-classes.txt`, à la demande du chef : `PadLiveTouchCountTest`, `PadLive1PartyTakeTest`, `HelpCoverageTest` (`HumanPadLivePersonasTest` y était déjà).

- `c8bdd3130734edd9f592e4fb7918637b76caab28` : `eq/paquet-42` à `949806ace2ee4edb4a0366dc50394d66d2311e90` (REP-CI-42 et REP-BANC-RELAIS, passées par le portail de ce paquet, et l'intégration `e6cb39f6d`). Le paquet 44 entre **avec** le 42 corrigé (chef, 11:53Z). Même conflit de `registre-echecs.tsv`, les deux côtés gardés. Hors `docs/`, elle n'apporte que `scripts/bench/lots-ouverts.sh` et son test : `controles-rapides.sh` et `test_lots_ouverts.sh` rejoués dessus, verts ; le reste du pré-vol vaut depuis `04c184fdc`.

## Pré-vol sur `04c184fdc` (avec REP-CI-42) : VERT

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert |
| `:project-model:test` en entier | vert, rendu par le cache de Gradle : aucune entrée n'a changé depuis le passage réel sur `be00dae1b` (1 630 tests) |
| Dossier synth, `garde-classes.txt`, classes des lots | vert, 127 classes, 569 tests, 0 rouge, 17 sautés ; les 18 anciens rouges ont tourné et sont verts |
| `./scripts/host-tests.sh` | vert, 477 contrôles, 0 échec |

L'étape de l'appli a tourné deux fois : la première a été coupée (rc 124) par `gradle-file.sh`, qui arrête un Gradle sans aucune ligne pendant 20 min. Ce n'était pas un gel (les résultats s'écrivaient encore) : sans rouge à afficher, Gradle reste muet, et ce lot de classes dure 26 min. Rejouée en entier avec `PS_STALL_MIN=75`. À prévoir pour les prochains paquets.

## Pré-vol provisoire, sur `be00dae1b` : ROUGE, seulement par des rouges connus

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | 1 rouge, `test_pre_vol.sh` ; vert rejoué seul (voir plus bas) |
| `scripts/bench/garde-transverse.sh` | vert |
| `:project-model:test` en entier | vert, 410 classes, 1 630 tests, 2 sautés |
| Dossier synth, `garde-classes.txt`, classes des lots | 18 rouges, 127 classes, 569 tests, 17 sautés |
| `./scripts/host-tests.sh` | vert sur `de924bb28` (477 contrôles) ; rien n'a changé sous `engine/` depuis |

Les 18 rouges sont ceux hérités du paquet 42 et confiés à REP-CI-42 : 17 `TutoJourneyPart1/2/3Test#theWholeCourse` (« coupé en haut, sous l'en-tête ») et `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` (« the export is not running »). Aucun autre.

## Instable vu ici (pour `INSTABLES.md`)

`scripts/bench/test_pre_vol.sh`, cas « a branch already in the integration is said, git stays quiet » : rouge une fois, pendant que Gradle tournait à côté, vert rejoué seul. La sortie du passage rouge contient pourtant la phrase cherchée. Piste non prouvée : `printf | grep -q` sous `set -o pipefail` (lignes 6 et 132) ; un essai de 2 000 tours ne l'a pas reproduit. REP-BANC-RELAIS a vu un rouge inexpliqué du même fichier, sur un autre cas (G4).

## CI complète (paquets 41, 42 et 44) : ROUGE, un seul test

Run 51054405548 (CI 1231), sur l'intégration `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160`. Rouge au premier essai et à la seule relance : `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` (`HumanLucasBugsTest.kt:272`), lot 9/9 (2 826 tests, 1 rouge à chaque essai). « Build, unit tests, screenshots » n'est rouge que par lui ; « Publish APK » est sauté. Les 20 autres travaux sont verts. Aucun test n'est passé de rouge à vert à la relance.

- **Aucun lot des paquets 42 et 44 en cause** : même rouge, même ligne, dans la CI 1228 (`6f2db7e99`), avant eux.
- **Ce qui est rouge** : le test, pas le message de l'appli. Il compte « Boom bap » sur tout l'écran et en veut un ; le message ne le dit qu'une fois, le second est le nom du morceau dans la barre du haut. L'attente trop courte notée dans `INSTABLES.md` n'explique pas ce rouge : le message était bien affiché.
- **Réparation déjà faite, jamais entrée** : `eq/rep-tests` (`f1ef782818474e0d9659f290c225cddeb56b430e`, finie et relue) ne lit plus que la ligne du message. Rejoué ici, le test seul : version de l'intégration 3 rouges sur 3, version de REP-TESTS 3 verts sur 3.
- Il était pourtant vert dans le pré-vol (il est dans `garde-classes.txt`) : il dépend du moment où le morceau est enregistré.

## Suite : REP-TESTS seule (demande du chef, 13:07Z)

`eq/rep-tests` `f1ef782818474e0d9659f290c225cddeb56b430e` : elle répare le seul test rouge de la CI 1231. Aucune fusion de lot à la main, aucun conflit. Hors `docs/`, elle ne change que des tests (4 fichiers d'émulateur, 5 classes de l'appli).

- Base : `e42129705f14da41abe34e0bec574b9b3117fbbd` (intégration `6aed87ca8`, textes seuls).
- Portail (`porte-paquet.sh --limite 120`, `PS_JUGE_BOOST=1`) : fusion `5f27c2c54`, traces `e9f39b8bc7c9b686cad430da02c81edbf1d882f7` (`portail/2026-12-22-rep-tests`). Self-test vert, 13 rejeux tenus sur 13, tests du lot verts. Juge : 919 écarts (1 453 à la trace de REP-BANC-RELAIS).
- Pendant la porte, le paquet 45 est entré, avec du code. L'intégration `f87a7c9da` est donc refusionnée après la porte : `53bd7beac66200d3ec5a5425ba2afbef46fc7081`, sans conflit. Le pré-vol a été joué en entier avant et après ; seul le second compte pour l'entrée.

| Étape | Avant (`e9f39b8bc`) | Tête à faire entrer (`53bd7beac`) |
|---|---|---|
| `controles-rapides.sh` | vert | vert |
| `garde-transverse.sh` | vert, 551 tests | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | vert, rendu par le cache | vert, passage réel, 1 642 tests, 2 sautés |
| Dossier synth, `garde-classes.txt`, classes des lots | vert, 115 classes, 525 tests, 17 sautés | vert, 123 classes, 562 tests, 19 sautés |

`HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` a tourné et est vert dans les deux.

Durées (`PS_STALL_MIN=75`) : porte 97 min (13:07 à 14:44Z) ; premier pré-vol 40 min (14:44 à 15:24Z) ; second environ 45 min (15:24 à 16:10Z), dont garde transverse 14, project-model 7, classes de l'appli environ 25.

## Ce qui n'est pas vert, ce qui reste

- **CI complète** : pas encore jouée avec REP-TESTS. Un rouge y est attendu : `Tour11SAcidHeaderTest` (paquet 45, déjà rouge dans la CI 1233), réparé par `eq/rep-acid-coreen`, qui n'est pas ici.
- **Quatre tests d'émulateur de REP-TESTS** : ils ne tournent que dans la CI, donc pas constatés ici.
- **Siège de contrôle du tuto** : pas joué (mode boost). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Juge** : 473 → 903 écarts à l'entrée de REP-RVM, puis 903 avec la première PADLIVE ; à l'entrée de PADLIVE réparée, 911, contre 1 449 à la trace de REP-GUIDE. Dit, non refusé (boost). La hausse de 473 à 903 n'est pas expliquée ici.
