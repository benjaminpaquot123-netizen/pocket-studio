# C18T-50 : Pad Live, écran, « Gros pads », aide, défi et prise (rapport)

Base : tête finie de `eq/c18t-26`, qui contient `eq/base-c18t` (premier commit du lot après 08b94393). Branche : `eq/c18t-50`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-50.md`.

tests: *C18t50ChallengePadTest *C18t50EffectsHelpTest *C18t50ExampleTakeTest *C18t50MoreLyingTest *C18t50PadLiveScreenTest *C18t50PerfLengthTest *C18t50TwoFingersTest
fichiers: app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt app/src/main/java/com/pocketstudio/app/padlive/PartyMode.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50ChallengePadTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50EffectsHelpTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50ExampleTakeTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50MoreLyingTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50PadLiveScreenTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50PerfLengthTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t50TwoFingersTest.kt docs/decisions/c18t-50.md project-model/src/main/resources/i18n/ar/c18t_50.json project-model/src/main/resources/i18n/de/c18t_50.json project-model/src/main/resources/i18n/en/c18t_50.json project-model/src/main/resources/i18n/es/c18t_50.json project-model/src/main/resources/i18n/hi/c18t_50.json project-model/src/main/resources/i18n/id/c18t_50.json project-model/src/main/resources/i18n/it/c18t_50.json project-model/src/main/resources/i18n/ja/c18t_50.json project-model/src/main/resources/i18n/ko/c18t_50.json project-model/src/main/resources/i18n/nl/c18t_50.json project-model/src/main/resources/i18n/pl/c18t_50.json project-model/src/main/resources/i18n/pt-BR/c18t_50.json project-model/src/main/resources/i18n/tr/c18t_50.json project-model/src/main/resources/i18n/zh-CN/c18t_50.json project-model/src/test/kotlin/com/pocketstudio/model/RestesPadliveNamesTest.kt
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_06.json project-model/src/main/resources/i18n/*/c18t_07.json project-model/src/main/resources/i18n/*/c18t_08.json project-model/src/main/resources/i18n/*/c18t_09.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_14.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_20.json project-model/src/main/resources/i18n/*/c18t_21.json project-model/src/main/resources/i18n/*/c18t_26.json project-model/src/main/resources/i18n/*/c18t_27.json project-model/src/main/resources/i18n/*/c18t_30.json project-model/src/main/resources/i18n/*/c18t_34.json project-model/src/main/resources/i18n/*/c18t_36.json project-model/src/main/resources/i18n/*/c18t_38.json project-model/src/main/resources/i18n/*/c18t_39.json project-model/src/main/resources/i18n/*/c18t_48.json project-model/src/main/resources/i18n/*/c18t_55.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Défauts

corrige: V1-094 | gravité: moyen
corrige: V1-075 | gravité: moyen
corrige: V1-062 | gravité: moyen
corrige: V1-056 | gravité: moyen
corrige: C18-live-126 | gravité: moyen
corrige: C18-live-53 | gravité: moyen
corrige: V1-124 | gravité: mineur
corrige: V1-178 | gravité: mineur
corrige: C18-live-120 | gravité: mineur
corrige: C18-live-52 | gravité: mineur

Déjà fait, test vert d'emblée : V1-190 (« 4 mesures » n'existe que sous l'effet « Montée »).

Phrases d'acceptation :

- V1-094 : « J'ouvre « Plus » dans Pad Live : « Tout couper » et « Enregistrer » restent visibles en entier. » (C18t50PadLiveScreenTest#withMoreOpenStopAllAndRecordStayInView_upright, #withMoreOpenStopAllAndRecordStayInView_lyingDown, #withMoreOpenStopAllAndRecordStayInView_lyingDownShort, #withMoreOpenStopAllAndRecordStayInView_largeText, C18t50MoreLyingTest#moreShowsItsEffects, #moreShowsItsButtonsUnderAChallenge)
- V1-075 : « Un message apparaît dans Pad Live : les pads gardent leur taille et leur place. » (C18t50PadLiveScreenTest#aWordLeavesThePadsAlone_shortPhone, #aWordLeavesThePadsAlone_shortPhoneMoreOpen, #aWordLeavesThePadsAlone_shortPhoneLargeText, #aWordLeavesThePadsAlone_shortPhoneChallenge, #aWordLeavesThePadsAlone_tallPhoneMoreOpen, #theWordShownCoversNoPad, #theTakesLineDoesNotComeBackAfterTheBigPads)
- V1-062 : « J'ouvre « Gros pads » : le bouton d'enregistrement est là et s'allume pendant une prise. » (C18t50PadLiveScreenTest#theBigPadsHaveTheRecordButton, #theBigPadsHaveTheRecordButton_largeText, #theBigPadsHaveTheRecordButton_smallestPhone, #theBigPadsHaveTheRecordButton_lyingDown, #theBigPadsEffectsReadWholeInEveryLanguage_320, #theBigPadsEffectsReadWholeInEveryLanguage_360, #theBigPadsEffectsReadWholeInEveryLanguage_393, #theBigPadsEffectsReadWholeInEveryLanguage_412, #theBigPadsEffectsReadWholeInEveryLanguage_430, #theBigPadsEffectsReadWholeInEveryLanguage_lyingDown)
- V1-056 : « J'ouvre l'aide de Pad Live : elle dit où garder un effet allumé. » (C18t50EffectsHelpTest#theHelpSaysWhereAnEffectStaysOn, #theHelpNamesTheButtonsInEveryLanguage)
- C18-live-126 : « Lecture arrêtée et aucun autre pad allumé, chaque doigt posé sur un pad « Coup » donne un coup (pendant la lecture, l'attente du temps suivant reste le choix écrit). » (C18t50TwoFingersTest#twoFingersRollingLoseNoHit, #twoFingersRollingLoseNoHitInBigPads, #whileTheMusicPlaysASecondFingerTakesNoHitBack, #whileTheMusicPlaysASecondFingerTakesNoHitBackInBigPads)
- C18-live-53 : « « Écouter » finit d'abord ma prise : l'exemple n'y est jamais. » (C18t50ExampleTakeTest#aChallengesExampleIsNotRecordedInTheTake)
- V1-124 : « Je regarde un pad : son nom et son mode se lisent en mots entiers. » (C18t50PadLiveScreenTest#aBigPadsNameIsWhole_smallestPhone, #aBigPadsNameIsWhole_smallestPhoneItalian ; page Pad Live, verte d'emblée : #aPadsNameAndModeAreWhole_french, #aPadsNameAndModeAreWhole_italian, #aPadsNameAndModeAreWhole_italianTall, #aPadsNameAndModeAreWhole_frenchLargeText, #aPadsNameAndModeAreWhole_italianLargeText)
- V1-190 : « Nom du pad sur deux lignes : « 4 mesures » dessous se lit en entier. » (C18t50PadLiveScreenTest#theFourBarsOfTheRiserAreWhole, #theFourBarsOfTheRiserAreWhole_largeText)
- V1-178 : « « grave ↔ aigu » : je glisse dans le sens de la flèche, le son change, et l'aide dit le même sens. » (C18t50EffectsHelpTest#theHelpSaysTheWayTheFilterGlides, et RestesPadliveNamesTest#lp50TheStutterEffectHasOneName dans project-model)
- C18-live-120 : « La durée annoncée est celle de la perf que « Annuler » va effacer. » (C18t50PerfLengthTest#theSecondPerfIsSaidWithItsOwnLength, #theSecondPerfKeepsItsOwnLengthOncePadLiveIsOpenedAgain, #theFirstPerfIsSaidWithItsLength)
- C18-live-52 : « Si je vide un pad du défi, l'appli refait le défi ou me dit quoi faire. » (C18t50ChallengePadTest#aChallengePadEmptiedDoesNotLeaveAnEndlessTry, #anotherPadEmptiedLeavesTheTryAlone)

## Chemins

chemin: Pad Live debout, « Plus » ouvert | test: C18t50PadLiveScreenTest#withMoreOpenStopAllAndRecordStayInView_upright
chemin: Pad Live couché, « Plus » ouvert | test: C18t50PadLiveScreenTest#withMoreOpenStopAllAndRecordStayInView_lyingDown
chemin: Pad Live couché, « Plus » montre ses effets | test: C18t50MoreLyingTest#moreShowsItsEffects
chemin: Pad Live couché, défi ouvert, « Plus » | test: C18t50MoreLyingTest#moreShowsItsButtonsUnderAChallenge
chemin: Pad Live, petit téléphone, un message ou « Perf gardée » | test: C18t50PadLiveScreenTest#aWordLeavesThePadsAlone_shortPhone
chemin: Pad Live, petit téléphone, « Plus » ouvert, un message | test: C18t50PadLiveScreenTest#aWordLeavesThePadsAlone_shortPhoneMoreOpen
chemin: Pad Live, petit téléphone, défi ouvert, un message | test: C18t50PadLiveScreenTest#aWordLeavesThePadsAlone_shortPhoneChallenge
chemin: Pad Live, « Perf gardée » retirée, retour de « Gros pads » | test: C18t50PadLiveScreenTest#theTakesLineDoesNotComeBackAfterTheBigPads
chemin: Pad Live, « Gros pads », ● | test: C18t50PadLiveScreenTest#theBigPadsHaveTheRecordButton
chemin: Pad Live, « Gros pads » couché, ● | test: C18t50PadLiveScreenTest#theBigPadsHaveTheRecordButton_lyingDown
chemin: Pad Live, « Gros pads », mots des effets, chaque langue | test: C18t50PadLiveScreenTest#theBigPadsEffectsReadWholeInEveryLanguage_360
chemin: Pad Live, « Gros pads », nom d'un pad | test: C18t50PadLiveScreenTest#aBigPadsNameIsWhole_smallestPhone
chemin: Pad Live, aide des effets, effet gardé allumé | test: C18t50EffectsHelpTest#theHelpSaysWhereAnEffectStaysOn
chemin: Pad Live, aide des effets, sens du Filtre | test: C18t50EffectsHelpTest#theHelpSaysTheWayTheFilterGlides
chemin: Pad Live, deux doigts sur un « Coup », lecture arrêtée | test: C18t50TwoFingersTest#twoFingersRollingLoseNoHit
chemin: Pad Live, deux doigts sur un « Coup », lecture en marche | test: C18t50TwoFingersTest#whileTheMusicPlaysASecondFingerTakesNoHitBack
chemin: Pad Live, « Gros pads », deux doigts sur un « Coup », lecture arrêtée | test: C18t50TwoFingersTest#twoFingersRollingLoseNoHitInBigPads
chemin: Pad Live, « Gros pads », deux doigts sur un « Coup », lecture en marche | test: C18t50TwoFingersTest#whileTheMusicPlaysASecondFingerTakesNoHitBackInBigPads
chemin: Pad Live, prise en cours, « Écouter » du défi | test: C18t50ExampleTakeTest#aChallengesExampleIsNotRecordedInTheTake
chemin: Pad Live, seconde perf, « Annuler » | test: C18t50PerfLengthTest#theSecondPerfIsSaidWithItsOwnLength
chemin: Pad Live quitté puis rouvert après une seconde perf, « Annuler » | test: C18t50PerfLengthTest#theSecondPerfKeepsItsOwnLengthOncePadLiveIsOpenedAgain
chemin: Pad Live, un pad du défi vidé pendant l'essai | test: C18t50ChallengePadTest#aChallengePadEmptiedDoesNotLeaveAnEndlessTry

## Preuves

- Rouges puis verts : b6ed86a6 puis 0c6fa443 (C18-live-126) ; d8d789ff puis f9ee0cf7 (C18-live-120) ; cd231a84 puis fc56adbd (C18-live-53) ; 031bf35f puis 8242d648 (C18-live-52) ; edd0c1d1 puis 10e0157b (V1-056, V1-178) ; 0613913b puis bbf0e548 (V1-124) ; b6dfa254 puis 54057016 (V1-094, V1-075, V1-062) ; fff9b3c7 puis e9a502be (V1-094, couché).
- Trouvés par la relecture neuve : e9349d44 (4 rouges joués) puis cd8705bc ; 245606ab (5 rouges joués : ● serrait les mots des effets de « Gros pads » en allemand, anglais, néerlandais et d'autres) puis da67aaad.
- Titre faux : le commit 5a16d3b9 dit V1-124, mais il répare V1-075 et l'aide de V1-056 et V1-178. Il change aussi ce que cherche C18t50EffectsHelpTest#theHelpSaysWhereAnEffectStaysOn : « garder allumé » au lieu de « garder un effet allumé », avec la phrase raccourcie.
- V1-094 avait d'abord cassé deux anciens tests (PadLiveGlideTest : couché, « Montée » passait sous le pli) : réparé par e9a502be, sans toucher à ces tests.
- Écrits après la correction, donc sans rouge joué : C18t50PadLiveScreenTest#theBigPadsHaveTheRecordButton_largeText et, dans les quatre #theBigPadsHaveTheRecordButton*, le contrôle des mots des effets. Vert d'emblée : #theBigPadsEffectsReadWholeInEveryLanguage_lyingDown ; sans doute aussi #withMoreOpenStopAllAndRecordStayInView_upright (debout, la rangée rouge ne défilait déjà pas ; non rejoué sur l'ancien code). Témoins, verts avant comme après : C18t50ChallengePadTest#aChallengeWithItsPadsEnds et #anotherPadEmptiedLeavesTheTryAlone, C18t50PerfLengthTest#theFirstPerfIsSaidWithItsLength, C18t50TwoFingersTest#threeSeparateTouchesAreThreeHits, #threeSeparateTouchesAreThreeHitsInBigPads et #aLoopStillAnswersOneFingerAtATime, C18t50PadLiveScreenTest#aNewTakeOfTheBigPadsIsSaidOnTheWayBack.
- Test corrigé en route : C18t50PerfLengthTest n'attendait pas la piste de la seconde perf ; il l'attend depuis cd8705bc, sans changer ce qu'il exige. Le témoin `stopSilencesThePad` de C18t50ExampleTakeTest a été retiré : il lisait un son qui n'existe pas et ne prouvait rien de C18-live-53.
- Sur da67aaad : tout Pad Live, les anciens tests des écrans touchés, ceux de C18T-26 et les six classes CaptureMatrix* : 1577 tests, 0 rouge.
- Sur da67aaad : garde-transverse, 48 classes de l'appli, 757 tests, 0 rouge ; sa partie langues sort en rouge, pour le seul rouge hérité I18nCatalogTest#noTranslationIsLeftUnused (13 phrases).
- Sur 5a16d3b9 : `:project-model:test` en entier, 1991 tests, 1 rouge, le même hérité ; project-model n'a pas changé depuis.
- Sur da67aaad : self-test du banc vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.

## Ancien test changé

`RestesPadliveNamesTest#lp50TheStutterEffectHasOneName` (project-model) exigeait l'ancienne phrase d'aide « monte le doigt pour régler le son », le contraire de V1-178. Sa constante cite la phrase neuve ; le reste du test n'a pas changé, et C18t50EffectsHelpTest vérifie le sens.

