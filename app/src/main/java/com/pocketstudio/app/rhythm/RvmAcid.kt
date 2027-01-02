package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// 303: sound and steps. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.applyAcidSoundBody(sound: AcidSound) {
    val before = project.value.acid.sound
    session.edit { p -> p.copy(acid = p.acid.copy(sound = sound.sanitized())) }
    if (NativeEngine.isAvailable) project.value.acid.sound.values().forEachIndexed { i, v -> NativeEngine.setAcidParam(i, v) }
    // V2-085: the track keeps its name (« Acid 303 »): the new sound is said, a drawn one as such.
    if (project.value.acid.sound != before) {
        val known = (SoundLibrary.ACID + favorites.value.acid).firstOrNull { SoundLibrary.withAcidPreset(it.sound, before).sanitized() == project.value.acid.sound }
        saidDone(tr("Nouveau son : %s", known?.let { DefaultNames.shown(it.name) } ?: tr("Au hasard")))
    }
}

internal fun RhythmViewModel.randomAcidBody() = applyAcidSound(SoundLibrary.randomAcid(acidRandomForTest ?: kotlin.random.Random.Default, keep = project.value.acid.sound))

internal fun RhythmViewModel.selectAcidStepBody(step: Int) {
    _selectedAcidStep.value = step
}

internal fun RhythmViewModel.generateAcidBody() {
    val before = project.value.acid
    // In the song's key (and with its style's feel), as the assistant's generator: no wrong note.
    session.edit { com.pocketstudio.model.WizardAcid.generatedIn(it) }
    pushAcid(project.value.acid)
    // T17-42: a line was written there: said replaced, with « Annuler ».
    if (before.steps.take(before.length).any { it.gate } && project.value.acid != before) {
        // P-11, V2-399: the cells kept (🔒) are said kept.
        saidDone(
            if (before.locked.any { it < before.length }) tr("Nouveau pattern : il remplace l'ancien, sauf tes cases 🔒, qui n'ont pas bougé.")
            else tr("Nouveau pattern : il remplace l'ancien."),
        )
    }
}

/** The step set under the grid, always one of the line shown (C18-rythme-240): a shorter line come meanwhile puts it back on the first. */
private fun RhythmViewModel.selectedOnLine(): Int {
    if (_selectedAcidStep.value >= project.value.acid.length) _selectedAcidStep.value = 0
    return _selectedAcidStep.value
}

internal fun RhythmViewModel.editAcidStepBody(transform: (AcidStep) -> AcidStep) {
    val index = selectedOnLine()
    session.edit { p -> p.copy(acid = p.acid.withStep(index, transform(p.acid.steps[index]))) }
    if (NativeEngine.isAvailable) readLaunches()
    if (NativeEngine.isAvailable && !waitsFor(LiveSlots.ACID)) NativeEngine.setAcidStep(index, project.value.acid.steps[index].pack())
}

internal fun RhythmViewModel.toggleAcidLockBody() {
    val index = selectedOnLine()
    session.edit { p ->
        val locked = p.acid.locked.let { if (index in it) it - index else it + index }
        p.copy(acid = p.acid.copy(locked = locked))
    }
}

/** A finger on 303 knob [index] or off it: while held, its automation lane lets the finger play it (see [holdSetting]). */
internal fun RhythmViewModel.holdAcidKnobBody(index: Int, held: Boolean) {
    if (index in AutoTarget.ACID_PARAMS) holdSetting(AutoTarget.acid(index), held)
}

/**
 * Touch take-over: while a finger holds the control of [target] (a 303 knob now; a fader or an
 * effect's knob later, the Live screen's big controls), no automation lane writes that setting
 * in the engine, so the gesture is heard during the song; let go, the lanes drive it again from
 * the next step. While recording, the gesture is still written into its lane ([recordAutomation]).
 */
internal fun RhythmViewModel.holdSettingBody(target: AutoTarget, held: Boolean) {
    if (!target.isValid) return
    val changed = if (held) heldSettings.add(target) else heldSettings.remove(target)
    if (!changed || !NativeEngine.isAvailable) return
    if (held) NativeEngine.setAutomationHold(target.pack(), true) else releaseHold(target.pack())
}

internal fun RhythmViewModel.shiftAcidRootBody(semitones: Int) {
    session.edit { p -> p.copy(acid = p.acid.copy(root = p.acid.root + semitones)) }
    if (!NativeEngine.isAvailable) return
    readLaunches()
    sendRoot(project.value.acid.root)
}

/**
 * S-88-4: a 303 cell can start in the engine just before its line or its base is sent: its launch is read first, or the
 * notes of the cell that stopped would go over the ones that start. True when it could be read.
 */
