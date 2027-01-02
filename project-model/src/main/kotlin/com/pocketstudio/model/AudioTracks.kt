package com.pocketstudio.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * An audio track: one recorded or imported clip that plays in time with the song. A scene clip
 * starts on step [AudioClip.start] of the scene and comes back every [AudioClip.loopSteps] (or
 * once per part); a song clip ([AudioClip.song]) starts on a step of the song and plays once.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class AudioTrack(
    /** 0..[MAX]-1: its engine track and mixer channel (see [mixerChannel]). */
    val id: Int,
    val name: String,
    val color: Int = 0,
    val clip: AudioClip? = null,
    /**
     * « Prise précédente »: the clip a new take replaced (one level), kept on disk (not in memory)
     * so it can be brought back ([restorePreviousTake]).
     */
    val previous: AudioClip? = null,
    /**
     * The takes before [previous], newest first (« Prises » : the take picker), kept on disk like it.
     * Left out of the file when empty.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val older: List<AudioClip> = emptyList(),
    /**
     * Phase 37, « Geler la piste »: the instrument track this audio track is the frozen sound of
     * (its notes then stay silent in the song, « Dégeler » brings them back, see [Freeze]); null:
     * an ordinary audio track. Left out of the file when null.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val frozenFrom: Int? = null,
    /** What the frozen track was when it was rendered ([Freeze.signature]): the song changed since when it differs. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val frozenSignature: Int = 0,
    /**
     * What else its frozen sound was made with ([Freeze.context]: how long the parts last, the kick it
     * ducks under). Null (left out of the file): frozen before it was noted, never said changed for it.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val frozenContext: Int? = null,
) {
    /** Every take kept besides the one playing, newest first ([previous], then [older]). */
    val otherTakes: List<AudioClip> get() = listOfNotNull(previous) + older

    fun sanitized(): AudioTrack {
        val c = clip?.takeIf { PadSample(it.file, "").isSafe }?.sanitized()
        // Each sound file once, never the one playing; MAX_TAKES in all with it.
        val others = (listOfNotNull(previous) + older)
            .filter { PadSample(it.file, "").isSafe && it.file != c?.file }
            .distinctBy { it.file }
            .take(MAX_TAKES - 1)
            .map { it.sanitized() }
        return copy(
            name = name.takeWhole(InstrumentTrack.MAX_NAME).ifBlank { "Audio ${id + 1}" },
            color = color.coerceIn(0, InstrumentTrack.COLORS - 1),
            clip = c,
            previous = others.firstOrNull(),
            older = others.drop(1),
            frozenFrom = frozenFrom?.takeIf { it in 0 until InstrumentTrack.MAX },
        )
    }

    /**
     * Every take the track keeps (the one playing included) in a fixed order, oldest first, each with
     * the number it is shown with (« Prise 2 »): choosing one never moves them. Takes without a
     * number (saved before numbers, an imported sound) come first, by name then file.
     */
    fun takesInOrder(): List<Pair<AudioClip, Int>> {
        val all = (listOfNotNull(clip) + otherTakes).distinctBy { it.file }
        val unnumbered = all.filter { it.take <= 0 }.sortedWith(compareBy({ it.name }, { it.file }))
        return unnumbered.mapIndexed { i, c -> c to i + 1 } + all.filter { it.take > 0 }.sortedBy { it.take }.map { it to it.take }
    }

    /** The number of the next take recorded on this track: after every number shown ([takesInOrder]). */
    fun nextTake(): Int = ((takesInOrder().maxOfOrNull { it.second } ?: 0) + 1).coerceAtMost(AudioClip.MAX_TAKE_NUMBER)

    /** [transform] on the clip and every take kept. */
    fun mapTakes(transform: (AudioClip) -> AudioClip?): AudioTrack =
        copy(clip = clip?.let(transform), previous = previous?.let(transform), older = older.mapNotNull(transform))

    companion object {
        /** Eight (AudioTracks::kTracks): voice, doubles, ad-libs and frozen tracks. */
        const val MAX = 8
        /** Takes a track keeps (the one playing included): the take picker shows them all. */
        const val MAX_TAKES = 8

        /** The mixer channel of audio track [id] (NativeEngine.audioChannel): 12..15, then 32..35. */
        fun mixerChannel(id: Int) = if (id < 4) 12 + id else Mixer.FIRST_AUDIO2 + id - 4

        /** The audio track on mixer channel [ch], or null. */
        fun ofChannel(ch: Int): Int? = (0 until MAX).firstOrNull { mixerChannel(it) == ch }
    }
}

