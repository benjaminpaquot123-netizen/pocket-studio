package com.pocketstudio.model

/**
 * Phase 37, « Geler la piste »: an instrument track rendered once to audio, offline, over the whole
 * song, and played from an audio track ([AudioTrack.frozenFrom]) instead of its synth: its notes
 * stay silent in the song parts (the CPU its sound took is saved) and are kept, untouched, so
 * « Dégeler » brings the track back as it was. A part played on its own (outside the song) still
 * plays the notes: the frozen sound only plays with the song.
 */
object Freeze {
    /**
     * The longest song a track can be frozen over: 7 minutes (techno and bass music run 5 to 6). Its
     * sound is mono past [STEREO_SECONDS], like an audio track's: 7 minutes is 81 MB of memory.
     */
    const val MAX_SECONDS = 420

    /** A frozen sound up to this long stays in stereo (2 minutes: 46 MB). */
    const val STEREO_SECONDS = 120

    /** A song of [seconds] can be frozen. */
    fun fits(seconds: Double): Boolean = seconds <= MAX_SECONDS

    /** The frozen sound of a song of [seconds] is kept (and rendered) in mono. */
    fun mono(seconds: Double): Boolean = seconds > STEREO_SECONDS

    /** The longest a frozen sound goes on after the song (a whole number of seconds: AudioTracks.cpp). */
    const val MAX_TAIL_SECONDS = 8

    /** Under this (-60 dB) the end of a last note is over. */
    private const val SILENCE = 0.001f

    /**
     * The last frames of a frozen sound, then its seconds after the song, times [TAIL_UNIT] (-113 dB at most): the engine
     * reads them (AudioTracks.cpp), by their ratios: « Normaliser » does not wipe them.
     */
    private val TAIL_MARK = intArrayOf(3, 1, 4, 1, 5, 9, 2, 6)
    private const val TAIL_UNIT = 1f / 4194304f

    /** Past this, the end is kept in full: a sound of minutes held twice would run a phone out of memory. */
    private const val TRIMMED_SONG_SECONDS = 60

    /**
     * [data] (interleaved, [frames] of song at [rate] then [MAX_TAIL_SECONDS]) without the silence at its end: the last
     * note's ring stays whole, up to the next whole second (one at least), and always ends in silence: one longer than
     * that goes down over its last second. A long song keeps them all ([data] itself, changed in place), or the
     * one second it was rendered with again ([endsWithinASecond]).
     * A sound of another length is left as it is.
     */
    fun withoutSilence(data: FloatArray, frames: Long, channels: Int, rate: Int): FloatArray {
        if (data.size.toLong() == (frames + rate) * channels) return data.also { mark(it, 1, channels) }
        if (data.size.toLong() != (frames + MAX_TAIL_SECONDS.toLong() * rate) * channels) return data
        val second = rate * channels
        val long = isLong(frames, rate)
        val seconds = if (long) MAX_TAIL_SECONDS else ringing(data, frames, channels, rate)
        val out = if (long) data else data.copyOf((frames * channels + seconds.toLong() * second).toInt())
        if (seconds == MAX_TAIL_SECONDS) {
            val from = out.size - second
            for (i in from until out.size) out[i] *= (out.size - 1 - i) / channels / rate.toFloat()
        }
        mark(out, seconds, channels)
        return out
    }

    /** A long song (as [withoutSilence] takes it) with nothing to hear past its first second: rendered again with that one alone. */
    fun endsWithinASecond(data: FloatArray, frames: Long, channels: Int, rate: Int): Boolean =
        isLong(frames, rate) && data.size.toLong() == (frames + MAX_TAIL_SECONDS.toLong() * rate) * channels && ringing(data, frames, channels, rate) == 1

    private fun isLong(frames: Long, rate: Int) = frames > TRIMMED_SONG_SECONDS.toLong() * rate

    /** The whole seconds the last note rings after the song, 10 ms of silence at least after it. */
    private fun ringing(data: FloatArray, frames: Long, channels: Int, rate: Int): Int {
        val song = frames * channels
        val second = rate * channels
        var last = data.size - 1
        while (last >= song && kotlin.math.abs(data[last]) < SILENCE) last--
        return ((last - song + second + second / 100) / second).toInt().coerceIn(1, MAX_TAIL_SECONDS)
    }

    private fun mark(out: FloatArray, seconds: Int, channels: Int) {
        for (c in 1..channels) {
            out[out.size - c] = seconds * TAIL_UNIT
            for (i in TAIL_MARK.indices) out[out.size - c - (TAIL_MARK.size - i) * channels] = TAIL_MARK[i] * TAIL_UNIT
        }
    }

