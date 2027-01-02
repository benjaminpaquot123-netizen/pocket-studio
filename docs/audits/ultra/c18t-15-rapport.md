# Rapport du lot C18T-15 (correcteur)

Branche `eq/c18t-15`, partie de `eq/base-c18t` `ddcdae61`, avec le commit des zones de texte de C18T-01 (`b95e072e`).
État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge avant : 24 tests, 15 rouges, 9 témoins verts. Tests ajoutés ensuite aux endroits voisins, rouges avant leur correction. Vert sur le code relu `2c1bca83`.
Première relecture (`f9ba0289`) : 0 bloquant, 0 grave, deux défauts tenus en partie (68, 69), repris. Deuxième (`b7ba8c50`) : 1 grave, un roulement complet un peu irrégulier pouvait s'entendre dire « trop lent » ; corrigé dans `aaef017e`, test rouge d'abord. Troisième (`2c1bca83`) : 0 bloquant, 0 grave. Ensuite, un seul ajout, un test d'écran (`C18t15ResultTest`, 4 tests, dont 3 rouges avec l'ancien `PadChallenge.kt`) ; le code de l'appli n'a pas bougé. Dernière relecture : `c18t-15-relecture.md`.

| Défaut | État | Preuve |
|---|---|---|
| C18-moteur-36 | tenté | C18t15ExampleTest#theChallengesExampleIsHeardWithSoundsAt44100, #aConvertedSoundKeepsItsLength, #aConvertedStereoSoundKeepsItsSides |
| C18-live-68 | tenté | C18t15ForgottenHitTest#aHitForgottenInTheRollIsTheOneShown, #aHitForgottenInTheBossIsTheOneShown, #aRollPlayedOnTimeIsNotSaidTooSlow, #anyHitForgottenIsTheOneShown, #theFirstHitForgottenIsTheOneShown, #anEarlyFirstTouchDoesNotMoveTheForgottenHit ; à l'écran : C18t15ResultTest#theHitForgottenIsTheOneNamed, #aRollPlayedOnTimeIsNotSaidTooSlow |
| C18-live-103 | tenté | C18t15PartyTest#theBigPadsPlayIsWholeOnASmallPhone |
| C18-live-65 | tenté | C18t15ColourTest#aPieceKeepsItsColourOnPadLive, #markedPadsOfOneColourAreToldApart, #aMarkedPieceAloneInItsColourKeepsIt |
| C18-live-107 | tenté | C18t15WordsTest#aPageWithoutHitsSaysWhatToDoAt130 |
| C18-live-108 | tenté | C18t15WordsTest#theHitToSeeAgainIsReadable |
| C18-live-69 | tenté | C18t15PaceTest#aBouncedTouchIsNotSaidTooFast, #aBounceAnywhereIsNotSaidTooFast, #aBounceHidesNoOtherPace, #aBounceBesideARollIsNotSaidTooFast, #aBounceInAnUnsteadyTryIsNotSaidTooFast, #aWholeRollALittleUnsteadyIsNotSaidTooSlow, #aWholeRollRushedIsStillSaidTooFast, #anUnsteadyHandIsJudgedOnItsTempo, #moreTouchesThanHitsAreScored ; à l'écran : C18t15ResultTest#aBouncedTouchIsNotSaidTooFast |

Déjà faits : aucun. Aucun texte neuf, donc pas de catalogue `c18t_15.json` et aucune clé orpheline de ce lot.

## Limites

- C18-live-68 : au « Boum boum » (quatre fois le même coup), rien ne dit si c'est le premier ou le dernier qui manque : le défi montre le dernier.
- C18-live-69 : là où un même pad sert le roulement, ou sur une page à un ou deux pads « coup », un rebond de plus de 62 ms (à 120 BPM) ressemble à un coup du roulement. Sur une page à un seul pad, niveaux 5 et 6, avec des rebonds de 30 à 90 ms, il reste environ 30 % d'erreurs (80 % avant ; simulation du relecteur).
- C18-live-69, recul pour une main très irrégulière (60 ms), selon la simulation du relecteur : dans le tempo, 22 → 25 % d'erreurs au niveau 5 et 25 → 26 % au niveau 6 ; un essai vraiment trop vite n'est plus dit dans 0,4 à 0,8 % des cas, surtout au niveau 3. À 40 ms, 0,4 % au plus.
- C18-live-107 : tenu à 100 et 130 %. À 200 %, téléphone debout (360 × 780), sans pad « coup », le panneau du défi n'apparaît pas du tout. C'était déjà ainsi : `PadLiveScreen.kt:410` (`minTop = 0.dp`), hors fiche.
- C18-moteur-36 : conversion simple, sans filtre ; un son à 96 kHz peut perdre un peu de propreté dans l'aigu, dans l'exemple seulement.
- C18-live-65 : défi ouvert, un bout du rythme de la même couleur qu'un autre pad en change, pour que chaque point nomme son pad.

