package com.pocketstudio.model.tuto

import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Insert
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Note
import com.pocketstudio.model.followArrangement
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.DrumArrangement
import com.pocketstudio.model.partKeys
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StarterWizard.Part
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.TrackRoles
import com.pocketstudio.model.NewTracks
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withFx
import com.pocketstudio.model.withTrack
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * C18T-N11, V1-117: what the grid alone cannot say, kept by the tutorial while it is open: whose hits lie on a pad that
 * two lines share. [begun]: the drum roles whose step was left undone with hits of theirs, and the pad they are on.
 * [away]: by part, the drum roles (ticked or begun) that have nothing left there; one written over by another line stays
 * away. [blank]: by part, the pads without a hit at the last look. [shown]: the part shown then. C18T-56: saved with the
 * progress ([TutoProgress.memory]).
 */
@kotlinx.serialization.Serializable
data class TutoMemory(
    val begun: Map<String, Int> = emptyMap(),
    val away: Map<Int, Set<String>> = emptyMap(),
    val blank: Map<Int, Set<Int>> = emptyMap(),
    val shown: Int = 0,
) {
    /** The roles that have nothing left in any part. */
    val gone: Set<String> get() = away.values.reduceOrNull { a, b -> a intersect b }.orEmpty()
}

/**
 * What the course aims at in a style: the recipe's lines, notes and whole song, as the assistant
 * makes them (the targets of the steps, never written into the user's project but by « Montre-moi »).
 */
class TutoTarget private constructor(private val base: StarterWizard.Style, private val from: TutoTarget? = null, laid: Set<String>? = null, writing: String? = null, memory: TutoMemory = TutoMemory()) {
    /** The drum roles whose step is ticked; null: not known (a song read outside its tutorial). */
    internal val laid: Set<String>? = laid
    /** The drum role of the step shown, still to do; null: none, or not known. */
    internal val writing: String? = writing
    /** The drum roles begun on a pad then passed undone, with that pad ([TutoMemory]). */
    internal val begun: Map<String, Int> = memory.begun - setOfNotNull(writing) - laid.orEmpty()
    /** The drum roles that have nothing left in the part shown ([TutoMemory]). */
    internal val away: Set<String> = memory.away[memory.shown].orEmpty()

    /**
     * This target as read by a tutorial where [done] are ticked and [current] is shown (C18T-29, V1-117: the congas of
     * one bar made two are the wood's cells, the grid alone cannot tell them apart). What it has worked out is shared.
     */
    fun at(done: Set<String>, current: TutoStep?, memory: TutoMemory = TutoMemory()): TutoTarget {
        val laid = lanesDone(done) - memory.gone
        val writing = current?.takeIf { it.id !in done }?.let(::laneRole)
        val next = TutoTarget(base, from ?: this, laid, writing, memory)
        return if (laid == this.laid && writing == this.writing && next.begun == begun && next.away == away) this else next
    }

    /** The drum roles of the "lane:" steps among [done]. */
    internal fun lanesDone(done: Set<String>): Set<String> =
        TutoCourse.of(style.id)?.chapters.orEmpty().flatMap { it.steps }.filter { it.id in done }.mapNotNull(::laneRole).toSet()

    private fun laneRole(s: TutoStep) = if (s.check.startsWith("lane:")) TutoChecks.argOf(s.check) else null

    /** The feeling the course picks ([TutoCourse.mood]), else the assistant's for the style. */
    val mood: StarterWizard.Mood = TutoCourse.of(base.id)?.mood?.let { m -> StarterWizard.Mood.entries.firstOrNull { it.id == m } } ?: base.melody.mood

    /**
     * The style as the course plays it: the assistant's recipe, in the course's key and on its
     * chords when it names them ([TutoCourse.key], [TutoCourse.chords]; the recipe itself unchanged).
     */
    val style: StarterWizard.Style = from?.style ?: TutoCourse.of(base.id)?.let { c ->
        val key = TutoCourse.keyOf(c.key)
        val degrees = TutoCourse.degreesOf(c.chords)?.takeIf { it.isNotEmpty() }
        val lines = c.drums[TutoCourse.ALL_PARTS]?.let { mergedLines(base, it) }
        if (key == null && degrees == null && lines == null) return@let base
        val (scale, theirs) = StarterWizard.progressionOf(base, mood)
        base.copy(
            melody = if (key == null && degrees == null) base.melody else base.melody.copy(
                root = key?.first ?: base.melody.root,
                progressions = base.melody.progressions + (mood to ((key?.second ?: scale) to (degrees ?: theirs))),
            ),
            // The course's own drums in place of the recipe's lines it names (the others stay).
            lines = lines ?: base.lines,
        )
    } ?: base

    val harmony: Harmony = from?.harmony ?: StarterWizard.harmonyOf(style, mood)

    /**
     * The tempo a new project of this style starts at ([blank] sets it the same way): a fixed number the tempo step
     * names (« Un morceau neuf démarre à … BPM »), whatever the user has done to the tempo since (tour 6 review: « 110 »
     * read half-way from 100 to 122).
     */
    val startTempo: Double = Project().tempoBpm.let { fresh -> if (kotlin.math.abs(fresh - style.bpm) <= TEMPO_SLACK) FAR_TEMPO else fresh }

    /**
     * The drum line of [role] (a [StarterWizard.Role] id: "kick", "open_hat", "rumble"…): in the
     * part [part] when the course gives it its own drums, else the course's or the recipe's line
     * for every part, else the first part of the course that has one; null when none.
     */
    fun line(role: String, part: String? = null): StarterWizard.Line? {
        part?.let { partLines(it) }?.let { lines -> return lines.firstOrNull { it.role.id == role } }
        style.lines.firstOrNull { it.role.id == role }?.let { return it }
        return TutoCourse.of(style.id)?.drums.orEmpty().keys.filter { it != TutoCourse.ALL_PARTS }
            .firstNotNullOfOrNull { k -> partLines(k)?.firstOrNull { it.role.id == role } }
    }

    /** The course's own drums of the part [label] (its key, or the part it is a second of: « Drop 2 » → « Drop »), null when none. */
    fun partLines(label: String): List<StarterWizard.Line>? {
        val drums = TutoCourse.of(style.id)?.drums ?: return null
        val key = drums.keys.firstOrNull { it == label.trim() } ?: STEM.matchEntire(label.trim())?.groupValues?.get(1)?.takeIf { it in drums } ?: return null
        return courseLines(drums[key], style)
    }

    /** The course's crash in the part [label] (played once at its start), null when it has none. */
    fun crashIn(label: String): Boolean {
        val drums = TutoCourse.of(style.id)?.drums ?: return false
        val key = drums.keys.firstOrNull { it == label.trim() } ?: STEM.matchEntire(label.trim())?.groupValues?.get(1)?.takeIf { it in drums } ?: return false
        return drums[key]?.keys?.any { drumRole(it, style) == TutoCourse.CRASH } == true
    }

    /** The drums of the part [label] the course gives it, over [steps] (null: none of its own). */
    fun partDrums(label: String, steps: Int? = null): DrumPattern? {
        val lines = partLines(label) ?: return null
        val n = (steps ?: lines.maxOfOrNull { it.pattern.length } ?: 16).coerceIn(DrumPattern.MIN_STEPS, DrumPattern.MAX_STEPS)
        val lanes = MutableList(DrumPattern.PAD_COUNT) { com.pocketstudio.model.DrumLane() }
        for (l in lines) lanes[l.role.lane] = lanes[l.role.lane].copy(hits = StarterWizard.hits(l, n))
        return DrumPattern(steps = n, lanes = lanes)
    }

    /** The bass is the 808 ([StudioDrums.BASS_808]: trap, drill, phonk, jersey club, reggaeton): the tutorial's is an 808 track. */
    val bass808: Boolean get() = style.id in StudioDrums.BASS_808

    /** The kind of sound the assistant gives [part] (its sound and level). */
    fun kind(part: Part) = when (part) {
        Part.Bass -> TrackKind.Bass
        Part.Pad -> TrackKind.Chords
        else -> TrackKind.Melody
    }

    /**
     * The kind of track « Créer la piste » makes for [part]: [kind], but the 808 styles' bass on an
     * 808 track (« + Piste › Basse 808 »: the studio 808, gliding where two notes overlap) — the
     * assistant plays it on a pad, where its notes cannot be written in the piano roll.
     */
    fun trackKind(part: Part) = if (part == Part.Bass && bass808) TrackKind.Bass808 else kind(part)

    private val notesCache: ConcurrentHashMap<Part, NoteClip> = from?.notesCache ?: ConcurrentHashMap<Part, NoteClip>()

    /** The course written for this style (its own lines, its parts), null when none. */
    private val course: TutoCourse? get() = TutoCourse.of(style.id)

    /** The chord of each bar, as degrees of the key (the style's progression in its mood), bar after bar. */
    val chordDegrees: List<Int> get() = StarterWizard.progressionOf(style, mood).second.ifEmpty { listOf(0) }

    /**
     * The notes of [part] in the style (the assistant's first notes, in the course's key), as a
     * phrase of its first half played twice (testers, lot « tuto 4 »: 28 bass notes, 24 of chords
     * touched one by one; the user writes the first 4 bars, « Copier sur les mesures suivantes »
     * repeats them). The jump up bass's one change in its 7th bar goes; the chords and the lead
     * already repeat. A course's own line ([TutoCourse.lines]) replaces it.
     */
    fun notes(part: Part): NoteClip = notesCache.getOrPut(part) {
        val c = StarterWizard.startingNotes(part, style, mood, harmony, sound(part))
        // The course's own line (lot « tuto 5 »: one or two bars by hand, the others copied), over the same clip.
        course?.let { lineClip(it, part.id, c) }?.let { return@getOrPut it }
        val half = c.ticks / 2
        if (c.steps < 2 * MOTIF_MIN_STEPS) c
        else c.copy(notes = c.notes.filter { it.start < half }.let { first -> first + first.map { it.copy(start = it.start + half) } }).sanitized()
    }

    /**
     * The floor of [role]'s line moved by « Copier » (null: none): for the bass [BASS_FLOOR], or the
     * lowest note its course writes by hand when lower (trap's 808 on Ré♭1: what it writes, it copies).
     */
    fun floorOf(role: String): Int? {
        if (role != "bass") return null
        val written = course?.lines?.get("bass")?.let { l -> parseLine(l, 0.85f).minOfOrNull { it.pitch } }
        return minOf(BASS_FLOOR, written ?: BASS_FLOOR)
    }

    /** [course]'s line of [role] over [c] (made long enough for one phrase), null when it has none. */
    private fun lineClip(course: TutoCourse, role: String, c: NoteClip): NoteClip? {
        val line = course.lines[role] ?: return null
        // Its notes as strong as the assistant's on average (LOT-AUDIT-1-3: its first note, an accent, made a
        // whole bass line at full strength, 3 dB over the assistant's, and the Drop's mids sank under it).
        // The line's own soft notes (« 0.6 ») stay clearly softer than its others (Tour9TutoSoftNotesTest).
        val average = c.notes.map { it.velocity }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0.85f
        val soft = entries(line).mapNotNull { it.velocity }.filter { it < 1f }.maxOrNull()
        val phrase = parseLine(line, if (soft == null) average else maxOf(average, minOf(1f, soft + 0.25f)))
        val steps = phraseSteps(course, role, phrase)
        val clip = if (c.steps < steps) c.withSteps(steps) else c
        return fitted(clip, phrase, steps, if (role in course.follow) chordDegrees else null, harmony, floorOf(role))
    }

    /**
     * The 303 line the course aims at: the course's own ([TutoCourse.lines] "acid"), on the
     * assistant's 303 (its sound, its root), else the assistant's own line; null when the style has
     * no 303 and the course writes none.
     */
    val acid: AcidPattern? by lazy {
        val theirs = assistantSong.allScenes.map { it.acid }.firstOrNull { a -> a.steps.take(a.length).any { it.gate } }
        val c = course ?: return@lazy theirs
        val line = c.lines[ACID] ?: return@lazy theirs
        val base = theirs ?: AcidPattern(root = (36 + harmony.root).coerceIn(24, 60))
        val phrase = parseAcid(line, base.root)
        val steps = c.lineBars[ACID]?.let { it * 16 } ?: phraseBarsOf(phrase.keys.maxOrNull() ?: 0) * 16
        val follow = ACID in c.follow
        val out = MutableList(AcidPattern.MAX_STEPS) { AcidStep() }
        val length = maxOf(steps, theirs?.length ?: 0).coerceIn(16, AcidPattern.MAX_STEPS)
        for (at in 0 until length) {
            val k = at / steps
            val st = phrase[at % steps] ?: continue
            val shift = if (follow) nearest(chordDegrees[(at / 16) % chordDegrees.size] - chordDegrees[((at % steps) / 16) % chordDegrees.size], harmony) else 0
            out[at] = if (shift == 0 || k == 0) st else acidStep(base.root, byDegrees(acidPitch(base.root, st), shift, harmony), st.accent, st.slide)
        }
        base.copy(steps = out, length = length).sanitized()
    }

    /**
     * The style's whole song, as the assistant makes it with its advised sounds (the examples' parts
     * and the map), with what the course has the user make instead: its own lines (and the Drop 2's
     * bass, moved), the Montée's snare that accelerates, its last roll and its silent last beat (lot
     * « tuto 5 »: the examples are what the user writes).
     */
    val song: Project by lazy { from?.song ?: TutoChecks.courseSong(assistantSong, this).sanitized() }

    /**
     * The parts the song has: the style's own, and those the course writes (a course may give a
     * style a lead the assistant leaves off).
     */
    val parts: Set<Part> get() = StarterWizard.defaultParts(style) + Part.entries.filter { p ->
        course?.let { c -> p.id in c.lines || c.chapters.any { ch -> ch.steps.any { it.check == "notes:${p.id}" } } } == true
    }

    /**
     * The notes of a track role ([TRACK_ROLES]): the assistant's parts' ([notes]), a second pad's
     * and a counter-melody's (the course's lines only, over 8 bars); null when the role has none.
     */
    fun roleNotes(role: String): NoteClip? {
        Part.entries.firstOrNull { it.id == role }?.let { return notes(it) }
        if (role !in EXTRA_ROLES) return null
        val c = course ?: return null
        return lineClip(c, role, NoteClip(steps = StarterWizard.PHRASE_STEPS))
    }

    /** The part whose kind of track and sound a role takes: the second pad the chords', the counter-melody the lead's. */
    fun partOf(role: String): Part? = when (role) {
        "sub" -> Part.Bass
        PAD2 -> Part.Pad
        COUNTER -> Part.Lead
        else -> Part.entries.firstOrNull { it.id == role }
    }

    /**
     * The sound of [part] in the course, for the example and for the track a step makes. V1-024: house and pop
     * speak of a piano in every chords step, while the style's sound without its pack is the hoover.
     */
    fun sound(part: Part): StarterWizard.PartSound =
        PIANO.takeIf { part == Part.Pad && style.id in PIANO_STYLES } ?: NewTracks.sound(kind(part), style)

    /** The style's whole song as the assistant makes it (the drums a part takes from it: the Montée's before its silence). */
    val assistantSong: Project by lazy {
        from?.let { return@lazy it.assistantSong }
        val parts = parts.associateWith { sound(it) }
        StarterWizard.build(style, style.lines.associate { it.role to null }, mood, parts).sanitized()
    }

    /**
     * The track of [assistantSong] that plays [part], null when none (the 808's bass is on its pad):
     * the assistant gives the parts their tracks in [Part] order.
     */
    fun songTrack(part: Part): Int? {
        val played = Part.entries.filter { it in parts && !(it == Part.Bass && bass808) }
        val i = played.indexOf(part).takeIf { it >= 0 } ?: return null
        return assistantSong.instrumentTracks.getOrNull(i)?.id
    }

    /** The step whose part has its own bass ([TutoStep.transpose]: the Drop 2's), null when none. */
    val movedStep: TutoStep? get() = course?.chapters?.flatMap { it.steps }?.firstOrNull { it.transpose != 0 && it.check.startsWith("part:") }

    /** The step that makes a part with an accelerating pad ([TutoStep.build]: the Montée's snare), null when none. */
    val buildStep: TutoStep? get() = course?.chapters?.flatMap { it.steps }?.firstOrNull { it.build.isNotEmpty() && it.check.startsWith("part:") }

    /**
     * The scene of [song] named [label], -1 when none: that label, else the part it is a second
     * of (« Refrain 2 » plays the Refrain, « Drop 2 » the Drop), else the Intro for a « Fin ».
     */
    fun sceneOf(label: String): Int {
        val all = song.allScenes
        all.indexOfFirst { it.label == label }.takeIf { it >= 0 }?.let { return it }
        val stem = STEM.matchEntire(label.trim())?.groupValues?.get(1)
        if (stem != null) all.indexOfFirst { it.label == stem }.takeIf { it >= 0 }?.let { return it }
        if (label.trim() in ENDINGS) return all.indexOfFirst { it.label == "Intro" }
        return -1
    }

    /**
     * The tutorial's project at its start: EMPTY (no hit, no note, no part, the first track left
     * blank and hidden until a step makes it a track of the song), but already with the style's
     * sounds as the assistant sets them: the kit, its voices (the tuned kick, the rumble, the 808),
     * their levels and their effects (the punch on the kick and the snare, not their reverb, a
     * step's), the 303's sound when the style has one (its notes the user's), and the built-in kit
     * standing for the style's drum pack ([KITS]: jump up's drum & bass kit; owner, 2026-10-28:
     * « ça doit sonner jump up dès le chapitre 2 »). The tracks a step makes take the style's sounds
     * then ([TutoChecks.partTrack]). Built-in sounds only (a downloaded pack is not taken: the
     * examples, made of the same sounds, sound like what the user builds). Tempo, key and swing stay
     * the new project's, steps set them.
     */
    fun blank(): Project {
        val s = song
        val fresh = Project(name = "")
        val drumChannels = setOf(0) + (0 until DrumPattern.PAD_COUNT).map { Mixer.padChannel(it) }
        val made = fresh.copy(
            kitVersion = s.kitVersion, soundVersion = s.soundVersion, mixVersion = s.mixVersion, padVoices = s.padVoices, drumSeed = s.drumSeed,
            drums = s.drums.copy(steps = fresh.drums.steps, lanes = s.drums.lanes.map { it.copy(hits = emptyMap()) }),
            mixer = fresh.mixer.copy(channels = fresh.mixer.channels.mapIndexed { i, c ->
                val theirs = s.mixer.channels.getOrNull(i)
                if ((i in drumChannels || (acid != null && i == AutoTarget.ACID_CHANNEL)) && theirs != null) c.copy(volume = theirs.volume, pan = theirs.pan, inserts = theirs.inserts) else c
            }),
            // The style's 303, silent: its sound and its root, no note.
            acid = acid?.let { a -> fresh.acid.copy(root = a.root, sound = a.sound) } ?: fresh.acid,
            // A style at the new project's tempo (house 122, deep house 120): its tempo step would be done before a touch.
            tempoBpm = if (kotlin.math.abs(fresh.tempoBpm - style.bpm) <= TEMPO_SLACK) FAR_TEMPO else fresh.tempoBpm,
        )
        val kit = kitOf(style)?.let { KITS[it] }
        return (if (kit != null) kit(made.copy(harmony = harmony)).copy(harmony = made.harmony) else made).sanitized()
    }

    companion object {
        /**
         * The kits built in that stand for a drum pack (« Kit ▾ »'s, nothing to download), by the
         * pack the style takes its kick from ([StarterWizard.Style.kit]): the tutorial starts on it.
         * A style whose pack has none starts on the assistant's own kit (its studio voices: the
         * tuned kick of house and techno, the hard kick, the rumble, the 808). The drum & bass kit
         * also stands for the packs of drum & bass's other styles (neurofunk, liquid, jungle: the same
         * short kick and cracking snare at 165-174 BPM; bass family, 2026-10-29).
         */
        val KITS: Map<String, (Project) -> Project> = listOf("dnb", "neurofunk", "liquid_dnb", "jungle").associateWith { { p: Project -> StudioDrums.withDnbKit(p) } }

        /**
         * The pack [style]'s kick comes from (its recipe's source, else the style's own pack, as the
         * assistant takes it), when a kit of [KITS] stands for it.
         */
        fun kitOf(style: StarterWizard.Style): String? = (style.kit[StarterWizard.Role.Kick] ?: style.id).takeIf { it in KITS }

        /** How far from the style's tempo the tempo step still counts as done (BPM). */
        const val TEMPO_SLACK = 2.0
        /** The empty project's tempo when the new project's is the style's already: far enough to set. */
        const val FAR_TEMPO = 100.0

        /** The 303's role in a course's lines. */
        const val ACID = "acid"
        /** A second pad (« Nappe ») beside the chords, and a counter-melody (« Contre-chant ») beside the lead. */
        const val PAD2 = "pad2"

        /** V1-024: the styles whose course names a piano while their own sound, without its pack, is not one. */
        private val PIANO_STYLES = setOf("house", "pop")
        private val PIANO = com.pocketstudio.model.SoundLibrary.SYNTH.first { it.name == "Piano électrique" }
            .let { StarterWizard.PartSound(it.name, synth = it.sound, family = it.category) }
        const val COUNTER = "counter"
        val EXTRA_ROLES = setOf(PAD2, COUNTER)
        /** The roles a track of the tutorial plays. */
        val TRACK_ROLES = listOf("bass", "pad", "lead", PAD2, COUNTER)
        /** The names of the extra roles' tracks (saved in French, translated at display). */
        val EXTRA_NAMES = mapOf(PAD2 to "Nappe", COUNTER to StarterWizard.COUNTER_TRACK)
        /** A line this long (4 bars of 16ths) or longer is a phrase written once, then copied. */
        const val MOTIF_MIN_STEPS = 64
        /** A course's line: a phrase of at most this many steps (4 bars) when its length is not said. */
        const val PHRASE_STEPS = 64

        /** A part's label that is a second one of another (« Drop 2 », « Refrain 3 »). */
        val STEM = Regex("""^(.+) \d+$""")
        /** The ends of a song, played as its Intro when the target has none of its own. */
        val ENDINGS = setOf("Fin", "Outro")

        /** The kit voice of the shaker (the pad « Shaker »). */
        private const val SHAKER_VOICE = 13

        /**
         * The drum role a course's [name] is in [style] ([TutoCourse.DRUM_NAMES]; [TutoCourse.CRASH]),
         * null when none: « shaker » is the recipe's line played by the shaker (afrobeats' hats), else
         * the second percussion's.
         */
        fun drumRole(name: String, style: StarterWizard.Style): String? {
            val id = TutoCourse.DRUM_NAMES[name.trim()] ?: return null
            if (name.trim() == "shaker") style.lines.firstOrNull { it.voice == SHAKER_VOICE }?.let { return it.role.id }
            return id
        }

        /**
         * A course's drums of one part as lines (the crash left out), each keeping the recipe line's
         * kit voice (the afro shaker, the congas), null when it gives none.
         */
        fun courseLines(drums: Map<String, String>?, style: StarterWizard.Style): List<StarterWizard.Line>? = drums?.mapNotNull { (name, pattern) ->
            val id = drumRole(name, style)?.takeIf { it != TutoCourse.CRASH } ?: return@mapNotNull null
            StarterWizard.Role.entries.firstOrNull { it.id == id }?.let { r ->
                StarterWizard.Line(r, pattern.trim(), style.lines.firstOrNull { it.role == r }?.tip.orEmpty(), voice = style.lines.firstOrNull { it.role == r }?.voice)
            }
        }?.takeIf { it.isNotEmpty() }

        /**
         * The recipe's lines with the course's « * » drums: the roles it names replaced, the others
         * kept, its new ones added; its crash, with a ride on the kit's one cymbal, played as strong
         * hits of the ride.
         */
        fun mergedLines(base: StarterWizard.Style, drums: Map<String, String>): List<StarterWizard.Line> {
            val mine = courseLines(drums, base).orEmpty().associateBy { it.role }
            var out = base.lines.map { l -> mine[l.role] ?: l } + mine.values.filter { m -> base.lines.none { it.role == m.role } }
            val crash = drums.entries.firstOrNull { drumRole(it.key, base) == TutoCourse.CRASH }?.value?.trim()
            if (crash != null) out = out.map { l ->
                if (l.role != StarterWizard.Role.Ride) l
                else l.copy(pattern = (0 until maxOf(l.pattern.length, crash.length)).map { i ->
                    if (crash.getOrNull(i) in setOf('X', 'x')) 'X' else l.pattern.getOrElse(i % l.pattern.length) { '.' }
                }.joinToString(""))
            }
            return out
        }

        private val NOTE = Regex("""^([A-G])([b#]?)(-?\d)$""")
        private val LETTERS = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)

        /** « F2 » 41, « Gb2 » 42, « C3 » 48 (C-1 is 0). */
        fun pitchOf(name: String): Int {
            val m = NOTE.matchEntire(name.trim()) ?: error("not a note: $name")
            val acc = when (m.groupValues[2]) { "b" -> -1; "#" -> 1; else -> 0 }
            return 12 * (m.groupValues[3].toInt() + 1) + LETTERS.getValue(m.groupValues[1][0]) + acc
        }

        /** One entry of a line: its step, its notes, its length (steps), its strength (null: the clip's) and its 303 flags. */
        class Entry(val step: Float, val pitches: List<Int>, val length: Float, val velocity: Float?, val accent: Boolean, val slide: Boolean)

        /**
         * A course's line ("0:F2:2 3:F2:1 …": step, note, length in steps) as its entries. A chord:
         * "0:F3+Ab3+C4:16". A 4th field: the strength (0..1, or 1..127), and/or "a" (accent), "s"
         * (slide) for the 303: "4:C3:1:as", "8:F2:2:0.7".
         */
        fun entries(line: String): List<Entry> = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { e ->
            val f = e.split(':').also { require(it.size in 3..4) { "not step:Note:length[:strength]: $e" } }
            val step = f[0].toFloatOrNull()?.takeIf { it >= 0f } ?: error("not a step: $e")
            val length = f[2].toFloatOrNull()?.takeIf { it > 0f } ?: error("not a length: $e")
            val extra = f.getOrNull(3).orEmpty()
            val number = extra.filter { it.isDigit() || it == '.' }.takeIf { it.isNotEmpty() }?.toFloatOrNull()
            val flags = extra.filter { it.isLetter() }
            require(flags.all { it == 'a' || it == 's' }) { "not a/s: $e" }
            val velocity = number?.let { if (it > 1f) it / 127f else it }?.also { require(it in 0.05f..1f) { "strength out of range: $e" } }
            Entry(step, f[1].split('+').map(::pitchOf), length, velocity, 'a' in flags, 's' in flags)
        }

        /** A course's line as notes, at [velocity] where it says none. */
        fun parseLine(line: String, velocity: Float): List<Note> = entries(line).flatMap { e ->
            val v = e.velocity ?: if (e.accent) 1f else velocity
            e.pitches.map { Note(Math.round(e.step * NoteClip.TICKS_PER_STEP), Math.round(e.length * NoteClip.TICKS_PER_STEP), it, v) }
        }

        /** A 303 line ("0:A2:1 2:A3:1:as …") as its steps, by index, from the 303's [root] (its notes up to 3 octaves above). */
        fun parseAcid(line: String, root: Int): Map<Int, AcidStep> = entries(line).associate { e ->
            e.step.toInt() to acidStep(root, e.pitches.first(), e.accent, e.slide)
        }

        /** The 303 step that plays [pitch] from [root]. */
        fun acidStep(root: Int, pitch: Int, accent: Boolean, slide: Boolean): AcidStep {
            val d = pitch - root
            val octave = Math.floorDiv(d, 12).coerceIn(-1, 2)
            return AcidStep(note = (d - 12 * octave).coerceIn(0, 12), octave = octave, accent = accent, slide = slide, gate = true)
        }

