# Lot FIX-CM : la CI 924 du paquet cm (run 47225530008)

Base : eq/paquet-cm 57d3f4aa2 (lot COMPO-MODELE + intégration). Branche eq/fix-cm.

## Rouges constatés (tests ciblés, avant correction)

- D1 `CountWordsTest#aCountedWordGoesThroughThePluralRule` : `SessionScreen.kt:849: tr("%d bouts")`.
- D2 `ScreenScanTest#census[GuideScreenshotTest.spot]` : HELP 45 > 30 (16 neufs : `song_section_open_*`, `song_section_play_*`).
- D3 `HumanLucasBugsTest#insererApresInsertsThePartPicked` : « nothing to touch: C ». Cause : la fiche de partie
  a grandi (« Ajouter un Couplet », « ×2 ») ; « Insérer après » est sous le bord de l'écran, le toucher tombait
  hors de la fiche et la fermait. L'appli a raison (la fiche défile) : le test doit faire défiler la fiche.
- D4 émulateur `JourneyTest.aFirstSongWithEveryTool` : « nothing tagged part_menu_1 after 15000 ms »
  (`Journey.openPartSheet`). Cause : C4 regroupe « Drop » et « Drop 2 » en une ligne repliée ; le ⋮ d'une pièce
  n'existe qu'une fois la partie dépliée. Rouge Robolectric : `HumanLucasBugsTest#theJourneyOpensTheSheetOfAPieceOfAFoldedPart`,
  même message.

## Fixes (vert)
- D1: the folded row says « Voir les bouts (N) » / « Cacher les bouts (N) » instead of a counted « %d bouts » (no plural to get wrong; real plural forms left to a lot that owns plurals.json).
- D2: « ? » of Le morceau names the four touchables by pattern (part_open_#, part_play_#, song_section_open_#, song_section_play_#): HELP back under 30, no line added to recensement-acceptes.tsv.
- D3: the test scrolls the part sheet to « Insérer après » (below the phone's edge since C5/C6); the app was right.
- D4: Journey.openPartSheet opens the folded section row first when the piece's ⋮ is hidden; proven by HumanLucasBugsTest#theJourneyOpensTheSheetOfAPieceOfAFoldedPart.
- Screenshots: only nav/guide_spot.png re-recorded (the screen D2 touches). Other baselines (remix_*, tour9_l6_*, guide_*) already differ on the base 57d3f4aa (paquet-cm's C4-C6, CI only compares): left to the paquet.
- Out of list, noted: « Replier Déplié » spoken label of fold_Le morceau (Components.kt, pre-existing).
- Review: openPartSheet waits for Parties' first row before looking for the piece's ⋮ (a list not yet drawn is never taken for a folded piece).
