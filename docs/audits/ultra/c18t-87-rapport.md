# C18T-87 : kits, packs, pads et leurs boucles (rapport)

Base : 60fdc714900e6cd67753c3f2aad045548f0ac0f0. Branche : `eq/c18t-87`. Base commune fusionnée ensuite : `eq/c18t-base2` à 9edabfe11, sans conflit. Code testé : f0ff96f95. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-87.md`.

tests: *C18t87SonsTest *C18t87PadsTest *C18t87KitPendantTest *C18t87ConseilTest *C18t87Pack808Test *C18t87ChokeTest *C18t87DeuxDoigtsTest *C18t87KitLangueTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmChooseKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLoadKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLoadPackKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPackImport.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSamples.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPutKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSampleJob.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmUndoDone.kt app/src/main/java/com/pocketstudio/app/rhythm/ZipPack.kt project-model/src/main/resources/i18n/ app/src/test/java/com/pocketstudio/app/rhythm/

Dans `i18n/`, seulement `c18t_87.json` (14 langues, 3 clés neuves).

## Défauts

corrige: S10 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t87SonsTest#s10_aKitTooBigForTheMemorySaysSoAndLetsGo
corrige: S02 | gravité: moyen
corrige: S11 | gravité: moyen
corrige: C18-rythme-3 | gravité: moyen
corrige: C18-rythme-5 | gravité: moyen
corrige: C18-rythme-6 | gravité: moyen
corrige: C18-rythme-7 | gravité: moyen
corrige: C18-rythme-215 | gravité: moyen
corrige: C18-rythme-287 | gravité: moyen
corrige: C18-rythme-290 | gravité: moyen
corrige: C18-rythme-364 | gravité: moyen
corrige: C18-rythme-399 | gravité: moyen

En partie : C18-rythme-444. Non tenu, faute du fichier : C18-rythme-423 (plus bas). Sans numéro : la tuile du kit chargé, dans une autre langue.

Phrases d'acceptation :

- S10 : « Un kit trop gros pour la mémoire : l'appli me le dit et je peux continuer à travailler. » (C18t87SonsTest#s10_…). Kits de la banque et packs : l'erreur de mémoire est attrapée, le kit d'avant reste.
- S02 : « Je change de kit : aucun pad ne garde la voix du kit d'avant. » (C18t87SonsTest#s02_…)
- S11 : « J'importe un son pendant qu'un kit arrive : il est sur le pad, ou l'appli me dit d'attendre. » (C18t87SonsTest#s11_…). L'appli dit d'attendre.
- C18-rythme-3 : « Choisir le kit déjà en place puis toucher « Annuler » ne retire rien de ce que j'ai fait avant. » (C18t87PadsTest#choosingTheKitAlreadyThereThenUndoKeepsTheLastHit)
- C18-rythme-5 : « Les sons d'un pack numéroté vont sur les pads dans l'ordre de leurs numéros : 1, 2, 3… 10, 11. » (C18t87PadsTest#aNumberedPackGoesOnThePadsInItsOwnOrder)
- C18-rythme-6 : « Import d'un pack sur un téléphone plein : l'appli dit que la place manque, pas que les fichiers sont illisibles. » (C18t87ConseilTest#aPackOnAFullPhoneIsNotSaidUnreadable)
- C18-rythme-7 : « Un pack avec un son de plus de 64 Mo est refusé avec la vraie raison : ce son, nommé, dépasse 64 Mo, et non « plus de 256 Mo ». » (C18t87PadsTest#aPackWithOneHugeSoundIsNotSaidOver256Mo)
- C18-rythme-215 : « Un kit choisi pendant qu'un autre se charge reste sur les pads, ou l'appli me dit de patienter et ne change rien. » (C18t87KitPendantTest#theLastKitChosenIsTheOneOnThePads). L'appli dit de patienter.
- C18-rythme-287 : « Banque déjà sur le téléphone : « Kit ▾ » montre ses kits dès la réouverture ; illisible, la feuille le dit au lieu de conseiller de la télécharger. » (C18t87ConseilTest#theBankOnThePhoneIsLookedIntoWhenTheKitsOpen, #aBankThatDoesNotOpenIsSaidInTheSheet). La banque s'ouvre avec la feuille, pas au démarrage : les tuiles arrivent après « Ouverture de la bibliothèque… ».
- C18-rythme-290 : « Un pack plus long que les pads restants : l'import dit combien de sons n'ont pas trouvé de pad. » (C18t87ConseilTest#aPackLongerThanThePadsLeftSaysWhatStayedOut)
- C18-rythme-364 : « Choisir un pack comme kit garde la basse 808 du morceau, ou l'appli dit qu'elle est remplacée. » (C18t87Pack808Test#aPackKitKeepsThe808BassOrSaysSo). Elle est gardée, et c'est dit.
- C18-rythme-399 : « Un autre son mis sur le charley fermé du kit coupe encore le charley ouvert. » (C18t87ChokeTest#anotherClosedHatStillCutsTheOpenOne)
- « Kit ▾ » dans une autre langue : la tuile du kit chargé est cochée comme en français (C18t87KitLangueTest, anglais et japonais).
- Point 6 : « J'essaie une autre mesure, je vide un pad, puis je change la longueur et reviens à l'ancienne mesure : le pad vidé reste vide. » (C18t87PadsTest#aPadEmptiedStaysEmptyWhenTheOldMetreComesBack, avec et sans changement de longueur ; les autres pads gardent leurs coups). Défaut noté dans les limites de `c18t-n12-rapport.md`, sans numéro.

## Chemins

chemin: Rythme, « Kit ▾ », changer de kit | test: C18t87SonsTest#s02_aKitLeavesNoVoiceOfTheKitBefore
chemin: Rythme, « Kit ▾ », kit trop gros | test: C18t87SonsTest#s10_aKitTooBigForTheMemorySaysSoAndLetsGo
chemin: Feuille du pad, importer pendant qu'un kit arrive | test: C18t87SonsTest#s11_aSoundImportedWhileAKitComesIsKeptOrRefusedAloud
chemin: Rythme, « Kit ▾ », kit déjà là, « Annuler » | test: C18t87PadsTest#choosingTheKitAlreadyThereThenUndoKeepsTheLastHit
chemin: Feuille du pad, « .zip », pack numéroté | test: C18t87PadsTest#aNumberedPackGoesOnThePadsInItsOwnOrder
chemin: Feuille du pad, « .zip », son de plus de 64 Mo | test: C18t87PadsTest#aPackWithOneHugeSoundIsNotSaidOver256Mo
chemin: Feuille du pad, « .zip », téléphone plein | test: C18t87ConseilTest#aPackOnAFullPhoneIsNotSaidUnreadable
chemin: Feuille du pad, « .zip », pack trop long | test: C18t87ConseilTest#aPackLongerThanThePadsLeftSaysWhatStayedOut
chemin: Rythme, « Kit ▾ » après réouverture | test: C18t87ConseilTest#theBankOnThePhoneIsLookedIntoWhenTheKitsOpen
chemin: Rythme, « Kit ▾ », banque illisible | test: C18t87ConseilTest#aBankThatDoesNotOpenIsSaidInTheSheet
chemin: Rythme, « Kit ▾ », deux kits coup sur coup | test: C18t87KitPendantTest#theLastKitChosenIsTheOneOnThePads
chemin: Rythme, « Kit ▾ », pack et basse 808 | test: C18t87Pack808Test#aPackKitKeepsThe808BassOrSaysSo
chemin: Feuille du pad, autre son sur le charley fermé | test: C18t87ChokeTest#anotherClosedHatStillCutsTheOpenOne
chemin: Rythme, carte du son du pad, deux doigts | test: C18t87DeuxDoigtsTest#aSliderHeldKeepsToItsPadWhenAnotherIsPlayed
chemin: Rythme, « Kit ▾ » en anglais | test: C18t87KitLangueTest#thePackOnThePadsIsTickedInEnglish
chemin: Rythme, autre mesure, deux mesures de long, vider un pad, retour | test: C18t87PadsTest#aPadEmptiedStaysEmptyWhenTheOldMetreComesBack
chemin: Rythme, « Kit ▾ » en japonais | test: C18t87KitLangueTest#thePackOnThePadsIsTickedInJapanese

## En partie

- C18-rythme-423 : « Batterie raccourcie : chaque coup entendu d'un pad à boucle propre a sa case à l'écran et se retire. » **Toujours là** : le moteur reçoit la longueur brute, depuis `RvmDrumPush.kt`, interdit au lot. Un premier essai plafonnait la boucle dans `Project.kt` seul ; la relecture a montré qu'il désaccordait l'écran, l'export MIDI et l'enregistrement du son entendu. Il est retiré. Les trois lignes vont ensemble, jamais l'une sans les autres :
  - `Project.kt:603` : `fun loopSteps(patternSteps: Int): Int = if (length > 0) minOf(length, patternSteps) else patternSteps`
  - `RvmDrumPush.kt:17` : `NativeEngine.setDrumLaneSteps(lane, if (l.length > 0) l.loopSteps(drums.steps) else 0)`
  - `RvmDrumPush.kt:70` : `if (!waitsFor(LiveSlots.DRUMS)) NativeEngine.setDrumLaneSteps(lane, drums.lanes[lane].let { if (it.length > 0) it.loopSteps(drums.steps) else 0 })`
  Le test est prêt dans l'historique : `git show a219176b3:project-model/src/test/kotlin/com/pocketstudio/model/C18t87PadLoopTest.kt` (deux rouges sur la base, verts avec la première ligne).
- C18-rythme-444 : « Je tiens un curseur du pad et je frappe un autre pad : le curseur ne règle que le premier. » L'autre pad n'est plus jamais réglé (C18t87DeuxDoigtsTest#aSliderHeldKeepsToItsPadWhenAnotherIsPlayed). Mais, pour les curseurs du son importé (début, fin, hauteur, volume), le curseur ne règle plus rien tant que l'autre pad est choisi : l'action ne dit pas son pad. Voulu dans `AppRoot.kt:3885` (interdit) : remplacer `editSample = rhythmVm::editPadSample` par `editSampleOf = rhythmVm::editPadSampleOf`, avec dans `RhythmActions` (`RhythmScreen.kt`) `val editSampleOf: (lane: Int, key: String?, transform: (PadSample) -> PadSample) -> Unit = { _, _, _ -> }`, appelée avec le pad de la carte.

## Non pris

- 231, 386, 408, 436 et S09 : non pris (détail, consigne du 24/12).
- Aucun point « déjà fait » : chaque défaut avait son test rouge.

## Tests joués

- Avant les corrections : 24 tests `C18t87*` de l'appli, 15 rouges ; 4 du modèle, 2 rouges. Les autres sont des témoins. Des tests ont été ajoutés ou refaits en cours de route (`C18t87ConseilTest`, `C18t87KitLangueTest`) : remis sur l'ancien `RvmPackImport.kt`, `RvmChooseKit.kt` et `KitAndPadSheets.kt`, 6 de leurs 9 tests sont rouges, les 3 autres sont les témoins.
- Point 6 : rouge après la fusion (le coup du quatrième temps revenait), vert ensuite. Son refusé par le moteur : le test est rouge sur le `RvmPackImport.kt` de fbf400e75, vert ensuite.
- Après, sur f0ff96f95, base commune fusionnée :
  - `:project-model:test` entier : 2415 tests, 1 sauté, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité : 17 clés orphelines, aucune de ce lot).
  - 85 classes qui touchent ces fichiers ou la mesure, dont les 8 du lot (27 tests) : 817 tests, 114 sautés, 0 rouge.
  - `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; seule sa partie « langues » est rouge, pour le même `I18nCatalogTest#noTranslationIsLeftUnused`, hérité.
  - `scripts/bench/selftest.sh` : joué sur le commit de ce rapport ; son résultat est dans la relecture.

## Limites

- Un kit abandonné faute de mémoire laisse les sons déjà préparés dans `PadSamples.waiting` jusqu'à dix minutes (`PadSamples.kt` n'est pas permis) : un nouvel essai immédiat a donc un peu moins de mémoire.
- La mémoire pleine, le téléphone plein et la banque illisible sont simulés dans les tests : rien n'a été essayé sur un vrai téléphone.
- Le même kit intégré choisi deux fois de suite, le message encore affiché : son « Annuler » ne défait plus le premier choix ; l'annulation générale le défait.
- « Kit ▾ » n'ouvre que la banque choisie ; après un échec d'ouverture, rouvrir la feuille ne réessaie pas.
- Pendant un enregistrement au micro, le refus dit « un son est en cours de préparation ».
- Import arrêté faute de place ou de mémoire : la raison est dite, pas le nombre de sons non posés.
- La voix « Rumble » du morceau reste aussi, sur un pad libre qui a des coups, sans être annoncée.
- Le test 287 prouve que la banque est ouverte avec la feuille, pas que ses tuiles s'affichent ; l'ordre d'un dossier et la mémoire pleine pendant un kit de la banque n'ont pas de test à eux.
