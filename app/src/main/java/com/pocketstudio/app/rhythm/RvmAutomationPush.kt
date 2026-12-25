package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.SONG_LANE_MIN_BARS
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.CurveCommand
import com.pocketstudio.model.Project
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songCurveCommands
import com.pocketstudio.model.songCurvesAt
import kotlinx.coroutines.flow.first

// Automation curves sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.pushAutomation(p: Project = project.value) {
    if (!NativeEngine.isAvailable) return
    val dropped = NativeEngine.droppedCommands
    for (i in 0 until AutomationLane.MAX_LANES) {
        val lane = p.automation.getOrNull(i)
        NativeEngine.setAutomationTarget(i, lane?.target?.pack() ?: -1)
        if (lane == null) continue
        pushSongCurve(p, i, lane)
        // Per-scene clips: those of the scene the lane's track plays (another one while staying
        // on this one, or on the live grid; a track stopped there keeps what it had).
        val scene = sceneOfSlot(p, laneSlot(lane.target)) ?: continue
        lane.valuesFor(scene).forEachIndexed { step, v -> if (v != null) NativeEngine.setAutomationPoint(i, step, v) }
    }
    // C18-rythme-471: aiming the lanes again emptied what they held for the part waiting: given back.
    val ui = _sessionUi.value
    val waiting = ui.pending
    if (waiting != null && _transport.value.playing && !NativeEngine.isCapturing) {
        NativeEngine.setStaging(true)
        pushPartCurves(p, waiting, waitingPart(ui))
        NativeEngine.setStaging(false)
    }
    sendAgainIfDropped(dropped)
}

/** A song lane's curve over the bars the screen shows (the song, at least 8 bars). */
internal fun RhythmViewModel.pushSongCurve(p: Project, i: Int, lane: AutomationLane) {
    val points = maxOf(SONG_LANE_MIN_BARS, p.songBars) * lane.pointsPerBar(p.beatsPerBar)
    val curve = if (lane.mode == AutomationLane.SONG) lane.songCurve(points) else emptyList()
    NativeEngine.setAutomationMode(i, lane.mode, curve.size, lane.songPerBeat, lane.hold, if (lane.mode == AutomationLane.SONG) 0 else lane.loopSteps)
    // Runs of equal values and straight slides in one command each: the curves of a whole song
    // fit in the engine's queue (a full queue waits for the audio thread; see sendAgainIfDropped).
    for (c in songCurveCommands(curve)) when (c) {
        is CurveCommand.Run ->
            if (c.count == 1) NativeEngine.setAutomationSong(i, c.first, c.value) else NativeEngine.setAutomationSongRun(i, c.first, c.count, c.value)
        is CurveCommand.Ramp -> NativeEngine.setAutomationSongRamp(i, c.first, c.count, c.from, c.to)
    }
    // The points before a jump hold (a take's Drop, a let-go): runs of them, one command each.
    for (run in flatRuns(lane.songFlatPoints(curve.size))) NativeEngine.setAutomationSongFlat(i, run.first, run.last - run.first + 1)
}

internal fun RhythmViewModel.flatRuns(points: List<Int>): List<IntRange> {
    val out = ArrayList<IntRange>()
    var start = -1
    var last = -2
    for (p in points) {
        if (p != last + 1) {
            if (start >= 0) out += start..last
            start = p
        }
        last = p
    }
    if (start >= 0) out += start..last
    return out
}

/** Song lanes set to their value on the bar where [scene] first plays in the song (a scene played on its own). */
internal fun RhythmViewModel.applySongCurves(p: Project, scene: Int) = applyAutomationState(p, p.songCurvesAt(scene))
