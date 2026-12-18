#pragma once

namespace ps::freekicks {

// The free kicks built into the engine (docs/audits/ultra/KICKS-LIBRES.md, CC0, THIRD_PARTY.md):
// 48 kHz mono, peak at 0 dBFS. Order is part of the JNI contract (DrumKit::Sample, PadVoice.SAMPLE):
// append only, as in engine/third_party/freekicks.cmake.
enum Id : int {
    X0xProc1 = 0,  // x0xproc1-kick: tight, its tail at 66 Hz
    SdbKit,        // sdbkit-kick: deep, its tail at 43 Hz
    BdAda,         // bd_ada: short, its tail near 53 Hz
    kCount
};

struct Table {
    const float* data = nullptr;
    int frames = 0;
};

// The kick decoded to float. The first call decodes all of them (allocates): call it off the
// audio thread (DrumKit::prepare); the table then lives for the program's lifetime.
// An unknown id gives an empty table.
Table get(int id);

}  // namespace ps::freekicks
