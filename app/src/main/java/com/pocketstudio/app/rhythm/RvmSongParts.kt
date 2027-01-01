package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.copySceneWithVoicesTo
import com.pocketstudio.model.duplicateSongPart
import com.pocketstudio.model.duplicateSongParts
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.insertSongPartLike
import com.pocketstudio.model.moveSongPart
import com.pocketstudio.model.partBars
import com.pocketstudio.model.partCutAt
import com.pocketstudio.model.partCutBars
import com.pocketstudio.model.partPieces
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.removeSongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.songEndPlace
import com.pocketstudio.model.songIndexAfterInsert
import com.pocketstudio.model.songIndexAfterMove
import com.pocketstudio.model.songIndexAfterRemoval
import com.pocketstudio.model.splitSongPart
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.withPartBars
import com.pocketstudio.model.withSongRepeats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.math.ceil

// Places of the song. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Scene [scene] added at the end of the song (before its « Fin », which stays last: tour 11, G4). V1-028: a voice
 * recorded over it is heard whole: the part comes with the passes the voice needs, unless the song has it whole
 * already. No song yet and another part asked for: the part shown, with its voice, stays first.
 */
internal fun RhythmViewModel.addSongPartBody(scene: Int) {
    val p = project.value
    val sungFirst = p.scene.takeIf { p.song.isEmpty() && it != scene && p.voicePasses(it) > 0 }
    val passes = p.newPartPasses(scene)
    if (sungFirst == null) insertSongPart(p.songEndPlace(), scene)
    else insertParts(p.songEndPlace()) { q, at ->
        val first = q.withPasses(at, sungFirst, q.voicePasses(sungFirst))
        first.withPasses(at + first.song.size - q.song.size, scene, passes)
    }
}

/** Passes of scene [scene] that let every voice recorded over it be heard whole (0: none, or all heard whole in the song already). */
private fun Project.voicePasses(scene: Int): Int {
    val steps = sceneSteps(scene).coerceAtLeast(1)
    return audioTracks.maxOfOrNull { t ->
        val clip = t.clip?.takeIf { it.once && !it.song && it.belongsTo(scene) } ?: return@maxOfOrNull 0
        val need = clip.start + clip.steps(tempoBpm) + clip.offsetMs / 1000.0 * tempoBpm / 15.0
        if (hearsWhole(t.id, need)) 0 else ceil(need / steps - 0.001).toInt().coerceAtLeast(1)
    } ?: 0
}

/**
 * Passes a new part on scene [scene] takes: those its voices need, else (V2-079) those that let the longest loop of its
 * own be heard once whole. A scene the song has already is set as its first part is ([withPasses]), not by its loops.
 */
private fun Project.newPartPasses(scene: Int): Int {
    val sung = voicePasses(scene)
    if (sung > 0 || song.any { it.scene == scene }) return sung
    val steps = sceneSteps(scene).coerceAtLeast(1)
    val loop = audioTracks.mapNotNull { t -> t.clip?.takeIf { !it.once && !it.song && it.scene == scene }?.loopSteps }.maxOrNull() ?: 0
    return if (loop <= steps) 0 else (loop + steps - 1) / steps
}

/** V2-079: scene [scene] at place [at], one part that lasts as long as what it loops or sings ([newPartPasses]). */
private fun Project.insertAsLongAsItsLoops(at: Int, scene: Int): Project =
    insertSongPart(at, scene).let { if (it.song == song) it else it.withPartBars(at, newPartPasses(scene).coerceAtLeast(1) * (sceneSteps(scene) / stepsPerBar).coerceAtLeast(1)) }

/** The song plays audio track [id] for [need] steps without a cut: in one part, or in parts that carry it on. */
private fun Project.hearsWhole(id: Int, need: Double): Boolean {
    var heard = 0
    return song.any { part ->
        val from = part.fromBars(SongPart.audio(id)) * stepsPerBar
        heard = if (!audioPlays(id, part) || (from > 0 && from != heard)) 0 else from + partSteps(part)
        heard >= need - 0.01
    }
}

