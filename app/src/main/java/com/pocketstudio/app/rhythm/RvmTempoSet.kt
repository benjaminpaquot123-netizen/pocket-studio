package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MIN_TEMPO_CONFIDENCE
import com.pocketstudio.app.rhythm.RhythmViewModel.TempoSet
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Tempo taken from a placed sound, and the tempo sheet. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A sound just set the tempo ([lead]), it was [previous]: heard at once, the banner shown. */
internal fun RhythmViewModel.tempoLed(lead: com.pocketstudio.model.TempoLead, previous: Double) {
    AppLog.add("Tempo calé sur « ${lead.name} » : ${"%.1f".format(lead.bpm)} BPM (avant ${"%.1f".format(previous)})")
    _tempoSet.value = TempoSet(lead.name, lead.bpm, previous)
    pushTempo()
}

/** « Annuler » on the banner: the tempo before, in one step; the sound stays (stretched to it). */
internal fun RhythmViewModel.undoTempoSetBody() {
    val set = _tempoSet.value ?: return
    _tempoSet.value = null
    // Another tempo chosen since: that choice is the user's, not the sound's to take back (C18-rythme-314).
    if (project.value.tempoBpm != set.bpm) return
    session.edit { com.pocketstudio.model.AutoTempo.undone(it, set.previous) }
    pushTempo()
}

internal fun RhythmViewModel.dismissTempoSetBody() {
    _tempoSet.value = null
}

/** « Revenir au tempo de Boys » in the tempo sheet. */
internal fun RhythmViewModel.backToLeadTempoBody() {
    val lead = project.value.tempoLead ?: return
    if (lead.bpm == project.value.tempoBpm) return
    _tempoSet.value = null
    // Its exact tempo (a song's 113.2), not the sheet's whole BPM: nothing stretched any more.
    session.edit { it.copy(tempoBpm = lead.bpm) }
    tempoSheetDepth = session.undoDepth
    pushTempo()
}

/**
 * The tempo of a sound about to be placed ([file] stored, [seconds] long): [known] (the
 * library's), else the engine's beat tracker on it; 0 for a hit, a shout, nothing found.
 */
internal suspend fun RhythmViewModel.tempoOfPlaced(file: String, seconds: Double, known: Double, oneShot: Boolean): Double {
    if (oneShot || seconds < com.pocketstudio.model.AutoTempo.MIN_LOOP_SECONDS) return 0.0
    if (known > 0.0) return com.pocketstudio.model.AutoTempo.tempoOf(seconds, known = known)
    if (!NativeEngine.isNative) return 0.0
    val found = withContext(Dispatchers.Default) { runCatching { NativeEngine.analyzeTempo(padSamples.fileOf(file).path) }.getOrNull() }
    val bpm = found?.getOrNull(0)?.toDouble() ?: 0.0
    val confidence = found?.getOrNull(1) ?: 0f
    return if (confidence >= MIN_TEMPO_CONFIDENCE) com.pocketstudio.model.AutoTempo.tempoOf(seconds, detected = bpm) else 0.0
}

/** The tempo sheet opens: whatever it changes until it closes is one undo step. */
internal fun RhythmViewModel.beginTempoSheetBody() {
    tempoSheetDepth = -1
}

/**
 * A tempo chosen in the tempo sheet (typed, ready-made, ½, ×2, tapped), heard at once: a whole
 * BPM within the tempos the app plays. The sheet's first change makes the undo step, the next
 * ones join it (unless something else made a step in between).
 */
internal fun RhythmViewModel.setSheetTempoBody(bpm: Double) {
    if (!bpm.isFinite()) return
    val clean = Math.round(bpm).toDouble().coerceIn(Project.MIN_TEMPO, Project.MAX_TEMPO)
    if (clean == project.value.tempoBpm) return
    _tempoSet.value = null
    if (tempoSheetDepth >= 0 && tempoSheetDepth == session.undoDepth && !session.canRedo.value) {
        session.editQuietly { it.copy(tempoBpm = clean) }
    } else {
        session.edit { it.copy(tempoBpm = clean) }
        tempoSheetDepth = session.undoDepth
    }
    pushTempo()
}

/** « Taper » in the tempo sheet: the tempo of the taps so far (from the second), in the sheet's undo step. */
internal fun RhythmViewModel.tapSheetTempoBody() {
    tapTempo.tap(System.currentTimeMillis())?.let(this::setSheetTempo)
}
