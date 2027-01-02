package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.partView
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songCurvesAt
import com.pocketstudio.model.takeWhole
import com.pocketstudio.model.track

/**
 * The files of a « Piste par piste » export: (label, mixer channel) of each strip that sounds in
 * it. A strip muted in the mixer, or with nothing to play in the exported scene (or in any part
 * of the song when [song]), gives no file: an empty WAV only gets in the way. Live pads are only
 * launched by hand, so they never play in an export.
 */
internal fun stemExports(p: Project, song: Boolean): List<Pair<String, Int>> {
    val tracks = stripSounds(p, song).filter { (stem, sounds) -> sounds && p.mixer.channels.getOrNull(stem.second)?.mute != true }.map { it.first }
        // Audit ultra round 3 (n° 12, seat F b 53): the remix's song is four separated stems: one file each
        // (« remix-voix », « remix-batterie »…), a stem muted in the remix left out like a muted strip.
        .flatMap { stem -> if (stem.second == com.pocketstudio.model.Remix.STRIP) remixStemExports(p, song) else listOf(stem) }
    // The Live page's own sounds (riser, downlifter, the build-up's noise) come from no track: each
    // track's file leaves them out, and they get a file of their own, so the files add up to the mix.
    return if (tracks.isNotEmpty() && hasLiveNoises(p, song)) tracks + (LIVE_FX_STEM_LABEL to LIVE_FX_STEM) else tracks
}

/**
 * Each track's strip as (file label, mixer channel), and whether it has something to play in the
 * scene (or in any part of the song when [song]), whatever the mixer does with it. Also read by
 * « Prêt à partager ? »: a track muted in the mixer although it has notes.
 */
internal fun stripSounds(p: Project, song: Boolean): List<Pair<Pair<String, Int>, Boolean>> {
    val inSong = song && p.song.isNotEmpty()
    val views = if (inSong) p.song.map { p.partView(it) } else listOf(p)
    // Phase 37: a frozen track is silent in the song (its sound is its audio track's file).
    val frozen = if (inSong) com.pocketstudio.model.Freeze.frozenIds(p) else emptySet()
    val fixed = listOf(
        "batterie" to 0 to views.any { v -> v.drums.lanes.any { lane -> lane.hits.keys.any { it < v.drums.steps } } },
        "acide" to 1 to views.any { v -> v.acid.steps.take(v.acid.length).any { it.gate } },
        "remix" to 3 to (p.remix.setId != null),
    )
    // Tour 12 (S-g19, P-g16): each track's file is named after the track as shown, accents kept (« mélodie »,
    // « basse-808 »), never « piste3-m-lodie »; two tracks of one name get « -2 », never one file over the other.
    val taken = (fixed.map { it.first.first } + RESERVED_STEM_LABELS).toMutableSet()
    fun named(name: String, fallback: String): String {
        val base = trackFileWord(name).ifEmpty { fallback }
        val label = generateSequence(1) { it + 1 }.map { n -> if (n == 1) base else "$base-$n" }.first { it !in taken }
        taken += label
        return label
    }
    // A frozen track has no file of its own (its sound is its audio track's): its name is free for that one (C18-rythme-48).
    fun trackLabel(id: Int, name: String, fallback: String): String =
        if (id in frozen) trackFileWord(name).ifEmpty { fallback } else named(name, fallback)
    val first = p.track(0).name
    val synth = (if (first == FIRST_TRACK_DEFAULT) "synthe".also { if (0 !in frozen) taken += it } else trackLabel(0, first, "synthe")) to 2 to
        (0 !in frozen && views.any { v -> v.synthNotes.notes.isNotEmpty() })
    return fixed.take(2) + synth + fixed.drop(2) + p.tracks.map { t ->
        trackLabel(t.id, t.name, "piste${t.id + 1}") to InstrumentTrack.mixerChannel(t.id) to
            (t.id !in frozen && views.any { v -> v.tracks.firstOrNull { it.id == t.id }?.notes?.notes?.isNotEmpty() == true })
    } + p.audioTracks.map { t ->
        named(t.name, "audio${t.id + 1}") to AudioTrack.mixerChannel(t.id) to
            // C18-rythme-210: heard there, as the engine plays it: a take belongs to its scene, or to the song.
            (t.clip?.let { heardAt(p, t.id, it, inSong) } == true)
    }
}