/** Scene [scene] at place [at], played [asked] times (once at least; 0: as its first part in the song); past a part's longest, the next ones carry the voices on. V2-055: set as that first part whatever [asked], and never shorter than it. */
private fun Project.withPasses(at: Int, scene: Int, asked: Int): Project {
    // V2-055: a part the song has already comes back as its first one is set; its voice heard whole there needs no more than a pass.
    val like = song.indexOfFirst { it.scene == scene }
    val voices = audioTracks.filter { t -> t.clip?.let { it.once && !it.song && it.belongsTo(scene) } == true }.map { SongPart.audio(it.id) }.toSet()
    if (like >= 0 && asked == 0) return insertSongPartLike(at, like, length = voices.isEmpty())
    val bars = (sceneSteps(scene) / stepsPerBar).coerceAtLeast(1)
    val passes = if (like < 0) asked else maxOf(asked, (partCutBars(like) + bars - 1) / bars)
    // Beside a first one longer than sixteen passes: in one part, as that one is.
    val most = if (like >= 0 && partCutAt(like).maxOf { partBars(it) } > SongPart.MAX_REPEATS * bars) SongPart.MAX_BARS / bars else SongPart.MAX_REPEATS
    var p = this
    var done = 0
    while (done < passes.coerceAtLeast(1)) {
        val place = at + p.song.size - song.size
        // The voice cut or silent in the first one is heard whole here: only its own settings go.
        val next = if (like < 0) p.insertSongPart(place, scene)
        else p.insertSongPartLike(place, if (at <= like) like + place - at else like, length = false)
            .let { q -> if (q.song == p.song) q else q.copy(song = q.song.mapIndexed { i, part -> if (i == place) part.copy(muted = part.muted - voices, play = part.play - voices) else part }) }
        if (next.song == p.song) break  // the song is full
        val n = (passes - done).coerceIn(1, most.coerceAtLeast(1))
        p = next.withPartBars(place, n * bars)
        if (done > 0) {
            val carried = voices.associateWith { done * bars }
            p = p.copy(song = p.song.mapIndexed { i, part -> if (i == place) part.copy(from = part.from + carried) else part })
        }
        done += n
    }
    return p
}

/** V2-238: the name of the next empty part (« + Intro » in an empty song), for that part alone; none: a free one. */
internal object AskedPartName {
    private var next: String? = null

    fun ask(name: String) { next = name }

    fun take(): String? = next.also { next = null }
}

/**
 * Audit ultra round 1, n° 24 (seat B b: « seulement A », no way to a part B in the Mode simple): a new part at
 * place [at] of the song (null: at its end), on a scene of its own: a copy of the scene shown ([copy], the usual
 * way to a variation) or an empty one, which the screens then show to change it. One undo step.
 */