    /** The audio track holding track [id]'s frozen sound, or null when it is not frozen. */
    fun audioOf(p: Project, id: Int): AudioTrack? =
        p.audioTracks.firstOrNull { it.frozenFrom == id && it.clip != null }?.takeIf { p.instrumentTracks.any { t -> t.id == id } }

    fun isFrozen(p: Project, id: Int): Boolean = audioOf(p, id) != null

    /** The ids of the frozen instrument tracks. */
    fun frozenIds(p: Project): Set<Int> = p.audioTracks.mapNotNull { t -> t.frozenFrom?.takeIf { t.clip != null && p.instrumentTracks.any { it.id == t.frozenFrom } } }.toSet()

    /** The part keys silenced in a song part because their sound plays frozen. */
    fun mutedKeys(p: Project): Set<String> = frozenIds(p).map { SongPart.inst(it) }.toSet()

    /**
     * What track [id]'s frozen sound depends on: the song, the tempo and metre, its notes in every
     * scene, its sound and its strip. A frozen track whose signature changed no longer matches.
     */
    fun signature(p: Project, id: Int): Int {
        val t = p.track(id)
        val notes = p.allScenes.map { s -> if (id == 0) s.synthNotes else s.trackNotes[id] }
        // From the text of the values, not their hashCode(): an enum's (the arpeggio's mode) changes
        // with every launch of the app, a frozen track would never be up to date again.
        // G1b: its layers too, only when it has some (a track frozen before them stays up to date). The
        // synth's settings appended since (« des basses qui tapent ») count only off their defaults.
        return (listOf(p.song, p.tempoBpm, p.swing, p.beatsPerBar, notes, SynthPatch.beforeBassParams(t.synth), t.plaits, t.instrument, t.sampled, t.engine,
            t.multi, t.voice808,
            p.mixer.channels.getOrNull(InstrumentTrack.mixerChannel(id)), p.automation.filter { it.target.ch == InstrumentTrack.mixerChannel(id) }) +
            // (their names and roles change nothing heard)
            listOfNotNull(t.layers.takeIf { it.isNotEmpty() }?.map { it.copy(label = "", role = "") })).toString().hashCode()
    }

    /**
     * The rest of what the frozen sound of track [id] depends on, apart from [signature] so that a track
     * frozen before it was noted stays up to date: how long each part lasts (C18-rythme-323) and, only
     * when the track ducks, what it ducks under and by how much (C18-rythme-459).
     */
    fun context(p: Project, id: Int): Int = listOf(p.song.map { p.partSteps(it) }, ducking(p, id)).toString().hashCode()

    /** The key track [id] ducks under, its hits in every scene and the bus's depth; null when nothing makes it duck. */
    private fun ducking(p: Project, id: Int): List<Any?>? {
        val ch = InstrumentTrack.mixerChannel(id)
        val key = p.mixer.heardSidechainKey
        if (key < 0) return null
        val bus = p.mixer.musicBus?.takeIf { ch in it.members && (it.depth > 0f || it.lowDepth > 0f) }
        val pump = p.mixer.channels.getOrNull(ch)?.inserts.orEmpty().any { it.reactsToTheKick }
        if (bus == null && !pump) return null
        val track = p.instrumentTracks.firstOrNull { InstrumentTrack.mixerChannel(it.id) == key }?.id
        val hits = p.allScenes.map { s ->
            val lane = s.drums.lanes.getOrNull(key - Mixer.padChannel(0))?.takeIf { Mixer.isPad(key) }
            when {
                lane != null -> listOf(lane.hits.toSortedMap(), lane.loopSteps(s.drums.steps))
                track == null -> null
                track == 0 -> s.synthNotes
                else -> s.trackNotes[track]
            }
        }
        return listOf(key, bus?.let { listOf(it.depth, it.lowDepth, it.release, it.returns) }, hits)
    }