## Non pris

- Le panneau du défi absent à 200 % (ci-dessus) : `PadLiveScreen.kt`, hors fiche.
- `livePageColors` (`LivePadsFullScreen.kt:918`) n'a plus d'appelant : à retirer par le lot qui tient ce fichier.
- Un bout jaune et une caisse claire se ressemblent sur Pad Live (`FDD835`, `FFD54F`) : couleurs définies hors fiche.

## Ce qui n'est pas vert

Mesuré sur `2c1bca83`, avant l'ajout de `C18t15ResultTest` (vert, joué seul ; rien d'autre n'a changé que ce test et des textes) :

- `:project-model:test` entier : 1724 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés orphelines de `en/home.json`, d'autres lots), 1 sauté (`VoiceNotesFileCheck`, aucune voix fournie).
- Appli (classes du lot, `padlive`, défis, mode fête) : 537 tests, 0 rouge, 274 sautés. Les sautés sont les écrans hérités de `ScreenshotTest` que les deux classes de captures de Pad Live ne gardent pas.
- `garde-transverse.sh` : ROUGE, deux rouges hérités seulement : `I18nCatalogTest` (ci-dessus) et `Tour8KeyboardBigFontTest#phone360At200` (réparé par C18T-10).
- `selftest.sh` : vert (391 verts, 0 rouge, 168 sautés).
- Captures de référence de Pad Live (`verifyRoborazziDebug`) : 11 ne correspondent plus à l'écran. Mêmes 11 avec le code d'avant le lot. Entre avant et après, 10 rendus sont identiques au pixel ; seul `padlive_challenge_done` change, à la ligne « À revoir » (nouveau rouge, voulu). Images de référence non refaites : hors fiche.

Captures regardées en entier (non commitées) : défi réussi à 360 dp, consigne sans pad « coup » à 130 % debout et couché, « Gros pads » à 320 et 360 dp.

tests: --tests '*C18t15*' --tests 'com.pocketstudio.app.padlive.*' --tests '*Challenge*' --tests '*LightsFramePaceTest' --tests '*StillPadsEverywhereTest'

fichiers: app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt, app/src/main/java/com/pocketstudio/app/padlive/PartyMode.kt, project-model/src/main/kotlin/com/pocketstudio/model/PadChallenge.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t15ColourTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t15ExampleTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t15PartyTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t15ResultTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t15WordsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t15ForgottenHitTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t15PaceTest.kt, docs/decisions/c18t-15.md, docs/audits/ultra/c18t-15-rapport.md, docs/audits/ultra/c18t-15-relecture.md

chemin: Pad Live, défi, « Écoute » (l'exemple joué) | test: C18t15ExampleTest#theChallengesExampleIsHeardWithSoundsAt44100
chemin: Pad Live, défi, résultat, coup à revoir | test: C18t15ResultTest#theHitForgottenIsTheOneNamed
chemin: Pad Live, défi, résultat, « trop lent » | test: C18t15ResultTest#aRollPlayedOnTimeIsNotSaidTooSlow
chemin: Pad Live, défi, résultat, « trop vite » | test: C18t15ResultTest#aBouncedTouchIsNotSaidTooFast
chemin: « Gros pads », rangée du haut, ▶/■ | test: C18t15PartyTest#theBigPadsPlayIsWholeOnASmallPhone
chemin: Pad Live, couleur des pads | test: C18t15ColourTest#aPieceKeepsItsColourOnPadLive
chemin: Pad Live, défi, page sans pad « coup » | test: C18t15WordsTest#aPageWithoutHitsSaysWhatToDoAt130
chemin: Pad Live, défi, résultat, « À revoir » | test: C18t15WordsTest#theHitToSeeAgainIsReadable

corrige: C18-moteur-36 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; preuve par test rouge puis vert, C18t15ExampleTest
corrige: C18-live-68 | gravité: moyen
corrige: C18-live-103 | gravité: moyen
corrige: C18-live-65 | gravité: mineur
corrige: C18-live-107 | gravité: mineur
corrige: C18-live-108 | gravité: mineur
corrige: C18-live-69 | gravité: mineur
