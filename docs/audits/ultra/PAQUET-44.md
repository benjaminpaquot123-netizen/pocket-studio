# Paquet 44 (réparations) : EN COURS, pré-vol pas encore vert

Branche `eq/paquet-44`, partie de l'intégration après le paquet 41. Elle porte maintenant l'intégration `7e0296c61`, donc le paquet 42. Le paquet 43 et REP-CI-42 n'y sont pas encore.

## Lots entrés, dans l'ordre, tous par le portail (`PS_JUGE_BOOST=1`)

| Lot | Sha du lot | Commit de fusion | Traces |
|---|---|---|---|
| REP-RVM | `90fd0841608759b9052db6347134a5342b962a57` | `1f9c87b917670145a547fb9a2e52f5bccefaba6d` | `7fe5eda63`, `portail/2026-12-22-rep-rvm` |
| REP-PADLIVE (première version) | `1afc96a0b2bdf75516228e2a5d036ac84e2c5774` | `08135d02012a434ebb5752a0d8503c4703de6ad4` | `77b56eea7`, `portail/2026-12-22-rep-padlive` |
| REP-ECOUTE | `fb8b254383d7a0b1d736c1de53733ac6431d4dc1` | `342224c2cad561e6ac86c78433dc4e9f624ec260` | `835ee74f0`, `portail/2026-12-22-rep-ecoute` |
| REP-PADLIVE (réparée) | `50591ca083b55ecc32a741aa6eed8c1b0423bf06` | `56ffc8ae20c28c1f58f9dfdea76b370ae7279ee8` | `548f7ddf9`, `portail/2026-12-22-rep-padlive-2` |

Shas vérifiés sur le dépôt distant. **Aucune fusion de lot à la main.** À chaque passe : self-test vert, 13 rejeux tenus sur 13, tests des lots verts.

- REP-ECOUTE : une première version (`90ba268c`) rendait `test_live_bench_report.py` rouge au portail ; réparée par son équipe avant l'entrée.
- REP-PADLIVE : le premier pré-vol (`de924bb28`) était rouge sur `HumanPadLivePersonasTest#karimDjLaunchesRowsHoldsTheFilterAndLooksForTheShare`. Prouvé venu du lot : rouge avec PADLIVE seul, vert avec RVM seul et sur l'intégration. Réparé par son équipe ; vert ici.

## Fusions de l'intégration

- `de924bb28`, `80ce45b1d` (paquet 42) et `8ac1c013e` (docs, `CLAUDE.md`, `garde-classes.txt`). Un seul conflit, `docs/audits/registre-echecs.tsv` dans `80ce45b1d` : les lignes des deux côtés sont gardées.
- Avant `80ce45b1d`, `pre-vol.sh` recalait PADLIVE parce que la branche portait le paquet 42, absent d'ici. Après : PRÊT, sans dérogation.

`purge-orphans.py` : 0 ligne à retirer. Ajoutées à `garde-classes.txt`, à la demande du chef : `PadLiveTouchCountTest`, `PadLive1PartyTakeTest`, `HelpCoverageTest` (`HumanPadLivePersonasTest` y était déjà).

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

## À faire, dans l'ordre

1. Fusionner `eq/paquet-43` une fois corrigé (il doit contenir `82f8a85c0` et REP-CI-42), ou le sha envoyé par le chef.
2. `purge-orphans.py`, puis le pré-vol complet et `host-tests.sh` sur la tête fusionnée.
3. La CI complète.

## Ce qui n'est pas vert, ce qui reste

- **Pré-vol final** et **CI complète** : pas joués.
- **Siège de contrôle du tuto** : pas joué (mode boost). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Juge** : 473 → 903 écarts à l'entrée de REP-RVM, puis 903 avec la première PADLIVE ; à l'entrée de PADLIVE réparée, 911, contre 1 449 à la trace de REP-GUIDE. Dit, non refusé (boost). La hausse de 473 à 903 n'est pas expliquée ici.