internal fun RhythmViewModel.newSongPartBody(copy: Boolean, at: Int?) {
    val asked = AskedPartName.take()
    if (heldByVoiceTake()) return
    val p = project.value
    if (p.song.size >= SongPart.MAX_PARTS) {
        _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
        return
    }
    // Relecture tour 1, M5: a copy too goes on a scene really free (no audio take, not in the song).
    val target = p.firstEmptyScene()
    if (target == null) {
        _notice.value = tr("Les %d parties sont déjà prises : vide-en une pour recommencer.", Scene.MAX)
        return
    }
    // Lot 6, U28 (seat F a #8): no song yet, the part shown loops alone: it becomes the song's first part, the new
    // one comes after it (B alone, then « + A » after it, was the song the other way round). An empty part stays out.
    // V2-014: every other part written comes along, in the parts' order (A was left out of « B, C »).
    // A part holding only a voice or a loop recorded is written too.
    val recorded = p.audioTracks.mapNotNull { t -> t.clip?.takeIf { !it.song }?.scene }.toSet()
    val written = if (p.song.isEmpty()) p.allScenes.indices.filter { !p.allScenes[it].isEmpty || it in recorded } else emptyList()
    val writtenSong = written.fold(p) { r, scene -> r.insertAsLongAsItsLoops(r.song.size, scene) }.song
    // Lot COQUILLE-5, DIALOG-35: an empty part gets a section name of its own (never a slot's old one, nor the
    // bare letter), so the part list and the timeline read « C · Pont » and not two « Refrain ».
    val name = if (copy) null else asked?.let { numberedName(it, written.map { s -> p.allScenes[s].label }) } ?: freshPartName(p, target)
    // V2-238: an intro asked for by its name opens the song it starts (a second one follows the first).
    val place = if (written.isNotEmpty()) (if (name == "Intro") 0 else writtenSong.size) else (at ?: p.songEndPlace()).coerceIn(0, p.song.size)
    val following = songPlaying()
    val newPart: (Int) -> Int? = { k -> songIndexAfterInsert(k, place) }
    // The new scene made (a copy, or an empty one) and placed in the song while it is the one shown (an empty scene
    // at the end that nothing uses yet is dropped by any other step), then the scene shown before.
    fun made(q: Project): Project = (if (copy) q.copySceneWithVoicesTo(target) else q)
        .let { r -> if (written.isNotEmpty()) r.copy(song = writtenSong) else r }
        .switchScene(target).insertAsLongAsItsLoops(place, target)
        .let { r -> if (name != null) r.renameScene(target, name) else r }
        .switchScene(q.scene)
    val songOn = !copy && songPlaying()
    if (!_transport.value.playing || !NativeEngine.isAvailable || songOn) {
        if (!_transport.value.playing || !NativeEngine.isAvailable) _sessionUi.value = SessionUi()
        session.edit { made(it).switchScene(target) }
        followExportPart(p.song, map = newPart)
        // DIALOG-35: the song plays on and the editor goes onto the new part at once (no wait for the next bar,
        // « ⟳ Partie » stays off): the screens stay on it until « Suivre » is on again.
        if (songOn && following) followSongEdit { i, explicit -> songIndexAfterInsert(i, place, explicit) }
        if (songOn && following && _followSong.value) {
            _followSong.value = false
            followOffForNewPart = true
        }
        openedToEdit = false
        followEditedScene(target)
        syncEngine()
        return
    }
    // Playing: the song plays on (a part placed before the one on now moves it on); the screens show the new part at the next bar.
    // The screens left on their part (« Suivre » off) show it now: in the same step, or the first ↶ would only leave it.
    val showNow = following && !_followSong.value
    session.edit { q -> made(q).let { if (showNow) it.switchScene(target) else it } }
    followExportPart(p.song, map = newPart)
    if (following) followSongEdit { i, explicit -> songIndexAfterInsert(i, place, explicit) }
    if (copy) { pushMixer(); pushAudio() }  // AIL-13: the copy's own voice track is there before its bar
    selectScene(target)
}

/** V2-238: [name], or « [name] 2 » and on when a part of the song is called so ([taken]). */
private fun numberedName(name: String, taken: List<String>): String =
    if (name !in taken) name else generateSequence(2) { it + 1 }.map { "$name $it" }.first { it !in taken }

/**
 * DIALOG-35: the name a new empty part [target] takes: the first usual section no other part is called yet
 * (« Couplet », « Refrain », « Pont »…), else the next « Couplet N ». Saved in French, shown translated.
 */
internal fun RhythmViewModel.freshPartName(p: Project, target: Int): String {
    val taken = p.allScenes.indices.filter { it != target }.mapTo(HashSet()) { p.allScenes[it].label }
    val usual = listOf("Couplet", "Refrain", "Pont", "Break", "Drop", "Montée", "Groove", "Pré-refrain", "Post-refrain", "Intro")
    return usual.firstOrNull { it !in taken } ?: generateSequence(2) { it + 1 }.map { "Couplet $it" }.first { it !in taken }
}

/** Scene [scene] at place [at] of the song (one undo step), played as its first part is (V2-055), once, or as often as its voice or its loop needs to be heard whole (V1-028, V2-079). */
internal fun RhythmViewModel.insertSongPartBody(at: Int, scene: Int) = insertParts(at) { p, place -> p.withPasses(place, scene, p.newPartPasses(scene)) }

/** V2-033: every piece of the part that piece [index] belongs to, put again after its last one (one undo step). */
internal fun RhythmViewModel.duplicateWholePartBody(index: Int) {
    val pieces = project.value.partPieces(index)
    if (!pieces.isEmpty()) insertParts(pieces.last + 1) { p, _ -> p.duplicateSongParts(pieces) }
}

