# Rapport du lot REP-T17-SONS (correcteur)

Branche `eq/rep-t17-sons`, partie de `eq/rep-approot` (0a4987a0). État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : fd106eed, puis ed286c8f (le test des étoiles fait défiler). Vert : 1333a88c, puis 6c9b1d04. Aucun « déjà fait ».

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| T17-109 | tenté | RepT17SonsNamesTest#aTracksPackSoundSaysItsPackInTheLanguage, aNameCutInItsPackDropsThePiece, aNewSongsSoundIsNotCutInItsPacksName, aFamilyNamesItsPackInTheLanguage, theNoteOfAReplacedSoundNamesItsPackInTheLanguage |
| T17-110 | tenté | RepT17SonsScreenTest#theAssistantsPacksAreNamedInTheLanguage, theLibrarysPacksAreNamedInTheLanguage |
| T17-117 | tenté | RepT17SonsScreenTest#theSearchFieldsExamplesAreFoundForThisInstrument, aSearchWithNoHitPromisesNoPackWhenThereIsNone, theLibraryPromisesPacksOnlyWhileSomeAreToCome |
| T17-111 | tenté | NoteNamesTest#onlyFrenchAndPortugueseWriteTheAccentOfRe (project-model) |
| T17-112 | tenté | RepT17SonsNamesTest#theLayersPadIsNamedInTheLanguage |
| T17-134 | tenté | RepT17SonsScreenTest#aPackOfOneSoundSaysOneSoundInTheLibrary, aPackOfOneSoundSaysOneSoundInTheAssistant ; `CountWordsTest` perd ses 5 exceptions « un pack a au moins 2 sons » |
| T17-123 | tenté | RepT17SonsScreenTest#aLinePlaysOnlyInPartsTheSongHas |
| T17-125 | tenté | RepT17SonsScreenTest#theMoodsNumeralsSayTheirChords |
| SONS-ROTATION | tenté | RepT17SonsScreenTest#turningThePhoneLeavesTheNewsWhereTheyWere |
| SONS-LETTRES | tenté | RepT17SonsScreenTest#withBigLettersAFoldedCardStillShowsItsButton, withBigLettersThe303sFoldedCardStillShowsItsButton |
| T12-35 (assistant) | tenté | RepT17SonsScreenTest#aPartsSoundsHaveTheirStar |

6c9b1d04 n'a pas eu son test rouge : vu sur une capture (l'étoile sur deux colonnes coupait « Conseillé » en deux), réparé avec la largeur des autres listes à étoile, revu sur la capture à 100 % et 130 %. Aucun test ne garde cette largeur.

`TrackSoundNameTest` et `MyPiecesFolderFirstTest`, à relire selon la fiche : toujours justes, non modifiés.

## Entrée au paquet 49 : la phrase japonaise du pack
- Accord du chef (2026-12-23), deux changements seulement, sur la tête du paquet be51e49768 fusionnée ici.
- Le test `RepRestesATextsTest#aPackIsOptionalInJapaneseNotToBeDownloadedSomeDay` lisait une clé morte. Ancienne ligne : `"Plus de sons %s : un pack de %d sons (%s), à télécharger seulement si tu veux.",`. Recherche dans tous les `.kt` : aucun écran ne l'utilise plus (seuls les catalogues la portent, et la purge des orphelines l'enlève). Il lit maintenant la clé affichée par `WizardScreen.kt:619` (« Plus de sons %1$s : un pack de %2$s (%3$s)… ») ; ce qu'il exige du japonais n'a pas changé.
- Rouge `25a6e5b8b8` : « ダウンロードは好きなときに。 » (« quand tu veux »). Vert `14c58baa3a` : `ja/rep_t17_sons.json` finit par « ダウンロードは任意です。 » (« facultatif »), comme `home.json`.
- Joué ici : `RepRestesATextsTest` et les tests `I18n*`, 16 tests, 1 rouge : `I18nCatalogTest#noTranslationIsLeftUnused`, sept clés orphelines des lots du train, enlevées par la purge après la dernière zone.