/** A clip of an audio track: a sound file of the project and how it plays. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class AudioClip(
    val file: String,
    val name: String,
    /** Seconds of sound (for the screen and the loop length). */
    val seconds: Double = 0.0,
    /** First step, in sixteenths from the scene start (from the song start for a [song] clip). */
    val start: Int = 0,
    /** It comes back every this many sixteenths (whole bars of the time signature). */
    val loopSteps: Int = 16,
    /** Linear, 0..[MAX_GAIN] (+12 dB: a quiet voice brought up, see the take's auto level). */
    val gain: Float = 1f,
    /** Fade in and out, in seconds. */
    val fadeIn: Float = 0f,
    val fadeOut: Float = 0.01f,
    /** A song clip: [start] is a step of the song; it plays once, straight across the parts. */
    val song: Boolean = false,
    /** A scene clip played once per part (and once per pass of its scene played alone), not looped. */
    val once: Boolean = false,
    /** « Décaler la prise »: later (> 0) or earlier (< 0), in milliseconds. */
    val offsetMs: Float = 0f,
    /** The tempo it was recorded at (0: unknown, an imported file). */
    val bpm: Double = 0.0,
    /**
     * A scene clip that belongs to scene [scene]: it plays only in the song parts of that scene
     * (and when that scene plays on its own). Null: in every part (older projects, an imported file).
     */
    val scene: Int? = null,
    /**
     * The part of [offsetMs] set by « Décaler la prise » (a latency correction, which a punch-in or a
     * retake must apply again), apart from what a cut left there ([afterCutStart], a real place in
     * time). Null: all of [offsetMs] (clips never cut, and every clip saved before it existed).
     * Left out of the file when null.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val nudgeMs: Float? = null,
    /**
     * Step 4e: a loop (from the library, on the Live grid) that follows the project's tempo live,
     * stretched from [bpm] ([AutoTempo.fittedFrames]). False (left out of the file): it keeps its
     * speed (a take: « Recaler sur le tempo »).
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val fit: Boolean = false,
    /**
     * Audit ultra round 2 (n° 18, seat B b: two « Prise 03:37 » whose order changed at each touch):
     * its number among its track's takes (« Prise 2 »), given once when it is recorded and never
     * changed ([AudioTrack.nextTake]); 0 (left out of the file): an imported sound, or a take saved
     * before numbers ([AudioTrack.takesInOrder] numbers those by their name).
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val take: Int = 0,
    /** Remix audit 1215, X7: the workshop piece's colour ([CutShelf.COLORS] of them, shown as the workshop shows it); 0: none. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val color: Int = 0,
    /**
     * C18T-68: sung on a variation whose part still played this track from another scene, it was brought
     * home ([broughtHome]); what the part played before, given back with that scene's take ([chooseTake]).
     * Left out of the file when null.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val instead: PlayedInstead? = null,
    /**
     * C18-live-16: a clip of every scene ([scene] null) stays silent in these ones (its cell emptied there).
     * Left out of the file when empty.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val notIn: Set<Int> = emptySet(),
) {
    /** It is stretched to the project's tempo. */
    val follows: Boolean get() = fit && !song && bpm > 0.0

    /** It plays stretched to [projectBpm]: it [follows], and the stretch reaches that far ([AutoTempo.canFit]). */
    fun stretchedTo(projectBpm: Double): Boolean = follows && AutoTempo.canFit(bpm, projectBpm)

    /** « Décaler la prise » as the user set it (see [nudgeMs]). */
    val manualOffsetMs: Float get() = nudgeMs ?: offsetMs

    /** « Décaler la prise » to [ms] in all: the change goes to the manual part too. */
    fun withOffset(ms: Float): AudioClip = copy(offsetMs = ms, nudgeMs = nudgeMs?.let { it + (ms - offsetMs) })

    /** [manualOffsetMs] in frames at [sampleRate]. */
    fun manualOffsetFrames(sampleRate: Int): Int = Math.round(manualOffsetMs / 1000.0 * sampleRate).toInt()

    fun sanitized(): AudioClip = copy(
        name = DefaultNames.fitted(name, PadSample.MAX_NAME),
        seconds = seconds.takeIf { it.isFinite() }?.coerceIn(0.0, 600.0) ?: 0.0,
        start = start.coerceIn(0, if (song) MAX_SONG_START else MAX_START),
        loopSteps = ((loopSteps.coerceIn(8, MAX_LOOP) + 3) / 4) * 4,
        gain = gain.takeIf { it.isFinite() }?.coerceIn(0f, MAX_GAIN) ?: 1f,
        fadeIn = fadeIn.takeIf { it.isFinite() }?.coerceIn(0f, 10f) ?: 0f,
        fadeOut = fadeOut.takeIf { it.isFinite() }?.coerceIn(0f, 10f) ?: 0f,
        offsetMs = offsetMs.takeIf { it.isFinite() }?.coerceIn(-MAX_OFFSET_MS, MAX_OFFSET_MS) ?: 0f,
        bpm = bpm.takeIf { it.isFinite() && it in 20.0..400.0 } ?: 0.0,
        scene = scene?.takeIf { !song && it in 0 until Scene.MAX },
        nudgeMs = nudgeMs?.takeIf { it.isFinite() }?.coerceIn(-MAX_OFFSET_MS, MAX_OFFSET_MS),
        take = take.coerceIn(0, MAX_TAKE_NUMBER),
        color = color.takeIf { it in 1..CutShelf.COLORS } ?: 0,
        notIn = if (song || scene != null) emptySet() else notIn.filter { it in 0 until Scene.MAX }.toSet(),
    )

    /** It sounds in the parts of [scene] (a song clip: wherever the song is). */
    fun belongsTo(scene: Int): Boolean = song || (if (this.scene == null) scene !in notIn else this.scene == scene)

    /**
     * The clip once the first [cutSeconds] of its sound are cut (« Garder la sélection »): what
     * remains stays where it was heard. The start moves by whole eighth notes (never onto a
     * swung sixteenth) at [projectBpm], the rest goes into « Décaler la prise ». A scene clip
     * never starts at or past its scene's end ([sceneSteps]): there it would never play, so a
     * cut that long keeps the clip's start and the kept sound starts there.
     * [cutSeconds] are the file's: a loop that follows the tempo is heard stretched, so is its cut (C18-rythme-379).
     */
    fun afterCutStart(cutSeconds: Double, projectBpm: Double, sceneSteps: Int = Int.MAX_VALUE): AudioClip {
        if (cutSeconds <= 0.0 || !cutSeconds.isFinite() || projectBpm <= 0.0) return this
        val eighthMs = 30_000.0 / projectBpm
        val heard = if (stretchedTo(projectBpm)) cutSeconds * bpm / projectBpm else cutSeconds
        val total = offsetMs + heard * 1000.0
        val eighths = Math.round(total / eighthMs).toInt()
        val max = if (song) MAX_SONG_START else MAX_START
        val newStart = (start + eighths * 2).coerceIn(0, max)
        if (!song && newStart >= sceneSteps) return this
        val rest = total - (newStart - start) / 2.0 * eighthMs
        // From now on the offset also holds the cut's rest: the manual part is noted on its own.
        return copy(start = newStart, offsetMs = rest.toFloat().coerceIn(-MAX_OFFSET_MS, MAX_OFFSET_MS), nudgeMs = manualOffsetMs)
    }

    /** Sixteenths it lasts in a project at [projectBpm] (rounded up): a loop stretched to it keeps its own (C18-rythme-22). */
    fun steps(projectBpm: Double): Int =
        kotlin.math.ceil(seconds * (if (stretchedTo(projectBpm)) bpm else projectBpm) / 15.0 - 1e-6).toInt().coerceAtLeast(1)

    /**
     * Steps of its sound already heard [step] steps after its scene began to play (0 before its start):
     * a part that carries on from the one before starts further in the take (C18-rythme-165).
     */
    fun playedBefore(step: Int): Int = when {
        step <= start -> 0
        once -> step - start
        else -> (step - start) % loopSteps.coerceAtLeast(1)
    }

    /**
     * The loop the engine plays it on. [sceneSteps]: the scene plays alone, that long (null: a
     * song part, where a "once" clip waits for the next part). A "once" clip played alone comes
     * back with its scene, after as many whole passes as it needs to be heard to its end.
     */
    fun engineLoopSteps(sceneSteps: Int?, tempo: Double): Int = when {
        song -> 0
        !once -> loopSteps
        sceneSteps == null -> 0
        else -> {
            val pass = sceneSteps.coerceAtLeast(1)
            ((start + steps(tempo) + pass - 1) / pass * pass).coerceIn(pass, ENGINE_MAX_LOOP)
        }
    }

    /** [offsetMs] in frames at [sampleRate]. */
    fun offsetFrames(sampleRate: Int): Int = Math.round(offsetMs / 1000.0 * sampleRate).toInt()

    /** True when it was recorded at another tempo than [projectBpm] and does not follow it (it no longer falls on the beat). */
    fun tempoDiffers(projectBpm: Double): Boolean = bpm > 0.0 && !stretchedTo(projectBpm) && kotlin.math.abs(bpm - projectBpm) >= 0.5

    /** The bar (1 = the first) it starts on, in [stepsPerBar]. */
    fun startBar(stepsPerBar: Int): Int = start / stepsPerBar.coerceAtLeast(1) + 1

    companion object {
        /**
         * The last step a clip outside the song may start on: what the engine loops on at most, less one. A piece
         * of bar 80 of the song keeps its bar (C18-remix-119; it was 1023, the end of bar 64).
         */
        const val MAX_START = 4095
        /** The first step of the last bar a clip outside the song may start on, in [stepsPerBar]: that bar is heard whole. */
        fun lastBarStart(stepsPerBar: Int): Int = stepsPerBar.coerceAtLeast(1).let { (ENGINE_MAX_LOOP / it - 1) * it }
        /** A take's number at most ([take]). */
        const val MAX_TAKE_NUMBER = 9999
        /** A song clip may start anywhere in the longest song (256 bars of 7/4). */
        const val MAX_SONG_START = 256 * 28
        /** 64 bars. */
        const val MAX_LOOP = 1024
        /** What the engine loops on at most (AudioTracks::LoopSteps). */
        const val ENGINE_MAX_LOOP = 4096
        /** A Bluetooth headset can lag by 200 ms and more. */
        const val MAX_OFFSET_MS = 300f
        /** The clip's volume at most (×4, +12 dB). */
        const val MAX_GAIN = 4f
        /** « Décaler la prise » moves by this much per touch (the fine buttons)… */
        const val OFFSET_STEP_MS = 5f
        /** …and by this much with the coarse ones. */
        const val OFFSET_BIG_STEP_MS = 50f

        /** The whole bars of [beatsPerBar] beats a clip of [seconds] lasts at [bpm] (at least one). */
        fun barsFor(seconds: Double, bpm: Double, beatsPerBar: Int = 4): Int {
            val bars = seconds * bpm / 60.0 / beatsPerBar
            if (!bars.isFinite() || bars <= 1.0) return 1
            // As many whole bars as the longest loop holds (C18-rythme-23: 51 in 5/4, never a cut one).
            return kotlin.math.ceil(bars - 0.02).toInt().coerceIn(1, MAX_LOOP / (beatsPerBar.coerceAtLeast(1) * 4))
        }
    }
}

