# Lot MENU-TEST-1215 : rapport

## Reprise
- Fait : rouge 251f42be, vert e92a2600 ; relecture 1 (1 grave : ordre des sources) → rouge 9806e387, vert b4148764.
- Garde-transverse VERT sur b4148764 (14 classes, 550 tests) ; self-test `--cas` vert ; pré-vol : `:project-model:test` vert, garde-classes (32 classes + MenuTest1215Test) vert.
- Relecture 2 : pas de bloquant (fichier relecture). Lot fini.

## Conception
- M1 : le pli « Autres tests » (bentest_autres cliquable) disparaît ; chaque test a son bouton sur l'accueil.
  Le titre « Autres tests » reste en simple intitulé (tag bentest_autres, rien ne se plie) : six tests hors liste
  (BoutonMicroTest, MoteurSeulTest, MoteurSeul2Test, RetestCandidatsTest, RetestApresEclairTest, InAppDriverTest)
  le touchent encore ; toucher un intitulé ne fait rien, ils restent verts.
- M2 : `Robot.subset` retire aussi les ids de `verts-avant.txt` (sauf `Retest.PREALABLES`, « ouverture », nécessaire aux étapes suivantes).
- M3 : `Robot.nettoyerUneFois` au démarrage : récolte des verts (zips du plus vieux au plus récent, carnet-avant.tsv,
  derniere.tsv, carnet.tsv : le plus récent gagne), puis effacement de filesDir/bentest (sauf volume.txt, bulle.txt,
  verts-avant.txt), des zips de rapport et de filesDir/moteur-seul/rapport.tsv ; marqueur `nettoye-35.txt`.
- M4 : `BenTestVersion.NUMERO = 35`, TITRE « BenStudio Test v35 ».

## Hors liste
- `app/src/main/assets/changelog.txt` : écrit après complément de fiche du chef (4 lignes ; RecetteRepriseTest + LogicTest verts, garde-transverse VERT).
  Texte prêt (première ligne) : « BenStudio Test v35 : la cymbale à sa place, le remix plus clair. Léodagan : « J'ai toujours eu du bol avec l'aléatoire, moi. » »
  (la réplique est bien dans docs/KAAMELOTT.md, l. 18 ; RecetteRepriseTest.versionAndChangelog lit ce fichier).
- Les sous-écrans « Écoute au micro » (consentement) et « Retester les corrections » (liste à cocher) restent :
  un bouton les ouvre depuis l'accueil, sans pli ; BoutonMicroTest, RetestCandidatsTest et RetestApresEclairTest (hors liste) en dépendent.

## Tests anciens remplacés (cités)
- MenusV19Test.theHomeSaysWhyWhatIsLeftAndHasOneMainButton : « replié par défaut, déplié par un toucher » → tout visible sans toucher.
- MenuUniqueTest.oneMenuAtTheEntry : le toucher sur bentest_autres est retiré.
- VersionUniqueTest : « no NUMERO constant » et « TITRE == BenStudio Test ${VERSION_NAME} » → une seule NUMERO, dans BenTestVersion ; TITRE == « BenStudio Test v${NUMERO} » ; la ligne Version du rapport lit toujours versionName.
- RecetteRepriseTest.versionAndChangelog : le titre attendu devient « BenStudio Test v35 ».

## Mineurs laissés (relectures)
- Une mise à jour en plein passage v34 puis « Reprendre » : le passage interrompu est effacé (cas rare, voulu par M3).
- M2 filtre les verts d'avant pour tous les passages (pas seulement « Tout tester »).
- Un rouge v34 seulement dans un zip exporté peut perdre contre un vert v33 de carnet-avant (ordre de la fiche).

## Rouge de paquet (CI 1175) : changelog hindi
- Cause : changelog.txt passé en v35, changelog.hi.txt resté en v26 → l'hindi retombait sur le français
  (AideRestes1RecetteHindiTest.hindiShowsTheHindiChecklistAndChangelog). Seule autre langue : aucune (changelog.hi.txt seul).
- Rouge prouvé sur 03f8f920 (merge de ccr-80af1a1b-mn0wec) par le test ciblé ; vert : changelog.hi.txt en v35.
- Classe absente de garde-classes.txt : à y ajouter (hors liste).
