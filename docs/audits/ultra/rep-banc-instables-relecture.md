# REP-BANC-INSTABLES : relecture neuve (critique à l'aveugle), deuxième passage

relu : fb3e69588c257508885d472cb1a130800d2ba62d

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : seul le rapport a changé depuis 3819ceea (liste des chemins et des tests) ; un détail : I1 y est dit « pas reproduit », la fiche voulait « bloqué : pas reproduit ». 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


code relu : 3819ceea0a5ae066deb6117dac4b87c01787b425

La première relecture (code relu 67a27fbc : 0 bloquant, 1 grave G1, mineurs M1 à M4) a été suivie du commit 3819ceea.
Constat : G1, M1 et M2 sont corrigés pour de bon dans `WizardPlainWordsOrderTest.kt` (détail en R1 à R3) ; M3 et M4
(I1 : trois passages, artefacts lus à la main) restent tels quels, expliqués dans le rapport, à dire dans le « fini ».

Lu sans rien compiler ni lancer : la fiche, `git diff f82cbcb1 HEAD -- app/ docs/audits/ultra/rep-banc-instables-rapport.md`,
`git show 3819ceea`, les quatre classes « Wizard » citées, `Components.kt` (85-190, 275-298), `scripts/ci/shards.py`
(225-312, 440-505), `app/src/test/resources/robolectric.properties`. Les rouges, les 25 passages verts et les passages
de `selftest`, `policy` et `garde-transverse.sh` ne sont pas rejoués ici : ils sont crus sur le rapport.

## Bloquant
Aucun.

## Grave
Aucun.

## Mineur
- M1. `docs/audits/ultra/rep-banc-instables-rapport.md:155-157` et la première ligne proposée pour `INSTABLES.md`
  (`:151`) : la section « Preuves » dit encore « 77 tests » et « 20 passages », la section « Après la relecture neuve »
  (`:54-61`) dit 78 tests et 25 passages. La ligne pour `INSTABLES.md` ne nomme pas `DefaultFoldsOpenAgain`, qui est
  pourtant une classe de test neuve que le chef verra tourner seule en CI. À mettre d'accord avant le « fini ».
- M2. `app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsOrderTest.kt:72-73` : le nettoyage ne touche que
  le magasin de plis. Le cache `headerBottoms` (`ui-components/src/main/java/com/pocketstudio/ui/Components.kt:162`,
  privé, sans porte) garde, dans le lot de CI du test d'ordre, les hauteurs écrites en xxhdpi par
  `Restes4WizardPreviewTest` pour toute carte que `WizardPlainWordsTest` ne remontre pas à la densité 1. Seul, ce reste
  ne plie rien (`Components.kt:181` exige un pli dans le magasin) ; il ne peut mordre que si une autre classe du même
  lot laisse, elle, un pli dans le magasin par défaut sous un de ces titres. Risque étroit, et le même que celui laissé
  par `Restes4WizardPreviewTest` jouée par Gradle ; le rapport le dit à moitié (`rapport.md:63-67`). À laisser écrit
  pour le lot banc proposé, pas à corriger ici (fichier interdit).
- M3. `WizardPlainWordsOrderTest.kt:73` : la vérification finale passe par `isFolded`, qui répond « ouvert » dès que
  `FoldOverride.openAll` est vrai (`Components.kt:99`). Si une classe d'avant laissait `openAll` à vrai, l'assertion
  serait verte sans rien prouver. Sans effet aujourd'hui (aucune des trois classes ne touche `FoldOverride`, et
  `unfoldAll` vide la carte quoi qu'il arrive) : l'assertion est seulement plus faible qu'elle n'en a l'air.
- M4. I1, repris de la première relecture : trois passages dans ce lot (`rapport.md:112-115`) et artefacts lus à la
  main, pas par `scripts/bench/ci-rouge.sh` (`rapport.md:80-83`). La fiche prévoit la sortie « bloqué : pas
  reproduit », avec la page : le « fini » doit le dire en ces mots pour I1 (le rapport écrit « Verdict : pas
  reproduit », `rapport.md:117`) et signaler l'écart sur `ci-rouge.sh`.
- M5. `WizardPlainWordsOrderTest.kt:44` : les trois classes tournent deux fois dans la CI (une fois par Gradle, une fois
  ici). Un vrai rouge de l'une d'elles donnera deux rouges, dont celui du test d'ordre, avec un message qui accuse
  l'ordre (« red after L35WizardFoldsTest and Restes4WizardPreviewTest ») : à lire avec ce biais.

