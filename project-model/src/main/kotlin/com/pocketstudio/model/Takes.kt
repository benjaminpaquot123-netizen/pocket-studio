package com.pocketstudio.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Where a microphone take was recorded from: step [from] of the scene, or of the song when [song]. */
data class TakeAnchor(val song: Boolean = false, val from: Int = 0)

/** The most a voice starts ahead of the « 1 » of its part (an anacrusis): two beats, in sixteenths. */
const val LEAD_IN_STEPS = 8

/**
 * Where the clip of a take recorded from [anchor] starts (scene [scene] shown). A retake keeps the
 * start of the clip it replaces ([previous]: the same passage, not before the recording began):
 * what was recorded before that step is then cut ([TakeAnchor.from] to the start). Another part's
 * take cuts nothing (C18-remix-182).
 */
fun Project.takeStart(previous: AudioClip?, anchor: TakeAnchor, scene: Int): Int =
    if (previous != null && samePassage(previous, anchor, scene) && previous.start >= anchor.from) previous.start else anchor.from

/** A take from [anchor] (scene [scene] shown) sings again what [clip] holds: the same part of the song, or a part of its scene. */
fun Project.samePassage(clip: AudioClip, anchor: TakeAnchor, scene: Int): Boolean =
    if (anchor.song) clip.song && partOf(clip) == partAt(anchor.from) else !clip.song && clip.belongsTo(scene)

/**
 * The song part [clip] is the voice of: the one it starts in, or the next one when it only starts
 * ahead of its « 1 » (inside the part before, at most [LEAD_IN_STEPS] from its end, and sung past it).
 */
private fun Project.partOf(clip: AudioClip): Int {
    val part = partAt(clip.start)
    if (part < 0 || part >= song.lastIndex) return part
    val next = songStepOf(part + 1)
    val ahead = next - clip.start
    val sung = clip.steps(clip.bpm.takeIf { it > 0.0 } ?: tempoBpm)
    return if (clip.start > songStepOf(part) && ahead in 1..LEAD_IN_STEPS && sung > ahead) part + 1 else part
}

/** A passage sung again (« Refaire mes. 5-8 »): steps [from] until [until] of [clip], as it was when the take began. */
@Serializable
data class PunchIn(val clip: AudioClip, val from: Int, val until: Int)

/**
 * A finished microphone take, its sound file already in the project's `samples/`, waiting to be
 * put on audio track [track]. It is written next to the project ([PendingTakes]) before the app
 * puts it on the track, so a take survives the app being closed in the middle.
 */
@Serializable
data class PendingTake(
    val track: Int,
    val file: String,
    val name: String,
    val seconds: Double,
    /** The tempo it was recorded at. */
    val bpm: Double,
    /** A song clip (from "Tout le morceau"), else a scene clip. */
    val song: Boolean = false,
    /** Its first step (see [takeStart]). */
    val start: Int = 0,
    /** The clip file the track had when the take began (null: none): the take only replaces that one. */
    val replaces: String? = null,
    /** A scene take: the scene it was recorded on (it plays in that scene's parts only). */
    val scene: Int? = null,
    /** A passage sung again: only its bars go into the voice, which stays whole (C18-remix-196). */
    val punch: PunchIn? = null,
    /** The voice with that passage in it, once written: a project that holds it has the take. */
    val spliced: String? = null,
)

/**
 * [take] on its track: a retake keeps the previous clip's volume, fades, start and « Décaler la
 * prise » (its manual part, [AudioClip.manualOffsetMs]); only what depends on its length (the loop, the seconds) and its tempo are new. A new
 * scene take plays once per part. Nothing changes when the take is already there, or when the
 * track has moved on since the take began (another clip than [PendingTake.replaces]: a newer take
 * is never replaced by an older one); a track removed meanwhile comes back.
 */
