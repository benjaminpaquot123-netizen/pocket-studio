# Lot MENU-TEST-1215 : rapport

## Reprise
- Où on en est : rouge 251f42be, vert e92a2600 (MenuTest1215Test 4/4, 12 classes voisines 62/62 vertes).
- Prochaine étape : garde-transverse, pré-vol (garde-classes), self-test, relecture neuve, dernier commit.

## Conception
- M1 : le pli « Autres tests » (bentest_autres cliquable) disparaît ; chaque test a son bouton sur l'accueil.
  Le titre « Autres tests » reste en simple intitulé (tag bentest_autres, rien ne se plie) : six tests hors liste
  (BoutonMicroTest, MoteurSeulTest, MoteurSeul2Test, RetestCandidatsTest, RetestApresEclairTest, InAppDriverTest)
  le touchent encore ; toucher un intitulé ne fait rien, ils restent verts.
- M2 : `Robot.subset` retire aussi les ids de `verts-avant.txt` (sauf `Retest.PREALABLES`, « ouverture », nécessaire aux étapes suivantes).
- M3 : `Robot.nettoyerUneFois` au démarrage : récolte des verts (derniere.tsv, carnets, zips), puis effacement
  de filesDir/bentest (sauf volume.txt) et des zips de rapport ; marqueur `nettoye-35.txt`.
- M4 : `BenTestVersion.NUMERO = 35`, TITRE « BenStudio Test v35 ».

## Hors liste
- `app/src/main/assets/changelog.txt` (app/src/main interdit) : la ligne du changelog v35 n'est pas écrite.
  Texte prêt (première ligne) : « BenStudio Test v35 : la cymbale à sa place, le remix plus clair. Léodagan : « J'ai toujours eu du bol avec l'aléatoire, moi. » »
  (la réplique est bien dans docs/KAAMELOTT.md, l. 18 ; RecetteRepriseTest.versionAndChangelog lit ce fichier).
- Les sous-écrans « Écoute au micro » (consentement) et « Retester les corrections » (liste à cocher) restent :
  un bouton les ouvre depuis l'accueil, sans pli ; BoutonMicroTest, RetestCandidatsTest et RetestApresEclairTest (hors liste) en dépendent.

## Tests anciens remplacés (cités)
- MenusV19Test.theHomeSaysWhyWhatIsLeftAndHasOneMainButton : « replié par défaut, déplié par un toucher » → tout visible sans toucher.
- MenuUniqueTest.oneMenuAtTheEntry : le toucher sur bentest_autres est retiré.
- VersionUniqueTest : « no NUMERO constant » et « TITRE == BenStudio Test ${VERSION_NAME} » → une seule NUMERO, dans BenTestVersion ; TITRE == « BenStudio Test v${NUMERO} » ; la ligne Version du rapport lit toujours versionName.
- RecetteRepriseTest.versionAndChangelog : le titre attendu devient « BenStudio Test v35 ».
