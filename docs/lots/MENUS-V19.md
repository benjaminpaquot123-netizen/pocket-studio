# Lot MENUS-V19 : l'accueil de BenStudio Test refait

Demande de Benjamin (2026-12-05) : « Refais tous les menus à l'entrée pour être sûr que tout est clair. Pourquoi tester,
qu'est-ce qui reste, parce qu'il y a trop de menus. »

Branche `eq/menus-v19`. Fichier de l'appli touché : `app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt`
(écran d'accueil seulement ; les écrans pendant un passage ne changent pas).

## Points d'acceptation et preuve

| # | Point | Preuve |
|---|-------|--------|
| 1 | Ligne « Pourquoi tester » en haut | `MenusV19Test.theHomeSaysWhyWhatIsLeftAndHasOneMainButton` (bentest_pourquoi) |
| 2 | Carte « Ce qui reste » aux vrais comptes (Retest.aControler, Retest.jamaisJoues, Scenarios.RATES) ; « Tout est fait » sinon | `whatIsLeftIsCountedAndTheRatesButtonOnlyWhenSome`, `everythingDoneIsSaid` |
| 3 | Un grand bouton « Contrôler puis découvrir » + phrase de préparation (chargeur, volume à moitié) | bentest_controler lance `Retest.controlerPuisDecouvrir` ; bentest_controler_prepa |
| 4 | « Refaire les ratés » seulement s'il y en a | rates = 0 : bentest_rates absent |
| 5 | « Autres tests » replié par défaut, une ligne courte par test (7) | replié : aucun des 7 ; déplié : les 7 |
| 6 | Partie 1, Partie 2, Scénarios complets, Contrôler les correctifs disparus | absents replié et déplié ; `check-apk.sh` refuse leurs tags dans l'APK ; tests adaptés (InAppDriver, RetestCandidats, RetestApresEclair, BoutonMicro ouvrent d'abord « Autres tests »), aucun sauté |
| 7 | Aucune vieille version ; titre « BenStudio Test v19 » | `noOldVersion()` replié et déplié |
| 8 | « Envoyer le rapport maintenant » et « Tout recommencer » (confirmation) en bas, plus petits | texte bodyMedium, la confirmation existante est gardée |
| 9 | Écrans en cours de passage inchangés | l'ancien chemin reste pour tout ce qui n'est pas l'accueil |
| 10 | Français simple, style DESIGN.md | NeonCard + SectionLabel comme le reste de l'appli |

## Captures (Roborazzi, 360 dp, regardées en entier, non commitées)

- **Replié** : titre « BenStudio Test v19 » ; phrase « Pourquoi tester : le robot joue l'appli sur ton téléphone, et le
  rapport dit au chef ce qui marche vraiment. Tes projets ne risquent rien. » ; bloc Préparation (micro autorisé, bouton
  notifications) ; « 12 tests déjà joués » ; carte « CE QUI RESTE » (2 corrections à contrôler, 2 scénarios jamais joués,
  78 ratés de la dernière fois) ; phrase de préparation ; grand bouton orange « Contrôler puis découvrir » ; « Refaire les
  ratés (78) » ; carte « AUTRES TESTS ▾ » ; en bas, les deux boutons pleine largeur au texte plus petit. Rien ne déborde,
  alignements cohérents avec les cartes voisines.
- **Déplié** : la carte montre 7 lignes (titre en gras + une ligne grise courte) : Tout tester, Scénarios rapides, Questions
  à l'oreille, Tests guidés, Écoute au micro, Essai éclair, Retester les corrections. Flèche ▴.
- Défaut vu à la première capture : les deux boutons du bas côte à côte faisaient passer « Envoyer le rapport maintenant »
  sur 3 lignes ; corrigé en les empilant sur toute la largeur.

## Tests

- `./gradlew -q :app:testDebugUnitTest --tests 'com.pocketstudio.bentest.*'`
- `./gradlew -q -PbenTest :app:assembleRelease` puis `bash scripts/bentest/check-apk.sh app/build/outputs/apk/release/app-release.apk`

## Relecture neuve (sous-agent)

Rien de grave : tous les états de l'écran ont été suivis (passage en cours, interrompu, verdict, sous-écrans micro et
liste, accueil), les comptes ne se chevauchent pas, `check-apk.sh` est sain. Points mineurs traités : le test vérifie
maintenant « Tout recommencer » et sa confirmation à l'accueil, et les comptes attendus sont écrits en dur (1 et 2).
Noté sans changement : quand tout est fait, « Contrôler puis découvrir » lance seulement l'étape finale (comme avant).
