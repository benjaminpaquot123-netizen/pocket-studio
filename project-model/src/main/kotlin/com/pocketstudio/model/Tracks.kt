package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideChange
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.i18n.tr
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * An instrument track: a piano roll and its sound. Track 0 is the project's first synth track
 * (its sound and notes stay in the project's own fields, so older files load unchanged); tracks
 * 1..7 are added at will and live in [Project.tracks].
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class InstrumentTrack(
    /** 1..[MAX]-1 for an added track: its engine track and mixer channel (see [mixerChannel]). */
    val id: Int,
    val name: String,
    /** Index in the track colour palette. */
    val color: Int = 0,
    /** 0 = subtractive synth, 1 = Plaits, 2 = [sampled], 3 = [multi], 4 = the 808 ([voice808]) (an [instrument] still wins). */
    val engine: Int = 0,
    val synth: SynthPatch = SynthPatch(),
    val plaits: PlaitsPatch = PlaitsPatch(),
    val instrument: InstrumentChoice? = null,
    /** The current scene's notes (each scene keeps its own, see [Scene.trackNotes]). */
    val notes: NoteClip = NoteClip(),
    val sampled: SampledPatch = SampledPatch(),
    /**
     * Phase 37: its notes follow « Accords du morceau » (true), stay as written (false), or as the
     * project says (null: the assistant's tracks follow, the user's own stay; [ChordTrack.follows]).
     * Left out of the file when null.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val followChords: Boolean? = null,
    /** A downloaded multizone instrument (engine 3, phase 38); left out of the file when none. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val multi: MultiPatch = MultiPatch(),
    /** The 808's settings when the track plays it (engine 4, phase 38); left out of the file at its defaults. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val voice808: PadVoice = PadVoice(PadVoice.BASS_808),
    /**
     * G1b: the sounds stacked over its own ([TrackLayer], [Layers.MAX] at most), playing its notes.
     * Left out of the file when there are none: every track saved before has none and sounds as it did.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val layers: List<TrackLayer> = emptyList(),
    /**
     * Made by « Dupliquer » ([duplicateTrack]): it plays its own notes, whatever its name ([LinkedNotes]
     * ties only the tracks the assistant wrote). Absent in an older file: the link stays as it was.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val copied: Boolean = false,
) {
    fun sanitized(): InstrumentTrack = copy(
        layers = Layers.sanitize(layers),
        name = name.takeWhole(MAX_NAME).ifBlank { "Piste ${id + 1}" },
        color = color.coerceIn(0, COLORS - 1),
        engine = engine.coerceIn(0, ENGINE_808),
        synth = synth.sanitized(),
        plaits = plaits.sanitized(),
        instrument = instrument?.takeIf { it.bank in 0..128 && it.program in 0..127 },
        notes = notes.sanitized(),
        sampled = sampled.sanitized(),
        multi = multi.sanitized(),
        voice808 = voice808.copy(kind = PadVoice.BASS_808).sanitized(),
    )

    /** What the track's sound is, in a few words. */
    val soundLabel: String get() = instrument?.name ?: when (engine) {
        1 -> "Plaits"
        2 -> sampled.shownName.ifBlank { tr("Sample") }
        ENGINE_MULTI -> tr(multi.name.ifBlank { "Instrument" })
        ENGINE_808 -> "808"
        else -> tr("Synthé")
    }

    companion object {
        /** Instrument tracks in a project, the first one included (the engine's kTracks). */
        const val MAX = 8
        const val MAX_NAME = 24
        const val COLORS = 8

        // [engine]: the engine's InstrumentTrack::Source.
        const val ENGINE_SYNTH = 0
        const val ENGINE_PLAITS = 1
        const val ENGINE_SAMPLED = 2
        const val ENGINE_MULTI = 3
        const val ENGINE_808 = 4

        /** The mixer channel of track [id] (NativeEngine.trackChannel): 2 for the first, then 5..11. */
        fun mixerChannel(id: Int) = if (id == 0) 2 else 4 + id
    }
}

/** Every instrument track, the first one (id 0, built from the project's own fields) first. */
val Project.instrumentTracks: List<InstrumentTrack> get() = listOf(track(0)) + tracks

/** Track [id]; the first track when there is no such track. */
fun Project.track(id: Int): InstrumentTrack =
    if (id == 0) InstrumentTrack(
        0, synthTrackName, synthTrackColor, synthEngine, synth, plaits, instrument, synthNotes, sampled,
        followChords = synthFollowChords, multi = multi, voice808 = voice808, layers = synthLayers,
    )
    else tracks.firstOrNull { it.id == id } ?: track(0)

/** Puts [t] back where it belongs (the project's own fields for the first track). */
fun Project.withTrack(t: InstrumentTrack): Project =
    if (t.id == 0) copy(
        synthTrackName = t.name, synthTrackColor = t.color, synthEngine = t.engine, synth = t.synth,
        plaits = t.plaits, instrument = t.instrument, synthNotes = t.notes, sampled = t.sampled, synthFollowChords = t.followChords,
        multi = t.multi, voice808 = t.voice808, synthLayers = t.layers,
    )
    else copy(tracks = tracks.map { if (it.id == t.id) t else it })

/**
 * The project seen from track [id]: its sound and notes in the first track's fields, so screens
 * made for one synth track show any of them.
 */
fun Project.viewOfTrack(id: Int): Project {
    if (id == 0) return this
    val t = tracks.firstOrNull { it.id == id } ?: return this
    return copy(
        synthEngine = t.engine, synth = t.synth, plaits = t.plaits, instrument = t.instrument, synthNotes = t.notes, sampled = t.sampled,
        multi = t.multi, voice808 = t.voice808, synthFollowChords = t.followChords, synthLayers = t.layers,
    )
}

/**
 * T12-76 (« Deux pistes n'ont jamais le même nom »): [base] when no instrument track has it, else « base 2 »,
 * « base 3 »… (the base cut so the whole stays within [InstrumentTrack.MAX_NAME]).
 */
fun Project.freeTrackName(base: String, numbered: Boolean = false): String {
    val taken = instrumentTracks.map { it.name }.toSet()
    val whole = base.takeWhole(InstrumentTrack.MAX_NAME)
    if (!numbered && whole !in taken) return whole
    return generateSequence(2) { it + 1 }.map { n -> "${base.takeWhole(InstrumentTrack.MAX_NAME - " $n".length).trimEnd()} $n" }.first { it !in taken }
}

/** A new track (or null when all eight exist), with a free id, a fresh mixer channel, the next colour and a name no other track has. */
fun Project.addTrack(name: String? = null, engine: Int = 0): Project? =
    (1 until InstrumentTrack.MAX).firstOrNull { free -> tracks.none { it.id == free } }?.let { blankTrackAt(it, name, engine) }

/**
 * [addTrack], also when the only place left is the one of a first track that was deleted ([firstTrackDeleted]):
 * the new track is then the first one, id 0 (C18-rythme-137: seven tracks on the list, the eighth is not refused).
 */
fun Project.addTrackOrFirst(name: String? = null, engine: Int = 0): Project? =
    addTrack(name, engine) ?: if (firstTrackDeleted) blankTrackAt(0, name, engine) else null

/** A new, empty track [id], whose place is free. */
private fun Project.blankTrackAt(id: Int, name: String?, engine: Int): Project {
    // In the deleted first track's place: its name and its colour are no longer on the list.
    val listed = if (id == 0) tracks else instrumentTracks
    val color = (0 until InstrumentTrack.COLORS).firstOrNull { c -> listed.none { it.color == c } } ?: (id % InstrumentTrack.COLORS)
    // C18-rythme-139: no longer than the part shown. S-70-1: the first one added, as long as the whole part (16
    // steps cut a bar of 3/4 in two).
    val shown = currentSceneContent()
    val steps = shown.emptyClip(tracks.maxOfOrNull { maxOf(it.notes.steps, synthNotes.steps) } ?: shown.stepsFor(stepsPerBar)).steps
    val track = InstrumentTrack(id, (name?.let { freeTrackName(it) } ?: generateSequence(listed.size + 1) { it + 1 }.map { "Piste $it" }.first { n -> listed.none { it.name == n } }), color, engine, notes = NoteClip(steps = steps))
    val ch = InstrumentTrack.mixerChannel(id)
    // Also for a file saved before a deleted track took all of its own with it.
    val clean = withoutTracesOf(id)
    val placed = if (id == 0) clean.withTrack(track).copy(firstTrackHidden = false) else clean.copy(tracks = (tracks + track).sortedBy { it.id })
    return placed.copy(
        mixer = clean.mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) Channel() else c }),
    ).withMusicMember(ch, !isSubDrop(track.name))
}

