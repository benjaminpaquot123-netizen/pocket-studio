package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project

// Drum pattern sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.pushDrumPattern(drums: DrumPattern) {
    if (waitsFor(LiveSlots.DRUMS)) return  // another scene plays: this one goes to the engine on its turn
    NativeEngine.setPatternSteps(drums.steps)
    drums.lanes.forEachIndexed { lane, l ->
        for (step in 0 until drums.engineReach) pushHit(lane, step, l.hits[step], loopOf(drums, lane))
        NativeEngine.setDrumLaneSteps(lane, l.length)
    }
}

/** A hit and its roll (rolls only travel with hits: an empty step needs nothing more). */
internal fun RhythmViewModel.pushHit(lane: Int, step: Int, written: Hit?, loop: Int = loopOf(project.value.drums, lane)) {
    if (waitsFor(LiveSlots.DRUMS)) return
    pushHitNow(lane, step, written, loop)
}

/** The steps pad [lane] of [drums] loops over (its own loop, else the pattern's). */
internal fun RhythmViewModel.loopOf(drums: DrumPattern, lane: Int): Int = drums.lanes[lane].loopSteps(drums.steps)

/** [written] as the pad's loop of [loop] steps plays it ([Hit.within]: a triplet never spills past the loop's end). */
internal fun RhythmViewModel.pushHitNow(lane: Int, step: Int, written: Hit?, loop: Int = loopOf(project.value.drums, lane)) {
    val hit = written?.within(step, loop)
    NativeEngine.setDrumHit(lane, step, hit?.velocity ?: 0f, hit?.repeats ?: 1, hit?.ramp ?: 0)
    if (hit == null) return
    // A triplet (its hits spread over several steps): the roll command after the hit.
    DrumHits.sendSpread(lane, step, hit)
    // Only hits with their own pan or pitch, timing, 808 slide or chance need more (the hit command resets them).
    if (!hit.isPlain) NativeEngine.setDrumStepDetail(lane, step, hit.pan, hit.pitch)
    if (hit.offset != 0f) NativeEngine.setDrumStepOffset(lane, step, hit.offset)
    if (hit.glide > 0) NativeEngine.setDrumStepGlide(lane, step, hit.glide.toFloat())
    // A hit with a chance (phase 37): the hit command made it « always ».
    if (hit.chance < 100) NativeEngine.setDrumStepChance(lane, step, hit.chance / 100f)
}

/**
 * The pads' studio voices ([Project.padVoices]), after the kit's version (which resets the kit's
 * own kicks): a pad that changes voice goes back to its kit voice first, so that its new voice
 * starts from its defaults, then takes its settings. An export's engine gets all of them.
 */
internal fun RhythmViewModel.pushPadVoices(p: Project) {
    val capturing = NativeEngine.isCapturing
    val before = if (capturing) null else pushedVoices
    if (before == p.padVoices) return
    for (lane in 0 until DrumPattern.PAD_COUNT) {
        val voice = p.padVoices[lane]
        if (before != null && before[lane] == voice) continue
        NativeEngine.setPadVoice(lane, PadVoice.KIT)
        if (voice == null) continue
        NativeEngine.setPadVoice(lane, voice.kind)
        voice.params.toSortedMap().forEach { (param, value) -> NativeEngine.setPadVoiceParam(lane, param, value) }
    }
    if (!capturing) pushedVoices = p.padVoices
}

internal fun RhythmViewModel.pushLane(lane: Int) {
    if (!NativeEngine.isAvailable) return
    val drums = project.value.drums
    val hits = drums.lanes[lane].hits
    for (step in 0 until drums.engineReach) pushHit(lane, step, hits[step])
    if (!waitsFor(LiveSlots.DRUMS)) NativeEngine.setDrumLaneSteps(lane, project.value.drums.lanes[lane].length)
}
