package com.pocketstudio.app.remix

import android.content.Context
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.CutShelfFile
import com.pocketstudio.model.SaveRefusal
import com.pocketstudio.model.ShelfEdit
import com.pocketstudio.model.ShelfHealth
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.ShelfWords
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.separation.Demucs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * The workshop's shelf on the phone (lot ATELIER-RANGEMENT): the pieces of every song, kept in [dir] outside any
 * project, so a new project still finds them. The state in memory ([shelf]) changes at once; the file is written
 * behind, on [io], whole each time (see [CutShelfFile]). No undo history of its own (one undo path, the project's):
 * only the piece removed last can be put back, by the workshop's « Annuler » ([lastRemoved], [putBack]).
 */
class CutShelfStore internal constructor(
    private val dir: File,
    private val io: Executor = Executor { it.run() },
    private val clock: () -> Long = System::currentTimeMillis,
    private val words: ShelfWords = WORDS,
) {
    private val file = CutShelfFile(dir)
    /**
     * Lot CODE-REMIX (v36), D5: the shelf was read from the phone while the store was made, on the thread that asked
     * for it (the screen's, when the Remix opened). It starts empty and is read behind, on [io] ([ensureLoaded]); any
     * change, and any question about a song, reads it first if it is not read yet, so nothing kept is ever lost or
     * written over with an empty shelf.
     */
    private val state = MutableStateFlow(CutShelf())
    private val readFlow = MutableStateFlow<ShelfHealth?>(null)
    @Volatile private var loaded = false

    /** V1-035: the pieces earlier versions left, each as it was then ([asLeft]); before the read below, which sets it. */
    @Volatile private var leftBefore = emptySet<String>()

    init {
        io.execute { ensureLoaded() }
    }

    /**
     * V1-035: noted once, beside the shelf, the first time a version that puts them away reads it; the pieces themselves
     * are never touched. Not written (the phone is full): noted at a next start.
     */
    private fun olderMark(read: CutShelf): Set<String> {
        val mark = File(dir, OLDER_MARK)
        runCatching { mark.readLines() }.getOrNull()?.let { return it.toSet() }
        val left = read.songs.flatMap { it.pieces }.mapTo(LinkedHashSet(), ::asLeft)
        runCatching { dir.mkdirs(); mark.writeText(left.joinToString("\n")) }
        return left
    }

    /** What the user can change of [p], on one line: named, coloured or moved since, it is no longer the same. */
    private fun asLeft(p: ShelfPiece): String = "${p.id} ${p.start} ${p.end} ${p.loop} ${p.color} ${p.name.replace(Regex("\\R"), " ")}"

    /** V1-035: [p] was left by an earlier version, serves nowhere and was not touched since: the workshop puts it under the others. */
    fun older(p: ShelfPiece): Boolean = p.uses.isEmpty() && !p.free && asLeft(p) in leftBefore

    /** The shelf read from the phone, once (the first caller reads it; the others wait for that read). */
    @Synchronized
    private fun ensureLoaded() {
        if (loaded) return
        val read = file.load()
        // Taken back from its backup, the shelf shows everything it saved: nothing is put away this time.
        val left = olderMark(read)
        leftBefore = if (file.health == ShelfHealth.Sound) left else emptySet()
        state.value = read
        loaded = true
        readFlow.value = file.health
    }
    /**
     * Remix code 1215, red of packet 24 (ArchitectureRulesTest#oneUndoPath): the workshop keeps no undo history of its
     * own (the project's is the only one). What it keeps is the piece just deleted, for the banner's « Annuler »:
     * [putBack] brings that one back until another piece is deleted, renamed, recoloured or duplicated, or a song taken
     * out of the workshop (a send, a sync or a retouch since leaves the offer standing).
     */
    private var removed: ShelfEdit? = null

    val shelf: StateFlow<CutShelf> get() = state

    /**
     * Lot REMIX-BANC-V36 (rest of CODE-REMIX): how the shelf came back, null until the read behind has finished. The
     * workshop and the cut screen wait on it instead of asking [health] or [cutsOf], which read the phone on the
     * screen's thread when the read behind had not finished.
     */
    val read: StateFlow<ShelfHealth?> get() = readFlow

    /** How the shelf came back from the phone: the workshop says so when a backup, or nothing, came back. */
    val health: ShelfHealth get() { ensureLoaded(); return file.health }

    /** The cuts of song [setId] as the cut screen opens them, null when the shelf does not know the song. */
    fun cutsOf(setId: String): SongCuts? { ensureLoaded(); return state.value.cutsOf(setId) }

    fun pieces(setId: String, stem: Int? = null): List<ShelfPiece> { ensureLoaded(); return state.value.pieces(setId, stem) }

    /** The songs whose stems are never purged: they still have pieces. */
    fun songsWithPieces(): Set<String> { ensureLoaded(); return state.value.songsWithPieces() }

    /** The cut screen saved [cuts]: the shelf follows, and gives them back with each piece's identity, name and colour. */
    @Synchronized
    fun sync(cuts: SongCuts, title: String, frames: Long): SongCuts {
        ensureLoaded()
        var next = state.value.record(cuts, title, frames, clock(), words)
        early?.takeIf { it.setId == cuts.setId }?.let { e ->
            val served = next.used(e.setId, e.stem, e.start, e.end, e.use)
            if (served !== next || next.pieces(e.setId, e.stem).any { it.start == e.start && it.end == e.end }) early = null
            next = served
        }
        put(next)
        return cuts.setId?.let(next::cutsOf) ?: cuts
    }

    /** A project opens its song with the [cuts] it carries: what the shelf does not have yet comes in, once only. */
    @Synchronized
    fun adopt(cuts: SongCuts, title: String, frames: Long) {
        ensureLoaded()
        put(state.value.adopt(cuts, title, frames, clock(), words))
    }

    @Synchronized
    fun rename(setId: String, id: String, name: String): Boolean = act(setId, id) { it.rename(setId, id, name, words) }

    @Synchronized
    fun recolor(setId: String, id: String, color: Int): Boolean = act(setId, id) { it.recolor(setId, id, color) }

    @Synchronized
    fun remove(setId: String, id: String): Boolean = act(setId, id) { it.remove(setId, id) }

    /** A copy of the piece, free: the id of the copy, null when there is nothing to copy. */
    @Synchronized
    fun duplicate(setId: String, id: String): String? {
        ensureLoaded()
        val before = state.value
        val next = before.duplicate(setId, id, clock())
        if (next === before) return null
        val known = before.song(setId)?.pieces.orEmpty().map { it.id }.toSet()
        val copy = next.song(setId)?.pieces.orEmpty().firstOrNull { it.id !in known } ?: return null
        removed = null
        put(next)
        return copy.id
    }

    /**
     * X5: the piece back in its song's cut as « Un bout », to move its bounds (false: no such piece). No step to
     * undo: the cut screen's own steps undo what the bars do next.
     */
    @Synchronized
    fun retouch(setId: String, id: String): Boolean {
        ensureLoaded()
        if (state.value.piece(setId, id) == null) return false
        put(state.value.retouch(setId, id))
        return true
    }

    /** The piece was sent (to a pad, to the song): the cut screen no longer moves or removes it. No step to undo. */
    @Synchronized
    fun free(setId: String, id: String) {
        ensureLoaded()
        put(state.value.free(setId, id))
    }

    /** Lot REP-T17-REMIX, COUPE-DOUBLE: the pieces let go because their send arrived ([letGo]), by identity. */
    private val released = HashSet<String>()

    /** [free], for a piece whose send arrived: if that send is undone, [unuse] gives the piece back to the cut screen. */
    @Synchronized
    fun letGo(setId: String, id: String) {
        free(setId, id)
        released += id
    }

    /**
     * COUPE-DOUBLE: the free piece [id], which nothing uses, is « Un bout » of its track again. The caller's [sync]
     * comes right after and puts it on the board (a piece the track holds meanwhile goes, as with any undo).
     */
    @Synchronized
    fun takeBack(setId: String, id: String) {
        ensureLoaded()
        val song = state.value.song(setId) ?: return
        if (song.pieces.none { it.id == id && it.free && it.uses.isEmpty() }) return
        val back = song.copy(pieces = song.pieces.map { if (it.id == id) it.copy(free = false, span = true) else it })
        put(state.value.copy(songs = state.value.songs.map { if (it.setId == setId) back else it }))
    }

    /** COUPE-ENVOI: a use said before its piece is in the workshop (the send lands first): the next [sync] gives it. */
    private class EarlyUse(val setId: String, val stem: Int, val start: Long, val end: Long, val use: com.pocketstudio.model.PieceUse)

    private var early: EarlyUse? = null

    /** COUPE-ENVOI: the passage sent from a track that does not have it as a piece yet (it will, once landed). */
    @Volatile
    var expected: StemSelection? = null

    /** The title and the length of the song of [expected]: the workshop may not know that song yet. */
    private var expectedTitle = ""
    private var expectedFrames = 0L

    /** COUPE-ENVOI: [sel] (null: nothing) leaves the cut screen of a song named [title], [frames] long. */
    @Synchronized
    fun expect(sel: StemSelection?, title: String, frames: Long) {
        expected = sel
        expectedTitle = title
        expectedFrames = frames
    }

    /**
     * COUPE-ENVOI: [sel] landed. When it is the passage [expected], it is a piece of the workshop from now on, free, even
     * if the cut screen was left while the sound was on its way; a cut screen still there finds it and makes no second
     * one. A song removed from the workshop meanwhile stays out of it.
     */
    @Synchronized
    fun land(sel: StemSelection) {
        ensureLoaded()
        if (sel != expected) return
        expected = null
        val before = state.value
        if (before.gone(sel.setId)) return
        val known = before.song(sel.setId)?.pieces.orEmpty().map { it.id }.toSet()
        val cut = StemCuts(sel.stem, emptyList(), span = CutPiece(sel.startFrame, sel.endFrame))
        // Brought in as a project of before brings its pieces, without its « once only »: the same passage may be sent again.
        val next = before.copy(migrated = emptyList())
            .adopt(SongCuts(sel.setId, listOf(cut)), expectedTitle, expectedFrames, clock(), words)
            .copy(migrated = before.migrated)
        val made = next.song(sel.setId)?.pieces.orEmpty().firstOrNull { it.id !in known } ?: return
        put(next.free(sel.setId, made.id))
        released += made.id
    }

    /**
     * Remix audit 1215, W12: the song and its pieces leave the workshop. No undo (the workshop asked first): the
     * steps kept for the pieces of before are forgotten with them.
     */
    @Synchronized
    fun removeSong(setId: String): Boolean {
        ensureLoaded()
        val before = state.value
        val next = before.removeSong(setId)
        if (next === before) return false
        removed = null
        put(next)
        return true
    }

    /** W9: the pieces [stem] from [start] to [end] of song [setId] were put at [use]. No step to undo (the project has it). */
    @Synchronized
    fun use(setId: String, stem: Int, start: Long, end: Long, use: com.pocketstudio.model.PieceUse) {
        ensureLoaded()
        val known = state.value.pieces(setId, stem).any { it.start == start && it.end == end }
        early = if (known) null else EarlyUse(setId, stem, start, end, use)
        put(state.value.used(setId, stem, start, end, use))
    }

    /**
     * W8: [use] undone with the project's step. COUPE-DOUBLE: the piece that send had let go is « Un bout » of its track
     * again when nothing else uses it and the bars have not moved since; moving them then moves it, not a second one.
     */
    @Synchronized
    fun unuse(setId: String, stem: Int, start: Long, end: Long, use: com.pocketstudio.model.PieceUse) {
        ensureLoaded()
        early = null
        val next = state.value.unused(setId, stem, start, end, use)
        val held = next.cutsOf(setId)?.of(stem)?.span
        val back = next.pieces(setId, stem).firstOrNull { it.start == start && it.end == end && it.free && it.uses.isEmpty() && it.id in released }
            ?.takeIf { held != null && held.id.isEmpty() && held.start == start && held.end == end }
        back?.let { released -= it.id }
        put(if (back == null) next else next.retouch(setId, back.id))
    }

    /** The song's pieces were thrown away in the workshop: its cut opens empty, the project's old cuts stay out. */
    fun gone(setId: String): Boolean { ensureLoaded(); return state.value.gone(setId) }

    /** R3: the piece deletion « Annuler » can still bring back, as an identity (null: none, or something changed since). */
    val lastRemoved: ShelfEdit? @Synchronized get() = removed

    /**
     * R3: the piece deleted by [edit] back at its place in the song (else as a free piece), only while it is still
     * [lastRemoved] (false: something else came since, nothing done).
     */
    @Synchronized
    fun putBack(edit: ShelfEdit): Boolean {
        ensureLoaded()
        val piece = edit.before
        if (removed !== edit || piece == null) return false
        removed = null
        put(state.value.restore(edit.setId, piece))
        return true
    }

    private fun act(setId: String, id: String, change: (CutShelf) -> CutShelf): Boolean {
        ensureLoaded()
        val before = state.value
        val next = change(before)
        if (next === before) return false
        val after = next.piece(setId, id)
        removed = if (after == null) ShelfEdit(setId, before.piece(setId, id), null) else null
        put(next)
        return true
    }

    private fun put(next: CutShelf) {
        if (next === state.value) return
        state.value = next
        // The latest state at the time of writing: a burst of changes ends on the last one.
        io.execute(::write)
    }

    /** C18-remix-25: the pieces in memory are not on the phone, and [why]; [again]: « Réessayer » was no better. */
    data class Unsaved(val why: SaveRefusal, val again: Boolean = false)

    private val unsavedFlow = MutableStateFlow<Unsaved?>(null)

    /** Not null while the last change could not be written. Apart from [health]: the clean-up of old songs goes on. */
    val unsaved: StateFlow<Unsaved?> get() = unsavedFlow

    /** Told on the writing thread at each change that could not be kept (the cut screen says it at once). « Réessayer » answers by itself. */
    @Volatile
    var onUnsaved: ((SaveRefusal) -> Unit)? = null

    /** « Réessayer »: the pieces in memory written again. */
    fun saveAgain() = io.execute { write(asked = true) }

    private fun write() = write(asked = false)

    private fun write(asked: Boolean) {
        val before = unsavedFlow.value
        if (file.save(state.value)) {
            unsavedFlow.value = null
            return
        }
        val why = file.refusal ?: SaveRefusal.Refused
        unsavedFlow.value = Unsaved(why, again = asked || before?.again == true)
        if (!asked) onUnsaved?.invoke(why)
    }

    companion object {
        /** The words of an automatic name, in the language of the moment: « Voix · Phrase 2 », « Voix · Coup 3 », « Batterie · Bout 1 ». */
        val WORDS = ShelfWords(
            stem = { StemStore.label(Demucs.STEMS.getOrElse(it) { "" }) },
            kind = { kind, n ->
                when (kind) {
                    AutoCut.Phrases.name -> tr("Phrase %d", n)
                    AutoCut.Attacks.name -> tr("Coup %d", n)
                    else -> tr("Bout %d", n)
                }
            },
        )

        private const val FOLDER = "atelier"

        /** V1-035: beside the shelf's own files: the pieces earlier versions left ([olderMark]). */
        private const val OLDER_MARK = "older-pieces"
        private var shared: CutShelfStore? = null
        private var sharedDir: File? = null
        private var writer: ExecutorService? = null

        /** The phone's shelf: one for the whole app, read once, written behind on a thread of its own. */
        @Synchronized
        fun of(context: Context): CutShelfStore {
            val dir = File(context.applicationContext.filesDir, FOLDER)
            shared?.takeIf { sharedDir == dir }?.let { return it }
            forget()
            val thread = Executors.newSingleThreadExecutor { Thread(it, "cut-shelf").apply { isDaemon = true } }
            return CutShelfStore(dir, thread).also {
                shared = it
                sharedDir = dir
                writer = thread
            }
        }

        /** Tests: the shared shelf forgotten, once what it had to write is written. */
        @Synchronized
        internal fun forget() {
            writer?.let {
                it.shutdown()
                runCatching { it.awaitTermination(5, TimeUnit.SECONDS) }
            }
            writer = null
            shared = null
            sharedDir = null
        }
    }
}
