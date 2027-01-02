package com.pocketstudio.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.ln

/**
 * A live pad's sound. [file] lives in the project's `samples/` folder, like a drum pad's sound.
 * A loop restarts every [beats] beats while it is on; a [oneShot] plays once per tap.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class LiveClip(
    val file: String,
    val name: String,
    val beats: Int = 4,
    val oneShot: Boolean = false,
    val gain: Float = 1f,
    /**
     * Step 4e: the tempo the loop was made at; a loop (not [oneShot]) with one follows the project's
     * tempo, stretched ([AutoTempo.fittedFrames]). 0 (left out of the file): it keeps its speed.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val bpm: Double = 0.0,
    /** Pad Live (n° 25): « Tenir », the loop sounds while the finger stays on the pad ([PadMode.HOLD]). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val hold: Boolean = false,
    /** Pad Live: its « un seul à la fois » group (1 to [PadLive.GROUPS]; 0: none): starting it stops the others of the group. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val group: Int = 0,
    /** Pad Live B2: the sound read higher or lower, in semitones ([PITCH_RANGE]; its length changes with it). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val pitch: Int = 0,
    /** Pad Live B2: played backwards (« À l'envers »). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val reverse: Boolean = false,
    /** Pad Live B2: each pass fades in over this many seconds (0 .. [MAX_ATTACK]). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val attack: Float = 0f,
    /** Pad Live B2: stopped, it fades out over this many seconds (0 .. [MAX_RELEASE]; 0: the short click-free fade). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val release: Float = 0f,
    /** Remix audit 1215, X7: the workshop piece's colour ([CutShelf.COLORS] of them, shown as the workshop shows it); 0: none. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val color: Int = 0,
) {
    /** It is stretched to the project's tempo. */
    val follows: Boolean get() = !oneShot && bpm > 0.0

    val isSafe: Boolean get() = PadSample(file, name).isSafe

    /**
     * This sound put on the pad where [old] was: the pad's own settings stay (volume, group, pitch,
     * direction, fades, « Coup », « Tenir » for a loop); the length and the tempo are this sound's.
     * T18-13, V2-144: a pad in « Coup » stays one, also with a loop on it (back in « Boucle », it has this sound's length).
     */
    fun onPadOf(old: LiveClip?): LiveClip = if (old == null) this else copy(
        gain = old.gain, group = old.group, pitch = old.pitch, reverse = old.reverse,
        attack = old.attack, release = old.release,
        oneShot = oneShot || old.oneShot, hold = old.hold && !oneShot && !old.oneShot,
    )

    fun sanitized() = copy(
        name = DefaultNames.fitted(name, PadSample.MAX_NAME),
        beats = beats.coerceIn(1, LivePads.MAX_BEATS),
        gain = gain.takeIf { it.isFinite() }?.coerceIn(0f, 2f) ?: 1f,
        bpm = bpm.takeIf { it.isFinite() && it in AutoTempo.MIN_BPM..AutoTempo.MAX_BPM } ?: 0.0,
        hold = hold && !oneShot,
        group = group.coerceIn(0, PadLive.GROUPS),
        pitch = pitch.coerceIn(-PITCH_RANGE, PITCH_RANGE),
        attack = attack.takeIf { it.isFinite() }?.coerceIn(0f, MAX_ATTACK) ?: 0f,
        release = release.takeIf { it.isFinite() }?.coerceIn(0f, MAX_RELEASE) ?: 0f,
        color = color.takeIf { it in 1..CutShelf.COLORS } ?: 0,
    )

    companion object {
        /** Semitones a pad goes up or down at most (an octave). */
        const val PITCH_RANGE = 12
        const val MAX_ATTACK = 2f
        const val MAX_RELEASE = 4f
    }
}

