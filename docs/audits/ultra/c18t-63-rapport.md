# C18T-63 : la grille de batterie sous le doigt, rapport

Branche `eq/c18t-63`, partie de `eq/base-c18t` (`ddcdae61`), intégration `f63bece5` fusionnée. Rouge : `1adf4552`. État : « tenté » pour les 11.

## Tentés
- 443 : deux doigts sur deux rangées de « Tous les pads » écrivent chacun sur la sienne ; un seul « Annuler » défait le tout, au dernier doigt levé.
- 68, 69, 217 : appui long, outil « Force », case touchée ou rangée peinte dans « Tous les pads » : la mesure touchée reste sous les yeux.
- 99 : le curseur d'un coup s'en va avec sa mesure, sans revenir seul.
- 388 : la feuille ne règle que le coup où elle a été ouverte ; elle se ferme si la partie, le pad ou la mesure change, ou si son coup n'arrive jamais.
- 172 : un triolet à cheval sur deux pages ouvre ses réglages depuis l'une ou l'autre moitié.
- 57, 86, 257 : dans « Tous les pads », case du triolet dite, case allumée selon la boucle du pad ; un coup hors de la boucle est annoncé « hors de la boucle, ne joue pas », dans les deux grilles.
- 245 : voyant du pad et nom coloré allumés exactement quand un coup se joue.

Déjà faits : aucun (chaque défaut avait un test rouge). Non pris : aucun. Clé orpheline créée : aucune.

## Tests
- `*C18t63*` : 30 tests verts, dont des témoins `control_…` verts dès le départ. `aSheetWhoseHitNeverCameDoesNotOpenLater` a été écrit avec la correction ; rejoué sur l'ancien code, il y est rouge.
- 67 classes de l'appli qui touchent la grille (555 tests, sautés compris) : vertes, dont toutes celles que la fiche nomme. Sautés : `WriteScreenshotTest` et le siège `HumanRemixJourneyTest`. Aucun ancien test n'exigeait un défaut, aucun n'a été modifié.
- `:project-model:test` entier : 1 rouge, hérité, `I18nCatalogTest.noTranslationIsLeftUnused` (7 clés de `home.json`, `record.json`, `ultra1_export.json`).
- `garde-transverse.sh` : 48 classes, 754 tests, 1 rouge hérité, `Tour8KeyboardBigFontTest#phone360At200`, et le même rouge de catalogue.
- `selftest.sh` : vert, 391 verts, 0 rouge.
- Captures regardées en entier (360 × 780, français) : pads, page 2 avec triolet, feuille ouverte depuis sa seconde moitié, « Tous les pads » en lecture. Rien de coupé par ce lot.

## À savoir
- Les 14 traductions de la mention neuve n'ont pas été relues par une personne dont c'est la langue.
- Rien n'a été essayé sur un vrai téléphone.
- Le curseur « Force » ne se ferme pas quand on change de pad : la fiche ne le demande pas.

tests: C18t63DeuxDoigtsTest, C18t63DitTest, C18t63EcransTest, C18t63FeuilleTest, C18t63GlisseTest, C18t63GrilleTest, C18t63PageTest, C18t63VoyantTest, RvmAllPadsGridTest, Rythme3Sons18Test, Tour6LongPressEmptyCellTest, T16RollCloseTest, RestesAForceSheetStaysTest, AccessibilityAuditTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63DeuxDoigtsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63DitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63EcransTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63FeuilleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63GlisseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63GrilleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63PageTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t63VoyantTest.kt, project-model/src/main/resources/i18n/ar/c18t_63.json, project-model/src/main/resources/i18n/de/c18t_63.json, project-model/src/main/resources/i18n/en/c18t_63.json, project-model/src/main/resources/i18n/es/c18t_63.json, project-model/src/main/resources/i18n/hi/c18t_63.json, project-model/src/main/resources/i18n/id/c18t_63.json, project-model/src/main/resources/i18n/it/c18t_63.json, project-model/src/main/resources/i18n/ja/c18t_63.json, project-model/src/main/resources/i18n/ko/c18t_63.json, project-model/src/main/resources/i18n/nl/c18t_63.json, project-model/src/main/resources/i18n/pl/c18t_63.json, project-model/src/main/resources/i18n/pt-BR/c18t_63.json, project-model/src/main/resources/i18n/tr/c18t_63.json, project-model/src/main/resources/i18n/zh-CN/c18t_63.json, docs/decisions/c18t-63.md, docs/audits/ultra/c18t-63-rapport.md, docs/audits/ultra/c18t-63-relecture.md
chemin: Rythme, « Tous les pads », deux doigts | test: C18t63DeuxDoigtsTest#twoFingersOnTwoRowsEachPaintTheirOwn
chemin: Rythme, feuille d'un coup, musique en marche | test: C18t63EcransTest#aHitsSettingsStayOpenWhileTheMusicPlays
chemin: Rythme, outil Force | test: C18t63EcransTest#theForceToolHoldsTheBarTouched
chemin: Rythme, « Tous les pads », case touchée | test: C18t63PageTest#aCellTouchedAmongAllThePadsHoldsItsBar
chemin: Rythme, « Tous les pads », rangée peinte | test: C18t63PageTest#aRowPaintedAmongAllThePadsHoldsItsBar
chemin: Rythme, curseur de force | test: C18t63GrilleTest#theForceOfAHitLeavesWithItsBar
chemin: Rythme, feuille d'un coup, autre partie | test: C18t63FeuilleTest#theSheetNeverSetsTheHitOfAnotherPart
chemin: Rythme, feuille d'un coup, autre pad | test: C18t63FeuilleTest#theSheetClosesWithItsPad
chemin: Rythme, « Tous les pads », triolet | test: C18t63EcransTest#allPadsDoesNotSayATripletsCellEmpty
chemin: Rythme, « Tous les pads », boucle propre | test: C18t63EcransTest#allPadsLightsTheCellThePadsOwnLoopPlays
chemin: Rythme, triolet sur deux pages | test: C18t63GlisseTest#aTripletsSecondHalfOnTheNextPageOpensItsSettings
chemin: Rythme, voyant d'un pad | test: C18t63VoyantTest#aPadWhoseOnlyHitIsPastItsLoopHasNoLight
chemin: Rythme, coup hors de la boucle, grille du pad | test: C18t63DitTest#aStepPastThePadsLoopIsNotSaidLikeOneThatPlays
chemin: Rythme, coup hors de la boucle, « Tous les pads » | test: C18t63DitTest#allPadsSaysAStepPastThePadsLoopToo
corrige: C18-rythme-443 | gravité: gêne
corrige: C18-rythme-68 | gravité: gêne
corrige: C18-rythme-69 | gravité: gêne
corrige: C18-rythme-217 | gravité: gêne
corrige: C18-rythme-99 | gravité: gêne
corrige: C18-rythme-388 | gravité: gêne
corrige: C18-rythme-57 | gravité: détail
corrige: C18-rythme-86 | gravité: détail
corrige: C18-rythme-172 | gravité: détail
corrige: C18-rythme-245 | gravité: détail
corrige: C18-rythme-257 | gravité: détail