fun Project.withTake(take: PendingTake): Project {
    if (take.track !in 0 until AudioTrack.MAX) return this
    var p = this
    if (p.audioTracks.none { it.id == take.track }) {
        val color = (0 until InstrumentTrack.COLORS).firstOrNull { c -> p.instrumentTracks.none { it.color == c } && p.audioTracks.none { it.color == c } } ?: 0
        p = p.copy(audioTracks = (p.audioTracks + AudioTrack(take.track, voiceName(p), color)).sortedBy { it.id })
    }
    val track = p.audioTracks.first { it.id == take.track }
    val previous = track.clip
    if (previous?.file == take.file) return p
    // Bars sung again that go into no voice ([passageBase]: over a loop stretched to the tempo): what the
    // track plays stays, whatever it is by now, and they wait in « Prises ».
    if (previous != null && take.punch != null) return p.withKeptTake(take)
    if (previous != null && previous.file != take.replaces) return this
    val sameAnchor = previous != null && previous.song == take.song
    val bars = AudioClip.barsFor(take.seconds, take.bpm, beatsPerBar)
    val home = if (take.song) null else take.scene
    val (heard, instead) = if (home == null) p to null else p.broughtHome(take.track, home, previous)
    val clip = (previous ?: AudioClip(take.file, take.name)).copy(
        file = take.file,
        name = take.name,
        seconds = take.seconds,
        start = take.start,
        song = take.song,
        loopSteps = bars * stepsPerBar,
        once = if (sameAnchor) previous!!.once else !take.song,
        bpm = take.bpm,
        scene = home,
        instead = instead ?: previous?.instead?.takeIf { previous.scene == home },
        // « Décaler la prise » corrects the latency: the new take needs it too. What a cut of the
        // old take left in its offset belonged to that recording only.
        offsetMs = previous?.manualOffsetMs ?: 0f,
        nudgeMs = null,
        // C18-rythme-326: a voice keeps its speed, even in the place of a loop that followed the tempo.
        fit = false,
        // n° 18 (round 2): « Prise 3 », after every take the track keeps.
        take = track.nextTake(),
    )
    // The take it replaces stays one touch away (« Prise précédente »), the older ones in the take picker.
    val kept = if (previous != null) listOf(previous) + track.otherTakes else track.otherTakes
    // A take on a frozen track's audio is a take: no longer the frozen sound (the notes play again).
    return heard.withAudioTrack(track.copy(clip = clip, previous = kept.firstOrNull(), older = kept.drop(1), frozenFrom = null, frozenSignature = 0, frozenContext = null))
}

/**
 * The take [take] would push out of its track's takes ([AudioTrack.MAX_TAKES] are kept, the one
 * playing included): the oldest, or null when there is room (or the take would not go on).
 */
fun Project.takeForgets(take: PendingTake): AudioClip? {
    val track = audioTracks.firstOrNull { it.id == take.track } ?: return null
    val previous = track.clip ?: return null
    if (previous.file == take.file || previous.file != take.replaces) return null
    val kept = listOf(previous) + track.otherTakes
    return kept.getOrNull(AudioTrack.MAX_TAKES - 1)
}

/** The take a passage sung again on track [id] would push out of its takes (null: there is room). */
fun Project.passageForgets(id: Int): AudioClip? {
    val track = audioTracks.firstOrNull { it.id == id } ?: return null
    return (listOfNotNull(track.clip) + track.otherTakes).getOrNull(AudioTrack.MAX_TAKES - 1)
}

/**
 * The recording the passage of [take] goes into: the clip playing when it is the one that was sung
 * again (set otherwise, or its sound edited in place, meanwhile), else that one as it was (another
 * sound took its place, or the track was emptied). Null without its track, for a plain take, or over a
 * loop stretched to the tempo: its file is at another speed than what was sung.
 */
fun Project.passageBase(take: PendingTake): AudioClip? {
    val sung = take.punch?.clip ?: return null
    val track = audioTracks.firstOrNull { it.id == take.track } ?: return null
    return (track.clip?.takeIf { it.isStill(sung) } ?: sung).takeIf { !it.stretchedAt(take.bpm) }
}

/** It plays stretched in a project at [projectBpm], by more than a hair: its file and what is heard are at two speeds. */
private fun AudioClip.stretchedAt(projectBpm: Double): Boolean = follows && AutoTempo.needsFit(bpm, projectBpm)

/** The same recording as [other], from the same moment to the same moment (its sound may have been normalised). */
private fun AudioClip.isStill(other: AudioClip): Boolean =
    file == other.file || (take == other.take && name == other.name && song == other.song && kotlin.math.abs(seconds - other.seconds) < 0.01)

/**
 * The passage of [take] in its track's voice: [file] ([seconds] long) is [base] ([passageBase]) with
 * its bars sung again, and starts [leadSeconds] before it. The clip playing is kept first in the takes.
 */