/** A new audio track (or null when all eight exist), with a free id, a fresh mixer channel and a colour. */
fun Project.addAudioTrack(name: String? = null): Project? {
    val id = (0 until AudioTrack.MAX).firstOrNull { free -> audioTracks.none { it.id == free } } ?: return null
    val used = instrumentTracks.map { it.color } + audioTracks.map { it.color }
    val color = (0 until InstrumentTrack.COLORS).firstOrNull { it !in used } ?: (id % InstrumentTrack.COLORS)
    val ch = AudioTrack.mixerChannel(id)
    return copy(
        // Lot C02, CMA-87: never the name of a track still there (« Audio 2 » twice after the first was deleted).
        audioTracks = (audioTracks + AudioTrack(id, name ?: freeAudioName(), color)).sortedBy { it.id },
        mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) Channel() else c }),
    )
}

/** « Audio N » for a new track: from the count of tracks plus one, the first not taken by another track. */
private fun Project.freeAudioName(): String {
    val names = audioTracks.map { it.name }.toSet()
    return generateSequence(audioTracks.size + 1) { it + 1 }.map { "Audio $it" }.first { it !in names }
}

fun Project.removeAudioTrack(id: Int): Project {
    val ch = AudioTrack.mixerChannel(id)
    return copy(
        audioTracks = audioTracks.filterNot { it.id == id },
        // C18-live-84: the pads of a performance go with their track (its number is given again).
        padLive = if (padLive.take?.track == id) padLive.copy(take = null) else padLive,
        automation = automation.filterNot { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == ch },
        // Its strip back to neutral: a solo left on it would silence every other one.
        mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) Channel() else c }),
    )
}

