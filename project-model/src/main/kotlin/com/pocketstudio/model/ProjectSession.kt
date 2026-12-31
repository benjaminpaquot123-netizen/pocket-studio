package com.pocketstudio.model

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The open project: edits, undo/redo and autosave.
 *
 * Every edit schedules a save [autosaveDelayMs] later (successive edits push it back), so a
 * slider drag writes once, not sixty times a second; but never more than [maxSaveDelayMs] after
 * the first change still waiting, so minutes of non-stop recording (pads, keys) are on disk as
 * they go. [flush] forces the pending save, e.g. when the app goes to the background.
 */
class ProjectSession(
    val id: String,
    initial: Project,
    private val store: ProjectStore,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    private val autosaveDelayMs: Long = 400,
    private val maxSaveDelayMs: Long = 2500,
    private val clock: () -> Long = System::currentTimeMillis,
    /** False: nothing is ever written (no project open, lot 1: the blank stand-in of the empty state). */
    private val persist: Boolean = true,
) {
    private val history = History(initial.sanitized())
    private val _project = MutableStateFlow(history.current)
    val project: StateFlow<Project> = _project.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _lastSaveError = MutableStateFlow<Throwable?>(null)
    val lastSaveError: StateFlow<Throwable?> = _lastSaveError.asStateFlow()

    /**
     * Held while the project is read, changed and published: a change made on a worker (the cut screen's first cuts) and
     * one made by a finger at the same moment each keep the other (REP-ETAGE-1, point 4: the second one written put back
     * the project it had read before, and the piece just sent to a live pad was gone without a word). Taken again by the
     * same thread freely (a change made inside another); never held while something is waited for, nor by the audio thread.
     */
    private val changing = Any()

    private val saveLock = Mutex()
    private var pendingSave: Job? = null
    private var dirty = false
        set(value) {
            field = value
            _unsaved.value = value
        }
    /** [clock] when the oldest change not yet on disk was made (see [maxSaveDelayMs]). */
    private var dirtySince = 0L

    private val _unsaved = MutableStateFlow(false)
    /** True while changes wait to be written (the autosave delay, or a save that failed). */
    val unsaved: StateFlow<Boolean> = _unsaved.asStateFlow()

    /**
     * Everything is on disk: nothing waits ([unsaved]) and no save is being written (during one,
     * its changes are no longer [unsaved] but not on disk yet: a screen closing then still
     * [flush]es, which waits for it).
     */
    val settled: Boolean get() = !_unsaved.value && !saveLock.isLocked && !viewPending

    /** A change of what is shown alone ([showQuietly]) not on disk yet: the next save or [flush] writes it. */
    @Volatile private var viewPending = false

    /** The file as it was when the project opened is kept once, before this session's first save. */
    private var openingKept = false

    /**
     * Applies [transform] to the project. Same [coalesceKey] in a quick burst = one undo step.
     * [tag]: what the step was, returned by [undo] and [redo] when they go through it.
     */
    fun edit(coalesceKey: String? = null, tag: Any? = null, transform: (Project) -> Project) {
        beforeChange?.invoke()
        synchronized(changing) {
            val next = apply(transform)
            if (history.push(next, coalesceKey, clock(), tag)) publish()
        }
    }

    /** Like [edit] but not undoable: for changes the app makes on its own, like following the song. */
    fun editQuietly(transform: (Project) -> Project) {
        synchronized(changing) {
            val next = apply(transform)
            if (next == history.current) return
            history.replace(next)
            publish()
        }
    }

    /**
     * Like [editQuietly], and in every undo and redo step too (relecture tour 1, M3: Pad Live's
     * page filled on its own came off with an « Annuler » of an older step). [transform] leaves a
     * step it does not apply to as it is (the page there already has sounds).
     */
    fun editEverywhere(transform: (Project) -> Project) {
        synchronized(changing) {
            val before = history.current
            history.rebase { clean(transform(it)) }
            if (history.current == before) return
            publish()
        }
    }

    /**
     * Like [editQuietly], for a change of what is shown alone (the part the screens follow while
     * the song plays): not written on its own (audit 16: a whole save each time a part came
     * round); the next save, or [flush] (the app in the background), takes it with it.
     */
    fun showQuietly(transform: (Project) -> Project) {
        synchronized(changing) {
            val next = apply(transform)
            if (next == history.current) return
            history.replace(next)
            _project.value = history.current
            viewPending = true
        }
    }

    /**
     * What a save writes in place of the project (null: the project itself): a trial heard but not
     * chosen yet (the chords tried before « Appliquer ») never reaches the disk on its own. Read on
     * the session's scope, like the edits.
     */
    @Volatile var saveAs: ((Project) -> Project)? = null

    /**
     * Called before each undoable change, undo and redo (not the quiet ones): something only shown
     * (« Montre-moi »'s frames, through [showQuietly]) is taken away first, so that the change
     * applies to the project itself (Audit stage 2: an undo or a touch during « Montre-moi » was
     * made on the demonstration, then overwritten by it, and « Rétablir » brought it back as real).
     */
    var beforeChange: (() -> Unit)? = null

    /** How many undo steps there are (to note when a live recording starts). */
    val undoDepth: Int get() = synchronized(changing) { history.undoDepth }

    /** Remix code 1215, R2: the step [undo] would take back, as an identity ([History.top]). */
    val undoTop: Any? get() = synchronized(changing) { history.top }

    /**
     * Turns the quiet edits made since [before] into one undo step (end of a live recording);
     * [depth]: [undoDepth] when it started, so edits made during it fold into the same step.
     */
    fun commitQuietEdits(before: Project, depth: Int = undoDepth) {
        val from = before.sanitized()
        synchronized(changing) {
            history.commitFrom(from, depth)
            publish()
        }
    }

    /**
     * [transform] on the current project, cleaned; a scene that now lasts longer or shorter (or
     * another time signature) moves what the song places after it (see [followPartLengths]).
     */
    private fun apply(transform: (Project) -> Project): Project {
        val before = history.current
        val next = clean(transform(before))
        val followed = next.followPartLengths(before)
        return if (followed === next) next else clean(followed)
    }

    /**
     * [p] sanitized; when that changes nothing, [p] itself, which shares all it did not change with
     * the previous step (sanitized() rebuilds everything: each undo step would hold a whole copy).
     */
    private fun clean(p: Project): Project {
        val s = p.sanitized()
        return if (s == p) p else s
    }

    /** Goes one step back; returns that step's tag (see [edit]), null when untagged or none. */
    fun undo(): Any? {
        beforeChange?.invoke()
        synchronized(changing) {
            if (history.undo() == null) return null
            publish()
            return history.lastTag
        }
    }

    /** Goes one step forward again; returns that step's tag, null when untagged or none. */
    fun redo(): Any? {
        beforeChange?.invoke()
        synchronized(changing) {
            if (history.redo() == null) return null
            publish()
            return history.lastTag
        }
    }

    /** Writes any pending change now; false when the save failed (the change is still waiting). */
    suspend fun flush(): Boolean {
        pendingSave?.cancel()
        synchronized(changing) {
            if (viewPending && !dirty) {
                dirtySince = clock()
                dirty = true
            }
        }
        return saveNow()
    }

    /** Under [changing]. */
    private fun publish() {
        _project.value = history.current
        _canUndo.value = history.canUndo
        _canRedo.value = history.canRedo
        val now = clock()
        if (!dirty) dirtySince = now
        dirty = true
        // Pushed back by each edit, but not past the deadline of the oldest unsaved change.
        val wait = autosaveDelayMs.coerceAtMost((dirtySince + maxSaveDelayMs - now).coerceAtLeast(0))
        pendingSave?.cancel()
        pendingSave = scope.launch {
            delay(wait)
            // Only the wait is pushed back: a save under way finishes (the next edit cancelling it
            // each time would keep a non-stop recording off the disk).
            withContext(NonCancellable) { saveNow() }
        }
    }

    /** True when everything up to now is on disk. */
    private suspend fun saveNow(): Boolean = saveLock.withLock {
        // The project taken and « nothing waits any more » said in one go: a change made in between was never written.
        val snapshot = synchronized(changing) {
            if (!dirty) return@withLock true
            val taken = if (persist) history.current.let { p -> saveAs?.invoke(p) ?: p } else null
            dirty = false
            viewPending = false
            taken ?: return@withLock true
        }
        try {
            withContext(io) {
                if (!openingKept) {
                    store.keepOpening(id)
                    openingKept = true
                }
                store.save(id, snapshot)
            }
            _lastSaveError.value = null
            true
        } catch (e: CancellationException) {
            synchronized(changing) { dirty = true }  // superseded by a newer save (flush): not an error
            throw e
        } catch (e: Exception) {
            synchronized(changing) {
                dirty = true
                dirtySince = clock()  // a full phone: try again later, not at every gesture
            }
            _lastSaveError.value = e
            false
        }
    }
}
