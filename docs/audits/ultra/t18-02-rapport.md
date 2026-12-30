# T18-02 : rapport

Branche `eq/t18-02`, partie de `5b1bf5b19`. Rouge : `94b0be223`. Vert : `1092a3790`, `4dbf3b945`, `439bd2620`. Après une première relecture neuve : rouge `4c203dbcc`, vert `00fe5228b`. Les six points sont « tentés » : un testeur neuf doit encore les constater. L'intégration (`ccr-80af1a1b-mn0wec`, `9b03ff265`) était déjà dans la base : rien à fusionner.

## Ce qui change
- V2-026 : ✕ demande « Quitter sans créer le morceau ? » dès qu'un style est choisi, même revenu à la page des styles. Avant, seulement à partir de la troisième étape. Sans style choisi, ✕ ferme tout de suite.
- V2-151 : les deux « Supprimer » de l'assistant (la liste des packs téléchargés et le pack du style) demandent d'abord, avec le nom du pack. La phrase est celle de la Bibliothèque, avec « Tes morceaux » au lieu de « Tes projets » : cet écran n'a pas droit au mot « projet » (`Tour11NoTechWordTest`). Un texte neuf, dans `t18_02.json`, 14 langues, tiré des deux phrases déjà traduites.
- V2-015 : la ligne « Style du morceau vide : Sans style ▾ » passe au-dessus de « Je pars de zéro », qui crée le morceau au premier toucher.
- V2-038 : dans un style acide, la carte « Pas de mélodie pour l'instant » et le résumé ajoutent « Pas de ligne acide : l'Acid 303 restera libre pour la tienne. » (phrase déjà au catalogue).
- V1-083 : quand la page « Nouveau morceau » s'ouvre avant la fin de la lecture de la liste des morceaux, le nom proposé suit la liste dès qu'elle est lue. Un nom tapé reste, sauf s'il est identique au nom proposé : il est alors pris pour lui et suit la liste.
- V2-122 : refermer une famille arrête l'extrait qui joue ou se prépare, sauf si son style reste visible dans une autre famille ouverte (Lo-fi est aussi sous « Calme »). Si un extrait joue pendant qu'un autre se prépare, les deux s'arrêtent : la première version relançait le second, défaut trouvé par la relecture (`foldingAFamilyStopsTheExcerptAndTheOneBeingPrepared`).

## V1-083 : ce qui a été rejoué
Quatre parcours dans la vraie appli (accueil, Mes projets, morceau vide puis assistant, démarrage à froid) étaient verts au départ : dans ces chemins, c'est « déjà fait » (`T1802NewNameTest`). La panne n'a été reproduite que page ouverte avant la lecture de la liste (`T1802LateListTest`) ; que ce soit ce que le rapport d'origine a vu est déduit, pas prouvé.
La page regarde le nom libre toutes les 250 ms pendant 30 s au plus, car `NewProjectName.suggested` ne prévient pas quand il change. Une liste lue plus tard que 30 s ne serait pas suivie. La ligne qui permettrait d'enlever cette attente, dans `ProjectsViewModel.kt` (interdit à ce lot), facultative :
```kotlin
    var suggested: String by androidx.compose.runtime.mutableStateOf("Mon projet 1")
```

## Ancien test remplacé
`OnboardingUiTest#closingTheAssistantAsksFromTheThirdStep` devient `closingTheAssistantAsksOnceAStyleIsChosen` : il vérifiait que ✕ ferme sans rien dire à l'étape 2, remplacé par « Je touche ✕ après avoir choisi un style : l'appli demande avant de perdre mes choix. »

## Vérifié
- Tests du lot : 19 sur 19 verts, dont celui ajouté après la relecture ; au départ, 11 rouges et 7 verts d'emblée (3 contrôles, 4 parcours du nom).
- 26 anciennes classes des écrans touchés : un rouge sur 217 tests, celui remplacé ci-dessus, vert depuis ; 7 sautés, des sièges `drive`.
- `:project-model:test` : un rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, hérité ; aucune des 17 phrases qu'il cite n'est de ce lot.
- `garde-transverse.sh` : partie appli verte (48 classes, 757 tests) ; elle sort en 1 pour ce seul rouge hérité. Rejouée entière sur `00fe5228b`.
- `selftest.sh` : vert (401 verts, 0 rouge, 168 sautés), joué sur `439bd2620` ; pas rejoué après la correction de la relecture, qui ne touche que `WizardScreen.kt` et un test du lot.
- Captures regardées en entier, thème sombre, français, 360 dp : fenêtre de ✕, fenêtre de suppression, ambiance, haut du résumé, page Nouveau morceau. Pas commitées. Pas regardés : la phrase acide du résumé (plus bas que la capture ; un test la lit), les autres langues et les grands textes.