fun Project.withPassage(take: PendingTake, base: AudioClip, file: String, seconds: Double, leadSeconds: Double): Project {
    val track = audioTracks.firstOrNull { it.id == take.track } ?: return this
    val kept = listOfNotNull(track.clip) + track.otherTakes
    // Round 2, n° 18: the passage sung again is a take of its own, numbered after the others.
    // V1-231: named as sung again, not as the take it completes. S-74-9: a voice keeps its speed, in a loop
    // that followed the tempo too (as a whole take put in its place, [withTake]).
    val clip = base.placedFor(take, leadSeconds).copy(file = file, name = take.name, seconds = seconds, take = track.nextTake(), fit = false)
        .startedEarlier(leadSeconds, take.bpm, stepsPerBar, take.punch)
    return withAudioTrack(track.copy(clip = clip, previous = kept.firstOrNull(), older = kept.drop(1)))
}

/**
 * The voice where its bars sung again can go: moved during [take] so near the start that what was put before
 * it ([leadSeconds]) has no room (« Commence à la mesure 1 »), it is where it was when they were sung, else
 * the whole would be heard late (S-02-1). Moved anywhere else, it keeps its new place.
 */
private fun AudioClip.placedFor(take: PendingTake, leadSeconds: Double): AudioClip {
    val sung = take.punch?.clip ?: return this
    if (leadSeconds <= 0.0 || take.bpm <= 0.0 || song != sung.song) return this
    val begins = start * 15_000.0 / take.bpm + offsetMs - leadSeconds * 1000.0
    return if (begins >= -AudioClip.MAX_OFFSET_MS) this else copy(start = sung.start, offsetMs = sung.offsetMs, nudgeMs = sung.nudgeMs)
}

/**
 * The clip once its sound begins [leadSeconds] earlier (a bar sung again before its first word): what
 * it held stays where it was heard. As [AudioClip.afterCutStart]: whole eighths, then the offset.
 */
private fun AudioClip.startedEarlier(leadSeconds: Double, bpm: Double, stepsPerBar: Int, punch: PunchIn?): AudioClip {
    if (leadSeconds <= 0.0 || bpm <= 0.0) return this
    val stepMs = 15_000.0 / bpm
    val total = offsetMs - leadSeconds * 1000.0
    fun startBy(grid: Int) = (start + Math.round(total / (grid * stepMs)).toInt() * grid).coerceAtLeast(0)
    fun rest(at: Int) = total - (at - start) * stepMs
    // Slow songs: the offset does not reach half an eighth, a sixteenth then.
    val at = startBy(2).takeIf { kotlin.math.abs(rest(it)) <= AudioClip.MAX_OFFSET_MS } ?: startBy(1)
    val before = start - at
    // N-02-1: a loop begun inside the bar sung again keeps its length, its turns come back at the same distance.
    val sameLoop = !once && punch != null && start < punch.until
    return copy(
        start = at, offsetMs = rest(at).toFloat(), nudgeMs = manualOffsetMs,
        // Else the loop holds the steps added, in whole bars; an offset taken up adds none.
        loopSteps = if (song || before <= 0 || sameLoop) loopSteps else (loopSteps + before + stepsPerBar - 1) / stepsPerBar * stepsPerBar,
    )
}

/**
 * [take] kept among its track's other takes when it is not on it: the voice playing stays (a newer
 * take, a passage that cannot be put in). On an empty track, it plays.
 */
fun Project.withKeptTake(take: PendingTake): Project {
    val track = audioTracks.firstOrNull { it.id == take.track }
    val playing = track?.clip ?: return withTake(take)
    if (playing.file == take.file || track.otherTakes.any { it.file == take.file }) return this
    val alone = withAudioTrack(track.copy(clip = null)).withTake(take).audioTracks.first { it.id == take.track }.clip ?: return this
    // Numbered after every take of the track, the one playing included.
    val kept = listOf(alone.copy(take = track.nextTake())) + track.otherTakes
    return withAudioTrack(track.copy(previous = kept.first(), older = kept.drop(1)))
}

/** The name of an audio track made for a voice: « Voix », then « Voix 2 »… (saved in French). */
fun voiceName(p: Project): String {
    val names = p.audioTracks.map { it.name }.toSet()
    return (listOf("Voix") + (2..AudioTrack.MAX + 1).map { "Voix $it" }).first { it !in names }
}

/**
 * The audio track the top bar's ● records the microphone on, for a take from [anchor] (scene
 * [scene] shown): the track recorded on last ([last]) when it is empty or its clip is the same
 * passage (a retake), else an empty track. Never another passage's take: null when a track must
 * be added for it (or none can be: all four hold a take).
 */
