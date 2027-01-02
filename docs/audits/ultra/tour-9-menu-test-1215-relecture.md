# Relecture neuve, lot MENU-TEST-1215

Diff relu : `c12b0b51d..e92a2600 -- app/` (lecture seule, rien compilé).

- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:216-217` : ordre des sources faux. `derniere.tsv` (fusion des feux de chaque « Tout tester »/scénarios, donc souvent le plus récent) est lu AVANT `carnet-avant.tsv` (journaux des versions précédentes, les plus anciens, cf. `Carnet.ouvrir`). Un vert ancien de `carnet-avant` écrase donc un rouge plus récent de `derniere.tsv` : l'étape est jetée de v35 alors qu'elle était rouge en dernier. Arrive dès que le rouge ne figure plus dans `carnet.tsv` (après « Tout recommencer », qui vide le carnet mais garde `derniere.tsv`). Ordre attendu : zip, `carnet-avant`, `derniere.tsv`, `carnet.tsv`. Le test `theFirstV35StartWipesTheOldResultsOnce` ne couvre pas ce cas (« e » rouge n'est pas vert ailleurs). **Grave.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:221` (et `GARDES`, l. 182) : `bulle.txt` est effacé. Il n'existe que si un passage a été interrompu ; il garde le réglage « retoursMode » à rendre en fin de passage (l. 354-381). Effacé, le passage suivant relit le réglage déjà coupé par le robot et ne le rend jamais. Même raison que `volume.txt`, gardé, lui. **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:195-231` : `filesDir/moteur-seul/rapport.tsv` (`MoteurSeul.RAPPORT`, hors de `bentest/`) n'est pas effacé : les vieilles lignes « Moteur seul » restent et passent en tête du prochain rapport v35 (`writeReport`, MS-01). Contraire à « les anciens rapports et résultats effacés ». **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:172-176` : les verts d'avant sont retirés de tous les passages (Essai éclair, Oreille, Guides, Micro, Scénarios), pas seulement « Tout tester ». Si tout était vert, un passage ne joue plus que `ouverture` et finit « réussi » sans rien tester ; les questions à l'oreille déjà répondues ✅ ne sont plus reposées. Conforme à la lettre de M2 (le test l'affirme pour TOUT, ECLAIR, SCENARIOS), à confirmer côté intention. **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:231` + `BenTestActivity.kt:65-67` : garde « robot en cours » correcte (même processus, `running` vrai : rien n'est effacé). Processus tué en plein passage v34 puis relance `REPRENDRE` sur v35 : le nettoyage passe avant `reprendre`, efface `passage.txt`/`carnet.tsv`, et `Robot.start` repart en Essai éclair par défaut au lieu de reprendre. Cas rare (mise à jour en plein passage), voulu en gros par M3. Le repère `nettoye-35.txt` est écrit dans le même `runCatching` que l'effacement : s'il ne s'écrit pas, l'effacement recommence à chaque ouverture (et peut couper une reprise). **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:195-229` : aucune exception ne sort de `onCreate` (lectures et effacement sous `runCatching`, `listFiles` nul géré). Pas de risque de plantage au démarrage relevé.
- `app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt:218` : commentaire resté (« Autres tests », folded by default…) alors que la variable `autres` est supprimée. **Mineur** (cosmétique).
- Tests (`MenuTest1215Test`, `MenusV19Test`, `MenuUniqueTest`, `VersionUniqueTest`, `RecetteRepriseTest`) : assertions cohérentes avec M1-M4 ; colonne en `verticalScroll` donc `assertExists` sans défilement tient ; `TITRE` en `const` passe `noVersionNumberTypedByHand` (le littéral « BenStudio Test v » n'a pas de chiffre). Imports `performClick`/`performScrollTo` toujours utilisés. Rien de faux.

Verdict : pas de bloquant ; un grave (ordre `derniere.tsv` / `carnet-avant.tsv`, un rouge récent peut être caché par un vert ancien) à corriger avec son test rouge avant l'entrée ; le reste mineur.

## Relecture 2 (correctif b4148764)

Diff relu : `f29343e9..b4148764` (lecture seule, rien compilé).

- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:217-219` : ordre corrigé (zip, `carnet-avant`, `derniere.tsv`, `carnet.tsv`) ; le grave de la relecture 1 est levé, et le cas « h » (vert dans `carnet-avant`, rouge dans `derniere.tsv`) le prouve dans `MenuTest1215Test`. **Corrigé.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:183` : `bulle.txt` gardé, testé (valeur relue). **Corrigé.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:225,232` : le rapport « Moteur seul » (`filesDir/moteur-seul/rapport.tsv`) est effacé par `ailleurs`, branché dans la version Context ; testé côté hôte. **Corrigé.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:223-227` : chaque partie a son `runCatching`, le repère s'écrit même si un fichier résiste : plus d'effacement rejoué à chaque ouverture. Aucun chemin de plantage vu ; rien de `GARDES` n'est touché ; le repère n'est pas écrit au deuxième passage (retour `false` avant tout). Si `verts-avant.txt` ne s'écrit pas, le repère s'écrit quand même et les verts sont perdus pour cette version : choix assumé (mieux qu'un effacement à chaque démarrage). **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:214-218` : les zips (même récents, par ex. un rapport v34 exporté puis « Tout recommencer ») passent avant `carnet-avant` (versions plus anciennes) : un vert v33 de `carnet-avant` peut recouvrir un rouge v34 qui ne vit plus que dans un zip. Conforme à l'ordre demandé ; `derniere.tsv` rattrape le cas si le rouge venait d'un « Tout tester ». **Mineur** (risque résiduel, pas un défaut de la consigne).
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:181-182` : deux KDoc à la suite sur `GARDES`, l'ancien (« the music volume… ») est resté. **Cosmétique.**
- `app/src/test/java/com/pocketstudio/bentest/MenuTest1215Test.kt:78-111` : trous de test : rien ne vérifie que `carnet.tsv` l'emporte sur `derniere.tsv` (rouge dans l'un, vert dans l'autre), ni que le zip passe avant `carnet-avant`, ni que le repère s'écrit quand un effacement échoue. **Mineur.**
- `app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt:218` : commentaire mis à jour, plus de reste de « Autres tests ». **Corrigé.**

Verdict : pas de bloquant ; les trois points de la relecture 1 (un grave, deux mineurs) sont corrigés et testés ; restent un doublon de KDoc et trois trous de test mineurs.

## Relecture 3 (changelog hindi)

Relu : `app/src/main/assets/changelog.txt` contre `app/src/main/assets/changelog.hi.txt` (lecture seule, rien compilé).

- `changelog.hi.txt:1` : préfixe « BenStudio Test v35 » identique au français ; 4 lignes non vides (≤ 5) ; chaque ligne contient du devanagari. **Conforme.**
- `changelog.hi.txt:1-4` : le sens suit le français (cymbale à sa place, remix plus clair ; plus de sous-menu, chaque test a son bouton dès le premier écran ; tests réussis en v34 ou avant ne reviennent plus ; anciens rapports effacés une seule fois au premier lancement). Pas de contresens.
- `changelog.hi.txt:1` (réplique de Léodagan) : « अनजानी चीज़ों में » veut dire « dans les choses inconnues », pas « avec l'aléatoire / le hasard » ; plus juste : « किस्मत के खेल में » ou « बेतरतीब चीज़ों में ». Le « मेरी » final calque le « moi » français et sonne un peu raide. **Mineur** (la blague passe quand même).
- Nom « Léodagan » en lettres latines et point « . » au lieu de « । » : même usage que les versions hindies précédentes (v26). **Conforme.**
- Aucun autre `changelog.*.txt` dans `app/src/main/assets/` ; `app/src/test/resources/capture/changelog.txt` est un fichier fixe de test (texte « Recette, deuxième fournée »), sans lien avec la version. **Rien d'autre à mettre à jour.**

Verdict : pas de bloquant ; un mineur de nuance sur la réplique (« अनजानी » au lieu de « hasard »).
