# Lot FABLE-INSTABLES : tests qui ratent au hasard

Branche `eq/fable-instables` (depuis `ccr-80af1a1b-mn0wec` à `5e887dd5`). Correcteur, fiche du chef.

## I2 — `RvmOverviewRetryTest` (rouge seul CI 1005, shard 3/6)

- **Cause (une phrase)** : charger un morceau demande deux fois de suite ses formes d'onde, et la deuxième demande
  n'est abandonnée que tant que la première lecture tourne encore ; le faux disque du test ne ratait qu'une lecture,
  donc selon l'ordre d'arrivée la lecture ratée finissait avant ou après la deuxième demande, et le test voyait
  « réessayé » ou pas.
- **Preuve** : `f692d96c` « rouge » ajoute un rejeu qui fait finir la lecture ratée avant que le chargement redemande
  (rouge à chaque passage) ; `dd26694a` « vert » : le faux disque rate aussi longtemps que le test le dit, plus une
  seule fois, donc la deuxième demande ne ramène plus les formes d'onde avant que le test regarde (rejeu gardé).

## I1 — `ScenariosVraisEcransTest#theOtherProjectIsFoundWhenItsRowIsBelowTheFold` (CI 1035 shard 6/6, CI 1037)

- **Indice de la discussion principale** : en CI 1037 c'est le test voisin
  `theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` qui est tombé de la même façon ; le coupable est donc
  le chemin « Mes projets », pas la taille d'écran (déjà « corrigé » deux fois par CORRECTIF-P4B et FIX-CV19B sur cette
  piste, revenu).
- **Mesures** : le défaut revient seul, sans les classes d'avant, sous charge CPU (environ 1 passage sur 3 à 5) : pas
  une fuite d'état entre classes. Dans l'état bloqué, le modèle tient bien `[nav-test-…, autre_robot]`, `loading=false`,
  `busy=false`, mais la liste paresseuse de la fenêtre n'a qu'une ligne, et rien ne la réveille (forcer une mise en
  page, une invalidation, `sendApplyNotifications` : sans effet). Sonde du recomposeur : la valeur d'état Compose de
  l'écran contient les deux projets, son lecteur est bien la composition de la fenêtre, mais ce lecteur n'a jamais été
  invalidé.
- **Cause (une phrase)** : dans ces tests (règle Compose v1, répartiteur de test « sans confinement »), la liste lue
  par le modèle arrive dans l'état de l'écran depuis le fil de lecture et non depuis le fil principal ; quand elle
  tombe pendant que le fil principal dessine « Mes projets » pour la première fois (fenêtre composée, liste pas encore
  lue), Compose jette l'avis de changement (personne ne lit encore cet état) et la fenêtre garde l'ancienne liste pour
  toujours. Sur le téléphone, ce même collecteur tourne sur le fil principal : impossible là-bas.
- **Rejeu à coup sûr** (`de173ef4` « rouge ») : `theOtherProjectIsFoundWhenTheListLandsWhileItsWindowIsFirstDrawn`
  retient la lecture de « Mes projets » jusqu'au début de la première composition de sa fenêtre (`RescaledWindow`,
  traceur de composition), puis la relâche en tenant le fil principal immobile jusqu'à la fin de la lecture (attente
  sur un état, pas un délai). Rouge 7 sur 7 (téléphone et tablette), avec le même message que la CI ; le test écrit que
  l'avis est parti de `DefaultDispatcher-worker-…`.
- **Correctif** (`4447bf43` « vert ») : la classe passe à la règle Compose v2
  (`androidx.compose.ui.test.junit4.v2.createAndroidComposeRule`), dont le répartiteur de test standard fait tourner
  les collecteurs de l'écran sur le fil principal, comme l'appli. Le rejeu passe vert (avis parti du fil principal),
  et la classe entière, téléphone et tablette, 48 tests sur 48 verts.
- Aucune attente allongée, aucune nouvelle tentative, aucun test sauté.

## Passages du shard dans l'ordre de la CI

Shard de `ScenariosVraisEcransTest` d'après `scripts/ci/shards.py plan` à la tête de la branche : 6/6 (180 classes,
1 826 tests ; la classe tablette est en 3/6, `RvmOverviewRetryTest` en 2/6). Cache coupé, `cleanTestDebugUnitTest`
à chaque passage.

- Shard 6/6 : **3 passages verts sur 3** (environ 18 min chacun, 0 rouge).
- Shards 2/6 et 3/6 : pas joués.
- Arrêté à 3 sur 20 à la demande de Benjamin (2026-12-05 : « On stoppe ») : 20 passages auraient pris environ
  11 heures. Les deux correctifs restent donc **« tentés »** au sens de FIX-P4C, jusqu'au constat des prochaines CI.

## Relecture neuve

Rien de grave. Deux petits points corrigés (`db1ae1d1`) : le rejeu I2 vérifie qu'il a bien rejoué, et le rejeu I1 rend
le nom de nouveau projet qu'il avait emprunté. Après correction : `RvmOverviewRetryTest` 2 sur 2 vert, rejeu I1 vert
(téléphone et tablette).

## Proposition au chef (hors de mes fichiers)

Le même piège guette toute classe de `app/src/test` sur la règle v1 qui affiche l'appli et dont un modèle publie
depuis un fil d'arrière-plan : 167 classes sur la règle v1, dont 128 avec `AppHarness`. Correctif proposé, une classe
à la fois avec sa classe entière verte : remplacer l'import `androidx.compose.ui.test.junit4.createAndroidComposeRule`
par `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule` (même type de règle, `AppHarness` inchangé). Rien à
changer dans `app/src/main`, `app/src/benTest` ni `ui-components`.
