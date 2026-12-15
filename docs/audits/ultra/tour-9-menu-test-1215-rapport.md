# Lot MENU-TEST-1215 : rapport

## Reprise
- Où on en est : lecture finie, conception faite ; tests rouges à écrire (MenuTest1215Test).
- Prochaine étape : commit « rouge: » (M1 à M4), puis corrections dans BenTestActivity.kt, Robot.kt, Recette.kt.

## Conception
- M1 : le pli « Autres tests » (bentest_autres cliquable) disparaît ; chaque test a son bouton sur l'accueil.
  Le titre « Autres tests » reste en simple intitulé (tag bentest_autres, rien ne se plie) : six tests hors liste
  (BoutonMicroTest, MoteurSeulTest, MoteurSeul2Test, RetestCandidatsTest, RetestApresEclairTest, InAppDriverTest)
  le touchent encore ; toucher un intitulé ne fait rien, ils restent verts.
- M2 : `Robot.subset` retire aussi les ids de `verts-avant.txt` (sauf « ouverture », nécessaire aux étapes suivantes).
- M3 : `Robot.nettoyerUneFois` au démarrage : récolte des verts (derniere.tsv, carnets, zips), puis effacement
  de filesDir/bentest (sauf volume.txt) et des zips de rapport ; marqueur `nettoye-35.txt`.
- M4 : `BenTestVersion.NUMERO = 35`, TITRE « BenStudio Test v35 ».

## Hors liste
- `app/src/main/assets/changelog.txt` (app/src/main interdit) : la ligne du changelog v35 n'est pas écrite.
