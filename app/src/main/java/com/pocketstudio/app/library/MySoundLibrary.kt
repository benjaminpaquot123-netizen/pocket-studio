package com.pocketstudio.app.library

import android.content.Context
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * « Ma bibliothèque de sons » (owner, 2026-10-29): the sounds the user kept, for every project, in
 * `files/mysounds/` ([MySoundStore]). A sound used in a project is copied into it like a pack's
 * sound (a project never depends on the library: deleting one never breaks the other, and a .zip
 * carries the copy). Every call reads or writes off the main thread; [sounds] follows the disk.
 */
object MySoundLibrary {
    private val _sounds = MutableStateFlow<List<MySound>>(emptyList())
    val sounds: StateFlow<List<MySound>> = _sounds.asStateFlow()

    /** What went wrong with the user's own sounds and is not visible in the list itself. */
    enum class Trouble { NOT_WRITTEN, LIST_DAMAGED, SOUNDS_UNLISTED }

    private val _trouble = MutableStateFlow<Trouble?>(null)
    /** Said by the library until it is left ([troubleRead]); null: nothing to say. */
    val trouble: StateFlow<Trouble?> = _trouble.asStateFlow()

    /** The words last read on the screen ([seen]). */
    @Volatile
    internal var shown: Trouble? = null

    private val _open = MutableStateFlow(0)
    /** How many library screens are on now: with none, a change that could not be kept is said by the app itself (N-06-1). */
    internal val open: StateFlow<Int> = _open.asStateFlow()

    internal fun screenOn(on: Boolean) = _open.update { (it + if (on) 1 else -1).coerceAtLeast(0) }

    /**
     * S-n3-4: [t] was on the screen long enough to be read. What the disk must remember is written now, not at the closing:
     * the app killed meanwhile does not say it again.
     */
    internal fun seen(context: Context, t: Trouble) {
        if (_trouble.value != t) return
        shown = t
        when (t) {
            Trouble.NOT_WRITTEN -> Unit
            Trouble.LIST_DAMAGED -> writer.launch { damageTold(context) }
            Trouble.SOUNDS_UNLISTED -> unlistedTold()
        }
    }

    /** The sounds out of the list were read about: known at once, written on a worker. */
    private fun unlistedTold() {
        val (dir, files) = unlistedNow ?: return
        readNow.update { it + files.map { f -> File(dir, f) } }
        writer.launch { tell(dir, files) }
    }

    /**
     * The library that said it is closed. C18T-N6: words that came just as it closed were never seen: they are said at the
     * next opening. Called from the screen: what was read is known at once, and written on a worker.
     */
    fun troubleRead() {
        val now = _trouble.value
        val read = now.takeIf { it == shown }
        shown = null
        // The disk says the others again when the library opens; a change not kept is known here only.
        if (now != Trouble.NOT_WRITTEN || read != null) _trouble.compareAndSet(now, null)
        if (read == Trouble.SOUNDS_UNLISTED) unlistedTold()
    }

    /** The kept sounds told since the app started, whether or not the disk knows it yet. */
    private val readNow = MutableStateFlow<Set<File>>(emptySet())
    private val writer = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** The damaged list is on the screen: not said again at every opening, and neither are the sounds it named. */
    suspend fun damageTold(context: Context) = withContext(Dispatchers.IO) {
        val s = store(context)
        s.damageTold()
        tell(s.dir, unlisted(s, s.list(), before = Long.MAX_VALUE))
    }

    /** C18T-N3: the folder and the kept sounds [Trouble.SOUNDS_UNLISTED] is about. */
    @Volatile
    private var unlistedNow: Pair<File, Set<String>>? = null

