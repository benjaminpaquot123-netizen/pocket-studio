package com.pocketstudio.model.guide

import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.TrackRoles
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track

/**
 * G5 (docs/PLAN-GUIDE.md §5, « Fusion des anciennes surfaces »): how a song starts in the Guide.
 * « Ton morceau est prêt » becomes the first card of a song the assistant just made ([SONG]); the
 * Missions « Mon premier morceau » become the first cards of a first song ([FIRST]); the old
 * « Prochaine étape » of a song made by hand becomes its first cards (detectors [beat], [bassline],
 * [tune]). The cards are in `guides/common.json` ([GuideLibrary.COMMON]).
 */
object GuideStart {
    /** A song the assistant (or a style in one touch) just made. */
    const val SONG = "song"

    /** « Mon premier morceau »: the old Missions, as cards. */
    const val FIRST = "first"

    /** What [signature] reads: the sounds, the notes, the parts and curves. */
    const val SOUND = "sound"
    const val NOTES = "notes"
    const val ARRANGE = "arrange"

    /** The first track's own sound: [signature] of [SOUND] reads the added tracks alone, and songs begun before hold that one. */
    private const val FIRST_SOUND = "sound.first"

    /**
     * [p] starting in the Guide as [mode] ([SONG] or [FIRST]), with its song guide [pages] when the
     * assistant wrote one: what its sounds, notes and parts are now, so that « Change un son » is done
     * once they change. A song already on [FIRST] stays on it (and keeps its marks).
     */
    fun begin(p: Project, mode: String, pages: List<GuidePageText> = p.guide.songGuide): Project {
        val g = p.guide
        if (g.start == FIRST && mode == FIRST) return if (pages == g.songGuide) p else p.copy(guide = g.copy(songGuide = pages).sanitized())
        val marks = mapOf(SOUND to signature(p, SOUND), NOTES to signature(p, NOTES), ARRANGE to signature(p, ARRANGE), FIRST_SOUND to signature(p, FIRST_SOUND))
        return p.copy(guide = g.copy(start = mode, startMarks = marks, songGuide = pages).sanitized())
    }

    /** What [p] looks like for [what] ([SOUND], [NOTES], [ARRANGE]): the Missions' own signatures. */
    fun signature(p: Project, what: String): Int = when (what) {
        SOUND -> listOf(
            p.tracks.map(::soundOf),
            p.acid.sound, p.kitVersion, p.drums.lanes.map { it.sample },
        ).hashCode()
        FIRST_SOUND -> soundOf(p.track(0)).hashCode()
        // Every part's notes (not the part shown on top of them: following the song changes it, G5 review).
        NOTES -> p.allScenes.sumOf { s -> s.synthNotes.notes.size + s.trackNotes.values.sumOf { it.notes.size } }
        ARRANGE -> listOf(p.song, p.automation.size).hashCode()
        else -> 0
    }

    private fun soundOf(t: InstrumentTrack) = listOf(t.synth, t.plaits, t.engine, t.instrument, t.multi, t.sampled, t.layers)

    /**
     * [what] changed since the song started ([GuideState.startMarks]); false when it was never marked.
     * The first track's sound counts as a sound, but not its deletion (a blank track left hidden).
     */
    fun changed(p: Project, what: String): Boolean =
        moved(p, what) || (what == SOUND && !p.firstTrackDeleted && moved(p, FIRST_SOUND))

    private fun moved(p: Project, mark: String): Boolean = p.guide.startMarks[mark]?.let { it != signature(p, mark) } ?: false

    /**
     * The cards a user mid-mission had reached (the app's old « missions » settings: [step] the
     * Mission's index, [skipped] those passed over), on [p] that becomes a first song: the steps
     * before [step] decided (or skipped), the others to do. Mission order: Style, Listen, Sound,
     * Melody, Arrange, Share.
     */
    fun fromMissions(p: Project, step: Int, skipped: Set<Int>, at: Long): Project {
        var q = begin(p, FIRST)
        var g = q.guide
        MISSION_CARDS.forEachIndexed { i, card ->
            if (i < step) g = g.withStatus(card, if (i in skipped) GuideStatus.SKIPPED else GuideStatus.DONE, at)
        }
        q = q.copy(guide = g)
        return q
    }

    /**
     * The song's start waits in the Guide: « Ton morceau est prêt » not decided yet (or, a first song
     * with no style, « Choisis un style »): the app opens the Guide's panel on it by itself.
     */
    fun welcomes(p: Project): Boolean = welcomeCard(p) != null

