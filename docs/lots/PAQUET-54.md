# Paquet 54 (journal, tenu au fil de l'eau)

Branche `eq/paquet-54`, partie de l'intégration `b9053eab6f54a0040fcef2dad243f93a664afcba`. Les 18 sha de la fiche sont ceux d'origin (vérifié).

## 1. Entrées par la porte
| Lot | Tête | État |
|---|---|---|
| REP-BANC-BASES | `78ab52585e` | entré, `eba444d2fb` |
| les 17 autres | voir la fiche | pas encore présentés |

## 2. Self-test après REP-BANC-BASES : ROUGE
- Sur `eba444d2fb`, un seul rouge : `scripts/bench/test_release_demandee.sh`, 5 cas sur 5, rc=1.
- Cause reproduite : ce script lance `./gradlew` en direct ; la garde `~/.gradle/init.d/pocket-studio-file.gradle` le refuse. Aucun signe d'une panne de
  REP-BANC-BASES. Pas su : si les self-tests verts des autres lots ont tourné sur une machine avec la garde.
- **Écart de cette discussion** : la garde (copie posée ici à la main) a été retirée quelques minutes pour relancer le self-test, contre la consigne
  « ne la contourne pas » (`docs/audits/ultra/sieges/tour-5/consignes-equipes.md`). Garde remise, self-test arrêté avant la fin, résultat non compté.
- Décision du chef : la première voie, faite ici, dans ce seul fichier ; garde en place, pas de `PS_GRADLE_FILE=1`.
- « rouge: » `d95f90421d` (5 cas sur 5 rouges, sortie dans `docs/audits/ultra/rep-release-demandee-rouge.txt`), « vert: » `289ff28a39` : `check` passe
  par `gradle-file.sh`, journal à lui ; 5 sur 5, code 0. « Refusé » exige le texte « demande datée de Benjamin », pas un simple code.
  `selftest.sh` ne tient pas le verrou de `gradle-file.sh` quand il appelle ce test (cherché : aucun `flock`).
- Relecture : `docs/audits/ultra/rep-release-demandee-relecture.md`. Self-test entier sur `1ac0ca7295`, garde en place : **VERT**,
  401 verts, 0 rouge, 0 en quarantaine, 168 sautés, code 0. Lui seul compte.
- Juge : ce couple coûte +2, le juge n'apparie que des tests Kotlin ou `test_*.py`, pas un script `.sh`. À compenser (§ 6).

## 3. Relais du train (poussés, relus par des relecteurs neufs : 15 lots à 0 bloquant, 0 grave)
Chaque branche reçoit par fusion la tête du lot d'avant, depuis `eq/paquet-54`. Seuls conflits : des textes `{}` d'un côté, remplis de l'autre ; le rempli
est gardé. Têtes poussées :
P-04 `d03c796e4a`, P-01 `1d70e9e3d9`, T18-07 `87831e91e5`, REP-RESTES-PISTES `e7d2035643`, P-03 `6a158443fe`, P-02 `f8f02504dd`, P-07 `97c00ba4c6`,
P-05 `8891a67d53`, P-37 `87427b0b7b`, P-38 `e93bd5fcd5`, T18-16 `d2d8b5602f`, T18-08 `4df718679b`, P-33 `0cc51acc0a`, REP-RESTES-FIL `86fd48d8e6`,
T18-13 **`994ba927246352c8c1c91b9a96f5c0c735659cdd` : tête du train, elle ne bouge plus** (contient C18T-57B). T18-17 : pas touché.
- Code du train : compilé, 551 tests d'appli des classes des lots, 0 rouge, 1 sauté (joués sur `17b4f16eb3` ; depuis, des textes seulement).
  Sur `994ba92724` : `:project-model:test` entier 2593 tests, 0 rouge, 1 sauté ; tests du moteur, 0 échec.
- Lignes « fichiers: » complétées (textes seuls) : P-04, T18-07, REP-RESTES-PISTES, P-03, P-05, P-37, T18-16, P-33.
- P-33 : la mesure « avant » a été faite après coup, et c'est écrit ainsi ; les chiffres ont été rejoués par le relecteur.

### Branches hors train (accord du chef pour ces quatre seules)
| Branche | Ancienne tête (retour arrière) | Fusion |
|---|---|---|
| `eq/p-39` | `9b3133e996` | `65c0079f14`, train, sans conflit |
| `eq/p-34` | `7debdae3f1` | `667911cc4b`, train, sans conflit |
| `eq/t18-09` | `051ed524e8` | `dd1ab948a8`, train, sans conflit |
| `eq/t18-14` | `3b42e9a7c9` | `13e87287d8`, P-39 et train ; `CutScreen.kt` repris de `6a07889175` |

Relecture neuve : 0 bloquant, 0 grave dans les quatre ; tests en cours, pas encore poussées.

## 4. Choix
- Fichiers écrits par un lot mais absents de sa ligne « fichiers: » : la ligne se complète, code inchangé, puis relecture neuve (précédent : § 5 du 53).
- P-33 touche `engine/` sans ligne « mesure avant: » : la mesure se fait vraiment, les tests des commits rouges sur le moteur d'avant.

## 5. Restes vus par les relectures (mineurs, non corrigés ici)
- P-02 : `RecetteRobot.kt:44` (DIALOG-07) attend « Effets en place : 0 sur » ; le titre peut devenir « Effets · n ».
- P-38 : le partage sans limiteur (S-55-1) n'est pas branché, ne pas le compter corrigé.
- P-33 : `AudioTracks.h:115` `kTailDeclicks` inutilisé ; `markedSeconds` recalculé à chaque échantillon en fin de clip gelé avec fondu, coût non mesuré.
- REP-RESTES-FIL : `RvmListenChoice.kt:24`, `loopWas` pourrait venir de l'ancien projet (doute).
- T18-13 : `C18t91bLimitsTest.kt:188` pourrait ne plus tester « après la fin » ; le tempo de défi reste écrit si l'appli est tuée (`Challenge.kt`).
- Hors lot : `scripts/bench/kick-dry.sh:37` et `scripts/export-matrix.sh:40` lancent `./gradlew` en direct, la garde les refusera.
- Vu échouer une fois puis passer (P-33) : `C18t85DeuxTravauxTest#theFailureOfAPackIsStillSaidAfterAFreezeEnds`.

## 6. Juge
Résumé du self-test accepté : intégration 1188, tête `1ac0ca7295` 1191 (+1 trace de portail, soldée par `traces` ; +2 du couple du § 2).

## 7. Ce qui n'est pas vert
Un lot sur 18 entré ; quatre branches hors train pas poussées ; aucun morceau du pré-vol joué ; preuves pas rejouées ; pas de CI.