/** The parts [insert] puts at place [at] of the song, in one undo step; the export and the play head follow. */
private fun RhythmViewModel.insertParts(at: Int, insert: (Project, Int) -> Project) {
    if (heldByVoiceTake()) return
    if (project.value.song.size >= SongPart.MAX_PARTS) {
        _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
        return
    }
    val place = at.coerceIn(0, project.value.song.size)
    val following = songPlaying()
    val before = project.value.song
    session.edit { insert(it, place) }
    if (project.value.song == before) return  // refused (a scene no longer there): nothing moved
    val added = project.value.song.size - before.size
    followExportPart(before) { k -> (1..added).fold(k) { i, _ -> songIndexAfterInsert(i, place) } }
    // Playing: the part on now keeps playing; one inserted right after it comes next.
    if (following) followSongEdit { i, explicit -> (1..added).fold(i) { k, _ -> songIndexAfterInsert(k, place, explicit) } }
}

internal fun RhythmViewModel.dismissDoneBody() {
    _done.value = null
}

/** Song part [index] played again right after itself (one undo step). */
internal fun RhythmViewModel.duplicateSongPartBody(index: Int) {
    if (index !in project.value.song.indices) return
    if (heldByVoiceTake()) return
    if (project.value.song.size >= SongPart.MAX_PARTS) {
        _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
        return
    }
    val following = songPlaying()
    val before = project.value.song
    session.edit { it.duplicateSongPart(index) }
    followExportPart(before) { k -> songIndexAfterInsert(k, index + 1) }
    if (following) followSongEdit { i, explicit -> songIndexAfterInsert(i, index + 1, explicit) }
}

/**
 * S-45-1: one touch of the finger, for the undo steps. A part laid in several pieces is moved, or renamed, piece by piece in
 * the same pass of the main thread: one ↶ undoes them all. The next touch comes in another pass, and has its own step.
 */
internal object OneTouch {
    private const val LONGEST_MS = 300L
    private var n = 0L
    private var on = false
    private var at = 0L
    private val done = HashSet<Any>()

    /** The number of the touch being answered; the same [piece] changed again is another touch. Main thread. */
    fun id(piece: Any? = null): Long {
        val now = android.os.SystemClock.uptimeMillis()
        if (!on || now - at !in 0..LONGEST_MS || piece in done) {
            n++
            at = now
            on = true
            done.clear()
            android.os.Handler(android.os.Looper.getMainLooper()).post { on = false }
        }
        if (piece != null) done += piece
        return n
    }
}

/** Song part [from] moved to place [to] (one undo step): up or down the song. */
internal fun RhythmViewModel.moveSongPartBody(from: Int, to: Int) {
    val song = project.value.song
    if (from !in song.indices || to !in song.indices || from == to) return
    if (heldByVoiceTake()) return
    val following = songPlaying()
    session.edit("part-move-${OneTouch.id()}") { it.moveSongPart(from, to) }
    followExportPart(song, moved = from) { k -> songIndexAfterMove(k, from, to) }
    if (following) followSongEdit { i, _ -> if (i < song.size) songIndexAfterMove(i, from, to) else i }
}

