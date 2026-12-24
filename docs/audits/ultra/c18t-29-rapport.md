# C18T-29 : tuto, coches, pads et reprise (rapport)

Base : `eq/c18t-53` af000d455 ; fusionnées : `eq/c18t-26`, 27, 34, 37, 65, 72, 80 et l'intégration 9b03ff265. Branche : `eq/c18t-29`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-29.md`.

tests: *C18t29AcidTest *C18t29DouxTest *C18t29NiveauTest *C18t29RetourTest *C18t29CopieTest *C18t29ListeTest *Tour9TutoFinishedOpensTest
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/tuto/TutoResume.kt app/src/test/java/com/pocketstudio/app/acid/C18t29AcidTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t29DouxTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t29CopieTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t29ListeTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t29NiveauTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t29RetourTest.kt docs/decisions/c18t-29.md project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoPlay.kt project-model/src/main/resources/i18n/ar/c18t_29.json project-model/src/main/resources/i18n/ar/tuto.json project-model/src/main/resources/i18n/de/c18t_29.json project-model/src/main/resources/i18n/de/tuto.json project-model/src/main/resources/i18n/en/c18t_29.json project-model/src/main/resources/i18n/en/tuto.json project-model/src/main/resources/i18n/es/c18t_29.json project-model/src/main/resources/i18n/es/tuto.json project-model/src/main/resources/i18n/hi/c18t_29.json project-model/src/main/resources/i18n/hi/tuto.json project-model/src/main/resources/i18n/id/c18t_29.json project-model/src/main/resources/i18n/id/tuto.json project-model/src/main/resources/i18n/it/c18t_29.json project-model/src/main/resources/i18n/it/tuto.json project-model/src/main/resources/i18n/ja/c18t_29.json project-model/src/main/resources/i18n/ja/tuto.json project-model/src/main/resources/i18n/ko/c18t_29.json project-model/src/main/resources/i18n/ko/tuto.json project-model/src/main/resources/i18n/nl/c18t_29.json project-model/src/main/resources/i18n/nl/tuto.json project-model/src/main/resources/i18n/pl/c18t_29.json project-model/src/main/resources/i18n/pl/tuto.json project-model/src/main/resources/i18n/pt-BR/c18t_29.json project-model/src/main/resources/i18n/pt-BR/tuto.json project-model/src/main/resources/i18n/tr/c18t_29.json project-model/src/main/resources/i18n/tr/tuto.json project-model/src/main/resources/i18n/zh-CN/c18t_29.json project-model/src/main/resources/i18n/zh-CN/tuto.json project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18t29ModeleTest.kt app/src/test/java/com/pocketstudio/app/tuto/Tour9TutoFinishedOpensTest.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/TutoLot4Test.kt

## Défauts

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-tuto-01 | gravité: moyen
corrige: C18-tuto-02 | gravité: moyen
corrige: C18-tuto-03 | gravité: moyen
corrige: V1-008 | gravité: moyen
corrige: V1-115 | gravité: moyen
corrige: V1-117 | gravité: moyen
corrige: V1-118 | gravité: moyen
corrige: V1-119 | gravité: moyen
corrige: V1-021 | gravité: moyen
corrige: V1-024 | gravité: moyen
corrige: C18-tuto-09 | gravité: mineur

Phrases d'acceptation :

