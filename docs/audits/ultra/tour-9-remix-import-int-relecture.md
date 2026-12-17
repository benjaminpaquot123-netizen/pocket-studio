# Lot REMIX-IMPORT-INT (paquet 40) : relecture neuve

Relu : 1a7abca3 (diff 8e75f921..1a7abca3, 8 fichiers)

## Constats

- grave, corrigé (75495288 rouge, 1a7abca3 vert) : la consigne ne se replie plus à la place de ▶. La recette (`ScenariosRemix.kt:107`) retire la consigne par un `consigne=` vide, après `vu=remix_song_title@$IMPORT_MS` et avant `tap=remix_play` ; `substringAfter('=', "")` (`ScenariosTour10.kt:86`) puis `Banniere.consigne("")` (`Banniere.kt:80`) donnent `null` ; le test `RemixImportSurimpTest.kt:66-69` vérifie l'ordre titre vu, consigne retirée, ▶ touché.
- mineur (laissé tel quel par l'équipe) : `maxMs = 45 min` (`ScenariosRemix.kt:105`) alors que `compte` et `vu=remix_song_title` peuvent attendre 40 min chacun ; un import très long suivi d'un geste tardif finit « trop longue » (`Carnet.kt:328`). `ScenariosRemixTest` exige une attente `vu` d'au moins 30 min.
- mineur, corrigé : le KDoc de `Banniere.attacher` (`Banniere.kt:83`) cite la consigne.
- mineur : l'indice d'écran d'un rouge (`ecran().take(8)`, `ScenariosTour10.kt:~281`) peut contenir `bentest_consigne` : bruit dans la note.
- correct : `CONSIGNE` (`ScenariosRemix.kt:117`) ne contient ni `;`, ni `=`, ni `~`, ni `@` ; le lecteur ne coupe qu'au premier `=`.
- correct : `compte` : `ATTENTE = (.+)@(\d+)` (`ScenariosTour10.kt:420`) donne `stems_.+~2` et 2 400 000 ms ; `InAppDriver.tags` fait une correspondance complète (`InAppDriver.kt:184`), `delete_stems_dialog` n'est pas compté ; les cartes `stems_<id>` (`RemixScreen.kt:1082`) viennent d'une Column (`RemixScreen.kt:530`), toutes dans l'arbre ; une seule chanson donne un rouge.
- correct : le `finally` retire la consigne en cas de rouge, de gris ou d'imprévu ; `Banniere.attacher` sur le studio à chaque reprise (`Robot.kt:660`) ; une question en attente passe avant la consigne.
- correct : sûreté entre fils (`MutableStateFlow.value` écrit par le robot, lu par `collectAsStateWithLifecycle`).
- correct : les tests prouvent la consigne avant l'attente et retirée avant ▶, l'attente des deux chansons, le rouge avec une seule, le retrait en fin de recette (`RemixImportSurimpTest.kt`), l'import en première étape et le texte du bouton (`ScenariosRemixTest.kt`, `ScenariosRemixMp3Test.kt`).
- correct : règles : 8 fichiers sous `app/src/benTest/**` ou `app/src/test/**/bentest` ; ni audio, ni secret, ni lien symbolique ; code en anglais, interface en français ; seuls les noms génériques `remix-exemple-1` et `remix-exemple-2`.

Verdict : 0 bloquant, 0 grave
