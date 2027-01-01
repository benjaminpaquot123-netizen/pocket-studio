package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.ROW_PRESS
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveCells
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.liveRowsShown

// Live grid: start and stop of the cells. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Tout couper » of Pad Live and of the live pads (plan of the audits, step 4, n° 7; Benjamin's 4A, recette tel-08):
 * everything stops, the pads AND the music with its bars and time (the transport's ■ also cuts the pads). The next pad
 * starts its clock again from zero, so a rhythm can be played again at once.
 */
internal fun RhythmViewModel.cutEverythingBody() {
    // A « Enregistrer ce que je joue » take in progress ends like its own button (kept on its bar line, or let go if armed).
    padLive.played.endForCut()
    if (_transport.value.playing) togglePlay()
    stopLive()
    // C18-live-72: the Montée, the risers and the effects held sound on their own, transport stopped or not.
    liveEffectsToRest()
}

/**
 * « Lancer à » (kept with the project, no undo step): 1, 2 or 4 bars, or [code] -1 a beat and
 * -2 half a bar (see [liveQuantumCode]). During a take, launches still fall on bar lines.
 */
internal fun RhythmViewModel.setLiveQuantumBody(code: Int) {
    val p = project.value
    val next = when (code) {
        -1 -> p.copy(liveQuantumFine = LiveSlots.QUANTUM_BEAT)
        -2 -> p.copy(liveQuantumFine = LiveSlots.QUANTUM_HALF_BAR)
        in LiveSlots.QUANTA -> p.copy(liveQuantum = code, liveQuantumFine = 0)
        else -> return
    }
    if (next.liveQuantum == p.liveQuantum && next.liveQuantumFine == p.liveQuantumFine) return
    session.editQuietly { it.copy(liveQuantum = next.liveQuantum, liveQuantumFine = next.liveQuantumFine) }
}

/** « Cases − 8 + »: bricks the Live grid shows at once (kept with the project, no undo step). */
internal fun RhythmViewModel.setLiveRowsBody(rows: Int) {
    if (rows !in com.pocketstudio.model.LiveCells.ROWS || rows == project.value.liveRowsShown) return
    // Step 4f: a step of its own (quiet, an « Annuler » of an earlier edit took it back too).
    session.edit("live-rows") { it.copy(liveRows = rows) }
}

/**
 * A pad: track [key] plays its part of scene [scene] from the next launch line (each track
 * counts from its own launch). Stopped, the transport starts with that track alone. During the
 * song, the first touch leaves it (the scene playing goes on by itself).
 */
internal fun RhythmViewModel.launchPadBody(key: String, scene: Int) {
    val slot = LiveSlots.of(key) ?: return
    if (scene !in project.value.allScenes.indices) return
    if (heldByVoiceTake()) return
    if (!_transport.value.playing) {
        startLive(scene, LiveSlots.mask(slot))
        return
    }
    leaveSongForLive()
    armSlots(LiveSlots.mask(slot), scene)
}

/** « ▶ A · Refrain »: the whole scene from the next launch line (stopped: it starts now). */
internal fun RhythmViewModel.launchRowBody(scene: Int) {
    if (scene !in project.value.allScenes.indices) {
        // C18-live-114: a letter with no brick says so, never a silent touch.
        _notice.value = tr("La brique %s est vide : touche une de ses cases pour la remplir.", Scene.NAMES.getOrElse(scene) { "?" })
        return
    }
    if (heldByVoiceTake()) return
    if (!_transport.value.playing) {
        startLive(scene, LiveSlots.ALL)
        return
    }
    leaveSongForLive()
    armSlots(LiveSlots.ALL, scene)
}

/** What waited before a press on the Live grid ([grid]), and whether « ■ Tout » was armed ([stopAll]). */
internal class BeforePress(val grid: LiveState, val stopAll: Boolean)

private const val PRESSES_KEPT = 16

/**
 * A finger down on the Live grid while it plays on its own: a pad ([key], [scene]), a row
 * ([key] null) or a ■ ([scene] -1) launches at once, so it lands on the line after the press
 * (a let-go after the line would wait a whole quantum more). False (stopped, the song followed:
 * a press would leave it): nothing yet, the tap does it.
 */
internal fun RhythmViewModel.pressLiveBody(key: String?, scene: Int): Boolean {
    val ui = _sessionUi.value
    if (!_transport.value.playing || ui.songIndex >= 0 || ui.pending != null || ui.ending) return false
    beforePress.getOrPut(key ?: ROW_PRESS) { ArrayDeque() }.let {
        it.addLast(BeforePress(liveNow(), stopAllArmed))
        // Only the fingers still down matter, and nothing says here when one is lifted.
        if (it.size > PRESSES_KEPT) it.removeFirst()
    }
    when {
        key == null && scene >= 0 -> launchRow(scene)
        key == null -> stopLiveAll()
        scene < 0 -> stopLiveTrack(key)
        else -> launchPad(key, scene)
    }
    return true
}

/** The finger that pressed [key] (null: a row, « ■ Tout ») slid on: the grid scrolls, the launch is taken back. */
internal fun RhythmViewModel.retractLiveBody(key: String?) {
    val before = beforePress[key ?: ROW_PRESS]?.removeLastOrNull() ?: return
    if (!_transport.value.playing) return
    val mask = if (key == null) LiveSlots.ALL else LiveSlots.of(key)?.let(LiveSlots::mask) ?: return
    // Already launched (the line passed meanwhile): it stays, as heard.
    val waiting = (0 until LiveSlots.COUNT).filter { mask and (1 shl it) != 0 && liveNow().slot(it).pending != null }
    if (waiting.isEmpty()) return
    val m = waiting.fold(0) { acc, k -> acc or (1 shl k) }
    if (NativeEngine.isAvailable) NativeEngine.cancelLaunch(m)
    waiting.forEach { stagedFrom[it] = null }
    _liveGrid.value = liveNow().cancelled(m)
    // What waited before the press waits again.
    waiting.groupBy { before.grid.slot(it).pending }.forEach { (scene, slots) ->
        if (scene != null) armSlots(slots.fold(0) { acc, k -> acc or (1 shl k) }, scene)
    }
    // C18-live-18: a « ■ Tout » armed before this press still stops the transport; one taken back does not.
    stopAllArmed = before.stopAll && liveNow().hasPending
}

/** ■ under a column: that track stops on the next launch line. */
internal fun RhythmViewModel.stopLiveTrackBody(key: String) {
    val slot = LiveSlots.of(key) ?: return
    if (!_transport.value.playing) return
    if (songPlaying() && heldByVoiceTake()) return  // that track alone would leave the song
    leaveSongForLive()
    armSlots(LiveSlots.mask(slot), -1)
}

/**
 * « ■ Tout »: every track stops on the next launch line, and the transport with them there (4A, T4-01, recette tel-12:
 * « ■ Tout coupe le son mais mesures et temps continuent »): [onLaunched] stops it once no block plays nor waits.
 */
internal fun RhythmViewModel.stopLiveAllBody() {
    if (!_transport.value.playing) {
        // T17-51: no launch line to wait for, but a live pad may sound alone: it stops at once.
        if (_padsAlone.value || padsSoundingNow().isNotEmpty()) stopLive()
        return
    }
    leaveSongForLive()
    armSlots(LiveSlots.ALL, -1)
    stopAllArmed = true
}
