package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** C18T-71, the time signature changed, tried and undone (C18-rythme-111, 120, 143, 337, 384). */
class C18t71MetreTest {
    private fun Project.metre(beats: Int) = withBeatsPerBar(beats).sanitized()
    private fun Project.saved() = ProjectJson.decode(ProjectJson.encode(this))
    private fun hits(p: Project) = p.drums.lanes.map { it.hits.keys.sorted() }
    private fun drums(vararg at: Int, steps: Int = 16) = at.fold(DrumPattern(steps = steps)) { d, s -> d.toggle(0, s) }
    private fun of(d: DrumPattern) = Project(drums = d).sanitized()

    // --- C18-rythme-120

    private fun waltz(vararg at: Int) = of(drums(*at)).metre(3).drums

    /** The old fourth beat, unheard in 3/4, does not stand for a second bar. */
    @Test
    fun aFourFourBeatTriedInThreeFourThenMadeTwoBarsRepeats() =
        assertEquals(setOf(0, 4, 8, 12, 16, 20), waltz(0, 4, 8, 12).withSteps(24).lanes[0].hits.keys)

    @Test
    fun aWaltzMadeTwoBarsRepeats() = assertEquals(setOf(0, 4, 8, 12, 16, 20), waltz(0, 4, 8).withSteps(24).lanes[0].hits.keys)

    /** A second bar hidden before the metre changed is still a bar kept, not the old fourth beat. */
    @Test
    fun aBarKeptBeforeTheMetreChangedIsNotRepeatedOver() {
        val d = of(drums(0, 4, 8, 12, 17, 22, steps = 32).withSteps(16)).metre(3).drums.withSteps(24)
        assertEquals(setOf(17, 22), d.lanes[0].hits.keys.filter { it >= 13 }.toSet())
    }

    /** The loop halved then given back in 3/4: the fourth beat still waits for 4/4. */
    @Test
    fun aLoopShortenedInThreeFourStillGivesTheFourthBeatBack() {
        val p = of(drums(0, 4, 8, 12)).metre(3)
        val short = p.copy(drums = p.drums.withSteps(8)).sanitized()
        val again = short.copy(drums = short.drums.withSteps(12)).sanitized()
        assertEquals(setOf(0, 4, 8, 12), again.metre(4).drums.lanes[0].hits.keys)
    }

    // --- C18-rythme-384

    private fun back(d: DrumPattern, vararg through: Int) {
        val p = of(d)
        val q = through.fold(p) { q, b -> q.metre(b).saved() }.metre(4)
        assertEquals(hits(p), hits(q))
        assertEquals("nothing is left of the try", p.drums, q.drums)
    }

    /** Kick on beats 1 and 3, nothing on beat 4. */
    @Test
    fun aSilentFourthBeatComesBackSilent() = back(DrumPattern().toggle(0, 0).toggle(0, 8), 3)

    @Test
    fun aSilentFourthBeatComesBackSilentThroughOtherMetres() {
        back(DrumPattern().toggle(0, 0).toggle(0, 8), 3, 5)
        back(DrumPattern().toggle(0, 0).toggle(0, 8), 5)
        back(DrumPattern().toggle(0, 0).toggle(0, 8), 5, 2, 7)
    }

    @Test
    fun oneCrashOverFourBarsStaysAlone() = back(drums(0, steps = 64), 3)

    @Test
    fun control_aHitOnTheFourthBeatComesBack() = back(DrumPattern().toggle(0, 0).toggle(0, 8).toggle(2, 12), 3)

    /** What is written in the other metre stays written. */
    @Test
    fun aHitWrittenInThreeFourIsThereInFourFour() {
        val p = of(drums(0, 8)).metre(3)
        assertEquals(setOf(0, 4, 8), p.copy(drums = p.drums.toggle(0, 4)).metre(4).drums.lanes[0].hits.keys)
    }

    /** A project born in 3/4 has no fourth beat to give back: its groove goes on (DECISIONS, « mesure plus longue »). */
    @Test
    fun control_aGrooveWrittenInThreeFourGoesOnInFourFour() {
        val p = Project().sanitized().metre(3)
        assertEquals(setOf(0, 4, 8, 12), p.copy(drums = p.drums.toggle(0, 0).toggle(0, 4).toggle(0, 8)).metre(4).drums.lanes[0].hits.keys)
    }

