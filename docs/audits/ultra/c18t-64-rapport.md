# C18T-64 : la fiche du pad, rapport

Branche `eq/c18t-64`, partie de la tête finie de `eq/c18t-36` (`7744fb1d`) ; sa nouvelle tête `54c709c7` est fusionnée dans `f0ab6d5b`. Rouges : `6cfb9bf7` (15 tests rouges, plus `CountWordsTest`). Corrections : `6ad3ad06`, puis `6678b748` (test de la 808 plus complet, phrase arabe). État : « tenté » pour les 10.

## Tentés
- C18-rythme-363 : « Hauteur » règle la note de chaque coup d'un pad en 808. Les autres sons synthétisés gardent le refus. La décision qui remplace DECISIONS.md:123 est dans `docs/decisions/c18t-64.md`.
- C18-rythme-230 : « Arrêter », le temps et le niveau restent sur la carte pendant une prise, au-dessus du découpage et en Mode simple.
- C18-rythme-232 : la feuille d'un pad rechoisit son pad avant de poser un son ou d'ouvrir la bibliothèque.
- C18-rythme-59 : « Capturer tout le morceau ? » dit le nom lu sur le pad.
- C18-rythme-70 : sur le dernier pad, le découpage dit qu'il n'y a plus de pad après lui.
- C18-rythme-71 : « Revenir au son … » nomme le son qui revient.
- C18-rythme-185 : la feuille ouverte montre les sons dès qu'ils sont lus.
- C18-rythme-315 : « Revenir au son … » efface le message d'erreur du pad.
- C18-rythme-346 : « Relâche » n'est plus proposé pour un son « En boucle » ; sa valeur est gardée.
- C18-rythme-463 : une boucle d'un pas dit « à chaque pas » ; les autres passent par `trCount`.

## Déjà faits
- C18-rythme-56 : par C18T-36. Preuve : `C18t64FicheDuPadTest#allPadsNamesAPadByItsSound`, vert avant toute correction.

## Non pris
- C18-rythme-232, une partie : si Android ferme l'appli pendant que la bibliothèque est ouverte (« Plus de sons »), elle revient avec le premier pad choisi. C'est dans `AppRoot.kt` (461, lot C18T-88).

Clés orphelines : aucune créée. « %s (synthétisé) » est retirée des 14 `rhythm.json` et l'ancienne phrase du polyrythme des 14 `write.json`.

## Tests
- `*C18t64*` : 24 tests verts sur `6678b748`. Verts dès le départ : les témoins `control_…` et celui de C18-rythme-56.
- Ancien test modifié : `CountWordsTest#aCountedWordGoesThroughThePluralRule` perd son exemption fausse, remplacée par la phrase d'acceptation de C18-rythme-463.
- Sur les fichiers de `6678b748` : les anciennes classes des écrans touchés (dont les trois à garder vertes) et `:project-model:test` entier (1 718 cas, 1 sauté). Dans l'appli, environ 1 200 cas joués ; 4 692 autres, pris par le filtre dans les classes `…ScreenshotTest`, ont été sautés et ne prouvent rien. 2 rouges, aucun de ce lot :
  - `I18nCatalogTest#noTranslationIsLeftUnused` : 8 clés d'autres lots (`home`, `model`, `record`, `ultra1_export`) ;
  - `SeaRPadBadgesHelpTest#aPadWithItsOwnEffectsIsExplained` : il attend « FX » pour un simple volume, ce que C18T-36 a retiré exprès (V1-144, `ffcf7369`). Le test est à mettre à jour ; il est hors de la liste de ce lot, et ne figurait pas dans les rouges hérités annoncés.
- `garde-transverse.sh`, commencé sur `f0ab6d5b` : 757 tests de l'appli, aucun rouge ; sortie 1 pour sa partie « langues », où seul `noTranslationIsLeftUnused` est rouge. Les deux fichiers de `6678b748` (un test, une phrase arabe) ont changé pendant ce passage ; la série du point précédent a commencé après et les couvre. Avant la fusion de la nouvelle tête de C18T-36, `Tour8KeyboardBigFontTest#phone360At200` (hérité) était rouge ; il est vert depuis.
- `selftest.sh` sur `6678b748` : vert, 401 verts, 0 rouge, 168 sautés (sauts connus du banc).
- Captures regardées en entier, en français, à 360 dp : carte du pad pendant une prise avec le découpage, la même en Mode simple, boucle d'un pas, « Hauteur » sur la 808. Rien de coupé.

## À savoir
- Défaut voisin trouvé par la relecture (lu, pas rejoué) : après un import refusé, « Son d'origine » dans la feuille du pad retire le son mais laisse le message d'erreur (`KitAndPadSheets.kt`, hors de la liste). À donner à un prochain lot.
- Aide de l'outil « Hauteur » : elle dit le curseur « juste en dessous » alors qu'il est au-dessus du texte. C'était déjà le cas pour les sons importés ; la 808 montre maintenant la même phrase.
- Le test de la 808 va jusqu'à la note demandée par l'écran ; l'écriture dans le projet et le son du moteur ont été vérifiés par lecture seulement.
- `docs/DECISIONS.md:884` dit encore qu'on ne peut pas écrire de notes sur un pad : c'est périmé pour la note des coups de la 808, les glissés restent impossibles.
- Les traductions n'ont pas été relues par une personne dont c'est la langue, et les captures des autres langues n'ont pas été regardées.
- Rien n'a été essayé ni écouté sur un vrai téléphone.

