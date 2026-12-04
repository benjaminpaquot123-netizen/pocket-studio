# Lot FIX-P4D : « l'autre projet » absent de « Mes projets » (test instable)

État : **bloqué** (2026-12-04), cause pas encore établie. Aucun changement de code.

Phrase d'acceptation : « Un projet enregistré apparaît toujours dans Mes projets, même juste après en avoir créé un autre ».

## Ce qui est établi
- Test visé : `ScenariosVraisEcransTest` (scénario `quitter_en_jouant`, sœur tablette comprise).
- Ce n'est pas un problème de « pli » ni de taille d'écran. Le même échec se produit en 360x780 (CI 958), en tablette 800x1280 et en 891x411.
- Ce n'est pas un ordre « liste lue avant l'enregistrement ». Un test qui force cet ordre passe.
- Il n'y a qu'un seul `ProjectsViewModel` dans l'activité.
- Reproduction en local, sous charge CPU (3 boucles occupées sur 4 cœurs), avec 20 répétitions de `quitter_en_jouant` sur le même projet :
  - 2 rouges sur 20, puis 1 sur 20, puis 0 sur 20.
  - Le message est le même que dans la CI : le modèle contient bien les 2 projets, l'écran n'en montre qu'un, `loading=false`.
- Chronologie sondée d'un rouge (sondes println dans ProjectsViewModel.refreshNow et ProjectsScreen, retirées depuis) :
  - le modèle passe à 2 projets 12 ms avant que la boîte « Mes projets » se compose avec 1 projet ;
  - ensuite, pendant les 20 s de la boucle `attendre`/`j.idle`, rien ne bouge :
    - le collecteur `collectAsStateWithLifecycle` ne livre jamais la valeur à 2 projets ;
    - le `LaunchedEffect(Unit) { projectsVm.refresh() }` d'AppRoot ne démarre pas (sur un vert, il relit la liste aussitôt) ;
  - tout repart au premier tap (performClick + waitForIdle, dans le `finally` qui arrête la lecture).
- Dans `ComposeRuleDriver.idle`, `advanceTimeByFrame` et `waitForIdle` ne lèvent aucune exception pendant le gel (sonde : 0 sur 20 essais, autoAdvance toujours vrai). Mais cet essai n'a donné aucun rouge, donc ce n'est pas prouvé pendant un vrai gel.
- La règle de test v1 (`createAndroidComposeRule`, Compose 1.12.1) lance les effets sur un `UnconfinedTestDispatcher`.

## Piste (non prouvée)
Les effets de la composition de la boîte de dialogue restent en file sur ce répartiteur « unconfined » : ils sont lancés pendant un apply qui tourne peut-être sur un autre fil (le worker IO), et seul un tap les relance. Pour le prouver, il faut :
- noter le fil de la composition et du lancement des effets sur un rouge ;
- obtenir un rouge sans le banc (un test Compose pur : liste mise à jour depuis Dispatchers.IO pendant que la boîte s'ouvre).

Si la piste se confirme, la correction touche `ComposeRuleDriver` (sharedTest) ou AppRoot (interdit), donc hors de la liste de fichiers de ce lot.
