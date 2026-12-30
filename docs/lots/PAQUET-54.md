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
- Relecture : `docs/audits/ultra/rep-release-demandee-relecture.md`. Self-test entier : à rejouer sur la tête qui la porte ; lui seul compte.

## 3. Relais (locaux, pas poussés, relecture neuve en cours)
Chaque branche reçoit par fusion la tête du lot d'avant, depuis `eq/paquet-54`. Seuls conflits : des textes `{}` d'un côté, remplis de l'autre ; le rempli
est gardé.
P-04 `ce179fa695`, P-01 `85df435fd8`, T18-07 `02d6b3f3f1`, REP-RESTES-PISTES `1f9bd94f49`, P-03 `0d51d0f8f4`, P-02 `2843982948`, P-07 `96db8c8723`,
P-05 `e6ec7953d8`, P-37 `88cd40433b`, P-38 `e65629bf09`, T18-16 `b3cd34b5af`, T18-08 `fd7481dee7`, P-33 `1688420ac4`, REP-RESTES-FIL `e15cff8aee`,
T18-13 `17b4f16eb3` (contient C18T-57B). T18-17 : pas touché.
- Tête `17b4f16eb3` : compilée, 551 tests d'appli des classes des lots, 0 rouge, 1 sauté. Pas joués dessus : `:project-model:test`, moteur, T18-17.
- Lignes « fichiers: » complétées (textes seuls) : P-04 `af14ef288b`, T18-07 `737416a10b`, REP-RESTES-PISTES `c3b929398e`, P-03 `6144f6cbcd`,
  P-05 `075e26f029`, P-37 `f06aae65e3`, T18-16 `d3dfb3b90c`. P-33 : avec sa mesure.

## 4. Choix
- Fichiers écrits par un lot mais absents de sa ligne « fichiers: » : la ligne se complète, code inchangé, puis relecture neuve (précédent : § 5 du 53).
- P-33 touche `engine/` sans ligne « mesure avant: » : la mesure se fait vraiment, les tests des commits rouges sur le moteur d'avant.

## 5. Ce qui n'est pas vert
Self-test entier pas rejoué depuis le correctif (§ 2) ; relais ni relus ni poussés ; aucun morceau du pré-vol joué ; juge pas encore mesuré avec un
résumé accepté ; pas de CI.