        /** The pitch a 303 step plays from [root]. */
        fun acidPitch(root: Int, s: AcidStep): Int = root + s.note + 12 * s.octave

        /** The bars of a phrase whose last note starts at [lastStep]: 1, 2, 4 or 8. */
        fun phraseBarsOf(lastStep: Int): Int = listOf(1, 2, 4, 8).firstOrNull { lastStep < it * 16 } ?: 8

        /** The steps of [course]'s phrase of [role]: its [TutoCourse.lineBars], else the fewest bars holding [phrase]. */
        fun phraseSteps(course: TutoCourse, role: String, phrase: List<Note>): Int =
            16 * (course.lineBars[role] ?: phraseBarsOf((phrase.maxOfOrNull { it.start } ?: 0) / NoteClip.TICKS_PER_STEP))

        /**
         * [phrase] ([steps] long) played over [c]'s whole length, from its start; with [chords] (a
         * degree per bar), each bar moved along the key's scale from the chord it was written on to
         * the chord of the bar it lands on (« Copier » that follows the chords).
         */
        fun fitted(c: NoteClip, phrase: List<Note>, steps: Int = PHRASE_STEPS, chords: List<Int>? = null, key: Harmony? = null, floor: Int? = null): NoteClip {
            val each = steps * NoteClip.TICKS_PER_STEP
            val bar = 16 * NoteClip.TICKS_PER_STEP
            val times = (c.ticks + each - 1) / each
            val notes = (0 until times).flatMap { k ->
                phrase.map { n ->
                    val at = n.start + k * each
                    val shift = if (chords == null || key == null || k == 0) 0 else nearest(chords[(at / bar) % chords.size] - chords[(n.start / bar) % chords.size], key)
                    n.copy(start = at, pitch = if (shift == 0) n.pitch else followed(n.pitch, shift, key!!, floor))
                }
            }
            return c.copy(notes = notes.filter { it.start < c.ticks }).sanitized()
        }

        /**
         * A move of [degrees] along [key]'s scale towards the nearest note (a fifth up is a fourth
         * down: synthwave's bass goes down to G1, F1, D1 rather than up), within half the scale.
         */
        fun nearest(degrees: Int, key: Harmony): Int {
            val n = key.scale.intervals.size.takeIf { key.scale != com.pocketstudio.model.Scale.Off && it > 0 } ?: 12
            val d = Math.floorMod(degrees, n)
            return if (d > n / 2) d - n else d
        }

        /**
         * Review (2026-10-29, MOYEN 6): the lowest note « Copier » moves a bass to, Mi1 (41 Hz). Under it
         * a phone plays nothing: pop's « I V vi IV » took its bass from Mi1 down to Si0 (31 Hz).
         */
        const val BASS_FLOOR = 28


        /** [pitch] moved [degrees] along [key]'s scale ([byDegrees]), an octave up while under [floor]. */
        fun followed(pitch: Int, degrees: Int, key: Harmony, floor: Int? = null): Int {
            var p = byDegrees(pitch, degrees, key)
            if (floor != null && p != pitch) while (p < floor) p += 12
            return p.coerceIn(0, 127)
        }

        /**
         * [pitch] moved [degrees] steps along [key]'s scale (2: a third up), a note out of the scale
         * by as many semitones as its root's degree moves; no scale: by semitones.
         */
        fun byDegrees(pitch: Int, degrees: Int, key: Harmony): Int {
            val ints = key.scale.intervals
            if (degrees == 0) return pitch
            if (key.scale == com.pocketstudio.model.Scale.Off || ints.isEmpty()) return pitch + degrees
            val n = ints.size
            val at = ints.indexOf(Math.floorMod(pitch - key.root, 12))
            val octave = Math.floorDiv(pitch - key.root, 12)
            fun degreePitch(o: Int, d: Int) = key.root + 12 * (o + Math.floorDiv(d, n)) + ints[Math.floorMod(d, n)]
            if (at < 0) return pitch + degreePitch(0, degrees) - degreePitch(0, 0)
            return degreePitch(octave, at + degrees)
        }

        private val cache = ConcurrentHashMap<String, TutoTarget>()
        fun of(style: String): TutoTarget? = StarterWizard.style(style)?.let { s -> cache.getOrPut(style) { TutoTarget(s) } }

        /** Tests: [style]'s target made again (its course changed). */
        internal fun forget(style: String) { cache.remove(style) }
    }
}

/** « Écouter l'exemple »: [after] heard, after [before] when the step compares two parts. */
class TutoExample(val before: Project?, val after: Project)

/**
 * A block of the song's map: a part's [label], its [bars] and its [energy] (0..1: how many of its
 * bricks play) at its start, [energyEnd] at its end (the Montée climbs to its Drop).
 */
data class TutoMapBlock(val label: String, val bars: Int, val energy: Float, val energyEnd: Float = energy)

/** What a step needs before the user can do it ([TutoChecks.need]); the panel's main button meets it. */
sealed class TutoNeed {
    /** The drum loop at least [bars] bars long (« Passer à 2 mesures »). */
    data class Bars(val bars: Int) : TutoNeed()
    /** A track for [role] ("bass", "pad", "lead", "sub"): « Créer la piste Basse ». */
    data class Track(val role: String) : TutoNeed()
    /** The part [label], made from the Groove as the step says: « Créer la partie « Intro » ». */
    data class Part(val label: String) : TutoNeed()
    /** The main loop named [label]. */
    data class Name(val label: String) : TutoNeed()
    /** Each part of the song its advised length. */
    data object Lengths : TutoNeed()
    /** The part [label] shown (the screens edit it). */
    data class Scene(val label: String) : TutoNeed()
    /**
     * « Copier sur les mesures suivantes »: what the user wrote of [role]'s line (its first 4 bars,
     * the hats' first bar) repeated over the next bars (testers, lot « tuto 4 »: the creative
     * gesture is the user's, the copying a button).
     */
    data class Copy(val role: String) : TutoNeed()
    /**
     * What the chapters before the step make, missing here (tour 7, audit « Fable », rule R-C: a chapter opened from
     * the list on a project without its loop, its tracks or its parts): « Poser ce qui manque » puts it in, as
     * « Montre-moi » of those chapters does; [chapter], the first of them with something left to do (1: the first).
     */
    data class Course(val chapter: Int) : TutoNeed()
    /**
     * Tour 14, G1: the curve drawn on a « Boucle » lane (the app's new lane) where the step asks « Par partie »:
     * « Par partie » moves it into the part [label] (a loop curve would sweep in every part, b/280).
     */
    data class PerPart(val label: String) : TutoNeed()
    /** Lot REP-FILTRE: the part [label], made but played nowhere in the song, put in it: the step's curve is drawn over its bars. */
    data class InSong(val label: String) : TutoNeed()
}

/** What a frame of « Montre-moi » sounds: pad [lane], or [pitches] on track [track]. */
data class TutoSound(val lane: Int? = null, val track: Int? = null, val pitches: List<Int> = emptyList())

/** « Montre-moi »: [frames] shown one after the other, each with its [sounds] entry (null: silent). */
class TutoDemo(val frames: List<Project>, val sounds: List<TutoSound?>)

/**
 * The detectors of the steps ([done], tolerant: a pattern close enough passes), « Montre-moi »
 * ([show]: the step's target written into the project, null when the step has none) and the
 * examples ([example]: sandboxes made from the target, the user's project untouched).
 */
object TutoChecks {
    /** The pads of each drum role ([StarterWizard.Role]'s lanes; the open hat counts as a hat). */
    internal val ROLE_LANES = mapOf("kick" to setOf(0, 1), "snare" to setOf(2, 3), "clap" to setOf(4), "hat" to setOf(5, 6))
    /** Every drum role a course can name ([StarterWizard.Role] ids: "kick", "open_hat", "ride", "rumble", "808"…). */
    val DRUM_ROLES: List<String> = StarterWizard.Role.entries.map { it.id }
    const val CRASH_LANE = 12
    internal const val LOW = 52
    /**
     * The Montée's last cells left silent before the Drop (the gap step's): its last beat (Théo, lot
     * « tuto 5 »: two 16ths, 86 ms, is no silence; in jump up a beat is cut, or a bar).
     */
    const val GAP_CELLS = 4
    /** The last roll before the silence: this many hits in its cell or more. */
    internal const val FILL_REPEATS = 3
    /** How much a drawn curve must climb to « monter ». */
    internal const val RISE = 0.2f
    /** The Guide's card the app marks done once the song is exported and its share sheet opened. */
    const val SHARED_CARD = "share.ready"
    /** The open hat's pad (« Charley ouvert »). */
    internal const val OPEN_HAT_LANE = 6

    /** What a check is about: "lane:hat:rolls" → "hat", "notes:bass" → "bass", "send:0" → "0". */
    fun argOf(check: String): String = check.substringAfter(':', "").let { if (check.startsWith("lane:")) it.substringBefore(':') else it }

    fun laneOf(role: String): Int = StarterWizard.Role.entries.firstOrNull { it.id == role }?.lane ?: 0

    fun roleOfLane(lane: Int): String = ROLE_LANES.entries.firstOrNull { lane in it.value }?.key ?: "perc"

    /**
     * The pads of drum role [role] in [target]'s style: its own pad, and the pads that stand in for
     * it (the second kick, the open hat for the hats) when no other line of the style and no studio
     * voice plays there (techno's open hat has its own line: the hats are its pad alone; trap's
     * second kick is the 808; techno's rumble is on the second snare's).
     */
    fun lanesOf(role: String, target: TutoTarget?): Set<Int> {
        val base = lanesOf(role)
        if (target == null) return base
        val own = laneOf(role)
        val taken = target.style.lines.filter { it.role.id != role }.map { it.role.lane }.toSet() + target.assistantSong.padVoices.keys.filter { it != own }
        return base.filter { it == own || it !in taken }.toSet().ifEmpty { setOf(own) }
    }

    /**
     * The sets of pads that may hold [role]'s [line] whole: the role's ([lanesOf]), or the one pad its words name
     * (C18T-29, V1-117: « le pad du shaker » is the pad of the line's voice, not the hats' one). One or the other,
     * never a line half on each. A pad a studio voice holds is not free for a line.
     */
    internal fun padSets(role: String, target: TutoTarget, line: StarterWizard.Line): List<Set<Int>> {
        val own = lanesOf(role, target)
        val named = line.voice?.takeIf { it !in own && it in 0 until DrumPattern.PAD_COUNT && it !in target.assistantSong.padVoices.keys }
        return listOfNotNull(own, named?.let { setOf(it) })
    }

    /** The pads of [padSets] that hold [line] in [d] ([laneMatches]), null when none does. */
    internal fun padsHolding(d: DrumPattern, role: String, target: TutoTarget, line: StarterWizard.Line, perBar: Int, rolls: Boolean = false, soft: Boolean = false): Set<Int>? =
        padSets(role, target, line).firstOrNull { laneMatches(d, it, line, perBar, rolls = rolls, soft = soft) && it.none { pad -> writtenNow(d, pad, role, target) || begunThere(d, pad, role, target) } }
            // C18T-N11, V1-117: a line ticked on a spare pad stays there once the pads that had sent it away are free again.
            ?: (if (role in target.laid.orEmpty()) sparePads(role, target, line) else freePads(d, role, target, line)).map { setOf(it) }.firstOrNull { laneMatches(d, it, line, perBar, rolls = rolls, soft = soft) }

    /**
     * Whether pad [pad] of [d] holds the line of another role that goes there (its own pad, or the one its words name):
     * the shaker on the wood's pad, whole or with a hit or two off ([nearly]). Not when that line is whole on another of
     * its pads, nor when they are on [role]'s own pad, [line] nowhere else, and the course asks for the other only later
     * and has not been laid ([TutoTarget.laid], else its own pad still empty; the congas of one bar made two are the wood's
     * cells): these hits are then [role]'s own [line], being written.
     */
    internal fun heldByAnother(d: DrumPattern, pad: Int, role: String, target: TutoTarget, line: StarterWizard.Line): Boolean {
        val mine = StarterWizard.hits(line, d.steps).keys
        val there = cellsOn(d, pad)
        if (there.isEmpty()) return false
        if (begunThere(d, pad, role, target) || leftOfAnother(d, pad, role, target)) return true
        if (there == mine) return false
        val begunHere = pad == laneOf(role) && fit(there, mine) > 0 && (lanesOf(role, target) + listOfNotNull(line.voice)).none { it != pad && fit(cellsOn(d, it), mine) > 0 }
        val turn = turnOf(role, target)
        return target.style.lines.any { o ->
            if (o.role.id == role || (o.role.lane != pad && o.voice != pad)) return@any false
            if (begunHere && (target.laid?.let { o.role.id !in it } ?: (o.role.lane != pad && cellsOn(d, o.role.lane).isEmpty())) && turnOf(o.role.id, target) > turn) return@any false
            val theirs = StarterWizard.hits(o, d.steps).keys
            theirs.isNotEmpty() && (there == theirs || nearly(there, theirs, mine)) &&
                (lanesOf(o.role.id, target) + listOfNotNull(o.role.lane, o.voice)).none { it != pad && cellsOn(d, it) == theirs }
        }
    }

    /** Whether pad [pad] is the one where another role was begun then passed ([TutoMemory.begun]), hits of it still there. */
    private fun begunThere(d: DrumPattern, pad: Int, role: String, target: TutoTarget): Boolean =
        role !in target.laid.orEmpty() && target.begun.any { (o, on) ->
            o != role && on == pad && o !in target.away && target.line(o)?.let { fit(cellsOn(d, pad), StarterWizard.hits(it, d.steps).keys) > 0 } == true
        }

    /**
     * Whether pad [pad] holds what is left of another role's line, ticked then partly erased: only cells of it, on a pad
     * it goes on, no other pad further on it. Never against [role] once ticked itself.
     */
    private fun leftOfAnother(d: DrumPattern, pad: Int, role: String, target: TutoTarget): Boolean {
        val laid = target.laid ?: return false
        if (role in laid) return false
        val there = cellsOn(d, pad)
        return target.style.lines.any { o ->
            if (o.role.id == role || o.role.id !in laid || o.role.id in target.away || (o.role.lane != pad && o.voice != pad)) return@any false
            val theirs = StarterWizard.hits(o, d.steps).keys
            theirs.containsAll(there) && d.lanes.indices.none { it != pad && fit(cellsOn(d, it), theirs) > there.size && !holdsAThird(d, it, role, o.role.id, target) }
        }
    }

    /** Whether pad [pad] holds, whole, the line of a role that is neither [role] nor [other]: it says nothing of theirs. */
    private fun holdsAThird(d: DrumPattern, pad: Int, role: String, other: String, target: TutoTarget): Boolean = target.style.lines.any { l ->
        l.role.id != role && l.role.id != other && (l.role.lane == pad || l.voice == pad) && StarterWizard.hits(l, d.steps).keys == cellsOn(d, pad)
    }

    /** [memory] once [step] is left undone in [p]: the pad its line was begun on, unless another line is whole there. */
    fun left(memory: TutoMemory, step: TutoStep, p: Project, target: TutoTarget): TutoMemory {
        if (!step.check.startsWith("lane:")) return memory
        val role = argOf(step.check)
        val d = sceneAt(p, p.scene).drums
        val line = target.line(role) ?: return memory
        val pad = padFor(d, role, target, line)
        val there = cellsOn(d, pad)
        val begun = fit(there, StarterWizard.hits(line, d.steps).keys) > 0 &&
            target.style.lines.none { o -> o.role.id != role && (o.role.lane == pad || o.voice == pad) && StarterWizard.hits(o, d.steps).keys == there }
        return memory.copy(begun = if (begun) memory.begun + (role to pad) else memory.begun - role)
    }

    /**
     * [memory] after a look at [p], [done] ticked and [current] shown. A role is away from a part once none of its pads
     * holds a beginning of its line there; it is back when its own step is shown with hits of it, or when the line comes
     * back whole at once on a pad that was empty (« Annuler »).
     */
    fun looked(memory: TutoMemory, p: Project, done: Set<String>, current: TutoStep?, target: TutoTarget): TutoMemory {
        val roles = target.lanesDone(done) + memory.begun.keys
        val mine = current?.check?.takeIf { it.startsWith("lane:") }?.let(::argOf)
        val away = HashMap<Int, Set<String>>()
        val blank = HashMap<Int, Set<Int>>()
        for (i in p.allScenes.indices) {
            val d = sceneAt(p, i).drums
            blank[i] = d.lanes.indices.filterTo(HashSet()) { cellsOn(d, it).isEmpty() }
            away[i] = roles.filterTo(HashSet()) { role ->
                val line = target.line(role) ?: return@filterTo false
                val cells = StarterWizard.hits(line, d.steps).keys
                val homes = homes(role, target, line) + lanesOf(role, target)
                val some = homes.any { fit(cellsOn(d, it), cells) > 0 } || sparePads(role, target, line).any { 2 * fit(cellsOn(d, it), cells) >= cells.size }
                if (role !in memory.away[i].orEmpty()) return@filterTo !some
                !(role == mine && some) && homes.none { it in memory.blank[i].orEmpty() && cellsOn(d, it) == cells }
            }
        }
        val next = memory.copy(away = away, blank = blank, shown = p.scene)
        return next.copy(begun = memory.begun - target.lanesDone(done) - next.gone)
    }

    /** Whether [p] holds nothing to share yet: a share made then is not the user's song's (C18T-N11, V1-115). */
    fun nothingToShare(p: Project): Boolean = p.liveTake.isBlank() && p.audioTracks.isEmpty() && p.allScenes.indices.all { sceneAt(p, it).isEmpty }

    /** Whether pad [pad] holds the line of the step shown, still to do, and not [role]'s: hits under way tick no other line. */
    private fun writtenNow(d: DrumPattern, pad: Int, role: String, target: TutoTarget): Boolean {
        val now = target.writing?.takeIf { it != role && laneOf(it) == pad && target.laid.orEmpty().none { r -> r == role } } ?: return false
        return target.line(now)?.let { fit(cellsOn(d, pad), StarterWizard.hits(it, d.steps).keys) > 0 } == true
    }

    /** The place of [role]'s first "lane:" step in [target]'s course; past them all when it has none. */
    private fun turnOf(role: String, target: TutoTarget): Int =
        TutoCourse.of(target.style.id)?.chapters.orEmpty().flatMap { it.steps }.indexOfFirst { it.check.startsWith("lane:") && argOf(it.check) == role }
            .let { if (it < 0) Int.MAX_VALUE else it }

    /** How well [there] is a beginning of [mine]: its cells of the line less its others, 0 at least. */
    private fun fit(there: Set<Int>, mine: Set<Int>): Int = there.sumOf { c -> if (c in mine) 1 else -1 }.coerceAtLeast(0)

    /** The cells of pad [pad] inside [d]'s loop. */
    private fun cellsOn(d: DrumPattern, pad: Int): Set<Int> = d.lanes.getOrNull(pad)?.hits.orEmpty().keys.filterTo(HashSet()) { it < d.steps }

    /** [there] is [theirs] with a few hits off (one in four at most), and neither a part of [mine] nor closer to it. */
    private fun nearly(there: Set<Int>, theirs: Set<Int>, mine: Set<Int>): Boolean {
        fun apart(a: Set<Int>, b: Set<Int>) = (a - b).size + (b - a).size
        val off = apart(there, theirs)
        return there.size > 1 && off <= maxOf(1, theirs.size / 4) && off < apart(there, mine) && !mine.containsAll(there)
    }

    /**
     * The other pads [role]'s [line] may go on, once its own and the one its words name each hold another line. Else none.
     * Never a pad of another line of the style, laid or not (the second kick too: a hit there would undo the kick's step).
     */
    private fun freePads(d: DrumPattern, role: String, target: TutoTarget, line: StarterWizard.Line): List<Int> {
        if (homes(role, target, line).any { !heldByAnother(d, it, role, target, line) }) return emptyList()
        return sparePads(role, target, line)
    }

    /** The pads no line of the style goes on, nor a studio voice: those of [freePads], whatever they hold. */
    private fun sparePads(role: String, target: TutoTarget, line: StarterWizard.Line): List<Int> {
        val others = target.style.lines.filter { it.role.id != role }.flatMap { lanesOf(it.role.id, target) + listOfNotNull(it.role.lane, it.voice) }.toSet()
        // The pads of its own family first: a shaker goes on a percussion pad before a tom.
        val family = line.role.builtIn
        return (0 until DrumPattern.PAD_COUNT).filter { it !in target.assistantSong.padVoices.keys && it !in others }
            .sortedBy { family.indexOf(it).let { at -> if (at < 0) family.size else at } }
    }

    /** The two pads of [role]'s [line]: its own, then the one its words name, when a line may go there ([padSets]). */
    private fun homes(role: String, target: TutoTarget, line: StarterWizard.Line): List<Int> =
        listOf(laneOf(role)) + padSets(role, target, line).drop(1).flatten()

    /**
     * The pad [role]'s [line] is written on in [d]: its own, or the one its words name when more of
     * the line is there already or another line is laid on its own; with both taken, one that holds the line already, else an empty one.
     */
    internal fun padFor(d: DrumPattern, role: String, target: TutoTarget, line: StarterWizard.Line): Int {
        val cells = StarterWizard.hits(line, d.steps).keys
        // As far on both: the one with hits of the line (a hit a bar for one every two: as many too many as right).
        val furthest = compareBy<Int>({ fit(cellsOn(d, it), cells) }, { pad -> cellsOn(d, pad).count { it in cells } })
        val home = homes(role, target, line).filter { !heldByAnother(d, it, role, target, line) }.maxWithOrNull(furthest)
        // C18T-N11, V1-117: ticked on a spare pad, it is still that pad's when its own are free again.
        if (home != null && role in target.laid.orEmpty()) sparePads(role, target, line).maxWithOrNull(furthest)
            ?.takeIf { spare -> fit(cellsOn(d, spare), cells).let { 2 * it >= cells.size && it > fit(cellsOn(d, home), cells) } }?.let { return it }
        home?.let { return it }
        // On a spare pad, half of the line at least or nothing but it: a few hits of the user's own are no beginning of it.
        val free = freePads(d, role, target, line)
        return free.filter { l -> cellsOn(d, l).let { it.isNotEmpty() && (cells.containsAll(it) || 2 * fit(it, cells) >= cells.size) } }.maxWithOrNull(furthest)
            ?: free.firstOrNull { cellsOn(d, it).isEmpty() } ?: laneOf(role)
    }

    /** The pads that play [role] in [d]: those holding its line, else its own and the one its words name, but another line's. */
    internal fun padsPlaying(d: DrumPattern, role: String, target: TutoTarget, perBar: Int): Set<Int> {
        val line = target.line(role) ?: return lanesOf(role, target)
        return padsHolding(d, role, target, line, perBar)
            ?: padSets(role, target, line).map { s -> s.filterNot { heldByAnother(d, it, role, target, line) }.toSet() }
                .firstOrNull { s -> s.any { l -> d.lanes.getOrNull(l)?.hits.orEmpty().keys.any { it < d.steps } } } ?: emptySet()
    }

    /** The pad a "lane:" or "offset:" step works on in the part of [p] shown, null for any other step. */
    fun padOf(step: TutoStep, p: Project, target: TutoTarget): Int? {
        val d = sceneAt(p, p.scene).drums
        return when (val kind = TutoKind.of(step.check)) {
            is Lane -> target.line(kind.role, partOf(step))?.let { padFor(d, kind.role, target, it) }
            is Offset -> padsPlaying(d, kind.role, target, p.stepsPerBar).let { on -> laneOf(kind.role).takeIf { it in on } ?: on.minOrNull() }
            else -> null
        }
    }

    /** Whether [d] holds [line] on one of [padSets]. */
    internal fun laneLaid(d: DrumPattern, role: String, target: TutoTarget, line: StarterWizard.Line, perBar: Int, rolls: Boolean = false, soft: Boolean = false): Boolean =
        padsHolding(d, role, target, line, perBar, rolls, soft) != null

    /** The drum role pad [lane] plays in [target]'s style: the line's on its pad, else the role it stands in for, else "perc". */
    fun roleOfLane(lane: Int, target: TutoTarget?): String {
        if (target == null) return roleOfLane(lane)
        target.style.lines.firstOrNull { it.role.lane == lane }?.let { return it.role.id }
        return ROLE_LANES.keys.firstOrNull { lane in lanesOf(it, target) } ?: "perc"
    }

    /** A signature of what a "changed:…" step watches (its value when the step began is the baseline). */
    fun signature(what: String, p: Project): Any? = TutoKind.of("changed:$what").arm(p)

    /** The synth knobs a "changed:synth:<role>:<KNOB>+<KNOB>" step turns up, by their [SynthPatch] names. */
    internal val KNOBS = mapOf(
        "CUTOFF" to SynthPatch.CUTOFF, "RESONANCE" to SynthPatch.RESONANCE, "OSC2_DETUNE" to SynthPatch.OSC2_DETUNE,
        "GLIDE" to SynthPatch.GLIDE, "A_ATTACK" to SynthPatch.A_ATTACK, "UNISON_DETUNE" to SynthPatch.UNISON_DETUNE,
    )

    /**
     * The knob read as the screen shows it: its 0..1 value as a rounded percent (SynthScreen draws
     * « (value × 100) rounded »). Tour 6 control seat (tuto Pro, chapter 7): « au moins 15 » was counted on the raw
     * value with a strict `v ≥ was + 0.15`, so a move the screen showed as +15 could be refused (its raw delta a
     * little under 0.15 after rounding) and only +20 ticked it. The step counts what the instruction and the screen
     * say: the shown percent gone up by at least 15.
     */
    internal fun knobPct(x: Float): Int = (x * 100f).roundToInt()
    internal const val KNOB_STEP_PCT = 15

    /**
     * Synth knob [k] ([SynthPatch] index) as track [t] plays it: its synth's, or the Plaits knob doing
     * the same ([PlaitsPatch.knobFor]: the « Lead filtré »'s filter, techno Pro); null: its sound has none.
     */
    fun knobValue(t: InstrumentTrack, k: Int): Float? = when (t.engine) {
        0 -> t.synth.get(k)
        1 -> com.pocketstudio.model.PlaitsPatch.knobFor(t.plaits.model, k)?.let { t.plaits.engineValues()[it] }
        else -> null
    }

    /** [t] with knob [k] at [v] where its sound has it ([knobValue]). */
    fun withKnob(t: InstrumentTrack, k: Int, v: Float): InstrumentTrack = when (t.engine) {
        0 -> t.copy(synth = t.synth.with(k, v))
        1 -> com.pocketstudio.model.PlaitsPatch.knobFor(t.plaits.model, k)?.let { t.copy(plaits = t.plaits.with(it, v)) } ?: t
        else -> t
    }

    /**
     * The knobs a "changed:synth:<role>:<KNOB>…" step names still short of « au moins 15 » since it began, each with
     * how many points the screen must still go up (tour 6, seat Bb-3: at +7 nothing said what was missing); empty when
     * none is short, for any other step, or without the step's [baseline].
     */
    fun knobsShort(step: TutoStep, p: Project, baseline: Any?): List<Pair<Int, Int>> {
        val c = step.check
        if (!c.startsWith("changed:synth:")) return emptyList()
        val (role, knobs) = knobsOf(c)
        val base = baseline as? List<*> ?: return emptyList()
        val now = trackFor(p, role)?.let { p.track(it) } ?: return emptyList()
        val before = (base.getOrNull(0) as? SynthPatch)?.let { s -> now.copy(synth = s, plaits = base.getOrNull(1) as? com.pocketstudio.model.PlaitsPatch ?: now.plaits) } ?: return emptyList()
        return knobs.mapNotNull { k ->
            val was = knobValue(before, k) ?: return@mapNotNull null
            val v = knobValue(now, k) ?: return@mapNotNull null
            val left = KNOB_STEP_PCT - (knobPct(v) - knobPct(was))
            if (left > 0 && knobPct(v) < 95) k to left else null
        }
    }

