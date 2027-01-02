package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-69 (C18-rythme-428): a fade goes to the end of its part, wherever the part is in the song. */
class C18t69FadeModelTest {
    private val master = AutoTarget.masterVolume()

    private fun song(parts: Int): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized()
        return p.copy(song = List(parts) { SongPart(0, bars = 100) }).sanitized()
    }

    private fun Project.level(bar: Int): Float? {
        val l = automation.firstOrNull { it.target == master } ?: return null
        return l.songValueAtStep(bar * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)
    }

    @Test
    fun control_theLastPartOfATwoHundredBarSongFades() {
        val p = song(2).fadeOut(1)
        assertEquals(200, p.songBars)
        assertEquals(PartIntents.FADE_FLOOR, p.level(199)!!, 0.01f)
    }

    @Test
    fun aPartStartingPastBar256Fades() {
        val p = song(4)
        assertEquals("no curve yet", 0, p.automation.size)
        assertNotNull("« Fondu de sortie » made a curve", p.fadeOut(3).level(399))
    }

    @Test
    fun aFadeAcrossBar256GoesToTheEndOfItsPart() {
        val p = song(3).fadeOut(2)
        assertEquals(300, p.songBars)
        assertEquals("the last bar is faded, not back at full level", PartIntents.FADE_FLOOR, p.level(299)!!, 0.01f)
    }

    @Test
    fun theEndingOfALongSongFades() {
        val p = song(4).withEnding()
        assertEquals("the ending is there", 5, p.song.size)
        assertNotNull("« Fin » made its fade", p.level(p.songBars - 1))
    }
}

/** C18T-69 (C18-rythme-197): an ending with no curve left is refused, never added without its fade. */
class C18t69EndingCurvesTest {
    private fun song(): Project = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().copy(song = listOf(SongPart(0, 4), SongPart(0, 4)))

    /** [n] song curves, none on the whole mix's volume. */
    private fun withCurves(n: Int): Project {
        val targets = (0 until 8).flatMap { ch -> listOf(AutoTarget(AutoTarget.SEND, ch, 0), AutoTarget(AutoTarget.SEND, ch, 1)) }
        return song().copy(automation = targets.take(n).map { AutomationLane(it, mode = AutomationLane.SONG).withSongPoint(0, 0.2f) }).sanitized()
    }

    private fun endsFadedOrUntouched(p: Project) {
        val q = p.withEnding()
        if (q.song.size == p.song.size) return
        val lane = q.automation.firstOrNull { it.target == AutoTarget.masterVolume() }
        assertTrue("an ending of ${q.songBars - p.songBars} bars added, without its fade", lane != null)
        assertEquals(PartIntents.FADE_FLOOR, lane!!.songCurve(q.songBars * lane.pointsPerBar(q.beatsPerBar)).last(), 0.01f)
    }

    @Test
    fun control_anEndingWithACurveLeftFades() {
        val p = withCurves(15)
        assertEquals(15, p.automation.size)
        assertEquals(p.song.size + 1, p.withEnding().song.size)
        endsFadedOrUntouched(p)
    }

    @Test
    fun anEndingWithSixteenCurvesFadesOrIsRefused() {
        val p = withCurves(16)
        assertEquals(AutomationLane.MAX_LANES, p.automation.size)
        endsFadedOrUntouched(p)
    }
}

/** C18T-69 (C18-rythme-357 and 359): the 808 and the rumble play on pads, the part sheet knows them. */
class C18t69LowEndTest {
    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        val parts = StarterWizard.defaultParts(style).associateWith { part -> StarterWizard.soundsFor(part, style).first() }
        return StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    private fun Project.hits(part: Int, lane: Int) = partView(song[part]).drums.lanes[lane].hits.size
    private fun Project.trackNotes(part: Int, id: Int) = partView(song[part]).track(id).notes.notes.size