/**
 * The live pads grid: [size] pads shown, each one empty or holding a [LiveClip]. Pad Live (n° 25)
 * adds pages B to D ([more], pads [MAX] + 1 to [ALL]): [clips] stays page A, the pads every older
 * screen (Live page, Morceau, the Remix's « vers un pad ») shows and fills.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class LivePads(
    val size: Int = 8,
    val clips: List<LiveClip?> = List(MAX) { null },
    /** The ready-to-play set ([LiveStarter]) was offered to this project once: never again (emptied by hand, they stay empty). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val starterOffered: Boolean = false,
    /** Pad Live's pages B, C and D ([ALL] - [MAX] pads, page after page); left out of the file while empty. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val more: List<LiveClip?> = emptyList(),
) {
    /** Every pad of the four pages, A to D ([ALL]): pad `i` is the engine's live slot `i`. */
    val all: List<LiveClip?> get() = clips.take(MAX) + List(MAX - clips.size.coerceAtMost(MAX)) { null } +
        more.take(ALL - MAX) + List((ALL - MAX - more.size).coerceAtLeast(0)) { null }

    /** Pad [pad] of any page (null: empty or out of range). */
    fun at(pad: Int): LiveClip? = if (pad < MAX) clips.getOrNull(pad) else more.getOrNull(pad - MAX)

    /** Pad [pad] of any page set to [clip] ([with] for page A). */
    fun withAt(pad: Int, clip: LiveClip?): LivePads = when {
        pad in 0 until MAX -> with(pad, clip)
        pad in MAX until ALL -> {
            val grown = more.take(ALL - MAX) + List((ALL - MAX - more.size).coerceAtLeast(0)) { null }
            val next = grown.mapIndexed { i, c -> if (i == pad - MAX) clip else c }
            copy(more = if (next.all { it == null }) emptyList() else next)
        }
        else -> this
    }

    /** Pads up to the last one holding a sound (the grid never hides a sound). */
    val used: Int get() = clips.indexOfLast { it != null } + 1

    fun sanitized(): LivePads {
        val fixed = (clips + List((MAX - clips.size).coerceAtLeast(0)) { null }).take(MAX)
            .map { c -> c?.takeIf { it.isSafe }?.sanitized() }
        val minSize = fixed.indexOfLast { it != null } + 1
        val pages = more.take(ALL - MAX).map { c -> c?.takeIf { it.isSafe }?.sanitized() }
        return copy(
            size = SIZES.firstOrNull { it >= maxOf(size, minSize) } ?: MAX, clips = fixed,
            more = if (pages.all { it == null }) emptyList() else pages + List(ALL - MAX - pages.size) { null },
        )
    }

    /**
     * The size after « + » ([dir] > 0) or « − » ([dir] < 0): the next of [SIZES], never fewer pads
     * than [used] (a sound is never hidden); [size] itself when there is no further step.
     */
    fun stepped(dir: Int): Int {
        val now = SIZES.indexOfFirst { it >= size }.let { if (it < 0) SIZES.lastIndex else it }
        val next = SIZES.getOrNull(now + if (dir > 0) 1 else -1) ?: return size
        return if (next < used) size else next
    }

    fun with(pad: Int, clip: LiveClip?): LivePads =
        if (pad !in 0 until MAX) this else copy(clips = clips.mapIndexed { i, c -> if (i == pad) clip else c })

    companion object {
        const val MAX = 16
        /** Pad Live's four pages of [MAX] (A to D): the engine's ClipLauncher::kSlots. */
        const val ALL = 64
        const val MAX_BEATS = 64
        /** « Pads − 8 + »: 4, 6, 8 (2 columns), 12 (3), 16 (4). */
        val SIZES = listOf(4, 6, 8, 12, 16)
        /** The widest a pad gets (width : height); never taller than wide. */
        const val MAX_WIDE = 1.35f
        /** Columns a pad grid may take: always full rows. */
        val COLUMNS = listOf(2, 3, 4)
        /** Loop lengths offered, in beats (1 beat, 2 beats, then bars). */
        val BEATS = listOf(1, 2, 4, 8, 16, 32)

        /** [BEATS] in bars of [beatsPerBar]: 1 beat, 2 beats, then 1, 2, 4 and 8 bars (at most [MAX_BEATS]). */
        fun beatsIn(beatsPerBar: Int): List<Int> =
            if (beatsPerBar == 4) BEATS
            else (listOf(1, 2) + listOf(1, 2, 4, 8).map { it * beatsPerBar }).filter { it in 1..MAX_BEATS }.distinct()

        /** The loop length closest to a sound of [seconds] at [bpm], in bars of [beatsPerBar]: a kick gives 1 beat, a 2-bar loop 8 in 4/4. */
        fun beatsFor(seconds: Double, bpm: Double, beatsPerBar: Int = 4): Int {
            val exact = seconds * bpm / 60.0
            if (!exact.isFinite() || exact <= 1.0) return 1
            return beatsIn(beatsPerBar).minBy { abs(ln(it / exact)) }
        }
    }
}

/** Where the pads go: [cols] x [rows] pads of [padW] x [padH], the grid [gridW] x [gridH] at the bottom of the room. */
data class PadGrid(val cols: Int, val rows: Int, val padW: Float, val padH: Float, val gridW: Float, val gridH: Float)