    /** Whether a knob of a "changed:synth:…" step was turned since it was reached, and one is still to turn: what is left comes first. */
    fun knobsStarted(step: TutoStep, p: Project, baseline: Any?): Boolean {
        val left = knobsShort(step, p, baseline)
        return left.isNotEmpty() && (left.size < knobsOf(step.check).second.size || left.any { it.second < KNOB_STEP_PCT })
    }

    /** The knobs of a "changed:synth:…" check (empty: any change counts) and its role. */
    internal fun knobsOf(check: String): Pair<String, List<Int>> {
        val spec = check.removePrefix("changed:synth:")
        return spec.substringBefore(':') to spec.substringAfter(':', "").split('+').mapNotNull { KNOBS[it.trim()] }
    }

    /** The tracks' strips a "changed:volumes:pad,lead" step lowers (the roles that have a track). */
    internal fun volumeChannels(p: Project, check: String): List<Int> =
        check.removePrefix("changed:volumes").removePrefix(":").split(',').filter { it.isNotBlank() }
            .mapNotNull { stripOf(p, it.trim()) }

    /**
     * The strips a "send:<bus>" step sends: the roles of its [TutoStep.target] when it names several
     * ("pad,clap": a track's or a pad's strip each), else the reverb's the « Accords » track and the
     * snare's pad, the echo's the lead.
     */
    fun sendChannels(p: Project, bus: Int, step: TutoStep? = null): List<Int> {
        val roles = step?.target?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
        // A target names the strips the text names (« pad,snare »: the chords and the snare; « pad »: the Accords alone, T14 N1).
        if (roles.isNotEmpty()) return roles.mapNotNull { r -> stripOf(p, r) }
        return if (bus == 0) listOfNotNull(trackFor(p, "pad")?.let(InstrumentTrack::mixerChannel), Mixer.FIRST_PAD + laneOf("snare"))
        else listOfNotNull(trackFor(p, "lead")?.let(InstrumentTrack::mixerChannel))
    }

    /** The strip of [role]: its track's ("bass", "pad", "lead", "sub"), the 303's ("acid") or its pad's ("snare"…); null when none. */
    fun stripOf(p: Project, role: String): Int? = when {
        role == TutoTarget.ACID -> AutoTarget.ACID_CHANNEL
        role in DRUM_ROLES -> Mixer.padChannel(laneOf(role))
        else -> trackFor(p, role)?.let(InstrumentTrack::mixerChannel)
    }

    /** The tracks' strips an "insert:<EFFECT>" step puts its effect on: each role of [TutoStep.target] ("sub,bass") that has a track. */
    internal fun insertChannels(p: Project, step: TutoStep): List<Int> =
        step.target.ifEmpty { "bass" }.split(',').mapNotNull { stripOf(p, it.trim()) }

    internal fun hasInsert(p: Project, ch: Int, effect: String): Boolean =
        p.mixer.channels.getOrNull(ch)?.inserts?.any { !it.bypass && it.effect.name == effect } == true

    internal fun sends(p: Project, ch: Int, bus: Int): Boolean = (p.mixer.channels.getOrNull(ch)?.sends?.getOrNull(bus) ?: 0f) > 0.05f

    /**
     * The strips a send or an effect step still has to do, in the order its text names them (testers,
     * lot « tuto 4 »: the reverb's « Accords » done, « Je le fais » went back there, never to the
     * snare); empty when done or for another kind of step. « Je le fais » goes to the first.
     */
    fun channelsToDo(step: TutoStep, p: Project): List<Int> = TutoKind.of(step.check).toDo(step, p)

    // ---- what the user's project holds ----

    /** Scene [i] as it is now (the one shown: its live content). */
    internal fun sceneAt(p: Project, i: Int): Scene = if (i == p.scene) p.currentSceneContent() else p.allScenes[i]

