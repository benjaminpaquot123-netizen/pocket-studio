# Paquet 43 (réparations) : pré-vol VERT sauf deux rouges hérités, CI complète pas lancée

Branche `eq/paquet-43`, partie de l'intégration `e9c10afc1`. Elle contient l'intégration `f87a7c9da`, donc les paquets 42, 44 et 45. Le pré-vol a été joué sur `261712047` ; après lui, seuls des textes de `docs/` ont bougé.

## Passe commune des trois suites : 109 min 45 s

`PS_JUGE_BOOST=1 PS_STALL_MIN=75 scripts/bench/porte-paquet.sh --limite 120 rep mix coupe partage`, le 2026-12-22 de 12:36:02Z à 14:25:47Z, code 0, un seul essai. Une seule passe pour trois lots, au lieu d'une par lot.

| Lot | Sha de la suite | Commit de fusion | Traces |
|---|---|---|---|
| REP-MIX | `6c16760cf` | `a8f047e09` | `b3fd63f97`, `portail/2026-12-22-rep-mix-2` |
| REP-COUPE | `82f8a85c0` | `3d7967386` | `7fbf05869`, `portail/2026-12-22-rep-coupe-2` |
| REP-PARTAGE | `1eb42144c` | `3d23e84ce` | `d0b91f4c6`, `portail/2026-12-22-rep-partage-2` |

Un premier essai, à 12:13:58Z, a été refusé en 30 secondes sans rien fusionner : la ligne « tests: » de REP-PARTAGE nommait `*I18nCatalogTest`, une classe de `:project-model`, alors que la porte ne cherche que dans `app/src/test*`. Le lot a corrigé sa ligne (deux textes changés, aucun code).

## Pré-vol final, sur `261712047` : VERT, deux rouges hérités à côté

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | vert, 413 classes, 1 642 tests, 2 sautés |
| `garde-classes.txt`, plus les classes des trois lots et du paquet 45 | vert, 229 classes, 1 122 tests, 159 sautés |

Verts dans ce passage, alors qu'ils étaient rouges avant : `F58HindiSimpleTest`, `AccessibilityScanTest#screenFits[mixer_export]`, `Tour10MotsTest#mo5_shareIsTheOneVerb`, `Coquille2SeatTest#n2_…` et les `TutoJourneyPart1/2/3Test#theWholeCourse`. `Tour10MotsTest` est entré dans `garde-classes.txt`.

Les 159 sautés : 137 de `CutScreenshotTest` et 22 `drive`, expliqués plus bas ; aucun autre.

## Fusions à la main, à pardonner par le chef

`garde-integration.sh`, simulée dans un clone jetable comme si `261712047` était déjà l'intégration, refuse ces trois-là et rien d'autre :

- `0ed4b101e6543a4aa6ac796583f9b16138e62900` : le paquet 42, demandé par la fiche (détail plus bas).
- `d28fd218fee5279e8714f6b4769083c94078bb0e` : l'intégration `3d7ac8d15` (REP-CI-42, paquet 44), sans conflit.
- `eddeb9bbd29103a6113cfa0b13e52fb017d45e14` : l'intégration `2ddcf9692` (paquet 45). Un conflit, `registre-echecs.tsv`, les deux côtés gardés.

## Première entrée des lots, dans l'ordre, tous par le portail

| Lot | Sha du lot | Commit de fusion | Traces |
|---|---|---|---|
| REP-MIX | `b04fd967c` | `9a80a2dd7cef7233063adf9160ed5a0bda24110b` | `3816b1d86`, `portail/2026-12-22-rep-mix` |
| REP-COUPE | `042d4a7b2` | `164b2ab786f8b0807fac297482e4bcaef39fa903` | `fd9e38777`, `portail/2026-12-22-rep-coupe` |
| REP-PARTAGE | `44db72af6` | `2bd235116` | `99759b32a`, `portail/2026-12-22-rep-partage` |

Shas vérifiés sur le dépôt distant. **Aucune fusion de lot à la main.** Pour chaque lot, au portail (`PS_JUGE_BOOST=1`) : 13 rejeux tenus sur 13, self-test sans rouge, tests ciblés verts.

## Détail : la fusion du paquet 42

`0ed4b101e6543a4aa6ac796583f9b16138e62900`, « Merge package 42 (eq/paquet-42 cd508f7c5) into package 43 » : demandée par la fiche, le 42 n'étant pas encore dans l'intégration. Il y est entré depuis. Cette fusion apporte du code et se trouvera sur la chaîne principale après l'avance rapide : `garde-integration.sh` la refusera au passage suivant. Elle est à pardonner par le chef, avec ce sha complet (`ERREURS-PASSEES.md` et `DECISIONS.md`).