    /** The card [welcomes] opens the Guide on, while it is still to decide (null: none). */
    fun welcomeCard(p: Project): String? {
        val g = p.guide
        if (g.start.isEmpty()) return null
        val card = if (p.style != null) READY else if (g.start == FIRST) "start.style" else return null
        return card.takeIf { g.statusOf(it) == GuideStatus.TODO && !g.refused(it) }
    }

    /**
     * « Mon premier morceau » still under way on [p], its cards as the analysis reads them ([settled]: a
     * card is decided, skipped or done elsewhere): « Reprendre » on the launch screen until they all are.
     */
    fun firstSongUnderWay(p: Project, settled: (String) -> Boolean): Boolean =
        p.guide.start == FIRST && MISSION_CARDS.any { !settled(it) }

    /** « Ton morceau est prêt »: the first card of a song just made. */
    const val READY = "start.ready"

    /** The card each Mission became, in their order. */
    val MISSION_CARDS = listOf("start.style", "start.ready", "start.sound", "start.melody", "start.arrange", "share.ready")

    // --- the first steps of a song made by hand (the old « Prochaine étape ») -----------------------

    /** Notes below this pitch (C3) make a track a bass line. */
    private const val BASS_BELOW = 48

    /** A rhythm plays: drum hits in some scene, or the drums of a song put in the project ([songDrums]). */
    fun beat(p: Project): Boolean = p.allScenes.any { s -> s.drums.lanes.any { lane -> lane.hits.keys.any { it < s.drums.steps } } } || songDrums(p)

    /** The drums among a separated song's stems. */
    private const val DRUMS_STEM = 0

    /**
     * C18T-08 (V1-067: « Pose un rythme » asked of a finished remix): the remixed song's own drums are heard (its
     * drum stem on, or a passage of it in the Live grid), or an audio track holds a separated song's drums; not when their strip of the mixer is muted.
     */
    private fun songDrums(p: Project): Boolean {
        fun muted(strip: Int) = p.mixer.channels.getOrNull(strip)?.mute == true
        val stem = p.remix.stems.getOrNull(DRUMS_STEM)
        val heard = !muted(LiveSlots.REMIX_CHANNEL) && stem != null && !stem.mute && stem.volume > 0f && (stem.solo || p.remix.stems.none { it.solo })
        if (heard && p.remix.setId != null && stem?.clips?.isEmpty() != true) return true
        if (heard && p.remix.cells.any { it.stem == DRUMS_STEM || it.stem == RemixCell.WHOLE }) return true
        return p.audioTracks.any { t -> !muted(AudioTrack.mixerChannel(t.id)) && t.clip?.let { c -> listOf(t.name, c.name).any { "${DefaultNames.french(it) ?: it} ".startsWith("Batterie ") } } == true }
    }

    private fun noted(p: Project): List<Pair<String, List<Int>>> {
        val scenes = p.allScenes
        return p.instrumentTracks.map { t ->
            val notes = scenes.flatMap { s -> (if (t.id == 0) s.synthNotes else s.trackNotes[t.id])?.notes.orEmpty() }
            t.name to notes.map { it.pitch }
        }.filter { it.second.isNotEmpty() }
    }

    private fun isBass(name: String, pitches: List<Int>): Boolean {
        // A default name in any language reads as its French ("Bas" → "Basse").
        val lower = (DefaultNames.french(name) ?: name).lowercase()
        // C18T-N9, AIL-36: a « Basson » holds « bass », and plays low, but is no bass.
        if ("bass" in TrackRoles.withoutBassoon(lower) || "808" in lower) return true
        if (TrackRoles.isBassoonName(lower)) return false
        val sorted = pitches.sorted()
        return sorted[sorted.size / 2] < BASS_BELOW
    }

    /** A bass line: the acid line, or a low (or bass-named) instrument track with notes. */
    fun bassline(p: Project): Boolean =
        p.allScenes.any { s -> s.acid.steps.take(s.acid.length).any { it.gate } } || noted(p).any { (n, pitches) -> isBass(n, pitches) }

    /** A tune: a higher instrument track with notes, or a recording. */
    fun tune(p: Project): Boolean = noted(p).any { (n, pitches) -> !isBass(n, pitches) } || p.audioTracks.any { it.clip != null }

    /** Two parts with something in them. */
    fun parts(p: Project): Int = p.allScenes.count { !it.isEmpty }
}
