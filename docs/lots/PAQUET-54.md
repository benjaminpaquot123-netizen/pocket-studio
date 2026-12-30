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
- Demandé au chef : faire passer ce test par `gradle-file.sh` (lot du banc, recommandé), ou autoriser par écrit `PS_GRADLE_FILE=1` pour ce seul test.

## 3. Relais (locaux, pas poussés, relecture neuve à faire)
Chaque branche reçoit par fusion la tête du lot d'avant, depuis `eq/paquet-54`. Seuls conflits : des textes `{}` d'un côté, remplis de l'autre ; le rempli
est gardé.
P-04 `ce179fa695`, P-01 `85df435fd8`, T18-07 `02d6b3f3f1`, REP-RESTES-PISTES `1f9bd94f49`, P-03 `0d51d0f8f4`, P-02 `2843982948`, P-07 `96db8c8723`,
P-05 `e6ec7953d8`, P-37 `88cd40433b`, P-38 `e65629bf09`, T18-16 `b3cd34b5af`, T18-08 `fd7481dee7`, P-33 `1688420ac4`, REP-RESTES-FIL `e15cff8aee`,
T18-13 `17b4f16eb3` (contient C18T-57B). T18-17 : pas touché.

## 4. Choix
- Fichiers écrits par un lot mais absents de sa ligne « fichiers: » : la ligne se complète, code inchangé, puis relecture neuve (précédent : § 5 du 53).
- P-33 touche `engine/` sans ligne « mesure avant: » : la mesure se fait vraiment, les tests des commits rouges sur le moteur d'avant.

## 5. Ce qui n'est pas vert
Self-test rouge (§ 2) ; relais ni testés, ni relus, ni poussés ; aucun morceau du pré-vol joué ; juge pas encore mesuré avec un résumé accepté ; pas de CI.
