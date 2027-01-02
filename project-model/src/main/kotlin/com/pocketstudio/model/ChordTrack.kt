package com.pocketstudio.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * What one line of a scene played before its chords were changed ([Scene.chordStarts]): the [chords] it was on, and its
 * [notes] (a track), its [acid] steps (the 303, up to the last one written) or its [hits] (the 808's pad); the 303 and
 * the pad loop over [length] steps. A track left out of the chords since keeps in [left] the ones it was on then
 * ([ChordTrack.withFollow]).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ChordStart(
    val chords: List<Int> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val notes: NoteClip? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val length: Int = 0,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val acid: List<AcidStep> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val locked: Set<Int> = emptySet(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val hits: Map<Int, Hit> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val left: List<Int> = emptyList(),
)

/**
 * Phase 37, « Accords du morceau »: the song's chords, one per bar of each scene ([Scene.chords]),
 * as degrees of the project's key (Logic's chord track). Changing them moves the notes of the
 * tracks that follow ([follows]: the assistant's by default, the user's own only when asked) to
 * the new chords, each bar by the steps of the scale from its old chord's root to the new one's
 * (the shape of a line, a bass's root and fifth, a chord's voicing are kept). The old chords are
 * the ones written, else the ones the notes play ([guess]). One edit of the project: one undo step.
 */
object ChordTrack {
    /** Chords a scene keeps (bars of the longest loop and more). */
    const val MAX_CHORDS = 64

    /** [chords] as a file may hold them: degrees 0..6, at most [MAX_CHORDS]; itself when already so. */
    fun clean(chords: List<Int>): List<Int> =
        if (chords.size <= MAX_CHORDS && chords.all { it in 0..6 }) chords else chords.take(MAX_CHORDS).map { Math.floorMod(it, 7) }

    /** Bars scene [scene] lasts (at least one). */
    fun bars(p: Project, scene: Int): Int {
        val s = p.allScenes.getOrNull(scene) ?: return 1
        return (s.stepsFor(p.stepsPerBar) / p.stepsPerBar).coerceAtLeast(1)
    }

    /**
     * The scenes the song plays, in order of first appearance (the scene shown when there is no song):
     * each part's own, then those only one track plays there (a Live take, [SongPart.play]) when that
     * track follows the chords.
     */
    fun songScenes(p: Project): List<Int> {
        if (p.song.isEmpty()) return listOf(p.scene)
        val own = p.song.map { it.scene }
        val played = p.song.flatMap { part -> part.play.filter { (key, s) -> plays(p, part, key, s, following = true) }.values }
        return (own + played).distinct().filter { it in p.allScenes.indices }
    }

    /**
     * Whether [part] lets notes of scene [scene] be heard on the line [key]: an instrument track, the
     * 303 or the 808's pad, with something written there ([following]: and only when it follows the
     * chords). The one-bar crashes and fills are no scene of their own: they go with their part's.
     */
    private fun plays(p: Project, part: SongPart, key: String, scene: Int, following: Boolean): Boolean {
        val s = p.allScenes.getOrNull(scene) ?: return false
        if (!part.plays(key)) return false
        return when (key) {
            SongPart.ACID -> (!following || acidFollows(p)) && s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate }
            SongPart.DRUMS -> follows808(p) && !isBarCopy(s) && s.drums.lanes.getOrNull(StudioDrums.LANE_808)?.hits?.isNotEmpty() == true
            else -> p.instrumentTracks.any { t ->
                SongPart.inst(t.id) == key && (!following || follows(p, t)) && clipOf(s, t.id)?.notes?.isNotEmpty() == true
            }
        }
    }

    /** A crash's or a fill's scene ([DrumArrangement], [fillAtEnd]): one bar of the part's own drums. */
    private fun isBarCopy(s: Scene): Boolean = s.label == DrumArrangement.CRASH_LABEL || s.label == PartIntents.FILL_LABEL

    /**
     * The bar of its scene [part]'s other tracks play while line [key] plays the first bar of the
     * scene it has there (each may have started before the part, [SongPart.from]).
     */
    private fun hostBar(part: SongPart, key: String): Int =
        (part.from.filterKeys { it !in part.play }.values.maxOrNull() ?: 0) - part.fromBars(key)

    /** True when scene [scene] has no chords written ([chordsOf] then guesses them from its notes). */
    fun isGuessed(p: Project, scene: Int): Boolean = p.allScenes.getOrNull(scene)?.chords.isNullOrEmpty()

    /** Scene [scene]'s chords, one per bar: the ones written (repeated over its bars), else [guess]ed. */
    fun chordsOf(p: Project, scene: Int): List<Int> {
        val bars = bars(p, scene)
        val written = p.allScenes.getOrNull(scene)?.chords.orEmpty()
        return if (written.isEmpty()) guess(p, scene) else List(bars) { written[it % written.size] }
    }

    /** A chord's name in the key: "La m", or "Am" in English notation. */
    fun name(p: Project, degree: Int, english: Boolean): String =
        p.harmony.chordPads(48)[Math.floorMod(degree, 7)].name(english)

    /** The roman numeral of a degree in the key ("vi"). */
    fun roman(p: Project, degree: Int): String = p.harmony.chordPads(48)[Math.floorMod(degree, 7)].roman

    /** The degrees a ready-made progression plays in the key (a diminished one replaced, [progressionDegree]). */
    fun degreesOf(p: Project, progression: Progression): List<Int> =
        progression.degrees.map { Math.floorMod(p.harmony.progressionDegree(it), 7) }

    /** Whether track [t]'s notes follow the chords: its own choice, else the assistant's tracks do. */
    fun follows(p: Project, t: InstrumentTrack): Boolean =
        t.followChords ?: (p.style != null && !TrackRoles.isRiserName(t.name))

    /** The 303's id among the [followers] (instrument tracks are 0..7). */
    const val ACID = -1

    /** The 808's pad in [Scene.chordStarts]. */
    const val PAD_808 = -2

    /** [starts] without those of tracks gone (the others: [trackIds]) or that say no chord; itself when all are good. */
    internal fun startsOf(starts: Map<Int, ChordStart>, trackIds: Set<Int>): Map<Int, ChordStart> {
        fun good(id: Int, s: ChordStart) = (id in trackIds || id in PAD_808..0) && s.chords.isNotEmpty() && clean(s.chords) === s.chords && clean(s.left) === s.left
        return if (starts.all { (id, s) -> good(id, s) }) starts else starts.filter { (id, s) -> good(id, s) }
    }

    /** Whether the 303's steps follow the chords: the project's choice, else the assistant's songs do. */
    fun acidFollows(p: Project): Boolean = p.acidFollowChords ?: (p.style != null)

    /**
     * The lines of [p] that play in a part [chords] really changes and keep their notes there: a track that does not
     * follow (the frozen ones and the risers apart), the 303 ([ACID]), the 808's pad when it says a line ([PAD_808]).
     */
    fun unmoved(p: Project, chords: Map<Int, List<Int>>): List<Int> {
        val synced = p.syncScenes()
        val changed = chords.filter { (i, wanted) ->
            i in synced.allScenes.indices && wanted.isNotEmpty() && chordsOf(synced, i).withIndex().any { (bar, c) -> Math.floorMod(wanted[bar % wanted.size], 7) != c }
        }.keys.map { synced.allScenes[it] }
        if (changed.isEmpty()) return emptyList()
        val tracks = synced.instrumentTracks.filter { t ->
            !follows(synced, t) && !TrackRoles.isRiserName(t.name) && !Freeze.isFrozen(synced, t.id) && changed.any { clipOf(it, t.id)?.notes?.isNotEmpty() == true }
        }.map { it.id }
        val acid = !acidFollows(synced) && changed.any { s -> s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate } }
        val bass = !follows808(synced) && changed.any { clip808(synced, it) != null }
        return tracks + listOfNotNull(ACID.takeIf { acid }, PAD_808.takeIf { bass })
    }

    /** The ids of the tracks that follow the chords ([ACID]: the 303). */
    fun followers(p: Project): Set<Int> =
        p.instrumentTracks.filter { follows(p, it) }.map { it.id }.toSet() + (if (acidFollows(p)) setOf(ACID) else emptySet())

    /**
     * Track [id] ([ACID]: the 303) follows the chords ([on]) or keeps its notes as written. One that
     * starts to follow where chords are already written joins them, from the chords it plays
     * ([joined]): the next change then moves it from where it really is. A track unticked remembers the chords it was
     * on, so that ticked again it takes up from there, as it was left ([back]).
     */
    fun withFollow(p: Project, id: Int, on: Boolean): Project {
        val was = if (id == ACID) acidFollows(p) else follows(p, p.track(id))
        val q = if (id == ACID) p.copy(acidFollowChords = on) else p.withTrack(p.track(id).copy(followChords = on))
        return when {
            on == was -> q
            !on -> leftOut(p, q, id)
            id == ACID || !Freeze.isFrozen(p, id) -> back(q, id) ?: joined(p, q, id)
            else -> q
        }
    }

    /** [q] with the chords instrument track [id] of [p] is on kept in each scene where it plays ([ChordStart.left]). */
    private fun leftOut(p: Project, q: Project, id: Int): Project {
        if (id == ACID) return q
        val synced = q.syncScenes()
        return synced.showing(synced.allScenes.mapIndexed { i, s ->
            val clip = clipOf(s, id)?.takeIf { it.notes.isNotEmpty() } ?: return@mapIndexed s
            val on = clean(compact(chordsOf(p, i)))
            val start = s.chordStarts[id] ?: ChordStart(on, notes = clip.copy(performance = NoteClip().performance))
            s.copy(chordStarts = s.chordStarts + (id to start.copy(left = on)))
        }, synced.scene)
    }

    /**
     * [p] with track [id], ticked again, moved from the chords it was left on to the ones written now: a harmony, a bar
     * changed by hand, an octave put there stay (S-59-2), and nothing moves when the chords are the same. One that
     * doubled its bass then ([LinkedNotes]) doubles it again. Null when a scene it plays does not say what it was on.
     */
    private fun back(p: Project, id: Int): Project? {
        if (id == ACID) return null
        val synced = p.syncScenes()
        val scenes = synced.allScenes
        fun plays(s: Scene, track: Int) = clipOf(s, track)?.notes?.isNotEmpty() == true
        fun left(i: Int, track: Int) = scenes[i].chordStarts[track]?.left.orEmpty().let { l -> if (l.isEmpty()) null else List(bars(synced, i)) { l[it % l.size] } }
        if (scenes.indices.any { plays(scenes[it], id) && left(it, id) == null }) return null
        val now = scenes.indices.map { chordsOf(synced, it) }
        // The bass it doubled when it was left out, that bass put back on the same chords; and where that bass is, or would be, now.
        val bass = synced.bassTrackIds().filter { it != id }.firstNotNullOfOrNull { b ->
            val on = scenes.indices.map { i -> if (follows(synced, synced.track(b)) || !plays(scenes[i], b)) now[i] else left(i, b) ?: return@firstNotNullOfOrNull null }
            fun at(chords: (Int) -> List<Int>) = scenes.mapIndexed { i, s -> movedFromStart(synced, s, setOf(b), on[i], chords(i)) }
            val then = synced.showing(at { left(it, id) ?: on[it] }, synced.scene)
            at { now[it] }.takeIf { LinkedNotes.followers(then, b).any { it.id == id } }?.map { clipOf(it, b) }
        }
        val sub = (DefaultNames.french(synced.track(id).name) ?: synced.track(id).name) == StarterWizard.SUB_TRACK
        return synced.showing(scenes.mapIndexed { i, s ->
            val from = left(i, id) ?: return@mapIndexed s
            val moved = if (from == now[i] || s.chords.isEmpty()) s else movedFromStart(synced, s, setOf(id), from, now[i]).let { m ->
                val own = clipOf(m, id) ?: return@let m
                val lead = bass?.get(i) ?: return@let m
                withClip(m, id, (if (sub) lead.copy(notes = StarterWizard.subNotes(lead.notes), hidden = StarterWizard.subNotes(lead.hidden)) else lead)
                    .copy(performance = own.performance).sanitized())
            }
            moved.copy(chordStarts = moved.chordStarts.mapNotNull { (track, st) ->
                if (track != id) track to st
                // Put there when it was left out, and nothing moved since: it says nothing.
                else if (from == now[i] && st.notes?.copy(performance = NoteClip().performance) == clipOf(moved, id)?.copy(performance = NoteClip().performance)) null
                else track to st.copy(left = emptyList())
            }.toMap())
        }, synced.scene)
    }

    /**
     * [after] ([before] with track [id] now following) with the track's notes on the chords written, in
     * each scene where they are off them. A Sub or a second bass that doubles a bass ([LinkedNotes]) and
     * follows the chords goes with it; asked before its bass, it goes where its bass would.
     */
    private fun joined(before: Project, after: Project, id: Int): Project {
        val synced = after.syncScenes()
        val scenes = synced.allScenes
        val lead = synced.instrumentTracks.map { it.id }.firstOrNull { b -> LinkedNotes.followers(synced, b).any { it.id == id } } ?: id
        if (onChords(before, synced, lead)) return doublingAgain(after, synced, scenes, id)
        val ids = setOf(lead, id) + LinkedNotes.followers(synced, lead).map { it.id }.filter { follows(synced, synced.track(it)) }
        val list = scenes.mapIndexed { i, s ->
            if (s.chords.isEmpty()) return@mapIndexed s
            val written = chordsOf(synced, i)
            val own = ownChords(before, synced, i, lead, written) ?: return@mapIndexed s
            moved(synced, s, ids, own, written)
        }
        if (list == scenes) return doublingAgain(after, synced, scenes, id)
        val all = relinked(synced, list, ids)
        val out = if (lead == id) all else scenes.mapIndexed { i, s -> clipOf(all[i], id)?.let { withClip(s, id, it) } ?: s }
        return doublingAgain(synced.showing(out, synced.scene), synced, out, id)
    }

    /**
     * [q] ([p] on [scenes]) with track [id] doubling its bass again: a Sub or a second bass left out of
     * a change of chords still has the bass's rhythm, each bar moved as one from the bass's; with a note
     * changed by hand, or put an octave away, it is its own line and keeps it. A bass that does not
     * follow the chords is no model: the track went to them alone.
     */
    private fun doublingAgain(q: Project, p: Project, scenes: List<Scene>, id: Int): Project {
        if (id == ACID) return q
        val sub = when (p.track(id).name.let { DefaultNames.french(it) ?: it }) {
            StarterWizard.SUB_TRACK -> true
            StarterWizard.BASS_SWITCH_TRACK -> false
            else -> return q
        }
        fun double(clip: NoteClip) = if (sub) clip.copy(notes = StarterWizard.subNotes(clip.notes), hidden = StarterWizard.subNotes(clip.hidden)) else clip
        fun sorted(clip: NoteClip?) = clip?.notes.orEmpty().sortedWith(compareBy({ it.start }, { it.pitch }))
        // By how many steps each bar of [own] is away from [bass]; null when it is not its double.
        fun shifts(bass: NoteClip, own: NoteClip, chords: List<Int>): List<Int>? {
            val pairs = sorted(double(bass)).zip(sorted(own))
            if (bass.steps != own.steps || double(bass).notes.size != own.notes.size || pairs.any { (b, o) -> b.copy(pitch = 0) != o.copy(pitch = 0) }) return null
            return pairs.groupBy { (b, _) -> b.start / barTicks(p) }.map { (at, bar) ->
                STEPS_AWAY.firstOrNull { k ->
                    // The Sub always plays in its own low octave, whatever the bass's.
                    bar.all { (b, o) -> (p.harmony.shiftDiatonic(b.pitch, k, chords[at % chords.size]) - o.pitch).let { if (sub) it % 12 == 0 else it == 0 } }
                } ?: return null
            }
        }
        val bass = p.bassTrackIds().firstOrNull { b ->
            if (b == id || !follows(p, p.track(b))) return@firstOrNull false
            val away = scenes.indices.map { i -> shifts(clipOf(scenes[i], b) ?: NoteClip(), clipOf(scenes[i], id) ?: NoteClip(), chordsOf(p, i)) ?: return@firstOrNull false }.flatten()
            // The same octave away all along was put there by hand; in some bars only, the changes of chords did it.
            away.isNotEmpty() && away.distinct().singleOrNull().let { it == null || it == 0 || it % 7 != 0 }
        } ?: return q
        val out = scenes.map { s ->
            val own = clipOf(s, id)
            clipOf(s, bass)?.takeIf { own != null }?.let { withClip(s, id, double(it).copy(performance = own!!.performance).sanitized()) } ?: s
        }
        return if (out == scenes) q else p.showing(out, p.scene)
    }

    /** How far several changes of chords in a row can leave a bar from its bass's: the nearest first. */
    private val STEPS_AWAY = (0..14).flatMap { listOf(it, -it) }.distinct()

    private fun withClip(s: Scene, id: Int, clip: NoteClip): Scene =
        if (id == 0) s.copy(synthNotes = clip) else s.copy(trackNotes = s.trackNotes + (id to clip))

    /**
     * Whether the assistant's track [id] is on the song's chords, taken over the whole song: a bar where
     * its bass leaves the root out, or voicings with a ninth, can be misread, so one scene alone may
     * look off. Measured on all its styles: a bass that follows has at most an eighth of its bars off
     * and one left behind almost a quarter or more; the other tracks that follow keep three quarters
     * of their time in the chords written, most of those left behind less. The 303 may play arpeggios
     * (the retro techno), where no bar says its root clearly: it is on the chords when it spends on their
     * roots more than half the time it spends on those of the chords it seems to play (0.56 or more when
     * it follows, 0.48 or less when left behind, but for one change between two progressions much alike),
     * and never when it holds one chord while the song changes.
     */
    private fun onChords(before: Project, p: Project, id: Int): Boolean {
        if (p.style == null) return false
        if (id == ACID) return acidOnChords(p)
        val bass = id in p.bassTrackIds()
        var off = 0.0
        var total = 0.0
        p.allScenes.forEachIndexed { i, s ->
            val clip = clipOf(s, id)?.takeIf { s.chords.isNotEmpty() && it.notes.isNotEmpty() && it.ticks > 0 } ?: return@forEachIndexed
            val written = chordsOf(p, i)
            if (bass) {
                val own = ownChords(before, p, i, id, written) ?: written
                off += written.indices.count { own[it] != written[it] }
                total += written.size
            } else {
                var played = 0.0
                for (bar in written.indices) sounding(clip, bar * barTicks(p), (bar + 1) * barTicks(p)) { _, ticks -> played += ticks }
                off += played - fit(p, clip, written)
                total += played
            }
        }
        return off <= total * (if (bass) BASS_OFF else OTHER_OFF)
    }

    private const val BASS_OFF = 0.17
    private const val OTHER_OFF = 0.27
    private const val ACID_ON = 0.52

    private fun acidOnChords(p: Project): Boolean {
        var asked = 0.0
        var said = 0.0
        val written = HashSet<Int>()
        val played = HashSet<Int>()
        p.allScenes.forEachIndexed { i, s ->
            val clip = heardClip(p, s, ACID)?.takeIf { s.chords.isNotEmpty() && it.notes.isNotEmpty() && it.ticks > 0 } ?: return@forEachIndexed
            val chords = chordsOf(p, i)
            val own = read(p, bars(p, i), listOf(Heard(clip, 1.0, isBass = true)))
            written += chords
            played += own
            asked += fitBars(p, clip, chords, root = true).sum()
            said += fitBars(p, clip, own, root = true).sum()
        }
        return asked >= said * ACID_ON && (played.size > 1 || written.size < 2)
    }

    /** The notes of track [id] in scene [s], the 303's steps read as notes. */
    private fun heardClip(p: Project, s: Scene, id: Int): NoteClip? =
        if (id == ACID) NoteClip.loopSteps(s.acid.length).let { NoteClip(steps = it, notes = NoteClip.ghostsOf(rooted(p, s.acid), it)) } else clipOf(s, id)

    /** [acid] of any scene on the root it is heard on: the project's (AIL-10; a scene not shown keeps an old one). */
    private fun rooted(p: Project, acid: AcidPattern): AcidPattern = if (acid.root == p.acid.root) acid else acid.copy(root = p.acid.root)

    private fun barTicks(p: Project): Int = p.stepsPerBar * NoteClip.TICKS_PER_STEP

    /**
     * The chords track [id] plays in scene [scene], null when it is on the [written] ones already (or
     * near enough to leave it be: turned off then on again, a track that followed must not move). A
     * bass says them itself; another track is read with those that did not follow either, by how
     * much of what it plays belongs to each chord.
     */
    private fun ownChords(before: Project, p: Project, scene: Int, id: Int, written: List<Int>): List<Int>? {
        val s = p.allScenes[scene]
        val clip = heardClip(p, s, id)
        if (clip == null || clip.notes.isEmpty() || clip.ticks <= 0) return null
        val bass = id == ACID || id in p.bassTrackIds()
        // A note held over several bars (a wash, a drone) has no chord of its own.
        if (!bass && clip.notes.any { it.length > barTicks(p) }) return null
        val alone = listOf(Heard(clip, 1.0, bass))
        val others = before.instrumentTracks.filter { it.id != id && !follows(before, it) }.map { it.id }.toSet()
        val own = read(p, bars(p, scene), if (bass) alone else heard(p, s, others + id))
        // A bass says its root in each bar: only the bars clearly on another one are off.
        if (bass) {
            val said = fitBars(p, clip, own, root = true)
            val asked = fitBars(p, clip, written, root = true)
            return own.indices.map { if (asked[it] < said[it] * 0.6 && (p.style != null || !inverted(p, clip, it, written[it]))) own[it] else written[it] }
                .takeIf { it != written }
        }
        // A melody read alone gives the chords that suit it best, not the ones it was written on: it must be further off.
        val said = id in p.padTrackIds() || others.any { it in p.bassTrackIds() || it in p.padTrackIds() }
        return own.takeIf { it != written && fit(p, clip, written) < fit(p, clip, it) * (if (said) 0.85 else 0.6) }
    }

    /**
     * Whether bar [bar] of a bass made by hand is an inversion of the chord [degree] (Do over Mi: Mi,
     * Sol): two notes of its triad or more and nothing else. One note alone says no inversion.
     */
    private fun inverted(p: Project, clip: NoteClip, bar: Int, degree: Int): Boolean {
        val heard = HashSet<Int>()
        sounding(clip, bar * barTicks(p), (bar + 1) * barTicks(p)) { n, _ -> heard += Math.floorMod(n.pitch, 12) }
        return heard.size >= 2 && chordTones(p)[degree].take(3).containsAll(heard)
    }

    /** How much of [clip] belongs to [chords] (one per bar): the time its notes spend in them. */
    private fun fit(p: Project, clip: NoteClip, chords: List<Int>): Double = fitBars(p, clip, chords, root = false).sum()

    /** [fit] bar by bar; [root]: the time spent on the chord's root only. */
    private fun fitBars(p: Project, clip: NoteClip, chords: List<Int>, root: Boolean): List<Double> {
        val barTicks = barTicks(p)
        val tones = chordTones(p)
        return chords.mapIndexed { bar, degree ->
            var sum = 0.0
            sounding(clip, bar * barTicks, (bar + 1) * barTicks) { n, ticks ->
                val pc = Math.floorMod(n.pitch, 12)
                if (if (root) pc == tones[degree][0] else pc in tones[degree]) sum += ticks
            }
            sum
        }
    }

    /**
     * Whether the bass on the pad ([StudioDrums.LANE_808]: the assistant's trap, drill, phonk…) follows
     * the chords: in the assistant's songs, as its tracks do; the pads of a song made by hand stay.
     */
    fun follows808(p: Project): Boolean = p.style != null && has808(p)

    private fun has808(p: Project): Boolean = p.padVoices[StudioDrums.LANE_808]?.kind == PadVoice.BASS_808

    /** The note the 808's pad plays at pitch 0. */
    private fun tune808(p: Project): Int =
        p.padVoices[StudioDrums.LANE_808]?.param(PadVoice.TUNE)?.let { Math.round(it) } ?: StudioDrums.tune808(p.harmony.root)

    /**
     * The bass line scene [s] plays on the 808's pad, each hit held until the next; null without one,
     * or when every hit is the same note (a drum: it says no chord).
     */
    private fun clip808(p: Project, s: Scene): NoteClip? {
        if (!has808(p)) return null
        val lane = s.drums.lanes.getOrNull(StudioDrums.LANE_808) ?: return null
        val loop = lane.loopSteps(s.drums.steps)
        val hits = lane.hits.filterKeys { it < loop }.toSortedMap().toList()
        if (hits.map { it.second.pitch }.distinct().size < 2) return null
        val tune = tune808(p)
        val t = NoteClip.TICKS_PER_STEP
        return NoteClip(steps = loop, notes = hits.mapIndexed { i, (step, h) ->
            Note(step * t, ((hits.getOrNull(i + 1)?.first ?: loop) - step) * t, (tune + h.pitch).coerceIn(0, 127), h.velocity)
        })
    }

    /** The 303 plays something in the song (the chords' sheet then offers it). */
    fun acidPlays(p: Project): Boolean = (if (p.song.isEmpty()) listOf(p.scene) else p.song.flatMap { listOf(it.scene, it.sceneFor(SongPart.ACID)) }.distinct()).any { s ->
        p.allScenes.getOrNull(s)?.acid?.let { a -> a.steps.take(a.length.coerceAtLeast(0)).any { it.gate } } == true
    }

    /** The clip of track [id] in [scene] (the scene's own; the first track's in [Scene.synthNotes]). */
    private fun clipOf(s: Scene, id: Int): NoteClip? = if (id == 0) s.synthNotes else s.trackNotes[id]

    /** The clips of scene [s] with a note to hear. */
    private fun heardClips(p: Project, s: Scene): List<NoteClip> = p.instrumentTracks.mapNotNull { t ->
        clipOf(s, t.id)?.takeIf { c -> c.ticks > 0 && c.notes.any { it.pitch >= LOWEST_HEARD } }
    }

    /** V2-210: scene [scene] holds notes [guess] can read chords from (a track's, or the 808's line), or a 303's line: nobody is told there are no notes. */
    fun hasNotes(p: Project, scene: Int): Boolean =
        p.allScenes.getOrNull(scene)?.let { s -> heardClips(p, s).isNotEmpty() || clip808(p, s) != null || s.acid.steps.take(s.acid.length).any { it.gate } } == true

    /**
     * The chords the notes of scene [scene] play, one per bar: for each bar, the chord of the key
     * whose notes sound longest there (the lowest note's pitch class counts more: the bass says the
     * root). A bar with nothing to hear keeps the chord before it (the key's I at the start). What a track is comes
     * from its notes, never from its name or sound: another sound on it leaves the chords as they are (V2-204).
     */
    fun guess(p: Project, scene: Int): List<Int> {
        val s = p.allScenes.getOrNull(scene) ?: return listOf(0)
        // Notes below any sound are a noise's (the riser), whatever its name became.
        val clips = byTheirNotes(heardClips(p, s))
        // The 808's pad is the bass when no track is one (the assistant's trap, drill, phonk…).
        val pad = if (clips.any { it.isBass }) null else clip808(p, s)
        return read(p, bars(p, scene), if (pad == null) clips else clips + Heard(pad, 1.0, isBass = true))
    }

    /** A loop the chords are read from: how much it counts, and whether it says the root. */
    private data class Heard(val clip: NoteClip, val weight: Double, val isBass: Boolean)

    /**
     * [clips] weighed as in [heard], by their notes alone: notes at once are chords (not a held pair, a drone; nor a layer
     * over the tune, [HIGH_FROM], when others play chords below it); one at a time and low, a bass, its octaves up with it
     * (a lone fall is none); else a melody.
     */
    private fun byTheirNotes(clips: List<NoteClip>): List<Heard> {
        val middles = clips.map { c -> c.notes.map { it.pitch }.sorted().let { it[it.size / 2] } }
        val chords = clips.map { c -> c.notes.groupingBy { it.start }.eachCount().let { at -> at.values.max().let { it >= 3 || it == 2 && at.size > 1 } } }
        val low = clips.indices.any { chords[it] && middles[it] < HIGH_FROM }
        return clips.mapIndexed { i, c ->
            val bass = c.notes.distinctBy { it.start }.size == c.notes.size && if (c.notes.size < 4) middles[i] < TrackRoles.BASS_BELOW
            else middles[i] < BASS_MIDDLE && c.notes.minOf { it.pitch } < TrackRoles.BASS_BELOW
            Heard(c, if (chords[i] && (!low || middles[i] < HIGH_FROM)) 2.0 else if (bass) 1.0 else 0.5, bass)
        }
    }

    /** A bass that jumps up its octave: half its notes below this one (Sol 3 dièse). */
    private const val BASS_MIDDLE = 56

    /** Below this note (Do 1), nothing is heard as a note. */
    private const val LOWEST_HEARD = 24

    /** From this note up (Do 5), notes at once are a layer over the tune, not the song's chords. */
    private const val HIGH_FROM = 72

    /** What tracks [ids] play in scene [s]. */
    private fun heard(p: Project, s: Scene, ids: Set<Int>): List<Heard> {
        // The chords and pads say the chord most, the bass its root; a melody passes through other notes.
        val pads = p.padTrackIds().toSet()
        val basses = p.bassTrackIds().toSet()
        return p.instrumentTracks.filter { it.id in ids && !TrackRoles.isRiserName(it.name) }.mapNotNull { t ->
            clipOf(s, t.id)?.takeIf { it.notes.isNotEmpty() && it.ticks > 0 }?.let { Heard(it, if (t.id in pads) 2.0 else if (t.id in basses) 1.0 else 0.5, t.id in basses) }
        }
    }

    /** The notes of each chord of the key (0..6), its root first. */
    private fun chordTones(p: Project): List<List<Int>> =
        // Each chord with its seventh: the assistant's stabs leave the root to the bass (3-5-7 voicings).
        (0..6).map { d -> p.harmony.chord(p.harmony.chordKey.degreeRoot(d, 48), size = 4).map { Math.floorMod(it, 12) } }

    /** Each note of [clip], looping, heard between ticks [from] and [to], and for how long; [pass] after each turn of the loop. */
    private inline fun sounding(clip: NoteClip, from: Int, to: Int, pass: () -> Unit = {}, note: (Note, Int) -> Unit) {
        var at = (from / clip.ticks) * clip.ticks
        while (at < to) {
            for (n in clip.notes) {
                val ticks = minOf(to, at + n.end) - maxOf(from, at + n.start)
                if (ticks > 0) note(n, ticks)
            }
            pass()
            at += clip.ticks
        }
    }

    /** The chord [clips] play in each of [bars] bars ([guess]). */
    private fun read(p: Project, bars: Int, clips: List<Heard>): List<Int> {
        val barTicks = barTicks(p)
        // The root is the bass's lowest note (any track's lowest when there is no bass).
        val anyBass = clips.any { it.isBass }
        val triads = chordTones(p)
        // Only the key's major and minor chords (a diminished one is played as its neighbour, as the progressions do).
        val candidates = (0..6).filter { p.harmony.progressionDegree(it) == it }
        val out = ArrayList<Int>(bars)
        for (bar in 0 until bars) {
            val from = bar * barTicks
            val to = from + barTicks
            val weight = DoubleArray(12)
            val bass = DoubleArray(12)
            for ((clip, w, isBass) in clips) {
                // The clip loops inside the scene: its notes at each pass that touches this bar.
                var lowest: Pair<Note, Int>? = null
                sounding(clip, from, to, pass = {
                    if (isBass || !anyBass) lowest?.let { (n, len) -> bass[Math.floorMod(n.pitch, 12)] += 2.0 * len }
                    lowest = null
                }) { n, len ->
                    weight[Math.floorMod(n.pitch, 12)] += w * len
                    if (lowest.let { it == null || n.pitch < it.first.pitch }) lowest = n to len
                }
            }
            if (weight.all { it == 0.0 }) {
                out += out.lastOrNull() ?: 0
                continue
            }
            val previous = out.lastOrNull()
            val best = candidates.maxWith(
                compareBy<Int> { d -> triads[d].sumOf { weight[it] } + 3.0 * bass[triads[d][0]] + 0.25 * weight[triads[d][0]] - 0.5 * outside(weight, triads[d]) }
                    .thenBy { d -> if (d == previous) 1 else 0 }
                    .thenBy { d -> -d },
            )
            out += best
        }
        return out
    }

    private fun outside(weight: DoubleArray, triad: List<Int>): Double = (0 until 12).filter { it !in triad }.sumOf { weight[it] }

    /** The steps of the scale (-3..3, the nearest way) from chord [from]'s root to chord [to]'s. */
    fun stepsBetween(from: Int, to: Int): Int {
        val d = Math.floorMod(to - from, 7)
        return if (d > 3) d - 7 else d
    }

    /**
     * Scene [scene] with [chords] (one per bar, repeated over its bars when shorter): written, and
     * the notes of the tracks in [followers] moved to them from the chords it had ([chordsOf]); the
     * 808 on its pad too when it is the assistant's ([follows808]).
     */
    fun withChords(p: Project, scene: Int, chords: List<Int>, followers: Set<Int> = followers(p)): Project =
        withChordsOf(p, mapOf(scene to chords), followers)

    /** [withChords] on several scenes at once (scene index to chords): one edit. */
    fun withChordsOf(p: Project, chords: Map<Int, List<Int>>, followers: Set<Int> = followers(p)): Project {
        val synced = p.syncScenes()
        val list = synced.allScenes.toMutableList()
        for ((scene, wanted) in chords) {
            if (scene !in list.indices || wanted.isEmpty()) continue
            val bars = bars(synced, scene)
            val old = chordsOf(synced, scene)
            val new = List(bars) { Math.floorMod(wanted[it % wanted.size], 7) }
            val before = list[scene]
            val s = movedFromStart(synced, before, followers, old, new)
            list[scene] = (if (follows808(synced)) moved808FromStart(synced, s, s.stepsFor(synced.stepsPerBar), old, new) else s).copy(chords = clean(compact(new)))
        }
        return withCopiesMoved(synced, synced.showing(relinked(synced, list, followers), synced.scene), chords)
    }

    /**
     * [after] ([before] on [chords]) with the 808 of the crashes and the fills on the chord their part now plays at their
     * bar. Parts that share one and now want different notes get one each (S-59-1): the first keeps the scene, each
     * other result goes in a new one, as long as there is room for a scene ([Scene.MAX]).
     */
    private fun withCopiesMoved(before: Project, after: Project, chords: Map<Int, List<Int>>): Project {
        if (!follows808(before)) return after
        var out = after
        for ((copy, parts) in barCopies(before).filterKeys { it !in chords }) {
            if (parts.none { !chords[before.song[it].scene].isNullOrEmpty() }) continue
            val moves = parts.groupBy { i ->
                val part = before.song[i]
                val old = chordsOf(before, part.scene)
                val bar = Math.floorMod(hostBar(part, SongPart.DRUMS), old.size)
                val new = chords[part.scene].orEmpty().let { if (it.isEmpty()) old[bar] else Math.floorMod(it[bar % it.size], 7) }
                moved808FromStart(before, before.allScenes[copy], before.stepsPerBar, listOf(old[bar]), listOf(new))
            }.entries.groupBy { it.key.drums }.values
            moves.forEachIndexed { n, same ->
                val moved = same.first().key
                val slot = if (n == 0) copy else out.allScenes.size
                if (slot >= Scene.MAX) return@forEachIndexed
                if (n > 0) {
                    val users = same.flatMap { it.value }.toSet()
                    out = out.copyScene(copy, slot, moved.label)
                    out = out.copy(song = out.song.mapIndexed { i, part -> if (i in users) part.copy(play = part.play + (SongPart.DRUMS to slot)) else part })
                }
                out = out.editScene(slot) { it.copy(drums = moved.drums, chordStarts = moved.chordStarts) }
            }
        }
        return out
    }

    /** The notes of the tracks [ids] of scene [s] moved from chords [old] to [new]. */
    private fun moved(p: Project, s: Scene, ids: Set<Int>, old: List<Int>, new: List<Int>): Scene {
        val sceneSteps = s.stepsFor(p.stepsPerBar)
        return s.copy(
            synthNotes = if (0 in ids) reharmonized(p, s.synthNotes, sceneSteps, old, new) else s.synthNotes,
            trackNotes = s.trackNotes.mapValues { (id, clip) -> if (id in ids) reharmonized(p, clip, sceneSteps, old, new) else clip },
            acid = if (ACID in ids) movedAcid(p, s.acid, sceneSteps, old, new) else s.acid,
        )
    }

    /** [reharmonizedAcid] from the root the 303 is heard on; the scene keeps the one it has. */
    private fun movedAcid(p: Project, acid: AcidPattern, sceneSteps: Int, old: List<Int>, new: List<Int>): AcidPattern =
        reharmonizedAcid(p, rooted(p, acid), sceneSteps, old, new).copy(root = acid.root)

    /**
     * [moved], but each line from the notes and the chords it started from ([Scene.chordStarts]) as long as they still
     * give what it plays: after any number of changes the first chords bring the first notes back, octaves, 303 jumps
     * and notes out of the scale included (C18-rythme-411, 418, 419). A line written over since starts from what it is
     * now, by the nearest way as a first change does. The scene keeps its length.
     */
    private fun movedFromStart(p: Project, s: Scene, ids: Set<Int>, old: List<Int>, new: List<Int>): Scene {
        if (old == new) return moved(p, s, ids, old, new)
        val steps = s.stepsFor(p.stepsPerBar)
        val starts = s.chordStarts.toMutableMap()
        var out = s
        for (id in ids.filter { it != ACID }) {
            val now = clipOf(s, id) ?: continue
            val clip = fromStart(id, now, starts, old, new,
                read = { st -> st.notes?.sanitized()?.copy(performance = now.performance) },
                same = { a -> a == now || (a.steps < now.steps && writtenOut(a, now.steps)?.sanitized() == now) },
                move = { c, a, b -> reharmonized(p, c, steps, a, b) },
                write = { c, chords -> ChordStart(chords, notes = c.copy(performance = NoteClip().performance)) })
            out = withClip(out, id, clip)
        }
        if (ACID in ids) out = out.copy(acid = fromStart(ACID, s.acid, starts, old, new,
            read = { st -> s.acid.copy(length = st.length, steps = st.acid, locked = st.locked).sanitized() },
            same = { a -> a == s.acid || (a.length < s.acid.length && writtenOut(a, s.acid.length) == s.acid) },
            move = { c, a, b -> movedAcid(p, c, steps, a, b) },
            write = { c, chords -> ChordStart(chords, length = c.length, acid = c.steps.dropLastWhile { it == AcidStep() }, locked = c.locked) }))
        // A short loop is back where it had been written out over the scene, and nothing else is as long: it stays written out.
        if (out.stepsFor(p.stepsPerBar) < steps) for (id in ids) {
            if (id == ACID) {
                if (out.acid.length < s.acid.length) out = out.copy(acid = writtenOut(out.acid, s.acid.length))
            } else {
                val (clip, now) = (clipOf(out, id) ?: continue) to (clipOf(s, id) ?: continue)
                if (clip.steps < now.steps) writtenOut(clip, now.steps)?.let { out = withClip(out, id, it.sanitized()) }
            }
        }
        return out.copy(chordStarts = starts)
    }

    /** The 808's hits of scene [s] ([reharmonized808]) from where they started, as [movedFromStart]. */
    private fun moved808FromStart(p: Project, s: Scene, sceneSteps: Int, old: List<Int>, new: List<Int>): Scene {
        val index = StudioDrums.LANE_808
        val lane = s.drums.lanes.getOrNull(index) ?: return s
        if (old == new) return s
        val loop = lane.loopSteps(s.drums.steps)
        // Its hits written out over the loop it has now, as it is heard; the ones past it as they are.
        fun heard(d: DrumPattern): DrumPattern {
            val l = d.lanes[index]
            val own = l.loopSteps(d.steps)
            if (own >= loop) return d
            return d.withLane808(l.copy(hits = (0 until loop).mapNotNull { st -> l.hits[st % own]?.let { st to it } }.toMap() + l.hits.filterKeys { it >= loop })).withLaneLength(index, loop)
        }
        val starts = s.chordStarts.toMutableMap()
        val drums = fromStart(PAD_808, s.drums, starts, old, new,
            read = { st -> st.hits.takeIf { st.length > 0 }?.let { s.drums.withLane808(lane.copy(hits = it)).withLaneLength(index, st.length).sanitized() } },
            same = { d -> heard(d).lanes[index].let { it.hits == lane.hits && it.loopSteps(d.steps) == loop } },
            move = { d, a, b -> reharmonized808(p, d, sceneSteps, a, b) },
            write = { d, chords -> d.lanes[index].let { ChordStart(chords, length = it.loopSteps(d.steps), hits = it.hits) } })
        return s.copy(drums = heard(drums), chordStarts = starts)
    }

    /**
     * What line [id] plays on chords [new] ([now] on [old]): moved from its start in [starts] when that one, moved to
     * [old], is still the [same] as [now], else from [now]. [starts] keeps where it started, and nothing once it is back.
     */
    private inline fun <T : Any> fromStart(
        id: Int, now: T, starts: MutableMap<Int, ChordStart>, old: List<Int>, new: List<Int>,
        read: (ChordStart) -> T?, same: (T) -> Boolean, move: (T, List<Int>, List<Int>) -> T, write: (T, List<Int>) -> ChordStart,
    ): T {
        val kept = starts[id]?.let { st ->
            val first = read(st) ?: return@let null
            val chords = List(maxOf(old.size, st.chords.size)) { st.chords[it % st.chords.size] }
            (first to chords).takeIf { same(move(first, chords, old)) }
        }
        val (first, chords) = kept ?: (now to old)
        val out = move(first, chords, new)
        if (new.indices.all { chords[it % chords.size] == new[it] } || (kept == null && out == now)) starts -= id
        else if (kept == null) starts[id] = write(now, clean(compact(old)))
        return out
    }

    /** The crashes and fills the song plays: their scene, and the parts of the song that play it. */
    private fun barCopies(p: Project): Map<Int, List<Int>> = p.song.indices.groupBy { i ->
        p.song[i].play[SongPart.DRUMS]?.takeIf { p.allScenes.getOrNull(it)?.let(::isBarCopy) == true } ?: -1
    }.filterKeys { it >= 0 }

    /**
     * [scenes] ([before]'s, moved to new chords) with the Sub and the second bass that doubled a bass
     * in [before] ([LinkedNotes]) written again from it: moved on its own, a Sub went under Do1 or
     * onto its bass, and no longer followed it. Only tracks of [moved]; the others keep their notes.
     */
    private fun relinked(before: Project, scenes: List<Scene>, moved: Set<Int>): List<Scene> {
        var out = scenes
        for (bass in moved.filter { it != ACID }) {
            for (f in LinkedNotes.followers(before, bass).filter { it.id in moved }) {
                out = out.mapIndexed { i, s ->
                    val now = clipOf(s, bass)
                    val own = clipOf(s, f.id)
                    if (now == null || own == null || now == clipOf(before.allScenes[i], bass)) return@mapIndexed s
                    val notes = if (f.sub) now.copy(notes = StarterWizard.subNotes(now.notes), hidden = StarterWizard.subNotes(now.hidden)) else now
                    val clip = notes.copy(performance = own.performance).sanitized()
                    withClip(s, f.id, clip)
                }
            }
        }
        return out
    }

    /** The whole song (every scene it plays) on [progression], one chord a bar, in the key. */
    fun withProgression(p: Project, progression: Progression, followers: Set<Int> = followers(p)): Project =
        withChordsOf(p, progressionChords(p, degreesOf(p, progression)), followers)

    /**
     * The chords each song scene takes from a progression [degrees] (one per bar): a scene as long as
     * it starts it over; scenes shorter than it go on through it in the song's order (DIALOG-71: two
     * 1-bar parts on Do Sol La m Fa get Do then Sol, not Do twice), again from the start after a
     * scene that holds it whole. A scene only one track plays ([SongPart.play]) is heard together
     * with its part's: it takes the same chords at the same moment.
     */
    fun progressionChords(p: Project, degrees: List<Int>): Map<Int, List<Int>> {
        if (degrees.isEmpty()) return emptyMap()
        val n = degrees.size
        var at = 0
        val out = LinkedHashMap<Int, List<Int>>()
        val starts = HashMap<Int, Int>()
        for (scene in if (p.song.isEmpty()) listOf(p.scene) else p.song.map { it.scene }.distinct().filter { it in p.allScenes.indices }) {
            val bars = bars(p, scene).coerceAtLeast(1)
            starts[scene] = if (bars >= n) 0 else at
            if (bars >= n) {
                out[scene] = degrees
                at = 0
            } else {
                out[scene] = List(bars) { degrees[(at + it) % n] }
                at = (at + bars) % n
            }
        }
        for (part in p.song) for ((key, scene) in part.play) {
            if (scene in out || !plays(p, part, key, scene, following = false)) continue
            val from = (starts[part.scene] ?: 0) + hostBar(part, key)
            val bars = bars(p, scene)
            out[scene] = List(bars) { degrees[Math.floorMod(from + it, n)] }
        }
        return out
    }

    /** The chords as written: the shortest cycle that repeats into them (I V vi IV, not twice over). */
    private fun compact(chords: List<Int>): List<Int> {
        for (n in 1..chords.size) {
            if (chords.size % n == 0 && chords.indices.all { chords[it] == chords[it % n] }) return chords.take(n)
        }
        return chords
    }

    /**
     * [clip] (played over [sceneSteps]) moved from chords [old] to [new] (one per bar): each note by
     * the scale steps from its bar's old chord to its new one. A clip shorter than the scene that
     * would need different moves on each of its passes is first written out over the scene (a
     * 1-bar loop under 4 chords becomes 4 bars), when the scene fits in a clip.
     */
    fun reharmonized(p: Project, clip: NoteClip, sceneSteps: Int, old: List<Int>, new: List<Int>): NoteClip {
        if (clip.notes.isEmpty() || clip.ticks <= 0 || old.isEmpty() || new.isEmpty()) return clip
        val barTicks = barTicks(p)
        val sceneTicks = sceneSteps * NoteClip.TICKS_PER_STEP
        fun stepsAt(tick: Int): Int {
            val bar = (tick / barTicks).coerceAtLeast(0)
            return stepsBetween(old[bar % old.size], new[bar % new.size])
        }
        val passes = ((sceneTicks + clip.ticks - 1) / clip.ticks).coerceAtLeast(1)
        val uniform = passes == 1 || clip.notes.all { n -> (1 until passes).all { r -> stepsAt(r * clip.ticks + n.start) == stepsAt(n.start) } }
        val base = if (uniform) clip else writtenOut(clip, sceneSteps) ?: clip
        val h = p.harmony
        fun move(n: Note): Note {
            val bar = (n.start / barTicks).coerceAtLeast(0)
            val from = old[bar % old.size]
            val steps = stepsAt(n.start)
            return if (steps == 0) n else n.copy(pitch = h.shiftDiatonic(n.pitch, steps, from).coerceIn(0, 127))
        }
        // Hidden notes move too, so they come back in the new chords when the loop grows again.
        return base.copy(notes = base.notes.map(::move), hidden = base.hidden.map(::move)).sanitized()
    }

    /** Loop [clip] written out over [sceneSteps], or null when every copy does not fit (the notes past MAX_NOTES would be lost). */
    private fun writtenOut(clip: NoteClip, sceneSteps: Int): NoteClip? {
        if (clip.ticks <= 0) return null
        val sceneTicks = sceneSteps * NoteClip.TICKS_PER_STEP
        val passes = ((sceneTicks + clip.ticks - 1) / clip.ticks).coerceAtLeast(1)
        val fits = NoteClip.loopSteps(sceneSteps) == sceneSteps && clip.ticks * passes <= NoteClip.MAX_STEPS * NoteClip.TICKS_PER_STEP &&
            clip.notes.size * passes + clip.hidden.count { it.start >= sceneTicks } <= NoteClip.MAX_NOTES
        if (!fits) return null
        return clip.copy(
            steps = sceneSteps,
            notes = (0 until passes).flatMap { r -> clip.notes.map { it.movedTo(it.start + r * clip.ticks, clip.ticks, sceneTicks) } }
                .filter { it.start < sceneTicks },
            // The notes hidden past the old end inside the new one would come back over the written-out
            // copies (and in the old key): only those past the new end stay hidden.
            hidden = clip.hidden.filter { it.start >= sceneTicks },
        )
    }

    /** The 303's line [acid] written out over [sceneSteps] (at most its 8 bars). */
    internal fun writtenOut(acid: AcidPattern, sceneSteps: Int): AcidPattern {
        val length = acid.length.coerceIn(1, AcidPattern.MAX_STEPS)
        return acid.copy(
            length = sceneSteps,
            steps = List(AcidPattern.MAX_STEPS) { i -> if (i < sceneSteps) acid.steps[i % length] else AcidStep() },
            locked = (0 until sceneSteps).filter { (it % length) in acid.locked }.toSet(),
        )
    }

    /**
     * The 808's hits in [drums] (played over [sceneSteps]) moved from chords [old] to [new] (one per
     * bar) as [reharmonized] moves a bass's notes: strength, slide, roll and timing stay, the pitch
     * is kept in the pad's two octaves each way. A loop shorter than the scene that would need
     * different moves on each of its passes is first written out over the scene.
     */
    private fun reharmonized808(p: Project, drums: DrumPattern, sceneSteps: Int, old: List<Int>, new: List<Int>): DrumPattern {
        val index = StudioDrums.LANE_808
        val lane = drums.lanes.getOrNull(index) ?: return drums
        val loop = lane.loopSteps(drums.steps)
        val heard = lane.hits.filterKeys { it < loop }
        if (heard.isEmpty() || old.isEmpty() || new.isEmpty()) return drums
        val spb = p.stepsPerBar.coerceAtLeast(1)
        fun stepsAt(step: Int): Int = (step / spb).let { stepsBetween(old[it % old.size], new[it % new.size]) }
        val passes = ((sceneSteps + loop - 1) / loop).coerceAtLeast(1)
        val uniform = heard.keys.all { st -> (1 until passes).all { r -> r * loop + st >= sceneSteps || stepsAt(r * loop + st) == stepsAt(st) } }
        var base = drums
        if (!uniform && sceneSteps <= DrumPattern.MAX_STEPS) {
            val written = (0 until sceneSteps).mapNotNull { st -> heard[st % loop]?.let { st to it } }.toMap() + lane.hits.filterKeys { it >= sceneSteps }
            // The whole beat grows with it, so its bars show; on its own when that would play hits hidden past the beat's end.
            val hidden = drums.lanes.withIndex().any { (i, l) -> i != index && l.hits.keys.any { it in drums.steps until sceneSteps } }
            if (sceneSteps > drums.steps && !hidden) base = base.withLane808(lane.copy(hits = heard)).withSteps(sceneSteps)
            base = base.withLane808(lane.copy(hits = written)).withLaneLength(index, sceneSteps)
        }
        val tune = tune808(p)
        return base.withLane808(base.lanes[index].let { l ->
            l.copy(hits = l.hits.mapValues { (st, hit) ->
                val steps = stepsAt(st)
                if (steps == 0) return@mapValues hit
                var pitch = p.harmony.shiftDiatonic(tune + hit.pitch, steps, old[(st / spb) % old.size]) - tune
                while (pitch > Hit.MAX_PITCH) pitch -= 12
                while (pitch < -Hit.MAX_PITCH) pitch += 12
                hit.copy(pitch = pitch)
            })
        })
    }

    private fun DrumPattern.withLane808(lane: DrumLane): DrumPattern =
        copy(lanes = lanes.toMutableList().also { it[StudioDrums.LANE_808] = lane })
}