## Rouges hérités

- `I18nCatalogTest.noTranslationIsLeftUnused` : 13 clés, voir plus bas pour celle de ce lot.
- Les autres rouges annoncés par les consignes n'ont pas été rejoués à part.

## Clés orphelines

- Dans `I/*/restes.json`, ligne 24, hors de mes fichiers : l'ancienne aide des effets, « … Filtre et Roulement : monte le doigt pour régler le son ou la vitesse des coups… ». À retirer par le chef.
- Dans `I/*/padlive.json` : les deux clés déjà signalées par C18T-26.

## Non pris

Aucun défaut de la fiche. `PadLiveRoute.kt` est à C18T-43 : C18-live-120 est fait dans `PadLivePages.kt`.

## Non prouvé, restes

- Aucun essai sur téléphone ni écoute : tests JVM, moteur remplacé. L'effet d'un second toucher sur un coup qui attend est lu dans `ClipLauncher::toggle`, pas entendu.
- V1-094, petit téléphone (360 × 640) debout, « Plus » ouvert : les pads font 31 dp de haut et des noms s'y coupent (« Kick l… »). Leur taille d'avant le lot n'a pas été comparée.
- V1-094, couché, « Plus » sans défi : la colonne s'arrête sur les effets ; ses autres boutons (« Gros pads », « Partager »…) peuvent demander de faire défiler.
- V1-075 : « Perf gardée » partie, « Partager » reste dans « Plus », mais « Écouter » n'est plus dans Pad Live.
- C18-live-120 : la durée est la différence de deux arrondis, elle peut s'écarter d'une seconde ; après un redémarrage de l'appli, elle n'est plus retenue.
- V1-062 : « Gros pads » debout a une rangée de plus en bas, donc des pads un peu moins hauts.
- V1-062, calculé par la relecture, non joué : texte à 130 %, la petite ligne sous « Écho » reste coupée en allemand, anglais et néerlandais à 360 dp (elle l'était déjà avant le lot) et entre 500 et 525 dp.
- V1-062 et V1-094, supposé par la relecture, non mesuré : couché 640 × 360 en très grand texte (200 %), les pads sont très bas.
- V1-062 : les mots en arabe, hindi, japonais, coréen et chinois sont mesurés avec les polices du poste de test, pas celles d'un téléphone.
- V1-075, supposé par la relecture, non mesuré : une note très longue, en grand texte ou en allemand, pourrait dépasser la rangée qu'elle couvre et être rognée.
- C18-live-126, supposé, rare : si la lecture démarre pendant qu'un doigt tient déjà un pad, un second doigt pourrait encore annuler le coup qui attend.
- C18-live-53 : une prise seulement armée (pas encore partie) est désarmée sans un mot par « Écouter ».
