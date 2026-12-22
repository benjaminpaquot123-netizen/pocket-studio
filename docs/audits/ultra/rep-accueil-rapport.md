# Lot REP-ACCUEIL : rapport

Branche : `eq/rep-accueil`. Fiche : `docs/lots/REP-ACCUEIL.md`. Décisions : `docs/decisions/rep-accueil.md`. Intégration fusionnée avant la relecture (ec81fcff puis ses avancées jusqu'à la tête relue, des textes seulement depuis le début du lot).

## Défauts

Rouge commun b344ca68, vert commun a8c5e85b : les lignes touchent les mêmes écrans. Après la première relecture : rouge puis vert « a typed sound name is not offered to another sound » (T17-47).

| Défaut | État | Preuve |
|---|---|---|
| T12-85 (cartes Pad Live et Défis entières et touchables) | tenté | RepAccueilHomeTest#theThreeBigCardsLinesReadWholeInEveryLanguage ; la moitié « se touche » était verte d'emblée (#padLiveAndChallengesScrolledToAreTouched) |
| T17-47 (le nom tapé survit à « Retour ») | tenté | RepAccueilNameBackTest, RepAccueilSoundNameTest |
| T17-85 (le nom annoncé) | tenté | RepAccueilNewSongTest#thePageAnnouncesTheNameTheSongWillHave |
| T17-98 (« Écouter une démo » montre les démos) | tenté | RepAccueilNewSongTest#theDemosAreInViewAtOnce |
| T17-37 (bas visible de la carte Pad Live) | déjà fait | RepAccueilHomeTest#theVisibleBottomOfThePadLiveCardOpensIt, vert avant toute correction |
| SEA-73 (carte Remix entière) | tenté | RepAccueilHomeTest#theThreeBigCardsLinesReadWholeInEveryLanguage |
| DIALOG-106 (« dans ta poche », « chanson du téléphone ») | tenté | RepAccueilHomeTest#theWelcomeSpeaksPlainly |
| SEA-84 (l'aide nommée) | tenté | RepAccueilHomeTest#theHelpLineSaysWhereTheHelpIs |
| T17-23 (hauteur de l'accueil au retour) | tenté | RepAccueilHomeTest#theHomeComesBackAtTheHeightItWasLeft |
| T17-153 (mot en double sur « Continuer ») | tenté | RepAccueilHomeTest#continueDoesNotSayTheStyleTwice |
| T12-16 (« J'apprends » visible en coréen) | tenté | RepAccueilNewSongTest#learnIsInViewInKoreanOnAShortPhone (360 × 640 dp) ; à 360 × 780 dp, vert d'emblée |

corrige: T12-85 | gravité: moyen
corrige: T17-47 | gravité: moyen
corrige: T17-85 | gravité: moyen
corrige: T17-98 | gravité: moyen
corrige: SEA-73 | gravité: mineur
corrige: DIALOG-106 | gravité: mineur
corrige: SEA-84 | gravité: mineur
corrige: T17-23 | gravité: mineur
corrige: T17-153 | gravité: mineur
corrige: T12-16 | gravité: mineur

## Ce qui n'est pas vert

- `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : « the export is not running ». Rouge hérité, chez REP-CI-42. Pas touché.
- `TutoJourneyPart1/2/3Test#theWholeCourse` : rouges hérités d'après la consigne, chez REP-CI-42. Pas rejoués ici.

## Ce qui reste

- T17-85 : le morceau d'un style garde le nom du style ; c'est la page qui le dit maintenant. Lui donner le nom affiché demanderait `ProjectsViewModel.kt` (chez REP-BARRES).
- T17-23 : la hauteur est retenue en mémoire ; si Android tue l'appli, l'accueil repart du haut.
- T12-16 : sur 360 × 640 dp, le bas de la carte « J'apprends » est entier dans la liste, sous le léger fondu du bord.
- Clés orphelines : aucune. Les quatre anciennes phrases étaient dans des fichiers de la fiche, elles sont retirées des 14 langues.

- T17-47 : entre deux sons réglés à la main (sans nom), le nom tapé pour le premier est encore proposé au second ; il se voit avant de valider.
- T17-85 : un morceau ouvert depuis une démo prend le nom de la démo ; la ligne dit seulement « celui du style ».
- T17-23 : prouvé pour l'accueil et sa porte, sans jouer l'appli entière ; si Pad Live change de projet, l'accueil repart du haut (la fiche ne nomme que le Remix).

- T17-98, deuxième relecture : la page rouverte après un morceau créé depuis elle gardait son ancien état et ignorait la demande de démos. Rouge puis vert (« the demos asked for are first when the page comes back ») ; la page rouverte depuis l'accueil repart tout entière à neuf (nom proposé, brouillon, style, défilement ; troisième relecture : « the demos are in view although the page was scrolled before »).
- T17-98 : « Écouter une démo » de la bienvenue ouvre directement la première démo (`AppRoot.kt`, inchangé) ; seul le bouton de l'accueil passe par la page.
- Nom tapé puis « Retour », puis un style touché : le morceau prend le nom du style ; la ligne montre bien le nom qui sera donné, le brouillon ne vaut que validé.

## Tests

tests: com.pocketstudio.app.onboarding.RepAccueilHomeTest com.pocketstudio.app.projects.RepAccueilNewSongTest com.pocketstudio.app.projects.RepAccueilNameBackTest com.pocketstudio.app.sounds.RepAccueilSoundNameTest com.pocketstudio.app.projects.NewProjectNameTest com.pocketstudio.app.onboarding.Accueil1HomeTest com.pocketstudio.app.onboarding.HomeScreensSayTheyScrollTest com.pocketstudio.app.onboarding.Accueil1HomeLayoutTest com.pocketstudio.app.guide.Tour7Guide2LookTest

Verts : les classes ci-dessus, `:project-model:test` en entier, CountWordsTest, TutoReadabilityBudgetTest, TutoLot4Test.
Garde transverse entière : verte (14 classes, 551 tests).
Self-test du banc : vert (391 verts, 0 rouge, 168 sautés connus), joué avant les corrections des relectures ; rejoué sur la tête relue (voir le « fini »).
Aussi verts, parce qu'ils montrent ces écrans : F07HomeTest, NewSongWordsTest, EmptyStartStyleTest, les classes Tour11* et *OneTouch*, LanguageTest, GestureBudgetTest, ModeChoiceTest, RemixFindableTest, OnboardingUiTest, BrandTest, Preuves1HomeNavigationBarTest, F10SoundBrowserTest, KeptNameFieldTest, LaunchRuleTest, EclairDeuxTest.
Test ancien élargi : Accueil1HomeLayoutTest lit aussi Remix, Pad Live et Défis en turc.
Captures regardées, non commitées : accueil (fr ; turc à 130 %), premier lancement, « Nouveau morceau » (fr, coréen sur petit téléphone, ouvert sur les démos).
Captures de référence de l'appli : pas comparées ici ; accueil, premier lancement et « Nouveau morceau » ont changé (REP-CAPTURES les refait).

fichiers: app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt, app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt, app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/test/java/com/pocketstudio/app/onboarding/Accueil1HomeLayoutTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/RepAccueilHomeTest.kt, app/src/test/java/com/pocketstudio/app/projects/RepAccueilNameBackTest.kt, app/src/test/java/com/pocketstudio/app/projects/RepAccueilNewSongTest.kt, app/src/test/java/com/pocketstudio/app/sounds/RepAccueilSoundNameTest.kt, project-model/src/main/resources/i18n/*/brand.json, project-model/src/main/resources/i18n/*/extract.json, project-model/src/main/resources/i18n/*/textes.json, project-model/src/main/resources/i18n/*/rep_accueil.json

chemin: Accueil (cartes Remix, Pad Live, Défis) | test: RepAccueilHomeTest#theThreeBigCardsLinesReadWholeInEveryLanguage
chemin: Accueil (retour d'une page) | test: RepAccueilHomeTest#theHomeComesBackAtTheHeightItWasLeft
chemin: Accueil (« Continuer ») | test: RepAccueilHomeTest#continueDoesNotSayTheStyleTwice
chemin: Premier lancement | test: RepAccueilHomeTest#theWelcomeSpeaksPlainly
chemin: Nouveau morceau (démos d'abord) | test: RepAccueilNewSongTest#theDemosAreInViewAtOnce
chemin: Nouveau morceau (nom) | test: RepAccueilNameBackTest#theTypedNameIsStillThereAfterBack
chemin: Sons, « Garder ce son » | test: RepAccueilSoundNameTest#theTypedSoundNameIsStillThereAfterBack
