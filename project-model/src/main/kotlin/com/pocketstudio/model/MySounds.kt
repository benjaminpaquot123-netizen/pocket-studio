package com.pocketstudio.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

/**
 * A sound the user kept (« Garder dans ma bibliothèque »): a piece of a separated song, a pad's
 * own sound, an imported file. Shared by every project, shown with the app's sounds of the same
 * [kind] ([SoundPacks.KIND_LABELS] id: « vocal », « loop », « kick »…) with an « À moi » badge.
 * [file] is a plain name in the library's folder; [bpm] 0 and [root] -1 when unknown.
 */
@Serializable
data class MySound(
    val id: String,
    val name: String,
    val kind: String,
    val file: String,
    val seconds: Double = 0.0,
    val bpm: Double = 0.0,
    val root: Int = -1,
    val minor: Boolean = false,
    val createdAt: Long = 0L,
    /** Where it came from, in French (« Remix : Ma chanson », « Pad 3 »), for the tile's subtitle. */
    val origin: String = "",
    /** A9 (audit remix 1215): the song a piece was cut from ([origin] its name); empty for any other sound. */
    val setId: String = "",
    /** A9: where in that song, in frames at 48 kHz (-1: unknown, every sound kept before). */
    val start: Long = -1L,
    val end: Long = -1L,
) {
    /** A9: the name of the song this piece was cut from, null for a sound that came from elsewhere. */
    val song: String? get() = origin.trim().takeIf { setId.isNotEmpty() && it.isNotEmpty() }

    /**
     * A9: the name without its song (« Voix · Boys » is « Voix » « de Boys »). AIL-35: the second piece keeps its number
     * (« Voix · Boys 2 » is « Voix 2 »), and a long song's name that was cut to fit goes as well.
     */
    val shortName: String get() {
        val song = song ?: return name
        if (name.endsWith(JOIN + song)) return name.removeSuffix(JOIN + song).trim().ifEmpty { name }
        val number = NUMBER.find(name)?.value.orEmpty()
        val kind = name.substringBefore(JOIN)
        val whole = kind + JOIN + song
        val named = listOf(name to "", name.removeSuffix(number) to number).firstOrNull { (base, _) ->
            base == whole || (base.length >= MySounds.MAX_NAME - CUT && base.length > (kind + JOIN).length && whole.startsWith(base))
        } ?: return name
        return (kind.trim() + named.second).ifBlank { name }
    }

    fun sanitized(): MySound = copy(
        name = name.trim().takeWhole(MySounds.MAX_NAME).ifEmpty { "Son" },
        kind = kind.takeIf { it in SoundPacks.KIND_LABELS } ?: MySounds.DEFAULT_KIND,
        seconds = seconds.takeIf { it.isFinite() }?.coerceIn(0.0, 3600.0) ?: 0.0,
        bpm = bpm.takeIf { it.isFinite() }?.coerceIn(0.0, Project.MAX_TEMPO) ?: 0.0,
        root = root.takeIf { it in 0..11 } ?: -1,
        origin = origin.takeWhole(80),
        setId = setId.takeIf { it.matches(SAFE) }.orEmpty(),
        start = if (start >= 0 && end > start) start else -1L,
        end = if (start >= 0 && end > start) end else -1L,
    )

    /** Only an id and a file name the library made itself, never a path. */
    val isSafe: Boolean get() = id.matches(SAFE) && file.matches(SAFE) && file.endsWith(".wav") && !file.startsWith(".")

    private companion object {
        val SAFE = Regex("[A-Za-z0-9_-][A-Za-z0-9._-]{0,79}")
        /** What stands between a piece's name and its song's. */
        const val JOIN = " · "
        /** The number [MySounds.freeName] ends a name with. */
        val NUMBER = Regex(""" \d+$""")
        /** At most what [MySounds.freeName] takes off a full name to fit its number (and the space or the half of a sign left at the cut). */
        const val CUT = 6
    }
}

@Serializable
private data class MySoundIndex(
    val version: Int = 1,
    /** Null: a file that holds no list, which is not the list of a user who keeps nothing. */
    val sounds: List<MySound>? = null,
)

