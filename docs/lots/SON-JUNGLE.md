# Lot SON-JUNGLE : la Jungle, des percussions nettes (J1, J2)

Retour de Benjamin (2026-12-05) : « Jungle, on n'est pas loin de la salade de percu ». Mesures faites par l'écoute en direct (`scripts/live-bench.sh` puis `ps_live`, 150 s, avec les packs installés), jamais par l'export seul.

## La cause

En direct, la Jungle écrivait 2,4 kicks par seconde mais on en entendait 6 à 9 coups dans le grave :
- chaque kick sonnait deux fois : un deuxième coup grave tombait un pas après le premier. Il venait du kick de la boîte à rythmes doublé sous le kick du pack, et ce kick du pack avait lui-même deux bosses ;
- la caisse avait du corps sous 150 Hz : elle tapait dans la zone du kick ;
- une cascade de petites caisses écrites s'ajoutait aux deux caisses fantômes par mesure que l'humaniseur pose déjà ;
- la boucle de break à −12 dB jouait ses propres kicks entre les nôtres.

## Ce qui change (bloc « jungle » de `scripts/packs/recipes/bass.json`)

| Quoi | Avant | Après |
|---|---|---|
| Kick | kick du pack + kick de la boîte dessous | un seul kick du pack, une seule bosse, sans couche |
| Caisse, ligne | 3 caisses douces écrites (`o`) | aucune (backbeats, roulement et contretemps gardés) |
| Caisse, égaliseur | aucun | coupe-bas vers 150 Hz (PARAM_EQ) avant sa réverbe |
| Boucle de break | −12 dB | −20 dB |
| Saturation, pompe, réverbe | inchangées | inchangées |

## Mesures avant → après (direct, 150 s)

| Mesure | Avant | Après |
|---|---|---|
| Intro, batterie seule : coups graves / s | 5,95 | 2,80 (= les kicks écrits, pas pour pas) |
| Intro : montée de la caisse (netteté) | 3,61 | 7,89 |
| Intro : montée du kick | 1,88 | 3,94 |
| Drop, batterie : coups graves / s | 7,58 | 4,36 |
| Punch mix / téléphone / téléphone 400 Hz | 1,35 / 1,49 / 1,22 | 2,38 / 3,82 / 3,89 |
| Basse au téléphone (300 / 200 Hz) | −13,5 / −10,4 | −12,6 / −9,7 |
| Alertes du banc | 0 | 0 |

## Variantes comparées au banc

| Variante | Punch mix / tél / tél400 | Verdict |
|---|---|---|
| A : moins de caisses douces, coupe-bas caisse, boucle −20 | 1,48 / 1,82 / 1,80 | mieux, kick encore doublé |
| B : A sans saturation | 1,40 / 1,73 / 1,72 | moins bien |
| C : caisse d'origine, coupe-bas, boucle −24 | 1,47 / 2,01 / 1,95 | break trop loin |
| D : A + autre kick, couche gardée | 0,37 / 0,73 / 0,64 | kick écrasé |
| E : A + kick choisi, couche gardée | 1,36 / 4,13 / 4,12 | encore doublé (3,95 coups/s) |
| **F : A + kick choisi, sans couche** | **2,38 / 3,82 / 3,89** | **gardée** |

J2 : ça reste de la Jungle (break rapide, roulement, sub, boucle de break toujours là) ; le punch monte partout.

## Vérifications

- `JungleClearDrumsTest` : rouge sur la base, vert après.
- `./gradlew :project-model:test` (dont `StyleRecipesUpToDateTest`) vert.
- Banc d'écoute en direct : 0 alerte sur la Jungle.
- `./scripts/host-tests.sh` vert.

## Relecture neuve

Sous-agent neuf, sur les commits du lot : seul le bloc « jungle » change (JSON valide, PARAM_EQ de la même forme que les autres styles, Kotlin régénéré conforme) ; le test vérifie de vraies choses et échouait sur l'ancienne recette ; aucun nom de pack ni de vendeur dans ce rapport ; les autres tests qui touchent la Jungle tiennent.

Un point hors de mes fichiers, laissé au chef : la liste des sons par défaut dans `app/build.gradle.kts` (ligne 263) nomme encore le kick `kick_03` de la Jungle. Il faut y mettre `jungle/kick_20.flac 030208a045b910245c4ea82251a5081eff3985493eeddc8c4ccbf4e136d212a0`, sinon `SonReelTest` rougit avec les vrais packs, et un téléphone qui n'a que les sons par défaut retombe sur le premier kick du pack.