internal fun RhythmViewModel.removeSongPartBody(index: Int) {
    val before = project.value.song
    if (index !in before.indices) return
    if (heldByVoiceTake()) return
    val following = songPlaying()
    val title = project.value.sceneTitle(before[index].scene)
    // V1-108: the part shown is taken out: the one that takes its place shows (the one before it at the song's end).
    // What plays decides what shows: only stopped, or when the screens stay on a part while the song plays.
    val stopped = !_transport.value.playing
    // Its brick still plays elsewhere in the song: it stays shown.
    val next = before.filterIndexed { k, _ -> k != index }.takeIf { left -> left.none { it.scene == before[index].scene } }
        ?.let { left -> left.getOrNull(index) ?: left.lastOrNull() }?.scene
        ?.takeIf { before[index].scene == project.value.scene && it != project.value.scene && (stopped || (following && !_followSong.value)) }
    session.edit { p -> p.removeSongPart(index).let { if (next != null) it.switchScene(next) else it } }
    if (next != null && stopped) {
        _sessionUi.value = SessionUi()
        syncEngine()
    }
    if (!_take.value.running) saidDone(tr("Partie retirée : %s", title))
    // R56: the part chosen for « Exporter » keeps being the same part (the whole song when it is the one removed).
    followExportPart(before) { k -> when { k == index -> null; k > index -> k - 1; else -> k } }
    // Report 0.22.1-6: a part gone with no trace of why. Every removal is written.
    AppLog.add("Partie ${index + 1} retirée (${before.size} parties → ${project.value.song.size})")
    if (!following) return
    // Playing the song: what plays now finishes, then the song goes on in its new order.
    val ui = _sessionUi.value
    val song = project.value.song
    if (song.isEmpty()) {
        endSongFollow()
        return
    }
    val removedNow = ui.removed == null && index == ui.songIndex
    val queued = when {
        ui.queued >= 0 -> if (ui.queued > index) ui.queued - 1 else ui.queued
        removedNow -> index  // the part that followed it (now at its place) comes next
        else -> -1
    }
    val removed = ui.removed ?: before[index].takeIf { removedNow }
    if (removedNow) removedFrom = before to index
    val playing = songIndexAfterRemoval(ui.songIndex, index, song.size)
    _sessionUi.value = ui.copy(songIndex = playing, removed = removed, queued = queued)
    sendSongPlaces()
}

/** What follows the part (song curves, song clips) moves with its new end, in the same undo step. */
internal fun RhythmViewModel.setSongRepeatsBody(index: Int, repeats: Int) {
    if (heldByVoiceTake()) return
    session.edit("song-$index") { p -> p.withSongRepeats(index, repeats) }
    // The part playing now: its end moves (a swap armed for a bar already gone waits for the next bar).
    // C18-rythme-250: any part: what follows it moves.
    if (songPlaying()) sendSongPlaces()
}

/**
 * The timeline's « Couper ici »: song part [index] cut in two at [atBar] bars from its start
 * (see [splitSongPart]; one undo step). The song plays the same; playing it, the part on now
 * and the one chosen to come next keep their place.
 */
internal fun RhythmViewModel.splitSongPartBody(index: Int, atBar: Int) {
    val was = project.value
    val before = was.song
    if (index !in before.indices) return
    if (before.size >= SongPart.MAX_PARTS) {
        _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
        return
    }
    val following = songPlaying()
    session.edit { it.splitSongPart(index, atBar) }
    if (project.value.song == before) return
    // The part chosen for « Exporter » cut in two: the whole song (it no longer is one part).
    followExportPart(before, places = { k -> if (k == index) listOf(k, k + 1) else null }) { k -> when { k == index -> null; k > index -> k + 1; else -> k } }
    if (!following) return
    // The part on now cut behind the playhead: its second half plays, the next part comes at its end.
    val ui = _sessionUi.value
    val at = stepsIntoPart()
    val half = if (ui.removed == null && ui.songIndex == index) songPlaceAcross(was, project.value, index, at) else null
    if (half != null) {
        if (partLoopRow == index) partLoopRow = half.first
        partOffset += half.second - at
    }
    followSongEdit(now = half?.first) { i, _ -> if (i > index) i + 1 else i }
}

/**
 * The timeline's « Ouvrir dans … »: shows scene [index] to edit it. The song playing goes on
 * (its edits wait for that scene's turn, as when staying on a scene) and the screens stay on that part until
 * another one is chosen or « Suivre » is on again (V2-032; stopped, they follow the next ▶); else as [selectScene].
 */
internal fun RhythmViewModel.showSceneToEditBody(index: Int) {
    if (index !in project.value.allScenes.indices) return
    if (songPlaying()) {
        if (index != project.value.scene) session.editQuietly { it.switchScene(index) }
        if (_followSong.value) {
            _followSong.value = false
            followOffForNewPart = true
        }
        // Not when « Suivre » was put off by hand.
        openedToEdit = followOffForNewPart
        return
    }
    selectScene(index)
}

/** True while the song plays in the engine (song mode). */
internal fun RhythmViewModel.songPlaying(): Boolean =
    NativeEngine.isAvailable && _transport.value.playing && _sessionUi.value.songIndex >= 0 && project.value.song.isNotEmpty()