fun Project.withAudioTrack(t: AudioTrack): Project = copy(audioTracks = audioTracks.map { if (it.id == t.id) t.sanitized() else it })

/**
 * The bar (counted from the start, rounded up) where the last audio clip heard in a loop export
 * ends: clips on tracks muted in the mixer or at zero volume, and song clips, do not count; 0 when none.
 */
fun Project.audioEndBars(): Int = audioTracks.maxOfOrNull { t ->
    val clip = t.clip ?: return@maxOfOrNull 0
    val strip = mixer.channels.getOrNull(AudioTrack.mixerChannel(t.id))
    // A song clip is silent in a loop export (see [audioPlays]).
    if (clip.song || !clip.belongsTo(scene) || clip.gain <= 0f || strip?.mute == true || (strip?.volume ?: 1f) <= 0f) return@maxOfOrNull 0
    val end = clip.start + clip.steps(tempoBpm) + kotlin.math.max(0, Math.round(clip.offsetMs / 1000.0 * tempoBpm / 15.0).toInt())
    (end + stepsPerBar - 1) / stepsPerBar
} ?: 0

/**
 * Audio track [id] sounds in song [part]; null: scene [scene] played on its own (live or a loop
 * export), where a song clip stays silent (it belongs to the song: it plays in song playback and
 * its export). A scene clip sounds only with its own scene ([AudioClip.scene]): the one the part
 * plays for this track.
 */
