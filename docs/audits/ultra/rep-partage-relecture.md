# REP-PARTAGE : relecture neuve

relu : 175b7ebf

Portée de cette passe : `git diff be9db085 175b7ebf`, soit un seul fichier, une seule ligne : `tests:` dans `docs/audits/ultra/rep-partage-rapport.md`. Lecture seule : je n'ai lancé ni test ni portail. Depuis b4cd98be (passe précédente), rien n'a bougé dans `app`, `project-model` ni `scripts` ; `be9db085` n'a touché que le fichier de relecture.

## Constats

### La ligne « tests: »
- Retirés : `:project-model:test` et `*I18nCatalogTest`. Rien d'autre n'a changé.
- Raison confirmée dans le code : `scripts/bench/porte-paquet.sh:56-98` ne cherche les classes que dans `app/src/test*` et refuse tout filtre sans classe.
- Les 6 filtres restants trouvent chacun une classe de `app/src/test` (paquet et nom lus à 175b7ebf) :
  - `*RepPartage*` : `export.RepPartageTest`
  - `*MyFilesBenchClockTest` : `export.MyFilesBenchClockTest`
  - `com.pocketstudio.app.CountWordsTest` : nom complet exact
  - `*TutoReadabilityBudgetTest` : `tuto.TutoReadabilityBudgetTest`
  - `*TutoLot4Test` : `tuto.TutoLot4Test`
  - `*Coquille2SeatTest` : `ui.Coquille2SeatTest`

### Pour le chef
- Les catalogues de ce lot ne sont plus couverts par ses propres filtres. Ils dépendent de deux choses : `:project-model:test` entier joué par PAQUET-43 (dit par le chef ; je n'en ai trouvé aucune trace écrite dans les lignes PAQUET-43 d'`EN-COURS.md`), et `garde-transverse.sh`, qui joue `I18nCatalogTest`.
- `:project-model:test` était rouge au dernier passage que j'ai lu (09:05-09:10, 1627 tests, 1 échec, 2 sautés) : `F58HindiSimpleTest`, « म्यूट » dans `hi/rep_coupe.json`. Ce lot n'en est pas la cause. La correction citée par le rapport, `82f8a85c0`, est toujours introuvable dans ce dépôt local : non vérifiée.

### Encore ouverts, mineurs (passes précédentes)
- `Tour10MotsTest`, qui avait refusé « Renvoyer », n'est ni dans la ligne « tests: » ni dans `scripts/bench/garde-classes.txt`. Il a une classe dans `app/src/test`, donc le portail l'accepterait. À proposer au chef.
- Le rapport cite le commit « rouge » sans son sha (`0642d396`).
- Le rapport (ligne 41) présente `e0fd1261` comme un commit. C'est l'empreinte du code ; le commit testé est 59658391.
- « touche ▶ » (`MasterLoudness.kt:62`) et « touche « Écouter » » (`ShareSheet.kt:1208`) peuvent s'afficher pendant une lecture sans mesure ; dans la feuille, le bouton dit alors « Arrêter » (`ShareSheet.kt:627`).
- La même mesure se dit « crête … dBTP » puis « TP … » (`MasterLoudness.kt:63` et `:65` ; « TP » est antérieur au lot).
- La crête −100 d'un fichier muet est dite « non mesurée » (`ExportBilan.kt:30-32`, sens non vérifié).
- « — LUFS intégrés » si le volume est null (`ExportBilan.kt:30`, non atteignable à ma lecture).
- `noEmptyBandUnderTheSheetsButtons` ne mesure que le contenu, avec 24 dp de tolérance.
- `aReadingWithoutItsPeakSaysSo` et `theReportExplainsAPeakItDoesNotHave` n'exigent que « crête » et l'absence de « — ».

### Réglés (passes précédentes)
- « Renvoyer un fichier » devenu « Partager de nouveau un fichier », en français et dans les 14 langues. Mes quatre premières passes n'avaient pas vu que ce mot heurtait `Tour10MotsTest`.
- Tiret nu au Mix ; « ce dossier » devenu « son dossier » ; italien, coréen, turc.
- Rapport : compte de tests, sha des contrôles, second couple rouge/vert.
- Self-test et tests du lot rejoués après la fusion de l'intégration.

### Tests : ce que j'ai vérifié (passe b4cd98be, code inchangé depuis)
- `garde-transverse.sh` : VERT, 14 classes, 551 tests (journal, et JUnit de 08:55 à 09:02, après `d861bb12`).
- `:project-model:test` entier : `F58HindiSimpleTest` est le seul échec ; `I18nCatalogTest` est donc vert.
- Self-test : 389 verts, 0 rouge, 167 sautés, mais avant le changement de phrase. Non rejoué depuis, le rapport le dit.

### Non vérifié
- Le vert en `d861bb12` de `Tour10MotsTest`, `RepPartageTest`, `*MyFiles*`, `Tour9L8ShareWordsTest`, `MasterLoudnessUnitsTest` et `CountWordsTest` : JUnit absents, et journaux qui ne nomment pas les classes. `r13.log` finit en BUILD SUCCESSFUL, ce qui est compatible sans le prouver.
- Le rouge annoncé : `r11.log` montre 17 tests, 2 échecs, sans leurs noms.
- `*TutoReadabilityBudgetTest`, `*TutoLot4Test` et `*Coquille2SeatTest` : j'ai vérifié que les classes existent, pas leur résultat sur ce code.
- CMA-76 n'a pas de test (dit dans le rapport). L'appui long dépend de l'appli Fichiers du téléphone.
- Les autres lots fusionnés dans 87921097 ne sont pas relus.

### Vérifié sans défaut
- Retouche de la phrase : verbe entre guillemets identique au bouton de chaque langue, guillemets de la langue, 7 clés par catalogue, aucune orpheline ni en double, `RepPartageTest` durci et non assoupli.
- Passes précédentes : fusion 73d74b69 propre ; quatre cas de `shareLevelDetails` ; valeurs null, NaN, −100 et non finies écartées avant l'écran ; noms des boutons cités ; `rep_partage` déclaré dans `I18n.kt` ; REV-L1153 confirmé par `docs/RETOURS.md:197`.
- Dépôt public : ni secret, ni audio, ni nom de vendeur dans les fichiers du lot, cette ligne comprise.

Verdict : 0 bloquant, 0 grave
