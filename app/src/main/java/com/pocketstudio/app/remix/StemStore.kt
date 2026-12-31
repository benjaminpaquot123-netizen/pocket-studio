package com.pocketstudio.app.remix

import android.content.Context
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.ShelfHealth
import com.pocketstudio.separation.Demucs
import com.pocketstudio.model.i18n.tr
import kotlin.concurrent.thread
import org.json.JSONObject
import java.io.File

/** What the analysis found: [bpm] 0 when unknown, [root] 0 = Do … 11 = Si or null. */
data class SongInfo(val bpm: Double = 0.0, val firstBeat: Double = 0.0, val root: Int? = null, val minor: Boolean = false) {
    /** "La mineur": note names as Réglages › Notation says, the words in the interface's language. */
    val keyLabel: String? get() = root?.let {
        val note = com.pocketstudio.model.NoteNames.key(it, com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes)
        if (minor) tr("%s mineur", note) else tr("%s majeur", note)
    }
}

/**
 * One separated song: four 32-bit float stereo WAVs at 44.1 kHz in [dir]. [usedBy]: names of the
 * saved projects that play it along (filled by [StemStore.list]).
 */
data class StemSet(
    val dir: File,
    val name: String,
    val seconds: Double,
    val createdAt: Long,
    val info: SongInfo = SongInfo(),
    val usedBy: List<String> = emptyList(),
) {
    val id: String get() = dir.name
    fun stem(name: String) = File(dir, "$name.wav")
}

/**
 * Finished separations live in files/stems/<key>, where the key is the SHA-256 of the decoded
 * audio plus the model version: the same song is never separated twice. A float stem weighs about
 * 21 MB per minute, so only the last [KEEP] songs are kept, plus every song a project plays along.
 */
object StemStore {
    const val KEEP = 3

    /** A stem's name ([Demucs.STEMS]) in the interface's language. */
    fun label(stem: String): String = when (stem) {
        "drums" -> tr("Batterie")
        "bass" -> tr("Basse")
        "other" -> tr("Reste")
        "vocals" -> tr("Voix")
        else -> stem
    }

    private fun root(context: Context) = File(context.filesDir, "stems")

    fun dirFor(context: Context, key: String) = File(root(context), key)

    /** Blocking (reads the projects that changed since last time): call it off the main thread. */
    fun list(context: Context): List<StemSet> {
        val users = runCatching { users(context) }.getOrDefault(emptyMap())
        return root(context).listFiles().orEmpty().mapNotNull(::read).also(::refineBehind).sortedByDescending { it.createdAt }
            .map { it.copy(usedBy = users[it.id].orEmpty()) }
    }

    /**
     * Which saved projects play which set. Reading every project in full is slow with many projects, so the answer
     * is kept while no project file changed (name, date and size of each project.json, its backup and its version of before).
     */
    private fun users(context: Context): Map<String, List<String>> {
        val files = context.filesDir
        // The bin's projects are named in the app's language: another language reads them again.
        val signature = com.pocketstudio.model.i18n.I18n.lang.code + listOf("projects", "projects-trash").joinToString("|") { folder ->
            File(files, folder).listFiles().orEmpty().sortedBy { it.name }.joinToString(";") { dir ->
                listOf(ProjectStore.MAIN, ProjectStore.BACKUP, ProjectStore.OPENING).joinToString(",") { f ->
                    val file = File(dir, f)
                    "${dir.name}/$f:${file.lastModified()}:${file.length()}"
                }
            }
        }
        val known = cache
        if (known != null && known.first == signature) return known.second
        projectReads++
        val read = projectCatalog(context).stemSetUsers()
        cache = signature to read
        return read
    }

    @Volatile private var cache: Pair<String, Map<String, List<String>>>? = null

    /** How many times the projects were read in full (tests). */
    @Volatile internal var projectReads = 0

    /** The clock of the pins (tests move it). */
    internal var now: () -> Long = System::currentTimeMillis

    /** The tempo and first beat of a drums stem, null when this device cannot tell (a test swaps in a stand-in). Blocking. */
    internal var tempoOf: (File) -> Pair<Double, Double>? = { drums ->
        if (!NativeEngine.isNative) null else NativeEngine.analyzeTempo(drums.absolutePath).let { it[0].toDouble() to it[2].toDouble() }
    }