/** Audio track [id]'s [clip] gives a sound: turned up, in a part that plays it, and begun before the end (S-72-3). */
private fun heardAt(p: Project, id: Int, clip: AudioClip, inSong: Boolean): Boolean {
    if (clip.gain <= 0f) return false
    if (!inSong) return p.audioPlays(id, null) && clip.start < p.sceneSteps(p.scene)
    if (clip.song) return p.song.any { p.audioPlays(id, it) } && clip.start < p.song.sumOf { p.partSteps(it) }
    val key = SongPart.audio(id)
    return p.song.any { part ->
        val round = maxOf(p.sceneSteps(part.scene), p.sceneSteps(part.sceneFor(key)))
        p.audioPlays(id, part) && clip.start < if (part.fromBars(key) > 0) round else minOf(round, p.partSteps(part))
    }
}

/** The first track's name in a new project: its file keeps the app's word « synthe » (said in the app's language). */
private const val FIRST_TRACK_DEFAULT = "Synthé"

/** The labels of the files that are no track's (the returns, the Live page's sounds, the remix's stems). */
private val RESERVED_STEM_LABELS: Set<String> get() = setOf("morceau", "boucle", "reverbe", "echo", LIVE_FX_STEM_LABEL, REMIX_CELLS_LABEL) + REMIX_STEM_LABELS.values

/** What parts two words of a file name: no letter, sign or digit, an emoji's invisible pieces (its keycap « 1️⃣ » too), a joiner that joins no letters. */
private val WORD_BREAK = Regex("([^\\p{L}\\p{M}\\p{N}\\u200C\\u200D]|[\\uFE00-\\uFE0F\\u20E3]|(?<![\\p{L}\\p{M}&&[^\\uFE00-\\uFE0F\\u20E3]])[\\u200C\\u200D]|(?<=\\p{L})[\\u200C\\u200D](?!\\p{L}))+")

/** A track's name as a file word: as shown, lower case, letters (accented too, with their signs: « हिंदी », but not an emoji's invisible one) and digits, joined by « - ». */
internal fun trackFileWord(name: String): String =
    com.pocketstudio.model.DefaultNames.shown(name).lowercase().replace(WORD_BREAK, "-").trim('-').takeWhole(24).trimEnd('-')

/**
 * Audit ultra round 3 (n° 12): a remix stem's render in [stemExports], as a channel of its own:
 * [REMIX_STEM_BASE] − stem (the engine's stem index). The export renders the remix strip with that stem alone.
 */
internal const val REMIX_STEM_BASE = -20

/** The remix stem a [stemExports] channel stands for (0..3), or null. */
internal fun remixStemOf(ch: Int?): Int? = ch?.let { REMIX_STEM_BASE - it }?.takeIf { it in 0 until com.pocketstudio.model.Remix.STEMS }

/** The file labels of the remix's stems, in the order shown (Voix, Batterie, Basse, Reste). */
internal val REMIX_STEM_LABELS = mapOf(3 to "remix-voix", 0 to "remix-batterie", 1 to "remix-basse", 2 to "remix-reste")

/**
 * C18-remix-209: the file of the passages of the Live grid's Remix cells when all four stems are off (a song entered
 * silent, to be cut): they play all the same, so they get a file of their own.
 */
internal const val REMIX_CELLS_STEM = REMIX_STEM_BASE - com.pocketstudio.model.Remix.STEMS
internal const val REMIX_CELLS_LABEL = "remix-passages"

/** The remix's stems heard (not muted in the remix), in the order shown. */
private fun openRemixStems(p: Project): List<Int> =
    com.pocketstudio.model.Remix.SHOWN_ORDER.filter { p.remix.stems.getOrNull(it)?.mute != true }

