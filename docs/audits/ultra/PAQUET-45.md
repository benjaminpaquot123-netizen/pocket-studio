# Paquet 45 (réparations) : pré-vol vert, entré, CI rouge

Branche `eq/paquet-45`. Elle porte l'intégration `060ca0dace`, donc les paquets 42 et 44 déjà entrés. Le paquet 43 n'y est pas.

## Lots entrés, dans l'ordre (`PS_JUGE_BOOST=1`)

| Lot | Sha du lot | Commit de fusion | Traces |
|---|---|---|---|
| REP-BANC-SCRIPTS | `f5bc8a84b97d171526d45a524142966e41d82a90` | `5a60bf4d6dcd313da891c0aa2329949c0a5420a9` | `portail/2026-12-22-rep-banc-scripts` |
| REP-TUTO-1 | `d665585e22234330af848aa5472320d779bdf7b7` | `59d984f317a18a66b11affe0ce220d6c4d1598f4` | `portail/2026-12-22-rep-tuto-1` |
| REP-TUTO-PARTIES | `0df5754916185a84197cff1349a6610c5fc86c02` | `9a86beda35620cc7d70a632f9476844e1fe03417` | **à la main** (plus bas) |
| REP-ASSISTANT | `64499745fddcfe07f802bfff5eefe3c1e4b54a27` | `3790ba2187e47879fd719ec81c74b1af41f80ec8` | `portail/2026-12-22-rep-assistant` |

Shas vérifiés sur le dépôt distant. À chaque passe du portail : self-test vert, 13 rejeux tenus sur 13, tests ciblés verts.

## Fusions à la main (pardons à écrire par le chef à l'entrée)

1. `9a86beda35620cc7d70a632f9476844e1fe03417` : REP-TUTO-PARTIES. Le portail l'a refusé deux fois, la seconde après l'entrée de TUTO-1, pour « decisions written outside » : `docs/decisions/rep-tuto-1.md`. Refus prouvé faux :
   - ce fichier est celui de TUTO-1, déjà ici octet pour octet (blob `2100c0029`) ;
   - le lot a deux ancêtres communs avec la branche (`168dce087`, l'intégration, et `d665585e2`, TUTO-1), et `fusion-equipes.sh` (ligne 135) n'en lit qu'un ;
   - dans un clone jetable, avec les deux ancêtres réunis comme base, tous les contrôles du portail passent pour ce lot.

   TUTO-PARTIES n'a pas eu de passe de rejeux à lui seul : la passe d'ASSISTANT, partie juste après, a joué les 13 rejeux sur les deux lots ensemble, avec les tests ciblés de TUTO-PARTIES en plus.
2. `c7d692cf1c738d26bc7f6498f23c59aee278b322` : `eq/paquet-44` (`5273c2e905f42821bd291ba67c51207eb702c9ee`, avec REP-CI-42), fusionnée avant son entrée, comme le demandait la fiche. Un conflit, `docs/audits/registre-echecs.tsv` : les lignes des deux côtés sont gardées.
3. `d51ab149297401acc82a93144f03f845c7e58286` : l'intégration `6aed87ca8`, une fois le paquet 44 entré. Sans conflit.

`e601dcccecd6b65ddd16422e904714bd7041262c` (intégration `e6cb39f6d`) et `c6ac013603de30ee209b37def7eee3d1c89dfaf3` (intégration `060ca0dac`, après le pré-vol) n'apportent que des `.md` : la garde les laisse passer sans pardon.

## Textes orphelins

`purge-orphans.py` : 14 lignes retirées, la seule clé annoncée par REP-ASSISTANT, une par langue (`home.json`), commit `d1605d8df5f7199a339b91a89683ec54da3d4479`. Aucun raccord de recensement ni de comptage.

## Pré-vol : VERT

Joué en entier sur `e601dccce`. Ensuite, `d51ab1492` n'a changé hors de `docs/` que `scripts/bench/{garde-integration,lots-ouverts,test_lots_ouverts}.sh` : seules les deux dernières lignes du tableau ont été jouées dessus.

| Étape | Commit | Résultat |
|---|---|---|
| `scripts/bench/garde-transverse.sh` | `e601dccce` | vert |
| `:project-model:test` en entier | `e601dccce` | vert |
| `garde-classes.txt` et classes d'appli des lots (`PS_STALL_MIN=75`) | `e601dccce` | vert, 53 classes, 390 tests, 0 rouge, 16 sautés (tous des sièges, `#drive`) |
| `scripts/bench/tuto-sweep.sh` | `e601dccce` | 0 chapitre bloqué, 0 grave ; 32 lignes « finition » (19 texte coupé, 8 déjà fait à tort, 5 nom cité absent) |
| `scripts/ci/controles-rapides.sh` | `d51ab1492` | vert |
| `scripts/bench/test_lots_ouverts.sh` | `d51ab1492` | vert |

- Les 18 rouges hérités du paquet 42 (`TutoJourneyPart1/2/3Test`, `Coquille2SeatTest`) ont tourné et sont verts.
- `controles-rapides.sh` était rouge sur `e601dccce`, seulement parce que le paquet 44 venait d'entrer et que ses fusions à la main n'étaient pas encore pardonnées ; vert avec l'intégration suivante.

## Ce qui n'est pas vert, ce qui reste

- **CI complète : ROUGE.** N° 1232 (51068832328, `1f911e1b0`) et n° 1233 (51071806067, `ab641c27d`, le paquet entré), la 1233 relancée une fois. Restent rouges à la relance :
  - `Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200` : « ko: « 베이스 라인 · 루트 도 » on 2 lines ». **Vrai défaut du paquet**, venu de REP-ASSISTANT (`ceba0a0d66`, LP-74 : `NoteNames.kt` écrit les notes en coréen, « 도 » est plus large que « Do »). Vert dans la 1231, rouge aux trois passages des 1232 et 1233, et rouge ici classe jouée seule. Le pré-vol ne le voyait pas : la classe n'est dans aucune des listes jouées ; à ajouter à `garde-classes.txt`.
  - `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` : « icône (dossier ouvert) « Boom bap » @ 163,42 ». Déjà rouge avant le paquet (1231). Rouge à tous ses passages depuis la 1231, relances comprises : en CI il ne se comporte plus comme un instable. Réparation : REP-TESTS (`f1ef78281`), hors de ce paquet.
- **Instable, pour `INSTABLES.md`** : `HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly`, « no progress: [download, separate, analyse, decode] » : rouge au premier passage de la 1233, vert à la relance et dans la 1232.
- **Siège de contrôle du tuto** : pas joué (mode boost, REP-TUTO-1 et REP-TUTO-PARTIES). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Finitions du robot du tuto** : les 32 lignes n'ont pas été comparées une à une à un balayage d'avant le paquet.
- **Juge** : 473 → 901 écarts à l'entrée de REP-BANC-SCRIPTS, dans d'anciens commits ; 902 à REP-TUTO-1 (`570c535d58`, un « vert » sans rouge du même test avant lui) ; 902 à REP-ASSISTANT. Dit, non refusé (boost).
- **`fusion-equipes.sh`** : ne lit toujours qu'un ancêtre commun ; un prochain lot parti d'un autre lot sera refusé de la même façon.
