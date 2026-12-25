package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.TAKE_EMPTY_MS
import com.pocketstudio.app.rhythm.RhythmViewModel.TakeGesture
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.inTime
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Take of notes: start, end, edit, redo. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « ● Enregistrer » in an editor (also the top bar's ● outside the Audio tab): a take of
 * [source] starts (stopped: after the count-in, the shown part looping; the metronome on, as
 * Réglages says) or the one recording ends and says what it wrote. A take done and not yet
 * kept is kept first.
 */
internal fun RhythmViewModel.recordTakeBody(source: com.pocketstudio.app.record.TakeSource, melody: Boolean) {
    if (_recording.value) {
        stopRecordingTake()
        if (takeStartedPlay && _transport.value.playing) togglePlay()
        return
    }
    if (_audioRecording.value != null || performanceTaking) return
    keepNoteTake()
    takeSpreads = melody
    _takeEmpty.value = false
    takeNotes = HashMap()
    takeHits = ArrayList()
    takeReplaced = HashMap()
    takeReplacedHits = HashMap()
    takeGestures.clear()
    _takeCanUndo.value = false
    takeKeys = 0
    takeCovered = false
    takeDrops.clear()
    takeStartProject = project.value
    // The metronome during the take (Réglages › Son), given back as it was at its end.
    takeMetronomeOn = !_transport.value.metronome && com.pocketstudio.app.settings.SettingsStore.state.value.metronomeInTakes
    if (takeMetronomeOn) toggleMetronome()
    takeAcidRecord = source == com.pocketstudio.app.record.TakeSource.ACID && !_automationRecord.value
    if (takeAcidRecord) _automationRecord.value = true
    toggleRecord(notes = source == com.pocketstudio.app.record.TakeSource.KEYS)
    if (!_recording.value) {
        endTakeExtras()
        return
    }
    val counting = NativeEngine.isAvailable && NativeEngine.playPosition() < 0
    _noteTake.value = com.pocketstudio.app.record.NoteTakeUi(source, if (counting) com.pocketstudio.app.record.TakePhase.COUNT_IN else com.pocketstudio.app.record.TakePhase.RECORDING, beatsLeft = if (counting) project.value.beatsPerBar else 0)
    watchTake()
}

/** The count-in counted down beat by beat (« 4 · 3 · 2 · 1 »), then the take records. */
internal fun RhythmViewModel.watchTake() {
    takeWatch?.cancel()
    if (!NativeEngine.isAvailable) return
    takeWatch = viewModelScope.launch {
        while (_recording.value) {
            val ui = _noteTake.value ?: break
            val pos = NativeEngine.playPosition()
            val next = if (pos < 0 && _transport.value.playing) {
                ui.copy(phase = com.pocketstudio.app.record.TakePhase.COUNT_IN, beatsLeft = kotlin.math.ceil(-pos / 4.0).toInt().coerceAtLeast(1))
            } else {
                ui.copy(phase = com.pocketstudio.app.record.TakePhase.RECORDING, beatsLeft = 0)
            }
            if (next != ui) _noteTake.value = next
            kotlinx.coroutines.delay(40)
        }
    }
}

/** The metronome and the 303's recording back as they were before the take. */
internal fun RhythmViewModel.endTakeExtras() {
    if (takeMetronomeOn && _transport.value.metronome) toggleMetronome()
    takeMetronomeOn = false
    if (takeAcidRecord) _automationRecord.value = false
    takeAcidRecord = false
    takeWatch?.cancel()
}

/** The take just ended ([stopRecordingTake]): what it wrote, and the choice that follows. */
internal fun RhythmViewModel.takeEnded(before: Project?) {
    val ui = _noteTake.value ?: return
    endTakeExtras()
    takeGestures.clear()
    _takeCanUndo.value = false
    val notes = takeNotes.values.sumOf { it.size }
    val moves = ui.source == com.pocketstudio.app.record.TakeSource.ACID && before != null && before.automation != project.value.automation
    val report = "Prise ${ui.source.name.lowercase()} : $takeKeys touches, $notes notes, ${takeHits.size} coups" +
        if (takeDrops.isEmpty()) "" else " (non gardé : ${takeDrops.joinToString("; ")})"
    lastTakeReport = report
    AppLog.add(report)
    if (notes == 0 && takeHits.isEmpty() && !moves) {
        // Nothing played: no card to answer, a short line where the take was (not a window).
        _noteTake.value = null
        if (takeReplacedHits.isNotEmpty() || takeCovered) {
            // C18T-80: hits were played, all on hits already there: said so, not « Rien n'a été joué ».
            _notice.value = tr("Ta prise n'a ajouté aucun coup : la grille avait déjà ceux que tu as joués.")
            com.pocketstudio.app.report.Journal.action("Prise sans coup neuf")
            return
        }
        _takeEmpty.value = true
        // Audit ultra round 1 (n° 31, seat C c): said a moment, then gone (it stayed on every screen).
        takeEmptyJob?.cancel()
        takeEmptyJob = viewModelScope.launch { kotlinx.coroutines.delay(TAKE_EMPTY_MS); _takeEmpty.value = false }
        com.pocketstudio.app.report.Journal.action(if (takeKeys == 0) "Prise vide : rien n'a été joué" else "Prise vide : $takeKeys touches non gardées")
        return
    }
    _noteTake.value = ui.copy(phase = com.pocketstudio.app.record.TakePhase.DONE, beatsLeft = 0, notes = notes, hits = takeHits.size, moves = moves)
    showTheTakesPart()
}

/** The tracks of [p] on screen, as [trackLives] names them (the first one, hidden, is not there). */
internal fun RhythmViewModel.trackKeys(p: Project): Set<String> =
    p.instrumentTracks.filterNot { it.id == 0 && p.firstTrackDeleted }.map { TrackLives.instrument(it.id) }.toSet() +
        p.audioTracks.map { TrackLives.audio(it.id) }

/** The track [key] named when it was [life] is still there (deleted since, or its number on another track: false). */
internal fun RhythmViewModel.stillThere(key: String, life: Long): Boolean = trackLives.of(key) == life && key in trackKeys(project.value)

/** The tracks of [before] that are no longer there (↶, ↷, a version put back). */
internal fun RhythmViewModel.forgetGoneTracks(before: Project) {
    val left = project.value.instrumentTracks.map { it.id }
    before.instrumentTracks.forEach { if (it.id !in left) forgetPlayedOn(it.id) }
    trackLives.moved(trackKeys(before), trackKeys(project.value))
}

/**
 * Track [id] goes: its number may come back on a new track, so nothing played on it is kept for later
 * (« Garder », and the take's « Refaire » or « Enlever »). The take keeps what it wrote elsewhere.
 */
internal fun RhythmViewModel.forgetPlayedOn(id: Int) {
    nowToKeep(keys = played.forgetTrack(id) && _canKeepKeys.value, pads = _canKeepPads.value)
    heldNotes.values.removeAll { it.track == id }
    takeReplaced.keys.removeAll { it.second == id }
    takeGestures.removeAll { it is TakeGesture.Key && it.id == id }
    if (!takeNotes.keys.removeAll { it.second == id }) return
    val ui = _noteTake.value ?: return
    if (ui.running) return takeCounted()
    if (takeNotes.values.all { it.isEmpty() } && takeHits.isEmpty() && !ui.moves) return dropTakeCard()
    _noteTake.value = ui.copy(notes = takeNotes.values.sumOf { it.size })
}

/** The take's notes [transform]ed where they are (one undo step, [key] gathers the strengths). */
internal fun RhythmViewModel.editTakeNotes(key: String?, transform: (Note, Int) -> Note) {
    val p = project.value
    val updated = HashMap<Pair<Int, Int>, List<Note>>()
    session.edit(key) { q ->
        var out = q
        takeNotes.forEach { (where, notes) ->
            val (scene, id) = where
            if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
            out = inScene(out, scene) { r ->
                val t = r.track(id)
                val ticks = t.notes.ticks
                val mine = notes.toMutableList()
                val next = mutableListOf<Note>()
                val clip = t.notes.copy(notes = t.notes.notes.map { n ->
                    val i = mine.indexOf(n)
                    if (i < 0) n else transform(n, ticks).also { mine.removeAt(i); next += it }
                })
                updated[where] = next
                r.withTrack(t.copy(notes = clip.sanitized()))
            }
        }
        out
    }
    if (project.value === p) return
    takeNotes = HashMap(updated)
    pushTakeNotes(updated.keys)
}

/**
 * « Remettre en rythme »: the take's notes onto the sixteenths by [strength] (0.5, 0.75, 1),
 * from where they were played (nothing is lost: [takeAsPlayed] brings them back). One undo step.
 */
internal fun RhythmViewModel.takeInTimeBody(strength: Float) {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE && it.canPutInTime } ?: return
    editTakeNotes("take-in-time") { n, ticks -> n.inTime(NoteClip.TICKS_PER_STEP, strength, ticks) }
    _noteTake.value = ui.copy(strength = strength, tuned = true)
}