/** Pure rules of the personal library: the kind a new sound gets, its default name. */
object MySounds {
    const val MAX_NAME = 40
    /** A kind for a sound nothing else tells about. */
    const val DEFAULT_KIND = "fx"
    /** Longer than this, a drum or a melodic piece is a loop rather than a hit. */
    const val LOOP_SECONDS = 1.5

    /** The kinds a kept sound can be filed under, in the order the edit sheet offers them. */
    val KINDS: List<String> = listOf("vocal", "loop", "kick", "snare", "clap", "hat", "open_hat", "perc", "tom", "ride", "808", "bass", "stab", "pad", "lead", "pluck", "keys", "mallet", "foley", "fx")

    /** The kind of a piece of stem [stem] (0 drums, 1 bass, 2 other, 3 voice) lasting [seconds]. */
    fun kindOfStem(stem: Int, seconds: Double): String = when (stem) {
        0 -> if (seconds > LOOP_SECONDS) "loop" else "perc"
        1 -> "bass"
        2 -> if (seconds > LOOP_SECONDS) "loop" else "stab"
        3 -> "vocal"
        else -> DEFAULT_KIND
    }

    /**
     * The kind of a pad's sound: a loop when it lasts, else what its name says; a name that says
     * nothing is filed under no drum, whatever its pad ([padKind]) (V1-166: a whistle on the kick's pad).
     */
    fun kindOfPad(padKind: String?, seconds: Double, name: String): String = when {
        name.startsWith("Voix") -> "vocal"
        seconds > LOOP_SECONDS + 0.5 -> "loop"
        padKind != null && padKind in SoundPacks.KIND_LABELS && says(name, padKind) -> padKind
        else -> SAID.keys.firstOrNull { says(name, it) } ?: DEFAULT_KIND
    }

    /** What a sound's name calls each family, the narrower ones first (« Charley ouvert » before « Charley »). */
    private val SAID: Map<String, List<String>> = linkedMapOf(
        "808" to listOf("808"),
        "kick" to listOf("kick", "grosse caisse", "bass drum", "bd"),
        "open_hat" to listOf("open hat", "openhat", "charley ouvert", "charleys ouverts"),
        "snare" to listOf("snare", "caisse", "rim", "sd"),
        "clap" to listOf("clap"),
        "hat" to listOf("hat", "hihat", "charley", "charleston", "hh"),
        "tom" to listOf("tom"),
        "ride" to listOf("ride", "crash", "cymbale", "cymbal"),
        "perc" to listOf("perc", "percu", "percussion", "conga", "bongo", "shaker", "cowbell", "tambourin"),
    )

    /** Whole words only (« Tomate » is no tom), an ending « s » or a number apart (« Kicks », « Kick2 »). */
    private fun says(name: String, kind: String): Boolean =
        SAID[kind].orEmpty().any { Regex("(?<![\\p{L}\\d])" + Regex.escape(it) + "s?(?!\\p{L})", RegexOption.IGNORE_CASE).containsMatchIn(name) }

    /** The family of drum pad [lane]'s own voice (pad 1 a kick, pad 3 a snare…), as the library opens on it. */
    fun padKind(lane: Int): String = when (lane) {
        0, 1 -> "kick"
        2, 3, 10 -> "snare"
        4 -> "clap"
        5, 13 -> "hat"
        6 -> "open_hat"
        12 -> "ride"
        else -> "perc"
    }

    /** [base], or « [base] 2 », « [base] 3 »… the first one not in [names]. */
    fun freeName(base: String, names: Collection<String>): String {
        val whole = base.trim().takeWhole(MAX_NAME).ifEmpty { "Son" }
        if (whole !in names) return whole
        val b = whole.takeWhole(MAX_NAME - 4).trimEnd()
        var n = 2
        while ("$b $n" in names) n++
        return "$b $n"
    }
}

