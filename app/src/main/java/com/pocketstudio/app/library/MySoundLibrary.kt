package com.pocketstudio.app.library

import android.content.Context
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    enum class Trouble { NOT_WRITTEN, LIST_DAMAGED }

    private val _trouble = MutableStateFlow<Trouble?>(null)
    /** Said by the library until it is left ([troubleRead]); null: nothing to say. */
    val trouble: StateFlow<Trouble?> = _trouble.asStateFlow()

    /** The library that said it is closed. */
    fun troubleRead() { _trouble.value = null }

    /** The damaged list is on the screen: not said again at every opening. */
    suspend fun damageTold(context: Context) = withContext(Dispatchers.IO) { store(context).damageTold() }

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

    suspend fun delete(context: Context, id: String) = edit(context) { it.delete(id) }

    private suspend fun edit(context: Context, change: (MySoundStore) -> Unit) = withContext(Dispatchers.IO) {
        val s = store(context)
        val done = runCatching { change(s) }.onFailure { AppLog.add("Ma bibliothèque : modification impossible (${it.message})") }
        _sounds.value = s.list()
        // C18-fichiers-19: the old name (or family, or sound) comes back on the screen: the library says why.
        when {
            s.damaged -> _trouble.value = Trouble.LIST_DAMAGED
            done.isFailure -> _trouble.value = Trouble.NOT_WRITTEN
            else -> _trouble.compareAndSet(Trouble.NOT_WRITTEN, null)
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

/** [t] in the user's words, for the library's notice. */
fun troubleNotice(t: MySoundLibrary.Trouble): String = when (t) {
    MySoundLibrary.Trouble.NOT_WRITTEN -> tr("Ce changement n'a pas pu être gardé : la place manque peut-être sur le téléphone.")
    MySoundLibrary.Trouble.LIST_DAMAGED -> tr("La liste de tes sons gardés est illisible : tes sons restent sur le téléphone, mais ils ne s'affichent plus ici.")
}

/** What is said once a sound is kept: its name, its family, where to find it. */
fun keptNotice(kept: MySound): String = tr(
    "« %1\$s » est dans ta bibliothèque (%2\$s) : tu le retrouves dans « Changer le son », pour tous tes projets.",
    com.pocketstudio.model.DefaultNames.shownSample(kept.name),
    kindName(kept.kind),
)

/** A family's name in the interface's language (« Voix », « Boucles »). */
fun kindName(kind: String): String {
    val label = com.pocketstudio.model.SoundPacks.KIND_LABELS[kind] ?: return kind
    return tr(label)
}