/** « Comme joué »: the take's notes back where they were played. One undo step. */
internal fun RhythmViewModel.takeAsPlayedBody() {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
    editTakeNotes("take-in-time") { n, _ -> n.played?.let { at -> n.copy(start = at, played = null) } ?: n }
    _noteTake.value = ui.copy(strength = null)
}

/**
 * « Refaire »: what the take wrote goes (one undo step) and a new take of the same kind starts
 * at once, with its count-in. « Enlever » for what « Garder ce que je viens de jouer » kept.
 */
internal fun RhythmViewModel.redoTakeBody() {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
    removeTake()
    _noteTake.value = null
    if (ui.source != com.pocketstudio.app.record.TakeSource.CAPTURE) recordTake(ui.source, takeSpreads)
}

internal fun RhythmViewModel.removeTake() {
    val acidBefore = takeStartProject?.takeIf { _noteTake.value?.moves == true }
    val hits = takeHits.toList()
    val replaced = takeReplaced
    val replacedHits = takeReplacedHits
    session.edit { q ->
        var out = q
        (takeNotes.keys + replaced.keys).forEach { where ->
            val (scene, id) = where
            if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
            out = inScene(out, scene) { r ->
                val t = r.track(id)
                val mine = takeNotes[where].orEmpty().toMutableList()
                // The take's notes go; the ones it had replaced come back.
                val kept = t.notes.notes.filter { n -> !mine.remove(n) }
                val back = replaced[where].orEmpty().filter { it !in kept }
                r.withTrack(t.copy(notes = t.notes.copy(notes = kept + back).sanitized()))
            }
        }
        (hits.map { it.first } + replacedHits.keys.map { it.first }).distinct().forEach { scene ->
            if (scene !in out.allScenes.indices) return@forEach
            out = inScene(out, scene) { r ->
                var d = r.drums
                hits.filter { it.first == scene }.forEach { (_, lane, step) -> d.lanes.getOrNull(lane)?.let { l -> d = d.copy(lanes = d.lanes.toMutableList().also { it[lane] = l.copy(hits = l.hits - step) }) } }
                replacedHits.filterKeys { it.first == scene }.forEach { (k, hit) ->
                    d.lanes.getOrNull(k.second)?.let { l -> d = d.copy(lanes = d.lanes.toMutableList().also { it[k.second] = l.copy(hits = l.hits + (k.third to hit)) }) }
                }
                r.copy(drums = d)
            }
        }
        if (acidBefore != null) out = out.copy(automation = acidBefore.automation)
        out
    }
    val scenes = takeNotes.keys + replaced.keys
    takeNotes = HashMap()
    takeHits = ArrayList()
    takeReplaced = HashMap()
    takeReplacedHits = HashMap()
    pushTakeNotes(scenes)
    if ((hits.isNotEmpty() || replacedHits.isNotEmpty()) && NativeEngine.isAvailable) {
        (hits.map { it.first } + replacedHits.keys.map { it.first }).distinct().forEach { scene ->
            // A track muted in the song part playing now stays silent: what it holds goes with the next part.
            if (playsNow(LiveSlots.DRUMS, scene) || (scene == project.value.scene && !waitsFor(LiveSlots.DRUMS))) {
                val drums = project.value.sceneView(scene).drums
                drums.lanes.forEachIndexed { lane, l -> for (s in 0 until drums.engineReach) pushHitNow(lane, s, l.hits[s], loopOf(drums, lane)) }
            }
        }
    }
    if (acidBefore != null) pushAutomation()
}