/** The assistant's sub drop, or a second one: it hits with the kick, so it never ducks under it. */
private fun isSubDrop(name: String): Boolean =
    name.replace(Regex(""" \d+$"""), "").let { (DefaultNames.french(it) ?: it) == StarterWizard.SUB_DROP_TRACK }

/**
 * Strip [ch] in the « Musique » bus, which ducks under the kick, or out of it (a song without the bus
 * gets none). The Guide's lines about that bus follow: they stay what it left there, so « Ramener » still works.
 */
private fun Project.withMusicMember(ch: Int, member: Boolean): Project {
    fun of(m: Collection<Int>): List<Int> = (if (member) m + ch else m - ch).distinct().sorted()
    fun line(e: JsonElement?): JsonElement? {
        val bus = (e as? JsonObject)?.get("bus") as? JsonObject ?: return e
        val members = (bus["members"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.intOrNull } ?: return e
        return JsonObject(e + ("bus" to JsonObject(bus + ("members" to JsonArray(of(members).map(::JsonPrimitive))))))
    }
    return copy(
        mixer = mixer.copy(musicBus = mixer.musicBus?.let { it.copy(members = of(it.members).toSet()) }),
        guide = guide.copy(history = guide.history.map { c -> if (c.field == GuideActions.DUCKING) c.copy(before = line(c.before), after = line(c.after)) else c }),
    )
}

/**
 * What the project keeps about track [id] beside the track itself, gone with it, so that the next one to
 * take its number and strip starts from nothing: its mutes and scenes in the song's parts, the MIDI knobs
 * learned on its strip, the assistant's volume, its lines and notes in the Guide, its music in the versions kept.
 */
private fun Project.withoutTracesOf(id: Int): Project {
    val ch = InstrumentTrack.mixerChannel(id)
    val key = GuideTrack.inst(id)
    fun its(track: String) = track == key || track.startsWith("$key/")
    return copy(
        song = song.map { it.withoutTrack(id) },
        midiMap = midiMap.filterNot { it.target.kind in STRIP_KNOBS && it.target.ch == ch },
        mixer = mixer.copy(startVolumes = mixer.startVolumes.mapIndexed { i, v -> if (i == ch) Mixer.DEFAULT_VOLUME else v }),
        guide = guide.copy(
            history = guide.history.filterNot { its(it.track) || it.curveChannel() == ch }.mapNotNull { it.withoutPartsOf(id) },
            notes = guide.notes.filterNot { its(it.track) },
            seen = guide.seen.filterKeys { !its(it) },
        ),
        songVersions = songVersions.map { it.withoutTrack(id) },
    )
}

/** The MIDI knobs that move one strip; the others move the track shown, or the whole song. */
private val STRIP_KNOBS = setOf(AutoTarget.VOLUME, AutoTarget.PAN, AutoTarget.SEND, AutoTarget.INSERT_PARAM)

/** The strip whose curve this line is about (null: another setting, or a return's). */
private fun GuideChange.curveChannel(): Int? {
    if (kind != GuideChange.LANE) return null
    val json = (after ?: before) as? JsonObject ?: return null
    val target = if (field == GuideActions.LANE_TARGET) json else json["target"] as? JsonObject ?: return null
    fun int(name: String) = (target[name] as? JsonPrimitive)?.intOrNull
    return if (int("kind") == AutoTarget.BUS_PARAM) null else int("ch")
}

/**
 * A line about the song's parts, track [id] no longer named in them (nor muted again by « Ramener »); null when it said
 * nothing else (S-73-4: a line that changes nothing is no line of the history).
 */
private fun GuideChange.withoutPartsOf(id: Int): GuideChange? {
    if (!field.startsWith(GuideActions.MUTED) && !field.startsWith(GuideActions.PARTS)) return this
    val key = SongPart.inst(id)
    fun clean(e: JsonElement): JsonElement = when (e) {
        is JsonArray -> JsonArray(e.filterNot { it is JsonPrimitive && it.content == key }.map(::clean))
        is JsonObject -> JsonObject(e.filterKeys { it != key }.mapValues { clean(it.value) })
        else -> e
    }
    val left = copy(before = before?.let(::clean), after = after?.let(::clean))
    return left.takeUnless { left.before == left.after && before != after }
}

/** Removes added track [id] from the project and from every scene (the first track stays). */
fun Project.removeTrack(id: Int): Project {
    if (id == 0) return this
    val ch = InstrumentTrack.mixerChannel(id)
    // Its frozen sound goes with it (a new track given its id later must not pass for frozen).
    val unfrozen = audioTracks.filter { it.frozenFrom == id }.fold(this) { p, a -> p.removeAudioTrack(a.id) }
    return unfrozen.removeInstrumentTrack(id, ch)
}

private fun Project.removeInstrumentTrack(id: Int, ch: Int): Project {
    return copy(
        tracks = tracks.filterNot { it.id == id },
        scenes = scenes.map { it.copy(trackNotes = it.trackNotes - id) },
        automation = automation.filterNot { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == ch },
        // Its strip back to neutral: a solo left on it would silence every other one.
        mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) Channel() else c }),
    ).withMusicMember(ch, false).withoutTracesOf(id)
}

