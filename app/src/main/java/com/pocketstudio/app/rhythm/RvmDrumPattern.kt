package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Hit

// Steps of the drum pattern. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.toggleStepBody(step: Int) {
    val lane = _transport.value.selectedPad
    session.edit { it.copy(drums = it.drums.toggle(lane, step)) }
    pushLane(lane)
}

/** Long press: cycles the hit between strong, medium and soft. */
internal fun RhythmViewModel.cycleVelocityBody(step: Int) {
    val lane = _transport.value.selectedPad
    session.edit { p ->
        val current = p.drums.lanes[lane].hits[step]?.velocity
        // Strong 1.0, medium 0.5 (−6 dB), soft 0.2 (−14 dB): clearly audible steps.
        val next = when {
            current == null -> 1f
            current > 0.75f -> 0.5f
            current > 0.35f -> 0.2f
            else -> 1f
        }
        val lanes = p.drums.lanes.toMutableList()
        // Keeps the hit's roll, pan and pitch.
        val hit = lanes[lane].hits[step]?.copy(velocity = next) ?: Hit(next)
        lanes[lane] = lanes[lane].copy(hits = lanes[lane].hits + (step to hit))
        p.copy(drums = p.drums.copy(lanes = lanes))
    }
    pushLane(lane)
}

/** One hit's own pan (-1..1) on the selected pad. */
internal fun RhythmViewModel.setHitPanBody(step: Int, pan: Float) = editHitDetail(step, "hit-pan") { it.copy(pan = pan) }

/** One hit's strength (« Force »), 0.05..1, on the selected pad; a slide is one undo step. */
internal fun RhythmViewModel.setHitVelocityBody(step: Int, velocity: Float) {
    val lane = _transport.value.selectedPad
    if (project.value.drums.lanes[lane].hits[step] == null) return
    session.edit("hit-vel-$lane-$step") { it.copy(drums = it.drums.withHitVelocity(lane, step, velocity)) }
    if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
}

/**
 * One hit's micro-timing on the selected pad, in ms: early (< 0) or late (> 0), up to
 * [com.pocketstudio.model.Hit.MAX_OFFSET_MS] (the lo-fi's lazy snare, a clap pushed ahead); a slide is one undo step.
 */
internal fun RhythmViewModel.setHitOffsetBody(step: Int, ms: Float) {
    val lane = _transport.value.selectedPad
    val hit = project.value.drums.lanes[lane].hits[step] ?: return
    session.edit("hit-offset-$lane-$step") { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = l.hits + (step to hit.copy(offset = ms).sanitized())) else l }))
    }
    if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
}

/** One hit's pitch in semitones on the selected pad (its own sound only). */
internal fun RhythmViewModel.setHitPitchBody(step: Int, pitch: Int) = editHitDetail(step, "hit-pitch") { it.copy(pitch = pitch) }

internal fun RhythmViewModel.editHitDetail(step: Int, key: String, transform: (Hit) -> Hit) {
    val lane = _transport.value.selectedPad
    val hit = project.value.drums.lanes[lane].hits[step] ?: return
    val next = transform(hit)
    session.edit("$key-$lane-$step") { it.copy(drums = it.drums.withHitDetail(lane, step, next.pan, next.pitch)) }
    if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
}

internal fun RhythmViewModel.fillPadBody(every: Int) {
    val lane = _transport.value.selectedPad
    session.edit { it.copy(drums = it.drums.fill(lane, every)) }
    pushLane(lane)
}

internal fun RhythmViewModel.rotatePadBody(by: Int) {
    val lane = _transport.value.selectedPad
    session.edit("rotate-$lane") { it.copy(drums = it.drums.rotate(lane, by)) }
    pushLane(lane)
}

internal fun RhythmViewModel.cycleRollBody(step: Int) {
    val lane = _transport.value.selectedPad
    session.edit { it.copy(drums = it.drums.cycleRepeats(lane, step)) }
    pushLane(lane)
}

/** No cell yet: a stroke or a button that begins ([paintStepBody]) before it says which cells it touches. */
internal const val NO_CELL = -1

/** What a stroke begun over « Montre-moi », or « Vider », does on pad [lane], read in the project itself. */
private class Stroke(val lane: Int, val on: Boolean, val hitsOnly: Boolean)

/** The stroke under way of each view model, when it is not simply what the screen says. */
private val strokes = java.util.WeakHashMap<RhythmViewModel, Stroke>()

/**
 * A finger drawn across the steps: [step] gets a hit ([on]) or loses it on the selected pad.
 * The stroke is one undo step ([paintEnd]); each cell is heard at once.
 *
 * C18-rythme-313: « Montre-moi » is put away before the first cell, so the stroke is drawn on the project itself and
 * « Annuler » gives that back. The screen, still showing the demonstration, cannot tell whether the finger began on a
 * hit of the project: the first cell says it here. « Vider » begins with [NO_CELL]: it takes the hits written in the
 * cells it names, not a triplet of the bar before that runs over them.
 */
