package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.partAtStep
import com.pocketstudio.model.partSpans
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.settingOf
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.i18n.tr

// Automation curves: recorded gestures. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** What the curves remember between two gestures; none of it is the project's. */
internal class CurveMemory {
    /** The project before its last change: the value a knob had before the move being recorded. */
    var before: Project? = null
    /** The same, for the gesture being written; null outside one. */
    var was: Project? = null
    /** Each setting's last move written along the song (its step): the next one soon after goes on with the same gesture. */
    val lastMoves = HashMap<AutoTarget, Int>()
    /** S-61-3: the gestures that wrote a curve, oldest first: « Annuler » and « Rétablir » go through each in one touch. */
    private val gestures = ArrayDeque<Gesture>()
    /** An undo or a redo is under way: it changes the project, and ends no gesture. */
    var stepping = false

    /** [p] is about to change, [depth] undo steps behind it. */
    fun seen(p: Project, depth: Int) {
        before = p
        // A gesture undone, then another edit: it cannot be redone any more.
        if (!stepping) gestures.removeAll { it.depth >= depth }
    }

    /** A move of [target] wrote a curve: from [before] ([depth] undo steps) to [after] ([depthAfter]), [was] the project just before the move. */
    fun moved(target: AutoTarget, was: Project?, before: Project, depth: Int, after: Project, depthAfter: Int) {
        val at = android.os.SystemClock.uptimeMillis()
        val last = gestures.lastOrNull()?.takeIf { was != null && same(it.after, was) && at - it.at <= GESTURE_MS }
        // One finger on the XY pad moves two settings in one change: the second curve starts from the same project, its points already after the first's.
        val pad = gestures.lastOrNull()?.takeIf { was != null && it.was === was }
        val one = pad ?: last?.takeIf { target in it.targets || target in it.beside }
        if (one != null) {
            one.targets += target
            one.was = was
            one.after = after
            one.depthAfter = depthAfter
            one.at = at
            return
        }
        // Another knob turned with it: its own touch, the two turned together stay two at most.
        gestures += Gesture(before, depth, after, depthAfter, at, mutableSetOf(target), last?.let { it.targets + it.beside }.orEmpty(), was)
        if (gestures.size > GESTURES) gestures.removeFirst()
    }

    /** The gesture [p] ends, [depth] undo steps behind it. */
    fun endedAt(p: Project, depth: Int): Gesture? = gestures.lastOrNull { it.depthAfter == depth && same(it.after, p) }

    /** The gesture undone that starts from [p]. */
    fun startedAt(p: Project, depth: Int): Gesture? = gestures.firstOrNull { it.depth == depth && same(it.before, p) }

    /** The same project, whichever scene is shown: the song going on to its next part changes the one on screen, and no step. */
    fun same(kept: Project, p: Project): Boolean =
        kept === p || kept == p || kept.scene != p.scene && p.switchScene(kept.scene) == kept

    /** One gesture: the project [before] it ([depth] undo steps) and [after] it; [beside]: the settings moved along with it; [was]: the project just before its last move. */
    class Gesture(val before: Project, val depth: Int, var after: Project, var depthAfter: Int, var at: Long, val targets: MutableSet<AutoTarget>, val beside: Set<AutoTarget>, var was: Project?)

    private companion object {
        /** As long without a move, the next one is a new gesture (as the undo steps of one knob). */
        const val GESTURE_MS = 600L
        const val GESTURES = 32
    }
}

/** Steps without a move after which the next one is a new gesture (as in a take: half a beat). */
private const val GESTURE_STEPS = 2

/**
 * [value] written on a song curve ([stepsPerPoint] steps a point) at [songStep]. A gesture that starts there leaves
 * everything before it as it was: the point just before holds what was heard, the curve jumps to the gesture (C18-rythme-195).
 */
private fun RhythmViewModel.withGesture(lane: AutomationLane, stepsPerPoint: Int, value: Float, songStep: Int): AutomationLane {
    val at = songStep / stepsPerPoint
    val last = curveMemory.lastMoves.put(lane.target, songStep)
    val drawn = lane.withSongPoint(at, value)
    if (lane.hold && lane.songValues.take(at).any { it != null }) return drawn
    // Its last move's point must still be there: « Annuler » may have taken that gesture back since.
    val goesOn = last != null && songStep - last in 0..GESTURE_STEPS && lane.songValues.getOrNull(last / stepsPerPoint) != null
    if (goesOn) return if (lane.songValues.getOrNull(at) == null) drawn.withSongJump(at, false) else drawn
    val was = curveMemory.was
    if (at == 0 || was == null) return drawn
    val held = lane.songValues.getOrNull(at - 1) ?: lane.songCurve(at).lastOrNull() ?: was.settingOf(lane.target)
    return drawn.withSongPoint(at - 1, held).let { if (lane.hold) it else it.withSongJump(at, true) }
}

internal fun RhythmViewModel.toggleAutomationRecordBody() {
    _automationRecord.value = !_automationRecord.value
}

