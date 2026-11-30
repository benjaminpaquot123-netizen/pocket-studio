// Output buffer grows on underrun (crackles on the phone, 2026-11-30).
#include "OutputTuning.h"

namespace buffertuner_tests {

void testNoUnderrunKeepsTheBuffer() {
    CHECK(ps::BufferTuner::grow(2, 0, 8) == 2);
    CHECK(ps::BufferTuner::grow(5, 0, 8) == 5);
}

void testAnUnderrunAddsOneBurst() {
    CHECK(ps::BufferTuner::grow(2, 1, 8) == 3);
    CHECK(ps::BufferTuner::grow(3, 4, 8) == 4);   // one step at a time, even after many
}

void testTheBufferStaysWithinItsCaps() {
    CHECK(ps::BufferTuner::grow(8, 1, 16) == 8);  // never past 8 bursts
    CHECK(ps::BufferTuner::grow(4, 1, 4) == 4);   // never past the stream's capacity
    CHECK(ps::BufferTuner::grow(5, 1, 3) == 5);   // a small capacity never shrinks it
    int bursts = 2;
    for (int i = 0; i < 20; ++i) bursts = ps::BufferTuner::grow(bursts, 1, 6);
    CHECK(bursts == 6);
}

}  // namespace buffertuner_tests

#define PS_BUFFERTUNER_TESTS \
    {"no_underrun_keeps_the_buffer", buffertuner_tests::testNoUnderrunKeepsTheBuffer}, \
    {"an_underrun_adds_one_burst", buffertuner_tests::testAnUnderrunAddsOneBurst}, \
    {"the_buffer_stays_within_its_caps", buffertuner_tests::testTheBufferStaysWithinItsCaps},