/**
 * The live pads' grid for [count] pads in a room [w] x [h] with [gap] between pads (any unit):
 * 2, 3 or 4 columns in full rows (a single row when that is all that fits), each pad square or a
 * little wide (at most [LivePads.MAX_WIDE] : 1), never taller than wide; the columns giving the
 * biggest pads win. The room left over stays above (the pads under the thumb).
 */
fun padGrid(count: Int, w: Float, h: Float, gap: Float): PadGrid {
    val n = count.coerceIn(1, LivePads.MAX)
    val options = LivePads.COLUMNS.filter { n % it == 0 && it <= n }.ifEmpty { listOf(n.coerceAtMost(4)) }
    return options.map { cols ->
        val rows = (n + cols - 1) / cols
        var padW = ((w - gap * (cols - 1)) / cols).coerceAtLeast(1f)
        val roomH = ((h - gap * (rows - 1)) / rows).coerceAtLeast(1f)
        // Never taller than wide; never wider than MAX_WIDE: then narrower, centred.
        var padH = minOf(padW, roomH)
        if (padW > padH * LivePads.MAX_WIDE) padW = padH * LivePads.MAX_WIDE
        padH = minOf(padH, padW)
        PadGrid(cols, rows, padW, padH, padW * cols + gap * (cols - 1), padH * rows + gap * (rows - 1))
    }.maxWith(compareBy<PadGrid> { it.padW * it.padH }.thenBy { -it.cols })
}

/** Every sample file the project uses (drum pads of every scene, live pads and the ones the last performance kept, audio clips, sampled instruments). */
val Project.sampleFiles: Set<String> get() =
    (allScenes.flatMap { s -> s.drums.lanes.flatMap { it.sample?.files.orEmpty() } } +
        drums.lanes.flatMap { it.sample?.files.orEmpty() } + live.all.mapNotNull { it?.file } + padLive.take?.clips?.values.orEmpty().map { it.file } + remix.cells.map { it.file } +
        audioTracks.mapNotNull { it.clip?.file } + allTrackSounds.mapNotNull { it.sampled.file }).toSet()

/**
 * The project without the sounds [files] (missing from an imported .zip): a drum pad goes back to
 * its kit sound, a live pad or an audio clip goes empty, a sampled track keeps its notes and plays
 * its synth until a sound is chosen again.
 */
fun Project.withoutSounds(files: Set<String>): Project {
    if (files.isEmpty()) return this
    fun DrumPattern.cleaned() = copy(lanes = lanes.map { lane ->
        when {
            lane.sample?.file?.let { it in files } == true -> lane.copy(sample = null)
            lane.sample?.layers?.any { it.file in files } == true -> lane.copy(sample = lane.sample.copy(layers = lane.sample.layers.filter { it.file !in files }))
            else -> lane
        }
    })
    fun SampledPatch.cleaned() = if (file?.let { it in files } == true) copy(file = null, name = "") else this
    return copy(
        drums = drums.cleaned(),
        scenes = scenes.map { it.copy(drums = it.drums.cleaned()) },
        live = live.copy(clips = live.clips.map { c -> c?.takeIf { it.file !in files } }, more = live.more.map { c -> c?.takeIf { it.file !in files } }),
        // The pad stays among those the performance played: « Pistes séparées » says its name.
        padLive = padLive.copy(take = padLive.take?.let { r -> r.copy(clips = r.clips.filterValues { it.file !in files }) }),
        remix = remix.copy(cells = remix.cells.filter { it.file !in files }),
        // C18T-N4: a version of the song kept its own passages and pads: it no longer asks for the sounds taken out.
        songVersions = songVersions.map { v ->
            v.copy(passages = v.passages?.filter { it.file !in files }, scenes = v.scenes.map { it.copy(drums = it.drums.cleaned()) })
        },
        audioTracks = audioTracks.map { t ->
            t.mapTakes { c -> c.takeIf { it.file !in files } }
        },
        sampled = sampled.cleaned(),
        tracks = tracks.map { it.copy(sampled = it.sampled.cleaned(), layers = it.layers.map { l -> l.copy(sound = l.sound.copy(sampled = l.sound.sampled.cleaned())) }) },
        synthLayers = synthLayers.map { l -> l.copy(sound = l.sound.copy(sampled = l.sound.sampled.cleaned())) },
    ).sanitized()
}