/** Whether the export plays the passage of a Remix cell (in a part of the song when [song], else in the scene shown). */
private fun playsRemixCells(p: Project, song: Boolean): Boolean = p.remix.setId != null && (
    if (song && p.song.isNotEmpty()) p.song.any { it.plays(SongPart.REMIX) && p.remix.cell(it.sceneFor(SongPart.REMIX)) != null }
    else p.remix.cell(p.scene) != null
    )

/** The files of the remix's song: one for each stem heard, or the passages' alone when none is. */
private fun remixStemExports(p: Project, song: Boolean): List<Pair<String, Int>> =
    openRemixStems(p).map { REMIX_STEM_LABELS.getValue(it) to REMIX_STEM_BASE - it }
        .ifEmpty { if (playsRemixCells(p, song)) listOf(REMIX_CELLS_LABEL to REMIX_CELLS_STEM) else emptyList() }

/**
 * C18-remix-209: [p] as the remix file [channel] of [stemExports] plays it, or null when it is no remix file: its stem
 * alone (none for [REMIX_CELLS_STEM]), and each cell's passage in one file only: its own stem's, or the first file when
 * that stem has none. In the other files the cell stays chosen without its sound, so the song still stops for it there.
 */
internal fun remixAlone(p: Project, channel: Int?): Project? {
    val stem = remixStemOf(channel)
    if (stem == null && channel != REMIX_CELLS_STEM) return null
    val open = openRemixStems(p)
    return p.copy(remix = p.remix.copy(
        stems = p.remix.stems.mapIndexed { i, s -> s.copy(mute = i != stem, solo = false) },
        cells = p.remix.cells.map { c ->
            val carrier = c.stem.takeIf { it in open } ?: open.firstOrNull()
            if (carrier == stem) c else c.copy(file = "")
        },
    ))
}

/**
 * Audit ultra round 3 (n° 12, seat F d 54): the tracks a « Piste par piste » export gives no file, and why, in
 * words (« Synthé (vide) », « Voix (coupée) »): a track missing from the files is never left unexplained.
 * [names]: each strip's shown name by mixer channel.
 */
internal fun stemSkips(p: Project, song: Boolean, names: Map<Int, String>): List<String> {
    val files = stemExports(p, song).map { it.second }
    val made = files.toSet()
    // C18-rythme-228: a frozen track is in the files, under its audio track: neither empty nor missing.
    val frozen = if (song && p.song.isNotEmpty()) com.pocketstudio.model.Freeze.frozenIds(p).map { InstrumentTrack.mixerChannel(it) }.toSet() else emptySet()
    // S-72-4: a frozen sound no part plays is turned off, never empty; in a loop its track itself is in the files.
    val frozenOff = p.audioTracks.filter { it.frozenFrom != null && it.clip != null }.map { AudioTrack.mixerChannel(it.id) }.toSet()
    val strips = stripSounds(p, song).filter { it.first.second in names && it.first.second !in frozen }
    val skipped = strips.flatMap { (stem, sounds) ->
        val ch = stem.second
        val name = names.getValue(ch)
        val muted = p.mixer.channels.getOrNull(ch)?.mute == true
        when {
            ch == com.pocketstudio.model.Remix.STRIP && sounds && !muted ->
                com.pocketstudio.model.Remix.SHOWN_ORDER.filter { REMIX_STEM_BASE - it !in made }
                    .map { com.pocketstudio.model.i18n.tr("%s (coupée)", com.pocketstudio.app.remix.StemRouting.stemLabel(it)) }
            ch in made -> emptyList()
            // An empty remix strip (no song in the project) is no track of the user's.
            ch == com.pocketstudio.model.Remix.STRIP && !sounds -> emptyList()
            ch in frozenOff && !(song && p.song.isNotEmpty()) -> emptyList()
            muted && sounds || ch in frozenOff -> listOf(com.pocketstudio.model.i18n.tr("%s (coupée)", name))
            else -> listOf(com.pocketstudio.model.i18n.tr("%s (vide)", name))
        }
    }
    return StemPlan(skipped, files.mapNotNull { stemShownName(it, names) })
}

