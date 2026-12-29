package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project

// Sidechain. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * S5: the sidechain's key and the « Musique » bus. Every strip's membership is said (a strip
 * left in the bus by another project must not stay there); a project without the bus sends
 * none, its depth 0: the engine mixes as before.
 */
internal fun RhythmViewModel.pushSidechain(p: Project) {
    // A pump on « Le son du kick » without a key of its own follows the kick's pad (audit 06).
    val key = p.mixer.heardSidechainKey
    if (!NativeEngine.isCapturing) liveSidechainKey = key
    NativeEngine.setSidechainKey(key)
    val bus = p.mixer.musicBus
    NativeEngine.setMusicBusDuck(bus?.depth ?: 0f, bus?.lowDepth ?: 0f, bus?.release ?: 0.35f)
    for (ch in Mixer.TRACK_STRIPS) if (ch != MASTER) NativeEngine.setMusicBusMember(ch, bus != null && ch in bus.members)
    for (b in 0 until com.pocketstudio.model.Buses.COUNT) NativeEngine.setMusicBusReturn(b, bus?.returns == true)
}

/** An effect changed: a pump switched to « Le son du kick » (or away) changes the key at once. */
internal fun RhythmViewModel.pushSidechainKeyIfChanged() {
    val key = project.value.mixer.heardSidechainKey
    if (key == liveSidechainKey || NativeEngine.isCapturing) return
    liveSidechainKey = key
    NativeEngine.setSidechainKey(key)
}