    /** S-28a-3: the songs of an older app get their finer tempo behind the list, which never waits: the next reading has it. */
    private fun refineBehind(sets: List<StemSet>) {
        // Asked once each while the app lives: a full phone keeps no result, and must not start over at every reading.
        val old = sets.filter { analysisOf(it.dir) < ANALYSIS && asked.add(it.dir.path) }
        if (old.isNotEmpty()) thread(isDaemon = true, name = "stem-tempo") { old.forEach(::withFinerTempo) }
    }

    /**
     * [set] with the tempo of today's analysis when an older app wrote it: done once (a few seconds a song), then kept
     * with the song. No tempo found: the old one stays. Blocking, but never under the lock [pin] takes on the main thread.
     */
    internal fun withFinerTempo(set: StemSet): StemSet {
        if (analysisOf(set.dir) >= ANALYSIS) return set
        synchronized(analysing) {
            if (analysisOf(set.dir) >= ANALYSIS) return read(set.dir) ?: set
            val (bpm, first) = runCatching { tempoOf(set.stem("drums")) }.getOrNull() ?: return set
            return synchronized(this) {
                // Read again: the song may have been used, renamed or removed meanwhile.
                val now = read(set.dir) ?: return set
                val finer = if (bpm > 0) now.copy(info = now.info.copy(bpm = bpm, firstBeat = first)) else now
                runCatching { write(finer, ANALYSIS) }.getOrDefault(finer)
            }
        }
    }

    /** The songs [refineBehind] has already had analysed, by folder. */
    private val asked = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /** One tempo analysis at a time. */
    private val analysing = Any()

    private fun analysisOf(dir: File) = runCatching { JSONObject(File(dir, META).readText()).optInt("analysis", 1) }.getOrDefault(1)

    fun read(dir: File): StemSet? {
        val meta = File(dir, META)
        if (!dir.isDirectory || !meta.isFile || Demucs.STEMS.any { !File(dir, "$it.wav").isFile }) return null
        return runCatching {
            val json = JSONObject(meta.readText())
            val info = SongInfo(
                json.optDouble("bpm", 0.0),
                json.optDouble("firstBeat", 0.0),
                json.optInt("root", -1).takeIf { it in 0..11 },
                json.optBoolean("minor", false),
            )
            StemSet(dir, json.getString("name"), json.getDouble("seconds"), json.getLong("createdAt"), info)
        }.getOrNull()
    }

    /** Marks [dir] complete: the meta file is written last, so a half-written folder never lists. */
    @Synchronized
    fun commit(dir: File, name: String, seconds: Double, info: SongInfo): StemSet =
        write(StemSet(dir, name, seconds, System.currentTimeMillis(), info), ANALYSIS)

    private fun write(set: StemSet, analysis: Int): StemSet {
        val info = set.info
        val tmp = File(set.dir, "$META.tmp")
        tmp.writeText(
            JSONObject().put("name", set.name).put("seconds", set.seconds).put("createdAt", set.createdAt)
                .put("bpm", info.bpm).put("firstBeat", info.firstBeat).put("root", info.root ?: -1).put("minor", info.minor)
                .put("analysis", analysis).toString(),
        )
        if (!tmp.renameTo(File(set.dir, META))) throw java.io.IOException(tr("écriture impossible"))
        return set
    }

    /** Marks [set] as just used, so pruning keeps it. */
    @Synchronized
    fun touch(set: StemSet): StemSet {
        // The tempo on disk: a finer one may have come since [set] was read.
        val used = set.copy(createdAt = System.currentTimeMillis(), info = read(set.dir)?.info ?: set.info)
        return runCatching { write(used, analysisOf(set.dir)) }.getOrDefault(set)
    }

    /**
     * The set the open project plays along, maybe not saved yet (never pruned). Several are kept (a project
     * left for another one), each for [PIN_HOURS] hours at most: a pin left behind never blocks a deletion for good.
     * [id] null drops the open project's pin (the last one).
     */
    @Synchronized
    fun pin(context: Context, id: String?) {
        val pins = pins(context).toMutableList()
        if (id == null) pins.removeLastOrNull() else { pins.removeAll { it.first == id }; pins += id to now() }
        val f = pinFile(context)
        if (pins.isEmpty()) f.delete() else runCatching { f.writeText(pins.joinToString("\n") { "${it.first} ${it.second}" }) }
    }