fun Project.audioPlays(id: Int, part: SongPart?, scene: Int = this.scene): Boolean {
    val clip = audioTracks.firstOrNull { it.id == id }?.clip
    if (part != null) return part.plays(SongPart.audio(id)) && clip?.belongsTo(part.sceneFor(SongPart.audio(id))) != false
    return clip?.song != true && clip?.belongsTo(scene) != false
}

/** Sound files kept for « Prise précédente » and the take picker only: on disk and in backups, not loaded. */
val Project.previousTakeFiles: Set<String> get() = audioTracks.flatMap { t -> t.otherTakes.map { it.file } }.toSet()

/** Audio track [id] gets back the take a new one replaced (and keeps that one as the previous). */
fun Project.restorePreviousTake(id: Int): Project = chooseTake(id, 0)

/**
 * Take [index] of [AudioTrack.otherTakes] plays on audio track [id]; the one it replaces becomes
 * the newest kept (« Prise précédente » : a second touch on it swaps them back). Unchanged when
 * there is no such take.
 */
fun Project.chooseTake(id: Int, index: Int): Project {
    val t = audioTracks.firstOrNull { it.id == id } ?: return this
    val others = t.otherTakes
    val chosen = others.getOrNull(index) ?: return this
    val kept = listOfNotNull(t.clip) + others.filterIndexed { i, _ -> i != index }
    // Another take on a frozen track's audio: no longer the frozen sound (the notes play again).
    return playedFor(t, chosen).withAudioTrack(t.copy(clip = chosen, previous = kept.firstOrNull(), older = kept.drop(1), frozenFrom = null, frozenSignature = 0, frozenContext = null))
}

/**
 * What the parts of a take's scene played before it was brought home ([AudioClip.instead]): the scene of
 * take number [take] of the track (its number, not its place: scenes move). [from]: for each of those
 * parts, in the song's order, the bar it carried on from ([SongPart.from]); -1: it played yet another
 * scene, where that take was silent.
 */
@Serializable
data class PlayedInstead(val take: Int, val from: List<Int>)

/**
 * A take just sung on scene [scene] is heard in its parts (C18T-68): when each of them plays audio
 * track [id] from another scene (a variation made from a part with a voice), they all play it from
 * their own again, from its start. One that already does: the others were set otherwise on purpose,
 * and stay so. [over]: the take it replaces.
 */
internal fun Project.broughtHome(id: Int, scene: Int, over: AudioClip?): Pair<Project, PlayedInstead?> {
    val key = SongPart.audio(id)
    val parts = song.filter { it.scene == scene }
    if (parts.isEmpty() || parts.any { it.sceneFor(key) == scene }) return this to null
    val home = song.map { if (it.scene == scene) it.withScene(key, scene) else it }
    val before = parts.map { if (it.sceneFor(key) == over?.scene) it.fromBars(key) else -1 }
    return copy(song = home) to over?.takeIf { before.any { from -> from >= 0 } }?.let { PlayedInstead(it.take, before) }
}

