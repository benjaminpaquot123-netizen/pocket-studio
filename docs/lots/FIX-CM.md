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
