# Lot MS-4: fresh review (sub-agent that did not write the code)

Range: e6014185..eq/lot-ms4 (MS28-05 kick meter, MS28-06 long pass button). Verdict: no GRAVE.

- Audio callback: measureKick and the kick-apart branch only do math and atomics (CAS on the peak); no allocation, lock, log or JNI.
- Cross-thread: atomics only, frame count release/acquire. No division, log10 guarded (« aucun coup » when no hit).
- JNI getter safe without engine; Kotlin side behind isAvailable + runCatching. Tests check real values. No forbidden file touched.

MINEUR (kept, bentest-only meter):
- Engine.cpp ~1101: kickSeen_ not followed while the meter is off; a hit before switching on opens one spurious 150 ms window (RMS slightly low).
- Engine.cpp ~1101: hit seen per block, window starts at block start (at most one block of pre-hit frames in the RMS).
- Engine.cpp ~1612: meter on sums lane 0 apart (within 1e-5, not bit for bit); off stays bit for bit.
- MoteurSeul.kt ~199: relancerLong() is a no-op if lancer was never called (screen only shows after lancer).

INST-1 (T4BarPagesInSightTest#barChoiceWholeAt130): not fixed in this lot, cause outside its files (see the chef's message).
