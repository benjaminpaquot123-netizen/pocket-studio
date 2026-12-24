# C18T-31 : écran des pads en direct (rapport)

Base : `eq/base-c18t` ddcdae611, `eq/c18t-10` 8069dbc63 et `eq/c18t-20` 17e78667a fusionnées. Branche : `eq/c18t-31`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-31.md`.

tests: *C18t31LanguesCoupesTest *C18t31LiveAnnulerTest *C18t31LiveDeuxDoigtsTest *C18t31LiveFiltreTest *C18t31LiveGrosPadsTest *C18t31LiveMonteeTest *C18t31LiveMotsTest *C18t31LivePackTest *C18t31LivePadsEcranTest *C18t31LiveRepliTest *C18t31LiveSensTest *C18t31PadLiveCoucheTest
fichiers: app/src/main/java/com/pocketstudio/app/padlive/HeldFx.kt app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LanguesCoupesTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveAnnulerTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveDeuxDoigtsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveFiltreTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveGrosPadsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveMonteeTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveMotsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LivePackTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LivePadsEcranTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveRepliTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31LiveSensTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t31PadLiveCoucheTest.kt docs/decisions/c18t-31.md docs/audits/ultra/c18t-31-rapport.md docs/audits/ultra/c18t-31-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_20.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Défauts

corrige: C18-langues-03 | gravité: moyen
corrige: C18-live-55 | gravité: moyen
corrige: C18-live-56 | gravité: moyen
corrige: C18-live-57 | gravité: moyen
corrige: C18-live-59 | gravité: moyen
corrige: C18-langues-04 | gravité: moyen
corrige: C18-live-106 | gravité: mineur
corrige: C18-live-122 | gravité: mineur
corrige: C18-live-66 | gravité: mineur
corrige: C18-live-67 | gravité: mineur
corrige: C18-live-70 | gravité: mineur
corrige: C18-live-71 | gravité: mineur
corrige: C18-live-104 | gravité: mineur

V1-238 : fermé en faveur de C18-live-104 (décision du chef), non réparé à part.

Phrases d'acceptation :

- C18-langues-03 : « À 360 dp, dans chaque langue, je lis en entier le mot du pad (“boucle”, “coup”, “coup · 1”). » (C18t31PadLiveCoucheTest#theWordOfEachPadIsWholeInEveryLanguage)
- C18-live-55 : « “Annuler” parle de ma dernière action, même après “Gros pads”. » (C18t31LivePadsEcranTest#undoAfterBigPadsNamesTheRightThing)
- C18-live-56 : « “Annuler” reprend ce qu'il nomme ; si j'ai changé autre chose depuis, il ne parle plus du pack ni de la prise. » (C18t31LiveAnnulerTest#undoingThePackAfterAnEffectDoesNotTakeTheEffect)
- C18-live-57 : « Avec TalkBack, “Filtre”, “Roulement” et “Écho” s'allument et s'éteignent. » (C18t31LivePadsEcranTest#theFilterAndTheRollAnswerTalkBack)
- C18-live-59 : « En arabe aussi, le roulement sous mon doigt est celui qui joue. » (C18t31LiveSensTest#rightToLeftTheHeldRollIsTheOneUnderTheFinger)
- C18-langues-04 : « À 360 dp et taille normale, dans chaque langue, debout comme couché, je lis en entier le bouton rouge, et pendant la prise comment la finir. » (C18t31PadLiveCoucheTest#theRecordButtonAndItsEndAreWholeInEveryLanguage)
- C18-live-106 : « Je lis “boucle” en entier sur mes pads, sur un téléphone courant. » (C18t31LiveMotsTest#aLoopPadSaysBoucle)
- C18-live-122 : « “Annuler” après un pack n'apparaît que si le pack a vraiment posé ses pads. » (C18t31LivePackTest#aFailedPackIsNotOfferedBack)
- C18-live-66 : « Je tiens “Filtre” et je tapote “Roulement” : le filtre reste sous mon doigt, et tout revient quand je le lâche. » (C18t31LiveFiltreTest#theFiltersPanelStaysWhileItIsHeld)
- C18-live-67 : « J'arrête la lecture : “Montée” s'éteint avec le son. » (C18t31LiveMonteeTest#theRiserGoesOutWhenThePlaybackStops)
- C18-live-70 : « Tant que la “Montée” souffle, son bouton reste allumé, même effets repliés puis dépliés. » (C18t31LiveRepliTest#theRiserStaysLitOnceFoldedAndUnfolded)
- C18-live-71 : « Garder le doigt sur − ou + fait défiler le tempo dans Pad Live comme dans le Live. » (C18t31LiveRepliTest#theTempoHeldInPadLiveGoesOn)
- C18-live-104 : « La vitesse de “Roulement” que j'ai choisie reste, même après “Gros pads”. » (C18t31LiveGrosPadsTest#theRollChosenStaysAfterTheBigPads)

## Deux restes de PADLIVE-COUCHE

- Reste 1, tenté : debout, la ligne des deux prises reste visible (C18t31PadLiveCoucheTest#theLineOfBothTakesStaysStandingUp, #theLineDoesNotFlashWhilePlusFolds). Elle s'efface encore, comme avant et exprès (`saysTwoTakes`), pendant que « Plus » ou le défi est ouvert.
- Reste 2, tenté : « Acid-303-Loop » se lit en entier, ou finit par « … » sur un pad vraiment trop bas (C18t31PadLiveCoucheTest#noNameIsSlicedOnALowPad). Un long nom d'un seul mot était déjà propre : #noLongWordIsSlicedOnALowPad, vert d'emblée, reste comme garde.

## Chemins

chemin: Pad Live debout, mot du coin de chaque pad, chaque langue | test: C18t31PadLiveCoucheTest#theWordOfEachPadIsWholeInEveryLanguage
chemin: Pad Live, un pack posé, « Gros pads », puis « Annuler » | test: C18t31LivePadsEcranTest#undoAfterBigPadsNamesTheRightThing
chemin: Pad Live, un pack posé, un effet changé, puis « Annuler » | test: C18t31LiveAnnulerTest#undoingThePackAfterAnEffectDoesNotTakeTheEffect
chemin: Pad Live, une prise finie, un effet changé, puis « Annuler » | test: C18t31LiveAnnulerTest#undoingTheTakeAfterAnEffectDoesNotTakeTheEffect
chemin: Pad Live, une prise finie dont les pads s'écrivent juste après | test: C18t31LivePackTest#thePadsWrittenAfterATakeKeepItsQuestion
chemin: Pad Live, « Filtre » et « Roulement » au double toucher de TalkBack | test: C18t31LivePadsEcranTest#theFilterAndTheRollAnswerTalkBack
chemin: Pad Live, « Écho » au double toucher de TalkBack | test: C18t31LiveDeuxDoigtsTest#theEchoAnswersTalkBack
chemin: Pad Live, « Écho » éteint au second double toucher et par « Gros pads » | test: C18t31LiveDeuxDoigtsTest#theSecondDoubleTapAndTheBigPadsTurnTheEchoOff
chemin: Pad Live en arabe, « Roulement » tenu | test: C18t31LiveSensTest#rightToLeftTheHeldRollIsTheOneUnderTheFinger
chemin: Pad Live couché et debout, bouton rouge et prise en cours, chaque langue | test: C18t31PadLiveCoucheTest#theRecordButtonAndItsEndAreWholeInEveryLanguage
chemin: Pad Live, mot « boucle » d'un pad, français | test: C18t31LiveMotsTest#aLoopPadSaysBoucle
chemin: Pad Live, un pack qui échoue | test: C18t31LivePackTest#aFailedPackIsNotOfferedBack
chemin: Pad Live, « Filtre » tenu, « Roulement » tapoté | test: C18t31LiveFiltreTest#theFiltersPanelStaysWhileItIsHeld
chemin: Pad Live, lâcher « Filtre » après ce tapotement | test: C18t31LiveFiltreTest#theFilterComesBackAfterARollTappedMeanwhile
chemin: Pad Live, ■ pendant « Montée » | test: C18t31LiveMonteeTest#theRiserGoesOutWhenThePlaybackStops
chemin: Pad Live, effets repliés puis dépliés pendant « Montée » | test: C18t31LiveRepliTest#theRiserStaysLitOnceFoldedAndUnfolded
chemin: Pad Live, tempo, doigt gardé sur + | test: C18t31LiveRepliTest#theTempoHeldInPadLiveGoesOn
chemin: Pad Live, vitesse de « Roulement », puis « Gros pads » | test: C18t31LiveGrosPadsTest#theRollChosenStaysAfterTheBigPads
chemin: Pad Live debout, ligne des deux prises | test: C18t31PadLiveCoucheTest#theLineOfBothTakesStaysStandingUp
chemin: Pad Live debout, repli de « Plus » | test: C18t31PadLiveCoucheTest#theLineDoesNotFlashWhilePlusFolds
chemin: Pad Live, noms des pads bas en gros texte | test: C18t31PadLiveCoucheTest#noNameIsSlicedOnALowPad

## Preuves

- Rouge puis vert : 1fdd76a15, 9b5d5d8ab et 5e6f659d9 puis 06ce08a08. Une première relecture (sur 5c29f10a8) a trouvé un grave de ma main : les pads d'une perf, écrits juste après elle, effaçaient la question d'« Annuler ». Rejoué rouge, puis réparé dans 9db51831a, avec un pack d'un seul pad pris pour un geste à la main (F15PackUndoTest, rouge par ma faute, vert depuis).
- Verts d'emblée (déjà faits) : C18-langues-04 debout (les tests cités de C18t31LanguesCoupesTest) ; couché, la preuve dans toutes les langues a trouvé 20 textes coupés à 780 × 336, réparés.
- Une deuxième relecture (sur 2fb7de090) a mis en doute les téléphones couchés plus étroits. Mesuré : à 640 dp de large, jusqu'à 80 textes du bouton rouge coupés à taille normale. Rouge 7e30453f1, puis vert 93934be02 : 640 × 312, 640 × 336, 720 × 336 et 780 × 336, 14 langues, entiers. Le « ? » du bouton y laisse sa place ; ses mots passent dans le « ? » de la barre (#theRedButtonKeepsItsHelpInTheBar).
- Une troisième relecture (sur b02b1e79a : 0 bloquant, 0 grave) disait non vérifiées les largeurs juste au-dessus du seuil et « Plus » ouvert. Mesuré : 3 textes coupés (portugais et indonésien, 761 et 765 dp de large). Rouge f2f85c260, puis vert 8a5501b12 : le seuil passe de 265 à 280 dp de colonne, donc le « ? » du bouton rouge passe dans la barre aussi à 780 dp ; neuf tailles, « Plus » fermé et ouvert, 14 langues, entiers.
- Sur 8a5501b12 : tout le paquet `padlive`, les `*CaptureMatrix*` et les classes d'ailleurs qui nomment Pad Live, 1383 tests, 3 rouges, tous nommés ci-dessous (un ancien test qui exige le défaut, deux hérités).
- Sur 8a5501b12 : garde-transverse rejouée, 48 classes, 757 tests de l'appli, 0 rouge ; la partie langues est rouge pour le seul rouge hérité ci-dessous.
- Écrans regardés en entier, non commités : français 360 × 780 à 100 %, 360 × 640 à 130 %, 411 × 610 à 200 %, néerlandais 360 × 780 en prise, arabe 411 × 852 à 150 % ; couché, allemand et français 780 × 336 à 100 %, français 640 × 336 à 130 % ; après 93934be02, couché à 100 %, français, allemand et arabe 640 × 336, portugais 720 × 336.

Ancien test qui exige le défaut, **rouge avec ce lot** : `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` veut que la ligne des deux prises soit ABSENTE à 360 × 780 en texte à 130 %, soit le défaut du reste 1. Fichier hors liste, non modifié. Le remplacent : C18t31PadLiveCoucheTest#theLineOfBothTakesStaysStandingUp et #theLineDoesNotFlashWhilePlusFolds. Au chef de le faire retirer ou réécrire à l'entrée du lot, sinon la CI du paquet sera rouge.

## Rouges hérités, vus ou annoncés

- `I18nCatalogTest.noTranslationIsLeftUnused` : 9 clés orphelines d'autres lots (home ×5, model « Ride (cymbale) », record « Enregistrer les boutons », padlive « Prêt : ça part à la mesure », ultra1_export « Enregistrer ce que je joue sur la 303 »).
- `Oracles1215Test` (R5_p_g2_vide et R5_p_g10_vide, « timeline_screen » n'apparaît pas) : rejoué avec le code d'avant ce lot (9e356186d), mêmes 2 rouges ; déjà dits par c18t-13.
- Aucun autre rouge hérité dans les classes jouées.

## Non prouvé, restes

- Aucune écoute ni essai sur téléphone : tests JVM, moteur remplacé, TalkBack simulé par ses actions.
- Couché en gros texte (français 640 × 336 à 130 %), le bouton rouge reste coupé (« Enregis / trer ce / que j… ») : la phrase d'acceptation ne vise que la taille normale. Non pris.
- Couché, les noms longs finissent toujours par « … » (« Boucle de k… »).
- Les mots du coin les plus longs (« vasthouden · 4 », « przytrzymaj · 4 ») descendent jusqu'à 5,5 sp : entiers, mais petits.
- Coût non mesuré : la recherche de taille des noms (`hyphenStyle`, à partir de 130 %) se refait pendant le repli de « Plus ».
- `PadLiveRoute.kt` est hors liste : le morceau arrive à l'écran par `reservedPages` ; un paramètre à lui serait plus franc.
- Un second pack touché pendant que le premier se charge : le premier est posé sans offre « Annuler » (l'annulation reste sous « Plus »).
- Les 12 s de l'offre « Annuler » d'un pack passent aussi pendant « Gros pads ».
- Avec TalkBack, Filtre ou Roulement laissé allumé garde son panneau, qui dit encore « Lâche : tout revient ».
- Aucune clé de traduction ajoutée ni laissée orpheline par ce lot (`c18t_31.json` n'existe pas).