    /** Track [id]'s notes in scene [i] only. */
    internal fun sceneNotes(p: Project, i: Int, id: Int): List<Note> =
        if (i == p.scene) p.track(id).notes.notes else p.allScenes.getOrNull(i)?.let { s -> (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes }.orEmpty()

    internal fun notesOf(p: Project, id: Int): List<Note> =
        p.allScenes.flatMap { s -> (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes.orEmpty() }
            .ifEmpty { p.track(id).notes.notes }

    internal fun median(notes: List<Note>): Int = notes.map { it.pitch }.sorted().let { it[it.size / 2] }

    /** What track [id] plays: "bass", "sub", "pad", "lead", "pad2" (« Nappe »), "counter" (« Contre-chant ») by its name, else by its notes; null with neither. */
    fun roleOf(p: Project, id: Int): String? {
        namedRole(p, id)?.let { return it }
        val notes = notesOf(p, id).ifEmpty { return null }
        val chords = notes.groupBy { it.start }.values.any { it.size >= 2 }
        return when {
            // C18T-N11, AIL-36: a bassoon plays low and is no bass.
            median(notes) < LOW && !TrackRoles.isBassoonName(p.track(id).name) -> "bass"
            chords -> "pad"
            else -> "lead"
        }
    }

    /** « Basson », « Contrebasson », "bassoon": neither a bass nor a counter-melody by its letters (AIL-36). */
    private val BASSOON = Regex("((contre|contra|double)[ -]?)?basso?ons?(?![a-z])")

    /** What track [id] plays by its name alone ("bass", "sub", "pad", "lead"), null when its name does not say. */
    internal fun namedRole(p: Project, id: Int): String? {
        val name = p.track(id).name.lowercase().replace(BASSOON, "")
        return when {
            "sub" in name -> "sub"
            // The tutorial's second pad and counter-melody (their own tracks, beside the chords and the lead).
            "contre" in name -> TutoTarget.COUNTER
            name.trim() == "nappe" -> TutoTarget.PAD2
            listOf("bass", "basse", "808").any { it in name } -> "bass"
            listOf("accord", "nappe", "pad", "chord").any { it in name } -> "pad"
            listOf("mélodie", "melod", "lead", "hoover").any { it in name } -> "lead"
            else -> null
        }
    }

    /** The track playing [role] (one with notes first), null when none does. */
    fun trackFor(p: Project, role: String): Int? {
        val ids = p.instrumentTracks.map { it.id }.filter { roleOf(p, it) == role }
        return ids.firstOrNull { notesOf(p, it).isNotEmpty() } ?: ids.firstOrNull()
    }

    /** What plays in scene [s]: its pads with hits, its tracks with notes, the 303. */
    fun bricks(s: Scene): Set<String> = buildSet {
        s.drums.lanes.forEachIndexed { i, l -> if (l.hits.keys.any { it < s.drums.steps }) add("pad:$i") }
        if (s.synthNotes.notes.isNotEmpty()) add("inst:0")
        s.trackNotes.forEach { (id, c) -> if (c.notes.isNotEmpty()) add("inst:$id") }
        if (s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate }) add("acid")
    }

    /** Whether a part's [label] is the one a course calls [wanted] (as written, or as shown). */
    internal fun isLabel(label: String, wanted: String): Boolean = labelIs(label, wanted)

    internal fun labelIs(label: String, wanted: String): Boolean {
        val l = label.trim()
        return l.equals(wanted, ignoreCase = true) || l.equals(Scene.shownLabel(wanted), ignoreCase = true) ||
            (wanted == "Fin" && l.equals("Outro", ignoreCase = true))
    }

    /** The scene named [label], empty or not (a part whose pads are all to write), -1 when none. */
    internal fun namedScene(p: Project, label: String): Int = sceneLabelled(p, label).takeIf { it >= 0 } ?: p.allScenes.indexOfFirst { labelIs(it.label, label) }

    internal fun sceneLabelled(p: Project, label: String): Int = p.allScenes.indexOfFirst { labelIs(it.label, label) && !it.isEmpty }

    /**
     * What plays in the part named [label], shown or not (lot « tuto-flèches »: while the song plays, a part just made
     * is not the one shown yet); null when there is none.
     */
    fun partContent(p: Project, label: String): Scene? = sceneLabelled(p, label).takeIf { it >= 0 }?.let { sceneAt(p, it) }

    /** The user's main loop: the scene named Groove, else the one where the most plays. */
    fun grooveOf(p: Project): Int {
        val all = p.allScenes
        return sceneLabelled(p, "Groove").takeIf { it >= 0 } ?: all.indices.maxByOrNull { bricks(all[it]).size } ?: 0
    }

    /**
     * The hits of a drum role in [d], over all its pads ([lanesOf]): EVERY dotted cell (the
     * target's line over the whole loop, as « Je le fais » shows it) holds a hit, and no other cell
     * does (n° 34; « Montre-moi » clears the role's other pads too). The loop must be as long as the line first
     * (« Passer à 2 mesures »), in Facile as in Pro: its second bar's cells are cells to fill too.
     */
    internal fun laneMatches(d: DrumPattern, lanes: Set<Int>, line: StarterWizard.Line, perBar: Int, rolls: Boolean = false, soft: Boolean = false): Boolean {
        if (d.steps < line.pattern.length.coerceAtMost(4 * perBar.coerceAtLeast(1))) return false
        val wanted = StarterWizard.hits(line, d.steps).ifEmpty { return false }
        val hits = HashMap<Int, Hit>()
        lanes.forEach { l -> d.lanes.getOrNull(l)?.hits?.forEach { (s, h) -> if (s < d.steps) hits[s] = h } }
        val mine = hits.keys
        // Audit ultra round 1, n° 34 (seat B d: « Bravo » with steps 1, 3 and 11 for a two-step on 1 and 11): no hit
        // more than the dotted cells; one there is crossed out on the grid ([toErase]) until it is taken away.
        if (!(mine.containsAll(wanted.keys) && (mine - wanted.keys).isEmpty())) return false
        // Tour 6, T3: a step that asks for « Doux » wants its soft cells soft (« Doux » or « Moyen »), not at 100 %.
        // Tour 10, V3: a line's soft 'x' is 0.6, above SOFT_VELOCITY: such a cell played at full strength is not soft either.
        if (soft && softCellsOf(wanted).any { (hits[it]?.velocity ?: 1f) > SOFT_LINE }) return false
        // "lane:hat:rolls": each roll of the line (trap's hats, a « 3 »: three hits in one cell) rolled there too.
        return !rolls || wanted.all { (s, h) -> (h.repeats < 2 || (hits[s]?.repeats ?: 1) == h.repeats) && (hits[s]?.span ?: 1) == h.span }
    }

    /**
     * Tour 6, T3: on since TutoJourneyTest plays a step's soft cells as its consigne says (long press › « Doux »).
     * Off: a step that asks for « Doux » ticks at any strength again.
     */
    const val SOFT_HITS_CHECKED = true

    /** A hit this soft or softer is « doux » (the force menu's « Doux » 0.2 and « Moyen » 0.5; a line's 'o' is 0.35). */
    internal const val SOFT_VELOCITY = 0.5f

    /** Tour 10, V3: a line's cell under this is a soft one (its 'x' 0.6, its 'o' 0.35), and a played hit over it is not. */
    const val SOFT_LINE = 0.7f

    /**
     * The cells of a line's [hits] played softer than its others. C18T-29, V1-021: a line written with soft hits alone
     * ('x' and 'o') has its 'o' under its 'x': only those are to soften, never every cell of the line.
     */
    fun softCellsOf(hits: Map<Int, Hit>): Set<Int> {
        val soft = hits.filterValues { it.velocity < SOFT_LINE }
        val softer = soft.filterValues { it.velocity <= SOFT_VELOCITY }
        return if (soft.size == hits.size && softer.isNotEmpty() && softer.size < soft.size) softer.keys else soft.keys
    }

    /** « Tous doux » plays its cells at the force sheet's « Doux ». */
    const val SOFTENED = 0.2f

    /**
     * C18T-29, V1-021: the hits [step] wants soft and [p] plays loud in the part shown, by pad: what « Tous doux »
     * softens at once. Empty for a step that asks for no softness, or in a part that is not its own.
     */
    fun loudToSoften(step: TutoStep, p: Project, target: TutoTarget): Map<Int, Set<Int>> {
        val c = step.check
        val d = sceneAt(p, p.scene).drums
        fun hitsOf(l: Int) = d.lanes.getOrNull(l)?.hits.orEmpty().filterKeys { it < d.steps }
        if (c == "velocity:hat") {
            val beat = (p.stepsPerBar / 4).coerceAtLeast(2)
            val lanes = lanesOf("hat", target)
            val between = lanes.flatMap { l -> hitsOf(l).filterKeys { it % beat == beat / 2 }.values }.minOfOrNull { it.velocity } ?: return emptyMap()
            return lanes.associateWith { l -> hitsOf(l).filter { (s, h) -> s % beat == 0 && h.velocity + 0.15f > between }.keys }.filterValues { it.isNotEmpty() }
        }
        if (!c.startsWith("lane:") || !softChecked(step, target) || !TutoPlay.inItsPart(step, p) || heldElsewhere(step, p, target)) return emptyMap()
        val line = target.line(argOf(c), partOf(step)) ?: return emptyMap()
        val soft = softCellsOf(StarterWizard.hits(line, d.steps))
        // The pads where the line is, or where it goes: never the hits of another line laid there.
        val role = argOf(c)
        val pads = padsHolding(d, role, target, line, p.stepsPerBar)
            ?: (padSets(role, target, line).flatten().filterNot { heldByAnother(d, it, role, target, line) } + padFor(d, role, target, line)).toSet()
        return pads.associateWith { l -> hitsOf(l).filter { (s, h) -> s in soft && h.velocity > SOFT_LINE }.keys }
            .filterValues { it.isNotEmpty() }
    }

    /**
     * [p] with the hits of [loudToSoften] played soft, the others as they are; but the hats between the beats already as
     * soft go up to « Fort » (C18T-N11, V1-021: with one of them soft, the beats softened were never softer than it).
     */
    fun softened(step: TutoStep, p: Project, target: TutoTarget): Project {
        val loud = loudToSoften(step, p, target)
        if (loud.isEmpty()) return p
        val beat = (p.stepsPerBar / 4).coerceAtLeast(2)
        val hats = if (step.check == "velocity:hat") lanesOf("hat", target) else emptySet()
        // As [hatBars] hears them: the loudest of a cell over the hats' pads.
        val up = hats.flatMap { l -> p.drums.lanes[l].hits.entries.map { it.key to it.value.velocity } }.filter { it.first % beat == beat / 2 }
            .groupBy({ it.first }, { it.second }).filterValues { it.max() < SOFTENED + 0.15f }.keys
        return p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l ->
            val cells = loud[i].orEmpty()
            val raised = if (i in hats) up else emptySet()
            if (cells.isEmpty() && raised.isEmpty()) l
            else l.copy(hits = l.hits.mapValues { (s, h) -> if (s in cells) h.copy(velocity = SOFTENED) else if (s in raised) h.copy(velocity = 1f) else h })
        }))
    }

    /** The parts [step] looks at, the one shown first: what is left is named where the user is. */
    private fun shownFirst(step: TutoStep, p: Project): List<Scene> {
        val part = partOf(step)
        val at = p.allScenes.indices.filter { part == null || labelIs(p.allScenes[it].label, part) }
        return at.sortedByDescending { it == p.scene }.map { sceneAt(p, it) }
    }

    /**
     * The part [step] is made in when it is not the one shown (its place in the song), null when it is: its own part
     * ([partsOf]), the part that holds it already ([heldElsewhere]).
     */
    fun otherPart(step: TutoStep, p: Project, target: TutoTarget): Int? = when {
        !TutoPlay.inItsPart(step, p) -> partsOf(step).firstNotNullOfOrNull { part -> p.allScenes.indexOfFirst { it.label.equals(part, ignoreCase = true) }.takeIf { it >= 0 } }
        heldElsewhere(step, p, target) -> p.allScenes.indices.firstOrNull { it != p.scene && !heldElsewhere(step, p.switchScene(it), target) }
        else -> null
    }

    /**
     * C18T-29, V1-118: the part to open to correct [step], called back at the end of the course: [otherPart]; for a
     * line of the whole loop, the part where only its softness or its rolls are missing, else the main loop
     * ([grooveOf]). Null when the part shown is the one.
     */
    fun partToFix(step: TutoStep, p: Project, target: TutoTarget): Int? {
        otherPart(step, p, target)?.let { return it }
        val kind = TutoKind.of(step.check)
        if (step.part.isNotBlank() || !kind.wholeLoop || done(step, p, target)) return null
        val line = (kind as? Lane)?.let { target.line(it.role) }
        val laid = if (line == null || kind !is Lane) emptyList() else p.allScenes.indices.filter { laneLaid(sceneAt(p, it).drums, kind.role, target, line, p.stepsPerBar) }
        val at = p.scene.takeIf { it in laid } ?: laid.firstOrNull() ?: grooveOf(p)
        return at.takeIf { it != p.scene }
    }

    /**
     * A drum step that names the « Doux » button in every level's words (« appui long dessus, puis « Doux » »): its
     * soft cells count only played soft (tour 6, T3). A step that does not ask for it ticks at any strength.
     */
    fun asksSoft(step: TutoStep): Boolean = wordsOf(step).all { "« Doux »" in it }

    /** The words a step shows: at its level ([TutoStep.shownAt]), else both levels'. */
    internal fun wordsOf(step: TutoStep): List<String> =
        step.shownAt?.let { listOf(step.textFor(it)) } ?: listOfNotNull(step.text, step.textPro)

    /** Words asking for softer or harder hits (« un coup doux », « fantômes », « plus forts sur les temps », « à deux forces »: L28 SONS-16; « discret »: C18T-53, V1-260). */
    private val SOFT_WORDS = Regex("""vélocité|\bdoux\b|\bdouces?\b|fantômes?|plus forts?\b|accent|nuance|deux forces|\bdiscr(?:et|ète)s?\b""", RegexOption.IGNORE_CASE)

    /**
     * Lot 5 (T14 everywhere): a drum step whose words, at the level shown, ask for softer hits, or name « Doux »
     * ([asksSoft]): its soft cells count only played soft. A step read from the file (no level) asks it only by
     * naming « Doux » in both levels, as before.
     */
    fun wantsSoft(step: TutoStep): Boolean =
        asksSoft(step) || step.shownAt != null && wordsOf(step).all { SOFT_WORDS.containsMatchIn(it) }

    /** [step]'s soft cells checked now: it [wantsSoft] and no later step of its level teaches the softness ([leftToLater]). */
    fun softChecked(step: TutoStep, target: TutoTarget): Boolean =
        SOFT_HITS_CHECKED && wantsSoft(step) && LATER_SOFT !in leftToLater(step, target, step.shownAt)

    /**
     * A drum step that asks for « Doux » ([asksSoft]) whose dotted cells are all hit, nothing more, in a part it looks
     * at, but some soft one too loud: only the softness is missing (tour 6, seat Da-3: the panel folded, nothing said
     * it). False for any other step or state.
     */
    fun onlySoftnessMissing(step: TutoStep, p: Project, target: TutoTarget): Boolean {
        val c = step.check
        val kind = TutoKind.of(c)
        if (kind is Notes) return softChecked(step, target) && !done(step, p, target) && kind.matches(step, p, target, soft = false)
        if (!c.startsWith("lane:") || !softChecked(step, target) || done(step, p, target)) return false
        val arg = argOf(c)
        val line = target.line(arg, partOf(step)) ?: return false
        return scenesOf(p, partOf(step)).any { laneLaid(it.drums, arg, target, line, p.stepsPerBar, rolls = c.endsWith(":rolls")) }
    }

    /**
     * T14-TUTO-4, T14 N3 (« ne dit pas lesquelles »): the cells (counted from 1) of a "lane:" step's soft dots still
     * played loud, in the first part where every dotted cell is hit; empty when there is none to name.
     */
    fun softCellsLeft(step: TutoStep, p: Project, target: TutoTarget): List<Int> {
        val c = step.check
        if (!c.startsWith("lane:")) return emptyList()
        val arg = argOf(c)
        val line = target.line(arg, partOf(step)) ?: return emptyList()
        val (d, lanes) = shownFirst(step, p).firstNotNullOfOrNull { sc -> padsHolding(sc.drums, arg, target, line, p.stepsPerBar, rolls = c.endsWith(":rolls"))?.let { sc.drums to it } }
            ?: return emptyList()
        val hits = HashMap<Int, Hit>()
        lanes.forEach { l -> d.lanes.getOrNull(l)?.hits?.forEach { (s, h) -> if (s < d.steps) hits[s] = h } }
        return softCellsOf(StarterWizard.hits(line, d.steps)).filter { (hits[it]?.velocity ?: 1f) > SOFT_LINE }.sorted().map { it + 1 }
    }

    /**
     * L29-TUTO-2, TUTOA-65 (t9-23: every dotted cell hit, nothing moved, not a word of the rolls ×3 and the triplet left):
     * a "lane:…:rolls" step not done whose dotted cells are all hit, in its first part where they are: the cells (counted
     * from the loop's first, from 1) whose roll is still to make, then those whose triplet is. Null: nothing of that left.
     */
    fun rollsLeft(step: TutoStep, p: Project, target: TutoTarget): Pair<List<Int>, List<Int>>? {
        val c = step.check
        if (!c.startsWith("lane:") || !c.endsWith(":rolls") || done(step, p, target)) return null
        val arg = argOf(c)
        val line = target.line(arg, partOf(step)) ?: return null
        val (d, lanes) = shownFirst(step, p).firstNotNullOfOrNull { sc -> padsHolding(sc.drums, arg, target, line, p.stepsPerBar)?.let { sc.drums to it } } ?: return null
        val hits = HashMap<Int, Hit>()
        lanes.forEach { l -> d.lanes.getOrNull(l)?.hits?.forEach { (s, h) -> if (s < d.steps) hits[s] = h } }
        val wanted = StarterWizard.hits(line, d.steps)
        val rolls = wanted.filter { (s, h) -> h.repeats >= 2 && h.span == 1 && (hits[s]?.repeats ?: 1) != h.repeats }.keys.sorted().map { it + 1 }
        val triplets = wanted.filter { (s, h) -> h.span != 1 && (hits[s]?.span ?: 1) != h.span }.keys.sorted().map { it + 1 }
        return (rolls to triplets).takeIf { rolls.isNotEmpty() || triplets.isNotEmpty() }
    }

    /** REV-275: a "notes:" step's soft note still too loud shares its start with a loud one ([Notes.softInMixedChord]). */
    fun softInMixedChord(step: TutoStep, p: Project, target: TutoTarget): Boolean =
        (TutoKind.of(step.check) as? Notes)?.softInMixedChord(step, p, target) ?: false

    /** Whether one of [lanes] holds a triplet ([Hit.isTriplet]) inside the loop. */
    internal fun hasTriplet(d: DrumPattern, lanes: Set<Int>): Boolean =
        lanes.any { l -> d.lanes.getOrNull(l)?.hits?.any { (s, h) -> s < d.steps && h.isTriplet } == true }

    /**
     * "triplet:<role>" done in [d]: every triplet the style's line has on that pad where it fits (trap's hats: cells 13
     * and 15, tour 9, F032: cell 13 alone passed), else any triplet ([hasTriplet]).
     */
    internal fun tripletsDone(d: DrumPattern, role: String, target: TutoTarget): Boolean {
        val lane = laneOf(role)
        val wanted = target.line(role)?.let { StarterWizard.hits(it, d.steps) }.orEmpty().filter { (s, h) -> h.isTriplet && s + h.span <= d.steps }
        if (wanted.isEmpty()) return hasTriplet(d, lanesOf(role, target))
        val have = d.lanes.getOrNull(lane)?.hits.orEmpty()
        return wanted.keys.all { s -> have[s]?.isTriplet == true }
    }

    /**
     * « Montre-moi » of "triplet:<role>": the triplets of the style's line on that pad where they fit
     * (trap's hats: the last beat of the first bar), else one on the first bar's last beat: 3 hits over
     * its first 2 cells (a hit added there when there is none). Null when the loop has no room.
     */
    internal fun withTriplet(p: Project, role: String, target: TutoTarget): Project? {
        val lane = laneOf(role)
        val steps = p.drums.steps
        val fromLine = target.line(role)?.let { StarterWizard.hits(it, steps) }.orEmpty().filter { (s, h) -> h.isTriplet && s + h.span <= steps }
        val wanted = fromLine.ifEmpty {
            val at = (p.stepsPerBar - 4).coerceAtLeast(0)
            mapOf(at to Hit(p.drums.lanes[lane].hits[at]?.velocity ?: 0.6f, repeats = Hit.TRIPLET.first, span = Hit.TRIPLET.second))
        }
        var d = p.drums
        for ((s, h) in wanted.entries.sortedBy { it.key }) {
            d = d.setHit(lane, s, true, h.velocity).withSpread(lane, s, h.repeats, h.span)
        }
        return p.copy(drums = d).takeIf { hasTriplet(d, setOf(lane)) }
    }

    /** A wanted note this much softer than the line's loudest is one of its soft notes ([notesNuanced]). */
    internal const val NOTE_NUANCE = 0.15f

    /** Played, a soft note is at least this much softer than the loudest of the loud ones ([notesNuanced]). */
    internal const val NOTE_SOFTER = 0.1f

    /**
     * Tuto restes 2 (the drums' soft hits for notes): the soft notes of [wanted] (softer than its loudest by
     * [NOTE_NUANCE]) played in [mine] softer, by [NOTE_SOFTER], than the loudest of its loud ones. Relative, so
     * lowering the soft notes or raising the loud ones both do. True when [wanted] has no nuance.
     */
    internal fun notesNuanced(mine: List<Note>, wanted: List<Note>): Boolean {
        val top = wanted.maxOfOrNull { it.velocity } ?: return true
        val (soft, loud) = wanted.partition { it.velocity <= top - NOTE_NUANCE }
        if (soft.isEmpty() || loud.isEmpty()) return true
        // L33, REV-275: notes stacked on one place: a soft place reads its softest (the one set in « Force »), a loud
        // place its loudest; a loud copy no longer hides the soft note.
        val same = mine.groupBy { it.pitch to it.start }
        val loudest = loud.mapNotNull { w -> same[w.pitch to w.start]?.maxOf { it.velocity } }.maxOrNull() ?: return false
        return soft.all { w -> same[w.pitch to w.start]?.minOf { it.velocity }?.let { it <= loudest - NOTE_SOFTER } ?: false }
    }

    /** The notes [mine] hold every one of [wanted] (its pitch, its start): the dotted notes all written. */
    internal fun notesMatch(mine: List<Note>, wanted: List<Note>): Boolean {
        if (wanted.isEmpty()) return false
        val have = mine.map { it.pitch to it.start }.toSet()
        return wanted.all { (it.pitch to it.start) in have }
    }

    /**
     * Lot P01-C, SONS-64 (« une note trop courte ne valide pas l'étape »): each dotted note longer than a sixteenth is
     * written at least as long, give or take half a sixteenth (a note drawn to the target's end). Taps on short dotted
     * notes are not judged on their length.
     */
    internal fun notesLongEnough(mine: List<Note>, wanted: List<Note>): Boolean {
        val longest = mine.groupBy { it.pitch to it.start }.mapValues { (_, same) -> same.maxOf { it.length } }
        return wanted.filter { it.length > NoteClip.TICKS_PER_STEP }
            .all { w -> (longest[w.pitch to w.start] ?: 0) >= w.length - NoteClip.TICKS_PER_STEP / 2 }
    }

    /**
     * [notesMatch], and no wrong note beside them (tour 9, series 2, U6: « mes notes tombent à côté et le tuto les
     * accepte »): every note of [mine] that starts before [until] (ticks; all of them when null) is a note of [line].
     */
    internal fun notesExact(mine: List<Note>, wanted: List<Note>, line: List<Note>, until: Int?): Boolean {
        if (!notesMatch(mine, wanted)) return false
        if (!notesLongEnough(mine, wanted)) return false
        val allowed = (line + wanted).map { it.pitch to it.start }.toSet()
        return mine.all { (until != null && it.start >= until) || (it.pitch to it.start) in allowed }
    }

    /**
     * Each bar of a pattern whose 4 hats on the beats are all softer (by 0.15) than the 4 between
     * them: true, false (a bar of hats that does not swing), in bar order.
     */
    internal fun hatBars(d: DrumPattern, perBar: Int, target: TutoTarget? = null): List<Boolean> {
        val beat = (perBar / 4).coerceAtLeast(2)
        val v = HashMap<Int, Float>()
        lanesOf("hat", target).forEach { l -> d.lanes.getOrNull(l)?.hits?.forEach { (s, h) -> if (s < d.steps) v[s] = maxOf(v[s] ?: 0f, h.velocity) } }
        return (0 until d.steps step (4 * beat)).map { bar ->
            val on = (0 until 4).map { bar + it * beat }
            val off = on.map { it + beat / 2 }
            on.all { it in v } && off.all { it in v } && on.maxOf { v.getValue(it) } + 0.15f <= off.minOf { v.getValue(it) }
        }
    }

    /** Every bar of the pattern swings (testers, lot « tuto 4 »: the first bar alone was ticked, the second kept its loud beats). */
    internal fun hatsSwing(d: DrumPattern, perBar: Int, target: TutoTarget?): Boolean = hatBars(d, perBar, target).let { it.isNotEmpty() && it.all { b -> b } }

    internal fun lanesOf(role: String) = ROLE_LANES[role] ?: setOf(laneOf(role))

    /** Whether [step] is done in [p] ([baseline]: the [signature] when it began, for "changed:…"). */
    fun done(step: TutoStep, p: Project, target: TutoTarget, baseline: Any? = null): Boolean {
        val kind = TutoKind.of(step.check)
        if (kind is DrumFill) return kind.done(step, p, target, baseline) && fillCounted(step, p, target)
        if (kind is Offset) return kind.done(step, p, target, baseline) && offsetCounted(step, p, target, kind)
        if (kind !is Lane) return kind.done(step, p, target, baseline)
        // TUTOA-51: a line laid on a loop the course already made longer (« Passer à 2 mesures ») wants every bar of
        // that loop, so a one-bar loop holding the first bar right does not tick a step whose words count two.
        val bars = loopBefore(step, p, target)
        if (bars <= 1) return kind.done(step, p, target, baseline)
        val line = target.line(kind.role, partOf(step)) ?: return false
        val cells = bars * p.stepsPerBar
        return scenesOf(p, partOf(step)).any {
            it.drums.steps >= cells &&
                laneLaid(it.drums, kind.role, target, line, p.stepsPerBar, rolls = kind.rolls, soft = softChecked(step, target))
        }
    }

    /** A hit counts as played early or late from this many ms off its cell. */
    const val OFFSET_MS = 5f
    /** The offset « Montre-moi » gives. */
    internal const val SHOWN_OFFSET_MS = 15f

    internal fun offsetDone(d: DrumPattern, lanes: Set<Int>, early: Boolean): Boolean {
        val hits = lanes.flatMap { l -> d.lanes.getOrNull(l)?.hits?.filterKeys { it < d.steps }?.values.orEmpty() }
        if (hits.isEmpty()) return false
        return hits.count { if (early) it.offset <= -OFFSET_MS else it.offset >= OFFSET_MS } * 2 >= hits.size
    }

    /**
     * T18-14, V2-103 (two snares of four moved ticked « chaque coup »): every hit the words of [step] ask for is off its
     * cell, in one part: the loud ones alone when they say « coup fort » (the ghosts are free), half of them when they
     * say « la moitié » (then [offsetDone] is enough).
     */
    private fun offsetCounted(step: TutoStep, p: Project, target: TutoTarget, kind: Offset): Boolean {
        val words = wordsOf(step)
        if (words.any { "moitié" in it }) return true
        val loudOnly = words.any { "coup fort" in it }
        return p.allScenes.any { sc ->
            val hits = padsPlaying(sc.drums, kind.role, target, p.stepsPerBar)
                .flatMap { l -> sc.drums.lanes.getOrNull(l)?.hits?.filterKeys { it < sc.drums.steps }?.values.orEmpty() }
            val asked = if (loudOnly) hits.filter { it.velocity > SOFT_LINE }.ifEmpty { hits } else hits
            asked.isNotEmpty() && asked.all { if (kind.early) it.offset <= -OFFSET_MS else it.offset >= OFFSET_MS }
        }
    }

    /**
     * The swing that counts as the style's: the slider's number (%), give or take this many points. L28-TUTO-2, SONS-61:
     * 3 points ticked « 7 % » at 4 % (before the value was reached); the step marks its value on the slider and « − » / « + »
     * reach it to the point, so it ticks at that value only.
     */
    const val SWING_POINTS = 0

    /** A swing as the Rythme slider shows it: its share of [com.pocketstudio.model.Project.MAX_SWING], in whole %. */
    fun swingShown(swing: Double): Int = Math.round(swing / com.pocketstudio.model.Project.MAX_SWING * 100).toInt()

    /** A curve's shapes: "rise" (the Montée's), "fall", "wave" (up then down again in the part: the techno filter's cycle). */
    const val RISE_SHAPE = "rise"
    val CURVE_SHAPES = setOf(RISE_SHAPE, "fall", "wave", LOOP_SHAPE)

    /**
     * The wave drawn « Par partie » on the part's own loop, once a bar (control seat e of T0b, e-ch13: the
     * techno filter step asks for that mode and that loop; a song-wide curve is not what it asks).
     */
    const val LOOP_SHAPE = "loop"

    /**
     * The parts [step] works in ([TutoStep.part], comma separated): by default the Montée for the
     * fill, the gap and the curve, the Drop and the Drop 2 for the crash.
     */
    fun partsOf(step: TutoStep): List<String> = step.part.split(',').map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty {
        TutoKind.of(step.check).defaultParts
    }

    /**
     * Whether [step], one of the whole loop (a line of the pads, of a track, of the 303), holds in another part of [p]
     * and not in the part shown (tour 7, seat a, V4: the charleys and the bass done in the part A were dotted again in
     * a new part B). Such a step asks for nothing in the part shown.
     */
    fun heldElsewhere(step: TutoStep, p: Project, target: TutoTarget): Boolean {
        val c = step.check
        if (step.part.isNotBlank() || !TutoKind.of(c).wholeLoop || p.scenes.size < 2) return false
        // The part shown alone: the same check, read on a project that has no other part.
        return done(step, p, target) && !done(step, p.copy(scenes = emptyList(), scene = 0), target)
    }

    /** The part a drum step works in ([TutoStep.part], its first), null for one of the whole loop. */
    internal fun partOf(step: TutoStep): String? = step.part.split(',').map { it.trim() }.firstOrNull { it.isNotEmpty() }

    /** The scenes of [p] named [label] as they are now; every scene when [label] is null. */
    internal fun scenesOf(p: Project, label: String?): List<Scene> =
        p.allScenes.indices.filter { label == null || labelIs(p.allScenes[it].label, label) }.map { sceneAt(p, it) }

    /**
     * The hits of a "lane:" step's role in the part shown that no dotted cell asks for (n° 34: a hit too many
     * on the two-step), by lane; null when there is none, or when the part shown is not the step's.
     */
    internal fun laneExtras(step: TutoStep, p: Project, target: TutoTarget): Map<Int, Set<Int>>? {
        val role = argOf(step.check)
        val part = partOf(step)
        val shown = sceneAt(p, p.scene)
        if (part != null && !labelIs(shown.label, part)) return null
        val line = target.line(role, part) ?: return null
        val d = shown.drums
        val wanted = StarterWizard.hits(line, d.steps).keys.ifEmpty { return null }
        // C18T-29, V1-117: the line whole on the pad its words name: nothing to take away.
        if (padsHolding(d, role, target, line, p.stepsPerBar) != null) return null
        return (lanesOf(role, target) + padFor(d, role, target, line)).filter { !heldByAnother(d, it, role, target, line) }.mapNotNull { l ->
            d.lanes.getOrNull(l)?.hits?.keys?.filter { it < d.steps && it !in wanted }?.toSet()?.takeIf { it.isNotEmpty() }?.let { l to it }
        }.toMap().ifEmpty { null }
    }

    /** The pad a fill rolls on: its [TutoStep.target] when it is a drum role, else the snare. */
    fun fillRole(step: TutoStep): String = step.target.takeIf { it in DRUM_ROLES } ?: "snare"

    /**
     * The cells left silent before the Drop: a beat ([GAP_CELLS]) at the jump up's speed; a slow
     * style's beat is long, half of it there (a lo-fi at 84 BPM: two 16ths, 357 ms).
     */
    fun gapCells(step: TutoStep, target: TutoTarget): Int = step.length.takeIf { it > 0 } ?: if (target.style.bpm < SLOW_BPM) GAP_CELLS / 2 else GAP_CELLS

    /** The cells a fill ends before: its own [TutoStep.length], else its part's gap step's silence, else none. */
    fun fillEnd(step: TutoStep, target: TutoTarget): Int = step.length.takeIf { it > 0 } ?: gapStep(target, partsOf(step).first())?.let { gapCells(it, target) } ?: 0

    /** The course's gap step in the part [label], null when none. */
    fun gapStep(target: TutoTarget, label: String): TutoStep? =
        TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.firstOrNull { it.check == "gap" && labelIs(partsOf(it).first(), label) }

    /** The pads a gap step silences: those of its [TutoStep.target]'s drum roles, every pad when it names none. */
    fun gapLanes(step: TutoStep, target: TutoTarget?): Set<Int> {
        val roles = step.target.split(',').map { it.trim() }.filter { it in DRUM_ROLES }
        return if (roles.isEmpty()) (0 until DrumPattern.PAD_COUNT).toSet() else roles.flatMap { lanesOf(it, target) }.toSet()
    }

    /**
     * A tom fill (no roll) holds, beside the hits its part's line already has in the fill's beat, as many new hits as
     * its words count (BAL7-05 deep_house « les 2 cases encore vides », BAL7-06 reggaeton Pro « 2 cases à la suite »:
     * one of the two ticked, the line's own hits making up the three). The smaller count of the two levels' words, since
     * the check does not know the level; a roll, or words without a count, keep the fill's own rule.
     */
    private fun fillCounted(step: TutoStep, p: Project, target: TutoTarget): Boolean {
        if (buildsIn(step, target) || listOfNotNull(step.text, step.textPro).any { "« Roulement »" in it }) return true
        val asked = listOfNotNull(step.text, step.textPro).mapNotNull { FILL_COUNT.find(it)?.groupValues?.get(1)?.toIntOrNull() }.minOrNull() ?: return true
        val part = partsOf(step).first()
        val i = sceneLabelled(p, part).takeIf { it >= 0 } ?: return false
        val d = sceneAt(p, i).drums
        val beat = (p.stepsPerBar / 4).coerceAtLeast(1)
        val end = d.steps - fillEnd(step, target)
        val window = (end - beat) until end
        val role = fillRole(step)
        val all = lanesOf(role, target).flatMap { l -> d.lanes.getOrNull(l)?.hits?.keys.orEmpty() }.toSet()
        // The line's hits count as the line's only when the line is laid (all its hits before the fill's beat there):
        // reggaeton Facile never lays the timbales' line, its user's 3 cells are all new.
        val line = target.line(role, part)?.let { StarterWizard.hits(it, d.steps).keys }.orEmpty()
        val before = line.filter { it < window.first }
        val lined = if (before.isNotEmpty() && before.all { it in all }) line else emptySet()
        val want = asked.coerceAtMost(beat)
        // The asked run's cells the line already holds count for the user (afrobeats « 3 cases à la suite » over a line cell),
        // but a fill is never one new hit when two or more are asked (deep_house toms, reggaeton Pro).
        val inRun = ((end - want) until end).count { it in lined }
        return (all.filter { it in window } - lined).size >= maxOf(want - inRun, want.coerceAtMost(2))
    }

    private val FILL_COUNT = Regex("""(\d+) cases""")

    /** Whether the fill's pad is the one its part's build accelerates (the Montée's snare: a roll, not more hits, makes its fill). */
    internal fun buildsIn(step: TutoStep, target: TutoTarget): Boolean =
        target.buildStep?.let { b -> b.build == fillRole(step) && labelIs(partLabel(b), partsOf(step).first()) } ?: (fillRole(step) == "snare")

    /** Under this tempo the silence before a part is half a beat. */
    internal const val SLOW_BPM = 100.0

    /**
     * What a written 303 line still gets wrong: asked steps with another note (or none), accent or slide (SONS-05);
     * [extra]: the steps (by index) played where the line asked is silent (lot C18T-53, V1-256).
     */
    data class AcidFix(val notes: Int, val accents: Int, val slides: Int, val extra: List<Int> = emptyList())

    /** The steps [mine] plays where [wanted] is silent, over [wanted]'s length (the user's own bars after it are theirs). */
    private fun acidExtra(mine: AcidPattern, wanted: AcidPattern): List<Int> =
        (0 until minOf(mine.length, wanted.length)).filter { mine.steps.getOrNull(it)?.gate == true && wanted.steps.getOrNull(it)?.gate != true }

    /**
     * Lot C18T-N11: the 303 cells of the part shown to empty for [step] (a 303 line's, not done yet): drawn crossed out,
     * a touch empties them. None for any other step.
     */
    fun acidToEmpty(step: TutoStep, p: Project, target: TutoTarget): Set<Int> {
        val wanted = target.acid?.takeIf { step.check == "notes:acid" } ?: return emptySet()
        return if (done(step, p, target)) emptySet() else acidExtra(p.acid, wanted).toSet()
    }

    /**
     * Lot L01, SONS-05: a 303 line written (a step on) that is not [target]'s: what to fix in the closest one; null
     * when none is written, or one plays the line asked.
     */
    fun acidToFix(p: Project, target: TutoTarget): AcidFix? {
        val wanted = target.acid ?: return null
        val asked = wanted.steps.take(wanted.length).withIndex().filter { it.value.gate }.ifEmpty { return null }
        val written = p.allScenes.map { it.acid }.filter { a -> a.steps.take(a.length).any { it.gate } }.ifEmpty { return null }
        if (written.any { acidMatches(it, wanted) }) return null
        return written.map { mine ->
            var notes = 0; var accents = 0; var slides = 0
            for ((i, w) in asked) {
                val m = mine.steps.getOrNull(i)?.takeIf { i < mine.length && it.gate }
                if (m == null || TutoTarget.acidPitch(mine.root, m) != TutoTarget.acidPitch(wanted.root, w)) notes++
                if ((m?.accent ?: false) != w.accent) accents++
                if ((m?.slide ?: false) != w.slide) slides++
            }
            AcidFix(notes, accents, slides, acidExtra(mine, wanted))
        }.minBy { (it.notes + it.extra.size) * 4 + it.accents + it.slides }
    }

    /**
     * C18T-56: the 303 plays another line than [target]'s (« Écris-moi une ligne » touched again once the step is done):
     * notes of its own, [ANOTHER_LINE] steps apart at least. A note or two taken away or changed is still that line, to fix.
     */
    fun acidIsAnother(p: Project, target: TutoTarget): Boolean {
        val wanted = target.acid ?: return false
        return p.allScenes.map { it.acid }.any { mine ->
            var own = 0; var missing = 0
            for (i in 0 until maxOf(mine.length, wanted.length)) {
                val m = mine.steps.getOrNull(i)?.takeIf { i < mine.length && it.gate }
                val w = wanted.steps.getOrNull(i)?.takeIf { i < wanted.length && it.gate }
                if (m == null) { if (w != null) missing++ }
                else if (w == null || TutoTarget.acidPitch(mine.root, m) != TutoTarget.acidPitch(wanted.root, w)) own++
            }
            own > 0 && own + missing >= ANOTHER_LINE
        }
    }

    private const val ANOTHER_LINE = 3

    /** The 303 line [mine] plays every step of [wanted] (its note, its accent, its slide) and its silences, as long or longer. */
    internal fun acidMatches(mine: AcidPattern, wanted: AcidPattern): Boolean {
        if (mine.length < wanted.length) return false
        val steps = wanted.steps.take(wanted.length).withIndex().filter { it.value.gate }.ifEmpty { return false }
        // Lot C18T-53, V1-256: the last step of the line, empty in it, was played and « Bravo » came all the same.
        return acidExtra(mine, wanted).isEmpty() && steps.all { (i, w) ->
            val m = mine.steps.getOrNull(i) ?: return@all false
            m.gate && TutoTarget.acidPitch(mine.root, m) == TutoTarget.acidPitch(wanted.root, w) && m.accent == w.accent && m.slide == w.slide
        }
    }

    /**
     * "Intro:less", "Montée:nokick", "Drop:full", "Drop 2:differs", "Couplet:nopad"… several joined
     * by "+" ("Couplet:nopad+less"): each must hold. [PART_MODES] lists them.
     */
    internal fun partDone(p: Project, spec: String, target: TutoTarget): Boolean {
        val label = spec.substringBeforeLast(':')
        val modes = spec.substringAfterLast(':').split('+')
        val i = sceneLabelled(p, label).takeIf { it >= 0 } ?: return false
        // The scene shown as it is now (not as last stored).
        val all = p.allScenes.indices.map { sceneAt(p, it) }
        val mine = bricks(all[i])
        val most = all.filterIndexed { j, _ -> j != i }.maxOfOrNull { bricks(it).size } ?: 0
        fun plays(role: String) = trackFor(p, role)?.let { "inst:$it" in mine } == true
        val kick = lanesOf("kick", target)
        return mine.isNotEmpty() && modes.all { mode ->
            when (mode) {
                "any" -> true
                // Fewer bricks than the others, or the Groove's left out (tour 7 D2: a Groove of notes, a part of drums).
                "less" -> mine.size < most || grooveOf(p).let { g -> g != i && (bricks(all[g]) - mine).isNotEmpty() }
                "nokick" -> kick.none { "pad:$it" in mine }
                "full" -> mine.size >= most && kick.any { "pad:$it" in mine }
                // Yanis (lot « tuto 4 »): a jump up Drop empties the top for the bass, the « Accords » silent.
                "drop" -> kick.any { "pad:$it" in mine } && plays("bass") && trackFor(p, "pad")?.let { "inst:$it" !in mine } != false
                "nobass" -> trackFor(p, "bass")?.let { "inst:$it" !in mine } != false && p.instrumentTracks.none { roleOf(p, it.id) == "sub" && "inst:${it.id}" in mine }
                "nopad" -> trackFor(p, "pad")?.let { "inst:$it" !in mine } != false
                "nolead" -> trackFor(p, "lead")?.let { "inst:$it" !in mine } != false
                "noacid" -> "acid" !in mine
                "bass", "pad", "lead" -> plays(mode)
                "acid" -> "acid" in mine
                // The part it is a second one of (« Drop 2 » of the Drop, « Refrain 2 » of the Refrain), not the same.
                "differs" -> sceneLabelled(p, TutoTarget.STEM.matchEntire(label.trim())?.groupValues?.get(1) ?: "Drop").let { d ->
                    d >= 0 && d != i && all[d].copy(name = "", label = "") != all[i].copy(name = "", label = "")
                }
                else -> false
            }
        }
    }

    /** What a "part:<label>:<mode>" step can ask, each joined to others by "+". */
    val PART_MODES = setOf("any", "less", "nokick", "full", "drop", "nobass", "nopad", "nolead", "noacid", "bass", "pad", "lead", "acid", "differs")

    /**
     * The Drop 2's own bass, written by the user (Yanis, lot « tuto 4 »: the jump up's first creative
     * gesture was the button's): in the part, every note of the course's bass moved by
     * [TutoStep.transpose], and the Sub an octave under it when there is one.
     */
    internal fun newBassDone(p: Project, step: TutoStep, target: TutoTarget): Boolean {
        val i = sceneLabelled(p, partLabel(step)).takeIf { it >= 0 } ?: return false
        val wanted = stepBass(step, target)
        val bass = trackFor(p, "bass") ?: return false
        if (!notesMatch(sceneNotes(p, i, bass), wanted)) return false
        // A step cut in pieces (its [TutoStep.length]): its own bars, the Sub with the last piece only.
        if (step.length > 0) return true
        val sub = p.instrumentTracks.firstOrNull { it.id != bass && roleOf(p, it.id) == "sub" }?.id ?: return true
        return notesMatch(sceneNotes(p, i, sub), subOf(wanted))
    }

    /**
     * The course's bass moved by the step's [TutoStep.transpose] (the Drop 2's), along the key's scale
     * (Théo, lot « tuto 5 »: a fourth up in semitones made the Sol♭ a Si♮, out of Fa phrygien).
     */
    internal fun movedBass(step: TutoStep, target: TutoTarget): List<Note> =
        target.notes(Part.Bass).notes.map { it.copy(pitch = diatonic(it.pitch, step.transpose, target.harmony).coerceIn(0, 127)) }

    /** [movedBass] up to the step's [TutoStep.length] (cells) when it is one piece of a step cut in several (D4). */
    internal fun stepBass(step: TutoStep, target: TutoTarget): List<Note> =
        movedBass(step, target).filter { step.length <= 0 || it.start < step.length * NoteClip.TICKS_PER_STEP }

    /**
     * [pitch] moved by [semitones] counted from the key's root (5: a fourth), each note of the scale
     * kept in the scale (the same number of its degrees); a note out of it, or no scale: in semitones.
     */
    fun diatonic(pitch: Int, semitones: Int, key: com.pocketstudio.model.Harmony): Int {
        val ints = key.scale.intervals
        val degrees = ints.indexOf(Math.floorMod(semitones, 12))
        val at = ints.indexOf(Math.floorMod(pitch - key.root, 12))
        if (key.scale == com.pocketstudio.model.Scale.Off || degrees < 0 || at < 0) return pitch + semitones
        val octave = Math.floorDiv(pitch - key.root, 12) + Math.floorDiv(semitones, 12)
        val d = at + degrees
        return key.root + 12 * (octave + d / ints.size) + ints[d % ints.size]
    }

    /**
     * The Sub under [bass]: an octave down, its octave jumps folded into one octave (Théo, lot
     * « tuto 5 »: a sub stays still, it does not jump with the bass).
     */
    fun subOf(bass: List<Note>): List<Note> {
        val sub = StarterWizard.subNotes(bass)
        val low = sub.minOfOrNull { it.pitch } ?: return sub
        return sub.map { n -> n.copy(pitch = generateSequence(n.pitch) { it - 12 }.first { it <= low + 11 }) }
    }

    /** The pads a variation adds a hit to: the open hat and the percussions (not the crash). */
    internal fun variationLanes(): Set<Int> = (0 until DrumPattern.PAD_COUNT).filter { it == OPEN_HAT_LANE || (roleOfLane(it) == "perc" && it != CRASH_LANE) }.toSet()

    internal fun partLabel(step: TutoStep): String = step.check.removePrefix("part:").substringBeforeLast(':')

    /** A part step whose bass the user writes ([TutoStep.transpose]: the Drop 2's new bass). */
    internal fun writesBass(step: TutoStep): Boolean = step.check.startsWith("part:") && step.transpose != 0

    /**
     * A curve on [role]'s filter cutoff (its track's filter, its synth's cutoff, the 303's cutoff)
     * drawn over the part [label] (its own curve, or the song's over its bars), of [shape]: "rise"
     * (the Montée's), "fall", "wave" (up then down again: a filter that opens and closes in a long part).
     */
    internal fun curveDrawn(p: Project, role: String, label: String, shape: String): Boolean {
        val part = sceneLabelled(p, label)
        val spans = (spansOf(p, label) + passesOf(p, label) + drawnSpans(p, label)).distinct()
        fun ok(points: List<Float?>): Boolean = shaped(points.filterNotNull(), shape)
        return p.automation.any { l ->
            cutoffOf(p, l.target, role) && when (l.mode) {
                AutomationLane.PER_SCENE -> part >= 0 && ok(l.sceneValues[part].orEmpty())
                // The part's own bars (its rest after it, reached by a jump, is not its curve), or up to the next bar line.
                // The loop step asks for the part's own loop: a curve over the song is another gesture.
                // Tour 10, REV-1: a curve from the live grid has a point per beat.
                AutomationLane.SONG -> shape != LOOP_SHAPE && l.pointsPerBar(p.beatsPerBar).coerceAtLeast(1).let { k ->
                    spans.any { (at, bars) ->
                        ok(l.songValues.drop(at * k).take(bars * k)) || ((at + bars) * k !in l.songJumps && ok(l.songValues.drop(at * k).take(bars * k + 1)))
                    }
                }
                else -> false
            }
        }
    }

    /**
     * Tour 14, G1: [p] with the curve of [shape] drawn on a « Boucle » lane of [role]'s cutoff moved into the part
     * [label] (« Par partie »); null when no such curve is drawn or the part is not made.
     */
    internal fun loopToPart(p: Project, role: String, label: String, shape: String): Project? {
        val part = sceneLabelled(p, label).takeIf { it >= 0 } ?: return null
        val lane = p.automation.firstOrNull { l ->
            l.mode == AutomationLane.LOOP && cutoffOf(p, l.target, role) &&
                shaped(l.values.take(l.loopSteps.takeIf { it > 0 } ?: l.values.size).filterNotNull(), shape)
        } ?: return null
        val line = lane.values.take(lane.loopSteps.takeIf { it > 0 } ?: lane.values.size).let { it + List(AutomationLane.STEPS - it.size) { null } }
        val moved = lane.copy(mode = AutomationLane.PER_SCENE, values = List(AutomationLane.STEPS) { null }, sceneValues = mapOf(part to line))
        return p.copy(automation = p.automation.map { if (it === lane) moved else it })
    }

    /** [v] has [shape]: "rise" ends a [RISE] over its start, "fall" under it, "wave" climbs that much and comes back down. */
    internal fun shaped(v: List<Float>, shape: String): Boolean {
        if (v.size < 2) return false
        return when (shape) {
            "fall" -> v.last() <= v.first() - RISE
            "wave", LOOP_SHAPE -> v.size >= 3 && (1 until v.size - 1).any { i -> v[i] >= v.first() + RISE && v[i] >= v.last() + RISE }
            else -> v.last() >= v.first() + RISE
        }
    }

    /** [t] moves [role]'s filter cutoff: its strip's filter, its synth's cutoff, the 303's cutoff knob. */
    internal fun cutoffOf(p: Project, t: AutoTarget, role: String): Boolean {
        if (role == TutoTarget.ACID) return t.kind == AutoTarget.ACID && t.param == 0
        val ch = trackFor(p, role)?.let(InstrumentTrack::mixerChannel) ?: return false
        return t.ch == ch && ((t.kind == AutoTarget.INSERT_PARAM && t.param == 0 &&
            p.mixer.channels.getOrNull(ch)?.inserts?.getOrNull(t.slot)?.effect == EffectType.FILTER) ||
            (t.kind == AutoTarget.SYNTH && t.param == SynthPatch.CUTOFF))
    }

    /** Where the part [label] plays in [p]'s song: (first bar, bars) of each time. */
    internal fun spansOf(p: Project, label: String): List<Pair<Int, Int>> {
        var bar = 0
        return runs(p).mapNotNull { r ->
            val at = bar
            bar += r.bars
            (at to r.bars).takeIf { labelIs(p.allScenes.getOrNull(r.scene)?.label.orEmpty(), label) }
        }
    }

    /** [spansOf], the times that follow each other as one: « Drop » added twice in a row is one long Drop. */
    internal fun passesOf(p: Project, label: String): List<Pair<Int, Int>> = spansOf(p, label).fold(emptyList()) { out, (at, bars) ->
        val prev = out.lastOrNull()
        if (prev != null && prev.first + prev.second == at) out.dropLast(1) + (prev.first to prev.second + bars) else out + (at to bars)
    }

    /**
     * [passesOf] as the song's graph shows them: it is [GRAPH_BARS] long at least, so the last part of a shorter song
     * goes to its end (a part of two bars alone in the song: the curve drawn over the whole graph is the part's).
     */
    private fun drawnSpans(p: Project, label: String): List<Pair<Int, Int>> {
        val end = runs(p).sumOf { it.bars }
        return passesOf(p, label).map { (at, bars) -> if (at + bars == end && end < GRAPH_BARS) at to GRAPH_BARS - at else at to bars }
    }

    /** The bars the song's graph shows at least (AutomationCard). */
    private const val GRAPH_BARS = 8

    /**
     * Lot REP-FILTRE: the bars (1 is the song's first) of [step]'s part where its curve is to be drawn, while a curve over
     * the song on the right cutoff is elsewhere: it leaves the part's bars, or covers only a piece of them. Null when no
     * such curve is drawn, when it is where it should be (its shape is then what is wrong), or when the step is done.
     */
    fun curveAway(step: TutoStep, p: Project, target: TutoTarget): IntRange? {
        if (!drawsOnSong(step) || done(step, p, target)) return null
        val passes = drawnSpans(p, TutoKind.of(step.check).workPart(step, p) ?: return null)
        val (at, bars) = passes.firstOrNull() ?: return null
        val points = p.automation.filter { it.mode == AutomationLane.SONG && cutoffOf(p, it.target, step.target.ifEmpty { "pad" }) }.flatMap { l ->
            val k = l.pointsPerBar(p.beatsPerBar).coerceAtLeast(1)
            l.songValues.indices.filter { l.songValues[it] != null }.map { it / k }
        }
        if (points.isEmpty()) return null
        // REP-TUTO-6: the bars, not the points (at « 1 point par temps » a fifth of the part passed for three quarters).
        val inPlace = passes.any { (from, n) -> points.all { it in from..from + n } && points.filter { it < from + n }.distinct().size * 4 >= n * 3 }
        return if (inPlace) null else at + 1..at + bars
    }

    /** Whether [step]'s curve is drawn « Par partie » in other parts than its own, its own still empty. */
    fun curveInOtherPart(step: TutoStep, p: Project, target: TutoTarget): Boolean =
        !drawnInPart(step, p) && !done(step, p, target) && perPart(step, p).any { l -> l.sceneValues.values.any(::anyPoint) }

    /**
     * Whether [step] asks for its part's own loop (techno's « Par partie ») and its curve is drawn over the song, that
     * loop still empty: the graph « Morceau » shows never ticks it.
     */
    fun curveOverSong(step: TutoStep, p: Project, target: TutoTarget): Boolean {
        if ((TutoKind.of(step.check) as? Curve)?.shape != LOOP_SHAPE || drawnInPart(step, p) || done(step, p, target)) return false
        return p.automation.any { it.mode == AutomationLane.SONG && cutoffOf(p, it.target, step.target.ifEmpty { "pad" }) && anyPoint(it.songValues) }
    }

    internal fun anyPoint(points: List<Float?>?): Boolean = points.orEmpty().any { it != null }

    /** The setting whose curve [step] draws, when [p] holds one (the one over the whole song first, where the step draws there); null: none. */
    fun curveOf(step: TutoStep, p: Project): AutoTarget? {
        if (TutoKind.of(step.check) !is Curve) return null
        val lanes = p.automation.filter { cutoffOf(p, it.target, step.target.ifEmpty { "pad" }) }
        return (lanes.firstOrNull { drawsOnSong(step) && it.mode == AutomationLane.SONG } ?: lanes.firstOrNull())?.target
    }

    /** The curves « Par partie » on [step]'s cutoff. */
    private fun perPart(step: TutoStep, p: Project): List<AutomationLane> = if (TutoKind.of(step.check) !is Curve) emptyList() else
        p.automation.filter { it.mode == AutomationLane.PER_SCENE && cutoffOf(p, it.target, step.target.ifEmpty { "pad" }) }

    /** Whether [step]'s own part holds a curve « Par partie » already, or is not made yet (nowhere to send the user). */
    private fun drawnInPart(step: TutoStep, p: Project): Boolean {
        val part = sceneLabelled(p, TutoKind.of(step.check).workPart(step, p) ?: return true)
        return part < 0 || perPart(step, p).any { l -> anyPoint(l.sceneValues[part]) }
    }

    /** [step] asks for a curve over a part of the song (not the one of a loop). */
    internal fun drawsOnSong(step: TutoStep): Boolean = (TutoKind.of(step.check) as? Curve)?.let { it.shape != LOOP_SHAPE } == true

    /** Whether the part [label] is made and plays nowhere in the song. */
    internal fun outOfSong(p: Project, label: String): Boolean = sceneLabelled(p, label) >= 0 && spansOf(p, label).isEmpty() && p.song.size < SongPart.MAX_PARTS

    /** [p] with its part [label] in the song: where the course's order puts it ([placed]), else at its end. */
    internal fun inSong(p: Project, label: String, target: TutoTarget): Project {
        if (!outOfSong(p, label)) return p
        val scene = sceneLabelled(p, label)
        val q = placed(p, label, target).takeUnless { outOfSong(it, label) } ?: run {
            // As « + Drop » adds it: one pass, « Une fois de plus » makes it longer.
            p.copy(song = p.song + SongPart(scene, 1))
        }
        // The curves already drawn over the song stay on their own parts: the new part takes none of them.
        var old = 0
        return q.followArrangement(p, q.song.map { if (it.scene == scene) null else old++ })
    }

    /** The course's first order of the song that names the part [label], with its bars; null when none does. */
    internal fun courseOrder(label: String, target: TutoTarget): List<Pair<String, Int>>? =
        TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.map { barsOfList(it.song) }?.firstOrNull { o -> o.any { labelIs(label, it.first) } }

    /** The bars [spec] ("Intro:32,Montée:8,…") gives each label. */
    internal fun barsOf(spec: String): Map<String, Int> =
        spec.split(',').filter { ':' in it }.associate { e -> e.substringBeforeLast(':').trim() to (e.substringAfterLast(':').toIntOrNull() ?: 0) }

    /** Each part of the song as long as [spec] advises for its label, the others in phrases of 8 bars. */
    internal fun phrasesDone(p: Project, spec: String): Boolean {
        if (p.song.size < 3) return false
        return runs(p).zip(specFor(p, spec)).all { (r, e) -> e?.let { r.bars == it.second } ?: (r.bars % 8 == 0) }
    }

    /**
     * [label] stands for the part [wanted] of a course's song: its name, or, for its « Fin », the
     * Intro played again when the user has no part of that name (a club track ends on its Intro).
     */
    internal fun standsFor(p: Project, label: String, wanted: String): Boolean =
        labelIs(label, wanted) || (wanted in TutoTarget.ENDINGS && labelIs(label, "Intro") && TutoTarget.ENDINGS.none { sceneLabelled(p, it) >= 0 })

    /** For each part of [p]'s song ([runs]), the entry of [spec] it stands for, in order (null: a part the course does not name). */
    internal fun specFor(p: Project, spec: String): List<Pair<String, Int>?> {
        val wanted = barsOfList(spec)
        var k = 0
        return runs(p).map { r ->
            val label = p.allScenes.getOrNull(r.scene)?.label.orEmpty()
            if (k < wanted.size && standsFor(p, label, wanted[k].first)) wanted[k++]
            else wanted.firstOrNull { labelIs(label, it.first) } ?: wanted.firstOrNull { standsFor(p, label, it.first) }
        }
    }

    /**
     * Every part [spec] names, in its order (testers, lot « tuto 4 »: ticked at 5 parts of 7, without
     * the Drop 2 nor the Fin); a part it does not name (the Groove) may sit in between.
     */
    internal fun songOrdered(p: Project, spec: String): Boolean {
        val wanted = barsOfList(spec).map { it.first }
        if (wanted.size < 3) return false
        val have = specFor(p, spec).filterNotNull().map { it.first }
        return have == wanted
    }

    /**
     * Lot C18T-53, V1-263: the parts played before the first one [step]'s order names (a Groove left at the song's
     * start): allowed, but nobody asked for them. Their labels, in order; none while the song holds no part it names.
     */
    fun extraFirstParts(step: TutoStep, p: Project): List<String> {
        val named = specFor(p, step.song)
        val first = named.indexOfFirst { it != null }
        return if (first <= 0) emptyList() else runs(p).take(first).map { r ->
            // C18T-N11: a part without a name is named as the « Morceau » shows it (its letter): it was said nowhere, the step ticked.
            p.allScenes.getOrNull(r.scene)?.label.orEmpty().trim().ifEmpty { p.sceneTitle(r.scene) }
        }
    }

    /** The parts [step]'s order asks for, and the user's song's parts it names, in order (the others left out): (wanted, have). */
    fun orderOf(step: TutoStep, p: Project): Pair<List<String>, List<String>> {
        val wanted = barsOfList(step.song).map { it.first }
        return wanted to specFor(p, step.song).filterNotNull().map { it.first }
    }

    /** The part (its number) a step laying the song out ([TutoStep.song]) adds next, as its buttons make it; null: none, or the order went wrong. */
    fun nextPartOf(step: TutoStep, p: Project): Int? {
        if (!step.check.startsWith("song:") || step.song.isEmpty()) return null
        val (wanted, have) = orderOf(step, p)
        if (have.size >= wanted.size || wanted.subList(0, have.size) != have) return null
        val label = wanted[have.size]
        val made = sceneLabelled(p, label)
        // A course's end no part is named after: the Intro again, as [standsFor] counts it.
        return (if (made < 0 && label in TutoTarget.ENDINGS) sceneLabelled(p, "Intro") else made).takeIf { it >= 0 }
    }

    /** The parts [spec] ("Intro:32,Montée:8,…") lays out, in order, with their bars. */
    internal fun barsOfList(spec: String): List<Pair<String, Int>> =
        spec.split(',').filter { ':' in it }.map { e -> e.substringBeforeLast(':').trim() to (e.substringAfterLast(':').toIntOrNull() ?: 0) }

    // ---- « Montre-moi » ----

    /** [p] with [step]'s target in it (one undo step in the app), null when the step has none. */
    fun show(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Project? {
        val c = step.check
        val arg = argOf(c)
        // « Montre-moi » of the kick's step: the other kick (a long one when the drum & bass kick is on, else that one).
        if (step.demo == "kick") {
            val other = if (StudioDrums.isDnbKick(p.padVoices[0])) p.copy(padVoices = p.padVoices - 0) else StudioDrums.withDnbKit(p)
            return clean(p).let { mine -> clean(other).takeIf { it != mine } }
        }
        val kind = TutoKind.of(c)
        // TUTOA-51: the answer of a line on a longer loop shows every bar of it (the dots on both bars).
        val base = if (kind is Lane) withSteps(p, loopBefore(step, p, target) * p.stepsPerBar) else p
        val shown: Project = (kind.shown(step, base, target, level) ?: base.takeIf { kind === AcidNotes } ?: return null).let { q ->
            // Lot C18T-53, V1-256: the 303's steps the line leaves silent are emptied too, else its step never ticks.
            val extra = target.acid?.takeIf { kind === AcidNotes }?.let { acidExtra(q.acid, it) }.orEmpty().toSet()
            if (extra.isEmpty()) q else q.copy(acid = q.acid.copy(steps = q.acid.steps.mapIndexed { i, st -> if (i in extra) st.copy(gate = false) else st }))
        }
        return clean(p).let { mine -> clean(shown).takeIf { it != mine } }
    }

    /** The last project [clean] gave: asked again, it is itself (the steps before a chapter are laid one on the other, each cleaned once). */
    internal val lastClean = java.util.concurrent.atomic.AtomicReference<Project?>(null)

    /** [p] sanitized; itself when it is the one this gave last. */
    internal fun clean(p: Project): Project = if (lastClean.get() === p) p else p.sanitized().also { lastClean.set(it) }

    /**
     * The Sub an octave under the bass of the part shown (« Copier la basse une octave plus bas »):
     * the Sub track made by the step's button, else a new one; null without a bass to copy.
     */
    internal fun withSub(p: Project, target: TutoTarget): Project? {
        val bass = trackFor(p, "bass") ?: return null
        val notes = p.track(bass).notes.takeIf { it.notes.isNotEmpty() } ?: return null
        val (q, id) = p.instrumentTracks.firstOrNull { it.id != bass && roleOf(p, it.id) == "sub" }?.let { p to it.id } ?: partTrack(p, "sub", target) ?: return null
        val made = q.withTrack(q.track(id).copy(name = "Sub", notes = q.track(id).notes.withSteps(notes.steps).copy(notes = subOf(notes.notes))))
        return withBassLowCut(made, bass)
    }

    /** The « Coupe-bas » of the EQ paramétrique the tuto puts on the Basse over its Sub: about 100 Hz (20 Hz x 25^v). */
    internal const val SUB_LOW_CUT = 0.5f

    /**
     * L33 (REV-198): the Basse over the Sub loses its own lows, as the assistant does, so that the two never pile up:
     * the low cut of an EQ paramétrique (not a filter, which a curve step would sweep), in a free slot that leaves
     * one for the Pompe, or the strip's own EQ paramétrique when it has no low cut; [p] unchanged otherwise.
     */
    private fun withBassLowCut(p: Project, bass: Int): Project {
        val ch = InstrumentTrack.mixerChannel(bass)
        val inserts = p.mixer.channels.getOrNull(ch)?.inserts ?: return p
        val eq = inserts.indexOfFirst { it.effect == EffectType.PARAM_EQ }
        val edited = when {
            eq >= 0 -> inserts[eq].takeIf { it.params.getOrElse(3) { 0f } < 0.01f }?.let { i ->
                inserts.toMutableList().also { it[eq] = i.copy(params = i.params.toMutableList().also { l -> while (l.size < 4) l += 0f; l[3] = SUB_LOW_CUT }) }
            }
            inserts.count { it.effect == EffectType.NONE } >= 2 -> inserts.toMutableList().also {
                it[inserts.indexOfFirst { i -> i.effect == EffectType.NONE }] =
                    Insert(EffectType.PARAM_EQ.ordinal, EffectType.PARAM_EQ.defaults.toMutableList().also { l -> l[3] = SUB_LOW_CUT })
            }
            else -> null
        } ?: return p
        return withChannels(p, listOf(ch)) { it.copy(inserts = edited) }
    }

    /**
     * « Copier sur les mesures suivantes » of [role]: the bars of the line that repeat a bar already
     * written, from the first not written to the next bar to write by hand, each the user's own bar
     * copied (the notes there kept); or the hats' first bar's forces on every bar.
     */
    internal fun copied(p: Project, role: String, step: TutoStep, target: TutoTarget): Project? {
        if (role == "hat") {
            val per = p.stepsPerBar.coerceAtLeast(1)
            val lanes = lanesOf("hat", target)
            return p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l ->
                if (i !in lanes) l else l.copy(hits = l.hits.mapValues { (s, h) -> l.hits[s % per]?.let { h.copy(velocity = it.velocity) } ?: h })
            })).takeIf { it != p }
        }
        val acid = role == TutoTarget.ACID
        val id = if (acid) null else trackFor(p, role) ?: return null
        val written = if (acid) acidNotes(p.acid) else p.track(id!!).notes.notes
        val floor = target.floorOf(followRole(step))
        val bars = lineBars(lineOf(step, target) ?: return null, followKey(step, target), floor)
        // Tour 9, series 3 (T21): a track made from « + Piste » is one bar long; « Copier » dropped every bar past it and
        // did nothing. The clip grows to the course's line (its bars copied, its last one to write within it).
        val ticks = if (acid) AcidPattern.MAX_STEPS * NoteClip.TICKS_PER_STEP else maxOf(p.track(id!!).notes.ticks, minOf(bars.size * BAR_TICKS, NoteClip.MAX_TICKS))
        val have = written.map { it.pitch to it.start }.toSet()
        var b = firstUndone(bars, have).takeIf { it >= 0 && bars[it].from != null } ?: return null
        val copies = ArrayList<Note>()
        while (b < bars.size && (bars[b].notes.isEmpty() || bars[b].from != null || copiesInto(bars[b], acid))) {
            val bar = bars[b]
            // Tour 9, T21: the run of copies ends on a bar that repeats an earlier one in part: its shared notes copied,
            // its own left dotted (written by hand, then « Copier » again for the bars after it).
            val part = bar.partial
            if (part != null && copiesInto(bar, acid)) {
                val there = written.filter { it.start / BAR_TICKS == part } + copies.filter { it.start / BAR_TICKS == part }
                copies += bar.shared.mapNotNull { n ->
                    there.firstOrNull { it.pitch == n.pitch && it.start == n.start - (b - part) * BAR_TICKS }?.copy(start = n.start, played = null)
                }
                break
            }
            bar.from?.let { from ->
                // D09: a bar that repeats one this same touch writes (bar 6 as bar 2, itself the first bar moved) is copied
                // from it too; read from the written notes alone, it was left for a second touch.
                val there = written.filter { it.start / BAR_TICKS == from }
                val source = there + copies.filter { c -> c.start / BAR_TICKS == from && there.none { it.pitch == c.pitch && it.start == c.start } }
                copies += source.map {
                    it.copy(start = it.start + (b - from) * BAR_TICKS, pitch = if (bar.shift == 0) it.pitch else TutoTarget.followed(it.pitch, bar.shift, target.harmony, floor), played = null)
                }
            }
            b++
        }
        val fresh = copies.filter { (it.pitch to it.start) !in have && it.start < ticks }
        if (fresh.isEmpty()) return null
        if (acid) {
            // The 303: its bars copied, its line as long as the course's.
            val want = target.acid ?: return null
            val mine = onRoot(p.acid, want.root)
            val steps = mine.steps.toMutableList()
            for (n in fresh) steps[n.start / NoteClip.TICKS_PER_STEP] = acidOf(n, mine.root)
            return p.copy(acid = mine.copy(steps = steps, length = maxOf(mine.length, want.length)).sanitized())
        }
        val long = p.track(id!!).notes.let { if (it.ticks < ticks) it.withSteps(ticks / NoteClip.TICKS_PER_STEP) else it }
        val inLong = long.notes.map { it.pitch to it.start }.toSet()
        return p.withTrack(p.track(id).copy(notes = long.copy(notes = long.notes + fresh.filter { (it.pitch to it.start) !in inLong }).sanitized()))
    }

    /**
     * The 303's gated steps as notes (to write, dot and copy them as a track's): a 16th each, its
     * accent and its slide in its length's last ticks ([acidOf] reads them back).
     */
    fun acidNotes(a: AcidPattern): List<Note> = a.steps.take(a.length).withIndex().filter { it.value.gate }.map { (i, st) ->
        Note(i * NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP + (if (st.accent) ACCENT_TICK else 0) + (if (st.slide) SLIDE_TICK else 0), TutoTarget.acidPitch(a.root, st), if (st.accent) 1f else 0.7f)
    }

    /** The 303 step a note of [acidNotes] stands for, from [root]. */
    internal fun acidOf(n: Note, root: Int): AcidStep {
        val flags = n.length - NoteClip.TICKS_PER_STEP
        return TutoTarget.acidStep(root, n.pitch, flags and ACCENT_TICK != 0, flags and SLIDE_TICK != 0)
    }

    internal const val ACCENT_TICK = 1
    internal const val SLIDE_TICK = 2

    /** [a] with its root at [root], each step keeping the pitch it plays (a step out of its reach left as it is). */
    internal fun onRoot(a: AcidPattern, root: Int): AcidPattern {
        if (a.root == root) return a
        return a.copy(root = root, steps = a.steps.map { st -> if (!st.gate) st else TutoTarget.acidStep(root, TutoTarget.acidPitch(a.root, st), st.accent, st.slide) }).sanitized()
    }

    /** The 303 steps [step] shows dotted now (by index), null for a step that is not the 303's. */
    fun acidWanted(step: TutoStep, p: Project, target: TutoTarget): Map<Int, AcidStep>? {
        if (step.check != "notes:acid") return null
        val root = target.acid?.root ?: return null
        return wantedNotes(step, p, target)?.associate { it.start / NoteClip.TICKS_PER_STEP to acidOf(it, root) }
    }

    /** The length of the 303 line that holds [wanted]: whole bars, at least 1. */
    internal fun wantedLength(wanted: Map<Int, AcidStep>, a: AcidPattern): Int =
        (((wanted.keys.maxOrNull() ?: 0) / 16 + 1) * 16).coerceIn(16, a.length.coerceAtLeast(16))

    /** The ticks of a bar of a line (4 beats of 4 16ths). */
    internal const val BAR_TICKS = 16 * NoteClip.TICKS_PER_STEP

    /**
     * A bar of a line: its [notes], and [from] the earlier bar it repeats (written by « Copier »),
     * null when it is written by hand; [shift]: the degrees of the key it is moved by there (a line
     * that follows the chords), 0 for the same notes.
     */
    internal class LineBar(
        val notes: List<Note>, val from: Int?, val shift: Int = 0,
        /**
         * Tour 9, T21: a bar written by hand ([from] null) that shares at least half its notes with an earlier bar
         * (the techno bass's bar 4: bar 1's six F2 and two notes of its own): that bar, and [shared] the notes of this
         * one found at the same place there. « Copier » writes [shared]; the others stay dotted, written by hand.
         */
        val partial: Int? = null,
        val shared: List<Note> = emptyList(),
    )

    /**
     * The bars of [notes]: each written by hand, or the copy of an earlier bar (the same notes, the
     * same places in it; or, in [key], the same moved along its scale by a few degrees: the bass that
     * follows the chords).
     */
    internal fun lineBars(notes: List<Note>, key: Harmony? = null, floor: Int? = null): List<LineBar> {
        val count = (notes.maxOfOrNull { it.start } ?: -1) / BAR_TICKS + 1
        val inBar = (0 until count).map { b -> notes.filter { it.start / BAR_TICKS == b } }
        val shape = inBar.mapIndexed { b, ns -> ns.map { Triple(it.pitch, it.start - b * BAR_TICKS, it.length) }.toSet() }
        fun moved(a: Int, d: Int) = shape[a].map { Triple(TutoTarget.followed(it.first, d, key!!, floor), it.second, it.third) }.toSet()
        return inBar.mapIndexed { b, ns ->
            if (ns.isEmpty()) return@mapIndexed LineBar(ns, null)
            (0 until b).firstOrNull { shape[it] == shape[b] }?.let { return@mapIndexed LineBar(ns, it) }
            if (key != null && key.scale != com.pocketstudio.model.Scale.Off) for (a in 0 until b) {
                if (shape[a].isEmpty()) continue
                for (d in (-6..6).filter { it != 0 }) if (moved(a, d) == shape[b]) return@mapIndexed LineBar(ns, a, d)
            }
            // The earlier bar with the most notes of this one at the same place (the first of them on a tie).
            val best = (0 until b).map { a -> a to ns.filter { Triple(it.pitch, it.start - b * BAR_TICKS, it.length) in shape[a] } }.maxByOrNull { it.second.size }
            if (best != null && best.second.isNotEmpty() && best.second.size * 2 >= ns.size) LineBar(ns, null, partial = best.first, shared = best.second)
            else LineBar(ns, null)
        }
    }

    /** The key a step's line follows the chords in ([TutoCourse.follow]: « Copier » moves its bars), null when it repeats them as they are. */
    internal fun followKey(step: TutoStep, target: TutoTarget): Harmony? {
        val role = followRole(step)
        return target.harmony.takeIf { TutoCourse.of(target.style.id)?.follow?.contains(role) == true }
    }

    /** The role whose line [step] writes (the Drop 2's moved bass is the bass's). */
    internal fun followRole(step: TutoStep): String = TutoKind.of(step.check).lineRole(step)

    /** The first bar with a note still to write (-1: all written). */
    internal fun firstUndone(bars: List<LineBar>, have: Set<Pair<Int, Int>>): Int = bars.indexOfFirst { b -> b.notes.any { (it.pitch to it.start) !in have } }

    /**
     * A run of « Copier » that reaches [bar] writes its notes shared with an earlier bar ([LineBar.partial]) and stops
     * there (tour 9, T21); never the 303's steps, nor a bar where the run would start (its text counts it whole).
     */
    internal fun copiesInto(bar: LineBar, acid: Boolean): Boolean = !acid && bar.partial != null

    /** The whole line [step] asks for (its track's, the Drop 2's moved bass), null for a step with none. */
    internal fun lineOf(step: TutoStep, target: TutoTarget): List<Note>? = TutoKind.of(step.check).line(step, target)

    /** [p] with its drum loop at least [steps] long, each pad's hits repeated over the new bars. */
    internal fun withSteps(p: Project, steps: Int): Project {
        val d = p.drums
        if (d.steps >= steps) return p
        val n = d.steps.coerceAtLeast(1)
        return p.copy(drums = d.copy(steps = steps, lanes = d.lanes.map { l ->
            l.copy(hits = (0 until steps).mapNotNull { s -> l.hits[s % n]?.let { s to it } }.toMap())
        }))
    }

    /** [p] with track [part] (an existing one, else a new one: [partTrack]), and its id. */
    internal fun ensureTrack(p: Project, role: String, target: TutoTarget): Pair<Project, Int>? =
        trackFor(p, role)?.let { p to it } ?: partTrack(p, role, target)

    /**
     * The first track still as a new project has it (its default name, no note anywhere): the
     * tutorial hides it until a step makes it the song's first instrument track.
     */
    fun blankFirst(p: Project): Boolean = p.track(0).name == Project().synthTrackName && notesOf(p, 0).isEmpty()

    /**
     * A new, empty track for [role] ("bass", "pad", "lead", "sub") with the style's sound and level
     * as the assistant gives them, its notes as long as the target's (the blank first track becomes
     * it when it is still blank); null when no track is free.
     */
    fun partTrack(p: Project, role: String, target: TutoTarget): Pair<Project, Int>? {
        val part = target.partOf(role) ?: return null
        val kind = if (role == "sub" || role in TutoTarget.EXTRA_ROLES) target.kind(part) else target.trackKind(part)
        val added = NewTracks.add(p, kind, target.style) ?: return null
        val new = added.tracks.firstOrNull { n -> p.tracks.none { it.id == n.id } } ?: added.track(0)
        val steps = if (role == "sub") trackFor(p, "bass")?.let { p.track(it).notes.steps } ?: 16 else (target.roleNotes(role) ?: target.notes(part)).steps
        // The 808 track: the style's 808 (its length, its dirt, its click, its slide), as the assistant's pad plays it.
        val voice = if (kind != TrackKind.Bass808) new.voice808 else {
            val theirs = StudioDrums.voice808(target.style, target.harmony)
            com.pocketstudio.model.PadVoice(com.pocketstudio.model.PadVoice.BASS_808, theirs.params.filterKeys { it in com.pocketstudio.model.PadVoice.TRACK_808_PARAMS })
                .let { v -> if ((v.param(com.pocketstudio.model.PadVoice.GLIDE) ?: 0f) > 0f) v else v.with(com.pocketstudio.model.PadVoice.GLIDE, NewTracks.GLIDE_808) }.sanitized()
        }
        // The recipe's way of playing the part (synthwave's and trance's chords in an arpeggio): the track's from its start.
        val performance = if (role == "sub" || role in TutoTarget.EXTRA_ROLES) new.notes.performance else target.notes(part).performance
        val named = new.copy(
            name = if (role == "sub") "Sub" else TutoTarget.EXTRA_NAMES[role] ?: new.name,
            notes = new.notes.withSteps(steps).copy(notes = emptyList(), performance = performance), voice808 = voice,
        )
        // The second pad and the counter-melody: the style's own sounds for them (liquid's pad layer, its counter), else a pad and the lead's.
        val made = extraSound(role, target)?.let { (synth, plaits) ->
            if (plaits != null) named.copy(engine = 1, plaits = plaits) else named.copy(engine = 0, synth = synth ?: named.synth)
        }.let { it ?: finished(role, target, named) }.let { withFilterAsked(role, target, it) }
        // The bass's own effect, as the assistant's song has it (jump up: « Growl », its distortion and its
        // three-band squash; measured: without it the growl synth alone is dull, 0.9 % of its energy over 2 kHz, 6.9 % with it).
        val fx = target.style.effects.firstOrNull { it.target == role && it.preset.isNotEmpty() }?.let { FxPresets.byId(it.preset) }
        val withFx = if (fx == null) added else withChannels(added, listOf(InstrumentTrack.mixerChannel(made.id))) { it.withFx(fx).sanitized() }
        if (!blankFirst(p)) return withFx.withTrack(made) to made.id
        // The blank first track takes its place (same sound, same level), the slot of the new one stays free.
        val level = withFx.mixer.channels[InstrumentTrack.mixerChannel(made.id)]
        // A first track deleted from « Mes pistes » (Project.firstTrackHidden) comes back as this part.
        val first = p.withTrack(made.copy(id = 0, color = p.track(0).color)).copy(firstTrackHidden = false)
        return withChannels(first, listOf(InstrumentTrack.mixerChannel(0))) { level } to 0
    }

    /**
     * A Plaits track whose course asks to turn its filter (« monte la Coupure », techno Pro: the
     * « Basse analogique » had none, the knob was nowhere on the screen): the module's « Analogique +
     * filtre » (VA-VCF), the same knobs, whose « Coupure » and « Résonance » are really there.
     */
    internal fun withFilterAsked(role: String, target: TutoTarget, t: InstrumentTrack): InstrumentTrack {
        if (t.engine != 1) return t
        val knobs = TutoCourse.of(target.style.id)?.chapters.orEmpty().flatMap { it.steps }
            .filter { it.check.startsWith("changed:synth:") && knobsOf(it.check).first == role }.flatMap { knobsOf(it.check).second }
        val model = t.plaits.model
        if (knobs.all { com.pocketstudio.model.PlaitsPatch.knobFor(model, it) != null }) return t
        if (knobs.any { com.pocketstudio.model.PlaitsPatch.knobFor(com.pocketstudio.model.PlaitsPatch.VA_VCF, it) == null }) return t
        return t.copy(plaits = t.plaits.copy(model = com.pocketstudio.model.PlaitsPatch.VA_VCF))
    }

    /**
     * Review (2026-10-29, MOYEN 5): the bass, chords and lead tracks with the sound the assistant's
     * song finishes them with ([com.pocketstudio.model.WideMix.apply]: the drum & bass reese and its driven mid layer, the
     * pads' and leads' width…), not the library's bare one: measured on the Pro song of the course,
     * 500-2000 Hz of the drum & bass Drop was -14.3 dB of the mix with the bare synth, -8.0 for
     * the assistant's (jungle -21.4 against -9.2). Same engine only (a Plaits piano stays one).
     * The Sub its own sine, as the assistant's.
     */
    internal fun finished(role: String, target: TutoTarget, t: InstrumentTrack): InstrumentTrack {
        // The Sub: the assistant's (« Sub pur », an almost pure sine), not the bass's sound an octave down.
        if (role == "sub") {
            val theirs = target.assistantSong.instrumentTracks.firstOrNull { it.name == StarterWizard.SUB_TRACK && it.engine == 0 }?.synth
            return t.copy(engine = 0, synth = theirs ?: StarterWizard.SUB_SOUND)
        }
        if (role !in setOf("bass", "pad", "lead")) return t
        val part = target.partOf(role) ?: return t
        if (part == Part.Bass && target.bass808) return t
        val theirs = target.songTrack(part)?.let { target.assistantSong.track(it) }?.takeIf { it.engine == t.engine && it.instrument == null } ?: return t
        return t.copy(synth = theirs.synth, plaits = theirs.plaits)
    }

    /** The library sound of an extra role's track (synth, or Plaits), null: the kind's own. */
    internal fun extraSound(role: String, target: TutoTarget): Pair<SynthPatch?, com.pocketstudio.model.PlaitsPatch?>? {
        val name = when (role) {
            TutoTarget.PAD2 -> target.style.melody.padLayer ?: PAD2_SOUND
            TutoTarget.COUNTER -> target.style.melody.counter ?: return null
            else -> return null
        }
        com.pocketstudio.model.SoundLibrary.SYNTH.firstOrNull { it.name == name }?.let { return it.sound to null }
        com.pocketstudio.model.SoundLibrary.PLAITS.firstOrNull { it.name == name }?.let { return null to it.sound }
        return null
    }

    /** The second pad's sound when the style names none. */
    internal const val PAD2_SOUND = "Nappe"

    internal fun withChannels(p: Project, chans: List<Int>, f: (Channel) -> Channel): Project =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, ch -> if (i in chans) f(ch) else ch }))

    /** [insert] in the first free slot of channel [ch] (null when it already has one of its kind or no slot is free). */
    internal fun withInsert(p: Project, ch: Int, insert: Insert): Project? {
        val inserts = p.mixer.channels.getOrNull(ch)?.inserts ?: return null
        if (inserts.any { it.type == insert.type }) return null
        val slot = inserts.indexOfFirst { it.effect == EffectType.NONE }.takeIf { it >= 0 } ?: return null
        return withChannels(p, listOf(ch)) { it.copy(inserts = inserts.toMutableList().also { l -> l[slot] = insert }) }
    }

    /**
     * The curve [step] asks for ([curveDrawn]): a filter on its role's track (or the 303's cutoff)
     * drawn over each time its part plays in the song (its first 8 bars without a song): rising,
     * falling, or up and down.
     */
    internal fun curve(p: Project, step: TutoStep, target: TutoTarget): Project? {
        val role = step.target.ifEmpty { "pad" }
        val shape = step.check.substringAfter(':', "").ifEmpty { RISE_SHAPE }
        val label = partsOf(step).first()
        val (p0, t) = if (role == TutoTarget.ACID) p to AutoTarget(AutoTarget.ACID, AutoTarget.ACID_CHANNEL, 0, 0)
        else {
            val id = trackFor(p, role) ?: (if (step.target.isEmpty()) trackFor(p, "lead") else null) ?: return null
            val ch = InstrumentTrack.mixerChannel(id)
            val filter = Insert(EffectType.FILTER.ordinal, listOf(1f, 0.25f, 0f, 1f))
            val inserts = p.mixer.channels.getOrNull(ch)?.inserts.orEmpty()
            // L33, REV-262: a loop step over my song curve on the strip's filter: a lane holds one kind of curve, so
            // the loop goes on a filter of its own (the one free slot), my song curve kept.
            fun songDrawn(slot: Int) = p.automation.any { l -> l.target == AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, 0) && l.mode == AutomationLane.SONG && drawn(l) }
            val filters = inserts.indices.filter { inserts[it].effect == EffectType.FILTER }
            val free = inserts.indexOfFirst { it.effect == EffectType.NONE }
            val withFilter = (if (shape == LOOP_SHAPE) filters.firstOrNull { !songDrawn(it) } else filters.firstOrNull())?.let { p to it }
                ?: (if (shape == LOOP_SHAPE && filters.isNotEmpty() && free >= 0) withChannels(p, listOf(ch)) { c -> c.copy(inserts = c.inserts.toMutableList().also { l -> l[free] = filter }) }?.let { it to free } else null)
                ?: filters.firstOrNull()?.let { p to it }
                ?: withInsert(p, ch, filter)?.let { q -> q to q.mixer.channels[ch].inserts.indexOfFirst { it.effect == EffectType.FILTER } }
                ?: return null
            withFilter.first to AutoTarget(AutoTarget.INSERT_PARAM, ch, withFilter.second, 0)
        }
        // Tour 9, F138: the user's own curves are kept. Every lane taken: an empty one makes room (none: nothing to do).
        var q = p0
        val mine = q.automation.firstOrNull { it.target == t }
        if (mine == null && q.automation.size >= AutomationLane.MAX_LANES) {
            // Only an empty lane makes room: a drawn curve of mine is never removed (fresh review of L33).
            val free = q.automation.indexOfFirst { !drawn(it) }.takeIf { it >= 0 } ?: return null
            q = q.copy(automation = q.automation.filterIndexed { i, _ -> i != free })
        }
        // A loop curve drawn on that knob: it goes on in every part, the step's part gets the step's curve.
        val scene0 = sceneLabelled(q, label)
        if (mine != null && mine.mode == AutomationLane.LOOP && drawn(mine) && scene0 >= 0) {
            val each = mine.copy(mode = AutomationLane.PER_SCENE, sceneValues = q.allScenes.indices.associateWith { mine.values })
            q = q.copy(automation = q.automation.map { if (it.target == t) each else it })
        }
        if (shape == LOOP_SHAPE) {
            // « Par partie », on the part's loop: up to the middle of each bar and back down (the filter's cycle).
            val scene = sceneLabelled(q, label).takeIf { it >= 0 } ?: return null
            val bar = q.stepsPerBar.coerceAtLeast(2)
            val steps = q.allScenes[scene].stepsFor(bar).coerceIn(bar, AutomationLane.STEPS)
            val line = List(AutomationLane.STEPS) { i ->
                when {
                    i >= steps -> null
                    // Every step set: the engine holds a « Par partie » value until the next one (fresh review, no glide).
                    i % bar <= bar / 2 -> 0.15f + 0.85f * (i % bar) / (bar / 2)
                    else -> 0.15f + 0.85f * (bar - 1 - i % bar) / (bar - 1 - bar / 2)
                }
            }
            return withPartCurve(q, t, scene, line)
        }
        // The lane already « Par partie » (the Drop's loop of ch.13): the curve goes into this part's loop, the other
        // parts' curves kept (fresh review of the ch.13 fix: a song-wide lane in its place lost the Drop's loop).
        if (q.automation.any { it.target == t && it.mode == AutomationLane.PER_SCENE } && shape in setOf(RISE_SHAPE, "fall", "wave")) {
            val scene = sceneLabelled(q, label).takeIf { it >= 0 } ?: return null
            val steps = q.allScenes[scene].stepsFor(q.stepsPerBar.coerceAtLeast(2)).coerceIn(if (shape == "wave") 3 else 2, AutomationLane.STEPS)
            val (from, to) = if (shape == "fall") 1f to 0.15f else 0.15f to 1f
            return withPartCurve(
                q, t, scene,
                List(AutomationLane.STEPS) { i ->
                    val x = i.toFloat() / (steps - 1)
                    when {
                        i >= steps -> null
                        // Tour 9, F138: up to the middle of the part's loop and back down.
                        shape == "wave" -> 0.15f + 0.85f * (1f - kotlin.math.abs(2f * x - 1f))
                        else -> from + (to - from) * x
                    }
                },
            )
        }
        val spans = spansOf(q, label).ifEmpty { listOf(0 to 8) }
        // Tour 9, F138: the user's song curve kept, the step's curve drawn over the part's own bars only.
        // Tour 10, REV-1: a curve from the live grid (a point per beat) kept too, the step's points on its beats.
        val mineSong = mine?.takeIf { it.mode == AutomationLane.SONG }
        val k = mineSong?.pointsPerBar(q.beatsPerBar)?.coerceAtLeast(1) ?: 1
        var lane = mineSong
            ?.let { m -> spans.fold(m) { l, (at, bars) -> (at * k until (at + bars) * k).fold(l) { x, b -> x.withSongPoint(b, null) } } }
            ?: AutomationLane(t, mode = AutomationLane.SONG)
        fun AutomationLane.point(bar: Int, v: Float) = withSongPoint(bar * k, v)
        fun AutomationLane.jump(bar: Int) = withSongJump(bar * k, true)
        // Review (2026-10-29, MOYEN 5): the filter open (its rest) outside the part, reached by a jump. A song curve
        // holds its first point before it: the jungle's chords played their first Drop, before the Montée, with the
        // filter shut at 0.15 (500-2000 Hz of the Drop 40 dB under the assistant's chords).
        val rest = 1f
        if (spans.first().first > 0 && lane.songValues.take(spans.first().first * k).all { it == null }) lane = lane.point(0, rest)
        for ((at, bars) in spans) {
            lane = when (shape) {
                "fall" -> lane.point(at, 1f).point(at + bars - 1, 0.15f)
                "wave" -> lane.point(at, 0.15f).point(at + bars / 2, 1f).point(at + bars - 1, 0.15f)
                else -> lane.point(at, 0.15f).point(at + bars - 1, 1f)
            }.jump(at)
        }
        // After each time the part plays: open again at once (where another time of it does not begin there).
        for ((at, bars) in spans) {
            if (spans.any { it.first == at + bars } || lane.songValues.getOrNull((at + bars) * k) != null) continue
            lane = lane.point(at + bars, rest).jump(at + bars)
        }
        // In the user's lane's place (its order kept), or after the others.
        val i = q.automation.indexOfFirst { it.target == t }
        return q.copy(automation = if (i < 0) q.automation + lane else q.automation.mapIndexed { j, l -> if (j == i) lane else l }.filterIndexed { j, l -> j == i || l.target != t })
    }

    /** [l] has a point drawn: a loop step, a part's step, a song point. */
    private fun drawn(l: AutomationLane): Boolean =
        l.values.any { it != null } || l.sceneValues.values.any { v -> v.any { it != null } } || l.songValues.any { it != null }

    /** [q] with [line] as the « Par partie » curve of [scene] on [t]'s lane, the lane's other parts kept. */
    private fun withPartCurve(q: Project, t: AutoTarget, scene: Int, line: List<Float?>): Project {
        val was = q.automation.firstOrNull { it.target == t && it.mode == AutomationLane.PER_SCENE }
        val lane = (was ?: AutomationLane(t, mode = AutomationLane.PER_SCENE)).let { it.copy(sceneValues = it.sceneValues + (scene to line)) }
        val i = q.automation.indexOfFirst { it.target == t }
        return q.copy(automation = if (i < 0) q.automation + lane else q.automation.mapIndexed { j, l -> if (j == i) lane else l }.filterIndexed { j, l -> j == i || l.target != t })
    }

    /** [edit] made in the scene named [label] (shown, then back on the scene shown before). */
    internal fun inScene(p: Project, label: String, edit: (Project) -> Project): Project? {
        val i = sceneLabelled(p, label).takeIf { it >= 0 } ?: return null
        return edit(p.switchScene(i)).switchScene(p.scene)
    }

    /**
     * A part [step] makes: the Groove copied into the scene named after it (a new one, or its own
     * when it exists), only the bricks of [TutoStep.keep] kept ("*": all), the drums of the
     * target's part [TutoStep.lanesFrom] on the pads it keeps.
     */
    internal fun makePart(start: Project, step: TutoStep, target: TutoTarget, level: TutoLevel? = null): Project? = rawPart(start, step, target, level)?.let { notBornDone(it, step, target) }

    /**
     * Tour 7 (audit « Fable », R-B): a part is never born done. [made] (the part [step] just made, shown) with what
     * the later steps of its course ask there left to do: the hits the silence erases (the bar before, said again
     * on its last cells), the last roll slowed, the crash not yet on its first beat.
     */
    internal fun notBornDone(made: Project, step: TutoStep, target: TutoTarget): Project {
        val label = step.check.removePrefix("part:").substringBeforeLast(':')
        // Every level that holds the step: the Pro course asks more of a part than the Facile one (a roll, a crash).
        val later = TutoLevel.entries.flatMap { level ->
            val steps = TutoCourse.of(target.style.id)?.chaptersFor(level).orEmpty().flatMap { it.steps }
            val at = steps.indexOfFirst { it.id == step.id }
            if (at < 0) emptyList() else steps.drop(at + 1)
        }.distinctBy { it.id }
            .filter { (it.check == "gap" || it.check == "fill" || it.check == "crash") && partsOf(it).any { l -> labelIs(l, label) } }
        var q = made
        for (s in later) {
            if (!done(s, q, target)) continue
            val d = q.drums
            val n = d.steps
            fun lanes(change: (Int, DrumLane) -> DrumLane) = q.copy(drums = d.copy(lanes = d.lanes.mapIndexed(change)))
            q = when (s.check) {
                "gap" -> {
                    val window = n - gapCells(s, target) until n
                    val silent = gapLanes(s, target)
                    val bar = q.stepsPerBar.coerceAtLeast(1)
                    val said = lanes { k, l -> if (k !in silent) l else l.copy(hits = l.hits + window.mapNotNull { c -> l.hits[c - bar]?.let { c to it.copy(repeats = 1) } }) }
                    if (said != q) said else {
                        // Nothing a bar before: one hit on the pad the part plays most, where the silence begins.
                        val most = d.lanes.withIndex().filter { (k, l) -> k in silent && l.hits.isNotEmpty() }.maxByOrNull { it.value.hits.size }?.index
                        lanes { k, l -> if (k == most) l.copy(hits = l.hits + (window.first to Hit(1f))) else l }
                    }
                }
                "fill" -> {
                    val beat = (q.stepsPerBar / 4).coerceAtLeast(1)
                    val end = n - fillEnd(s, target)
                    val window = (end - beat) until end
                    val on = lanesOf(fillRole(s), target).toSet()
                    val tom = !buildsIn(s, target)
                    lanes { k, l ->
                        if (k !in on) l else {
                            val slowed = l.hits.mapValues { (c, h) -> if (c in window && h.repeats >= FILL_REPEATS) h.copy(repeats = 1) else h }
                            if (!tom) l.copy(hits = slowed) else l.copy(hits = slowed.filterKeys { it !in window })
                        }
                    }
                }
                else -> lanes { k, l -> if (k == CRASH_LANE) l.copy(hits = l.hits - 0) else l }
            }
        }
        return q
    }

    internal fun rawPart(start: Project, step: TutoStep, target: TutoTarget, level: TutoLevel? = null): Project? {
        val label = step.check.removePrefix("part:").substringBeforeLast(':')
        // Tour 7 (seats c, d: a chapter on parts opened on a project without its Groove): no « Créer la partie » that
        // makes nothing; the Groove the course had built by then is made first, as its earlier chapters make it.
        val p = if (start.allScenes.getOrNull(grooveOf(start))?.isEmpty != false) courseGroove(start, step, target, level) else start
        val groove = grooveOf(p)
        val dest = p.allScenes.indexOfFirst { labelIs(it.label, label) }.takeIf { it >= 0 && it != groove } ?: p.switchScene(groove).firstEmptyScene() ?: return null
        var q = p.switchScene(groove).copySceneTo(dest).renameScene(dest, label).switchScene(dest)
        val keep = step.keep.split(',').map { it.trim() }.toSet()
        val all = "*" in keep
        // The course's own drums of that part, else the assistant's (the Montée's hats still on its last beat: the gap step erases them).
        val fromLabel = step.lanesFrom.ifEmpty { label.takeIf { target.partLines(it) != null }.orEmpty() }
        val from = fromLabel.takeIf { it.isNotEmpty() }?.let { l ->
            target.partDrums(l) ?: target.sceneOf(l).takeIf { it >= 0 }?.let { target.assistantSong.allScenes[it].drums }
        }
        if (from != null) q = withSteps(q, from.steps)
        val steps = q.drums.steps
        q = q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { i, l ->
            val kept = all || "drums" in keep || roleOfLane(i, target) in keep
            val theirs = from?.lanes?.getOrNull(i)?.hits?.filterKeys { it < steps }.orEmpty()
            when {
                !kept -> l.copy(hits = emptyMap())
                // Testers (lot « tuto 5 »: a « Rim » in the Facile Drop 2, never put there): the example's hits only on a pad the user plays.
                theirs.isNotEmpty() && l.hits.isNotEmpty() -> l.copy(hits = theirs)
                else -> l
            }
        }))
        if (step.build.isNotEmpty()) q = built(q, step.build, buildGap(target, label))
        // A brick not kept is silent in the part; the Drop 2's bass ([TutoStep.transpose]) is left for the user to write.
        q.instrumentTracks.forEach { t ->
            val role = roleOf(q, t.id) ?: "lead"
            val kept = all || role in keep || (role == "sub" && "bass" in keep)
            q = q.withTrack(t.copy(notes = if (kept) t.notes else t.notes.copy(notes = emptyList())))
        }
        if (!all && "acid" !in keep) q = q.copy(acid = q.acid.copy(steps = q.acid.steps.map { it.copy(gate = false) }))
        // Tour 7 D2 (seat 2a, the course started at its bass chapter): a Groove without the drums the part keeps gave an
        // empty part, refused. The pads it keeps then play the course's, so the part holds something.
        if (bricks(q.currentSceneContent()).isEmpty()) {
            // The course's own part, else its Groove (gabber's song has no Groove: its Intro's drums).
            fun drumsOf(l: String) = target.sceneOf(l).takeIf { it >= 0 }?.let { target.song.allScenes.getOrNull(it)?.drums }
            for (course in listOfNotNull(from, drumsOf(label), drumsOf("Groove"))) {
                val r = withSteps(q, course.steps)
                val n = r.drums.steps
                val filled = r.copy(drums = r.drums.copy(lanes = r.drums.lanes.mapIndexed { i, l ->
                    if (all || "drums" in keep || roleOfLane(i, target) in keep) l.copy(hits = course.lanes.getOrNull(i)?.hits?.filterKeys { it < n }.orEmpty()) else l
                }))
                if (bricks(filled.currentSceneContent()).isNotEmpty()) return filled
            }
        }
        return q
    }

    /**
     * [p] with the chapters before the course's first chapter on parts done as « Montre-moi » and the panel's buttons
     * do them (the level whose chapters hold [step]): the Groove a part is made from; [p] when nothing comes of it.
     */
    internal fun courseGroove(p: Project, step: TutoStep, target: TutoTarget, level: TutoLevel? = null): Project {
        val chapters = chaptersOf(step, target, level) ?: return p
        val at = chapters.indexOfFirst { c -> c.steps.any { it.check.startsWith("part:") } }.takeIf { it > 0 } ?: return p
        var now = p
        for (s in chapters.take(at).flatMap { it.steps }) {
            if (s.check.startsWith("part:") || done(s, now, target)) continue
            now = show(s, now, target, level) ?: ownNeed(s, now, target)?.takeIf { it !is TutoNeed.Part && it !is TutoNeed.Name }?.let { fulfil(it, s, now, target, level)?.first } ?: now
        }
        return now
    }

    /** The bars of a part that builds up ([built]): a bar for each speed of its pad. */
    internal const val BUILD_BARS = 4

    /** The bars a part brings when « Ajouter » puts it in the song. */
    internal const val ADDED_BARS = 8

    /**
     * The part shown with its pad [role] accelerating bar after bar (Théo, lot « tuto 5 »: one roll
     * in the last bar is a fill, not a build): quarters, eighths, eighths that turn to 16ths, then 16ths,
     * louder and louder, up to the silence of its last beat, where its notes stop too. No hit of it is
     * rolled (tour 7, control seat c, c-V3: the part came with « ×2 » on every hit of its last bar, a
     * roll the user never made): the roll of a part that builds up is the user's, at its own step.
     */
    fun built(given: Project, role: String, gap: Int = GAP_CELLS): Project {
        val lane = laneOf(role)
        val per = given.stepsPerBar.coerceAtLeast(4)
        // Lot « tuto-flèches » (seats D a, B b): 4 bars long, a bar for each speed, whatever the Groove's pads are (techno's
        // one-bar loop gave a Montée of 1 bar: « mesure après mesure » and « dernière mesure » meant nothing there).
        val p = withSteps(given, (BUILD_BARS * per).coerceAtMost(DrumPattern.MAX_STEPS))
        val n = p.drums.steps
        val beat = per / 4
        val end = n - gap
        // Each quarter of the loop (a bar of a 4-bar one) faster than the one before, by its hits alone: the third
        // one changes speed at its half.
        val hits = (0 until end).mapNotNull { s ->
            val every = when (s * 8 / n) { 0, 1 -> beat; 2, 3, 4 -> beat / 2; else -> 1 }.coerceAtLeast(1)
            if (s % every != 0) null else s to Hit((0.5f + 0.5f * s / end.coerceAtLeast(1)).coerceAtMost(1f))
        }.toMap()
        var q = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = hits) else l }))
        // Its notes as long as its drums, and silent on that last beat.
        val stop = end * NoteClip.TICKS_PER_STEP
        q.instrumentTracks.forEach { t ->
            val clip = t.notes.withSteps(n)
            val notes = clip.notes.filter { it.start < stop }.map { if (it.end > stop) it.copy(length = stop - it.start) else it }
            q = q.withTrack(t.copy(notes = clip.copy(notes = notes)))
        }
        return q
    }

    /**
     * The assistant's [song] with what the course has the user make instead ([TutoTarget.song]):
     * its own bass in every part that plays one (the Drop 2's moved), the Sub under it, and the
     * Montée built as its step builds it, its last roll and its silent last beat.
     */
    internal fun courseSong(song: Project, target: TutoTarget): Project {
        var p = song
        val shown = p.scene
        val lines = TutoCourse.of(target.style.id)?.lines.orEmpty()
        val ownBass = Part.Bass.id in lines
        val moved = target.movedStep
        val build = target.buildStep
        // The course's chords and lead on the assistant's tracks that play them.
        val own = listOf(Part.Pad, Part.Lead).filter { it.id in lines }.mapNotNull { part -> target.songTrack(part)?.let { it to target.notes(part).notes } }.toMap() +
            // The second pad, the counter-melody: on the assistant's tracks of that name when it has them.
            TutoTarget.EXTRA_ROLES.filter { it in lines }.mapNotNull { role ->
                song.instrumentTracks.firstOrNull { namedRole(song, it.id) == role }?.let { t -> target.roleNotes(role)?.let { t.id to it.notes } }
            }.toMap()
        p.allScenes.forEachIndexed { i, sc ->
            if (sc.isEmpty) return@forEachIndexed
            var q = p.switchScene(i)
            if (ownBass) {
                val whole = target.notes(Part.Bass)
                val line = if (moved != null && labelIs(sc.label, partLabel(moved))) movedBass(moved, target) else whole.notes
                q.instrumentTracks.forEach { t ->
                    // By its name only: a low riser (« Souffle montant ») is no bass.
                    val role = namedRole(q, t.id)
                    if ((role == "bass" || role == "sub") && t.notes.notes.isNotEmpty()) {
                        val fit = TutoTarget.fitted(t.notes, line.filter { it.start < whole.ticks }, whole.steps)
                        q = q.withTrack(t.copy(notes = if (role == "sub") fit.copy(notes = subOf(fit.notes)) else fit))
                    }
                }
                // The 808 styles: the 808's pad plays the course's bass where it played the assistant's.
                if (target.bass808) {
                    val l808 = StudioDrums.LANE_808
                    val theirs = q.drums.lanes.getOrNull(l808)?.hits.orEmpty()
                    if (theirs.isNotEmpty()) {
                        val n = q.drums.steps
                        val clip = TutoTarget.fitted(NoteClip(steps = n), line.filter { it.start < whole.ticks }, whole.steps)
                        val hits = StudioDrums.hits808(clip, n, StudioDrums.tune808(target.harmony.root), StudioDrums.glideMs(target.style), theirs.values.maxOf { it.velocity }, target.style.bpm.toFloat())
                        q = q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { k, l -> if (k == l808) l.copy(hits = hits) else l }))
                    }
                }
            }
            // The course's own drums of this part (and of its variants: « Drop 2 » plays the Drop's).
            target.partDrums(sc.label, q.drums.steps)?.let { d ->
                q = q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { k, l -> l.copy(hits = d.lanes[k].hits) }))
            }
            own.forEach { (id, notes) ->
                val t = q.track(id)
                if (t.notes.notes.isNotEmpty()) {
                    val whole = notes.maxOfOrNull { it.end } ?: 0
                    val steps = ((whole + NoteClip.TICKS_PER_STEP * 16 - 1) / (NoteClip.TICKS_PER_STEP * 16)) * 16
                    q = q.withTrack(t.copy(notes = TutoTarget.fitted(t.notes, notes, steps.coerceAtLeast(16))))
                }
            }
            // The course's 303 line where the 303 plays.
            if (TutoTarget.ACID in lines) target.acid?.let { a ->
                if (q.acid.steps.take(q.acid.length).any { it.gate }) q = q.copy(acid = q.acid.copy(root = a.root, steps = a.steps, length = a.length))
            }
            if (build != null && labelIs(sc.label, partLabel(build))) {
                val gap = buildGap(target, partLabel(build))
                q = built(q, build.build, gap)
                val at = q.drums.steps - gap - 1
                val snare = laneOf(build.build)
                q = q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { l, lane ->
                    val kept = lane.hits.filterKeys { it < q.drums.steps - gap }
                    if (l == snare) lane.copy(hits = kept + (at to (kept[at] ?: Hit(1f)).copy(repeats = 4))) else lane.copy(hits = kept)
                }))
            }
            p = q.switchScene(shown)
        }
        // A crash in every part's loop (« * »), when no ride holds the kit's one cymbal: on its pad in each scene that plays drums.
        TutoCourse.of(target.style.id)?.drums?.get(TutoCourse.ALL_PARTS)?.entries?.firstOrNull { TutoTarget.drumRole(it.key, target.style) == TutoCourse.CRASH }?.value?.trim()
            ?.takeIf { target.style.lines.none { it.role == StarterWizard.Role.Ride } }?.let { pattern ->
                val line = StarterWizard.Line(StarterWizard.Role.Ride, pattern, "")
                p = p.copy(scenes = p.allScenes.map { sc ->
                    if (sc.drums.lanes.none { it.hits.isNotEmpty() }) sc
                    else sc.copy(drums = sc.drums.copy(lanes = sc.drums.lanes.mapIndexed { k, l -> if (k == CRASH_LANE) l.copy(hits = l.hits + StarterWizard.hits(line, sc.drums.steps)) else l }))
                }).sanitized()
            }
        // The course's crashes: once at their part's start, never looped.
        p.allScenes.map { it.label }.filter { it.isNotBlank() && target.crashIn(it) }.distinct().forEach { label -> crashOnce(p, label)?.let { p = it } }
        return p
    }

    /**
     * [p] with a crash played once at each start of the part [label] in its song, never looped
     * (the assistant's way, [DrumArrangement]: the part's first bar plays a one-bar « Crash » scene,
     * its loop's first bar with the cymbal on its first cell, then the part goes on where it was);
     * null when the part is not in the song, or when nothing changes.
     */
    fun crashOnce(p: Project, label: String): Project? {
        val q = p.sanitized()
        val i = sceneLabelled(q, label).takeIf { it >= 0 } ?: return null
        if (q.song.none { it.scene == i }) return null
        val spb = q.stepsPerBar.coerceAtLeast(1)
        val loop = sceneAt(q, i).drums
        val lanes = loop.lanes.mapIndexed { k, l ->
            val bar = l.hits.filterKeys { it < spb }
            l.copy(hits = if (k == CRASH_LANE) bar + (0 to Hit(StarterWizard.CRASH_VELOCITY)) else bar, length = 0)
        }
        val crash = DrumPattern(steps = spb, lanes = lanes)
        val scenes = q.allScenes.toMutableList()
        val at = scenes.indexOfFirst { it.label == DrumArrangement.CRASH_LABEL && it.drums == crash }.takeIf { it >= 0 } ?: run {
            if (scenes.size >= Scene.MAX) return null
            scenes += Scene(drums = crash, label = DrumArrangement.CRASH_LABEL)
            scenes.size - 1
        }
        val keys = q.partKeys
        val song = ArrayList<SongPart>()
        q.song.forEachIndexed { k, part ->
            val starts = part.scene == i && !(k > 0 && q.song[k - 1].scene == i && part.from.isNotEmpty())
            if (!starts || SongPart.DRUMS in part.play) { song += part; return@forEachIndexed }
            val bars = q.partSteps(part) / spb
            song += part.copy(repeats = 1, bars = 1, play = part.play + (SongPart.DRUMS to at))
            if (bars > 1) song += part.copy(repeats = 1, bars = bars - 1, from = keys.associateWith { (part.fromBars(it) + 1).coerceAtMost(SongPart.MAX_FROM) })
        }
        if (song.size > SongPart.MAX_PARTS) return null
        return q.copy(scenes = scenes, song = song).sanitized().takeIf { it != q }
    }

    /** Each start of the part [label] in [p]'s song plays the crash once (a one-bar scene with the cymbal on its first cell). */
    internal fun crashOnceDone(p: Project, label: String): Boolean {
        val i = sceneLabelled(p, label).takeIf { it >= 0 } ?: return false
        val starts = runs(p).filter { it.scene == i }.ifEmpty { return false }
        return starts.all { r ->
            p.song[r.first].play[SongPart.DRUMS]?.let { j -> p.allScenes.getOrNull(j)?.drums?.lanes?.getOrNull(CRASH_LANE)?.hits?.containsKey(0) } == true
        }
    }

    /**
     * A part of the song as the user laid it out: [scene] played from song part [first] for [bars]
     * bars, the parts that go on where the one before stopped (its crash bar, then the rest) one with it.
     */
    class Run(val scene: Int, val first: Int, val last: Int, val bars: Int)

    fun runs(p: Project): List<Run> {
        val per = p.stepsPerBar.coerceAtLeast(1)
        val out = ArrayList<Run>()
        p.song.forEachIndexed { k, part ->
            val bars = p.partSteps(part) / per
            val prev = out.lastOrNull()
            if (prev != null && prev.last == k - 1 && p.song[k - 1].scene == part.scene && part.from.isNotEmpty()) out[out.size - 1] = Run(prev.scene, prev.first, k, prev.bars + bars)
            else out += Run(part.scene, k, k, bars)
        }
        return out
    }

    /** The silence a built part ends on: its gap step's, else a beat. */
    internal fun buildGap(target: TutoTarget, label: String): Int = gapStep(target, label)?.let { gapCells(it, target) } ?: GAP_CELLS

    /** The song laid out from [spec] ("Intro:32,Montée:8,…"): each part named so, its bars; null when none is found. */
    internal fun song(p: Project, spec: String, sized: Boolean = true): Project? {
        val parts = spec.split(',').mapNotNull { e ->
            val label = e.substringBeforeLast(':').trim()
            val bars = e.substringAfterLast(':').toIntOrNull() ?: return@mapNotNull null
            val i = sceneLabelled(p, label).takeIf { it >= 0 } ?: (if (label in TutoTarget.ENDINGS) sceneLabelled(p, "Intro") else -1).takeIf { it >= 0 } ?: return@mapNotNull null
            SongPart(i, 1, bars = if (sized) bars else ADDED_BARS)
        }
        if (parts.size < 3) return null
        return p.copy(song = parts.take(SongPart.MAX_PARTS))
    }

    // ---- « Écouter l'exemple » ----

    /** What [step]'s example plays, made from [target] (never from the user's project). */
    fun example(step: TutoStep, target: TutoTarget): TutoExample? {
        val l = step.listen
        return when {
            l.isEmpty() -> null
            // An excerpt of the finished song: its Montée, then its Drop (the whole song's first bars are its Intro).
            // A song without a Drop: its Refrain after what comes before it (the course's order, else the Couplet).
            l == "song" -> peak(target)?.let { (before, top) -> part(target, top)?.let { TutoExample(before?.let { b -> part(target, b) }, it) } } ?: TutoExample(null, target.song)
            l.startsWith("drums:") || l.startsWith("parts:") -> TutoExample(null, loop(target, l.substringAfter(':').split(',').toSet()))
            // The snare and the « Accords » track without, then with the reverb (Facile: the Mode simple has no send to touch).
            l == "fx:reverb" -> loop(target, setOf("kick", "snare", "pad")).let { dry ->
                TutoExample(dry, show(TutoStep("x", "", check = "send:0"), dry, target) ?: return null)
            }
            l.startsWith("part:") -> part(target, l.removePrefix("part:"))?.let { TutoExample(null, it) }
            l.startsWith("vs:") -> {
                val (a, b) = l.removePrefix("vs:").split(':').let { (it.getOrNull(0) ?: "") to (it.getOrNull(1) ?: "") }
                val after = part(target, b) ?: return null
                TutoExample(part(target, a), after)
            }
            else -> null
        }
    }

    /**
     * The song's peak for « Écouter l'exemple » of the whole song: its first Drop (else Refrain) and
     * the part the course's order puts before it (the Montée, the Couplet); null when it has neither.
     */
    internal fun peak(target: TutoTarget): Pair<String?, String>? {
        val top = listOf("Drop", "Refrain").firstOrNull { target.sceneOf(it) >= 0 } ?: return null
        val order = TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.firstOrNull { it.song.isNotEmpty() }?.song.orEmpty()
            .split(',').filter { ':' in it }.map { it.substringBeforeLast(':').trim() }
        val before = order.indexOfFirst { labelIs(it, top) }.takeIf { it > 0 }?.let { order[it - 1] }
            ?: listOf("Montée", "Couplet", "Groove").firstOrNull { target.sceneOf(it) >= 0 }
        return before to top
    }

    /**
     * [example] played with [kit]'s drum sounds (the user's project: the style's pack once it is on
     * the phone, else the built-in kit), so that « Écouter l'exemple » sounds as what the user
     * builds: each pad's own sound, the studio voices, the kit, the pads' strips.
     */
    fun withKitOf(example: Project, kit: Project): Project {
        val strips = setOf(0) + (0 until DrumPattern.PAD_COUNT).map { Mixer.padChannel(it) }
        fun lanes(d: DrumPattern) = d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(sample = kit.drums.lanes.getOrNull(i)?.sample) })
        return example.copy(
            kitVersion = kit.kitVersion, padVoices = kit.padVoices, drums = lanes(example.drums),
            scenes = example.scenes.map { it.copy(drums = lanes(it.drums)) },
            mixer = example.mixer.copy(channels = example.mixer.channels.mapIndexed { i, c ->
                val mine = kit.mixer.channels.getOrNull(i)
                if (i in strips && mine != null) c.copy(volume = mine.volume, pan = mine.pan, inserts = mine.inserts) else c
            }),
        ).sanitized()
    }

    /** The target's part named [label] alone, in a loop. */
    internal fun part(target: TutoTarget, label: String): Project? {
        val i = target.sceneOf(label).takeIf { it >= 0 } ?: return null
        return target.song.copy(song = emptyList(), automation = emptyList()).switchScene(i).sanitized()
    }

    /**
     * A loop of the target's [bricks] alone: drum roles ([DRUM_ROLES]), parts ("bass", "pad",
     * "lead") and the 303 ("acid"), on the tutorial's own kit ([TutoTarget.blank]: the user hears
     * the sounds he has) at the style's tempo, key and swing.
     */
    fun loop(target: TutoTarget, bricks: Set<String>): Project {
        val steps = DRUM_ROLES.filter { it in bricks }.mapNotNull { target.line(it)?.pattern?.length }.maxOrNull() ?: 16
        val blank = target.blank()
        val lanes = blank.drums.lanes.map { it.copy(hits = emptyMap()) }.toMutableList()
        for (role in DRUM_ROLES) if (role in bricks) target.line(role)?.let { lanes[laneOf(role)] = lanes[laneOf(role)].copy(hits = StarterWizard.hits(it, steps)) }
        var p = blank.copy(tempoBpm = target.style.bpm, harmony = target.harmony, swing = target.song.swing, drums = DrumPattern(steps = steps, lanes = lanes))
        for (role in TutoTarget.TRACK_ROLES) if (role in bricks) p = show(TutoStep("x", "", check = "notes:$role"), p, target) ?: p
        if (TutoTarget.ACID in bricks) target.acid?.let { a -> p = p.copy(acid = a) }
        return p.sanitized()
    }

    /**
     * The map of the song: the parts the course has the user lay out (its "song:…" step: Intro 32,
     * Montée 8, Drop 32, Break 16, Montée 8, Drop 2 32, Fin 16), each with the energy of the target's
     * part of that name (testers: the map showed the example's ten parts, « Drop 2 » twice, a Fin of
     * 32 the course never asks for). Without such a step: the target's song, its parts in order.
     */
    fun map(target: TutoTarget): List<TutoMapBlock> {
        val song = target.song
        val all = song.allScenes
        val most = all.maxOfOrNull { bricks(it).size }?.coerceAtLeast(1) ?: 1
        val spec = TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.firstOrNull { it.song.isNotEmpty() }?.song.orEmpty()
        val laid = spec.split(',').filter { ':' in it }.map { it.substringBeforeLast(':').trim() to (it.substringAfterLast(':').toIntOrNull() ?: 0) }
        if (laid.size >= 3) {
            val energy = laid.map { (label, _) ->
                target.sceneOf(label).takeIf { it >= 0 }?.let { bricks(all[it]).size / most.toFloat() } ?: 0f
            }
            // Yanis (lot « tuto 4 »): the curve fell in the Montée and the Drop 2 sat under the Drop. A part that
            // builds (the Montée, the Pré-refrain) climbs from the part before it towards the next; a second
            // one (« Drop 2 », « Refrain 2 ») has its first's energy, as its text says.
            val level = laid.mapIndexed { k, (label, _) ->
                val stem = TutoTarget.STEM.matchEntire(label.trim())?.groupValues?.get(1)
                val first = stem?.let { st -> laid.indices.filter { labelIs(laid[it].first, st) }.maxOfOrNull { energy[it] } }
                first ?: energy[k]
            }
            return laid.mapIndexed { k, (label, bars) ->
                if (BUILDS.any { labelIs(label, it) }) TutoMapBlock(label, bars, level.getOrNull(k - 1) ?: level[k], (level.getOrNull(k + 1) ?: 1f) * MONTEE_TOP)
                else TutoMapBlock(label, bars, level[k])
            }
        }
        val sections = StarterWizard.songSections(song)
        var drops = 0
        return sections.mapIndexed { k, s ->
            // The later Drops play the second bass (« Drop 2 »'s, through the song's parts): named so on the map.
            val label = all.getOrNull(s.scene)?.label.orEmpty().let { if (k > 0 && k == sections.lastIndex && s.scene == sections.first().scene) "Fin" else it }
                .let { if (it == "Drop" && drops++ > 0) "Drop 2" else it }
            TutoMapBlock(label, s.bars, bricks(all[s.scene]).size / most.toFloat())
        }
    }

    /** Where the Montée's curve ends, under its Drop's energy. */
    internal const val MONTEE_TOP = 0.85f

    /** The parts that climb towards the next on the map. */
    internal val BUILDS = listOf("Montée", "Pré-refrain")

    // ---- what a step needs first, its demonstration, its ghost notes ----

    /** The bars a drum role's line lasts (the loop must be at least that long to hold it). */
    internal fun barsOf(p: Project, line: StarterWizard.Line): Int = ceil(line.pattern.length / p.stepsPerBar.coerceAtLeast(1).toDouble()).toInt().coerceIn(1, 4)

    /**
     * The bars the course's loop already has when [step] comes (tour 7 D5): its drum steps before it, the longest of
     * their lines. A step met by « Aller au chapitre » on a shorter loop asks for those bars first, so the cells its
     * words count are the cells its grid shows.
     */
    internal fun loopBefore(step: TutoStep, p: Project, target: TutoTarget): Int {
        val steps = TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps } ?: return 1
        val at = steps.indexOfFirst { it === step }.takeIf { it >= 0 } ?: steps.indexOfFirst { it.id == step.id }.takeIf { it >= 0 } ?: return 1
        return steps.take(at).filter { it.check.startsWith("lane:") }
            .mapNotNull { s -> target.line(argOf(s.check), partOf(s))?.let { barsOf(p, it) } }.maxOrNull() ?: 1
    }

    /** The part a step works in ("Montée" for the fill and the gap, "Drop" for the crash), null when none. */
    internal fun sceneFor(step: TutoStep, p: Project): String? = TutoKind.of(step.check).workPart(step, p)

    /**
     * The notes [step] shows dotted now, null for a step with none: the bars to write by hand up to
     * the next bars « Copier » writes, then (« Copier » to touch) only those already written, the
     * count of notes left at 0 (testers, lot « tuto 5 »: « Encore 14 notes » while the button was
     * « Copier »); the whole line once it is all written.
     */
    internal fun wantedNotes(step: TutoStep, p: Project, target: TutoTarget): List<Note>? {
        val all = lineOf(step, target) ?: return null
        val mine = mineFor(step, p, target) ?: return all
        val bars = lineBars(all, followKey(step, target), target.floorOf(followRole(step)))
        val have = mine.map { it.pitch to it.start }.toSet()
        val first = firstUndone(bars, have).takeIf { it >= 0 } ?: return all
        val end = if (bars[first].from != null) first
            else (first + 1 until bars.size).firstOrNull { b -> bars[b].from != null && bars[b].notes.any { (it.pitch to it.start) !in have } } ?: bars.size
        return bars.take(end).flatMap { it.notes }
    }

    /** The notes the user has where [step] asks for them (its track; the Drop 2's bass in its part), null when no track. */
    internal fun mineFor(step: TutoStep, p: Project, target: TutoTarget): List<Note>? = TutoKind.of(step.check).mine(step, p, target)

    /** Tour 11, B1: the notes written beside [step]'s dotted ones that keep it from being done (by track), null: none. */
    fun strays(step: TutoStep, p: Project, target: TutoTarget): Pair<Int, List<Note>>? =
        TutoKind.of(step.check).strays(step, p, target)?.takeIf { it.second.isNotEmpty() }

    /**
     * What [step] needs before the user can do it, null when nothing (or when it is done): the loop
     * long enough for its line, its track, its part, the part it works in. The panel offers it as
     * its main button ([fulfil] on a touch); nothing is made without that touch.
     */
    fun need(step: TutoStep, p: Project, target: TutoTarget, baseline: Any? = null, level: TutoLevel? = null): TutoNeed? {
        // Asked again on the same project (the panel does, on the screen's thread, each time a step is reached and
        // around each touch of the button): read back, not worked out again.
        lastNeed.get()?.takeIf { it.p === p && it.target === target && it.level == level && it.step == step && it.baseline == baseline }?.let { return it.need }
        return needNow(step, p, target, baseline, level).also { lastNeed.set(Needed(step, p, target, baseline, level, it)) }
    }

    internal class Needed(val step: TutoStep, val p: Project, val target: TutoTarget, val baseline: Any?, val level: TutoLevel?, val need: TutoNeed?)
    internal class Laid(val step: TutoStep, val p: Project, val target: TutoTarget, val level: TutoLevel?, val out: Project)

    /** The last answer of [need] and of [withEarlier] (one each, whole and never changed: any thread may read them). */
    internal val lastNeed = java.util.concurrent.atomic.AtomicReference<Needed?>(null)
    internal val lastLaid = java.util.concurrent.atomic.AtomicReference<Laid?>(null)

    internal fun needNow(step: TutoStep, p: Project, target: TutoTarget, baseline: Any?, level: TutoLevel?): TutoNeed? {
        if (done(step, p, target, baseline)) return null
        val own = ownNeed(step, p, target)
        // Rule R-C: a button only when its touch changes the project; nothing to touch at all (no button that does
        // something, no « Montre-moi »): what the chapters before make is missing, and is offered.
        if (own != null) { if (helps(own, step, p, target, level)) return own } else if (TutoKind.of(step.check).byHand || canShow(step, p, target, level)) return null
        return missing(step, p, target, level)?.let { TutoNeed.Course(it) }?.takeIf { advances(step, p, target, level) } ?: own
    }

    /** Whether « Poser ce qui manque » leaves fewer steps to do before [step]: a touch that ticks nothing is not offered (it came back for ever). */
    internal fun advances(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Boolean {
        val q = clean(withEarlier(step, p, target, level))
        val before = earlier(step, target, level)
        return before.count { (_, s) -> !done(s, q, target) } < before.count { (_, s) -> !done(s, p, target) }
    }

    /**
     * Whether a touch of [step]'s own button [need] brings it forward: it changes [p], and « Créer la partie » of a
     * step that only makes a part ticks it (a part made from a loop too poor for it is refused over and over).
     */
    internal fun helps(need: TutoNeed, step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Boolean {
        val q = fulfil(need, step, p, target, level)?.first?.sanitized() ?: return false
        if (q == p.sanitized()) return false
        return !(need is TutoNeed.Part && TutoKind.of(step.check).onlyMakesPart(step)) || done(step, q, target)
    }

    internal const val LATER_SOFT = "soft"
    internal const val LATER_TRIPLET = "triplet"

    /**
     * What « Montre-moi » of a "lane:" [step] leaves to a later step of [level] (tour 7, R-A: it wrote the whole
     * line, the next step was ticked before anything was asked): the hits' strength when a later step makes them
     * soft ([LATER_SOFT]), the triplets when a later step lays them ([LATER_TRIPLET]). Empty without a level.
     */
    internal fun leftToLater(step: TutoStep, target: TutoTarget, level: TutoLevel?): Set<String> {
        val steps = TutoCourse.of(target.style.id)?.chaptersFor(level ?: return emptySet()).orEmpty().flatMap { it.steps }
        val at = steps.indexOfFirst { it.id == step.id }.takeIf { it >= 0 } ?: return emptySet()
        val role = argOf(step.check)
        return steps.drop(at + 1).mapNotNull { s ->
            when {
                s.check == "velocity:$role" -> LATER_SOFT
                s.check == step.check && partOf(s) == partOf(step) && wantsSoft(s) && !wantsSoft(step) -> LATER_SOFT
                s.check == "triplet:$role" -> LATER_TRIPLET
                else -> null
            }
        }.toSet()
    }

    /**
     * [p] whose new track [id] of [role] is left without the effects a step of [level] puts on it (tour 7, R-A: the
     * bass born with its sound's pump, « Mets la pompe sur la basse » was ticked on arrival). [p] without a level.
     */
    internal fun insertsLeft(p: Project, id: Int, role: String, target: TutoTarget, level: TutoLevel?): Project {
        val taught = TutoCourse.of(target.style.id)?.chaptersFor(level ?: return p).orEmpty().flatMap { it.steps }
            .filter { it.check.startsWith("insert:") && role in it.target.split(',').map(String::trim) }
            .mapNotNull { s -> EffectType.entries.firstOrNull { it.name == argOf(s.check) }?.ordinal }.toSet()
        if (taught.isEmpty()) return p
        return withChannels(p, listOf(InstrumentTrack.mixerChannel(id))) { c -> c.copy(inserts = c.inserts.map { if (it.type in taught) Insert() else it }).sanitized() }
    }

    /** The chapters of the level that holds [step] (the first level that does), null when none. */
    internal fun chaptersOf(step: TutoStep, target: TutoTarget, level: TutoLevel? = null): List<TutoChapter>? {
        val course = TutoCourse.of(target.style.id) ?: return null
        // The level played first (tour 7, R-A: a Pro course was given the Facile loop, without its toms).
        return (listOfNotNull(level) + TutoLevel.entries).map { course.chaptersFor(it) }.firstOrNull { cs -> cs.any { c -> c.steps.any { it.id == step.id } } }
    }

    /** The steps before [step] in its course that put something in the project (not a setting, which stays the user's), each with its chapter (1: the first). */
    internal fun earlier(step: TutoStep, target: TutoTarget, level: TutoLevel? = null): List<Pair<Int, TutoStep>> {
        val all = chaptersOf(step, target, level).orEmpty().flatMapIndexed { i, c -> c.steps.map { i + 1 to it } }
        return all.take(all.indexOfFirst { it.second.id == step.id }.coerceAtLeast(0))
            .filter { (_, s) -> !TutoKind.of(s.check).let { it.byHand || it.watches } }
    }

    /** The first chapter before [step] with a step left to do on [p], null when none. */
    internal fun missing(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Int? =
        earlier(step, target, level).firstOrNull { (_, s) -> !done(s, p, target) }?.first

    /** [p] with the steps before [step] done as their buttons and « Montre-moi » do them, in order; a step that cannot be is left. */
    internal fun withEarlier(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Project {
        // Worked out once for the button's offer ([advances]) and its touch ([fulfil]).
        lastLaid.get()?.takeIf { it.p === p && it.target === target && it.level == level && it.step == step }?.let { return it.out }
        return laid(step, p, target, level).also { lastLaid.set(Laid(step, p, target, level, it)) }
    }

    internal fun laid(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel?): Project {
        // From the Groove, where the course builds its loop (a part shown took the loop's lines, and the Groove stayed
        // too poor for the parts made from it); the part shown comes back after.
        val shown = p.scene
        val before = earlier(step, target, level)
        var now = grooveOf(p).let { g -> if (g != shown && g in p.allScenes.indices) p.switchScene(g) else p }
        // Passed again while a pass still ticks something: a step may wait for one that comes after it (one touch, not two).
        for (pass in 0 until 3) {
            val was = now
            for ((_, s) in before) now = plainly(s, now, target, level)
            if (now == was) break
        }
        return if (now.scene != shown && shown in now.allScenes.indices) now.switchScene(shown) else now
    }

    /** [s] done on [p] by its own buttons, then « Montre-moi »; [p] when that does not tick it. */
    internal fun plainly(s: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Project {
        var now = p
        repeat(TutoPlay.MAX_TOUCHES) {
            if (done(s, now, target)) return now
            val n = ownNeed(s, now, target)
            val next = (if (n != null) fulfil(n, s, now, target, level)?.first else shownEnd(s, now, target, level))?.let(::clean)
            now = next?.takeIf { it != now } ?: return p
        }
        return if (done(s, now, target)) now else p
    }

    /** Whether « Montre-moi » of [step] has something to show on [p]: [demo] is not null, without its frames built. */
    fun canShow(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Boolean =
        show(step, p, target, level) != null && TutoKind.of(step.check).showable(p, target)

    /** What « Montre-moi » of [step] leaves ([demo]'s last frame); the frames before it built only where the last is not [show]'s. */
    internal fun shownEnd(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel?): Project? {
        val c = step.check
        val ownEnd = step.demo == "kick" || TutoKind.of(c).endsOnFrames
        return if (ownEnd) demo(step, p, target, level)?.frames?.lastOrNull() else show(step, p, target, level)
    }

    /** The step's own button ([need]), whether or not its touch does something. */
    internal fun ownNeed(step: TutoStep, p: Project, target: TutoTarget): TutoNeed? {
        val c = step.check
        val arg = argOf(c)
        // Tour 7 (D8): a chapter opened from the list, a part it names never made (« Range tes parties » without the
        // « Montée »): « Créer la partie » for it first, from the course's own step that makes it.
        val names = TutoKind.of(c).namesPart
        val absent = if (names) null else absentPart(step, p, target)
        return when {
            absent != null -> TutoNeed.Part(absent)
            // Tour 7 (the trap's crash in its « Refrain », a chapter opened on an empty project): the part the course
            // names its Groove (its « label: » step), never made: « Nommer la partie » for it first.
            !names && grooveNamed(step, p, target) != null -> TutoNeed.Name(grooveNamed(step, p, target)!!)
            else -> TutoKind.of(c).requires(step, p, target)
        }
    }

    /** The parts [step] names: those of its song, the one its effect goes in, the one whose drums it changes. */
    internal fun citedParts(step: TutoStep): List<String> = TutoKind.of(step.check).cited(step)

    /** The first part [step] names that the course makes and [p] lacks (the Fin stands in for by the Intro); null when none or no Groove to make it from. */
    internal fun absentPart(step: TutoStep, p: Project, target: TutoTarget): String? {
        val cited = citedParts(step).takeIf { it.isNotEmpty() } ?: return null
        return cited.firstOrNull { l ->
            sceneLabelled(p, l) < 0 && !(l in TutoTarget.ENDINGS && sceneLabelled(p, "Intro") >= 0) && courseStep(l, target) != null
        }
    }

    /** A part [step] names, absent from [p], that the course makes by naming its Groove (its « label: » step); null when none. */
    internal fun grooveNamed(step: TutoStep, p: Project, target: TutoTarget): String? {
        val cited = citedParts(step).takeIf { it.isNotEmpty() } ?: return null
        val named = TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.filter { it.check.startsWith("label:") }?.map { argOf(it.check) }.orEmpty()
        return cited.firstOrNull { l -> sceneLabelled(p, l) < 0 && courseStep(l, target) == null && named.any { labelIs(l, it) } }
    }

    /** The course's step that makes the part [label], null when the course makes none. */
    internal fun courseStep(label: String, target: TutoTarget): TutoStep? =
        TutoCourse.of(target.style.id)?.chapters?.flatMap { it.steps }?.firstOrNull { it.check.startsWith("part:") && labelIs(partLabel(it), label) }

    /** The step whose recipe makes [label]: [step] when it is the one, else the course's. */
    internal fun partStep(label: String, step: TutoStep, target: TutoTarget): TutoStep =
        if (step.check.startsWith("part:") && labelIs(partLabel(step), label)) step else courseStep(label, target) ?: step

    /** « Copier sur les mesures suivantes » when the bars written by hand are all there and the next one repeats one of them. */
    internal fun copyNeed(step: TutoStep, p: Project, target: TutoTarget, role: String): TutoNeed? {
        val mine = mineFor(step, p, target) ?: return null
        val bars = lineBars(lineOf(step, target) ?: return null, followKey(step, target), target.floorOf(followRole(step)))
        val first = firstUndone(bars, mine.map { it.pitch to it.start }.toSet())
        return TutoNeed.Copy(role).takeIf { first >= 0 && bars[first].from != null }
    }

    /** What « Copier » writes next, in bars (first, last; 1 is the first bar), null when it is not the step's button. */
    fun copyBars(step: TutoStep, p: Project, target: TutoTarget): IntRange? {
        val mine = mineFor(step, p, target) ?: return null
        val bars = lineBars(lineOf(step, target) ?: return null, followKey(step, target), target.floorOf(followRole(step)))
        val first = firstUndone(bars, mine.map { it.pitch to it.start }.toSet()).takeIf { it >= 0 && bars[it].from != null } ?: return null
        val acid = followRole(step) == TutoTarget.ACID
        var last = first
        while (last + 1 < bars.size && (bars[last + 1].notes.isEmpty() || bars[last + 1].from != null || copiesInto(bars[last + 1], acid))) {
            last++
            if (copiesInto(bars[last], acid)) break
        }
        return first + 1..last + 1
    }

    /** How many bars of [step]'s line are written by hand (the others by « Copier »), 0 for a step with no line. */
    fun handBars(step: TutoStep, target: TutoTarget): Int = lineOf(step, target)?.let { l -> lineBars(l, followKey(step, target), target.floorOf(followRole(step))).count { it.notes.isNotEmpty() && it.from == null } } ?: 0

    /** [p] with [need] met (one touch of the user), and the instrument track it made (null: none); null when it cannot. */
    fun fulfil(need: TutoNeed, step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): Pair<Project, Int?>? = when (need) {
        is TutoNeed.Bars -> p.copy(drums = p.drums.withSteps(need.bars * p.stepsPerBar)) to null
        // The Sub: made (when it is not) and written an octave under the bass of the part shown.
        is TutoNeed.Track -> if (need.role == "sub") withSub(p, target)?.let { q -> q to q.instrumentTracks.firstOrNull { roleOf(q, it.id) == "sub" }?.id }
            else partTrack(p, need.role, target)?.let { (q, id) -> insertsLeft(q, id, need.role, target, level) to id }
        is TutoNeed.Copy -> copied(p, need.role, step, target)?.let { it to null }
        // Tour 7 (seat d): made from a later step (a transition in a « Montée » that is gone) while the song is laid
        // out, the part goes in it too; the steps that make the part or lay the song out leave that to the user.
        is TutoNeed.Part -> makePart(p, partStep(need.label, step, target), target, level)
            // Lot REP-FILTRE: for a curve, in the song whatever it holds (an empty one left nothing to draw over).
            ?.let { if (TutoKind.of(step.check).laysSong) it else if (drawsOnSong(step)) inSong(it, need.label, target) else placed(it, need.label, target) }?.let { it to null }
        is TutoNeed.InSong -> inSong(p, need.label, target).takeIf { it !== p }?.let { it to null }
        // An empty Groove (a chapter opened on an empty project): the one the course had built by then, then named.
        is TutoNeed.Name -> (if (p.allScenes.getOrNull(grooveOf(p))?.isEmpty != false) courseGroove(p, step, target, level) else p)
            .let { q -> q.renameScene(grooveOf(q), need.label) }.takeIf { sceneLabelled(it, need.label) >= 0 }?.let { it to null }
        is TutoNeed.Lengths -> lengths(p, step.song)?.let { it to null }
        is TutoNeed.Scene -> namedScene(p, need.label).takeIf { it >= 0 }?.let { p.switchScene(it) to null }
        is TutoNeed.Course -> withEarlier(step, p, target, level).takeIf { it !== p }?.let { it to null }
        is TutoNeed.PerPart -> loopToPart(p, step.target.ifEmpty { "pad" }, need.label, step.check.substringAfter(':', "").ifEmpty { RISE_SHAPE })?.let { it to null }
    }

    /**
     * [p] with its part [label] in the song, wherever the course's order names it and the song lacks it, with the bars
     * given there: just before the part of the song that follows it in that order, else after the one that comes
     * before it (tour 8, seat d: a part of another name between them, the old « Montée » renamed, put the new one
     * after the Break instead of just before the Drop 2). Unchanged while the song is empty, plays that part already, plays none of the course's parts, or is full.
     */
    internal fun placed(p: Project, label: String, target: TutoTarget): Project {
        val scene = sceneLabelled(p, label).takeIf { it >= 0 } ?: return p
        if (p.song.isEmpty() || p.song.any { it.scene == scene }) return p
        val wanted = courseOrder(label, target) ?: return p
        var q = p
        while (q.song.size < SongPart.MAX_PARTS) {
            // Each part of the song, the entry of the order it stands for (the entries the song lacks stepped over).
            val rs = runs(q)
            var k = 0
            val places = rs.map { r ->
                val l = q.allScenes.getOrNull(r.scene)?.label.orEmpty()
                (k until wanted.size).firstOrNull { standsFor(q, l, wanted[it].first) }?.also { k = it + 1 } ?: -1
            }
            // Its « Fin » too, when the Intro made is the one the song ends on.
            val mine = wanted.indices.firstOrNull { it !in places && standsFor(q, label, wanted[it].first) } ?: break
            val before = rs.indices.filter { places[it] in 0 until mine }.maxByOrNull { places[it] }
            val after = rs.indices.filter { places[it] > mine }.minByOrNull { places[it] }
            val at = after?.let { rs[it].first } ?: before?.let { rs[it].last + 1 } ?: break
            q = q.copy(song = q.song.take(at) + SongPart(scene, 1, bars = wanted[mine].second) + q.song.drop(at))
        }
        return q
    }

    /** Each part of the song given the bars [spec] names for its label (the order kept); null when nothing changes. */
    internal fun lengths(p: Project, spec: String): Project? {
        val song = runs(p).zip(specFor(p, spec)).flatMap { (r, e) ->
            val bars = e?.second ?: 8
            val parts = p.song.subList(r.first, r.last + 1)
            // A part split for its crash keeps its first bar, the rest takes the others.
            if (parts.size == 2 && bars > 1) listOf(parts[0].copy(repeats = 1, bars = 1), parts[1].copy(repeats = 1, bars = bars - 1))
            else listOf(parts[0].copy(repeats = 1, bars = bars))
        }
        return p.copy(song = song).takeIf { it.song != p.song }
    }

    /**
     * The notes [step] asks for on its track, shown in dotted outline: (track, notes); null when none.
     * L29-TUTO-3, TUTOB-25: once the step is done, only the notes already written stay dotted, none left to write (the
     * Drop 2 made « d'un seul geste » still counted 3 notes to write under « Réussi »).
     */
    fun ghostNotes(step: TutoStep, p: Project, target: TutoTarget): Pair<Int, List<Note>>? {
        val g = TutoKind.of(step.check).ghosts(step, p, target) ?: return null
        if (!done(step, p, target)) return g
        val have = sceneNotes(p, p.scene, g.first).map { it.pitch to it.start }.toSet()
        return g.first to g.second.filter { (it.pitch to it.start) in have }
    }

    /**
     * « Montre-moi »: the step's target put in step by step ([TutoDemo.frames], from what the user
     * has, a cell or a note more each time, each with what it sounds: [TutoDemo.sounds]), ending on
     * [show]'s result. Null when the step has none.
     */
    fun demo(step: TutoStep, p: Project, target: TutoTarget, level: TutoLevel? = null): TutoDemo? {
        val end = show(step, p, target, level) ?: return null
        val c = step.check
        val arg = argOf(c)
        val frames = ArrayList<Project>()
        val sounds = ArrayList<TutoSound?>()
        var shownRange = false
        if (step.demo == "kick") {
            // A long kick, then the short dry one, each heard and left a moment (it ends on the drum & bass kick).
            val dnb = StudioDrums.isDnbKick(p.padVoices[0])
            val (long, short) = if (dnb) end to p else p to end
            for ((q, lane) in listOf(long to StarterWizard.Role.Kick.lane, short to StarterWizard.Role.Kick.lane)) {
                repeat(KICK_FRAMES) { k -> frames += q; sounds += if (k == 0) TutoSound(lane = lane) else null }
            }
            return TutoDemo(frames, sounds)
        }
        val own = TutoKind.of(c).frames(step, p, target, level, end) ?: return null
        frames += own.frames; sounds += own.sounds; shownRange = own.whole
        if (!shownRange && (frames.isEmpty() || frames.last().sanitized() != end)) { frames += end; sounds += null }
        // A long line (two bars of hats) goes two by two: the show stays short.
        if (frames.size > MAX_FRAMES) {
            val every = ceil(frames.size / MAX_FRAMES.toDouble()).toInt()
            val keep = frames.indices.filter { it % every == 0 || it == frames.lastIndex }
            return TutoDemo(keep.map { frames[it] }, keep.map { sounds[it] })
        }
        return TutoDemo(frames, sounds)
    }

    const val MAX_FRAMES = 24

    /** The kick's comparison: each kick shown this many frames (about 0.8 s at the panel's pace). */
    internal const val KICK_FRAMES = 4

    /** The key's two buttons, each held this many frames. */
    internal const val KEY_FRAMES = 4

    /** The cells « Je le fais » shows dotted on a pad: (pad, steps of [steps]) of a "lane:…" step. */
    fun hint(step: TutoStep, target: TutoTarget, steps: Int): Pair<Int, Set<Int>>? = TutoKind.of(step.check).dotted(step, target, steps)

    /**
     * The hits a step asks to take away, by pad, in the part shown ([p]'s current scene): the gap's
     * last two cells of the Montée (testers: « efface les coups des 2 dernières cases », but they
     * were in its 4th bar, out of sight). Empty when nothing is left to take away; null for a step
     * that takes nothing away. For the screen to mark them (and show their bar).
     */
    fun toErase(step: TutoStep, p: Project, target: TutoTarget? = null): Map<Int, Set<Int>>? = TutoKind.of(step.check).crossed(step, p, target)
}

/** Which way the tutorial's line over the piano roll sends the user to its next dotted note. */
enum class TutoWay { Later, Earlier, Higher, Lower }

/**
 * What the piano roll shows of its notes, in pixels of its whole drawing: the time from [left] to [right], the rows
 * from [top] to [bottom] (above the tutorial's panel), a sixteenth [stepPx] wide, a row [rowPx] high, the top row
 * being the note [high]. [right] not past [left], or [rowPx] zero: not measured yet.
 */
data class TutoRollView(val left: Float, val right: Float, val top: Float, val bottom: Float, val stepPx: Float, val rowPx: Float, val high: Int)

/**
 * The one rule of the tutorial's line over the piano roll: where the next dotted note is from what is in sight.
 * Lot « tuto-flèches » (control seats D a, B b, H a): the line said « plus haut ↑ » for a note that was further right
 * too, « plus bas ↓ » with the panel over the rows, « à toucher » with nothing in sight. One note is spoken of
 * ([next]); the bar first, the rows once its time is in sight; nothing when a dotted note is whole in sight.
 */
object TutoRollHint {
    fun x(n: Note, v: TutoRollView): Float = n.start / NoteClip.TICKS_PER_STEP.toFloat() * v.stepPx
    fun y(n: Note, v: TutoRollView): Float = (v.high - n.pitch) * v.rowPx

    /** [n]'s first sixteenth is whole in the time in sight. */
    fun inTime(n: Note, v: TutoRollView): Boolean = x(n, v) >= v.left - 1f && x(n, v) + v.stepPx <= v.right + 1f

    /** [n]'s row is whole in the rows in sight. */
    fun inRows(n: Note, v: TutoRollView): Boolean = y(n, v) >= v.top - 1f && y(n, v) + v.rowPx <= v.bottom + 1f

    /**
     * The dotted note of [left] the line speaks of, the one a touch on it (or « Je le fais ») brings into view and
     * lights: the nearest one, the shortest scroll that shows it whole (along the time only while no row is in sight),
     * the first in time among equals; null: none left. Control seat Da-3 (tour 6, 4cb88f55): « plus haut ↑ » for the
     * one note of the time in sight, an octave up, while the next ones were a step away in the rows in sight.
     */
    fun next(left: List<Note>, v: TutoRollView, barSteps: Int = 0): Note? {
        val rows = v.rowPx > 0f && v.bottom - v.top >= v.rowPx - 1f
        val pool = pool(left, barSteps)
        fun gap(n: Note): Float {
            val dx = if (v.right <= v.left || inTime(n, v)) 0f else if (x(n, v) < v.left) v.left - x(n, v) else x(n, v) + v.stepPx - v.right
            val dy = if (!rows || inRows(n, v)) 0f else if (y(n, v) < v.top) v.top - y(n, v) else y(n, v) + v.rowPx - v.bottom
            return dx + dy
        }
        // Lot TUTO-1, TUTOB-47 (tour 9, t9-15 a#73): among equals, the bottom note of a chord (« touche la note du bas
        // de chaque accord »), not its top one; a nearer note still wins (the arrows of tour 6 keep pointing to it).
        return pool.sortedWith(compareBy({ it.start }, { it.pitch })).minByOrNull { gap(it) }
    }

    /** Tour 7 (D6): with the bar's length known, the notes of the first bar that still has a dotted note left, bar after bar. */
    private fun pool(left: List<Note>, barSteps: Int): List<Note> {
        if (barSteps <= 0) return left
        val bar = { n: Note -> n.start / NoteClip.TICKS_PER_STEP / barSteps }
        val first = left.minOfOrNull(bar) ?: return left
        return left.filter { bar(it) == first }
    }

    /**
     * Tour 7, control « tuto2 », seat a: « Encore 6 notes », five in sight, the sixth higher, no arrow. The dotted
     * note of the bar spoken of that is in the time in sight but out of the rows in sight while [next] is whole in
     * sight, the nearest to the rows; null: none, or nothing measured.
     */
    fun aside(left: List<Note>, v: TutoRollView, barSteps: Int = 0): Note? {
        if (v.right <= v.left || v.rowPx <= 0f || v.bottom - v.top < v.rowPx - 1f) return null
        val n = next(left, v, barSteps) ?: return null
        if (!inTime(n, v) || !inRows(n, v)) return null
        return pool(left, barSteps).filter { inTime(it, v) && !inRows(it, v) }
            .minByOrNull { if (y(it, v) < v.top) v.top - y(it, v) else y(it, v) + v.rowPx - v.bottom }
    }

    /**
     * Lot L01, TUTOB-24 (tour 9, t9-20: « 3 notes in bars 1 and 2 », the third out on the right with no sign; the line
     * counts every note left, tour 9 T5): the dotted note left out of the time in sight while [next] is whole in sight
     * and none of its time is out of the rows ([aside]): the nearest later one, else the nearest earlier one; null: none.
     * Only pointed to: a touch keeps lighting the notes in sight, and goes to it once they are laid (no back and forth).
     */
    fun beyond(left: List<Note>, v: TutoRollView, barSteps: Int = 0): Note? {
        if (v.right <= v.left) return null
        val n = next(left, v, barSteps) ?: return null
        val rows = v.rowPx > 0f && v.bottom - v.top >= v.rowPx - 1f
        if (!inTime(n, v) || (rows && !inRows(n, v)) || aside(left, v, barSteps) != null) return null
        val out = left.filter { !inTime(it, v) }
        return out.filter { x(it, v) >= v.left }.minByOrNull { x(it, v) } ?: out.maxByOrNull { x(it, v) }
    }

    /** Where [beyond] is along the time: [TutoWay.Later] or [TutoWay.Earlier]; null: no such note (said on the line only). */
    fun further(left: List<Note>, v: TutoRollView, barSteps: Int = 0): TutoWay? =
        beyond(left, v, barSteps)?.let { if (x(it, v) >= v.left) TutoWay.Later else TutoWay.Earlier }

    /** Where [aside] is from the rows in sight: [TutoWay.Higher] or [TutoWay.Lower]; null: no such note. */
    fun also(left: List<Note>, v: TutoRollView, barSteps: Int = 0): TutoWay? =
        aside(left, v, barSteps)?.let { if (y(it, v) < v.top) TutoWay.Higher else TutoWay.Lower }

    /**
     * How many dotted notes the line over the roll counts: those in sight ([inTime], and [inRows] once the rows are
     * measured) while some are, even with one more out of the rows ([also], its arrow says so: tour 8, T0b, seat b in
     * ja read « あと 8 個 » over 7); all of them when none is in sight ([way] says where they are).
     */
    fun counted(left: List<Note>, v: TutoRollView, barSteps: Int = 0): Int {
        if (left.isEmpty()) return 0
        if (way(left, v, barSteps) != null) return left.size
        return left.count { inTime(it, v) && (v.rowPx <= 0f || inRows(it, v)) }.coerceAtLeast(1)
    }

    /** The way to [next] (null: a dotted note is whole in sight, or nothing is measured: « à toucher »). */
    fun way(left: List<Note>, v: TutoRollView, barSteps: Int = 0): TutoWay? {
        val n = next(left, v, barSteps) ?: return null
        if (v.right <= v.left) return null
        if (!inTime(n, v)) return if (x(n, v) < v.left) TutoWay.Earlier else TutoWay.Later
        // Not a row in sight (the tutorial's panel open over the roll): no scroll of the rows would show the note.
        if (v.rowPx <= 0f || v.bottom - v.top < v.rowPx - 1f) return null
        if (left.any { inTime(it, v) && inRows(it, v) }) return null
        return if (y(n, v) < v.top) TutoWay.Higher else TutoWay.Lower
    }

    /**
     * How far a touch on the line scrolls the roll to bring [next] into view: (pixels along the time, pixels along
     * the rows), zero along an axis where the note already is and no other is hidden ([aside]). Along the time, its bar from its first sixteenth
     * when a bar ([barSteps] sixteenths) fits the width (seat H a: the bar's last notes were cut at the edge).
     * [touched]: false when the step itself asks (« Je le fais », « Copier »): the note asked for stays in sight, no
     * other one is gone to.
     */
    fun brought(left: List<Note>, v: TutoRollView, barSteps: Int, touched: Boolean = true): Pair<Float, Float> {
        val n = next(left, v, barSteps) ?: return 0f to 0f
        val bar = barSteps * v.stepPx
        val dx = when {
            inTime(n, v) -> 0f
            bar > 0f && bar <= v.right - v.left + 1f -> (x(n, v) / bar).toInt() * bar - v.left
            else -> x(n, v) - 2 * v.stepPx - v.left
        }
        // A dotted note of the time in sight out of the rows ([aside]): all of them when they fit the rows, else as far
        // towards it as the note the line speaks of stays whole in sight, if that shows it (else the roll goes to it, below).
        val hidden = if (touched) aside(left, v, barSteps) else null
        val mid = (v.top + v.bottom) / 2
        val dy = when {
            hidden != null -> {
                val all = pool(left, barSteps).filter { inTime(it, v) }
                val top = all.minOf { y(it, v) }
                val bottom = all.maxOf { y(it, v) } + v.rowPx
                when {
                    bottom - top <= v.bottom - v.top + 1f -> (top + bottom) / 2 - mid
                    y(hidden, v) < v.top -> y(n, v) + v.rowPx - v.bottom
                    else -> y(n, v) - v.top
                }
            }
            inRows(n, v) -> 0f
            else -> y(n, v) + v.rowPx / 2 - mid
        }
        val there = v.copy(left = v.left + dx, right = v.right + dx, top = v.top + dy, bottom = v.bottom + dy)
        val move = dx to dy + whole(left, there, n)
        if (hidden == null) return move
        // Second control of « fable-repar » (seat a, V1; house bass, the high « La » an octave over the low ones, more
        // than the rows above the panel): going towards the hidden note as far as the one in sight stays there slid
        // the low notes down to the panel's edge and showed nothing new; it took a second touch. One touch shows the
        // hidden note: when it cannot come in with the note spoken of, the roll goes to it, whole at the edge nearest
        // to the others (the line then tells of the ones left behind).
        if (inRows(hidden, v.copy(top = v.top + move.second, bottom = v.bottom + move.second))) return move
        val to = if (y(hidden, v) < v.top) y(hidden, v) - v.top else y(hidden, v) + v.rowPx - v.bottom
        return 0f to to + whole(left, v.copy(top = v.top + to, bottom = v.bottom + to), hidden)
    }

    /**
     * Tour 8, T0a (house bass: its high and low « La » 13 rows apart, more than the rows above the tutorial's panel;
     * each touch went to the hidden one, low, high, low… without a note laid): the row height (pixels) at which the
     * dotted notes of the time in sight all fit the rows in sight, a row to spare, when a touch would go to one out of
     * the rows ([aside]) that cannot come in with the others. The roll folds its rows to it, then [framed]. Null: no
     * note out of the rows, they already fit (then [brought] frames them), or rows under [minRow] would be needed.
     */
    fun folded(left: List<Note>, v: TutoRollView, barSteps: Int, minRow: Float): Float? {
        aside(left, v, barSteps) ?: return null
        val all = pool(left, barSteps).filter { inTime(it, v) }
        val rows = all.maxOf { it.pitch } - all.minOf { it.pitch } + 1
        val sight = v.bottom - v.top
        if (rows * v.rowPx <= sight + 1f) return null
        return kotlin.math.floor(sight / (rows + 1)).takeIf { it >= minRow && it < v.rowPx }
    }

    /**
     * Lot P01, SONS-58 (seat: Hindi, 200 %, the dotted chords out of sight once the panel grew): the row size (pixels)
     * that fits every dotted note of the time in sight in [v]'s rows, wherever the rows are scrolled; null: they fit,
     * or no smaller row fits them.
     */
    fun refold(left: List<Note>, v: TutoRollView, barSteps: Int, minRow: Float): Float? {
        val all = pool(left, barSteps).filter { inTime(it, v) }
        if (all.isEmpty() || v.rowPx <= 0f) return null
        val rows = all.maxOf { it.pitch } - all.minOf { it.pitch } + 1
        val sight = v.bottom - v.top
        if (rows * v.rowPx <= sight + 1f) return null
        return kotlin.math.floor(sight / (rows + 1)).takeIf { it >= minRow && it < v.rowPx }
    }

    /** Lot P01, SONS-58: every dotted note of the time in sight is whole in [v]'s rows. */
    fun framedNow(left: List<Note>, v: TutoRollView, barSteps: Int): Boolean =
        pool(left, barSteps).filter { inTime(it, v) }.all { inRows(it, v) }

    /** How far to move the rows (pixels) so that the dotted notes of the time in sight are in the middle of the rows in sight, none cut. */
    fun framed(left: List<Note>, v: TutoRollView, barSteps: Int): Float {
        val all = pool(left, barSteps).filter { inTime(it, v) }
        if (all.isEmpty() || v.rowPx <= 0f) return 0f
        val dy = (all.minOf { y(it, v) } + all.maxOf { y(it, v) } + v.rowPx) / 2 - (v.top + v.bottom) / 2
        return dy + whole(left, v.copy(top = v.top + dy, bottom = v.bottom + dy))
    }

    /**
     * The note a touch on the line (or the step asking, [touched] false) lights: the one brought from out of the rows
     * ([aside]) once it is in sight, else [next]. [up] and [down]: how far the rows can still scroll (pixels).
     */
    fun lit(left: List<Note>, v: TutoRollView, barSteps: Int, touched: Boolean = true, up: Float = Float.MAX_VALUE, down: Float = Float.MAX_VALUE): Note? {
        val next = next(left, v, barSteps) ?: return null
        // The move the rows really make: at the keyboard's edge the note gone to stays out of sight, and is not lit.
        val dy = brought(left, v, barSteps, touched).second.coerceIn(-up.coerceAtLeast(0f), down.coerceAtLeast(0f))
        val there = v.copy(top = v.top + dy, bottom = v.bottom + dy)
        return (if (touched) aside(left, v, barSteps) else null)?.takeIf { inRows(it, there) } ?: next
    }

    /**
     * Tour 7 (D1, seat 1a screen 45: dotted notes half under the tutorial's panel): how far to move the rows (pixels,
     * a fraction of a row) so that no dotted note of the time in sight is cut by an edge of the rows in sight: each one
     * whole in sight or wholly out of it. [keep] (the note the line speaks of) stays whole in sight if it is.
     */
    fun whole(left: List<Note>, v: TutoRollView, keep: Note? = null): Float {
        val r = v.rowPx
        if (r <= 0f || v.bottom - v.top < r - 1f) return 0f
        fun cut(n: Note, w: TutoRollView): Boolean {
            val y = y(n, w)
            return inTime(n, w) && !inRows(n, w) && y + r > w.top + 1f && y < w.bottom - 1f
        }
        val kept = keep != null && inRows(keep, v)
        val shifts = listOf(
            0f,
            kotlin.math.ceil(v.bottom / r) * r - v.bottom, kotlin.math.floor(v.bottom / r) * r - v.bottom,
            kotlin.math.floor(v.top / r) * r - v.top, kotlin.math.ceil(v.top / r) * r - v.top,
        ).filter { v.top + it >= 0f }
        return shifts.map { d -> d to v.copy(top = v.top + d, bottom = v.bottom + d) }
            .filter { (_, w) -> !kept || inRows(keep!!, w) }
            .minWithOrNull(compareBy({ (_, w) -> left.count { cut(it, w) } }, { (_, w) -> -left.count { inTime(it, w) && inRows(it, w) } }, { (d, _) -> kotlin.math.abs(d) }))
            ?.first ?: 0f
    }
}