## Ce qui n'est pas vert, et reste
- V2-015, au premier lancement : la carte « Partir de zéro » de l'accueil (`onboarding/Welcome.kt`, appelée par `AppRoot.kt`) crée le morceau sans montrer son style. Déjà ainsi avant ; ces fichiers ne sont pas à ce lot. La phrase n'est tenue que sur la page « Nouveau morceau » : au chef de trancher.
- V2-026 : revenu sur la page des styles avec un style choisi, le retour Android ferme sans demander (`AppRoot.kt`, interdit), alors que ✕ demande. Déjà ainsi avant.
- V2-122, cas rares : A joue dans une famille et B se prépare dans une autre, en refermer une arrête les deux ; passer de Simple à Pro avec « Calme » ouverte, puis refermer la famille de Lo-fi, n'arrête pas son extrait. Non pris (détail) : fermer une recherche pendant un extrait le laisse jouer.
- Aucun essai sur un vrai téléphone. Les images de référence de l'assistant et de la page Nouveau morceau n'ont pas été comparées ni refaites.
- Aucune clé orpheline : la phrase de la Bibliothèque sert toujours là-bas.
- Le commit des zones de texte repris du chef (`f5b7b105c`) porte un nom de modèle dans sa ligne Co-Authored-By ; laissé tel quel (pas d'amend).

tests: *T1802AssistantTest, *T1802EmptyStyleTest, *T1802LateListTest, *T1802NewNameTest, *OnboardingUiTest
fichiers: app/src/main/java/com/pocketstudio/app/library/StyleFamilies.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt, app/src/test/java/com/pocketstudio/app/journey/T1802NewNameTest.kt, app/src/test/java/com/pocketstudio/app/library/T1802AssistantTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/OnboardingUiTest.kt, app/src/test/java/com/pocketstudio/app/projects/T1802EmptyStyleTest.kt, app/src/test/java/com/pocketstudio/app/projects/T1802LateListTest.kt, project-model/src/main/resources/i18n/ar/t18_02.json, project-model/src/main/resources/i18n/de/t18_02.json, project-model/src/main/resources/i18n/en/t18_02.json, project-model/src/main/resources/i18n/es/t18_02.json, project-model/src/main/resources/i18n/hi/t18_02.json, project-model/src/main/resources/i18n/id/t18_02.json, project-model/src/main/resources/i18n/it/t18_02.json, project-model/src/main/resources/i18n/ja/t18_02.json, project-model/src/main/resources/i18n/ko/t18_02.json, project-model/src/main/resources/i18n/nl/t18_02.json, project-model/src/main/resources/i18n/pl/t18_02.json, project-model/src/main/resources/i18n/pt-BR/t18_02.json, project-model/src/main/resources/i18n/tr/t18_02.json, project-model/src/main/resources/i18n/zh-CN/t18_02.json
chemin: Assistant, ✕ à l'étape après les styles | test: T1802AssistantTest#theCrossAsksOnceAStyleIsChosen
chemin: Assistant, ✕ de retour sur les styles | test: T1802AssistantTest#theCrossAsksBackOnTheStylesToo
chemin: Assistant, liste des packs téléchargés | test: T1802AssistantTest#deletingAPackOfTheListAsksFirst
chemin: Assistant, pack du style | test: T1802AssistantTest#deletingTheStylesPackAsksFirst
chemin: Nouveau morceau, Je pars de zéro | test: T1802EmptyStyleTest#theStyleIsReadBeforeTheTouchThatMakesTheSong
chemin: Assistant, ambiance | test: T1802AssistantTest#noMelodyInAnAcidStyleSaysTheAcidLineGoesToo
chemin: Assistant, résumé | test: T1802AssistantTest#theSummaryWithoutAMelodySaysTheAcidLineIsNotThere
chemin: Nouveau morceau, nom proposé, liste lue après l'ouverture | test: T1802LateListTest#theNameFollowsTheListReadAfterThePage
chemin: Nouveau morceau, nom proposé, démarrage à froid | test: T1802NewNameTest#rightAfterAColdStartTheNameIsNew
chemin: Assistant, famille refermée | test: T1802AssistantTest#foldingAFamilyStopsItsExcerpt
corrige: V2-026 | gravité: moyen
corrige: V2-151 | gravité: moyen
corrige: V2-015 | gravité: moyen
corrige: V2-038 | gravité: moyen
corrige: V1-083 | gravité: moyen
corrige: V2-122 | gravité: moyen