    private fun pinFile(context: Context) = File(context.filesDir, "stems-pinned.txt")

    /** The pins still fresh, oldest first. An older app's file (one id, no time) dates from the file. */
    private fun pins(context: Context): List<Pair<String, Long>> {
        val file = pinFile(context)
        val text = runCatching { file.readText() }.getOrNull() ?: return emptyList()
        val at = now()
        return text.lines().mapNotNull { line ->
            val parts = line.trim().split(' ')
            val id = parts[0].ifEmpty { return@mapNotNull null }
            id to (parts.getOrNull(1)?.toLongOrNull() ?: file.lastModified())
        }.filter { at - it.second <= PIN_HOURS * 3_600_000L }
    }

    /**
     * Ids of the sets a project needs: those saved projects (trashed ones included) play along, and
     * the pinned ones (the open project, maybe not saved yet). Null when the projects cannot be read.
     */
    fun inUse(context: Context): Set<String>? {
        val users = runCatching { users(context) }.getOrNull() ?: return null
        return users.keys + pins(context).map { it.first }
    }

    /** Removes broken folders and everything beyond the [KEEP] most recent sets, except the sets in use and those named [spared]. */
    fun prune(context: Context, spared: String? = null) {
        // Projects unreadable as a whole (storage error): delete nothing rather than a song in use.
        val used = inUse(context) ?: return
        // A song that still has pieces in the workshop keeps its stems: a piece without its sound is no piece.
        // A list that did not come back whole (lost, or one save late from its backup) no longer says which songs
        // those are: in doubt, delete nothing. The purge is only housekeeping, it can wait for a sound list.
        val shelf = CutShelfStore.of(context)
        if (shelf.health != ShelfHealth.Sound) return
        val named = if (spared == null) emptyList() else root(context).listFiles().orEmpty().mapNotNull(::read).filter { it.name == spared }.map { it.id }
        prune(root(context), used + shelf.songsWithPieces() + named)
    }

    internal fun prune(root: File, inUse: Set<String>) {
        val all = root.listFiles().orEmpty()
        val good = all.mapNotNull(::read).sortedByDescending { it.createdAt }
        val keep = (good.take(KEEP) + good.filter { it.id in inUse }).map { it.dir }.toSet()
        all.filter { it !in keep }.forEach { it.deleteRecursively() }
    }

    /** Deletes [set] unless a project uses it; returns false (nothing deleted) when one does. */
    fun delete(context: Context, set: StemSet): Boolean {
        val used = inUse(context) ?: return false
        if (set.id in used) return false
        set.dir.deleteRecursively()
        return true
    }

    /**
     * The saved projects playing the set [id] right now, by name (those of the bin say so). Null when the projects
     * cannot be read. Blocking.
     */
    fun usersOf(context: Context, id: String): List<String>? =
        runCatching { users(context) }.getOrNull()?.let { it[id].orEmpty() }

    /** Why [delete] just kept [set]; null when nothing holds it any more (freed since). Blocking. */
    internal fun refusal(context: Context, set: StemSet): Kept? {
        val users = usersOf(context, set.id) ?: return Kept.Unreadable
        if (users.isNotEmpty()) return Kept.Used(users)
        val pin = pins(context).filter { it.first == set.id }.maxOfOrNull { it.second } ?: return null
        return Kept.Until(pin + PIN_HOURS * 3_600_000L)
    }

    private const val META = "stems.json"
    /** The version of the analysis that [commit] writes; a file without one is older. */
    private const val ANALYSIS = 2
    const val PIN_HOURS = 24L
}

/** Why a song asked to be deleted is still there. */
internal sealed interface Kept {
    /** Saved projects play it. */
    data class Used(val by: List<String>) : Kept

    /** The open project had it a moment ago (↶ can bring it back): free from [at] on. */
    data class Until(val at: Long) : Kept

    /** The projects cannot be read: nothing says it is free. */
    data object Unreadable : Kept
}

/** C18-remix-16: the last song that could not be deleted and why; its card says it. */
internal object KeptSongs {
    val said = kotlinx.coroutines.flow.MutableStateFlow<Pair<String, Kept>?>(null)
}
