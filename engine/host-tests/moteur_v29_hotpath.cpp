// MS29-02 (docs/audits/ultra/tri-moteur-seul-v29): the callback cost too much. The mixer's strip
// loop now runs a fader or a send that has come to rest as one constant gain for the whole block
// (Smoother::atRest), which must give exactly the samples next() would give, bit for bit: this is
// a speed change, never a change of sound. Checked here on every kind of target, -0 included.

#include "Smoother.h"

#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <limits>

namespace {

int g_failures = 0;
#define CHECK(cond)                                                              \
    do {                                                                         \
        if (!(cond)) {                                                           \
            std::printf("  FAIL %s:%d: %s\n", __FILE__, __LINE__, #cond);        \
            ++g_failures;                                                        \
        }                                                                        \
    } while (0)

uint32_t bits(float f) {
    uint32_t u;
    std::memcpy(&u, &f, sizeof u);
    return u;
}

// Whenever atRest() says so, 64 calls of next() all give target() to the bit.
void testAtRestMeansNextGivesTarget() {
    const float targets[] = {1.0f, 0.5f, 0.0f, -0.0f, -1.0f, 1e-30f, 3.4e38f,
                             std::numeric_limits<float>::infinity()};
    const float starts[] = {1.0f, 0.0f, -0.0f, 0.25f, -2.0f};
    for (float t : targets) {
        for (float s : starts) {
            ps::Smoother a;
            a.configure(48000.0f, 20.0f);
            a.snap(s);
            a.setTarget(t);
            for (int step = 0; step < 4000; ++step) {
                if (a.atRest()) {
                    ps::Smoother b = a;
                    for (int i = 0; i < 64; ++i) CHECK(bits(b.next()) == bits(a.target()));
                }
                a.next();
            }
        }
    }
}

// A smoother snapped to its target is at rest (the common case: faders not touched), except at -0.
void testSnappedIsAtRest() {
    ps::Smoother s;
    s.configure(48000.0f, 20.0f);
    s.snap(0.8f);
    CHECK(s.atRest());
    s.setTarget(0.3f);
    CHECK(!s.atRest());
    s.snap(0.0f);
    CHECK(s.atRest());
    s.snap(-0.0f);
    CHECK(!s.atRest());
    s.snap(std::nanf(""));
    CHECK(!s.atRest());
    s.snap(std::numeric_limits<float>::infinity());
    CHECK(!s.atRest());  // next() would give inf + c * (inf - inf) = NaN, not the target
}

}  // namespace

int main() {
    testAtRestMeansNextGivesTarget();
    testSnappedIsAtRest();
    if (g_failures) {
        std::printf("moteur_v29_hotpath: %d failure(s)\n", g_failures);
        return 1;
    }
    std::printf("moteur_v29_hotpath: OK\n");
    return 0;
}