    /** The sound files of [s] written before [before] that [listed] does not name and the user was never told of. None is ever removed here. */
    private fun unlisted(s: MySoundStore, listed: List<MySound>, before: Long): Set<String> {
        val named = listed.map { it.file }.toSet()
        val files = s.dir.listFiles().orEmpty().filter { it.isFile && it.name.endsWith(".wav") && it.name !in named && it.lastModified() < before }
        val lost = files.filter { it !in readNow.value }.map { it.name }.toSet()
        if (lost.isEmpty()) return lost
        // S-n3-6: a take cut short before it was listed is no kept sound: a list read in part still names those it had.
        val once = everNamed(s.dir)
        return (if (once == null) lost else lost.filter { it in once }.toSet()) - told(s.dir)
    }

    /**
     * The sound files the lists of [dir] name (the one in use and those put aside), the entries they refuse included.
     * null when that cannot be known (no list, one damaged, an entry without a usable name): any file may be a kept sound.
     */
    private fun everNamed(dir: File): Set<String>? = runCatching {
        val lists = dir.listFiles().orEmpty().filter { it.name.startsWith("index-") && it.name.endsWith(".json") } + File(dir, MySoundStore.INDEX)
        lists.flatMap { list ->
            val sounds = org.json.JSONObject(list.readText()).getJSONArray("sounds")
            (0 until sounds.length()).flatMap { i ->
                val sound = sounds.getJSONObject(i)
                listOf(sound.optString("id"), sound.optString("file").removeSuffix(".wav")).filter { NAME.matches(it) }.ifEmpty { return null }
            }
        }.map { "$it.wav" }.toSet()
    }.getOrNull()

    private val NAME = Regex("[0-9A-Za-z_-]+")

    private fun told(dir: File): Set<String> = runCatching { File(dir, TOLD).readLines().toSet() }.getOrDefault(emptySet())

    /** [files] are known to the user: not said again. At worst (a full phone) they are. */
    private fun tell(dir: File, files: Set<String>) = synchronized(readNow) {
        val new = files - told(dir)
        if (new.isNotEmpty()) runCatching { File(dir, TOLD).appendText(new.joinToString("") { "$it\n" }) }
        Unit
    }

    private const val TOLD = "sons-hors-liste.dit"

    private var store: MySoundStore? = null

    @Synchronized
    fun store(context: Context): MySoundStore {
        val dir = File(context.applicationContext.filesDir, "mysounds")  // MySoundStore.DIR
        return store?.takeIf { it.dir == dir } ?: MySoundStore(dir).also { store = it }
    }

    /** Reads the list again (and clears what an interrupted keep left behind). */
    suspend fun refresh(context: Context): List<MySound> = withContext(Dispatchers.IO) {
        val s = store(context)
        runCatching { s.cleanUp() }
        s.list().also {
            _sounds.value = it
            if (s.damaged) _trouble.value = Trouble.LIST_DAMAGED
            else {
                // C18T-N3: what [MySoundStore.cleanUp] left there may be the user's. A sound being kept right now is not listed yet: later.
                val lost = unlisted(s, it, before = System.currentTimeMillis() - MySoundStore.STALE_MS)
                if (lost.isNotEmpty()) {
                    unlistedNow = s.dir to lost
                    _trouble.compareAndSet(null, Trouble.SOUNDS_UNLISTED)
                }
            }
        }
    }

    /**
     * Keeps [pcm] as a new sound: its audio written first (through a .tmp), then listed. Its name
     * is made unique. Throws when the phone is full or the list cannot be written.
     */
    suspend fun keep(
        context: Context, pcm: Pcm, name: String, kind: String,
        bpm: Double = 0.0, root: Int? = null, minor: Boolean = false, origin: String = "",
        setId: String = "", start: Long = -1L, end: Long = -1L,
    ): MySound = withContext(Dispatchers.IO) {
        val s = store(context)
        val file = s.newFile()
        try {
            FloatWav.write(file, pcm)
            val kept = s.add(
                MySound(
                    id = file.nameWithoutExtension, name = name, kind = kind, file = file.name, seconds = pcm.seconds,
                    bpm = bpm, root = root ?: -1, minor = minor, createdAt = System.currentTimeMillis(), origin = origin,
                    setId = setId, start = start, end = end,
                ),
            )
            AppLog.add("Ma bibliothèque : « ${kept.name} » gardé (${kept.kind}, ${"%.1f".format(kept.seconds)} s)")
            _sounds.value = s.list()
            kept
        } catch (e: Throwable) {
            file.delete()
            throw e
        }
    }

