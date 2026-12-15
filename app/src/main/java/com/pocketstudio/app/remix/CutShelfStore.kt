package com.pocketstudio.app.remix

import android.content.Context
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.CutShelfFile
import com.pocketstudio.model.ShelfEdit
import com.pocketstudio.model.ShelfHealth
import com.pocketstudio.model.ShelfHistory
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.ShelfWords
import com.pocketstudio.model.SongCuts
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
 * behind, on [io], whole each time (see [CutShelfFile]). The workshop's own acts (rename, colour, remove, copy) can
 * be undone and redone here, apart from the cut screen's undo.
 */
class CutShelfStore internal constructor(
    dir: File,
    private val io: Executor = Executor { it.run() },
    private val clock: () -> Long = System::currentTimeMillis,
    private val words: ShelfWords = WORDS,
) {
    private val file = CutShelfFile(dir)
    private val state = MutableStateFlow(file.load())
    private val history = ShelfHistory()

    val shelf: StateFlow<CutShelf> get() = state

    /** How the shelf came back from the phone: the workshop says so when a backup, or nothing, came back. */
    val health: ShelfHealth get() = file.health

    val canUndo: Boolean @Synchronized get() = history.canUndo
    val canRedo: Boolean @Synchronized get() = history.canRedo

    /** The cuts of song [setId] as the cut screen opens them, null when the shelf does not know the song. */
    fun cutsOf(setId: String): SongCuts? = state.value.cutsOf(setId)

    fun pieces(setId: String, stem: Int? = null): List<ShelfPiece> = state.value.pieces(setId, stem)

    /** The songs whose stems are never purged: they still have pieces. */
    fun songsWithPieces(): Set<String> = state.value.songsWithPieces()

    /** The cut screen saved [cuts]: the shelf follows, and gives them back with each piece's identity, name and colour. */
    @Synchronized
    fun sync(cuts: SongCuts, title: String, frames: Long): SongCuts {
        val next = state.value.record(cuts, title, frames, clock(), words)
        put(next)
        return cuts.setId?.let(next::cutsOf) ?: cuts
    }

    /** A project opens its song with the [cuts] it carries: what the shelf does not have yet comes in, once only. */
    @Synchronized
    fun adopt(cuts: SongCuts, title: String, frames: Long) {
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
        val before = state.value
        val next = before.duplicate(setId, id, clock())
        if (next === before) return null
        val known = before.song(setId)?.pieces.orEmpty().map { it.id }.toSet()
        val copy = next.song(setId)?.pieces.orEmpty().firstOrNull { it.id !in known } ?: return null
        history.push(ShelfEdit(setId, null, copy))
        put(next)
        return copy.id
    }

    /**
     * X5: the piece back in its song's cut as « Un bout », to move its bounds (false: no such piece). No step to
     * undo: the cut screen's own steps undo what the bars do next.
     */
    @Synchronized
    fun retouch(setId: String, id: String): Boolean {
        if (state.value.piece(setId, id) == null) return false
        put(state.value.retouch(setId, id))
        return true
    }

    /** The piece was sent (to a pad, to the song): the cut screen no longer moves or removes it. No step to undo. */
    @Synchronized
    fun free(setId: String, id: String) {
        put(state.value.free(setId, id))
    }

    /**
     * Remix audit 1215, W12: the song and its pieces leave the workshop. No undo (the workshop asked first): the
     * steps kept for the pieces of before are forgotten with them.
     */
    @Synchronized
    fun removeSong(setId: String): Boolean {
        val before = state.value
        val next = before.removeSong(setId)
        if (next === before) return false
        history.clear()
        put(next)
        return true
    }

    /** W9: the pieces [stem] from [start] to [end] of song [setId] were put at [use]. No step to undo (the project has it). */
    @Synchronized
    fun use(setId: String, stem: Int, start: Long, end: Long, use: com.pocketstudio.model.PieceUse) {
        put(state.value.used(setId, stem, start, end, use))
    }

    /** W8: [use] undone with the project's step. */
    @Synchronized
    fun unuse(setId: String, stem: Int, start: Long, end: Long, use: com.pocketstudio.model.PieceUse) {
        put(state.value.unused(setId, stem, start, end, use))
    }

    /** The song's pieces were thrown away in the workshop: its cut opens empty, the project's old cuts stay out. */
    fun gone(setId: String): Boolean = state.value.gone(setId)

    @Synchronized
    fun undo(): Boolean = history.undo(state.value)?.also(::put) != null

    /** Remix code 1215, R3: the act [undo] would take back, as an identity (null: none). */
    val lastEdit: ShelfEdit? @Synchronized get() = history.last

    /** R3: [edit] taken back only while it is still the last act (false: something else came since, nothing done). */
    @Synchronized
    fun undo(edit: ShelfEdit): Boolean = history.last === edit && undo()

    @Synchronized
    fun redo(): Boolean = history.redo(state.value)?.also(::put) != null

    private fun act(setId: String, id: String, change: (CutShelf) -> CutShelf): Boolean {
        val before = state.value
        val next = change(before)
        if (next === before) return false
        history.push(ShelfEdit(setId, before.piece(setId, id), next.piece(setId, id)))
        put(next)
        return true
    }

    private fun put(next: CutShelf) {
        if (next === state.value) return
        state.value = next
        // The latest state at the time of writing: a burst of changes ends on the last one.
        io.execute { file.save(state.value) }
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