/**
 * Owner (2026-11-04, « J'aimerais supprimer le synthé »): the first track cannot leave the project (its
 * fields are the project's own), so its « Supprimer la piste » empties it instead: its notes in every
 * scene, its sound, name and strip back to a new project's, its automation and frozen sound gone, and
 * [firstTrackHidden] set, so « Mes pistes » and the track chips no longer show it ([firstTrackDeleted]).
 */
fun Project.removeFirstTrack(): Project {
    val ch = InstrumentTrack.mixerChannel(0)
    val unfrozen = audioTracks.filter { it.frozenFrom == 0 }.fold(this) { p, a -> p.removeAudioTrack(a.id) }
    val fresh = Project()
    val blank = unfrozen.withTrack(InstrumentTrack(0, fresh.synthTrackName, synthTrackColor, notes = synthNotes.cleared()))
    return blank.copy(
        firstTrackHidden = true,
        scenes = blank.scenes.map { it.copy(synthNotes = it.synthNotes.cleared()) },
        automation = blank.automation.filterNot { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == ch },
        mixer = blank.mixer.copy(channels = blank.mixer.channels.mapIndexed { i, c -> if (i == ch) Channel() else c }),
    ).withoutTracesOf(0)
}

/**
 * The first track was deleted ([removeFirstTrack]) and is still blank: hidden. Notes written on it
 * again, or the assistant's part put on it (its name), show it again.
 */