/**
 * Lot REP-MIX, T12-44: a « Piste par piste » export told before it is made. The list itself is the tracks without a file
 * ([stemSkips]); [made] is the tracks that get one, by the names the user reads on them, in the files' order.
 */
internal class StemPlan(private val skipped: List<String>, val made: List<String>) : List<String> by skipped {
    override fun equals(other: Any?): Boolean = skipped == other && (other !is StemPlan || made == other.made)
    override fun hashCode(): Int = skipped.hashCode()
    override fun toString(): String = skipped.toString()
}

/** The file of channel [ch] in [stemExports] in the user's words: its track, a stem of the remix's song, or the Live page's sounds. */
private fun stemShownName(ch: Int, names: Map<Int, String>): String? {
    if (ch == LIVE_FX_STEM) return com.pocketstudio.model.i18n.tr("Effets live")
    if (ch == REMIX_CELLS_STEM) return names[com.pocketstudio.model.Remix.STRIP] ?: "Remix"
    val stem = remixStemOf(ch) ?: return names[ch]
    val label = com.pocketstudio.app.remix.StemRouting.stemLabel(stem)
    return names[com.pocketstudio.model.Remix.STRIP]?.let { "$label ($it)" } ?: label
}

/** The « Effets live » file's channel in [stemExports]: no strip, the Live page's own sounds alone. */
internal const val LIVE_FX_STEM = -1
internal const val LIVE_FX_STEM_LABEL = "effets-live"

/** The Live params that make a sound of their own (not a change of the mix). */
private val LIVE_NOISES = setOf(AutoTarget.LIVE_RISER, AutoTarget.LIVE_DOWNLIFTER, AutoTarget.LIVE_BUILD_UP)

/**
 * Whether a lane of [p] plays the riser, the downlifter or the build-up in the export ([song]: the whole song):
 * only the points the scene shown, or a part of the song, reaches (C18-rythme-211: a riser of another scene made
 * a silent file).
 */
internal fun hasLiveNoises(p: Project, song: Boolean): Boolean {
    val inSong = song && p.song.isNotEmpty()
    // What each lane's loop runs in: the scene, the drum loop's steps, the one it starts on (a part can carry on
    // with the drums of the one before), and how many steps are played.
    class Stretch(val scene: Int, val drumSteps: Int, val from: Int, val steps: Int)
    val stretches = if (inSong) p.song.map { Stretch(it.scene, p.partView(it).drums.steps, it.fromBars(SongPart.DRUMS) * p.stepsPerBar, p.partSteps(it)) }
    else listOf(Stretch(p.scene, p.drums.steps, 0, AutomationLane.STEPS))
    val held = if (inSong) emptyMap() else p.songCurvesAt(p.scene)
    return p.automation.withIndex().any { (i, lane) ->
        lane.target.kind == AutoTarget.LIVE && lane.target.param in LIVE_NOISES && when {
            lane.mode != AutomationLane.SONG -> stretches.any { part ->
                val values = lane.valuesFor(part.scene)
                // A loop of its own starts with the part; the others run with the drums.
                val loop = if (lane.loopSteps > 0) lane.loopSteps else part.drumSteps.coerceAtLeast(8)
                val from = if (lane.loopSteps > 0) 0 else part.from
                (0 until minOf(loop, part.steps)).any { (values.getOrNull((from + it) % loop) ?: 0f) > 0f }
            }
            // Without a song, the curve follows the bars from the start.
            p.song.isEmpty() -> lane.songValues.any { (it ?: 0f) > 0f }
            // The curve the engine gets, up to the song's end (its last bar slides toward the point after it).
            inSong -> lane.pointsPerBar(p.beatsPerBar).let { perBar ->
                lane.songCurve(maxOf(RhythmViewModel.SONG_LANE_MIN_BARS, p.songBars) * perBar).take(p.songBars * perBar + 1).any { it > 0f }
            }
            // A scene played on its own holds the song's curve where it first plays.
            else -> (held[i] ?: 0f) > 0f
        }
    }
}

