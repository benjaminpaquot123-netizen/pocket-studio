# Lot UI-RESTES

Branche `eq/ui-restes`, partie de `ccr-80af1a1b-mn0wec` (050b784d9).

| Défaut | État | Preuve |
|---|---|---|
| CS-G1 : une durée « environ 3 min » est proposée au départ | fait | rouge 9177338d, vert 10305dfe ; `WizardMediumLengthTest` (Court / Moyen ~3 min / Complet, Moyen par défaut) |
| CS-G2 (2e moitié) : « Partir de zéro » propose un style | fait | rouge 47d63767, vert 10305dfe ; `EmptyStartStyleTest` (sélecteur de style sur la page Nouveau morceau, le projet vide prend le style choisi) |
| P-g12 : je nomme mon projet quand je l'enregistre | bloqué (tenté puis retiré) | « Sauvegardé » rendu touchable (1152085c) volait le toucher de « Mes projets » : il est dans le même bouton ; `Tour3RenameIdleTest` et `Tour3StudioRenameIdleTest` rouges avec, verts sans. Il faut un autre geste (demander le nom à la création, NewProjectPage + ProjectsViewModel) : à trancher par le chef |
| CS-8 : le nombre de parties est le même sur chaque écran | fait | rouge 8d7f8ffb, vert 83f84849 ; `Plurals.lengthWords` ne compte plus les lignes du morceau, `LaunchRuleTest` (« 12 mes. · 0:24 »), `Tour9L8ShareWordsTest` |
| CS-9 : ▶ « cette partie » joue toute la partie (16 mesures) | fait | défaut de l'appli, pas du banc (preuve sans banc : `PartPlayWholeRowTest`, moteur factice, rouge songIndex −1) ; rouge b0d2b323, vert b5360c8c ; 40 classes voisines (boucle, partie, morceau) vertes |
| P-g13 : le fichier exporté porte le nom tapé | fait avant ce lot | déjà corrigé et constaté au tour 13 (b746c6beb) ; rien à changer ici |
| P-g15 : on coupe le limiteur quel que soit le préréglage, Club compris | fait | rouge 3d3d4550, vert 9daa0a91 ; `LimiterOffFromAnyPresetTest` |
| P-g18 : effet d'insert depuis le mixeur en deux touchers | fait avant ce lot | déjà corrigé et constaté au tour 13 (b746c6beb) ; `EffectsBox.kt` non touché |
| S-g21 : la puce de volume du tuto affiche la cible de son style | bloqué | il faut `TutoChecks.kt`, `LoudnessTarget.kt` ou `MasterLoudness.kt`, ou poser un style sur le projet du tuto (zone tuto) : tous hors liste |
| Test instable tablette `theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` | tenté, non reproduit | trace CI 871 (essai 1) : le modèle a 2 projets (nav-test, autre_robot), l'écran « Mes projets » n'en dessine qu'un pendant 20 s ; en local la classe entière est verte 6 fois sur 6 ; sans rouge prouvé, pas de correctif. Suite proposée : un lot banc ajoute à `traceProjets` (Scenarios.kt, hors liste) l'état du cycle de vie et la taille du dialogue |

Capture regardée en entier : `app/screenshots/share_sheet.png` (puce « Désactivée » à côté de Club).

Relecture neuve (sous-agent) : rien de grave. Corrigé : `partLoopRow` remis à -1 quand « ⟳ Partie » s'éteint. Notés mineurs : `createEmpty` sans test du projet créé (style, tempo) ; `Tour9L8ShareWordsTest` cherche « 23 » dans tout l'écran.

Self-test du banc vert sur ce6d31ee : 382 verts, 0 rouge (avant le retrait de P-g12 : 2 rouges de renommage, cause prouvée). shards selftest et policy verts.

## Correction après la CI 883 rouge (lot FIX-UI-RESTES, branche `eq/fix-ui-restes`)

| Test rouge | État | Preuve |
|---|---|---|
| `ScaledWindowsTest#noWindowIsOpenedOutsideTheScaledWrappers` | fait | menu « Style du morceau vide » passé à `ScaledDropdownMenu` (4dcac720) ; 4/4 verts |
| `Tour11NoTechWordTest#theseScreensSayMorceauAndPartager` | fait | « Style du projet vide » devient « Style du morceau vide », 14 langues (4dcac720) ; 2/2 verts |
| `I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource` | fait | `tr(it.name)` devient `tr(s.name)`, source déjà vérifiée (4dcac720) |
| `I18nCatalogTest#noTranslationIsLeftUnused` | fait | clé orpheline « (avec les reprises : %d) » retirée des 14 `i18n/*/partage.json` (lot FIX-UI-RESTES-2) |
| `HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly` | fait | vert sur le parent f6d5729f, rouge avec le lot : CS-9 faisait jouer la ligne du morceau au ▶ du Remix (« ⟳ Partie » allumé). CS-9 réservé à « ▶ cette partie » ; rouge ec42c147 (`PartPlayWholeRowTest#theGeneralPlayWithPartLoopOnStillLoopsTheSceneAlone`), vert c4a37ee6 ; HumanRemix et PartPlayWholeRow verts |
| `Tour9L8ShareWordsTest#theNewWordsAreTranslatedEverywhere` | fait | rouge CI 888 : la clé retirée « (avec les reprises : %d) » restait dans la liste du test ; retirée du test, aucun `tr` dans app/src/main |

Effet voulu noté par la relecture : le bouton boucle du mixeur, `loopOnEdit` et un Start MIDI avec « ⟳ Partie » rebouclent la scène seule (comme avant CS-9).