val Project.firstTrackDeleted: Boolean
    get() = firstTrackHidden && synthTrackName == FIRST_TRACK_NAME &&
        synthNotes.notes.isEmpty() && scenes.all { it.synthNotes.notes.isEmpty() }

/** A new project's first track's name ([Project.synthTrackName]). */
private const val FIRST_TRACK_NAME = "Synthé"

/**
 * Track [id], just added, moved into the deleted first track's place ([firstTrackDeleted]): « Ajouter
 * une piste » brings the first track back with the new one's name, sound, notes and level, rather
 * than leaving a hidden blank track beside it.
 */
fun Project.intoFirstTrack(id: Int): Project {
    if (id == 0) return this
    val t = tracks.firstOrNull { it.id == id } ?: return this
    val from = InstrumentTrack.mixerChannel(id)
    val to = InstrumentTrack.mixerChannel(0)
    val level = mixer.channels.getOrNull(from) ?: Channel()
    val ducks = mixer.musicBus?.let { from in it.members } == true
    val moved = withTrack(t.copy(id = 0)).copy(
        firstTrackHidden = false,
        scenes = scenes.map { s -> s.copy(synthNotes = s.trackNotes[id] ?: s.synthNotes, trackNotes = s.trackNotes - id) },
        mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == to) level else c }),
        automation = automation.map { if (it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == from) it.copy(target = it.target.copy(ch = to)) else it },
    )
    return moved.removeInstrumentTrack(id, from).withoutTracesOf(0).withMusicMember(to, ducks)
}