    /** Styles whose fullest part with an 808 loses it at level 2, « + basse ». */
    @Test
    fun energyTwoBringsThe808BackIn808Songs() {
        val silent = listOf("trap", "drill", "phonk", "jersey_club", "reggaeton").mapNotNull { id ->
            if (StarterWizard.style(id) == null) return@mapNotNull null
            val p = song(id)
            if (p.padVoices[StudioDrums.LANE_808]?.kind != PadVoice.BASS_808) return@mapNotNull null
            val i = p.song.indices.maxByOrNull { p.hits(it, StudioDrums.LANE_808) }!!
            assertTrue("$id: the 808 plays before", p.hits(i, StudioDrums.LANE_808) > 0)
            id.takeIf { p.withPartEnergy(i, 2).hits(i, StudioDrums.LANE_808) == 0 }
        }
        assertEquals("808 silent at « 2 · + basse »", emptyList<String>(), silent)
    }

    @Test
    fun control_energyTwoKeepsTheBassTrack() {
        val p = song("house")
        val bass = p.bassTrackIds().first()
        val i = p.song.indices.maxByOrNull { p.trackNotes(it, bass) }!!
        assertTrue(p.trackNotes(i, bass) > 0)
        assertTrue("the bass plays at 2", p.withPartEnergy(i, 2).trackNotes(i, bass) > 0)
        assertEquals("and not at 1", 0, p.withPartEnergy(i, 1).trackNotes(i, bass))
    }

    private fun rumbleLane(p: Project) = p.padVoices.entries.first { it.value.kind == PadVoice.RUMBLE }.key

    @Test
    fun aBreakAddedInTechnoHasNoRumble() {
        val p = song("techno")
        val lane = rumbleLane(p)
        val i = p.song.indices.maxByOrNull { p.hits(it, lane) }!!
        assertTrue(p.hits(i, lane) > 0)
        val q = p.breakAfter(i)
        assertEquals("one part more", p.song.size + 1, q.song.size)
        assertEquals("kick", 0, q.hits(i + 1, 0))
        assertEquals("hits of the rumble in the new break", 0, q.hits(i + 1, lane))
    }

    @Test
    fun control_theBreakTheAssistantWritesInTechnoHasNoRumble() {
        val p = song("techno")
        val i = p.song.indices.first { p.sceneLabel(p.song[it].scene).startsWith("Break") }
        assertEquals(0, p.hits(i, 0))
        assertEquals(0, p.hits(i, rumbleLane(p)))
    }

    /** Industrial techno's own Break keeps the rumble rolling without the kick (DECISIONS.md, 2026-10-21). */
    @Test
    fun control_aBreakAddedInIndustrialTechnoKeepsTheRumble() {
        val p = song("industrial_techno")
        val lane = rumbleLane(p)
        val i = p.song.indices.maxByOrNull { p.hits(it, lane) }!!
        val q = p.breakAfter(i)
        assertEquals("kick", 0, q.hits(i + 1, 0))
        assertTrue("the rumble stays", q.hits(i + 1, lane) > 0)
    }

    /** « 2 » says so once chosen, and « 3 » gives the part's own drums back. */
    @Test
    fun energyTwoWithThe808AloneIsLitAndComesBack() {
        val p = song("trap")
        val i = p.song.indices.maxByOrNull { p.hits(it, StudioDrums.LANE_808) }!!
        val drums = p.partView(p.song[i]).drums
        val two = p.withPartEnergy(i, 2)
        assertEquals(2, two.partEnergy(i))
        assertEquals("only the 808 is left of the drums", two.hits(i, StudioDrums.LANE_808), two.partView(two.song[i]).drums.lanes.sumOf { it.hits.size })
        assertEquals("asked twice, the same", two, two.withPartEnergy(i, 2))
        assertEquals("« 1 » has no bass", 0, two.withPartEnergy(i, 1).hits(i, StudioDrums.LANE_808))
        assertEquals("« 1 » is lit", 1, two.withPartEnergy(i, 1).partEnergy(i))
        assertEquals(drums, two.withPartEnergy(i, 3).let { it.partView(it.song[i]).drums })
        assertEquals(3, two.withPartEnergy(i, 3).partEnergy(i))
        assertEquals(drums, two.withPartEnergy(i, 1).withPartEnergy(i, 3).let { it.partView(it.song[i]).drums })
        assertEquals("« 4 » lays its extra over the part's drums", p.withPartEnergy(i, 4).let { it.partView(it.song[i]).drums }, two.withPartEnergy(i, 4).let { it.partView(it.song[i]).drums })
    }
}