private fun RhythmViewModel.readLaunches(): Boolean {
    if (pushingPart || NativeEngine.isCapturing || !_transport.value.playing) return false
    drainLaunches()
    return true
}

/** The 303 plays in the Live the last notes of a part taken away: they are written nowhere any more. */
private fun RhythmViewModel.playsAPartTakenAway(): Boolean {
    if (!_transport.value.playing) return false
    val playing = _liveGrid.value?.slot(LiveSlots.ACID)?.playing ?: return false
    return playing >= 0 && playing !in project.value.allScenes.indices
}

/** The base to the engine; under the last notes of a part taken away it waits for them to end (S-88-4): they would sound transposed. */
private fun RhythmViewModel.sendRoot(root: Int) {
    if (pushingPart || NativeEngine.isCapturing || !playsAPartTakenAway()) {
        NativeEngine.setAcidRoot(root)
        return
    }
    viewModelScope.launch {
        combine(_liveGrid, _transport) { _, _ -> playsAPartTakenAway() }.first { !it }
        if (NativeEngine.isAvailable && !NativeEngine.isCapturing) NativeEngine.setAcidRoot(project.value.acid.root)
    }
}

internal fun RhythmViewModel.setAcidDensityBody(density: Float) {
    session.edit("acid-density") { p -> p.copy(acid = p.acid.copy(density = density)) }
}

/** The step the card shows: [selected], or the first one when the line on screen is shorter (another part shown while playing). */
internal fun stepOnLine(selected: Int, line: AcidPattern): Int = if (selected < line.length) selected else 0

/**
 * All parts share the root: when it goes to the engine while another part than the one shown plays, that part's
 * line, written around the same root (« Générer », « Annuler », « Rétablir »), goes with it.
 */
private fun RhythmViewModel.sendHeardLine() {
    val p = project.value
    val scene = sceneOfSlot(p, LiveSlots.ACID)?.takeIf { it in p.allScenes.indices } ?: return  // a part taken away: its last notes go on
    val part = playingPart()?.takeIf { scene == it.scene || scene == it.sceneFor(SongPart.ACID) }
    val line = if (part != null) viewOf(p, part.scene, part).acid else viewOf(p, scene, null).acid
    NativeEngine.setAcidLength(line.length)
    line.steps.forEachIndexed { i, s -> NativeEngine.setAcidStep(i, s.pack()) }
}

/**
 * The 303 cell waiting for its launch line in the Live: its notes are sent again as they are written now. [stagedFrom]
 * stays as it was: the part shown is still sent whole at its launch, its curves with it. A part of the song or a scene
 * chosen since took the only waiting place of the engine: its line is not touched ([restageIfEditingUpcoming] sees to it).
 */
private fun RhythmViewModel.restageWaitingLine() {
    if (pushingPart || NativeEngine.isCapturing || stagedFrom[LiveSlots.ACID] == null || somethingWaits()) return
    val p = project.value
    val scene = _liveGrid.value?.slot(LiveSlots.ACID)?.pending?.takeIf { it in p.allScenes.indices } ?: return
    val line = viewOf(p, scene, null).acid
    NativeEngine.setStaging(true)
    NativeEngine.setAcidLength(line.length)
    line.steps.forEachIndexed { i, s -> NativeEngine.setAcidStep(i, s.pack()) }
    NativeEngine.setStaging(false)
}

/** The acid line to the engine: its notes (unless [editsWait]), root and knobs ([keep]: knobs left as they are). */
internal fun RhythmViewModel.pushAcid(asked: AcidPattern, keep: Set<Int> = emptySet()) {
    selectedOnLine()
    if (!NativeEngine.isAvailable) return
    val shown = project.value.scene
    // A launch read now can show another part: its own line goes, not the one of the part left.
    val acid = if (readLaunches() && project.value.scene != shown) project.value.acid else asked
    // Another scene plays (staying on this one during the song): only the sound goes now.
    val notes = !waitsFor(LiveSlots.ACID)
    if (notes) NativeEngine.setAcidLength(acid.length)
    sendRoot(acid.root)
    if (notes) acid.steps.forEachIndexed { i, s -> NativeEngine.setAcidStep(i, s.pack()) } else sendHeardLine()
    restageWaitingLine()
    // The knobs moved on the Live page stay where the fingers left them (until Stop).
    val moved = if (NativeEngine.isCapturing) emptyMap() else _liveAcid.value
    acid.sound.values().forEachIndexed { i, v -> if (i !in keep) NativeEngine.setAcidParam(i, moved[i] ?: v) }
}