/** Notes of tracks in scenes changed by a take to the engine, where it plays them now. */
internal fun RhythmViewModel.pushTakeNotes(keys: Collection<Pair<Int, Int>>) {
    val p = project.value
    keys.forEach { (scene, id) ->
        if (p.instrumentTracks.none { it.id == id } || scene !in p.allScenes.indices) return@forEach
        val clip = p.sceneView(scene).track(id).notes
        if (playsNow(LiveSlots.INST + id, scene)) pushNotesNow(clip, id) else if (scene == p.scene) pushNotes(clip, id)
    }
}

/** A note written by the take recording now (see [recordNoteOff]). */
internal fun RhythmViewModel.noteTaken(scene: Int, id: Int, note: Note) {
    if (_noteTake.value == null) return
    val key = scene to id
    takeNotes[key] = (takeNotes[key] ?: emptyList()) + note
    takeCounted()
}

/** Round 3, n° 37: the take says what it has written so far (« Ta prise : 3 notes »), seen and heard while it records. */
internal fun RhythmViewModel.takeCounted() {
    val ui = _noteTake.value?.takeIf { it.running }
    _takeCanUndo.value = ui != null && takeGestures.isNotEmpty()
    ui ?: return
    _noteTake.value = ui.copy(notes = takeNotes.values.sumOf { it.size }, hits = takeHits.size)
}