## Ce qui n'est pas vert

- `F58HindiSimpleTest` (project-model) : hérité, annoncé par la consigne d'ouverture.
- `I18nCatalogTest.noTranslationIsLeftUnused` : clés orphelines, 126 lignes sur 14 langues. Vert après `scripts/i18n/purge-orphans.py` (essai annulé). Neuves, de ce lot, dans `home.json` (5) : « %s · %d sons », « %d sons · %s », « %d sons · %s sur l'appareil », « Pack %s : %d sons sur l'appareil. », « Plus de sons %s : un pack de %d sons (%s), à télécharger seulement si tu veux. ». Héritées (4) : `master.json`, `mode.json`, `ultra1z1.json`, `ultra3z5.json`.
- `WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters` : vert seul, rouge quand il tourne après d'autres classes de l'assistant. Le même rouge sort avec le code d'avant ce lot et sans ses tests (`*Wizard*` et `RepAssistantScreenTest`). Cause soupçonnée, non prouvée : la mémoire des cartes repliées, partagée d'une classe à l'autre. Fichier hors liste, non touché. Il peut rougir en CI selon l'ordre du lot parallèle.
- `AccessibilityScanTest` (mixer_export) et `SimpleModeAuditTest`, annoncés rouges et hérités : non joués ici.

## Non pris

- T17-125, chiffres romains du Piano roll (`PianoRoll.kt:1788`) : fichier hors liste.

- T17-109, fiche d'un pad (`rhythm/KitAndPadSheets.kt:286` et `:356-373`, hors liste ; trouvé par la relecture) : la liste « Son » y montre encore « … · Sélection Hard » en français dans les autres langues. La phrase « partout » n'est donc pas tenue là. Remède : `StarterWizard.shownLabel(name)` à l'affichage, la clé existe déjà.
- T17-112, morceaux déjà créés : leur pad garde le nom français.

## À trancher par le chef

- La liste des sources vérifiées de `I18nCatalogTest` (hors liste) refusait mes nouveaux `tr(variable)`. Je ne l'ai pas modifiée : ces textes passent par `packShown`, `soundShown` et `shownLabel`, dont l'expression y figurait déjà. La garde est verte, mais elle ne voit plus chaque appel. Les noms de packs ne sont vérifiés dans les 14 langues que par les tests de ce lot.

## Mesuré

- Avant la fusion de l'intégration : 149 tests de l'appli (liste de la fiche et classes voisines), 1 rouge (`WizardPlainWordsTest`, ci-dessus), 36 sautés (enregistreurs de captures surtout). Rejoués après la fusion : même résultat.
- `:project-model:test` en entier : 1651 tests, 2 rouges (les deux hérités ou admis ci-dessus), 2 sautés.
- `scripts/bench/garde-transverse.sh` : 14 classes, 551 tests, verts ; sa partie « langues » est rouge à cause des clés orphelines, verte après la purge d'essai.
- `scripts/bench/selftest.sh` sur d08e3748 : 391 verts, 0 rouge, 168 sautés. Après lui, des textes seulement.
- Captures regardées en entier, non commitées : assistant (partie, ambiance, ligne) à 100 % et 130 %, bibliothèque.

## Pas vérifié

Rien n'a été vu sur un téléphone ; les textes neufs n'ont pas été relus par des natifs ; le paysage n'a pas été regardé en capture.

tests: --tests '*RepT17Sons*' --tests '*RepAssistant*' --tests '*L35WizardFoldsTest' --tests '*TrackSoundNameTest' --tests '*MyPiecesFolderFirstTest' --tests '*CountWordsTest' --tests '*SoundSearchWordsTest' --tests '*RepApprootPresetStarsTest'

