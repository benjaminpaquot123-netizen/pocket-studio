# Paquet 46 (réparations) : EN COURS, pré-vol pas encore vert

Branche `eq/paquet-46`. Écrit au fil de l'eau : ce qui est « à faire » n'est pas fait.

## Lots entrés, dans l'ordre, tous par le portail (`PS_JUGE_BOOST=1`)

| Lot | Sha du lot | Commit de fusion | Traces | Fini → fusionné |
|---|---|---|---|---|
| REP-MORCEAU | `4a6d619ba77f39a448a7617856afc69bb650f953` | `dfc142e2b73ca7a6fb8d9e0ca518da087216acff` | `9dbbc35ce`, `portail/2026-12-22-rep-morceau` | 04:10Z → 04:25Z |
| REP-ROBOT | `32e3d8b2535d89bf2bfc07109516a1e1c4c50729` | `a6c96ef5dd2731b3057a0c5029fde953ae0bc1f8` | `7abf1f410`, `portail/2026-12-22-rep-robot` | 03:35Z → 05:34Z |
| REP-TESTS | `f1ef782818474e0d9659f290c225cddeb56b430e` | `e97e6d841b42b12fcfcbd6376d0e8a5eabf7ff43` | `edd197260`, `portail/2026-12-22-rep-tests` | 04:21Z → 07:04Z |

« Fini » : date du dernier commit du lot. « Fusionné » : date du commit de fusion ; la fin du portail vient après. **Aucune fusion de lot à la main.**

Juge : 34 écarts à l'entrée de REP-MORCEAU, 17 avec REP-ROBOT, 21 avec REP-TESTS (« vert sans rouge du même test avant lui », dont `8e2eb7b69`, `070849ca6`, `1e9201e4a`). Dit, non refusé (boost).

## Fusions à la main

- `3e5b70a22119d912e33a54c633715d7b2a46345a`, « Merge package 43 (eq/paquet-43 87921097b) into package 46 ». Raison : la fiche demande le paquet complet le plus haut ; le 43 a ses trois lots et contient le 42 (`cd508f7c5`). Le 44 était écarté (pré-vol rouge), le 45 incomplet. **Elle apporte du code hors portail : à pardonner par le chef**, avec ce sha complet, dans `ERREURS-PASSEES.md` et `DECISIONS.md`. Un conflit, `docs/audits/registre-echecs.tsv` : les deux côtés gardés, aucune ligne perdue.
- `d4eeb6148496d039be9452ca45ea0cea7eb4edf9`, « Merge the integration of the moment into package 46 (texts only) ». Intégration `80db2c530`, 13 fichiers `.md` seulement.

Le paquet 46 entre donc **après le 43**.

## Textes orphelins

`purge-orphans.py` : 0 ligne retirée. Aucun recensement ni compte ajusté.

## Premier pré-vol, sur `d4eeb6148` (08:13Z à 09:35Z) : ROUGE

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | 1 rouge, 410 classes, 1 630 tests, 2 sautés |
| `garde-classes.txt`, classes des trois lots et `RemixParcoursTelephoneReferenceTest` (`PS_STALL_MIN=100`) | 1 rouge, 70 classes, 428 tests, 13 sautés |

Vérifié dans les résultats : chacun des 38 filtres de `garde-classes.txt` (liste de `d4eeb6148`) a fait tourner au moins une classe, et chaque classe de test JVM touchée par les trois lots a tourné. Les 13 sautés de l'appli sont tous `drive`, le point d'entrée des sièges.

**Aucun rouge attribué aux trois lots de ce paquet.** Les deux arrivent avec le paquet 43 :

| Test | Message | D'où il vient | Correction |
|---|---|---|---|
| `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi` | « म्यूट » dans `rep_coupe` | REP-COUPE (`PAQUET-43.md`) | `eq/rep-coupe` `82f8a85c0` |
| `AccessibilityScanTest#screenFits[mixer_export]` | « Annuler » 355 x 14 dp | REP-MIX (`PAQUET-43.md`) | `eq/rep-mix` `930b9d02f` |

L'attribution est celle mesurée par PAQUET-43 (même test, même message) ; elle n'a pas été rejouée ici.

**Pas joués dans ce pré-vol** : `TutoJourneyPart1Test`, `TutoJourneyPart2Test`, `TutoJourneyPart3Test` et `Coquille2SeatTest`, entrés dans `garde-classes.txt` après cette tête (18 rouges hérités du paquet 42, chez REP-CI-42), et `Tour10MotsTest` (rouge de REP-PARTAGE, vu par PAQUET-43).

## Fusion d'essai, jamais poussée : VERTE

`7a7505209` plus `eq/rep-ci-42` `13c99d7f3`, `eq/rep-mix` `6c16760cf`, `eq/rep-partage` `be9db085f` et `eq/rep-coupe` `82f8a85c0`, sans conflit. Les trois lots de ce paquet passent avec les corrections attendues :

- `:project-model:test` en entier : 0 rouge, 410 classes, 1 630 tests, 2 sautés.
- `TutoJourneyPart1/2/3Test`, `Coquille2SeatTest`, `AccessibilityScanTest`, `Tour10MotsTest`, `RepMix*`, `RepPartage*`, `RepCoupe*` : 0 rouge, 16 classes, 170 tests, 1 sauté.

Cet essai ne remplace pas le pré-vol entier, dû sur la vraie tête.

## À faire, dans l'ordre

1. Attendre que `eq/paquet-43` porte REP-CI-42 et les suites de REP-MIX, REP-PARTAGE et REP-COUPE, puis le fusionner ici, avec l'intégration du moment.
2. `purge-orphans.py`, puis un pré-vol complet sur la tête fusionnée, avec les quatre classes ajoutées à la garde et `Tour10MotsTest`.
3. La CI complète.

## Ce qui n'est pas vert, ce qui reste

- **Pré-vol** rouge (deux rouges hérités), **CI complète** pas jouée.
- **Siège de contrôle du tuto** : pas joué (mode boost). Il reste dû à la vérification de fin.
- REP-MORCEAU : contraste de « ×2 » et « OK » non mesuré dans `PartSheet.kt` ; `notesPreview` (`SongTimeline.kt`) prend des ticks pour des pas, contourné dans `Scenes.kt` ; L-M1 sur écran large, vers 532 à 600 dp de haut.
- REP-ROBOT : `AppLog.previous` peut garder des noms de pistes et de packs écrits sans guillemets.
- REP-TESTS : INST-RecetteVraieAppliTest non reproduit ; INST-LiveSongRecorder non pris ; la même attente fixe reste vers la ligne 218 de `HumanLucasBugsTest`. Les quatre tests d'émulateur changés (`SmokeTest`, `JourneyTest`, `EnduranceTest`, `ClosingWhilePlayingTest`) n'ont jamais tourné sur un émulateur : à regarder d'abord dans la CI.