/** SONS-56: takes back the last note or hit the take recording now wrote (not written yet). */
internal fun RhythmViewModel.undoLastTakeGestureBody() {
    if (_noteTake.value?.running != true) return
    when (val g = takeGestures.removeLastOrNull() ?: return) {
        is TakeGesture.Key -> {
            val key = g.scene to g.id
            if (project.value.instrumentTracks.any { it.id == g.id } && g.scene in project.value.allScenes.indices) {
                session.editQuietly { p ->
                    inScene(p, g.scene) { q ->
                        val t = q.track(g.id)
                        val rest = t.notes.notes.toMutableList().also { it.remove(g.note) }
                        q.withTrack(t.copy(notes = t.notes.copy(notes = rest + g.gone.filter { it !in rest }).sanitized()))
                    }
                }
            }
            takeNotes[key] = takeNotes[key].orEmpty().toMutableList().also { it.remove(g.note) }
            if (g.replaced.isNotEmpty()) takeReplaced[key] = takeReplaced[key].orEmpty().toMutableList().also { l -> g.replaced.forEach { l.remove(it) } }
            pushTakeNotes(listOf(key))
        }
        is TakeGesture.Pad -> {
            val (scene, lane, step) = g.where
            if (scene in project.value.allScenes.indices) {
                session.editQuietly { p ->
                    inScene(p, scene) { q ->
                        val l = q.drums.lanes.getOrNull(lane) ?: return@inScene q
                        val hits = if (g.old == null) l.hits - step else l.hits + (step to g.old)
                        q.copy(drums = q.drums.copy(lanes = q.drums.lanes.toMutableList().also { it[lane] = l.copy(hits = hits) }))
                    }
                }
            }
            if (g.old == null) takeHits.remove(g.where)
            if (g.firstReplace) takeReplacedHits.remove(g.where)
            if (playsNow(LiveSlots.DRUMS, scene) && NativeEngine.isAvailable) {
                val drums = project.value.sceneView(scene).drums
                val hits = drums.lanes[lane].hits
                for (s in 0 until drums.engineReach) pushHitNow(lane, s, hits[s], loopOf(drums, lane))
            }
        }
    }
    _takeCanUndo.value = takeGestures.isNotEmpty()
    takeCounted()
}
