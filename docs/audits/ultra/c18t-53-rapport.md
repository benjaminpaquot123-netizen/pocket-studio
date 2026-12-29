# C18T-53 : tuto, textes et place du panneau (rapport)

Base : `eq/c18t-55` 3e5a6f781 ; fusionnées : `eq/c18t-31`, 51, 60, 62, 64, 66 et 70. Branche : `eq/c18t-53`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-53.md`.

tests: *C18t53AddPartsTest *C18t53TutoAppTest *C18t53TutoPanelTest *C18t53TutoRollTest *C18t53TutoWordsTest
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/test/java/com/pocketstudio/app/tuto/C18t53AddPartsTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoAppTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoPanelTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoRollTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t53TutoWordsTest.kt docs/decisions/c18t-53.md project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/resources/i18n/ar/c18t_53.json project-model/src/main/resources/i18n/de/c18t_53.json project-model/src/main/resources/i18n/en/c18t_53.json project-model/src/main/resources/i18n/es/c18t_53.json project-model/src/main/resources/i18n/hi/c18t_53.json project-model/src/main/resources/i18n/id/c18t_53.json project-model/src/main/resources/i18n/it/c18t_53.json project-model/src/main/resources/i18n/ja/c18t_53.json project-model/src/main/resources/i18n/ko/c18t_53.json project-model/src/main/resources/i18n/nl/c18t_53.json project-model/src/main/resources/i18n/pl/c18t_53.json project-model/src/main/resources/i18n/pt-BR/c18t_53.json project-model/src/main/resources/i18n/tr/c18t_53.json project-model/src/main/resources/i18n/zh-CN/c18t_53.json project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18t53TutoChecksTest.kt docs/audits/ultra/c18t-53-rapport.md docs/audits/ultra/c18t-53-relecture.md
controle: c53/a | code testé: af000d4551fa0cbb99f325d8fe51dc77c1116bc0 | bloqués: 0 | graves neufs: 0
controle: c53/b | code testé: af000d4551fa0cbb99f325d8fe51dc77c1116bc0 | bloqués: 1 | graves neufs: 1

## Défauts

corrige: V1-263 | gravité: mineur
corrige: V1-256 | gravité: mineur
corrige: V1-260 | gravité: mineur
corrige: V1-267 | gravité: mineur
corrige: V1-130 | gravité: mineur
corrige: V1-255 | gravité: mineur
corrige: V1-199 | gravité: mineur
corrige: V1-129 | gravité: mineur
corrige: V1-257 | gravité: mineur
corrige: V1-262 | gravité: mineur
corrige: V1-264 | gravité: mineur
corrige: V1-261 | gravité: mineur
corrige: V1-266 | gravité: mineur
corrige: V1-258 | gravité: mineur
corrige: V1-259 | gravité: mineur
corrige: V1-114 | gravité: mineur

Aucun « déjà fait » : les seize étaient rouges. V1-114 (gêne) n'est pas dans la fiche, il vient du message d'ouverture.

Phrases d'acceptation :

- V1-263 : « J'ai une partie en trop au début : le tuto la nomme et propose de la retirer. » (C18t53TutoWordsTest#aPartTooManyAtTheStartIsNamedWithTheWayToRemoveIt)
- V1-256 : « La dernière case de la 303 est fausse : le tuto la signale et attend avant “Bravo”. » (C18t53TutoChecksTest#aNoteOnACellLeftEmptyIsSaidAndAwaited)
- V1-260 : « Je pose le clap “discret” à 100 % : le tuto me dit de baisser sa force. » (C18t53TutoChecksTest#aDiscreetClapAtFullStrengthIsNotRightYet)
- V1-267 : « Je finis la première piste : la leçon écrit “1 piste sur 2”. » (C18t53TutoWordsTest#theFirstStripSentIsCountedInTheLesson)
- V1-130 : « Je réussis une étape : sous “Bravo”, le texte parle de cette étape seulement. » (C18t53TutoWordsTest#theStepSkippedBeforeIsSaidNoMoreUnderBravo)
- V1-255 : « Je touche “Suivant” trop tôt : l'avertissement se lit en entier, jusqu'à “Suivant”. » (C18t53TutoAppTest#nextTooSoonIsReadWholeUnderTheTitle)
- V1-199 : « “Montre-moi” finit sur le tempo : un message dit “À toi : règle-le maintenant”. » (C18t53TutoWordsTest#theTempoShownIsHandedOverAsTheTempo)
- V1-129 : « La consigne du kick se lit en entier et les deux rangées de cases restent visibles. » (C18t53TutoAppTest#theKicksWordsAndItsTwoRowsAreInSight)
- V1-257 : « Je pose les 4 notes : la consigne passe à “Copier”. » (C18t53TutoPanelTest#theMotifWrittenTheWordsAskForCopy)
- V1-262 : « L'avertissement s'affiche : le titre de l'étape et la flèche pour replier restent visibles. » (C18t53TutoAppTest#nextTooSoonIsReadWholeUnderTheTitle)
- V1-264 : « Il reste 45 étapes : la fin du tuto écrit combien, au lieu de “Presque fini”. » (C18t53TutoPanelTest#theEndSaysHowManyStepsAreLeft)
- V1-261 : « Dans l'encadré du Bravo, la dernière ligne visible se lit en entier. » (C18t53TutoPanelTest#bravosLastLineInSightIsWhole)
- V1-266 : « Je finis la mesure 3 : la grille défile et la mesure 4 à faire est visible. » (C18t53TutoRollTest#theBarWrittenTheNextOneToWriteComesInSight)
- V1-258 : « La consigne nomme la couleur de la croix et la mesure exactement comme je les vois. » (C18t53TutoRollTest#theNoteToEraseIsCrossedInRed)
- V1-259 : « Le tuto demande une partie : un bouton porte exactement ce nom. » (C18t53TutoWordsTest#theEndingAskedForIsTheIntroButtonWhenNoEndPartExists)
- V1-114 : « Je touche “Y aller” : “+ B · Intro” se voit en entier au-dessus du tuto. » (C18t53AddPartsTest#theSecondPartIsWholeOverThePanelAt200)

## Chemins

chemin: leçon du morceau, une partie en trop avant la première | test: C18t53TutoWordsTest#aPartTooManyAtTheStartIsNamedWithTheWayToRemoveIt
chemin: morceaux du cours, sans partie en trop | test: C18t53TutoWordsTest#noCourseSongIsSaidToHaveAPartTooMany
chemin: leçon d'effets, première piste réglée | test: C18t53TutoWordsTest#theFirstStripSentIsCountedInTheLesson
chemin: la même, panneau replié | test: C18t53TutoPanelTest#theStripsDoneAreCountedOnTheFoldedLine
chemin: étape passée, puis étape suivante réussie | test: C18t53TutoWordsTest#theStepSkippedBeforeIsSaidNoMoreUnderBravo
chemin: panneau du tuto, « Suivant » trop tôt | test: C18t53TutoAppTest#nextTooSoonIsReadWholeUnderTheTitle
chemin: démo du tempo, sa fin | test: C18t53TutoWordsTest#theTempoShownIsHandedOverAsTheTempo
chemin: la même, mots du panneau | test: C18t53TutoPanelTest#theTempoHandedOverNamesWhatToSet
chemin: grille de batterie, étape du kick | test: C18t53TutoAppTest#theKicksWordsAndItsTwoRowsAreInSight
chemin: panneau déplié, motif posé | test: C18t53TutoPanelTest#theMotifWrittenTheWordsAskForCopy
chemin: panneau du tuto, titre et flèche sous l'avertissement | test: C18t53TutoAppTest#nextTooSoonIsReadWholeUnderTheTitle
chemin: fin du tuto, étapes restantes | test: C18t53TutoPanelTest#theEndSaysHowManyStepsAreLeft
chemin: encadré « Bravo » | test: C18t53TutoPanelTest#bravosLastLineInSightIsWhole
chemin: piano roll, fin d'une mesure | test: C18t53TutoRollTest#theBarWrittenTheNextOneToWriteComesInSight
chemin: piano roll, note à effacer | test: C18t53TutoRollTest#theNoteToEraseIsCrossedInRed
chemin: leçon du morceau, partie « Fin » absente | test: C18t53TutoWordsTest#theEndingAskedForIsTheIntroButtonWhenNoEndPartExists
chemin: Session, « Y aller » vers la deuxième partie, 100 % | test: C18t53AddPartsTest#theSecondPartIsWholeOverThePanelAt100
chemin: la même, 130 % | test: C18t53AddPartsTest#theSecondPartIsWholeOverThePanelAt130
chemin: la même, 200 % | test: C18t53AddPartsTest#theSecondPartIsWholeOverThePanelAt200
chemin: panneau du tuto, retour à l'étape après l'avertissement | test: C18t53TutoWordsTest#theWarningGoesOnceTheUserIsBackOnTheStep
chemin: tempo à régler, après un changement de niveau | test: C18t53TutoWordsTest#theTempoHandedOverIsStillSaidAfterTheLevelChanges
chemin: tempo à régler, panneau replié | test: C18t53TutoPanelTest#theTempoLeftToSetIsSaidOnTheFoldedLine
chemin: partie en trop, panneau replié | test: C18t53TutoPanelTest#thePartTooManyIsNamedOnTheFoldedLine
chemin: leçon du morceau, consigne sans partie « Fin », 14 langues | test: C18t53TutoPanelTest#theInstructionAsksForNoEndPartNoButtonMakes
chemin: leçon du morceau, partie « Fin » présente ou non | test: C18t53TutoWordsTest#theSongStepSaysWhetherAnEndPartExistsAndWhichPartIsTooMany

Deux chemins du modèle, prouvés dans `project-model` : une note sur une case à laisser vide (C18t53TutoChecksTest#aNoteOnACellLeftEmptyIsSaidAndAwaited), les mesures ajoutées après la ligne demandée (#theBarsAfterTheLineAskedStayTheUsers).

## Preuves

- Rouge puis vert : db5580ec puis f30f7e71 ; cfa44914 puis b50c6a62 ; f783cdf6 puis ea4a2a5d ; fbc16132 puis 356a485f et bfbe5fc1. Le « vert » f30f7e71 est entré sans ses deux textes traduits, ajoutés dans b50c6a62.
- V1-114 : rouge à 200 % (74 px du bouton visibles sur 86), pas à 100 % ni 130 %.
- Une première relecture neuve (sur bfbe5fc1) a trouvé 1 grave et 3 moyens, tous réparés : l'avertissement restait après le retour à l'étape ; « règle-le maintenant » et la partie en trop ne se lisaient pas panneau replié ; la consigne demandait encore « Fin ». Rouge 7119e365, puis vert cf12c508.
- Faute de ma main vue par un test ancien : la page montait 300 px trop haut et « Ajouter : » sortait de l'écran pendant « Montre-moi » (T9F034DemoShowsThePartMadeTest, rouge avec ce lot). Réparée dans cf12c508 : la page ne monte que du strict manque.
- Autre faute de ma main : un texte traduit passé par une constante (I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource). Réparée dans d80d04ed.
- Sur cf12c508 : tout le paquet `tuto` et 24 classes d'ailleurs, 1259 tests de l'appli, 0 rouge, 224 sautés. d80d04ed n'écrit que le même texte en toutes lettres ; ce grand passage n'a pas été rejoué dessus.
- Sur d80d04ed : les cinq classes C18t53 de l'appli vertes ; `:project-model:test` entier, 1992 tests, 1 rouge (`noTranslationIsLeftUnused`, voir plus bas), 1 sauté.
- Sur d80d04ed : garde-transverse, 48 classes, 757 tests de l'appli, verte ; sa partie langues est rouge pour ce même seul rouge, d'où son code de sortie 1.
- Balayage complet du tuto (`scripts/bench/tuto-sweep.sh`) sur d80d04ed : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe (référence d'avant le lot : 8, 5 et 19).
- `scripts/bench/selftest.sh` sur e444c484 (même code) : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Écrans regardés, non commités : boutons d'ajout à 100, 130 et 200 % ; croix rouge ; kick en français à 100 et 130 % et en allemand ; avertissement en français à 100 et 130 % et en allemand à 130 % ; panneau replié avec une partie en trop, à 100 et 130 %.

## Clés orphelines

- « Presque fini ! » (`tuto.json`, 14 langues) : plus montrée depuis V1-264. Fichier hors liste : au chef de la faire retirer. Aucune autre clé orpheline de ce lot.

## Rouges hérités, vus ou annoncés

- `I18nCatalogTest#noTranslationIsLeftUnused` : 14 clés, dont 13 d'autres lots et « Presque fini ! » de celui-ci.
- Annoncés ou vus sur les bases, hors des classes rejouées en fin de lot ou non réparés ici : F58HindiSimpleTest, AccessibilityScanTest (mixer_export), RepRestesCWordsTest#noFrenchWordIsDead, RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText, Tour8KeyboardBigFontTest#phone360At200, Oracles1215Test (R5_p_g2_vide et R5_p_g10_vide), RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds.

