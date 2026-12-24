package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.partAtStep
import com.pocketstudio.model.partSpans
import com.pocketstudio.model.i18n.tr

// Automation curves: recorded gestures. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.toggleAutomationRecordBody() {
    _automationRecord.value = !_automationRecord.value
}

internal fun RhythmViewModel.recordAutomation(target: AutoTarget, value: Float) {
    if (!_automationRecord.value || !_transport.value.playing || !NativeEngine.isAvailable || !target.isValid) return
    gestureOn = true
    try { recordGesture(target, value, drumLoopStep(target), NativeEngine.songStep()) } finally { gestureOn = false }
}

/** A setting that takes no curve (Plaits' model) moved while « Enregistrer » is on: said, not left unwritten in silence. */
internal fun RhythmViewModel.sayNotRecorded() {
    if (_automationRecord.value && _transport.value.playing) sayOnce(tr("Ce réglage ne s'enregistre pas sur une courbe."))
}

/** Said at a gesture's first move, not again at each of them. */
private fun RhythmViewModel.sayOnce(words: String) {
    if (_notice.value != words) _notice.value = words
}

/** Where every live slot started, on the transport's steps. */
private fun slotStarts(): List<Int> {
    val states = IntArray(NativeEngine.SLOTS * 3).also { NativeEngine.slotStates(it) }
    return List(NativeEngine.SLOTS) { states[it * 3 + 2] }
}

/**
 * The step a curve on [target] of the part's length is read at (Engine::curveStep): from its own track's start, which a cut
 * part or a fill leaves where it was; the master's and the shared effects', from the furthest of them (C18-rythme-453).
 */
private fun RhythmViewModel.partCurveStep(target: AutoTarget): Int {
    val transport = NativeEngine.transportStep()
    if (transport < 0) return NativeEngine.absoluteStep()
    val slot = laneSlot(target)
    if (slot == null && NativeEngine.songStep() < 0) return NativeEngine.absoluteStep()
    return transport - (slot?.let { slotStarts()[it] } ?: slotStarts().min())
}

/**
 * The step a curve on the drums' loop is read at: the drums' own, or, for a track that carries on while they started anew
 * (a fill ending the part), the one of the loop they were playing with it (Engine::keepCurveClock, C18-rythme-454).
 */
private fun RhythmViewModel.drumLoopStep(target: AutoTarget): Int {
    val transport = NativeEngine.transportStep()
    val songStep = NativeEngine.songStep()
    if (transport < 0 || songStep < 0) return NativeEngine.currentStep()
    val starts = slotStarts()
    val start = laneSlot(target)?.let { starts[it] } ?: starts.min()
    if (start >= starts[LiveSlots.DRUMS]) return NativeEngine.currentStep()
    val p = project.value
    val span = p.partSpans.getOrNull(p.partAtStep((start - transport + songStep).coerceAtLeast(0))) ?: return NativeEngine.currentStep()
    val part = p.song[span.index]
    val loop = p.allScenes.getOrNull(part.sceneFor(SongPart.DRUMS))?.drums?.steps ?: return NativeEngine.currentStep()
    return Math.floorMod(songStep - span.start + part.fromBars(SongPart.DRUMS) * p.stepsPerBar, loop)
}

/**
 * A gesture on [target] recorded at pattern [step] (song lanes: on the bar of [songStep], the
 * engine's song position): into its lane, made when there is none yet.
 */
internal fun RhythmViewModel.recordGestureBody(target: AutoTarget, value: Float, step: Int, songStep: Int) {
    if (!target.isValid) return
    var index = project.value.automation.indexOfFirst { it.target == target }
    if (index < 0) {
        if (project.value.automation.size >= AutomationLane.MAX_LANES) {
            sayOnce(tr("%d réglages bougent déjà : retires-en un dans Mix pour en automatiser un autre.", AutomationLane.MAX_LANES))
            return
        }
        addAutomation(target)
        index = project.value.automation.indexOfFirst { it.target == target }
    }
    // A song curve records on the bar the song is at.
    if (project.value.automation[index].mode == AutomationLane.SONG) {
        // The bar the engine's song curve is reading now (it restarts when the song loops);
        // none while a scene plays on its own: its bars are not the song's.
        if (songStep >= 0 && (songPlaying() || project.value.song.isEmpty())) {
            val lane = project.value.automation[index]
            if (lane.songPerBeat) {
                session.edit("auto-song-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withSongPoint(songStep / 4, value) else l }) }
                if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
            } else {
                setAutomationSongPoint(index, songStep / project.value.stepsPerBar, value)
            }
        } else {
            sayOnce(tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau."))
        }
    } else {
        // A curve over the whole part: on its step from its track's start (audit 06).
        val own = project.value.automation[index].loopSteps
        val at = if (own > 0) Math.floorMod(partCurveStep(target), own) else step
        // Past the curves' 128 steps of a longer drum loop, the engine reads nothing: nothing to write.
        if (at in 0 until AutomationLane.STEPS) setAutomationPoint(index, at, value)
    }
}

/** After a stop, settings left where the automation put them go back to the project's values. */
internal fun RhythmViewModel.restoreAfterAutomation() {
    if (project.value.automation.isNotEmpty()) pushMixer(project.value)
}