/** [target] moved to [value] by hand, [was] the project just before the move. */
internal fun RhythmViewModel.recordAutomation(target: AutoTarget, value: Float, was: Project? = curveMemory.before) {
    if (!_automationRecord.value || !_transport.value.playing || !NativeEngine.isAvailable || !target.isValid) return
    if (curvesHidden(target)) return
    gestureOn = true
    curveMemory.was = was
    val now = project.value
    val depth = session.undoDepth
    // The move itself is a step of its own already, or went into the one before it.
    val own = was != null && was !== now && (session.undoTop as? Pair<*, *>)?.first === was
    try {
        recordGesture(target, value, drumLoopStep(target), NativeEngine.songStep())
    } finally {
        gestureOn = false
        curveMemory.was = null
    }
    if (!_recording.value && project.value !== now)
        curveMemory.moved(target, was, if (own && was != null) was else now, if (own) depth - 1 else depth, project.value, session.undoDepth)
}

/** The Mode simple shows neither the curves nor their « Enregistrer », left on in the Mode Pro: only the 303's own take writes some (C18-rythme-297). */
private fun RhythmViewModel.curvesHidden(target: AutoTarget): Boolean =
    simpleMode() && !(target.kind == AutoTarget.ACID && _noteTake.value?.source == com.pocketstudio.app.record.TakeSource.ACID)

/** A setting that takes no curve (Plaits' model) moved while « Enregistrer » is on: said, not left unwritten in silence. */
internal fun RhythmViewModel.sayNotRecorded() {
    if (_automationRecord.value && _transport.value.playing && !simpleMode()) sayOnce(tr("Ce réglage ne s'enregistre pas sur une courbe."))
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
 * V2-116: the length of the curve a gesture makes: the part heard's (the song's at [songStep], else the one on screen)
 * where it is longer than its drums, up to what a curve holds; 0 = the drums' length, as before.
 */
private fun RhythmViewModel.gestureLoopSteps(songStep: Int): Int {
    val p = project.value
    val heard = p.song.getOrNull(p.partAtStep(songStep))?.scene ?: p.scene
    val drums = p.allScenes.getOrNull(heard)?.drums?.steps ?: return 0
    return p.sceneSteps(heard).coerceAtMost(AutomationLane.STEPS).takeIf { it > drums } ?: 0
}

/**
 * C18-remix-103, M-06-4: where a gesture goes in a curve of the part that loops over [own] steps (0: the drums' loop, at [step]),
 * the part heard longer than what a curve holds; null past its end: written at the curve's start, it would replay elsewhere.
 */
private fun RhythmViewModel.placeInPart(target: AutoTarget, own: Int, step: Int, songStep: Int): Int? {
    if (own <= 0) return step.takeIf { it < AutomationLane.STEPS }
    val at = partCurveStep(target)
    val part = partHeardSteps(songStep)
    if (own == AutomationLane.STEPS && part > own) return Math.floorMod(at, part).takeIf { it < own }
    return Math.floorMod(at, own)
}

/** The length of the part heard: the song's at [songStep], else the one on screen. */
private fun RhythmViewModel.partHeardSteps(songStep: Int): Int = project.value.let { p -> p.sceneSteps(p.song.getOrNull(p.partAtStep(songStep))?.scene ?: p.scene) }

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
        val loop = gestureLoopSteps(songStep)
        // M-06-4: a part longer than a curve of the part holds, heard in the song: a point a beat on the song's line, where the gesture is.
        if (songStep >= 0 && songPlaying() && partHeardSteps(songStep) > AutomationLane.STEPS) {
            addAutomationBody(target)
            session.edit { p -> p.copy(automation = p.automation.map { if (it.target == target && it.mode != AutomationLane.SONG) AutomationLane(target, mode = AutomationLane.SONG, songPerBeat = true) else it }) }
            pushAutomation()
        } else {
            if (placeInPart(target, loop, step, songStep) == null) return sayPastTheCurve()
            addAutomationBody(target, loop)
        }
        index = project.value.automation.indexOfFirst { it.target == target }
    }
    // A song curve records on the bar the song is at.
    if (project.value.automation[index].mode == AutomationLane.SONG) {
        // The bar the engine's song curve is reading now (it restarts when the song loops);
        // none while a scene plays on its own: its bars are not the song's.
        if (songStep >= 0 && (songPlaying() || project.value.song.isEmpty())) {
            val lane = project.value.automation[index]
            val written = withGesture(lane, if (lane.songPerBeat) 4 else project.value.stepsPerBar, value, songStep)
            session.edit("auto-song-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) written else l }) }
            if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
        } else {
            sayOnce(tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau."))
        }
    } else {
        // A curve over the whole part: on its step from its track's start (audit 06).
        // Past the curves' 128 steps of a longer part, the engine has no point of its own to read: nothing to write, and it is said.
        val at = placeInPart(target, project.value.automation[index].loopSteps, step, songStep) ?: return sayPastTheCurve()
        if (at >= 0) setAutomationPoint(index, at, value)
    }
}

/** C18-remix-103: why the gesture just made is not kept. */
private fun RhythmViewModel.sayPastTheCurve() =
    sayOnce(tr("Geste non gardé : après la mesure %d, une courbe de cette partie n'a plus de place.", AutomationLane.STEPS / project.value.stepsPerBar))

/** After a stop, settings left where the automation put them go back to the project's values. */
internal fun RhythmViewModel.restoreAfterAutomation() {
    if (project.value.automation.isNotEmpty()) pushMixer(project.value)
}