    /** Track [id] is frozen but the song (or the track) changed since: « regèle-la ». */
    fun isStale(p: Project, id: Int): Boolean {
        val audio = audioOf(p, id) ?: return false
        // « Seule » changes nothing in the frozen sound (the render leaves it out), and went to its strip ([frozen]).
        val ch = InstrumentTrack.mixerChannel(id)
        val same = audio.frozenSignature == signature(p, id) ||
            audio.frozenSignature == signature(p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(solo = !c.solo) else c })), id)
        return !same || (audio.frozenContext != null && audio.frozenContext != context(p, id))
    }

    /**
     * Track [id] frozen into a new audio track named [name], its sound [file] ([seconds] long) a song
     * clip from the song's start; null when every audio track is taken or there is no song. Muted or
     * heard alone, it stays so (C18-rythme-343): its strip starts with the track's « Couper » and « Seule ».
     */
    fun frozen(p: Project, id: Int, file: String, seconds: Double, name: String): Project? {
        if (p.song.isEmpty() || isFrozen(p, id) || p.instrumentTracks.none { it.id == id }) return null
        val grown = p.addAudioTrack(name.takeWhole(InstrumentTrack.MAX_NAME)) ?: return null
        val audio = grown.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }
        val track = p.track(id)
        return grown.withSwitchesMoved(InstrumentTrack.mixerChannel(id), AudioTrack.mixerChannel(audio.id)).withAudioTrack(
            audio.copy(
                color = track.color,
                clip = AudioClip(file, DefaultNames.fitted(name, PadSample.MAX_NAME), seconds, start = 0, song = true, bpm = p.tempoBpm),
                frozenFrom = id,
                frozenSignature = signature(p, id),
                frozenContext = context(p, id),
            ),
        )
    }

    /** « Dégeler »: the audio track of track [id]'s frozen sound goes; its notes play again, muted or alone as that sound was. */
    fun unfrozen(p: Project, id: Int): Project {
        val audio = audioOf(p, id) ?: return p
        return p.withSwitchesBack(audio, id).removeAudioTrack(audio.id)
    }

    /**
     * The sound of audio track [audioId] about to be replaced, or taken off ([emptied]): no longer an instrument's frozen
     * sound, so that instrument plays its notes again, muted or alone as that sound was (C18-remix-158). « Seule » stays on
     * the track too when a new sound comes (both are heard); an emptied track keeps neither switch.
     */
    fun released(p: Project, audioId: Int, emptied: Boolean): Project {
        val audio = p.audioTracks.firstOrNull { it.id == audioId } ?: return p
        val from = audio.frozenFrom ?: return p
        val strip = AudioTrack.mixerChannel(audioId)
        val was = p.mixer.channels.getOrNull(strip)
        val moved = p.withSwitchesBack(audio, from)
        return moved.copy(mixer = moved.mixer.copy(channels = moved.mixer.channels.mapIndexed { i, c ->
            if (i != strip || was == null) c else if (emptied) c.copy(mute = false, solo = false) else c.copy(mute = was.mute, solo = was.solo)
        })).withAudioTrack(audio.copy(frozenFrom = null, frozenSignature = 0, frozenContext = null))
    }

    /**
     * The switches of frozen sound [audio] back on instrument [id]. S-74-11: the versions before [AudioTrack.frozenContext]
     * left the track's own « Couper » and « Seule » on it: they are still its own.
     */
    private fun Project.withSwitchesBack(audio: AudioTrack, id: Int): Project {
        val ch = InstrumentTrack.mixerChannel(id)
        val left = mixer.channels.getOrNull(ch)?.takeIf { audio.frozenContext == null }
        val moved = withSwitchesMoved(AudioTrack.mixerChannel(audio.id), ch)
        if (left == null || !(left.mute || left.solo)) return moved
        return moved.copy(mixer = moved.mixer.copy(channels = moved.mixer.channels.mapIndexed { i, c ->
            if (i == ch) c.copy(mute = c.mute || left.mute, solo = c.solo || left.solo) else c
        }))
    }

    /** Strip [to] muted and heard alone as strip [from] is; « Seule » leaves [from]: one switch to turn off, never a second one hidden. */
    private fun Project.withSwitchesMoved(from: Int, to: Int): Project {
        val strip = mixer.channels.getOrNull(from) ?: return this
        return copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c ->
            when (i) {
                to -> c.copy(mute = strip.mute, solo = strip.solo)
                from -> c.copy(solo = false)
                else -> c
            }
        }))
    }
}

/**
 * Phase 37: [lane] (a song lane with a point per beat) back to a point per bar: each bar keeps its
 * first point drawn (the finer points between are dropped; Annuler brings them back).
 */
fun perBar(lane: AutomationLane, beatsPerBar: Int): AutomationLane {
    if (!lane.songPerBeat) return lane
    val beats = beatsPerBar.coerceAtLeast(1)
    val bars = lane.songValues.chunked(beats).map { bar -> bar.firstOrNull { it != null } }.take(AutomationLane.MAX_SONG_BARS)
    return lane.copy(songPerBeat = false, songValues = bars.dropLastWhile { it == null }, songJumps = lane.songJumps.map { it / beats }.distinct().filter { it < bars.size })
}

/**
 * Phase 37: where each part of the song starts, in bars, with its name (« A · Intro »), for the
 * automation curves drawn along the song.
 */
fun Project.partMarks(): List<Pair<Int, String>> {
    var bar = 0
    return song.map { part ->
        val mark = bar to sceneTitle(part.scene)
        bar += (partSteps(part) + stepsPerBar - 1) / stepsPerBar
        mark
    }
}