fichiers: project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepRestesATextsTest.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt, app/src/test/java/com/pocketstudio/app/RepT17SonsNamesTest.kt, app/src/test/java/com/pocketstudio/app/library/RepT17SonsScreenTest.kt, docs/decisions/rep-t17-sons.md, project-model/src/main/kotlin/com/pocketstudio/model/NoteNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt, project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt, project-model/src/main/resources/i18n/ar/rep_t17_sons.json, project-model/src/main/resources/i18n/de/rep_t17_sons.json, project-model/src/main/resources/i18n/en/rep_t17_sons.json, project-model/src/main/resources/i18n/es/rep_t17_sons.json, project-model/src/main/resources/i18n/hi/rep_t17_sons.json, project-model/src/main/resources/i18n/id/rep_t17_sons.json, project-model/src/main/resources/i18n/it/rep_t17_sons.json, project-model/src/main/resources/i18n/ja/rep_t17_sons.json, project-model/src/main/resources/i18n/ko/rep_t17_sons.json, project-model/src/main/resources/i18n/nl/rep_t17_sons.json, project-model/src/main/resources/i18n/pl/rep_t17_sons.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_sons.json, project-model/src/main/resources/i18n/tr/rep_t17_sons.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_sons.json, project-model/src/test/kotlin/com/pocketstudio/model/NoteNamesTest.kt, docs/audits/ultra/rep-t17-sons-rapport.md, docs/audits/ultra/rep-t17-sons-relecture.md

chemin: Structure, nom du son d'une piste | test: RepT17SonsNamesTest#aTracksPackSoundSaysItsPackInTheLanguage
chemin: Structure, nom d'un ancien projet coupé | test: RepT17SonsNamesTest#aNameCutInItsPackDropsThePiece
chemin: morceau neuf, nom du son d'une piste | test: RepT17SonsNamesTest#aNewSongsSoundIsNotCutInItsPacksName
chemin: familles de sons | test: RepT17SonsNamesTest#aFamilyNamesItsPackInTheLanguage
chemin: note d'un son remplacé | test: RepT17SonsNamesTest#theNoteOfAReplacedSoundNamesItsPackInTheLanguage
chemin: batterie, pad « Caisse claire (snare) + » | test: RepT17SonsNamesTest#theLayersPadIsNamedInTheLanguage
chemin: assistant, phrase des packs | test: RepT17SonsScreenTest#theAssistantsPacksAreNamedInTheLanguage
chemin: bibliothèque, packs | test: RepT17SonsScreenTest#theLibrarysPacksAreNamedInTheLanguage
chemin: navigateur de sons, exemple de la recherche | test: RepT17SonsScreenTest#theSearchFieldsExamplesAreFoundForThisInstrument
chemin: navigateur de sons, recherche sans résultat | test: RepT17SonsScreenTest#aSearchWithNoHitPromisesNoPackWhenThereIsNone
chemin: bibliothèque, promesse de packs | test: RepT17SonsScreenTest#theLibraryPromisesPacksOnlyWhileSomeAreToCome
chemin: bibliothèque, pack d'un seul son | test: RepT17SonsScreenTest#aPackOfOneSoundSaysOneSoundInTheLibrary
chemin: assistant, pack d'un seul son | test: RepT17SonsScreenTest#aPackOfOneSoundSaysOneSoundInTheAssistant
chemin: assistant, « Joue dans … » | test: RepT17SonsScreenTest#aLinePlaysOnlyInPartsTheSongHas
chemin: assistant, ambiance | test: RepT17SonsScreenTest#theMoodsNumeralsSayTheirChords
chemin: assistant tourné, nouveautés | test: RepT17SonsScreenTest#turningThePhoneLeavesTheNewsWhereTheyWere
chemin: assistant en grandes lettres, carte d'une ligne de batterie repliée | test: RepT17SonsScreenTest#withBigLettersAFoldedCardStillShowsItsButton
chemin: assistant en grandes lettres, carte 303 repliée | test: RepT17SonsScreenTest#withBigLettersThe303sFoldedCardStillShowsItsButton
chemin: assistant, sons d'une partie, ☆ | test: RepT17SonsScreenTest#aPartsSoundsHaveTheirStar
