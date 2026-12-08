// Lot F12 (CMA-102, « quand je lance un bout de voix depuis le Live, je l'entends »): a remix cell
// launched while Mix cuts the remix's strip is silent; the strip given back (what the Live page now
// sends with the launch), the same cell is heard. The four parts muted in Mix never silence a cell:
// the cells play apart from the song's parts. Included by engine_tests.cpp, after liveremix_tests.inc.

namespace f12 {

static void aCellIsHeardOnceItsStripIsGivenBack() {
    using namespace liveremix;
    ps::Engine engine(kRate);
    installCell(engine, 1, passage(kBar, 300.0f, 0.3f), 16);
    for (int s = 0; s < 4; ++s) engine.post({ps::CommandType::SetStemParam, 1.0f, s, 1});  // every part muted
    engine.post({ps::CommandType::SetChannelMute, 1.0f, 3});  // the remix's strip cut in Mix
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    launchCell(engine, 1, 1);
    auto cut = render(engine, 2 * kBar, 256);
    CHECK(engine.remixCellPlaying() == 1);
    const float silent = rms(cut, kBar + 4800, 48000);
    // The launch gives the strip back: heard, on the same bar loop.
    engine.post({ps::CommandType::SetChannelMute, 0.0f, 3});
    auto heard = render(engine, kBar, 256);
    const float loud = rms(heard, 4800, 48000);
    std::printf("  F12 remix cell: strip cut %.5f, given back %.4f\n", silent, loud);
    CHECK(silent < 1e-4f);
    CHECK(loud > 0.05f);
    CHECK(finiteAndUnclipped(heard));
}

}  // namespace f12

#define PS_F12_TESTS {"f12_remix_cell_heard_once_its_strip_is_given_back", f12::aCellIsHeardOnceItsStripIsGivenBack},
