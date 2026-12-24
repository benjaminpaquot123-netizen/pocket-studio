package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr

// Automation curves: edit. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Audit 06: loop lane [index] over [steps] from the part's start (the whole part), or over the
 * drum loop (0). Points past the new length stay (a longer one later finds them).
 */
internal fun RhythmViewModel.setAutomationLoopStepsBody(index: Int, steps: Int) {
    val lane = project.value.automation.getOrNull(index) ?: return
    val want = steps.takeIf { it in 1..AutomationLane.STEPS } ?: 0
    if (lane.loopSteps == want) return
    session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.copy(loopSteps = want) else l }) }
    pushAutomation()
    pushMixer()
}

/** Clip kind of lane [index]: loop, per scene or the whole song. */
internal fun RhythmViewModel.setAutomationModeBody(index: Int, mode: Int) {
    if (index !in project.value.automation.indices) return
    session.edit { p ->
        p.copy(automation = p.automation.mapIndexed { i, l ->
            if (i != index || l.mode == mode) l
            // Going per scene: every scene never drawn starts from the loop's steps, the others keep theirs (C18-morceau-11).
            else if (mode == AutomationLane.PER_SCENE) l.copy(mode = mode, sceneValues = p.allScenes.indices.associateWith { l.sceneValues[it] ?: l.values })
            else l.copy(mode = mode)
        })
    }
    pushAutomation()
    pushMixer()
}

/** The song curve: [value] on bar [bar] (null erases; a curve with a point per beat: its bar's first beat). */
internal fun RhythmViewModel.setAutomationSongPointBody(index: Int, bar: Int, value: Float?) {
    if (index !in project.value.automation.indices) return
    session.edit("auto-song-$index") { p ->
        p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withSongPoint(bar * l.pointsPerBar(p.beatsPerBar), value) else l })
    }
    // Only this lane (a finger drag sends many points).
    if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
}

/**
 * One edit of lane [index] (a ramp, smoothing, a point of a beat curve): one undo step, strokes
 * with the same [key] merged; the lane's points stay where they always were (same fields).
 */
internal fun RhythmViewModel.editAutomationLaneBody(index: Int, key: String?, transform: (AutomationLane, Project) -> AutomationLane) {
    if (index !in project.value.automation.indices) return
    session.edit(key) { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) transform(l, p).sanitized() else l }) }
    val lane = project.value.automation.getOrNull(index) ?: return
    if (!NativeEngine.isAvailable) return
    if (lane.mode == AutomationLane.SONG) pushSongCurve(project.value, index, lane) else pushAutomation()
}

internal fun RhythmViewModel.addAutomationBody(target: AutoTarget) {
    if (!target.isValid || project.value.automation.size >= AutomationLane.MAX_LANES || project.value.automation.any { it.target == target }) return
    // A volume is moved along the song (louder at the start, a fade at the end), not every loop.
    val song = target.kind == AutoTarget.VOLUME && project.value.song.isNotEmpty()
    val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG) else AutomationLane(target)
    session.edit { p -> p.copy(automation = p.automation + lane) }
    pushAutomation()
}

internal fun RhythmViewModel.removeAutomationBody(index: Int) {
    val before = project.value.automation
    session.edit { p -> p.copy(automation = p.automation.filterIndexed { i, _ -> i != index }) }
    pushAutomation()
    pushMixer(project.value)  // back to the static settings
    if (project.value.automation != before) saidDone(tr("Courbe retirée."))  // T17-40
}

/** « Vider »: the drawing shown goes (the loop's, the part's or the song's), the lane's settings and its other drawings stay (C18-morceau-12). */
internal fun RhythmViewModel.clearAutomationBody(index: Int) {
    val before = project.value.automation
    session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.emptied(p.scene) else l }) }
    pushAutomation()
    pushMixer(project.value)
    if (project.value.automation == before) return
    // T17-40: said with « Annuler », over the screen: the lane's sheet (opened from a knob) would hide both.
    closeAutomateLane()
    saidDone(tr("Courbe effacée."))
}

/** Drawing: [value] 0..1 on [step] (null erases). Consecutive strokes merge into one undo step. */
internal fun RhythmViewModel.setAutomationPointBody(index: Int, step: Int, value: Float?) {
    if (index !in project.value.automation.indices) return
    session.edit("auto-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withPoint(step, value, p.scene) else l }) }
    val mode = project.value.automation[index].mode
    if (NativeEngine.isAvailable && mode != AutomationLane.SONG && !(mode == AutomationLane.PER_SCENE && editsWait)) {
        NativeEngine.setAutomationPoint(index, step, value?.coerceIn(0f, 1f))
    }
}

/**
 * « Automatiser » on a knob (appui long): its lane, made when there is none (along the song with
 * a point per beat, a quarter of a bar in 4/4, when there is a song; else on the loop), then
 * opened. A lane already there is opened as it is.
 */
internal fun RhythmViewModel.automateKnobBody(target: AutoTarget) {
    if (!target.isValid) return
    val index = project.value.automation.indexOfFirst { it.target == target }
    if (index < 0) {
        if (project.value.automation.size >= AutomationLane.MAX_LANES) {
            _notice.value = tr("%d réglages bougent déjà : retires-en un dans Mix pour en automatiser un autre.", AutomationLane.MAX_LANES)
            return
        }
        val song = project.value.song.isNotEmpty()
        val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG, songPerBeat = true) else AutomationLane(target)
        session.edit { p -> p.copy(automation = p.automation + lane) }
        pushAutomation()
    }
    _automateTarget.value = target
}

internal fun RhythmViewModel.closeAutomateLaneBody() {
    _automateTarget.value = null
}

/** A song lane's points: one a bar, or one a beat (a quarter of a bar in 4/4). One undo step. */
internal fun RhythmViewModel.setLaneResolutionBody(index: Int, perBeat: Boolean) {
    val lane = project.value.automation.getOrNull(index) ?: return
    if (lane.songPerBeat == perBeat) return
    session.edit { p ->
        p.copy(automation = p.automation.mapIndexed { i, l ->
            if (i != index) l else if (perBeat) l.perBeat(p.beatsPerBar) else com.pocketstudio.model.perBar(l, p.beatsPerBar)
        })
    }
    if (NativeEngine.isAvailable) project.value.automation.getOrNull(index)?.let { pushSongCurve(project.value, index, it) }
}