## Remarques
- R1. G1 corrigé, question 1. `DefaultFoldsOpenAgain` (`WizardPlainWordsOrderTest.kt:61-75`) atteint bien le même
  magasin : `LocalFoldStore` est un `staticCompositionLocalOf` de premier niveau (`Components.kt:110`), sa valeur par
  défaut est créée une seule fois et gardée ; lue sans fournisseur au-dessus (`:69`), c'est l'instance où
  `L35WizardFoldsTest.kt:42` a laissé le pli. Même bac à sable : un seul SDK (`robolectric.properties` : `sdk=36`), la
  classe n'a pas de `@Config`, et les qualifiers ne changent pas de bac à sable. `JUnitCore.run` joue les quatre classes
  même si l'une tombe : le nettoyage passe aussi après un rouge. `unfoldAll` (`Components.kt:105`) vide toute la carte,
  donc aussi les autres plis du magasin par défaut. `FoldOverride` (`:116-131`) n'est touché par aucune des quatre
  classes : rien à nettoyer de ce côté.
- R2. Jouée seule par Gradle : sans danger. Elle ne fait qu'ouvrir les cartes du magasin par défaut, entre deux
  classes ; aucune classe ne doit compter sur un pli laissé par une autre. `scripts/ci/shards.py:275-312` compte les
  classes de premier niveau par leurs fichiers compilés, pas par nom de fichier source : `DefaultFoldsOpenAgain` entre
  dans un lot, y tourne une fois, a son XML ; ses passages par `JUnitCore` n'en écrivent pas. La règle « chaque classe
  une seule fois » tient. `source_ignores` (`shards.py:456`) accepte plusieurs classes par fichier (« any file name »).
- R3. M1 et M2 de la première relecture corrigés, question 2. `WizardPlainWordsOrderTest.kt:45-46` refuse tout test
  sauté et toute hypothèse ratée (nommée par le `RunListener`, `:40-43`) ; `:48` vérifie les quatre classes et leur
  ordre ; `:49` : 2 + 1 + 6 + 1 = 10, le compte est juste ; `:51` donne trois lignes par échec. Vert à tort : seulement
  si `L35WizardFoldsTest` cesse un jour de plier dans le magasin par défaut (le rejeu devient alors sans objet, sans
  mentir). Rouge à tort : pas trouvé, hors M5. Une erreur d'initialisation d'une classe compte comme échec : rouge.
- R4. Question 3. `WizardPlainWordsTest.kt:91-98, 135, 151` : mêmes écrans, mêmes assertions, un `MemoryFoldStore` neuf
  fourni au-dessus du thème. Aucune vérification retirée, aucun délai touché (le `Thread.sleep(20)` de la ligne 129 est
  d'avant le lot). La correction ne masque pas un défaut de l'appli dans ce test : un pli gardé qui cache une carte est
  le comportement voulu.
- R5. La « trouvaille hors lot » (`rapport.md:37-42` : une carte pliée s'affiche ouverte quand le cache vaut la mesure)
  reste une hypothèse de défaut d'appli, non prouvée et non touchée. Elle doit monter au chef comme défaut à trier.
- R6. Question 4. La page de cause de I1 suit la fiche : ce qui a été essayé, ce qui a été mesuré, les trois CI lues
  (à la main, écart dit), puis « pas reproduit » sans correction devinée ; ni `LiveSongRecorder.kt` ni `BenchPristine.kt`
  ne changent, donc rien ne vérifie moins. Le chemin `bench/BenchPristine.kt` de la fiche n'existe pas : dit au rapport.
- R7. Question 5. Hors `docs/`, le lot ne change que `WizardPlainWordsOrderTest.kt` (test neuf de I2, permis) et
  `WizardPlainWordsTest.kt` (permis) ; rien dans `app/src/main/**`, `scripts/**`, `ci.yml`, `ui-components/src/main/**`.
  Aucun `@Ignore`, aucun `assume`, aucun délai allongé. Code et commentaires en anglais, rapport en français, commits
  « rouge: » (bbe9b412) puis « vert: » (2ef10258). Aucun secret, aucun lien d'Artifact ou de Drive, aucun nom de modèle
  d'IA dans les trois fichiers. Les messages de commit portent la ligne de session de l'outil (un lien de session, pas
  un lien d'Artifact) : au chef de dire si elle gêne.

Verdict : 0 bloquant, 0 grave
