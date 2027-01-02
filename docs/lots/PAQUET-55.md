# Paquet 55

Branche `eq/paquet-55`, départ e2662ff56c46c640960bb3634bebaba6668ff2eb (code du paquet 54, CI 1251 verte). Tenu au fil de l'eau.

## Départ
- Les 18 têtes de la fiche sont celles des branches distantes (vérifié une par une).
- Juge sur la base : **1189 écarts** (conforme à l'annonce).

| Lot | Tête reçue |
|---|---|
| T18-11 | `7cf5cbe59d13249b2b78d92407dc023abcc1f338` |
| P-39 | `1202f2e2b10fb52b45ebfb3074849ee492353e31` |
| REP-RESTES-NOTES | `aa65d939996082d45bcb513b67359b3500cb5b66` |
| T18-14 | `ab2dff43c9f3461195b3ce03edb39ab523b3e68d` |
| REP-RESTES-MIX | `a3c3aae48c7ac169fa8ba37f0ca0b5eba1f528d9` |
| BENTEST-NEUF | `35ee03cf86ca45ec4b627dbeea0211e55b81566a` |
| BENTEST-SIMU | `7d06064b64d6bddf672262f3fb15aa5024fafd8e` |
| BENTEST-CMA47 | `b31bed85e7a23e69080682028918eb2f23b5c109` |
| BENTEST-SIMU2 | `038c1c17a16ef588db6a54ef954d1e8a6846e417` |
| REP-FILTRE | `d59f1528b7dc7aeef6ac9aa20913d96d0fc23d29` |
| REP-PAGE-AUDIO | `c943e4e56713bdbf69a083fbfeef4f74ef4463d9` |
| REP-RESTES-ECRANS | `8d251b2a975b28dcec688c60a288bf6f59db51ae` |
| REP-TUTO-6 | `78acbb98dbcf0533cd31b20c8b6c6f55d54905e4` |
| REP-TUTO-7 | `767d357ecb2ab13ccfde2da98099074f9f34a0cc` |
| P-34 | `942162519b53002aa60ee9340c7997291e07ee53` |
| P-06 | `b40b136b6ceac57f4958121385770a71a30a9156` |
| P-09 | `0558db13d975bbc9e3ae7fd577625a0101c3f3b6` |
| REP-DEMO | `60f12704ef077524f40a1c5f2f48b6616872d8e6` |

## Ascendance constatée
- T18-14 contient T18-11, P-39 et REP-RESTES-NOTES. BENTEST : NEUF, SIMU, CMA47, SIMU2, empilés dans cet ordre.
- REP-FILTRE contient T18-14, REP-RESTES-MIX et les quatre BENTEST. REP-PAGE-AUDIO ne contient que REP-RESTES-MIX.
- REP-RESTES-ECRANS contient les mêmes que REP-FILTRE, plus REP-PAGE-AUDIO, mais **pas** REP-FILTRE. REP-TUTO-6 contient tout, REP-TUTO-7 aussi.
- P-34, P-06, P-09, REP-DEMO, empilés ; REP-DEMO contient aussi T18-14.

## Pré-vol de chaque lot seul sur la base de départ
PRÊT : REP-RESTES-NOTES, P-34. Les 16 autres sont refusés ; un refus n'est dit « dû aux bases » que s'il disparaît une fois les bases entrées (voir « Entrées »).

## Entrées
| Rang | Lot | Entrée | Relais | Juge après |
|---|---|---|---|---|
| 1 | REP-RESTES-NOTES | ed39ba8fa0 | aucun | voir rang 2 |
| 2 | P-34 | 51c0a116c0 | aucun | 1193 (rangs 1 et 2 ensemble) |
| 3 | P-06 | 4689da4783 | aucun | voir rang 4 |
| 4 | P-09 | 994f0a0314 | aucun | 1196 (rangs 3 et 4 ensemble) |
| 5 | T18-11 | 213aa40cc6 | 700ed1fdaf (paquet fusionné dans le lot), relu ea107109a6 (0 bloquant, 0 grave) ; 126 classes, 581 tests, 0 rouge (141 sautés, dont 137 captures de CutScreenshotTest) | 1199 |
| 6 | BENTEST-NEUF | c80c4c8455 | aucun | voir rang 8 |
| 7 | BENTEST-SIMU et BENTEST-CMA47, ensemble | 1e614976fb | rapports complétés (tests:, fichiers:, chemin:), relectures neuves (0 bloquant, 0 grave) ; la tête de SIMU est fusionnée dans CMA47 | voir rang 8 |
| 8 | BENTEST-SIMU2 | d46cca26af | rapport complété, tête de CMA47 fusionnée, relecture neuve (0 bloquant, 0 grave) | 1208 |
| 9 | REP-RESTES-MIX | 38e64f9eca | ad982fa7df (intégration fusionnée dans le lot) ; relecture neuve, captures et self-test (401 verts, 0 rouge) refaits | 1206 (après 3 dettes payées) |
| 10 | REP-PAGE-AUDIO | 4e5b9b69b8 | 765d85d1dc (paquet fusionné dans le lot, seul conflit `garde-classes.txt`, deux listes gardées) ; relecture neuve (0 bloquant, 0 grave) ; 13 classes, 76 tests, 0 rouge, 1 sauté (`L31GuideMelodyInReachTest`) | à mesurer |
| 11 | P-39 | 039e2c1b41 | aucun ; entré une fois sa tête fusionnée dans `eq/p-40` (126702f959) | à mesurer |
| 12 | T18-14 | 61e50313ab | dac443de8f (paquet fusionné dans le lot : `CutScreen.kt` compté hors liste à cause des bases croisées) ; relecture neuve 42ac3fdf54 (0 bloquant, 0 grave) ; 25 classes, 154 tests, 0 rouge, 4 sautés | à mesurer |
| 13 | REP-FILTRE | 088153f555 | e18cbc081e (paquet fusionné dans le lot), tête f841d69de6 ; relecture neuve (0 bloquant, 0 grave) | voir rang 16 |
| 14 | REP-RESTES-ECRANS | 3b7cc2d3d1 | 0412e3ed2a (paquet fusionné dans le lot), tête 7fbc11ef59 ; relecture neuve (0 bloquant, 0 grave) | voir rang 16 |
| 15 | REP-TUTO-7 avec REP-TUTO-6 | b3dd92a911 | a6d8797ce8 (paquet fusionné dans le lot), tête c5b8b82488 ; relecture neuve (0 bloquant, 0 grave) | voir rang 16 |
| 16 | REP-DEMO | caa4935970 | 20e18b1aee (paquet fusionné dans le lot), tête 6736b978ec ; relecture neuve (0 bloquant, 0 grave) | 1218 |

**18 lots sur 18 entrés** ; ascendance des 18 sha de la fiche vérifiée une par une ; 0 lien symbolique. Les refus de pré-vol des quatre derniers (preuves, contrôle, hors liste) ont tous disparu une fois les bases entrées.

## Tests de la pile (code identique à caa4935970, première tête qui réunit les deux colonnes)
677 classes, 3572 tests, 3 sautés, 0 rouge : `:project-model:test` entier, `com.pocketstudio.bentest` entier, classes des lots et des fichiers en conflit.

Ordre changé : la colonne B d'abord, car T18-11 demandait un relais et P-39 est retenu.
BENTEST-SIMU2 porte 10 tests rouges exprès (S2-1, S2-2, S2-3 ; `SimuCma47EtatsTest`) : ils attendent les réparations annoncées par REP-FILTRE. **Sans REP-FILTRE, la CI de ce paquet serait rouge.**
Refus dus aux bases, constatés (disparus au pré-vol rejoué après la base) : les 12 preuves de rouge absentes et les fichiers hors liste de P-09, une fois P-06 entré ; les fichiers hors liste de BENTEST-SIMU2, une fois SIMU et CMA47 entrés.

## Juge : ce qui a monté (1189, 1193, 1196, 1199, 1208)
Écarts neufs après le rang 8 : 19 ; trois payés depuis (1205), plus une fusion au rang 9 (1206).
- 9 « fusion sans trace du portail » : 505613bd65, f8aa963d9c, 914b42b0cb, 227b538305, 5f31c1c20d, 0f1373792a, dbf7f9dc21, 5b35baf1bf, 4fa8b75fbe ; à revérifier après le morceau `traces`.
- P-34 : `d3ea97e3dd` (vert sans rouge ; course rare), `e723c11c5b`, **payé** (rejoué, preuve relue).
- P-06 : `e6286fa899`, rouge sans vert du même test après lui. Rouge réécrit de bef4dc307d : le vert 74a6d4b1eb ne ferme que le premier, et les paires nommées sont fermées aux verts neufs. Impayable tel quel.
- T18-11 : `01d2cf79f0` et `24e06fd703`, **payés** (rejoués ; preuves relues dans `paquet-55-preuves-relecture.md`).
- BENTEST : `41c334bc08`, `1f0359a498` (le vert change le test qu'il nomme : le juge refuse la preuve) ; `eaa9c259d8`, `40c8502a4f` (rouges sans vert) ; `811d6d7aad` (rouge que REP-FILTRE doit fermer).
- Après le rang 16 : 1218, dont 17 « fusion sans trace du portail » (attendues réglées par `traces`). Écarts neufs restants : 15, dont ceux de T18-14 (`3537e38f17`/`455d2b6135`, `9e87663007`/`d45062cd43`), REP-FILTRE (`d9f3040d63`, `220b441e0f`), REP-DEMO (`ec98973734`, `f5be74df7b` : rouge écrit deux fois, le vert n'en ferme qu'un).
- Dettes payées ensuite par des rouges rejoués (parent rouge, vert vert), relus par deux relecteurs neufs (`docs/audits/ultra/paquet-55-preuves-relecture.md`, 3 preuves ; `paquet-55-preuves-2-relecture.md`, 17 preuves ; 0 bloquant, 0 grave) : juge mesuré à 1197, donc 1180 attendu une fois les 17 traces posées (à mesurer après `traces`). Une partie de ces preuves paie de vieilles dettes, pas celles des lots : les écarts des lots nommés impayables plus haut restent dans le compte. Preuve jouée mais refusée par le juge, retirée : `db09d0b71d`. Sur `d9f3040d63`, deux tests de SimuCma47EtatsTest restaient rouges au vert (verts sur la pile finale) : seul `theGraphStaysUnderTheFinger` sert de preuve.
- Compensation : de vieilles dettes payées par de vrais rejeux. Rejouées et rangées : `d80d04ed92`, `feefdfb107`, `ffe807f1eb` (relues : `paquet-55-preuves-relecture.md`). Écartée : `7c0dbe557e`, rouge avant **et** après, ne prouve rien.

## Retenus
- **Réglé, entré au rang 11.** P-39, refus de la porte à cause de `eq/p-40` seul (au travail) : « deux lots ouverts touchent « project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60bTextsTest.kt » : eq/p-39 et eq/p-40 ; un fichier = un seul lot ouvert, le second attend l'entrée du premier ». Dit au chef ; remède proposé : `eq/p-40` fusionne la tête de `eq/p-39` (essai à blanc sans conflit). Retient aussi T18-14, REP-FILTRE, REP-RESTES-ECRANS, REP-TUTO-6, REP-TUTO-7, REP-DEMO.
- BENTEST-NEUF était refusé à cause de `eq/bentest-v37` (et v374 à v377, versions livrées). Décision du chef (intégration c401ae05ef, `docs/DECISIONS.md`) : les cinq sont des lots clos ; contenu vérifié ici commit par commit (numéros, changelogs, épingles de test, une ligne d'INSTABLES).

## Corrections directes dans le paquet
correction: 748f2c8256284c78fd74ccc865610b80beddfe08 cinq branches de versions livrées de BenStudio Test déclarées closes dans scripts/bench/lots-abandonnes.txt, sur décision du chef
correction: ddb28e43b775bb665f12426c94efc28ce75aa5fd classes « à ajouter » des lots entrées dans garde-classes.txt, demandé par la fiche du paquet
correction: 03b6bf18b9d603a71d16a5d52c575c42267fd313 `PaquetsTest.kt:67` nomme son document par son chemin entier (accord du chef)

Le rouge : `prevol-controles` sur `b94927999c`, `test_etendue.py`, `test_the_chefs_daily_files_are_light`. Le chemin en deux morceaux (« docs » + le reste, BENTEST-NEUF) faisait croire que le test lit tout `docs` : chaque texte poussé aurait coûté une CI complète. Rouge avant, 53 sur 53 après ; aucune assertion touchée ; relecture neuve 0/0/0 (`paquet-55-correction-relecture.md`). Les autres contrôles de la liste, joués à part : tous verts.

## Notes des relectures
- P-39 : ligne « fichiers: » complétée (code inchangé), relecture neuve ea1a59f3ea ; le chef a demandé à P-40 de fusionner cette tête.
- REP-RESTES-MIX : relecture neuve fd00b942bf sur a3c3aae48c (0 bloquant, 0 grave). Mineur : son rapport ne parle pas de la fusion a3c3aae48c ; les tests joués sur la tête du paquet sont notés ici. Joués sur ad982fa7df (sa tête, intégration fusionnée) : 15 classes, 508 tests, 0 rouge, 1 sauté (`Tour7MixEntryAboveGuideTest`), dont les six `CaptureMatrix*` (470 tests, aucun sauté).
- T18-11, mineur : `CutScreen.kt:732`, téléphone couché, « Mettre à jour aussi » pourrait se montrer en « Phrases » après un bout déplacé.
- BENTEST-SIMU, mineur : `ok || situe` est indulgent. BENTEST-CMA47, mineurs : le rapport ne dit pas que `song.isEmpty()` est devenu « Chapitre 1/12 », ni que `devant()` réessaie 5 fois. BENTEST-SIMU2, mineurs : les tests S2-2 ne comparent pas les valeurs de la courbe ; « Chapitres » de 5 dp accepté à 200 %.
- REP-PAGE-AUDIO, mineur : ses mesures en pixels du Mode complet et du téléphone couché datent d'avant la barre du haut du paquet ; ses tests ne jouent que le Mode simple, téléphone droit.
- REP-PAGE-AUDIO : première porte refusée, deux ajouts de rapport étaient venus après sa relecture ; relus par un relecteur neuf, porte rejouée et passée.
- T18-14, mineur : des espaces en fin de ligne.
- REP-RESTES-ECRANS (fusion 4cb6fbbcb2), mineurs : la barre de prise a été refaite par le paquet alors que `RepRestesEcransNoticeBarsTest` (200 %) a été écrit avec l'ancienne ; ligne « Fait » de `RvmPlaceTake.kt` parfois plus haute ; la fin du rapport décrit l'ancienne barre.
- REP-TUTO-7 et REP-TUTO-6 (fusion 7a0bb034dc), mineurs : `SessionScreen.kt:662`, sur un écran bas, la partie ajoutée peut rester hors de vue (voulu, absent du rapport) ; les classes `RepTuto6*` manquaient à `garde-classes.txt`, ajoutées à l'assemblage.
- Piège des ateliers neufs : sans `local.properties`, Gradle s'arrête en 9 s et le lanceur rend quand même 0. Compter les tests dans les XML, jamais croire le code de sortie.
- Preuves : relecture neuve 0 bloquant, 0 grave, quatre réserves mineures (`docs/audits/ultra/paquet-55-preuves-relecture.md`).

## Assemblage (code de la tête réunissant les deux colonnes)
- Tests d'assemblage : 86 classes, 438 tests, 0 rouge, 35 sautés (34 « drive » de BenchAmeneesProfilesTest, réservés aux sièges ; 1 de T9S4AddButtonsStayTest). Dedans : P-34 (pads, prises, contrôleurs, micro), P-06, P-09, P-39, T18-11, vidéo, MIDI, TutoLot4/5.
- Rouge annoncé chez REP-DEMO : `BenchAmeneesProfilesTest#theAmeneeIsReady[tuto:jersey_club:8 lang=zh-CN device=foldable font=200 mode=pro]` joué et VERT.
- Tests de BenStudio Test (`com.pocketstudio.bentest`) en entier : verts avec la pile (677 classes, 3572 tests, 0 rouge) ; depuis, seuls des papiers et `garde-classes.txt` ont bougé.
- Balayage du tuto : 0 bloqué, 0 grave. Finitions : 8 `deja-fait-faux`, 5 `nom-cite-absent`, 14 `texte-coupe` (techno chapitre 3).
- `python3 scripts/ci/shards.py selftest` : vert.

## Pré-vol large
Premier passage, code `ba5535c04d`, **périmé par la correction `03b6bf18b9`** ; les morceaux que l'entrée nomme sont rejoués sur le code corrigé (tampons sur `eq/porte/paquet-55/…`).

| Morceau | Premier passage (`ba5535c04d`) | Sur le code corrigé (tête `37d9e2d722`) |
|---|---|---|
| `filtres` | vert, 2497 s | vert, 2205 s |
| `prevol-modele` | vert, 395 s | vert, 342 s |
| `prevol-classes` | vert, 1266 s | vert, 1272 s |
| `prevol-garde` | vert, 941 s | vert, 1009 s |
| `rejeux-1` | vert, 2579 s (coupé une fois par un redémarrage de la machine, rejoué en entier) | vert, 2505 s |
| `traces` | vert, 1939 s | vert, 9 s : les 17 traces déjà posées sont gardées, leur self-test est celui du premier passage |
| `prevol-controles` | **rouge** (`test_etendue`, réparé ci-dessus) | vert, 702 s, sur `e3d48d0da4` |

- Tests BenStudio Test (`com.pocketstudio.bentest`) sur le code corrigé, 88 classes, en deux passages : le premier, coupé par sa limite d'une heure, avait fini 74 classes sans aucun échec dans ses résultats bruts (pas de rapport final) ; les 14 autres, plus `SimuBenjaminTest`, rejouées jusqu'au bout : 15 classes, 156 tests, 0 rouge, 0 sauté. Avant la correction, le paquet entier `bentest` était vert en un seul passage.
- Intégration fusionnée dans le paquet (`37d9e2d722`, tête `0ccc736676`) : l'entrée l'exigeait ; des papiers seulement, aucun conflit.
- **Juge mesuré sur `e66936934a`, puis sur `37d9e2d722` : 1180** (intégration : 1189). 0 lien symbolique.

## CI 1252 (`e3d48d0da4`) : sans verdict, lot 6/9 coupé
- Notes écrites puis retirées de la branche (`c8c5928b11`, `e3d48d0da4`) : elles périmaient quatre morceaux du pré-vol. Leçon : les papiers avant le pré-vol, plus rien ensuite jusqu'au verdict.
- 21 jobs verts. « Unit tests (shard 6/9) » annulé à sa limite de 45 min ; « Build, unit tests, screenshots » rouge pour ce seul lot (vérifié par le chef dans son journal) ; aucun test en échec dans les lots finis ; ceux du lot 6 n'en montrent pas non plus, mais ils sont incomplets (coupés). 778 captures périmées.
- Cause : `com.pocketstudio.bentest.SimuCma47EtatsTest` (née en `811d6d7aad`, BENTEST-SIMU2) dure 1316 s et manquait à `scripts/ci/test-durations.tsv`, donc comptée 3 s. Elle tournait depuis 17 min et demie à la coupure (partie à 19:37:16, coupée à 19:54:50). Lot 6 : environ 42 min de tests, plus 7,8 de préparation mesurées. Pas de relance : la répartition est fixe, la coupure serait revenue (accord du chef).
- Remède (accord du chef), `test-durations.tsv` seulement : 2380 classes prennent leur durée de la CI 1252 (8 lots verts) ; 139 classes neuves du lot 6 sont mesurées ici, sur 4 cœurs, dont `SimuCma47EtatsTest` 1316 s ; les classes déjà connues du lot 6 gardent leur ancienne médiane. Aucune estimation. 239 noms restent sans durée et comptent 3 s : des aides, des classes abstraites, et `ShuffledOrderTest`, sans résultat dans la CI.
- Plan simulé, en minutes de tests, avec les durées connues : avant 26,7 / 24,9 / 23,8 / 20,3 / 23,1 / 41,7 / 23,3 / 25,2 / 24,0 ; après 25,9 dans chacun des 9 lots, plus jusqu'à 7,8 min de préparation, soit environ 34 min. Les 161 classes gardées à l'ancienne médiane sont sans doute un peu sous-estimées (la CI 1252 est 13 % plus lente sur les autres). `shards.py policy` et `selftest` verts. Aucun test retiré, aucune limite allongée.
- Relecture neuve : `docs/audits/ultra/paquet-55-durees-relecture.md`, 0 bloquant, 1 grave (une phrase fausse de ces papiers, corrigée), 6 mineurs. Laissé au lot banc : les deux premières lignes de commentaire de `test-durations.tsv` décrivent encore l'ancienne origine des durées.
- Pré-vol : les morceaux périmés sont rejoués sur la tête qui porte ces lignes ; leurs tampons sont sur `eq/porte/paquet-55/…`. La CI suivante joue cette même tête ; son numéro et son verdict sont dans le message au chef.
- Juge 1180 ou 1179 : expliqué. `paquet-verifie.sh` ne remesure pas la tête, il recopie la dernière trace du portail (bentest-simu2, 1179, mesurée avec un résumé de self-test). Lancé seul, sans `--resume`, le juge compte un écart de plus, « résumé absent » ; c'est la seule différence entre les deux listes. Remesuré le 2026-12-31 sur `e3d48d0da4` : 1180, et 1189 sur l'intégration.

## Ce qui n'est pas vert
- « Nightly real use » 47 (2026-12-24, `072d4edc35`) : job « Audit chaos on the emulator » rouge, étape « Audit steps on the emulator », `scripts/audit-emulator.sh` : « 1 crash/ANR line(s) », soit un ANR (appli figée) de `com.pocketstudio/.app.MainActivity` à 18:26:42, juste après les démarrages à froid (médiane 5425 ms). Pas réparé. Les passages 48 à 54 sont verts, mais sur un autre commit (`608b7f7a13`) ; le 55 (`70bc7bc69c`) tourne à l'heure de ces lignes.
- Pour le lot banc : couper `SimuCma47EtatsTest` (22 min à elle seule) en plusieurs classes ; la cible de 30 min par job reste dépassée (environ 34 min prévues) ; `shards.py chemin`, que la CI n'appelle pas, dira « TROP LONG ».
- Pour le lot banc : rien ne signale une classe longue absente de `test-durations.tsv` avant la CI.
- Écarts du juge laissés par les lots, impayables par un rejeu : P-34 `d3ea97e3dd` ; P-06 `e6286fa899` ; BENTEST `41c334bc08`, `1f0359a498`, `eaa9c259d8`, `40c8502a4f`, `811d6d7aad` ; REP-FILTRE `220b441e0f` ; REP-DEMO `ec98973734`, `f5be74df7b`. Compensés dans le total par de vieilles dettes payées, pas réglés.
- Tuto : 14 `texte-coupe` (techno chapitre 3), 8 `deja-fait-faux`, 5 `nom-cite-absent` au balayage (finitions).
- Les mineurs des relectures, listés plus haut, restent ouverts.
- V1-104 partiel (paquet 54) : pas traité ici.
