package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-67: what is played live is what is kept (a cell ended later, « Garder », a take's curves, a take after an ending). */
class C18t67LiveTakeTest {

    // --- C18-rythme-394: a cell ended long after the last thing played ------------------------------

    private fun twoScenes() = Project(scenes = listOf(Scene("A"), Scene("B"))).sanitized()
    private fun note(track: Int, pitch: Int, bar: Int, step: Double = 0.0) = PlayedMemory.KeptNote(track, pitch, 0.8f, 16.0 + bar * 16 + step, 2.0)
    private fun hit(lane: Int, bar: Int, step: Double = 0.0) = PlayedMemory.KeptHit(lane, 0.8f, 16.0 + bar * 16 + step)
    private fun cell(key: String, notes: List<PlayedMemory.KeptNote>, hits: List<PlayedMemory.KeptHit>, bars: Int) =
        twoScenes().withRecordedCell(key, 1, notes, hits, origin = 16.0, end = 16.0 + bars * 16)

    @Test
    fun notesOfACellEndedLateAreThere() {
        val clip = cell(SongPart.inst(0), listOf(note(0, 60, 0), note(0, 64, 0, 8.0)), emptyList(), 40)!!.allScenes[1].synthNotes
        assertEquals(listOf(0 to 60, 8 * 24 to 64), clip.notes.map { it.start to it.pitch })
    }

    @Test
    fun acidOfACellEndedLateIsThere() {
        val acid = cell(SongPart.ACID, listOf(note(LiveCells.ACID_TRACK, 36, 0, 4.0)), emptyList(), 40)!!.allScenes[1].acid
        assertEquals(listOf(4), acid.steps.indices.filter { acid.steps[it].gate })
    }

    @Test
    fun hitsOfACellEndedLateAreThere() {
        val drums = cell(SongPart.DRUMS, emptyList(), listOf(hit(1, 0), hit(1, 1, 4.0)), 40)!!.allScenes[1].drums
        assertEquals(setOf(0, 20), drums.lanes[1].hits.keys)
    }

    /** Only the recorded track's own last note counts: pads hit later do not push its notes out. */
    @Test
    fun anotherTrackPlayedLaterDoesNotPushTheNotesOut() {
        val clip = cell(SongPart.inst(0), listOf(note(0, 60, 0), note(LiveCells.ACID_TRACK, 36, 39)), listOf(hit(1, 39)), 40)!!.allScenes[1].synthNotes
        assertEquals(listOf(60), clip.notes.map { it.pitch })
    }

    /** One hit a bar over 20 bars, ended four bars later: the drum loop holds sixteen, the last sixteen played. */
    @Test
    fun playedLongerThanTheCellKeepsTheLastBarsPlayed() {
        val hits = (0 until 20).map { hit(it % 8, it, (it % 16).toDouble()) }
        val drums = cell(SongPart.DRUMS, emptyList(), hits, 24)!!.allScenes[1].drums
        val heard = drums.lanes.flatMapIndexed { l, lane -> lane.hits.keys.map { l to it } }.toSet()
        assertEquals((4 until 20).map { it % 8 to (it - 4) * 16 + it % 16 }.toSet(), heard)
    }

    @Test
    fun control_playedToTheEndKeepsTheLastBars() {
        val drums = cell(SongPart.DRUMS, emptyList(), (0 until 20).map { hit(1, it, (it % 16).toDouble()) }, 20)!!.allScenes[1].drums
        assertEquals((4 until 20).map { (it - 4) * 16 + it % 16 }.toSet(), drums.lanes[1].hits.keys)
    }

    @Test
    fun control_nothingPlayedWritesNothing() = assertNull(cell(SongPart.DRUMS, emptyList(), emptyList(), 40))

    // --- C18-rythme-25: « Garder » after more than eight bars ----------------------------------------

    private fun PlayedMemory.play(at: Double, pitch: Int = 60) { noteOn(0, pitch, .8f, at); noteOff(0, pitch, at + 1.0) }
    private fun PlayedMemory.Capture.notesHeard() = notes.map { it.start + firstBar * 16 }
    private fun PlayedMemory.Capture.hitsHeard() = hits.map { it.at + firstBar * 16 }

    @Test
    fun keptAfterNineBarsHoldsTheNotesJustPlayed() {
        val m = PlayedMemory().apply { newEpoch(true) }
        for (at in 0..132 step 4) m.play(at.toDouble(), 60 + at / 4 % 12)
        val c = m.capture(136.0, 8, 16)
        assertEquals("the last eight bars, the oldest notes gone", (16..132 step 4).toList(), c.notesHeard().map { it.toInt() })
        assertEquals(8, c.bars)
    }

    @Test
    fun keptAfterNineBarsHoldsThePadsJustHit() {
        val m = PlayedMemory().apply { newEpoch(true) }
        for (at in 0..132 step 4) m.pad(1, .8f, at.toDouble())
        assertEquals((16..132 step 4).toList(), m.capture(136.0, 8, 16).hitsHeard().map { it.toInt() })
    }

    /** The bars slide with the last note: one played a hair before the first bar kept still starts it. */
    @Test
    fun aNoteAHairEarlyStartsTheFirstBarKept() {
        val m = PlayedMemory().apply { newEpoch(true) }
        for (at in listOf(8.0, 15.8, 40.0, 132.0)) m.play(at)
        assertEquals(listOf(16.0, 40.0, 132.0), m.capture(136.0, 8, 16).notesHeard())
    }

    /** Stopped, the player's own clock: the last note is always there. */
    @Test
    fun keptWhileStoppedHoldsTheLastNote() {
        val m = PlayedMemory().apply { newEpoch(false) }
        for (at in 0..32) m.play(5.0 + at * 4, 40 + at)
        val c = m.capture(140.0, 8, 16)
        assertEquals(8, c.bars)
        // The first and the last are exactly eight bars apart: the first leaves, the next one starts the first bar.
        assertEquals((41..72).toList(), c.notes.map { it.pitch })
        assertEquals(0.0 to 124.0, c.notes.first().start to c.notes.last().start)
    }

    @Test
    fun control_keptAfterThreeBarsHoldsEverything() {
        val m = PlayedMemory().apply { newEpoch(true) }
        for (at in 20..60 step 4) m.play(at.toDouble())
        val c = m.capture(64.0, 8, 16)
        assertEquals((20..60 step 4).toList(), c.notesHeard().map { it.toInt() })
        assertEquals(1 to 3, c.firstBar to c.bars)
    }

    // --- C18-rythme-190: a take added after an ending -------------------------------------------------

    /** « Intro » 4 bars, « Drop » 4, « Intro » 2. */
    private fun song(): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, 2))).sanitized()
    }

    private fun Project.withMaster(edit: (AutomationLane) -> AutomationLane) =
        copy(automation = listOf(edit(AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songOnly = true))))

    private fun Project.level(bar: Int): Float {
        val l = automation.first { it.target == AutoTarget.masterVolume() }
        return l.songValueAtStep(bar * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)!!
    }

    private fun Project.levels() = (0 until songBars).map { level(it) }
    private fun Project.appended() = writeTake(PerformanceTake(0, LiveState.on(0, 0)), 64, append = true).project

    private fun appendedIsHeard(p: Project, level: Float = 1f) {
        val w = p.appended()
        assertEquals("bars added", 4, w.songBars - p.songBars)
        assertEquals("the song before, its fade included", p.levels(), w.levels().take(p.songBars))
        assertEquals("the take", List(4) { level }, w.levels().takeLast(4))
    }

    @Test
    fun control_aTakeAddedAfterAPlainSongIsHeard() = appendedIsHeard(song().withMaster { it.withSongPoint(0, 1f) })

    @Test
    fun aTakeAddedAfterAFinIsHeard() = appendedIsHeard(song().withEnding())

    @Test
    fun aTakeAddedAfterAFadeOutIsHeard() = appendedIsHeard(song().fadeOut(2))

    /** The song plays at 0.7, then fades: the take plays at 0.7 too. */
    @Test
    fun aTakeAddedAfterAFadePlaysAtTheSongsOwnLevel() =
        appendedIsHeard(song().withMaster { it.withSongPoint(0, 1f).withSongPoint(3, 0.7f).withSongPoint(7, 0.7f).withSongPoint(9, 0f) }, 0.7f)

    /** Faded in two goes, nearly silent for a while in between: the level before the first one. */
    @Test
    fun aFadeResumedFromNearSilenceIsStillAFade() =
        appendedIsHeard(song().withMaster { it.withSongPoint(0, 1f).withSongPoint(4, 1f).withSongPoint(6, 0.2f).withSongPoint(8, 0.2f).withSongPoint(9, 0.1f) })

    /** Points left past the song's end by parts taken away do not fade the take either. */
    @Test
    fun pointsLeftPastTheEndDoNotFadeTheTake() =
        appendedIsHeard(song().withMaster { it.withSongPoint(0, 1f).withSongPoint(8, 1f).withSongPoint(9, 0.05f).withSongPoint(12, 0f) })

    /** A song that ends lower on purpose, not faded out: its level goes on, untouched. */
    @Test
    fun control_aSongEndingLowerIsNotAFade() {
        val p = song().withMaster { it.withSongPoint(0, 1f).withSongPoint(8, 0.5f) }
        assertEquals(p.automation, p.appended().automation)
    }

    // --- C18-rythme-320: a take and a curve on the whole part -----------------------------------------

    private val cutoff = AutoTarget.acid(0)
    private val twoBars = AutomationLane(cutoff).withPoint(0, 0.2f).withPoint(16, 0.8f).copy(loopSteps = 32)

    /** Drums of one bar in each scene. */
    private fun project(lane: AutomationLane, scenes: Int = 1): Project = Project(
        scenes = listOf(Scene("A", drums = DrumPattern().toggle(0, 0)), Scene("B", drums = DrumPattern().toggle(0, 0))).take(scenes),
        scene = 0, drums = DrumPattern().toggle(0, 0), automation = listOf(lane),
    ).sanitized()

    private fun Project.curve(take: PerformanceTake, end: Int, append: Boolean = false): List<Float?> {
        val w = writeTake(take, end, append).project
        return w.automation.single().songCurve(w.songBars * 4)
    }

    private fun bars(vararg v: Float) = v.flatMap { b -> List(4) { b } }

    @Test
    fun aWholePartCurveIsKeptAsHeardUpToTheGesture() {
        val take = PerformanceTake(0, LiveState.on(0, 0)).apply { gesture(cutoff, 0.5f, 36.0, 0.4f) }
        assertEquals(bars(0.2f, 0.8f) + 0.2f + List(3) { 0.5f }, project(twoBars).curve(take, 48))
    }

    /** The grid runs since step 0; the take starts on bar 2, in the middle of the two-bar curve. */
    @Test
    fun aTakeStartedInTheMiddleOfTheLoopKeepsTheCurveAsHeard() {
        val take = PerformanceTake(16, LiveState.on(0, 0)).apply { gesture(cutoff, 0.5f, 16 + 36.0, 0.4f) }
        assertEquals(bars(0.8f, 0.2f) + 0.8f + List(3) { 0.5f }, project(twoBars).curve(take, 16 + 48))
    }

    /** One column launched on its own (the drums, on bar 2): the row did not start again, nor did the curve. */
    @Test
    fun aColumnLaunchedOnItsOwnDoesNotStartTheCurveAgain() {
        val take = PerformanceTake(0, LiveState.on(0, 0)).apply {
            launched(LiveSlots.DRUMS, 1, 16)
            gesture(cutoff, 0.5f, 52.0, 0.4f)
        }
        assertEquals(bars(0.2f, 0.8f, 0.2f) + 0.8f + List(3) { 0.5f }, project(twoBars, 2).curve(take, 64))
    }

    /** The same launch, made before the take began. */
    @Test
    fun aColumnLaunchedBeforeTheTakeDoesNotStartTheCurveAgain() {
        val take = PerformanceTake(32, LiveState.on(0, 0).launched(LiveSlots.DRUMS, 1, 16)).apply { gesture(cutoff, 0.5f, 32 + 20.0, 0.4f) }
        assertEquals(bars(0.2f) + 0.8f + List(3) { 0.5f }, project(twoBars, 2).curve(take, 64))
    }

    /** A whole row launched on bar 2: the curve starts again there. */
    @Test
    fun aRowLaunchedStartsTheCurveAgain() {
        val take = PerformanceTake(0, LiveState.on(0, 0)).apply {
            for (k in 0 until LiveSlots.COUNT) launched(k, 1, 16)
            gesture(cutoff, 0.5f, 52.0, 0.4f)
        }
        assertEquals(bars(0.2f, 0.2f, 0.8f) + 0.2f + List(3) { 0.5f }, project(twoBars, 2).curve(take, 64))
    }

    /** Added after a song: the song's own parts each play the curve from its start, then the take as heard. */
    @Test
    fun aTakeAddedKeepsTheCurveOfTheSongBeforeAndItsOwn() {
        val p = project(twoBars).copy(song = listOf(SongPart(0, 3)))
        val take = PerformanceTake(16, LiveState.on(0, 0)).apply { gesture(cutoff, 0.5f, 16 + 20.0, 0.4f) }
        assertEquals(bars(0.2f, 0.8f, 0.2f, 0.8f) + 0.2f + List(3) { 0.5f }, p.curve(take, 48, append = true))
    }

    @Test
    fun control_aOneBarCurveIsKeptAsHeardUpToTheGesture() {
        val lane = AutomationLane(cutoff).withPoint(0, 0.2f).withPoint(8, 0.8f)
        val take = PerformanceTake(0, LiveState.on(0, 0)).apply { gesture(cutoff, 0.5f, 36.0, 0.4f) }
        assertEquals(listOf(0.2f, 0.2f, 0.8f, 0.8f, 0.2f, 0.2f, 0.8f, 0.8f, 0.2f, 0.5f, 0.5f, 0.5f), project(lane).curve(take, 48))
        assertTrue(project(lane).automation.single().loopSteps == 0)
    }
}
