// REV-128 / REV-100 (docs/lots/REV-128.md): a preview's private engine is light, its pool of long
// effects (LongFxPool) holds a few units instead of the export's full set.
// Included by engine_tests.cpp (kept apart to ease merging).

#if defined(__GLIBC__)
#include <malloc.h>
#endif

namespace rev128 {

using Kind = ps::OfflineRenderer::Kind;

// REV-100: the size is the creator's choice, at creation; the export's engine keeps the full set,
// and the choice ends with that construction (the next engine built on this thread is full).
void testPreviewPoolSize() {
    ps::OfflineRenderer preview(kRate, Kind::Preview);
    ps::OfflineRenderer full(kRate);
    ps::Engine live(kRate);
    const auto& p = preview.engine().mixer().longFxPool();
    const auto& f = full.engine().mixer().longFxPool();
    const auto& l = live.mixer().longFxPool();
    std::printf("  preview pool: %d echoes, %d reverbs, %d tape stops (export: %d, %d, %d)\n", p.echoes.limit(),
                p.reverbs.limit(), p.tapeStops.limit(), f.echoes.limit(), f.reverbs.limit(), f.tapeStops.limit());
    CHECK(preview.kind() == Kind::Preview && full.kind() == Kind::Export);
    CHECK(p.echoes.limit() == ps::LongFxPool::kPreview.echoes);
    CHECK(p.reverbs.limit() == ps::LongFxPool::kPreview.reverbs);
    CHECK(p.tapeStops.limit() == ps::LongFxPool::kPreview.tapeStops);
    CHECK(p.echoes.available() == ps::LongFxPool::kPreview.echoes);
    CHECK(f.echoes.limit() == ps::LongFxPool::kEchoes && f.reverbs.limit() == ps::LongFxPool::kReverbs &&
          f.tapeStops.limit() == ps::LongFxPool::kTapeStops);
    CHECK(l.echoes.limit() == ps::LongFxPool::kEchoes && l.tapeStops.limit() == ps::LongFxPool::kTapeStops);
}

// REV-128: the memory one preview engine holds, measured on the heap (malloc's bytes in use).
#if defined(__GLIBC__) && !defined(__SANITIZE_ADDRESS__)
size_t heapInUse() {
    const struct mallinfo2 m = mallinfo2();
    return m.uordblks + m.hblkhd;
}
size_t engineBytes(Kind kind) {
    const size_t before = heapInUse();
    auto r = std::make_unique<ps::OfflineRenderer>(kRate, kind);
    const size_t after = heapInUse();
    return after > before ? after - before : 0;
}
#endif

void testPreviewHoldsLessMemory() {
#if defined(__GLIBC__) && !defined(__SANITIZE_ADDRESS__)
    const size_t full = engineBytes(Kind::Export), light = engineBytes(Kind::Preview);
    const double mb = 1.0 / (1024.0 * 1024.0);
    std::printf("  engine held: export %.1f MB, preview %.1f MB (%.1f MB less)\n", double(full) * mb, double(light) * mb,
                double(full - std::min(full, light)) * mb);
    CHECK(full > light);
    // The pool's 18.4 MB become about 4.8: well over 10 MB saved per preview.
    CHECK(full - std::min(full, light) > size_t(10) * 1024 * 1024);
#else
    std::printf("  skipped (needs glibc's malloc, not AddressSanitizer's)\n");
#endif
}

// A beat with effects on the drums: `longFx` long ones (echo, reverb, tape stop) among them.
std::vector<float> renderBeat(Kind kind, bool longFx) {
    using S = ps::InsertSlot;
    ps::OfflineRenderer r(kRate, kind);
    r.post({ps::CommandType::SetTempo, 124.0f});
    for (int step = 0; step < 16; step += 4) r.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
    r.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 4});
    r.post({ps::CommandType::SetDrumHit, 0.8f, ps::DrumKit::Snare, 12});
    const int base = ps::Mixer::kDrums * ps::Mixer::kInserts;
    r.post({ps::CommandType::SetInsertType, 0.0f, base + 0, S::DistortionFx});
    r.post({ps::CommandType::SetInsertType, 0.0f, base + 1, S::Chorus});
    if (longFx) {
        r.post({ps::CommandType::SetInsertType, 0.0f, base + 2, S::EchoFx});
        r.post({ps::CommandType::SetInsertType, 0.0f, base + 3, S::ReverbFx});
        r.post({ps::CommandType::SetInsertType, 0.0f, base + 4, S::PingPongFx});
    }
    return r.renderToBuffer(kRate * 4, kRate);
}

// The sound of a preview is the export engine's, to the sample: without long effects, and with
// no more of them than the light pool holds.
void testPreviewSoundsTheSame() {
    for (bool longFx : {false, true}) {
        const auto full = renderBeat(Kind::Export, longFx), light = renderBeat(Kind::Preview, longFx);
        CHECK(full.size() == light.size() && !full.empty());
        size_t differ = 0;
        float peak = 0.0f;
        for (size_t i = 0; i < std::min(full.size(), light.size()); ++i) {
            if (full[i] != light[i]) ++differ;
            peak = std::max(peak, std::fabs(full[i]));
        }
        std::printf("  %s long effects: %zu samples differ of %zu (peak %.3f)\n", longFx ? "with" : "without", differ,
                    full.size(), double(peak));
        CHECK(peak > 0.05f);
        CHECK(differ == 0);
    }
}

// The light pool is never grown in the callback: more long effects than it holds wait for a unit
// (they let the sound through) and the blocks allocate nothing.
void testPreviewNoAllocationWhenPoolIsShort() {
    using S = ps::InsertSlot;
    ps::OfflineRenderer r(kRate, Kind::Preview);
    ps::Engine& engine = r.engine();
    engine.setCommandBudget(0);
    for (int step = 0; step < 16; step += 2) engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    std::vector<float> out(512 * 2);
    for (int i = 0; i < 20; ++i) engine.process(nullptr, 0, 0, out.data(), 512, 2);
    g_allocations = 0;
    g_countAllocations = true;
    // Eight echoes on the drums and the first strips: more than the preview's three.
    for (int k = 0; k < ps::Mixer::kInserts; ++k) engine.post({ps::CommandType::SetInsertType, 0.0f, k, S::EchoFx});
    for (int i = 0; i < 100; ++i) engine.process(nullptr, 0, 0, out.data(), 512, 2);
    g_countAllocations = false;
    const auto& pool = engine.mixer().longFxPool();
    std::printf("  allocations: %d, echoes left in the pool: %d\n", g_allocations.load(), pool.echoes.available());
    CHECK(g_allocations.load() == 0);
    CHECK(pool.echoes.available() == 0);
    bool finite = true;
    for (float v : out) finite = finite && std::isfinite(v);
    CHECK(finite);
}

}  // namespace rev128

#define PS_REV128_TESTS \
    {"rev128_preview_pool_size", rev128::testPreviewPoolSize}, \
    {"rev128_preview_holds_less_memory", rev128::testPreviewHoldsLessMemory}, \
    {"rev128_preview_sounds_the_same", rev128::testPreviewSoundsTheSame}, \
    {"rev128_preview_no_allocation_when_pool_is_short", rev128::testPreviewNoAllocationWhenPoolIsShort},