/**
 * Lot E (« Master pro »): separate tracks all of one length, from the song's frame 0. Each stem's
 * automatic tail ends where its own sound dies away; the shorter ones get digital silence up to the
 * longest (the RIFF and data sizes patched). Blocking, worker thread.
 */
internal object WavLength {
    private class Layout(val dataAt: Long, val dataBytes: Long, val frameBytes: Int, val bits: Int, val float: Boolean)

    private fun layout(f: java.io.RandomAccessFile): Layout {
        val head = ByteArray(12)
        f.seek(0)
        f.readFully(head)
        if (String(head, 0, 4) != "RIFF" || String(head, 8, 4) != "WAVE") throw java.io.IOException("not a WAV")
        var pos = 12L
        var frameBytes = 0
        var bits = 0
        var float = false
        val tag = ByteArray(8)
        while (pos + 8 <= f.length()) {
            f.seek(pos)
            f.readFully(tag)
            val id = String(tag, 0, 4)
            val size = java.nio.ByteBuffer.wrap(tag, 4, 4).order(java.nio.ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
            if (id == "fmt ") {
                val fmt = ByteArray(16)
                f.readFully(fmt)
                val b = java.nio.ByteBuffer.wrap(fmt).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                float = b.short.toInt() == 3
                val channels = b.short.toInt()
                b.int; b.int; b.short
                bits = b.short.toInt()
                frameBytes = channels * bits / 8
            } else if (id == "data") {
                return Layout(pos + 8, size, frameBytes, bits, float)
            }
            pos += 8 + size + (size and 1)
        }
        throw java.io.IOException("no data")
    }

    fun frames(wav: java.io.File): Long = java.io.RandomAccessFile(wav, "r").use { f -> layout(f).let { it.dataBytes / it.frameBytes } }

    /** [wav] (a WAV the engine wrote, its data last) padded with silence to [frames] frames. */
    fun padTo(wav: java.io.File, frames: Long) {
        java.io.RandomAccessFile(wav, "rw").use { f ->
            val l = layout(f)
            val want = frames * l.frameBytes
            if (want <= l.dataBytes) return
            if (l.dataAt + l.dataBytes != f.length()) throw java.io.IOException("data not last")
            f.seek(f.length())
            val zeros = ByteArray(1 shl 16)
            var left = want - l.dataBytes
            while (left > 0) {
                val n = minOf(left, zeros.size.toLong()).toInt()
                f.write(zeros, 0, n)
                left -= n
            }
            val le = { v: Long -> byteArrayOf(v.toByte(), (v shr 8).toByte(), (v shr 16).toByte(), (v shr 24).toByte()) }
            f.seek(l.dataAt - 4)
            f.write(le(want))
            f.seek(4)
            f.write(le(f.length() - 8))
            // A float WAV's « fact » chunk counts frames too.
            if (l.float) {
                var pos = 12L
                val tag = ByteArray(8)
                while (pos + 8 < l.dataAt) {
                    f.seek(pos)
                    f.readFully(tag)
                    val size = java.nio.ByteBuffer.wrap(tag, 4, 4).order(java.nio.ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
                    if (String(tag, 0, 4) == "fact") {
                        f.seek(pos + 8)
                        f.write(le(frames))
                    }
                    pos += 8 + size + (size and 1)
                }
            }
        }
    }

    /** The sample peak of [wav] in dBFS (the M4A guard's first gain; null when silent or unreadable). */
    fun peakDb(wav: java.io.File): Double? = runCatching {
        com.pocketstudio.app.export.WavPcm.open(wav).use { pcm ->
            val buf = FloatArray(4096 * pcm.channels)
            var peak = 0f
            while (true) {
                val n = pcm.readFloat(buf, 4096)
                if (n == 0) break
                for (i in 0 until n * pcm.channels) peak = maxOf(peak, kotlin.math.abs(buf[i]))
            }
            if (peak > 0f) 20 * kotlin.math.log10(peak.toDouble()) else null
        }
    }.getOrNull()
}
