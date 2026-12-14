# FIX-SONS-D-OFFICE (CI 839, SonReelTest > whatEachStylePlays)

- Cause: the default-sounds list in app/build.gradle.kts was built before the "selection packs" recipes
  (commit 1c2759e5, merged into the package with eq/son-integration). Boom bap's snare and bass moved off
  two machine packs, and five styles' basses moved off their own pack, so 7 carried files were played by no style.
- Choice: remove those 7 lines (no style names them any more); the test is kept and made stricter.
- Test: without real packs, the test now also builds a phone holding only the listed files and checks
  that each one is played by some style (it caught the 5 stale basses the pack-name check missed).
- Proof: red at the "rouge" commit (strangers, then 5 unplayed basses), green at "vert".
- Not done (outside this lot): the selection packs' sounds the styles now play are not in the list;
  adding them needs the real packs and their sha256 (rerun with SON_REEL_PACKS).