- C18-tuto-01 : « quand le tuto me dit « Bravo, fini », aucun écran ne me propose plus de le reprendre. » (C18t29NiveauTest#coursFiniSelonLePanneauNestPlusEnCoursAilleurs, #coursFiniNeSeReprendPlus)
- C18-tuto-02 : « quand je change de niveau, je reste dans le chapitre où j'étais. » (C18t29NiveauTest#passerEnProGardeLaPlace)
- C18-tuto-03 : « une étape n'est cochée que si ce qu'elle demande à mon niveau est vraiment dans mon morceau. » (C18t29NiveauTest#unMorceauDeLigneNestPasLaLigneEnPro ; modèle : C18t29ModeleTest#unCoupFortNEstPasLeCoupDouxDemandeEnPro)
- V1-008 : « Je commence un tuto neuf : aucun chapitre n'est coché tant que je n'ai rien fait. » (C18t29ListeTest#unTutoNeufNaAucunChapitreCoche, C18t29NiveauTest#unTutoCommenceNaRienDeFait)
- V1-115 : « Avec un morceau vide, le chapitre du partage reste à faire : « Bravo » n'apparaît qu'avec un vrai morceau. » (modèle : C18t29ModeleTest#unMorceauVideNeFinitPasLePartage)
- V1-117 : « Le tuto demande le pad du shaker : je remplis le pad Shaker, l'étape est validée. Pareil pour bois et congas. » (modèle : C18t29ModeleTest#lePadNommeParLaConsigneValideLEtape et les autres tests de pads de cette classe ; appli : C18t29NiveauTest#revenirAuxCongasGardeLeBoisCoche, #lesCongasEnCoursNeCochentPasLeBois)
- V1-118 : « Je reprends l'étape rappelée à la fin : la partie à corriger s'ouvre, ici Groove, avec le Charley visible. » (C18t29RetourTest#lEtapeRappeleeOuvreLaBoucleACorriger, #lEtapeRappeleeOuvreSaPartie)
- V1-119 : « Je touche « Y aller » : les cases à écrire sont visibles et entourées. » (C18t29AcidTest#yAllerEntoureLesCasesAEcrire)
- V1-021 : « À l'étape d'adoucir, je règle plusieurs coups en un seul geste, et des coups forts restent dans le rythme. » (C18t29DouxTest#unSeulGesteAdoucitToutesLesCasesDemandees, #unCoupSurChaquePadATousDoux ; modèle : C18t29ModeleTest#uneLigneTouteDouceNeDemandePasDAdoucirToutesSesCases)
- V1-024 : « Au chapitre « Les stabs de piano », la piste créée porte un son de piano et je l'entends. » (modèle : C18t29ModeleTest#laPisteDesStabsDePianoEstUnPiano)
- C18-tuto-09 : « la copie d'un morceau en tuto reprend au même chapitre que l'original ; « La version d'avant la séance » garde le mode et le tuto, sans cocher une étape qui n'est pas dans ce morceau-là. » (C18t29CopieTest#laCopieDunMorceauEnTutoGardeSonTuto, #laVersionDAvantLaSeanceGardeSonModeEtSonTuto, #laVersionDAvantLaSeanceNeCochePasCeQuElleNaPas)

Déjà fait : dans V1-117, « Y aller » ouvrait déjà le pad des pointillés (C18t29NiveauTest#yAllerOuvreLePadDesPointilles, vert d'emblée, gardé en couverture). C18t29NiveauTest#unTutoCommenceNaRienDeFait est entré avec la correction, sans rouge montré : c'est une couverture, la preuve de V1-008 est C18t29ListeTest#unTutoNeufNaAucunChapitreCoche. Les tests `control_…` sont verts par nature. Le reste était rouge.

## Chemins

chemin: liste des tutos, tuto neuf | test: C18t29ListeTest#unTutoNeufNaAucunChapitreCoche
chemin: tuto commencé sur un morceau vide, 2 niveaux, tous les styles | test: C18t29NiveauTest#unTutoCommenceNaRienDeFait
chemin: panneau « Bravo, fini », puis les autres écrans | test: C18t29NiveauTest#coursFiniSelonLePanneauNestPlusEnCoursAilleurs
chemin: morceau rouvert après la fin du tuto | test: C18t29NiveauTest#coursFiniNeSeReprendPlus
chemin: panneau du tuto, « Passer en Pro » en chemin | test: C18t29NiveauTest#passerEnProGardeLaPlace
chemin: la même, un morceau de ligne écrit en Facile | test: C18t29NiveauTest#unMorceauDeLigneNestPasLaLigneEnPro
chemin: grille de batterie, « Y aller » vers le pad des pointillés | test: C18t29NiveauTest#yAllerOuvreLePadDesPointilles
chemin: grille de batterie, retour aux congas passées, bois déjà coché | test: C18t29NiveauTest#revenirAuxCongasGardeLeBoisCoche
chemin: grille de batterie, congas d'une mesure passées à deux | test: C18t29NiveauTest#lesCongasEnCoursNeCochentPasLeBois
chemin: fin du tuto, étape rappelée, boucle à corriger | test: C18t29RetourTest#lEtapeRappeleeOuvreLaBoucleACorriger
chemin: fin du tuto, étape rappelée d'une partie nommée | test: C18t29RetourTest#lEtapeRappeleeOuvreSaPartie
chemin: « Chapitres » en chemin, la partie montrée ne bouge pas | test: C18t29RetourTest#control_unChapitreChoisiEnCheminLaisseLaPartie
chemin: 303, « Y aller » | test: C18t29AcidTest#yAllerEntoureLesCasesAEcrire
chemin: 303, « Y aller » sans case à écrire | test: C18t29AcidTest#control_sansCaseAEcrireLAnneauResteSurLeBouton
chemin: grille de batterie, bouton « Tous doux » | test: C18t29DouxTest#unSeulGesteAdoucitToutesLesCasesDemandees
chemin: vue d'un coup sur chaque pad, « Tous doux » | test: C18t29DouxTest#unCoupSurChaquePadATousDoux
chemin: Projets, copie d'un morceau en tuto | test: C18t29CopieTest#laCopieDunMorceauEnTutoGardeSonTuto
chemin: Projets, « La version d'avant la séance » | test: C18t29CopieTest#laVersionDAvantLaSeanceGardeSonModeEtSonTuto
chemin: la même, étapes absentes de ce morceau | test: C18t29CopieTest#laVersionDAvantLaSeanceNeCochePasCeQuElleNaPas

Chemins du modèle, prouvés dans `project-model` par C18t29ModeleTest : pads nommés, pads de secours et lignes qui se partagent des cases (V1-117), partage d'un morceau vide (V1-115), son des stabs (V1-024).

## Tests anciens qui exigeaient un défaut corrigé

Tous deux partageaient un morceau VIDE et attendaient l'étape cochée. V1-115 (C18t29ModeleTest#unMorceauVideNeFinitPasLePartage) les remplace sur ce point. Le chef les a mis dans la liste du lot, pour une ligne chacun ; ils partagent maintenant un vrai morceau, toutes leurs vérifications sont gardées, et ils sont verts (65a0b76b2) :

- `TutoLot4Test#noStepIsTickedOnTheUsersWordWhenItCanBeChecked` (project-model, ligne 118) : `target.song` au lieu de `target.blank()`.
- `Tour9TutoFinishedOpensTest#theShareThatFinishesTheCourseOpensTheEndCard` (appli, ligne 65) : `MutableStateFlow<Project>(target.song)` au lieu de `target.blank()`.

## Preuves

- Rouge puis vert : c15bbe7c5 puis dc40eb7a8 ; fc04b5bc4 puis 290f7d5cb et 3bfa1207b ; c8180520b puis 28a8bfdb6 ; 440f9dcf1 et 44ef435a9 puis 71b8e7e96 ; eccb18073 puis 2261e3625 ; 1d850463e puis 602ab5ac7 ; 081dab34a puis e0e512ec5.
- Six relectures neuves ou de suite : 477cb32f9 (2 graves), 28a8bfdb6 (1 grave), a5657deae (0 grave, 3 moyens), 2261e3625 (1 grave), 602ab5ac7 (1 grave), e0e512ec5 (0 bloquant, 0 grave, 3 mineurs, écrits dans les restes). Tous les graves sont corrigés avec leur test rouge d'abord ; plusieurs venaient de V1-117, où deux lignes de batterie partagent des cases.
- V1-024 : une première correction dans `StyleRecipes.kt` cassait d'autres tests ; le fichier est rendu tel quel, le piano n'est posé que dans le tuto.
- Tout ce qui suit est joué sur e0e512ec5 ; après lui, les fusions de 27, 34 et 37 n'ont changé que des documents.
- Puis 134fa6a96 prend la tête de 26 (paquet 50) : de neuf ici, le seul code du lot 15 (Pad Live) ; un conflit dans `PadLiveScreen.kt`, deux déclarations identiques dans un autre ordre. Rejoués sur 134fa6a96 : `:project-model:test` entier, le paquet `tuto`, C18t15*, C18t29*, C18t53* : 2950 tests, 3 rouges, les mêmes (TutoLot4Test, Tour9TutoFinishedOpensTest, I18nCatalogTest). Garde-transverse et self-test n'ont pas été rejoués après cette fusion.
- Puis 65a0b76b2, les deux lignes de tests ci-dessus : TutoLot4Test, Tour9TutoFinishedOpensTest et C18t29* : 67 tests, tous verts ; balayage complet du tuto rejoué : 0 chapitre bloqué, 0 grave, mêmes finitions (8, 5, 18). Aucun code de l'appli changé.
- `:project-model:test` entier, sur e0e512ec5 : 2059 tests, 2 rouges (TutoLot4Test, vert depuis 65a0b76b2, et I18nCatalogTest, dits plus haut et plus bas), 1 sauté.
- Paquets `tuto`, `acid`, `rhythm` et `projects` de l'appli, sur e0e512ec5 : 1583 tests, 91 sautés, 9 rouges : Tour9TutoFinishedOpensTest (vert depuis 65a0b76b2) et 8 hérités.
- Balayage complet du tuto (`scripts/bench/tuto-sweep.sh`) : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, comme à la fin de C18T-53.
- garde-transverse : 48 classes, 757 tests de l'appli, verte ; sa partie langues est rouge pour le seul I18nCatalogTest, d'où son code de sortie 1.
- `scripts/bench/selftest.sh` sur 8a5b667f3 (même code) : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Écrans regardés, non commités : l'anneau de la 303 et le bouton « Tous doux ».

## Clés orphelines

- « Presque fini ! » : retirée des 14 `tuto.json`, avec l'accord du chef. Aucune clé orpheline de ce lot.
- `I18nCatalogTest#noTranslationIsLeftUnused` reste rouge pour 12 clés d'autres lots : accueil « Mise à jour impossible : %s », rythme « Pad %d : qu'est-ce que tu mets dessus ? », audio « Enregistrée à %1$d BPM… », mixeur « erreur de lecture ou de réseau » et « erreur de réseau », enregistrement « Recaler sur le tempo (%d BPM) », trois de `padlive`, une de `ultra1z1`, une de `ultra2z5`, une de `tour10mots`.

## Rouges hérités

- Vus ici et déjà rouges sur la base avant mon premier commit (586cf72fb) : C18t65KitTest (aLongKitNameIsNotCutInTheMiddleOfAWord, aLongKitNameOfOneWordSaysItGoesOn, theTileOfAPackOfAVeryLongNameIsMarked) et T4PadNamesClearOfFxTest (frenchSimpleAt200, polishAt130, polishAt200, englishSimpleAt130, englishSimple). WhereUsedBadgeTest#eachTileSaysWhereItsPieceServesTheLatestFirst y était rouge aussi.
- I18nCatalogTest#noTranslationIsLeftUnused : voir ci-dessus.
- Annoncés par la consigne, non rejoués un par un : F58HindiSimpleTest, AccessibilityScanTest (mixer_export), RepRestesCWordsTest#noFrenchWordIsDead, RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText, Tour8KeyboardBigFontTest#phone360At200, Oracles1215Test (R5_p_g2_vide et R5_p_g10_vide).

## Non prouvé, restes

- Aucun essai sur téléphone : tests JVM, moteur remplacé.
- V1-117, congas d'une mesure sur le pad 10, étape passée sans la finir, puis boucle doublée à une autre étape : les cases sont celles du bois, son étape se coche sans lui. Au retour, suivre les pointillés donne quand même les deux lignes.
- V1-117, bois coché puis effacé, congas écrites ensuite sur une mesure et doublées : les pointillés passent au pad 14 (rare, né de ce lot).
- V1-117, pointillés pas redessinés à chaque coup posé (`AppRoot.kt`, vers 2559, interdit à ce lot) : charley commencé sur 13, l'écran garde 5 jusqu'à la validation ; la ligne finie sur 13 est validée. Lu dans le code, pas vu à l'écran.
- V1-117, bois validé sur un pad de secours, puis shaker ou congas vidés ou déplacés : le bois n'est plus reconnu.
- V1-117, shaker à demi effacé sur 13 : l'étape de percussion suivante barre ce qui en reste.
- V1-117, une ligne incomplète dont chaque case est aussi une case de la suivante compte comme son début.
- V1-115 : morceau vide partagé une fois, puis un seul coup posé : le partage se coche.
- V1-021, étape Pro `velocity:hat` (deep_house, jump_up, synthwave) : si un contretemps est déjà sur « Doux », « Tous doux » ne valide pas l'étape et reste affiché sans effet ; il faut remettre ce contretemps en « Fort » (`TutoChecks.kt`, vers 1007 et 1242). Lu dans le code par la relecture.
- V1-118 et V1-119 : « Charley visible » et le trajet entier du bouton « Y aller » de la 303 ne sont pas testés de bout en bout.
