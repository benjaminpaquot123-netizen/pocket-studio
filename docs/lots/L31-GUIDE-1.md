# L31-GUIDE-1 (Guide)

Branch `eq/l31-guide-1`, base 867bf777.

## Fixed (red then green)
- CMA-40 (tr): the Guide names the 303's button as the screen writes it (« Bana bir çizgi yaz »). Test `L31Guide1AcidButtonNameTest`.
- TUTOA-46: the dimming around a lit control no longer reads as a page over it; TalkBack reaches the bubble, the lit button and the Guide's bar. Test `L31GuideSpotTest.theBubbleLeavesThePageReadable`.
- CMA-104: lying down, the bubble no longer sends to a missing Guide bar; the bar is there, whole, not under the bubble. Test `L31GuideSpotTest.lyingDownTheBubbleNamesABarThatIsThere`.
- SEA-62: on Condividi (it, 8" tablet, 130 %) the 4 Guide buttons stand on their own line, whole, above the bottom bar (width >= 440 dp). Test `L31GuideSendTest`.

## Not reproduced (guard tests kept green)
- SEA-43: `L31PlusTilesSeenTest` (Plus tiles with the Guide's bar, and with the tuto's line, hi phone360 200 %), `coversNothing` in `L31GuideSpotTest` (no tab, no key under the Guide's bar, upright and lying).
- TUTOA-43 (tour 4 case, fixed in tour 7 D2): `L31GuideMelodyInReachTest` (the button a Guide card names is whole in the panel and in the thumb's half).

## Left
- TUTOA-43, tour 3 lotA/b #15 variant: on the Projects screen « Nouveau morceau guidé » and « Retour » sit at the top: that screen is outside this lot's files.
- Review notes (minor): the 440 dp threshold also takes big phones upright; `guideLedToKeys` is cleared only on a tab change; the Guide spot's dimming tag is no longer visible to tests. Unbounded-height guard added after the review.

## Tests run
- Targeted: L31*, Tour7GuideTargetInPanelTest, GuidePanelTest, GuideJourneyTest, TutoReadabilityBudgetTest, TutoLot4Test: green. No Facile exception changed, Pro ratchet unchanged.
- `:project-model:test` full: green (1530 cases, 0 failures).
- `scripts/bench/selftest.sh --cas`: green.
- Captures: `app/screenshots/l31-guide/` (spot_upright, spot_lying, send_guide_open), looked at whole, no REC pill.
- Fresh sub-agent review: no grave finding.