/** C18T-69 (C18-rythme-295 and 366): what an ending keeps, a melody called « Montée » and the 808 of a pad. */
class C18t69EndingSoundsTest {
    /** Drums, a bass, and chords on a track called [chords], all playing over one part. */
    private fun song(chords: String): Project {
        var p = Project().sanitized().addTrack("Basse")!!.addTrack(chords)!!
        p = p.copy(drums = DrumPattern().toggle(0, 0).toggle(0, 8))
            .withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
            .withTrack(p.track(2).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60), Note(0, 96, 64), Note(0, 96, 67)))))
        return p.copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
    }

    /** The assistant's riser of an old project, called « Montée », still ends the song with its one hit. */
    @Test
    fun control_theAssistantsOldRiserStillHitsInTheEnding() {
        var p = song("Nappe").addTrack("Montée")!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60))))).sanitized()
        val end = p.withEnding()
        assertEquals(1, end.allScenes[end.song.last().scene].trackNotes[id]!!.notes.size)
        assertTrue(end.song.last().plays(SongPart.inst(id)))
    }

    /** A melody on a track the user calls [name], then « Fin »; its notes in the end part. */
    private fun melodyInTheEnd(name: String): List<Note> {
        val tune = listOf(Note(0, 24, 72), Note(24, 24, 74), Note(48, 24, 76), Note(72, 24, 79))
        var p = song("Nappe").addTrack(name)!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = tune))).sanitized()
        val end = p.withEnding()
        assertEquals(3, end.song.size)
        return end.allScenes[end.song.last().scene].let { it.trackNotes[id]!!.notes }
    }

    @Test
    fun control_aMelodyIsKeptInTheEnding() = assertEquals(4, melodyInTheEnd("Lead").size)

    @Test
    fun aMelodyCalledMonteeIsKeptInTheEnding() = assertEquals(4, melodyInTheEnd("Montée").size)

    private fun line(vararg hits: Pair<Int, Int>) = hits.associate { (step, pitch) -> step to Hit(0.8f, pitch = pitch) }
    private fun drums(vararg lanes: Pair<Int, Map<Int, Hit>>): DrumPattern {
        val by = lanes.toMap()
        return DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(hits = by[i] ?: emptyMap()) }) }
    }

    private fun ended(p: Project): Project = p.sanitized().copy(song = listOf(SongPart(0, 4))).sanitized().withEnding()
    private fun Project.soundsAtTheEnd(): Int = partView(song.last()).let { v -> v.drums.lanes.sumOf { it.hits.size } + v.instrumentTracks.sumOf { it.notes.notes.size } }

    @Test
    fun anEndingOfAKickAnd808PartIsNotSilent() {
        val p = ended(Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = drums(0 to line(0 to 0, 8 to 0), 1 to line(0 to 0, 6 to 3))))
        assertEquals("the ending is there", 2, p.song.size)
        assertTrue("hits and notes of the ending: ${p.soundsAtTheEnd()}", p.soundsAtTheEnd() > 0)
        val drums = p.partView(p.song.last()).drums
        assertTrue("the kick is still there", drums.lanes[0].hits.isEmpty())
        assertEquals("the 808", setOf(0, 6), drums.lanes[1].hits.keys)
    }

    @Test
    fun control_anEndingOfAKickAndBassTrackKeepsTheBass() {
        val base = Project().sanitized().addTrack("Basse")!!
        val p = ended(base.copy(drums = drums(0 to line(0 to 0, 8 to 0))).withTrack(base.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36))))))
        assertEquals(2, p.song.size)
        assertTrue(p.soundsAtTheEnd() > 0)
    }
}
