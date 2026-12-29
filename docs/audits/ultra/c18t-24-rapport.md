# Rapport du lot C18T-24 (correcteur)

Branche `eq/c18t-24`, partie de 11f556b49 (tête finie du 76B). L'intégration du moment (9b03ff266) y est déjà contenue. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : 40f977fe, puis 38c8a068 (après la première relecture). Vert : b5da5df7, puis e56f38fb. Choix : `docs/decisions/c18t-24.md`.

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| C18-fichiers-28 | tenté | C18t24ProjetsTest#anUnreadableProjectStillOffersItsVersionOfBefore, #theMenuOfAnUnreadableProjectOffersItsVersionOfBefore, #theVersionOfBeforeOfAnUnreadableProjectBearsItsName |
| C18-parcours-04 | tenté, en partie (ci-dessous) | C18t24ParcoursTest#theRemixOfTheVersionBeforeIsNotThrownAway ; C18t24ModelTest#theVersionOfBeforeCountsAmongThoseWhoPlayASong |
| C18-fichiers-05 | tenté | C18t24ProjetsTest#aZipWithoutItsSeparatedSongSaysSo |
| C18-fichiers-06 | tenté | C18t24ProjetsTest#aRemixImportedWithoutItsSongSaysSo |
| C18-parcours-05 | tenté | C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks |
| C18-fichiers-25 | tenté | C18t24ProjetsTest#aNameTypedForAnAbandonedSongIsNotGivenToAnotherProject ; C18t24ParcoursTest#aNameTypedForASongNotMadeNeverNamesPadLive |
| AIL-24 | tenté | C18t24LibraryTest#deletingAnInstrumentSaysWhatItsProjectsBecome |
| AIL-33 | tenté | C18t24ModelTest#twoCopiesFromBeforeTheSessionHaveTwoNames, #copiesOfALongNameKeepTheirWords ; C18t24ProjetsTest#theSecondCopyOfBeforeTheSessionIsStillSaidAsOne |
| AIL-35 | tenté | C18t24ModelTest#theSecondPieceIsShownWithoutItsSongToo, #aPieceOfASongWithALongNameIsShownWithoutIt, #theSecondPieceOfASongWithALongNameToo, #aSongWhoseNameEndsWithANumberKeepsThePiecesCount |
| V1-150 (reste : l'assistant) | tenté | C18t24LibraryTest#aSoundTheAssistantPutsOnAPadIsSaidInTheInterfacesLanguage |

`C18t24ModelTest#aRemixWithoutItsSongIsKnownWhenLeavingAndWhenArriving` a été ajouté avec le vert : il lit une fonction qui n'existait pas avant. C'est une couverture en plus, pas une preuve. Les `control…` étaient verts d'emblée : ce sont les témoins.

## Déjà fait

- Aucun des points pris n'était vert d'emblée.

## Non pris

- Détail, consigne du 24/12 : C18-fichiers-31, C18-remix-149, C18-parcours-08, V1-127, V1-153, C18-fichiers-30, C18-fichiers-02, C18-fichiers-26.
- Détail, consigne du 24/12 : `ProjectCatalog.kt`, référence d'un projet dupliqué ou venu d'un .zip (laissé par N8).
- C18-fichiers-02 semble déjà réglé dans le code de départ (`restoreOpening` appelle `ProjectModes.copy`) : lu, pas rejoué.

## En partie : C18-parcours-04

La chanson est protégée et la version qui la tient est nommée : « Nuit (Copie d'avant la dernière séance) ». Reste un effet de cette protection, dans `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt` (`songInUse`), hors de la liste du lot. Trouvé par la relecture neuve, lu dans le code, pas joué dans l'écran :
- Un remix déjà sauvegardé est rouvert, sa chanson est retirée par « Retirer du morceau », puis la poubelle est touchée. La version d'avant tient encore la chanson : la fenêtre refuse et répète « Retire-le d'abord de ce morceau », ce qui est déjà fait. Cela dure jusqu'à la première sauvegarde d'une séance suivante de ce morceau. C'est le cas de C18-remix-89 qui revient ; `C18t33PoubelleTest` reste vert, car il part d'un morceau sans version d'avant.
- Lignes voulues dans `songInUse` (écrites avec la relecture, jamais compilées ni testées) :
  ```kotlin
  val before = tr("Copie d'avant la dernière séance")
  val held = users.count { before in it }
  val binned = users.count { before !in it && it.endsWith(tr(" (corbeille)")) }
  val alive = users.size - held - binned + if (open) 1 else 0
  // names: unchanged
  if (alive == 1 && binned == 0 && held == 0) { /* the return of today, unchanged */ }
  // one more line in the last listOfNotNull:
  tr("Une copie d'avant la dernière séance la garde encore : elle se libère quand tu modifies ce morceau à une prochaine séance, ou quand tu le supprimes et vides la corbeille.").takeIf { held > 0 },
  ```
- À tester avec : version d'avant seule, la même dans la corbeille, deux morceaux, version d'avant plus morceau ouvert.
- Voisin, passager, même fichier (`usedBy - openName`) : chanson retirée, morceau sauvegardé, chanson remise par ↶, poubelle touchée avant la sauvegarde suivante ; le morceau ouvert est alors nommé deux fois.
- La phrase neuve est à traduire dans les 14 langues. Je ne l'ai pas mise dans `c18t_24.json` : sans emploi, elle rougirait `noTranslationIsLeftUnused`.

## Tests changés

- Aucun ancien test n'a changé.
- `aZipMadeFromShareSaysTheSoundItLacks` (neuf) attendait 2,5 s fixes : vert seul, rouge une fois au milieu des anciens tests, car le .zip s'écrit en fond. Il attend maintenant la phrase, 15 s au plus.
- `aZipWithoutItsSeparatedSongSaysSo` (neuf) lit maintenant la phrase elle-même, pas seulement qu'un message existe.
- `theRemixOfTheVersionBeforeIsNotThrownAway` (neuf) attend le nom de la version d'avant, plus celui du morceau seul.

## Ce qui n'est pas vert

- `I18nCatalogTest#noTranslationIsLeftUnused` : 17 clés sans emploi. Aucune ne vient de `c18t_24.json`, et ce lot ne retire aucun texte. À cause de lui seul, la garde transverse sort en code 1.
- `C18t07CreationsTest#myVoiceWithTheListUnreadSinceBeforeHomeNeverGoesOverLive` : instable (annoncé tel). Vert au premier tour groupé, rouge au second (« not in time »), vert rejoué seul, avec le même code de l'appli.

## Mesuré

Sur le code de l'appli de b5da5df7 :
- `:project-model:test` en entier : 1 rouge, ci-dessus.
- Appli, `*C18t24*` et les anciens tests des fonctions touchées (ligne « tests: ») : verts, sauf l'instable ci-dessus.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; langues rouges (ci-dessus).
- Regardés en entier, à 130 % sur 360 dp, en français : le menu d'un projet illisible, la carte d'une copie numérotée, « Supprimer le pack ? » d'un instrument, « C'est prêt » avec deux manques. Rien de coupé.
- Sur e56f38fb : `C18t24*`, `C18t33PoubelleTest`, `StemStore*` et `ProjectCatalog*` verts. `selftest.sh`, la garde transverse et `:project-model:test` en entier y sont rejoués : leurs résultats sont dans la relecture.

## Pas vérifié

- Une chanson séparée dont il manque une seule piste passe pour présente, au départ comme à l'arrivée du .zip (voisin de C18-remix-149, non pris).
- Rien n'a été vu ni entendu sur un téléphone. Android limite un message bref à deux lignes sur les versions récentes : avec un son ET la chanson absents, la fin peut manquer dans ce message ; la fenêtre « C'est prêt » dit tout ensuite.
- Les traductions neuves (deux phrases, 14 langues) n'ont pas été relues par un natif.

tests: --tests '*.C18t33PoubelleTest' --tests '*.StemStoreTest' --tests '*.StemStorePinsTest' --tests '*.ZipSavedLinesTest' --tests '*.ZipSavedWindowTest' --tests '*.Tour5AppProofTest' --tests '*.ShareScreenshotTest' --tests '*.NewProjectNameTest' --tests '*.ZeroProjectsTest' --tests '*.ProjectsSafetyTest' --tests '*.RepAccueilNewSongTest' --tests '*.RepAccueilNameBackTest' --tests '*.RepBarresProjectsTest' --tests '*.AppRootZipSenderTest' --tests '*.C18tN4NameFieldTest' --tests '*.C18tN9NamesTest' --tests '*.MySoundZipTest' --tests '*.C18t62NotAZipTest' --tests '*.WeekInTheLifeTest' --tests '*.C18t32RetourAssistantTest' --tests '*.C18t07AssistantTest' --tests '*.C18t07CreationsTest' --tests '*.C18t07StockagePleinTest' --tests '*.C18t07CopiePendantPriseTest' --tests '*.Review3539AppTest' --tests '*.PadLayersTest' --tests '*.Dialog125DownloadedStyleSoundsTest' --tests '*.WizardRideTest' --tests '*.QuickCreateTest' --tests '*.C18tN10NomsTest' --tests '*.C18t24ProjetsTest' --tests '*.C18t24LibraryTest' --tests '*.C18t24ParcoursTest' --tests '*.C18t76bInstrumentsTest' --tests '*.C18t76bSearchStaysTest' --tests '*.C18t76bLibraryNamesTest' --tests '*.C18t76bRepairedTakesTest' --tests '*.C18t76bLearnTargetsTest' --tests '*.C18tAilleursMutedPadTest' --tests '*.C18tN10InstrumentsTest' --tests '*.C18tN8KnobPagesTest' --tests '*.SoundBrowserCurrentTest'

fichiers: app/src/main/java/com/pocketstudio/app/export/SaveProjectZip.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/main/java/com/pocketstudio/app/remix/StemStore.kt, app/src/test/java/com/pocketstudio/app/journey/C18t24ParcoursTest.kt, app/src/test/java/com/pocketstudio/app/library/C18t24LibraryTest.kt, app/src/test/java/com/pocketstudio/app/projects/C18t24ProjetsTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt, project-model/src/main/resources/i18n/ar/c18t_24.json, project-model/src/main/resources/i18n/de/c18t_24.json, project-model/src/main/resources/i18n/en/c18t_24.json, project-model/src/main/resources/i18n/es/c18t_24.json, project-model/src/main/resources/i18n/hi/c18t_24.json, project-model/src/main/resources/i18n/id/c18t_24.json, project-model/src/main/resources/i18n/it/c18t_24.json, project-model/src/main/resources/i18n/ja/c18t_24.json, project-model/src/main/resources/i18n/ko/c18t_24.json, project-model/src/main/resources/i18n/nl/c18t_24.json, project-model/src/main/resources/i18n/pl/c18t_24.json, project-model/src/main/resources/i18n/pt-BR/c18t_24.json, project-model/src/main/resources/i18n/tr/c18t_24.json, project-model/src/main/resources/i18n/zh-CN/c18t_24.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t24ModelTest.kt, docs/audits/ultra/c18t-24-rapport.md, docs/decisions/c18t-24.md, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t76bInstrumentsTest.kt, app/src/test/java/com/pocketstudio/app/midi/C18t76bLearnTargetsTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18tAilleursMutedPadTest.kt, app/src/test/java/com/pocketstudio/app/projects/C18t76bRepairedTakesTest.kt, app/src/test/java/com/pocketstudio/app/sounds/C18t76bSearchStaysTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t76bLibraryNamesTest.kt

chemin: Mes projets, menu d'un projet illisible | test: C18t24ProjetsTest#theMenuOfAnUnreadableProjectOffersItsVersionOfBefore
chemin: Mes projets, sauvegarder un remix en .zip sans sa chanson | test: C18t24ProjetsTest#aZipWithoutItsSeparatedSongSaysSo
chemin: Mes projets, importer un remix sans sa chanson | test: C18t24ProjetsTest#aRemixImportedWithoutItsSongSaysSo
chemin: Mes projets, deux copies d'avant la séance | test: C18t24ProjetsTest#theSecondCopyOfBeforeTheSessionIsStillSaidAsOne
chemin: Partager, sauvegarder le morceau en .zip | test: C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks
chemin: Remix, supprimer une chanson séparée | test: C18t24ParcoursTest#theRemixOfTheVersionBeforeIsNotThrownAway
chemin: Nouveau morceau, nom tapé puis abandonné | test: C18t24ParcoursTest#aNameTypedForASongNotMadeNeverNamesPadLive
chemin: Bibliothèque, supprimer un instrument | test: C18t24LibraryTest#deletingAnInstrumentSaysWhatItsProjectsBecome
chemin: Assistant, son posé sur un pad | test: C18t24LibraryTest#aSoundTheAssistantPutsOnAPadIsSaidInTheInterfacesLanguage

corrige: C18-fichiers-28 | gravité: moyen
corrige: C18-parcours-04 | gravité: moyen
corrige: C18-fichiers-05 | gravité: moyen
corrige: C18-fichiers-06 | gravité: moyen
corrige: C18-parcours-05 | gravité: moyen
corrige: C18-fichiers-25 | gravité: moyen
corrige: AIL-24 | gravité: moyen
corrige: AIL-33 | gravité: moyen
corrige: AIL-35 | gravité: moyen
corrige: V1-150 | gravité: moyen

## Paquet 53 (écrit après coup par la discussion du paquet, 2026-12-29)
Cette branche porte deux lots, 24 et 76B (`c18t-76b-rapport.md`) : les lignes « tests: » et « fichiers: » nomment maintenant aussi ceux du 76B. Aucun code changé.
