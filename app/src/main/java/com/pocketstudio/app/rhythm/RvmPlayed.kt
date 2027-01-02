package com.pocketstudio.app.rhythm

import com.pocketstudio.app.Metrics
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.PlayedMemory
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withCaptured
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.map

// What was played without recording, and Keep. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A hit added by the take recording now (see [recordPad]). */
internal fun RhythmViewModel.hitTaken(scene: Int, lane: Int, step: Int) {
    if (_noteTake.value == null) return
    takeHits += Triple(scene, lane, step)
    takeCounted()
}

internal fun RhythmViewModel.nowToKeep(keys: Boolean, pads: Boolean) {
    if (_canKeepKeys.value != keys) _canKeepKeys.value = keys
    if (_canKeepPads.value != pads) _canKeepPads.value = pads
    if (_canKeepPlayed.value != (keys || pads)) _canKeepPlayed.value = keys || pads
}

/** Where a key or pad is played on the memory's clock: the music's while it plays, else the wall's at the tempo. */
internal fun RhythmViewModel.playedClock(): Double {
    playedClockForTest?.let { return it }
    if (_transport.value.playing && NativeEngine.isAvailable) {
        val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
        return NativeEngine.transportPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
    }
    return wallClock()
}

/**
 * The clock changes (play, stop) and was at [at] ([playedClock] just before): the memory starts
 * counting on the new one. T17-02: what was just played can still be kept.
 */
internal fun RhythmViewModel.playedClockChanged(playing: Boolean, at: Double) = played.newEpoch(playing, at)

/** A take writes what is played by itself: the memory does not (« Garder » would write it twice). S-prises-2: what was played before stays in it. */
internal fun RhythmViewModel.takenElsewhere(): Boolean {
    return _recording.value
}

/**
 * C18-remix-88: where the loop of grid slot [slot] heard now began on the memory's clock (its part's first step in the
 * song): what is kept falls on that loop's bars, whatever the parts before last.
 */
private fun RhythmViewModel.loopLine(slot: Int): Double {
    if (playedClockForTest != null || !_transport.value.playing || !NativeEngine.isAvailable) return 0.0
    sceneHeard()  // a swap the 40 ms watch has not seen yet is followed first
    val at = NativeEngine.playPosition()
    val music = NativeEngine.transportPosition()
    if (at < 0 || music < 0) return 0.0
    val p = project.value
    val early = at - (music - playedClock())
    val before = beforeSwap
    // Heard before the change the engine already made: on the bars of the part before.
    if (early < -PlayedMemory.EARLY_STEPS && before != null) return music - at - before.steps - (before.from.getOrNull(slot) ?: 0)
    return music - at - slotFrom(p, slot, sceneOfSlot(p, slot) ?: engineScene(p))
}

internal fun RhythmViewModel.playedNoteOn(id: Int, pitch: Int, velocity: Float) {
    // Struck again while the pedal held it: the one before ends here.
    pedalUp { it == liveKey(id, pitch) }
    // Another chord's key for the same note of the take: that one ends here, by the time it was pressed.
    if (heldNotes[pitch]?.track == id) writeNoteOff(pitch)
    played.downAt[pitch and 127] = playedClock()  // how long it is held, for a take too
    if (takenElsewhere()) return
    played.noteOn(id, pitch, velocity, playedClock(), loopLine(LiveSlots.INST + id))
    nowToKeep(keys = true, pads = _canKeepPads.value)
}

/** A key let go. C18-remix-106: under the sustain pedal its note goes on, up to the pedal's release ([pedalUp]). */
internal fun RhythmViewModel.playedNoteOff(id: Int, pitch: Int) {
    if (sustainDown && id == track) played.pedalled += liveKey(id, pitch) else played.noteOff(id, pitch, playedClock())
}

/** The pedal lets go of the keys ([liveKey]) that are [gone]: their notes end here, in the memory, the cell and the Live's take. */
internal fun RhythmViewModel.pedalUp(gone: (Long) -> Boolean = { true }) {
    if (played.pedalled.isEmpty()) return
    played.pedalled.filter(gone).forEach { key ->
        played.pedalled -= key
        val id = (key shr 8).toInt()
        val pitch = (key and 0xff).toInt()
        played.noteOff(id, pitch, playedClock())
        liveNoteReleased(id, pitch)
    }
}

internal fun RhythmViewModel.playedPad(lane: Int, velocity: Float) {
    if (takenElsewhere()) return
    played.pad(lane, velocity, playedClock(), loopLine(LiveSlots.DRUMS))
    nowToKeep(keys = _canKeepKeys.value, pads = true)
}

/**
 * « Garder ce que je viens de jouer »: the last [com.pocketstudio.model.PlayedMemory.BARS] bars
 * played on the keys and pads (recorded or not) go into the shown part, each note on the track
 * it was played on, as it was played (one undo step); the card then offers « Remettre en rythme ».
 */
internal fun RhythmViewModel.keepPlayedBody() = keepPlayed(null)

