package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-68: « Variation », « Break », « Fill à la fin », « Fin », « Couplet » and « Énergie » keep what the part sounds like. */
class C18t68PartsModelTest {
    private val kick = 0
    private val snare = 2

    // --- C18-rythme-196: the voice of a part.

    private fun song(last: Int): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, last))).sanitized()
    }

    private fun withVoice(): Pair<Project, Int> {
        val base = song(2).addAudioTrack("Voix")!!
        val track = base.audioTracks.last()
        return base.withAudioTrack(track.copy(clip = AudioClip("v.wav", "Prise 1", seconds = 4.0, once = true, scene = 0))).sanitized() to track.id
    }

    @Test
    fun control_theVoiceOfThePartIsHeard() = withVoice().let { (p, id) -> assertTrue(p.audioPlays(id, p.song[2])) }

    @Test
    fun aPartMadeItsOwnKeepsItsVoice() {
        val (p, id) = withVoice()
        val v = p.variationOfPart(2).sanitized()
        assertTrue("a scene of its own", v.song[2].scene != p.song[2].scene)
        assertTrue("the voice went silent on the part made its own", v.audioPlays(id, v.song[2]))
        assertTrue("a second variation keeps it too", v.variationOfPart(2).sanitized().let { it.audioPlays(id, it.song[2]) })
    }

    @Test
    fun theBreakAfterAPartKeepsItsVoice() {
        val (p, id) = withVoice()
        val v = p.breakAfter(0).sanitized()
        assertTrue("one part more", v.song.size == p.song.size + 1)
        assertTrue("the voice went silent in the break", v.audioPlays(id, v.song[1]))
    }

    @Test
    fun theEndingAfterAPartKeepsItsVoice() {
        val (p, id) = withVoice()
        val v = p.withEnding().sanitized()
        assertTrue("the voice went silent in the ending", v.audioPlays(id, v.song.last()))
    }

    private fun withPassage(drums: DrumPattern = DrumPattern().toggle(kick, 0)) = Project(
        drums = drums,
        remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0, seconds = 60.0, cells = listOf(RemixCell(0, "v.wav", "Voix", bars = 4, bpm = 120.0))),
        song = listOf(SongPart(0, 8)),
    ).sanitized()

    private fun Project.passageOf(part: Int) = remixCellOf(song[part].sceneFor(SongPart.REMIX))

    @Test
    fun aPartMadeItsOwnKeepsItsPassageOfTheSong() {
        assertEquals("control: the passage plays", 0, withPassage().passageOf(0))
        assertEquals(0, withPassage().variationOfPart(0).sanitized().passageOf(0))
        assertEquals(0, withPassage().breakAfter(0).sanitized().passageOf(1))
    }

    // --- C18-rythme-202: « Énergie » 4 then 3 on a part whose drums were chosen.

    private fun twoDrums(): Project {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().copySceneTo(1).editScene(1) { it.copy(drums = DrumPattern().toggle(snare, 4)) }
        return p.copy(song = listOf(SongPart(0, 4))).sanitized()
    }

    private fun energyAndBack(play: Map<String, Int>, p: Project = twoDrums()): Int =
        p.copy(song = listOf(p.song[0].copy(play = play))).withPartEnergy(0, 4).withPartEnergy(0, 3).song[0].sceneFor(SongPart.DRUMS)

    @Test
    fun control_energyFourThenThreeGivesThePartsOwnDrumsBack() = assertEquals(0, energyAndBack(emptyMap()))

    @Test
    fun energyFourThenThreeGivesTheChosenDrumsBack() = assertEquals(1, energyAndBack(mapOf(SongPart.DRUMS to 1)))

    /** Two scenes of the same name: the drums tell them apart. */
    @Test
    fun energyGivesTheChosenDrumsBackAmongTwoOfTheSameName() =
        assertEquals(1, energyAndBack(mapOf(SongPart.DRUMS to 1), twoDrums().renameScene(0, "Drop").renameScene(1, "Drop")))

    /** The chosen drums' scene renamed in between. */
    @Test
    fun energyGivesTheChosenDrumsBackAfterARename() {
        val p = twoDrums().renameScene(0, "Intro").renameScene(1, "Drop").let { it.copy(song = listOf(it.song[0].copy(play = mapOf(SongPart.DRUMS to 1)))) }
        val q = p.withPartEnergy(0, 4).renameScene(1, "Refrain").withPartEnergy(0, 3)
        assertEquals(1, q.song[0].sceneFor(SongPart.DRUMS))
    }

    // --- C18-rythme-204: « Fill à la fin » on a part whose drums are silent.

    private fun fillHeard(muted: Set<String>): Boolean {
        val p = twoDrums().let { it.copy(song = listOf(SongPart(0, 4, muted))) }.sanitized()
        val q = p.fillAtEnd(0)
        return q == p || q.song.last().plays(SongPart.DRUMS)
    }

    @Test
    fun control_aFillIsHeard() = assertTrue(fillHeard(emptySet()))

    @Test
    fun aFillOnAPartWithoutDrumsIsHeardOrRefused() = assertTrue("the part was cut, no fill is heard", fillHeard(setOf(SongPart.DRUMS)))

    /** The silent beat stays silent: only the fill sounds, on the last bar alone. */
    @Test
    fun aFillOnAPartWithoutDrumsBringsNoKickBack() {
        val q = twoDrums().let { it.copy(song = listOf(SongPart(0, 4, setOf(SongPart.DRUMS)))) }.sanitized().fillAtEnd(0).sanitized()
        assertFalse("the part before stays without drums", q.song[0].plays(SongPart.DRUMS))
        val drums = q.partView(q.song[1]).drums
        assertFalse("the part's own kick is back", 0 in drums.lanes[kick].hits)
        assertTrue("a fill is heard", drums.lanes.any { it.hits.isNotEmpty() })
    }

    // --- Left by C18T-25: « Fill à la fin » greyed out by the fill of another part.

    /** Two parts named [first] and [second], the second one's fill moved right after the first. */
    private fun fillOfTheNextPart(first: String, second: String): Project {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().copySceneTo(1).renameScene(0, first).renameScene(1, second)
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 1))).sanitized().fillAtEnd(1).sanitized()
    }

    @Test
    fun theFillOfTheNextDropIsNotThisOnes() = assertFalse(fillOfTheNextPart("Drop 1", "Drop 2").endsOnFill(0))

    @Test
    fun theFillOfTheNextUnnamedPartIsNotThisOnes() = assertFalse(fillOfTheNextPart("", "").endsOnFill(0))

    @Test
    fun control_aPartEndsOnItsOwnFill() {
        val p = song(4).fillAtEnd(1).sanitized()
        assertTrue(p.endsOnFill(1))
        assertTrue("after a variation", p.variationOfPart(1).sanitized().endsOnFill(1))
        val blank = song(4).renameScene(1, "").fillAtEnd(1).sanitized()
        assertTrue("without a name", blank.variationOfPart(1).sanitized().endsOnFill(1))
    }

    // --- C18-rythme-205: « Break » and « Ajouter une fin » after a part mixed by a Live take.

    private fun mixed(play: Map<String, Int>): Project {
        var p = Project().sanitized().addTrack("Nappe")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 96, 72))))).copy(drums = DrumPattern().toggle(snare, 4)).sanitized().copySceneTo(1)
        p = p.editScene(0) { Scene() }
        return p.copy(song = listOf(if (play.isEmpty()) SongPart(1, 4) else SongPart(0, 4, play = play))).sanitized()
    }

    private val take = mapOf(SongPart.DRUMS to 1, SongPart.inst(1) to 1)

    @Test
    fun control_theBreakAndTheEndingOfAPlainPartAreHeard() {
        val p = mixed(emptyMap())
        assertTrue(p.breakAfter(0).let { it.partHeard(it.song[1]) })
        assertTrue(p.withEnding().let { it.partHeard(it.song[1]) })
        assertTrue("the mixed part is heard", mixed(take).let { it.partHeard(it.song[0]) })
    }

    @Test
    fun theBreakAfterATakeIsHeard() = assertTrue("a silent break", mixed(take).breakAfter(0).let { it.partHeard(it.song[1]) })

    @Test
    fun theEndingAfterATakeIsHeard() = assertTrue("a silent ending", mixed(take).withEnding().let { it.partHeard(it.song[1]) })

    /** The same drums (without the kick) and the same notes as the part before, not the scene underneath. */
    @Test
    fun theBreakAndTheEndingPlayWhatTheTakePlays() {
        val p = mixed(take)
        val part = p.partView(p.song[0])
        for (q in listOf(p.breakAfter(0), p.withEnding())) {
            val kept = q.sanitized()
            assertEquals("the added part is gone", 2, kept.song.size)
            val view = kept.partView(kept.song[1])
            assertEquals(part.drums.lanes[snare].hits, view.drums.lanes[snare].hits)
            assertEquals(part.track(1).notes.notes, view.track(1).notes.notes)
        }
    }

    /** A part that ends on its fill: the four bars after it do not loop the fill. */
    @Test
    fun theBreakAfterAFillPlaysThePartsDrums() {
        val p = Project(drums = DrumPattern().toggle(kick, 0).toggle(5, 2)).sanitized().copy(song = listOf(SongPart(0, 4))).sanitized().fillAtEnd(0).sanitized()
        for (q in listOf(p.breakAfter(1), p.withEnding())) {
            val view = q.sanitized().let { it.partView(it.song[2]) }
            assertEquals(setOf(2), view.drums.lanes[5].hits.keys)
            assertTrue("no roll", view.drums.lanes.filterIndexed { i, _ -> i != 5 }.all { it.hits.isEmpty() })
        }
    }

    // --- C18-rythme-207: « Break » after a part of kick and bass alone.

    private fun bassOnly(): Project {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().addTrack("Basse")!!
        return p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36))))).copy(song = listOf(SongPart(0, 4))).sanitized()
    }

    @Test
    fun control_theEndingOfKickAndBassAloneIsHeard() = assertTrue(bassOnly().withEnding().let { it.partHeard(it.song[1]) })

    @Test
    fun theBreakAfterKickAndBassAloneIsHeard() = assertTrue("four silent bars", bassOnly().breakAfter(0).let { it.partHeard(it.song[1]) })

    @Test
    fun theBreakAfterAKickAloneIsHeard() {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().copy(song = listOf(SongPart(0, 4))).sanitized()
        assertTrue("four silent bars", p.breakAfter(0).let { it.partHeard(it.song[1]) })
        assertTrue("a silent ending", p.withEnding().let { it.partHeard(it.song[1]) })
    }

    /** With a voice or the Remix's song over it, the break is not silent: the bass goes, as in any break. */
    @Test
    fun aVoiceOrThePassageOfTheSongCountsAsASound() {
        val base = bassOnly().addAudioTrack("Voix")!!
        val id = base.audioTracks.last().id
        val voice = base.withAudioTrack(base.audioTracks.last().copy(clip = AudioClip("v.wav", "Prise 1", seconds = 4.0, scene = 0))).sanitized()
        for (q in listOf(voice.breakAfter(0), voice.withEnding())) {
            assertTrue("the voice", q.audioPlays(id, q.song[1]))
            assertFalse("the bass is out", q.song[1].plays(SongPart.inst(1)))
        }
        val remix = bassOnly().copy(remix = withPassage().remix).sanitized()
        for (q in listOf(remix.breakAfter(0), remix.withEnding())) {
            assertEquals("the song", 0, q.sanitized().passageOf(1))
            assertFalse("the bass is out", q.song[1].plays(SongPart.inst(1)))
        }
    }

    // --- C18-rythme-410: a fill's (or a crash's) brick made its own.

    /** A 4-bar part, kick on 1, snares on steps 4 and 12, « Fill à la fin » (Toms). */
    private fun withFill(): Project = Project(drums = DrumPattern().toggle(0, 0).toggle(2, 4).toggle(2, 12)).sanitized()
        .copy(song = listOf(SongPart(0, 4))).sanitized()
        .fillAtEnd(0, null).sanitized()

    private fun Project.heard(part: Int) = allScenes[song[part].sceneFor(SongPart.DRUMS)].drums
    private fun Project.tap(lane: Int, step: Int) = copy(drums = drums.toggle(lane, step)).sanitized()
    private fun lastMadeItsOwn(p: Project) = p.duplicateSongPart(p.song.lastIndex).sanitized().let { it.variationOfPart(it.song.lastIndex).sanitized() }

    private fun changesAlone(p: Project) {
        val v = lastMadeItsOwn(p)
        val mine = v.song.lastIndex
        assertNotEquals("its own scene", v.song[mine - 1].scene, v.song[mine].scene)
        assertEquals("it sounds as before", v.heard(mine - 1).lanes.map { it.hits }, v.heard(mine).lanes.map { it.hits })
        assertEquals("it lasts as long", v.partBars(mine - 1), v.partBars(mine))
        val e = v.tap(5, 0)
        assertNotNull("the hat is in mine", e.heard(mine).lanes[5].hits[0])
        assertEquals("the other brick has not moved", v.heard(mine - 1), e.heard(mine - 1))
    }

    @Test
    fun aFillBrickMadeItsOwnChangesAlone() = changesAlone(withFill())

    @Test
    fun aCrashBrickMadeItsOwnChangesAlone() {
        val p = withFill()
        val crash = p.song.last().sceneFor(SongPart.DRUMS)
        changesAlone(p.renameScene(crash, DrumArrangement.CRASH_LABEL).sanitized())
    }

    @Test
    fun theFirstPartNoLongerWritesInTheBrickMadeItsOwn() {
        val v = lastMadeItsOwn(withFill())
        val mine = v.song.lastIndex
        val first = v.switchScene(v.song[0].scene).sanitized()
        val e = first.tap(5, 0)
        assertNotNull("the hat is in the first part", e.heard(0).lanes[5].hits[0])
        assertEquals("mine has not moved", v.heard(mine), e.heard(mine))
    }

    @Test
    fun control_aPlainPartMadeItsOwnChangesAlone() {
        val plain = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        val v = plain.variationOfPart(1).sanitized()
        val e = v.tap(5, 0)
        assertNotNull(e.heard(1).lanes[5].hits[0])
        assertEquals(v.heard(0), e.heard(0))
    }

    // --- C18-rythme-206: « Ajouter un Couplet »: the drums and the basses only.

    private fun couplet(track: Int, first: String? = null): Pair<Scene, List<Note>> {
        val melody = NoteClip(notes = listOf(Note(0, 24, 76), Note(48, 24, 79)))
        var p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().addTrack("Basse")!!.addTrack("Lead")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
        if (first != null) p = p.withTrack(p.track(0).copy(name = first))
        p = p.withTrack(p.track(track).copy(notes = melody)).sanitized().renameScene(0, "Drop")
        val q = p.copy(song = listOf(SongPart(0, 4))).sanitized().withCouplet()
        val s = q.allScenes[q.song.last().scene]
        assertEquals(PartIntents.COUPLET_LABEL, s.label)
        return s to if (track == 0) s.synthNotes.notes else s.trackNotes[track]!!.notes
    }

    @Test
    fun control_theCoupletDropsAnAddedTracksMelody() = assertEquals(emptyList<Note>(), couplet(2).second)

    @Test
    fun theCoupletDropsTheFirstTracksMelody() = assertEquals(emptyList<Note>(), couplet(0).second)

    @Test
    fun control_theCoupletKeepsAFirstTrackThatIsABass() = assertEquals(2, couplet(0, "Basse").second.size)

    // --- C18-rythme-324: « Fill à la fin » and a pad with its own loop.

    private fun hits(vararg at: Int) = at.associateWith { Hit() }
    private fun pattern(steps: Int, lane: Int, h: Map<Int, Hit>, length: Int = 0): DrumPattern {
        val d = DrumPattern(steps = steps)
        return d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = h, length = length) else l })
    }

    private fun fillHits(d: DrumPattern, part: SongPart = SongPart(0, repeats = 2)): Set<Int> {
        val p = Project(drums = d).syncScenes().copy(song = listOf(part)).sanitized()
        val out = p.fillAtEnd(0, "Techno")
        return out.allScenes.first { it.label == PartIntents.FILL_LABEL }.drums.lanes[6].hits.keys
    }

    @Test
    fun aFillKeepsThePadThatLoopsOnItsOwn() = assertEquals(setOf(2, 6, 10, 14), fillHits(pattern(32, 6, hits(2), length = 4)))

    @Test
    fun control_aFillKeepsTheSameHitsWrittenOut() =
        assertEquals(setOf(2, 6, 10, 14), fillHits(pattern(32, 6, hits(2, 6, 10, 14, 18, 22, 26, 30))))

    /** A loop that does not fall on the bar: the hits of the bar the fill takes (the 4th: steps 48 to 63 of a loop of 3). */
    @Test
    fun aFillKeepsAPadInThreesWhereItIs() =
        assertEquals((48 until 64).filter { it % 3 == 1 }.map { it - 48 }.toSet(), fillHits(pattern(16, 6, hits(1), length = 3), SongPart(0, bars = 4)))

    // --- Seen by the fresh review.

    /** Two parts with the same drums at first, the second one's changed at energy 4: back to 3, it plays its own scene, not the other's. */
    @Test
    fun energyGivesThePartsOwnDrumsBackBeforeAnothersSameDrums() {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().renameScene(0, "Couplet").copySceneTo(1).renameScene(1, "Drop")
            .copy(song = listOf(SongPart(0, 4), SongPart(1, 4))).sanitized()
        val changed = p.withPartEnergy(1, 4).editScene(1) { it.copy(drums = it.drums.toggle(5, 6)) }.withPartEnergy(1, 3)
        assertEquals(1, changed.song[1].sceneFor(SongPart.DRUMS))
    }

    /** A voice kept from another scene does not make the two parts one: a change to that scene does not touch the other. */
    @Test
    fun aPartMadeItsOwnWithItsVoiceNoLongerCountsWithTheOther() {
        val (p, _) = withVoice()
        assertEquals("control: the same scene twice", 2, p.partPlayedTimes(0))
        assertEquals(1, p.variationOfPart(2).sanitized().partPlayedTimes(0))
    }

    /** The part without drums was made its own since its fill: a break after the fill brings no beat. */
    @Test
    fun aBreakAfterTheFillOfASilentPartMadeItsOwnBringsNoBeat() {
        val p = Project(drums = DrumPattern().toggle(kick, 0).toggle(snare, 4)).sanitized().addTrack("Lead")!!.renameScene(0, "Drop")
            .let { it.withTrack(it.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 76))))) }
            .copy(song = listOf(SongPart(0, 4, setOf(SongPart.DRUMS)))).sanitized()
        val v = p.fillAtEnd(0).sanitized().variationOfPart(0).sanitized()
        assertFalse("the beat is back", v.breakAfter(1).sanitized().song[2].plays(SongPart.DRUMS))
    }

    /** Four bars of drums the user named « Fill » are no brick: made its own, the part goes on from the same bar. */
    @Test
    fun aLongSceneNamedFillIsNoBrick() {
        val p = Project(drums = DrumPattern(steps = 64).toggle(kick, 0)).sanitized().copySceneTo(1).renameScene(1, PartIntents.FILL_LABEL)
            .copy(song = listOf(SongPart(0, 2, play = mapOf(SongPart.DRUMS to 1), from = mapOf(SongPart.DRUMS to 2)))).sanitized()
        val v = p.variationOfPart(0).sanitized()
        assertEquals(2, v.song[0].fromBars(SongPart.DRUMS))
    }
}