Un conflit, `docs/audits/registre-echecs.tsv` : les deux côtés gardés.

## Relecture des fichiers partagés

- `RemixScreen.kt` : seul REP-COUPE le change. Rien de doublé par la fusion.
- `StemBoardScreen.kt` : identique à la base, aucun des trois lots ne le change.

## Textes orphelins

`purge-orphans.py` (`87921097b`) : 42 lignes retirées, soit exactement les 3 textes annoncés par REP-MIX (deux dans `mixer.json`, un dans `f38b.json`) dans 14 langues. Fichiers JSON valides. Rejoué après la passe commune et le paquet 45 : 0 orpheline.

## Pour mémoire, premier pré-vol, sur `87921097b` : ROUGE

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | 1 rouge, 409 classes, 1 627 tests, 2 sautés |
| `garde-classes.txt`, plus les classes des trois lots | 3 rouges, 208 classes, 966 tests, 157 sautés |

Chaque rouge des classes a été rejoué sur la tête et sur l'intégration sans les trois lots (`cd508f7c5`) :

| Test | Message | D'où il vient | État |
|---|---|---|---|
| `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi` | « म्यूट » dans `hi/rep_coupe.json` | REP-COUPE, `dd0563eb2` | corrigé, `82f8a85c0` |
| `AccessibilityScanTest#screenFits[mixer_export]` | « Annuler » 355 x 14 dp | REP-MIX : vert sur l'intégration, rouge dès la fusion de mix seule (`c44f73729`) | corrigé, `6c16760cf` |
| `Tour10MotsTest#mo5_shareIsTheOneVerb` | le mot « Renvoyer » dans `MyExports.kt` | REP-PARTAGE, `4a4de7e01` | corrigé, `be9db085f` |
| `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` | « the export is not running » | hérité : déjà rouge sur l'intégration | corrigé par REP-CI-42 |

Correction de REP-COUPE essayée sans la garder (fusion d'essai de `82f8a85c0` sur `87921097b`) : `:project-model:test` en entier vert, 409 classes, 1 627 tests, 2 sautés.

Le chef compte aussi 17 rouges `TutoJourneyPart1/2/3Test#theWholeCourse` hérités du paquet 42 (CI 51001193890), réparés par REP-CI-42.

### Les 157 sautés, relus

- 137 : `CutScreenshotTest`, captures héritées de `ScreenshotTest` et non demandées par cette classe ; nombre attendu par `scripts/ci/shards.py`.
- 20 : `drive`, le point d'entrée des sièges, joué seulement avec `-Phuman.dir` (une fois dans chacune de 20 classes).
- Aucun autre test sauté, aucun saut ajouté pour l'assemblage.

## Ce qui n'est pas vert, ce qui reste

- **Deux rouges hérités de l'intégration**, déjà rouges aux deux essais de la CI 1233 (`ab641c27d`), sans rapport avec les trois lots. Joués ici à part, après le pré-vol (deux classes seules) :
  - `Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200` : « ko: « 베이스 라인 · 루트 도 » on 2 lines ». Venu du paquet 45, remède acid-coreen. La classe n'est pas dans `garde-classes.txt`, donc le pré-vol ne la joue pas.
  - `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead` : rouge jouée avec cette seule autre classe, verte dans le pré-vol au milieu de 229 classes. Remède REP-TESTS (paquet 44).
- **CI complète** : pas lancée. Base connue rouge = pas de CI (`CLAUDE.md`) ; elle attend ces deux remèdes ou un mot du chef.
- **Siège de contrôle du tuto** : pas joué (mode boost). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Juge** : 473 → 901 écarts à l'entrée de REP-MIX, 901 avec REP-COUPE, 902 avec REP-PARTAGE (`5b96c38a7`, « vert sans rouge du même test avant lui »). Dit, non refusé (boost). La hausse de 473 à 901 n'est pas expliquée ici. Après la passe commune : 917.
- REP-MIX : T12-41 non pris (conflit avec `DisclosureEverywhereTest`) ; textes neufs non relus par un natif ; rien vu sur un téléphone.
- REP-COUPE : un envoi refusé depuis une piste seulement regardée y pose quand même le passage ; T15-R7 prouvé en partie seulement.
- REP-PARTAGE : le tiret « Volume : — » avant toute lecture reste au Mix.