/**
 * The personal library on disk: `index.json` and one 32-bit float WAV per sound in [dir]. The index
 * is written through a flushed `.tmp`, then renamed; a sound's file is written (by the caller, at
 * [newFile]) before its entry is added, so a sound listed always has its file. A file nobody lists
 * (the app stopped between the two) is removed after an hour. An index that cannot be read is set
 * aside (`index-illisible-<time>.json`), never written over, and from then on no file is removed any
 * more: the sounds it named are named by nothing else. The same goes for an index that is gone while
 * sounds are there, or that is read only in part: before it is written again, what it said is kept
 * beside it (`index-incomplet-<time>.json`, C18T-93). Calls are serialised on this object.
 */
class MySoundStore(val dir: File) {
    private val index = File(dir, INDEX)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }

    /** False after an unreadable index could not be set aside: nothing is written then. */
    var writable = true
        private set

    /** Whether the last [read] found a list, took every entry of it, and each has its own file. */
    private var whole = true

    /** Whether the last [read] left out something the list said, which the next [write] would lose. */
    private var refused = false

    /**
     * True while a list that could not be read has not been told to the user ([damageTold]): their
     * sounds are on the phone, and no longer in the list.
     */
    val damaged: Boolean
        @Synchronized get() = !writable || asides().any { !toldMark(it).exists() }

    /** The user has read it: not said again at every opening. */
    @Synchronized
    fun damageTold() = asides().forEach { runCatching { toldMark(it).createNewFile() } }

    private fun asides(): List<File> = dir.listFiles().orEmpty().filter { it.name.startsWith(ASIDE) && it.name.endsWith(".json") }

    private fun partials(): List<File> = dir.listFiles().orEmpty().filter { it.name.startsWith(PARTIAL) && it.name.endsWith(".json") }

    private fun toldMark(aside: File) = File(dir, aside.name.removeSuffix(".json") + ".dit")

    @Synchronized
    fun list(): List<MySound> = read().filter { File(dir, it.file).isFile }

    /** Where to write a new sound's audio before [add] (a fresh name, never an existing file). */
    @Synchronized
    fun newFile(): File {
        dir.mkdirs()
        return File(dir, "${UUID.randomUUID().toString().replace("-", "").take(16)}.wav")
    }

    /** Lists [sound], whose audio is already at [newFile]'s [MySound.file]; the sound as kept. */
    @Synchronized
    @Throws(IOException::class)
    fun add(sound: MySound): MySound {
        val s = sound.sanitized()
        require(s.isSafe) { "nom de fichier refusé" }
        if (!File(dir, s.file).isFile) throw IOException("son absent : ${s.file}")
        val all = read()
        val kept = s.copy(name = MySounds.freeName(s.name, all.map { it.name }))
        write(all.filter { it.id != kept.id } + kept)
        return kept
    }

    @Synchronized
    @Throws(IOException::class)
    fun rename(id: String, name: String): MySound? = change(id) { it.copy(name = name) }

    @Synchronized
    @Throws(IOException::class)
    fun setKind(id: String, kind: String): MySound? = change(id) { it.copy(kind = kind) }

    /** Removes [id] from the list, then its file (projects that use it keep their own copy). */
    @Synchronized
    @Throws(IOException::class)
    fun delete(id: String): Boolean {
        val all = read()
        val gone = all.firstOrNull { it.id == id } ?: return false
        val left = all - gone
        val sure = !refused
        write(left)
        // A refused entry may name this file too: it stays then, beside the memory of that list. So does a
        // file that is not this entry's own (two entries mixed up by a damaged list): it is another sound's.
        if (sure && gone.file == "${gone.id}.wav" && left.none { it.file == gone.file }) File(dir, gone.file).delete()
        return true
    }

    @Synchronized
    fun file(sound: MySound): File? = File(dir, sound.file).takeIf { sound.isSafe && it.isFile }

    /**
     * Files no entry names, untouched for [STALE_MS] (a sound written while the app was stopped
     * before it was listed), and `.tmp` files as old: removed. Listed entries are never touched, and
     * nothing is removed beside a list that could not be read (C18-fichiers-15), that is missing, or
     * that was read only in part, now or before (C18T-93): a file it does not name may be a kept sound.
     */
    @Synchronized
    fun cleanUp(now: Long = System.currentTimeMillis()) {
        // Read first: it is what finds the list damaged and sets it aside.
        val listed = read().map { it.file }.toSet() + INDEX
        if (!writable || !whole || asides().isNotEmpty() || partials().isNotEmpty()) return
        dir.listFiles().orEmpty().filter {
            it.isFile && it.name !in listed && it.lastModified() < now - STALE_MS
        }.forEach { it.delete() }
    }

    private fun change(id: String, edit: (MySound) -> MySound): MySound? {
        val all = read()
        val old = all.firstOrNull { it.id == id } ?: return null
        var new = edit(old).sanitized()
        if (new.name != old.name) new = new.copy(name = MySounds.freeName(new.name, all.filter { it.id != id }.map { it.name }))
        write(all.map { if (it.id == id) new else it })
        return new
    }

    private fun read(): List<MySound> {
        whole = false
        refused = false
        if (!index.exists()) return emptyList()
        return try {
            val text = index.readText(Charsets.UTF_8)
            val all = json.decodeFromString(MySoundIndex.serializer(), text).sounds
                ?: throw IOException("index sans liste")
            all.map { it.sanitized() }.filter { it.isSafe }.distinctBy { it.id }
                .also { taken ->
                    refused = taken.size < all.size || !says(text, all)
                    // [newFile] gives a sound its id and its file from one name: any other pair is two entries mixed up.
                    whole = !refused && taken.all { it.file == "${it.id}.wav" && File(dir, it.file).isFile }
                }
        } catch (e: Exception) {
            val aside = File(dir, "$ASIDE${System.currentTimeMillis()}.json")
            if (!index.renameTo(aside)) writable = false
            emptyList()
        }
    }

    /**
     * Whether [text] is what [write] writes for [sounds], give or take the fields older lists do not have.
     * A hole in a list can leave it readable, two entries melted into one: only the text shows it.
     */
    private fun says(text: String, sounds: List<MySound>): Boolean =
        text.replace(NOT_A_PIECE, "") == encode(sounds).replace(NOT_A_PIECE, "")

    private fun encode(sounds: List<MySound>): String = json.encodeToString(MySoundIndex.serializer(), MySoundIndex(sounds = sounds))

    private fun write(sounds: List<MySound>) {
        if (!writable) throw IOException("index illisible et pas mis de côté : pas réécrit")
        dir.mkdirs()
        if (!whole) rememberPartial(sounds)
        writeWhole(index, encode(sounds).toByteArray(Charsets.UTF_8))
    }

    /** [bytes] in [file], all of them or none: a flushed `.tmp`, then renamed. */
    private fun writeWhole(file: File, bytes: ByteArray) {
        val tmp = File(dir, file.name + ".tmp")
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        if (!tmp.renameTo(file)) throw IOException("renommage impossible")
    }

    /**
     * Before [sounds] replace a list that was not whole, if the folder holds a sound they do not name:
     * that list is copied beside (an empty file when there was none). Once is enough, unless the list
     * read now said something else that was left out. Throws when it cannot be: the list is not written then, and nothing is lost.
     */
    private fun rememberPartial(sounds: List<MySound>) {
        if (!refused && partials().isNotEmpty()) return
        val named = sounds.map { it.file }.toSet()
        if (dir.listFiles().orEmpty().none { it.isFile && it.name.endsWith(".wav") && it.name !in named }) return
        val said = if (index.exists()) index.readBytes() else ByteArray(0)
        if (partials().any { it.readBytes().contentEquals(said) }) return
        writeWhole(File(dir, "$PARTIAL${System.currentTimeMillis()}.json"), said)
    }

    companion object {
        const val INDEX = "index.json"
        private const val ASIDE = "index-illisible-"
        /** What a list read only in part said, before it was written again: no file is removed beside it. */
        private const val PARTIAL = "index-incomplet-"
        /** What a sound that is no piece of a song says of it: a list written before those fields has none of it. */
        private const val NOT_A_PIECE = ",\"setId\":\"\",\"start\":-1,\"end\":-1"
        /** The library's folder under the app's files. */
        const val DIR = "mysounds"
        const val STALE_MS = 3_600_000L
    }
}