fun Project.micTrackFor(last: Int?, anchor: TakeAnchor, scene: Int): Int? {
    audioTracks.firstOrNull { it.id == last }?.let { t -> if (t.clip == null || samePassage(t.clip, anchor, scene)) return t.id }
    return audioTracks.firstOrNull { it.clip == null }?.id
}

/** The song part playing at song step [step] (the last one past the end; -1 without a song). */
fun Project.partAt(step: Int): Int {
    if (song.isEmpty()) return -1
    var at = 0
    song.forEachIndexed { i, part ->
        at += partSteps(part)
        if (step < at) return i
    }
    return song.lastIndex
}

/** Takes not yet on their track, one small file each in `<project>/takes/`. Blocking (background). */
object PendingTakes {
    const val DIR = "takes"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /** Written atomically: a crash leaves the old state or the new one, never half a file. */
    fun write(projectFolder: File, take: PendingTake) {
        val dir = File(projectFolder, DIR).apply { mkdirs() }
        val tmp = File(dir, "${take.file}.json.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(json.encodeToString(PendingTake.serializer(), take).toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        Files.move(tmp.toPath(), File(dir, "${take.file}.json").toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    /** Every waiting take whose sound file is there, oldest first. */
    fun read(projectFolder: File): List<PendingTake> {
        val files = File(projectFolder, DIR).listFiles { f -> f.name.endsWith(".json") } ?: return emptyList()
        return files.sortedBy { it.lastModified() }.mapNotNull { f ->
            runCatching { json.decodeFromString(PendingTake.serializer(), f.readText(Charsets.UTF_8)) }.getOrNull()
                ?.takeIf { PadSample(it.file, "").isSafe && File(projectFolder, "samples/${it.file}").exists() }
        }
    }

    /** The take of [file] is on its track and saved with the project. */
    fun remove(projectFolder: File, file: String) {
        File(File(projectFolder, DIR), "$file.json").delete()
    }

    /** [takes] forgotten (they are in the saved project); notes written since stay. */
    fun clear(projectFolder: File, takes: List<PendingTake>) {
        takes.forEach { remove(projectFolder, it.file) }
    }

    /** The sound files every note names (whether or not they are there yet): never cleaned up. */
    fun files(projectFolder: File): Set<String> {
        val notes = File(projectFolder, DIR).listFiles { f -> f.name.endsWith(".json") } ?: return emptySet()
        return notes.mapNotNull { f -> runCatching { json.decodeFromString(PendingTake.serializer(), f.readText(Charsets.UTF_8)) }.getOrNull() }
            .flatMap { listOfNotNull(it.file, it.spliced, it.punch?.clip?.file) }.toSet()
    }
}

/**
 * [take], read again as the project opens, on its track or in its takes (a newer take came before it: never lost). A few bars sung again
 * ([PendingTake.punch]) never take the whole voice's place: on their own, they go to its takes.
 */
fun Project.withWaitingTake(take: PendingTake): Project = (if (take.punch == null) withTake(take) else this).withKeptTake(take)

/**
 * The first take of audio track [track] (its clip, [file], replaced none): its volume set to
 * [gain] (the take brought to a usual voice level, AudioEdits.voiceLevelGain) and, when the
 * track's strip has no effect yet, « Voix claire » on it (a low cut and a gentle compressor:
 * the voice stays in front of the beat; 03 G2). Sends, macros and fader stay. Unchanged when
 * the track no longer plays [file].
 */
fun Project.withFirstTakeLevel(track: Int, file: String, gain: Float): Project {
    val t = audioTracks.firstOrNull { it.id == track } ?: return this
    val clip = t.clip?.takeIf { it.file == file } ?: return this
    val ch = AudioTrack.mixerChannel(track)
    val strip = mixer.channels.getOrNull(ch)
    val chain = FxPresets.byId(FxPresets.VOICE_CLEAR)
    val p = withAudioTrack(t.copy(clip = clip.copy(gain = gain.takeIf { it.isFinite() }?.coerceIn(0f, AudioClip.MAX_GAIN) ?: clip.gain)))
    if (strip == null || chain == null || strip.inserts.any { it.effect != EffectType.NONE }) return p
    val voiced = strip.copy(inserts = strip.withFx(chain).inserts).sanitized()
    return p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) voiced else c }))
}