## Non prouvé, restes

- Aucun essai sur téléphone : tests JVM, moteur remplacé.
- V1-258 : la couleur est corrigée ; le numéro de mesure faux dont parle la phrase n'a pas été retrouvé.
- V1-129 : à partir de 150 % de taille de texte, « Lire la suite » reste, comme avant.
- V1-266 : note posée dans le désordre ou annulée, la grille ne défile pas ; un doigt posé pendant le défilement l'arrête.
- V1-255 : un second « Suivant » passe toujours, même après une retouche encore fausse : pas de second avertissement. Si la langue change pendant l'avertissement, il reste dans l'ancienne jusqu'à l'étape suivante.
- V1-263 : une partie en trop sans nom n'est pas signalée.
- V1-264 : le nombre d'étapes qui restent peut se lire deux fois sur la même fin.
- V1-260 : seules les cases que le cours veut douces sont vérifiées ; un « discret » que le cours lui-même joue fort ne bloque pas.
- V1-114 : la place gardée est fixe (144 dp) et ne sert qu'à partir de 150 %.

## Sièges de contrôle du tuto (2026-12-24, PRÉPA-50) : un chapitre bloqué

Deux débutants neufs (sous-agents neufs, chacun avec sa seule fiche) ont joué le tuto sur af000d4551. Self-test du banc vert avant (343 verts, 0 rouge, 110 sautés).