    // --- C18-rythme-143

    private fun acidThrough(vararg beats: Int): Int {
        val p = Project(acid = AcidPattern(length = 128, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = true) })).sanitized()
        return beats.fold(p) { q, b -> q.metre(b).saved() }.metre(4).acid.length
    }

    @Test
    fun control_threeFourTriedGivesTheBarsBack() = assertEquals(128, acidThrough(3))

    /** 5/4 tried, then 4/4 again: the 303 still has its eight bars. */
    @Test
    fun fiveFourTriedGivesTheBarsBack() {
        assertEquals(128, acidThrough(5))
        assertEquals(128, acidThrough(3, 5, 7))
    }

    @Test
    fun sixteenBarsOfDrumsAndNotesComeBackInEveryScene() {
        val long = Scene("B", drums = drums(0, 250, steps = 256), synthNotes = NoteClip(steps = 256, notes = listOf(Note(250, 96, 60))))
        val track = Project().addTrack()!!
        val id = track.tracks.last().id
        val p = track.copy(
            drums = drums(0, steps = 256), synthNotes = NoteClip(steps = 256),
            tracks = track.tracks.map { it.copy(notes = NoteClip(steps = 256)) },
        ).let { it.copy(scenes = listOf(it.currentSceneContent(), long.copy(trackNotes = mapOf(id to NoteClip(steps = 256))))) }.sanitized()
        assertEquals(240, p.metre(5).drums.steps)
        assertEquals(p, p.metre(5).metre(4))
    }

    /** A length changed by hand in the metre tried is the user's: it keeps its bars. */
    @Test
    fun aLengthChangedInTheMetreTriedKeepsItsOwnBars() {
        val p = Project(acid = AcidPattern(length = 128)).sanitized().metre(5)
        assertEquals(16, p.copy(acid = p.acid.copy(length = 20)).metre(4).acid.length)
    }

    /** The scenes change places while 5/4 is tried: each length goes with its scene. */
    @Test
    fun theLengthsFollowTheirSceneMoved() {
        val a = Scene("A", acid = AcidPattern(length = 128), drums = drums(0))
        val p = Project(acid = a.acid, drums = a.drums, scenes = listOf(a, Scene("B", drums = drums(4))), song = listOf(SongPart(0), SongPart(1))).sanitized()
        val q = p.metre(5).moveScene(0, 1).metre(4)
        assertEquals(listOf(16, 128), q.allScenes.map { it.acid.length })
    }

    @Test
    fun theLengthsGoWithTheSceneCopied() {
        val p = Project(acid = AcidPattern(length = 128), drums = drums(0)).sanitized().metre(5).copySceneTo(1)
        assertEquals(listOf(128, 128), p.metre(4).allScenes.map { it.acid.length })
    }

    // --- C18-rythme-111

    /** A melody of four bars and its curve « Sur toute la partie ». */
    private fun fourBars(loop: Int = 64) = Project(
        synthNotes = NoteClip(steps = 64),
        automation = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 2), List(AutomationLane.STEPS) { 0.2f }, loopSteps = loop)),
    ).sanitized()

    @Test
    fun aCurveOverTheWholePartFollowsTheNewMetre() {
        assertEquals(48, fourBars().metre(3).automation.single().loopSteps)
        assertEquals(80, fourBars().metre(5).automation.single().loopSteps)
        assertEquals(fourBars(), fourBars().metre(3).metre(4))
        assertEquals(fourBars(128), fourBars(128).metre(5).metre(4))
    }

    @Test
    fun control_theMelodyFollowsTheNewMetre() = assertEquals(48, fourBars().metre(3).synthNotes.steps)

    @Test
    fun control_aCurveOnTheDrumLoopStaysOnIt() = assertEquals(0, fourBars(0).metre(3).automation.single().loopSteps)

    // --- C18-rythme-337

    private fun voiceAt(start: Int): Project {
        val p = Project().addAudioTrack("Voix")!!
        val t = p.audioTracks[0]
        fun take(file: String, at: Int) = AudioClip(file, "Voix", seconds = 4.0, start = at, loopSteps = 32)
        return p.copy(audioTracks = listOf(t.copy(clip = take("voix.wav", start), previous = take("avant.wav", 15)))).sanitized()
    }

    @Test
    fun aVoiceLateInItsBarComesBackWhereItWas() {
        val p = voiceAt(14)
        assertEquals(11, p.metre(3).audioTracks[0].clip!!.start)
        assertEquals(p, p.metre(3).saved().metre(4))
        assertEquals(p, p.metre(3).metre(2).saved().metre(5).metre(4))
    }

    @Test
    fun aVoiceMovedInTheMetreTriedKeepsItsNewPlace() {
        val p = voiceAt(14).metre(3)
        val moved = p.copy(audioTracks = p.audioTracks.map { t -> t.copy(clip = t.clip!!.copy(start = 5)) }).metre(4)
        assertEquals(5, moved.audioTracks[0].clip!!.start)
    }

    @Test
    fun control_aVoiceOnTheBarLineOrEarlyInItComesBack() {
        listOf(16, 6).forEach { assertEquals(it, voiceAt(it).metre(3).metre(4).audioTracks[0].clip!!.start) }
    }

    // --- The file

    private fun everything() = voiceAt(14).copy(
        drums = drums(0, 8), acid = AcidPattern(length = 128), synthNotes = NoteClip(steps = 256),
        automation = fourBars(128).automation,
    ).sanitized()

    /** A project that never changed its metre is written as before: an older file reads and writes the same. */
    @Test
    fun aProjectWithoutTheMemoryIsReadAndWrittenUnchanged() {
        val text = ProjectJson.encode(everything())
        assertFalse(text, "metreBefore" in text)
        assertEquals(everything(), ProjectJson.decode(text))
        assertEquals(text, ProjectJson.encode(ProjectJson.decode(text)))
    }

    /** One saved in the middle of a try is read back the same, and still gives everything back. */
    @Test
    fun aProjectSavedInTheMetreTriedIsReadBackTheSame() {
        listOf(3, 5).forEach { beats ->
            val p = everything().metre(beats)
            assertEquals(p, p.saved())
            assertEquals(ProjectJson.encode(p), ProjectJson.encode(p.saved()))
            assertEquals(everything(), p.saved().metre(4))
        }
    }

    /** An older project left in 3/4 before this version (no memory): its fourth beat still comes back as before. */
    @Test
    fun anOlderProjectInThreeFourStillGivesItsFourthBeatBack() {
        val old = Project(beatsPerBar = 3, drums = drums(0, 8, 12).copy(steps = 12)).sanitized()
        assertEquals(old, old.saved())
        assertEquals(setOf(0, 8, 12), old.metre(4).drums.lanes[0].hits.keys)
    }

    // --- found by the fresh review: a beat worked on in the metre tried

    private fun heard(p: Project) = p.drums.steps to p.drums.lanes.map { l -> l.hits.filterKeys { it < p.drums.steps } }
    private fun Project.drums(change: (DrumPattern) -> DrumPattern) = copy(drums = change(drums)).sanitized().saved()

    /** Kick on 1 and 3 taken to 5/4, a hit added on the fifth beat: trying another metre takes nothing from it. */
    @Test
    fun aBeatWorkedOnInFiveFourSurvivesAnotherMetreTried() {
        val five = of(drums(0, 8)).metre(5).drums { it.toggle(1, 18) }
        listOf(listOf(4), listOf(3), listOf(7), listOf(4, 3), listOf(3, 4, 7)).forEach { tries ->
            assertEquals("$tries", hits(five), hits(tries.fold(five) { p, b -> p.metre(b).saved() }.metre(5)))
        }
        assertEquals("back in 4/4 the beat is as it was", setOf(0, 8), five.metre(4).drums.lanes[0].hits.keys.filter { it < 16 }.toSet())
    }

    @Test
    fun anyChangeMadeInAnyMetreSurvivesAnotherMetreTried() {
        val r = java.util.Random(71)
        repeat(1500) {
            val home = 2 + r.nextInt(6)
            var p = of(drums(0, 4, steps = home * 4)).metre(2 + r.nextInt(6))
            repeat(1 + r.nextInt(5)) { p = p.copy(drums = p.drums.toggle(r.nextInt(3), r.nextInt(p.drums.steps))).sanitized() }
            val here = p.beatsPerBar
            val back = List(1 + r.nextInt(3)) { 2 + r.nextInt(6) }.fold(p) { q, b -> q.metre(b) }.metre(here)
            assertEquals("from $home/4, worked on in $here/4", heard(p), heard(back))
        }
    }

    /** The kick of beat 1 removed in 5/4: its repeat, unheard in 4/4, does not stand for the second bar. */
    @Test
    fun aRepeatLeftBehindIsNoSecondBar() {
        val p = of(drums(0, 8)).metre(5).drums { it.toggle(0, 0) }.metre(4).drums { it.withSteps(32) }
        assertEquals(setOf(8, 24), p.drums.lanes[0].hits.keys)
    }

    /** Four bars with an ending of their own; in 3/4 the loop grown then shortened again gives them all back in 4/4. */
    @Test
    fun aLoopGrownThenShortenedInTheMetreTriedGivesTheRealBarsBack() {
        val four = of(drums(0, 16, 32, 48, 52, 56, 60, steps = 64))
        val grown = four.metre(3).drums { it.withSteps(60) }
        assertEquals("the fifth bar repeats the first", setOf(48), grown.drums.lanes[0].hits.keys.filter { it >= 48 }.toSet())
        assertEquals(four, grown.drums { it.withSteps(48) }.metre(4))
        assertEquals("grown in several goes", four, grown.drums { it.withSteps(96) }.drums { it.withSteps(72) }.drums { it.withSteps(48) }.metre(4))
        val two = of(drums(0, 8, 16, 20, 24, 28, steps = 32))
        assertEquals(two, two.metre(3).drums { it.withSteps(48) }.drums { it.withSteps(24) }.metre(4))
        val silent = of(drums(0, 8))
        assertEquals("a silent beat stays silent", silent, silent.metre(3).drums { it.withSteps(24) }.drums { it.withSteps(12) }.metre(4))
    }

    /** What is written in the bars added is the user's: shortened then grown again, it is there. */
    @Test
    fun aHitWrittenInTheBarsAddedStays() {
        val p = of(drums(0, 8, 12)).metre(3).drums { it.withSteps(24) }.drums { it.toggle(1, 14) }
        assertEquals(hits(p), hits(p.drums { it.withSteps(12) }.drums { it.withSteps(24) }))
    }

    /** The cell emptied while the loop is grown: nothing of the old bars comes back. */
    @Test
    fun aCellEmptiedStaysEmpty() {
        val p = of(drums(16, 32, 52, 56, steps = 64)).metre(3).drums { it.withSteps(60) }.withClearedCell(SongPart.DRUMS, 0)!!.sanitized()
        assertEquals(emptySet<Int>(), p.drums { it.withSteps(48) }.metre(4).drums.lanes[0].hits.keys)
    }

    /** A cell copied onto one that went through 3/4 plays in 4/4 as the one it comes from. */
    @Test
    fun aCellCopiedFollowsTheMetreAsItsOriginal() {
        for (before in listOf(drums(0, 8), drums(0, 4, steps = 8), drums(0, 16, steps = 32))) {
            val p = of(before).let { it.copy(scenes = listOf(it.currentSceneContent(), Scene("B", drums = drums(4)))) }.metre(3)
                .editScene(1) { it.copy(drums = drums(0, 4, 8, steps = 12)) }
            val q = p.withCopiedCell(SongPart.DRUMS, 1, SongPart.DRUMS, 0)!!.metre(4).allScenes.map { it.drums }
            assertEquals(q[1].steps, q[0].steps)
            assertEquals(q[1].lanes[0].hits, q[0].lanes[0].hits)
        }
    }

    /** A damaged memory of the bars left out is dropped, the loop itself is read. */
    @Test
    fun aDamagedMemoryIsDropped() {
        val d = of(drums(0, 8, 12)).metre(3).drums.withSteps(24)
        val m = d.metreBefore!!
        assertEquals(null, d.copy(metreBefore = m.copy(under = m.under.drop(1))).sanitized().metreBefore)
        assertEquals(d.lanes, d.copy(metreBefore = m.copy(under = listOf(mapOf(9999 to Hit())))).sanitized().lanes)
    }
}