/** Audio track [track] going from the take playing to take [to]: the parts one of them was brought home in ([AudioClip.instead]) follow. */
private fun Project.playedFor(track: AudioTrack, to: AudioClip): Project {
    val key = SongPart.audio(track.id)
    // The scene the parts of [take] played before it was sung (null: they were not brought home for it).
    fun before(take: AudioClip?): Int? = take?.instead?.let { was ->
        (listOfNotNull(track.clip) + track.otherTakes).firstOrNull { it !== take && it.take == was.take }?.scene?.takeIf { it != take.scene }
    }
    val from = track.clip
    val back = before(from)?.takeIf { it == to.scene }
    val home = before(to)
    if (back == null && home == null) return this
    var nth = 0
    return copy(song = song.map { part ->
        when {
            back != null && part.scene == from?.scene -> {
                val bars = from.instead?.from.orEmpty().let { it.getOrNull(nth++) ?: 0 }
                if (key in part.play || bars < 0) part
                else part.withScene(key, back).let { if (bars == 0) it else it.copy(from = it.from + (key to bars)) }
            }
            home != null && part.scene == to.scene && part.play[key] == home -> part.withScene(key, part.scene)
            else -> part
        }
    })
}

/**
 * Owner (2026-11-04, a fix everywhere the same gap is): take [index] of [AudioTrack.otherTakes] left
 * out of « Prises » (an unwanted take); the one playing stays. Its file stays on disk while an undo
 * step can bring it back.
 */
fun Project.forgetTake(id: Int, index: Int): Project {
    val t = audioTracks.firstOrNull { it.id == id } ?: return this
    val others = t.otherTakes
    if (index !in others.indices) return this
    val kept = others.filterIndexed { i, _ -> i != index }
    return withAudioTrack(t.copy(previous = kept.firstOrNull(), older = kept.drop(1)))
}

/**
 * The start bars (1..[bars]) where the clip of track [id], placed in its part, is heard somewhere in the song
 * (C18-morceau-20). Not heard in the song wherever it starts, or no song: the bars of its own scene.
 */
fun Project.startBarsHeard(id: Int, bars: Int = 8): Set<Int> {
    val track = audioTracks.firstOrNull { it.id == id } ?: return emptySet()
    val clip = track.clip ?: return emptySet()
    val all = 1..bars
    val inSong = all.filter { bar ->
        withAudioTrack(track.copy(clip = clip.copy(start = (bar - 1) * stepsPerBar))).audioSpans(id).any { it.isNotEmpty() }
    }
    val own = sceneSteps(clip.scene ?: scene)
    return inSong.ifEmpty { all.filter { (it - 1) * stepsPerBar < own } }.toSet()
}

/**
 * Where audio track [id] is heard in each song part: for each part, the stretches (fractions
 * 0..1 of the part) where its clip sounds (empty: silent there, switched off or not its scene).
 */
fun Project.audioSpans(id: Int): List<List<ClosedFloatingPointRange<Float>>> {
    val clip = audioTracks.firstOrNull { it.id == id }?.clip ?: return song.map { emptyList() }
    val length = clip.steps(tempoBpm) + Math.round(clip.offsetMs / 1000.0 * tempoBpm / 15.0).toInt()
    var at = 0
    return song.map { part ->
        val steps = partSteps(part)
        val partStart = at
        at += steps
        if (steps <= 0 || !audioPlays(id, part)) return@map emptyList()
        // What the part before already played of it, when this one carries on (« Fill à la fin », C18-rythme-165).
        val carried = part.fromBars(SongPart.audio(id)) * stepsPerBar
        // Stretches in steps from the part's start, then as fractions.
        val stretches = when {
            clip.song -> listOf(clip.start - partStart to clip.start - partStart + length)
            clip.once -> listOf(clip.start - carried to clip.start - carried + length)
            else -> {
                val loop = clip.loopSteps.coerceAtLeast(1)
                val first = clip.start + ((carried - clip.start) / loop).coerceAtLeast(0) * loop - carried
                (first until steps step loop).take(256).map { it to it + minOf(length, loop) }
            }
        }
        stretches.mapNotNull { (a, b) ->
            val from = a.coerceIn(0, steps)
            val to = b.coerceIn(0, steps)
            if (to > from) from.toFloat() / steps..to.toFloat() / steps else null
        }
    }
}
