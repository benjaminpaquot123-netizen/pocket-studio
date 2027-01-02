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

// Tour 10, SON-3: after a busy passage the buffer came back down only when the user touched the
// setting, so the sound stayed late for good. The UI polls the stream every 100 ms: after 10 s
// without a new underrun, one burst comes off, down to the user's own choice, never below it.
int pollFor(int bursts, int seconds, int userBursts, int xrunAtSecond = -1) {
    int64_t quietSince = 0;
    for (int64_t ms = 0; ms <= seconds * 1000; ms += 100) {
        const int newXruns = (xrunAtSecond >= 0 && ms == xrunAtSecond * 1000) ? 1 : 0;
        bursts = ps::BufferTuner::next(bursts, newXruns, ms, quietSince, userBursts, 8);
    }
    return bursts;
}

void testTheBufferShrinksBackWithinAMinute() {
    CHECK(pollFor(8, 9, 2) == 8);    // quiet 9 s: nothing comes off yet
    CHECK(pollFor(8, 10, 2) == 7);   // 10 s: one burst
    CHECK(pollFor(8, 60, 2) == 2);   // a minute: back to the user's two bursts
    CHECK(pollFor(8, 600, 2) == 2);  // never below the user's choice
    CHECK(pollFor(3, 600, 4) == 3);  // nor up to it: shrinking never grows
}

void testAnUnderrunRestartsTheQuietWait() {
    // Grown to 6 at second 0, then an underrun at 25 s: up to the next burst, the wait starts over.
    CHECK(pollFor(6, 24, 2) == 4);           // 10 s and 20 s: two bursts off
    CHECK(pollFor(6, 25, 2, 25) == 5);       // the underrun adds one back
    CHECK(pollFor(6, 34, 2, 25) == 5);       // 9 s after it: still 5
    CHECK(pollFor(6, 35, 2, 25) == 4);       // 10 s after it: one off again
}

}  // namespace buffertuner_tests

#define PS_BUFFERTUNER_TESTS \
    {"no_underrun_keeps_the_buffer", buffertuner_tests::testNoUnderrunKeepsTheBuffer}, \
    {"an_underrun_adds_one_burst", buffertuner_tests::testAnUnderrunAddsOneBurst}, \
    {"the_buffer_stays_within_its_caps", buffertuner_tests::testTheBufferStaysWithinItsCaps}, \
    {"the_buffer_shrinks_back_within_a_minute", buffertuner_tests::testTheBufferShrinksBackWithinAMinute}, \
    {"an_underrun_restarts_the_quiet_wait", buffertuner_tests::testAnUnderrunRestartsTheQuietWait},
