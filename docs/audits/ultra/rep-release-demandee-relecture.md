# Relecture neuve : `test_release_demandee.sh` passe par `gradle-file.sh`

relu : 289ff28a39812a5c16ce6880696d9468468c22c6

Par un relecteur neuf, qui n'a pas écrit le changement.

## Joué
- Le vrai test, deux fois : 5 verts, sortie 0, 1 min 36 puis 1 min 42. La seconde avec `CI=true GITHUB_ACTIONS=true PS_GRADLE_LOG=<autre>` dans
  l'environnement : les deux refus restent refusés, le journal hérité n'est pas créé.
- Quatre copies avec un faux `gradle-file.sh`, hors dépôt : sortie 75 = 5 rouges ; sortie 0 = 2 rouges (les refus) ; sortie 0 avec le texte = 2 rouges ;
  sortie 1 sans le texte = 5 rouges. `CI` et `GITHUB_ACTIONS` arrivent comme voulu à chaque cas, un journal par cas, `PS_GRADLE_FILE` non posé.

## Lu
`gradle-file.sh`, la garde, `checkReleaseSigning` (`app/build.gradle.kts:595-627`), `selftest.sh:130-205`, la sortie rouge gardée.
Un refus exige un code non nul et le texte « demande datée de Benjamin ». Aucun appelant trouvé ne tient déjà le verrou.

## Constats, tous mineurs, laissés
1. `:24` : un rouge peut s'afficher sans sa cause (Gradle figé, refus de la garde) ; il reste le code de sortie.
2. `:23` : un cas « passe » se fie au seul code 0 ; un Gradle jamais lancé ferait alors rougir les deux refus, donc pas de faux vert global.
3. `:26-30` : sans mémoire, chaque cas attend jusqu'à 10 min, soit environ 50 min avant le rouge.
4. `:3` et `selftest.sh:165` : durées annoncées dépassées ; mesuré environ 20 s par cas, 96 à 102 s en tout.
Hors du lot, seulement lu : `scripts/bench/kick-dry.sh:37` et `scripts/export-matrix.sh:40` lancent encore `./gradlew` en direct.

## Pas vérifié
`selftest.sh` entier, le passage en CI, une vraie pénurie de mémoire, un vrai Gradle figé, une `checkReleaseSigning` cassée exprès.

Verdict : 0 bloquant, 0 grave