`c53/a` (Boom bap) : « Bravo » atteint, 0 chapitre bloqué, 0 grave. Moyens : chapitre 12, « Accords » redemandé ; « Écouter ton résultat » joue le refrain en boucle.

`c53/b` (Acid house) : **tuto non fini, chapitre 2 (la 303) bloqué, un bloquant neuf**.
1. **Neuf, apporté par ce lot (V1-256)** : « cases à vider : 5 10 ». Une note de trop retient maintenant l'étape, mais le débutant ne trouve pas comment vider une case : 13 touches font le tour des notes sans jamais donner « – », et l'aide de la grille ne le dit pas. Les notes en trop viennent ici de « Écris-moi une ligne », le bouton que « Je le fais » entoure. Contre-preuve : `c48/b`, sans ce lot, finit la même étape (écran 152, « Bravo, chapitre fini ! ») avec une note jouée sur la même case 5, que la ligne demandée laisse vide. Dans le code : `TutoChecks.acidMatches` exige `acidExtra` vide, et `acidCellTap` (`AcidScreen.kt:325`) n'offre aucun silence. D'après le code, la puce « Note » sous la grille vide la case ; le siège ne l'a pas trouvée.
2. Antérieur : « Montre-moi » montre la ligne puis l'efface. Antérieur aussi : « Écris-moi une ligne » écrit une ligne refusée. Le siège les note « mission-impossible » parce que l'étape reste bloquée par le point 1 ; sans le lot, ils se contournent (siège témoin sur `2d6182eeff`, rapport du lot 48).
3. Antérieur : tempo, 120 demandé et 130 attendu (grave, contourné en 28 gestes ; `tutos/acid_house.json:26`, `StyleRecipes.kt:448`).

Le lot n'entre donc pas en l'état : la ligne `controle:` de `c53/b` le dit, et le pré-vol doit le refuser. Après réparation, le siège est à rejouer.

Écarts de méthode : `c53/a` a envoyé à deux dans la même réponse les gestes 1, 5-6 et 75-76 ; `c53/b` les gestes 19-21 et 83-84.

Balayage du robot (`scripts/bench/tuto-sweep.sh`, même code, 2026-12-24) : 0 grave ; lignes de finition : validation 8, text 5, screen 18.
