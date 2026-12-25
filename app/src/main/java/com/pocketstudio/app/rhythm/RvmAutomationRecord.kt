package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.i18n.tr

// Automation curves: recorded gestures. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.toggleAutomationRecordBody() {
    _automationRecord.value = !_automationRecord.value
}

internal fun RhythmViewModel.recordAutomation(target: AutoTarget, value: Float) {
    if (!_automationRecord.value || !_transport.value.playing || !NativeEngine.isAvailable || !target.isValid) return
    gestureOn = true
    try { recordGesture(target, value, NativeEngine.currentStep(), NativeEngine.songStep()) } finally { gestureOn = false }
}

/**
 * A gesture on [target] recorded at pattern [step] (song lanes: on the bar of [songStep], the
 * engine's song position): into its lane, made when there is none yet.
 */
internal fun RhythmViewModel.recordGestureBody(target: AutoTarget, value: Float, step: Int, songStep: Int) {
    if (!target.isValid || step !in 0 until AutomationLane.STEPS) return
    var index = project.value.automation.indexOfFirst { it.target == target }
    if (index < 0) {
        if (project.value.automation.size >= AutomationLane.MAX_LANES) return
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
            val refused = tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau.")
            if (_notice.value != refused) _notice.value = refused
        }
    } else {
        // A curve over the whole part: on its step from the part's start (audit 06).
        val own = project.value.automation[index].loopSteps
        setAutomationPoint(index, if (own > 0) Math.floorMod(NativeEngine.absoluteStep(), own) else step, value)
    }
}

/** After a stop, settings left where the automation put them go back to the project's values. */
internal fun RhythmViewModel.restoreAfterAutomation() {
    if (project.value.automation.isNotEmpty()) pushMixer(project.value)
}