internal fun RhythmViewModel.paintStepBody(step: Int, on: Boolean) {
    val lane = _transport.value.selectedPad
    if (paintBefore == null) {
        val shown = tutoDemoBefore != null
        endTutoDemoShown()
        paintBefore = project.value
        paintDepth = session.undoDepth
        strokes.remove(this)
        if (step == NO_CELL) {
            if (!on) strokes[this] = Stroke(lane, on = false, hitsOnly = true)
        } else if (shown) {
            strokes[this] = Stroke(lane, on = project.value.drums.lanes[lane].hits[step] == null, hitsOnly = false)
        }
    } else endTutoDemoShown()  // its first picture came under the finger: the project back, with the cells already drawn
    if (step == NO_CELL) return
    val before = project.value
    val stroke = strokes[this]?.takeIf { it.lane == lane }
    if (stroke?.hitsOnly == true && before.drums.lanes[lane].hits[step] == null) return
    session.editQuietly { it.copy(drums = it.drums.setHit(lane, step, stroke?.on ?: on)) }
    // Erasing a step a triplet covers takes the triplet away: its own step is sent too.
    if (project.value != before && NativeEngine.isAvailable) {
        val was = before.drums.lanes[lane].hits
        val now = project.value.drums.lanes[lane].hits
        (was.keys + now.keys).filter { was[it] != now[it] }.forEach { pushHit(lane, it, now[it]) }
    }
}

/** The finger lifted: the stroke becomes one undo step. */
internal fun RhythmViewModel.paintEndBody() {
    val before = paintBefore ?: return
    endTutoDemoShown()  // never the demonstration in « Annuler », when its first picture came during the stroke
    paintBefore = null
    strokes.remove(this)
    if (project.value != before) session.commitQuietEdits(before, paintDepth)
}

/** A hit's roll on the selected pad: [repeats] hits in its step (×1 to ×8), [ramp] 1 rising, -1 falling. */
internal fun RhythmViewModel.setRollBody(step: Int, repeats: Int, ramp: Int) {
    val lane = _transport.value.selectedPad
    if (project.value.drums.lanes[lane].hits[step] == null) return
    session.edit { it.copy(drums = it.drums.withRoll(lane, step, repeats, ramp)) }
    if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
}

/** The step a triplet on the selected pad covers [step] from (its own step), [step] itself when none. */
internal fun RhythmViewModel.hitStepOfBody(step: Int): Int = project.value.drums.lanes[_transport.value.selectedPad].covering(step) ?: step

/**
 * A triplet on the selected pad: [hits] evenly over [span] steps from [step]'s hit (3 over 2:
 * « Triolet »; 6 over 4: « 6 sur le temps »), [ramp] as in [setRoll]. The steps it covers lose
 * their own hit (the same undo step). No room before the pad's loop ends: nothing changes.
 */
internal fun RhythmViewModel.setSpreadBody(step: Int, hits: Int, span: Int, ramp: Int) {
    val lane = _transport.value.selectedPad
    if (project.value.drums.lanes[lane].hits[step] == null) return
    session.edit { it.copy(drums = it.drums.withRoll(lane, step, hits, ramp, span)) }
    pushLane(lane)
}

/** 32nds over the beat of [step] on the selected pad ([ramp] as in [setRoll]): one undo step. */
internal fun RhythmViewModel.burstAtBody(step: Int, ramp: Int) {
    val lane = _transport.value.selectedPad
    session.edit { it.copy(drums = it.drums.burst(lane, step, ramp)) }
    pushLane(lane)
}

/** All-pads grid: toggles [lane] at [step] without changing the selected pad. */
internal fun RhythmViewModel.toggleHitBody(lane: Int, step: Int) {
    session.edit { it.copy(drums = it.drums.toggle(lane, step)) }
    pushLane(lane)
}

/** Phase 37: the chance (5..100 %) the hit on [step] of the selected pad plays on each pass. */
internal fun RhythmViewModel.setHitChanceBody(step: Int, chance: Int) {
    val lane = _transport.value.selectedPad
    if (project.value.drums.lanes[lane].hits[step] == null) return
    session.edit { it.copy(drums = it.drums.withHitChance(lane, step, chance)) }
    if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
}

/** « Autre tirage »: the same chances, drawn again (another seed, the same in the export). One undo step. */
internal fun RhythmViewModel.rerollChancesBody() {
    session.edit { it.copy(drumSeed = com.pocketstudio.model.DrumChance.next(it.drumSeed)) }
    if (NativeEngine.isAvailable) NativeEngine.setDrumSeed(project.value.drumSeed)
}