tests: C18t64FicheDuPadTest, CountWordsTest, ViewModelFuzzTest, Rythme3Sons18Test, RvmAllPadsGridTest, PadHoldAndTrackDeleteTest, GestureBudgetTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t64FicheDuPadTest.kt, docs/decisions/c18t-64.md, project-model/src/main/resources/i18n/ar/c18t_64.json, project-model/src/main/resources/i18n/ar/rhythm.json, project-model/src/main/resources/i18n/ar/write.json, project-model/src/main/resources/i18n/de/c18t_64.json, project-model/src/main/resources/i18n/de/rhythm.json, project-model/src/main/resources/i18n/de/write.json, project-model/src/main/resources/i18n/en/c18t_64.json, project-model/src/main/resources/i18n/en/rhythm.json, project-model/src/main/resources/i18n/en/write.json, project-model/src/main/resources/i18n/es/c18t_64.json, project-model/src/main/resources/i18n/es/rhythm.json, project-model/src/main/resources/i18n/es/write.json, project-model/src/main/resources/i18n/hi/c18t_64.json, project-model/src/main/resources/i18n/hi/rhythm.json, project-model/src/main/resources/i18n/hi/write.json, project-model/src/main/resources/i18n/id/c18t_64.json, project-model/src/main/resources/i18n/id/rhythm.json, project-model/src/main/resources/i18n/id/write.json, project-model/src/main/resources/i18n/it/c18t_64.json, project-model/src/main/resources/i18n/it/rhythm.json, project-model/src/main/resources/i18n/it/write.json, project-model/src/main/resources/i18n/ja/c18t_64.json, project-model/src/main/resources/i18n/ja/rhythm.json, project-model/src/main/resources/i18n/ja/write.json, project-model/src/main/resources/i18n/ko/c18t_64.json, project-model/src/main/resources/i18n/ko/rhythm.json, project-model/src/main/resources/i18n/ko/write.json, project-model/src/main/resources/i18n/nl/c18t_64.json, project-model/src/main/resources/i18n/nl/rhythm.json, project-model/src/main/resources/i18n/nl/write.json, project-model/src/main/resources/i18n/pl/c18t_64.json, project-model/src/main/resources/i18n/pl/rhythm.json, project-model/src/main/resources/i18n/pl/write.json, project-model/src/main/resources/i18n/pt-BR/c18t_64.json, project-model/src/main/resources/i18n/pt-BR/rhythm.json, project-model/src/main/resources/i18n/pt-BR/write.json, project-model/src/main/resources/i18n/tr/c18t_64.json, project-model/src/main/resources/i18n/tr/rhythm.json, project-model/src/main/resources/i18n/tr/write.json, project-model/src/main/resources/i18n/zh-CN/c18t_64.json, project-model/src/main/resources/i18n/zh-CN/rhythm.json, project-model/src/main/resources/i18n/zh-CN/write.json, docs/audits/ultra/c18t-64-rapport.md, docs/audits/ultra/c18t-64-relecture.md
chemin: Rythme, outil « Hauteur » sur la 808 | test: C18t64FicheDuPadTest#theNoteOfAn808HitCanBeSet
chemin: Rythme, carte « Son du pad », prise en cours | test: C18t64FicheDuPadTest#aTakeCanBeStoppedWhateverIsOpened
chemin: Rythme, découpage ouvert pendant une prise | test: C18t64FicheDuPadTest#aTakeCanBeStoppedOverTheSlicer
chemin: Rythme, Mode simple, prise en cours | test: C18t64FicheDuPadTest#aTakeCanBeStoppedInTheSimpleMode
chemin: Rythme, « Tous les pads », noms | test: C18t64FicheDuPadTest#allPadsNamesAPadByItsSound
chemin: Rythme, feuille d'un pad revenue, son choisi | test: C18t64FicheDuPadTest#aSheetBroughtBackStillChangesItsPad
chemin: Rythme, feuille d'un pad revenue, « Plus de sons » | test: C18t64FicheDuPadTest#aSheetBroughtBackOpensTheLibraryForItsPad
chemin: Rythme, question « Capturer tout le morceau ? » | test: C18t64FicheDuPadTest#theCaptureQuestionNamesThePadByItsSound
chemin: Rythme, découpage du dernier pad | test: C18t64FicheDuPadTest#slicingTheLastPadDoesNotAskForMoreCuts
chemin: Rythme, « Revenir au son … » | test: C18t64FicheDuPadTest#goingBackNamesTheSoundThatComesBack
chemin: Rythme, « Revenir au son … » en Mode simple | test: C18t64FicheDuPadTest#goingBackNamesTheSoundThatComesBackInTheSimpleMode
chemin: Rythme, « Revenir au son … » après un refus | test: C18t64FicheDuPadTest#theRefusalGoesWithTheReturnToTheKitsSound
chemin: Rythme, feuille ouverte pendant la lecture des sons | test: C18t64FicheDuPadTest#theOpenSheetShowsTheSoundsOnceReadBehindTheSameAction
chemin: Rythme, enveloppe d'un son en boucle | test: C18t64FicheDuPadTest#aLoopingSoundOffersNoSilentRelease
chemin: Rythme, boucle d'un pas | test: C18t64FicheDuPadTest#aPadThatLoopsOnOneStepIsSaidInCorrectFrench
corrige: C18-rythme-363 | gravité: moyen
corrige: C18-rythme-230 | gravité: moyen
corrige: C18-rythme-56 | gravité: moyen
corrige: C18-rythme-232 | gravité: moyen
corrige: C18-rythme-59 | gravité: mineur
corrige: C18-rythme-70 | gravité: mineur
corrige: C18-rythme-71 | gravité: mineur
corrige: C18-rythme-185 | gravité: mineur
corrige: C18-rythme-315 | gravité: mineur
corrige: C18-rythme-346 | gravité: mineur
corrige: C18-rythme-463 | gravité: mineur