/**
 * The 303's line [acid] (played over [sceneSteps]) moved from chords [old] to [new] (one per bar),
 * as [ChordTrack.reharmonized] moves notes: each step by the scale steps from its bar's old chord to
 * its new one, so the line keeps its shape (its octave jumps, the gaps of its riff); its accents,
 * slides, gates and locks stay where they are (the acid character). A line shorter than the scene
 * that would need different moves on each of its passes is first written out over the scene
 * (when the scene fits in the 303's 8 bars). The root stays: it is the 303's for every scene.
 */
fun ChordTrack.reharmonizedAcid(p: Project, acid: AcidPattern, sceneSteps: Int, old: List<Int>, new: List<Int>): AcidPattern {
    val length = acid.length.coerceIn(1, AcidPattern.MAX_STEPS)
    if (old.isEmpty() || new.isEmpty() || acid.steps.take(length).none { it.gate }) return acid
    val bar = p.stepsPerBar.coerceAtLeast(1)
    fun movesAt(step: Int): Int {
        val b = (step / bar).coerceAtLeast(0)
        return stepsBetween(old[b % old.size], new[b % new.size])
    }
    val passes = ((sceneSteps + length - 1) / length).coerceAtLeast(1)
    val uniform = passes == 1 || (0 until length).all { i -> (1 until passes).all { r -> movesAt(r * length + i) == movesAt(i) } }
    val canWriteOut = sceneSteps in 1..AcidPattern.MAX_STEPS
    val base = if (uniform || !canWriteOut) acid else writtenOut(acid, sceneSteps)
    val h = p.harmony
    val steps = base.steps.mapIndexed { i, st ->
        // The steps hidden past the end move too, so they come back in the new chords when the line grows again.
        val moves = movesAt(i)
        if (moves == 0) return@mapIndexed st
        val b = (i / bar).coerceAtLeast(0)
        val pitch = base.root + st.note + 12 * st.octave
        // Kept inside the 303's range (an octave under the root to three above), by whole octaves.
        var rel = h.shiftDiatonic(pitch, moves, old[b % old.size]) - base.root
        while (rel > 36) rel -= 12
        while (rel < -12) rel += 12
        val octave = Math.floorDiv(rel, 12).coerceIn(-1, 2)
        st.copy(note = (rel - 12 * octave).coerceIn(0, 12), octave = octave)
    }
    return base.copy(steps = steps).sanitized()
}

/**
 * [pitch] moved [steps] notes along the key's seven-note scale ([Harmony.chordKey]): Mi → Sol is
 * 2 steps up in Do majeur. A note outside the scale moves by as many semitones as the root of the
 * chord [fromDegree] does (a passing note keeps its distance to the chord).
 */
fun Harmony.shiftDiatonic(pitch: Int, steps: Int, fromDegree: Int = 0): Int {
    if (steps == 0) return pitch
    val key = chordKey
    val ints = key.scale.intervals
    val rel = pitch - root
    val pc = Math.floorMod(rel, 12)
    val idx = ints.indexOf(pc)
    if (idx < 0) return pitch + (key.degreeRoot(fromDegree + steps, 0) - key.degreeRoot(fromDegree, 0))
    val octave = Math.floorDiv(rel, 12)
    val target = idx + steps
    return root + 12 * (octave + Math.floorDiv(target, ints.size)) + ints[Math.floorMod(target, ints.size)]
}
