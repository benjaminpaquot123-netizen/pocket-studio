package com.pocketstudio.app.rhythm

import com.pocketstudio.model.PadSample

// Kit put in place. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The 16 pads with [pads]' sounds (pad, sound), the others back to the kit's voices: one undo step. */
internal fun RhythmViewModel.putKit(pads: List<Pair<Int, PadSample>>) {
    val byLane = pads.toMap()
    session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = byLane[i]) })) }
}