internal fun RhythmViewModel.barsOf(steps: Int, stepsPerBar: Int): Int = (steps + stepsPerBar - 1) / stepsPerBar.coerceAtLeast(1)

/**
 * Audit ultra round 1 (n° 31, seat F a): from an editor's record bar only what is played there
 * is kept: the Clavier's keys ([com.pocketstudio.app.record.TakeSource.KEYS]) without a pad hit
 * touched on Rythme before, Rythme's pads without the keys; null: both.
 */
internal fun RhythmViewModel.keepPlayedBody(source: com.pocketstudio.app.record.TakeSource?) {
    if (_recording.value || _audioRecording.value != null || performanceTaking) return
    keepNoteTake()
    val p = project.value
    val keys = source != com.pocketstudio.app.record.TakeSource.PADS
    val pads = source != com.pocketstudio.app.record.TakeSource.KEYS && source != com.pocketstudio.app.record.TakeSource.ACID
    val capture = played.capture(playedClock(), com.pocketstudio.model.PlayedMemory.BARS, p.stepsPerBar, keys = keys, pads = pads)
    if (capture.isEmpty) {
        nowToKeep(keys = _canKeepKeys.value && !keys, pads = _canKeepPads.value && !pads)
        _notice.value = tr("Rien à garder : joue quelques notes d'abord.")
        return
    }
    // S-35-2: refused on a frozen track, as every edit of its notes; still there to keep once it is thawed.
    val on = capture.notes.map { it.track }.distinct().filter { id -> p.instrumentTracks.any { it.id == id } }
    if (on.any { refusedFrozen(it, tr("Piste gelée : « Dégeler » pour modifier ses notes.")) }) return
    // S-67-5: a loop without room for all of them keeps the last ones played, or none: said.
    val short = on.map { it to p.track(it).notes }.filter { (id, clip) -> capture.notes.count { it.track == id } > clip.room }
    val scene = p.scene
    val added = HashMap<Pair<Int, Int>, List<Note>>()
    val replaced = HashMap<Pair<Int, Int>, List<Note>>()
    val hits = ArrayList<Triple<Int, Int, Int>>()
    val grown = HashMap<Int, Pair<Int, Int>>()
    session.edit { q ->
        var out = q
        capture.notes.map { it.track }.distinct().forEach { id ->
            if (out.instrumentTracks.none { it.id == id }) return@forEach
            val t = out.track(id)
            if (t.notes.room == 0) return@forEach
            val next = t.notes.withCaptured(capture, id, out.stepsPerBar) ?: return@forEach
            if (next.steps > t.notes.steps) grown[id] = barsOf(t.notes.steps, out.stepsPerBar) to barsOf(next.steps, out.stepsPerBar)
            // C18-remix-87: a longer loop shows notes it hid: they were there, they are not the take's. Those the
            // notes kept took the place of are kept aside: « Enlever » brings them back.
            val left = (t.notes.notes + t.notes.hidden).toMutableList()
            added[scene to id] = next.notes.filter { n -> !left.remove(n) }
            next.hidden.forEach { left.remove(it) }
            if (left.isNotEmpty()) replaced[scene to id] = left
            out = out.withTrack(t.copy(notes = next))
        }
        out.drums.withCaptured(capture, out.stepsPerBar)?.let { d ->
            d.lanes.forEachIndexed { lane, l -> l.hits.keys.filter { it !in out.drums.lanes[lane].hits }.forEach { hits += Triple(scene, lane, it) } }
            out = out.copy(drums = d)
        }
        out
    }
    if (short.isNotEmpty()) _notice.value = fullWords(short.any { (_, clip) -> clip.hidden.isNotEmpty() })
    if (short.isNotEmpty() && hits.isEmpty() && added.values.all { it.isEmpty() }) return  // still there to keep once there is room
    played.clear(keys, pads)
    nowToKeep(keys = _canKeepKeys.value && !keys, pads = _canKeepPads.value && !pads)
    if (capture.hits.isNotEmpty() && hits.isEmpty() && added.values.all { it.isEmpty() }) {
        // C18T-80: every hit was there already: said, no card to answer.
        keepNoteTake()
        _notice.value = tr("Ta prise n'a ajouté aucun coup : la grille avait déjà ceux que tu as joués.")
        return
    }
    // The track shown is the one whose loop the user sees; else the longest that grew.
    _keptLoop.value = grown[track] ?: grown.values.maxByOrNull { it.second }
    takeNotes = added
    takeHits = hits
    takeReplaced = replaced
    takeReplacedHits = HashMap()
    takeStartProject = p
    pushTakeNotes(added.keys)
    if (hits.isNotEmpty() && NativeEngine.isAvailable) pushDrumPattern(project.value.drums)
    AppLog.add("Garder ce que je viens de jouer : ${added.values.sumOf { it.size }} notes, ${hits.size} coups")
    _noteTake.value = com.pocketstudio.app.record.NoteTakeUi(
        com.pocketstudio.app.record.TakeSource.CAPTURE, com.pocketstudio.app.record.TakePhase.DONE,
        notes = added.values.sumOf { it.size }, hits = hits.size,
    )
}
