package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.TAKE_EMPTY_MS
import com.pocketstudio.app.rhythm.RhythmViewModel.TakeGesture
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.LinkedNotes
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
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
    // C18-notes-15: said before anything of the take before changes.
    if (source == com.pocketstudio.app.record.TakeSource.KEYS && refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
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
    takeTrack = track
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
    val notes = takeNoteCount()
    val moves = ui.source == com.pocketstudio.app.record.TakeSource.ACID && before != null && before.automation != project.value.automation
    val report = "Prise ${ui.source.name.lowercase()} : $takeKeys touches, $notes notes, ${takeHits.size} coups" +
        if (takeDrops.isEmpty()) "" else " (non gardé : ${takeDrops.joinToString("; ")})"
    lastTakeReport = report
    AppLog.add(report)
    // C18-rythme-S06: a note that had no room in a full loop is said, once the take is over.
    val full = takeDrops.any { "clip full" in it }
    if (full) _notice.value = fullWords(takeDrops.any { HIDDEN_COUNT in it })
    // S-80-7: a hit played again where one was: only its strength shows it.
    else if (takeChangedStrength()) _notice.value = tr("Ta prise a changé la force de ce qui était déjà dans la grille.")
    if (notes == 0 && takeHitCount() == 0 && !moves) {
        // Nothing played: no card to answer, a short line where the take was (not a window).
        _noteTake.value = null
        if (full) return
        if (takeCovered) {
            // C18T-80: hits were played, all inside triplets already there: said so, not « Rien n'a été joué ».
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
    _noteTake.value = ui.copy(phase = com.pocketstudio.app.record.TakePhase.DONE, beatsLeft = 0, notes = notes, hits = takeHitCount(), moves = moves)
    takeEndProject = project.value
    showTheTakesPart()
}

/** C18-remix-41: the hits the take wrote, those played again over hits already there too (their strength is the take's). */
internal fun RhythmViewModel.takeHitCount(): Int = takeHits.size + takeReplacedHits.size

/** The take played a hit again with another strength than the one it found there. */
private fun RhythmViewModel.takeChangedStrength(): Boolean = takeReplacedHits.any { (where, old) ->
    val (scene, lane, step) = where
    val now = if (scene in project.value.allScenes.indices) project.value.sceneView(scene).drums.lanes.getOrNull(lane)?.hits?.get(step) else null
    now != null && now.velocity != old.velocity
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
    before.instrumentTracks.forEach { if (it.id !in left) forgetPlayedOn(it.id, before.ownerOf(it.id)) }
    // S-80-5: the very track that had gone is back: what was played on it can be kept again.
    val there = before.instrumentTracks.map { it.id }
    project.value.tracks.forEach { t ->
        if (t.id !in there && played.giveBack(t.id, t)) nowToKeep(keys = true, pads = _canKeepPads.value)
    }
    trackLives.moved(trackKeys(before), trackKeys(project.value))
}

/** Whose the notes played on track [id] are: the track itself, not its number (null: the first one, only ever emptied). */
private fun Project.ownerOf(id: Int): Any? = tracks.firstOrNull { it.id == id }

/**
 * Track [id] goes: its number may come back on a new track, so nothing played on it is kept for later
 * (« Garder », and the take's « Refaire » or « Enlever »). The take keeps what it wrote elsewhere.
 * What [owner] had played on it is only put aside: ↶ ↷ may bring that very track back ([forgetGoneTracks]).
 */
internal fun RhythmViewModel.forgetPlayedOn(id: Int, owner: Any? = project.value.ownerOf(id)) {
    nowToKeep(keys = played.forgetTrack(id, owner) && _canKeepKeys.value, pads = _canKeepPads.value)
    heldNotes.values.removeAll { it.track == id }
    takeReplaced.keys.removeAll { it.second == id }
    takeGestures.removeAll { it is TakeGesture.Key && it.id == id }
    if (takeTrack == id) takeTrack = -1
    if (takeNotes.keys.removeAll { it.second == id }) takeLost()
}

/** Some of what the take wrote is gone (its track, or its scene): the card says what is left, or goes with the last of it. */
internal fun RhythmViewModel.takeLost() {
    val ui = _noteTake.value ?: return
    if (ui.running) return takeCounted()
    if (takeNotes.values.all { it.isEmpty() } && takeHitCount() == 0 && !ui.moves) return dropTakeCard()
    _noteTake.value = ui.copy(notes = takeNoteCount(), hits = takeHitCount())
}

/**
 * C18-remix-66: the take's notes followed edit by edit, where looking alike does not tell: one changed in length, then in
 * place, is still the take's; one drawn on its own after the take is the user's, even like a note taken out.
 */
internal class TakeTrail {
    var takes: Map<*, *>? = null
    var last: Project? = null
    /** In each clip: every form a note of the take has had, to the note it was at the take's end. */
    val forms = HashMap<Pair<Int, Int>, HashMap<Note, Note>>()
    /** In each clip: the notes drawn since. */
    val drawn = HashMap<Pair<Int, Int>, HashSet<Note>>()

    /** A clip's notes went from [old] to [new] in one edit; [back]: by « Annuler » or « Rétablir ». */
    fun follow(where: Pair<Int, Int>, old: List<Note>, new: List<Note>, back: Boolean) {
        val added = new.toMutableList().also { l -> old.forEach { l.remove(it) } }
        val gone = old.toMutableList().also { l -> new.forEach { l.remove(it) } }
        val known = forms.getOrPut(where) { HashMap() }
        val own = drawn.getOrPut(where) { HashSet() }
        val mine = own.toHashSet()
        // A drawn note moved or taken out leaves its place free: a note of the take brought there is still the take's.
        own -= gone.filterTo(HashSet()) { it !in new }
        if (added.isEmpty()) return
        // A form it had, brought again by « Annuler », is the note again.
        if (back) added.removeAll { n -> (n in known).also { if (it) own -= n } }
        if (gone.isEmpty()) { own += added; return }
        // Dragged together, all alike: each one's place is known, without trying every pair (hundreds of notes a notch).
        val order = compareBy<Note>({ it.playedStart }, { it.pitch }, { it.length })
        val dragged = alike(old, new) ?: alike(gone.sortedWith(order), added.sortedWith(order))
        if (dragged != null) {
            val was = dragged.map { (g, _) -> known[g] }
            dragged.forEach { (g, n) -> if (g !in mine) own -= n }
            dragged.forEachIndexed { i, (g, n) -> was[i]?.let { known[n] = it }; if (g in mine) own += n }
            return
        }
        fun like(a: Note, b: Note) = listOf(a.playedStart == b.playedStart, a.pitch == b.pitch, a.velocity == b.velocity, a.length == b.length).count { it }
        val pairs = gone.flatMap { g -> added.map { Triple(g, it, like(g, it)) } }.filter { it.third >= 2 }
            .sortedWith(compareBy({ -it.third }, { (g, n) -> kotlin.math.abs(g.playedStart - n.playedStart) + kotlin.math.abs(g.pitch - n.pitch) }))
        pairs.forEach { (g, n) ->
            if (g !in gone || n !in added) return@forEach
            gone -= g
            added -= n
            known[g]?.let { known[n] = it }
            if (g in mine) own += n
        }
    }

    /** The notes of [from] changed in [to], each with what it became, when they all moved by the same steps and pitches; null otherwise. */
    private fun alike(from: List<Note>, to: List<Note>): List<Pair<Note, Note>>? {
        if (from.size != to.size) return null
        val moved = from.zip(to).filter { (a, b) -> a != b }
        val (first, its) = moved.firstOrNull() ?: return null
        return moved.takeIf { l ->
            l.all { (a, b) -> a.length == b.length && a.velocity == b.velocity &&
                b.playedStart - a.playedStart == its.playedStart - first.playedStart && b.pitch - a.pitch == its.pitch - first.pitch }
        }
    }
}

/** [p]: the project before its next edit, after the last one: the take's notes and those drawn are followed through it. */
internal fun RhythmViewModel.followTake(p: Project, back: Boolean = false) {
    if (_noteTake.value?.phase != com.pocketstudio.app.record.TakePhase.DONE) return
    val trail = takeTrail
    val last = trail.last
    trail.last = p
    if (trail.takes !== takeNotes || last == null) {
        trail.takes = takeNotes
        trail.forms.clear()
        trail.drawn.clear()
        takeNotes.forEach { (where, _) -> trail.forms[where] = wholeNotes(where).keys.associateWithTo(HashMap()) { it } }
        return
    }
    if (last === p) return
    takeNotes.keys.forEach { where ->
        val old = clipIn(last, where) ?: return@forEach
        val new = clipIn(p, where) ?: return@forEach
        if (old != new) trail.follow(where, old.notes + old.hidden, new.notes + new.hidden, back)
    }
}

/** The take's notes of [where] as their clip keeps them, each with those it was played as. */
private fun RhythmViewModel.wholeNotes(where: Pair<Int, Int>): Map<Note, List<Note>> =
    takeNotes[where].orEmpty().groupBy { it.start to it.pitch }.values.associateBy { asKept(it + coveredBy(it)) }

/**
 * C18-remix-66: which notes of [clip] (indexes) are the take's in [where] (each with the notes it was played as), those edited since too: a note neither the
 * take's as it was nor another one there at the take's end is a take's note that is missing when it is still like it: at least three
 * of its place, length, pitch and strength are the same, or its length and one more (dragged up and aside).
 */
private fun RhythmViewModel.takeNotesIn(where: Pair<Int, Int>, clip: NoteClip): Map<Int, List<Note>> {
    val whole = wholeNotes(where)
    followTake(project.value)
    val drawn = takeTrail.drawn[where].orEmpty()
    val missing = whole.toMutableMap()
    val found = HashMap<Int, List<Note>>()
    clip.notes.forEachIndexed { i, n -> if (n !in drawn) missing.remove(n)?.let { found[i] = it } }
    if (missing.isEmpty()) return found
    // The take's end, not its start: arming it may make the loop longer, its notes repeated.
    val others = (clipIn(takeEndProject, where) ?: return found).let { it.notes + it.hidden }.toMutableList()
    whole.keys.forEach { others.remove(it) }
    val fresh = clip.notes.indices.filter { it !in found && !others.remove(clip.notes[it]) && clip.notes[it] !in drawn }.toMutableSet()
    fun alike(a: Note, b: Note): Int {
        val same = listOf(a.playedStart == b.playedStart, a.pitch == b.pitch, a.velocity == b.velocity).count { it }
        return if (a.length == b.length) (same + 1).takeIf { same >= 1 } ?: 0 else same.takeIf { it == 3 } ?: 0
    }
    // C18-remix-45: changed where it is (its strength, its length): the one played there, the others it was made with as they were.
    missing.entries.toList().forEach { (kept, own) ->
        val i = fresh.firstOrNull { clip.notes[it].let { n -> n.start == kept.start && n.pitch == kept.pitch && n.played == kept.played && alike(kept, n) > 0 } } ?: return@forEach
        val now = clip.notes[i]
        val stood = own.firstOrNull { it.playedStart == kept.playedStart && it.velocity == kept.velocity } ?: own.first()
        coveredBy(own).takeIf { it.isNotEmpty() }?.let { covered[this]?.put(now, it) }
        found[i] = listOf(now) + own.filterNot { it === stood }
        fresh -= i
        missing -= kept
    }
    // C18-remix-66: followed there, whatever was changed of it.
    val forms = takeTrail.forms[where].orEmpty()
    fresh.toList().forEach { i ->
        val kept = forms[clip.notes[i]] ?: return@forEach
        if (missing[kept]?.size != 1) return@forEach
        found[i] = listOf(clip.notes[i])
        fresh -= i
        missing -= kept
    }
    // C18-remix-45: each note of the take on its own (put apart again by ↶), or those of one place as the one they made there.
    val wanted = missing.entries.flatMap { (kept, own) -> own.map { it to kept } + if (own.size > 1) listOf(kept to kept) else emptyList() }
    val pairs = wanted.indices.flatMap { m -> fresh.map { i -> Triple(m, i, alike(wanted[m].first, clip.notes[i])) } }.filter { it.third > 0 }
        .sortedWith(compareBy({ -it.third }, { (m, i) -> kotlin.math.abs(wanted[m].first.playedStart - clip.notes[i].playedStart) + kotlin.math.abs(wanted[m].first.pitch - clip.notes[i].pitch) }))
    val paired = HashSet<Int>()
    pairs.forEach { (m, i) ->
        val kept = wanted[m].second
        val asOne = wanted[m].first === kept && missing.getValue(kept).size > 1
        if (m in paired || paired.any { wanted[it].second === kept && (asOne || wanted[it].first === kept) }) return@forEach
        if (fresh.remove(i)) { paired += m; found[i] = listOf(clip.notes[i]) }
    }
    return found
}

/** The one note a clip keeps of [notes], all on the same place and pitch. */
private fun asKept(notes: List<Note>): Note = NoteClip(notes = notes).sanitized().let { it.notes + it.hidden }.firstOrNull() ?: notes.first()

/**
 * C18-remix-45: the notes that were not the take's and that one of its notes, put in time, took the place of: by that note itself
 * (not its value), so they come back with it, wherever its part goes and never for another take.
 */
private val covered = java.util.WeakHashMap<RhythmViewModel, java.util.IdentityHashMap<Note, List<Note>>>()

private fun RhythmViewModel.coveredBy(notes: List<Note>): List<Note> = covered[this]?.let { by -> notes.flatMap { by[it].orEmpty() } }.orEmpty()

/** C18-remix-42: how many notes of the take are on their tracks (two put on the same place are one there). */
private fun RhythmViewModel.takeNoteCount(): Int = takeNotes.values.sumOf { l -> l.distinctBy { it.start to it.pitch }.size }

/** The notes of [where] (scene, track) in [p]; null when they are not there. */
private fun clipIn(p: Project?, where: Pair<Int, Int>): NoteClip? {
    if (p == null || where.first !in p.allScenes.indices || p.instrumentTracks.none { it.id == where.second }) return null
    return p.sceneView(where.first).track(where.second).notes
}

/** C18-remix-98: [after] ([before] with the take's notes edited) with the Sub and Basse 2 doubling a track of the take following it. */
private fun RhythmViewModel.linkedToo(before: Project, after: Project): Project =
    takeTracks().fold(after) { acc, id -> LinkedNotes.sync(before, acc, id) }

/** The tracks the take wrote in, or took notes out of. */
private fun RhythmViewModel.takeTracks(): Set<Int> = (takeNotes.keys + takeReplaced.keys).map { it.second }.toSet()

/** [keys] (scene, track) and, in the same scenes, the tracks that doubled theirs in [before]. */
private fun withFollowers(before: Project, keys: Set<Pair<Int, Int>>): Set<Pair<Int, Int>> =
    keys + keys.flatMap { (scene, id) -> LinkedNotes.followers(before, id).map { scene to it.id } }

/** The take's notes [transform]ed where they are (one undo step, [key] gathers the strengths). False: none of them is left. */
internal fun RhythmViewModel.editTakeNotes(key: String?, transform: (Note, Int) -> Note): Boolean {
    val p = project.value
    val updated = HashMap<Pair<Int, Int>, List<Note>>()
    val under = java.util.IdentityHashMap<Note, List<Note>>()
    session.edit(key) { q ->
        var out = q
        takeNotes.keys.forEach { where ->
            val (scene, id) = where
            if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
            out = inScene(out, scene) { r ->
                val t = r.track(id)
                val ticks = t.notes.ticks
                val mine = takeNotesIn(where, t.notes)
                val next = mine.toSortedMap().values.flatten().map { transform(it, ticks) }
                // The others, with those a note of the take had covered: they come back before it goes where it is asked.
                val rest = t.notes.notes.filterIndexed { i, _ -> i !in mine }
                    .let { left -> left + mine.values.flatMap { coveredBy(it) }.filter { it !in left } }
                val at = next.groupBy { it.start to it.pitch }
                rest.forEach { n -> at[n.start to n.pitch]?.first()?.let { by -> under[by] = under[by].orEmpty() + n } }
                updated[where] = next
                // The take's first: made one with another note, it is the take's.
                r.withTrack(t.copy(notes = t.notes.copy(notes = next + rest).sanitized()))
            }
        }
        linkedToo(q, out)
    }
    if (project.value !== p) {
        takeNotes = HashMap(updated)
        covered[this] = under
        // The notes' state the next edit is looked for from; the curves drawn since stay the user's.
        val end = takeEndProject ?: p
        takeEndProject = project.value.copy(automation = end.automation, song = end.song, acid = end.acid)
        pushTakeNotes(withFollowers(p, updated.keys))
    }
    return updated.values.any { it.isNotEmpty() }
}

/**
 * « Remettre en rythme »: the take's notes onto the sixteenths by [strength] (0.5, 0.75, 1),
 * from where they were played (nothing is lost: [takeAsPlayed] brings them back). One undo step.
 */
internal fun RhythmViewModel.takeInTimeBody(strength: Float) {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE && it.canPutInTime } ?: return
    if (takeOnFrozen()) return
    // C18-remix-66: every note of the take taken out since: nothing to put in time, its card goes.
    if (!editTakeNotes("take-in-time") { n, ticks -> n.inTime(NoteClip.TICKS_PER_STEP, strength, ticks) }) return keepNoteTake()
    _noteTake.value = ui.copy(strength = strength, tuned = true, notes = takeNoteCount())
}

/** N-23-1: a track of the take was frozen since: its notes stay as they are heard, and « Dégeler » is said. */
private fun RhythmViewModel.takeOnFrozen(): Boolean =
    takeNotes.any { (where, notes) -> notes.isNotEmpty() && refusedFrozen(where.second, tr("Piste gelée : « Dégeler » pour modifier ses notes.")) }

/** « Comme joué »: the take's notes back where they were played. One undo step. */
internal fun RhythmViewModel.takeAsPlayedBody() {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
    if (takeOnFrozen()) return
    editTakeNotes("take-in-time") { n, _ -> n.played?.let { at -> n.copy(start = at, played = null) } ?: n }
    _noteTake.value = ui.copy(strength = null, notes = takeNoteCount())
}

/**
 * « Refaire »: what the take wrote goes (one undo step) and a new take of the same kind starts
 * at once, with its count-in. « Enlever » for what « Garder ce que je viens de jouer » kept.
 */
internal fun RhythmViewModel.redoTakeBody() {
    val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
    // C18-remix-83: no new take can start now: the one there stays, and why is said.
    if (ui.source != com.pocketstudio.app.record.TakeSource.CAPTURE) {
        if (_recording.value || _audioRecording.value != null || performanceTaking) {
            _notice.value = tr("Arrête d'abord l'enregistrement pour refaire ta prise.")
            return
        }
        val into = if (hasTrack(takeTrack)) takeTrack else track
        if (ui.source == com.pocketstudio.app.record.TakeSource.KEYS && refusedFrozen(into, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    } else if (takeOnFrozen()) return  // N-23-1: « Enlever » would take the notes out from under the frozen sound
    removeTake()
    _noteTake.value = null
    // C18-remix-84: on the take's own track, even if another one was chosen since.
    if (ui.source == com.pocketstudio.app.record.TakeSource.KEYS && hasTrack(takeTrack)) selectTrack(takeTrack)
    if (ui.source != com.pocketstudio.app.record.TakeSource.CAPTURE) recordTake(ui.source, takeSpreads)
}

internal fun RhythmViewModel.removeTake() {
    val acidBefore = takeStartProject?.takeIf { _noteTake.value?.moves == true }
    val hits = takeHits.toList()
    val replaced = takeReplaced
    val replacedHits = takeReplacedHits
    val before = project.value
    val kept = _noteTake.value?.source == com.pocketstudio.app.record.TakeSource.CAPTURE
    session.edit { q ->
        var out = q
        (takeNotes.keys + replaced.keys).forEach { where ->
            val (scene, id) = where
            if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
            out = inScene(out, scene) { r ->
                val t = r.track(id)
                val mine = takeNotesIn(where, t.notes)
                // The take's notes go; the ones it had replaced come back.
                val left = t.notes.notes.filterIndexed { i, _ -> i !in mine }
                val back = (replaced[where].orEmpty() + coveredBy(takeNotes[where].orEmpty())).filter { it !in left }
                val clip = t.notes.copy(notes = left + back).sanitized()
                r.withTrack(t.copy(notes = if (kept) loopAsBefore(where, clip, r.stepsPerBar) else clip))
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
        if (acidBefore != null) out = out.copy(automation = withoutTakeMoves(out.automation, acidBefore.automation, (takeEndProject ?: q).automation), acid = out.acid.copy(sound = knobsAsBefore(out)))
        linkedToo(q, out.copy(song = partsAsBefore(out)))
    }
    if (project.value.song != before.song && !NativeEngine.isCapturing) playingPart()?.let { pushPart(project.value, it.scene, it) }
    val scenes = withFollowers(before, takeNotes.keys + replaced.keys)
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
    if (acidBefore != null) {
        pushAutomation()
        if (NativeEngine.isAvailable) project.value.acid.sound.values().let { now ->
            before.acid.sound.values().forEachIndexed { i, v -> if (now[i] != v) NativeEngine.setAcidParam(i, now[i]) }
        }
    }
}

/** C18-remix-104: the 303 of [p], its knobs turned by the take back as before it; one turned since stays. */
private fun RhythmViewModel.knobsAsBefore(p: Project): AcidSound {
    val start = takeStartProject?.acid?.sound?.values() ?: return p.acid.sound
    val end = takeEndProject?.acid?.sound?.values() ?: return p.acid.sound
    return p.acid.sound.values().foldIndexed(p.acid.sound) { i, sound, v -> if (v == end[i] && v != start[i]) sound.with(i, start[i]) else sound }
}

/**
 * S-61-2: the song of [p] where the parts play, for the take's tracks, what they played before it: a take of « Ma mélodie »
 * made in one part gives the others the notes they had to themselves. A part changed or moved since stays as it is.
 */
private fun RhythmViewModel.partsAsBefore(p: Project): List<SongPart> {
    val start = takeStartProject?.song ?: return p.song
    val end = takeEndProject?.song ?: return p.song
    if (start == end || listOf(start, end).any { s -> s.map { it.scene } != p.song.map { it.scene } }) return p.song
    val keys = takeTracks().map { SongPart.inst(it) }
    return p.song.mapIndexed { i, part ->
        keys.fold(part) { now, key ->
            val was = start[i].play[key]
            if (end[i].play[key] == was || now.play[key] != end[i].play[key]) now
            else now.copy(play = if (was == null) now.play - key else now.play + (key to was))
        }
    }
}

/**
 * C18-remix-49: [clip] without what « Garder ce que je viens de jouer » added in [where], its loop as long as before when
 * it is that which made it longer; not when the user changed its length since, nor wrote past its old end.
 */
private fun RhythmViewModel.loopAsBefore(where: Pair<Int, Int>, clip: NoteClip, stepsPerBar: Int): NoteClip {
    val start = clipIn(takeStartProject, where) ?: return clip
    val grown = _keptLoop.value ?: return clip
    if (clip.steps <= start.steps || barsOf(clip.steps, stepsPerBar) != grown.second) return clip
    val there = (start.notes + start.hidden).map { it.start to it.pitch }.toSet()
    if (clip.notes.any { it.start >= start.ticks && (it.start to it.pitch) !in there }) return clip
    return clip.withSteps(start.steps)
}

/** C18-remix-53: the curves [now] without what the take wrote between [start] and [end]: those drawn since stay. */
private fun withoutTakeMoves(now: List<AutomationLane>, start: List<AutomationLane>, end: List<AutomationLane>): List<AutomationLane> {
    if (now == end) return start
    return now.mapNotNull { lane ->
        val was = start.firstOrNull { it.target == lane.target }
        val wrote = end.firstOrNull { it.target == lane.target }
        when {
            wrote == null || wrote == was -> lane
            lane == wrote -> was
            else -> {
                val blank = was ?: AutomationLane(lane.target)
                // Point by point: one still as the take left it is as before the take.
                fun back(n: List<Float?>, s: List<Float?>, e: List<Float?>) =
                    List(maxOf(n.size, s.size)) { i -> if (n.getOrNull(i) == e.getOrNull(i)) s.getOrNull(i) else n.getOrNull(i) }
                val sameGrid = lane.songPerBeat == wrote.songPerBeat && (was == null || was.songPerBeat == lane.songPerBeat)
                val left = lane.copy(
                    values = back(lane.values, blank.values, wrote.values),
                    sceneValues = (lane.sceneValues.keys + blank.sceneValues.keys).associateWith { s ->
                        back(lane.sceneValues[s].orEmpty(), blank.sceneValues[s].orEmpty(), wrote.sceneValues[s].orEmpty())
                    }.filterValues { v -> v.any { it != null } },
                    songValues = if (sameGrid) back(lane.songValues, blank.songValues, wrote.songValues) else lane.songValues,
                ).sanitized()
                left.takeIf { was != null || (it.values + it.sceneValues.values.flatten() + it.songValues).any { v -> v != null } }
            }
        }
    }
}

/** Notes of tracks in scenes changed by a take to the engine, where it plays them now. */
internal fun RhythmViewModel.pushTakeNotes(keys: Collection<Pair<Int, Int>>) {
    // C18-remix-98: « Garder ce que je viens de jouer » pushes its notes before its card is there: the tracks doubling
    // theirs follow then, in the same undo step.
    val kept = takeStartProject?.takeIf { _noteTake.value == null }
    if (kept != null) {
        session.editQuietly { linkedToo(kept, it) }
        takeEndProject = project.value
    }
    val p = project.value
    (if (kept != null) withFollowers(kept, keys.toSet()) else keys).forEach { (scene, id) ->
        if (p.instrumentTracks.none { it.id == id } || scene !in p.allScenes.indices) return@forEach
        val clip = p.sceneView(scene).track(id).notes
        if (playsNow(LiveSlots.INST + id, scene)) pushNotesNow(clip, id)
        else {
            if (scene == p.scene) pushNotes(clip, id)
            // S-82-1: neither heard nor shown, the notes may still move the octave every part plays.
            followRoots(id)
        }
    }
}

/** A note written by the take recording now (see [recordNoteOff]), in the place of the [gone] ones: those of the take go with them. */
internal fun RhythmViewModel.noteTaken(scene: Int, id: Int, note: Note, gone: List<Note> = emptyList()) {
    if (_noteTake.value == null) return
    val key = scene to id
    takeNotes[key] = takeNotes[key].orEmpty().toMutableList().also { l -> gone.forEach { l.remove(it) } } + note
    takeCounted()
}

/** Round 3, n° 37: the take says what it has written so far (« Ta prise : 3 notes »), seen and heard while it records. */
internal fun RhythmViewModel.takeCounted() {
    val ui = _noteTake.value?.takeIf { it.running }
    _takeCanUndo.value = ui != null && takeGestures.isNotEmpty()
    ui ?: return
    _noteTake.value = ui.copy(notes = takeNoteCount(), hits = takeHitCount())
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
            // C18-remix-42: those of the take it had taken the place of count again.
            val own = g.gone.toMutableList().also { l -> g.replaced.forEach { l.remove(it) } }
            takeNotes[key] = takeNotes[key].orEmpty().toMutableList().also { it.remove(g.note) } + own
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
