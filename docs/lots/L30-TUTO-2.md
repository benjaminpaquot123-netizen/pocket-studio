# L30-TUTO-2 : tuto 4/6 (suite), rapport

Branche `eq/l30-tuto-2`, base 0780cafa5.

## Corrigés (tentés, à constater par un testeur)
- **TUTOB-53** (arrêter la démo) : le bouton touché pendant la démo l'arrête et ne passe pas à la suite. Test : `L30Tuto2DemoEndTest` (rouge f01a5f93, vert 0f7f39f7).
- **TUTOB-56** (écouter son résultat) : après « Écouter mon résultat », l'étape le dit (« Ton résultat est entendu. Écoute maintenant l'exemple pour finir l'étape. », ou l'inverse), clé dans les 14 langues. Test rouge d8cc1c2e, vert cc094f47.
- **TUTOB-66** (combien de coups, et où) : la variation « Drop 2 » des tutos afro_house, amapiano, deep_house, speed_garage et house dit « 4 cases/coups » sur le pad nommé, aux deux niveaux ; l'étape attend les 4. Test : `L30Tuto2HowManyHitsTest` (rouge 17cd686d, vert e604de67) ; `Tour6TutoVariationTargetTest` fait désormais autant de coups que le texte en demande.
- **TUTOB-46** (Aller à la partie pendant la lecture) : la musique s'arrête d'abord (l'écran ne suit plus la tête de lecture), puis la partie s'ouvre (`TutoController.fulfilNeed`). Test : `L30Tuto2GoToPartPlayingTest` (rouge 304f984e, vert d7c9c3e2).

## Pas reproduits (test vert gardé)
- **TUTOB-62** : chaque bouton nommé par le tuto existe sous ce nom (`L30Tuto2TabNameTest`, 8a71ea98).
- **TUTOB-57** : au niveau du contrôleur, la démo de chaque étape swing mène au réglage Swing (`rhythm.swing`) et le doigt ne va jamais sur une case (`L30Tuto2DemoFingerTest`, 1a21e3f1).

## Laissés
- TUTOB-66 : les cases en pointillés pour la variation demanderaient `TutoKind.kt` (interdit) ; le « où » est dit en mots.
- tech_house « entre les kicks » laissé tel quel (déjà précis).
- TUTOB-57 : l'emplacement `tutoPlace` d'AppRoot (fichier interdit) peut être périmé ; à regarder dans un lot qui a AppRoot.
- `TutoJourneyTest` pas joué en local (trop long) : laissé à la CI.

## Tests joués
- app : L30Tuto2DemoEndTest, L30Tuto2DemoFingerTest, L30Tuto2GoToPartPlayingTest, Tour9TutoGoToThePartTest, TutoLot4ControllerTest, TutoLot4Test, TutoReadabilityBudgetTest, TutoReadabilityRuleTest, Tour9TutoListenHeardNotSkippedTest, L29Tuto1SkipLineTest, TutoTest, AppTextsTest : verts.
- `:project-model:test` complet (1491 tests) : vert après l'adaptation de Tour6TutoVariationTargetTest.
- Captures `TutoScreenshotTest` réenregistrées : inchangées, regardées en entier.
- `scripts/bench/selftest.sh --cas` : vert.
- Cliquet de lisibilité non relevé.

## Relecture neuve (sous-agent)
Rien de grave. Notes mineures laissées :
- Après « Arrêter » la démo, un « Suivant » voulu dans les 1,2 s est ignoré (il faut retoucher) : c'est le prix de TUTOB-53, gardé.
- « Aller à la partie » arrête la musique même si la partie ne change pas : sans effet gênant.
- `L30Tuto2DemoFingerTest` est un garde-fou (TUTOB-57 pas reproduit), pas une preuve rouge-vert.
- `L30Tuto2DemoEndTest` s'appuie sur l'horloge de Robolectric ; une horloge injectée le rendrait plus stable.