    suspend fun rename(context: Context, id: String, name: String) = edit(context) { it.rename(id, name) }

    suspend fun setKind(context: Context, id: String, kind: String) = edit(context) { it.setKind(id, kind) }

    suspend fun delete(context: Context, id: String) = edit(context) { s ->
        val file = s.list().firstOrNull { it.id == id }?.file
        s.delete(id)
        // Its file may stay beside a list read in part: the user knows that this one left the list.
        if (file != null && s.list().none { it.file == file } && File(s.dir, file).exists()) tell(s.dir, setOf(file))
    }

    private suspend fun edit(context: Context, change: (MySoundStore) -> Unit) = withContext(Dispatchers.IO) {
        val s = store(context)
        val done = runCatching { change(s) }.onFailure { AppLog.add("Ma bibliothèque : modification impossible (${it.message})") }
        _sounds.value = s.list()
        // C18-fichiers-19: the old name (or family, or sound) comes back on the screen: the library says why.
        when {
            s.damaged -> _trouble.value = Trouble.LIST_DAMAGED
            done.isFailure -> _trouble.value = Trouble.NOT_WRITTEN
            // What was read is over: the next change not kept is a new one.
            else -> if (_trouble.compareAndSet(Trouble.NOT_WRITTEN, null)) shown = null
        }
    }

    /** The sound's audio (null when it is gone or unreadable). */
    suspend fun load(context: Context, id: String): Pcm? = withContext(Dispatchers.IO) {
        val s = store(context)
        val sound = s.list().firstOrNull { it.id == id } ?: return@withContext null
        val file = s.file(sound) ?: return@withContext null
        runCatching { FloatWav.read(file) }.onFailure { AppLog.add("Ma bibliothèque : « ${sound.name} » illisible (${it.message})") }.getOrNull()
    }
}

/** [t] in the user's words, and read at once. */
fun troubleNotice(t: MySoundLibrary.Trouble): String = troubleWords(t).also { MySoundLibrary.shown = t }

/** [t] in the user's words, for a notice; it counts as read once it was seen ([MySoundLibrary.seen]). */
internal fun troubleWords(t: MySoundLibrary.Trouble): String = when (t) {
    MySoundLibrary.Trouble.NOT_WRITTEN -> tr("Ce changement n'a pas pu être gardé : la place manque peut-être sur le téléphone.")
    MySoundLibrary.Trouble.LIST_DAMAGED -> tr("La liste de tes sons gardés est illisible : tes sons restent sur le téléphone, mais ils ne s'affichent plus ici.")
    MySoundLibrary.Trouble.SOUNDS_UNLISTED -> tr("Des sons que tu as gardés ne s'affichent plus ici : la liste ne les nomme plus, mais ils restent sur le téléphone.")
}

/** What is said once a sound is kept: its name, its family, where to find it. */
fun keptNotice(kept: MySound): String = tr(
    "« %1\$s » est dans ta bibliothèque (%2\$s) : tu le retrouves dans « Changer le son », pour tous tes projets.",
    // V1-181: the sentence has its own quotes.
    bareName(com.pocketstudio.model.DefaultNames.shownSample(kept.name)),
    kindName(kept.kind),
)

/** A family's name in the interface's language (« Voix », « Boucles »). */
fun kindName(kind: String): String {
    val label = com.pocketstudio.model.SoundPacks.KIND_LABELS[kind] ?: return kind
    return tr(label)
}