/**
 * « Dupliquer » : a copy of track [id] ([duplicateTrack]) that plays in the song where its model plays
 * (C18-rythme-97): silent in the same parts, with the same scenes there and the same curves (as many as the
 * project still has room for). « Ma mélodie » takes only the sound, so it calls [duplicateTrack].
 * The copy takes the place of a deleted first track when no other is left ([addTrackOrFirst]).
 */
fun Project.duplicateTrackInSong(id: Int): Project? {
    val added = addTrackOrFirst() ?: return null
    val newId = added.tracks.firstOrNull { t -> tracks.none { it.id == t.id } }?.id ?: 0
    val next = copiedOnto(track(id), added, newId)
    // The first track cannot be marked [InstrumentTrack.copied]: a copy that would then follow the bass, or lead
    // the tracks that do, is refused as before.
    if (newId == 0 && next.instrumentTracks.any { t -> LinkedNotes.followers(next, t.id).any { t.id == 0 || it.id == 0 } }) return null
    val from = InstrumentTrack.mixerChannel(id)
    val curves = next.automation.filter { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == from }
        .map { it.copy(target = it.target.copy(ch = InstrumentTrack.mixerChannel(newId))) }
    return next.copy(
        song = next.song.map { it.withTrackCopied(id, newId) },
        // S-90-3: and in the versions put aside, or the copy would sound all along when one comes back.
        songVersions = next.songVersions.map { it.withTrackCopied(id, newId) },
        automation = next.automation + curves.take((AutomationLane.MAX_LANES - next.automation.size).coerceAtLeast(0)),
    )
}

/** Track [copy] in this version as track [model] is there: where it plays, its notes in every scene, its curves while there is room. */
private fun SongVersion.withTrackCopied(model: Int, copy: Int): SongVersion {
    val from = InstrumentTrack.mixerChannel(model)
    val to = InstrumentTrack.mixerChannel(copy)
    val curves = automation.filter { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == from }.map { it.copy(target = it.target.copy(ch = to)) }
    return copy(
        song = song.map { it.withTrackCopied(model, copy) },
        scenes = scenes.map { s ->
            val notes = if (model == 0) s.synthNotes else s.trackNotes[model]
            if (notes == null) s else if (copy == 0) s.copy(synthNotes = notes) else s.copy(trackNotes = s.trackNotes + (copy to notes))
        },
        automation = automation + curves.take((AutomationLane.MAX_LANES - automation.size).coerceAtLeast(0)),
        // The effects those curves were drawn on, or they would drive the one put in their place since.
        effects = effects?.let { e -> e + e.filterKeys { it.startsWith("$from:") }.mapKeys { "$to:" + it.key.substringAfter(':') } },
    )
}

/** A copy of track [id] with its notes and mixer settings, as a new track (null when full). */
fun Project.duplicateTrack(id: Int): Project? {
    val added = addTrack() ?: return null
    return copiedOnto(track(id), added, added.tracks.map { it.id }.first { n -> tracks.none { it.id == n } })
}

/** [source] copied onto [newId], the empty track just made in [added]: its notes in every scene, its sound and its strip. */
private fun Project.copiedOnto(source: InstrumentTrack, added: Project, newId: Int): Project {
    val id = source.id
    // T12-76: the copy of « Basse » is « Basse 2 », the next one « Basse 3 » (never a second « Basse 2 »).
    val copy = source.copy(id = newId, name = freeTrackName(source.name.replace(Regex(""" \d+$"""), "").takeIf { stem -> stem.isNotBlank() && instrumentTracks.any { it.name == stem } } ?: source.name, numbered = true), color = added.track(newId).color, copied = true)
    val from = InstrumentTrack.mixerChannel(id)
    val to = InstrumentTrack.mixerChannel(newId)
    return added.withTrack(copy).copy(
        mixer = added.mixer.copy(channels = added.mixer.channels.mapIndexed { i, c -> if (i == to) added.mixer.channels[from] else c }),
        // C18-rythme-139: a part where the track has no notes keeps its length too.
        scenes = added.scenes.map { s ->
            val notes = s.trackNotes[id] ?: if (id == 0) s.synthNotes else s.emptyClip(source.notes.steps)
            if (newId == 0) s.copy(synthNotes = notes) else s.copy(trackNotes = s.trackNotes + (newId to notes))
        },
    ).withMusicMember(to, mixer.musicBus?.let { from in it.members } == true)
}

/**
 * A sound played across the keys (track engine 2): a file in the project's samples folder, the
 * note it was recorded at and how it plays. A pack's 808 with [glide] makes trap slides.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SampledPatch(
    /** File in the project's samples folder; null = none chosen yet (the track plays its synth). */
    val file: String? = null,
    val name: String = "",
    /** MIDI note the recording sounds at (found by pitch detection when it is chosen). */
    val root: Float = 60f,
    val start: Float = 0f,
    val end: Float = 1f,
    val attack: Float = 0f,
    val decay: Float = 0f,
    val sustain: Float = 1f,
    val release: Float = 0.05f,
    /** Seconds to slide between held notes; 0 = several notes at once (chords). */
    val glide: Float = 0f,
    /** The sound repeats while the key is held (pads, drones); else it plays once. */
    val loop: Boolean = false,
    val gain: Float = 1f,
    /**
     * C18-rythme-382: the root before [withFittedSampleRoots] moved it by octaves on its own; back near
     * its notes, the sound takes it again. Null (left out of the file): [root] is the one found or set.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val fittedFrom: Float? = null,
) {
    /** What is heard, as written before [fittedFrom] existed: [Freeze.signature] reads this text, a frozen track stays up to date. */
    override fun toString(): String =
        "SampledPatch(file=$file, name=$name, root=$root, start=$start, end=$end, attack=$attack, decay=$decay, " +
            "sustain=$sustain, release=$release, glide=$glide, loop=$loop, gain=$gain)"

    /** With its root in the octave of [notes]: the one found or set when it is near enough, else that one moved by octaves. */
    internal fun fittedTo(notes: List<Note>): SampledPatch {
        if (notes.isEmpty()) return this
        val base = fittedFrom ?: root
        val pitches = notes.map { it.pitch }.sorted()
        return if (kotlin.math.abs(pitches[pitches.size / 2] - base) <= OCTAVE_SLACK) copy(root = base, fittedFrom = null)
        else copy(root = fitRoot(base, notes), fittedFrom = base)
    }

    /** The sound's name as shown: as the pad says it ([DefaultNames.shownOnPad]), else a library sound's and its pack's. */
    val shownName: String get() = DefaultNames.shownOnPad(name).takeIf { it != name } ?: StarterWizard.shownLabel(name)

    fun sanitized(): SampledPatch = copy(
        file = file?.takeIf { PadSample(it, "").isSafe },
        name = DefaultNames.fitted(name, 40),
        root = root.finiteOr(60f).coerceIn(0f, 127f),
        fittedFrom = fittedFrom?.takeIf { it.isFinite() }?.coerceIn(0f, 127f),
        start = start.finiteOr(0f).coerceIn(0f, 0.999f),
        end = end.finiteOr(1f).coerceIn(0.001f, 1f),
        attack = attack.finiteOr(0f).coerceIn(0f, 2f),
        decay = decay.finiteOr(0f).coerceIn(0f, 2f),
        sustain = sustain.finiteOr(1f).coerceIn(0f, 1f),
        release = release.finiteOr(0.05f).coerceIn(0f, 4f),
        glide = glide.finiteOr(0f).coerceIn(0f, 1f),
        gain = gain.finiteOr(1f).coerceIn(0f, 2f),
    )

    private fun Float.finiteOr(default: Float) = if (isFinite()) this else default

    /** What the engine gets, in SampleInstrument::Param order (root, start, end, attack, decay, sustain, release, glide, loop, gain). */
    fun engineValues(): List<Float> = listOf(root, start, end, attack, decay, sustain, release, glide, if (loop) 1f else 0f, gain)

    companion object {
        /** Glide for an 808 slide, in seconds. */
        const val SLIDE = 0.08f

        /**
         * The root for a sound found to sound at [detected], put in the octave of the notes it will
         * play: the same note name (the song stays in key), but a 808 found at La 0 under chords
         * around Do 4 would otherwise be read 16 times too fast and last a tenth of a second.
         */
        fun fitRoot(detected: Float?, notes: List<Note>): Float {
            val pitches = notes.map { it.pitch }.sorted()
            val centre = if (pitches.isEmpty()) 60 else pitches[pitches.size / 2]
            val root = detected ?: return centre.toFloat()
            val octaves = Math.round((centre - root) / 12f)
            return (root + 12f * octaves).coerceIn(0f, 127f)
        }

        /** How far (semitones) a root may sit from the notes before it moves by octaves on its own. */
        const val OCTAVE_SLACK = 12f

        /** True when [notes] never overlap (a line that can glide, not chords). */
        fun isMonophonic(notes: List<Note>): Boolean =
            notes.sortedBy { it.start }.zipWithNext().none { (a, b) -> b.start < a.end }
    }
}

/**
 * Every sampled track keeps its sound in the octave of the notes it plays, in every scene: an old
 * project, notes recorded an octave up, a sound posed before this rule. Only a root more than an
 * octave away moves (by whole octaves, so the song stays in key and a semitone set by ear stays), and
 * it comes back once the notes do (C18-rythme-382).
 */
internal fun Project.withFittedSampleRoots(): Project {
    var p = this
    for (t in instrumentTracks) {
        if (t.engine != 2 || t.sampled.file == null) continue
        val notes = allScenes.flatMap { s -> if (t.id == 0) s.synthNotes.notes else s.trackNotes[t.id]?.notes.orEmpty() }
            .ifEmpty { t.notes.notes }
        val fitted = t.sampled.fittedTo(notes)
        if (fitted != t.sampled) p = p.withTrack(t.copy(sampled = fitted))
    }
    // G1b: a layer's sample likewise, in the octave of the notes it plays (its range, transposed).
    for (t in p.instrumentTracks) {
        if (t.layers.none { it.sound.engine == 2 && it.sound.sampled.file != null }) continue
        val notes = allScenes.flatMap { s -> if (t.id == 0) s.synthNotes.notes else s.trackNotes[t.id]?.notes.orEmpty() }.ifEmpty { t.notes.notes }
        val layers = t.layers.map { l ->
            val sampled = l.sound.sampled
            if (l.sound.engine != 2 || sampled.file == null) return@map l
            val played = notes.filter { l.plays(it.pitch) }.map { it.copy(pitch = (it.pitch + l.transpose).coerceIn(0, 127)) }
            val fitted = sampled.fittedTo(played)
            if (fitted == sampled) l else l.copy(sound = l.sound.copy(sampled = fitted))
        }
        if (layers != t.layers) p = p.withTrack(t.copy(layers = layers))
    }
    return p
}

